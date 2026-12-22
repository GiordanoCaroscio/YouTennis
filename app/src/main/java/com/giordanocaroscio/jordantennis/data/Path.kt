package com.giordanocaroscio.jordantennis.data

import android.content.Context
import java.time.LocalDate
import java.time.YearMonth

/**
 * Percorso di crescita personale: 5 livelli, ognuno con i suoi traguardi per colpo.
 * Ispirato alle scale ufficiali ITN (ITF) e NTRP (USTA): è un'indicazione per motivarsi,
 * non una valutazione ufficiale (quella spetta al maestro).
 */
data class PathLevel(val n: Int, val name: String, val scale: String, val description: String)

data class Skill(val id: String, val level: Int, val area: String, val title: String)

object PathCatalog {
    val levels = listOf(
        PathLevel(1, "Principiante", "NTRP 1.5–2.0 · ITN 10–9", "Metti la palla in gioco e impari i movimenti base."),
        PathLevel(2, "Base", "NTRP 2.5 · ITN 8", "Sostieni scambi lenti e servi con il movimento completo."),
        PathLevel(3, "Intermedio", "NTRP 3.0–3.5 · ITN 7–6", "Colpi con direzione, prime volée e colpi speciali."),
        PathLevel(4, "Avanzato", "NTRP 4.0 · ITN 5", "Profondità e controllo, rotazioni, gioco a rete."),
        PathLevel(5, "Esperto", "NTRP 4.5+ · ITN 4–1", "Varietà, servizio come arma e tattica."),
    )

    val areas = listOf("Dritto", "Rovescio", "Servizio", "Risposta", "Volée", "Colpi speciali", "Movimento", "Tattica")

    val skills = listOf(
        // 1 · Principiante
        Skill("p_grip", 1, "Dritto", "Impugnatura corretta e dritto di base"),
        Skill("p_fh", 1, "Dritto", "Dritto: mandare la palla di là a ritmo lento"),
        Skill("p_bh", 1, "Rovescio", "Rovescio: colpire senza girarci intorno"),
        Skill("p_srv", 1, "Servizio", "Servizio semplice dentro il quadrato"),
        Skill("p_move", 1, "Movimento", "Posizione di attesa e piccolo saltello (split step)"),
        Skill("p_rules", 1, "Tattica", "Regole e punteggio"),
        // 2 · Base
        Skill("b_fh", 2, "Dritto", "Dritto costante a ritmo medio"),
        Skill("b_bh", 2, "Rovescio", "Rovescio affidabile negli scambi"),
        Skill("b_srv", 2, "Servizio", "Servizio con movimento completo e lancio stabile"),
        Skill("b_ret", 2, "Risposta", "Risposta ai servizi lenti"),
        Skill("b_vol", 2, "Volée", "Volée di dritto a rete"),
        Skill("b_rally", 2, "Movimento", "Scambio da fondo di 6–8 colpi"),
        Skill("b_dbl", 2, "Tattica", "Posizioni base nel doppio"),
        // 3 · Intermedio
        Skill("i_fh", 3, "Dritto", "Dritto con direzione: incrociato e lungolinea"),
        Skill("i_bh", 3, "Rovescio", "Rovescio con direzione e controllo"),
        Skill("i_srv", 3, "Servizio", "Primo servizio con potenza, secondo sicuro"),
        Skill("i_ret", 3, "Risposta", "Risposta con direzione su servizi medi"),
        Skill("i_vol", 3, "Volée", "Volée di rovescio"),
        Skill("i_lob", 3, "Colpi speciali", "Pallonetto su palle moderate"),
        Skill("i_smash", 3, "Colpi speciali", "Smash su palle facili"),
        Skill("i_cover", 3, "Movimento", "Copertura del campo e recupero al centro"),
        // 4 · Avanzato
        Skill("a_fh", 4, "Dritto", "Dritto profondo e costante, con rotazione"),
        Skill("a_bh", 4, "Rovescio", "Rovescio profondo, anche in slice"),
        Skill("a_srv", 4, "Servizio", "Servizio piazzato con effetto (slice o kick)"),
        Skill("a_ret", 4, "Risposta", "Risposta solida ai servizi veloci"),
        Skill("a_app", 4, "Volée", "Attacco e chiusura a rete"),
        Skill("a_low", 4, "Volée", "Volée basse e larghe su entrambi i lati"),
        Skill("a_dbl", 4, "Tattica", "Gioco di squadra e intercetti nel doppio"),
        // 5 · Esperto
        Skill("e_spin", 5, "Dritto", "Variare rotazioni e ritmo da entrambi i lati"),
        Skill("e_bh", 5, "Rovescio", "Rovescio d'attacco e passanti"),
        Skill("e_srv", 5, "Servizio", "Servizio come arma: punti diretti"),
        Skill("e_vol", 5, "Volée", "Demi-volée e volée in sequenza"),
        Skill("e_drop", 5, "Colpi speciali", "Palla corta e smash in salto"),
        Skill("e_tactic", 5, "Tattica", "Costruire il punto e adattarsi all'avversario"),
        Skill("e_mental", 5, "Movimento", "Gioco solido sotto pressione"),
    )
}

