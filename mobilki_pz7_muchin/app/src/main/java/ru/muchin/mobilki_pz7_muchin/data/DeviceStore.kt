package ru.muchin.mobilki_pz7_muchin.data

import android.content.Context
import org.json.JSONObject
import ru.muchin.mobilki_pz7_muchin.domain.GameDraft
import ru.muchin.mobilki_pz7_muchin.domain.Session

/**
 * Сохраняет сеанс, последнюю страницу и черновик в закрытых настройках приложения.
 * Дата создания: 05-12-2026. Автор: участник, номер не предоставлен.
 */
class DeviceStore(context: Context) {
    private val preferences = context.getSharedPreferences("playtime", Context.MODE_PRIVATE)

    /** Читает строку по ключу или возвращает пустую строку. */
    fun read(key: String) = preferences.getString(key, "").orEmpty()

    /** Записывает значения за одну операцию. */
    fun write(vararg pairs: Pair<String, String>) {
        val editor = preferences.edit()
        pairs.forEach { (key, value) -> editor.putString(key, value) }
        editor.apply()
    }

    /** Возвращает ранее сохранённый сеанс, если пользователь входил в аккаунт. */
    fun session(): Session? = read("token").takeIf(String::isNotBlank)?.let { Session(it, read("name")) }

    /** Возвращает черновик игры или новый черновик при отсутствии сохранённых данных. */
    fun draft(): GameDraft = runCatching {
        val json = JSONObject(read("draft"))
        GameDraft(json.getString("title"), json.getString("location"), json.getString("date"),
            json.getString("time"), json.getString("requestId"))
    }.getOrElse { GameDraft() }

    /** Сохраняет поля игры и ключ повтора запроса. */
    fun saveDraft(draft: GameDraft) = write("draft" to JSONObject()
        .put("title", draft.title).put("location", draft.location).put("date", draft.date)
        .put("time", draft.time).put("requestId", draft.requestId).toString())
}
