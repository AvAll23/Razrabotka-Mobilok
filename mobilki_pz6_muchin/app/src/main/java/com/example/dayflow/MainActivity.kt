package com.example.dayflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dayflow.ui.theme.DayflowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DayflowApp() }
    }
}

@Composable
private fun DayflowApp() {
    // Тема сохраняется при пересоздании Activity.
    var darkTheme by rememberSaveable { mutableStateOf(false) }

    DayflowTheme(darkTheme = darkTheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "DAYFLOW",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("Привет!", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Планируй задачи и отслеживай прогресс.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(4.dp))

                // Уроки 7–10: TextField, Checkbox, remember и mutableStateOf.
                var name by remember { mutableStateOf("Дмитрий") }
                var showGreeting by remember { mutableStateOf(true) }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Ваше имя") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (showGreeting && name.isNotBlank()) {
                    Text(
                        text = "Привет, ${name.trim()}!",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = showGreeting,
                        onCheckedChange = { showGreeting = it }
                    )
                    Text("Показывать приветствие")
                }

                Spacer(Modifier.height(4.dp))
                Text("Выполнено задач", style = MaterialTheme.typography.titleLarge)

                // Урок 6: состояние счётчика изменяется при нажатии на кнопку.
                var count by remember { mutableIntStateOf(0) }
                var uppercase by remember { mutableStateOf(false) }
                Text(
                    text = if (uppercase) "$count / 5".uppercase() else "$count / 5",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { if (count < 5) count++ },
                        modifier = Modifier.weight(1f)
                    ) { Text("+1") }
                    OutlinedButton(
                        onClick = { count = 0 },
                        modifier = Modifier.weight(1f)
                    ) { Text("Сбросить") }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = uppercase,
                        onCheckedChange = { uppercase = it }
                    )
                    Text("Показывать заглавными")
                }

                Spacer(Modifier.height(4.dp))
                Text("Тема оформления", style = MaterialTheme.typography.titleLarge)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = !darkTheme, onClick = { darkTheme = false })
                    Text("Светлая")
                    Spacer(Modifier.weight(1f))
                    RadioButton(selected = darkTheme, onClick = { darkTheme = true })
                    Text("Тёмная")
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
