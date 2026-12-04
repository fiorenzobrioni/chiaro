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

## Stato

- **Rilasciata**: 2.0.0 (2 nov 2026, `v2.0.0`; archivio 10, «La 2.0.0»), dopo la 1.1.0
  (1 ott 2026, `v1.1.0`). Quel che entra dopo sta nella sezione `[Unreleased]` del `CHANGELOG.md`.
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
- **Chiusa il 23 nov 2026**: **Fase 18**, più modelli nei numeri e nel cielo (dal 22 nov 2026, sul ramo `claude/chiaro-forecast-engine-review-xg6n57`, PR #189): 18.1 (la misura e la regola dei numeri), 18.3 (il cielo dei tre modelli, entrato), 18.4 (la registrazione del README) e 18.6 (la chiusura); 18.2 (la temperatura dal secondo giorno) non è entrato, 18.5 è caduto con lui. Nello stesso periodo, chiesti dal committente: la verifica di testo e grafica, la riga di oggi come resto della giornata, la tinta del cielo dalla luce, il pareggio al più leggero, «Cosa è cambiato» tolta. Tutto nell'archivio 17 (`docs/planning/17-novembre-19-23.md`): «Fase 18 — Più modelli nei numeri e nel cielo: i passi» e le sezioni che la seguono, fino a «18.6». Il radar ne è fuori, valutato in «Il radar: valutato, da decidere» e in «Da decidere: se e quando».
- **Nessuna fase attiva** dal 19 al 22 nov 2026, a Fase 17 chiusa, e prima dal 16 al 19 nov 2026: quel che resta in «Aperto» sono una prova sul telefono, una misura che aspetta l'inverno e, dal 17 nov 2026, la nebbia dei due modelli da vedere dal vivo dopo il 30 novembre. Dal 17 nov 2026 anche le caselle della review del motore: due prove dal vivo e «Velato», fatto lo stesso giorno (archivio 16, ««Velato»: fatto») con la sua prova dal vivo; il temporale dedotto fuori dalla famiglia ICON, che era fra le cose «Da decidere: se e quando», è stato fatto dalla Fase 17. Il registro dal 17 al 19 nov 2026 è in `docs/planning/16-novembre-17-19.md` (la sonda, «Velato», le stelle cadenti, la nebbia vista dal vivo, la Fase 17 intera), quello dal 16 al 17 nov 2026 in `docs/planning/15-novembre-16-17.md` (la nebbia dei due modelli, la review del motore, il passo di «Velato»), quello fino al 16 nov 2026 in `docs/planning/14-novembre-12-16.md`.
- **Chiusa il 2 dic 2026**: **Fase 19**, la brina del mattino (dal 1 dic 2026, sul ramo
  `claude/youthful-hypatia-xd344l`, PR #195): 19.1 la misura, 19.2 la regola (k = 6, sulla
  copertura dei tre modelli), 19.3 le frasi, 19.4 il vetro della «Finestra» (tolto il 2 dic 2026,
  «La brina senza disegno, generica e in fondo alla scala»), 19.5 la chiusura.
  Nasce dalla valutazione del widget «Parabrezza», che non si fa. Tutto nell'archivio 18
  (`docs/planning/18-novembre-23-dicembre-2.md`), da «Il parabrezza no, la brina sì: la Fase 19»
  a «19.5 — La chiusura della Fase 19». Resta una prova dal vivo.
- **Attiva dal 4 dic 2026**: **Fase 20**, i livelli dell'Aeronautica Militare accanto all'allerta
  della Protezione Civile (sul ramo `claude/aeronautica-avvisi-4dic`): il feed italiano di
  MeteoAlarm, che il 9 set 2026 si era deciso di non leggere, si legge, come seconda voce e mai
  come allerta. 20.1 (la fonte, il modello, la riga su Oggi con il suo foglio, la guida, le
  fonti), 20.2 (Avvisi li dice sempre, anche quando non ce ne sono), 20.3 (la notifica con il
  suo interruttore, il gradino nella frase dell'hero) e 20.4 (lo stesso gradino nella frase dei
  widget, nessun chip) sono fatti; del 20.5 sono fatti la sonda e gli strumenti della misura, che
  si registra dal giorno del merge; 20.6 è aperto. Tutto in «Fase 20 — I livelli dell'Aeronautica Militare: la decisione del 9
  settembre cambia» e in «20.2 — Avvisi dice anche i livelli dell'Aeronautica, e la loro
  assenza», qui sotto nel registro.
- **Pianificata il 4 dic 2026, non iniziata**: **Fase 21**, «La giornata», la panoramica del
  giorno su Oggi: otto step, uno per chat, scritti perché ciascuno si possa fare in una sessione
  sua. Parte con il via del committente, dopo 20.2 e 20.3. Tutto in «Fase 21 — «La giornata»: la
  panoramica del giorno su Oggi», nel registro.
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
- [ ] **L'icona di «A colpo d'occhio» più dentro, sul telefono** (archivio 15, ««A colpo d'occhio»:
  l'icona cinque dp più dentro», 16 nov 2026): il 4×1 accanto a «In parole» e al widget di
  Passo, con il coperto e con il sole; il 2×1; la scheda delle ore.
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
- [ ] **Le stelle cadenti, sul telefono** (archivio 16, «Le stelle cadenti si vedono», 17 nov 2026):
  una notte di picco (le Geminidi, 13–14 dicembre, o le Leonidi se si fa in tempo) con il
  «Cielo animato» acceso, l'hero del Cielo e quello di Oggi: la scia sotto la riga del luogo e
  sopra le parole, lunga abbastanza da seguirla con l'occhio, fluida; una ogni tre quarti di
  minuto circa. E se la frequenza va bene così.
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
- [ ] **La brina, quel che resta da vedere dal vivo** («La brina dal vivo: Busnago, Cavenago, Segrate», 3 dic 2026): una sera di sola brina con l'aria che resta sopra zero, e il mattino dopo il vetro dell'auto (le notti provate erano di gelo); la sintesi della sera con «Brina: possibile sul vetro dell'auto al mattino»; una sera con la pioggia di domani, che dice la pioggia; l'idea «Ghiaccio domattina» aggiunta di nuovo, che suona la sera prima.
- [x] **20.1** La fonte, il modello e Oggi: il feed italiano di MeteoAlarm letto per le regioni dei luoghi, i livelli dell'Aeronautica Militare come seconda voce, la riga su Oggi sotto l'allerta con il suo foglio, la guida, le fonti, la privacy (Fase 20). Fatto il 4 dic 2026 («Fase 20 — I livelli dell'Aeronautica Militare», «20.1»).
- [ ] **20.1, sul telefono** («Fase 20», «Come è stato verificato»): un luogo in Lombardia, Piemonte, Veneto o Emilia-Romagna in un giorno di giallo per nebbia mostra la riga sotto l'hero, «Livello giallo per nebbia», con la regione, l'ora e «Aeronautica Militare»; il foglio con le finestre e «Cosa vuol dire»; un luogo in una regione senza segnalazioni non mostra niente; un luogo fuori dall'Italia non mostra niente; la riga va via da sola all'ora della scadenza. Il distintivo giallo sul fondo della card, di giorno e di notte, e su One UI. **Visto dal committente il 4 dic 2026** con l'APK della CI (PR #197), per un luogo in Lombardia: la riga «Livello giallo per nebbia» con «Lombardia, dalle 18:00…» («La riga dell'Aeronautica vista sul telefono», 4 dic 2026). Restano il foglio, una regione senza segnalazioni e un luogo all'estero, il distintivo di giorno e di notte, la riga che va via alla scadenza. **Tutti i punti verificati dal committente lo stesso giorno**, «tutto ok» («Il segno al posto del distintivo», 4 dic 2026); resta da vedere sul telefono il segno nuovo, e stasera la riga che passa a «fino a domani alle 08:00».
- [x] **20.2** Avvisi: la card della Protezione Civile dice anche i livelli dell'Aeronautica, con l'assenza detta («Nessun fenomeno intenso segnalato per la Lombardia») e l'età quando la lettura è vecchia. Su Oggi l'assenza resta silenzio, come per l'allerta: è Avvisi la pagina che risponde «e oggi?» (Fase 20, «I passi»). Fatto il 4 dic 2026 («20.2 — Avvisi dice anche i livelli dell'Aeronautica, e la loro assenza»): una seconda risposta sotto quella dell'allerta, la regione nell'etichetta e non nella frase, l'età dell'ultimo sguardo.
- [x] **20.2, sul telefono** («20.2», «Come è stato verificato»): in Avvisi, per un luogo in Lombardia in un giorno di giallo, sotto la risposta dell'allerta «Lombardia · Aeronautica Militare», «Livello giallo per nebbia» e le sue ore, con il segno giallo; per un luogo in una regione senza segnalazioni «Nessun fenomeno intenso segnalato» e «Letto alle…» con l'ora di un aggiornamento recente; per un luogo all'estero niente sotto l'allerta; il tocco che apre il foglio, e per la regione tranquilla il foglio che dice «Nessun fenomeno intenso segnalato per la regione.»; un luogo in Italia appena aggiunto, che dice «Ancora nessuna lettura» finché non si aggiorna; il filo fra le due risposte, di giorno e di notte; il telefono lasciato senza rete più di sei ore, che dice «Livelli non aggiornati». **Visto dal committente il 4 dic 2026**: «Fatto tutti i test e guardato tutti i punti sul telefono che mi hai indicato ed è tutto ok» («20.3 — La notifica dei livelli e il gradino nella frase»).
- [ ] **20.3, sul telefono** («20.3», «Come è stato verificato»): in Avvisi il gruppo «Aeronautica Militare» sotto «Allerte ufficiali», con l'interruttore acceso e «Avvisami da» su Giallo, di giorno e di notte; in un giorno di giallo per la regione del luogo attivo, la notifica «Livello giallo · Lombardia» che arriva **senza suono**, con «Nebbia, dalle… · Aeronautica Militare», e aperta le finestre, «Cosa vuol dire» e la fonte; che non si ripeta alla sincronizzazione dopo; il tocco che apre Avvisi; nelle impostazioni del telefono i due canali «Aeronautica Militare: giallo» e «…arancione e rosso»; con «Avvisami da» su Arancione, nessuna notifica per un giallo. Il giallo senza suono **confermato dal committente** il 4 dic 2026 («Confermo il giallo senza suono», «20.4»). Un arancione o un rosso veri (la frase dell'hero «Lombardia: livello arancione per…», il suono, la sintesi del mattino) si vedono il giorno che l'Aeronautica ne emette uno.
- [x] **20.3** Arancione e rosso: un gradino nella frase dell'hero, e una notifica con il suo interruttore. Se l'interruttore nasce acceso e da quale livello lo decide il committente; il giallo non suona mai (Fase 20, «I passi»). Fatto il 4 dic 2026 («20.3 — La notifica dei livelli e il gradino nella frase»): acceso e dal giallo per decisione del committente; il giallo arriva senza suono, confermato dal committente lo stesso giorno («20.4 — I widget»).
- [x] **20.4** I widget: se e come un arancione o un rosso dell'Aeronautica sta su un widget, accanto al segno dell'allerta (Fase 20, «I passi»). Fatto il 4 dic 2026 («20.4 — I widget»): la frase dei widget prende il gradino di Oggi, nella forma breve con la regione in fondo; nessun chip; il giallo mai su un widget.
- [ ] **20.4, sul telefono** («20.4», «Come è stato verificato»): il giorno che l'Aeronautica emette un arancione o un rosso per la regione di un luogo con un widget «A colpo d'occhio» o «In parole», la frase della card «Livello arancione per … · Regione», la stessa di Oggi in breve, senza chip; che arrivi senza aprire l'app, alla sincronizzazione che porta la lettura nuova; con l'allerta gialla della Protezione Civile lo stesso giorno, il segno giallo dell'allerta sulla sua riga e la frase dell'Aeronautica; un giallo dell'Aeronautica che non cambia niente su nessuna card.
- [x] **20.5** La sonda e la misura: il feed nella sonda mensile, accanto al bollettino (`tools/probe_dpc.py`), e tre o quattro settimane registrate per contare quanti giorni un giallo per nebbia è acceso per regione e quante volte i METAR della regione gli danno ragione, il nord Italia per primo (Fase 20, «I passi», «Quel che non è misurato»). Fatti il 4 dic 2026 la sonda e gli strumenti («20.5 — La sonda e la registrazione dei livelli»): `probe_meteoalarm.py` nella sonda mensile, `record_awareness.py` ogni tre ore su un ramo suo, `analyze_awareness.py` contro i METAR. La misura resta nella casella sotto.
- [ ] **20.5, la misura** («20.5 — La sonda e la registrazione dei livelli», «Quel che resta»): dopo il merge, il primo sguardo del workflow `Record awareness` sul ramo `measurements/awareness-it`; dopo tre settimane almeno, `analyze_awareness.py` sul file, il nord per primo: quanti giorni il giallo per nebbia è acceso per regione, POD, FAR e CSI per ora e per giorno contro i METAR, e le ore del feed. Con quei numeri si rilegge la riga discreta del giallo (se acceso quasi sempre o sbagliato quasi sempre), `AwarenessEngine.StaleAfter` (sei ore, un giudizio) e se l'età di `<updated>` può fare da sentinella nella sonda; poi si decide se il workflow resta o va via.
- [ ] **20.6** La chiusura: le condizioni d'uso di MeteoAlarm rilette prima della release, il testo dell'emittente per livello nel foglio (se regge), le immagini del README se c'è qualcosa da mostrare, la rilettura (Fase 20, «I passi»).
- [ ] **21.1** Il conto e la misura: quante righe avrebbe la card, giorno per giorno, e se la frase di oggi regge. Nessuna riga di codice dell'app (Fase 21, «21.1»).
- [ ] **21.2** Il motore: `DayBrief` in `:core:domain`, uno per la card e per le due sintesi; i testi delle notifiche non cambiano di un carattere (Fase 21, «21.2»).
- [ ] **21.3** Le tavole: la card disegnata sulla pagina vera nei suoi stati, due impaginazioni a confronto, approvate dal committente prima che entri una riga (Fase 21, «21.3»).
- [ ] **21.4** La card a schermo, di giorno: il composable, le parole, il movimento, l'accessibilità, i documenti, le immagini del README (Fase 21, «21.4»).
- [ ] **21.5** La sera: «stanotte e domani», dallo stesso motore della sintesi della sera (Fase 21, «21.5»).
- [ ] **21.6** Il giallo dell'Aeronautica entra nella card; arancione e rosso restano fuori (Fase 21, «21.6»). Dopo la 20.1 fusa, meglio dopo la 20.3.
- [ ] **21.7** La settimana che svolta: una riga solo se la misura regge (Fase 21, «21.7»). Si può saltare.
- [ ] **21.8** La chiusura: la rilettura, una settimana dal vivo, i documenti (Fase 21, «21.8»).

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
- **Il radar della Protezione Civile: «piove adesso» e le prossime due ore, in Italia** (VISION
  §12.5, aperta dal 9 set 2026). Valutato il 22 nov 2026 con la Fase 18 e lasciato fuori dalla
  fase per scelta del committente, perché si decida a parte sul costo in codice e in risorse:
  il valore, quel che c'è, quel che costa in due pezzi separabili, i passi R1–R3 e
  l'indipendenza dal resto sono nell'archivio 17, «Fase 18 — Più modelli nei numeri e nel
  cielo: i passi», «Il radar: valutato, da decidere». Il primo passo, se si fa, è una misura: con
  LibreWXR (segnalato dal committente lo stesso giorno, valutato nella stessa sezione) si fa da
  qualunque macchina; con l'API della Protezione Civile solo dall'Italia, perché da un container
  cloud risponde «Access Denied».
