package com.example.pz8_muchin_pr25106

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var dark by remember { mutableStateOf(false) }
            DayClockTheme(darkTheme = dark) {
                ClockScreen(darkTheme = dark, onThemeChange = { dark = !dark })
            }
        }
    }
}

@Composable
private fun ClockScreen(darkTheme: Boolean, onThemeChange: () -> Unit) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) { now = LocalDateTime.now(); delay(1000) }
    }
    val time = now.format(DateTimeFormatter.ofPattern("HH:mm:ss"))
    val date = now.format(DateTimeFormatter.ofPattern("d MMMM yyyy 'года'", Locale("ru")))
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                IconButton(
                    onClick = onThemeChange,
                    modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        if (darkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = "Переключить тему",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(Modifier.height(32.dp))
            Text("DAY CLOCK", color = MaterialTheme.colorScheme.secondary,
                fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
            Spacer(Modifier.height(26.dp))
            Text(time, color = MaterialTheme.colorScheme.primary, fontSize = 54.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
                fontFamily = FontFamily.Monospace, textAlign = TextAlign.Center, maxLines = 1)
            Spacer(Modifier.height(18.dp))
            Box(Modifier.clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 22.dp, vertical = 12.dp)) {
                Text(date, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 18.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(44.dp))
            Text("Каждая секунда имеет значение",
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f),
                fontSize = 14.sp, letterSpacing = 0.3.sp, textAlign = TextAlign.Center)
        }
    }
}
