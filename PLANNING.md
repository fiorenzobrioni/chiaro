# PLANNING.md — Chiaro

Il registro del lavoro: **ogni decisione e ogni deviazione si annotano con il motivo**
(regola della serie). Il perimetro del prodotto sta in `VISION.md`, il sistema di design in
`DESIGN.md`, la storia del core in `UPSTREAM.md`.

Quel che **non** si annota, dal 21 set 2026 su richiesta del committente: le valutazioni
finite con «non si fa niente». Una strada scartata prima di imboccarla non è una deviazione
dal piano, è la conversazione che ha portato a non deviare, e resta dove è nata. Un file che
cresce di chiacchiere smette di essere un piano e diventa un archivio in cui il piano non si
trova più.

## Come è fatto (21 ott 2026)

- **Questo file** è il piano vivo: lo stato, quel che è aperto, e il registro del periodo
  corrente. Le nuove decisioni si scrivono **in coda al registro**, una sezione `##` per
  intervento, con la data e chi l'ha chiesto, come sempre.
- **`docs/planning/NN-<periodo>.md`** sono i periodi chiusi del registro, dalla Fase 0 in poi,
  **congelati**: non si modificano. Una decisione che ne cambia una vecchia si scrive qui, con
  il rimando a quella che cambia (file e titolo).
- **`docs/planning/README.md`** è l'indice di ogni titolo `##` e `###` dell'archivio, con la
  riga: un rimando per nome nel codice («PLANNING, Fase 11», «I dati nuovi a schermo») che non
  è in questo file si trova lì. È scritto da `python tools/planning_index.py`, mai a mano, e
  cambia solo quando si archivia.
- **Si archivia** quando il registro qui sotto passa le ~1 000 righe, o a una release, la
  prima delle due: il registro diventa il file d'archivio successivo (la stessa testata dei
  precedenti), qui resta un registro vuoto con la sua data d'inizio, «Aperto» si rilegge, e si
  rilancia lo script dell'indice.
- **Le misure** (committente, 7 dic 2026; archivio 20, «La frase sulla riga di oggi e la riga della sera
  dell'hero»):
  - **quando si fanno**: solo quando un cambio afferma qualcosa di nuovo sul tempo (uno stato, una
    soglia, una combinazione di modelli, una parola con il suo quando), mai per un cambio di
    presentazione;
  - **con che dati**: prima quel che c'è già, cioè gli archivi in `tools/measurements` e le misure
    scritte nel registro, nell'archivio o nella storia del ramo;
  - **quanto grandi**: la domanda che decide e solo quella, un periodo se uno basta, il costo in
    chiamate e minuti scritto prima di lanciare. Una misura grande si propone al committente, non si
    lancia.

## Stato

- **Rilasciata**: 2.1.0 (15 dic 2026, `v2.1.0`; archivio 23, «La 2.1.0»), dopo la 2.0.0 (2 nov
  2026, `v2.0.0`; archivio 10, «La 2.0.0») e la 1.1.0 (1 ott 2026, `v1.1.0`). Quel che entra dopo
  sta nella sezione `[Unreleased]` del `CHANGELOG.md`.
- **Chiusa il 29 ott 2026**: **Fase 15**, la schermata Avvisi dopo la revisione (dal 28 ott 2026): dodici step,
  uno per chat, in ordine di urgenza (quel che mente, poi il rumore, poi le migliorie, poi il valore
  nuovo); la revisione, le decisioni, le regole comuni e la descrizione di ogni step sono in
  `docs/planning/08-ottobre-27-28.md`, «Fase 15 — La schermata Avvisi: la revisione e i passi»;
  gli step, chiusi tutti e dodici, sono in `docs/planning/09-ottobre-28-29.md`. La rilettura
  dei dodici (archivio 10, «La Fase 15 riletta», 29 ott 2026) ha lasciato due step di coda, 15.13 e
  15.14, chiusi lo stesso giorno (archivio 10, «15.13» e «15.14»).
- **Chiusa il 12 nov 2026**: **Fase 16**, la schermata Cielo come Oggi e il cielo da esplorare (dal
  10 nov 2026): undici step, uno per chat (16.1–16.2 la pagina, 16.3–16.5 il motore e il dato,
  16.6–16.10 l'esploratore, 16.11 la chiusura con la rilettura; la coda che la rilettura aveva
  lasciato e i gradi a schermo sono chiusi lo stesso giorno, archivio 14, «La coda della Fase 16,
  i gradi, e le prove del 16.11»). La revisione, le tavole approvate, le decisioni, le regole comuni e la
  descrizione di ogni step sono in `docs/planning/11-novembre-2-10.md`, «Fase 16 — Cielo: la pagina
  come Oggi e il cielo da esplorare», con i primi due step chiusi (16.1, 16.2); gli step dal 16.3
  al 16.7 sono in `docs/planning/12-novembre-10-11.md`, quelli dal 16.8 al 16.10 in
  `docs/planning/13-novembre-12.md`; la chiusura (16.11) e la coda in
  `docs/planning/14-novembre-12-16.md`.
- **Chiusa il 16 nov 2026**: **Fase 14**, il motore contro i motori premium (dal 27 ott 2026): tredici step, uno per chat; i primi quattro (14.1–14.3 con la scadenza del 30 novembre, la visibilità ICON che sparisce; 14.4 la misura di ICON-2I, che ha detto no), il 14.6 (il caldo), il 14.7 (il vento), il 14.8 (la quota neve), il 14.9 (le unità), il 14.10 (la concordanza dei modelli, che ha detto no) e il 14.13 (le icone, prima dell'inverno) sono chiusi; 14.5 e 14.11 non esistono. La revisione, le decisioni, le regole comuni e la descrizione di ogni step sono in `docs/planning/07-ottobre-22-27.md`, «Fase 14 — Il motore contro i motori premium»; gli step chiusi dal 27 ott 2026 e l'attesa di 14.12 sono in `docs/planning/08-ottobre-27-28.md`; il 14.12, l'unico rimasto, è uscito dalla fase il 16 nov 2026 senza essere fatto, ed è in «Da decidere: se e quando» (archivio 14, «Gadgetbridge e gli avvisi fuori dall'Italia escono dalle fasi attive»).
- **Chiusa il 19 nov 2026**: **Fase 17**, il motore dopo la review esterna (aperta lo stesso giorno, sul ramo `fase-17`, un commit per step): 17.1 (due testi che si contraddicono), 17.4 (la CAPE nel report e il temporale possibile del giorno), 17.5 (il temporale possibile a schermo), 17.6 (i rovesci dalla CAPE e dalla forma) e 17.8 (la chiusura); 17.2, 17.3 e 17.7 sono usciti dalla fase. Nell'archivio 16 (`docs/planning/16-novembre-17-19.md`): «Fase 17 — Il motore dopo la review esterna» (la review, le misure, le regole comuni, gli step), poi «La Fase 17 riordinata» e «La Fase 17 accorciata», che valgono, l'ultima per prima, dove non concordano; la chiusura in «17.8». Restano due prove dal vivo d'estate, il temporale possibile e i rovesci.
- **Chiusa il 23 nov 2026**: **Fase 18**, più modelli nei numeri e nel cielo (dal 22 nov 2026, sul ramo `claude/chiaro-forecast-engine-review-xg6n57`, PR #189): 18.1 (la misura e la regola dei numeri), 18.3 (il cielo dei tre modelli, entrato), 18.4 (la registrazione del README) e 18.6 (la chiusura); 18.2 (la temperatura dal secondo giorno) non è entrato, 18.5 è caduto con lui. Nello stesso periodo, chiesti dal committente: la verifica di testo e grafica, la riga di oggi come resto della giornata, la tinta del cielo dalla luce, il pareggio al più leggero, «Cosa è cambiato» tolta. Tutto nell'archivio 17 (`docs/planning/17-novembre-19-23.md`): «Fase 18 — Più modelli nei numeri e nel cielo: i passi» e le sezioni che la seguono, fino a «18.6».
- **Nessuna fase attiva** dal 19 al 22 nov 2026, a Fase 17 chiusa, e prima dal 16 al 19 nov 2026: quel che resta in «Aperto» sono una prova sul telefono, una misura che aspetta l'inverno e, dal 17 nov 2026, la nebbia dei due modelli da vedere dal vivo dopo il 30 novembre. Dal 17 nov 2026 anche le caselle della review del motore: due prove dal vivo e «Velato», fatto lo stesso giorno (archivio 16, ««Velato»: fatto») con la sua prova dal vivo; il temporale dedotto fuori dalla famiglia ICON, che era fra le cose «Da decidere: se e quando», è stato fatto dalla Fase 17. Il registro dal 17 al 19 nov 2026 è in `docs/planning/16-novembre-17-19.md` (la sonda, «Velato», le stelle cadenti, la nebbia vista dal vivo, la Fase 17 intera), quello dal 16 al 17 nov 2026 in `docs/planning/15-novembre-16-17.md` (la nebbia dei due modelli, la review del motore, il passo di «Velato»), quello fino al 16 nov 2026 in `docs/planning/14-novembre-12-16.md`.
- **Chiusa il 2 dic 2026**: **Fase 19**, la brina del mattino (dal 1 dic 2026, sul ramo
  `claude/youthful-hypatia-xd344l`, PR #195): 19.1 la misura, 19.2 la regola (k = 6, sulla
  copertura dei tre modelli), 19.3 le frasi, 19.4 il vetro della «Finestra» (tolto il 2 dic 2026,
  «La brina senza disegno, generica e in fondo alla scala»), 19.5 la chiusura.
  Nasce dalla valutazione del widget «Parabrezza», che non si fa. Tutto nell'archivio 18
  (`docs/planning/18-novembre-23-dicembre-2.md`), da «Il parabrezza no, la brina sì: la Fase 19»
  a «19.5 — La chiusura della Fase 19». Resta una prova dal vivo.
- **Chiusa il 4 dic 2026**: **Fase 20**, i livelli dell'Aeronautica Militare accanto all'allerta
  della Protezione Civile (sul ramo `claude/aeronautica-avvisi-4dic`, PR #197): il feed italiano di
  MeteoAlarm, che il 9 set 2026 si era deciso di non leggere, si legge, come seconda voce e mai
  come allerta. 20.1 la fonte, il modello e la riga su Oggi; 20.2 Avvisi che dice anche
  l'assenza; 20.3 la notifica e il gradino nella frase; 20.4 i widget; 20.5 la sonda e la
  registrazione; 20.6 la chiusura, con le condizioni di MeteoAlarm. Tutto nell'archivio 19
  (`docs/planning/19-dicembre-2-4.md`), da «Fase 20 — I livelli dell'Aeronautica Militare: la
  decisione del 9 settembre cambia» a «20.6 — La chiusura della Fase 20». Resta la prova sul telefono
  del 20.6 (le altre segnate fatte dal committente il 4 dic 2026); la misura del 20.5 non si fa (archivio 20, «I livelli dell'Aeronautica così come sono»).
- **Dal 7 al 10 dic 2026**, senza una fase: le notifiche che restano vere e se ne vanno da sole, il nome della località e il numero sulle card, la frase del mattino con il picco del giorno che la divide, e la review di gelo e brina nella frase (PR #213). Tutto nell'archivio 21 (`docs/planning/21-dicembre-7-10.md`), da «La notifica dell'Aeronautica parla da adesso» a «Le due scelte lasciate al committente: sempre «brina stanotte», e il cambio dopo la brina». Restano le prove sul telefono del 10 dic 2026.
- **Dal 10 al 12 dic 2026**, senza una fase: l'ambiente di compilazione al livello del giorno (Gradle 9.8, AGP 9.5, Kotlin 2.4, le librerie, Robolectric e targetSdk 37), Material 3 1.5, le icone di Chiaro al posto della famiglia di prima (PR #225), «A colpo d'occhio» di una riga, e «Gelo stamattina» (PR #226). Tutto nell'archivio 22 (`docs/planning/22-dicembre-10-12.md`), da «La CI che cade e passa al rilancio» a «Gelo stamattina: «adesso» è il numero dell'hero». Restano le prove sul telefono di quei giorni e la causa del crash nativo dei test di debug.
- **Da decidere: se e quando** (dal 16 nov 2026). Non è una fase attiva e non è lavoro da fare: sono le funzioni che il committente non ha ancora deciso se fare, tutte o alcune, né quando. Stanno in fondo ad «Aperto», sotto il loro titolo; nessuna si comincia senza il suo via, e una che parte torna fra le caselle con la sua fase o il suo step.

## Aperto

Quel che resta da fare o da decidere, in un posto solo: una casella si apre qui, con il rimando
alla sezione del registro da cui nasce, e si chiude qui, con quella che la chiude.

- [ ] **Il cielo d'inverno contro il satellite.** La regola 6 è misurata su ottobre soltanto:
  l'archivio del satellite di Open-Meteo parte da febbraio 2026. Rilanciare
  `tools/measure_against_metar.py` su dicembre–gennaio 2026-27 e rileggere STATES §11 (archivio 07,
  «Il motore dopo la revisione», 26 ott 2026).
- [x] **L'icona nuova sul telefono** (archivio 11, «L'icona nuova: l'ora blu», 9 nov 2026): l'icona
  nella maschera del telefono, l'icona a tema, l'icona piccola delle notifiche alla sua misura.
  Fatto dal committente il 9 nov 2026 (archivio 11, «Le icone nuove provate sul telefono»).
- [x] **Le icone nuove del Cielo sul telefono** (archivio 11, «Le icone del Cielo, rilette tutte», 9 nov
  2026): la lista del Cielo e il catalogo nelle due famiglie d'icone e nei due temi, e la
  finestra; la luce zodiacale soprattutto, la piu' debole delle sei. Fatto dal committente il
  9 nov 2026, la luce zodiacale compresa (archivio 11, «Le icone nuove provate sul telefono»).
- [x] **«A colpo d'occhio» come «In parole», sul telefono** (archivio 14, «"A colpo d'occhio" con il
  layout di "In parole"», 15 nov 2026): il 4×1 accanto a «In parole» sul launcher del
  committente, il nome lungo intero, l'icona alla misura del numero; il 2×1 e il 3×1; la scheda
  delle ore a 4×2; un giorno con l'allerta (il chip al bordo opposto) e uno con i dati vecchi.
  Fatto: provato dal committente sul telefono il 16 nov 2026 (archivio 14, «Le prove sul telefono del 16 nov 2026»).
- [x] **La revisione di Oggi e del cielo sul telefono** (archivio 11, «Oggi e il motore del cielo: la
  revisione da app premium», 9 nov 2026). Quel che un container non può dire: **la cifra della
  GPU** con il cielo peggiore salito da 25 a 28 campioni (`adb shell dumpsys gfxinfo`, sotto 3 ms
  a frame su un telefono della classe del Pixel 6a, DESIGN §3.5; se non tiene, i raggi del sole
  sono i primi a uscire: `rays` a zero in `skyScene`); il nastro trascinato sotto il dito (il
  passo d'ora, il tocco aptico, il ritorno ad adesso, lo scorrimento della pagina che parte da
  lì); la nebbia e il lampo in un
  giorno che li ha; la riga della settimana con lo chevron a 360dp e a 130% di carattere.
  Dal 16 nov 2026 (archivio 14, «Le prove sul telefono del 16 nov 2026»): provati il nastro sotto il dito e la riga della settimana; la
  cifra della GPU non è stata letta (niente cavo) e il committente la dà per buona a occhio, i
  raggi restano. restavano la nebbia e il lampo.
  Chiusa il 16 nov 2026: la nebbia e il lampo visti dal committente lo stesso giorno, il lampo
  anche di notte (stessa sezione).
- [x] **L'hero dopo la revisione, sul telefono** (archivio 11, «L'hero dopo la revisione: quanto costa, le
  icone ferme sotto il dito, il cielo con un interruttore suo, il luogo che tornava indietro», 10 nov
  2026). Quel che i test non dicono: le icone ferme mentre si trascina il nastro e lo sfarfallio
  che se ne va; «Cielo animato» spento, su Oggi e sulla card Stanotte; il luogo cambiato da Cielo e
  da Avvisi che su Oggi è quello nuovo dal primo frame, senza viaggio. Fatto: provato dal
  committente sul telefono il 12 nov 2026 (archivio 14, «Le prove sul telefono dell'hero e di
  Avvisi»).
- [x] **La planata del cielo a ogni minuto** (archivio 11, «L'hero dopo la revisione», «Quanto costa
  l'hero rispetto a prima»). Fatto il 10 nov 2026: plana solo un cambiamento che si vede, e un
  cielo in cui niente si muove non si ridisegna (archivio 11, «Il cielo non plana a ogni minuto, e un
  cielo fermo non si ridisegna»).
- [x] **Il peso della cifra: Regular nell'app, Bold nelle card** (archivio 11, «Oggi e il motore del cielo: la revisione da app premium», «La cifra»).
  La revisione accettata chiedeva 300; è 400, il più leggero che le due famiglie disegnano, e
  le card restano Bold: la regola del 20 set 2026 («Una temperatura eroe è Bold», DESIGN §5)
  vale ora per le card soltanto. Da confermare dal committente guardandole fianco a fianco,
  come allora; tornare indietro è una riga (`HeroWeight` in `Type.kt`) e il suo test.
  Confermato dal committente il 16 nov 2026, guardate fianco a fianco sul telefono (archivio 14, «Le prove sul telefono del 16 nov 2026»).
- [x] **La nebbia, il temporale e la meteora nella finestra e nell'hero del Cielo** (la card
  Stanotte fino al 16.1; archivio 11, stessa sezione, «Dove non arriva»): lo shader li disegna, `WindowScene` e `TonightSky` non li
  chiedono ancora. Proposta, non decisa.
  Fatto il 16 nov 2026 (archivio 14, «Le quattro proposte»): tutte e tre nell'hero del Cielo; nella finestra la nebbia e il
  banco scuro del temporale, né lampo né scia, perché è un'immagine ferma.
- [x] **16.1** La pagina come Oggi: l'hero a tutta larghezza, il luogo sul cielo, il verdetto come cifra, il nastro della notte (Fase 16). Chiuso il 10 nov 2026 (archivio 11, «16.1 — La pagina come Oggi: l'hero»).
- [x] **16.1 sul telefono** (archivio 11, «16.1 — La pagina come Oggi: l'hero», «Cosa conferma solo il telefono»): le icone della
  barra di stato nel passaggio fra Oggi e Cielo, il nastro in una notte serena e senza luna,
  il piede dell'immagine sotto un cielo coperto, il dito sul nastro e sul cielo. Fatto: dato per provato dal committente il 10 nov 2026 (archivio 12, «Le prove sul
  telefono della Fase 16, da 16.1 a 16.3»).
- [x] **16.2** I momenti come l'agenda di Oggi; «Aggiungi» nel titolo al posto del pulsante flottante (Fase 16). Chiuso il 10 nov 2026 (archivio 11, «16.2 — I momenti come l'agenda di Oggi»).
- [x] **16.2 sul telefono** (archivio 11, «16.2 — I momenti come l'agenda di Oggi», «Cosa conferma solo il telefono»): le icone del
  Cielo a 34dp, che erano a 51 per scelta del committente (decisione 3: da confermare o da
  riportare indietro), la luce zodiacale soprattutto; «Aggiungi» accanto al titolo; la riga con
  il carattere grande. Fatto: dato per provato dal committente il 10 nov 2026 (archivio 12, «Le prove sul
  telefono della Fase 16, da 16.1 a 16.3»).
- [x] **16.3** Il motore: Marte e Saturno; sorgere, culmine e tramonto di un oggetto (Fase 16). Chiuso il 10 nov 2026 (archivio 12, «16.3 — Il motore: Marte e Saturno, e quando un oggetto sorge, culmina e tramonta»).
- [x] **16.3 sul telefono** (archivio 12, «16.3», «Cosa conferma solo il telefono»): Marte e Saturno
  nell'hero di Oggi e nella finestra in una notte in cui ci sono; la tinta di Marte accanto a
  Giove; i due nomi sulla finestra. Fatto: dato per provato dal committente il 10 nov 2026 (archivio 12, «Le prove sul
  telefono della Fase 16, da 16.1 a 16.3»).
- [x] **Le immagini dei widget nel README dipendono dal fuso della macchina** (archivio 12, «16.3»,
  «Come è stato verificato»). La finestra scrive l'ora del luogo accanto al nome quando
  l'orologio del luogo non è quello del telefono; nel test il telefono è la macchina, e su una
  con un altro fuso esce «Milan · 01:00» (nelle immagini committate), su una col fuso di Milano no.
  Proposta, non decisa: `ReadmeScreenshots` fissa il fuso della JVM a quello del luogo, e le due
  immagini si rigenerano senza l'ora.
  Fatto il 16 nov 2026 con la proposta com'era (archivio 14, «Le quattro proposte»): le due immagini rigenerate, senza l'ora.
- [x] **16.4** Il motore: la notte di un'altra data; l'elenco «Da vedere» come dato (Fase 16). Chiuso il 10 nov 2026 (archivio 12, «16.4 — Il motore: la notte di un'altra data, e cosa vale la pena guardare»).
- [x] **Un verdetto su una finestra che la previsione copre a metà** (archivio 12, «16.4», decisione 4).
  `SkyVerdictEngine` giudica le ore che trova: se la previsione finisce dentro la finestra, il
  verdetto è della parte che c'è, per ogni riga dell'app (uno sciame o la notte al settimo
  giorno). Fatto il 10 nov 2026 con la proposta com'era: «Presto per dirlo», con il motivo
  «la previsione non arriva ancora così lontano» (archivio 12, «Le due caselle del 16.4», «La finestra coperta a metà»).
- [x] **La finestra di uno sciame che si apre al picco** (archivio 12, «16.4», decisione 10). Quando
  il picco cade di notte la finestra del lavoro va dal picco all'alba: per le Geminidi del
  2026 sono sedici minuti (05:51–06:07), in una notte in cui il radiante è su dal crepuscolo
  all'alba. Fatto il 10 nov 2026 con la proposta com'era: la notte intera del picco (archivio 12,
  «Le due caselle del 16.4», «La notte dello sciame»).
- [x] **Le due caselle del 16.4 sul telefono** (archivio 12, «Le due caselle del 16.4», «Cosa conferma
  solo il telefono»): la riga di uno sciame in «In arrivo» con la data della sera, il suo
  promemoria all'imbrunire, la notte al bordo della previsione che dice «presto per dirlo». Fatto: dato per provato dal committente il 12 nov 2026 (archivio 13, «Le scelte del 16.8 confermate, e le prove sul telefono dal 16.4 al 16.7»).
- [x] **Il verdetto del promemoria di una finestra è della sua prima ora** (fatto il 10 nov 2026, archivio 12, «Le due correzioni trovate con le caselle»; nato in «Le due
  caselle del 16.4», «Trovato e non toccato»). `SkyAlarmReceiver` giudica l'istante in cui la
  finestra si apre (`end = null`), la riga del Cielo tutta la finestra: per la notte buia e,
  dal 10 nov 2026, per uno sciame, il promemoria può dire «Bello» di una notte che la riga dice
  «Così così». Proposta, non decisa: il promemoria risolve la finestra del lavoro e la giudica
  intera, come la riga.
- [x] **Dal 1° gennaio lo sciame «prossimo» è quello dell'anno dopo** (fatto il 10 nov 2026, archivio 12, «Le due correzioni trovate con le caselle»; nato in «Le due caselle
  del 16.4», «Trovato e non toccato»). `SkyUpcoming.of` risolve un lavoro annuale nell'anno di
  oggi, e le Quadrantidi «del 2027» cadono nel gennaio 2028: dal 1° gennaio 2027 la riga di
  chi le segue dice l'anno dopo, e nella notte del picco (3–4 gennaio 2027) il cielo disegnato
  non ne nomina il radiante. Da verificare per gli altri lavori annuali la cui risposta cade
  nel gennaio dopo (l'alba più tarda). Proposta, non decisa: `SkyUpcoming.of` chiede anche
  l'anno prima, come `SkyScheduler.next` e l'elenco «Da vedere». **Da fare prima del 1°
  gennaio 2027.**
- [x] **16.5** Le costellazioni: la fonte e la licenza, la risorsa, i nomi (Fase 16). Chiuso il 10 nov 2026 (archivio 12, «16.5 — Le costellazioni: il dato»).
- [x] **16.5 sul telefono** (archivio 12, «16.5», «Cosa conferma solo il telefono»): la riga «Linee
  delle costellazioni» in Impostazioni → Dati e riconoscimenti, che apre la pagina della fonte. Fatto: dato per provato dal committente il 12 nov 2026 (archivio 13, «Le scelte del 16.8 confermate, e le prove sul telefono dal 16.4 al 16.7»).
- [x] **16.6** L'esploratore: la camera libera e il cielo a tutto schermo (Fase 16). Chiuso l'11 nov 2026 (archivio 12, «16.6 — L'esploratore: la camera libera e il cielo a tutto schermo»).
- [x] **16.6 sul telefono** (archivio 12, «16.6», «Cosa conferma solo il telefono»): il dito sul cielo
  (trascinare, pizzicare, il giro vicino allo zenit), la fluidità con le stelle a schermo, la Via
  Lattea disegnata dalla GPU del telefono, la pillola «Esplora» con il carattere grande, le icone
  chiare della barra di stato, il gesto indietro. Fatto: dato per provato dal committente il 12 nov 2026 (archivio 13, «Le scelte del 16.8 confermate, e le prove sul telefono dal 16.4 al 16.7»).
- [x] **16.7** L'esploratore: l'ora, la notte, le nuvole, le costellazioni (Fase 16). Chiuso l'11 nov 2026 (archivio 12, «16.7 — L'esploratore: l'ora, la notte, le nuvole, le costellazioni»).
- [x] **16.7 sul telefono** (archivio 12, «16.7», «Cosa conferma solo il telefono»): il dito sul nastro
  dentro l'esploratore, le linee delle costellazioni su uno schermo vero, i nomi in maiuscolo con
  il carattere grande, il calendario, il velo delle nuvole in una notte che le ha, «Adesso» che
  avanza da solo, il telefono di lato. Fatto: dato per provato dal committente il 12 nov 2026 (archivio 13, «Le scelte del 16.8 confermate, e le prove sul telefono dal 16.4 al 16.7»).
- [x] **«Costellazioni» accesa finché non la si spegne** (archivio 12, «16.7», decisione 10). Lo step
  diceva «scelta ricordata» e non da dove parte; parte accesa. Confermato dal committente il
  12 nov 2026 (archivio 13, «Le scelte del 16.8 confermate, e le prove sul telefono dal 16.4 al 16.7»).
- [x] **Una notte bianca non ha un nastro** (archivio 12, «16.7», «Trovato e non toccato»). Dove non
  c'è la notte astronomica (Stoccolma da maggio ad agosto, Londra fra fine maggio e metà luglio)
  l'esploratore ha un'ora sola, come l'hero. Fatto l'11 nov 2026 con la proposta com'era, per
  l'esploratore soltanto: lì il nastro va dal tramonto all'alba (archivio 12, «La notte bianca ha un
  nastro»). **Scritto senza compilare e senza lanciare i test: la CI è la prima a provarlo.**
- [x] **La notte bianca sul telefono** (archivio 12, «La notte bianca ha un nastro»): il nastro di un
  luogo a nord in una data d'estate (Stoccolma, 23 giugno, dal calendario), i suoi colori, la
  frase sotto, l'ora che si muove. Fatto: dato per provato dal committente il 12 nov 2026 (archivio 13, «Le scelte del 16.8 confermate, e le prove sul telefono dal 16.4 al 16.7»).
- [x] **16.8** L'esploratore: toccare un oggetto (Fase 16). Chiuso il 12 nov 2026 (archivio 13, «16.8 — L'esploratore: toccare un oggetto»).
- [x] **16.8 sul telefono** (archivio 13, «16.8», «Cosa conferma solo il telefono»): il dito sugli
  oggetti (i 24dp, due cose vicine), la planata, il gesto indietro che chiude il foglio, la
  campanella con il permesso delle notifiche e il promemoria che arriva, la pagina e il ritorno
  al foglio, il carattere grande, la luna toccata. Fatto: dato per provato dal committente il 12 nov 2026 (archivio 14, «16.11», «Le conferme, e le prove sul telefono date per fatte»).
- [x] **Il foglio dell'oggetto al posto del pannello dell'ora** (archivio 13, «16.8», decisione 1).
  La tavola 4 lo disegna come un foglio sopra il cielo; è nella pagina, ai piedi, e mentre è
  aperto l'ora non si muove. Confermato dal committente il 12 nov 2026 (archivio 13, «Le scelte del 16.8 confermate, e le prove sul telefono dal 16.4 al 16.7»).
- [x] **La campanella del foglio** (archivio 13, «16.8», decisioni 3 e 4): mette il promemoria
  abituale, o trenta minuti dove l'abituale è «mai»; spenta lascia il momento fra i propri; la
  luna non ne ha; il canale silenziato dal telefono non è detto sul foglio. Confermato dal committente il 12 nov 2026 (archivio 13, «Le scelte del 16.8 confermate, e le prove sul telefono dal 16.4 al 16.7»).
- [x] **La riga di Giove sulla regola dell'elenco «Da vedere»** (archivio 13, «16.8», «Trovato e non
  toccato»), come Marte e Saturno dal 16.8. Stesso buio (dal crepuscolo civile) e stesso
  pavimento (10°); la riga non ha il quarto d'ora minimo dell'elenco, e in una notte con due
  tratti prende il primo dove l'elenco prende quello con il punto più alto. Misurato il 12 nov
  2026 (archivio 13, «Giove: la riga contro l'elenco, la misura»): in sei anni le finestre
  coincidono in ogni notte che ne ha due, e la riga ne dà in più da 5 a 11 l'anno, tutte sotto
  il quarto d'ora. Fatto il 12 nov 2026, nella stessa PR, sul sì del committente alla misura
  (archivio 13, «Giove sulla regola dell'elenco»).
- [x] **16.9** «Da vedere», e la notte di un evento (Fase 16). Chiuso il 12 nov 2026 (archivio 13, «16.9 — «Da vedere», e la notte di un evento»).
- [x] **16.9 sul telefono** (archivio 13, «16.9», «Cosa conferma solo il telefono»): il foglio
  «Da vedere» sopra il cielo (aprirlo, trascinarlo, chiuderlo), i chip della notte con il
  carattere grande, il calendario sopra il foglio, la planata dopo una riga, l'anello intorno
  a una figura, il rimando sotto le righe di «In arrivo» sotto il dito (due bersagli in una
  riga), la pagina che si apre sulla notte di un evento. Fatto: dato per provato dal committente il 12 nov 2026 (archivio 14, «16.11», «Le conferme, e le prove sul telefono date per fatte»).
- [x] **«Luna nuova, 3% illuminata» nell'elenco «Da vedere»** (archivio 13, «16.9», «Trovato e non
  toccato»). L'elenco ha la luna dall'1% illuminato e il nome della fase è quello del giorno:
  la falce sottile all'alba usciva come «Luna nuova, 3% illuminata». Fatto il 12 nov 2026,
  nella stessa PR, con un'altra strada da quella proposta: dall'1% è «Falce sottile», nella
  riga e nel foglio della luna (archivio 13, «Le scelte del 16.9 confermate, e i due «trovati»
  corretti»).
- [x] **16.10** «Punta il telefono», da provare sul telefono prima di tenerlo (Fase 16). Scritto il 12 nov 2026 (archivio 13, «16.10 — «Punta il telefono»»); se si tiene lo dice la casella qui sotto.
- [x] **16.10 sul telefono: si tiene o esce** (archivio 13, «16.10», «Cosa conferma solo il telefono: se
  si tiene»). Lo step chiede di provarlo prima di tenerlo, e non è stato visto su nessun
  telefono: il cielo fermo a telefono fermo, il cielo dietro a un braccio che gira, il nord
  dov'è davvero, fra 60° e lo zenit, il telefono basso sull'orizzonte (il cielo si ferma sul
  suo pavimento), il telefono di lato, il pizzico e il tocco mentre punta, lo schermo che
  resta acceso, il riquadro della bussola. Se la bussola non regge un cielo che non balla,
  l'interruttore esce e resta scritto perché. Da confermare con lui le decisioni 2, 3 e 6.
  Con questa, «Dietro le nuvole» dopo il secondo commit (archivio 13, ««Dietro le nuvole» non si
  salva più», «Cosa conferma solo il telefono»): accesa nell'hero resta attraverso le schede
  e passa all'esploratore, spenta lì non torna indietro, e alla riapertura dell'app è spenta.
  Chiusa il 12 nov 2026: data per provata dal committente, e **«Punta il telefono» si tiene**;
  le decisioni 2, 3 e 6 confermate alla PR #162 (archivio 14, «16.11», «Le conferme, e le prove
  sul telefono date per fatte»).
- [x] **«Dietro le nuvole» ricordata fra un avvio e l'altro, e la stessa per l'hero e per
  l'esploratore** (archivio 13, «16.10», «Il parere chiesto su «Dietro le nuvole»»). Fatto il 12
  nov 2026, nella stessa PR, sul sì del committente alla proposta (archivio 13, ««Dietro le
  nuvole» non si salva più»): legata alla notte, in più di quel che la proposta diceva. Oggi è una
  preferenza sola, spenta di default e salvata (`skyBareSky`, chiesta «persistente» il 22 ott
  2026 per la card): accesa nell'esploratore, apre la scheda Cielo ogni sera su un cielo
  stellato sotto il verdetto di una notte coperta. Proposta, non decisa: il default resta
  spento e la scelta non si salva più; l'hero la tiene finché la pagina vive, l'esploratore si
  apre com'era l'hero e poi ha la sua. Il widget non cambia.
- [x] **16.11** La chiusura: guida, VISION, README, CHANGELOG, la rilettura (Fase 16). Chiuso il 12 nov 2026, «16.11 — La chiusura: i documenti, e la Fase 16 riletta»: la Fase 16 è chiusa.
- [x] **16.11 sul telefono** (archivio 14, «16.11», «Cosa conferma solo il telefono»): il pizzico con
  «Punta il telefono» acceso alzando un dito prima dell'altro, un pianeta basso toccato che sta
  sopra il suo foglio, la riga di uno sciame nella sua notte, il capitolo del Cielo della guida
  con il carattere grande. Fatto: provato dal committente sul telefono il 12 nov 2026 (archivio 14, «La coda della Fase 16, i gradi, e le prove del 16.11»).
- [x] **La coda della Fase 16** (archivio 14, «16.11», «Trovato e non toccato»): quel che la
  rilettura ha trovato e non ha toccato. I tocchi e i trascinamenti sotto le fasce dei comandi
  dell'esploratore; una riga dei momenti con «?» e senza il motivo; la percentuale della luna
  nel distintivo al 72%; una notte passata senza previsione che riceve «Non si sa ancora»;
  codice senza chi lo chiama (`sampleAt`, `SkyBody.target`); il vocabolario di prima nei
  commenti del motore (`sky.crontab`, `VISION_SKY.md`, «Fase 16b/16d»). Proposta, non decisa:
  uno step di coda, come il 15.13. Fatto il 12 nov 2026, su richiesta del committente nella
  stessa chat (archivio 14, «La coda della Fase 16, i gradi, e le prove del 16.11»): **scritto
  senza compilare e senza lanciare i test, la CI è la prima a provarlo.**
- [x] **La coda della Fase 16 sul telefono** (archivio 14, «La coda della Fase 16, i gradi, e le
  prove del 16.11», «Cosa conferma solo il telefono»): un tocco accanto ai due pulsanti con un
  foglio aperto, un dito che si muove sul pannello dell'ora, la riga di una congiunzione in
  lune piene, la luna nel distintivo di un luogo senza coordinate. Fatto: provato dal
  committente sul telefono il 12 nov 2026 (archivio 14, «Le prove sul telefono della coda della
  Fase 16»).
- [x] **I gradi che restano a schermo nel Cielo** (archivio 14, «16.11», «Trovato e non toccato»).
  La Fase 16 ha deciso «niente gradi» e le sue superfici non ne hanno; restano da prima «N° di
  distanza» sulle righe delle congiunzioni in «In arrivo» e i gradi nelle pagine degli eventi.
  Da decidere: estendere la regola (le frasi a parole) o scrivere in DESIGN che lì restano.
  Chiusa il 12 nov 2026 con tutte e due, ognuna dove è vera: la riga dice la distanza in lune
  piene, le pagine tengono i gradi con cui definiscono un crepuscolo, e DESIGN §8.8 lo scrive
  (archivio 14, «La coda della Fase 16, i gradi, e le prove del 16.11»).
- [x] **La revisione di Avvisi sul telefono** (archivio 14, «Avvisi come Oggi e Cielo: la revisione
  della schermata», «Cosa conferma solo il telefono»): l'intestazione nel passaggio fra le tre
  schede, «Aggiungi» accanto a «I tuoi» anche con il carattere grande, le righe con la loro
  aria nuova, «I tuoi» vuoto nel suo segmento, TalkBack sugli interruttori di Avvisi e di
  Impostazioni, la striscia del giorno al 200%, il foglio «Un valore nel messaggio». E, dalla
  sezione dopo («Avvisi: le tre scelte confermate…», «Cosa conferma solo il telefono»): la
  pagina e la guida con l'orologio a 12 ore, il selettore dell'ora in piedi e di lato. Fatto:
  provato dal committente sul telefono il 12 nov 2026 (archivio 14, «Le prove sul telefono
  dell'hero e di Avvisi»).
- [x] **Il ritmo delle sezioni del Cielo** (stessa sezione, «Trovato e non toccato»): 17dp sopra
  un titolo e 5 sotto, dove Oggi e Avvisi hanno i 24 e 12 di DESIGN §8.0. Proposta, non decisa:
  `SkySectionTitle` sui numeri di Oggi, e le due immagini del Cielo rigenerate.
  Fatto il 16 nov 2026 con la proposta com'era (archivio 14, «Le quattro proposte»): cambia `sky-ahead.png` soltanto.
- [x] **La barra di Avvisi quando la risposta è scorsa via** (stessa sezione, «Proposte, non
  decise»; DESIGN §13, voce 6): il segno e la parola del livello mentre un'allerta è in vigore.
  Proposta, non decisa.
  Fatto il 16 nov 2026 con la proposta com'era (archivio 14, «Le quattro proposte»).
- [x] **Le fasce di Avvisi con l'orologio a 12 ore** (stessa sezione, «Trovato e non toccato»):
  «18–23» accanto a «alle 2:34 PM». Fatto il 12 nov 2026, nella stessa PR, su richiesta del
  committente, con il selettore dell'ora di una fascia (archivio 14, «Avvisi: le tre scelte
  confermate, le ore sull'orologio del telefono, il selettore dell'ora»).
- [x] **I widget del 14 nov 2026 sul telefono** (archivio 14, «I widget: la massima e la minima a una
  riga, la nuvola del coperto, la posizione fissata»): la 4×1 con «Massima e minima di oggi» accesa,
  la frase ancora leggibile a due righe sul launcher del committente; la nuvola del coperto accanto
  alle altre; un widget fissato a «La mia posizione» con l'app su un'altra località, anche dopo uno
  spostamento.
  Fatto: provato dal committente sul telefono il 16 nov 2026 (archivio 14, «Le prove sul telefono del 16 nov 2026»).
- [x] **Il primo avvio sul telefono** (archivio 14, «Il primo avvio, rivisto con quelli della
  famiglia», 12 nov 2026). Su un'installazione nuova, o dopo aver cancellato i dati dell'app: il
  benvenuto e «Iniziamo»; il luogo e il gesto indietro che torna al benvenuto; la posizione negata
  una volta e poi per sempre (la riga sotto le parole, «Apri le impostazioni»); le notifiche; gli a
  capo in italiano e in inglese con il carattere grande; lo scorrimento avanti e indietro, e la sola
  dissolvenza con le animazioni tolte.
  Fatto: provato dal committente sul telefono il 16 nov 2026 (archivio 14, «Le prove sul telefono del 16 nov 2026»).
- [x] **Le quattro proposte sul telefono** (archivio 14, «Le quattro proposte», «Cosa conferma solo
  il telefono», 16 nov 2026): l'hero del Cielo in una notte di nebbia (il nastro che ci passa
  dentro, «Dietro le nuvole» che la toglie) e in un temporale (il lampo); la finestra in
  un'ora di nebbia, di giorno e di notte; la barra di Avvisi con un'allerta in vigore, il chip
  che entra e che esce, con il carattere grande accanto a un nome lungo.
  Fatto: provato dal committente sul telefono il 16 nov 2026, sull'APK della PR #175 (archivio 14,
  «Le quattro proposte sul telefono: provate»).
- [x] **Quel che cade, nell'hero del Cielo** (stessa sezione, «Trovato e non toccato»): la sua
  scena non chiede né pioggia né neve (`SkyFall.NONE`), e dal 16 nov 2026 un temporale vi
  lampeggia sopra un'immagine asciutta. Proposta, non decisa: le ore della notte portano lo
  stato e i millimetri, come quelle di Oggi.
  Fatto il 16 nov 2026, senza il vento (archivio 14, «Quel che cade nell'hero del Cielo, e la
  nebbia contro il verdetto: la misura»).
- [x] **Le parole dell'hero del Cielo non sanno della nebbia** (stessa sezione, «Trovato e non
  toccato»): sopra una nebbia disegnata il verdetto dice «Notte di luna», «Nuvole 20%».
  Il verdetto legge la copertura, non lo stato. Proposta, non decisa, e non piccola: è una
  regola del motore dei verdetti, con la sua misura.
  **Misurata il 16 nov 2026** (stessa sezione, «La misura: la nebbia contro la copertura»): dove l'ora ha una
  visibilità sua la copertura è oltre il 65% nel 98,2% delle ore di nebbia, e il verdetto dice
  già «niente da fare»; con la visibilità prestata, nel 93,0%, e nelle 148 ore che restano
  l'aeroporto ha visto aria limpida in 84 e nebbia in 39. Proposta: **nessuna regola**.
  Chiusa il 16 nov 2026 **senza regola**, sul sì del committente (archivio 14, «Nessuna regola
  per la nebbia nel verdetto del Cielo»).