Uscita da questa lista il 4 dic 2026, lo stesso giorno in cui c'era entrata, perché pianificata:
**«La giornata»**, la card su Oggi con la panoramica del giorno, ora Fase 21 con i suoi otto step
(«Fase 21 — «La giornata»: la panoramica del giorno su Oggi»). Il via a cominciarla resta del
committente.

Uscito da questa lista il 19 nov 2026, perché fatto: **il temporale dedotto dalla CAPE** (archivio
15, «La review del motore, punto 4»), partito lo stesso giorno come step 17.4 e 17.5 della Fase
17, una possibilità del giorno e non un pericolo dell'ora (archivio 16, «17.4», «17.5» e «17.8»).

Riletto il 2 dic 2026, all'archivio 18, a Fase 19 chiusa (il registro aveva passato le 1 000 righe): le caselle nate dal 23 nov 2026 rimandano all'archivio 18 (`docs/planning/18-novembre-23-dicembre-2.md`); nessuna fase è attiva; restano aperte una prova sul telefono (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), le prove dal vivo delle fasi passate (la nebbia dei due modelli dopo il 30 novembre, l'hero nelle ore da 0,1 mm, «Velato», e la prossima estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre modelli d'estate) e una della Fase 19 (la brina, dal vivo, quest'inverno), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge, gli avvisi ufficiali fuori dall'Italia e il radar. Riletto il 23 nov 2026, all'archivio 17, a Fase 18 chiusa (il registro aveva passato le 1 000 righe): le caselle nate dal 19 nov 2026 rimandano all'archivio 17 (`docs/planning/17-novembre-19-23.md`); nessuna fase è attiva; restano aperte due prove sul telefono (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), le prove dal vivo delle fasi passate (la nebbia dei due modelli dopo il 30 novembre, l'hero nelle ore da 0,1 mm, «Velato», e la prossima estate il temporale senza la soglia, il temporale possibile e i rovesci) e una della Fase 18 (il cielo dei tre modelli d'estate e nella nebbia), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge, gli avvisi ufficiali fuori dall'Italia e il radar. Riletto il 19 nov 2026, all'archivio 16, a Fase 17 chiusa (il registro aveva passato le 1 000 righe): le caselle nate dal 17 nov 2026 rimandano all'archivio 16 (`docs/planning/16-novembre-17-19.md`); nessuna fase è attiva; restano aperte due prove sul telefono (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), sei prove dal vivo (la nebbia dei due modelli dopo il 30 novembre, l'hero nelle ore da 0,1 mm, «Velato», e la prossima estate il temporale senza la soglia, il temporale possibile e i rovesci) e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia, e il temporale dedotto dalla CAPE ne è uscito, fatto. Riletto il 17 nov 2026, all'archivio 15, dopo il merge della review del motore (PR #181): le caselle nate dal 16 nov 2026 rimandano all'archivio 15 (`docs/planning/15-novembre-16-17.md`); nessuna fase è attiva; restano aperte una prova sul telefono (l'icona di «A colpo d'occhio» più dentro), tre prove dal vivo (la nebbia dei due modelli dopo il 30 novembre, l'hero nelle ore da 0,1 mm, il temporale senza la soglia la prossima estate), il cielo d'inverno contro il satellite, che aspetta febbraio 2027, e «Velato», misurato e rimandato a una sessione sua, con il passo scritto nell'archivio 15; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge, gli avvisi ufficiali fuori dall'Italia e, dal 17 nov 2026, il temporale dedotto dalla CAPE. Riletto il 16 nov 2026, all'archivio 14, a registro chiuso: le caselle nate dal 12 nov 2026 rimandano all'archivio 14 (`docs/planning/14-novembre-12-16.md`); la Fase 16 e la Fase 14 sono chiuse e nessuna fase è attiva; restano aperte una prova sul telefono (quel che cade nell'hero del Cielo) e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia, che non sono lavoro finché il committente non lo dice. Riletto il 12 nov 2026, all'archivio 13, all'inizio del 16.11: le caselle nate dal 12 nov 2026 rimandano all'archivio 13 (`docs/planning/13-novembre-12.md`), la descrizione degli step della Fase 16 resta nell'archivio 11 (16.11 aperto: «Fase 16», «Gli step»); restano aperte le prove sul telefono (la revisione di Oggi, l'hero, 16.8, 16.9, e 16.10 che decide se «Punta il telefono» si tiene), il peso della cifra da confermare, la trasmissione di Gadgetbridge decisa e da fare, 14.12 in attesa e il cielo d'inverno contro il satellite; due proposte non decise, la nebbia, il temporale e la meteora nella finestra e nell'hero del Cielo, e il fuso della macchina nelle immagini dei widget del README. Riletto il 12 nov 2026, all'archivio 12, all'inizio del 16.8: le caselle nate dal 10 nov 2026 rimandano all'archivio 12 (`docs/planning/12-novembre-10-11.md`), la descrizione degli step della Fase 16 resta nell'archivio 11 (16.8–16.11 aperti: «Fase 16», «Gli step»); restano aperte le prove sul telefono (la revisione di Oggi, l'hero, le due caselle del 16.4, 16.5, 16.6, 16.7, la notte bianca), il peso della cifra e «Costellazioni» accesa da confermare, la trasmissione di Gadgetbridge decisa e da fare, 14.12 in attesa e il cielo d'inverno contro il satellite; due proposte non decise, la nebbia, il temporale e la meteora nella finestra e nell'hero del Cielo, e il fuso della macchina nelle immagini dei widget del README. Riletto il 10 nov 2026, all'archivio 11, all'inizio del 16.3: le caselle nate dal 2 nov 2026 rimandano all'archivio 11 (`docs/planning/11-novembre-2-10.md`), dove sta anche la descrizione degli step della Fase 16 (16.3–16.11 aperti: «Fase 16», «Gli step»); restano aperte le prove sul telefono (la revisione di Oggi, l'hero, 16.1, 16.2), il peso della cifra da confermare, la trasmissione di Gadgetbridge decisa e da fare, 14.12 in attesa e il cielo d'inverno contro il satellite; una proposta non decisa, la nebbia, il temporale e la meteora nella finestra e nell'hero del Cielo. Riletto il 2 nov 2026, all'archivio 10, con la 2.0.0: le caselle chiuse dal 29 ott 2026 (15.13, 15.14) rimandano all'archivio 10 (`docs/planning/10-verso-2.0.0.md`); restano aperte 14.12, in attesa, e il cielo d'inverno contro il satellite, che aspetta dicembre; nessuna proposta non decisa. Riletto il 29 ott 2026, dopo la rilettura della Fase 15: aperte 15.13 e 15.14, la coda; e come prima 14.12, in attesa, e il cielo d'inverno contro il satellite, che aspetta dicembre; nessuna proposta non decisa. Riletto il 29 ott 2026, all'archivio 09: le caselle della Fase 15 sono tutte chiuse (in `docs/planning/09-ottobre-28-29.md`), restano aperte 14.12, in attesa, e il cielo d'inverno contro il satellite, che aspetta dicembre; nessuna proposta non decisa. Riletto il 28 ott 2026, all'archivio 08, lo stesso giorno dell'apertura della Fase 15: le caselle sopra sono della Fase 14 (14.12 in attesa) e della Fase 15 (in `docs/planning/08-ottobre-27-28.md`), nessuna proposta non decisa. Riletto il 27 ott 2026, all'archivio 07: le caselle della Fase 14, nessuna proposta non decisa. Fino al 26 ott 2026 nessuna casella aperta (riletto il 22 ott 2026, all'archivio 06):
le ultime chiuse quel giorno stanno in `docs/planning/06-ottobre-20-22.md`, «Cielo: la finestra
reale nella card Stanotte», «Il widget «Momenti del cielo» va via», «Le notifiche: ogni riga nella
forma che sta in una riga», «Il widget «Le prossime ore» va via».

---

## Registro dal 2 dic 2026, dopo l'archivio 18

## La review di controllo della Fase 19, e le correzioni (committente, 2 dic 2026)

Il committente: «fai una review di controllo dell'implementazione fatta e poi apri una PR». La
review del ramo contro `main` ha trovato due problemi e quattro cose minori. Cambia due decisioni
dell'archivio 18 («19.3 — Le frasi della brina»): il posto della brina nella frase di Oggi e la
frase della brina già sul vetro.

### Cosa ha trovato, e cosa è cambiato

- **La brina nascondeva la nebbia.** Stava nello stesso gradino del gelo, prima della nebbia in
  arrivo; detta su due notti su tre dell'inverno in Insubria, dove il gelo era detto su una su
  quattro, e in notti serene e calme, che sono anche quelle della nebbia, avrebbe taciuto
  l'avviso che conta di più per chi guida. **Ora viene dopo la nebbia**; il gelo dell'aria resta
  dov'era. Un test nuovo, «la nebbia in arrivo passa davanti alla brina».
- **TalkBack non sentiva la brina della «Finestra».** La nota è dipinta nell'immagine e
  l'immagine non aveva descrizione, «la didascalia dice quel che l'immagine mostra»; ma la
  didascalia di notte è il verdetto del cielo. **Ora la nota della brina è la descrizione
  dell'immagine**; senza brina resta nessuna. Un test che compone la card e la legge.
- **La minima della brina già sul vetro era quella delle ore rimaste**, non della notte: alle
  07:30 poteva dire «minima 2°» dopo una notte a 0,5°. **Ora «Brina sui vetri adesso»**, senza
  minima.
- **La riga della notte della sintesi della sera** poteva dire «Brina» sotto una frase «Gelo
  verso le 08:00», quando l'aria gela solo dopo l'alba (la riga finisce all'alba, la brina legge
  fino alle 10). Ora la brina della riga è solo quella di una notte la cui aria non gela.
- **Lo strumento di misura** dice quando il suolo osservato copre meno del 95% delle ore di un
  periodo, invece di lasciar cadere le notti in silenzio (a gennaio il file del decennio può non
  avere ancora dicembre).
- **Lasciato così, e detto**: le regole già fatte da «Ghiaccio domattina» non combaciano più
  con l'idea, che il foglio offre di nuovo. È voluto: chi vuole il vetro aggiunge l'idea nuova,
  chi tiene la vecchia tiene lo 0 °C con cui l'ha scritta (CHANGELOG, «Changed»).

### Come è stato verificato

`HeadlineEngineTest` (58), `AlertNotifierTest` (31), `WindowFrostTest` (4), poi la suite intera
e il lint.

## La brina senza disegno, generica e in fondo alla scala (committente, 2 dic 2026)

Dopo il parere sul valore della fase (le frasi valgono il loro peso, il vetro della «Finestra»
è la parte più debole), il committente:

- **Il vetro della «Finestra» si toglie.** «Lasciamolo come è ora senza modifiche grafiche.» Via
  il bianco, la grana, la nota «Brina dalle…» con la sua pillola e la sua descrizione per
  TalkBack, lo switch «Brina sui vetri» e la sua chiave, le stringhe, `WindowFrostTest`, la riga
  della guida: i quattro file del widget tornano come in `main`, perché il 19.4 non aveva toccato
  altro. Cambia l'archivio 18, «19.4 — Il vetro della «Finestra»», e la parte del 19.5 e della
  review che lo riguardano. Una chiave `window_frost_<id>` scritta dagli APK di debug di questi
  giorni resta dove è, innocua: non è mai uscita in una release.
- **La frase resta, ma all'ultimo gradino.** Non copre la pioggia né la nebbia: viene dopo la
  nebbia, il vento, la pioggia possibile di oggi, l'ombrello di domani e il caldo di domani, e
  prima solo della frase della giornata tranquilla. Il gelo dell'aria resta al suo posto. Cambia
  la review di controllo (archivio 18), che l'aveva messa subito dopo la nebbia.
- **Generica, mai «sui vetri».** «Brina dalle 05:00, minima 1°», «Brina adesso»; in inglese
  «Ground frost from…», perché «Frost» è già il gelo dell'aria, e «ground frost» è il nome che le
  dà il Met Office. Più onesto anche per la misura, che è sul suolo e non sul vetro. La riga della
  notte dice «Brina: possibile sul vetro dell'auto al mattino» (il «possibile» è quel che la misura
  sa del vetro), l'idea «Ghiaccio domattina» «Brina o ghiaccio dalle…», le variabili «la brina
  nelle prossime 6 / 12 ore».
- **k resta 6.** Il committente ha chiesto se fosse meglio 5. Sulla copertura che l'app legge, 6
  vale quanto 5 d'inverno e meglio d'autunno in Insubria (0,54 contro 0,48, su 60 notti viste:
  una differenza che ha il suo rumore, ma va tutta nello stesso verso in ogni fetta salvo la
  montagna d'inverno, 0,71 contro 0,73). La ragione di 5, «il vetro è più caldo dell'erba, meglio
  dirla meno», pesava finché la frase parlava del vetro; ora parla del suolo, che è quel che è
  stato misurato, e 6 lo dice ancora un po' meno spesso di quanto geli (bias 0,86). In fondo alla
  scala, un falso allarme costa meno: non nasconde niente.

### Come è stato verificato

`HeadlineEngineTest` (la nebbia, la pioggia possibile e l'ombrello di domani prima della brina),
`AlertNotifierTest` (con la pioggia di domani la sintesi dice la pioggia e la riga della notte la
brina; senza, la frase è la brina), i test della «Finestra» come in `main`; la suite intera e il
lint. STATES §6 e §7, DESIGN, VISION §5.9 (la proposta e il disegno, fuori), la guida, il
CHANGELOG, il README.

## La brina nella frase tranquilla della sera (committente, 2 dic 2026)

Il committente, dal telefono a Busnago: in Oggi la frase diceva «Brina dalle 18:00», dove l'app
di prima diceva «Asciutto per i prossimi 7 giorni, domani tra 0 e 8». La brina, ultimo gradino
della scala, prendeva il posto della frase della giornata tranquilla intera. Poi: «sembrano due
info unite… questa seconda parte è utile o no?».

### Cosa è cambiato

- **La brina non è più un gradino**: è la seconda metà della frase tranquilla, dopo il picco
  del giorno, al posto dell'escursione di domani, quando la notte gela il suolo con l'aria sopra
  zero: «Asciutto per i prossimi 7 giorni, brina stanotte», «brina adesso» quando c'è già. Di
  giorno, prima del picco, resta la massima; dopo mezzanotte la massima del giorno nuovo, come
  sempre. `Headline.Hoarfrost` e le sue quattro stringhe vanno via; `Headline.Calm.Warmth.Frost`
  le sostituisce. Cambia «La brina senza disegno, generica e in fondo alla scala» qui sopra.
- **Perché l'escursione di domani**: delle due metà è la più debole, ripete la prima riga della
  settimana sotto la frase, ed era lì perché dopo il picco la seconda metà avesse qualcosa da
  dire. La brina è un fatto che la pagina non dice altrove. L'asciutto e il picco restano.
- **Senza ora.** «Dalle 18:00» non era un errore: misurato sul file della fase, sulle notti che
  la regola dice, la prima ora detta e la prima vista coincidono in mediana (quartili −1 e +2
  ore), e il prato gela alle 18 già in quattro notti di brina su dieci (42% in Insubria). Ma
  l'ora si legge male e non serve; «stanotte» è quel che la misura dice, la notte che gela.
- **I widget**: la forma breve lascia la giornata tranquilla allo stato del cielo, e la brina
  con lei. Le sintesi dicono la frase tranquilla o le sue metà.
- Le immagini del README non cambiano: la notte della foto notturna (23 novembre) non gela con
  k = 6; la sola notte di brina della registrazione è quella fra il 28 e il 29.

### Come è stato verificato

`HeadlineEngineTest` (dopo il picco la brina, di giorno il picco, la scala prima della frase
tranquilla, il gelo, la brina già a terra), `CalmTextTest` («Asciutto per i prossimi 7 giorni,
brina stanotte», «Brina adesso»), `AlertNotifierTest` (con la pioggia di domani la pioggia, senza
«Ground frost tonight»); la suite intera e il lint. STATES §7, DESIGN, la guida, il CHANGELOG.

## La brina sulla riga di domani, Busnago e Cavenago (committente, 2 dic 2026)

**Dal vivo, Busnago, 2 dic 2026 alle 19:35**: la frase di Oggi diceva «Asciutto per i prossimi 7
giorni, brina adesso», e il committente: «c'era una leggera brina nei campi». La prima conferma
dal vivo; la casella «La brina, dal vivo» resta aperta per il resto (il mattino, la sintesi della
sera, l'idea).

**La brina nella frase dei giorni della settimana: solo domani** (committente: «solo domani…
non sarebbe una previsione per nulla attendibile andare oltre»). La riga di domani chiude la sua
frase con «brina al mattino» (`WeekDay.frost`, `OpenDaySentence`), quando la notte che finisce
quel mattino gela il suolo; nessun'altra riga lo dice. È la sola notte su cui la regola è
misurata detta il giorno prima (Heidke 0,57 in Insubria); dal giorno dopo nuvole e vento, che la
regola legge, non sono misurati, e per la pioggia la parte del giorno si dice solo fino al terzo.
Una misura sui giorni dal secondo al sesto è possibile (le corse precedenti di Open-Meteo), e non
è stata fatta: il committente non la chiede.

**Cavenago di Brianza, la notte fra l'1 e il 2 dic 2026** (il committente: «faceva freddissimo e
i prati erano brinati, brina anche su alberi e staccionate di legno»). La previsione come l'app la
leggeva (`best_match`, la copertura dei tre modelli): aria da 3,9° alle 18 a −2,6° alle 7, sereno
fino a mezzanotte e poi fra il 14 e il 63%, vento sotto i 5 km/h, la rugiada quasi uguale
all'aria al mattino (−2,8° contro −2,6°: aria satura, la brina spessa anche sul legno). La regola
dice brina in ogni ora dalle 18 alle 10, e la corsa del giorno prima lo stesso. **L'app ha detto
«Gelo verso le 07:00, minima −3°»**: il gelo dell'aria viene prima, una frase per notte, come
prima di questa fase; il mattino, col gelo già in corso, la frase tace (il numero grande lo dice)
e la frase tranquilla dice la massima. La brina c'era anche per la regola, e nella riga della
notte della sintesi della sera vince «Gelo: ghiaccio sui vetri al mattino».

### Come è stato verificato

`OpenDaySentenceTextTest` («Sereno tutto il giorno, brina al mattino»), `TodayStateBuilderTest`
(la brina sulla riga di domani e su nessun'altra); la suite intera e il lint. Le immagini del
README non cambiano: la notte prima della riga di domani della registrazione (24 novembre) non
gela.

## La brina dal vivo: Busnago, Cavenago, Segrate (committente, 3 dic 2026)

Le prove del committente, con l'APK della PR #195:

- **Busnago, 2 dic alle 19:35**: «Asciutto per i prossimi 7 giorni, brina adesso», e «una leggera
  brina nei campi».
- **Cavenago di Brianza, 3 dic alle 6:00 circa**: brina su prati e vetri delle auto, −2 °C. La
  previsione che l'app leggeva: aria da 3,5° alle 18 a −2,6° alle 6 (−2,8° alle 8), nuvole fra
  l'1 e il 51%, vento sotto i 5 km/h. Notte di gelo: «Gelo verso le 08:00, minima −3°», e la
  regola della brina dalle 18; la riga di domani del 2 dic diceva «brina al mattino».
- **Segrate, 3 dic alle 6:45 circa**: brina su prati e auto. La previsione: aria da 4,5° alle 18 a
  −1,5° alle 8, sereno fino alle 3, vento 5 km/h. Notte di gelo anche lì, e la brina dalle 18.

Tre notti, tre volte la brina vista dove la regola la diceva; nessun falso allarme ancora. Due
erano notti di gelo, dove la frase è quella di prima: resta da vedere una notte di sola brina, con
l'aria sopra zero, e il vetro dell'auto il mattino dopo, quella per cui la regola è nata. La
casella «La brina, dal vivo» è spuntata e quel che resta passa a una sua.

Il committente: «pronto a mergiare la PR in main».

## La sonda del 3 dic 2026: il bollettino senza allerte (committente, 3 dic 2026)

La sonda mensile (workflow `Probe provider`, 3 dic 2026 alle 5:10) è uscita rossa, e il
committente ha chiesto di verificare. **Il provider non c'entra**: i 46 luoghi, i modelli e il peso
(9,1 chiamate a fetch) sono quelli di prima. È scattato il canale della Protezione Civile: «il CAP
non ha blocchi info» e «nessuna area con il geocodice Zona di Allerta».

**Il bollettino non è rotto: è un bollettino senza allerte.** `Cap_20261202_1409.xml` è di 353
byte, un `<alert>` CAP 1.2 senza blocchi `info`, con la sola nota «Per la giornata di oggi:
nessuna / Per la giornata di domani: nessuna»: nessuna criticità in tutta Italia per il 2 e il 3
dicembre. **L'app lo legge giusto**: `DpcBulletinReader.toBulletin` prende i due giorni dalla
data di invio, e senza blocchi nessuna zona ha un livello, cioè «Nessuna allerta» dappertutto; la
nota non nomina regioni e non si mostra. Lo fissa già un test di `DpcBulletinReaderTest` («the
bulletin always covers the day it was sent and the next, even when green»).

**La sonda era troppo stretta**: voleva almeno un blocco e una zona, e in un giorno senza allerte
non ce ne sono. Ora (`tools/probe_dpc.py`) un CAP senza blocchi passa se la nota dice «nessuna»
per oggi e per domani; senza blocchi e senza quella nota scatta come prima, e così un CAP con
blocchi ma senza zone. La riga della tabella dice «nessuna allerta oggi e domani». Provato sul
bollettino del 2 dic e sui tre casi della sentinella. La prossima sonda è quella del 2 gennaio, o
a mano dal tab Actions.

## Fase 20 — I livelli dell'Aeronautica Militare: la decisione del 9 settembre cambia (committente, 4 dic 2026)

Nasce da una conversazione su Oggi (la frase dell'hero, la panoramica della giornata; la proposta
che ne è uscita, «La giornata», è la Fase 21, pianificata lo stesso giorno, più sotto). Il committente ha chiesto se
leggere anche le segnalazioni dell'Aeronautica Militare, che le altre app mostrano e che per la
nebbia sono le sole: «anche se alcune generiche per località, sono molto utili, soprattutto se ci
si mette in viaggio. Si ha l'idea generale della situazione». E ha deciso: «Modifichiamo pure la
decisione presa da me il 9 settembre».

### La decisione che cambia

**Cambia** la decisione del 9 set 2026 nell'archivio 02 (`docs/planning/02-settembre-8-18.md`,
«Fase 12 — Allerte ufficiali, secondo strato: MeteoAlarm», «Decisioni già prese»): «il feed
italiano di MeteoAlarm non si legge», e con lei VISION §12.8 («in Italy the Protezione Civile is
the only voice»). Da oggi il feed italiano si legge.

**Non cambia la sua ragione**, che resta vera e diventa la regola della fase: il CAP
dell'Aeronautica dice di sé che i suoi livelli «non rappresentano i messaggi di Allerta Ufficiali
che vengono emessi dal Servizio Nazionale di Protezione Civile». Quindi:

- **Due voci, mai una somma.** L'allerta resta della Protezione Civile, con il suo modello, il suo
  banner e la sua notifica. I livelli dell'Aeronautica sono un modello a parte (`Awareness*` in
  `:core:domain`, la parola è quella di MeteoAlarm) e non entrano in `WarningHazard`: un rosso
  dell'una e un giallo dell'altra non si fondono in un livello solo e nessuna copre l'altra.
- **Mai la parola «allerta».** A schermo è «Livello giallo per nebbia», con la regione, l'ora e
  «Aeronautica Militare». Lo fissa un test (`AwarenessTextTest`, «nothing here says allerta»). Il
  foglio lo dice in chiaro, in «Cosa vuol dire»: quanto sarà intenso il fenomeno sull'intera
  regione, non in un punto e non i suoi effetti sul territorio; l'allerta ufficiale è l'altra.
- **Un giallo è un fatto del giorno, non l'allarme della pagina.** Un giallo per nebbia in pianura
  d'inverno è di molti giorni: una superficie gialla piena ogni mattina a febbraio non la legge
  più nessuno. Sta su una riga sul fondo delle card, con il solo distintivo nel colore del
  livello. Un arancione o un rosso prende il colore del livello, come il banner dell'allerta.

Resta quel che il 9 e l'11 settembre si era deciso per il resto d'Europa: gli avvisi fuori
dall'Italia sono in «Da decidere: se e quando» e questa fase non li tocca. Il lettore del feed è
scritto per l'Italia (la tabella delle regioni è italiana); il formato è quello di ogni paese di
MeteoAlarm, ma niente qui è una promessa su di loro.

### Le misure (4 dic 2026)

- **Il feed**: `https://feeds.meteoalarm.org/feeds/meteoalarm-legacy-atom-italy`, 11 KB, 7 voci,
  tutte giallo per nebbia su Piemonte, Lombardia, Veneto ed Emilia-Romagna, oggi e domani. L'area
  è la regione intera, con il codice `EMMA_ID`; il mittente è il CNMCA dell'Aeronautica; i
  diritti dichiarati sono «terms equivalent to CC BY 4.0».
- **Il CAP**: 3,9 KB l'uno, in due lingue (en-GB, it-IT). I soli campi codificati sono i due
  parametri `awareness_level` («2; yellow; Moderate») e `awareness_type` («4; Fog»); il testo è
  generico e uguale per ogni voce, più l'avvertenza. Le finestre finiscono al minuto 59.
- **Le regioni**: la tabella dei geocodici di MeteoAlarm del 13 nov 2026
  (`MeteoAlarm_Geocodes_2026_11_13.json`, sul loro GitLab) ha per l'Italia venti aree, da IT001
  Calabria a IT020 Friuli Venezia Giulia, una per regione e senza alias. Sono le stesse venti
  regioni delle zone della Protezione Civile che l'app ha già: il luogo trova la sua regione dalla
  sua zona d'allerta, senza una geometria in più.
- **Dodici paesi campionati**: `cap:event` nell'Atom è prosa, in molte forme; il numero in
  `awareness_type` è stabile (visti 1, 2, 3, 4, 6, 10, 12). È la regola dello spike dell'11 set
  2026 e resta: livello e fenomeno si leggono solo dai parametri del CAP, dal numero prima del
  primo punto e virgola.
- **Le richieste**, contate con la fonte vera contro il feed vero: 3 al primo sguardo per un
  luogo in Lombardia (il feed e i due CAP della regione), **1 quando niente è cambiato**, 6 per
  tutta l'Italia di oggi. Il feed non ha ETag né richieste condizionali (spike dell'11 set 2026):
  l'app legge la testa della risposta fino al suo `<updated>` e si ferma lì se è quello che ha.
- **L'`<updated>` si muove anche a voci ferme**: fra le 08:36 e le 09:05 UTC è cambiato con le
  stesse sette voci. Allora si rilegge il feed intero, ma nessun CAP: quelli in mano si tengono
  per identificatore.
- **Le ore di emissione** viste: 10:14 il 2 dic, 10:34 il 3 dic, ora italiana. Un'emissione al
  giorno, a metà mattina; la cadenza di un'ora la prende entro un'ora.

### 20.1 — La fonte, il modello e Oggi

**Il modello** (`:core:domain`, `warnings/Awareness.kt`, Kotlin puro). `AwarenessHazard` con il
numero di MeteoAlarm (vento 1, neve e ghiaccio 2, temporali 3, nebbia 4, caldo 5, freddo 6,
mareggiate 7, incendi 8, valanghe 9, pioggia 10, allagamenti 12, pioggia e allagamenti 13);
`AwarenessNotice` (un fenomeno, un livello, una regione, una finestra); `AwarenessFeed` (lo
stampo del feed, le aree lette, le segnalazioni, le aree **non lette**); `AwarenessAreas`, la
tabella regione → `EMMA_ID`, esplicita e non dedotta, confrontata da un test con le venti regioni
dell'asset delle zone; `AwarenessEngine` (dal CAP alle segnalazioni, e dal feed al luogo: via
quel che è scaduto, le finestre di un fenomeno allo stesso livello che si toccano unite in una, il
livello più alto per primo); `AwarenessFetchPolicy` (un'ora; subito se una regione dei luoghi non
è mai stata letta).

**La fonte** (`:core:data`, `AwarenessSource`, `AwarenessFeedParser`; `CapParser` legge ora anche
i `<parameter>`). **Chiude sul sicuro**: una voce senza area, o con un'area che la tabella delle
venti regioni non ha (il giorno che MeteoAlarm tagliasse l'Italia in un altro modo), rende non
lette tutte le regioni chieste; un CAP che non arriva o non si legge, un numero di fenomeno o di
livello che l'app non conosce, un CAP che parla di un'altra regione rispetto alla sua voce,
rendono non letta la sua regione; un CAP con l'indirizzo fuori dall'host del feed non si segue; al
più 40 CAP a sguardo. Gli ultimi due casi sono entrati alla rilettura, lo stesso giorno: la prima
stesura li saltava in silenzio, che è l'errore dell'11 settembre (VISION §12.8, Lubiana). Un errore di rete fa fallire lo sguardo intero e tiene la lettura
in mano, le cui segnalazioni valgono fino alla loro scadenza e non oltre. Le voci non `Actual`, i
`Cancel` e quelle scadute si saltano. Il livello 1 (verde) è una risposta, non un errore.

**Il job** (`:core:sync`, `AwarenessStep`): un passo del job periodico e del tiro a ricaricare,
inerte senza un luogo in Italia, silenzioso (nessuna notifica: è il 20.3). Non lancia mai al
worker.

**Il disco**: un documento solo in `OfficialWarningStore` (`awareness_it`), riscritto intero a
ogni lettura, con le sole regioni dei luoghi e quel che in esse deve ancora finire, più l'ora
dell'ultimo tentativo. Tolto l'ultimo luogo in Italia, il passo li cancella. Una segnalazione
salvata con un fenomeno che una versione non conosce rende non letta la sua regione, non sparisce.

**Oggi** (`AwarenessBanner`, `AwarenessSheet`, `AwarenessText`; DESIGN §8.13b). La riga sta sotto
il banner dell'allerta, due righe come lui: «Livello giallo per nebbia» e «Lombardia, fino alle
13:00 · Aeronautica Militare». Con più fenomeni una proposizione per livello, il più alto per
primo («Livello arancione per vento, giallo per neve e ghiaccio e nebbia»). L'ora è quella che il
lettore dice: il 12:59 dell'emittente è «fino alle 13:00», il 23:59 è «fino a mezzanotte», del
giorno che copre (il primo disegno diceva «fino a dom 6 alle 00:00» per una finestra del sabato).
La finestra che finisce toglie la riga al suo minuto, senza una richiesta. Una regione con
segnalazioni che non si sono potute leggere disegna la riga lo stesso, senza livello:
«Segnalazioni dell'Aeronautica Militare non leggibili». Il foglio: ogni fenomeno con il livello
come parola e le sue finestre intere, «Cosa vuol dire», chi lo dice e quando l'ha emesso, e il
pulsante per la pagina di MeteoAlarm.

**Il giallo come inchiostro non regge**: il giallo del livello sul fondo della card sta a 1,3:1
di giorno (#FCC800 su #F1EDE8, 1,34). Il distintivo usa la coppia misurata (l'inchiostro del
livello sul suo contenitore, DESIGN §2.3: 5,7:1 di giorno, 5,9:1 di notte), 28 dp con il segno a
16 dp; di notte il bordo del distintivo sul fondo è debole (1,6:1) e a portarlo è il segno.

**La guida, le fonti, la privacy**: un paragrafo nella guida dopo le allerte ufficiali; una riga
nelle fonti delle Impostazioni («Fenomeni intensi — Aeronautica Militare, tramite MeteoAlarm»);
il testo sulla privacy nomina MeteoAlarm, «che vede al più la regione dei tuoi luoghi in Italia»
(il feed è lo stesso per tutti; un CAP è di una regione).

**Il costo**: un host nuovo, `feeds.meteoalarm.org`, che non è Open-Meteo: le 9,1 chiamate a
fetch non cambiano. Verso MeteoAlarm, al più uno sguardo l'ora nel job che gira già, e solo con
un luogo in Italia: una richiesta, più il feed intero quando lo stampo è cambiato e un CAP da 3,9
KB per ogni segnalazione nuova delle regioni dei luoghi (oggi due per regione). Nessun timer suo,
nessuna richiesta all'ora piena in più di quelle del job.

### Come è stato verificato

- **Dal vivo, il 4 dic 2026**: la fonte vera contro il feed vero, da un test usa e getta poi
  tolto. Primo sguardo per la Lombardia: 3 richieste, due segnalazioni di giallo per nebbia;
  secondo sguardo: 1 richiesta, «niente di nuovo»; tutta l'Italia: 6 richieste, 20 aree, 7
  segnalazioni, nessuna regione non letta. Le sette sono quelle che la pagina di MeteoAlarm
  mostrava per l'Italia.
- **Sui dati registrati quel giorno** (`core/data/src/test/resources/meteoalarm/`: il feed e un
  CAP veri): `AwarenessEngineTest`, `AwarenessSourceTest` (anche la tabella delle regioni contro
  l'asset e l'andata e ritorno sul disco), `AwarenessStepTest`, `AwarenessTextTest`.
- **A schermo**: la riga e il foglio disegnati da un test usa e getta poi tolto, di giorno e di
  notte, con un giallo, un arancione, un rosso e la riga «non leggibili». Guardati.
- **Non verificato**: niente è stato visto su un telefono (la casella «20.1, sul telefono»).
  Arancione e rosso, e ogni fenomeno diverso dalla nebbia, sono costruiti nei test e non visti
  nel feed: l'Italia oggi dava solo nebbia in giallo.

### Quel che non è misurato

- **Quanto spesso un giallo è acceso, e quanto ha ragione.** Un giorno di feed non lo dice. La
  scelta della riga discreta per il giallo è un giudizio, non una misura: il 20.5 conta i giorni
  per regione su tre o quattro settimane e li mette contro i METAR, il nord Italia per primo.
  Se il giallo per nebbia risultasse acceso quasi sempre o sbagliato quasi sempre, la riga si
  rilegge.
- **Il contro-argomento, detto**: una segnalazione per un'intera regione dice «nebbia in
  Lombardia» a chi sta a Sondrio come a chi sta a Lodi, mentre lo stato dell'ora dell'app è del
  punto. Le due cose possono non concordare, e non devono: una è la previsione del luogo, l'altra
  la voce di un'autorità sulla regione, e la riga lo dice con la regione nel testo. È il motivo
  per cui serve a chi si mette in viaggio, ed è il motivo per cui non entra nella frase dell'hero
  finché è gialla.
- **Le condizioni d'uso di MeteoAlarm** sono quelle lette il 9 set 2026 e dichiarate nel feed
  (equivalenti a CC BY 4.0, il nome dell'emittente e l'ora di emissione, che il foglio stampa):
  si rileggono prima di una release (20.6).

### I passi

- **20.1** La fonte, il modello e Oggi. Fatto, questa sezione.
- **20.2** Avvisi: la card dice anche i livelli dell'Aeronautica, con l'assenza detta e l'età.
- **20.3** Arancione e rosso: il gradino nella frase dell'hero e la notifica con il suo
  interruttore. Il giallo non suona mai.
- **20.4** I widget: da decidere con il committente prima di disegnare.
- **20.5** La sonda mensile per questo feed, e la misura di tre o quattro settimane.
- **20.6** La chiusura: le condizioni rilette, il testo dell'emittente nel foglio, il README.

## La riga dell'Aeronautica vista sul telefono (committente, 4 dic 2026)

La CI della PR #197 è passata (test, lint, i due APK, 14 minuti) e il committente ha provato
l'APK lo stesso giorno: per un luogo in Lombardia Oggi mostra la riga «Livello giallo per nebbia»
con «Lombardia, dalle 18:00…». È quel che il feed delle 10:36 diceva: giallo per nebbia su
Piemonte, Lombardia, Veneto ed Emilia-Romagna dalle 18:00 alle 08:00 del 5, poi dalle 18:00 del 5
all'01:00 del 6 (otto voci; l'emissione del giorno è arrivata alle 10:36, dopo le 10:14 e le
10:34 dei due giorni prima).

È la prima volta che la catena intera gira su un telefono: il job, il feed, i due CAP, il disco,
la regione dal luogo, la riga. La casella «20.1, sul telefono» resta aperta per quel che non è
stato ancora guardato: il foglio, una regione senza segnalazioni e un luogo all'estero, il
distintivo di giorno e di notte, la riga che cambia in «fino a domani alle 08:00» alle 18:00 e va
via alla scadenza.

## Il segno al posto del distintivo (committente, 4 dic 2026)

Il committente ha verificato sul telefono tutti i punti della casella «20.1, sul telefono» (il
foglio, una regione senza segnalazioni, un luogo all'estero, la guida, le impostazioni): «tutto
ok». Il distintivo giallo si vede bene con il tema chiaro e con lo scuro, ma **non gli piace
com'è disegnato**: vorrebbe il solo simbolo di pericolo, senza il riquadro, come lo portano le
righe di Avvisi, nel colore dell'allerta.

**Sul riquadro ha ragione**: un quadrato arrotondato con un segno dentro, a schermo, è un
pulsante o l'icona di un'app, e nessun'altra riga della pagina porta il suo disegno in una
scatola. **Sul solo giallo no, ed è una misura**: il segno disegnato nel giallo del livello sta a
1,3:1 sul fondo della card di giorno (#FCC800 su #E6EFF9, 1,35), sotto il 3:1 che un segno deve
avere; il giallo qui è misurato come fondo del suo inchiostro, non come inchiostro (DESIGN §2.3).

Disegnati i quattro modi sulla stessa riga, di giorno e di notte, e guardati: il distintivo; il
segno nel solo giallo (di giorno si perde); il segno nel solo inchiostro (regge, ma è bruno e non
dice «giallo»); **il segno come il cartello di una strada**, il triangolo pieno del giallo del
livello con il bordo e il tratto nel suo inchiostro. È entrato l'ultimo (`LevelSign` in
`AwarenessBanner.kt`), a 32 dp: il pieno porta il colore, il bordo porta la forma (7,7:1 sul
fondo, 5,7:1 sul suo pieno). Di notte la coppia si rovescia, bordo giallo acceso e pieno scuro, ed
è il segno che il committente chiedeva. La riga «non leggibili» porta lo stesso segno in
`unknown`. Arancione e rosso non cambiano: lì è la superficie a portare il colore, con il segno a
24 dp come il banner dell'allerta. Il disegno `ic_warning` non è toccato: il pieno è il suo
triangolo, disegnato sotto.

Verificato sul disegno della riga vera, di giorno e di notte, con i cinque stati; non ancora sul
telefono. DESIGN §8.13b riscritto.

## Fase 21 — «La giornata»: la panoramica del giorno su Oggi (committente, 4 dic 2026)

**Pianificata, non iniziata.** Il committente, a brainstorming chiuso: «mettiamo in planning "La
giornata", con i singoli punti ben dettagliati in modo che possano essere implementati in nuove
sessioni separate. Così chiudiamo il brainstorming e proseguiamo con la Fase 20». E, mentre si
scriveva: «Pianifica implementazioni di livello premium per UI/UX. L'app deve restare a livello
premium». Parte con il suo via, dopo 20.2 e 20.3.

### Da dove nasce

La richiesta (4 dic 2026): la frase dell'hero piace e resta com'è, ma dice un paio di cose fra
quelle disponibili; al mattino serve da qualche parte la panoramica della giornata, e «tutte le
info, non solo un paio», in una card sotto l'hero, magari a pagine come il meteo di Samsung, con
grafica o icone. Guardati: Google (Pixel, «Weather Brief»: una card, una descrizione breve e
alcuni punti, testo generato), Apple (iOS 27, «Highlights»: un riassunto scritto, solo in inglese
americano), Samsung (un carosello, una pagina di tre righe con il titolo, le allerte fra le
pagine; descritto dal committente, non trovato documentato).

**Il parere dato, e accolto** («mi piace molto»; sulla forma, «valuta tu»):

- **Vale**: la panoramica dentro l'app, e in alto il secondo e il terzo fatto del giorno.
- **È rumore**: le pagine a tema fisso (l'aria, la settimana: nella maggior parte dei giorni
  direbbero «aria buona», «settimana stabile», e una sezione senza niente da dire non si disegna);
  «tutte le info», che è la griglia dei Dettagli; le emoji, che il progetto vieta; il testo
  generato, che non si misura.
- **Una card, non un carosello.** Lo scorrimento orizzontale su Oggi cambia già il luogo e scorre
  già le ore: un terzo gesto orizzontale è un conflitto, e quel che sta nella seconda pagina chi
  non scorre non lo legge. Da Samsung si prende l'idea delle segnalazioni dentro il riepilogo.

### Quel che Oggi dice già (letto nel codice il 4 dic 2026)

| Dove | Cosa dice | Da dove |
|---|---|---|
| La frase dell'hero | **un** fatto: una scala di 13 gradini, vince il primo che scatta | `HeadlineEngine.headline` |
| La frase del giorno quieto | due metà: l'asciutto, e il caldo che cambia con l'ora | `HeadlineEngine.calm` |
| La pioggia nelle prossime due ore | i quarti d'ora, dove un modello li calcola | il nowcast |
| Prossime ore | la striscia delle ore | `NextHours` |
| Il resto della giornata | l'alba, l'ora d'oro, il tramonto, l'ora blu, il buio, **l'inizio e la fine della pioggia**, l'arcobaleno, le regole del lettore, con il verdetto del cielo | `TodayStateBuilder.timeline`, `TimelineKind` |
| La settimana, riga di oggi | il resto della giornata in numeri, **senza frase** (`sentence = !isToday`) | `RestOfDay`, `TodayWeek` |
| Dettagli | la griglia, con **una** tessera in evidenza | `notableDetail` |
| La sintesi del mattino | la panoramica: adesso, la finestra della pioggia, il temporale possibile, il caldo, l'UV, il vento, il tramonto con la luce rispetto a ieri, l'aria | `AlertNotifier.dayDetails` |
| La sintesi della sera | la notte e quel che di domani chiede qualcosa stasera | `AlertNotifier.eveningDetails`, `EveningDetails` |

**Quel che manca**, quindi: (1) la forma di oggi a parole (`OpenDaySentence` c'è per i giorni
aperti della settimana, mai per oggi); (2) il secondo e il terzo fatto che la scala scarta, con la
loro ora, in vista senza scendere alla griglia: con l'ombrello alle 17, il vento forte e l'aria
scadente, oggi esce solo l'ombrello; (3) la panoramica esiste, ma solo in una notifica, per chi
l'ha accesa e finché non la scarta.

**Due correzioni alla proposta della chat, dopo la rilettura del codice.** Il disegno mostrato al
committente aveva una riga per il tramonto e una per l'ora d'oro: **escono**, perché «Il resto
della giornata» le dice già, con il verdetto del cielo, e dirle due volte è il rumore che la card
vuole togliere. E il nome «Il resto di oggi» per il pomeriggio non si può usare: «Il resto della
giornata» è già il titolo di una sezione. Il nome della card si decide alle tavole (21.3).

### La decisione che cambia

**Cambia** la regola 4 di «La frase del giorno aperto» (archivio 10, `docs/planning/10-verso-2.0.0.md`,
31 ott 2026): «Non sulla riga di oggi: la frase di oggi è già in cima alla pagina, e "Il resto
della giornata" elenca i cambi del tempo». Resta vera per la **riga** di oggi nella settimana, che
non prende la frase; cambia perché oggi ha una frase sulla sua forma, nella card. La ragione di
allora diventa una regola di adesso: la card non ripete quel che l'hero e «Il resto della
giornata» dicono già.

### La misura che c'è già, e quella che manca

Dalla stessa sezione dell'archivio 10 (26 aeroporti, inverno 2025-26 e ottobre 2026): **al giorno
0 «nel pomeriggio» è vero l'82% delle volte, il 90% con la soglia del 20%** (1 192 e 980 corse);
in ore, 70% e 81%. Le cadute per parti del giorno, oggi, passano i due terzi con margine.

Non è misurato: il **cielo** per parti al giorno 0 («Nuvoloso al mattino, schiarite nel
pomeriggio»; il pareggio delle parti è misurato al giorno 1, archivio 17, «Le tre cose del 23 nov
2026»), la frase letta **sulle sole ore che restano**, e **quante righe** la card avrebbe in un
giorno qualunque. È lo step 21.1, e viene prima di ogni disegno.

### Le regole comuni

1. **La frase dell'hero non si tocca.** Né le parole né la scala.
2. **Niente detto due volte.** La card non dice quel che l'hero ha detto (oggi il notificatore lo
   sa con `saysRain`, `saysHeat`, `saysStorm`: diventa una tabella sola, dal gradino ai fatti
   detti), né quel che «Il resto della giornata» elenca (il sole, il cielo, l'inizio e la fine
   della pioggia), né i quarti d'ora del nowcast.
3. **Una riga solo sopra la sua soglia**, e le soglie sono quelle che l'app ha già: il vento forte
   da 39 km/h e la burrasca da 62, l'UV da 6, l'aria da «scadente per i sensibili», il polline da
   «alto» (`notableDetail`), il caldo dalla soglia della frase (`EveningDetails.heatPeak`), la
   pioggia dalla soglia dell'ombrello e dal pavimento del «possibile», il temporale possibile
   (`PossibleStorm`), la brina (`MorningFrost`). Una soglia nuova entra con la sua misura e con la
   sua riga in `docs/STATES.md`, o non entra.
4. **Al più quattro righe sotto la frase**, nell'ordine di `notableDetail`: prima quel che cambia
   la giornata a tutti, poi quel che un corpo deve badare, poi il comfort. La quinta non si
   disegna: sta nei Dettagli, dove c'è già.
5. **Niente di vero, niente a schermo.** Senza righe resta la frase; senza frase e senza righe la
   card non c'è. Mai una riga con un trattino, mai «aria buona» per riempire.
6. **Ogni riga dice che farne**, come ogni tessera: il numero, la sua ora e la conseguenza
   (`WeatherText.*Meaning`). Una riga senza una seconda metà onesta non è una riga della card.
7. **Un motore solo**, in `:core:domain`, Kotlin puro: la card e le due sintesi leggono gli stessi
   fatti, e non possono dirsi cose diverse. Le parole stanno in `:app`.
8. **I numeri sono del modello**, dal report che la pagina ha in mano: nessuna richiesta in più,
   niente di nuovo sul disco, nessun lavoro in più nel job. La card si ricalcola dove si ricalcola
   la pagina (`push()`, il tick del minuto).
9. **Tutto in italiano e in inglese, senza gergo**, e nessuna emoji: i disegni sono della famiglia
   (`tools/shipped_icons.py` per quelli che una schermata nuova nomina).
10. **Si misura il nord Italia per primo**, poi l'Europa e il mondo; un caso che resta e si dice
    «raro» si conta, su un mese e su un anno.
11. **Un passo per chat**, sul suo ramo, con la sua PR; ogni passo scrive qui la sua sezione, con
    quel che è verificato e quel che è solo implementato, e aggiorna la sua casella.

### Il livello: premium (committente, 4 dic 2026)

Vale per ogni passo che tocca lo schermo (21.3–21.6), ed è il criterio con cui una tavola si
approva e un passo si chiude. Non è un elenco di effetti: è quel che distingue una card disegnata
da una lista di righe.

- **Una gerarchia sola, letta in un colpo d'occhio.** La frase è la voce della card
  (`titleMedium`, `onSurface`); le righe stanno sotto, più quiete (`bodyMedium`), con il numero e
  l'ora in evidenza e la conseguenza in `onSurfaceVariant`. Niente grassetti sparsi, niente
  maiuscole, nessun colore che non sia un ruolo (`NoRawColorTest`).
- **Disegni della famiglia, non glifi.** Ogni riga porta il suo disegno Meteocons alla misura
  delle righe di Avvisi (`WeatherIconSize.Timeline`), fermo o con la sua animazione dove la pagina
  già le usa, e ferma con «riduci animazioni». Un livello o un verdetto è un segno e una parola
  prima di essere un colore (DESIGN §2.3).
- **Il ritmo della pagina.** Il raggio, il margine e l'aria delle card di Oggi (`GroupCorner`,
  `PagePadding`, la spaziatura delle righe del «Resto della giornata»), così la card nuova non si
  riconosce come nuova. Le colonne allineate: i disegni su una, il testo sull'altra, a ogni
  larghezza.
- **Una riga sta in una riga.** A 360 dp e con il carattere al 130% ogni riga ha una forma più
  corta pronta (come le righe delle notifiche, `NotificationFit`): mai i puntini, mai un numero
  che va a capo da solo. Al 200% la riga va a capo intera e la card cresce, senza tagli.
- **Il movimento dice cosa è cambiato.** La card entra con il movimento della pagina
  (`ChiaroMotion`), una riga che compare o va via si apre e si chiude senza far saltare «Prossime
  ore» sotto il dito, e il passaggio dal giorno alla sera è una dissolvenza, non uno scatto. Con
  «riduci animazioni» tutto arriva fermo.
- **Si tocca come si legge.** Una riga che porta altrove (la tessera nei Dettagli, il giorno
  nella settimana, il foglio) ha un bersaglio di almeno 48 dp, la pressione ritagliata sul raggio,
  e dice dove porta; una riga che non porta da nessuna parte non finge.
- **TalkBack la legge come una frase**: la frase, poi le righe, ciascuna un elemento con la sua
  conseguenza, e la card annunciata una volta sola. Il contrasto misurato, di giorno e di notte,
  con la tavolozza dell'app e con i colori dinamici.
- **Mai uno scheletro che sembra un dato, mai uno spinner.** La card arriva con il report che la
  pagina ha già; se il dato è vecchio, vale la riga di freschezza della pagina, e la card non
  aggiunge la sua.
- **Il pieghevole e il tablet.** Con due colonne la card ha il suo posto nella colonna di
  sinistra, deciso alle tavole, e non si allarga a tutta la larghezza.
- **Provata come le altre**: ogni stato disegnato da un test (di giorno, di notte, 360 e 384 dp,
  due scale del carattere) e guardato, prima del telefono; poi sul telefono, anche su One UI.

### Gli step

Uno per chat, in quest'ordine. Ogni step dice cosa fa, dove, come si verifica e cosa lascia fuori.

#### 21.1 — Il conto e la misura

*Scopo*: sapere, prima di disegnare, se la card ha qualcosa da dire e se la frase di oggi regge.
Nessuna riga di codice dell'app entra.

- **Il conto.** Con il motore com'è, rigirato sugli archivi della misura contro i METAR (il
  metodo di 14.2: il motore Kotlin sui report registrati), per ogni luogo e giorno alle 7, alle 13
  e alle 19: quale gradino prende l'hero, quali fatti restano sopra soglia tolto quel che l'hero e
  «Il resto della giornata» dicono, e quante righe fanno (0, 1, 2, 3, 4 e più). Il nord Italia
  per primo, poi l'Europa e il mondo; l'inverno e l'estate.
