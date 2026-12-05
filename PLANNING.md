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
- **Chiusa il 4 dic 2026**: **Fase 20**, i livelli dell'Aeronautica Militare accanto all'allerta
  della Protezione Civile (sul ramo `claude/aeronautica-avvisi-4dic`, PR #197): il feed italiano di
  MeteoAlarm, che il 9 set 2026 si era deciso di non leggere, si legge, come seconda voce e mai
  come allerta. 20.1 la fonte, il modello e la riga su Oggi; 20.2 Avvisi che dice anche
  l'assenza; 20.3 la notifica e il gradino nella frase; 20.4 i widget; 20.5 la sonda e la
  registrazione; 20.6 la chiusura, con le condizioni di MeteoAlarm. Tutto nell'archivio 19
  (`docs/planning/19-dicembre-2-4.md`), da «Fase 20 — I livelli dell'Aeronautica Militare: la
  decisione del 9 settembre cambia» a «20.6 — La chiusura della Fase 20». Resta la prova sul telefono
  del 20.6 (le altre segnate fatte dal committente il 4 dic 2026); la misura del 20.5 non si fa («I livelli dell'Aeronautica così come sono»).
- **Pianificata il 4 dic 2026, non iniziata**: **Fase 21**, «La giornata», la panoramica del
  giorno su Oggi: otto step, uno per chat, scritti perché ciascuno si possa fare in una sessione
  sua. Parte con il via del committente, ora che la Fase 20 è chiusa. Tutto in «Fase 21 — «La
  giornata»: la panoramica del giorno su Oggi», nell'archivio 19
  (`docs/planning/19-dicembre-2-4.md`).
- **Pianificata il 5 dic 2026, con il via al solo primo step**: **Fase 22**, il radar della
  Protezione Civile: quattro step, uno per chat. 22.1 la misura (nessuna riga dell'app), 22.2
  «Piove adesso» nell'hero, 22.3 l'immagine del radar intorno al luogo, 22.4 le prossime due
  ore. Il committente fa partire la 22.1; ciascuno degli altri aspetta il suo via e il suo
  cancello. Tutto in «Fase 22 — Il radar della Protezione Civile», nel registro. La 22.1 è fatta
  il 5 dic 2026 («22.1 — La misura del radar»): il cancello come scritto non passa, all'età
  dell'immagine che l'app vedrebbe sì; la soglia per la 22.3 c'è.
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
- [ ] **La brina, quel che resta da vedere dal vivo** (archivio 19, «La brina dal vivo: Busnago, Cavenago, Segrate», 3 dic 2026): una sera di sola brina con l'aria che resta sopra zero, e il mattino dopo il vetro dell'auto (le notti provate erano di gelo); la sintesi della sera con «Brina: possibile sul vetro dell'auto al mattino»; una sera con la pioggia di domani, che dice la pioggia; l'idea «Ghiaccio domattina» aggiunta di nuovo, che suona la sera prima.
- [ ] **Il cielo dei widget, sul telefono** («Il cielo dei widget più vivo, e la finitura anche lì», 5 dic 2026): «A colpo d'occhio» 4×1 e 4×2 sullo sfondo «Il cielo di adesso» all'80%, accanto ai widget della famiglia, a un mattino sereno, a mezzogiorno, all'ora d'oro, all'ora blu, di notte e con il coperto; i colori più vivi e non più cupi, la scritta che si legge; la Luce e il Vetro sul cielo, distinti dal cielo piatto; i tre riquadri nelle impostazioni, e un'Aurora scelta prima su un colore che sul cielo resta il cielo piatto. Dal pomeriggio («Un solo bianco sul cielo dei widget, e le righe della finestra», 5 dic 2026): tutta la scritta in bianco pieno, le righe tenui comprese, e la gerarchia che regge con la sola misura; l'icona del sole che si stacca dal cielo più chiaro di mezzogiorno; le righe sotto il cielo della «Finestra» alta nella tinta dell'orizzonte. E («La Finitura della finestra: il Vetro come filo», 5 dic 2026) la «Finestra» con la finitura Vetro: il filo sul bordo alto che si vede, di notte e di giorno, con gli angoli che seguono quelli del widget; i due riquadri nelle impostazioni.
- [x] **20.1** La fonte, il modello e Oggi: il feed italiano di MeteoAlarm letto per le regioni dei luoghi, i livelli dell'Aeronautica Militare come seconda voce, la riga su Oggi sotto l'allerta con il suo foglio, la guida, le fonti, la privacy (Fase 20). Fatto il 4 dic 2026 («Fase 20 — I livelli dell'Aeronautica Militare», «20.1»).
- [x] **20.1, sul telefono** (archivio 19, «Fase 20», «Come è stato verificato»): un luogo in Lombardia, Piemonte, Veneto o Emilia-Romagna in un giorno di giallo per nebbia mostra la riga sotto l'hero, «Livello giallo per nebbia», con la regione, l'ora e «Aeronautica Militare»; il foglio con le finestre e «Cosa vuol dire»; un luogo in una regione senza segnalazioni non mostra niente; un luogo fuori dall'Italia non mostra niente; la riga va via da sola all'ora della scadenza. Il distintivo giallo sul fondo della card, di giorno e di notte, e su One UI. **Visto dal committente il 4 dic 2026** con l'APK della CI (PR #197), per un luogo in Lombardia: la riga «Livello giallo per nebbia» con «Lombardia, dalle 18:00…» («La riga dell'Aeronautica vista sul telefono», 4 dic 2026). Restano il foglio, una regione senza segnalazioni e un luogo all'estero, il distintivo di giorno e di notte, la riga che va via alla scadenza. **Tutti i punti verificati dal committente lo stesso giorno**, «tutto ok» («Il segno al posto del distintivo», 4 dic 2026); resta da vedere sul telefono il segno nuovo, e stasera la riga che passa a «fino a domani alle 08:00». **Segnata fatta dal committente il 4 dic 2026** («Tutti i test vecchi di questa fase segnali come fatti»; «Le prove vecchie della Fase 20, segnate fatte»).
- [x] **20.2** Avvisi: la card della Protezione Civile dice anche i livelli dell'Aeronautica, con l'assenza detta («Nessun fenomeno intenso segnalato per la Lombardia») e l'età quando la lettura è vecchia. Su Oggi l'assenza resta silenzio, come per l'allerta: è Avvisi la pagina che risponde «e oggi?» (Fase 20, «I passi»). Fatto il 4 dic 2026 («20.2 — Avvisi dice anche i livelli dell'Aeronautica, e la loro assenza»): una seconda risposta sotto quella dell'allerta, la regione nell'etichetta e non nella frase, l'età dell'ultimo sguardo.
- [x] **20.2, sul telefono** («20.2», «Come è stato verificato»): in Avvisi, per un luogo in Lombardia in un giorno di giallo, sotto la risposta dell'allerta «Lombardia · Aeronautica Militare», «Livello giallo per nebbia» e le sue ore, con il segno giallo; per un luogo in una regione senza segnalazioni «Nessun fenomeno intenso segnalato» e «Letto alle…» con l'ora di un aggiornamento recente; per un luogo all'estero niente sotto l'allerta; il tocco che apre il foglio, e per la regione tranquilla il foglio che dice «Nessun fenomeno intenso segnalato per la regione.»; un luogo in Italia appena aggiunto, che dice «Ancora nessuna lettura» finché non si aggiorna; il filo fra le due risposte, di giorno e di notte; il telefono lasciato senza rete più di sei ore, che dice «Livelli non aggiornati». **Visto dal committente il 4 dic 2026**: «Fatto tutti i test e guardato tutti i punti sul telefono che mi hai indicato ed è tutto ok» («20.3 — La notifica dei livelli e il gradino nella frase»).
- [x] **20.3, sul telefono** (archivio 19, «20.3», «Come è stato verificato»): in Avvisi il gruppo «Aeronautica Militare» sotto «Allerte ufficiali», con l'interruttore acceso e «Avvisami da» su Giallo, di giorno e di notte; in un giorno di giallo per la regione del luogo attivo, la notifica «Livello giallo · Lombardia» che arriva **senza suono**, con «Nebbia, dalle… · Aeronautica Militare», e aperta le finestre, «Cosa vuol dire» e la fonte; che non si ripeta alla sincronizzazione dopo; il tocco che apre Avvisi; nelle impostazioni del telefono i due canali «Aeronautica Militare: giallo» e «…arancione e rosso»; con «Avvisami da» su Arancione, nessuna notifica per un giallo. Il giallo senza suono **confermato dal committente** il 4 dic 2026 («Confermo il giallo senza suono», «20.4»). Un arancione o un rosso veri (la frase dell'hero «Lombardia: livello arancione per…», il suono, la sintesi del mattino) si vedono il giorno che l'Aeronautica ne emette uno. **Segnata fatta dal committente il 4 dic 2026** («Tutti i test vecchi di questa fase segnali come fatti»; «Le prove vecchie della Fase 20, segnate fatte»).
- [x] **20.3** Arancione e rosso: un gradino nella frase dell'hero, e una notifica con il suo interruttore. Se l'interruttore nasce acceso e da quale livello lo decide il committente; il giallo non suona mai (Fase 20, «I passi»). Fatto il 4 dic 2026 («20.3 — La notifica dei livelli e il gradino nella frase»): acceso e dal giallo per decisione del committente; il giallo arriva senza suono, confermato dal committente lo stesso giorno («20.4 — I widget»).
- [x] **20.4** I widget: se e come un arancione o un rosso dell'Aeronautica sta su un widget, accanto al segno dell'allerta (Fase 20, «I passi»). Fatto il 4 dic 2026 («20.4 — I widget»): la frase dei widget prende il gradino di Oggi, nella forma breve con la regione in fondo; nessun chip; il giallo mai su un widget.
- [x] **20.4, sul telefono** (archivio 19, «20.4», «Come è stato verificato»): il giorno che l'Aeronautica emette un arancione o un rosso per la regione di un luogo con un widget «A colpo d'occhio» o «In parole», la frase della card «Livello arancione per … · Regione», la stessa di Oggi in breve, senza chip; che arrivi senza aprire l'app, alla sincronizzazione che porta la lettura nuova; con l'allerta gialla della Protezione Civile lo stesso giorno, il segno giallo dell'allerta sulla sua riga e la frase dell'Aeronautica; un giallo dell'Aeronautica che non cambia niente su nessuna card. **Segnata fatta dal committente il 4 dic 2026** («Tutti i test vecchi di questa fase segnali come fatti»; «Le prove vecchie della Fase 20, segnate fatte»).
- [x] **20.5** La sonda e la misura: il feed nella sonda mensile, accanto al bollettino (`tools/probe_dpc.py`), e tre o quattro settimane registrate per contare quanti giorni un giallo per nebbia è acceso per regione e quante volte i METAR della regione gli danno ragione, il nord Italia per primo (Fase 20, «I passi», «Quel che non è misurato»). Fatti il 4 dic 2026 la sonda e gli strumenti («20.5 — La sonda e la registrazione dei livelli»): `probe_meteoalarm.py` nella sonda mensile, `record_awareness.py` ogni tre ore su un ramo suo, `analyze_awareness.py` contro i METAR. La misura è caduta il 4 dic 2026 per decisione del committente («I livelli dell'Aeronautica così come sono»): gli strumenti della registrazione sono stati tolti, la sonda resta.
- [x] **20.5, la misura** (archivio 19, «20.5 — La sonda e la registrazione dei livelli», «Quel che resta»): dopo il merge, il primo sguardo del workflow `Record awareness` sul ramo `measurements/awareness-it`; dopo tre settimane almeno, `analyze_awareness.py` sul file, il nord per primo: quanti giorni il giallo per nebbia è acceso per regione, POD, FAR e CSI per ora e per giorno contro i METAR, e le ore del feed. Con quei numeri si rilegge la riga discreta del giallo (se acceso quasi sempre o sbagliato quasi sempre), `AwarenessEngine.StaleAfter` (sei ore, un giudizio) e se l'età di `<updated>` può fare da sentinella nella sonda; poi si decide se il workflow resta o va via. L'archivio di MeteoAlarm non serve: sta dietro un accesso («L'archivio di MeteoAlarm sta dietro un accesso», 4 dic 2026), e la registrazione in avanti resta la strada. **Non si fa** (4 dic 2026, il committente: «Non farei un check con misure per la nebbia»; «I livelli dell'Aeronautica così come sono»): i livelli si mostrano così come l'emittente li scrive, la registrazione e l'analisi sono tolte, la sonda resta.
- [x] **20.6** La chiusura: le condizioni d'uso di MeteoAlarm rilette prima della release, il testo dell'emittente per livello nel foglio (se regge), le immagini del README se c'è qualcosa da mostrare, la rilettura (Fase 20, «I passi»). Fatto il 4 dic 2026 («20.6 — La chiusura della Fase 20»): il testo dell'Aeronautica nel foglio, la frase sui ritardi, dieci minuti a schermo, «Cosa vuol dire» accorciata nel foglio e tolta dalla notifica; nessuna immagine nuova nel README.
- [ ] **20.6, sul telefono** (archivio 19, «20.6 — La chiusura della Fase 20», «Come è stato verificato, e cosa no»): il foglio di un giallo per nebbia con «Cosa vuol dire» in due frasi, sotto il divisore il testo dell'Aeronautica in italiano (e in inglese con l'app in inglese), la fonte con l'ora di emissione, la frase sui ritardi, di giorno e di notte; l'ora di emissione sotto il titolo e non più in fondo, il ripiego su due righe di una regione lunga
(«L'ora di emissione in alto, e la riga dell'Aeronautica allineata», 5 dic 2026), e su Oggi le due
card della stessa famiglia, gialla anche quella dell'Aeronautica, che vanno a capo solo fra una
frase e l'altra, e su Avvisi le due risposte gialle separate («Le due card dei pericoli, una famiglia
sola», 5 dic 2026); su Oggi l'ora di emissione anche nella card dell'Aeronautica, con l'emittente e
la sua ora su una riga, «emesso alle» su un telefono largo e «ore» su uno stretto, e lo stesso nella
card della Protezione Civile («L'ora di emissione anche sulla card dell'Aeronautica», 5 dic 2026);
la notifica espansa che arriva fino alla fonte senza tagli; Oggi o Avvisi aperti più di dieci minuti in un giorno di emissione che prendono il livello nuovo senza un tocco; e la riga dell'Aeronautica su Oggi a ogni rientro, da un'altra schermata e dopo aver chiuso l'app, senza refresh («Oggi perdeva la riga dell'Aeronautica al rientro», 4 dic 2026).
- [ ] **21.1** Il conto e la misura: quante righe avrebbe la card, giorno per giorno, e se la frase di oggi regge. Nessuna riga di codice dell'app (archivio 19, Fase 21, «21.1»).
- [ ] **21.2** Il motore: `DayBrief` in `:core:domain`, uno per la card e per le due sintesi; i testi delle notifiche non cambiano di un carattere (archivio 19, Fase 21, «21.2»).
- [ ] **21.3** Le tavole: la card disegnata sulla pagina vera nei suoi stati, due impaginazioni a confronto, approvate dal committente prima che entri una riga (archivio 19, Fase 21, «21.3»).
- [ ] **21.4** La card a schermo, di giorno: il composable, le parole, il movimento, l'accessibilità, i documenti, le immagini del README (archivio 19, Fase 21, «21.4»).
- [ ] **21.5** La sera: «stanotte e domani», dallo stesso motore della sintesi della sera (archivio 19, Fase 21, «21.5»).
- [ ] **21.6** Il giallo dell'Aeronautica entra nella card; arancione e rosso restano fuori (archivio 19, Fase 21, «21.6»). Dopo la 20.1 fusa, meglio dopo la 20.3.
- [ ] **21.7** La settimana che svolta: una riga solo se la misura regge (archivio 19, Fase 21, «21.7»). Si può saltare.
- [ ] **21.8** La chiusura: la rilettura, una settimana dal vivo, i documenti (archivio 19, Fase 21, «21.8»).
- [x] **22.1** La misura: «piove adesso» del radar contro l'ora del modello, sui METAR dei 13 aeroporti italiani e sui 207 giorni dell'archivio (dal 12 maggio; il piano diceva 30); la soglia e l'intorno. Nessuna riga dell'app («Fase 22», «22.1»). Fatta il 5 dic 2026 («22.1 — La misura del radar»): soglia 0,5 mm/h su 5 km per «piove adesso», 0,1 mm/h per disegnare; il cancello come scritto non passa (il nord pareggia allo stesso minuto), all'età dell'immagine che l'app vedrebbe passa: la 22.2 aspetta la decisione del committente.
- [ ] **22.2** «Piove adesso» nell'hero, solo se la 22.1 lo dice; prima, la lettera alla Protezione Civile («Fase 22», «22.2»).
- [ ] **22.3** L'immagine del radar intorno al luogo, nell'ultima ora: le serve la soglia della 22.1, non il suo cancello; le tavole approvate prima che entri una riga («Fase 22», «22.3»).
- [ ] **22.4** Le prossime due ore per estrapolazione, solo dopo la 22.2 e con una misura sua. Si può saltare («Fase 22», «22.4»).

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