/** Stato di un traguardo: 0 da imparare, 1 ci sto lavorando, 2 acquisito. */
class PathStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("percorso", Context.MODE_PRIVATE)

    fun state(id: String): Int = prefs.getInt("s_$id", 0)
    fun acquiredOn(id: String): LocalDate? = prefs.getLong("d_$id", -1).takeIf { it >= 0 }?.let { LocalDate.ofEpochDay(it) }

    fun setState(id: String, s: Int) {
        prefs.edit().putInt("s_$id", s).apply {
            if (s == 2) putLong("d_$id", LocalDate.now().toEpochDay()) else remove("d_$id")
        }.apply()
    }

    var startDate: LocalDate?
        get() = prefs.getLong("start", -1).takeIf { it >= 0 }?.let { LocalDate.ofEpochDay(it) }
        set(v) = prefs.edit().apply { if (v == null) remove("start") else putLong("start", v.toEpochDay()) }.apply()

    /** Livello indicato dal maestro (0 = non indicato). */
    var coachLevel: Int
        get() = prefs.getInt("coach_level", 0)
        set(v) = prefs.edit().putInt("coach_level", v).apply()
}

object PathLogic {
    /** Livello raggiunto: l'ultimo livello con almeno l'80% dei traguardi acquisiti, partendo dal primo. */
    fun reachedLevel(states: Map<String, Int>): Int {
        var reached = 0
        for (lv in PathCatalog.levels) {
            val list = PathCatalog.skills.filter { it.level == lv.n }
            val done = list.count { states[it.id] == 2 }
            if (list.isNotEmpty() && done * 5 >= list.size * 4) reached = lv.n else break
        }
        return reached
    }

    /** Avanzamento (0..1) nel livello successivo a quello raggiunto. */
    fun progressInNext(states: Map<String, Int>): Float {
        val next = reachedLevel(states) + 1
        val list = PathCatalog.skills.filter { it.level == next }
        if (list.isEmpty()) return 1f
        return list.sumOf { (states[it.id] ?: 0).toDouble() / 2.0 }.toFloat() / list.size
    }

    /** Percentuale per colpo (acquisito = 1, ci sto lavorando = 0,5). */
    fun byArea(states: Map<String, Int>): List<Pair<String, Float>> = PathCatalog.areas.map { a ->
        val list = PathCatalog.skills.filter { it.area == a }
        a to if (list.isEmpty()) 0f else list.sumOf { (states[it.id] ?: 0).toDouble() / 2.0 }.toFloat() / list.size
    }

    /** Traguardi acquisiti cumulati, mese per mese (per il grafico). */
    fun monthly(dates: List<LocalDate>, start: LocalDate?): List<Pair<YearMonth, Int>> {
        val first = listOfNotNull(start, dates.minOrNull()).minOrNull() ?: return emptyList()
        val from = YearMonth.from(first)
        val to = YearMonth.now()
        val out = mutableListOf<Pair<YearMonth, Int>>()
        var m = from
        while (!m.isAfter(to)) {
            val end = m.atEndOfMonth()
            out += m to dates.count { !it.isAfter(end) }
            m = m.plusMonths(1)
        }
        return out.takeLast(12)
    }

    /** Lezioni fatte su tutti i periodi, contando spostamenti, assenze, annullamenti e recuperi. */
    fun lessonsDone(courses: List<Course>, changes: List<LessonChange>, fallbackStart: LocalDate?): Int =
        courses.sumOf { Lessons.done(it, changes, fallbackStart) }

    /** Inizio del percorso: il primo periodo del corso, oppure la data indicata a mano. */
    fun firstDay(courses: List<Course>, fallbackStart: LocalDate?): LocalDate? =
        (courses.mapNotNull { it.start() } + listOfNotNull(fallbackStart)).minOrNull()

    /** Traguardi acquisiti al mese (ultimi 3 mesi, altrimenti media dall'inizio). */
    fun pace(dates: List<LocalDate>, start: LocalDate?): Float {
        val now = LocalDate.now()
        val recent = dates.count { it.isAfter(now.minusMonths(3)) }
        if (recent > 0) return recent / 3f
        val first = listOfNotNull(start, dates.minOrNull()).minOrNull() ?: return 0f
        val months = java.time.temporal.ChronoUnit.MONTHS.between(first, now).coerceAtLeast(1)
        return dates.size.toFloat() / months
    }

    /** Traguardi che mancano per superare il livello successivo (80%). */
    fun missingForNext(states: Map<String, Int>): Int {
        val next = reachedLevel(states) + 1
        val list = PathCatalog.skills.filter { it.level == next }
        if (list.isEmpty()) return 0
        val need = (list.size * 4 + 4) / 5
        return (need - list.count { states[it.id] == 2 }).coerceAtLeast(0)
    }

    /** Un esercizio veloce per ogni colpo, pensato per chi ha poco tempo. */
    val drill = mapOf(
        "Dritto" to "30 dritti incrociati con un amico o al muro, cercando la profondità",
        "Rovescio" to "10 minuti di scambio solo di rovescio",
        "Servizio" to "20 servizi prima di giocare, puntando a un secondo sicuro",
        "Risposta" to "Fatti servire 20 palle e rispondi in diagonale",
        "Volée" to "5 minuti di volée botta e risposta a rete",
        "Colpi speciali" to "10 pallonetti e 10 smash a fine allenamento",
        "Movimento" to "5 minuti di saltello (split step) e recupero al centro",
        "Tattica" to "In partita prova una sola idea alla volta, per esempio attaccare sul rovescio",
    )
}