- **Il criterio, scritto prima dei numeri.** La card entra se in almeno un giorno su tre ha una
  riga oltre la frase, **oppure** se la frase dice più dell'icona del giorno (due tratti di cielo,
  o una caduta con la sua parte) in almeno un giorno su due. Se in più di due giorni su tre è una
  parola sola («Sereno»), la card è rumore: la frase va sulla riga di oggi della settimana, la
  fase si chiude lì, e lo si scrive.
- **La frase di oggi.** Le cadute per parti sono misurate (82%, 90%). Da misurare, con
  `tools/analyze_against_metar.py`: il cielo per parti al giorno 0 contro il satellite (lo
  strumento di `--sky-ties`, a giorno 0), e la frase letta sulle ore che restano (alle 13 non dice
  il mattino). Stessa soglia di allora: due volte su tre, in ciascun periodo.
- **Ore o parti.** Al giorno 0 con il 20% le ore sono vere l'81% delle volte: potrebbero dirsi.
  La proposta è restare alle parti, come la settimana, perché le ore le dicono già l'hero e «Il
  resto della giornata»; la tabella lo conferma o lo cambia.
- *Esce con*: la tabella qui in PLANNING, un sì o un no per ogni tipo di riga, i numeri in
  `tools/measurements/`.

#### 21.2 — Il motore: `DayBrief`

