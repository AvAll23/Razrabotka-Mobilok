package ru.muchin.mobilki_pz7_muchin.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import ru.muchin.mobilki_pz7_muchin.data.DeviceStore
import ru.muchin.mobilki_pz7_muchin.domain.Game
import ru.muchin.mobilki_pz7_muchin.domain.GameDraft
import ru.muchin.mobilki_pz7_muchin.domain.MatchFailure
import ru.muchin.mobilki_pz7_muchin.domain.MatchRepository
import ru.muchin.mobilki_pz7_muchin.domain.Session
import ru.muchin.mobilki_pz7_muchin.domain.draftError
import ru.muchin.mobilki_pz7_muchin.domain.isValidEmail
import java.util.UUID

/**
 * Доступные страницы спринта и ключи восстановления маршрута.
 * Дата создания: 05-12-2026. Автор: участник, номер не предоставлен.
 */
enum class Page { Intro, Register, Login, Landing, Schedule, Success, Privacy, Terms }

/**
 * Ошибка с уникальным номером для независимого таймера каждого уведомления.
 * Дата создания: 05-12-2026. Автор: участник, номер не предоставлен.
 */
data class Notice(val id: Long, val message: String)

/**
 * Состояние экрана и операций до очередного обновления представления.
 * Дата создания: 05-12-2026. Автор: участник, номер не предоставлен.
 */
data class MatchState(
    val page: Page,
    val introIndex: Int,
    val name: String,
    val email: String,
    val draft: GameDraft,
    val games: List<Game> = emptyList(),
    val busy: Boolean = false,
    val invalidEmail: Boolean = false,
    val notice: Notice? = null,
)

/**
 * Управляет экранными переходами, проверкой форм и вызовами сценариев приложения.
 * Дата создания: 05-12-2026. Автор: участник, номер не предоставлен.
 */
class MatchViewModel(private val repository: MatchRepository, private val store: DeviceStore) : ViewModel() {
    private var session = store.session()
    private var noticeNumber = 0L
    private val currentPage = restorePage(store.read("page"))
    var state by androidx.compose.runtime.mutableStateOf(
        MatchState(
            page = currentPage,
            introIndex = store.read("introIndex").toIntOrNull()?.coerceIn(0, 2) ?: 0,
            name = session?.name ?: store.read("nameDraft"),
            email = store.read("email"),
            draft = store.draft(),
        ),
    )
        private set

    /** Продвигает приветствие или открывает регистрацию после последнего шага. */
    fun nextIntro() {
        if (state.introIndex == 2) {
            finishIntro()
        } else {
            state = state.copy(introIndex = state.introIndex + 1)
            store.write("introIndex" to state.introIndex.toString())
        }
    }

    /** Запоминает завершение или пропуск знакомства и открывает регистрацию. */
    fun finishIntro() {
        store.write("introSeen" to "true")
        navigate(Page.Register)
    }

    /** Показывает страницу и сохраняет маршрут для следующего запуска. */
    fun navigate(page: Page) {
        if (page == Page.Privacy || page == Page.Terms) store.write("legalBack" to state.page.name)
        state = state.copy(page = page, invalidEmail = false, notice = null)
        store.write("page" to page.name)
    }

    /** Возвращает предыдущий экран после просмотра документа. */
    fun closeLegal() = navigate(restorePage(store.read("legalBack")).takeUnless { it in legalPages }
        ?: if (session == null) Page.Register else Page.Landing)

    /** Обновляет имя в форме, сохраняет его как часть черновика учётной записи. */
    fun changeName(value: String) {
        state = state.copy(name = value.take(60))
        store.write("nameDraft" to state.name)
    }

    /** Обновляет email и снимает прежнюю отметку ошибки. */
    fun changeEmail(value: String) {
        state = state.copy(email = value.take(120), invalidEmail = false)
        store.write("email" to state.email)
    }

    /** Проверяет поля и регистрирует пользователя либо выполняет вход. Пароль остаётся в форме. */
    fun authorize(register: Boolean, password: String) {
        if (!isValidEmail(state.email)) {
            state = state.copy(invalidEmail = true)
            showError("Use an address such as name@domain.ru.")
            return
        }
        if (register && state.name.isBlank()) return showError("Enter your name.")
        if (password.length < 6) return showError("Use at least 6 characters for the password.")
        val name = state.name.trim()
        val email = state.email
        runRequest {
            val result = if (register) repository.register(name, email, password)
                else repository.signIn(email, password)
            session = result
            store.write("token" to result.token, "name" to result.name)
            state = state.copy(name = result.name, email = email, games = emptyList())
            navigate(Page.Landing)
        }
    }

    /** Читает игры для активного сеанса, чтобы обновить главный экран. */
    fun refreshGames() {
        val active = session ?: return
        runRequest { state = state.copy(games = repository.games(active)) }
    }

    /** Сохраняет новые поля игры и меняет ключ идемпотентности при изменении запроса. */
    fun changeDraft(value: GameDraft) {
        if (value == state.draft) return
        val updated = value.copy(requestId = UUID.randomUUID().toString())
        store.saveDraft(updated)
        state = state.copy(draft = updated)
    }

    /** Проверяет расписание и открывает экран успеха после подтверждённой сервером записи. */
    fun publish() {
        val active = session ?: return signOut()
        val draft = state.draft
        draftError(draft)?.let { return showError(it) }
        runRequest {
            val game = repository.publish(active, draft)
            state = state.copy(games = (state.games + game).distinctBy(Game::id))
            navigate(Page.Success)
            changeDraft(GameDraft())
        }
    }

    /** Удаляет локальные данные сеанса и черновика игры, возвращает к форме входа. */
    fun signOut() {
        session = null
        store.write("token" to "", "name" to "", "nameDraft" to "")
        changeDraft(GameDraft())
        state = state.copy(name = "", games = emptyList())
        navigate(Page.Login)
    }

    /** Закрывает уведомление с совпадающим идентификатором. */
    fun dismiss(id: Long) {
        if (state.notice?.id == id) state = state.copy(notice = null)
    }

    private fun restorePage(raw: String): Page {
        val page = Page.entries.firstOrNull { it.name == raw }
        if (store.read("introSeen") != "true") return Page.Intro
        return when {
            page in legalPages -> page ?: Page.Register
            session != null && page in protectedPages -> page ?: Page.Landing
            session != null -> Page.Landing
            page == Page.Login -> Page.Login
            else -> Page.Register
        }
    }

    /** Показывает ошибку проверки локального поля. */
    fun reportFormError(message: String) = showError(message)

    private fun showError(message: String) {
        state = state.copy(notice = Notice(++noticeNumber, message))
    }

    private fun runRequest(operation: suspend () -> Unit) {
        if (state.busy) return
        viewModelScope.launch {
            state = state.copy(busy = true, notice = null)
            try {
                operation()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: MatchFailure) {
                if (failure.status == 401 && session != null) signOut()
                showError(failure.message ?: "Unable to complete the request.")
            } catch (_: Exception) {
                showError("Unable to read the server response.")
            } finally {
                state = state.copy(busy = false)
            }
        }
    }

    private companion object {
        val legalPages = setOf(Page.Privacy, Page.Terms)
        val protectedPages = setOf(Page.Landing, Page.Schedule, Page.Success)
    }
}
