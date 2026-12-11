package ru.muchin.mobilki_pz7_muchin.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import ru.muchin.mobilki_pz7_muchin.domain.Game
import ru.muchin.mobilki_pz7_muchin.domain.GameDraft
import ru.muchin.mobilki_pz7_muchin.domain.MatchFailure
import ru.muchin.mobilki_pz7_muchin.domain.MatchRepository
import ru.muchin.mobilki_pz7_muchin.domain.Session
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI

/**
 * Абстракция JSON-запросов, чтобы репозиторий не зависел от HTTP-клиента.
 * Дата создания: 05-12-2026. Автор: участник, номер не предоставлен.
 */
interface JsonTransport {
    /** Отправляет запрос по пути, передавая тело и токен при наличии. Возвращает JSON-объект. */
    suspend fun request(method: String, path: String, body: JSONObject? = null, token: String? = null): JSONObject
}

/**
 * Отправляет REST-запросы через сетевую библиотеку Android на диспетчере ввода-вывода.
 * Дата создания: 05-12-2026. Автор: участник, номер не предоставлен.
 */
class AndroidHttpTransport(private val baseUrl: String) : JsonTransport {
    /** Выполняет HTTP-запрос, преобразует ответ в JSON и переводит сетевые сбои в ошибки домена. */
    override suspend fun request(method: String, path: String, body: JSONObject?, token: String?): JSONObject =
        withContext(Dispatchers.IO) {
            val url = URI.create(baseUrl.trimEnd('/') + path).toURL()
            val connection = url.openConnection() as HttpURLConnection
            try {
                connection.instanceFollowRedirects = false
                connection.requestMethod = method
                connection.connectTimeout = 5000
                connection.readTimeout = 5000
                connection.setRequestProperty("Accept", "application/json")
                if (token != null) connection.setRequestProperty("Authorization", "Bearer $token")
                if (body != null) {
                    connection.doOutput = true
                    connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                }
                val status = connection.responseCode
                val stream = if (status in 200..299) connection.inputStream else connection.errorStream
                val raw = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                if (status !in 200..299) {
                    val message = runCatching { JSONObject(raw).optString("error") }.getOrNull()
                    throw MatchFailure(message.takeUnless { it.isNullOrBlank() } ?: "Server error ($status).", status)
                }
                JSONObject(raw)
            } catch (_: IOException) {
                throw MatchFailure("Could not reach the server. Check your connection and try again.")
            } catch (_: JSONException) {
                throw MatchFailure("The server returned an invalid response.")
            } finally {
                connection.disconnect()
            }
        }
}

/**
 * Преобразует JSON-контракт сервера в сущности приложения.
 * Дата создания: 05-12-2026. Автор: участник, номер не предоставлен.
 */
class RestMatchRepository(private val http: JsonTransport) : MatchRepository {
    /** Передаёт регистрационные данные серверу и возвращает созданный сеанс. */
    override suspend fun register(name: String, email: String, password: String): Session =
        http.request("POST", "/auth/register", credentials(email, password).put("name", name)).session()

    /** Передаёт учётные данные серверу и возвращает подтверждённый сеанс. */
    override suspend fun signIn(email: String, password: String): Session =
        http.request("POST", "/auth/login", credentials(email, password)).session()

    /** Запрашивает список игр указанного пользователя и преобразует записи в сущности. */
    override suspend fun games(session: Session): List<Game> {
        val array = http.request("GET", "/games", token = session.token).getJSONArray("games")
        return List(array.length()) { array.getJSONObject(it).game() }
    }

    /** Отправляет игру с ключом повтора и возвращает сохранённую запись сервера. */
    override suspend fun publish(session: Session, draft: GameDraft): Game {
        val body = JSONObject()
            .put("title", draft.title.trim()).put("location", draft.location.trim())
            .put("date", draft.date).put("time", draft.time).put("requestId", draft.requestId)
        return http.request("POST", "/games", body, session.token).game()
    }
}

private fun credentials(email: String, password: String) = JSONObject().put("email", email).put("password", password)
private fun JSONObject.session() = Session(getString("token"), getString("name"))
private fun JSONObject.game() = Game(
    getString("id"), getString("title"), getString("location"), getString("date"), getString("time"),
)
