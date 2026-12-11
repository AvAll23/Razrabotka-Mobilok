"""Local REST service for PlayTime, using only the Python standard library."""

import argparse
from contextlib import contextmanager
from datetime import date, time
from hashlib import pbkdf2_hmac, sha256
from hmac import compare_digest
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
import json
from pathlib import Path
import re
import secrets
import sqlite3
from time import time as clock
from uuid import UUID, uuid4

EMAIL = re.compile(r"[a-z0-9]+@[a-z0-9]+\.ru")
ROUNDS = 250_000


class ApiError(Exception):
    """Client-visible REST error with an HTTP status."""

    def __init__(self, status, message):
        super().__init__(message)
        self.status = status


@contextmanager
def database(path):
    connection = sqlite3.connect(path)
    try:
        connection.row_factory = sqlite3.Row
        connection.execute("PRAGMA foreign_keys = ON")
        with connection:
            yield connection
    finally:
        connection.close()


def setup(path):
    with database(path) as db:
        db.executescript("""
            CREATE TABLE IF NOT EXISTS accounts (
                email TEXT PRIMARY KEY, name TEXT NOT NULL, salt BLOB NOT NULL,
                password_hash BLOB NOT NULL
            );
            CREATE TABLE IF NOT EXISTS sessions (
                token_hash TEXT PRIMARY KEY, email TEXT NOT NULL REFERENCES accounts(email),
                expires INTEGER NOT NULL
            );
            CREATE TABLE IF NOT EXISTS games (
                id TEXT PRIMARY KEY, email TEXT NOT NULL REFERENCES accounts(email),
                request_id TEXT NOT NULL, title TEXT NOT NULL, location TEXT NOT NULL,
                date TEXT NOT NULL, time TEXT NOT NULL,
                UNIQUE (email, request_id)
            );
        """)


def password_hash(password, salt):
    return pbkdf2_hmac("sha256", password.encode(), salt, ROUNDS)


def require_text(data, key, limit, *, trim=True):
    value = data.get(key)
    if not isinstance(value, str) or not 1 <= len(value) <= limit:
        raise ApiError(400, f"Invalid {key}.")
    if trim:
        value = value.strip()
    if not value:
        raise ApiError(400, f"Invalid {key}.")
    return value


def authenticate(db, path, body):
    email = require_text(body, "email", 120, trim=False)
    password = require_text(body, "password", 128, trim=False)
    if not EMAIL.fullmatch(email):
        raise ApiError(400, "Use an address such as name@domain.ru.")
    if path == "/auth/register":
        name = require_text(body, "name", 60)
        if len(password) < 6:
            raise ApiError(400, "Use at least 6 characters for the password.")
        salt = secrets.token_bytes(16)
        try:
            db.execute("INSERT INTO accounts VALUES (?, ?, ?, ?)",
                       (email, name, salt, password_hash(password, salt)))
        except sqlite3.IntegrityError as exc:
            raise ApiError(409, "This email is already registered.") from exc
    else:
        account = db.execute("SELECT * FROM accounts WHERE email = ?", (email,)).fetchone()
        salt = account["salt"] if account else b"\0" * 16
        actual = password_hash(password, salt)
        if not account or not compare_digest(actual, account["password_hash"]):
            raise ApiError(401, "Incorrect email or password.")
        name = account["name"]
    token = secrets.token_urlsafe(32)
    now = int(clock())
    db.execute("DELETE FROM sessions WHERE expires <= ?", (now,))
    db.execute("INSERT INTO sessions VALUES (?, ?, ?)", (sha256(token.encode()).hexdigest(), email, now + 604800))
    return {"token": token, "name": name}


def owner(db, header):
    if not header.startswith("Bearer "):
        raise ApiError(401, "Please sign in again.")
    token_hash = sha256(header[7:].encode()).hexdigest()
    row = db.execute("SELECT email FROM sessions WHERE token_hash = ? AND expires > ?",
                     (token_hash, int(clock()))).fetchone()
    if not row:
        raise ApiError(401, "Your session expired. Please sign in again.")
    return row["email"]


def publish(db, email, body):
    title = require_text(body, "title", 100)
    location = require_text(body, "location", 150)
    day = require_text(body, "date", 10)
    moment = require_text(body, "time", 5)
    request_id = require_text(body, "requestId", 36)
    try:
        if date.fromisoformat(day).isoformat() != day or len(moment) != 5:
            raise ValueError()
        if time.fromisoformat(moment).strftime("%H:%M") != moment:
            raise ValueError()
        request_id = str(UUID(request_id))
    except ValueError as exc:
        raise ApiError(400, "Choose a valid date and time.") from exc
    db.execute("""INSERT INTO games VALUES (?, ?, ?, ?, ?, ?, ?)
                  ON CONFLICT(email, request_id) DO NOTHING""",
               (str(uuid4()), email, request_id, title, location, day, moment))
    row = db.execute("""SELECT id, title, location, date, time FROM games
                        WHERE email = ? AND request_id = ?""", (email, request_id)).fetchone()
    if (row["title"], row["location"], row["date"], row["time"]) != (title, location, day, moment):
        raise ApiError(409, "This publish request is already associated with another game.")
    return dict(row)


class Handler(BaseHTTPRequestHandler):
    """HTTP adapter that validates payloads and delegates database operations."""

    def reply(self, status, payload):
        encoded = json.dumps(payload, ensure_ascii=False).encode()
        self.send_response(status)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Cache-Control", "no-store")
        self.send_header("Content-Length", str(len(encoded)))
        self.end_headers()
        self.wfile.write(encoded)

    def json_body(self):
        try:
            size = int(self.headers.get("Content-Length", "0"))
            if not 1 <= size <= 8192:
                raise ValueError()
            value = json.loads(self.rfile.read(size))
            if not isinstance(value, dict):
                raise ValueError()
        except (ValueError, UnicodeError) as exc:
            raise ApiError(400, "Invalid request body.") from exc
        return value

    def route(self, db):
        if self.command == "GET" and self.path == "/health":
            return 200, {"ok": True}
        if self.command == "POST" and self.path in {"/auth/register", "/auth/login"}:
            status = 201 if self.path == "/auth/register" else 200
            return status, authenticate(db, self.path, self.json_body())
        if self.path == "/games":
            email = owner(db, self.headers.get("Authorization", ""))
            if self.command == "POST":
                return 201, publish(db, email, self.json_body())
            rows = db.execute("""SELECT id, title, location, date, time FROM games
                                 WHERE email = ? ORDER BY date, time, id""", (email,)).fetchall()
            return 200, {"games": [dict(row) for row in rows]}
        raise ApiError(404, "Endpoint not found.")

    def serve(self):
        try:
            with database(self.server.db_path) as db:
                status, payload = self.route(db)
        except ApiError as exc:
            status, payload = exc.status, {"error": str(exc)}
        except sqlite3.Error:
            status, payload = 500, {"error": "The database is temporarily unavailable."}
        self.reply(status, payload)

    do_GET = serve
    do_POST = serve


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--port", type=int, default=8767)
    parser.add_argument("--db", type=Path, default=Path(__file__).with_name("playtime.sqlite3"))
    args = parser.parse_args()
    args.db.parent.mkdir(parents=True, exist_ok=True)
    setup(args.db)
    with ThreadingHTTPServer(("127.0.0.1", args.port), Handler) as server:
        server.db_path = args.db
        print(f"PlayTime API: http://127.0.0.1:{args.port}", flush=True)
        try:
            server.serve_forever()
        except KeyboardInterrupt:
            pass


if __name__ == "__main__":
    main()