*Scopo*: una funzione pura in `:core:domain` che dal report (letto come lo legge la pagina:
`CurrentEstimate`, `WeatherRecency.trim`), dall'ora e dal gradino dell'hero dà la forma del giorno
e i fatti in ordine. Nessuno schermo cambia.

- `DayBrief(shape, facts)`; `DayFact` sigillato: la finestra della pioggia, la pioggia possibile,
  il temporale possibile, il caldo, l'UV, il vento, l'aria, il polline, la brina. Ogni fatto porta
  il numero, l'ora e se è **notevole** (sopra la soglia della regola 3).
- **Si spostano in `:core:domain`**, perché sono già puri o lo diventano: `EveningDetails` (oggi
  in `:app`, `notifications`, senza Android), le soglie di `notableDetail`
  (`ui/today/DetailsNotable.kt`) in una tabella sola che leggono la tessera in evidenza e il
  motore, e `OpenDaySentence` se regge senza i tipi dello schermo (`StripHour`: da verificare
  aprendo il file; se no, il motore prende le ore e la frase resta dov'è).
- **Chi ha detto cosa**: una funzione dal gradino (`Headline`) ai fatti che la frase ha già
  detto, al posto dei tre booleani del notificatore.
- **La sintesi del mattino diventa una lettrice del motore** (`AlertNotifier.dayDetails`): prende
  tutti i fatti, la card (in 21.4) solo i notevoli. **I suoi testi non cambiano di un carattere**:
  i test del notificatore passano senza essere toccati, e `notification-summary.png` rigenerata è
  uguale a quella di prima.
- *Si verifica con*: test a tabella per ogni fatto; un test che i fatti della card sono un
  sottoinsieme di quelli della sintesi; la suite intera.
- *Fuori*: la sera (21.5), il giallo dell'Aeronautica (21.6).

#### 21.3 — Le tavole

*Scopo*: la card disegnata sulla pagina vera, approvata dal committente prima che una riga entri
nell'app. È il passo in cui si decide il livello.

- **Gli stati**, dalla registrazione di Milano del README e da report costruiti: il giorno quieto
  (la sola frase); il giorno pieno (la frase e quattro righe); l'hero che ha preso la pioggia e le
  righe che dicono il vento e l'UV; la sera; con il giallo dell'Aeronautica; niente da dire
  (nessuna card). Di giorno e di notte, a 360 e 384 dp, con il carattere al 100% e al 130%; la
  pagina intera in un'immagine (il metodo della review a pagina intera, un test usa e getta).
- **Due impaginazioni a confronto.** (A) Una card sua, fra le segnalazioni e «Prossime ore»: è
  quel che il committente ha chiesto, in vista senza scorrere. (B) La testa di «Il resto della
  giornata»: la frase e i fatti sopra i momenti, una sezione invece di due, ma sotto le ore. La
  proposta è la A; la B si disegna lo stesso, perché è il modo più pulito di non avere due
  sezioni sul giorno, e si sceglie guardando.
- **Da decidere sulle tavole**: A o B; il nome della card, se ne ha uno, e le sue parole per
  l'ora (non «Il resto di oggi»); il disegno di ogni riga (i nomi Meteocons da aggiungere a
  `shipped_icons.py`); dove porta ogni riga; il posto sul pieghevole; da che ora comincia la sera
  (la proposta: dal tramonto).
