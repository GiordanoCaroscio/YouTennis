# YouTennis

App Android personale (Kotlin + Jetpack Compose), solo in verticale. Stile sobrio: marrone terra scuro, crema e dettagli color terra rossa.

## Schermate
- **Classifica**: classifica ufficiale ATP o WTA, mostrata dal sito ufficiale dentro una cornice.
- **Incontri**: risultati e tabelloni ufficiali ATP o WTA, dal sito ufficiale dentro una cornice.
- **Agenda**: partite, **corso/allenamenti settimanali** (giorni, orario, durata, luogo, maestro, promemoria prima di ogni lezione), le nostre partite, i giocatori e i luoghi. Questi dati restano solo sul telefono.
  - Giocatori dalla rubrica, chat WhatsApp con un tocco, inviti alle partite pronti da inviare, gruppo WhatsApp del tennis collegato con il link d'invito.
- **Mappe**: ogni luogo e ogni partita hanno il pulsante che apre l'indirizzo in Google Maps.
- **Notifiche** (campanella in alto): promemoria delle partite con anticipo a scelta, giocatori preferiti evidenziati in Incontri, guida TV "in chiaro / a pagamento" per torneo (aggiornata a dicembre 2026).
- **Intestazione**: logo con la Y a forma di racchetta e nome "YouTennis"; icone per ricaricare, notifiche e informazioni (autore Giordano Caroscio, versione, descrizione).

## Compilare con GitHub (senza Android Studio)
1. Carica tutti i file nel repository, compresa la cartella nascosta `.github`.
2. Apri la scheda **Actions**: la compilazione "Compila APK" parte da sola a ogni caricamento (oppure premi "Run workflow").
3. A compilazione finita (spunta verde) apri l'esecuzione e scarica **YouTennis-apk**: dentro c'è l'APK da installare sul telefono.
4. Se c'è una X rossa, apri il passaggio fallito e copia l'errore.

## Come aprirla in Android Studio
1. Apri la cartella in Android Studio (File → Open) e attendi la sincronizzazione di Gradle.
2. Collega il telefono con il debug USB attivo e premi Run.

## Requisiti già impostati per un futuro Play Store
- targetSdk 36 (Android 16), minSdk 26.
- Nessun dato personale inviato fuori dal telefono; nessuna chiave o iscrizione necessaria.
- Classifica e Incontri mostrano i siti ufficiali (atptour.com, wtatennis.com) così come sono; i link esterni si aprono nel browser.
- Per pubblicare servirà: privacy policy, modulo Sicurezza dei dati e test chiuso (12 tester per 14 giorni se l'account sviluppatore è personale e nuovo).