- [x] **Quel che cade nell'hero del Cielo, sul telefono** (archivio 14, «Quel che cade nell'hero
  del Cielo, e la nebbia contro il verdetto: la misura», 16 nov 2026): una notte di pioggia e
  una di neve nell'hero del Cielo, il nastro che entra e esce dalle ore bagnate, il temporale
  con la sua pioggia, «Dietro le nuvole» che la toglie.
  Dal 16 nov 2026 (archivio 15, «Quel che cade di notte: una luce sua»): provati dal committente
  la pioggia di notte, il nastro dentro e fuori dalle ore bagnate, il temporale con la sua
  pioggia e «Dietro le nuvole» che la toglie (Buenos Aires). **Resta la neve**, che in una
  notte senza luna non si vedeva: da provare sul telefono con la luce nuova. Il valore
  della luce, 0,10, è confermato dal committente sulla tavola resa (stessa sezione, «La
  decisione»).
  Chiusa il 16 nov 2026: la neve di notte vista dal committente sul telefono con la luce
  nuova (archivio 15, «Quel che cade di notte: una luce sua», «Sul telefono»).
- [x] **L'icona di «A colpo d'occhio» più dentro, sul telefono** (archivio 15, ««A colpo d'occhio»:
  l'icona cinque dp più dentro», 16 nov 2026): il 4×1 accanto a «In parole» e al widget di
  Passo, con il coperto e con il sole; il 2×1; la scheda delle ore.
  Segnata fatta dal committente il 9 dic 2026 (archivio 21, «Le prove sul telefono, chiuse»).
- [x] **La finitura dei widget, sul telefono** (il registro, «Una finitura per lo sfondo dei
  widget», 1 dic 2026): ogni finitura su «A colpo d'occhio» 4×1 e 4×2 e su «In parole», su un
  colore, su chiaro e scuro e al 60%; il filo del Vetro lungo l'angolo del launcher; i quattro
  riquadri nelle impostazioni, e il gruppo che sparisce scegliendo il cielo. Dopo la revisione
  («Le finiture riviste», 1 dic 2026): l'Aurora su verde, terracotta e ocra, distinta dalla Luce
  a colpo d'occhio; il filo del Vetro senza giunture dove i tre pezzi si incontrano; una card
  sotto il 50% di opacità, la stessa finitura, più tenue; i quattro riquadri su una riga.
  Fatto dal committente il 1 dic 2026 (il registro, «Le finiture provate sul telefono»).
- [x] **I widget che seguono le loro impostazioni, sul telefono** (il registro, «I widget seguono
  le loro impostazioni», 1 dic 2026): una scelta e subito «Fatto»; una scelta e subito back;
  l'opacità trascinata e poi il gesto home; un luogo cambiato; più scelte di fila. Ogni volta il
  widget sulla home è quello mostrato dalle impostazioni, entro pochi secondi, senza spegnere e
  riaccendere lo schermo.
  Fatto dal committente il 1 dic 2026 (il registro, «I widget che seguono le impostazioni,
  provati sul telefono»).
- [ ] **La nebbia dei due modelli, dal vivo dopo il 30 novembre** (archivio 15, «La nebbia: due
  modelli», 17 nov 2026): la sonda di dicembre (`Probe provider`) che trova vuota la visibilità
  di ICON in Italia, e l'app che non cambia nulla quel giorno; un mattino di nebbia padana in cui
  la pagina dice «Nebbia» dove due modelli la vedono, e il riquadro della visibilità con la
  parola dove il numero manca o supera il chilometro.
- [ ] **L'hero nelle ore da 0,1 mm, dal vivo** (archivio 15, «La review del motore, punto 1», 17
  nov 2026): un luogo fuori dal quarto d'ora calcolato (Roma, Napoli, una città fuori
  dall'Europa) in un'ora di pioggia debolissima, con l'hero che dice «Pioviggine» come la cella
  «Ora».
- [x] **Il bordo sud di ICON-D2 nella sonda** (stessa sezione, «La misura»). La casella, com'era
  scritta, era sbagliata in due punti: diceva che la sonda non ha una città fra 43,4° e 44° N, e
  ha Firenze (43,77°) e Ancona (43,62°), che con il bordo nuovo (43,6°) sta proprio sul confine
  interno e lo sorveglia già; e chiedeva una città sull'Appennino per una differenza fra
  `best_match` e ICON-D2 che, rimisurata, non c'è nelle ore che l'app legge. Mancava una città
  appena fuori. Fatto il 17 nov 2026: **Livorno** (43,55°) fra le città della sonda, che ora
  sono 46 (archivio 15, «La review del motore: le quattro proposte rilette»).
- [x] **Le parole dell'interruttore della pioggia** (archivio 15, «La review del motore, punto 3»,
  «Trovato e non toccato»): la notifica ora dice anche «Neve in arrivo», la riga di Avvisi, il
  canale e la guida dicevano solo «pioggia», e la vecchia regola. Fatto il 17 nov 2026, nella
  stessa PR: «Pioggia o neve nelle prossime ore» (archivio 15, «La review del motore: le quattro
  proposte rilette»).
- [ ] **Il temporale senza la soglia, dal vivo** (archivio 15, «La review del motore, punto 4»): la
  prossima estate, un pomeriggio di temporali isolati in pianura con la probabilità sotto il
  20%, e la pagina che dice «Temporale».
- [x] **«Velato»: lo stato e il suo disegno** (archivio 15, «La review del motore, punto 5»).
  Fatto il 17 nov 2026 (archivio 16, ««Velato»: fatto»): il disegno scelto su una tavola, le altre
  quattro decisioni confermate, il passo dell'archivio 15 eseguito.
- [ ] **«Velato» dal vivo**: un giorno di cirri fitti, la pagina che dice «Velato» sotto un cielo
  lattiginoso con il sole che fa ombra; la stessa parola di notte, con le stelle che si vedono
  appena; il disegno nella striscia oraria accanto a «Quasi sereno» e a «Nuvoloso», che non si
  confonda con nessuno dei due, fermo e in movimento. E sull'inverno, con «Il cielo d'inverno
  contro il satellite»: `tools/analyze_against_metar.py --veiled` sull'archivio che avrà il
  satellite di dicembre (archivio 16, ««Velato»: fatto», «Cosa conferma solo il vivo»).
- [x] **Le stelle cadenti, sul telefono** (archivio 16, «Le stelle cadenti si vedono», 17 nov 2026):
  una notte di picco (le Geminidi, 13–14 dicembre, o le Leonidi se si fa in tempo) con il
  «Cielo animato» acceso, l'hero del Cielo e quello di Oggi: la scia sotto la riga del luogo e
  sopra le parole, lunga abbastanza da seguirla con l'occhio, fluida; una ogni tre quarti di
  minuto circa. E se la frequenza va bene così.
  Segnata fatta dal committente il 9 dic 2026 (archivio 21, «Le prove sul telefono, chiuse»).
- [x] **14.1** La sonda del provider, il quarto d'ora dove è calcolato, le regole (Fase 14). Fatto il 27 ott 2026 (archivio 07, «14.1»).
- [x] **14.2** La nebbia senza la visibilità di ICON: la misura. Fatto il 27 ott 2026 (archivio 07, «14.2»): la regola scelta entra con 14.3, subito.
- [x] **14.3** La nebbia senza la visibilità di ICON: il codice, e il tile. Fatto il 27 ott 2026 (archivio 07, «14.3»): la regola di 14.2 è nel motore e vale da oggi, un mese prima di DWD.
- [x] **14.4** ICON-2I contro ICON-EU e ICON-D2: la misura. Fatto il 27 ott 2026 (archivio 08, «14.4»): ICON-2I non vince in nessuna cella decisiva, non entra.
- [x] **14.5** ICON-2I nel report, dove ha vinto (solo se 14.4 lo dice). Chiusa il 27 ott 2026 senza lavoro: 14.4 ha detto no (archivio 08, «14.4»).
- [x] **14.6** Il caldo: il gradino della frase e il pericolo. Fatto il 27 ott 2026 (archivio 08, «14.6»).
- [x] **14.7** Il vento nel «Maltempo», con la quota del luogo. Fatto il 27 ott 2026 (archivio 08, «14.7»): le soglie sono quelle della tabella MeteoSwiss letta dal documento, non quelle scritte nello step.
- [x] **14.8** La quota neve. Fatto il 28 ott 2026 (archivio 08, «14.8»): la riga nel giorno aperto e nella sera, due variabili in più (5,4 chiamate la previsione, 8,4 il fetch).
- [x] **14.9** Le unità: m/s, nodi, Beaufort, inHg, mmHg. Fatto il 28 ott 2026 (archivio 08, «14.9»): i default restano km/h e hPa, gli id canonici delle regole restano `_kph` e `_mb`.
- [x] **14.10** La concordanza dei modelli: la misura. Fatto il 28 ott 2026 (archivio 08, «14.10»): lo scarto fra i modelli dice quanto si sbaglia in media, non se il giorno è sbagliato; «non concordano» non è vera due volte su tre a nessuna soglia che scatti.
- [x] **14.11** La concordanza a schermo (solo se 14.10 lo dice). Chiusa il 28 ott 2026 senza lavoro: 14.10 ha detto no (archivio 08, «14.10»).
- [x] **14.12** Gli avvisi ufficiali fuori dall'Italia, a chiusura garantita. **Non fatto**: in attesa dal 28 ott 2026 (archivio 08, «14.12 resta in attesa»), uscito dalla Fase 14 il 16 nov 2026 e passato a «Da decidere: se e quando», qui sotto (archivio 14, «Gadgetbridge e gli avvisi fuori dall'Italia escono dalle fasi attive»).
- [x] **14.13** Le icone che mancano: pioggia e pioviggine gelata, pioggia e neve possibile, composte. Fatto il 27 ott 2026 (archivio 08, «14.13»).
- [x] **15.1** Il «vero adesso» delle regole legge il report di Oggi, dice l'età, e l'anteprima dell'editor resta viva (Fase 15, archivio 08). Fatto il 28 ott 2026 (archivio 09, «15.1»): una funzione sola prepara il report per Oggi e per Avvisi, `today.*` legge la riga datata oggi, la pagina rinfresca da sé.
- [x] **15.2** Lo schermo non promette un suono che non può arrivare: la finestra del bollettino per luogo, lo stato «nessun luogo», il bollettino già uscito, le parole dello switch (Fase 15). Fatto il 28 ott 2026 (archivio 09, «15.2»).
- [x] **15.3** Un canale silenziato dal telefono è detto a schermo, con la strada per riaprirlo (Fase 15). Fatto il 28 ott 2026 (archivio 09, «15.3»).
- [x] **15.4** Il motore delle regole: il riarmo alla riaccensione; il nome unico e l'id nello storico (Fase 15). Fatto il 28 ott 2026 (archivio 09, «15.4»): il motore non cambia, è la pagina che riarma; lo storico scrive `id:nome` e legge per id, per nome le righe vecchie.
- [x] **15.5** Le soglie nelle unità del lettore; lo slider senza la fila di tacche (Fase 15). Fatto il 28 ott 2026 (archivio 09, «15.5»): la griglia è dell'unità, il salvataggio resta canonico, le tacche solo fino a venti passi.
- [x] **15.6** Il rumore che va via: la riga «in qualunque ora», la legenda del tratteggio, l'idea «Dodici ore asciutte», il flag `userRules` (Fase 15). Fatto il 28 ott 2026 (archivio 09, «15.6»): tutto via in uno step, le idee sono sei, una regola accesa tiene vivo il job da sola.
- [x] **15.7** Le righe di Avvisi con le misure del Cielo; l'ora relativa; «Cosa guardare» in uno sheet a quattro gruppi (Fase 15). Fatto il 28 ott 2026 (archivio 09, «15.7»): `ListRow` condiviso con il Cielo, l'icona resta a 36, «oggi alle», «ieri alle», lo sheet a quattro titoli.
- [x] **15.8** Le graffe del messaggio diventano parole (Fase 15). Fatto il 28 ott 2026 (archivio 09, «15.8»): una `VisualTransformation` dipinge la frase su un chip, il testo salvato tiene l'id, il tasto indietro toglie il chip intero; la resa su telefono, che restava da vedere al committente, è stata vista e tiene (29 ott 2026, archivio 10, «La Fase 15 riletta»).
- [x] **15.9** Le variabili «domani» e l'idea «Neve domani» (Fase 15). Fatto il 29 ott 2026 (archivio 09, «15.9»): sette `tomorrow.*` sulla riga datata domani, una voce per data da mezzogiorno, «Neve domani» dopo «Ghiaccio domattina», e la card che prima di mezzogiorno dice da quando può suonare.
- [x] **15.10** Le quantità nelle prossime ore: millimetri e centimetri (Fase 15). Fatto il 29 ott 2026 (archivio 09, «15.10»): le righe portano il totale e la neve dell'ora, quattro somme `next_Nh.*`, la pioggia senza l'acqua della neve, null se manca un'ora; una finestra sola per ogni `next_Nh.*`, l'ora in corso e le N−1 dopo, e il «Caldo intenso» conta sulla stessa.
- [x] **15.11** La regola legata a un luogo: il modello, il motore, il worker e il peso in chiamate (Fase 15). Fatto il 29 ott 2026 (archivio 09, «15.11»): `NotificationRule.place`, il job legge ogni luogo legato sulla sua previsione e nel suo fuso, 8,4 chiamate per luogo per periodo; la regola orfana si spegne e tiene il luogo; a schermo niente fino a 15.12.
- [x] **15.12** La regola legata a un luogo: l'editor, la card, la notifica (Fase 15). Fatto il 29 ott 2026 (archivio 09, «15.12»), con i punti che 15.11 gli lasciava: «Dove» nell'editor, la riga «A Bormio» con l'età di quella previsione, «Adesso sì/no» e «scattato l'ultima volta» dal luogo della regola, l'anteprima che fa il fetch, l'orfana il cui interruttore chiede dove, Oggi con le sole regole del luogo in pagina. La Fase 15 è chiusa.
- [x] **15.13** La coda della Fase 15 nel codice: il job legge i luoghi legati anche quando il luogo attivo non c'è o non risponde; l'orfana si spegne anche senza il job; il canale del Cielo silenziato è detto a schermo (archivio 10, «La Fase 15 riletta», 29 ott 2026). Fatto il 29 ott 2026 (archivio 10, «15.13»).
- [x] **15.14** La coda della Fase 15 nei documenti: la riga «Alerts» del README, «four groups» nel CHANGELOG, due frasi della guida (archivio 10, «La Fase 15 riletta», 29 ott 2026). Fatto il 29 ott 2026 (archivio 10, «15.14»): la Fase 15 è chiusa del tutto.
- [x] **17.1** Due testi che si contraddicono: «gli ultimi dati sono di Aggiornato 2 ore fa», e «pioggia N%» sotto un temporale, un gelicidio o una neve nella notifica «Maltempo» (Fase 17). Fatto il 19 nov 2026 (archivio 16, «17.1»): la probabilità solo sotto la pioggia forte, la frase della stima in due frasi.
- [x] **17.2** «Possibile» anche dove il modello piove e l'ensemble no (Fase 17). **Non fatto**: fuori dall'Europa d'estate non tiene; tolto il 19 nov 2026, e non è fra le cose da decidere (archivio 16, «La Fase 17 accorciata» e «17.2, 17.3 e 17.7: tolti del tutto»).
- [x] **17.3** Il blocco `daily` ricavato dalle ore: sette variabili in meno, 0,7 chiamate a fetch (Fase 17). **Non fatto**: tolto il 19 nov 2026, e non è fra le cose da decidere (archivio 16, «La Fase 17 riordinata» e «17.2, 17.3 e 17.7: tolti del tutto»).
- [x] **17.4** La CAPE nel report e il temporale possibile del giorno: la variabile, il modello, il mapper, la misura nello strumento (Fase 17). Fatto il 19 nov 2026 (archivio 16, «17.4»): `cape` nell'orario (fetch 7,9), `DailyForecast.possibleStorm` con le parti del giorno, la tabella del punto 3 ritrovata esatta in `--hazards`; nessuna schermata la legge ancora.
- [x] **17.5** Il temporale possibile del giorno a schermo: il giorno aperto, la frase, le due sintesi; mai un'icona d'ora, mai una notifica (Fase 17). Fatto il 19 nov 2026 (archivio 16, «17.5»): «Possibile qualche temporale nel pomeriggio» nei fatti e nella frase del giorno aperto, nella frase di Oggi, nelle due sintesi; oggi solo le parti ancora davanti.
- [ ] **Il temporale possibile, dal vivo** (archivio 16, «17.5», «Cosa conferma solo il vivo»): un giorno d'estate in cui la riga c'è, sul telefono, la frase, i fatti, le due sintesi; e quanto spesso la dice a Singapore e nei tropici, dove la CAPE è alta quasi ogni giorno.
- [x] **17.6** «Rovesci» dalla CAPE e dalla forma, non da `showers`: prima la misura d'inverno, poi la regola (Fase 17). Fatto il 19 nov 2026 (archivio 16, «17.6»): la regola com'era scritta non passava l'inverno per un soffio; il committente ha scelto la variante con l'episodio solo in aria con CAPE ≥ 10.
- [x] **17.7** La nebbia dal quarto giorno: la misura all'anticipo vero (Fase 17). **Non fatto**: tolto dalla fase il 19 nov 2026, una misura che non migliorava nulla; il limite va in STATES §11 con il 17.8 (archivio 16, «La Fase 17 accorciata»).
- [x] **17.8** La chiusura: la fase riletta, STATES riletto intero, la guida, il CHANGELOG (Fase 17). Fatto il 19 nov 2026 (archivio 16, «17.8»): la Fase 17 è chiusa.
- [ ] **I rovesci, dal vivo** (archivio 16, «17.6» e «17.8»): d'estate in pianura padana, un pomeriggio convettivo che la striscia chiama «Rovesci» il primo giorno e il terzo allo stesso modo (prima era «Pioggia» nei giorni di ICON-D2 e «Rovesci» da quelli di ICON-EU), il presente che dice quel che dice la sua cella; d'inverno una pioggia di fronte che resta «Pioggia», e nessun «Rovesci» su una pioviggine breve.
- [ ] **I rovesci in pianura padana, ricontati con l'HSS** (archivio 17, «La review della Fase 17: l'HSS e la serie contata una volta», 19 nov 2026): dopo l'estate 2027, `--showers` sui suoi archivi. Con l'HSS l'estate 2026 in pianura padana peggiora (0,28 → 0,22, «Rovesci» detto 74 volte per 45 visti, su 131 ore): se l'estate dopo dice lo stesso, si decide lì una soglia diversa per la pianura (la forma sola faceva 0,33), non prima.
- [x] **Il grafico di «Maltempo» quando il pericolo non è la pioggia** (archivio 17, «La review
  finale della PR #185», 20 nov 2026): per temporale, gelicidio e neve il testo non dice più la
  probabilità di pioggia (17.1), il grafico la disegna ancora con il suo picco, e TalkBack lo
  legge. Fatto il 20 nov 2026 nella stessa PR (archivio 17, «Il grafico di «Maltempo»:
  quello che cade»): millimetri all'ora per temporale e gelicidio, centimetri per la neve.
- [ ] **Il temporale possibile accanto a un'ora vuota** (archivio 17, «La review finale della
  PR #185», 20 nov 2026): `PossibleStorm.ahead` legge le righe del report, il mapper la risposta;
  dove il provider lascia un'ora senza temperatura, stato o copertura, la riga di oggi può
  nominare meno parti del campo del giorno. Raro: la cura è portare la CAPE dei due capi
  dell'ora nella riga.
- [x] **18.1** La misura nel repo, l'estate scaricata, le due righe di `CLAUDE.md`: le API di misura nel piano gratuito, la regola dei numeri riscritta; `--blend` e `--sky-blend` che ritrovano i numeri della fase; il download dell'estate 2026 lanciato sul runner (Fase 18, archivio 17). Solo strumenti e documenti: l'APK è quello di prima. Fatto il 22 nov 2026 (archivio 17, «18.1»): i numeri tornano, salvo la massima e la minima con la media, che la sezione aveva misurato come media degli estremi dei modelli; l'estate lanciata sul runner, il completamento dopo.
- [x] **La massima e la minima della media, prima del verdetto di 18.2** (archivio 17, «18.1»): il criterio (c) legge gli estremi delle ore della serie con la media, la sezione aveva misurato la media degli estremi dei modelli; con la prima definizione l'inverno non passa (fuori dalla pianura padana, la massima dei giorni 4–7 1,53 → 1,61 °C). Il committente sceglie quale delle due è la massima dell'app prima che 18.2 legga l'estate; senza una scelta, vale il criterio com'è scritto. Chiusa il 22 nov 2026 (archivio 17, «18.2»): il committente ha scelto il criterio com'è scritto, e l'estate non passa con nessuna delle due.
- [x] **18.2** La temperatura dal secondo giorno: la media di `best_match`, IFS e UKMO con il peso che cresce dalle 24 alle 72 ore, se passa il suo criterio sull'estate (Fase 18). **Non entra**, 22 nov 2026 (archivio 17, «18.2»): l'errore orario dei giorni 5–7 scende dell'11%, ma la minima dei giorni 4–7 in pianura padana peggiora (1,48 → 1,68 °C), e la condizione (c) non passa. Chiuso senza codice.
- [x] **18.3** Il cielo dei tre modelli: la copertura e gli strati medi dalla prima ora, per lo stato, il disegno, il nastro, il tile e il verdetto del Cielo; gli strati dei testimoni nella richiesta (fetch 7,9 → 9,1), se passa il suo criterio sull'estate (Fase 18). **Entra**, 23 nov 2026 (archivio 17, «18.3»): sull'estate le ore giuste 76,5% → 83,6%, «niente sole» sotto il sole 3,3% → 0,6%.
- [x] **Il cielo dei tre modelli, dal vivo** (archivio 17, «18.3»): qualche giorno con l'APK del commit, la parola dell'hero contro il cielo fuori dalla finestra; il cielo disegnato, il nastro e il tile che dicono la stessa cosa; il piede di Oggi con «nuvole da più modelli»; una notte nel verdetto del Cielo; una mattina di nebbia che resta nebbia. Provato dal committente il 23 nov 2026: «Ho provato e tutto funziona» (archivio 17, «18.6»).
- [x] **18.4** La registrazione del README con i testimoni, e le immagini rigenerate e guardate, dopo 18.2 e 18.3 (Fase 18). Solo test, risorse e immagini: l'APK è quello di prima. Fatto il 23 nov 2026 (archivio 17, «18.4»): Milano registrata di nuovo con i testimoni, quattordici immagini rigenerate e guardate, le didascalie riscritte.
- [x] **L'icona della riga di oggi: la giornata o il resto della giornata?** (archivio 17, «La verifica: testo e grafica nell'hero e nelle fasce del giorno», 23 nov 2026): a Parigi, alle 9:30, la riga di oggi dice «Pioggia» per la pioggia della notte, mentre il nastro e la frase guardano le ore che restano e dicono sole. Il committente decide se l'etichetta di oggi legga solo le ore che restano. Deciso il 23 nov 2026: il resto della giornata (archivio 17, «Le tre cose del 23 nov 2026»).
- [x] **Le tre cose del 23 nov 2026, dal vivo** (archivio 17, stessa sezione): la riga di oggi dopo una notte di pioggia, un giorno di velo alto sull'hero e sul nastro, una sera di pioggia o di neve che si vede come prima, una frase del giorno aperto su un giorno metà sole e metà grigio. Provato dal committente il 23 nov 2026: «Ho provato e tutto funziona» (archivio 17, «18.6»).
- [x] **Oggi senza «Cosa è cambiato», dal vivo** (archivio 17, «Cosa è cambiato» esce dall'app», 23 nov 2026): Oggi scorso fino in fondo, la settimana e poi i dettagli, nessuna sezione fra le due; la frase della giornata tranquilla che dice ancora la massima rispetto a ieri, dal secondo giorno; le regole che dicono ancora quando sono scattate l'ultima volta. Provato dal committente il 23 nov 2026: «Ho provato e tutto funziona» (archivio 17, «18.6»).
- [x] **18.5** (facoltativo) La media dell'ensemble ECMWF come quarto modello: prima il cancello (un archivio per giorno di anticipo, il peso), poi il criterio; senza archivio si chiude senza codice (Fase 18). **Non fatto**: lo step era «solo se 18.2 è entrato», e 18.2 non è entrato (archivio 17, «18.2», 22 nov 2026).
- [x] **18.6** La chiusura: la fase riletta contro i suoi criteri, la PR #189 rivista per intero, l'APK dell'ultimo commit provato dal committente, l'unione a `main` (Fase 18). Fatto il 23 nov 2026 (archivio 17, «18.6»): la Fase 18 è chiusa.
- [x] **Il cielo dei tre modelli d'estate e nella nebbia, dal vivo** (archivio 17, «18.3» e «18.6»): un giorno d'estate di cumuli e di sole, la parola dell'hero contro il cielo fuori; una mattina di nebbia che resta nebbia. La nebbia fatta dal committente (archivio 18, «Le prove sul telefono di fine novembre, chiuse», 1 dic 2026); l'estate passa alla casella qui sotto.
- [ ] **Il cielo dei tre modelli d'estate, dal vivo** (archivio 18, «Le prove sul telefono di fine novembre, chiuse», 1 dic 2026; archivio 17, «18.3»): un giorno d'estate di cumuli e di sole, la parola dell'hero contro il cielo fuori. Aspetta l'estate 2027.
- [x] **Il nastro trascinato indietro, dal vivo** (archivio 18, «Il nastro di Oggi si trascina anche indietro», 23 nov 2026): la sera, il dito dal pallino verso sinistra fino a mezzanotte; la cifra, la parola e il cielo di un'ora passata, con «Stima delle …» sotto; la pioggia o la neve di una mattina bagnata che cadono sul canvas; il tratto passato del nastro con il suo cielo, più tenue; le due azioni di TalkBack che passano da adesso alle ore indietro e tornano. Fatto dal committente (archivio 18, «Le prove sul telefono di fine novembre, chiuse», 1 dic 2026).
- [x] **Il sole e la luna dell'hero, sul telefono** (archivio 18, «Il sole e la luna dell'hero: la review e tre correzioni» e «La review di controllo del sole e della luna», 24 nov 2026): Huaraz verso mezzogiorno sul tablet, il sole che passa dal centro del canvas e non salta da un bordo all'altro (fino a fine febbraio guarda a sud), e nell'hero e nella finestra dalla stessa parte; a Huaraz una notte di luna quasi piena, la luna che verso il suo punto più alto riattraversa il canvas in un'ora o due e non salta; una falce sottile al crepuscolo con la luce cinerea, e una mezza luna senza la metà grigia; la luna di giorno senza alone e senza disco chiaro, bianca anche bassa; la luna appena sorta al buio, ambra, su uno schermo vero (l'OLED satura più del render): se è troppo, è `SkyPalette.MoonLow`. Il committente ha provato l'apk il 24 nov 2026 («mi sembra ok»); restano da vedere quando capitano la luna di Huaraz, la falce e la luna bassa. Fatto dal committente (archivio 18, «Le prove sul telefono di fine novembre, chiuse», 1 dic 2026).
- [x] **Il piede di Oggi, sul telefono** (archivio 18, «La review finale delle correzioni, e il piede di Oggi», 24 nov 2026): in fondo alla pagina, sotto «Aggiornato alle…», il margine della pagina e non più la fascia vuota; lo stesso margine che c'è in fondo a Cielo e ad Avvisi. Fatto dal committente (archivio 18, «Le prove sul telefono di fine novembre, chiuse», 1 dic 2026).
- [x] **Il piede delle tre pagine sul tablet** (archivio 18, «Lo snackbar di Oggi e il piede di Cielo: una regola per i tre tab», 24 nov 2026): con il rail, in fondo a Oggi, Cielo e Avvisi l'ultima riga sopra la barra di sistema e non sotto, con i gesti e con i tre tasti; e uno snackbar (annullare un promemoria in Cielo) che sul telefono sta appena sopra la barra dei tab. Fatto dal committente (archivio 18, «Le prove sul telefono di fine novembre, chiuse», 1 dic 2026).
- [x] **Il nastro di Cielo trascinato indietro, dal vivo** (archivio 18, «Il nastro di Cielo indietro: le prime ore della notte erano sereno», 24 nov 2026): la sera, a notte cominciata, il dito sul nastro dell'hero verso il crepuscolo; sotto un cielo coperto il canvas resta coperto, e la riga sotto il verdetto dice «Stima delle …»; dopo mezzanotte, il dito sulle ore della sera prima dice «disegnato senza nuvole»; in Esplora la stessa ora dice «Stima: nuvole …». Fatto dal committente (archivio 18, «Le prove sul telefono di fine novembre, chiuse», 1 dic 2026).
- [x] **19.1** La misura della brina: lo strumento, il download sul runner, la tabella; decide se la Fase 19 continua (archivio 18, «Il parabrezza no, la brina sì: la Fase 19», 1 dic 2026). Solo strumenti e documenti. Fatto il 1 dic 2026 (archivio 18, «19.1 — La misura della brina: i numeri»): passa; in Insubria HSS 0,29 → 0,62 d'inverno e 0,17 → 0,60 d'autunno; k = 5 o 6 e la soglia del vento restano al 19.2.
- [x] **19.2** La regola della brina: STATES, `:core:domain`, i test (Fase 19). Fatto il 2 dic 2026 (archivio 18, «19.2 — La regola della brina»): la misura rifatta sulla copertura dei tre modelli, k = 6 per scelta del committente; Insubria 0,29 → 0,60 d'inverno, 0,17 → 0,54 d'autunno.
- [x] **19.3** Le frasi: la frase di Oggi, la notifica della sera, l'idea «Ghiaccio domattina», la riga della minima, IT/EN (Fase 19). Fatto il 1 dic 2026 (archivio 18, «19.3 — Le frasi della brina»): una frase per notte, l'idea legge il vetro.
- [x] **19.4** Il vetro della «Finestra»: lo strato di brina, la scritta nell'immagine, lo switch nelle impostazioni (acceso di default, da confermare) (Fase 19). Fatto il 1 dic 2026 (archivio 18, «19.4 — Il vetro della «Finestra»»): acceso di default, il bianco senza contorno dopo l'osservazione del committente. **Tolto** il 2 dic 2026 dal committente («La brina senza disegno, generica e in fondo alla scala»).
- [x] **19.5** La chiusura della Fase 19: la rilettura, i documenti, la guida, il CHANGELOG. Fatto il 2 dic 2026 (archivio 18, «19.5 — La chiusura della Fase 19»): la Fase 19 è chiusa.
- [x] **La brina, dal vivo** (archivio 18, «19.3»; «La brina nella frase tranquilla della sera», 2 dic 2026): una sera serena e calma con l'aria sopra zero, sul telefono. Dopo il picco, se non c'è nebbia, vento o pioggia da dire, la frase di Oggi «Asciutto per i prossimi N giorni, brina stanotte» (o «Prossima pioggia…, brina stanotte»); di giorno, prima del picco, la massima come sempre; la sintesi della sera con «Brina: possibile sul vetro dell'auto al mattino»; il mattino dopo, il prato o il vetro dell'auto che dicono se era vero. Una sera con la pioggia di domani, che dice la pioggia. Una notte di gelo che resta «Gelo verso le…». L'idea «Ghiaccio domattina» aggiunta di nuovo, che suona la sera prima. Provata dal committente fra il 2 e il 3 dic 2026 («La brina dal vivo: Busnago, Cavenago, Segrate», 3 dic 2026): la sera a Busnago «brina adesso» con la brina nei campi, due mattine di gelo con la brina su prati e auto a Cavenago e a Segrate, che l'app aveva dette «Gelo».
- [ ] **La brina, quel che resta da vedere dal vivo** (archivio 19, «La brina dal vivo: Busnago, Cavenago, Segrate», 3 dic 2026): una sera di sola brina con l'aria che resta sopra zero, e il mattino dopo il vetro dell'auto (le notti provate erano di gelo); la sintesi della sera con «Brina: possibile sul vetro dell'auto al mattino»; una sera con la pioggia di domani, che dice la pioggia; l'idea «Ghiaccio domattina» aggiunta di nuovo, che suona la sera prima.
- [x] **Il cielo dei widget, sul telefono** (archivio 20, «Il cielo dei widget più vivo, e la finitura anche lì», 5 dic 2026): «A colpo d'occhio» 4×1 e 4×2 sullo sfondo «Il cielo di adesso» all'80%, accanto ai widget della famiglia, a un mattino sereno, a mezzogiorno, all'ora d'oro, all'ora blu, di notte e con il coperto; i colori più vivi e non più cupi, la scritta che si legge; la Luce e il Vetro sul cielo, distinti dal cielo piatto; i tre riquadri nelle impostazioni, e un'Aurora scelta prima su un colore che sul cielo resta il cielo piatto. Dal pomeriggio (archivio 20, «Un solo bianco sul cielo dei widget, e le righe della finestra», 5 dic 2026): tutta la scritta in bianco pieno, le righe tenui comprese, e la gerarchia che regge con la sola misura; l'icona del sole che si stacca dal cielo più chiaro di mezzogiorno; le righe sotto il cielo della «Finestra» alta nella tinta dell'orizzonte. E (archivio 20, «La Finitura della finestra: il Vetro come filo», 5 dic 2026) la «Finestra» con la finitura Vetro: il filo sul bordo alto che si vede, di notte e di giorno, con gli angoli che seguono quelli del widget; i due riquadri nelle impostazioni.
  Segnata fatta dal committente il 9 dic 2026 (archivio 21, «Le prove sul telefono, chiuse»).
