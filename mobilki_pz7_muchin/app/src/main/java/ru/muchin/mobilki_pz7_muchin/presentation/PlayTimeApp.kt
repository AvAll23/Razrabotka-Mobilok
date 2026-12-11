package ru.muchin.mobilki_pz7_muchin.presentation

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.muchin.mobilki_pz7_muchin.R
import ru.muchin.mobilki_pz7_muchin.domain.Game
import ru.muchin.mobilki_pz7_muchin.domain.GameDraft
import java.io.File
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val Paper = Color(0xFFFFFBFC)
private val Rose = Color(0xFFCD2558)
private val Ink = Color(0xFF302333)
private val Muted = Color(0xFF665666)
private val Panel = Color(0xFFFFEDF2)

private val colors = lightColorScheme(
    primary = Rose, onPrimary = Color.White, primaryContainer = Panel, onPrimaryContainer = Ink,
    background = Paper, onBackground = Ink, surface = Paper, onSurface = Ink, onSurfaceVariant = Muted,
    error = Color(0xFFAD2148), errorContainer = Color(0xFFFFDBE3), onErrorContainer = Color(0xFF621530),
    outline = Color(0xFF9B7889), outlineVariant = Color(0xFFF0D6DF),
)

private val type = Typography(
    displaySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Black, fontSize = 38.sp, lineHeight = 42.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 27.sp, lineHeight = 31.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 21.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 21.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 18.sp),
)

/** Применяет спортивную цветовую схему к содержимому приложения. */
@Composable
fun PlayTimeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = colors,
        typography = type,
        shapes = Shapes(medium = RoundedCornerShape(14.dp), large = RoundedCornerShape(22.dp)),
        content = content,
    )
}

