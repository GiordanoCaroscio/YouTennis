package com.giordanocaroscio.jordantennis.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.giordanocaroscio.jordantennis.data.Course
import com.giordanocaroscio.jordantennis.data.PathCatalog
import com.giordanocaroscio.jordantennis.data.PathLogic
import com.giordanocaroscio.jordantennis.ui.ChoicePill
import com.giordanocaroscio.jordantennis.ui.DarkCard
import com.giordanocaroscio.jordantennis.ui.MutedText
import com.giordanocaroscio.jordantennis.ui.ScreenTitle
import com.giordanocaroscio.jordantennis.ui.Segmented
import com.giordanocaroscio.jordantennis.ui.TennisViewModel
import com.giordanocaroscio.jordantennis.ui.theme.Ball
import com.giordanocaroscio.jordantennis.ui.theme.BallInk
import com.giordanocaroscio.jordantennis.ui.theme.BorderSoft
import com.giordanocaroscio.jordantennis.ui.theme.CardDark
import com.giordanocaroscio.jordantennis.ui.theme.FillSoft
import com.giordanocaroscio.jordantennis.ui.theme.Muted
import com.giordanocaroscio.jordantennis.ui.theme.TextMain
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.ceil

private val monthFmt = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ITALIAN)
private val dayFmt = DateTimeFormatter.ofPattern("d MMM", Locale.ITALIAN)

/** Livello da mostrare: quello indicato dal maestro, se c'è, altrimenti quello calcolato dai traguardi. */
private fun shownLevel(vm: TennisViewModel): Int =
    if (vm.coachLevel > 0) vm.coachLevel else PathLogic.reachedLevel(vm.pathStates).coerceAtLeast(1)

private fun levelName(n: Int) = PathCatalog.levels.firstOrNull { it.n == n }?.name ?: "Principiante"