- [x] **20.1** La fonte, il modello e Oggi: il feed italiano di MeteoAlarm letto per le regioni dei luoghi, i livelli dell'Aeronautica Militare come seconda voce, la riga su Oggi sotto l'allerta con il suo foglio, la guida, le fonti, la privacy (Fase 20). Fatto il 4 dic 2026 («Fase 20 — I livelli dell'Aeronautica Militare», «20.1»).
- [x] **20.1, sul telefono** (archivio 19, «Fase 20», «Come è stato verificato»): un luogo in Lombardia, Piemonte, Veneto o Emilia-Romagna in un giorno di giallo per nebbia mostra la riga sotto l'hero, «Livello giallo per nebbia», con la regione, l'ora e «Aeronautica Militare»; il foglio con le finestre e «Cosa vuol dire»; un luogo in una regione senza segnalazioni non mostra niente; un luogo fuori dall'Italia non mostra niente; la riga va via da sola all'ora della scadenza. Il distintivo giallo sul fondo della card, di giorno e di notte, e su One UI. **Visto dal committente il 4 dic 2026** con l'APK della CI (PR #197), per un luogo in Lombardia: la riga «Livello giallo per nebbia» con «Lombardia, dalle 18:00…» («La riga dell'Aeronautica vista sul telefono», 4 dic 2026). Restano il foglio, una regione senza segnalazioni e un luogo all'estero, il distintivo di giorno e di notte, la riga che va via alla scadenza. **Tutti i punti verificati dal committente lo stesso giorno**, «tutto ok» («Il segno al posto del distintivo», 4 dic 2026); resta da vedere sul telefono il segno nuovo, e stasera la riga che passa a «fino a domani alle 08:00». **Segnata fatta dal committente il 4 dic 2026** («Tutti i test vecchi di questa fase segnali come fatti»; «Le prove vecchie della Fase 20, segnate fatte»).
- [x] **20.2** Avvisi: la card della Protezione Civile dice anche i livelli dell'Aeronautica, con l'assenza detta («Nessun fenomeno intenso segnalato per la Lombardia») e l'età quando la lettura è vecchia. Su Oggi l'assenza resta silenzio, come per l'allerta: è Avvisi la pagina che risponde «e oggi?» (Fase 20, «I passi»). Fatto il 4 dic 2026 («20.2 — Avvisi dice anche i livelli dell'Aeronautica, e la loro assenza»): una seconda risposta sotto quella dell'allerta, la regione nell'etichetta e non nella frase, l'età dell'ultimo sguardo.
- [x] **20.2, sul telefono** («20.2», «Come è stato verificato»): in Avvisi, per un luogo in Lombardia in un giorno di giallo, sotto la risposta dell'allerta «Lombardia · Aeronautica Militare», «Livello giallo per nebbia» e le sue ore, con il segno giallo; per un luogo in una regione senza segnalazioni «Nessun fenomeno intenso segnalato» e «Letto alle…» con l'ora di un aggiornamento recente; per un luogo all'estero niente sotto l'allerta; il tocco che apre il foglio, e per la regione tranquilla il foglio che dice «Nessun fenomeno intenso segnalato per la regione.»; un luogo in Italia appena aggiunto, che dice «Ancora nessuna lettura» finché non si aggiorna; il filo fra le due risposte, di giorno e di notte; il telefono lasciato senza rete più di sei ore, che dice «Livelli non aggiornati». **Visto dal committente il 4 dic 2026**: «Fatto tutti i test e guardato tutti i punti sul telefono che mi hai indicato ed è tutto ok» («20.3 — La notifica dei livelli e il gradino nella frase»).
- [x] **20.3, sul telefono** (archivio 19, «20.3», «Come è stato verificato»): in Avvisi il gruppo «Aeronautica Militare» sotto «Allerte ufficiali», con l'interruttore acceso e «Avvisami da» su Giallo, di giorno e di notte; in un giorno di giallo per la regione del luogo attivo, la notifica «Livello giallo · Lombardia» che arriva **senza suono**, con «Nebbia, dalle… · Aeronautica Militare», e aperta le finestre, «Cosa vuol dire» e la fonte; che non si ripeta alla sincronizzazione dopo; il tocco che apre Avvisi; nelle impostazioni del telefono i due canali «Aeronautica Militare: giallo» e «…arancione e rosso»; con «Avvisami da» su Arancione, nessuna notifica per un giallo. Il giallo senza suono **confermato dal committente** il 4 dic 2026 («Confermo il giallo senza suono», «20.4»). Un arancione o un rosso veri (la frase dell'hero «Lombardia: livello arancione per…», il suono, la sintesi del mattino) si vedono il giorno che l'Aeronautica ne emette uno. **Segnata fatta dal committente il 4 dic 2026** («Tutti i test vecchi di questa fase segnali come fatti»; «Le prove vecchie della Fase 20, segnate fatte»).
- [x] **20.3** Arancione e rosso: un gradino nella frase dell'hero, e una notifica con il suo interruttore. Se l'interruttore nasce acceso e da quale livello lo decide il committente; il giallo non suona mai (Fase 20, «I passi»). Fatto il 4 dic 2026 («20.3 — La notifica dei livelli e il gradino nella frase»): acceso e dal giallo per decisione del committente; il giallo arriva senza suono, confermato dal committente lo stesso giorno («20.4 — I widget»).
- [x] **20.4** I widget: se e come un arancione o un rosso dell'Aeronautica sta su un widget, accanto al segno dell'allerta (Fase 20, «I passi»). Fatto il 4 dic 2026 («20.4 — I widget»): la frase dei widget prende il gradino di Oggi, nella forma breve con la regione in fondo; nessun chip; il giallo mai su un widget.
- [x] **20.4, sul telefono** (archivio 19, «20.4», «Come è stato verificato»): il giorno che l'Aeronautica emette un arancione o un rosso per la regione di un luogo con un widget «A colpo d'occhio» o «In parole», la frase della card «Livello arancione per … · Regione», la stessa di Oggi in breve, senza chip; che arrivi senza aprire l'app, alla sincronizzazione che porta la lettura nuova; con l'allerta gialla della Protezione Civile lo stesso giorno, il segno giallo dell'allerta sulla sua riga e la frase dell'Aeronautica; un giallo dell'Aeronautica che non cambia niente su nessuna card. **Segnata fatta dal committente il 4 dic 2026** («Tutti i test vecchi di questa fase segnali come fatti»; «Le prove vecchie della Fase 20, segnate fatte»).
- [x] **20.5** La sonda e la misura: il feed nella sonda mensile, accanto al bollettino (`tools/probe_dpc.py`), e tre o quattro settimane registrate per contare quanti giorni un giallo per nebbia è acceso per regione e quante volte i METAR della regione gli danno ragione, il nord Italia per primo (Fase 20, «I passi», «Quel che non è misurato»). Fatti il 4 dic 2026 la sonda e gli strumenti («20.5 — La sonda e la registrazione dei livelli»): `probe_meteoalarm.py` nella sonda mensile, `record_awareness.py` ogni tre ore su un ramo suo, `analyze_awareness.py` contro i METAR. La misura è caduta il 4 dic 2026 per decisione del committente (archivio 20, «I livelli dell'Aeronautica così come sono»): gli strumenti della registrazione sono stati tolti, la sonda resta.
- [x] **20.5, la misura** (archivio 19, «20.5 — La sonda e la registrazione dei livelli», «Quel che resta»): dopo il merge, il primo sguardo del workflow `Record awareness` sul ramo `measurements/awareness-it`; dopo tre settimane almeno, `analyze_awareness.py` sul file, il nord per primo: quanti giorni il giallo per nebbia è acceso per regione, POD, FAR e CSI per ora e per giorno contro i METAR, e le ore del feed. Con quei numeri si rilegge la riga discreta del giallo (se acceso quasi sempre o sbagliato quasi sempre), `AwarenessEngine.StaleAfter` (sei ore, un giudizio) e se l'età di `<updated>` può fare da sentinella nella sonda; poi si decide se il workflow resta o va via. L'archivio di MeteoAlarm non serve: sta dietro un accesso (archivio 20, «L'archivio di MeteoAlarm sta dietro un accesso», 4 dic 2026), e la registrazione in avanti resta la strada. **Non si fa** (4 dic 2026, il committente: «Non farei un check con misure per la nebbia»; «I livelli dell'Aeronautica così come sono»): i livelli si mostrano così come l'emittente li scrive, la registrazione e l'analisi sono tolte, la sonda resta.
- [x] **20.6** La chiusura: le condizioni d'uso di MeteoAlarm rilette prima della release, il testo dell'emittente per livello nel foglio (se regge), le immagini del README se c'è qualcosa da mostrare, la rilettura (Fase 20, «I passi»). Fatto il 4 dic 2026 («20.6 — La chiusura della Fase 20»): il testo dell'Aeronautica nel foglio, la frase sui ritardi, dieci minuti a schermo, «Cosa vuol dire» accorciata nel foglio e tolta dalla notifica; nessuna immagine nuova nel README.
- [x] **20.6, sul telefono** (archivio 19, «20.6 — La chiusura della Fase 20», «Come è stato verificato, e cosa no»): il foglio di un giallo per nebbia con «Cosa vuol dire» in due frasi, sotto il divisore il testo dell'Aeronautica in italiano (e in inglese con l'app in inglese), la fonte con l'ora di emissione, la frase sui ritardi, di giorno e di notte; l'ora di emissione sotto il titolo e non più in fondo, il ripiego su due righe di una regione lunga
(archivio 20, «L'ora di emissione in alto, e la riga dell'Aeronautica allineata», 5 dic 2026), e su Oggi le due
card della stessa famiglia, gialla anche quella dell'Aeronautica, che vanno a capo solo fra una
frase e l'altra, e su Avvisi le due risposte gialle separate (archivio 20, «Le due card dei pericoli, una famiglia
sola», 5 dic 2026); su Oggi l'ora di emissione anche nella card dell'Aeronautica, con l'emittente e
la sua ora su una riga, «emesso alle» su un telefono largo e «ore» su uno stretto, e lo stesso nella
card della Protezione Civile (archivio 20, «L'ora di emissione anche sulla card dell'Aeronautica», 5 dic 2026);
la notifica espansa che arriva fino alla fonte senza tagli; Oggi o Avvisi aperti più di dieci minuti in un giorno di emissione che prendono il livello nuovo senza un tocco; e la riga dell'Aeronautica su Oggi a ogni rientro, da un'altra schermata e dopo aver chiuso l'app, senza refresh (archivio 20, «Oggi perdeva la riga dell'Aeronautica al rientro», 4 dic 2026).
  Segnata fatta dal committente il 9 dic 2026 (archivio 21, «Le prove sul telefono, chiuse»).