/** Переключает экраны по состоянию модели и управляет временем показа уведомления. */
@Composable
fun PlayTimeApp(model: MatchViewModel) {
    var showSplash by rememberSaveable { mutableStateOf(true) }
    val state = model.state
    LaunchedEffect(Unit) { delay(600); showSplash = false }
    LaunchedEffect(state.notice?.id) {
        state.notice?.let { notice -> delay(5000); model.dismiss(notice.id) }
    }
    LaunchedEffect(state.page, showSplash) {
        if (!showSplash && state.page == Page.Landing) model.refreshGames()
        if (!showSplash && state.page == Page.Success) {
            delay(5500)
            model.navigate(Page.Landing)
        }
    }

    Surface(color = Paper, modifier = Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().safeDrawingPadding().imePadding()) {
            if (showSplash) {
                Box(Modifier.fillMaxSize().background(Rose), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Brand(78)
                        Text("GAMETIME", style = type.displaySmall, color = Color.White, modifier = Modifier.padding(top = 12.dp))
                    }
                }
            } else {
                BackHandler(state.page in setOf(Page.Schedule, Page.Success, Page.Privacy, Page.Terms, Page.Login)) {
                    when (state.page) {
                        Page.Privacy, Page.Terms -> model.closeLegal()
                        Page.Login -> model.navigate(Page.Register)
                        else -> if (!state.busy) model.navigate(Page.Landing)
                    }
                }
                when (state.page) {
                    Page.Intro -> Intro(state.introIndex, model::nextIntro, model::finishIntro)
                    Page.Register -> Auth(state, true, model)
                    Page.Login -> Auth(state, false, model)
                    Page.Landing -> Landing(state, model)
                    Page.Schedule -> Schedule(state.draft, state.busy, model::changeDraft, model::publish) {
                        if (!state.busy) model.navigate(Page.Landing)
                    }
                    Page.Success -> Success { model.navigate(Page.Landing) }
                    Page.Privacy, Page.Terms -> Legal(state.page == Page.Privacy, model::closeLegal)
                }
                state.notice?.let { notice ->
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp).widthIn(max = 480.dp),
                        shadowElevation = 6.dp,
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 5.dp, bottom = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(notice.message, modifier = Modifier.weight(1f, fill = false))
                            SymbolButton("×", "Dismiss error") { model.dismiss(notice.id) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Intro(step: Int, onNext: () -> Unit, onSkip: () -> Unit) {
    val titles = listOf("Get Paid! Playing Video Game", "Schedule Games with Friends", "Text, Audio and Video Chat")
    val descriptions = listOf(
        "Join your favorite games and enjoy playing with friends.",
        "Decide on a time and plan your next game together.",
        "Stay connected with friends through text, audio and video chat.",
    )
    ScreenFrame {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Brand(40)
            Text("GAMETIME", Modifier.weight(1f).padding(start = 10.dp), style = type.titleMedium)
            TextButton(onClick = onSkip) { Text("Skip") }
        }
        ScrollBody {
            AnimatedContent(targetState = step, label = "Welcome step") { page ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Illustration(listOf(R.drawable.art_play, R.drawable.art_plan, R.drawable.art_team)[page], 245)
                    Text(titles[page], style = type.headlineMedium, color = Rose, textAlign = TextAlign.Center)
                    Text(descriptions[page], style = type.bodyLarge, color = Muted, textAlign = TextAlign.Center)
                    Text("${page + 1} / 3", color = Rose, style = type.labelLarge)
                }
            }
        }
        Action(if (step == 2) "Get started" else "Next", onNext)
    }
}

@Composable
private fun Auth(state: MatchState, register: Boolean, model: MatchViewModel) {
    var password by remember(register) { mutableStateOf("") }
    var visible by remember(register) { mutableStateOf(false) }
    var confirmation by remember(register) { mutableStateOf("") }
    val focus = LocalFocusManager.current
    ScreenFrame {
        Header(if (register) "Create Account" else "Sign In")
        ScrollBody {
            Illustration(if (register) R.drawable.art_team else R.drawable.art_play, 142)
            if (register) Field("Full name", state.name, model::changeName, state.busy)
            OutlinedTextField(
                value = state.email,
                onValueChange = model::changeEmail,
                label = { Text("Email") },
                singleLine = true,
                enabled = !state.busy,
                isError = state.invalidEmail,
                supportingText = if (state.invalidEmail) ({ Text("Use the format name@domain.ru") }) else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it.take(128) },
                label = { Text("Password") },
                singleLine = true,
                enabled = !state.busy,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(onClick = { visible = !visible }) { Text(if (visible) "Hide" else "Show") }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            if (register) {
                OutlinedTextField(
                    value = confirmation,
                    onValueChange = { confirmation = it.take(128) },
                    label = { Text("Confirm password") },
                    singleLine = true,
                    enabled = !state.busy,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Action(if (register) "Create account" else "Sign in", {
                focus.clearFocus()
                if (register && password != confirmation) model.reportFormError("The passwords do not match.")
                else model.authorize(register, password)
            }, state.busy)
            TextButton(
                enabled = !state.busy,
                onClick = { model.navigate(if (register) Page.Login else Page.Register) },
            ) {
                Text(if (register) "Already have an account? Sign in" else "New to Gametime? Create an account")
            }
            LegalLinks(model::navigate)
        }
    }
}

@Composable
private fun Landing(state: MatchState, model: MatchViewModel) {
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    BackHandler(drawer.isOpen) { scope.launch { drawer.close() } }
    ModalNavigationDrawer(
        drawerState = drawer,
        gesturesEnabled = drawer.isOpen,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = Panel) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Brand(46)
                    Text("GAMETIME", Modifier.weight(1f).padding(start = 12.dp), style = type.titleLarge)
                    SymbolButton("×", "Close menu") { scope.launch { drawer.close() } }
                }
                Text(state.name, modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp), color = Muted)
                HorizontalDivider(Modifier.padding(16.dp))
                DrawerAction("Home") { scope.launch { drawer.close() } }
                DrawerAction("Schedule Game") { model.navigate(Page.Schedule) }
                DrawerAction("Privacy Policy") { model.navigate(Page.Privacy) }
                DrawerAction("Terms of Use") { model.navigate(Page.Terms) }
                DrawerAction("Sign out", enabled = !state.busy, onClick = model::signOut)
            }
        },
    ) {
        ScreenFrame {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                SymbolButton("☰", "Open menu") { scope.launch { drawer.open() } }
                Text("GAMETIME", Modifier.weight(1f).padding(horizontal = 6.dp), style = type.titleMedium)
                Brand(40)
            }
            ScrollBody {
                Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Play together", style = type.headlineMedium, color = Rose)
                            Text("Schedule games and have fun with friends.", color = Muted)
                        }
                        Image(painterResource(R.drawable.art_team), null, Modifier.size(112.dp))
                    }
                }
                Text("Your games", style = type.headlineMedium)
                if (state.busy && state.games.isEmpty()) CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                if (!state.busy && state.games.isEmpty()) {
                    Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("No games scheduled", style = type.titleMedium)
                            Text("Use the plus button to publish your first game.", color = Muted)
                        }
                    }
                }
                state.games.forEach { GameCard(it) }
            }
            HorizontalDivider()
            Box(Modifier.fillMaxWidth().height(62.dp)) {
                Text("Home", color = Rose, modifier = Modifier.align(Alignment.CenterStart))
                FilledIconButton(
                    onClick = { model.navigate(Page.Schedule) },
                    modifier = Modifier.align(Alignment.Center).size(48.dp)
                        .semantics { contentDescription = "Schedule Game" },
                ) { Text("+", fontSize = 28.sp) }
                TextButton(
                    onClick = model::refreshGames,
                    enabled = !state.busy,
                    modifier = Modifier.align(Alignment.CenterEnd),
                ) { Text("Refresh") }
            }
        }
    }
}