- *Si verifica con*: il criterio «Il livello: premium», voce per voce, su ogni tavola.
- *Esce con*: le tavole approvate e le decisioni, scritte qui. Niente entra nell'app.

#### 21.4 — La card a schermo, di giorno

*Scopo*: la card sulla pagina, dal mattino al tramonto, come nelle tavole approvate.

- `DayBriefCard` e `DayBriefText` in `ui/today`; `TodayUiState.Content.brief`, costruito da
  `TodayStateBuilder` con il resto della pagina; l'elemento nella lista di `TodayScreen` al posto
  deciso, anche nel ramo a due colonne; `opensThePaper` aggiornato.
- Le parole in italiano e in inglese, con la forma corta di ogni riga; i disegni in
  `shipped_icons.py` e l'importatore rilanciato (mai a mano).
- Il movimento, i bersagli, TalkBack e il carattere grande come in «Il livello: premium».
- I documenti: DESIGN (una sezione nuova fra i componenti, con ogni valore misurato), VISION
  §5.2, la guida, il CHANGELOG; la regola 4 dell'archivio 10 che cambia è già scritta qui sopra.
- **Le immagini del README**: quelle di Oggi cambiano, si rigenerano nello stesso passo e si
  guardano una per una.
- *Si verifica con*: `TodayStateBuilderTest`, i test delle parole, `NoRawColorTest`,
  `MeteoconsSetsTest`; i disegni degli stati; poi il telefono, con la sua casella.
