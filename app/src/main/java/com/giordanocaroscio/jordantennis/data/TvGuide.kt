package com.giordanocaroscio.jordantennis.data

/**
 * Dove vedere il tennis in Italia, torneo per torneo.
 * Guida aggiornata a dicembre 2026: i diritti cambiano, va ricontrollata ogni stagione.
 */
enum class Access(val label: String) { FREE("In chiaro"), MIXED("In parte in chiaro"), PAY("A pagamento") }

data class TvEntry(
    val name: String,
    val keys: List<String>,      // parole cercate nell'indirizzo o nel titolo della pagina ufficiale
    val access: Access,
    val channels: String,
    val note: String = "",
)

object TvGuide {
    const val UPDATED = "dicembre 2026"

    val entries = listOf(
        TvEntry("Australian Open", listOf("australian-open", "australian open"), Access.PAY,
            "Eurosport (discovery+, HBO Max, DAZN, TIMVISION, Prime Video Channels)",
            "Nel 2026 semifinale e finale con italiani anche in chiaro su Nove, per scelta di Discovery."),
        TvEntry("Roland Garros", listOf("roland-garros", "roland garros"), Access.PAY,
            "Eurosport (discovery+, HBO Max, DAZN, TIMVISION, Prime Video Channels)",
            "Partite con italiani in finale trasmesse anche su Nove negli ultimi anni."),
        TvEntry("Wimbledon", listOf("wimbledon"), Access.PAY, "Sky Sport e NOW", "Esclusiva Sky fino al 2030."),
        TvEntry("US Open", listOf("us-open", "us open"), Access.MIXED, "SuperTennis (in chiaro), Sky Sport e NOW"),
        TvEntry("Internazionali d'Italia (Roma)", listOf("rome", "roma", "internazionali"), Access.MIXED,
            "Sky Sport e NOW; maschile: una partita al giorno su TV8; femminile: SuperTennis"),
        TvEntry("ATP Finals (Torino)", listOf("nitto-atp-finals", "atp-finals", "atp finals"), Access.MIXED,
            "Sky Sport e NOW; alcune partite in chiaro su Mediaset"),
        TvEntry("Coppa Davis e BJK Cup", listOf("davis", "billie-jean-king", "bjk"), Access.FREE, "SuperTennis"),
        TvEntry("Challenger", listOf("challenger"), Access.PAY, "DAZN"),
        TvEntry("Circuito ATP e WTA (Masters 1000, 1000, 500, 250, Finals WTA)", emptyList(), Access.PAY,
            "Sky Sport e NOW", "Diritti Sky fino al 2028."),
    )

    /** Il torneo riconosciuto dall'indirizzo o dal titolo della pagina; altrimenti il circuito ATP/WTA. */
    fun match(urlOrTitle: String?): TvEntry {
        val s = urlOrTitle?.lowercase().orEmpty()
        return entries.firstOrNull { e -> e.keys.any { s.contains(it) } } ?: entries.last()
    }
}