@Composable
private fun GameCard(game: Game) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(game.title, style = type.titleLarge)
            Text(game.location, color = Muted)
            Text("${game.date}  ·  ${game.time}", color = Rose, style = type.labelLarge)
        }
    }
}

@Composable
private fun Schedule(
    draft: GameDraft,
    busy: Boolean,
    onChange: (GameDraft) -> Unit,
    onPublish: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    ScreenFrame {
        Header("Schedule Game", onBack)
        ScrollBody {
            Text("Game details", style = type.headlineMedium)
            Field("Game name", draft.title, { onChange(draft.copy(title = it.take(100))) }, busy)
            Field("Location", draft.location, { onChange(draft.copy(location = it.take(150))) }, busy)
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                enabled = !busy,
                onClick = {
                    val initial = runCatching { LocalDate.parse(draft.date) }.getOrElse { LocalDate.now() }
                    DatePickerDialog(context, { _, year, month, day ->
                        onChange(draft.copy(date = LocalDate.of(year, month + 1, day).toString()))
                    }, initial.year, initial.monthValue - 1, initial.dayOfMonth).show()
                },
            ) { Text(if (draft.date.isEmpty()) "Choose date" else "Date: ${draft.date}") }
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                enabled = !busy,
                onClick = {
                    val initial = runCatching { LocalTime.parse(draft.time) }.getOrElse { LocalTime.of(18, 0) }
                    TimePickerDialog(context, { _, hour, minute ->
                        val time = LocalTime.of(hour, minute).format(DateTimeFormatter.ofPattern("HH:mm"))
                        onChange(draft.copy(time = time))
                    }, initial.hour, initial.minute, true).show()
                },
            ) { Text(if (draft.time.isEmpty()) "Choose time" else "Time: ${draft.time}") }
        }
        Action("Publish", { focus.clearFocus(); onPublish() }, busy)
    }
}

@Composable
private fun Success(onContinue: () -> Unit) {
    ScreenFrame {
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Surface(color = Rose, contentColor = Color.White, shape = CircleShape) {
                    Box(Modifier.size(74.dp), contentAlignment = Alignment.Center) {
                        Text("✓", fontSize = 38.sp)
                    }
                }
                Text("Published Successfully", style = type.headlineMedium, color = Rose, textAlign = TextAlign.Center)
                Text("Your game is on the schedule.", color = Muted)
            }
        }
        Action("Back to Home", onContinue)
    }
}

