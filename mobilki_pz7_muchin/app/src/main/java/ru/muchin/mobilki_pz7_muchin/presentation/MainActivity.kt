package ru.muchin.mobilki_pz7_muchin.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ru.muchin.mobilki_pz7_muchin.BuildConfig
import ru.muchin.mobilki_pz7_muchin.data.AndroidHttpTransport
import ru.muchin.mobilki_pz7_muchin.data.DeviceStore
import ru.muchin.mobilki_pz7_muchin.data.RestMatchRepository

/**
 * Создаёт зависимости Android, восстанавливает ViewModel и запускает Compose.
 * Дата создания: 05-12-2026. Автор: участник, номер не предоставлен.
 */
class MainActivity : ComponentActivity() {
    /** Подготавливает тему системных панелей и отрисовывает корневой экран. */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.DKGRAY))
        val factory = viewModelFactory {
            initializer {
                MatchViewModel(
                    RestMatchRepository(AndroidHttpTransport(BuildConfig.API_URL)),
                    DeviceStore(applicationContext),
                )
            }
        }
        val model = ViewModelProvider(this, factory)[MatchViewModel::class.java]
        setContent { PlayTimeTheme { PlayTimeApp(model) } }
    }
}