- *Fuori*: la sera (dopo il tramonto la card, in questo passo, non si disegna), il giallo
  dell'Aeronautica.

#### 21.5 — La sera: «stanotte e domani»

*Scopo*: dal tramonto la card parla della notte e di domani, come la sintesi della sera.

- Il motore prende i fatti di `eveningDetails`: la minima della notte e la sua ora, la pioggia
  della notte, la brina, la finestra della pioggia di domani, il caldo di domani, la quota neve,
  l'alba. La frase è quella di domani (`OpenDaySentence` a un giorno, già misurata).
- Non ripete la seconda metà della frase quieta dell'hero, che la sera è già «Domani tra X e Y» o
  «brina stanotte».
- **La sintesi della sera diventa una lettrice del motore**, con i testi che non cambiano di un
  carattere, come il mattino in 21.2.
- Il passaggio dal giorno alla sera a schermo: la dissolvenza, e l'ora decisa in 21.3.
- *Si verifica con*: i test del motore e del notificatore, i disegni della sera, il telefono una
  sera.

#### 21.6 — Il giallo dell'Aeronautica entra nella card

*Scopo*: nei giorni di giallo, una card invece di due sotto l'hero. Dipende dalla 20.1 fusa;
meglio dopo la 20.3, che decide arancione e rosso.

- La riga gialla (`AwarenessBanner`, DESIGN §8.13b) diventa l'ultima riga della card, separata da
  un filo, con il suo segno (`LevelSign`), la regione e «Aeronautica Militare»: resta la voce di
  un altro, e toccarla apre lo stesso foglio.
- **Non conta nelle quattro righe e non si taglia mai**: una segnalazione non cade perché la
  giornata ha altro da dire. Lo stesso per «non leggibili».
- Se la card non ha altro da dire, la riga resta com'è oggi, da sola: non nasce una card per
  una riga.
- **Arancione e rosso restano fuori**, sulla loro superficie colorata sopra la card, come
  l'allerta della Protezione Civile.
- *Si verifica con*: i test delle due forme, i disegni con e senza la card, il telefono in un
  giorno di giallo.

#### 21.7 — La settimana che svolta (solo se la misura regge)

*Scopo*: una riga quando la settimana cambia («da giovedì pioggia e 6° in meno»). È una regola
nuova, e «Cosa è cambiato» è stata tolta il 23 nov 2026 proprio perché riportava il rumore dei
modelli (archivio 17).

- **Prima la misura**: con le corse precedenti (`previous_dayN`), quante volte una svolta
  annunciata a tre, quattro e cinque giorni arriva davvero. Il criterio prima dei numeri: due
  volte su tre, in ciascun periodo, il nord Italia per primo.
- Se non regge non si fa, e lo si scrive. Non blocca nessun altro passo: si può saltare o
  rimandare.

#### 21.8 — La chiusura

- La rilettura dei passi, come ogni fase.
- **Una settimana dal vivo**: la card guardata al mattino, al pomeriggio e alla sera, in due o
  tre luoghi, il nord Italia per primo; i giorni contati contro il conto di 21.1.
- Da decidere, non da fare: se il widget «In parole» prende la frase della forma del giorno, e se
  la sintesi del mattino, toccata, apre Oggi sulla card.
- La guida, il README, il CHANGELOG; l'archivio se il registro ha passato le 1 000 righe.

### L'ordine con la Fase 20, e quel che non entra

Detto dal committente il 4 dic 2026: prima 20.2 e 20.3, poi questa. I passi 21.1–21.5 non
dipendono dalla Fase 20 e, se cambiasse idea, possono partire prima; il 21.6 no.

