# YouTennis

App Android personale di Giordano Caroscio (Kotlin + Jetpack Compose), solo in verticale.

## Sezioni
- **Classifica**: classifica ufficiale ATP o WTA, dalla pagina ufficiale dentro una cornice (vista pulita attivabile).
- **Incontri**: risultati in corso e calendario ufficiali ATP/WTA, preferiti evidenziati, indicazione TV in chiaro o a pagamento.
- **Agenda**:
  - Partite (invito WhatsApp, mappa), Giocatori (dalla rubrica, chat WhatsApp), Luoghi (Google Maps), gruppo WhatsApp.
  - Corso: periodi con giorni, orario, maestro e date; spostamenti, assenze, annullamenti e recuperi delle singole lezioni.
  - Il mio percorso: 5 livelli con traguardi per colpo, ritmo, grafici, storia del corso e piano della settimana.
- **In alto**: ricarica, notifiche (promemoria, preferiti, guida TV), impostazioni (tema Erba / Terra rossa / Cemento, versione).

## Repository e compilazione (GitHub)
1. Crea un repository nuovo e vuoto solo per YouTennis.
2. Carica nella cartella principale TUTTO il contenuto di questo pacchetto (non la cartella che lo contiene).
3. Se la cartella nascosta `.github` non viene caricata, crea a mano il file `.github/workflows/build.yml` con il contenuto di `build.yml`.
4. Scheda **Actions** → esecuzione più recente con spunta verde → scarica **YouTennis-apk**.
5. La prima volta disinstalla la YouTennis vecchia; dalle volte successive l'aggiornamento si installa sopra
   (la chiave di firma fissa è `app/youtennis-debug.keystore`).
6. In Impostazioni → Versione vedi "1.N", dove N è il numero dell'esecuzione su GitHub.

## Note
- I dati dell'agenda e del percorso restano solo sul telefono.
- Carattere Inter: licenza SIL OFL (vedi LICENZA-FONT-INTER.txt).
- Livelli e traguardi del percorso sono indicativi, ispirati alle scale ITN (ITF) e NTRP (USTA).