/** Scheda in cima alla sezione Corso: livello, avanzamento e lezioni fatte. */
@Composable
fun PathSummaryCard(vm: TennisViewModel, courses: List<Course>, onOpen: () -> Unit) {
    val changes by vm.lessonChanges.collectAsStateWithLifecycle()
    val level = shownLevel(vm)
    val progress = PathLogic.progressInNext(vm.pathStates)
    val first = PathLogic.firstDay(courses, vm.pathStart)
    val months = first?.let { ChronoUnit.MONTHS.between(it, LocalDate.now()) } ?: 0
    val lessons = PathLogic.lessonsDone(courses, changes, vm.pathStart)
    Column(
        Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(14.dp)).background(CardDark)
            .border(1.5.dp, Ball.copy(alpha = 0.6f), RoundedCornerShape(14.dp)).clickable(onClick = onOpen)
            .padding(horizontal = 16.dp, vertical = 13.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("IL MIO PERCORSO", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text(levelName(level), color = TextMain, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            ProgressRing(progress, 54)
        }
        val parts = listOfNotNull(
            if (level < 5) "verso ${levelName(level + 1)}" else "livello massimo",
            first?.let { if (months > 0) "in corso da $months mesi" else "iniziato da poco" },
            if (lessons > 0) "circa $lessons lezioni" else null,
        )
        MutedText(parts.joinToString(" · "))
        Spacer(Modifier.height(8.dp))
        Text("Apri il percorso →", color = Ball, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ProgressRing(value: Float, sizeDp: Int) {
    Box(Modifier.size(sizeDp.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(sizeDp.dp)) {
            val st = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
            val inset = 3.dp.toPx()
            val s = androidx.compose.ui.geometry.Size(size.width - inset * 2, size.height - inset * 2)
            drawArc(Color(0x2EFFFFFF), 0f, 360f, false, topLeft = Offset(inset, inset), size = s, style = st)
            drawArc(Ball, -90f, 360f * value.coerceIn(0f, 1f), false, topLeft = Offset(inset, inset), size = s, style = st)
        }
        Text("${(value * 100).toInt()}%", color = TextMain, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun PathScreen(vm: TennisViewModel, contentPadding: PaddingValues, onBack: () -> Unit) {
    val courses by vm.courses.collectAsStateWithLifecycle()
    val changes by vm.lessonChanges.collectAsStateWithLifecycle()
    val states = vm.pathStates
    val reached = PathLogic.reachedLevel(states)
    val level = shownLevel(vm)
    var tab by rememberSaveable { mutableIntStateOf((reached + 1).coerceIn(1, 5)) }
    val first = PathLogic.firstDay(courses, vm.pathStart)
    val months = first?.let { ChronoUnit.MONTHS.between(it, LocalDate.now()) } ?: 0
    val lessons = PathLogic.lessonsDone(courses, changes, vm.pathStart)
    val acquired = states.values.count { it == 2 }
    val pace = PathLogic.pace(vm.pathDates, first)
    val missing = PathLogic.missingForNext(states)
    val areas = PathLogic.byArea(states)

    LazyColumn(Modifier.fillMaxSize(), contentPadding = contentPadding) {
        item { ScreenTitle("Il mio percorso", "Solo per te, i dati restano sul telefono", onBack = onBack) }

        // Livello e scala
        item {
            DarkCard {
                MutedText(if (vm.coachLevel > 0) "Livello indicato dal maestro" else "Livello attuale")
                Text(levelName(level), color = TextMain, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                MutedText(PathCatalog.levels[level - 1].scale)
                Spacer(Modifier.height(12.dp))
                LevelSteps(level)
                if (level < 5) {
                    Spacer(Modifier.height(12.dp))
                    Row {
                        Text("Verso ${levelName(level + 1)}", color = Muted, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Text("${(PathLogic.progressInNext(states) * 100).toInt()}%", color = Ball, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(4.dp))
                    Bar(PathLogic.progressInNext(states))
                }
                Spacer(Modifier.height(12.dp))
                MutedText("Il tuo maestro ti ha indicato un livello?")
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ChoicePill("Auto", vm.coachLevel == 0) { vm.updateCoachLevel(0) }
                    (1..5).forEach { n -> ChoicePill("$n", vm.coachLevel == n) { vm.updateCoachLevel(n) } }
                }
            }
        }

        // Numeri
        item {
            Row(Modifier.padding(vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Stat(if (first == null) "–" else "$months", "mesi di corso", Modifier.weight(1f))
                Stat(if (lessons == 0) "–" else "~$lessons", "lezioni", Modifier.weight(1f))
                Stat("$acquired/${PathCatalog.skills.size}", "traguardi", Modifier.weight(1f))
            }
        }

        // Ritmo e stima
        item {
            DarkCard {
                Text("Il tuo ritmo", color = TextMain, fontWeight = FontWeight.SemiBold)
                if (pace > 0f) {
                    Text("%.1f traguardi al mese".format(Locale.ITALIAN, pace), color = TextMain, modifier = Modifier.padding(top = 2.dp))
                    if (reached < 5 && missing > 0) {
                        val eta = ceil(missing / pace).toInt().coerceAtLeast(1)
                        Text(
                            "Con questo ritmo raggiungi ${levelName(reached + 1)} in circa $eta ${if (eta == 1) "mese" else "mesi"}.",
                            color = Ball, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                } else {
                    MutedText("Segna i traguardi che hai già acquisito qui sotto: l'app calcolerà il tuo ritmo.")
                }
            }
        }

        // Storia del corso
        item {
            SectionLabel("IL TUO CORSO NEL TEMPO")
            DarkCard {
                val periods = courses.sortedBy { it.startDay ?: Long.MAX_VALUE }
                if (periods.isEmpty()) {
                    MutedText("Aggiungi i periodi del tuo corso nella sezione Corso: giorni, maestro e date.")
                } else {
                    periods.forEachIndexed { i, c ->
                        val from = c.start()?.format(monthFmt) ?: "?"
                        val to = c.end()?.format(monthFmt) ?: "oggi"
                        val days = c.dayList().joinToString(", ") { DAY_SHORT[it - 1] }
                        Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(vertical = 4.dp)) {
                            Box(
                                Modifier.padding(top = 4.dp).size(10.dp).clip(CircleShape)
                                    .background(if (c.isActive()) Ball else BorderSoft),
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("$from – $to", color = TextMain, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                MutedText(
                                    listOfNotNull(
                                        "${c.dayList().size} ${if (c.dayList().size == 1) "giorno" else "giorni"}/settimana ($days)",
                                        "${c.durationMin} min",
                                        c.instructor.takeIf { it.isNotBlank() }?.let { "con $it" },
                                    ).joinToString(" · ")
                                )
                            }
                        }
                        if (i < periods.lastIndex) HorizontalDivider(color = FillSoft, modifier = Modifier.padding(vertical = 2.dp))
                    }
                    val active = courses.filter { it.isActive() }
                    if (active.isNotEmpty()) {
                        val perWeek = active.sumOf { it.dayList().size }
                        val coaches = active.map { it.instructor }.filter { it.isNotBlank() }.distinct()
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Ora: $perWeek ${if (perWeek == 1) "lezione" else "lezioni"} a settimana" +
                                if (coaches.isNotEmpty()) " con ${coaches.joinToString(" e ")}" else "",
                            color = Ball, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        // Colpo per colpo
        item {
            SectionLabel("COLPO PER COLPO")
            DarkCard {
                areas.forEach { (name, v) ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 5.dp)) {
                        Text(name, color = TextMain, fontSize = 13.sp, modifier = Modifier.width(104.dp))
                        Box(Modifier.weight(1f)) { Bar(v) }
                        Text("${(v * 100).toInt()}%", color = Muted, fontSize = 12.sp, modifier = Modifier.width(40.dp).padding(start = 6.dp))
                    }
                }
            }
        }

        // Grafico nel tempo
        item {
            val monthly = PathLogic.monthly(vm.pathDates, first)
            if (monthly.size >= 2) {
                SectionLabel("TRAGUARDI NEL TEMPO")
                DarkCard {
                    LineChart(monthly.map { it.second })
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                        MutedText(monthly.first().first.atDay(1).format(monthFmt))
                        Spacer(Modifier.weight(1f))
                        MutedText(monthly.last().first.atDay(1).format(monthFmt))
                    }
                }
            }
        }

        // Traguardi per livello
        item {
            SectionLabel("TRAGUARDI")
            Segmented((1..5).map { "$it" }, "$tab") { tab = it.toInt() }
            Spacer(Modifier.height(6.dp))
            val lv = PathCatalog.levels[tab - 1]
            DarkCard {
                Text(lv.name, color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                MutedText(lv.description)
                Spacer(Modifier.height(4.dp))
                PathCatalog.skills.filter { it.level == tab }.forEach { sk ->
                    val st = states[sk.id] ?: 0
                    Row(
                        Modifier.fillMaxWidth().clickable { vm.cycleSkill(sk.id) }.padding(vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SkillDot(st)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(sk.title, color = TextMain, fontSize = 14.sp)
                            val sub = when (st) {
                                2 -> "${sk.area} · acquisito" + (vm.pathDateById[sk.id]?.let { " il ${it.format(dayFmt)}" } ?: "")
                                1 -> "${sk.area} · ci sto lavorando"
                                else -> sk.area
                            }
                            MutedText(sub)
                        }
                    }
                }
                MutedText("Tocca un traguardo: da imparare → ci sto lavorando → acquisito.")
            }
        }

        // Piano della settimana
        item {
            SectionLabel("PIANO DELLA SETTIMANA")
            val weakest = areas.sortedBy { it.second }.take(2).map { it.first }
            val perWeek = courses.filter { it.isActive() }.sumOf { it.dayList().size }
            DarkCard {
                PlanLine("Al corso", "chiedi ai maestri di lavorare su ${weakest.joinToString(" e ") { it.lowercase() }}, i tuoi colpi più indietro.")
                if (perWeek < 3) PlanLine("Una partita con gli amici", "gioca punti veri, meglio in doppio: si impara giocando. Fissala dall'Agenda.")
                PlanLine("10 minuti in più", PathLogic.drill[weakest.firstOrNull()] ?: "")
                PlanLine("Prima di giocare", "5 minuti di riscaldamento: spalle, polsi e gambe. A ogni età evita gli infortuni.")
            }
            Spacer(Modifier.height(4.dp))
            MutedText("Livelli e traguardi sono indicativi, ispirati alle scale ufficiali ITN (ITF) e NTRP (USTA). La valutazione vera è quella dei tuoi maestri.")
        }
    }
}

@Composable
private fun SectionLabel(text: String) = Text(
    text, color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp,
    modifier = Modifier.padding(start = 4.dp, top = 14.dp, bottom = 4.dp),
)

@Composable
private fun Stat(value: String, label: String, modifier: Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(12.dp)).background(CardDark).padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, color = Ball, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun Bar(value: Float) {
    Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(FillSoft)) {
        Box(Modifier.fillMaxWidth(value.coerceIn(0f, 1f)).height(8.dp).clip(RoundedCornerShape(4.dp)).background(Ball))
    }
}

@Composable
private fun LevelSteps(level: Int) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            (1..5).forEach { n ->
                val done = n < level
                val cur = n == level
                Box(
                    Modifier.size(26.dp).clip(CircleShape)
                        .background(if (done) Ball else Color.Transparent)
                        .border(2.dp, if (done || cur) Ball else BorderSoft, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (done) Icon(Icons.Filled.Check, null, tint = BallInk, modifier = Modifier.size(15.dp))
                    else Text("$n", color = if (cur) Ball else Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                if (n < 5) Box(Modifier.weight(1f).height(2.dp).background(if (n < level) Ball else BorderSoft))
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
            listOf("Princ.", "Base", "Interm.", "Avanz.", "Esperto").forEachIndexed { i, l ->
                Text(
                    l, color = if (i + 1 == level) Ball else Muted, fontSize = 10.sp,
                    fontWeight = if (i + 1 == level) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.weight(1f),
                    textAlign = when (i) { 0 -> androidx.compose.ui.text.style.TextAlign.Start; 4 -> androidx.compose.ui.text.style.TextAlign.End; else -> androidx.compose.ui.text.style.TextAlign.Center },
                )
            }
        }
    }
}

@Composable
private fun SkillDot(state: Int) {
    Box(
        Modifier.size(22.dp).clip(CircleShape)
            .background(if (state == 2) Ball else Color.Transparent)
            .border(2.dp, if (state > 0) Ball else BorderSoft, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        when (state) {
            2 -> Icon(Icons.Filled.Check, null, tint = BallInk, modifier = Modifier.size(14.dp))
            1 -> Box(Modifier.size(10.dp).clip(CircleShape).background(Ball))
        }
    }
}

@Composable
private fun PlanLine(title: String, text: String) {
    if (text.isBlank()) return
    Row(Modifier.padding(vertical = 5.dp)) {
        Box(Modifier.padding(top = 6.dp).size(6.dp).clip(CircleShape).background(Ball))
        Spacer(Modifier.width(10.dp))
        Text(
            androidx.compose.ui.text.buildAnnotatedString {
                pushStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.SemiBold, color = TextMain))
                append(title); pop()
                append(" · $text")
            },
            color = Muted, fontSize = 13.sp,
        )
    }
}

@Composable
private fun LineChart(values: List<Int>) {
    val max = (values.maxOrNull() ?: 1).coerceAtLeast(1)
    Canvas(Modifier.fillMaxWidth().height(110.dp)) {
        val w = size.width
        val h = size.height
        listOf(0f, 0.5f, 1f).forEach { f ->
            drawLine(Color(0x1FFFFFFF), Offset(0f, h * f), Offset(w, h * f), strokeWidth = 1.dp.toPx())
        }
        val step = if (values.size > 1) w / (values.size - 1) else w
        val pts = values.mapIndexed { i, v -> Offset(i * step, h - h * v / max) }
        val area = Path().apply {
            moveTo(pts.first().x, h); pts.forEach { lineTo(it.x, it.y) }; lineTo(pts.last().x, h); close()
        }
        drawPath(area, Ball.copy(alpha = 0.15f))
        val line = Path().apply { moveTo(pts.first().x, pts.first().y); pts.drop(1).forEach { lineTo(it.x, it.y) } }
        drawPath(line, Ball, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
        drawCircle(Ball, 4.dp.toPx(), pts.last())
    }
}