@Composable
private fun Legal(privacy: Boolean, onBack: () -> Unit) {
    val context = LocalContext.current
    var image by remember(privacy) { mutableStateOf<Bitmap?>(null) }
    var text by remember(privacy) { mutableStateOf<String?>(null) }
    LaunchedEffect(privacy) {
        if (privacy) {
            image = withContext(Dispatchers.IO) {
                val file = File.createTempFile("privacy", ".pdf", context.cacheDir)
                try {
                    context.assets.open("privacy.pdf").use { input -> file.outputStream().use { input.copyTo(it) } }
                    val descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                    PdfRenderer(descriptor).use { renderer ->
                        renderer.openPage(0).use { page ->
                            Bitmap.createBitmap(page.width * 2, page.height * 2, Bitmap.Config.ARGB_8888).apply {
                                eraseColor(android.graphics.Color.WHITE)
                                page.render(this, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            }
                        }
                    }
                } finally {
                    file.delete()
                }
            }
        } else {
            text = withContext(Dispatchers.IO) {
                context.assets.open("terms.txt").bufferedReader(Charsets.UTF_8).use { it.readText() }
            }
        }
    }
    ScreenFrame {
        Header(if (privacy) "Privacy Policy" else "Terms of Use", onBack)
        ScrollBody {
            val bitmap = image
            if (bitmap != null) {
                Image(bitmap.asImageBitmap(), "Privacy Policy PDF", Modifier.fillMaxWidth(), contentScale = ContentScale.FillWidth)
            } else if (text != null) {
                Text(text.orEmpty(), style = type.bodyLarge)
            } else {
                CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
            }
        }
    }
}

@Composable
private fun ScreenFrame(content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier.widthIn(max = 510.dp).fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

@Composable
private fun ColumnScope.ScrollBody(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = content,
    )
}

@Composable
private fun Header(title: String, onBack: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) SymbolButton("‹", "Back", onBack) else Brand(40)
        Text(title, style = type.headlineMedium, color = Rose, modifier = Modifier.padding(start = 10.dp))
    }
}

@Composable
private fun Brand(size: Int) {
    Image(painterResource(R.drawable.ic_playtime), null, Modifier.size(size.dp))
}

@Composable
private fun Illustration(resource: Int, height: Int) {
    Image(
        painter = painterResource(resource),
        contentDescription = null,
        modifier = Modifier.fillMaxWidth().height(height.dp),
        contentScale = ContentScale.Fit,
    )
}

@Composable
private fun Field(label: String, value: String, onChange: (String) -> Unit, busy: Boolean) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        enabled = !busy,
    )
}

@Composable
private fun SymbolButton(symbol: String, description: String, onClick: () -> Unit) {
    IconButton(onClick, modifier = Modifier.semantics { contentDescription = description }) {
        Text(symbol, fontSize = 24.sp)
    }
}

@Composable
private fun Action(label: String, onClick: () -> Unit, busy: Boolean = false) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(containerColor = Rose, contentColor = Color.White),
        enabled = !busy,
    ) {
        if (busy) CircularProgressIndicator(Modifier.size(19.dp), strokeWidth = 2.dp)
        else Text(label, style = type.labelLarge)
    }
}

@Composable
private fun LegalLinks(onNavigate: (Page) -> Unit) {
    Column {
        TextButton(onClick = { onNavigate(Page.Privacy) }) { Text("Privacy Policy") }
        TextButton(onClick = { onNavigate(Page.Terms) }) { Text("Terms of Use") }
    }
}

@Composable
private fun DrawerAction(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    TextButton(onClick = onClick, enabled = enabled, modifier = Modifier.padding(horizontal = 14.dp)) {
        Text(label, style = type.titleMedium)
    }
}
