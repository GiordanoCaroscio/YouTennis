package com.giordanocaroscio.jordantennis.ui

import com.giordanocaroscio.jordantennis.ui.theme.BorderSoft
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.filled.Check
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import com.giordanocaroscio.jordantennis.ui.theme.Inter
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.giordanocaroscio.jordantennis.ui.theme.Ball
import com.giordanocaroscio.jordantennis.ui.theme.BallInk
import com.giordanocaroscio.jordantennis.ui.theme.CardDark
import com.giordanocaroscio.jordantennis.ui.theme.Muted
import com.giordanocaroscio.jordantennis.ui.theme.SurfaceHigh
import com.giordanocaroscio.jordantennis.ui.theme.TextMain
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val titleStyle = TextStyle(
    fontFamily = Inter, fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.6).sp, color = TextMain,
)

@Composable
fun ScreenTitle(title: String, subtitle: String, onBack: (() -> Unit)? = null, trailing: @Composable () -> Unit = {}) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 10.dp)) {
        if (onBack != null) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Indietro", tint = TextMain) }
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = titleStyle)
            if (subtitle.isNotBlank()) Text(subtitle, color = Muted, fontSize = 13.sp)
        }
        trailing()
    }
}

/** Scelta a pillola: selezionata = crema piena con spunta, altrimenti contorno sottile. */
@Composable
fun ChoicePill(text: String, on: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(if (on) Ball else Color.Transparent, label = "pillBg")
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(bg)
            .border(1.dp, if (on) Ball else BorderSoft, RoundedCornerShape(50))
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (on) {
            Icon(Icons.Filled.Check, null, tint = BallInk, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(5.dp))
        }
        Text(text, color = if (on) BallInk else TextMain, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1)
    }
}

/** Selettore moderno: una pillola crema scorre sotto la voce scelta. */
@Composable
fun Segmented(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    val index = options.indexOf(selected).coerceAtLeast(0)
    BoxWithConstraints(
        Modifier.fillMaxWidth().height(42.dp).clip(RoundedCornerShape(21.dp)).background(CardDark).padding(3.dp),
    ) {
        val itemWidth = maxWidth / options.size
        val offset by animateDpAsState(itemWidth * index, spring(dampingRatio = 0.8f, stiffness = 500f), label = "seg")
        Box(
            Modifier.offset(x = offset).width(itemWidth).fillMaxHeight()
                .clip(RoundedCornerShape(18.dp)).background(Ball),
        )
        Row(Modifier.fillMaxSize()) {
            options.forEachIndexed { i, o ->
                val color by animateColorAsState(if (i == index) BallInk else Muted, label = "segText")
                Box(
                    Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(18.dp)).clickable { onSelect(o) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(o, color = color, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun DarkCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val base = modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(14.dp)).background(CardDark)
    Column((if (onClick != null) base.clickable(onClick = onClick) else base).padding(horizontal = 16.dp, vertical = 13.dp), content = content)
}

@Composable
fun BallCard(text: String, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(14.dp)).background(Ball)
            .clickable(onClick = onClick).padding(16.dp),
    ) { Text(text, color = BallInk, fontWeight = FontWeight.Medium) }
}

@Composable
fun MutedText(text: String) = Text(text, color = Muted, fontSize = 12.sp)

// ---------- Date e ore (salvate come "ora di calendario" in UTC) ----------

private val dayFmt = DateTimeFormatter.ofPattern("EEE d MMM yyyy", Locale.ITALIAN)
private val dayTimeFmt = DateTimeFormatter.ofPattern("EEE d MMM · HH:mm", Locale.ITALIAN)

fun nowCalendarMillis(): Long = LocalDateTime.now().toInstant(ZoneOffset.UTC).toEpochMilli()
fun Long.toCalendar(): LocalDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(this), ZoneOffset.UTC)
fun LocalDateTime.toCalendarMillis(): Long = toInstant(ZoneOffset.UTC).toEpochMilli()
fun Long.formatDayTime(): String = toCalendar().format(dayTimeFmt).replaceFirstChar { it.uppercase() }
fun LocalDate.formatDay(): String = format(dayFmt).replaceFirstChar { it.uppercase() }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateTimeField(millis: Long, onChange: (Long) -> Unit) {
    val dt = millis.toCalendar()
    var pickDate by remember { mutableStateOf(false) }
    var pickTime by remember { mutableStateOf(false) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { pickDate = true }, modifier = Modifier.weight(1.4f)) { Text(dt.toLocalDate().formatDay(), maxLines = 1) }
        Button(onClick = { pickTime = true }, modifier = Modifier.weight(1f)) {
            Text(dt.format(DateTimeFormatter.ofPattern("HH:mm")))
        }
    }
    if (pickDate) {
        val state = rememberDatePickerState(initialSelectedDateMillis = dt.toLocalDate().atStartOfDay().toCalendarMillis())
        DatePickerDialog(
            onDismissRequest = { pickDate = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { sel ->
                        val d = sel.toCalendar().toLocalDate()
                        onChange(d.atTime(dt.toLocalTime()).toCalendarMillis())
                    }
                    pickDate = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { pickDate = false }) { Text("Annulla") } },
        ) { DatePicker(state = state) }
    }
    if (pickTime) {
        val state = rememberTimePickerState(initialHour = dt.hour, initialMinute = dt.minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { pickTime = false },
            title = { Text("Ora") },
            text = { TimeInput(state = state) },
            confirmButton = {
                TextButton(onClick = {
                    onChange(dt.withHour(state.hour).withMinute(state.minute).toCalendarMillis())
                    pickTime = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { pickTime = false }) { Text("Annulla") } },
        )
    }
}

/** Solo la data, con la possibilità di lasciarla vuota (es. "In corso"). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateOnlyField(date: LocalDate?, emptyLabel: String, onChange: (LocalDate?) -> Unit) {
    var pick by remember { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Button(onClick = { pick = true }) { Text(date?.formatDay() ?: emptyLabel) }
        if (date != null) {
            TextButton(onClick = { onChange(null) }) { Text("Togli", color = Muted) }
        }
    }
    if (pick) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = (date ?: LocalDate.now()).atStartOfDay().toCalendarMillis(),
        )
        DatePickerDialog(
            onDismissRequest = { pick = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { onChange(it.toCalendar().toLocalDate()) }
                    pick = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { pick = false }) { Text("Annulla") } },
        ) { DatePicker(state = state) }
    }
}

/** Solo l'ora (per i corsi che si ripetono ogni settimana). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeField(hour: Int, minute: Int, onChange: (Int, Int) -> Unit) {
    var pick by remember { mutableStateOf(false) }
    Button(onClick = { pick = true }) { Text("%02d:%02d".format(hour, minute)) }
    if (pick) {
        val state = rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { pick = false },
            title = { Text("Ora di inizio") },
            text = { TimeInput(state = state) },
            confirmButton = { TextButton(onClick = { onChange(state.hour, state.minute); pick = false }) { Text("OK") } },
            dismissButton = { TextButton(onClick = { pick = false }) { Text("Annulla") } },
        )
    }
}

@Composable
fun Field(label: String, value: String, onChange: (String) -> Unit, singleLine: Boolean = true, phone: Boolean = false) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) }, singleLine = singleLine,
        keyboardOptions = if (phone) KeyboardOptions(keyboardType = KeyboardType.Phone) else KeyboardOptions.Default,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    )
}