Uscito da questa lista il 5 dic 2026, perché pianificato: **il radar della Protezione Civile**
(VISION §12.5, aperta dal 9 set 2026; valutato il 22 nov 2026 nell'archivio 17, «Il radar:
valutato, da decidere»), ora Fase 22 con i suoi quattro step («Fase 22 — Il radar della
Protezione Civile»). Il committente ha dato il via alla sola misura, la 22.1.

Uscita da questa lista il 4 dic 2026, lo stesso giorno in cui c'era entrata, perché pianificata:
**«La giornata»**, la card su Oggi con la panoramica del giorno, ora Fase 21 con i suoi otto step
(«Fase 21 — «La giornata»: la panoramica del giorno su Oggi»). Il via a cominciarla resta del
committente.

Uscito da questa lista il 19 nov 2026, perché fatto: **il temporale dedotto dalla CAPE** (archivio
15, «La review del motore, punto 4»), partito lo stesso giorno come step 17.4 e 17.5 della Fase
17, una possibilità del giorno e non un pericolo dell'ora (archivio 16, «17.4», «17.5» e «17.8»).

Riletto il 4 dic 2026, all'archivio 19, a Fase 20 chiusa (il registro aveva passato le 1 000 righe): le caselle nate dal 2 dic 2026 rimandano all'archivio 19 (`docs/planning/19-dicembre-2-4.md`), dove sta anche la descrizione degli step della Fase 21, pianificata e non iniziata; nessuna fase è attiva; restano aperte la prova sul telefono del 20.6, una prova sul telefono più vecchia (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), le prove dal vivo delle fasi passate (la nebbia dei due modelli, l'hero nelle ore da 0,1 mm, «Velato», la brina, e la prossima estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre modelli), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge, gli avvisi ufficiali fuori dall'Italia e il radar. Riletto il 2 dic 2026, all'archivio 18, a Fase 19 chiusa (il registro aveva passato le 1 000 righe): le caselle nate dal 23 nov 2026 rimandano all'archivio 18 (`docs/planning/18-novembre-23-dicembre-2.md`); nessuna fase è attiva; restano aperte una prova sul telefono (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), le prove dal vivo delle fasi passate (la nebbia dei due modelli dopo il 30 novembre, l'hero nelle ore da 0,1 mm, «Velato», e la prossima estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre modelli d'estate) e una della Fase 19 (la brina, dal vivo, quest'inverno), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge, gli avvisi ufficiali fuori dall'Italia e il radar. Riletto il 23 nov 2026, all'archivio 17, a Fase 18 chiusa (il registro aveva passato le 1 000 righe): le caselle nate dal 19 nov 2026 rimandano all'archivio 17 (`docs/planning/17-novembre-19-23.md`); nessuna fase è attiva; restano aperte due prove sul telefono (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), le prove dal vivo delle fasi passate (la nebbia dei due modelli dopo il 30 novembre, l'hero nelle ore da 0,1 mm, «Velato», e la prossima estate il temporale senza la soglia, il temporale possibile e i rovesci) e una della Fase 18 (il cielo dei tre modelli d'estate e nella nebbia), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge, gli avvisi ufficiali fuori dall'Italia e il radar. Riletto il 19 nov 2026, all'archivio 16, a Fase 17 chiusa (il registro aveva passato le 1 000 righe): le caselle nate dal 17 nov 2026 rimandano all'archivio 16 (`docs/planning/16-novembre-17-19.md`); nessuna fase è attiva; restano aperte due prove sul telefono (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), sei prove dal vivo (la nebbia dei due modelli dopo il 30 novembre, l'hero nelle ore da 0,1 mm, «Velato», e la prossima estate il temporale senza la soglia, il temporale possibile e i rovesci) e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia, e il temporale dedotto dalla CAPE ne è uscito, fatto. Riletto il 17 nov 2026, all'archivio 15, dopo il merge della review del motore (PR #181): le caselle nate dal 16 nov 2026 rimandano all'archivio 15 (`docs/planning/15-novembre-16-17.md`); nessuna fase è attiva; restano aperte una prova sul telefono (l'icona di «A colpo d'occhio» più dentro), tre prove dal vivo (la nebbia dei due modelli dopo il 30 novembre, l'hero nelle ore da 0,1 mm, il temporale senza la soglia la prossima estate), il cielo d'inverno contro il satellite, che aspetta febbraio 2027, e «Velato», misurato e rimandato a una sessione sua, con il passo scritto nell'archivio 15; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge, gli avvisi ufficiali fuori dall'Italia e, dal 17 nov 2026, il temporale dedotto dalla CAPE. Riletto il 16 nov 2026, all'archivio 14, a registro chiuso: le caselle nate dal 12 nov 2026 rimandano all'archivio 14 (`docs/planning/14-novembre-12-16.md`); la Fase 16 e la Fase 14 sono chiuse e nessuna fase è attiva; restano aperte una prova sul telefono (quel che cade nell'hero del Cielo) e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia, che non sono lavoro finché il committente non lo dice. Riletto il 12 nov 2026, all'archivio 13, all'inizio del 16.11: le caselle nate dal 12 nov 2026 rimandano all'archivio 13 (`docs/planning/13-novembre-12.md`), la descrizione degli step della Fase 16 resta nell'archivio 11 (16.11 aperto: «Fase 16», «Gli step»); restano aperte le prove sul telefono (la revisione di Oggi, l'hero, 16.8, 16.9, e 16.10 che decide se «Punta il telefono» si tiene), il peso della cifra da confermare, la trasmissione di Gadgetbridge decisa e da fare, 14.12 in attesa e il cielo d'inverno contro il satellite; due proposte non decise, la nebbia, il temporale e la meteora nella finestra e nell'hero del Cielo, e il fuso della macchina nelle immagini dei widget del README. Riletto il 12 nov 2026, all'archivio 12, all'inizio del 16.8: le caselle nate dal 10 nov 2026 rimandano all'archivio 12 (`docs/planning/12-novembre-10-11.md`), la descrizione degli step della Fase 16 resta nell'archivio 11 (16.8–16.11 aperti: «Fase 16», «Gli step»); restano aperte le prove sul telefono (la revisione di Oggi, l'hero, le due caselle del 16.4, 16.5, 16.6, 16.7, la notte bianca), il peso della cifra e «Costellazioni» accesa da confermare, la trasmissione di Gadgetbridge decisa e da fare, 14.12 in attesa e il cielo d'inverno contro il satellite; due proposte non decise, la nebbia, il temporale e la meteora nella finestra e nell'hero del Cielo, e il fuso della macchina nelle immagini dei widget del README. Riletto il 10 nov 2026, all'archivio 11, all'inizio del 16.3: le caselle nate dal 2 nov 2026 rimandano all'archivio 11 (`docs/planning/11-novembre-2-10.md`), dove sta anche la descrizione degli step della Fase 16 (16.3–16.11 aperti: «Fase 16», «Gli step»); restano aperte le prove sul telefono (la revisione di Oggi, l'hero, 16.1, 16.2), il peso della cifra da confermare, la trasmissione di Gadgetbridge decisa e da fare, 14.12 in attesa e il cielo d'inverno contro il satellite; una proposta non decisa, la nebbia, il temporale e la meteora nella finestra e nell'hero del Cielo. Riletto il 2 nov 2026, all'archivio 10, con la 2.0.0: le caselle chiuse dal 29 ott 2026 (15.13, 15.14) rimandano all'archivio 10 (`docs/planning/10-verso-2.0.0.md`); restano aperte 14.12, in attesa, e il cielo d'inverno contro il satellite, che aspetta dicembre; nessuna proposta non decisa. Riletto il 29 ott 2026, dopo la rilettura della Fase 15: aperte 15.13 e 15.14, la coda; e come prima 14.12, in attesa, e il cielo d'inverno contro il satellite, che aspetta dicembre; nessuna proposta non decisa. Riletto il 29 ott 2026, all'archivio 09: le caselle della Fase 15 sono tutte chiuse (in `docs/planning/09-ottobre-28-29.md`), restano aperte 14.12, in attesa, e il cielo d'inverno contro il satellite, che aspetta dicembre; nessuna proposta non decisa. Riletto il 28 ott 2026, all'archivio 08, lo stesso giorno dell'apertura della Fase 15: le caselle sopra sono della Fase 14 (14.12 in attesa) e della Fase 15 (in `docs/planning/08-ottobre-27-28.md`), nessuna proposta non decisa. Riletto il 27 ott 2026, all'archivio 07: le caselle della Fase 14, nessuna proposta non decisa. Fino al 26 ott 2026 nessuna casella aperta (riletto il 22 ott 2026, all'archivio 06):
le ultime chiuse quel giorno stanno in `docs/planning/06-ottobre-20-22.md`, «Cielo: la finestra
reale nella card Stanotte», «Il widget «Momenti del cielo» va via», «Le notifiche: ogni riga nella
forma che sta in una riga», «Il widget «Le prossime ore» va via».

---

## Registro dal 4 dic 2026, dopo l'archivio 19

## L'archivio di MeteoAlarm sta dietro un accesso (committente, 4 dic 2026)

Chiesto dal committente il 4 dic 2026, dopo il 20.6: «Guarda se archive.meteoalarm.org dà il
passato senza registrazione». Il 20.6 l'aveva lasciato in sospeso (archivio 19, «20.6», «Una
correzione al 20.5»). **No**, per quel che si vede senza credenziali. La misura del 20.5 resta
una registrazione in avanti, dal merge.

### Cosa dice il sito

Il sito è stato letto il 4 dic 2026: la pagina, la configurazione dentro la pagina e il codice
`assets/index.X7XqSlnj.js`.

- **L'archivio è un servizio a sé**:
  - `APP_ARCHIVE_API_URL` è `https://archive.meteoalarm.org/api/v1`;
  - `APP_ARCHIVE_AUTH_URL` è `https://archive.meteoalarm.org/login`.
- **Ogni chiamata è di un utente**: le quattro che il codice fa sono sotto `current-user/`:
  - `current-user/stream-buffers` (elenco e creazione);
  - `current-user/stream-buffers/<uuid>` (lettura);
  - `current-user/stream-buffers/<uuid>/archive-import` (avvio e stato dell'importazione).

  Il modello è un «flusso» personale in cui l'archivio importa tre giorni attorno a una data
  (`preset: "3days"`). Il sito poi li mostra sulla sua mappa, non li dà come file.
- **Il sito chiede l'accesso prima di mostrarlo**: senza il `token` nell'indirizzo o nella
  sessione rimanda alla pagina di login (`redirectToAuth`). La radice dell'API risponde 404.
- **Le pagine pubbliche non lo nominano**: FAQ, hub di ridistribuzione, guida del sito, «About».
  - L'hub offre solo i feed Atom delle segnalazioni **in vigore**: le cancellate sono tolte, non
    archiviate.
  - Alla domanda sul passato la FAQ risponde di chiedere al servizio nazionale.

### Cosa non è stato fatto, e perché

**Una richiesta all'API dell'archivio senza credenziali è stata fermata dai permessi di questa
sessione** (accesso non autorizzato). Il «sì serve l'accesso» viene quindi dal codice del sito e
dalle sue pagine, non da una risposta 401 vista. Non è stato chiesto un account. Chi può averne
uno, e a quali condizioni, non è scritto da nessuna parte di pubblico: dalla forma (flussi per
utente, il collegamento «trace» mostrato solo agli autenticati) sembra uno strumento per i
servizi che partecipano e per i partner.

### Quel che cambia

- La casella «20.5, la misura» non chiede più di guardare l'archivio: resta la registrazione in
  avanti, tre settimane almeno dal merge.
- Se servisse il passato, la strada sarebbe una richiesta scritta a MeteoAlarm o all'Aeronautica
  Militare, che è una decisione del committente e non lavoro da fare ora.

## I livelli dell'Aeronautica così come sono: niente misura (committente, 4 dic 2026)

Il committente, il 4 dic 2026, dopo aver chiesto a cosa serve la misura del 20.5: «Onestamente mi
piacerebbe usare le informazioni delle allerte cosi come sono. Penso che le altre app meteo fanno
cosi. Non farei un check con misure per la nebbia. Voglio comunque avere e vedere le allerte
quando arrivano, nebbia o altro che siano. […] Aggiungiamo semplicemente questo provider di
allerte come aggiuntivo a quello della protezione civile ma senza misure?»

**Deciso: sì.** I livelli dell'Aeronautica Militare sono la voce di un servizio ufficiale, come il
bollettino della Protezione Civile, che non è mai stato misurato contro le osservazioni. La regola
di CLAUDE.md che chiede la misura vale per gli stati che l'app ricava da sé dai modelli («states
are the app's»). Un livello non è uno stato dell'app: è un documento dell'emittente, riportato con
il suo nome e la sua ora. **Cambia** la casella «20.5, la misura» e il passo 20.5 (archivio 19,
«20.5 — La sonda e la registrazione dei livelli», «Quel che resta»), e la sezione qui sopra
«L'archivio di MeteoAlarm sta dietro un accesso», dove la registrazione in avanti restava la strada.

### Cosa resta com'era

L'app non cambia di una riga. I livelli si vedevano già così come l'Aeronautica li scrive, nessuno
filtrato o pesato da una misura:
- la riga su Oggi, ogni fenomeno, dal giallo in su;
- la risposta di Avvisi;
- la notifica, accesa e dal giallo;
- il gradino nella frase per l'arancione e il rosso.

La misura non avrebbe deciso **se** mostrarli, ma solo quanto far pesare la riga gialla, le sei ore di
`AwarenessEngine.StaleAfter` e l'età di `<updated>` nella sonda. Restano come sono, scelte a giudizio:
- la riga gialla discreta;
- le sei ore;
- l'età scritta senza allarme.

### Cosa è stato tolto

Il workflow `Record awareness` (`.github/workflows/record-awareness.yml`), `tools/record_awareness.py`
e `tools/analyze_awareness.py`. Non avevano mai girato: il cron parte solo da `main`, e la PR #197
non c'è ancora. Il ramo `measurements/awareness-it` non esiste. Sono nella storia del ramo (commit
del 20.5) se un giorno servissero.

### Cosa resta

**La sonda** (`tools/probe_meteoalarm.py` nella sonda mensile). Non misura i livelli: controlla che
il canale funzioni, che il feed sia leggibile e che i CAP portino ancora i due numeri che l'app
legge. È la stessa guardia del bollettino della Protezione Civile: un feed rotto è muto come un
giorno senza livelli, e solo la sonda lo distingue.

## Le prove vecchie della Fase 20, segnate fatte (committente, 4 dic 2026)

Il committente, il 4 dic 2026: «Si pusha tutto. Poi provo l'apk che viene creato dalla CI. Tutti i
test vecchi di questa fase segnali come fatti.» Segnate fatte le caselle «20.1, sul telefono»,
«20.3, sul telefono» e «20.4, sul telefono». Resta aperta «20.6, sul telefono», che il committente
prova con l'APK della CI di questo push.

## Oggi perdeva la riga dell'Aeronautica al rientro: due preparazioni della pagina in gara (committente, 4 dic 2026)

Il committente, il 4 dic 2026, con l'APK della CI del 20.6: «Quando rientro nell'app, se è passato
tempo o se è stata chiusa non vedo più in Oggi la scheda con l'allerta del servizio
dell'Aeronautica, mentre se passo nella schermata avvisi, lì vedo l'allerta attiva. Questo sia se
la location è GPS o è un paese fisso […]. Se forzo refresh compare la scheda.» Lo stesso, meno
preciso, l'aveva visto il giorno stesso con l'APK del 20.5: allora non era stato riprodotto.

### La causa

La pagina di Oggi è un flusso che gira su `Dispatchers.Default`. I suoi raccoglitori la rifanno
(`push()`) da più thread insieme. Quando la pagina torna a schermo rispondono subito in due:
- il bollettino della Protezione Civile;
- i livelli dell'Aeronautica.

Una costruzione della pagina (`TodayStateBuilder.build`) dura decine di millisecondi. Il push del
bollettino poteva leggere i livelli quando ancora non c'erano, farsi sorpassare dal push dei
livelli e spedire per ultimo. La pagina restava allora senza la riga fino al tick del minuto, o
fino a un tocco. Avvisi non ne soffre: la sua pagina viene da un `combine`, che costruisce una
volta sola.

La gara c'era anche prima della Fase 20, fra il bollettino e le regole del lettore. Con una
voce sola che entra di rado, però, non si era mai vista.

### La correzione

I push sono messi in fila (`Mutex` in `TodayViewModel.cityStates`): la costruzione che spedisce per
ultima è anche l'ultima a leggere. Nient'altro cambia.

### Come è stato verificato

`TodayViewModelPushTest`, un test nuovo. Usa negozi veri su file, la Milano registrata del README
come previsione (in cache dal primo giro, come un telefono che rientra), un thread vero per
`viewModelScope` e una nebbia gialla in mano. La stessa pagina esce e rientra sedici volte, e la
riga deve esserci ogni volta.
- **Senza la correzione fallisce**: nella prova esplorativa la riga si perdeva in due rientri su
  otto.
- **Con la correzione passa.**
- Dura circa due minuti: deve aspettare davvero i cinque secondi dopo cui la pagina smette di
  ascoltare.

Una pagina nuova a ogni giro non basta a riprodurla: il test lo ha mostrato, passando anche senza
la correzione. Per questo il test fa uscire e rientrare la stessa pagina.

Sul telefono va vista con l'APK della CI di questo push: è nella casella «20.6, sul telefono».

## Il cielo dei widget più vivo, e la finitura anche lì (committente, 5 dic 2026)

Il committente, con lo screenshot della home all'80% (Cavenago, sabato 5 dic alle 9:22, «A colpo
d'occhio» sul cielo accanto ai widget della famiglia): «il disegno è un po' piatto e mi piacerebbe
poter abilitare la Finitura anche qui per quanto è possibile»; «i colori sono un po' spenti, sia
ora che durante la giornata… si potrebbero fare più vivaci? … sempre rimanendo in sintonia con gli
altri widget della famiglia»; «dimmi se onestamente sei d'accordo».

**Perché era spento, misurato.** Il widget metteva sul cielo del canvas lo scrim neutro di §3.6,
`#101216` a 0,55, su tutti i pixel e a ogni ora: il velo che l'hero ha lasciato il 9 nov 2026
(archivio 11). Il modello del widget rifà lo screenshot pixel per pixel con il sole a 9° e il 10% di
nuvole: in alto `#194A72`, in basso `#716650`, un cachi a 0,03 di croma OKLCH, accanto al
terracotta, al verde e al viola della famiglia a 0,08–0,10. Il grigio sopra l'oro fa il cachi,
sopra la notte una notte più grigia. E il velo non teneva nemmeno la soglia: misurato per il bianco
pieno, lasciava l'inchiostro tenue (il bianco al 75%, quello del luogo e delle ore) a 3,76–4,0:1 sulla
metà bassa di un cielo sereno di giorno.

**La regola nuova (DESIGN §2.8, `widgetSky`).** Ogni tappa del gradiente scende in luminosità
OKLCH tenendo la sua tinta e il suo croma (quanto ne tiene l'sRGB lì), finché i tre inchiostri
(§2.6) si leggono a 4,6:1; le tre insieme, verso la profondità a cui le portava il velo (la luminosità
dello scrim, 0,18), della quota che serve alla tappa con meno margine, così lo zenit resta più
profondo dell'orizzonte. Una tappa già leggibile, la notte, resta com'è. Una tappa calda gira fino a
12° verso il rosso scendendo, come l'angolo profondo della Luce: un giallo scurito sul posto è un
oliva. Provata prima la compressione verso il nero: lo zenit di un sereno di giorno veniva più
profondo che sotto il velo e un ventesimo meno colorato; verso la profondità dello scrim ogni
tappa con una tinta tiene più colore del velo, 1,04 volte al minimo e **1,67 in media** (1 917 tappe,
le due tavole, il sole da −90° a 90°, quattro cieli). Il mattino dello screenshot: l'orizzonte da
`#6F6755` (croma 0,029) a `#725732` (0,064); l'ora d'oro da `#7C6441` a `#844E00`; la notte da
`#10193F` al cielo stesso, `#0F2171`.

**Il prezzo, detto onestamente al committente.** Di giorno la card non diventa più chiara: l'orizzonte
è 0,05 di luminosità più profondo di prima (0,53 → 0,47), perché lì l'inchiostro tenue era sotto la
soglia. Ritrova il colore, non la luce; dall'ora blu in poi è più chiara di prima. E alla stessa
luminosità dei widget della famiglia (0,42–0,47 all'80%), che è la sintonia chiesta. Un coperto
resta grigio: non ha tinta da restituire.

**La finitura sul cielo (DESIGN §2.8, `widgetSkyGround`).** Il 1 dic 2026 il cielo non la prendeva
(«una luce sua»). Ora ne prende due, disegnate dai colori del cielo stesso e tenute per gli
inchiostri come quelle delle card: la **Luce** (il colore dello zenit come luce nell'angolo in alto a
sinistra, più piena e più chiara, e quello dell'orizzonte più profondo nell'angolo opposto: la
profondità della Luce delle card attraversa tutta la card con un gradiente suo, che sul cielo
coprirebbe il cielo) e il **Vetro** (la luce dall'alto e il piede del vetro sulle tappe del cielo, e il
filo sul bordo alto). **Niente Aurora**, ed è il punto su cui non ero d'accordo: i suoi due angoli sono
tinte girate di 45 e 50 gradi, cioè sul cielo un viola o un verde che quel cielo non ha, e su una
card che dice «il cielo adesso» si leggono come tempo, un'aurora vera compresa. Un'Aurora scelta su un
colore resta salvata e sul cielo si vede come il cielo piatto; il suo riquadro non c'è (`SkyFinishes`,
`onSky`). Sul disegno ognuna delle tre sta a 0,03 o più dalle altre due in media, pixel per pixel,
in nove cieli delle due tavole (`GroundPainterTest`), la soglia di ogni finitura.

**Cosa cambia nel codice.** `ui/theme/WidgetFinish.kt`: `widgetSky`, `widgetSkyGround`,
`SkyFinishes`, `onSky`. `widget/WidgetUi.kt`: `skyGradientBitmap` dipinge il cielo piatto nuovo con
`GroundPainter` (un quarto di un lato di 320 pixel, allargato dal launcher) e non più gradiente più
scrim; `widgetFinishedGround` prende il cielo del momento e restituisce la Luce e il Vetro sul cielo;
`WidgetCard` li dipinge come le card finite. `WidgetConfigActivity`: il gruppo «Finitura» compare
anche sul cielo quando c'è un cielo da disegnare, con tre riquadri del cielo di adesso
(`finishChoicesFor`). Il widget «La finestra» non cambia: il suo sfondo è la sua immagine. Nessuna
immagine del README cambia: nessuna usa lo sfondo del cielo. Test: `WidgetSkyGroundTest` (nuovo:
inchiostri su ogni colore in 5 792 cieli, tinta e colore contro il velo, forma, notte intatta,
portata delle finiture, niente Aurora), `GroundPainterTest`, `WidgetConfigChoicesTest`,
`WidgetFinishSectionTest`; `WidgetFinishCardsTest` disegna il cielo nelle tre finiture a nove ore
del giorno, al 100% e all'80%, in `app/build/widget-finishes/sky-*.png`, da guardare. Le ho guardate.
La prova sul telefono è una casella in «Aperto».

## Un solo bianco sul cielo dei widget, e le righe della finestra (committente, 5 dic 2026)

Il committente, sulla proposta del mattino (la card del cielo in un solo inchiostro, come l'hero):
«Sì, prova il bianco pieno su tutto il cielo». E: «hai verificato anche i colori del widget "La
finestra"? Lì dovrebbero essere come nell'hero dell'app e dovrebbero essere già a posto. Comunque
verifica per vedere se sono un po' spenti anche lì».

**Un solo bianco (DESIGN §2.8).** La card «Il cielo di adesso» scriveva con la coppia bianca delle
card colorate (§2.6): il bianco, il tenue al 75%, la freschezza all'85%; e la regola del mattino
teneva il cielo abbastanza profondo per il tenue, cioè 0,08 di luminosità di giorno (l'orizzonte a
0,47). Ora scrive tutto in bianco pieno, come l'hero dal 15 ott 2026 (§3.6): `WidgetInk.ON_SKY`, tre
volte bianco; le card colorate tengono la coppia, sotto il nome `ON_COLOR` (era `OVER_SKY`, che
nominava le due). Il cielo scende solo finché il bianco si legge, e di giorno torna più chiaro di
com'era sotto il velo: l'orizzonte di mezzogiorno `#586F7F` col velo, `#33607B` stamattina, ora
`#4A7793` (OKLCH 0,53 → 0,47 → 0,55, croma 0,037 → 0,066); il mattino a 9° `#886D47`, l'ora d'oro
`#A0640C`, l'ora blu `#886693`; la notte resta la notte. Croma tenuta contro il velo: 1,17 volte al
minimo, **1,73 in media** (stamattina 1,67).

**Perché 4,8:1 e non 4,6.** Misurato prima di scriverlo: a 4,6 il fondo più chiaro della card
(Y 0,178) lascia il sole dell'icona (`#FFC25E`, `#FFC362` nel pieno) a 2,9:1, sotto il 3:1 che §13.1
gli riconosce dal 7 set 2026 come l'unica icona della card che lo tiene. A 4,8 (Y 0,169) lo tiene,
3,00 e 3,02. Costa al cielo pochissimo (0,01 di luminosità) e `IconContrastTest` ora lo afferma: il
sole contro il fondo più chiaro che il bianco a `SkyInkContrast` consente. Il resto della famiglia
di icone resta l'eccezione dichiarata, un po' più larga: sui set di oggi 39 colori di 56 di `mc3n_`
sotto 3:1 nel punto più chiaro (32 sul `#5C6E7B` del velo), 40 di 61 di `mc3fn_` (34). Detto in
§13.1, non nascosto.

**La «Finestra», verificata.** Il cielo è quello dell'hero: lo stesso shader, la stessa tavola, lo
stesso gradiente (`WindowScene.frame`), nessun velo aggiunto nel mezzo; le due bande per la scritta
(in alto e la didascalia, questa nella tinta del cielo dal 22 ott 2026) sono le sue. Spente erano le
**righe sotto il cielo** della finestra alta: l'orizzonte con il nero al 45% sopra, cioè un cachi
sotto un orizzonte d'oro (`#8C6E41` dove la regola dà `#A0640C`), un azzurro più spento a
mezzogiorno (croma 0,041 contro 0,066) e una notte più scura della notte; e sotto la soglia: il
bianco a 4,46:1 a mezzogiorno, il tenue delle righe a 3,3:1. Ora le righe stanno sull'orizzonte
portato giù nella sua tinta con la regola della card (`WindowPainter.rowsGround`): il bianco a 4,8:1
o più, la notte intatta. E la finestra, che prende l'inchiostro del cielo, scrive anche lei in un
solo bianco: l'ora, «Aggiornato…», «Domani · 07:34». Nel README la foto della finestra cambia
(`widget-window.png`, rigenerata e guardata): le righe un po' più azzurre (`#637079` → `#607583`, il
cielo di Milano lì è quasi grigio), la scritta tutta bianca. Cambia anche un numero che non è di
questo lavoro: «cloud 64%» → «66%», perché la foto non era stata rifatta dopo un cambio dei dati del
cielo; rifatta adesso, mostra l'app di oggi. `widgets.png` è uscita diversa di pochi pixel in
un'icona delle 10:00, senza che questo lavoro la tocchi: non l'ho inclusa.

**Codice e test.** `WidgetInk` (`ON_SKY`, `ON_COLOR`), `WidgetUi` (`SkyInk`, `SkyInks`,
`SkyInkContrast`), `WidgetFinish` (`widgetSky` e `widgetSkyGround` con la soglia come parametro, e
così le `Shades`), `WindowPainter.rowsGround`. Test: `WidgetInkTest`, `WidgetSkyGroundTest` (il bianco
a 4,8 su ogni colore dei 5 792 cieli, un solo inchiostro), `IconContrastTest` (il sole),
`WindowScrimTest` (le righe: bianco, tinta, colore contro il nero al 45%, notte intatta). Le card
del cielo ridisegnate in `app/build/widget-finishes/sky-*.png`: guardate. La prova sul telefono si
aggiunge alla casella di stamattina in «Aperto».

## La Finitura della finestra: il Vetro come filo (committente, 5 dic 2026)

Il committente: «L'opzione Finitura pensi che è una buona idea metterla anche per il widget "La
finestra" (con le opzioni uguali all'altro widget con sfondo "Il cielo adesso")?». La mia risposta:
non le stesse. La Finitura sul cielo rispondeva a un disegno piatto, tre colori; la finestra è
un'immagine vera, ogni luce dove sta (20 ott 2026). La **Luce** vi metterebbe una luce che il cielo
non ha: di notte una macchia che spegne le stelle e i loro nomi in quell'angolo, di giorno un
secondo bagliore accanto al sole. Del **Vetro**, la luce dall'alto e il piede più scuro sono già le
due bande che tengono leggibile la scritta, e una luce in alto lavorerebbe contro la prima; il
**filo** sul bordo alto invece non dice niente del cielo, è il vetro della finestra, e tiene la
finestra in famiglia con le card in Vetro. Il committente: «Sì, fai il Vetro solo con il filo».

**Cosa fa.** Nelle impostazioni della finestra un gruppo «Finitura» con due riquadri, Piatta e
Vetro, il cielo dell'ora con e senza il filo (`windowGround`); Piatta di partenza. Il filo è quello
delle card, lo stesso di Vetro sul cielo, ora una funzione sola (`skyGlassEdge`): bianco a 0,26, a
0,14 su un grigio di coperto. È dipinto nell'immagine della finestra sopra tutto, con l'angolo del
widget (`android.R.dimen.system_app_widget_background_radius`, lo stesso con cui il launcher la
ritaglia), solo sulla card e mai nell'immagine di una notifica. Una Luce o un'Aurora salvate sulla
finestra si vedono piatte (`onWindow`). Misurato sulla Milano registrata: il filo sta a **1,9:1**
contro il cielo di notte e a **1,2:1** contro un cielo chiaro di giorno, un riflesso più che una
riga. È il filo della famiglia e non l'ho rinforzato per la finestra; se al telefono di giorno non
si vede abbastanza, è un numero solo da decidere insieme.

**Codice e test.** `WidgetFinish.kt`: `WindowFinishes`, `onWindow`, `skyGlassEdge`, `windowGround`.
`WindowPainter.paintSky` prende `glass`, e `paint` lo passa dal look. `WidgetConfigActivity`:
`finishChoicesFor(background, window)`, `FinishSection(window = …)`. Test: `WidgetSkyGroundTest`
(le due finiture, un filo solo per card e finestra, il riquadro col cielo dell'ora),
`WidgetConfigChoicesTest`, `WidgetFinishSectionTest` (due riquadri, una Luce salvata si legge
Piatta), `WindowPainterTest` (il filo più chiaro del cielo sul bordo, e nessun pixel cambiato sotto
la striscia dell'angolo, di giorno e di notte). Le immagini con e senza filo, guardate. Nessuna foto
del README cambia: la finestra lì è piatta.

## I nomi sul cielo in bianco pieno, nell'app e nella finestra (committente, 5 dic 2026)

Il committente, dopo che gli ho detto che i nomi disegnati sul cielo («Moon 99%», i pianeti, le
stelle) sono al bianco 85% con l'alone nella pagina Cielo e nella finestra: «Tu cosa consigli
onestamente? Mettere anche i nomi in bianco pieno in tutti e due? Se sì fallo, altrimenti fermati qui
e dimmi la motivazione».

**Il consiglio: sì, misurato prima di darlo.** Il nome della luna sta sul fondo più chiaro che un nome
trovi, il bagliore della luna su una nuvola illuminata: sulla Milano registrata Y 0,198, dove il
bianco all'85% legge **3,57:1** prima dell'alone e il bianco pieno **4,23:1**. È la ragione per cui il
15 ott 2026 l'hero è passato a un solo inchiostro (§3.6: l'85% degli orari del nastro era sotto la
soglia), e la percentuale della luna come distintivo era già passata da 72% a bianco pieno in Fase 16.
L'obiezione possibile, un nome più luminoso della cosa che nomina, l'ho guardata sull'immagine: il
nome in bianco pieno è più nitido e non supera il disco della luna.

**Cosa cambia.** `TonightSky` (lo stage della pagina Cielo): i nomi in `SkyPalette.Ink`; `LabelAlpha`
diventa `RingAlpha` e resta solo all'anello del radiante, a 0,85: un punto del cielo segnato, un
segno e non una parola, come i puntini del pager, l'unico bianco tenue che §3.6 già ammetteva.
`WindowPainter`: i nomi e la nota «Dietro le nuvole» in `SkyPalette.Ink`, l'anello in `RingInk` a
0,85. La mappa «Esplora» del cielo non cambia: è una carta con molti nomi e la sua gerarchia (le
figure più tenui delle stelle) è una convenzione da carta celeste, su un fondo quasi nero. Test:
`WindowPainterTest` (il nome della luna arriva al bianco pieno nel cuore dei glifi: con l'inchiostro
all'85% il test fallisce, 225 su 255, provato). README: `widget-window.png` rigenerata, cambia solo
«Moon 99%»; `widgets.png` è uscita di nuovo diversa di pochi pixel in un'icona delle 10:00 e di nuovo
non l'ho inclusa.

## L'ora di emissione in alto, e la riga dell'Aeronautica allineata (committente, 5 dic 2026)

Il committente, con lo screenshot del foglio di un giallo per nebbia in Lombardia su un tablet:
«la riga che dice "... emesso il ..." si potrebbe mettere più in evidenza un po' più in alto, in modo
da sapere subito di quanto tempo fa è il bollettino? Tieni presente che la visualizzazione deve essere
con layout corretto sia per tablet che per telefono, cerca di evitare stringhe con a capo
indesiderati». Poi due controlli: se la riga su Oggi è disegnata come quella della Protezione Civile,
e se lo spazio fra l'hero e la riga è giusto o un po' grande.

### Il foglio: l'ora sotto il titolo

- **Prima**: la fonte con l'ora stava in fondo, dopo il testo dell'Aeronautica, in `bodySmall`:
  «Servizio Meteorologico dell'Aeronautica Militare, tramite MeteoAlarm · emesso il 5 dicembre 2026,
  10:33». Per sapere quanto è vecchia la lettura bisognava scorrere oltre il paragrafo più lungo.
- **Ora**: sotto il titolo, in `bodyMedium` e `onSurfaceVariant`, due righe a 2 dp:
  «Regione Lombardia · Aeronautica Militare» e «Emesso oggi alle 10:33» («Emesso ieri alle 18:20»,
  «Emesso gio 3 alle 18:20»; in inglese «Issued today at 10:33»). Il giorno si dice sempre, anche
  «oggi», a differenza di «Letto alle 10:42» di Avvisi: su una riga sua «Emesso alle 10:33» lascia
  indovinare il giorno, che è quel che la riga deve dire. `AwarenessText.issued`.
- **In fondo** resta la fonte senza l'ora («Servizio Meteorologico dell'Aeronautica Militare,
  tramite MeteoAlarm»): l'ora si dice una volta. Le condizioni di MeteoAlarm chiedono l'ora di
  emissione (archivio 19, «20.6», «Le condizioni d'uso, rilette»), non dove: sta più in vista di
  prima. La notifica espansa non cambia, e tiene la fonte con l'ora (`awareness_sheet_source_issued`).
- **Nessun a capo dentro una riga**: «Regione … · Aeronautica Militare» è un `FittingText` con un
  ripiego, «Regione Friuli-Venezia Giulia» sopra «Aeronautica Militare», senza il punto. Disegnato:
  la Lombardia e il Friuli-Venezia Giulia stanno su una riga a 360 dp con Google Sans; il ripiego
  scatta con il testo al 130% (e con un carattere più largo). «Emesso …» è corta in tutte e due le
  lingue.

### Oggi: com'è la riga rispetto a quella della Protezione Civile

**Sì, è la stessa famiglia**, ed era scritto così (DESIGN §8.13b): stessa larghezza, angolo di 20 dp
(`GroupCorner`), altezza minima 56 dp, segno a sinistra, `titleMedium` su `bodyMedium`, la freccia;
sul tablet le due card sono alte uguali (70 dp). **La differenza voluta** è il peso del giallo: la
Protezione Civile è tutta gialla, il giallo dell'Aeronautica è una riga quieta sul fondo delle card
con il triangolo pieno di giallo, perché un giallo per nebbia sulla regione c'è per molti giorni
d'inverno; arancione e rosso prendono il colore del livello come la Protezione Civile.

**Due differenze non volute, corrette:**

- **I testi non partivano sulla stessa linea.** Il segno è largo 32 dp, il triangolo della
  Protezione Civile 24: con le due card una sopra l'altra il testo dell'Aeronautica partiva 8 dp più
  a destra (visto sul tablet disegnato). Ora il segno è disegnato a 32 dp e impaginato nei 24 del
  triangolo, centrato dove sta l'altro: i due triangoli su un asse, i due testi su una linea.
- **Sul telefono la seconda riga andava a capo dentro il nome**: «Lombardia, dalle 12:40 ·
  Aeronautica / Militare», con «Militare» da solo (384 dp; succede su quasi tutti i telefoni). Ora,
  dove non sta su una riga, va a capo prima dell'emittente e senza il punto: «Lombardia, dalle
  12:40» sopra «Aeronautica Militare» (`awareness_banner_detail_stacked`, un `FittingText`). TalkBack
  legge la riga intera in tutti e due i casi. Sul tablet resta una riga.

**Trovato e non toccato**: la riga della Protezione Civile ha lo stesso difetto, ed è più lunga.
A 384 dp va a capo in «Protezione / Civile», a 360 dp lascia «07:40» da solo sulla terza riga. Il
ripiego dell'Aeronautica non la aggiusta: «Protezione Civile, bollettino delle 07:40» da sola non
sta in 232 dp. Serve una parola diversa per la fonte, e la riga della Protezione Civile è stata
rivista più volte: la scelta è del committente.

### Lo spazio fra l'hero e la riga: giusto, non cambiato

Sono 36 dp di carta: il labbro del foglio sul cielo (24 dp, `SkySheet.lip`) più l'aria di un avviso
(12 dp, `ItemGap`). È lo stesso spazio della riga della Protezione Civile, e lo stesso a cui sta il
primo titolo («Prossime ore») quando non c'è nessun avviso: la revisione del 12 ott 2026 lo aveva già
ridotto da 48 a 36 (il commento di `firstTitleTop`). Misurato sullo screenshot (1,5 px per dp):
55 px dal bordo della carta alla card, 36 dp: è il valore del codice, nessun errore. Toglierlo solo alla riga dell'Aeronautica la metterebbe più in alto del titolo che la segue quando
non c'è, e di quella della Protezione Civile quando c'è.

### Come è stato verificato

- `AwarenessTextTest`: «Emesso oggi / ieri / mer 2 alle …», e la mezzanotte del luogo, non di UTC.
- **Disegnati in Robolectric**, da un test di prova non salvato, sulla Milano registrata con un
  giallo per nebbia e un giallo idraulico della Protezione Civile costruiti a mano: il foglio a 360 dp
  (Lombardia, Friuli-Venezia Giulia, in italiano e in inglese, con il testo al 130%), a 412 dp
  (Trentino-Alto Adige), a 640 dp (il foglio sul tablet); Oggi a 360 e 384 dp e su un tablet di
  1333 × 834 dp (quello dello screenshot), senza avvisi, con uno e con tutti e due. Guardati.
- La suite intera (3 883 test, nessuno fallito) e il lint: passano.
- **Il README** non cambia: la registrazione di Milano non ha livelli, come al 20.6.
- **Non fatto**: il telefono. Va nella casella del 20.6, in «Aperto».

## Le due card dei pericoli, una famiglia sola (committente, 5 dic 2026)

Il committente, guardate le card disegnate nella sezione sopra: «potremmo uniformarle per farle stare
bene graficamente? Tu cosa ne pensi? Tieni come modello la card delle allerte della Protezione
Civile e sistema l'altra in modo che siano omogenee l'icona dell'allerta, i colori, la formattazione
con attenzione agli a capo indesiderati e altro se noti differenze».

**Cambia** la regola della Fase 20 «Un giallo è un fatto del giorno, non l'allarme della pagina»
(archivio 19, «Fase 20 — I livelli dell'Aeronautica Militare: la decisione del 9 settembre cambia»,
«La decisione che cambia»), e con lei «Il segno al posto del distintivo» (archivio 19) per Oggi e
per Avvisi.

### Il parere dato

D'accordo su tutto, con un costo da dire. Le card erano due famiglie: fondo, inchiostro, segno
(32 dp contro 24) e a capo diversi. Il giallo quieto aveva una ragione, la frequenza: un giallo per
nebbia sulla pianura c'è per molte mattine d'inverno, e una superficie gialla piena ogni mattina
può smettere di essere letta. Uniformarle rinuncia a quella ragione. Le due voci restano distinte
per quel che dicono, mai le stesse parole («Livello» e «Aeronautica Militare» contro «Allerta» e
«Protezione Civile»), e l'allerta resta prima. Se l'inverno mostra la stanchezza, la strada indietro
è scritta in DESIGN §8.13b.

### Cosa cambia

- **La card dell'Aeronautica è disegnata come quella della Protezione Civile, a ogni livello**: il
  contenitore del livello, il suo inchiostro per il triangolo (`ic_warning` a 24 dp, al suo posto),
  per le due righe e per la freccia. Il giallo è il giallo dell'allerta. «Non leggibili» è la stessa
  card in `unknown`.
- **Il titolo di «non leggibili»** diventa «Segnalazioni non leggibili» («Notices could not be
  read»): l'emittente sta già nella seconda riga, e nel titolo il suo nome era dove il telefono
  andava a capo («dell'Aeronautica / Militare»).
- **Gli a capo, in tutte e due le card**:
  - **i titoli** a righe di larghezza simile (`balanced()`, che l'app usa già per i testi brevi):
    «Allerta gialla per / rischio idraulico», «Livello rosso per / neve e ghiaccio», dove prima
    restavano soli «idraulico» e «ghiaccio»;
  - **la seconda riga** va a capo dove le sue frasi si incontrano: la Protezione Civile in tre forme,
    la prima che sta (una riga; i giorni sopra la fonte; la fonte in due, «Protezione Civile,» sopra
    «bollettino delle 07:40»), l'Aeronautica in tre (una riga; la regione e l'ora sopra l'emittente;
    regione, ora ed emittente ciascuna sulla sua riga, per una regione e un'ora lunghe). Prima la
    Protezione Civile andava a capo dentro «Protezione / Civile» e a 360 dp lasciava «07:40» da solo.
  - `FittingText` ora misura ogni riga di un candidato che ne ha più d'una (misurava la prima).
- **Avvisi**, per la stessa regola: il riquadro dell'Aeronautica nella card in alto prende il colore
  del livello anche in giallo, con il triangolo dell'allerta. **Due risposte colorate stanno a 2 dp**,
  il fondo della card fra loro, come i segmenti di un gruppo: disegnato, il giallo dell'allerta e il
  giallo dell'Aeronautica si toccavano e facevano un blocco giallo solo, cioè due voci lette come
  una. La risposta grande di Avvisi va a capo bilanciata anche lei («Allerta gialla per / rischio
  idraulico»).
- `LevelSign` resta solo per «non leggibili» su Avvisi, dove non c'è un contenitore.
- **I testi**: la guida in Avvisi («Un giallo sta su una riga discreta…» diventa «Ogni livello
  prende il suo colore, come l'allerta…»), DESIGN §8.13 e §8.13b, VISION §5.2, CLAUDE.md («Two
  voices»), CHANGELOG.

### Come è stato verificato

- **Disegnate in Robolectric**, da un test di prova non salvato, tutte e due le card in tutti gli
  stati (giallo, arancione con il bollettino di ieri, rosso, regione lunga con l'ora di domani, non
  leggibili) a 360, 393 e 412 dp, a 700 dp, in inglese, con il testo al 130%, di giorno e di notte;
  Oggi sul telefono di giorno e di notte e sul tablet; Avvisi con le due risposte gialle. Guardate:
  nessuna parola sola, nessun nome spezzato, i triangoli e i testi allineati.
- `AwarenessTextTest` con il titolo nuovo di «non leggibili». La suite intera e il lint: sotto.
- **Il README** non cambia: la registrazione di Milano non ha allerte né livelli, e la risposta
  «No warnings» di Avvisi sta su una riga.
- **Non fatto**: il telefono; si aggiunge alla casella del 20.6.

## L'ora di emissione anche sulla card dell'Aeronautica (committente, 5 dic 2026)

Il committente: «Aggiungi anche l'ora di emissione sulla card dell'Aeronautica. Ma cerca di metterla
in formato compatto dove c'è poco spazio e più estesa altrove. Vorrei che sia tutto su una riga come
per la Protezione Civile, in modo da tenere uniformità e pulizia visiva.»

Cambia quel che avevo scelto nella sezione «L'ora di emissione in alto, e la riga dell'Aeronautica
allineata» (sopra): l'ora sulla card no, perché su un telefono non ci stava. Il formato breve risolve
lo spazio.

### Le misure

Larghezze in `bodyMedium`, misurate con il carattere dell'app in Robolectric; la riga di testo della
card è larga lo schermo meno 128 dp (32 di margine della pagina, 96 fra triangolo, freccia e spazi):
232 dp a 360, 256 a 384, 265 a 393, 284 a 412.

| Frase | dp |
|---|---|
| «Aeronautica Militare, emesso alle 10:33» | 254 |
| «Aeronautica Militare, emesso ieri alle 18:20» | 277,5 |
| «Aeronautica Militare, emesso gio 3 alle 18:20» | 289,5 |
| «Aeronautica Militare, ore 10:33» | 199 |
| «Aeronautica Militare, ieri ore 18:20» | 222,5 |
| «Aeronautica Militare, gio 3 ore 18:20» | 234,5 |
| «Aeronautica Militare, gio 3, 18:20» | 213 |
| «Protezione Civile, bollettino delle 07:40» | 256 |
| «Protezione Civile, bollettino di ieri alle 15:07» | 282,5 |
| «Protezione Civile, ore 07:40» | 181 |
| «Protezione Civile, ieri ore 15:07» | 201 |
| «Aeronautica Militare, yesterday 18:20» | 240,5 |

### Cosa cambia

- **La card dell'Aeronautica dice quando i livelli sono stati emessi**, dopo l'emittente, come quella
  della Protezione Civile dice il suo bollettino: «Lombardia, fino alle 13:00 · Aeronautica Militare,
  emesso alle 10:33». Il giorno solo se non è oggi («emesso ieri alle 18:20», «emesso gio 3 alle
  18:20»), come «bollettino delle 07:40» (`AwarenessText.cardIssued`). Il foglio resta con «Emesso
  oggi alle», perché lì la riga sta da sola.
- **Il registro breve**, per tutte e due le card: «ore 10:33», «ieri ore 18:20», «gio 3, 18:20»
  (`WarningText.issuedShort`, e `AwarenessText.issuedShort` che lo chiama), in inglese «10:33»,
  «yesterday 18:20», «Thu 3, 18:20». Toglie «emesso» o «bollettino», mai il giorno. Il giorno
  vecchio è «gio 3, 18:20» e non «gio 3 ore 18:20» perché la seconda frase a 360 dp non ci stava
  (234,5 dp su 232).
- **Le forme della seconda riga**: si disegna la prima che sta, prima quelle con meno righe e, a
  parità di righe, la frase intera prima di quella breve. Per l'Aeronautica: una riga (il tablet);
  regione e ora sopra emittente e ora di emissione per intero (da circa 384 dp); lo stesso in breve
  (360 dp); la regione sopra la sua ora, con l'ora di emissione intera e poi breve (una regione
  lunga); e solo dove nessuna delle due sta, l'ora sotto l'emittente. Per la Protezione Civile la
  forma breve sta fra «i giorni sopra la fonte» e «la fonte in due», che prima arrivava già a 360 dp
  («Protezione Civile,» / «bollettino delle 07:40»). **L'emittente e la sua ora stanno su una
  riga** su ogni telefono col carattere di sistema, e la frase intera resta dove sta: a 412 dp si
  legge ancora «bollettino di ieri alle 15:07».
- **La Protezione Civile cambia anche lei**, per l'uniformità chiesta: senza la forma breve, a
  360 dp le due card una sotto l'altra avrebbero spezzato l'emittente una sì e una no.
- **«Non leggibili» al 130%** andava a capo dentro «Aeronautica / Militare», ed era così anche
  prima: ora la regione sta sopra l'emittente.
- **TalkBack** legge sempre la frase intera, l'ora di emissione per intero.
- Le stringhe nuove: `awareness_card_issued_*`, `issued_short_*`, `warning_banner_source_short`,
  `awareness_banner_source(_stacked)`, `awareness_banner_issuer`,
  `awareness_banner_detail_unread_stacked`; `awareness_banner_detail(_stacked/_split)` prendono
  l'emittente come argomento. DESIGN §8.13 e §8.13b, CHANGELOG.

### Cosa resta più lungo di una riga

- **Con il testo grande** (130%) a 360 e a 412 dp l'ora va sotto l'emittente, in tutte e due le
  card: anche la forma breve non ci sta (199 × 1,3 = 259 dp su 232). Va a capo alla virgola, mai
  dentro un nome.
- **In inglese a 360 dp**, l'Aeronautica di ieri: «yesterday 18:20» porta la frase a 240,5 dp su
  232 e l'ora va sotto l'emittente. In italiano non succede. Accorciare «yesterday» vorrebbe dire
  un'abbreviazione, e non ne usiamo.

### Come è stato verificato

- `AwarenessTextTest` («the card says when the levels were issued, whole and short…», e le stringhe
  nuove nel controllo «nothing says allerta») e `WarningTextTest` («the short issue time keeps the
  day when it is not today»).
- **Disegnate in Robolectric**, da un test di prova non salvato, tutte e due le card (oggi, ieri,
  un giorno prima, una regione lunga, non leggibili) a 360, 384, 393, 412 e 800 dp, in inglese a
  360, 412 e 800, al 130% a 360 e 412, di notte a 393. Guardate tutte.
- **Il README** non cambia: la registrazione di Milano non ha allerte né livelli.
- **Non fatto**: il telefono; si aggiunge alla casella del 20.6.

## «15 mm, giornata bagnata» sotto un giorno asciutto: la riga segue gli stati (committente, 5 dic 2026)

Il committente, da uno screenshot di Oggi a Cavenago di Brianza (sabato 5 dic, 15:31): venerdì 11,
aperto, diceva «Nuvoloso tutto il giorno» sotto l'icona del cielo, nessuna goccia e nessuna
probabilità nelle ore, e nei fatti «15 mm di pioggia — Giornata bagnata: vestiti di conseguenza».
Chiesto se è giusto, una review delle icone del giorno, delle ore e delle probabilità orarie, e
come sistemare; poi «procedi con i punti 1 e 2».

### La causa

Ogni pezzo seguiva la sua regola, e le regole leggono cose diverse. L'icona, la frase, la
striscia e le probabilità sono gli stati: un'ora è bagnata da 0,1 mm **e** dal 20% (STATES §3,
regola 3), e la probabilità si stampa dal 20%. I millimetri sono `rain_sum + showers_sum`, la
somma del modello su ogni ora a qualunque probabilità (a sei giorni, sulla Brianza, ICON global:
sonda del 3 dic). La riga sotto i millimetri, `WeatherText.rainMeaning`, guardava solo la
quantità. Che nessuna ora fosse bagnata lo dice lo schermo stesso: manca «in N ore», che
`precipHours` toglie proprio quando nessuna ora lo è (STATES §7, Torino 22 nov). Il numero da
solo STATES lo accettava già; la frase «Giornata bagnata» no: è un verdetto sul giorno, e il
giorno è la lettura dell'app. La previsione di quel venerdì non si è potuta scaricare (il
container aveva finito le chiamate del giorno); nelle due registrazioni di 26 città (25 set e
1 ott 2026) i giorni con una riga di pioggia e nessuna ora bagnata sono 20 su 118, 6 da 2 mm
(Miami, 25 set: 17,5 mm, probabilità massima 15%).

### Punto 1: la riga di conseguenza segue gli stati del giorno

- **Il numero resta il modello**, la riga sotto segue la regola che la frase del giorno aperto
  ha già (STATES §7: un'ora bagnata sotto un'etichetta di cielo si dice «qualche goccia»), per
  quel che cade: la pioggia legge le ore di pioggia, la neve quelle di neve.
  - etichetta che cade (precipitazione o pericolo) e ore di quel tipo: la riga di sempre;
  - etichetta di cielo e qualche ora di quel tipo: «Poco probabile: al più qualche goccia»
    («…qualche fiocco»);
  - nessuna ora di quel tipo: «Poco probabile: ricontrolla più avanti».
- **Solo dalla fascia che chiede qualcosa**: sotto i 2 mm «Qualche goccia, niente di serio»,
  sotto 1 cm «Una spolverata» non contraddicono un giorno asciutto e restano.
- **Tenuto il numero, non tolta la riga**: fra le due strade proposte il committente ha detto
  «procedi» senza scegliere, ed è entrata la raccomandata. Un modello che vede 15 mm a sei giorni è
  un'informazione; detta come stima, la regola «una stima dice di esserlo» è rispettata.
- **Dove**: `DailyForecast.fallHours` (quante ore del giorno cadono, pioggia e neve, `FallHours`),
  contate dal mapper sugli slot da cui escono l'etichetta e le somme, e da `RestOfDay` sulle ore
  che restano; `DayAmounts` (`:core:domain`) dà il registro; `WeatherText.rainMeaning` e
  `snowMeaning` lo prendono. Lo leggono i fatti del giorno aperto, i riquadri pioggia e neve dei
  dettagli, e la tessera da notare (`notableDetail`): una quantità detta «poco probabile» non è
  più quella evidenziata. Un giorno senza stati (fuori dalle ore) parla come prima.
- Stringhe nuove: `rain_meaning_unlikely_drops`, `snow_meaning_unlikely_flakes`,
  `fall_meaning_unlikely`.

### Punto 2: «Neve domani» con una probabilità

- L'idea legge `tomorrow.snow_cm ≥ 5` **e** `tomorrow.precip_pct ≥ 20`, la soglia del motore
  (`WeatherStateEngine.PROBABLE_PCT`): cinque centimetri che nessuna ora disegna non suonano più
  sopra una riga senza neve. La neve resta la prima condizione, il valore del messaggio. Un'ora di
  neve forte si disegna a qualunque probabilità ed è di «Maltempo». La probabilità del giorno è
  servita in tutte le 46 città delle sonde del 2 nov e del 3 dic: dove mancasse la regola salterebbe,
  come ogni regola del registro.
- **Le regole già fatte dall'idea tengono la loro condizione**, e contano come l'idea già aggiunta
  (`Template.earlier`, `addedIn`): riproporla accanto a loro avrebbe fatto una seconda «Neve».
- Le regole del lettore su `precip_mm` e `snow_cm` leggono ancora le somme del modello: in una
  regola il numero è quello scelto da chi l'ha scritta.

### Quel che la review ha trovato coerente, e quel che resta proposto

- Coerenti, lasciati: le probabilità orarie dal 20%, la stessa soglia dell'icona; una probabilità
  sotto un'icona asciutta quando l'ora ha meno di 0,1 mm (dal 60% l'icona è «Pioggia possibile»);
  la probabilità della riga sotto un'etichetta di cielo (56 giorni su 279 nelle registrazioni);
  il cielo delle ore dalla media dei tre modelli.
- **Proposto, non chiesto**: la soglia del 20% per ora è misurata solo sul primo giorno (STATES
  §11), e ai giorni lontani gli scenari si sparpagliano nelle ore. Nelle due registrazioni le ore
  con un importo che la soglia scarta sono l'8% a domani e il 30% a sei giorni; la probabilità
  massima tipica dei giorni da 5 mm scende dal 94% al 53%. Da misurare per giorno di anticipo
  prima di toccarla. E l'etichetta legge gli slot del fornitore, un'ora indietro rispetto alla
  striscia: una pioggia solo fra le 23 e le 24 conta sul giorno dopo. Raro, annotato.

### Come è stato verificato

- `DayAmountsTest` (i tre registri, per tipo; il pericolo come etichetta che cade; il giorno senza
  stati), `RestOfDayTest` (le ore che restano), `WeatherReportMapperTest` («the day carries how
  many of its hours fall…»), `NewQuantitiesTextTest` (le righe per fascia e registro),
  `DetailsNotableTest`, e in Robolectric `DayFactsTest` (il venerdì: «15 mm of rain» con
  «Unlikely: check again later», e gli altri due registri) e `RainTileTest`;
  `RunTemplatesTest` (l'idea con la probabilità, e la regola di prima che conta come aggiunta).
- **Il README** non cambia: nella registrazione di Milano ogni giorno con pioggia ha le sue ore
  bagnate e un'etichetta che cade, e l'elenco delle idee non è in nessuna immagine.
- STATES §7 (la regola e la tabella) e l'indice in testa; CHANGELOG.
- **Non fatto**: il telefono.

## I testimoni scritti su un altro offset non votano, e il radar resta un'idea (committente, 5 dic 2026)

Il committente ha fatto leggere una proposta esterna di motore a più modelli (tre documenti, non
committati), da zero e senza le regole del repo. Della proposta **non si tiene niente** (decisione
sua, lo stesso giorno), e la valutazione non si annota, come questo file chiede. Ne restano due
cose: un difetto trovato nell'app mentre si verificava l'ora legale, e il radar.

### La guardia

- **Il difetto.** Open-Meteo scrive ogni risposta sull'offset in vigore quando la richiesta arriva
  (`ForecastResponseDto.utcOffsetSeconds`, 20 set 2026). La previsione e i testimoni partono
  insieme (`WeatherRepository.fetch`) ma sono due richieste, e i testimoni si posano sulle ore di
  `best_match` per etichetta: se le due cadono ai due lati dell'istante in cui il fuso cambia ora,
  due volte l'anno, la stessa etichetta nomina due ore a un'ora di distanza, e i voti sulla nebbia
  e le nuvole della media stanno sulla riga sbagliata fino al fetch dopo. Non osservato: trovato
  leggendo il codice.
- **La regola.** Testimoni scritti su un offset diverso da quello della previsione non sono
  testimoni: nessun voto, la strada che il motore ha già (niente nebbia con un voto solo, il cielo
  di `best_match`). Scartati e non riallineati per istante: un fetch senza testimoni è un caso che
  l'app conosce, una seconda lettura delle etichette sarebbe codice nuovo per due istanti l'anno.
  Un offset che nessuno ha registrato (una voce della cache di prima) non si confronta con niente.
- **Dove.** `WitnessResponseDto.utcOffsetSeconds` (il campo `utc_offset_seconds`, che la risposta
  porta già: nessuna richiesta cambia, il peso resta 9,1), `Witnesses.of`, la chiamata nel mapper.
  STATES §4.
- **Come è stato verificato.** `WitnessesTest` (offset diversi: nessun voto e nessun cielo; uguali
  o non registrati: come prima; il campo letto dalla risposta) e `WeatherReportMapperTest` (la
  nebbia dei due modelli che c'è con i testimoni sullo stesso offset e non c'è con un'ora di
  differenza). Il README non cambia: la registrazione di Milano ha lo stesso offset nelle due
  risposte. Nessuna voce nel CHANGELOG: niente che un lettore abbia potuto vedere.
- **Lasciato com'è**: i pollini. Sono la media delle ore del giorno della risposta dell'aria, che
  non si posa sulle ore della previsione: un offset diverso sposterebbe la sua giornata di
  un'ora, e una media di un giorno non se ne accorge.

### Il radar: resta un'idea, con quel che si è aggiunto oggi

Il committente: «in futuro mi piacerebbe inserire il radar della pioggia, ma dobbiamo analizzare
bene una soluzione»; in planning «solo come idea». Resta dov'è, in «Da decidere: se e quando»,
senza step aperti. La valutazione da cui ripartire è nell'archivio 17
(`docs/planning/17-novembre-19-23.md`, «Il radar: valutato, da decidere»: il valore, le due fonti,
i costi, i passi R1–R3). Quel che il 5 dic 2026 aggiunge:

- **Dal PC del committente l'API della Protezione Civile risponde** (17:47 UTC):
  `radar-api.protezionecivile.it/findLastProductByType` dà 200 per VMI e SRI, con e senza
  l'intestazione `origin` che la documentazione dice obbligatoria; l'ultima immagine è delle
  17:40, vecchia di 7 minuti. L'«Access Denied» del 22 nov era dell'indirizzo del container, come
  supposto: R1 con la fonte ufficiale si può fare da qui.
- **Le tile** (`radar-geowebcache.protezionecivile.it/service/wmts`, capabilities di 248 KB):
  dodici layer (`vmi`, `sri`, `srt1`/`3`/`6`/`12`/`24`, `hrd`, `ir108`, `temperature`, `radardpc`,
  `regioni`), PNG e JPEG, EPSG:4326 e EPSG:900913 (31 livelli dichiarati), un indirizzo REST per
  tile. Nessuna dimensione del tempo è dichiarata, ma il tempo **è rispettato** (sotto): la
  misura del 9 set, «solo l'ultima immagine», non vale più dopo l'aggiornamento di gennaio.
- **La documentazione** (`dpc-radar.readthedocs.io`, letta oggi): l'API è cambiata il 12 gen 2026
  (`findLastProductByType`, e `downloadProduct` che dà un indirizzo S3 valido 900 secondi); per
  seguire le immagini nuove consiglia il websocket (`wss://radar-wss.protezionecivile.it`) e
  sconsiglia di interrogare la REST a ripetizione; oltre a VMI e SRI ci sono i fulmini ogni 10
  minuti (LTG, rete LAMPINET dell'Aeronautica Militare), la probabilità di grandine (POH) e
  l'indice dei rovesci forti (HRD); **nessun prodotto di previsione**; licenza CC BY-SA 4.0,
  «citare la fonte Radar-DPC», le opere derivate sotto la stessa licenza; nessun limite di
  richieste e nessun ritardo di pubblicazione dichiarati.
- **RainViewer**, la fonte della proposta esterna, non lo è per un'app pubblicata: dal 1 gen 2026
  solo uso personale o educativo, zoom massimo 7, una tavolozza sola, niente nowcast.
- **La prima domanda, quando si riprende**: quale radar. L'archivio 17 valuta «piove adesso» sul
  punto (R2) e le prossime due ore (R3), cioè un dato in più nelle frasi che l'app ha già. Una
  **mappa da guardare** è un'altra cosa, quella che VISION §12.5 ha contato il 9 set: un
  componente mappa che Chiaro non ha, una tavolozza non sua, e una mappa di base presa da un
  terzo che riceverebbe la posizione. Il committente non ha detto quale delle tre, e i costi non
  si somigliano.
- **Da verificare allora**: che cosa chiede la CC BY-SA a un'app che mostra una tile ricolorata o
  un numero derivato dal radar; i fulmini come seconda fonte per il temporale, che oggi è solo il
  codice del provider (la REST risponde 404 a `LTG`, `HRD`, `SRT_1` e `AMV` con i nomi della
  documentazione: i nomi veri sono da trovare).

### Il radar misurato dal PC del committente (5 dic 2026, 18:00 UTC circa)

Chiesto dal committente dopo aver saputo che l'API risponde: come potrebbe entrare, le chiamate e
l'integrazione. **Un'analisi, non una decisione**: niente parte senza il suo via. Le misure, con
script di lavoro e in una sera di alta pressione (quasi niente pioggia in Italia):

- **Il valore sul punto senza leggere colori.** `GetFeatureInfo` sul WMTS (`radar:sri`, JSON)
  risponde in 230 byte e 115–160 ms con il numero in mm/h (il campo si chiama `PALETTE_INDEX`):
  **−9999 fuori copertura, 0 coperto e asciutto, il valore dove cade**, e nessuna feature quando
  l'immagine di quell'ora non c'è. Sono le tre risposte che R2 chiedeva di distinguere.
  `radar:srt1` dà allo stesso modo la cumulata dell'ultima ora, `radar:temperature` una
  temperatura interpolata dalle stazioni.
- **Il tempo è rispettato**: `TIME` a passi di 5 minuti dà le immagini passate, sul punto e nelle
  tile, almeno fino a due giorni (a dieci no). Un'ora fuori griglia o futura non dà errore né
  l'ultima immagine: nessuna feature.
- **Il ritardo**: alle 18:01 la REST aveva l'immagine delle 17:50 (scritta alle 17:57), il
  servizio delle tile rispondeva fino alle 17:45. «Adesso» dal radar è 10–16 minuti fa.
- **Le tile**: 1,2–4 KB, la griglia a 1 km si esaurisce verso lo zoom 7, `Cache-Control:
  no-store`, servite dalla cache di GeoWebCache (`HIT`); `GetFeatureInfo` invece è calcolato a
  ogni richiesta. La legenda ha classi senza numeri (Debole, Moderato, Intenso, Forte, Molto
  forte) e un grigio per l'area coperta. WMS libero, WCS e stili non sono esposti.
- **Il GeoTIFF** (`downloadProduct`): 334 KB e non 619, float a 1 km (1200×1400, Mercatore
  trasversa con origine 42° N 12,5° E), LZW, **una riga per strip e richieste parziali
  accettate**: l'indice (12 KB) più le righe che servono (230 byte l'una) invece del file intero.
  L'archivio va indietro **almeno 30 giorni**; l'indirizzo firmato vale 300 secondi.
- **I falsi echi**: dei 3 727 pixel «bagnati» delle 17:50 solo 212 arrivano a 0,1 mm/h; il resto,
  0,005–0,04 mm/h sul Piemonte sotto l'anticiclone, non è pioggia. Una soglia è obbligatoria, e
  va misurata.
- **I radar**: 40 accesi su 50 (spento Linate, fra gli altri); Milano resta coperta dal mosaico.

Che cosa ne segue, come proposta:

- **R1 si può fare in una sera, all'indietro**: 30 giorni di immagini orarie lette per righe sui
  13 aeroporti sono circa 30 MB, contro i METAR che il repo ha già lo strumento per scaricare.
  Non serve raccogliere per settimane. Il cancello: il radar, con la sua soglia e il suo intorno,
  deve battere l'ora del modello su «piove adesso», nel nord e nel resto d'Italia separatamente.
- **La strada delle chiamate**: le tile, non `GetFeatureInfo`, nell'app. Sono in cache sul
  server e condivise fra chi sta nello stesso riquadro (a zoom 7 circa 200 km), e dicono alla
  Protezione Civile un riquadro e non un punto. Una tile per immagine dà il punto e l'intorno;
  costa ricostruire la scala dei colori una volta (con `GetFeatureInfo`, in R1) e una sentinella
  nella sonda. Solo con Oggi aperta e un luogo in Italia, mai nel job condiviso; una richiesta
  per immagine nuova (ogni 5 minuti), con il `TIME` esplicito perché l'età si possa dire; tre
  risposte che tacciono (fuori copertura, nessuna immagine, errore o 403).
- **L'ordine**: R1; poi «piove adesso» nell'hero (R2); poi, sulle stesse tile, **l'immagine del
  radar intorno al luogo** nell'ultima ora, disegnata dall'app sul contorno delle regioni e nei
  suoi colori, senza un componente mappa e senza un terzo; l'estrapolazione delle due ore (R3)
  per ultima, con la sua misura.
- **Prima di R2**: scrivere alla Protezione Civile. Non dichiara limiti, ma sconsiglia di
  interrogare la REST a ripetizione, e un'app pubblicata è un traffico che conviene annunciare.

### R1: quanto dura, e se nell'app comparirebbe l'immagine (committente, 5 dic 2026)

Due domande del committente, per sapere se far partire R1 subito. Le risposte, da tenere:

- **Quanto dura: due o tre ore, di cui meno di una di scaricamento.** È una stima, lo script non
  c'è ancora. Quel che c'è: `tools/measure_against_metar.py` scarica i METAR (Iowa Mesonet) e le
  previsioni passate (`historical-forecast-api`) dei 13 aeroporti italiani, e
  `analyze_against_metar.py` ha già le due fette (pianura padana, resto d'Italia). I file in
  `tools/measurements` finiscono al 25 ott: i 30 giorni del radar vanno scaricati apposta, ma
  solo i 13 italiani, solo `best_match` e solo la precipitazione con la sua probabilità (poche
  decine di chiamate pesate). Quel che è da scrivere: lo scaricamento del radar (720 immagini
  orarie, o 1 440 sui minuti 20 e 50 dei METAR italiani; a una richiesta al secondo fra 25 e 50
  minuti, da 30 MB per righe a 240–480 MB a file interi, che è la strada più semplice), la
  posizione dei 13 punti sulla griglia verificata con `GetFeatureInfo` sulle immagini degli
  ultimi due giorni, e l'analisi (soglia e intorno, POD, falsi allarmi, CSI e HSS contro i METAR
  e contro l'ora del modello, nord e resto separati, metà dei giorni per scegliere la soglia e
  metà per verificarla).
- **Che cosa serve dal committente**: il PC acceso e in rete per quelle ore (l'API risponde dal
  suo indirizzo, non da un container) e i permessi alle richieste. Nient'altro.
- **Che cosa dirà e che cosa no.** I 30 giorni sono dal 5 nov al 4 dic: pioggia stratiforme,
  pioviggine, i falsi echi sotto l'anticiclone. Mancano i temporali estivi, dove ci si aspetta
  che il radar vinca di più sulla cella del modello. Il verdetto vale per la stagione fredda;
  l'estate vuole la sua misura in estate. Il primo numero da stampare è quante ore di pioggia
  ci sono nel campione: se sono poche, la misura lo dice e non conclude.
- **L'archivio è una finestra che scorre**: «almeno 30 giorni», il limite vero è il primo passo
  di R1. Quel che non si scarica in tempo non c'è più. Se l'idea resta viva, una raccolta
  mensile dei soli punti (pochi MB) è quel che tiene misurabile l'estate.
- **Dove farla**: in una chat nuova, con questa sezione come consegna. Può partire anche subito.

**L'immagine del radar nell'app.** Con R1 no (è una misura, nell'app non entra niente) e con R2
nemmeno: R2 è una frase, «Piove adesso», nell'hero. L'immagine è il terzo passo dell'ordine
proposto sopra, ed è quel che un lettore chiama «il radar»:

- **Che cosa sarebbe**: una sezione di Oggi con il riquadro intorno al luogo (200 km circa),
  l'ultima ora in dodici immagini che scorrono, il punto del luogo, i confini presi da quel che
  l'app ha già (`warning_zones_it.json`, i poligoni delle zone della Protezione Civile: da
  verificare che bastino a dare le regioni e la costa), i colori dell'app su una scala a una
  tinta, l'età detta («10 minuti fa») e «Radar-DPC» scritto sotto. Meno di 100 KB per un'ora
  intera (da una a quattro tile per immagine). Solo con la pagina aperta e un luogo in Italia;
  fuori copertura o senza immagini la sezione non si disegna.
- **Non dipende dal cancello di R1, solo dalla sua soglia.** L'immagine non dice «piove da te»:
  mostra quel che il radar ha visto, con la sua età e la sua fonte. Se R1 dicesse che sul punto
  il radar non batte il modello, R2 cade e l'immagine si può fare lo stesso. Le serve però la
  soglia sotto cui un eco non si disegna, o sotto l'alta pressione mostrerebbe il Piemonte
  bagnato (3 727 pixel contro 212).
- **Non è una previsione**: è l'ora passata. Dove va la pioggia è R3.
- **Che cosa costa**: la sezione e la sua regola in DESIGN (la scala, la frase per chi non vede
  l'immagine, che cosa si disegna quando nel riquadro non cade niente), la risposta sulla CC
  BY-SA per un'immagine ricolorata, un'immagine del radar registrata per il README (nessun dato
  inventato). Senza spostamento né zoom: una mappa da trascinare resta il costo contato in
  VISION §12.5.

## Fase 22 — Il radar della Protezione Civile (committente, 5 dic 2026)

Il committente, la sera del 5 dic 2026: il piano «pronto per essere letto da una nuova sessione»,
con il numero della fase e i suoi step; la misura la fa partire lui, da una sessione in cloud, e
se da lì non riesce in locale un altro giorno. Il radar esce quindi da «Da decidere» e diventa la
**Fase 22, quattro step, uno per chat**. Il via c'è **solo per la 22.1**; gli altri aspettano
ciascuno il suo via e il suo cancello.

**Da leggere prima, e basta questo**: le tre sottosezioni sul radar della sezione qui sopra («Il
radar: resta un'idea», «Il radar misurato dal PC del committente», «R1: quanto dura»), che hanno
le misure del 5 dic; e nell'archivio 17 (`docs/planning/17-novembre-19-23.md`, riga 610, «Il
radar: valutato, da decidere») il valore e i rischi. I nomi vecchi: R1 è la 22.1, R2 la 22.2, R3
la 22.4; la 22.3, l'immagine, è nata il 5 dic.

| Step | Che cosa | Parte se |
|---|---|---|
| 22.1 | La misura. Nessuna riga dell'app | via dato il 5 dic 2026 |
| 22.2 | «Piove adesso» nell'hero | la 22.1 passa il cancello; la lettera alla Protezione Civile è partita |
| 22.3 | L'immagine del radar intorno al luogo | la 22.1 ha dato la soglia (il cancello non serve) |
| 22.4 | Le prossime due ore per estrapolazione | la 22.2 è fatta; ha una misura sua. Si può saltare |

### 22.1 — La misura

**La domanda.** Su «sta piovendo adesso, qui?», detto dal METAR, il radar sbaglia meno dell'ora
del modello? **Il cancello** per la 22.2: sì, in pianura padana e nel resto d'Italia
separatamente (prima il nord, poi il resto: la regola deve reggere in entrambi), con la soglia e
l'intorno scelti su metà dei giorni e verificati sull'altra metà. Quel che la misura deve dare
comunque, anche se il cancello non passa: **la soglia** in mm/h sotto cui un eco non è pioggia e
**l'intorno** in km (servono alla 22.3), dove il radar sbaglia (la pioviggine, le valli, i radar
spenti), e quanto indietro va davvero l'archivio.

**Passo 0: da dove si lavora.** Tre richieste, prima di scrivere altro:
`GET https://radar-api.protezionecivile.it/findLastProductByType?type=SRI`, poi un
`downloadProduct` (sotto) e la lettura dei primi byte del file su S3; e una
`GetFeatureInfo` sul servizio delle tile. Il 22 nov 2026 la prima rispondeva **«Access Denied»
(Akamai, 403) a un container cloud**; dal PC del committente, il 5 dic, 200. Se da questa
sessione è 403, **non si aggira**: la sessione scrive lo strumento e l'analisi, scarica i METAR e
il modello, prova lo strumento su quel che risponde, e lo scaricamento del radar diventa **un
comando solo sul PC del committente** (`python tools/measure_radar.py`, meno di un'ora, senza una
sessione); l'analisi poi gira ovunque sul file. Lo si scrive nel resoconto, senza darlo per fatto.

**Lo strumento**: `tools/measure_radar.py`, solo libreria standard come gli altri, con
`--start`, `--end`, `--resume`. Salva **grezzo** in `tools/measurements/radar-<inizio>-<fine>.json.gz`:
per ogni immagine e aeroporto, i valori SRI nel quadrato di 21×21 km intorno al punto (solo i
pixel sopra zero, più quanti sono fuori copertura), così soglie e intorni si riprovano senza
riscaricare. Una richiesta al secondo, un nome di client generico, nessun dato personale.

- **Le chiamate.** `POST https://radar-api.protezionecivile.it/downloadProduct`, corpo JSON
  `{"productType": "SRI", "productDate": <millisecondi dall'epoca, UTC, sui 5 minuti>}`,
  `Content-Type: application/json`: risponde un JSON con `url`, un indirizzo S3 firmato valido
  300 secondi. L'ora dell'ultima immagine è nella risposta di `findLastProductByType?type=SRI`
  (in millisecondi). Un'ora senza immagine non dà `url`: si salta e si conta.
- **Il file**: GeoTIFF di 334 KB, float32, 1200×1400 pixel di 1 km, LZW (il predittore è nel tag
  317), una riga per strip, −9999 dove nessun radar vede, 0 coperto e asciutto, altrimenti mm/h.
  S3 accetta le richieste parziali (`Range`): l'indice sta nei primi 12 KB, una riga pesa circa
  230 byte. A file interi sono 240–480 MB per il mese, ed è la strada più semplice.
- **La griglia**: Mercatore trasversa sull'ellissoide WGS84, origine 42° N 12,5° E, fattore di
  scala 1, falso est e falso nord 0; dai tag 33550 (passo) e 33922 (aggancio: il pixel 0,0 è a
  x −600 000, y 650 000). Pixel = ((x − x₀) / passo, (y₀ − y) / passo). **Da verificare** su
  qualche pixel bagnato degli ultimi due giorni contro `GetFeatureInfo`, che dà lo stesso numero
  (campo `PALETTE_INDEX`): `https://radar-geowebcache.protezionecivile.it/service/wmts?SERVICE=WMTS&REQUEST=GetFeatureInfo&VERSION=1.0.0&LAYER=radar:sri&STYLE=&TILEMATRIXSET=EPSG:900913&TILEMATRIX=EPSG:900913:8&TILEROW=<r>&TILECOL=<c>&FORMAT=image/png&INFOFORMAT=application/json&I=<0-255>&J=<0-255>&TIME=<2026-12-05T17:45:00.000Z>`.
- **Quali immagini**: quelle dell'ora dei METAR (in Italia ai minuti 20 e 50: da leggere dal
  file, non da ricordare), per i 13 aeroporti italiani di `measure_against_metar.py` (i primi
  tredici di `STATIONS`, da Linate a Catania). 30 giorni: 1 440 immagini.
- **Il primo passo dello scaricamento**: quanto indietro va l'archivio (il 5 dic: 30 giorni sì,
  oltre non provato). Si scarica tutto quel che c'è.

**I METAR e il modello**: le funzioni di `tools/measure_against_metar.py` (`metars()` dall'Iowa
Mesonet, `forecasts()` e `probability()` dall'archivio delle previsioni di Open-Meteo), per gli
stessi giorni, solo i 13 italiani, solo `best_match`, solo `precipitation`, `snowfall`, `showers`,
`weather_code` e la probabilità. Sono poche decine di chiamate pesate; da un container l'indirizzo
è condiviso e può rispondere 429: allora dal PC, o dal runner come le altre misure. «Bagnata»
per il modello è la regola del motore (≥ 0,1 mm e ≥ 20%, `docs/STATES.md`). Il quarto d'ora che l'hero
legge oggi: verificare se l'archivio lo conserva; se sì si confronta anche quello, se no lo si
dice.

**L'analisi**: `tools/analyze_radar.py`, sul file grezzo. Nell'ordine: quante osservazioni e
quante con precipitazione (RA, DZ, SN, SH, TS nei fenomeni del METAR), per fetta; se sono poche
**la misura lo dice e non conclude**. Poi, per soglia (da 0,05 a 1 mm/h) e intorno (il pixel, 3,
5, 11, 21 km): POD, falsi allarmi, CSI, HSS del radar e dell'ora del modello, pianura padana
(`PO_VALLEY`) e resto (`ITALY_SOUTH`) come in `analyze_against_metar.py`. E la tabella che
decide il valore della 22.2: le ore in cui radar e modello **non concordano**, e chi aveva
ragione. A parte: la pioviggine (DZ), la neve, gli aeroporti dove il radar è spento o lontano.

**I limiti, da scrivere nel verdetto**: i giorni sono di fine autunno (stratiforme, pioviggine,
falsi echi sotto l'anticiclone), senza temporali estivi: vale per la stagione fredda. L'archivio
scorre: se la fase resta viva, decidere una raccolta mensile dei soli punti perché l'estate
resti misurabile.

**Che cosa chiude lo step**: i due strumenti, il file della misura, una sezione nel registro con
i numeri, il verdetto sul cancello, la soglia e l'intorno. Nessuna riga dell'app, niente in
STATES. Una PR; il committente la fonde.

### 22.2 — «Piove adesso» nell'hero

Solo se la 22.1 passa il cancello. **Prima**: la lettera alla Protezione Civile (la scrive
l'assistente, la manda il committente): che un'app pubblicata leggerà il radar, quale strada
preferiscono, se ci sono limiti, come vogliono la citazione, che cosa chiede la CC BY-SA 4.0 per
un numero derivato.

**Come l'app legge il radar: tre strade, misurate il 5 dic 2026, da scegliere qui** con l'intorno
che la 22.1 avrà trovato e con la risposta alla lettera:

- **Il numero dal servizio delle tile** (`GetFeatureInfo`): un JSON di 230 byte con i mm/h sul
  punto, senza leggere un'immagine. La più semplice. Ma è calcolata a ogni richiesta (non è in
  cache), dice alla Protezione Civile il punto esatto, dà un pixel solo, e non è un'API
  documentata: è una funzione del server delle mappe.
- **La tile PNG** (1,2–4 KB): in cache sul server, la stessa per chi sta nello stesso riquadro
  (200 km a zoom 7), dà il punto e l'intorno, ed è la stessa che serve alla 22.3. Ma è
  un'immagine: i colori vanno riportati ai mm/h (la legenda ha classi senza numeri, la scala si
  ricostruisce una volta con `GetFeatureInfo`) e una tavolozza che cambia senza avviso vuole una
  sentinella.
- **Il GeoTIFF dell'API documentata**: i mm/h veri, a 1 km. Due richieste per immagine, 12 KB
  più le righe che servono, e un lettore TIFF e LZW scritto in Kotlin. La documentazione
  sconsiglia di interrogare la REST a ripetizione.

Il parere del 5 dic: la tile, se l'intorno serve o se la 22.3 si farà; il numero, se basta il
pixel e la Protezione Civile non ha obiezioni.

**Le regole già decise** (sezione sopra, «La strada delle chiamate»): solo con Oggi aperta e un
luogo in Italia, mai nel job condiviso; una richiesta per immagine nuova, con il `TIME` esplicito
perché l'età si possa dire («10 minuti fa»: il radar è indietro di 10–16 minuti); **tre risposte
che tacciono**, fuori copertura, nessuna immagine, errore: l'app fa quel che fa oggi, mai
«asciutto» da un radar che non vede. Il radar è un'aggiunta, mai una dipendenza.

**Che cosa tocca**: una fonte nuova in `:core:data`, il suo ingresso nella regola dell'hero (la
precipitazione viene prima del cielo), il testo della sezione delle due ore quando radar e
modello non concordano (oggi un hero bagnato su quarti asciutti dice «La pioggia smette a
momenti»), la regola in `docs/STATES.md` con la misura della 22.1, «Radar-DPC» nel piede e nella
guida, IT ed EN, e la sentinella: `tools/probe_radar.py` nella sonda mensile, quarta fonte.

### 22.3 — L'immagine del radar intorno al luogo

Com'è descritta nella sezione sopra («L'immagine del radar nell'app»): una sezione di Oggi, il
riquadro di 200 km circa, l'ultima ora in dodici immagini, il punto del luogo, i confini da quel
che l'app ha già, i colori dell'app su una scala a una tinta, l'età e la fonte scritte. Le serve
**la soglia** della 22.1, non il suo cancello: mostra quel che il radar ha visto, non dice «piove
da te». Come per la 21.3, **prima le tavole**: la sezione disegnata sulla pagina vera nei suoi
stati (pioggia vicina, niente nel riquadro, fuori copertura), approvate dal committente prima che
entri una riga. Poi DESIGN (la scala, la frase per chi non vede l'immagine), la risposta sulla
licenza per un'immagine ricolorata, e un'immagine del radar registrata per il README. Senza
spostamento né zoom.

### 22.4 — Le prossime due ore

L'estrapolazione delle immagini passate: la stima del moto e lo spostamento delle celle, sul
telefono, dalle stesse tile o dai GeoTIFF. Solo dopo la 22.2 e con una misura sua, contro la
persistenza e contro i quarti del modello a 30, 60 e 90 minuti: si fa solo se a 30–60 minuti il
vantaggio è largo. È il pezzo grande (archivio 17, «Le prossime due ore dal radar») e si può
saltare senza togliere niente agli altri tre.

## 22.1 — La misura del radar (committente, 5 dic 2026)

Il committente: «Parti con lo step 22.1 della fase 22. Se il sito della Protezione Civile non
risponde fermati e riprovo in una sessione locale un altro giorno». Fatta la sera del 5 dic 2026
in una sessione in cloud, sul ramo `claude/stoic-goldberg-esxt8w`. Nessuna riga dell'app, niente
in STATES.

### Il passo 0: da qui risponde

Le tre richieste del piano, dal container (18:34 UTC): `findLastProductByType?type=SRI` **200**
(l'immagine delle 18:25), `downloadProduct` 200 con l'indirizzo S3 firmato, i primi byte del file
206 (`II*`, un TIFF), `GetFeatureInfo` 200. L'«Access Denied» del 22 nov non si è ripetuto: il
radar si è scaricato da qui, **il comando sul PC del committente non serve**. Open-Meteo invece
da qui risponde 429 («Daily API request limit exceeded», l'indirizzo è condiviso), come il piano
prevedeva: il modello l'ha scaricato un runner (workflow nuovo `Measure radar`, `--add-model`,
come le altre misure). L'Iowa Mesonet risponde da qui.

### Quel che il file e l'archivio sono davvero (misurato, contro il piano)

- **L'archivio va indietro fino all'11 maggio 2026** (la prima immagine fra le 08 e le 10 UTC),
  non 30 giorni: 207 giorni interi, **dal 12 maggio al 4 dicembre**, con l'estate dentro. Il
  piano diceva «si scarica tutto quel che c'è», ed è stato fatto: la misura vale anche per i
  temporali estivi, che il piano dava per mancanti. Se l'11 maggio sia un inizio fisso o una
  finestra di sette mesi che scorre, lo dirà un'altra occhiata fra qualche giorno
  (`measure_radar.py --archive`).
- **Un'immagine che manca** fa rispondere a `downloadProduct` 500, con l'errore di S3 nel corpo
  («HeadObject … Forbidden»), non una risposta senza `url`. Nei 207 giorni non ne manca nessuna:
  9 936 immagini su 9 936.
- **Il predittore non c'è**: il tag 317 manca nei file letti (il piano lo dava presente). Il
  resto come descritto: float32, 1200×1400, LZW, una riga per strip in ordine, l'indice in coda
  (12 KB), −9999 fuori copertura. Il file si legge intero (330 KB, un secondo): la strada più
  semplice, senza le richieste parziali.
- **I METAR italiani sono ai minuti 20 e 50**, metà e metà (letti dal file).
- **Il quarto d'ora l'archivio lo conserva** (`minutely_15`, 19 872 valori per aeroporto, nessuno
  nullo): l'«hero» si è confrontato.

### La griglia: verificata, ma non come il piano diceva

Il piano: `GetFeatureInfo` «dà lo stesso numero» del file. **Non lo dà**: il servizio ricampiona.
Su 144 punti di pioggia il 49% ha il valore del pixel, il resto una media dei vicini (4,5 mm/h con
un bordo asciutto sopra servito come 1,9); né il più vicino né il bilineare lo riproducono. Il
confronto dei valori non sa dire la griglia meglio di un chilometro o due. Lo sa dire un bordo
netto: il confine della copertura, −9999 accanto a 0. Otto tratti dritti, quattro verticali e
quattro orizzontali dalla Sardegna alla Slovenia, attraversati a passi di 0,2 km: il servizio
cambia valore **entro ±0,4 km** da dove cambia il file (in x da −0,4 a +0,4, in y da −0,2 a 0).
La proiezione dai tag (Mercatore trasversa WGS84, origine 42° N 12,5° E, angolo del pixel 0,0 a
x −600 000, y 650 000) è giusta. È la prova di `measure_radar.py --verify`.

### Gli strumenti e i file

- `tools/measure_radar.py`: il radar (libreria standard, lettore TIFF e LZW suo, una richiesta al
  secondo all'API, il client «radar-measure/1»), i METAR, il modello (`--add-model`), l'archivio
  (`--archive`), la griglia (`--verify`), i giorni del ritardo (`--lag-days`). Si ferma e lo dice
  a un 403 di Akamai, senza aggirarlo.
- `tools/analyze_radar.py`: l'analisi, sui file.
- `.github/workflows/measure-radar.yml`: il modello sul runner, per i file che non l'hanno.
- In `tools/measurements`: `radar-2026-05-12-2026-12-04.json.gz` (9,6 MB: per immagine e
  aeroporto i pixel sopra zero del quadrato di 21×21 km e quelli non visti),
  `radar-metar-…` (1,6 MB: METAR, l'ora di `best_match`, la probabilità, il quarto d'ora),
  `radar-lag-…` (le immagini ogni 5 minuti di 16 giorni bagnati, sotto).
- Peso su Open-Meteo, dal runner: per aeroporto l'ora (4 variabili), la probabilità e il quarto
  d'ora su 29,6 settimane, circa 15 chiamate l'una: circa 580 in tutto, una volta.

### Il campione

Osservazioni (METAR ai minuti 20 e 50) e quante con precipitazione alla stazione (DZ, RA, SN, SG,
PL, GR, GS, UP, non VC né RE):

| Fetta | Metà A (sceglie) | Metà B (verifica) |
|---|---|---|
| Pianura padana (7) | 34 566, bagnate 1 812 (5,2%) | 34 166, bagnate 1 893 (5,5%) |
| Resto d'Italia (6) | 29 427, bagnate 697 (2,4%) | 29 043, bagnate 727 (2,5%) |

Abbastanza ovunque (il minimo era 30 per cella). Il radar tace (pixel dell'aeroporto non visto)
il 26% delle volte a Palermo, il 17% a Catania, il 3% a Bari, mai altrove: i radar siciliani spenti
a tratti. La neve: 9 osservazioni, niente da dire. È una misura di pioggia, maggio–dicembre.

### La soglia e l'intorno

Scelti su A, una coppia sola per tutta l'Italia: **0,5 mm/h su un quadrato di 5 km** (CSI 0,51 su
A, 0,46 su B). La griglia è piatta: dal pixel a 5 km e da 0,3 a 0,5 mm/h il CSI su A sta fra 0,49
e 0,51; da 11 km in su scende (21 km: 0,25–0,43). Da sole, la pianura padana sceglierebbe 0,5 mm/h
su 3 km, il resto 0,3 su 5.

**Che cosa è pioggia, sul pixel dell'aeroporto** (la soglia della 22.3). Quante volte la stazione
diceva pioggia, per intensità dell'eco, nella pianura padana / nel resto, immagine dello stesso
minuto:

| Eco (mm/h) | 0 | sotto 0,1 | 0,1–0,3 | 0,3–0,5 | 0,5–1 | 1–2 | 2–5 | oltre 5 |
|---|---|---|---|---|---|---|---|---|
| Pianura padana | 1% | 12–20% | 28–31% | 38% | 59% | 74% | 82% | 89% |
| Resto d'Italia | 1% | 7–17% | 16–20% | 43% | 55% | 59% | 69% | 83% |

Sotto 0,1 mm/h un eco è pioggia a terra una volta su cinque o meno: **0,1 mm/h è la soglia sotto cui
un eco non si disegna** (i 3 727 pixel del Piemonte del 5 dic, 0,005–0,04, restano fuori). Da 0,5
mm/h la pioggia è più probabile del contrario: è la soglia di «piove adesso».

### Il ritardo: la premessa non ha retto

Il piano: l'immagine dello stesso minuto del METAR è la stima ottimista, quella di mezz'ora prima
la pessimista, l'app (10–16 minuti) in mezzo. **È il contrario**: l'immagine di mezz'ora prima va
meglio. CSI del radar (0,5 mm/h, 5 km) con l'immagine di N minuti prima del METAR, tutti i giorni:

| | modello | 30 dopo | stesso minuto | 30 prima | 60 prima | 90 prima |
|---|---|---|---|---|---|---|
| Pianura padana, estate | 0,33 | 0,33 | 0,48 | **0,52** | 0,37 | 0,27 |
| Pianura padana, autunno | **0,59** | 0,46 | 0,54 | 0,57 | 0,51 | 0,46 |
| Resto d'Italia, estate | 0,15 | 0,16 | 0,35 | **0,43** | 0,23 | 0,14 |
| Resto d'Italia, autunno | 0,29 | 0,32 | 0,44 | **0,50** | 0,39 | 0,31 |

Il picco sta fra lo stesso minuto e mezz'ora prima. Il radar vede la pioggia in quota, e
probabilmente la vede prima che la stazione la dica a terra. Per l'app è una buona notizia:
**l'età dell'immagine che vedrebbe (10–16 minuti) non è un costo, è vicina al picco**. Dove sta
il picco, ogni 5 minuti: sotto, «Il ritardo ogni 5 minuti».

### Il ritardo ogni 5 minuti

Sedici giorni bagnati, scelti dai METAR e non dal radar né dal modello: quattro per ciascuna di
pianura padana e resto d'Italia, d'estate e d'autunno (14, 15, 16 maggio, 2 giugno, 21 agosto, 9,
10 e 25 settembre, 9, 10 e 20 ottobre, 2, 12, 22, 25 e 26 novembre); ogni immagine, 4 607 (ne
manca una, 25 nov 15:05). CSI del radar (0,5 mm/h, 5 km) con l'immagine di N minuti prima del
METAR, e il modello sulle stesse osservazioni:

| | bagnate | modello | stesso minuto | 10 prima | 15 prima | 25 prima | 60 prima | picco |
|---|---|---|---|---|---|---|---|---|
| Pianura padana, estate | 547 | 0,47 | 0,62 | 0,66 | 0,68 | **0,70** | 0,50 | 25 min |
| Pianura padana, autunno | 916 | **0,80** | 0,71 | 0,73 | 0,74 | 0,74 | 0,71 | 15–35 min |
| Resto d'Italia, estate | 118 | 0,25 | 0,45 | 0,52 | 0,49 | 0,52 | 0,29 | 10–25 min |
| Resto d'Italia, autunno | 390 | 0,41 | 0,50 | **0,57** | **0,57** | 0,54 | 0,44 | 10–15 min |
| Tutta Italia | 1 971 | 0,55 | 0,62 | 0,66 | **0,67** | 0,67 | 0,56 | 15–25 min |

**Il picco sta fra 10 e 25 minuti prima del METAR**, e l'età che l'app vedrebbe (10–16 minuti) ci
cade dentro. D'estate la curva è una punta (un temporale passa), d'autunno un altopiano (la pioggia
stratiforme dura ore). La pianura padana d'autunno resta del modello anche al picco (0,80 contro
0,74): sono giorni di pioggia lunga e diffusa, che il modello prende bene e il radar a 0,5 mm/h
perde dove è debole.

### Il cancello

**Secondo la regola scritta: non passa.** Sulla metà B, con l'immagine dello stesso minuto, nella
pianura padana il radar pareggia l'ora del modello (CSI 0,48 e 0,48, HSS 0,63 e 0,63: il margine
di 0,02 non c'è); nel resto d'Italia vince largo (0,41 contro 0,23, HSS 0,57 contro 0,36). La
regola chiedeva entrambe le fette e entrambe le immagini.

**All'età che l'app vedrebbe, passa** (la premessa della regola era sbagliata, ed è scritta qui
perché il committente decida, non per cambiare il cancello dopo averlo visto): con l'immagine di
mezz'ora prima, metà B, pianura padana radar 0,52 contro 0,48 (HSS 0,66 contro 0,63), resto 0,47
contro 0,23 (0,63 contro 0,36). Sui sedici giorni, con l'immagine di 10 e di 15 minuti prima, il cancello
passa nelle due fette: pianura padana radar 0,70 e 0,72 contro 0,64 (HSS 0,76 e 0,77 contro 0,70),
resto 0,56 e 0,55 contro 0,37 (0,67 contro 0,46). Sono giorni scelti bagnati, e dicono il ritardo,
non la stagione: il verdetto sull'anno resta quello di mezz'ora prima sui 207 giorni.

L'«hero» com'è oggi (il quarto d'ora dove il modello lo calcola) va peggio dell'ora nella pianura
padana (CSI 0,43 contro 0,48: prende meno, 49% contro 61%) e coincide con l'ora nel resto, dove i
quarti sono l'ora divisa in quattro. Il radar lo batte in entrambe le fette a ogni ritardo.

### Dove non concordano, e la stagione

Tutti i giorni, immagine dello stesso minuto:

| | radar bagnato, modello asciutto | pioveva | radar asciutto, modello bagnato | pioveva |
|---|---|---|---|---|
| Pianura padana | 1 873 | 40% | 1 230 | 35% |
| Resto d'Italia | 778 | 43% | 1 565 | 14% |

Nel resto d'Italia il radar asciutto contro un modello bagnato ha ragione 86 volte su 100: il
modello lì inventa la pioggia (FAR 70%, il radar 46%). Nella pianura padana i disaccordi sono una
moneta.

**La stagione divide la pianura padana**: d'estate il radar vince largo (CSI 0,48 contro 0,33,
prende l'81% contro il 53%), **d'autunno vince il modello** (0,59 contro 0,54 allo stesso minuto,
0,57 a mezz'ora): la pioggia stratiforme e la pioviggine, che il radar a 0,5 mm/h perde. Il
resto d'Italia va al radar in entrambe (estate 0,35 contro 0,15, autunno 0,44 contro 0,29).
Insieme, per la 22.2 (non è una regola, è materiale): «bagnato se l'uno o l'altro» è il migliore
solo nella pianura padana d'autunno (0,61, mezz'ora 0,62); ovunque altrove il radar da solo batte
sia l'«uno o l'altro» sia l'«entrambi».

### A parte

- **La pioviggine** (DZ sola, 602 osservazioni): il radar ne prende il 31%, il modello il 40%. È
  il punto debole del radar, ed è la stessa ragione dell'autunno padano.
- **I temporali** (TS, 481): il radar ne prende il 92%, il modello il 54%.
- **Gli aeroporti**: il radar vince a Malpensa (0,60 contro 0,43), Bergamo, Bologna, Venezia, Roma (0,45
  contro 0,30), Napoli (0,46 contro 0,25), Bari, Cagliari, Catania; pareggia a Verona; perde a
  Linate (0,50 contro 0,52) e a Torino (0,45 contro 0,52, FAR 46%); a Palermo pareggia 0,19 con il
  radar muto il 26% delle volte e un POD del 24% quando parla: il radar che copre Punta Raisi è
  lontano o spento.

### I limiti

- Maggio–dicembre: l'inverno vero non c'è (9 osservazioni di neve). La neve va misurata d'inverno.
- 13 aeroporti, quasi tutti in pianura o sulla costa: le valli e la montagna non sono misurate.
- Il METAR dice la pioggia a un punto ogni mezz'ora; il radar a 1 km ogni 5 minuti. La soglia e
  l'intorno sono quelli che meglio prevedono un osservatore a terra, non la verità del radar.
- L'archivio forse scorre: se l'11 maggio sparisce, quel che non è nel file non si rifà.
  Il file grezzo è nel repo, e le soglie si riprovano senza riscaricare.

### Che cosa ne segue

- **Per la 22.2**: il cancello come scritto non passa (il nord pareggia allo stesso minuto); all'età
  dell'app passa nelle due fette. Decide il committente. Se parte, la regola dovrà tenere conto
  della pianura padana d'autunno, dove il radar da solo perde contro il modello: o il radar con il
  modello («l'uno o l'altro» là), o il radar solo dove e quando vince. È la 22.2 a sceglierlo, con
  una misura sua su questi file.
- **Per la 22.3**: la soglia c'è, **0,1 mm/h** per disegnare; **5 km** è l'intorno in cui il radar
  dice meglio la pioggia di un punto.
- **La raccolta mensile** per tenere misurabile l'estate non serve per ora: l'archivio ha sette
  mesi. Serve se si scopre che scorre.
