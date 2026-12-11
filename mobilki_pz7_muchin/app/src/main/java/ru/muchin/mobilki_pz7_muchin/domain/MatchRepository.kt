package ru.muchin.mobilki_pz7_muchin.domain

import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

/**
 * Авторизованный сеанс пользователя.
 * Дата создания: 05-12-2026. Автор: участник, номер не предоставлен.
 */
data class Session(val token: String, val name: String)

/**
 * Черновик игры, который можно отправить на сервер с повторным запросом.
 * Дата создания: 05-12-2026. Автор: участник, номер не предоставлен.
 */
data class GameDraft(
    val title: String = "",
    val location: String = "",
    val date: String = "",
    val time: String = "",
    val requestId: String = UUID.randomUUID().toString(),
)

/**
 * Опубликованная игра, полученная из хранилища организатора.
 * Дата создания: 05-12-2026. Автор: участник, номер не предоставлен.
 */
data class Game(val id: String, val title: String, val location: String, val date: String, val time: String)

/**
 * Абстракция регистрации, входа и работы с расписанием.
 * Дата создания: 05-12-2026. Автор: участник, номер не предоставлен.
 */
interface MatchRepository {
    /** Регистрирует пользователя по имени, адресу и паролю. Возвращает сеанс. */
    suspend fun register(name: String, email: String, password: String): Session
    /** Проверяет адрес и пароль. Возвращает сеанс. */
    suspend fun signIn(email: String, password: String): Session
    /** Возвращает игры владельца указанного сеанса. */
    suspend fun games(session: Session): List<Game>
    /** Сохраняет черновик от имени пользователя и возвращает опубликованную игру. */
    suspend fun publish(session: Session, draft: GameDraft): Game
}

/**
 * Ошибка операции с текстом для пользователя и необязательным HTTP-статусом.
 * Дата создания: 05-12-2026. Автор: участник, номер не предоставлен.
 */
class MatchFailure(message: String, val status: Int? = null) : Exception(message)

private val emailPattern = Regex("[a-z0-9]+@[a-z0-9]+\\.ru")

/** Проверяет, что адрес целиком соответствует формату name@domain.ru. */
fun isValidEmail(email: String): Boolean = emailPattern.matches(email)

/** Возвращает первую ошибку черновика или null, если он готов к публикации. */
fun draftError(draft: GameDraft): String? = when {
    draft.title.isBlank() -> "Enter a game name."
    draft.location.isBlank() -> "Enter a location."
    runCatching { LocalDate.parse(draft.date) }.isFailure -> "Choose a date."
    runCatching { LocalTime.parse(draft.time) }.isFailure -> "Choose a time."
    else -> null
}