- [ ] **I rovesci possibili, dal vivo** (archivio 20, «I rovesci possibili, e il quarto d'ora dell'hero lasciato
  com'è» e «Il rovescio possibile ha il suo disegno», 6 dic 2026): un giorno di rovesci leggeri
  sotto il 60%, la striscia con il sole e due gocce chiare accanto a un'ora di rovescio vero, la
  stessa ora di sera con la luna, l'hero e i widget su quell'ora, la riga della settimana che dice
  «Rovesci» e la frase del giorno aperto che li dice possibili, con le parti del giorno.
- [x] **Le notifiche che vanno a capo fra le frasi, sul telefono e su un tablet** (archivio 20, «Le notifiche
  vanno a capo dove le frasi si separano», 6 dic 2026): sul S24 Ultra la sintesi della sera aperta,
  ogni riga intera o divisa al «·» e mai dentro una frase; il giallo per nebbia dell'Aeronautica
  aperto, con «Nebbia, livello giallo:» sopra le sue finestre e la fonte divisa solo fra
  «Servizio Meteorologico» e «dell'Aeronautica Militare»; su un tablet, in verticale e in
  orizzontale, il grafico alto come sul telefono, allineato al testo, e le righe sotto di lui.
  Segnata fatta dal committente il 9 dic 2026 (archivio 21, «Le prove sul telefono, chiuse»).
- [x] **La frase di oggi e la riga della sera, sul telefono** (archivio 20, «La frase sulla riga di oggi e la riga
  della sera dell'hero», 7 dic 2026):
  - la riga di oggi aperta al mattino, al pomeriggio e la sera, con la frase che dice solo le parti
    che restano;
  - un giorno sereno che dice «per il resto della giornata»;
  - l'hero prima e dopo il tramonto, con «Stanotte · domani» al posto della massima e della minima,
    e senza «Domani tra…» nella frase;
  - dopo mezzanotte, di nuovo la massima e la minima;
  - in italiano, sul S24 Ultra e su un telefono stretto, la riga intera su una riga con la percepita.
  Segnata fatta dal committente il 9 dic 2026 (archivio 21, «Le prove sul telefono, chiuse»).

- [x] **La notifica dell'Aeronautica che parla da adesso, sul telefono** («La notifica
  dell'Aeronautica parla da adesso», archivio 21, 7 dic 2026): la mattina di una nebbia che continua
  dalla notte e ne annuncia una nuova, la notifica dell'emissione delle 10:30 con la riga
  «Nebbia, da domani alle…» (o «dalle…» per la sera), aperta «Nebbia, livello giallo: fino alle
  13:00» sopra la finestra nuova e nessun «ieri»; il foglio che invece tiene la finestra intera,
  con il suo inizio.
  Segnata fatta dal committente il 9 dic 2026 (archivio 21, «Le prove sul telefono, chiuse»).

- [x] **Le notifiche degli avvisi restano vere nel pannello, sul telefono** («Le notifiche degli
  avvisi restano vere finché restano nel pannello», archivio 21, 7 dic 2026): una notifica
  dell'Aeronautica lasciata nel pannello che dopo la fine della sua prima finestra (alla
  sincronizzazione dopo) non la elenca più, e dopo mezzanotte dice le ore con le parole del giorno
  nuovo, senza suono e con l'ora di quando è arrivata; e che sparisce da sola alla fine dell'ultima
  finestra. Una della Protezione Civile arrivata il pomeriggio con «Domani:» che la mattina dopo
  dice «Oggi:» e «bollettino di ieri», e sparisce alla mezzanotte dopo il suo ultimo giorno con un
  livello. Una notifica cancellata a mano che non ritorna.
  Segnata fatta dal committente il 9 dic 2026 (archivio 21, «Le prove sul telefono, chiuse»).

- [x] **Le altre notifiche se ne vanno alla loro ora, sul telefono** («Ogni notifica se ne va
  quando quel che dice è finito», archivio 21, 7 dic 2026): una «Pioggia in arrivo» che sparisce
  quando la pioggia annunciata è finita; il riepilogo della mattina a mezzanotte, quello della
  sera alla mezzanotte che apre il giorno di cui parla; una regola su `current.*` che se ne va alla
  sincronizzazione dopo che la condizione è tornata falsa; un promemoria del cielo che dice «Alle
  18:32» (o il giorno, con l'anticipo di un giorno) e sparisce alla fine del suo momento.
  Segnata fatta dal committente il 9 dic 2026 (archivio 21, «Le prove sul telefono, chiuse»).

- [x] **La frase intera sulle card a una riga, sul telefono** («La frase non si taglia più per
  massima e minima», archivio 21, 7 dic 2026): «In parole» e «A colpo d'occhio» 4×1 con massima e
  minima accese, un giorno con una frase di tre righe («Possibile temporale nel pomeriggio»,
  «Raffiche fino a…»): la frase intera e niente massima e minima; un giorno di due righe: la frase
  e sotto massima e minima, come prima. Con il testo grande del telefono, la frase non tagliata.
  Segnata fatta dal committente il 9 dic 2026 (archivio 21, «Le prove sul telefono, chiuse»).

- [x] **Il nome all'altezza delle etichette della famiglia, sul telefono** («Il nome della località
  all'altezza delle etichette della famiglia», archivio 21, 7 dic 2026): «A colpo d'occhio» 4×1 e
  «In parole» 4×1 sopra le card 2×2 della famiglia, il nome sulla stessa riga delle loro etichette
  e in bianco pieno e in Medium, come le loro etichette (archivio 21, «Il nome della località in
  Medium»), il numero che regge accanto (33 sp); «Cavenago di Brianza» con la posizione intero sul
  4×1 di «In parole»; «A colpo d'occhio» 4×2 con il nome alla
  stessa altezza; una card con i dati vecchi («Aggiornato…» intero, anche con il testo grande del
  telefono); «In parole» 4×1 con l'icona accesa. Con TalkBack (archivio 21, «La review del giorno»):
  sulle card a una riga e sul 4×2 con le ore il nome si legge per primo, poi il numero, poi la frase.
  Dall'8 dic 2026 il nome è in Regular e il numero a 29 sp (casella qui sotto).
  Segnata fatta dal committente il 9 dic 2026, tranne TalkBack, che passa alla casella «Le prove con TalkBack, sul telefono» (archivio 21, «Le prove sul telefono, chiuse»).

- [x] **Il margine basso come quello alto, sul telefono** («Il margine basso come quello alto, e il
  nome intero con il segno della posizione», archivio 21, 8 dic 2026): «A colpo d'occhio» e «In
  parole» 4×1 sotto il widget di Samsung, la linea di base del numero alla distanza dal fondo che
  le maiuscole del nome hanno dall'alto (19,5 dp sullo screenshot), il margine alto com'era;
  «Cavenago di Brianza» con il segno della posizione intero, in Regular; il 4×2 con le ore com'era.
  Con i dati vecchi, «Aggiornato…» intero sotto il numero.
  Segnata fatta dal committente il 9 dic 2026 (archivio 21, «Le prove sul telefono, chiuse»).

- [ ] **«Aggiornato…» con il testo grande, su un 4×1 basso** (archivio 21, 8 dic 2026, «Una cosa
  trovata, non fatta»): su 85 dp, dati vecchi e testo del telefono a 1,15 o più la colonna vuole
  86,9 dp e il segno perde parte della discesa. Da decidere con il committente: il numero sotto il
  suo pavimento a quei testi, o altro.

- [x] **La card dell'Aeronautica sulla posizione, sul telefono** (archivio 21, 8 dic 2026, «La card
  dell'Aeronautica resta sulla pagina della posizione»): con un livello per la regione della
  posizione, un trascinamento su un'altra pagina (all'estero, o in un'altra regione) e il ritorno
  sulla posizione: la card c'è, senza toccare niente e senza passare da Avvisi.
  Segnata fatta dal committente il 9 dic 2026 (archivio 21, «Le prove sul telefono, chiuse»).
- [x] **Il numero a 34 sp, l'icona più grande e i gradi ad anello, sul telefono** (archivio 21,
  8 dic 2026, «Il numero al tetto della famiglia, l'icona più grande e i gradi ad anello»): «A
  colpo d'occhio» 4×1 sotto il widget di Samsung e sopra le card della famiglia, il numero a 34 sp
  come i loro, l'icona dalla riga del nome alla linea di base senza toccare il nome; i gradi un
  anello piccolo sulla cima delle cifre, anche su «In parole» e sul 4×2 con le ore; con i dati
  vecchi l'icona più piccola e intera; con TalkBack la temperatura letta «6°», una volta.
  Segnata fatta dal committente il 9 dic 2026, tranne TalkBack, che passa alla casella «Le prove con TalkBack, sul telefono» (archivio 21, «Le prove sul telefono, chiuse»).
- [x] **L'icona centrata sulle cifre, sul telefono** (archivio 21, 8 dic 2026, «L'icona centrata sulle
  cifre, il numero fermo»): «A colpo d'occhio» 4×1 con una nuvola, un sole e una pioggia, il centro
  dell'icona sul centro delle cifre (stimato ~1 dp sotto), i raggi e le gocce sotto la linea di base
  senza arrivare al bordo, più aria fra il nome e l'icona; con la frase su due righe massima e
  minima ancora sulla linea di base del numero; il 4×2 con le ore com'era.
  Segnata fatta dal committente il 9 dic 2026 (archivio 21, «Le prove sul telefono, chiuse»).
- [x] **La frase del mattino e il gelo della sera, sul telefono** (archivio 21, 9 dic 2026, «La frase
  del mattino e il gelo della sera»): una mattina tranquilla che cambia, sull'hero e su «In parole»
  (la frase del cambio senza il tratto che l'hero mostra, la massima dopo; sulla card la parola
  del cielo di adesso e una proposizione, «Velato, nuvoloso in serata», archivio 21, «La parola di
  adesso sulle card»; sulla «Finestra» con il meteo dell'ora senza la parola, che la riga sopra
  dice già; la lunghezza della frase sulle card la segue il committente nelle settimane di prova); un giorno con il gelo nella notte che viene: niente al mattino, «Gelo stanotte,
  minima … verso le …» dal picco, «più intenso verso le …» dal tramonto con «Stanotte» sull'hero,
  «Gelo verso le …» dopo mezzanotte; il riassunto del mattino con la stessa frase. Dalla review
  (archivio 21, «La review della frase del mattino: mezzogiorno, l'alba e un test»): la notte che
  viene e il domani solo dal picco e da mezzogiorno; «Gelo verso le 09:00» per un minimo dopo l'alba.
  Riaperta lo stesso giorno: è di questa PR, e il committente non l'ha ancora provata (archivio 21,
  «Le prove sul telefono, chiuse»). Provata dal committente con l'APK della CI della PR #212, e
  chiusa lo stesso giorno (archivio 21, «La frase del mattino provata sul telefono»).
- [ ] **Il gelo dell'ora dopo l'alba e la sera che non tace, sul telefono** (archivio 21, 10 dic
  2026, «Il gelo: l'ora dopo l'alba e il picco del giorno intero»): un pomeriggio con la minima
  della notte nell'ora subito dopo l'alba, «Gelo stanotte, minima … verso le 08:00» e dal tramonto
  «più intenso verso le 08:00», sull'hero e sulle card («Gelo stanotte, …°»); una sera in cui
  l'aria risale di un grado (föhn, nubi), con la frase del gelo che resta e nessuna «massima» detta
  di un'ora della sera.
- [x] **Da decidere: le parole del gelo nella notte in cui si è, la brina al mattino e sulle card**
  (archivio 21, 10 dic 2026, «Il gelo: l'ora dopo l'alba e il picco del giorno intero», «Proposto,
  non deciso»): tre proposte della review. Decise e fatte lo stesso giorno (archivio 21, «Le parole
  del gelo, la brina del mattino e la brina sulle card»).
- [ ] **Le parole del gelo, la brina del mattino e sulle card, sul telefono** (archivio 21, 10 dic
  2026, «Le parole del gelo, la brina del mattino e la brina sulle card»): dopo mezzanotte «Gelo,
  più intenso verso le …», sull'hero e sulle card, e quanto è lunga sulle 4×1; una mattina di
  brina con l'aria sopra zero, «Brina stamattina, massima … verso le …» sull'hero fino all'ultima
  ora di brina e poi la frase di prima, e con un cielo che cambia «Brina stamattina, … dal
  pomeriggio» senza la massima (archivio 21, «Le due scelte lasciate al committente»); «Sereno,
  brina stamattina» sulle card, «Brina stamattina» sulla «Finestra» con il meteo dell'ora, e il
  riassunto del mattino con la stessa frase dell'hero; una sera di brina, «… brina stanotte»
  sull'hero anche con la brina già a terra, e «Sereno, brina stanotte» sulle card; un fronte con
  la minima a metà mattina, «Gelo domattina, minima … verso le …».
- [x] **Da decidere: «brina adesso» la sera, e il cambio del cielo nel mattino di brina** (qui
  sotto, 10 dic 2026, «Le parole del gelo, la brina del mattino e la brina sulle card», «Lasciato
  al committente»): due scelte proposte. Decise e fatte lo stesso giorno (archivio 21, «Le due
  scelte lasciate al committente: sempre «brina stanotte», e il cambio dopo la brina»).
- [ ] **Le prove con TalkBack, sul telefono** (archivio 21, 9 dic 2026, «Le prove sul telefono,
  chiuse»; restano fuori dalle prove fatte, il committente per ora non riesce a farle): sulle card a
  una riga e sul 4×2 con le ore il nome si legge per primo, poi il numero, poi la frase (dalla
  casella «Il nome all'altezza delle etichette della famiglia» e da «La review del giorno», 7 dic
  2026); la temperatura letta «6°», una volta, anche con i gradi ad anello (dalla casella «Il
  numero a 34 sp, l'icona più grande e i gradi ad anello», 8 dic 2026).
- [x] **Due luoghi in una casella di notifica della Protezione Civile** (archivio 21, 8 dic 2026, «La
  review»): l'id è `3000 + id % 1000` e la posizione è 3000, così due luoghi con lo stesso resto
  (o un luogo con l'id che finisce in 000 e la posizione) si scrivono sopra, e la riscrittura del
  7 dic toglie o riscrive la notifica dell'uno con i livelli dell'altro. C'era da prima; da decidere
  un id senza collisioni, con quel che resta nel pannello all'aggiornamento.
  Chiusa l'8 dic 2026 (archivio 21, «I sette punti della review, uno per uno», punto 2): ogni luogo
  ha la sua etichetta, e una notifica sotto il vecchio id passa sotto la sua alla prima riscrittura.

- [ ] **Il crash nativo dei test di debug: la causa** (archivio 22, «La CI che cade e passa al
  rilancio», 10 dic 2026). Dal 10 dic 2026 un crash rilanciato lascia la run verde con un avviso e
  il rapporto della JVM tra gli artefatti (`jvm-crash-reports`). Al primo che arriva: leggere lo
  stack nativo in `hs_err_pid*.log` e decidere la correzione alla radice (Robolectric, o la forma
  di `NotificationFitRenderTest`); guardare anche se il crash è nel task del test di resa o in
  quello degli altri, che è quel che l'averlo messo a parte deve dire.

- [x] **L'APK di release dopo l'ambiente di compilazione nuovo, sul telefono** (archivio 22,
  «L'ambiente di compilazione al livello del giorno», 10 dic 2026): l'APK di release della run di
  `main`, installato prima di un tag. Le pagine si aprono e scorrono, i widget si ridisegnano, la
  notifica del mattino arriva, niente di quel che era salvato è perso. Quel che si cerca è un
  crash che ha solo la build minificata (R8 è quello di AGP 9.5; l'ultimo, di settembre, era una
  risorsa Java caricata per nome). Dal passo 2 (targetSdk 37, dieci mesi di Compose, Material 3
  1.5.0): un componente Material che ha cambiato aspetto; le tre fonti che rispondono (previsione,
  bollettino, livelli dell'Aeronautica); la card più grande sul tablet, in verticale e in
  orizzontale, che si ridisegna (il limite di memoria dei widget di Android 17).
  Fatto dal committente l'11 dic 2026 con l'APK di release di `main` dopo le PR da #218 a #221,
  OkHttp 5 compreso (archivio 22, «Le prove sul telefono dopo il controllo»). Quel che chiede un
  telefono con Android 17 passa alla casella qui sotto.

- [ ] **Una notifica coi caratteri grandi, su un telefono con Android 17 o un Pixel** (archivio 22,
  «Dopo l'ambiente nuovo», 10 dic 2026): il riepilogo del mattino espanso coi caratteri a 1,15 e
  a 1,3, nessuna riga che finisce coi puntini. Il modello ridisegnato dà al testo 20 dp in meno;
  il calcolo è corretto sull'immagine di Android 17, non visto su un telefono. Sullo stesso
  telefono, dalla casella chiusa qui sopra: la card più grande che si ridisegna (il limite di
  memoria dei widget di Android 17).

- [x] **I test sull'immagine di Android 17, da decidere** (archivio 22, «Dopo l'ambiente nuovo»,
  10 dic 2026): oggi girano su quella di Android 16 (`sdk=36`), le notifiche su tutte e due. Per
  spostarli: la soglia di `TonightStageTest` (il palco al 59,9% della tela dove il test chiede
  più del 60) e le schermate del README ridisegnate, 14 su 16 diverse di qualche pixel nel
  testo. Prima, se si può, uno sguardo a un telefono con Android 17: il verdetto di stanotte è
  più alto di 4 dp come sull'immagine, o no.
  Deciso dal committente l'11 dic 2026: i test passano all'immagine di Android 17 (archivio 22,
  «I test sull'immagine di Android 17»).

- [ ] **La notifica del README sul modello di Android 17** (archivio 22, «I test sull'immagine di
  Android 17», 11 dic 2026): `notification-summary.png` resta disegnata sull'immagine di Android
  16, perché un test applica il modello di Android 17 senza la tendina che lo colora e la
  linguetta per aprire la notifica esce con la freccia del suo stesso colore. Da ridisegnare
  quando l'immagine la disegna come un telefono, o da lasciare: lo dice uno sguardo alla
  tendina di un Pixel con Android 17.

- [x] **Le deprecazioni di Material 3 1.5 che cambiano qualcosa, da proporre con le immagini** (archivio
  22, «WorkManager 2.12 e la pulizia», 10 dic 2026): `ListItem` in 12 punti (Avvisi, Luoghi,
  Cielo, la guida), la cui forma nuova è il disegno di Material 3 Expressive e non la riga di
  oggi; i tre fogli che si aprono a metà (`ChiaroSheet`, l'evento del cielo, l'arcobaleno), dove
  lo stato nuovo tiene sempre la sosta a metà; lo scorrimento che toglie un luogo, che col
  nuovo `onDismiss` toglie la riga dopo l'animazione e non prima. Ognuna con le immagini prima
  e dopo da un runner; il committente decide.
  Deciso dal committente l'11 dic 2026: si fanno, con le immagini (archivio 22, «Material 3 1.5:
  le righe, i fogli a metà, lo scorrimento»). Due cose scritte qui erano imprecise e sono
  corrette là: la riga nuova non è un altro disegno, e la sosta a metà non cambia quel che si
  vede.

- [ ] **Le righe e lo scorrimento dopo Material 3 1.5, sul telefono** (archivio 22, «Material 3
  1.5: le righe, i fogli a metà, lo scorrimento», 11 dic 2026). Nei luoghi: scorrere via un
  luogo salvato (la riga esce tutta, poi sparisce), «Annulla» (torna al suo posto, ferma), e di
  nuovo via; la croce di una ricerca recente toccata sul bordo; la riga premuta e scorsa a
  metà, che non mostra angoli. I tre fogli che si aprono a metà (un evento del cielo dal
  catalogo, l'arcobaleno, «Cosa guardare» di un avviso): si aprono dove si aprivano e
  salgono interi col dito.

- [x] **Il campo del messaggio di un avviso, sul telefono, prima del merge** (archivio 22, «Il campo
  dei segnaposto sul campo con lo stato», 10 dic 2026; la PR è una bozza per questo). Con la
  tastiera di tutti i giorni, in un avviso con due valori nel messaggio: scrivere prima, dopo e
  tra due chip, con le parole suggerite e con lo scorrimento sui tasti; cancellare un chip col
  tasto della tastiera (deve andarsene intero); toccare un chip (il cursore va a un suo bordo);
  doppio tocco e pressione lunga su un chip e sul testo (la selezione prende il chip intero, il
  menu Taglia/Copia/Incolla funziona); «Aggiungi un valore» col cursore in mezzo al testo;
  chiudere e riaprire l'avviso (il messaggio salvato è quello scritto); ruotare il telefono a
  metà scrittura. Con TalkBack, se c'è tempo: il campo legge le parole e non gli identificativi.
  Fatto dal committente l'11 dic 2026 con l'APK di debug della run della PR, che da quel giorno
  non è più una bozza (archivio 22, «Le prove sul telefono dopo il controllo»). Della lettura con
  TalkBack non ha detto: è della casella «Le prove con TalkBack, sul telefono».
- [x] **Le icone di Chiaro sul telefono: la prova** (archivio 22, «Le icone di Chiaro, la prova: le
  28 condizioni», 11 dic 2026). Fatto dal committente l'11 dic 2026 con l'APK di debug della
  run della PR: «le icone vanno benissimo», e la famiglia si adotta tutta (archivio 22, «Le icone
  di Chiaro: tutta la famiglia»). I punti (3), (4) e (5) di allora passano alla casella che
  segue.
- [ ] **Tutta la famiglia sul telefono** (archivio 22, «Le icone di Chiaro: tutta la famiglia»,
  11 dic 2026). Con l'APK di debug della run della PR, nei due temi: **(1)** le misure negli
  avvisi e nel giorno aperto (vento, neve, gelo, freddo, temporale possibile); **(2)** la
  pagina Cielo, le righe e la guida degli eventi: le fasi della luna (il disco è piccolo quanto
  il sole, 26 unità su 64), la meteora, l'ora blu col suo arco tratteggiato, la luce zodiacale
  che è un bagliore senza contorno; **(3)** i tre disegni delle piante dei pollini e l'UV col
  numero, che la tavola non aveva; **(4)** la barra in basso con la luna della famiglia;
  **(5)** i segni possibili al 60% e il sole sulla scheda dei widget a mezzogiorno, rimasti
  dalla prova. Dal passo che ha tolto la famiglia di prima (archivio 22, «Le icone di Chiaro: la
  famiglia di prima esce dal repo»): **(6)** sulla card Cielo a mezzogiorno il sole misura
  2,62:1 dove quello di prima teneva 3:1, e i toni pieni di goccia, fulmine e nuvola del
  temporale sono sotto: se si legge; **(7)** «A colpo d'occhio» di una riga, le cui misure
  erano tarate sui margini dei disegni di prima: le gocce sotto il piede delle cifre, il sole
  di un rovescio sopra la testa, la nuvola rispetto al bordo delle parole; **(8)** le
  impostazioni senza «Icone meteo» e «Icone animate», e quelle di un widget senza lo stile
  delle icone. Dalla revisione delle dimensioni (archivio 22, «Le icone di Chiaro: la revisione
  delle dimensioni»), che cambia il punto (2), dove il disco della luna e il sole da soli sono
  ora di 36 unità su 64, e il (7), le cui misure sono state riviste: **(9)** il sole e la luna
  da soli, più grandi di come li ha approvati sulla tavola: nella striscia delle ore accanto
  al sole con la nuvola, nelle righe del Cielo, nell'UV; **(10)** «A colpo d'occhio» con le
  ore e coi giorni: i disegni a 36 e 32 dp stanno contro le loro due righe di testo senza
  aria in mezzo, e si guarda se un disegno alto (rovesci, neve) le tocca; **(11)** la lista
  delle ore sulla card stretta a 28 dp e le righe del Cielo a 22; **(12)** sulla card di una
  riga, di notte con rovesci, la punta della luna sotto il nome del luogo (2 dp calcolati,
  la regola ne chiede 3), e la nuvola sul bordo delle parole dopo lo scarto da 6 a 5.
  Provata dal committente l'11 dic 2026 con l'APK della CI, dopo la revisione delle dimensioni:
  «va bene», e «le guardo ancora nei prossimi giorni così vedo bene tutte le varianti e
  affiancamenti»: la casella resta aperta finché non lo dice lui. Dal passo dei segni nella
  griglia e del sole dell'icona (archivio 22, «I segni della famiglia nella griglia dei dettagli»
  e «Il sole dell'icona dell'app nella luce della famiglia»): **(13)** la griglia dei dettagli
  di Oggi nei due temi e nei due abiti: i dieci segni a colori accanto alle etichette, se
  qualcuno grida o sparisce, e sulla tessera in evidenza (azzurra o ambra) la nuvola, la
  nebbia e il sole, i cui contorni misurano lì 2,6:1; le due tessere della guida; **(14)**
  l'icona dell'app sul launcher col sole nell'alone, accanto alle altre icone e alle misure
  piccole (cartella, ricerca, impostazioni), e che l'icona a tema e quella della barra di stato
  sono rimaste coi raggi.
- [x] **La famiglia di prima esce dal repo, e le due impostazioni con lei** (archivio 22, «Le
  icone di Chiaro: tutta la famiglia», «Cosa resta»). Deciso dal committente l'11 dic 2026,
  «Sì, togli tutto», e fatto lo stesso giorno nella stessa PR (archivio 22, «Le icone di Chiaro:
  la famiglia di prima esce dal repo»).
- [x] **Il cielo fermo mentre la pagina scorre: tenerlo o toglierlo** (archivio 22, «Le icone di
  Chiaro: la famiglia di prima esce dal repo», «Il fermo durante lo scorrimento», 11 dic 2026).
  Il fermo delle icone è uscito con le icone animate; lo stesso segnale ferma ancora il cielo
  disegnato mentre la lista, il pager o una striscia delle ore scorrono (DESIGN §3.5).
  **Resta**: deciso dal committente l'11 dic 2026 (archivio 22, «Il cielo resta fermo mentre la
  pagina scorre»).
- [x] **«A colpo d'occhio» di una riga (4×1), il layout, e la sua anteprima nel selettore**
  (archivio 22, «I segni della famiglia nella griglia dei dettagli», «Cosa resta», 11 dic 2026).
  Chiesto dal committente lo stesso giorno, scelto su quattro bozzetti («Variante 4») e fatto
  nella stessa PR, anteprima compresa (archivio 22, «"A colpo d'occhio" di una riga: il disegno
  alto quanto la riga»).
- [ ] **«A colpo d'occhio» di una riga col disegno alto quanto la riga, sul telefono** (archivio
  22, «"A colpo d'occhio" di una riga: il disegno alto quanto la riga», 11 dic 2026). Il
  layout è stato scelto su un bozzetto e misurato dai test su un'immagine, mai visto su un
  launcher. Da guardare: **(1)** il suo 4×1 (~334 × 81 dp, rimisurato il 14 dic 2026; era scritto
  398 × 96): il disegno da 68 dp tra i due
  margini, l'inchiostro della nuvola sul margine delle parole, il 34 sp sopra «Cavenago di
  Brianza» col segno della posizione **intero** a 13 sp, e la frase a destra su due righe con
  la minima e la massima; **(2)** i due margini: la testa delle cifre e il piede del nome alla
  stessa distanza dai bordi (19,4 dp calcolati), col suo carattere di sistema; **(3)** se il
  nome a 13 sp sotto un numero a 34 si legge o è piccolo; **(4)** il 2×1: accanto al disegno
  il nome ha 74 dp e «Cavenago di Brianza» è tagliato, più di prima; **(5)** il 3×1, che non
  ha la frase come prima; **(6)** «A colpo d'occhio» con le ore (4×2): la stessa riga in
  cima, il numero a 29 sp dove era 33; **(7)** di notte con rovesci o neve, il disegno più
  alto (dal 7% al 95% del riquadro) tra i due margini; **(8)** coi dati vecchi, «Aggiornato…»
  sotto il nome e il numero più piccolo; sul 2×1 l'età in forma breve; **(9)** TalkBack: dice
  la temperatura e poi il luogo; **(10)** l'anteprima nel selettore dei widget del launcher.
- [ ] **«Gelo stamattina», sul telefono e dal vivo** (archivio 22, «Gelo stamattina: il mattino che
  gela non tace più», 12 dic 2026). Un mattino con l'aria sotto zero nell'ora in corso: sull'hero
  «Gelo stamattina, …» con il cambio del cielo, o la prossima pioggia, o la massima; sulle card
  «Quasi sereno, gelo stamattina»; sulla «Finestra» con il meteo dell'ora «Gelo stamattina»; il
  riassunto del mattino che apre con il gelo. Quando l'aria torna sopra zero col suolo ancora
  gelato, «Brina stamattina»; dopo l'ultima ora gelata (alle 10:00 al più) la frase di prima. Un
  mattino di brina di un cielo solo con la pioggia nei giorni dopo: «Brina stamattina, prossima
  pioggia …». Il pomeriggio sotto zero resta al numero.
- [ ] **«Gelo stanotte» della sera che gela già, sul telefono e dal vivo** (qui sotto, «Gelo
  stanotte: la sera che gela già», 12 dic 2026). Una sera con l'hero a 0° o meno e la notte che
  gela: sull'hero «…, gelo stanotte» in fondo alla frase tranquilla, sulle card «Sereno, gelo
  stanotte», sulla «Finestra» «Gelo stanotte», nel riassunto della sera «Gelo stanotte.» (o
  «Prossima pioggia …, gelo stanotte.»). Prima, con l'aria sopra zero, «Gelo stanotte, minima …»
  o «Gelo domattina, …» come oggi. Una sera sotto zero con la nebbia in arrivo: la nebbia.
- [x] **Da decidere: il gelo della sera sotto la nebbia in arrivo** (qui sotto, «La review di gelo
  e brina: la parola della settimana e quel che il gelo della sera copre», 12 dic 2026). Misurato:
  nella pianura padana il gradino «Gelo stanotte» copre la nebbia in arrivo in una sera di gelo su
  cinque, e la nebbia coperta c'era due volte su tre. Proposta: il gelo dopo la nebbia nella scala.
  Deciso e fatto lo stesso giorno (qui sotto, «Il gelo dopo la nebbia, e la nebbia gelata»); il gelo
  resta sopra l'ombrello di domani.
- [ ] **La nebbia prima del gelo, sul telefono e dal vivo** (qui sotto, «Il gelo dopo la nebbia, e
  la nebbia gelata», 12 dic 2026): una sera con la nebbia in arrivo e la notte che gela, la frase
  «Nebbia verso le …» (o «Nebbia gelata verso le …» con l'aria sotto zero) e il gelo su «Stanotte»,
  sulla riga di domani («gelo al mattino») e nel riassunto della sera; la riga di domani della
  settimana con «gelo al mattino» dopo una notte di gelo, «brina al mattino» dopo una di brina.
- [ ] **«Gelo stamattina» prima della nebbia della sera, sul telefono** (qui sotto, «Gelo
  stamattina prima della nebbia che viene dopo», 12 dic 2026): un mattino con l'hero sotto zero e
  la nebbia prevista nel pomeriggio o in serata, «Gelo stamattina, …» fino all'ultima ora gelata e
  poi «Nebbia verso le …»; una nebbia gelata dello stesso mattino, «Nebbia gelata verso le …».
- [ ] **La frase dopo la review, sul telefono e dal vivo** (qui sotto, «La frase del giorno dopo la
  review: sei correzioni, la brina misurata, il piano del resto», 13 dic 2026). Un temporale in corso
  («Temporale fino alle … circa») e uno senza pioggia («Temporali possibili verso le …»); una pioggia
  del pomeriggio che va oltre la mezzanotte («Pioggia almeno fino alle …»); una pioggia che diventa
  neve, sull'hero e sulle card; un giorno con l'allerta arancione di domani e un temporale oggi (la
  frase dice il temporale, il chip l'allerta dove la card ha una riga), e uno di sole con l'allerta di
  domani («Allerta arancione domani · temporali» sulle card); una card che cambia frase fra due sync
  senza aprire l'app (l'allarme del ridisegno), e quel che costa in batteria in una giornata.
  Dal 14 dic 2026 (qui sotto, «La review della PR #230»): una burrasca in corso che un temporale
  raccoglie («Raffiche fino a …, temporale verso le …», mai «in calo»); un mattino quieto con
  un'ora da ombrello domani sotto un giorno che resta «Nuvoloso» («Prossima pioggia domani», e dal
  picco «Domani ombrello …»); la card che cambia frase entro dieci minuti dal momento giusto a
  schermo acceso, e che continua a cambiarla con il telefono senza rete da più di tre ore.
- [x] **Il piano dei punti rimasti della review della frase** (qui sotto, stessa sezione, «Il piano
  dei punti rimasti», quattordici passi). Chiuso il 13 dic 2026: tutti fatti o chiusi con la loro
  misura (qui sotto, «Il piano della review della frase: la chiusura»). Il 4 detto all'ora, il 5 non
  adottato, il 12a resta «gelo», il 14 il chip «Arancione domani».
- [ ] **La pioggia delle prossime due ore all'ora, e il chip di domani, sul telefono** (qui sotto, «Il
  piano della review della frase: la chiusura», 13 dic 2026). Dove ci sono i quarti, un pomeriggio
  asciutto con la pioggia in arrivo: «Possibile pioggia debole entro un'ora» e, più lontana, «… verso
  le 16:00» all'ora tonda (dal 14 dic 2026 l'inizio è una possibilità e non dice «almeno fino alle…»:
  qui sotto, «La review della PR #230»); sotto la pioggia, «La pioggia potrebbe smettere entro un'ora», con «poi riprendere»
  se la scheda mostra una pausa; la nota della scheda («anche di un'ora»). Sulle card, un giorno con
  l'allerta solo di domani: «Arancione domani» col segno, e sul 4×1 largo senza il segno se la riga
  è stretta; TalkBack legge «Allerta arancione domani».
- [ ] **Le card la sera, sul telefono** (qui sotto, «Le card: la coppia della sera e i numeri della
  frase», 13 dic 2026, e «… la coppia della sera a parole», 14 dic 2026). Dopo il tramonto, con la
  coppia accesa: a parole su ogni card, «Notte … · domani …» sul 4×1 del committente, «Stanotte …» su
  un 2×2, e a mezzanotte di nuovo le frecce del giorno, senza aprire l'app; una notte di gelo «Gelo
  stanotte» senza il numero sopra la coppia, «Gelo stanotte, minima …» dove la coppia è spenta; un
  giorno di caldo «Domani caldo, percepiti …»; il nome e la nota «Massima e minima» nelle impostazioni
  del widget; un carattere di sistema più grande, dove la coppia scende alla forma più corta.
- [ ] **La percepita accanto alla parola del cielo, sul telefono** (qui sotto, «L'hero: la percepita
  accanto alla parola del cielo», 14 dic 2026): «Sereno · percepiti −1°» sulla stessa linea di base,
  e la riga sotto «Massima … · minima …» o la sera «Stanotte … · domani …»; col testo al 130% una
  parola lunga che manda la percepita su una riga sua; il nastro trascinato, dove la percepita si fa
  da parte e niente si sposta; TalkBack.
- [ ] **L'aria del riepilogo, sul telefono** (qui sotto, «La review del README contro l'app, e l'aria
  del riepilogo», 15 dic 2026): il riepilogo del mattino di un luogo in Europa dice dell'aria lo
  stesso numero del riquadro di Oggi, con la stessa frase.
- [ ] **Il gelo senza l'ora, sul telefono** (qui sotto, «Il gelo senza l'ora della minima», 13 dic
  2026): una sera di gelo, «Gelo stanotte, minima …» dal picco e «Gelo stanotte» dal tramonto; dopo
  mezzanotte con l'aria sopra zero «Gelo stamattina»; il riassunto della sera con «Stanotte minima … ·
  Gelo: …» in una riga o impilata dove le frasi si incontrano; la nebbia in arrivo per parte del giorno.
  Le caselle qui sopra del 9–12 dic 2026 sul gelo e sulla nebbia descrivono le forme di allora, con
  l'ora («minima … verso le …», «più intenso verso le …», «Nebbia verso le …»): le stesse situazioni
  dicono ora le forme senza l'ora, e la prova è quella.

### Da decidere: se e quando

Fuori dalle fasi attive dal 16 nov 2026: il committente non ha ancora deciso se farle, tutte o
alcune, né quando. Niente qui si comincia senza il suo via.

- **Il meteo di Chiaro ad altre app con la trasmissione di Gadgetbridge** (issue #72). Era
  «decisa, da fare quando c'è spazio» (archivio 11, «Il meteo di Chiaro ad altre app: la
  trasmissione di Gadgetbridge», 2 nov 2026); dal 16 nov 2026 il se e il quando tornano da
  decidere. Il come resta quello scritto allora, se si fa: `ACTION_GENERIC_WEATHER`, spenta di
  default, gli stati di Chiaro e non il `weather_code`, nessuna richiesta in più se il job gira
  già, niente coordinate, un intent esplicito per app. L'issue resta aperta: lì è scritto che
  si farà, senza data.
- **Gli avvisi ufficiali fuori dall'Italia, a chiusura garantita** (era lo step 14.12 della
  Fase 14; archivio 07, «Fase 14 — Il motore contro i motori premium», e archivio 08, «14.12
  resta in attesa», 28 ott 2026). Aspettava una base di lettori in Europa; dal 16 nov 2026 non
  è più uno step di una fase.
Uscite da questa lista il 6 dic 2026, il giorno dopo esserci entrate: **l'ora bagnata del modello
fuori dalla pianura padana** e **il quarto d'ora dell'hero nella pianura padana**, rimisurate e
decise (archivio 20, «I rovesci possibili, e il quarto d'ora dell'hero lasciato com'è», 6 dic 2026).

Uscito da questa lista il 19 nov 2026, perché fatto: **il temporale dedotto dalla CAPE** (archivio
15, «La review del motore, punto 4»), partito lo stesso giorno come step 17.4 e 17.5 della Fase
17, una possibilità del giorno e non un pericolo dell'ora (archivio 16, «17.4», «17.5» e «17.8»).

Riletto il 12 dic 2026, all'archivio 22 (il registro aveva passato le 1 000 righe, a PR #225 e #226 unite): le caselle nate dal 10 dic 2026 rimandano all'archivio 22 (`docs/planning/22-dicembre-10-12.md`); nessuna fase è attiva; restano aperte la causa del crash nativo dei test di debug, le prove sul telefono di questi giorni (la notifica coi caratteri grandi su Android 17 o un Pixel, la notifica del README sul modello di Android 17, le righe e lo scorrimento dopo Material 3 1.5, tutta la famiglia delle icone, «A colpo d'occhio» di una riga, «Gelo stamattina» sul telefono e dal vivo) e quelle del 10 dic 2026 (il gelo dell'ora dopo l'alba e la sera che non tace; le parole del gelo, la brina del mattino e sulle card), «Aggiornato…» con il testo grande su un 4×1 basso e le prove con TalkBack, le prove dal vivo delle fasi passate (la nebbia dei due modelli, l'hero nelle ore da 0,1 mm, «Velato», la brina, i rovesci possibili, e la prossima estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre modelli), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 10 dic 2026, all'archivio 21 (il registro aveva passato le 1 000 righe): le caselle nate dal 7 dic 2026 rimandano all'archivio 21 (`docs/planning/21-dicembre-7-10.md`); nessuna fase è attiva; le prove sul telefono fino all'8 dic 2026 sono state segnate fatte dal committente il 9 dic 2026; restano aperte le prove sul telefono del 10 dic 2026 (il gelo dell'ora dopo l'alba e la sera che non tace; le parole del gelo, la brina del mattino e sulle card), «Aggiornato…» con il testo grande su un 4×1 basso e le prove con TalkBack, le prove dal vivo delle fasi passate (la nebbia dei due modelli, l'hero nelle ore da 0,1 mm, «Velato», la brina, i rovesci possibili, e la prossima estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre modelli), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 7 dic 2026, all'archivio 20 (il registro aveva passato le 1 000 righe): le caselle nate dal 4 dic 2026 rimandano all'archivio 20 (`docs/planning/20-dicembre-4-7.md`); la Fase 21 non si fa, e al suo posto sono entrate la frase sulla riga di oggi e la riga della sera dell'hero, con la loro prova sul telefono; nessuna fase è attiva; restano aperte le prove sul telefono del 20.6 (con le card dei pericoli), del cielo dei widget, delle notifiche che vanno a capo e quelle più vecchie (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), le prove dal vivo delle fasi passate (la nebbia dei due modelli, l'hero nelle ore da 0,1 mm, «Velato», la brina, i rovesci possibili, e la prossima estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre modelli), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 4 dic 2026, all'archivio 19, a Fase 20 chiusa (il registro aveva passato le 1 000 righe): le caselle nate dal 2 dic 2026 rimandano all'archivio 19 (`docs/planning/19-dicembre-2-4.md`), dove sta anche la descrizione degli step della Fase 21, pianificata e non iniziata; nessuna fase è attiva; restano aperte la prova sul telefono del 20.6, una prova sul telefono più vecchia (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), le prove dal vivo delle fasi passate (la nebbia dei due modelli, l'hero nelle ore da 0,1 mm, «Velato», la brina, e la prossima estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre modelli), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 2 dic 2026, all'archivio 18, a Fase 19 chiusa (il registro aveva passato le 1 000 righe): le caselle nate dal 23 nov 2026 rimandano all'archivio 18 (`docs/planning/18-novembre-23-dicembre-2.md`); nessuna fase è attiva; restano aperte una prova sul telefono (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), le prove dal vivo delle fasi passate (la nebbia dei due modelli dopo il 30 novembre, l'hero nelle ore da 0,1 mm, «Velato», e la prossima estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre modelli d'estate) e una della Fase 19 (la brina, dal vivo, quest'inverno), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 23 nov 2026, all'archivio 17, a Fase 18 chiusa (il registro aveva passato le 1 000 righe): le caselle nate dal 19 nov 2026 rimandano all'archivio 17 (`docs/planning/17-novembre-19-23.md`); nessuna fase è attiva; restano aperte due prove sul telefono (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), le prove dal vivo delle fasi passate (la nebbia dei due modelli dopo il 30 novembre, l'hero nelle ore da 0,1 mm, «Velato», e la prossima estate il temporale senza la soglia, il temporale possibile e i rovesci) e una della Fase 18 (il cielo dei tre modelli d'estate e nella nebbia), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 19 nov 2026, all'archivio 16, a Fase 17 chiusa (il registro aveva passato le 1 000 righe): le caselle nate dal 17 nov 2026 rimandano all'archivio 16 (`docs/planning/16-novembre-17-19.md`); nessuna fase è attiva; restano aperte due prove sul telefono (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), sei prove dal vivo (la nebbia dei due modelli dopo il 30 novembre, l'hero nelle ore da 0,1 mm, «Velato», e la prossima estate il temporale senza la soglia, il temporale possibile e i rovesci) e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia, e il temporale dedotto dalla CAPE ne è uscito, fatto. Riletto il 17 nov 2026, all'archivio 15, dopo il merge della review del motore (PR #181): le caselle nate dal 16 nov 2026 rimandano all'archivio 15 (`docs/planning/15-novembre-16-17.md`); nessuna fase è attiva; restano aperte una prova sul telefono (l'icona di «A colpo d'occhio» più dentro), tre prove dal vivo (la nebbia dei due modelli dopo il 30 novembre, l'hero nelle ore da 0,1 mm, il temporale senza la soglia la prossima estate), il cielo d'inverno contro il satellite, che aspetta febbraio 2027, e «Velato», misurato e rimandato a una sessione sua, con il passo scritto nell'archivio 15; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge, gli avvisi ufficiali fuori dall'Italia e, dal 17 nov 2026, il temporale dedotto dalla CAPE. Riletto il 16 nov 2026, all'archivio 14, a registro chiuso: le caselle nate dal 12 nov 2026 rimandano all'archivio 14 (`docs/planning/14-novembre-12-16.md`); la Fase 16 e la Fase 14 sono chiuse e nessuna fase è attiva; restano aperte una prova sul telefono (quel che cade nell'hero del Cielo) e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia, che non sono lavoro finché il committente non lo dice. Riletto il 12 nov 2026, all'archivio 13, all'inizio del 16.11: le caselle nate dal 12 nov 2026 rimandano all'archivio 13 (`docs/planning/13-novembre-12.md`), la descrizione degli step della Fase 16 resta nell'archivio 11 (16.11 aperto: «Fase 16», «Gli step»); restano aperte le prove sul telefono (la revisione di Oggi, l'hero, 16.8, 16.9, e 16.10 che decide se «Punta il telefono» si tiene), il peso della cifra da confermare, la trasmissione di Gadgetbridge decisa e da fare, 14.12 in attesa e il cielo d'inverno contro il satellite; due proposte non decise, la nebbia, il temporale e la meteora nella finestra e nell'hero del Cielo, e il fuso della macchina nelle immagini dei widget del README. Riletto il 12 nov 2026, all'archivio 12, all'inizio del 16.8: le caselle nate dal 10 nov 2026 rimandano all'archivio 12 (`docs/planning/12-novembre-10-11.md`), la descrizione degli step della Fase 16 resta nell'archivio 11 (16.8–16.11 aperti: «Fase 16», «Gli step»); restano aperte le prove sul telefono (la revisione di Oggi, l'hero, le due caselle del 16.4, 16.5, 16.6, 16.7, la notte bianca), il peso della cifra e «Costellazioni» accesa da confermare, la trasmissione di Gadgetbridge decisa e da fare, 14.12 in attesa e il cielo d'inverno contro il satellite; due proposte non decise, la nebbia, il temporale e la meteora nella finestra e nell'hero del Cielo, e il fuso della macchina nelle immagini dei widget del README. Riletto il 10 nov 2026, all'archivio 11, all'inizio del 16.3: le caselle nate dal 2 nov 2026 rimandano all'archivio 11 (`docs/planning/11-novembre-2-10.md`), dove sta anche la descrizione degli step della Fase 16 (16.3–16.11 aperti: «Fase 16», «Gli step»); restano aperte le prove sul telefono (la revisione di Oggi, l'hero, 16.1, 16.2), il peso della cifra da confermare, la trasmissione di Gadgetbridge decisa e da fare, 14.12 in attesa e il cielo d'inverno contro il satellite; una proposta non decisa, la nebbia, il temporale e la meteora nella finestra e nell'hero del Cielo. Riletto il 2 nov 2026, all'archivio 10, con la 2.0.0: le caselle chiuse dal 29 ott 2026 (15.13, 15.14) rimandano all'archivio 10 (`docs/planning/10-verso-2.0.0.md`); restano aperte 14.12, in attesa, e il cielo d'inverno contro il satellite, che aspetta dicembre; nessuna proposta non decisa. Riletto il 29 ott 2026, dopo la rilettura della Fase 15: aperte 15.13 e 15.14, la coda; e come prima 14.12, in attesa, e il cielo d'inverno contro il satellite, che aspetta dicembre; nessuna proposta non decisa. Riletto il 29 ott 2026, all'archivio 09: le caselle della Fase 15 sono tutte chiuse (in `docs/planning/09-ottobre-28-29.md`), restano aperte 14.12, in attesa, e il cielo d'inverno contro il satellite, che aspetta dicembre; nessuna proposta non decisa. Riletto il 28 ott 2026, all'archivio 08, lo stesso giorno dell'apertura della Fase 15: le caselle sopra sono della Fase 14 (14.12 in attesa) e della Fase 15 (in `docs/planning/08-ottobre-27-28.md`), nessuna proposta non decisa. Riletto il 27 ott 2026, all'archivio 07: le caselle della Fase 14, nessuna proposta non decisa. Fino al 26 ott 2026 nessuna casella aperta (riletto il 22 ott 2026, all'archivio 06):
le ultime chiuse quel giorno stanno in `docs/planning/06-ottobre-20-22.md`, «Cielo: la finestra
reale nella card Stanotte», «Il widget «Momenti del cielo» va via», «Le notifiche: ogni riga nella
forma che sta in una riga», «Il widget «Le prossime ore» va via».

---

## Registro dal 12 dic 2026, dopo l'archivio 22

## Gelo stanotte: la sera che gela già (committente, 12 dic 2026)

**La richiesta.** Nella review della PR #226 era emersa una lacuna che c'era già: la sera con
l'aria già sotto zero il gradino «Gelo stanotte» tace, per la stessa regola che taceva il mattino
(«se gela adesso lo dice il numero»). Il committente: un esempio reale e un parere onesto, se
aggiunge valore o se gelo e brina diventano «troppo invadenti»; poi, deciso: «Sì, apri la PR con
"gelo stanotte" nella frase tranquilla. L'importante è che siano equilibrate le info visualizzate
e non sbilanciate su alcune condizioni particolari».

**L'esempio reale.** Cavenago, 12 dic 2026, la previsione delle 07:52 passata per il mapper e il
motore veri: «Gelo domattina, minima −1° verso le 09:00» (card «Gelo domattina, −1°») dalle 16:30
alle 20:30; alle 21:30, con l'aria a 0,0°, «Prossima pioggia giovedì» e sulle card «Sereno», fino
a notte. Sull'hero restava «Stanotte −1°»; sulle card niente, che di sera stampano la minima di
oggi. Nell'archivio della brina (inverno, alle 20:30) la frase taceva così in 24 sere in Insubria
(contro 47 in cui lo diceva), 72 nelle valli (contro 59), 224 sull'altopiano (contro 235), e la
notte ha gelato davvero in 24 su 24, 69 su 72, 221 su 224.

**Il parere, che ha cambiato la proposta.** Far parlare il gradino anche quando gela già: no.
Nella scala il gelo sta sopra la nebbia in arrivo, il vento e l'ombrello di domani, e nelle sere
già sotto zero li avrebbe tolti (le sere fredde di nebbia gelata in pianura padana sono frequenti;
quante non si conta, l'archivio non ha né nebbia né pioggia); nei periodi freddi lo avrebbe detto
ogni sera (Chur, cinque sere di fila fra −5° e −8° già alle 20:30) sotto un hero che stampa
«Stanotte −8°»; e avrebbe detto l'ora di un minimo che spesso era adesso (Vaduz, Aigle). Al suo
posto «gelo stanotte» come **seconda metà della frase tranquilla**, nel posto di «brina stanotte»:
detto solo dove la frase non ha altro da dire, senza numero e senza ora. Il valore è più piccolo di
«Gelo stamattina», e sta soprattutto sulle card.

**La domanda: gelo e brina sempre in fondo alla frase, senza togliere niente?** La risposta data
al committente: no, come regola generale. (1) Lo spazio: sulle card c'è posto per la parola del
cielo e una proposizione, e dal 7 dic 2026 la frase intera vince su massima e minima, che
uscirebbero; la riga chiusa del riassunto è una riga sola, e una frase di tre proposizioni non ci
entra, così la forma breve toglierebbe comunque o il gelo o l'altro fatto. (2) La lettura: l'ordine
della frase è la sua priorità, e un gelo in coda a «Ombrello verso le 15:00, schiarisce dopo le
18:00» si legge come un'aggiunta e allunga la frase proprio nei giorni con più da dire. (3) Dove
le due cose insieme contano davvero (la nebbia che gela, la pioggia sul suolo gelato) meritano
parole loro, non una somma. Si può riguardare dopo le prove sul telefono, se un caso vero manca.

**La decisione.** `Headline.Calm.Warmth.Freeze`, «gelo stanotte» («frost tonight»): dal picco del
giorno e da mezzogiorno, quando il numero dell'hero è a 0 °C o meno e l'aria della notte gela anche
nelle ore; sull'hero «Prossima pioggia giovedì, gelo stanotte», sulle card «Sereno, gelo stanotte»,
sulla «Finestra» «Gelo stanotte», nel riassunto della sera. Con l'aria sopra zero resta il gradino
(«Gelo stanotte, minima …», «Gelo domattina, …»); con l'hero sotto zero e le ore della notte sopra,
sotto un cielo sereno e calmo, «brina stanotte». Il pomeriggio sotto zero, prima del picco, resta
al numero. Cambia, per la sera, la regola «se gela adesso lo dice il numero» (archivio 21, «La
frase del mattino e il gelo della sera»; archivio 22, «Gelo stamattina: il mattino che gela non
tace più»), nella forma della frase tranquilla e non della scala.

**Dove sta scritto.** `HeadlineEngine` (`calm`, `Headline.Calm.Warmth.Freeze`), `HeadlineText`
(`calm`, `frostRes`), le stringhe IT/EN (`headline_calm_freeze_tonight`, la guida «La frase»);
STATES §7, DESIGN §8.1 (la riga della brina), VISION §3, il CHANGELOG.

**Come è stato verificato.** `HeadlineEngineTest` (la sera sotto zero: il gradino tace e la frase
tranquilla dice il gelo, anche dal tramonto; sopra zero il gradino come prima; la nebbia in arrivo
prima; l'hero sotto zero sopra una notte che resta sopra zero, al sereno, «brina stanotte»),
`CalmTextTest` (IT), `WindowWeatherTest` (EN, card e «Finestra»), `AlertNotifierTest` (il
riassunto della sera, sotto e sopra zero). La sera di Cavenago ripassata col codice nuovo: «Gelo
domattina, minima −1° verso le 09:00» fino alle 20:30, «Prossima pioggia giovedì, gelo stanotte» e
«Sereno, gelo stanotte» dalle 21:30; una sera sotto zero con la nebbia alle 23:00 dice «Nebbia
verso le 23:00». Le immagini del README non cambiano: la registrazione di Milano è un mattino.

**La review della PR #227** (committente, 12 dic 2026, «Fai una review di controllo della PR #227
prima di mergiare»): un caso corretto. «gelo stanotte» guardava l'aria della notte compresa l'ora
in corso: una sera a −0,3° con un fronte che porta la notte sopra zero avrebbe detto «gelo
stanotte» di una notte che non gela. Ora chiede anche un'ora della notte **dopo** quella in corso a
0 °C o meno (`nightFreezesLater`, fino alle 10:00 del mattino dopo), con il suo test. E un numero
nel commento di `Warmth.Freeze`: «dal 96 al 100 su cento», non dal 97.

**La forbice di domani prima del tramonto** (committente, 12 dic 2026, «Questa forbice la consideri
giusta?», poi «Sì, aggiungi la correzione alla PR #227»). Dal picco del giorno al tramonto «gelo
stanotte» prendeva il posto di «domani tra −6° e 0°». In quelle ore, con l'hero già sotto zero, il
gelo lo dice il numero, e la forbice è l'unica cosa nella frase che dice quanto scende la notte e se
domani disgela (prima del tramonto l'hero stampa massima e minima di oggi); contraddiceva anche la
regola scritta qui sopra, «il pomeriggio sotto zero resta al numero». Contato sull'archivio della
brina: pomeriggi d'inverno già sotto zero fra il picco e il tramonto, con la notte che gela, 0 su
450 in Insubria, 41 su 540 nelle valli, 104 su 1 080 sull'altopiano. **Ora «gelo stanotte» parte
dal tramonto** (`HeadlineEngine.afterSunset`, il tramonto del luogo; un giorno senza tramonto conta
come sera), quando l'hero passa a «Stanotte … · domani …»; prima la forbice resta, e le card dicono
la parola del cielo come in ogni pomeriggio sotto zero. La brina resta dal picco (2 dic 2026): lì
l'aria è sopra zero e il numero non la dice. Il test: una giornata di ghiaccio alle 15:30 tiene la
forbice, alle 17:30 dice il gelo.

## La review di gelo e brina: la parola della settimana e quel che il gelo della sera copre (committente, 12 dic 2026)

**La richiesta.** Dopo la PR #227 il committente ha chiesto una review di come gelo e brina sono
«vestiti», se sono un valore aggiunto o rumore che ostacola le altre informazioni, da esperto
meteo e guardando le altre app; poi: «Sì, apri la PR dopo la #227 con le due correzioni», cioè la
parola della riga di domani e la misura di quel che il gelo della sera copre.

**La review, in breve** (data al committente in chat; qui le conclusioni). Gelo e brina sono un
valore aggiunto: nessuna delle app grandi ha una parola o uno stato per la brina con l'aria sopra
zero, che è proprio il caso che il numero nasconde; i servizi ufficiali avvisano del gelo solo
nella stagione delle colture (il NWS negli Stati Uniti; MeteoSwiss dal 15 marzo al 31 ottobre,
sotto i 600 m, «perché d'inverno non è insolito»); il bisogno del parabrezza è reale (FrostGuard,
Frost Watch, My Cozy Plant esistono per quello). Sono vestiti bene: nessuna notifica propria,
nessun colore, nessuna icona, nessun numero ripetuto, la brina e il gelo del mattino e della sera
nella frase tranquilla. D'inverno se ne parla spesso (sull'archivio della brina in almeno un momento
del giorno il 54% dei giorni in Insubria, il 64% nelle valli, fino a 19–22 giorni di fila): possono
dirlo spesso solo perché lo dicono sottovoce. Le quattro cose trovate: (1) la riga di domani diceva
«brina» di una notte di gelo, corretta qui sotto; (2) il gelo della sera nella scala sta sopra la
nebbia in arrivo e l'ombrello di domani, misurato qui sotto; (3) la sera su Oggi il gelo si legge
tre volte (la frase, «Stanotte −4°», la riga di domani), da guardare sul telefono; (4) la brina
detta senza riserve fuori dalla pianura (sull'altopiano giusta una volta su due), lasciata com'è.

**1. «Gelo al mattino» sulla riga di domani.** La riga di domani della settimana chiudeva con
«brina al mattino» anche quando l'aria della notte gela: sotto un hero che diceva «Gelo stanotte,
minima −4°» e un riassunto che diceva «Gelo: ghiaccio sui vetri». Ora, quando l'aria della notte
(dalle 18 alle 10) scende a 0 °C o meno, «gelo al mattino» («frost in the morning»): `WeekDay.
freeze`, `OpenDaySentence.Sentence.freeze`, la stringa `open_day_freeze`. Il resto non cambia: solo
la riga di domani, solo le notti in cui la regola della brina scatta.

**2. La misura: quel che il gelo della sera copre.** `tools/analyze_against_metar.py
--frost-ladder` sull'archivio dell'inverno che c'è già (`tools/measurements/metar-2025-12-01-2026-
01-31.json.gz`, 26 aeroporti, sette nella pianura padana, la previsione del giorno stesso, i
METAR; zero chiamate). Letto alle 18:30, 20:30 e 22:30 come lo legge `HeadlineEngine`: il gelo
detto è l'ora sopra zero e la notte fino alle 10 a 0 °C o meno; la nebbia è quella dei due modelli
(regola 5), l'ombrello un'ora bagnata al 70% o più, la pioggia possibile al 50%. Fuori le sere in
cui la scala parla prima del gelo. Pianura padana, dicembre–gennaio:

| ora | sere | «Gelo stanotte» detto | copre qualcosa | nebbia in arrivo | ombrello domani | aria a 0 o meno vista | nebbia coperta, vista | pioggia coperta, vista |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| 18:30 | 420 | 122 | 26 | 19 | 10 | 94% | 12/19 | 10/10 |
| 20:30 | 420 | 98 | 24 | 18 | 10 | 92% | 12/18 | 10/10 |
| 22:30 | 420 | 76 | 18 | 14 | 8 | 89% | 11/14 | 8/8 |

Altrove in Europa lo stesso verso (alle 20:30 80 sere di gelo, 17 con la nebbia coperta, 10 con
l'ombrello). Il vento forte e la pioggia possibile di oggi non sono quasi mai sotto il gelo.
**La lettura**: in una sera di gelo su quattro il gradino copre qualcosa; nella pianura padana in
una su cinque è la nebbia in arrivo, vista davvero due volte su tre, e in una su dieci l'ombrello
di domani, con la pioggia arrivata tutte le volte. Il gelo coperto avrebbe altre tre superfici
(«Stanotte −2°» sull'hero dal tramonto, «gelo al mattino» sulla riga di domani, «Gelo: ghiaccio sui
vetri» nel riassunto della sera); la nebbia in arrivo nessuna (solo l'icona nella striscia delle
ore); l'ombrello di domani la riga di domani.

**Proposto, non deciso** (la casella in «Aperto»): nella scala il gelo dopo la nebbia in arrivo.
L'ombrello di domani resta sotto il gelo: tutti e due hanno un'altra superficie, e il gelo viene
prima nel tempo (la notte, poi il pomeriggio). Da decidere con il committente.

**Dove sta scritto.** `TodayUiState` (`WeekDay.freeze`), `OpenDaySentence`, `OpenDaySentenceText`, le
stringhe IT/EN (`open_day_freeze`); `tools/analyze_against_metar.py` (`--frost-ladder`); STATES §7,
DESIGN §8.1, il CHANGELOG.

**Come è stato verificato.** `OpenDaySentenceTextTest` («Sereno tutto il giorno, gelo al
mattino»), `TodayStateBuilderTest` (la notte a +2° è «brina», a −1° «gelo», sulla riga di domani
sola). La misura si rifà con il comando sopra, in pochi secondi.

## Il gelo dopo la nebbia, e la nebbia gelata (committente, 12 dic 2026)

**La richiesta.** «Sì, metti il gelo della sera dopo la nebbia. Ma prima vorrei rivalutare se
metterlo anche dopo la pioggia di domani. Il fatto che compare nella notifica della sera e in altri
punti mi fa pensare che forse è meglio spostarla in basso, solo dove non copre niente di più
importante e più probabile che si avveri. Cosa ne pensi tu onestamente, in qualità di esperto
meteo? E per la brina pensi si possa dire la stessa cosa?»

**Il gelo dopo la nebbia, fatto.** Nella scala di `HeadlineEngine.headline` la nebbia in arrivo
(entro dodici ore, mentre adesso non c'è) viene prima del gelo della notte, nella notte in cui si è
come in quella che viene. Il perché, dalla misura qui sopra: la nebbia è quel che la guida di
stasera incontra per prima, e nient'altro sulla pagina la dice (solo l'icona nella striscia delle
ore), dove il gelo ha «Stanotte −2°» sull'hero, «gelo al mattino» sulla riga di domani e «Gelo:
ghiaccio sui vetri» nel riassunto della sera. **La nebbia gelata col suo nome**: quando l'ora della
nebbia è a 0 °C o meno (lo stato del motore, codice 48) la frase dice «Nebbia gelata verso le 23:00»
(«Freezing fog around 23:00»), così il gelo resta detto nelle parole che l'ora ha già: sulla misura,
7 delle 18 nebbie coperte alle 20:30 nella pianura padana (`--frost-ladder`, la colonna «nebbia
coperta: gelata»). Nelle altre 11 la nebbia arriva sopra zero e il gelo dopo: la frase dice la
nebbia, e il gelo sta nelle altre tre superfici.

**Il gelo sopra l'ombrello di domani, il parere dato al committente.** Non lo sposterei sotto. (1)
Probabilità: il gelo detto è giusto il 92% delle volte (aria osservata a 0 °C o meno nella notte,
pianura padana alle 20:30); l'ombrello è un'ora bagnata al 70% o più, e le 10 coperte su 10 della
misura sono un campione piccolo: non è più probabile del gelo. (2) Il tempo per agire: il gelo si
affronta stasera (coprire il parabrezza, mettere al riparo le piante, decidere di uscire prima),
mentre la pioggia di domani la frase la dice comunque domattina, in cima alla scala («Ombrello verso
le 14:00», il gradino 3), e stasera la dicono già la riga di domani della settimana e la riga
«domani» del riassunto della sera. (3) Importanza: la pioggia riguarda più persone, il gelo è più
pericoloso (il ghiaccio in strada) e più urgente la sera. Il criterio «solo dove non copre niente di
più importante e più probabile» è giusto, e con la nebbia è soddisfatto; con l'ombrello di domani no.

**La brina.** Lo stesso criterio la tiene già dove il committente la vuole: «brina stanotte», «Brina
stamattina», «Gelo stamattina» e «gelo stanotte» sono la frase tranquilla, sotto ogni gradino, e non
coprono niente (la nebbia, il vento, la pioggia di oggi e di domani vengono prima). È giusto così,
anche perché la brina è meno sicura del gelo (giusta due volte su tre la sera, tre su quattro il
mattino in Insubria). Nessun cambio.

**La review della PR #228** (committente, 12 dic 2026, «Fai una review di controllo della PR #228
prima di mergiare»): un difetto trovato e corretto. La nebbia guarda dodici ore avanti a qualunque
ora, e messa sempre prima del gelo scavalcava anche il gelo imminente del mattino: alle 07:30, con
l'aria a +0,5° e −1° alle 08:00, una nebbia alle 18:00 diceva «Nebbia verso le 18:00» al posto di
«Gelo, più intenso verso le 08:00». **Ora nebbia e gelo sono detti nell'ordine in cui arrivano**,
la ragione stessa dello spostamento (la nebbia è quel che si incontra prima): la nebbia prima del
gelo quando arriva entro l'ora in cui l'aria comincia a gelare; la nebbia gelata, che dice anche il
gelo, entro l'ora più fredda della notte; altrimenti il gelo. Sulla misura (`--frost-ladder`, la
colonna «nebbia coperta: detta prima»), alle 20:30 nella pianura padana 16 delle 18 nebbie coperte
sono dette prima; le altre 2 sono nebbie che arrivano con l'aria già sotto zero, e lì resta il gelo.
I test: la nebbia delle 23:00 prima del gelo che comincia alle 04:00; la nebbia delle 06:00, dopo
l'inizio del gelo, no; quella delle 03:00 sì; il gelo delle 08:00 del mattino sopra la nebbia delle
18:00.

**Dove sta scritto.** `HeadlineEngine` (la scala, `Headline.Fog.freezing`), `HeadlineText`, le
stringhe IT/EN (`headline_fog_freezing`); `tools/analyze_against_metar.py --frost-ladder` (la
colonna della nebbia gelata e di quella detta prima); STATES §7, DESIGN §8.1, il CHANGELOG.

**Come è stato verificato.** `HeadlineEngineTest` (la nebbia alle 23:00 prima del gelo delle 05:00;
senza nebbia il gelo come prima; la nebbia a −1°, codice 48, gelata), `FrostTextTest` («Nebbia
gelata verso le 23:00», «Nebbia verso le 23:00»); la suite intera e il lint.

## Gelo stamattina prima della nebbia che viene dopo (committente, 12 dic 2026)

**La richiesta.** Dalla review della PR #228 («Da sapere, non bloccante»): al mattino, con l'aria già
sotto zero, una nebbia prevista entro dodici ore passava davanti a «Gelo stamattina» (alle 07:30,
con −2° e la nebbia alle 18:00, «Nebbia verso le 18:00»). Il committente: «Sì, apri la PR per "Gelo
stamattina" prima della nebbia. Pensavo fosse una modifica già fatta ad inizio di questa chat ma
forse mi sbaglio». Non lo era: «Gelo stamattina» è entrato nella frase tranquilla (archivio 22,
«Gelo stamattina: il mattino che gela non tace più»), sotto ogni gradino, e la nebbia è un gradino.

**La correzione.** Il principio di «Il gelo dopo la nebbia» (qui sopra), quel che arriva prima
prima, vale anche per il gelo del mattino: prima delle 10:00, con il numero dell'hero a 0 °C o
meno, la nebbia in arrivo non è detta e la frase tranquilla dice «Gelo stamattina, …»; dopo l'ultima
ora gelata (alle 10:00 al più) torna «Nebbia verso le …». Una nebbia gelata dello stesso mattino,
che dice anche il gelo, resta prima: «Nebbia gelata verso le 08:00». La brina del mattino resta dov'è,
in fondo alla frase tranquilla: è meno sicura del gelo e il committente l'ha voluta lì.

**Quanto spesso.** Raro: `--frost-ladder` ha ora anche il mattino («Il mattino che gela e la nebbia
più tardi»). Nella pianura padana, inverno 2025-26, alle 07:30 l'aria gelava in 105 mattine su 420,
la nebbia arrivava entro dodici ore in 3, e in 2 di queste non era gelata del mattino: le due
mattine che cambiano. Altrove 6 su 315. Spesso al mattino la nebbia c'è già, e il suo gradino tace.

**Dove sta scritto.** `HeadlineEngine.headline` (la nebbia in arrivo, con la condizione del mattino
che gela); `tools/analyze_against_metar.py --frost-ladder`; STATES §7, DESIGN §8.1, il CHANGELOG.

**Come è stato verificato.** `HeadlineEngineTest`, `a morning that already freezes keeps the line
over a later fog`: alle 07:30 a −1,5° con la nebbia alle 18:00 la scala tace e la frase tranquilla
dice il gelo; alle 10:30 la nebbia; una nebbia gelata alle 09:00 «Nebbia gelata verso le 09:00»; con
l'aria sopra zero la nebbia come sempre.

## Gelo e brina nelle notifiche: gli a capo e la riga stretta (committente, 12 dic 2026)

**La richiesta.** «Verifica che le frasi brina e gelo vengano messe nei testi delle notifiche con gli
a capo corretti come avviene per le altre informazioni nelle notifiche».

**Come è stato verificato.** Le notifiche disegnate davvero: il riassunto del mattino e quello della
sera, posti da `AlertNotifier` e decorati dal modello di Android 16 come li mostra la tendina, su
sette casi dalla registrazione di Cavenago del 12 dic 2026 (il mattino che gela, quello di brina, il
gelo con la prossima pioggia, la sera reale con «gelo stanotte», la sera sopra zero con «Gelo
stanotte, minima…», la sera di brina, la nebbia gelata), a 384 dp con i caratteri normali e a 360 dp
al 130%. Una sonda di lavoro, non nel repository.

**Due difetti, corretti.**
1. **La riga della notte della brina andava a capo dentro la frase.** A 384 dp, caratteri normali:
   «Stanotte minima 1° verso le 06:00 · Brina:» sopra «possibile sul vetro dell'auto al mattino»,
   dove quella del gelo si impila dove le frasi si incontrano («Stanotte minima -1° verso le 22:00»
   sopra «Gelo: ghiaccio sui vetri al mattino»). La conseguenza della brina non sta in una riga, e
   una riga che non si impila senza costare righe resta all'a capo della vista (`NotificationFit`,
   6 dic 2026). Ora la riga ha una forma corta (`WeatherText.nightMeaningShort`, le stringhe
   `night_meaning_frost_short` e `night_meaning_freezing_short`): «Brina: possibile sul vetro
   dell'auto», «Gelo: ghiaccio sui vetri», senza «al mattino», che la riga dice già con la notte;
   impilata sta in due righe intere. La lunga resta dove ci sta (un tablet) e nel testo lungo.
2. **Sulla riga stretta la sera lasciava il gelo.** A 360 dp al 130% la riga chiusa della sera
   teneva «Prossima pioggia giovedì.» e perdeva «gelo stanotte» e «brina stanotte», mentre il mattino
   tiene «Gelo stamattina.» (10 dic 2026). Ora la sera fa lo stesso: dopo la frase intera, il gelo o
   la brina della notte soli, poi il periodo asciutto. Il gelo è la cosa da fare stasera; la pioggia
   dei giorni dopo la dicono la riga di domani e la riga «Domani …» del riassunto.

**Quel che resta com'è.** A 360 dp al 130% vanno a capo tutte le righe lunghe, anche «Domani alba
07:54, tramonto 16:38»: è il limite generale di una riga che non sta in nessuna forma, non del gelo.
Nel riassunto della sera la riga chiusa e la riga della notte ripetono la minima del gelo («Gelo
stanotte, minima -4° verso le 06:00» e «Stanotte minima -4° verso le 06:00 · Gelo: …»): il limite
accettato il 9 dic 2026, la riga chiusa deve reggersi da sola.

**Dove sta scritto.** `AlertNotifier` (la riga della notte, le forme della frase), `WeatherText.
nightMeaningShort`, le stringhe IT/EN; STATES §7, DESIGN §8.1.

**I test.** `NotificationFitRenderTest` ha due casi nuovi, la sera di gelo e quella di brina, che
passano per tutti i suoi controlli (nessun puntino di sospensione a ogni larghezza e carattere, un a
capo mai sul punto) e per uno nuovo: dai 384 dp la riga che dice il gelo o la brina non va mai a
capo dentro la frase; senza la forma corta fallisce sulla brina, in italiano e in inglese.
`AlertNotifierTest`, `on a narrow line the evening keeps its frost, not the dry spell` (360 dp al
130%, grafica nativa, in italiano): «Gelo stanotte.»; senza la correzione «Prossima pioggia sabato.».

## La frase del giorno dopo la review: sei correzioni, la brina misurata, il piano del resto (committente, 13 dic 2026)

**La richiesta.** «Fai una review delle logiche di creazione della frase del giorno nell'hero e dei
widget. Ragiona come esperto meteo e con l'obiettivo di presentare i dati all'utente in modo
coerente con la situazione attuale e futura. […] se vedi regole che ritieni sbagliate dimmelo.»
Sulla review, data in chat in diciannove punti: «Ok, parti con 2, 3, 4, 5, 7 e 18. Vorrei però
sistemarli tutti e cambiare le regole dove serve. Per i rimanenti prepara un piano dettagliato e li
sistemiamo successivamente. Nel punto 17 dici che la brina viene da una regola che non considera
l'umidità: correggi la regola per renderla più corretta. Anche altre regole che hai visto che non
sono corrette sistemale, per dare valore aggiunto all'app.» Le regole sbagliate che restano sono
nel piano qui sotto, ciascuna con la sua proposta: quelle che cambiano una regola misurata o una
parola di più superfici chiedono una misura o una scelta del committente prima di entrare.

**La review, in breve** (le conclusioni; i punti col numero della chat). L'impianto regge: un
motore senza lingua, la frase vuota come risposta, le soglie misurate, l'adesso dell'hero. Tre
difetti di fondo: la scala non guarda quanto è lontano un evento (1); la frase dice ore precise
dove l'app stessa ha misurato che l'ora non regge (8, 9, 10); alcune situazioni in corso o che
cambiano erano dette male (2, 3, 4, 5, 6). Sulle card la frase restava ferma fino al sync dopo
(18) e l'allerta di domani perdeva «domani» (7).

### Fatto

1. **Il temporale senza pioggia si dice possibile** (punto 2). Un'ora col codice di temporale e
   senza pioggia misurabile è lo stato 1095, «Temporali possibili» sull'icona e nella notifica; il
   gradino del maltempo diceva «Temporale verso le 15:00», una certezza. Ora «Temporali possibili
   verso le 15:00» («Thunderstorms possible around 15:00»), la parola dell'ora, come la notifica
   (`Headline.Severe.possible`).
2. **Il maltempo in corso dice quando finisce** (punto 3). Il gradino leggeva le ore dopo quella
   in corso, e un temporale che c'era già si annunciava all'ora dopo: «Temporale verso le 15:00»
   mentre tuonava. Ora, quando l'adesso dell'hero (lo stato del blocco `current` con la sua
   probabilità, o la sua raffica alla soglia del luogo) è già quel pericolo, la frase dice la
   prima ora che non lo è: «Temporale fino alle 16:00 circa», «Pioggia forte fino alle…», «Neve
   fitta…», «Pioggia gelata…», «Raffiche fino a 92 km/h, in calo verso le 18:00»; senza fine nelle
   dodici ore, dove finisce la finestra: «Temporale almeno fino alle 02:00», «Raffiche fino a
   92 km/h, ancora alle 02:00». Una forma sola per la pagina e per le card
   (`Headline.Severe.ongoing`, `lasting`).
3. **«Per il resto della giornata» solo quando è vero** (punto 4). Voleva dire «nessuna fine nelle
   dodici ore»: alle 03:00 lo diceva di una pioggia che smetteva alle 16:00. Ora la fine si cerca
   fino a mezzanotte, o dodici ore se è più lontano; la frase dice il resto della giornata solo di
   una finestra che arriva a mezzanotte con la pioggia ancora in corso (prima di mezzogiorno), e
   altrimenti dove finisce: «Pioggia almeno fino alle 02:00» (`Headline.WetNow.atLeastUntil`).
4. **La pioggia che diventa neve** (punto 5). La fine della pioggia era la prima ora senza niente
   che cade, e la neve è qualcosa: con pioggia adesso, neve dalle 17 e asciutto alle 22, la frase
   diceva «La pioggia dovrebbe smettere verso le 22:00». Ora quel che cade si legge su tutto
   l'episodio, e il cambio si dice dall'ora in cui tiene (due ore bagnate di fila dell'altra
   fase, o l'ultima dell'episodio; l'ora di pioggia mista fra pioggia e neve è del cambio, e la
   neve si dice da quando tiene; un'ora di neve fra due di pioggia non è un cambio): «Neve dalle
   17:00, fino alle 22:00 circa» sotto l'hero che dice «Pioggia»; sulle card «Neve dalle 17:00».
   L'ombrello lo dice al posto della schiarita: «Ombrello verso le 14:00, poi neve dalle 18:00»,
   sulle card «Ombrello verso le 14:00, poi neve». Anche al contrario, la neve che diventa pioggia.
   Nella pianura padana d'inverno è spesso la notizia del giorno (`turnsTo`, `turnsAt`).
5. **L'allerta di domani dopo il temporale di oggi, e «domani» sulle card** (punto 7). L'allerta
   arancione o rossa di domani veniva prima di tutto, e in un giorno con un temporale alle 16 la
   frase parlava di domani. Ora la scala è: l'allerta di oggi; il maltempo del luogo; il livello
   dell'Aeronautica di oggi; l'allerta di domani; il livello di domani. Cambia l'ordine della Fase
   11 (archivio 02, «Fase 11 — Allerte ufficiali, primo strato: la Protezione Civile»: l'allerta
   arancione o rossa prima di tutto) per il solo giorno dopo, e quello del 20.3 (archivio 19, «20.3 —
   La notifica dei livelli e il gradino nella frase»: il livello dopo l'allerta) per il solo livello
   di oggi, che ora viene prima dell'allerta di domani.
   Sulle card la forma breve toglieva il giorno, e in un giorno di sole «Allerta arancione ·
   temporali» si leggeva come di oggi: ora «Allerta arancione domani · temporali», «Livello
   arancione domani per vento · Lombardia» («Orange warning tomorrow · thunderstorms»). Il chip
   dell'allerta sulle card non sparisce più quando la frase dice il temporale di oggi al posto
   dell'allerta di domani: prende una riga sua dove la forma ce l'ha, mai il posto della frase
   (`warningSlot`, `headlineIsWarning`).
6. **Le card ridisegnate quando la frase scade** (punto 18). Le card si ridisegnano al sync, ogni
   ora di norma e ogni due al più, e in mezzo la frase stava ferma: «Pioggia fino alle 15:00 circa»
   alle 16:30, «Ombrello verso le 14:00» sotto la pioggia, «Possibile temporale nel pomeriggio»
   alle 19. Ora, dopo ogni ridisegno, la frase delle card e la riga del meteo della «Finestra» si
   leggono sulla stessa cache ai quarti d'ora delle tre ore dopo, come sarebbero disegnate allora,
   e il primo quarto che dice altro si stringe al minuto (`WidgetData.sentenceChange`,
   `firstChange`); lì si arma **un** allarme, che ridisegna dalla cache (`WidgetSentenceAlarm`,
   `WidgetSentenceReceiver`). Nessuna richiesta di rete; un allarme `RTC`, che non sveglia il
   telefono (una schermata spenta non la guarda nessuno, e l'allarme arriva quando torna accesa),
   inesatto come ogni allarme dell'app, con un codice solo, così il prossimo sostituisce l'ultimo;
   cancellato quando nessuna card cambierebbe o non ci sono card.

   **Una deviazione che il punto ha portato con sé: il blocco letto in un'ora prima.** Letta in
   un istante dopo il cambio d'ora, la stessa cache ha il blocco `current` dell'ora prima, finché
   dopo un'ora non lo sostituisce la previsione per adesso (`CurrentEstimate`). La scala leggeva
   l'ora in corso come quella del blocco, e il cambio d'ora spostava la frase da solo: «Ombrello
   verso le 14:00» diventava «verso le 15:00» alle 14:01, la pioggia delle 14 non detta; «Pioggia
   fino alle 15:00 circa», letta alle 15:00 col blocco delle 14:10, diventava «fino alle 16:00».
   Ridisegnare allora avrebbe peggiorato la card. Ora, quando il blocco viene da un'ora prima di
   quella in corso e non è una stima, l'ora in corso resta una previsione come le altre dopo il
   blocco, e la scala la legge con loro (`HeadlineEngine.afterBlock`). Vale anche per la pagina
   aperta senza aggiornare (offline, risparmio energetico), con lo stesso motivo.

**Il peso.** Nessuna richiesta nuova e nessuna variabile nuova: le chiamate restano quelle di
prima (9,1 a scaricamento).

### La brina e l'umidità: misurata, la regola resta (punto 17)

**Il dubbio della review.** La parola «brina» promette ghiaccio posato sul vetro, e il ghiaccio si
posa solo se il suolo scende sotto il punto di brina dell'aria; la regola (`MorningFrost`: in
qualche ora `t − 6 × sereno × calma ≤ 0`) non guarda l'umidità, e con l'aria secca il suolo gela
senza brinare. La review lo dava per un difetto.

**La misura** (`python tools/analyze_frost.py --brina`, l'archivio della brina che c'è già,
`tools/measurements/frost-2025-10-01-2026-11-30.json.gz`, zero chiamate). Sulle notti della brina
(l'aria prevista sopra zero tutta la notte) la regola dell'app contro la stessa regola con la
condizione di deposito nella stessa ora: il suolo stimato non più di `d` gradi sopra il punto di
brina della rugiada prevista (Magnus sull'acqua e sul ghiaccio), `d` da 0 a 6. Il bersaglio giusto
per la parola è B, il suolo gelato con la rugiada osservata non più di 1 °C sotto (e B0, con 0 °C).
Heidke sul bersaglio B, giorno 1:

| Fetta, periodo | La regola dell'app | Deposito, `d` = 0 | `d` = 2 | `d` = 3 |
|---|---:|---:|---:|---:|
| Insubria, inverno | 0,45 | 0,42 | 0,45 | 0,45 |
| Insubria, autunno | 0,44 | 0,35 | 0,40 | 0,44 |
| Altopiano, inverno | 0,54 | 0,53 | 0,54 | 0,54 |
| Valli, inverno | 0,48 | 0,39 | 0,47 | 0,48 |
| Montagna, inverno | 0,41 (bias 1,15) | 0,42 (0,83) | 0,44 (1,04) | 0,43 (1,09) |
| Montagna, autunno | 0,60 | 0,53 | 0,58 | 0,60 |
| Pianura e valli, inverno | 0,50 | 0,47 | 0,50 | 0,51 |
| Pianura e valli, autunno | 0,51 | 0,48 | 0,50 | 0,51 |

**La lettura.** In pianura e nelle valli il suolo gelato è quasi sempre saturo (sulle notti della
brina: Insubria 255 su 288, altopiano 647 su 662, valli 478 su 494), e la rugiada prevista, che ha
un suo errore, toglie più notti vere che false: con `d` = 0 la regola peggiora ovunque, da `d` = 3
in su non cambia quasi niente. Solo in montagna d'inverno, dove l'aria è secca (131 su 169), il
deposito toglie un po' di brina detta in più (bias da 1,15 a 1,04 con `d` = 2), e d'autunno perde.
Le false brine della pianura (FAR 0,39 in Insubria d'inverno) vengono dalla copertura e dal vento
previsti, non dall'umidità. **La regola resta com'è**: il dubbio era giusto in fisica, e la misura
dice che dove vivono i lettori di Chiaro non conta. Corregge la review, che lo dava per un difetto.

### Dove sta scritto

`HeadlineEngine` (`severe`, `afterBlock`, `clears`, `turn`, la scala, `Headline.Severe`,
`Headline.WetNow`, `Headline.WetSoon`), `HeadlineText` (`severeUntil`, `wetNow`, l'ombrello, le
forme brevi delle allerte), `WidgetWarning` (`headlineIsWarning`) e le quattro card che lo
chiedono, `WidgetData` (`sentenceChange`, `firstChange`, `contentAt`), `WidgetSentenceAlarm` e il
suo ricevitore nel manifest, `ChiaroWidgets` (`placedIds`, l'allarme dopo ogni ridisegno); le
stringhe IT/EN; `tools/analyze_frost.py` (`--brina`); STATES §7 e §11, DESIGN §8.13 e §8.13b, il
CHANGELOG.

### Come è stato verificato

`HeadlineEngineTest` (il temporale senza pioggia; il temporale in corso, che finisce o va oltre la
finestra; il temporale possibile in corso e quello vero nella corsa; la burrasca in corso con la
sua raffica più forte; l'allerta di domani dopo il temporale di oggi e dopo il livello di oggi, e
quella di oggi ancora prima; la pioggia del pomeriggio oltre la finestra, quella del mattino fino a
mezzanotte, quella della notte che smette alle 16; la pioggia che diventa neve, il nevischio del
cambio e l'ora di neve che non lo è; l'ombrello e la neve dopo; il blocco letto in un'ora prima),
`SevereTextTest`, `WetTextTest` (nuovo), `WarningTextTest`, `AwarenessTextTest`,
`WidgetWarningTest`, `WidgetSentenceChangeTest` (nuovo, il quarto che cambia stretto al minuto);
la suite intera e il lint. Le immagini del README non cambiano: il mattino di Milano registrato non
ha né maltempo, né pioggia in corso, né allerte di domani.

### Il piano dei punti rimasti

Un passo per punto, in ordine di quanto la frase mente oggi; ognuno con la sua misura dove afferma
qualcosa di nuovo sul tempo, con i dati che ci sono già prima di tutto (CLAUDE.md, «Le misure»).

1. **La scala e la distanza nel tempo** (punto 1). Oggi vince il gradino, non l'ora: alle 07:00
   «Ombrello verso le 22:00» copre la nebbia delle 09:00 e il vento delle 10:00; il principio
   «prima quel che viene prima» c'è solo fra nebbia e gelo. **Proposta**: i gradini del giorno
   (ombrello, temporale possibile, caldo, nebbia, gelo, vento, pioggia possibile) in due pesi, il
   pericolo (nebbia, gelo, vento forte, temporale possibile) e il disagio (ombrello, caldo,
   pioggia possibile); a parità di peso vince il più vicino, e un pericolo entro tre ore passa
   davanti a un disagio oltre le sei. **Misura**: `tools/analyze_against_metar.py`, una modalità
   nuova sugli archivi METAR che ci sono (inverno, estate, ottobre; zero chiamate): quante volte
   l'ordine nuovo cambia la frase, e quante volte quel che la frase nuova dice si è visto
   (nebbia, raffiche, pioggia nelle ore dette). **Decide** il committente sui numeri.
2. **Una seconda proposizione, e le combinazioni** (punto 15). La frase tranquilla ha già due metà;
   la scala potrebbe dire il primo gradino e, dopo una virgola, il primo di peso diverso che viene
   prima: «Nebbia fino alle 10:00, ombrello in serata». E una parola propria per le combinazioni
   che sono un pericolo solo: il gelo della notte e la pioggia all'alba sopra uno zero vicino
   («Pioggia su suolo gelato al mattino: strade scivolose»), la nebbia che gela (c'è già).
   **Misura**: quante mattine la pioggia arriva dopo una notte di aria a 0 °C o meno nell'archivio
   dell'inverno, e quante con ghiaccio riportato nei METAR (FZRA, FZDZ, o pioggia con l'aria a
   0 °C o meno). **Decide** il committente la forma e lo spazio sulle card, dove una proposizione
   sola resta.
3. **L'ora solo dove regge** (punto 8). Le righe della settimana non dicono l'ora perché è giusta
   il 65% delle volte già domani; la frase dice «Domani ombrello dalle 15:00», «Gelo domattina,
   minima −1° verso le 09:00», «Nebbia verso le 23:00» a dodici ore. **Proposta**: l'ora entro un
   anticipo da misurare (atteso intorno alle sei ore), oltre la parte del giorno: «Domani ombrello
   nel pomeriggio», «Nebbia in serata», «Gelo domattina, minima −1°». **Misura**: sugli archivi
   METAR, per anticipo in ore, quante volte l'ora detta è giusta entro un'ora per l'ombrello, la
   nebbia (il suo inizio) e il minimo del gelo; la soglia è dove si scende sotto i due terzi, come
   per la frase del giorno aperto. Se gli archivi non hanno abbastanza anticipi (sono la
   previsione del giorno stesso), le corse precedenti di Open-Meteo con il loro peso scritto prima.
4. **Il quarto d'ora detto al minuto** (punto 9). «Tra circa 20 minuti», «a momenti» vengono da
   ICON-D2 a 15 minuti, corse ogni tre ore, non da un radar, e non risultano misurati contro le
   osservazioni. **Proposta**: finché non lo sono, la mezz'ora («verso le 15:30», «entro mezz'ora»)
   e mai «a momenti». **Misura**: i METAR semiorari degli aeroporti dentro ICON-D2 (l'inizio della
   pioggia osservata contro il quarto previsto, scarto in minuti per anticipo); il quarto passato
   della previsione da chiedere all'archivio storico di Open-Meteo, col peso scritto prima.
5. **«Prossima pioggia» e «Asciutto per N giorni»** (punto 10). Basta un'ora con 0,1 mm al 20% per
   dire «Prossima pioggia domani», mentre l'icona di domani vuole 1 mm o tre ore; «Asciutto per i
   prossimi 7 giorni» afferma il secco al settimo giorno su un modello solo. **Proposta**: la
   prossima pioggia è il primo giorno la cui etichetta è precipitazione (la stessa dell'icona);
   il periodo asciutto detto fino al quinto giorno, oltre «asciutto almeno fino a venerdì», o il
   numero tagliato dove la misura dice che la previsione del secco non regge più. **Misura**: le
   corse precedenti a 4–7 giorni contro la pioggia osservata dei METAR (peso da scrivere prima).
6. **L'ombrello sulla finestra, non sull'ora** (punto 11). La probabilità di un'ora non è quella di
   bagnarsi in un pomeriggio; con i rovesci la probabilità oraria resta al 40–60% e la frase scende
   a «Possibile pioggia», sotto nebbia, gelo e vento. **Proposta**: l'ombrello anche quando in tre
   ore ce ne sono due bagnate al 50% o più. **Misura**: sugli archivi METAR, per la regola di oggi
   e per quella nuova, la pioggia osservata nella finestra (POD, FAR, Heidke), per fetta e per
   stagione; zero chiamate. **Decide** il committente sui numeri.
7. **Il temporale possibile accanto all'ombrello** (punto 12). Il rischio dei temporali (fulmini,
   grandine, raffiche) pesa più della pioggia, e oggi l'ombrello lo copre. **Proposta**: quando
   l'ora dell'ombrello cade in una parte del giorno col temporale possibile, «Ombrello verso le
   15:00, possibile qualche temporale». Due fatti già misurati, nessuna misura nuova; sulle card
   la forma breve dell'ombrello.
8. **Il giallo che la frase contraddice** (punto 13). Il giallo resta fuori dalla scala, ma con
   un'allerta gialla per temporali o idrogeologica di oggi, o un livello giallo per pioggia o
   temporali, la frase tranquilla non dice «Asciutto per i prossimi N giorni» né «Quasi sereno dal
   pomeriggio» da sola: lascia la metà che contraddice il banner sotto di lei. Nessuna misura.
9. **La nebbia in corso dice quando si alza** (punto 14). La pioggia in corso e il caldo hanno la
   loro fine, la nebbia no: un mattino padano di nebbia dice solo, se il giorno cambia, «Quasi
   sereno dal pomeriggio». **Proposta**: un gradino «Nebbia fino alle 11:00», la prima ora che non
   è nebbia per lo stato dei due modelli, entro dodici ore; «Nebbia per tutta la giornata» quando
   non si alza. **Misura**: sugli archivi METAR (la visibilità), quante volte la nebbia si alza
   entro un'ora da quella detta; zero chiamate.
10. **«Schiarisce dopo le…»** (punto 6). Il criterio è solo la probabilità sotto il 50%, senza lo
    stato dell'ora, e la parola promette il cielo, non la fine della pioggia. **Proposta**: il
    criterio della pioggia in corso (`clears`, niente che cade e sotto il 50%) e «smette verso le
    18:00» («dry after 18:00»). Nessuna misura: un'incoerenza fra due gradini.
11. **I minori** (punto 16): (a) il vento «fino a» è la raffica della prima ora sopra la soglia,
    non la più forte della corsa: la più forte, come il maltempo (`peakGust`); (b) «Possibile
    pioggia» a −4 °C su un'ora di cielo senza quantità: la fase dalla quota neve dell'ora
    (`snowfallHeightM` contro la quota del luogo) e, dove manca, dall'aria a 1 °C o meno, da
    misurare sugli archivi METAR (la neve osservata in quelle ore); (c) «Domani ombrello dalle
    03:00» detto alle 19: «Stanotte ombrello dalle 03:00»; (d) il caldo: i 32 °C del DWD sono
    sulla sua temperatura percepita (il modello Klima-Michel), non sull'`apparent_temperature` di
    Open-Meteo, un indice diverso; la soglia resta, il commento e STATES lo dicono, e se il
    committente vuole una soglia misurata, sugli archivi d'estate contro un indice ricostruito dai
    METAR (temperatura, umidità, vento).
12. **Le parole** (punto 17, il resto). (a) «Gelo» a −0,3 °C è enfatico: in italiano meteo è
    «gelata», debole fino a −2 °C, moderata fino a −5, forte sotto; tocca la frase, le card, le
    notifiche e le guide, e lo decide il committente. (b) «Vento forte» da 39 km/h è il «vento
    fresco» della scala Beaufort (6); il «forte» è il 7, da 50 km/h: o la soglia a 50, o la parola
    «Vento sostenuto» fra 39 e 49. Lo decide il committente.
13. **Ieri** (regola vista nella review, non numerata in chat). «Massima 12°, 4° più di ieri»
    confronta con la massima che la storia ha scritto ieri, cioè la previsione di ieri per ieri, non
    quel che ieri è stato. **Proposta**: lasciare la regola e chiamarla per quel che è nella guida,
    oppure leggere le ore di ieri della previsione (`past_days=1`), che costa peso: il committente
    sceglie, col peso scritto.
14. **Il chip dell'allerta di domani sulle card** (dal punto 7). Il chip dice «Allerta arancione»
    senza giorno anche quando l'allerta è di domani. **Proposta**: «Domani» davanti al livello, o il
    chip col bordo e senza riempimento per il giorno dopo; da provare sulle card, dove il chip ha
    una misura sua. Nessuna misura meteo.

## Il piano della review della frase: i passi senza misure nuove (committente, 13 dic 2026)

**La richiesta.** Sul piano qui sopra («La frase del giorno dopo la review», «Il piano dei punti
rimasti»): «Procedi così se sei d'accordo. Rimaniamo in questa sezione finché il contesto ce lo
permette. Implementa le altre regole sbagliate sistemate ora; implementa i punti del piano che puoi
qui in questa sessione. Se pensi sia meglio implementarli in altre sezioni dimmelo.» Prima i passi
che non affermano niente di nuovo sul tempo (un'incoerenza fra due gradini, una parola che dice
altro dai numeri) o che hanno già la loro misura; dopo, in sezioni loro, quelli che chiedono una
misura sugli archivi che ci sono.

### Fatto

- **Passo 10, la fine dell'ombrello.** `clearsAt` è la prima ora in cui non cade niente e la
  probabilità è sotto la metà (`clears`, il criterio della pioggia in corso), e la frase dice «fino
  alle … circa» al posto di «schiarisce dopo le …»: «Ombrello verso le 14:00, fino alle 18:00 circa»
  («Umbrella around 14:00, until about 18:00»). Le chiavi `headline_*_soon_clearing` restano, col
  testo nuovo.
- **Passo 7, il temporale possibile con l'ombrello.** Quando l'ora dell'ombrello cade in una parte
  del giorno col temporale possibile (`PossibleStorm.ahead`, la stessa lettura del gradino 3a), la
  frase lo dice come seconda proposizione, prima del cambio di fase e della fine: «Ombrello verso le
  15:00, possibile qualche temporale»; sulle card «…, possibile temporale». Il riassunto del mattino
  non ripete la riga del temporale quando la frase lo dice (`saysStorm`), e `AlertNotifierTest` lo
  dice ora così.
- **Passo 3, l'ora solo dove regge, per domani.** La misura c'è già: l'ora di una corsa bagnata è
  giusta il 65% delle volte un giorno avanti, sotto i due terzi a cui sono state tenute le righe della
  settimana, la parte del giorno il 78% (archivio 10, «La frase del giorno aperto»). L'ombrello di
  domani si dice per parte del giorno: «Domani ombrello nel pomeriggio», «Domani neve al mattino».
  L'ora della notte che viene, prima delle sei, è di stanotte e tiene l'ora come l'ombrello di oggi,
  con l'anticipo di quello (passo 11c): «Stanotte ombrello dalle 03:00», dove alle 19:00 si diceva
  «Domani ombrello dalle 03:00». **Non fatto qui, e perché**: la nebbia a dodici ore e il minimo del
  gelo di domattina. La misura del 31 ott 2026 è sulla pioggia; l'inizio della nebbia e l'ora del
  minimo di un fronte chiedono una misura loro, a un anticipo che gli archivi (le prime ore di ogni
  corsa, e le corse del giorno prima) non hanno: resta nel passo 3 del piano, sul runner.
- **Passo 11a, il vento.** Il numero è il più forte della corsa di ore sopra la soglia, da adesso o
  dall'ora detta, come per la burrasca; e quando la soglia la passano solo le raffiche, col vento
  medio sotto i 39 km/h, la frase dice «Raffiche fino a 66 km/h» («Gusts up to 66 km/h»), nella forma
  della burrasca, e non «Vento forte». **La parola «Vento forte» resta** da 39 km/h (passo 12b): la
  fascia del riquadro del vento comincia lì, «Tieni il cappello», e chiamarla «vento fresco» come la
  scala Beaufort italiana confonderebbe chi legge; quel che era sbagliato era dire «vento forte» di
  un vento che le ore non hanno.
- **Passo 11b, la fase della pioggia possibile.** Un'ora di cielo al 50% o più prende la fase della
  regola 4 (STATES §3): la sua se lo stato ne ha una, l'ora bagnata più vicina entro tre ore, la neve
  a 1 °C o meno. A −4 °C la frase diceva «Possibile pioggia».
- **Passo 5, prima metà: la prossima pioggia.** È il primo giorno la cui etichetta è precipitazione,
  l'icona della sua riga; il periodo asciutto si dice solo se nessuna ora dei giorni dopo ha una goccia
  (e nessun giorno un pericolo). Un'ora da 0,1 mm al 20% diceva «Prossima pioggia domani» sopra una
  riga con l'icona di un cielo e «qualche goccia» nella frase. **La seconda metà** (il periodo asciutto
  ai giorni lontani) chiede la sua misura: sezione sua.
- **Passo 8, il giallo che la frase contraddiceva.** Con l'allerta della Protezione Civile gialla o
  più per oggi (ogni suo pericolo è della pioggia) o il livello della regione giallo o più per
  pioggia, temporali o alluvioni, acceso o in arrivo oggi (`HeadlineEngine.wetWarningToday`), la frase
  tranquilla non dice il periodo asciutto né la prossima pioggia. Il giallo resta fuori dalla scala.
- **Passo 11d, il caldo.** La soglia resta; il commento di `HEAT_FEELS_C` dice che i 32 °C del DWD
  sono sulla sua temperatura percepita (il modello Klima-Michel) e che le ore hanno
  l'`apparent_temperature` di Open-Meteo, un altro indice.

### Non fatto, e perché

- **Passo 12a, «gelo» o «gelata».** Non lo cambierei. «Gelo stanotte», «Gelo stamattina», «gelo al
  mattino» sono parole scelte dal committente fra il 9 e il 12 dic 2026 su tutte le superfici, e
  «gelo notturno» è italiano corrente anche nei bollettini; «gelata» con l'intensità sarebbe più
  tecnico e tocca la frase, le card, le notifiche e le guide. Se il committente lo vuole, è un passo
  suo, solo di parole.
- **Passo 13, ieri.** La massima di ieri è quella che la storia ha scritto l'ultima volta ieri, cioè
  la previsione di ieri sera per le ore già passate di ieri: quasi un'analisi, non una previsione a
  un giorno. Leggere le ore di ieri dal provider (`past_days=1`) costerebbe peso a ogni richiesta per
  un guadagno piccolo. Resta com'è.

### Dove sta scritto

`HeadlineEngine` (`clears` nell'ombrello, `WetSoon.storm`, `WetTomorrow.tonight`, `Wind` e `strong`,
`maybeFalling`, `calm` con `warnings` e `awareness`, `wetWarningToday`), `HeadlineText`,
`OpenDaySentenceText.inPartRes`, `TodayUiState` e `AlertNotifier` (gli avvisi alla frase tranquilla,
`saysStorm`); le stringhe IT/EN (`headline_soon_storm*`, `headline_gusts*`, `headline_*_tonight`,
i testi di `headline_*_soon_clearing` e `headline_*_tomorrow`); STATES §7, il CHANGELOG.

### Come è stato verificato

`HeadlineEngineTest` (il vento della corsa e le raffiche sole; la pioggia possibile sotto zero, e
accanto a un'ora di neve; la fine dell'ombrello dove non cade niente; il temporale con l'ombrello del
pomeriggio e non con quello del mattino; stanotte e domani pomeriggio; il giallo di oggi, della
Protezione Civile e della regione, e quello per nebbia che non conta; un'ora bagnata sotto
un'etichetta di cielo che non è la prossima pioggia; e i casi di prima con l'etichetta di pioggia che
il mapper scrive sul 10), `WetTextTest`, `SevereTextTest`, `AlertNotifierTest`; la suite intera e il
lint prima del commit.

## Il piano della review della frase: le misure (committente, 13 dic 2026)

**La richiesta** è quella della sezione qui sopra. Cinque passi del piano affermavano qualcosa di
nuovo sul tempo e chiedevano una misura: fatte qui, sugli archivi METAR che ci sono (dicembre–gennaio
2025-26, l'estate 2026, 26 set–25 ott 2026; 26 aeroporti, sette in pianura padana), zero chiamate:
`python tools/analyze_against_metar.py --sentence-plan tools/measurements/metar-*.json.gz`, venticinque
secondi. **Il limite, detto**: la previsione è il giorno 1 dell'archivio (le prime ore di ogni corsa,
cucite insieme), più precisa di quella che la frase legge a dodici ore; le corse dei giorni 1–6 hanno
la pioggia ma non la probabilità né la visibilità dei testimoni. Le misure confrontano regole fra
loro, sullo stesso dato.

### 1. L'ombrello sulla finestra (passo 6): la regola resta

Una lettura ogni tre ore, asciutta adesso; l'ombrello detto se la regola trova le sue ore nelle sei
dopo, visto se l'aeroporto vede cadere qualcosa in quelle ore.

| Tutti gli aeroporti | dette | POD | FAR | Heidke |
|---|---:|---:|---:|---:|
| **Oggi: un'ora bagnata al 70%** | 1 130 | 0,26 | 0,10 | **0,37** |
| Un'ora bagnata al 60% | 1 353 | 0,30 | 0,14 | 0,40 |
| Due ore bagnate al 50% su tre | 1 008 | 0,23 | 0,10 | 0,33 |
| Due ore bagnate al 40% su tre | 1 129 | 0,25 | 0,12 | 0,36 |
| Oggi, o due al 50% su tre | 1 250 | 0,28 | 0,12 | 0,39 |

**La lettura.** La finestra non fa meglio dell'ora: da sola fa peggio in ogni fetta, aggiunta alla
regola di oggi guadagna 0,02 con due punti di falsi allarmi in più. Abbassare l'ora al 60% guadagna
0,03 e nel resto d'Italia porta i falsi allarmi dal 13% al 22%; la soglia è anche quella della
notifica «Pioggia in arrivo». La review (punto 11) aveva torto sul rimedio: la regola resta com'è.

### 2. La nebbia che si alza (passo 9): nessun gradino nuovo

Le mattine (06–09) con la nebbia prevista adesso (regola 5) e vista dall'aeroporto: l'ora in cui la
previsione smette di dirla, contro quella in cui l'aeroporto smette di vederla, entro dodici ore.

| | nebbia prevista | vista adesso | coppie | l'ora esatta | entro 1 h | entro 2 h | la parte giusta |
|---|---:|---:|---:|---:|---:|---:|---:|
| Pianura padana | 293 | 100 | 99 | 15% | 52% | 74% | 63% |
| Resto d'Europa | 353 | 162 | 153 | 36% | 67% | 79% | 76% |
| Tutti | 672 | 265 | 255 | 28% | 61% | 77% | 71% |

**La lettura.** L'ora entro un'ora è giusta una volta su due in pianura padana, sotto i due terzi
della frase del giorno aperto: «Nebbia fino alle 11:00» direbbe più di quel che la previsione sa. La
parte del giorno (71%, 63% in pianura) la dice già la frase del mattino quando il giorno cambia
(«Quasi sereno dal pomeriggio»). Nessun gradino. Visto per strada: la nebbia prevista adesso al
mattino è vista dall'aeroporto il 39% delle volte (34% in pianura padana); è lo stato della regola 5,
fuori da questa frase.

### 3. Il periodo asciutto (passo 5): il criterio stretto

Un giorno senza un'ora da 0,1 mm, per anticipo (0 l'archivio, 1–6 le corse precedenti), quante volte
era asciutto: pianura padana 93% al giorno 0, 85% al giorno 6; resto d'Italia 93% e 87%; resto
d'Europa 81% e 67%. «Asciutto per N giorni», detto in un giorno con ogni giorno al suo anticipo:

| | 3 giorni | 5 giorni | 7 giorni |
|---|---:|---:|---:|
| Pianura padana | 85% | 81% | 77% |
| Resto d'Italia | 88% | 86% | 82% |
| Resto d'Europa | 69% | 58% | 60% |
| Resto d'Europa, inverno | 49% | 31% | 27% |
| Tutti | 80% | 74% | 73% |

E al giorno 0, dove l'archivio ha la probabilità: il giorno stretto (nessuna ora da 0,1 mm) è
asciutto l'88% delle volte, quello del motore (nessuna ora da 0,1 mm al 20%) l'82%; d'inverno 82% e
73%.

**La decisione.** Il periodo asciutto si dice solo se **nessuna ora ha una quantità misurabile, a
qualunque probabilità**: il criterio misurato, più stretto di quello di prima (le ore bagnate del
motore), che lo diceva su un giorno su nove in più e sbagliava di più. In Italia la frase sui sette
giorni tiene (77–82%). **Il limite, detto**: nel nord dell'Europa d'inverno il secco previsto non
regge nemmeno a tre giorni, e la pioggia e il codice non bastano a separarlo; con la probabilità
dell'insieme ai giorni lontani si potrebbe, e gli archivi non l'hanno (resta nel piano, sul runner).

### 4. La scala e la distanza (passo 1): raro, nessun cambio

Su 17 098 mattine (06–09), 1 246 avevano l'ombrello di oggi a sei ore o più; in **18** arrivava prima,
entro tre ore, la nebbia (9, vista 8 volte), il vento medio da 39 km/h (8; l'archivio non ha le
raffiche) o il gelo (1). Nessuna in pianura padana. La review (punto 1) dava il caso per strutturale:
è raro, e una regola per diciotto mattine in sei mesi su ventisei aeroporti è più rumore che valore.

### 5. La pioggia su suolo gelato (passo 2): rara, e il pericolo vero ha già il suo nome

Ore del mattino (04–10) di pioggia (bagnata al 20%, non neve) con l'aria a +2 °C o meno dopo dodici
ore con un'ora d'aria a 0 °C o meno, d'inverno e d'ottobre: **69** in tutto, 2 in pianura padana. Il
gelicidio vero (FZRA, FZDZ nel METAR) 7 volte, e le stesse 7 il codice del provider lo prevedeva: è
il «Maltempo» del gelicidio (regola 2), che la frase dice già. La pioggia con l'aria a 0 °C o meno 9.
Una proposizione propria non entra; la seconda proposizione della scala (passo 2) resta senza un
caso che la chieda.

### Che cosa resta del piano, e dove

- **Passo 3, l'ora della nebbia a dodici ore e il minimo di un fronte domattina**: chiedono la
  previsione a 6–12 ore con la visibilità dei testimoni, che gli archivi non hanno. Sul runner, con
  le corse precedenti dei testimoni e il peso scritto prima.
- **Passo 4, il quarto d'ora al minuto**: chiede il quarto d'ora passato della previsione
  (`minutely_15` dall'archivio di Open-Meteo, se lo serve) e i METAR semiorari: sul runner.
- **Passo 5, il nord dell'Europa d'inverno**: la probabilità ai giorni lontani (l'API Ensemble o le
  corse singole), sul runner.
- **Passo 14, il chip dell'allerta di domani sulle card**: da disegnare sulle card con le immagini
  dei widget del README, dove il chip ha una larghezza che oggi non si misura; una sessione sua.
- **Passo 12a, «gelo» o «gelata»**: una scelta del committente; la sezione qui sopra dice perché non
  lo cambierei.
- Chiusi qui: i passi 1, 2, 6, 9 (misurati, nessun cambio), 3 per domani, 5, 7, 8, 10, 11, 12b, 13.

### Dove sta scritto

`tools/analyze_against_metar.py` (`--sentence-plan`, `PlanStation`); `HeadlineEngine.calm` (il
criterio stretto del periodo asciutto); STATES §7; il CHANGELOG. Le immagini del README: la notte
dice «Umbrella tomorrow in the evening» (passo 3, nella sezione qui sopra), rigenerata e guardata; il
README dice «Umbrella around 17:00, until about 19:00» dove diceva «clearing after 19:00».

### Come è stato verificato

`HeadlineEngineTest` (una quantità misurabile a una probabilità bassa non è un periodo asciutto; le
ore di prova hanno ora la loro quantità, un millimetro dove cade qualcosa e zero sotto un cielo); la
suite intera e il lint; la misura si rifà col comando sopra.

## Il piano della review della frase: la sessione sul runner (committente, 13 dic 2026)

**La richiesta.** «Sì, prepara la sessione di misure su GitHub Actions. Dimmi anche di preciso a
cosa servono e quando vengono utilizzate.» I tre passi del piano che chiedevano dati che il repo non
ha: il passo 3 (l'ora della nebbia a dodici ore e il minimo del gelo di domattina), il 4 (il quarto
d'ora al minuto), il 5 nel nord dell'Europa d'inverno.

### Due misure fatte qui invece, e la decisione sulla nebbia

Preparando la sessione, il passo 3 si è deciso sui dati che ci sono già (`--sentence-plan`, parti 6
e 7; zero chiamate), e non va sul runner:

- **L'inizio della nebbia**, letto alle 12, 14, … 22 senza nebbia adesso, sull'archivio: il limite
  **ottimistico**, perché le sue ore vengono da corse di al più sei ore. La nebbia detta entro dodici
  ore non arriva in quattordici il 56% delle volte in pianura padana (51% in tutto); quando arriva,
  l'ora detta è giusta entro un'ora il **38%** (pianura padana) e il 37% in tutto, già fra una e cinque
  ore; la parte del giorno il 65% e il 59%. Se l'ora non regge nemmeno qui, non regge a dodici ore.
  **Fatto**: la nebbia in arrivo si dice per parte del giorno, «Nebbia in serata», «Nebbia stanotte»,
  «Nebbia gelata domattina», «Nebbia in mattinata» («Fog this evening», «Freezing fog tomorrow
  morning»); l'ora resta dentro il motore, per l'ordine con il gelo (`Headline.Fog.tomorrow`,
  `HeadlineText.fogWhen`, le stringhe `headline_when_*`). Le parti sono il pavimento, come per la
  frase del giorno aperto: dicono quel che l'icona della striscia dice già.
- **L'ora della minima di una notte di gelo**, le notti d'inverno e d'ottobre con la minima prevista a
  0 °C o meno, contro l'ora più fredda dei METAR: entro un'ora il 26% in pianura padana un giorno
  prima (30% in tutto); con un criterio largo, all'ora detta l'aeroporto era entro 1 °C dalla sua
  minima, il **50%** in pianura padana e il 64% in tutto (58% e 72% sull'archivio). L'ora del minimo
  non regge. **Proposto, non fatto**: «Gelo stanotte, minima −2°», «Gelo domattina, minima −1°»,
  «Gelo fino al mattino», senza «verso le…». Le parole del gelo sono del committente (9–12 dic 2026)
  e l'ora è anche nella riga della notte delle notifiche, con le sue prove di misura sulle righe
  (`NotificationFitRenderTest`): lo decide lui, e il cambio è un passo suo.

### Che cosa scarica il runner

Due completamenti dei tre archivi METAR che ci sono (inverno 2025-26, estate 2026, ottobre 2026), in
`tools/measure_against_metar.py`, che li aggiunge ai file senza riscaricare niente:

1. **`--add-quarters`, i quarti d'ora** (passo 4): la precipitazione e la neve di `best_match` ogni
   quindici minuti, come l'archivio di Open-Meteo le ha tenute, nei 13 aeroporti dentro la griglia
   dove l'app legge i quarti (ICON-D2 meno il bordo: Linate, Malpensa, Bergamo, Torino, Verona,
   Bologna, Venezia, Zurigo, Monaco, Vienna, Parigi, Amsterdam, Londra). Il log dice per ogni
   aeroporto quanti quarti hanno un valore e in quante ore bagnate i quattro quarti sono uguali:
   se l'archivio servisse l'ora tagliata in quattro, lo dice, e la misura non vale.
   **Peso**: 2 variabili a richiesta, circa **170 chiamate** se il quarto d'ora pesa come l'ora, **680
   al più** se pesa quattro volte.
2. **`--add-witness-wet-runs`, la pioggia dei testimoni per giorno di anticipo** (passo 5): la
   precipitazione di IFS e di UKMO per ogni ora, da zero a sei giorni prima, in tutti i 26
   aeroporti. **Peso**: 7 variabili a richiesta, un modello alla volta, circa **690 chiamate**.

In tutto **circa 860 chiamate, 1 400 al più**, sotto le 10 000 al giorno del piano gratuito; una
pausa di tre secondi fra le richieste, una decina di minuti di runner più le attese di un 429.

### Come si lancia

A mano, dalla scheda **Actions → Measure against METAR → Run workflow**, sul ramo, con la casella
**«sentence_plan»** spuntata e le date vuote. Un push non la lancia: il workflow al push completa solo
quel che manca ai file con i completamenti di prima (zero chiamate oggi). Il runner scarica, lancia le
due analisi (`analyze_against_metar.py --nowcast-timing` e `--sentence-plan`) e il loro testo è nel
log del passo; committa i file sul ramo. Poi una sessione legge i numeri e decide.

### A che cosa serve ciascuna, e quando si usa

Nessuna di queste misure entra nell'app: nessuna chiamata dell'app cambia per farle, e nessun dato
scaricato finisce in un APK. Servono una volta, a decidere una regola; si rifanno solo se il
provider cambia (la sonda mensile lo dice).

- **Il quarto d'ora** decide come la frase in cima a Oggi dice la pioggia delle prossime due ore,
  dove l'app la legge un quarto d'ora alla volta (la pianura padana, il Nord Italia e l'Europa
  centrale). Oggi dice «Pioggia debole tra circa 20 minuti», «a momenti», «La pioggia smette tra circa
  25 minuti»: i minuti vengono da ICON-D2, che gira ogni tre ore, non da un radar, e non sono mai stati
  confrontati con quel che è successo. L'analisi legge ogni mezz'ora, sette minuti dentro un quarto,
  quando non piove: il primo quarto bagnato detto contro il primo METAR o SPECI con qualcosa che
  cade, per anticipo (sotto i dieci minuti, 10–30, 30–60, 1–2 ore). **Decide**: i minuti dove il
  quarto detto è giusto entro un quarto d'ora due volte su tre; la mezz'ora («verso le 15:30») dove
  lo è entro trenta minuti; l'ora altrimenti. **Il limite, detto**: un METAR ogni mezz'ora vede l'inizio
  della pioggia a mezz'ora al più; la misura confronta con l'intervallo fra l'ultimo rapporto asciutto
  e il primo bagnato, ed è severa con i minuti per costruzione. **Si usa** nella frase dell'hero, solo
  sulla pagina (le card non leggono i quarti), quando piove o sta per piovere.
- **La pioggia dei testimoni** decide il periodo asciutto della frase tranquilla, «Asciutto per i
  prossimi 7 giorni», detto nelle giornate senza niente da segnalare. Oggi lo dice `best_match` da
  solo: in Italia è giusto quattro volte su cinque, nel nord dell'Europa d'inverno una su quattro.
  L'analisi rilegge la stessa frase con l'accordo dei modelli: un giorno è asciutto solo se anche IFS
  e UKMO non hanno un'ora da 0,1 mm. **Decide**: se l'accordo porta il nord d'inverno sopra i due terzi
  senza togliere troppe frasi giuste in Italia, il periodo asciutto si legge sui tre modelli; se no
  resta com'è, col limite scritto. **Costa all'app**, se passa: la pioggia dei due testimoni per sette
  giorni nella richiesta dei testimoni, il peso nuovo scritto prima. **Si usa** nella frase tranquilla
  dell'hero e nel riassunto del mattino.

### Dove sta scritto

`tools/measure_against_metar.py` (`--add-quarters`, `--add-witness-wet-runs`, il peso nei commenti),
`tools/analyze_against_metar.py` (`--nowcast-timing`; `--sentence-plan`, parti 3 con l'accordo, 6 e
7), `.github/workflows/measure-against-metar.yml` (l'ingresso `sentence_plan`, il passo che parte solo
a mano); `HeadlineEngine` e `HeadlineText` (la nebbia per parte del giorno), le stringhe IT/EN;
STATES §7, il CHANGELOG.

### Come è stato verificato

L'analisi del quarto d'ora provata qui su quarti finti, fatti dall'orario con una forma (gira, stampa
la tabella e la decisione); quella dei testimoni stampa che manca la loro pioggia finché il runner non
la porta. Il workflow letto come YAML. `FrostTextTest` (la nebbia per parte del giorno: in serata,
stanotte, domattina, in mattinata, e sulle card); la suite e il lint prima del commit.

## Il gelo senza l'ora della minima (committente, 13 dic 2026)

**La richiesta.** Sulla proposta della sezione qui sopra («… la sessione sul runner», «Due misure fatte
qui invece»): «Confermo la tua proposta per il gelo, fallo.» Cambia le forme del 10 dic 2026 (archivio
21, «La frase del mattino e il gelo della sera», e il registro di quei giorni: «più intenso verso le…»,
«minima… verso le…»), tenendone la ragione: l'ora detta era quella della minima, mai l'inizio; ora non
si dice più nessuna delle due.

**La misura** (`analyze_against_metar.py --sentence-plan`, parte 7): le notti d'inverno e d'ottobre con
la minima prevista a 0 °C o meno, un giorno prima; l'ora della minima giusta entro un'ora il 26% delle
volte in pianura padana, il 30% in tutto; all'ora detta l'aeroporto era entro 1 °C dalla sua minima il
50% in pianura padana, il 64% in tutto. Un'ora che regge una volta su due non si dice.

**Fatto.**

- **La frase**: «Gelo stanotte, minima −2°» (dal picco del giorno), «Gelo stanotte» quando l'hero stampa
  già la minima (dal tramonto), «Gelo domattina, minima −1°» (la minima di un fronte dopo l'alba), e
  nella notte in cui si è, dopo mezzanotte, **«Gelo stamattina»**: le stesse parole della frase
  tranquilla quando l'aria gela già. **Una deviazione dalla proposta**: lì era «Gelo fino al mattino»;
  ma in quel caso adesso non gela ancora (l'aria è sopra zero e gela più avanti nel mattino), e
  «fino al mattino» direbbe un gelo in corso. Sulle card le forme brevi non cambiano («Gelo stanotte,
  −2°», «Gelo domattina, −1°»: non avevano l'ora).
- **La riga della notte del riassunto della sera**: «Stanotte minima −4° · Gelo: ghiaccio sui vetri»,
  senza «verso le 06:00», in ogni notte: l'ora della minima di una notte qualunque non è più sicura di
  quella di una notte di gelo. La riga è più corta, e sta in una riga più spesso.
- `Headline.Frost.at` resta, per l'ordine fra la nebbia e il gelo nella scala.

**Dove sta scritto.** `HeadlineText` (il gelo), `HeadlineEngine` (il commento di `Headline.Frost`),
`AlertNotifier` (la riga della notte); le stringhe IT/EN (`headline_frost*`, `notif_detail_night`);
STATES §7, DESIGN §8.1, VISION §3, il CHANGELOG.

**Come è stato verificato.** `FrostTextTest` (le forme in italiano e in inglese, con e senza la minima
dell'hero, sulle card), `AlertNotifierTest` (il riassunto del mattino che apre col gelo: «Frost this
morning.» anche quando è il gradino; la sera senza l'ora), la suite intera con `NotificationFitRenderTest`
(le righe della notte che si impilano dove le frasi si incontrano), il lint.

## Il piano della review della frase: la chiusura (committente, 13 dic 2026)

**La richiesta.** «Lancia tu la misura su GitHub Actions. Concludi i punti aperti. Poi crea la PR
così parte la CI che crea l'APK che installo per provare.»

### Il passo 14, il chip dell'allerta di domani sulle card: fatto

Il chip diceva «Allerta arancione» anche quando il livello più alto era solo di domani, e in un giorno
di sole si leggeva come di oggi. **Disegnato sulle card di riferimento** (un test di lavoro sulle
immagini dei widget del README, non nel repository, in italiano): «Allerta arancione domani» era
tagliata su ogni card tranne la «Finestra» («Allerta arancion…» sul 2×2, sul 4×1 largo, su «A colpo
d'occhio»; «Allerta arancione do…» su «In parole»). **Fatto**: il chip dice «Arancione domani»
(«Orange tomorrow»; «Rossa domani», «Gialla domani»), lungo quanto la forma di oggi, accanto al segno
che dice «allerta»; TalkBack sente «Allerta arancione domani». Sul bordo lontano di una riga larga (il
4×1, la riga di «A colpo d'occhio»), dove la colonna misura ~133 dp e «Arancione domani» col segno 134,
il segno si fa da parte e restano le parole: il livello e il suo giorno sono quel che il chip dice. La
parola di «In parole», che non ha chip, dice lo stesso. Quale giorno è l'allerta lo dice
`WidgetData.warningTomorrow`, come il gradino zero della frase: il livello più alto in nessun giorno
che non sia domani, sul calendario del luogo. `WidgetWarningTomorrowTest`; il lint ha preso un
`LocalDate.ofInstant` (API 34, l'app parte da 33), corretto.

### Il passo 12a, «gelo» o «gelata»: chiuso, resta «gelo»

Chiuso con la raccomandazione data il 13 dic 2026 («Il piano della review della frase: i passi senza
misure nuove», «Non fatto, e perché»): «gelo» è la parola scelta dal committente fra il 9 e il 12 dic
2026 su tutte le superfici, ed è italiano corrente anche nei bollettini («gelo notturno»); dal giorno
stesso le frasi non dicono più l'ora della minima, che era la parte che diceva più del vero.

### La misura sul runner: due corse

Lanciata da qui il 13 dic 2026 (Actions → Measure against METAR, «sentence_plan»). **La prima corsa**
(run 49158256436) andava lenta, fra handshake SSL scaduti e attese: fermata dopo un'ora, aveva già
scaricato **tutti i quarti d'ora** dei tre archivi (13 aeroporti ciascuno, 39 aeroporti-periodo,
quarti calcolati: poche ore tagliate in quattro, che l'analisi salta) e la pioggia dei testimoni
**dell'inverno e dell'estate per intero** e di sei aeroporti d'ottobre; il bot l'ha committata
(`d88002d`). **La seconda** (run 49164962577), per completare ottobre (`--add-witness-wet-runs`
salta quel che c'è), era lenta allo stesso modo: fermata dopo cinquanta minuti con 20 aeroporti
d'ottobre su 26 (`6fcac75`); i sei che mancano (Fiumicino, Monaco, Keflavík, Svalbard, Bari,
Catania) li prende una corsa futura con la stessa casella, se serve. Le decisioni qui sotto sono
lette sui dati della prima; la fetta che decide il passo 5 (il nord dell'Europa d'inverno) era già
intera, e ottobre non la tocca.

### Il passo 4, il quarto d'ora al minuto: fatto, all'ora

`analyze_against_metar.py --nowcast-timing`, esteso oggi con le forme che dicono meno e con la fine.
Una lettura ogni mezz'ora, sette minuti dentro un quarto; il primo quarto bagnato detto (la soglia
dell'app: 0,1 mm/h e il 20% dell'ora) contro l'inizio visto fra l'ultimo METAR o SPECI asciutto e il
primo bagnato; giusto entro una tolleranza se il quarto detto cade in quell'intervallo allargato.
2 559 inizi detti:

| anticipo | dette | niente in 3 h | entro 15 min | entro 30 | entro 60 | «entro un'ora» da ora | l'ora tonda ±60 |
|---|---:|---:|---:|---:|---:|---:|---:|
| sotto i 10 min («a momenti») | 471 | 22% | 59% | 59% | 68% | 68% | 69% |
| 10–30 min | 307 | 21% | 57% | 66% | 73% | 66% | 75% |
| 30–60 min | 699 | 20% | 46% | 64% | 74% | 66% | 73% |
| 1–2 h | 1 082 | 20% | 38% | 53% | 72% | 50% | 68% |

La pianura padana sta sotto: entro 15 minuti 31–50%, entro un'ora 57–67%. **La fine** (piove adesso,
detto il primo quarto asciutto; 2 125): entro 15 minuti 37%, entro 30 48%, entro 60 64%; una volta su
quattro pioveva ancora tre ore dopo.

**Decisione, con la regola scritta prima della misura** («… la sessione sul runner»: i minuti dove il
quarto è giusto entro un quarto d'ora due volte su tre, la mezz'ora dove lo è entro trenta minuti,
l'ora altrimenti): **l'ora**, a ogni anticipo. **Fatto**, in `HeadlineText.nextRain`:

- un inizio a meno di un'ora: «Pioggia debole entro un'ora» («Light rain within the hour»), il 66–68%;
  «a momenti» e «tra circa 20 minuti» non ci sono più;
- un inizio a un'ora o più: l'ora del quadrante più vicina al suo quarto, «Pioggia debole verso le
  16:00» (`nearestHour`: 15:15 è le 15:00, 15:30 le 16:00), il 68%;
- la durata in minuti («per circa 30 minuti») e la fine dopo un inizio («fino alle 15:30 circa») non
  si dicono: la fine è più debole dell'inizio. Resta «almeno fino alle 16:00» quando la pioggia va
  oltre la finestra e l'inizio è entro un'ora: il lato sicuro, perché la pioggia dura più dei quarti
  più spesso di quanto smetta prima;
- piove adesso: la fine è una possibilità, «La pioggia potrebbe smettere entro un'ora», «… verso le
  16:00» (il 53–59% entro un'ora da adesso, il 62–68% l'ora tonda), e il ritorno dopo non ha ora:
  «…, poi riprendere»;
- la nota della scheda di ogni quarto e la guida dicevano «possono spostarsi di un quarto d'ora o
  due»: dicono «anche di un'ora, e a volte non cade niente» (il 20% senza niente in tre ore). La
  scheda e la sua didascalia restano i quarti del modello: sono i suoi numeri, con quella nota.

**Il limite, detto.** I quarti sono quelli dell'archivio, l'inizio di corse di al più tre ore: il
telefono legge corse più vecchie, e lì la misura è ottimistica. Una parte del «niente in 3 h» è
pioggia da 0,1 mm/h che un METAR non riporta: pesa contro tutte le forme allo stesso modo, e
nessuna è stata scelta per scansarla.

### Il passo 5, il periodo asciutto con l'accordo dei testimoni: chiuso, resta com'è

`--sentence-plan`, parte 3, con la pioggia di IFS e UKMO per giorno di anticipo (58 aeroporti-periodo:
inverno ed estate interi, sei aeroporti d'ottobre). «Asciutto per i prossimi 7 giorni», detto e vero:

| gruppo | best_match da solo | con l'accordo dei tre modelli |
|---|---:|---:|
| resto d'Europa, inverno | 14/51 (27%) | 11/24 (46%) |
| resto d'Europa, estate | 111/161 (69%) | 56/66 (85%) |
| pianura padana, tutto | 82/107 (77%) | 41/47 (87%) |
| resto d'Italia, tutto | 235/287 (82%) | 152/167 (91%) |

A tre giorni il nord d'inverno va dal 49% al 57%. **Decisione, con la regola scritta prima**:
l'accordo non porta il nord d'inverno sopra i due terzi a nessuna lunghezza, e in Italia dimezza le
frasi giuste (in pianura padana da 82 a 41) per alzare una precisione già sopra i tre quarti.
**Non adottato**: il periodo asciutto resta di `best_match` col criterio stretto del 13 dic 2026, e
la richiesta dei testimoni non aggiunge la pioggia (niente peso nuovo). Il limite resta scritto: nel
nord dell'Europa d'inverno «Asciutto per i prossimi 7 giorni» è giusto una volta su quattro, spesso
per la pioggerella sotto lo strato che i modelli non danno a 0,1 mm; una regola per quella fetta è
un passo a sé, da misurare, se il committente la vuole.

### Il piano è chiuso

I quattordici passi del piano dei punti rimasti della review sono fatti o chiusi con la loro misura:
1, 2, 3 (la nebbia per parte del giorno, il gelo senza l'ora), 4 (all'ora), 5 (non adottato), 6–11,
12a («gelo»), 12b, 13, 14 (il chip). Restano le prove sul telefono, nella lista «Aperto».

### Dove sta scritto

`HeadlineText.nextRain` e `nearestHour` (le forme all'ora; via `roundedMinutes` e la soglia di «a
momenti»), le stringhe IT/EN (`nowcast_when_within_hour`; via `nowcast_when_now`,
`nowcast_when_minutes`, `nowcast_tail_for`, `nowcast_tail_until`; `nowcast_stops_*` e
`nowcast_resumes` con «potrebbe» e senza l'ora; la nota della scheda; la guida),
`tools/analyze_against_metar.py --nowcast-timing` (le forme che dicono meno, la fine); STATES §5,
DESIGN §8.3c, VISION, il README, il CHANGELOG. Il chip: `WidgetUi.WarningChip`,
`WidgetData.warningTomorrow`, DESIGN, il CHANGELOG.

### Come è stato verificato

`NextRainTextTest` riscritto sulle forme nuove (entro un'ora, l'ora tonda, la fine possibile, il
ritorno senza ora, «almeno fino alle» oltre la finestra, l'inglese, `nearestHour`);
`TodayStateBuilderTest`, `HeadlineEngineTest`; `WidgetWarningTomorrowTest` per il chip; la suite
intera con `NotificationFitRenderTest` e il lint prima del commit.

## Le card: la coppia della sera e i numeri della frase (committente, 13 dic 2026)

**La richiesta.** Sul telefono, alle 23:28 a Cavenago, la card larga diceva «Gelo stanotte, −1°»
sopra «↑10° ↓−2°», e a Lima «Domani caldo, 33°» sopra «↑28° ↓25°»: «nel widget la frase non mi
sembra chiara, soprattutto la temperatura dopo la virgola […] mi sembra troppo stringata». Sulla
proposta fatta in chat: «Sì, implementa le tre modifiche alle card e aggiungile alla PR. Per la
coppia ↑/↓ valuta se devi modificare anche il nome o la descrizione che viene indicato nelle
impostazioni del widget.»

**Perché non era chiara.** Il registro breve delle card toglieva al numero il suo nome
(«minima», «percepiti») e lo metteva sopra due numeri che dicono altro: −1° la minima di stanotte
accanto a ↓−2°, la minima di una mattina già passata; 33° la temperatura percepita di domani sopra
↑28°, la massima dell'aria di oggi. L'app no: dal 7 dic 2026 la riga sotto l'hero dice dal tramonto
«Stanotte −1° · domani 8°», e la frase «Gelo stanotte» senza ripetere il numero. Le card quel
passaggio della sera non l'avevano.

### Fatto

1. **La coppia della card segue l'hero dal tramonto a mezzanotte** (`WidgetUi.cardPair`, la stessa
   `Tonight` dell'hero): la minima di stanotte e la massima di domani, **la minima prima** («↓ −1°
   ↑ 8°», l'ordine dell'hero), TalkBack «La minima di stanotte», «La massima di domani». Di giorno
   niente cambia. Su tutte le card che la disegnano: «A colpo d'occhio» (la riga, e la riga di
   «Oggi» che è la stessa), «In parole» nelle sue tre forme. Le parole al posto delle frecce
   («Stanotte −1° · domani 8°») misurano ~210 dp a 16 sp, la colonna 104–174: restano le frecce.
   Le card si ridisegnano al tramonto e a mezzanotte con l'allarme che già le ridisegna quando la
   frase cambia (`WidgetData.sentenceChange` legge anche la coppia).
2. **La frase non ripete il numero che la coppia stampa**: «Gelo stanotte» sopra «↓ −1° ↑ 8°»,
   come l'hero sopra la sua riga (`sentence(pairShowsNight)`, sul `lowShown` del motore). Dove la
   coppia non c'è, o la card non ha la riga per lei, il numero resta nella frase.
3. **Un numero nella frase delle card ha il suo nome**: «Gelo stanotte, minima −1°», «Gelo
   domattina, minima −1°», «Domani caldo, percepiti 33°», «Caldo, percepiti 34° verso le 15:00»
   (EN «low of», «feels like»). **Dove non ci sta, va via il numero e non il nome**
   (`cardSentence`: le righe che il piano della card dà contro quelle che il testo chiede alla sua
   misura): «Gelo stanotte», «Gelo domattina», «Domani caldo», «Caldo verso le 15:00»
   (`HeadlineText.of(numbers = false)`). Il riassunto del mattino e della sera ha la stessa forma
   senza numero come ultima delle sue forme per la riga stretta.

**Le impostazioni del widget**: il nome diceva «Massima e minima di oggi», che dal tramonto non è
più vero. Ora «Massima e minima» («High and low»), e la nota di ogni card aggiunge «Di giorno quelle
di oggi, dal tramonto la minima di stanotte e la massima di domani, come in Oggi».

### Come è stato verificato

**Disegnato sulle card** (un test di lavoro sulle immagini dei widget del README, in italiano, non
nel repository), su un giorno di dicembre a Milano con il gelo di notte e su uno di caldo: alle
23:28 il 4×1 di riferimento, quello largo da 380 dp, «In parole» a una riga, il 2×2 delle due card,
«In parole» 3×2 e la riga di «Oggi» dicono «Gelo stanotte» sopra «↓ -1° ↑ 8°»; il 2×2 di «A colpo
d'occhio», che non ha la coppia, «Gelo stanotte, minima -1°» su due righe. Alle 14:10 «Gelo
stanotte, minima -1°» sopra «↑ 10° ↓ -2°». Col caldo «Caldo, percepiti 34° verso le 15:00» su due
righe nelle card larghe, «Caldo verso le 15:00» sui 2×2, dove la forma col numero ne chiedeva tre.
`CardPairTest` (la coppia di giorno e di sera, la frase senza il numero che la coppia stampa, il
numero che va dove non ci sta, il piano senza la riga della coppia, l'inglese), `FrostTextTest` (le
forme brevi col nome, quelle senza numero, il caldo); la suite intera con `NotificationFitRenderTest`
e il lint. Le immagini del README rigenerate: nessuna cambia (sono di giorno, senza gelo né caldo).

### Dove sta scritto

`WidgetUi` (`CardPair`, `cardPair`, `DayRange(evening)`), `NowWidget` (`sentence`, i due
`cardSentence`), `TextWidget`, `TodayContent`, `WidgetData.sentenceChange`, `HeadlineText`
(`numbers`), `AlertNotifier`; le stringhe IT/EN (`headline_*_brief` col nome, `headline_*_bare`,
`widget_range_*_tonight/tomorrow`, `widget_config_show_range*`); DESIGN §5, il CHANGELOG.

## Le card: la coppia della sera a parole (committente, 14 dic 2026)

**La richiesta.** Dopo la prova sul telefono della sezione qui sopra: «in riferimento alla cosa che
non hai fatto di scrivere la coppia serale a parole non mi trovi d'accordo. Un utente potrebbe non
leggere la descrizione delle impostazioni e non sapere quei numeri su widget a cosa sono riferiti
[…] la chiarezza delle informazioni devono essere nel punto dove sono presenti le informazioni
stesse, non altrove.» Sulla proposta con le misure: «Sì, implementa le tre forme serali e aggiungile
alla PR. Di giorno vanno bene le frecce che è lo standard delle app meteo e si leggono come massima e
minima.» Cambia la decisione del 13 dic 2026 («Le card: la coppia della sera e i numeri della frase»,
punto 1: le frecce anche la sera, con l'ordine e TalkBack a dirlo).

**La misura** (16 sp Medium, il carattere della coppia, con i 4 dp di `RowFitSlack`). Il 13 dic la
stima era ~210 dp per «Stanotte −1° · domani 8°»: misurata è 171 (185 con «−12° · −3°»), «Notte −1° ·
domani 8°» 149 (163), «Stanotte −1°» 85 (94). La colonna della frase su un 4×1: 111–132 dp a 340 dp
di card (il telefono di riferimento delle misure, 384 dp, la classe di un S24 Ultra allo zoom di
serie), 151–156 a 380, 169–174 a 398 (con «Cavenago di Brianza» e il segno del GPS o con un nome
corto; presa qui per la card del committente, che misura ~334 dp: «Il telefono del committente,
rimisurato», qui sotto), 183–188 a 412, da 221 a 450 e oltre (tablet, pieghevoli).

**Fatto.** Di giorno le frecce. La sera, sempre a parole, la forma più lunga che ci sta
(`eveningPairText`), misurata card per card nella colonna dove la card misura la sua frase e nella
scala del carattere del lettore: «Stanotte −1° · domani 8°», la riga dell'hero (da ~412 dp e sui
tablet); «Notte −1° · domani 8°» (da ~380 dp; sulla card del committente, ~334 dp col suo testo più
piccolo, al limite); «Stanotte −1°» da sola (il 4×1
di riferimento, i 2×2): la sera il numero da usare è la minima della notte, la massima di domani torna
a mezzanotte come quella del giorno, e un numero col suo nome è più chiaro di due senza. In inglese
«Tonight −1° · tomorrow 8°», «Night −1° · tomorrow 8°», «Tonight −1°». Via le frecce serali con la
minima prima e le loro due descrizioni per TalkBack: le parole si leggono da sole. La frase sopra
resta «Gelo stanotte» senza il numero, che ognuna delle tre forme stampa.

**Disegnato sulle card** (un test di lavoro sulle immagini dei widget del README, in italiano, non
nel repository), alle 23:28 di una notte di gelo: «A colpo d'occhio» 4×1 a 340 e 380 dp con «Cavenago
di Brianza» e il segno «Stanotte -1°», a 398 «Notte -1° · domani 8°», a 412 e a 600 «Stanotte -1° ·
domani 8°»; «In parole» a una riga a 340 «Stanotte -1°» e a 398 «Notte -1° · domani 8°», 2×2 «Stanotte
-1°», 3×2 «Notte -1° · domani 8°»; la card delle ore a 398 «Notte -1° · domani 8°». Nessuna riga
tagliata. `CardPairTest` (le tre forme a 300, 169, 111 e 40 dp, l'inglese); la suite intera e il lint.

**Dove sta scritto**: `WidgetUi` (`eveningPairText`, `DayRange(evening, room)`), i quattro punti che
disegnano la coppia in `NowWidget` e `TextWidget`, le stringhe IT/EN (`hero_tonight_tomorrow` per la
forma intera, `widget_pair_evening_short`, `widget_pair_evening_low`); DESIGN §5, il CHANGELOG.

## L'hero: la percepita accanto alla parola del cielo (committente, 14 dic 2026)

**La richiesta.** «Guarda nel hero la riga dove viene visualizzata min, max (o le alternative) e
percepita: solo la prima parola è maiuscola […] Pensi va bene così? […] inoltre il valore percepito
messo lì in fondo alla riga penso che potrebbe essere frainteso o non si capisce che è riferito alla
temperatura corrente.» Sul parere dato in chat (le maiuscole vanno bene: la riga è una frase e il «·»
lavora come una virgola; la percepita sta nel gruppo sbagliato): «Sì, sposta la percepita accanto alla
parola del cielo. Fai un lavoro pulito ed elegante per quanto riguarda il design. Se va a capo per
schermi piccoli non c'è problema a mio parere, ma dimmi per quali schermi accadrebbe.»

**Perché.** L'hero è tre gruppi (DESIGN §8.1a, 15 ott 2026): l'adesso (il numero, la parola del
cielo), la giornata (i suoi numeri), la frase. La percepita è dell'adesso ed era in coda ai numeri
della giornata: «Massima 28° · minima 25° · percepiti 29°» si leggeva come una massima percepita, e
dal 7 dic, la sera, «Stanotte −1° · domani 8° · percepiti −1°» come quella di domani (lo screenshot del
committente da Cavenago alle 23:27).

### Fatto

- **Accanto alla parola** (`ConditionLine`): «Sereno · percepiti −1°», la parola in `titleLarge`, la
  percepita un gradino sotto, in `bodyLarge` tabulare come i numeri della giornata, sulla stessa linea
  di base, dopo il «·» che quei numeri usano. Sempre solo quando differisce di un grado o più.
- **Dove le due non stanno su una riga** (`feelsBesideWord`, misurato sulla parola di adesso nel
  carattere del lettore), la percepita va su una riga sua sotto la parola, «Percepiti −1°», mai un a
  capo dentro la frase.
- **La riga della giornata torna una coppia**, «Massima 8° · minima 1°», «Stanotte −1° · domani 8°»:
  una frase con la sua maiuscola, e il dubbio delle maiuscole sparisce con lei.
- **Sotto un'ora trascinata** sul nastro la parola è di quell'ora e la percepita, che è di adesso, si
  fa da parte tenendo il suo posto, come la nota della stima: niente si sposta quando il dito tocca.
- TalkBack: «Sereno, percepiti −1°».

### Quando va a capo (la risposta alla domanda)

Misurato in Inter (il carattere di serie dell'app), con «−12°», la percepita più larga; la riga dell'hero
è lo schermo meno 32 dp.

- **Al carattere di serie**: le parole di tutti i giorni («Sereno», «Coperto», «Nuvoloso», «Quasi
  sereno», «Pioggia») chiedono 200–270 dp e stanno su una riga su ogni telefono. Le più lunghe:
  «Temporali possibili» ~330 dp, al limite su un telefono da 360 dp, su una riga da 384 dp in su;
  «Condizioni sconosciute» (il codice che il provider non dà, raro) 375 dp, a capo sotto i ~410 dp.
- **Col testo al 130%**: su un telefono da 384 dp (la classe dell'S24 Ultra allo zoom di serie) vanno a
  capo le parole lunghe, «Temporali possibili», «Pioviggine gelata», «Pioggia possibile», «Rovesci
  possibili», «Temporale forte» (355–385 dp); «Sereno», «Coperto», «Quasi sereno» (250–320) no.
- **In inglese** le parole sono più lunghe: «Thunderstorms possible» chiede 388 dp, a capo sotto i
  ~420 dp di schermo; «Strong thunderstorm» e «Unknown conditions» (~345) sotto i ~380.
- Tablet e pieghevoli: mai.

### Come è stato verificato

Le immagini del README rigenerate e guardate: «High cloud · feels like 4°» sopra «High 10° · low 5°»
sull'hero di giorno, sul pieghevole, e la sera «Mostly clear · feels like 5°» sopra «Tonight 6° ·
tomorrow 10°». Disegnate a parte (un test di lavoro, non nel repository) la riga a 328 e 360 dp con
«Temporali possibili», «Condizioni sconosciute», «Quasi sereno» e «−12°»: a 328 «Condizioni sconosciute»
va a capo con «Percepiti -12°» sotto, le altre restano su una riga. `ConditionLineTest` (accanto su un
telefono, a capo dove non ci sta, il testo più grande che chiede più posto); la suite intera e il lint.

### Dove sta scritto

`TodayHero` (`ConditionLine`, `feelsBesideWord`; la riga della giornata senza la percepita), DESIGN
§8.1a e il paragrafo nuovo prima di «The figure is 88sp», VISION §5.2, il CHANGELOG, le immagini
`today-now.png`, `today-night.png`, `today-foldable.png`.

## Il telefono del committente, rimisurato (committente, 14 dic 2026)

**La richiesta.** Alla domanda del committente sull'S24 Ultra («con risoluzione di default i dpi sono
411: confermi?») la risposta è stata no, misurata; poi: «Ti mando uno screenshot di ieri sera […] a
te serve solo per vedere le dimensioni della schermata e calcolare i dp», e: «Sì, correggi i numeri.
La versione di One UI forse è meglio non metterla, potrebbe anche cambiare».

**La misura.** Sugli screenshot del committente a risoluzione piena (1080 × 2340), con due segni
dell'app che non cambiano col carattere: la «pillola» della scheda Oggi nella barra in basso, 56 × 32
dp, è 156 × 89 px; le celle delle prossime ore, 42 dp, distano 118 px (a un carattere di sistema non
più grande del normale, che non le allarga). **2,8125 px per dp, 384 dp di schermo**, una densità di
450 dpi in FHD+: quella che la sessione del 12 set 2026 aveva già letto (`NowWidgetLayoutTest`) e che
il 6 dic 2026 aveva dato «S24 Ultra a 384 dp». Il 411–412 dei siti di specifiche è la risoluzione
nativa divisa per un rapporto stimato (1440 / 3,5), non il valore del telefono. **La sua card 4×1 è
~334 × 81 dp** (940 × 228 px), la classe della card di riferimento (340 × 82). **Il suo testo è circa
l'84% del normale**: il nome del luogo, la frase e l'altezza del numero lo dicono tutti e tre, ed è
quello che faceva sembrare giusta una densità più bassa: 2,8125 × 0,84 ≈ 2,36. Se sia la dimensione del
carattere impostata un passo sotto o il carattere del sistema, lo screenshot non lo dice.

**Che cosa cambia.** I numeri, non le regole. Dall'8 dic 2026 la sua card era scritta «398 × 96 dp»,
letta a ~2,36 px per dp. Quel che fu misurato in sp sul suo screenshot regge; quel che fu misurato in
dp (la card, i suoi margini, il disegno) è 0,84 di quanto scritto. Le regole sono misurate su card di
ogni misura e restano. Questo cambia, senza riscriverle (l'archivio è congelato), le misure del suo
telefono in: archivio 21 (`21-dicembre-7-10.md`), «Il margine basso come quello alto, e il nome intero
con il segno della posizione», «Il numero al tetto della famiglia, l'icona più grande e i gradi ad
anello», «L'icona centrata sulle cifre, il numero fermo»; archivio 22 (`22-dicembre-10-12.md`), «"A colpo
d'occhio" di una riga: il disegno alto quanto la riga, il numero sopra il luogo». In particolare:
`TextPlaceColumnRoomy` (184 dp per il luogo sulle card più larghe della riferimento) fu motivato da «un
carattere un po' più largo» sulla sua card da 398: la sua card è più stretta e il suo testo più
piccolo, la regola sulla sua card non entra in gioco e il nome sta intero perché il testo è più piccolo;
resta, per le card larghe per cui è scritta.

**Fatto.** I commenti di `NowWidgetLayout` (il luogo a 13 sp), `TextWidgetLayout`
(`TextPlaceColumnRoomy`), `WidgetUi` (`eveningPairText`: sulla sua card «Notte −1° · domani 8°» ha 122
dp per 117 + 4, al limite); nei test la card da 398 × 96 si chiama `wider`, una card di un telefono più
largo, e la sua vera, 334 × 81, entra nelle verifiche di `NowWidgetLayoutTest` (la forma larga, il
numero mai più stretto della cifra più larga, il disegno); DESIGN §5 («His card, re-measured») e i suoi
richiami; qui sopra le sezioni del 14 dic e la casella del 4×1 nell'«Aperto».

**La versione del sistema non si scrive** (il committente): cambia senza avviso e una sessione futura
non deve basare misure o scelte su una versione che non è più quella. Le misure passate restano con la
loro data e il sistema di allora («6 dic 2026, One UI 8»): sono la loro storia. Il committente preferisce
non attivare le opzioni sviluppatore su questo telefono: le misure si leggono dagli screenshot, sui segni
a dp fissi dell'app.

## La review della PR #230: il vento che un temporale raccoglie, l'ombrello di domani, l'inizio come possibilità, l'allarme delle card (committente, 14 dic 2026)

**La richiesta.** «Fai una review di controllo delle implementazioni nella PR #230, prima che la
mergio in main. Verifica che non ci siano bug ma anche se la logica dell'implementazione è corretta»;
poi, letti i sette punti (A–G): «Ok per le correzioni A, B e D. La C se va bene come è ora lasciamola
così ma se pensi che sia meglio il tuo suggerimento di come è ora sistema anche quello. Voglio fare
anche i due suggerimenti F e G. Il PLANNING lo archiviamo dopo».

**Che cosa la review ha controllato.** La CI della PR verde sull'ultimo commit; i tre archivi dei
METAR integri e le due misure della chiusura rieseguite (`--nowcast-timing`, `--sentence-plan`): i
numeri scritti qui sopra si riproducono tutti. Tre difetti trovati con il motore, su report di prova;
due cose da migliorare; una da archiviare (questo registro, oltre le mille righe: dopo, per sua
scelta).

### A. La burrasca che un temporale raccoglie

**Il difetto.** `HeadlineEngine.severe`, il ramo «in corso» del 13 dic: la corsa del pericolo era
contata con `severeBucket(ora) == quello di adesso`, e la tabella dà un'ora al suo codice prima che
alla raffica. Una burrasca in corso (raffiche a 80, poi 85) davanti a due ore di temporale con
raffiche a 95 finiva alla prima ora di temporale: «Raffiche fino a 85 km/h, in calo verso le 16:00».
Una calma che era un temporale, e il picco più basso del vero. Lo stesso, più mite, per ogni
pericolo seguito da un altro: «Temporale fino alle 16:00 circa» con la neve fitta dalle 16.

**La regola.** La corsa della burrasca si conta sulle raffiche (`AlertEngine.isWind`), qualunque sia
il codice dell'ora: il numero è la raffica più forte di tutta la corsa. Se dentro la corsa, o
all'ora che la chiude, c'è un altro pericolo, la frase dice il suo arrivo al posto della fine:
«Raffiche fino a 95 km/h, temporale verso le 16:00» (`Headline.Severe.then`,
`headline_severe_wind_then`; il secondo pezzo è la frase dell'arrivo, con «Temporali possibili»
dove l'ora non ha pioggia). Sotto un pericolo che l'hero nomina (temporale, gelicidio, pioggia
forte, neve fitta) l'hero dice già che cosa è in corso: la frase è l'arrivo di quello che viene,
«Neve fitta verso le 16:00», e non una fine che il giorno non ha. La burrasca tiene le raffiche
nella frase perché l'hero non ha il vento.

Questo cambia «La frase del giorno dopo la review: sei correzioni…» (qui sopra, 13 dic 2026), il
punto del pericolo in corso: la fine si dice solo dove dopo non c'è un altro pericolo.

### B. Il periodo asciutto e l'ombrello di domani

**Il difetto.** Dal 13 dic la prossima pioggia della frase quieta è il primo giorno la cui
etichetta è una precipitazione, e basta. Un'ora all'80% domani sera sotto un giorno che resta
«Nuvoloso» (meno di 1 mm e di tre ore) non contava: il mattino diceva «Prossima pioggia venerdì» e,
passato il picco, la scala diceva «Domani ombrello in serata». Due frasi della stessa previsione che
si smentiscono a poche ore di distanza.

**La regola.** Il periodo asciutto finisce al primo giorno con l'etichetta di precipitazione **o**
con un'ora da ombrello (`AlertEngine.isUmbrella`: un codice di precipitazione al 70% o più), che è
la stessa definizione che la scala usa per «Domani ombrello». L'ora da 0,1 mm al 20% continua a non
contare: è quello che il 13 dic aveva tolto, e resta tolto. Questo cambia «Il piano della review
della frase: i passi senza misure nuove» (qui sopra), dove era scritto «la sola etichetta».

### C. La fine detta al passato con un blocco dell'ora prima: lasciata com'è

**Che cos'è.** Un blocco letto alle 13:50 con un temporale, le ore dalle 14 serene: alle 14:40 la
frase dice «Temporale fino alle 14:00 circa», fino a quando la stima prende il posto del blocco (al
più un'ora dopo la lettura; su una card fra due sync è il caso normale, non solo senza rete). Per la
pioggia è lo stesso, ed è voluto e provato (`HeadlineEngineTest`, «a block read in an earlier hour
leaves the hour under way to the forecast»).

**Perché non si cambia.** Il suggerimento della review era: se la fine non è dopo adesso, il
pericolo non è più «in corso» e la scala va avanti. Ma l'hero disegna ancora il temporale del
blocco, e sotto ci sarebbe «Prossima pioggia domani»: una contraddizione fra hero e frase senza
niente che la spieghi. «Fino alle 14:00 circa» letto alle 14:40 è invece quel che la previsione dice
di un blocco invecchiato, e spiega l'icona. Il male minore è quello di adesso. La correzione vera
sarebbe sull'hero (il blocco che cede alla previsione al cambio d'ora, non dopo sessanta minuti), ed
è una scelta sua con la sua misura: non è di questa review.

### D. L'archivio a metà

`tools/measurements/metar-2026-09-26-2026-10-25.json.gz.tmp`, un gzip troncato: l'aveva lasciato una
corsa del workflow annullata, fra la scrittura e la rinomina, e il passo `git add
tools/measurements` l'aveva preso. Tolto, e `tools/measurements/*.tmp` in `.gitignore`: `git add`
non lo prende più. Il workflow non è stato toccato apposta: una modifica al suo file fa partire la
misura sul push. La descrizione della PR diceva gli archivi «completati»: ottobre ha le corse dei
testimoni di 20 aeroporti su 26 (come già scritto qui sopra, «la sessione sul runner»), e la
descrizione va corretta.

### F. L'inizio della pioggia è una possibilità, come la fine

**La misura.** «Entro un'ora» era detto come una certezza al 66–68%. Quella quota conta la frase
giusta quando l'inizio visto *può* cadere dentro l'ora (fra l'ultimo rapporto asciutto e il primo
bagnato, che arrivano ogni mezz'ora). Contata su un rapporto con qualcosa che cade dentro l'ora
(`analyze_against_metar.py --nowcast-timing`, le colonne «visto», aggiunte oggi; zero chiamate), sui
tre archivi, 13 aeroporti, 2 559 inizi:

| il quarto detto fra | tutti: può cadere / visto | pianura padana: può cadere / visto | niente in 3 h (tutti / pianura) |
|---|---:|---:|---:|
| sotto i 10 min | 68% / 59% | 57% / 49% | 22% / 32% |
| 10–30 min | 66% / 57% | 59% / 49% | 21% / 27% |
| 30–60 min | 66% / 48% | 57% / 40% | 20% / 29% |
| 1–2 h (detto «verso le…») | l'ora tonda 68% | 56% | 20% / 27% |

La verità sta fra le due colonne. In pianura padana, dove il lettore vive, anche la più generosa è
sotto i due terzi, e più di una volta su quattro non cade niente in tre ore. La fine, al 64%, diceva
già «potrebbe smettere».

**La regola.** «Possibile pioggia debole entro un'ora», «Possibile neve moderata verso le 16:00»
(`nowcast_starts`; in inglese «Light rain possible within the hour»), nel registro di «Possibile
pioggia verso le…». E senza «almeno fino alle 16:00» dopo: dava una durata certa a una pioggia che
può non venire (`nowcast_tail_at_least` tolta). La pioggia che cade già tiene il suo «Pioggia
moderata almeno fino alle 16:00». Questo cambia «Il piano della review della frase: la chiusura»
(qui sopra), passo 4: l'ora resta, la certezza no.

### G. L'allarme delle card

Tre cose, in `WidgetSentenceAlarm` e `WidgetData`:

- **Dentro dieci minuti.** `set` lasciava al sistema di spostare l'allarme quanto voleva (la
  documentazione di `AlarmManager.set`: «may be deferred and delivered some time later», e più è
  lontano più può tardare): un cambio a due ore poteva essere disegnato molto dopo, che è la frase
  ferma che l'allarme deve togliere. Ora `setWindow(RTC, …, 10 minuti)`: la finestra più corta che
  la piattaforma tiene per un allarme inesatto. Resta inesatto, senza `SCHEDULE_EXACT_ALARM`, e
  non sveglia il telefono.
- **Un luogo, non una card.** Quel che si legge dipende dal luogo e da niente della card: cinque
  card sulla stessa città leggevano la sua previsione cinque volte dopo ogni ridisegno.
  `WidgetData.sentenceChanges` (era `sentenceChange`, una card per volta) legge le impostazioni una
  volta e ogni luogo una volta.
- **La catena non si ferma.** Senza cambi dentro le tre ore non si armava niente, contando su un
  sync entro due. Senza rete, o con il lavoro trattenuto dal sistema, il sync non c'è e un cambio a
  quattro ore non veniva più disegnato. Ora, dove un luogo ha un report e niente cambia, si guarda
  di nuovo alla fine dell'orizzonte (`WidgetData.nextLook`): al più un ridisegno ogni tre ore di
  schermo acceso, dalla cache, senza scaricare niente.

**Quel che costa.** Nessuna chiamata in più: la somma resta 9,1 a fetch. Nessun risveglio.

### Fatto

`HeadlineEngine` (`severe`, `calm`, `Headline.Severe.then`), `HeadlineText` (`severeArrival`,
`severeUntil`, `nextRain`), le stringhe IT/EN (`headline_severe_wind_then`, `nowcast_starts`, la
guida), `WidgetData` (`sentenceChanges`, `nextLook`), `WidgetSentenceAlarm` (`setWindow`, `Window`),
`tools/analyze_against_metar.py` (le colonne «visto»), `.gitignore`. Test: `HeadlineEngineTest`
(la burrasca raccolta dal temporale, con e senza raffiche nelle ore del temporale; il temporale
seguito dalla neve fitta; l'ora da ombrello sotto un'etichetta asciutta, al mattino e dopo il
picco), `SevereTextTest`, `NextRainTextTest` (le forme con «Possibile», in italiano e in inglese),
`WidgetSentenceChangeTest` (il prossimo sguardo). STATES §5 e §7, DESIGN §8.3c, VISION, README, la
guida e il CHANGELOG al passo. Le immagini del README non cambiano: la registrazione non ha una
scheda dei quarti né una burrasca, e il suo primo giorno di pioggia è lo stesso con le due regole
(24 nov: 1,7 mm in tre ore, e due ore da ombrello).

**Resta.** L'archivio di questo registro, dopo (il committente). Le prove sul telefono sono nelle
caselle di «Aperto» («La frase dopo la review…», «La pioggia delle prossime due ore…»), aggiornate.

## La review del README contro l'app, e l'aria del riepilogo (committente, 15 dic 2026)

**La richiesta.** «Fai una review del README.md (con lo stato attuale dell'app)», poi: «Applica tutte
le correzioni. Anche quelle che richiedono una mia decisione: in questo caso dimmi il tuo consiglio».

**Come è stata fatta.** Ogni affermazione del README controllata contro quello che dice: il catalogo
delle versioni, le stringhe inglesi, il motore, i workflow, il CHANGELOG e questo piano; le sedici
immagini guardate una per una contro il loro testo alternativo. Sul ramo `claude/readme-review`.

### Che cosa non reggeva

- **Il badge di Kotlin diceva 2.2**: il catalogo ha 2.4.21, e «Tech stack» nello stesso file diceva
  già 2.4.
- **L'introduzione prometteva ancora «what changed in the forecast since the last look»**: la sezione
  è uscita dall'app il 23 nov 2026 (archivio 17, ««Cosa è cambiato» esce dall'app»).
- **La roadmap aveva una voce sola, MeteoAlarm per il resto d'Europa**, scritta come cosa in arrivo:
  è in «Da decidere: se e quando» dal 16 nov 2026, e la trasmissione di Gadgetbridge, che sta nella
  stessa lista, non c'era. Con il feed italiano di MeteoAlarm letto dal 4 dic 2026 come livelli
  dell'Aeronautica, «behind the same warning model» era anche ambigua.
- **La pagina descrive `main`, il pulsante scarica la 2.0.0** del 2 nov 2026: chi scarica non trova
  l'esploratore del cielo, i livelli dell'Aeronautica, le finiture e il settimo colore dei widget, le
  icone di Chiaro, la brina, e trova «Cosa è cambiato» e lo stile delle icone. `[Unreleased]` ha
  passato le 600 righe.
- **Mancava il nastro trascinato** (dal 23 nov 2026 anche indietro), la cosa più visibile entrata su
  Oggi dopo la 2.0.0; e l'introduzione nominava il bollettino senza i livelli dell'Aeronautica.
- **Cinque testi alternativi indietro sulle loro immagini**: `today-day.png` diceva «your Bike and
  Run alerts where they hold» e l'immagine ha solo Run (Bike è «Not right now»); `today-now`,
  `today-night` e `today-foldable`, ridisegnate il 14 dic 2026 con la percepita accanto alla parola
  del cielo, non la dicevano; `settings.png` diceva «the typeface and the icons», un resto di quando
  lo stile delle icone si sceglieva.
- **L'albero del progetto senza `docs/`**, e `tools/` senza le sonde e le misure.
- **`CLAUDE.md` nominava `widget-day-arc.png`**: il file è `widget-window.png`.
- **Due immagini del README si contraddicevano, ed era l'app**: `today-details.png` dice «Air quality
  47», `notification-summary.png` diceva «Air quality 71», la stessa Milano alla stessa ora. Il
  riquadro di Oggi legge dal 24 set 2026 l'indice del luogo (`AirQuality.shownIndex`, l'europeo in
  Europa; archivio 04, «Indice europeo solo per codice di paese»); il riepilogo del mattino era
  rimasto all'indice americano (`aqiIndex`) con la sua frase sulla scala americana. Con questi due
  numeri la frase era la stessa («Fine for being outside»); con un europeo di 70 e un americano di 90
  il riquadro dice la frase di «sensitive» e la notifica diceva quella di «moderate».

### Fatto

- **`AlertNotifier.dayDetails`**: la riga dell'aria dice `shownIndex` con `WeatherText.airMeaning`, il
  numero e la frase del riquadro. È l'unico posto, fuori dalle regole, che leggeva `aqiIndex`: il
  riepilogo della sera e i widget non dicono l'aria.
- **`README.md`**: il badge; l'introduzione senza «what changed», con i livelli dell'Aeronautica; una
  riga sotto il pulsante del download; la voce di Oggi con il nastro trascinato e quella delle
  prossime ore con che cosa tiene il resto della giornata (i momenti di luce, gli avvisi che valgono,
  la finestra dell'arcobaleno); la roadmap riscritta; i cinque testi alternativi; l'albero.
- **`notification-summary.png` ridisegnata**: ora dice «Air quality 47», come il riquadro.
- **`CLAUDE.md`**: il nome dell'immagine dei widget. **`CHANGELOG.md`**: la riga dell'aria fra i
  «Fixed» di `[Unreleased]`.

### Le decisioni che erano del committente, e il consiglio dato

Ha chiesto di applicarle tutte con il consiglio: quello che segue è stato fatto così, e ognuna si
cambia con una riga.

1. **Il download indietro sulla pagina.** Il consiglio è rilasciare: sei settimane e seicento righe
   di `[Unreleased]` sono una versione, e l'archivio di questo registro aspetta già un rilascio o il
   suo via. Il rilascio non è stato fatto qui (un tag pubblica un APK firmato: è del committente).
   Fatta invece la riga sotto il pulsante: «This page follows `main`, so between two releases it can
   be ahead of the download», con il rimando a `[Unreleased]`. È scritta per essere vera sempre, il
   giorno del rilascio compreso: non è una riga da ricordarsi di togliere.
2. **La roadmap.** «Nothing is scheduled. Two things are being considered, with no date»: gli avvisi
   ufficiali fuori dall'Italia e la trasmissione di Gadgetbridge (issue #72), come stanno in «Da
   decidere: se e quando». Non «undecided» in chiaro: l'issue #72 dice ancora che si farà, senza
   data, e «considered, with no date» è vero nelle due letture. VISION §10 non è stata toccata: è la
   lista delle fasi come furono pianificate, e la Fase 12 lì resta scritta com'era.
3. **La frase sulla luna tolta dall'introduzione** («The moon keeps a strip of its own… is not the
   one in the sky»). È una regola del disegno, non una cosa che chi arriva deve sapere per prima, e
   sta scritta dove serve, in DESIGN §3.9 («Three frames, on purpose»). L'introduzione dice ancora
   «the moon with its true phase and tilt», che è vero.
4. **Le regole sull'aria non sono state toccate.** `current.aqi_index` resta l'indice americano e
   `current.aqi_eu_index` l'europeo, per la decisione del 24 set 2026 (archivio 04: «Le regole su
   `current.aqi_index` non cambiano significato»): sono due variabili con due nomi, non un numero che
   cambia scala. Confermata.

### Come è stato verificato

Sulla macchina del committente, con il JDK di Android Studio. `AlertNotifierTest` (38 test, uno nuovo)
e `NotificationFitRenderTest` (`:app:testDebugRenderUnitTest`, 8 test) verdi: la riga dell'aria
entra come prima nelle larghezze misurate. `notification-summary.png` ridisegnata con
`--tests "*ReadmeScreenshots.notificationSummary" -PupdateScreenshots` e guardata; confrontata punto
per punto con quella di prima, cambia solo il rettangolo del numero nelle due schede (x 258–289),
«71» diventato «47». La suite intera di `:app` (`:app:testDebugUnitTest`): 1 524 test, 16 saltati
(le immagini del README), uno caduto, `TonightStageTest` («the Explore pill hands over…»), con
«Compose did not get idle after 1 attempts in 60 SECONDS» dentro una corsa da 23 minuti: un test del
Cielo che questo cambio non tocca. Rilanciata da sola, la classe passa (9 test,
nessuno caduto, 247 secondi): i suoi test sono lenti qui e quello è andato oltre il minuto sotto il
carico della suite; non è stato cercato oltre. Lint e i moduli `:core` non sono stati
lanciati: nessun file loro è cambiato. Il README non ha lineette lunghe né medie (contate: zero).

### Dove sta scritto

`AlertNotifier.kt` (`dayDetails`), `AlertNotifierTest` («the air is said on the scale the place
reads»: un luogo europeo legge 70 con la frase della scala europea, lo stesso report senza scala 90
con quella americana), `README.md`, `docs/screenshots/notification-summary.png`, `CLAUDE.md`,
`CHANGELOG.md`. STATES, DESIGN e VISION non cambiano: nessuna regola del motore e nessun disegno.

**Resta.** La decisione sul rilascio. Una casella in «Aperto» per il riepilogo sul telefono.

## La 2.1.0 (committente, 15 dic 2026)

**La richiesta.** Dopo la review del README (qui sopra), alla domanda «Intendi rilasciare una nuova
pubblicazione di app su github?» e ai quattro passi che la risposta elencava (il numero, il
CHANGELOG, l'archivio, il tag), con 2.1.0 come numero proposto: «Ok facciamolo. Puoi fare tu anche il
tag. Procedi in autonomia fin che puoi, il resto chiedilo a me». Sul ramo `claude/release-2.1.0`,
che parte da `claude/readme-review` (PR #231): la PR ha `main` come base e si unisce dopo quella.

### Il numero, e l'argomento contrario

Il numero è **2.1.0**. Il criterio è quello scritto per la 2.0.0 (archivio 10, «La 2.0.0»): una
major quando la versione **toglie** cose che chi aggiorna usava, e «la quantità da sola non decide»
(dalla 2.0.0 sono 379 commit e 85 PR unite: più della volta scorsa, e non conta).

L'argomento per una 3.0.0 c'è e va detto: questa versione toglie «Cosa è cambiato» da Oggi (archivio
17, ««Cosa è cambiato» esce dall'app», 23 nov 2026), che il CHANGELOG della 2.0.0 prometteva
(«"What changed" stays on Today»), e la scelta dello stile delle icone, nelle impostazioni e nei
widget (archivio 22, «Le icone di Chiaro: la famiglia di prima esce dal repo»). Alla lettera del
criterio sono cose che un lettore usava.

Resta 2.1.0 perché quello che la 2.0.0 toglieva era di un altro peso: una scheda intera con la
storia del lettore, e due widget che sparivano dalla schermata home. Qui se ne va una sezione di una
pagina e due scelte d'aspetto; niente lascia la schermata home, e niente di quello che il lettore ha
salvato si perde. La sezione del CHANGELOG lo dice in testa, «What does not come with you», come la
2.0.0. Se il committente legge il criterio alla lettera, il numero si cambia in due righe prima del
tag.

### Chi aggiorna dalla 2.0.0: controllato sul codice

«Installs over 2.0.0 and keeps your places, alerts, widgets and settings» è un'affermazione, ed è
stata controllata confrontando `v2.0.0` con questo ramo, non ricordata:

| Che cosa | Dalla 2.0.0 | Esito |
|---|---|---|
| I widget nel manifest | nessun ricevitore tolto o rinominato; uno aggiunto (`WidgetSentenceReceiver`) | le card restano sulla schermata home |
| Il database | versione 6, come allora; nessuna colonna, nessuna migrazione | niente da migrare |
| Le variabili delle regole salvate | nessuna tolta; una aggiunta (`next_Nh.frost`) | ogni avviso scritto si legge come prima |
| Le chiavi delle impostazioni | non più lette: `appearance_weather_icons`, `appearance_animated_icons`, `sky_bare_sky`; nei widget `arrangement_N` e `icons_N` | restano sul disco o si tolgono al primo salvataggio, senza effetto |
| Il primo avvio | `first_run_migrated` non più letta (archivio 17, «Milano non è più scritta nel codice») | chi aggiorna ha già le due risposte e non vede niente |
| La cache dei report | una voce scritta dalla 2.0.0 ha un'altra firma della richiesta (`ReportDiskCache.isCurrentRequest`) | non vale come fresca: la prima apertura con la rete la riscarica |

Non controllato qui, perché non si può: l'aggiornamento vero, su un telefono con la 2.0.0 installata.

### Fatto

- **`app/build.gradle.kts`**: `versionName` a `2.1.0`, `versionCode` a **4**.
- **`CHANGELOG.md`**: `## [2.1.0] - 2026-12-15`, nella forma della 2.0.0: il titolo, la riga
  d'installazione con quel che non viene con te, poi punti corti in New, Changed, Removed, Fixed.
  118 righe al posto delle 631 di `[Unreleased]`, che resta vuota sopra. Il dettaglio di ogni
  modifica resta nel registro, nell'archivio e nei commit. Ogni punto è stato scritto sulle voci di
  `[Unreleased]` e non a memoria; quattro, riassunti dai soli titoli, sono stati riletti per intero
  e due corretti (la notifica dell'allerta che diceva «Domani» il mattino dopo, l'ora di un avviso
  che si scrive dove l'orologio non entra).
- **«Stato»**: la riga «Rilasciata».

### Come è stato verificato

L'estrazione di `release.yml` (lo stesso `awk`) provata sulla sezione: 118 righe, la pagina non è
vuota. I test, il lint e l'APK minificato li fa la CI sulla PR, e di nuovo `release.yml` sul tag.
Nessun codice dell'app cambia in questo passo oltre al numero.

### Che cosa questa versione pubblica senza una prova sul telefono

Va detto prima del tag, perché un build verde qui non è mai bastato: «Aperto» ha 32 caselle aperte.
Dodici sono prove dal vivo o misure che aspettano il tempo o la stagione (la nebbia, la brina, i
rovesci, il temporale, il cielo d'inverno) e una è la causa del crash nativo dei test: non fermano
un rilascio. Le altre diciannove sono prove sul telefono, e fra loro ci sono cose che la 2.1.0 mette
in mano a chi scarica: tutta la famiglia delle icone, le righe e lo scorrimento dopo Material 3 1.5,
«A colpo d'occhio» di una riga, le card la sera, la percepita accanto alla parola del cielo, le
parole del gelo, la notifica coi caratteri grandi, TalkBack. E l'APK minificato di questo ramo non
è stato installato da nessuno: quello della CI (`chiaro-release-apk-testing-only`) è lo stesso
codice con la chiave di debug, e una prova di aggiornamento sopra la 2.0.0 vera si può fare solo con
la chiave vera, cioè con la release stessa.

### Il tag

`v2.1.0` su `main`, dopo le due PR unite, creato da qui per delega del committente (la 2.0.0 la
taggò lui): `release.yml` rifà test e lint, firma con la chiave vera e pubblica APK, checksum e
mapping con la sezione del CHANGELOG. La data della sezione è il 15 dic 2026: se il tag cade un altro
giorno, si corregge prima di crearlo.