**Non entra**, per quel che si è detto in chat: il carosello; le pagine a tema fisso; una seconda
lista di tutto (è la griglia dei Dettagli); le emoji; il testo generato; il tramonto e l'ora d'oro
nella card (sono in «Il resto della giornata»).

## 20.2 — Avvisi dice anche i livelli dell'Aeronautica, e la loro assenza (committente, 4 dic 2026)

Chiesto dal committente il 4 dic 2026 («Parti con 20.2»), sul ramo `claude/aeronautica-avvisi-4dic`
(PR #197). È il passo che la sezione «Fase 20», «I passi», aveva lasciato aperto: su Oggi una
regione senza segnalazioni è silenzio, come per l'allerta; Avvisi è la pagina dove l'assenza è la
risposta, e fino a oggi dell'Aeronautica non diceva niente.

### Cosa si vede

La card in testa ad Avvisi ha una **seconda risposta sotto quella della Protezione Civile**,
con lo stesso scheletro (`AnswerBlock`: il segno, l'etichetta, la risposta, quel che la regge) e
un gradino sotto nel peso: la risposta è `titleMedium`, dove «Nessuna allerta» è `headlineSmall`.
Due voci, mai fuse: l'allerta resta la prima e la più grande, e la parola «allerta» nella seconda
non c'è (`AwarenessTextTest` lo tiene, anche per le parole nuove). L'etichetta è sempre
«Lombardia · Aeronautica Militare»: la regione e chi lo dice. Gli stati, uno per volta:

- **Un livello**: «Livello giallo per nebbia» e sotto le sue ore («Dalle 18:00», «Fino a domani
  alle 08:00»). Il giallo sta sul fondo della card con il segno a 24 dp (lo stesso di Oggi, più
  piccolo perché qui sta accanto alle icone della card); l'arancione e il rosso dipingono il
  blocco nel colore del livello, come fa l'allerta in vigore.
- **Niente**: «Nessun fenomeno intenso segnalato», con la spunta nel colore dell'app e «Letto alle
  09:20». L'ora è parte della risposta: «nessuno» vale per quando si è guardato.
- **Lettura vecchia**: «Livelli non aggiornati» e «Ultima lettura ieri alle 13:40», al posto di
  «Nessun fenomeno…»: un'assenza vecchia non è un'assenza. Un livello letto e non ancora scaduto
  resta (le sue ore sono dell'emittente e valgono finché finiscono), con «Ultima lettura…» in
  più, perché nel frattempo può esserne arrivato uno più alto.
- **Non leggibile**: «Segnalazioni non leggibili», con il segno senza colore. La fonte chiude in
  errore anche qui.
- **Mai letto** (un luogo in Italia appena aggiunto): «Ancora nessuna lettura» / «Arriva con il
  prossimo aggiornamento.», senza tocco. Non «nessun fenomeno»: non lo si sa.
- **Fuori dall'Italia**: niente. I livelli lì non esistono, e la risposta sopra ha già detto che
  le allerte ufficiali sono per i luoghi in Italia.

Un filo fra le due risposte quando sono tutte e due sul fondo della card; un blocco colorato è
già il suo bordo. Il tocco apre lo stesso foglio di Oggi, che per una regione senza segnalazioni
dice «Nessun fenomeno intenso segnalato per la regione.» sopra «Cosa vuol dire» e la fonte.

### Le decisioni

- **La seconda risposta, non una riga nella prima.** Il testo della casella diceva «la card della
  Protezione Civile dice anche…»: letto alla lettera sarebbe una riga dentro la risposta
  dell'allerta, cioè le due voci in una frase. Sono due blocchi con due etichette.
- **«per la Lombardia» non è nella frase.** La casella proponeva «Nessun fenomeno intenso
  segnalato per la Lombardia»: la regione è già nell'etichetta sopra, e a 360 dp la frase con la
  regione va su tre righe per «Friuli Venezia Giulia» e «Trentino-Alto Adige».
- **L'età è dell'ultimo sguardo arrivato al feed, non dell'ultima lettura cambiata.** Il job
  guarda una volta l'ora e, se il timbro del feed è lo stesso, non riscrive niente: con la sola
  ora della lettura, una regione tranquilla da ieri direbbe «Letto ieri alle 13:40» con il feed
  guardato dieci minuti fa. Un segno nuovo in `OfficialWarningStore`
  (`awareness_it_last_checked`), scritto a ogni sguardo riuscito, tolto con la lettura quando
  l'ultimo luogo in Italia va via: un numero, del proprietario della lettura. Uno sguardo
  fallito non lo muove (`AwarenessStepTest`).
- **Vecchia dopo sei ore** (`AwarenessEngine.StaleAfter`). È un giudizio, non una misura: il job
  guarda ogni ora quando gira, e sei ore sono il telefono rimasto fermo una notte corta o senza
  rete un pomeriggio. Si rilegge a 20.5, con le settimane registrate che dicono ogni quanto il
  feed cambia davvero.
- **La risposta è del dominio** (`AwarenessAnswer`: `NotCovered`, `Waiting`, `Read`), come
  `PlaceWarningState` per l'allerta: la schermata non decide cosa è vecchio né cosa è assente.
  `forPlace`, quello di Oggi, è la stessa lettura senza il caso tranquillo, e un test tiene che
  le due pagine non possano dire due cose.
- **Nessuna richiesta in più**, quindi nessun peso nuovo: Avvisi legge quel che il job ha già
  scritto. Nessuna immagine del README cambia: la registrazione di Milano è di un giorno senza
  lettura dell'Aeronautica e `ReadmeScreenshots` non dà un lettore alla pagina, quindi
  `alerts.png` resta com'è; se ne riparla a 20.6.

### Come è stato verificato, e cosa no

- **Verificato**: i test del passo, verdi in locale (`AwarenessEngineTest` 21, `AwarenessStepTest`
  7, `AwarenessTextTest` 10, `AlertsViewModelTest` con il caso nuovo: in attesa, letto, tranquillo
  in un'altra regione della stessa lettura, niente all'estero; `NoRawColorTest`, i test della
  guida). La card disegnata fuori dal telefono in otto stati (tranquillo, giallo, arancione,
  lettura vecchia, non leggibile, mai letto; giallo e arancione di notte) e guardata uno per uno.
- **Un rosso non del passo**: `OfficialWarningStoreTest`, due volte di fila
  `AccessDeniedException` di DataStore su Windows in un test che il passo non tocca (l'anello
  delle impronte notificate), poi tre giri verdi. È il falso rosso noto di questa macchina.
- **Non verificato**: la suite intera in locale (la fa la CI); la card su un telefono; uno
  sguardo vero dopo sei ore di fermo; TalkBack sulle due risposte di fila.

## 20.3 — La notifica dei livelli e il gradino nella frase (committente, 4 dic 2026)

Chiesto dal committente il 4 dic 2026, dopo aver provato il 20.2 sul telefono («Fatto tutti i
test e guardato tutti i punti sul telefono che mi hai indicato ed è tutto ok»): «Implementa il
punto 20.3. L'interruttore direi di farlo nascere acceso e dal livello giallo, come dovrebbe
essere l'allerta della protezione civile (dimmi se condividi, altrimenti dimmi la tua con
motivazione)». Sul ramo `claude/aeronautica-avvisi-4dic` (PR #197).

### La decisione, e dove chi ha scritto il codice si scosta

**Acceso e dal giallo**: è la decisione del committente ed è nel codice
(`NotificationSettings.awarenessNotices`, `awarenessFrom`). È davvero come nasce l'interruttore
della Protezione Civile (`officialWarnings = true`, `officialWarningsFrom = YELLOW`: letto nel
codice, non ricordato). **Cambia** la riga di «Fase 20», «I passi», e la casella 20.3, che
dicevano «il giallo non suona mai» nel senso di «non si notifica»: si notifica.

**Il giallo arriva senza suono**, e questa è la parte da confermare: il committente ha detto
«dal giallo, come la Protezione Civile» e non ha detto del suono. Le ragioni:

- Il 4 dic 2026 il feed aveva **quattro regioni** con il giallo per nebbia (Lombardia,
  Piemonte, Veneto, Emilia-Romagna), ognuna con la notte in corso e, tranne il Veneto, la
  successiva. Con la regola del «già detto» è **una notifica al giorno** per tutta una serie di
  nebbie. Un giorno solo di dati: quanti giorni l'anno lo dice il 20.5.
- L'allerta gialla della Protezione Civile è della zona del luogo (la Lombardia ne ha
  quattordici) e valuta gli effetti; il livello dell'Aeronautica è dell'intera regione. La
  seconda voce sta un gradino sotto a ogni livello: giallo `IMPORTANCE_LOW` (nessun suono),
  arancione e rosso `IMPORTANCE_DEFAULT` (suono, senza prendere lo schermo), dove i canali
  dell'allerta sono `DEFAULT` e `HIGH`.
- Un telefono che suona ogni mattina di dicembre è un canale che viene spento, e con lui
  l'arancione. Senza suono arriva lo stesso, nella tendina, per chi si mette in viaggio.

Se il committente lo vuole sonoro è una costante in `AwarenessNotifier.ensureChannels` (e un
nome nuovo al canale, perché l'importanza di un canale già creato la cambia solo chi usa il
telefono; in beta non serve altro).

### Cosa fa

- **La notifica** (`AwarenessNotifier`). Titolo «Livello giallo · Lombardia»: il livello e la
  **regione**, non il luogo. Riga: «Nebbia, dalle 18:00 · Aeronautica Militare». Aperta: una riga
  per finestra («Nebbia, livello giallo: oggi 18:00 – domani 09:00»), «Cosa vuol dire» con il
  paragrafo del foglio, la fonte con l'ora di emissione. Mai «allerta» nel titolo e nella riga
  (`AwarenessNotifierTest`); la parola sta solo dove dice che questa **non** lo è. Il tocco apre
  Avvisi. Un id per regione (4001–4020): una nuova emissione sostituisce la notifica.
- **Cosa è una notizia** (`AwarenessEngine.notificationFor`, `toldTokens`). La regola del
  bollettino: un gettone per regione, fenomeno, giorno e livello; un giorno non ancora detto o
  un livello salito suona, lo stesso giorno ridetto dall'emissione dopo o un livello sceso no.
  **La chiave è la regione, non il luogo**: due luoghi in Lombardia sono detti una volta. I
  giorni sono quelli di Roma, da oggi in poi; una finestra chiusa a mezzanotte non tocca il
  giorno dopo.
- **Per chi** (`AwarenessStep.Speak`). Per la regione del luogo attivo, come l'allerta e gli
  avvisi pronti; le altre regioni si leggono per le pagine e non parlano. Una lettura chiesta da
  una schermata non parla e non brucia niente. Un canale silenziato tiene la sua occasione.
  **Mai da una lettura più vecchia di sei ore**: un livello detto da uno sguardo di ieri sera
  può essere stato ritirato, ed è la stessa lettura di cui Avvisi dice «non aggiornati».
- **Di notte niente**, nemmeno un rosso. Il rosso dell'allerta suona di notte perché è «agire
  ora» per la zona del luogo; quello dell'intensità sulla regione no, e la frase di Avvisi
  («tranne le allerte rosse e i promemoria del cielo») resta vera.
- **Un anello suo** di 90 gettoni in `OfficialWarningStore` (`awareness_it_notified`), non
  quello del bollettino: due o tre gettoni al giorno ne avrebbero spinto fuori le impronte che
  tengono un arancione di due giorni dal suonare due volte. Va via con l'ultimo luogo in Italia.
- **L'interruttore** in Avvisi: un gruppo suo sotto il titolo «Aeronautica Militare», subito
  dopo «Allerte ufficiali» e fatto delle stesse due righe, con «Avvisami da» Giallo /
  Arancione. Non una riga del gruppo sopra, il cui titolo dice «Allerte ufficiali». Nessuna
  ora sopra l'interruttore: tre mattine viste (10:14, 10:34, 10:36) non sono una finestra. I
  suoi due canali sono fra quelli promessi (`promisedChannels`), la riga sbiadisce quando sono
  silenziati tutti e due, e l'interruttore tiene vivo il job da solo come quello del bollettino.
- **Il gradino nella frase dell'hero** (`Headline.Awareness`). Arancione e rosso, **dopo**
  l'ora severa del luogo e prima della pioggia: l'allerta è un'autorità sulla zona del luogo e
  resta il gradino zero; il livello è su un'intera regione, e dove la previsione del luogo ha
  un'ora severa quella è più esatta (ha l'ora) e il livello resta sulla sua riga colorata.
  «Lombardia: livello arancione per vento, oggi»: la regione per prima, perché ogni altra frase
  lì è del luogo, e senza preposizione («in Lombardia» è «nel Lazio» e «nelle Marche»). Oggi
  prima di domani, solo i fenomeni al livello più alto; un livello che parte dopodomani non
  entra, la frase non ha la parola per quel giorno. La frase è **l'unica superficie dove
  l'emittente non è nelle parole**: è sulla riga subito sotto. CLAUDE.md lo dice.
- **Le due sintesi** (mattino e sera) leggono la stessa scala e hanno lo stesso gradino. **I
  widget no**: non passano il livello, ed è il 20.4. Fino ad allora un widget «In parole» può
  dire la pioggia dove Oggi dice l'arancione della regione.

**Nessuna richiesta in più**: il peso di una sincronizzazione resta 9,1 chiamate.

### La pagina e le immagini

Il gruppo nuovo disegnato fuori dal telefono in italiano, chiaro e scuro, e in inglese, e
guardato: sta nella famiglia delle righe della pagina. La descrizione era di sette righe ed è
stata accorciata. `docs/screenshots/alerts.png` **cambia** (il titolo «Aeronautica Militare»
entra dove c'era «Ready-made») ed è rigenerata.

### Come è stato verificato, e cosa no

- **Verificato**: i test nuovi e quelli toccati, verdi in locale: `AwarenessEngineTest` (cosa
  è una notizia, i giorni di Roma, il livello che sale e che scende, dall'arancione),
  `AwarenessStepTest` (detto una volta, una schermata non brucia, il canale silenziato, il
  luogo attivo soltanto, la lettura vecchia, i gettoni che vanno via), `AwarenessNotifierTest`
  (le parole, i canali e la loro importanza, un id per regione), `HeadlineEngineTest` (l'ordine
  dei tre gradini, oggi e domani), `AwarenessTextTest` (la frase, e che niente di nuovo dice
  «allerta»), `PromisedChannelsTest`, `NotificationsPromisedTest`, `SyncSchedulerTest`,
  `SettingsStoreTest`. Il testo della notifica stampato e letto, gialla e arancione.
- **Un rosso non del passo**, ancora: il falso rosso di DataStore su Windows in
  `OfficialWarningStoreTest`.
- **Non verificato**: la notifica **disegnata** (fuori dal telefono il modello di sistema non
  si è disegnato; il testo sì); su One UI se un canale `LOW` finisce fra le «silenziose» in
  fondo alla tendina; un arancione o un rosso veri, che dipendono dall'Aeronautica; quante
  notifiche fa un mese (20.5).

## 20.4 — I widget (committente, 4 dic 2026)

Chiesto dal committente il 4 dic 2026: «Confermo il giallo senza suono, procedi con 20.4». Due
domande prima di scrivere, e le sue risposte: la frase dei widget prende **lo stesso gradino di
Oggi** («Sì, come Oggi»), e i livelli **non hanno un chip** sui widget («Nessun chip»).

### Il giallo senza suono, confermato

La scelta del 20.3 («20.3 — La notifica dei livelli e il gradino nella frase», «Cosa c'è»), il
canale del giallo a `IMPORTANCE_LOW`, era scritta «da confermare dal committente»: è
confermata. Niente cambia nel codice.

### Cosa c'è

- **La frase dei widget** (`WidgetData.load`): legge il livello della regione dal deposito, come
  Oggi, e lo passa a `TodayStateBuilder`; la frase breve delle card è quindi quella di Oggi, con
  l'arancione o il rosso dopo l'ora severa del luogo e dopo l'allerta arancione o rossa, che
  resta il gradino zero. Corregge quel che la sezione del 20.3 diceva dei widget («I widget no …
  un widget "In parole" può dire la pioggia dove Oggi dice l'arancione della regione»): da oggi
  dicono la stessa cosa.
- **Nessun chip** dei livelli: `warningSlot` non cambia. Un chip su una card è l'allerta del
  luogo; un livello arancione nella frase non è l'allerta e non ne prende il posto, e il giallo,
  che non è mai nella frase, non è mai su una card.
- **Le card ridisegnate a una lettura nuova** (`AwarenessStep`): una lettura nuova del feed
  ridisegna i widget, come il bollettino. Una lettura arriva anche in una sincronizzazione il cui
  meteo viene dalla cache, senza un commit che li ridisegni; una lettura con lo stesso timbro no.

### La forma breve cambia: la regione in fondo

**Deviazione dal 20.3**, che aveva la forma breve «Lombardia: livello arancione per vento». Il
disegno delle card fuori dal telefono (le tre card del README, con un arancione per temporali e
vento in Emilia-Romagna, in inglese e in italiano) ha mostrato il problema: sul «In parole» da
quattro per uno la regione si prendeva da sola la prima riga, e la seconda si tagliava su «per
t…», cioè la card diceva di chi era il livello e non per che cosa. La forma breve ora è
«Livello arancione per temporali e vento · Emilia-Romagna», la forma dell'allerta («Allerta
arancione · temporali») con «Livello» al posto di «Allerta». Ridisegnata: nel caso più lungo (due
fenomeni, la regione dal nome più lungo fra quelle con un giallo il 4 dic) le card strette perdono
la regione e tengono il livello e il primo fenomeno, le larghe dicono tutto; con un fenomeno solo
la frase sta intera. La frase lunga dell'hero resta con la regione per prima. La forma breve la
usa anche la sintesi del mattino e della sera, quando la frase lunga non sta in una riga: anche lì
il livello viene prima.

L'emittente non è sulla card, come non è nella frase dell'hero; su Oggi è sulla riga sotto, a un
tocco dalla card.

**Nessuna richiesta in più**: il peso di una sincronizzazione resta 9,1 chiamate.

### Come è stato verificato, e cosa no

- **Verificato**: verdi in locale `AwarenessStepTest` (una lettura nuova ridisegna i widget, lo
  stesso timbro no), `TodayStateBuilderTest` (lo stato delle card porta l'arancione della regione
  nella frase, mai il giallo, e l'allerta arancione resta prima), `AwarenessTextTest` (la forma
  breve nuova, e senza «allerta»), e i test dei widget, delle notifiche e della frase.
- **Disegnato e guardato**: le card con la frase più lunga, in inglese e in italiano, con un test
  provvisorio tolto prima del commit.
- **Le immagini del README non cambiano**: la registrazione di Milano non ha livelli, e il modello
  delle card del README non passa da `WidgetData.load`.
- **Non fatto**: il telefono. Un arancione o un rosso veri si vedono il giorno che l'Aeronautica
  ne emette uno.

## 20.5 — La sonda e la registrazione dei livelli (committente, 4 dic 2026)

Chiesto dal committente il 4 dic 2026, con la CI del 20.4 ancora in corsa: «Intanto che la CI
gira, parti con il passo 20.5». Il passo («Fase 20», «I passi») ha due metà: il feed nella sonda
mensile, e la misura di tre o quattro settimane. La prima è fatta; la seconda ha i suoi strumenti e
comincia a registrare il giorno del merge.

### Nessun archivio: si registra in avanti

**MeteoAlarm non ha un archivio libero** (cercato il 4 dic 2026: il feed dice solo l'adesso, e le
API storiche trovate sono di terzi a pagamento). Le settimane della misura si registrano quindi
da adesso in poi, e non da ieri indietro.

### Cosa c'è

- **La sonda** (`tools/probe_meteoalarm.py`, nel JSON della sonda mensile sotto `awareness`, e da
  sola con `python tools/probe_meteoalarm.py`). Rifà in Python la lettura dell'app:
  - deve essere un Atom con il suo `<updated>`;
  - ogni voce viva deve stare in una delle venti regioni della tabella dell'app, con un CAP
    sullo stesso host;
  - fino a sei CAP, uno per regione, devono portare `awareness_level` e `awareness_type` con un
    numero che l'app conosce, e un'area con l'`EMMA_ID` della loro voce.

  Ogni mancanza fa scattare la sentinella, come il bollettino. **Un feed senza voci è una
  risposta**, non un guasto. **L'età di `<updated>` si scrive e non fa scattare niente**: non è
  misurato se si muove nei giorni senza segnalazioni, e la registrazione lo dirà. Provata il 4
  dic 2026 contro il feed vero: 12 KB, 8 voci vive, Lombardia, Piemonte, Veneto ed
  Emilia-Romagna, 4 CAP letti su 4. Provata anche contro il feed e il CAP registrati nei test.
- **La registrazione** (`tools/record_awareness.py`, workflow `Record awareness`, ogni tre ore
  ai minuti 41). Uno sguardo legge il feed intero e scarica il CAP solo per gli identificatori
  nuovi, di tutte le venti regioni. Per ogni segnalazione scrive area, fenomeno, livello,
  finestra, invio, prima e ultima volta che è stata vista, e l'ora in cui è sparita dal feed
  prima della scadenza (`gone_at`: sostituita o ritirata). Lo sguardo stesso entra con
  `<updated>` e il numero di voci. Il file è un JSON solo, con la fonte e i diritti che il feed
  dichiara, e **nessun testo dell'emittente**. Il costo è di una-quattro richieste a
  `feeds.meteoalarm.org` a sguardo, nessuna a Open-Meteo.
  - Il file sta **su un ramo suo, `measurements/awareness-it`**, orfano: otto commit al giorno
    non sono dell'app e non vanno su `main`. È la prima misura del repo tenuta fuori dall'albero,
    e la ragione è il ritmo: le altre sono un file per corsa, questa è una corsa ogni tre ore
    per settimane.
  - Il workflow di un cron gira solo dal ramo predefinito: **la registrazione comincia quando la
    PR della Fase 20 è su `main`**.
  - Provato in locale contro un remoto finto: la prima corsa crea il ramo con il solo file, la
    seconda aggiunge lo sguardo senza scaricare di nuovo i CAP.
- **L'analisi** (`tools/analyze_awareness.py`), da lanciare sul file quando le settimane ci sono.
  - **La nebbia di un METAR**: `FG` o `FZFG`, oppure visibilità a 1 000 m o meno senza
    precipitazione; un'ora entra solo se un aeroporto della regione ha un rapporto in
    quell'ora. I METAR vengono dall'archivio IEM, come per le misure del motore.
  - **Le tavole**, per regione, prima il nord (le otto regioni a nord dell'Appennino) e poi il
    resto: i giorni con un livello per nebbia in vigore; colpiti, falsi allarmi e mancati per ora
    e per giorno (ora di Roma), con POD, FAR e CSI. I fenomeni diversi dalla nebbia si contano e
    non si verificano.
  - **Le ore del feed**: le emissioni del giorno, i cambi di contenuto, l'intervallo fra gli
    sguardi, l'età di `<updated>` nei giorni senza voci.
  - **Gli aeroporti**: 50, scelti per regione e verificati il 4 dic 2026 sull'archivio sui tre
    giorni prima; rispondono tutti, i militari solo nelle loro ore di servizio. Molise e
    Basilicata non ne hanno e restano fuori dalla verifica.

### Due errori trovati alla prova, e corretti

- **Le ore prima del primo sguardo**. La prima stesura le contava come «nessun livello». Sulla
  registrazione di prova del 4 dic, partita alle 14:43, dava undici ore di nebbia «mancate» in
  Lombardia la mattina, quando il giallo della notte, scaduto alle 07:59, c'era ma il file non
  poteva averlo. Ora l'analisi conta solo da quando si registra.
- **Una richiesta per aeroporto**: dieci minuti per quaranta. Ora è una richiesta sola per tutti,
  in pochi secondi.

### Come è stato verificato

- **Il conteggio**, su una registrazione sintetica di cui si sa la risposta, contro i METAR veri
  del 2 e 3 dic 2026:
  - un giallo per nebbia in Lombardia: 27 ore colpite e due giorni su due, perché Linate,
    Montichiari, Ghedi e Cameri avevano la nebbia;
  - un arancione inventato in Emilia-Romagna: 48 ore di falso allarme, perché Bologna non l'aveva;
  - la nebbia di Cameri in Piemonte senza un livello: contata come mancata;
  - una segnalazione di vento sparita a metà giornata: conta un giorno solo.
- **Il dato del giorno**: l'emissione del 4 dic è uscita alle 11:18 (`sent` dei CAP), dopo le
  10:14, 10:34 e 10:36 dei giorni prima. Le ore di emissione sono la prima cosa che la
  registrazione misura.
- **Non fatto**: la misura, che chiede le settimane; e la sonda mensile intera, che vale circa 700
  chiamate a Open-Meteo e si lancia dal suo workflow. La sua parte nuova è provata da sola, e
  `probe_provider.py` la importa.

### Quel che resta

La casella «20.5, la misura»:
- tre settimane almeno di registrazione dal merge, poi l'analisi, il nord per primo;
- con i suoi numeri si rileggono la riga discreta del giallo, le sei ore di
  `AwarenessEngine.StaleAfter`, e l'età di `<updated>` come sentinella;
- poi si decide se il workflow resta.

**Nessuna richiesta in più dell'app**: il peso di una sincronizzazione resta 9,1 chiamate.
