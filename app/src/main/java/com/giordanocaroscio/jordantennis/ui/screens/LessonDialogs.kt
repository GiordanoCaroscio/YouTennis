package com.giordanocaroscio.jordantennis.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.giordanocaroscio.jordantennis.data.Course
import com.giordanocaroscio.jordantennis.data.LessonChange
import com.giordanocaroscio.jordantennis.data.LessonStatus
import com.giordanocaroscio.jordantennis.data.Occurrence
import com.giordanocaroscio.jordantennis.ui.ChoicePill
import com.giordanocaroscio.jordantennis.ui.DateTimeField
import com.giordanocaroscio.jordantennis.ui.MutedText
import com.giordanocaroscio.jordantennis.ui.TennisViewModel
import com.giordanocaroscio.jordantennis.ui.theme.Ball
import com.giordanocaroscio.jordantennis.ui.theme.BallInk
import com.giordanocaroscio.jordantennis.ui.theme.Muted
import com.giordanocaroscio.jordantennis.ui.toCalendar
import com.giordanocaroscio.jordantennis.ui.toCalendarMillis
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val occFmt = DateTimeFormatter.ofPattern("EEE d MMM", Locale.ITALIAN)

fun Occurrence.label(): String =
    date.format(occFmt).replaceFirstChar { it.uppercase() } + " · %02d:%02d".format(hour, minute)

/** Pop-up per modificare una singola lezione: sposta, assenza, annullata, ripristina. */
@Composable
fun LessonDialog(vm: TennisViewModel, occ: Occurrence, onDismiss: () -> Unit) {
    // 0 = scelta, 1 = sposta, 2 = assenza
    var step by remember { mutableStateOf(0) }
    var newMillis by remember { mutableLongStateOf(LocalDateTime.of(occ.date, java.time.LocalTime.of(occ.hour, occ.minute)).toCalendarMillis()) }
    var recover by remember { mutableStateOf(true) }
    val c = occ.course
    val original = occ.originalDay?.toEpochDay()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(occ.label(), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MutedText(
                    listOfNotNull(c.name, c.instructor.takeIf { it.isNotBlank() }?.let { "con $it" }, occ.status.label)
                        .joinToString(" · ")
                )
                when (step) {
                    0 -> {
                        if (occ.status == LessonStatus.EXTRA) {
                            Option("Elimina questa lezione") { occ.change?.let(vm::deleteChange); onDismiss() }
                        } else {
                            Option("Sposta: anticipa, posticipa o cambia giorno") { step = 1 }
                            Option("Sarò assente") { step = 2 }
                            Option("Annullata dal circolo o dal maestro") {
                                vm.saveChange(LessonChange(courseId = c.id, originalDay = original, kind = "CANCELLED"))
                                onDismiss()
                            }
                            if (occ.change != null) {
                                Option("Ripristina la lezione come prevista") { vm.deleteChange(occ.change); onDismiss() }
                            }
                        }
                    }
                    1 -> {
                        Text("Nuovo giorno e ora", fontWeight = FontWeight.SemiBold)
                        DateTimeField(newMillis) { newMillis = it }
                    }
                    2 -> {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { recover = !recover }) {
                            Checkbox(recover, { recover = it }, colors = CheckboxDefaults.colors(checkedColor = Ball, checkmarkColor = BallInk))
                            Text("Da recuperare")
                        }
                        MutedText("Quando fai il recupero, aggiungilo dalla scheda del corso come \"Recupero\".")
                    }
                }
            }
        },
        confirmButton = {
            when (step) {
                1 -> TextButton(onClick = {
                    val dt = newMillis.toCalendar()
                    vm.saveChange(
                        LessonChange(
                            id = occ.change?.takeIf { it.kind == "MOVED" }?.id ?: 0, courseId = c.id, originalDay = original,
                            kind = "MOVED", newDay = dt.toLocalDate().toEpochDay(), newHour = dt.hour, newMinute = dt.minute,
                        )
                    )
                    onDismiss()
                }) { Text("Salva") }
                2 -> TextButton(onClick = {
                    vm.saveChange(LessonChange(courseId = c.id, originalDay = original, kind = "ABSENT", recover = recover))
                    onDismiss()
                }) { Text("Salva") }
                else -> TextButton(onClick = onDismiss) { Text("Chiudi") }
            }
        },
        dismissButton = if (step > 0) ({ TextButton(onClick = { step = 0 }) { Text("Indietro") } }) else null,
    )
}

@Composable
private fun Option(text: String, onClick: () -> Unit) {
    Text(
        text, color = Ball, fontWeight = FontWeight.SemiBold, fontSize = 15.sp,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp),
    )
}

/** Pop-up per aggiungere un recupero o una lezione in più. */
@Composable
fun ExtraLessonDialog(vm: TennisViewModel, c: Course, pendingRecoveries: Int, onDismiss: () -> Unit) {
    var millis by remember {
        mutableLongStateOf(LocalDateTime.now().plusDays(1).withHour(c.hour).withMinute(c.minute).toCalendarMillis())
    }
    var isRecovery by remember { mutableStateOf(pendingRecoveries > 0) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Recupero o lezione extra", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                MutedText(c.name + (c.instructor.takeIf { it.isNotBlank() }?.let { " · con $it" } ?: ""))
                Spacer(Modifier.height(10.dp))
                DateTimeField(millis) { millis = it }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoicePill("Recupero", isRecovery) { isRecovery = true }
                    ChoicePill("Lezione in più", !isRecovery) { isRecovery = false }
                }
                if (pendingRecoveries > 0) {
                    Spacer(Modifier.height(8.dp))
                    Text("Assenze da recuperare: $pendingRecoveries", color = Muted, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val dt = millis.toCalendar()
                vm.saveChange(
                    LessonChange(
                        courseId = c.id, kind = "EXTRA", newDay = dt.toLocalDate().toEpochDay(),
                        newHour = dt.hour, newMinute = dt.minute, recover = isRecovery,
                    )
                )
                onDismiss()
            }) { Text("Aggiungi") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annulla") } },
    )
}
