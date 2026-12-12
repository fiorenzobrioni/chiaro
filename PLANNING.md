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

- [ ] **Il crash nativo dei test di debug: la causa** (qui sotto, «La CI che cade e passa al
  rilancio», 10 dic 2026). Dal 10 dic 2026 un crash rilanciato lascia la run verde con un avviso e
  il rapporto della JVM tra gli artefatti (`jvm-crash-reports`). Al primo che arriva: leggere lo
  stack nativo in `hs_err_pid*.log` e decidere la correzione alla radice (Robolectric, o la forma
  di `NotificationFitRenderTest`); guardare anche se il crash è nel task del test di resa o in
  quello degli altri, che è quel che l'averlo messo a parte deve dire.

- [x] **L'APK di release dopo l'ambiente di compilazione nuovo, sul telefono** (qui sotto,
  «L'ambiente di compilazione al livello del giorno», 10 dic 2026): l'APK di release della run di
  `main`, installato prima di un tag. Le pagine si aprono e scorrono, i widget si ridisegnano, la
  notifica del mattino arriva, niente di quel che era salvato è perso. Quel che si cerca è un
  crash che ha solo la build minificata (R8 è quello di AGP 9.5; l'ultimo, di settembre, era una
  risorsa Java caricata per nome). Dal passo 2 (targetSdk 37, dieci mesi di Compose, Material 3
  1.5.0): un componente Material che ha cambiato aspetto; le tre fonti che rispondono (previsione,
  bollettino, livelli dell'Aeronautica); la card più grande sul tablet, in verticale e in
  orizzontale, che si ridisegna (il limite di memoria dei widget di Android 17).
  Fatto dal committente l'11 dic 2026 con l'APK di release di `main` dopo le PR da #218 a #221,
  OkHttp 5 compreso (qui sotto, «Le prove sul telefono dopo il controllo»). Quel che chiede un
  telefono con Android 17 passa alla casella qui sotto.

- [ ] **Una notifica coi caratteri grandi, su un telefono con Android 17 o un Pixel** (qui sotto,
  «Dopo l'ambiente nuovo», 10 dic 2026): il riepilogo del mattino espanso coi caratteri a 1,15 e
  a 1,3, nessuna riga che finisce coi puntini. Il modello ridisegnato dà al testo 20 dp in meno;
  il calcolo è corretto sull'immagine di Android 17, non visto su un telefono. Sullo stesso
  telefono, dalla casella chiusa qui sopra: la card più grande che si ridisegna (il limite di
  memoria dei widget di Android 17).

- [x] **I test sull'immagine di Android 17, da decidere** (qui sotto, «Dopo l'ambiente nuovo»,
  10 dic 2026): oggi girano su quella di Android 16 (`sdk=36`), le notifiche su tutte e due. Per
  spostarli: la soglia di `TonightStageTest` (il palco al 59,9% della tela dove il test chiede
  più del 60) e le schermate del README ridisegnate, 14 su 16 diverse di qualche pixel nel
  testo. Prima, se si può, uno sguardo a un telefono con Android 17: il verdetto di stanotte è
  più alto di 4 dp come sull'immagine, o no.
  Deciso dal committente l'11 dic 2026: i test passano all'immagine di Android 17 (qui sotto,
  «I test sull'immagine di Android 17»).

- [ ] **La notifica del README sul modello di Android 17** (qui sotto, «I test sull'immagine di
  Android 17», 11 dic 2026): `notification-summary.png` resta disegnata sull'immagine di Android
  16, perché un test applica il modello di Android 17 senza la tendina che lo colora e la
  linguetta per aprire la notifica esce con la freccia del suo stesso colore. Da ridisegnare
  quando l'immagine la disegna come un telefono, o da lasciare: lo dice uno sguardo alla
  tendina di un Pixel con Android 17.

- [x] **Le deprecazioni di Material 3 1.5 che cambiano qualcosa, da proporre con le immagini** (qui
  sotto, «WorkManager 2.12 e la pulizia», 10 dic 2026): `ListItem` in 12 punti (Avvisi, Luoghi,
  Cielo, la guida), la cui forma nuova è il disegno di Material 3 Expressive e non la riga di
  oggi; i tre fogli che si aprono a metà (`ChiaroSheet`, l'evento del cielo, l'arcobaleno), dove
  lo stato nuovo tiene sempre la sosta a metà; lo scorrimento che toglie un luogo, che col
  nuovo `onDismiss` toglie la riga dopo l'animazione e non prima. Ognuna con le immagini prima
  e dopo da un runner; il committente decide.
  Deciso dal committente l'11 dic 2026: si fanno, con le immagini (qui sotto, «Material 3 1.5:
  le righe, i fogli a metà, lo scorrimento»). Due cose scritte qui erano imprecise e sono
  corrette là: la riga nuova non è un altro disegno, e la sosta a metà non cambia quel che si
  vede.

- [ ] **Le righe e lo scorrimento dopo Material 3 1.5, sul telefono** (qui sotto, «Material 3
  1.5: le righe, i fogli a metà, lo scorrimento», 11 dic 2026). Nei luoghi: scorrere via un
  luogo salvato (la riga esce tutta, poi sparisce), «Annulla» (torna al suo posto, ferma), e di
  nuovo via; la croce di una ricerca recente toccata sul bordo; la riga premuta e scorsa a
  metà, che non mostra angoli. I tre fogli che si aprono a metà (un evento del cielo dal
  catalogo, l'arcobaleno, «Cosa guardare» di un avviso): si aprono dove si aprivano e
  salgono interi col dito.

- [x] **Il campo del messaggio di un avviso, sul telefono, prima del merge** (qui sotto, «Il campo
  dei segnaposto sul campo con lo stato», 10 dic 2026; la PR è una bozza per questo). Con la
  tastiera di tutti i giorni, in un avviso con due valori nel messaggio: scrivere prima, dopo e
  tra due chip, con le parole suggerite e con lo scorrimento sui tasti; cancellare un chip col
  tasto della tastiera (deve andarsene intero); toccare un chip (il cursore va a un suo bordo);
  doppio tocco e pressione lunga su un chip e sul testo (la selezione prende il chip intero, il
  menu Taglia/Copia/Incolla funziona); «Aggiungi un valore» col cursore in mezzo al testo;
  chiudere e riaprire l'avviso (il messaggio salvato è quello scritto); ruotare il telefono a
  metà scrittura. Con TalkBack, se c'è tempo: il campo legge le parole e non gli identificativi.
  Fatto dal committente l'11 dic 2026 con l'APK di debug della run della PR, che da quel giorno
  non è più una bozza (qui sotto, «Le prove sul telefono dopo il controllo»). Della lettura con
  TalkBack non ha detto: è della casella «Le prove con TalkBack, sul telefono».
- [x] **Le icone di Chiaro sul telefono: la prova** (qui sotto, «Le icone di Chiaro, la prova: le
  28 condizioni», 11 dic 2026). Fatto dal committente l'11 dic 2026 con l'APK di debug della
  run della PR: «le icone vanno benissimo», e la famiglia si adotta tutta (qui sotto, «Le icone
  di Chiaro: tutta la famiglia»). I punti (3), (4) e (5) di allora passano alla casella che
  segue.
- [ ] **Tutta la famiglia sul telefono** (qui sotto, «Le icone di Chiaro: tutta la famiglia»,
  11 dic 2026). Con l'APK di debug della run della PR, nei due temi: **(1)** le misure negli
  avvisi e nel giorno aperto (vento, neve, gelo, freddo, temporale possibile); **(2)** la
  pagina Cielo, le righe e la guida degli eventi: le fasi della luna (il disco è piccolo quanto
  il sole, 26 unità su 64), la meteora, l'ora blu col suo arco tratteggiato, la luce zodiacale
  che è un bagliore senza contorno; **(3)** i tre disegni delle piante dei pollini e l'UV col
  numero, che la tavola non aveva; **(4)** la barra in basso con la luna della famiglia;
  **(5)** i segni possibili al 60% e il sole sulla scheda dei widget a mezzogiorno, rimasti
  dalla prova. Dal passo che ha tolto la famiglia di prima (qui sotto, «Le icone di Chiaro: la
  famiglia di prima esce dal repo»): **(6)** sulla card Cielo a mezzogiorno il sole misura
  2,62:1 dove quello di prima teneva 3:1, e i toni pieni di goccia, fulmine e nuvola del
  temporale sono sotto: se si legge; **(7)** «A colpo d'occhio» di una riga, le cui misure
  erano tarate sui margini dei disegni di prima: le gocce sotto il piede delle cifre, il sole
  di un rovescio sopra la testa, la nuvola rispetto al bordo delle parole; **(8)** le
  impostazioni senza «Icone meteo» e «Icone animate», e quelle di un widget senza lo stile
  delle icone. Dalla revisione delle dimensioni (qui sotto, «Le icone di Chiaro: la revisione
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
  griglia e del sole dell'icona (qui sotto, «I segni della famiglia nella griglia dei dettagli»
  e «Il sole dell'icona dell'app nella luce della famiglia»): **(13)** la griglia dei dettagli
  di Oggi nei due temi e nei due abiti: i dieci segni a colori accanto alle etichette, se
  qualcuno grida o sparisce, e sulla tessera in evidenza (azzurra o ambra) la nuvola, la
  nebbia e il sole, i cui contorni misurano lì 2,6:1; le due tessere della guida; **(14)**
  l'icona dell'app sul launcher col sole nell'alone, accanto alle altre icone e alle misure
  piccole (cartella, ricerca, impostazioni), e che l'icona a tema e quella della barra di stato
  sono rimaste coi raggi.
- [x] **La famiglia di prima esce dal repo, e le due impostazioni con lei** (qui sotto, «Le
  icone di Chiaro: tutta la famiglia», «Cosa resta»). Deciso dal committente l'11 dic 2026,
  «Sì, togli tutto», e fatto lo stesso giorno nella stessa PR (qui sotto, «Le icone di Chiaro:
  la famiglia di prima esce dal repo»).
- [x] **Il cielo fermo mentre la pagina scorre: tenerlo o toglierlo** (qui sotto, «Le icone di
  Chiaro: la famiglia di prima esce dal repo», «Il fermo durante lo scorrimento», 11 dic 2026).
  Il fermo delle icone è uscito con le icone animate; lo stesso segnale ferma ancora il cielo
  disegnato mentre la lista, il pager o una striscia delle ore scorrono (DESIGN §3.5).
  **Resta**: deciso dal committente l'11 dic 2026 (qui sotto, «Il cielo resta fermo mentre la
  pagina scorre»).
- [x] **«A colpo d'occhio» di una riga (4×1), il layout, e la sua anteprima nel selettore**
  (qui sotto, «I segni della famiglia nella griglia dei dettagli», «Cosa resta», 11 dic 2026).
  Chiesto dal committente lo stesso giorno, scelto su quattro bozzetti («Variante 4») e fatto
  nella stessa PR, anteprima compresa (qui sotto, «"A colpo d'occhio" di una riga: il disegno
  alto quanto la riga»).
- [ ] **«A colpo d'occhio» di una riga col disegno alto quanto la riga, sul telefono** (qui
  sotto, «"A colpo d'occhio" di una riga: il disegno alto quanto la riga», 11 dic 2026). Il
  layout è stato scelto su un bozzetto e misurato dai test su un'immagine, mai visto su un
  launcher. Da guardare: **(1)** il suo 4×1 (398 × 96 dp): il disegno da 68 dp tra i due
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
- [ ] **«Gelo stamattina», sul telefono e dal vivo** (qui sotto, «Gelo stamattina: il mattino che
  gela non tace più», 12 dic 2026). Un mattino con l'aria sotto zero nell'ora in corso: sull'hero
  «Gelo stamattina, …» con il cambio del cielo, o la prossima pioggia, o la massima; sulle card
  «Quasi sereno, gelo stamattina»; sulla «Finestra» con il meteo dell'ora «Gelo stamattina»; il
  riassunto del mattino che apre con il gelo. Quando l'aria torna sopra zero col suolo ancora
  gelato, «Brina stamattina»; dopo l'ultima ora gelata (alle 10:00 al più) la frase di prima. Un
  mattino di brina di un cielo solo con la pioggia nei giorni dopo: «Brina stamattina, prossima
  pioggia …». Il pomeriggio sotto zero resta al numero.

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

Riletto il 10 dic 2026, all'archivio 21 (il registro aveva passato le 1 000 righe): le caselle nate dal 7 dic 2026 rimandano all'archivio 21 (`docs/planning/21-dicembre-7-10.md`); nessuna fase è attiva; le prove sul telefono fino all'8 dic 2026 sono state segnate fatte dal committente il 9 dic 2026; restano aperte le prove sul telefono del 10 dic 2026 (il gelo dell'ora dopo l'alba e la sera che non tace; le parole del gelo, la brina del mattino e sulle card), «Aggiornato…» con il testo grande su un 4×1 basso e le prove con TalkBack, le prove dal vivo delle fasi passate (la nebbia dei due modelli, l'hero nelle ore da 0,1 mm, «Velato», la brina, i rovesci possibili, e la prossima estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre modelli), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 7 dic 2026, all'archivio 20 (il registro aveva passato le 1 000 righe): le caselle nate dal 4 dic 2026 rimandano all'archivio 20 (`docs/planning/20-dicembre-4-7.md`); la Fase 21 non si fa, e al suo posto sono entrate la frase sulla riga di oggi e la riga della sera dell'hero, con la loro prova sul telefono; nessuna fase è attiva; restano aperte le prove sul telefono del 20.6 (con le card dei pericoli), del cielo dei widget, delle notifiche che vanno a capo e quelle più vecchie (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), le prove dal vivo delle fasi passate (la nebbia dei due modelli, l'hero nelle ore da 0,1 mm, «Velato», la brina, i rovesci possibili, e la prossima estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre modelli), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 4 dic 2026, all'archivio 19, a Fase 20 chiusa (il registro aveva passato le 1 000 righe): le caselle nate dal 2 dic 2026 rimandano all'archivio 19 (`docs/planning/19-dicembre-2-4.md`), dove sta anche la descrizione degli step della Fase 21, pianificata e non iniziata; nessuna fase è attiva; restano aperte la prova sul telefono del 20.6, una prova sul telefono più vecchia (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), le prove dal vivo delle fasi passate (la nebbia dei due modelli, l'hero nelle ore da 0,1 mm, «Velato», la brina, e la prossima estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre modelli), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 2 dic 2026, all'archivio 18, a Fase 19 chiusa (il registro aveva passato le 1 000 righe): le caselle nate dal 23 nov 2026 rimandano all'archivio 18 (`docs/planning/18-novembre-23-dicembre-2.md`); nessuna fase è attiva; restano aperte una prova sul telefono (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), le prove dal vivo delle fasi passate (la nebbia dei due modelli dopo il 30 novembre, l'hero nelle ore da 0,1 mm, «Velato», e la prossima estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre modelli d'estate) e una della Fase 19 (la brina, dal vivo, quest'inverno), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 23 nov 2026, all'archivio 17, a Fase 18 chiusa (il registro aveva passato le 1 000 righe): le caselle nate dal 19 nov 2026 rimandano all'archivio 17 (`docs/planning/17-novembre-19-23.md`); nessuna fase è attiva; restano aperte due prove sul telefono (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), le prove dal vivo delle fasi passate (la nebbia dei due modelli dopo il 30 novembre, l'hero nelle ore da 0,1 mm, «Velato», e la prossima estate il temporale senza la soglia, il temporale possibile e i rovesci) e una della Fase 18 (il cielo dei tre modelli d'estate e nella nebbia), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 19 nov 2026, all'archivio 16, a Fase 17 chiusa (il registro aveva passato le 1 000 righe): le caselle nate dal 17 nov 2026 rimandano all'archivio 16 (`docs/planning/16-novembre-17-19.md`); nessuna fase è attiva; restano aperte due prove sul telefono (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), sei prove dal vivo (la nebbia dei due modelli dopo il 30 novembre, l'hero nelle ore da 0,1 mm, «Velato», e la prossima estate il temporale senza la soglia, il temporale possibile e i rovesci) e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia, e il temporale dedotto dalla CAPE ne è uscito, fatto. Riletto il 17 nov 2026, all'archivio 15, dopo il merge della review del motore (PR #181): le caselle nate dal 16 nov 2026 rimandano all'archivio 15 (`docs/planning/15-novembre-16-17.md`); nessuna fase è attiva; restano aperte una prova sul telefono (l'icona di «A colpo d'occhio» più dentro), tre prove dal vivo (la nebbia dei due modelli dopo il 30 novembre, l'hero nelle ore da 0,1 mm, il temporale senza la soglia la prossima estate), il cielo d'inverno contro il satellite, che aspetta febbraio 2027, e «Velato», misurato e rimandato a una sessione sua, con il passo scritto nell'archivio 15; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge, gli avvisi ufficiali fuori dall'Italia e, dal 17 nov 2026, il temporale dedotto dalla CAPE. Riletto il 16 nov 2026, all'archivio 14, a registro chiuso: le caselle nate dal 12 nov 2026 rimandano all'archivio 14 (`docs/planning/14-novembre-12-16.md`); la Fase 16 e la Fase 14 sono chiuse e nessuna fase è attiva; restano aperte una prova sul telefono (quel che cade nell'hero del Cielo) e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia, che non sono lavoro finché il committente non lo dice. Riletto il 12 nov 2026, all'archivio 13, all'inizio del 16.11: le caselle nate dal 12 nov 2026 rimandano all'archivio 13 (`docs/planning/13-novembre-12.md`), la descrizione degli step della Fase 16 resta nell'archivio 11 (16.11 aperto: «Fase 16», «Gli step»); restano aperte le prove sul telefono (la revisione di Oggi, l'hero, 16.8, 16.9, e 16.10 che decide se «Punta il telefono» si tiene), il peso della cifra da confermare, la trasmissione di Gadgetbridge decisa e da fare, 14.12 in attesa e il cielo d'inverno contro il satellite; due proposte non decise, la nebbia, il temporale e la meteora nella finestra e nell'hero del Cielo, e il fuso della macchina nelle immagini dei widget del README. Riletto il 12 nov 2026, all'archivio 12, all'inizio del 16.8: le caselle nate dal 10 nov 2026 rimandano all'archivio 12 (`docs/planning/12-novembre-10-11.md`), la descrizione degli step della Fase 16 resta nell'archivio 11 (16.8–16.11 aperti: «Fase 16», «Gli step»); restano aperte le prove sul telefono (la revisione di Oggi, l'hero, le due caselle del 16.4, 16.5, 16.6, 16.7, la notte bianca), il peso della cifra e «Costellazioni» accesa da confermare, la trasmissione di Gadgetbridge decisa e da fare, 14.12 in attesa e il cielo d'inverno contro il satellite; due proposte non decise, la nebbia, il temporale e la meteora nella finestra e nell'hero del Cielo, e il fuso della macchina nelle immagini dei widget del README. Riletto il 10 nov 2026, all'archivio 11, all'inizio del 16.3: le caselle nate dal 2 nov 2026 rimandano all'archivio 11 (`docs/planning/11-novembre-2-10.md`), dove sta anche la descrizione degli step della Fase 16 (16.3–16.11 aperti: «Fase 16», «Gli step»); restano aperte le prove sul telefono (la revisione di Oggi, l'hero, 16.1, 16.2), il peso della cifra da confermare, la trasmissione di Gadgetbridge decisa e da fare, 14.12 in attesa e il cielo d'inverno contro il satellite; una proposta non decisa, la nebbia, il temporale e la meteora nella finestra e nell'hero del Cielo. Riletto il 2 nov 2026, all'archivio 10, con la 2.0.0: le caselle chiuse dal 29 ott 2026 (15.13, 15.14) rimandano all'archivio 10 (`docs/planning/10-verso-2.0.0.md`); restano aperte 14.12, in attesa, e il cielo d'inverno contro il satellite, che aspetta dicembre; nessuna proposta non decisa. Riletto il 29 ott 2026, dopo la rilettura della Fase 15: aperte 15.13 e 15.14, la coda; e come prima 14.12, in attesa, e il cielo d'inverno contro il satellite, che aspetta dicembre; nessuna proposta non decisa. Riletto il 29 ott 2026, all'archivio 09: le caselle della Fase 15 sono tutte chiuse (in `docs/planning/09-ottobre-28-29.md`), restano aperte 14.12, in attesa, e il cielo d'inverno contro il satellite, che aspetta dicembre; nessuna proposta non decisa. Riletto il 28 ott 2026, all'archivio 08, lo stesso giorno dell'apertura della Fase 15: le caselle sopra sono della Fase 14 (14.12 in attesa) e della Fase 15 (in `docs/planning/08-ottobre-27-28.md`), nessuna proposta non decisa. Riletto il 27 ott 2026, all'archivio 07: le caselle della Fase 14, nessuna proposta non decisa. Fino al 26 ott 2026 nessuna casella aperta (riletto il 22 ott 2026, all'archivio 06):
le ultime chiuse quel giorno stanno in `docs/planning/06-ottobre-20-22.md`, «Cielo: la finestra
reale nella card Stanotte», «Il widget «Momenti del cielo» va via», «Le notifiche: ogni riga nella
forma che sta in una riga», «Il widget «Le prossime ore» va via».

---

## Registro dal 10 dic 2026, dopo l'archivio 21

## La CI che cade e passa al rilancio (committente, 10 dic 2026)

**La richiesta.** «In questi 5 repo capita ogni tanto che la CI generi questo errore ma che se
riavvio tutto termina con successo […] Vorrei risolverlo una volta per tutte.» I cinque repo sono
quelli della famiglia; qui sta la parte di Chiaro. Il via dopo il resoconto: «procedi prima
allora con i punti 1-3. Poi pusha tutto e prepara le PR».

**Quel che c'era.** Letti i log delle run rilanciate e poi verdi (5 qui dal 29 ott 2026) e delle
rosse rimaste tali da metà novembre. Tre cause, non una:

- **Il crash nativo della JVM dei test** (SIGSEGV dentro `libc`, uscita 134, nessun test
  fallito): nove volte dal 29 ott al 9 dic 2026, sempre in `:app:testDebugUnitTest` e mai nei
  test di release, che non hanno `NotificationFitRenderTest`. Nei tre report letti (29 ott, due
  del 7 dic) la JVM muore subito dopo quella classe. 4 run su 284 fino al 5 dic, 5 su 56 dal
  6 dic, quando la classe ha preso le larghezze da tablet. **La causa non è nota**: il rapporto
  della JVM (`hs_err_pid*.log`) non era tra gli artefatti, e l'indirizzo dentro `libc` cambia da
  una run all'altra.
- **Maven Central che risponde 429** allo scaricamento dell'immagine Android di Robolectric (una
  run rilanciata il 27 nov, due rosse il 20 e il 22 nov sullo stesso scaricamento). Dal mirror
  del 1 dic 2026 (archivio 18, «La CI passa dal mirror di Google») non è più capitato, in dieci
  giorni; ma l'immagine si scaricava a ogni run, perché Robolectric la mette in `~/.m2`, fuori
  dalla cache di Gradle.
- **`PlacesViewModelTest`** rosso due volte (12 nov e 5 dic 2026) su `Dispatchers.resetMain()`:
  il lavoro del view model torna su Main dai thread degli store mentre il test lo sta togliendo.

**Quel che cambia.**

- **L'immagine di Robolectric resta tra una run e l'altra** (`actions/cache`, nei tre workflow
  che lanciano i test). La copia ha per nome l'elenco delle immagini che contiene: se ne scrive
  una nuova solo quando i test ne hanno chiesta una che mancava, e solo dopo test passati. Un
  ramo legge la sua o quella di `main`. Senza copia si scarica come prima, dal mirror: la cache
  toglie quasi tutti gli scaricamenti, il mirror resta sotto.
- **`NotificationFitRenderTest` in una JVM sua** (`:app:testDebugRenderUnitTest`, in
  `app/build.gradle.kts`; `./gradlew test` lo lancia con gli altri). Un crash costa quella classe
  e non la suite, e le altre classi non dividono più la JVM con quel che lascia.
- **Il rilancio lo fa la CI, uno solo e solo per il crash** (`tools/retry_on_jvm_crash.sh`): se la
  JVM ha lasciato il suo rapporto e nessun test è fallito, il comando gira una seconda volta. Un
  test fallito non si rilancia mai. La run lo dice (un avviso, il riepilogo), e i rapporti della
  JVM si caricano sempre, anche a run verde. Provato a secco con un comando finto nei sei casi
  (passa; fallisce senza crash; crash e poi passa; crash con un test fallito; crash due volte;
  crash con un errore di test).
- **I tre test dei view model su thread veri** (`PlacesViewModelTest`, `AlertsViewModelTest`,
  `TodayViewModelPushTest`, che hanno la stessa chiusura) fermano il lavoro dei view model e lo
  aspettano prima di togliere Main (`ui/ViewModelWork.kt`).

**Deviazioni da quel che era stato detto.** Il rilancio non è «di quel solo passo» ma del
comando dei test intero: Gradle non rifà i task già riusciti, quindi rigira solo quello caduto.
E i tre test sono corretti aspettando il lavoro, non con il tempo virtuale: girano su thread
veri (DataStore, Room), dove un orologio finto non c'è.

**Non provato in locale.** Su richiesta del committente («non eseguire compilazioni qui […] le
proviamo direttamente su CI»), niente di questo è stato compilato sul suo PC: la prova è la run
della PR. Da guardare lì: il task `:app:testDebugRenderUnitTest` che parte con `./gradlew test`
e trova la sua classe, la copia delle immagini scritta e ripresa alla run dopo.

**La run della PR (#214, 10 dic 2026).** Verde. `:app:testDebugRenderUnitTest` è partito con
`./gradlew test`, dopo la suite di debug, e ha trovato la sua classe (un filtro che non trova
niente fa fallire il task). La copia delle immagini è stata scritta (190 MB); il giro intero,
scritta e poi ripresa dalla run dopo senza riscriverla, si è visto lo stesso giorno sulla PR di
Tetto, che ha gli stessi passi. Il workflow delle schermate del README, partito perché il suo
file è cambiato, è verde anche lui e non ha committato niente. **Non esercitati sul runner**: il
rilancio e il caricamento dei rapporti della JVM, perché in questa run nessuna JVM è caduta; li
prova il primo crash vero. E una cosa imparata: i test di un modulo che non è cambiato arrivano
dalla cache di build di Gradle (`FROM-CACHE`), e una run in cui nessun test gira non chiede
nessuna immagine.

**Resta aperto.** La causa del crash: la casella in «Aperto».

## L'ambiente di compilazione al livello del giorno, passo 1: Gradle, AGP 9, Kotlin (committente, 10 dic 2026)

**La richiesta.** «Vorrei anche portare tutti i repo […] allineati a gradle, file di progetto, sdk e
altro consigliati da Google alla data attuale.» Il livello proposto e il via: «Ok, parti con questo
piano e targetSdk 37 per tutti i repo». I repo sono i cinque della famiglia; in Chiaro il lavoro è
in due passi, perché un rosso o una regressione sul telefono dica da dove viene: questo, gli
attrezzi; il prossimo, le librerie, Robolectric e il targetSdk 37.

**Quel che cambia.** Ogni numero letto quel giorno da Google Maven, Maven Central e dall'elenco di
Gradle.

- **Gradle 9.1.0 → 9.8.2.** Il jar del wrapper è quello di quella versione, preso dalla
  distribuzione: la sua SHA-256 è quella che Gradle pubblica (`3b8a2577…`).
- **AGP 8.13.0 → 9.5.3.** Da AGP 9 Kotlin lo compila AGP stesso: il plugin `kotlin-android` esce
  dai tre moduli Android e dal catalogo, e il livello del bytecode di Kotlin si dà ai suoi task
  di compilazione. Le cartelle `src/*/kotlin` si dichiarano con `directories.add`.
- **Kotlin 2.2.20 → 2.4.21**, **KSP 2.2.20-2.0.4 → 2.3.15** (KSP non porta più nel numero la
  versione di Kotlin).
- **compileSdk 36 → 37.2**, la seconda piattaforma minore di Android 17 e l'ultima stabile: il
  Compose di oggi (1.13) chiede almeno 37.1, e 37.2 è il livello che AGP 9.5.3 stesso nomina.
  Il targetSdk resta 36 fino al passo 2; un target non ha minore.
- **L'immagine Android dei test di Robolectric è detta, non lasciata alla build**
  (`robolectric.properties`, `sdk=36`, in `:app` e in `:core:data`, la cui cartella legge anche
  `:core:sync`). La prima run della PR è caduta lì: da AGP 9 il target di una libreria nei
  test è il suo livello di compilazione, 37, e Robolectric 4.16 non ne ha l'immagine; ogni
  test Robolectric di `:core:data` e `:core:sync` falliva prima di partire (`DefaultSdkPicker`).
  36 è l'immagine su cui giravano. Così né il compileSdk né, al passo 2, il targetSdk spostano
  il terreno sotto i test che confrontano pixel; passare all'immagine di Android 17 è un passo
  a sé, da decidere.

**Lasciato dov'è, apposta.** **Kotlin 2.5.0** (2 dic 2026): la sua tabella delle versioni provate
si ferma ad AGP 9.4.1 e Gradle 9.8.1, e né KSP né Hilt lo nominano ancora; alla sua prima patch.
**Gradle 9.9.4**, l'ultima: AGP 9.5 chiede 9.6.0, AGP 9.6 chiederà 9.8.2, ed è lì che ci si ferma.
Il bytecode resta Java 17 e il minSdk 33.

**Non provato in locale.** Su indicazione del committente per questa sessione («lasciamo che
compili sempre la CI»), niente è stato compilato sul suo PC: la prova della build, dei test e di
lint è la run della PR. Non è la prova dell'app: l'APK di release esce da un R8 nuovo, e nessuna
run lo avvia. Da qui la casella in «Aperto».

## L'ambiente di compilazione al livello del giorno, passo 2: le librerie, Robolectric, targetSdk 37 (committente, 10 dic 2026)

**La richiesta.** La stessa del passo 1 qui sopra; il targetSdk 37 è del committente: «Ok, parti
con questo piano e targetSdk 37 per tutti i repo» (avevo proposto di tenerlo per un passo a parte).

**Quel che cambia.**

- **Le librerie di Google all'ultima stabile**: Compose BOM 2026.02.01 → 2026.12.00 (Compose
  1.10.4 → 1.13.1, Material 3 1.5.0), core-ktx 1.16.0 → 1.19.1, core-splashscreen 1.0.1 → 1.2.0,
  activity 1.12.4 → 1.13.0, lifecycle 2.10.0 → 2.11.1, Navigation 3 1.1.4 → 1.2.2, DataStore
  1.1.1 → 1.3.0, Room 2.8.4 → 2.8.5; kotlinx.serialization 1.8.1 → 1.13.0 e coroutines 1.10.2 →
  1.11.0; nei test androidx.test.ext 1.3.0, Espresso 3.7.0.
- **Robolectric 4.16 → 4.18.1**, sull'immagine di Android 16 come prima (`sdk=36`, passo 1).
- **targetSdk 36 → 37.**

**Android 17 per chi dichiara 37: il codice riletto.** La pagina dei cambi di comportamento
(developer.android.com/about/versions/17/behavior-changes-17, letta quel giorno) contro il codice:

- nessun blocco di orientamento o di ridimensionamento nel manifest (su schermi grandi non
  valgono più), nessun avvio di attività dallo sfondo, nessun codice nativo, nessuna riflessione
  su campi `static final`, nessuna rete locale;
- la rete: Certificate Transparency è attiva di serie e si prova ECH. Le tre fonti (Open-Meteo,
  GitHub per il bollettino, MeteoAlarm) hanno certificati di CA pubbliche; **da vedere dal vivo**
  che le tre risposte arrivino;
- **il limite di memoria delle bitmap dei widget**: 6 byte per pixel dello schermo per ogni
  aggiornamento, tutte le taglie insieme; chi dichiara 37 non riceve più un avviso ma il rifiuto
  dell'aggiornamento (`IllegalArgumentException`). Una card porta una bitmap grande quanto sé
  (il cielo o il fondo dipinto, ARGB) per taglia, e le taglie sono due (verticale, orizzontale):
  8 byte per pixel della card contro 6 per pixel dello schermo. Sta sotto finché la card è più
  piccola di circa tre quarti dello schermo; **da vedere** la card più grande sul tablet, nei due
  versi.

**Lasciato dov'è, apposta.** Retrofit 3 e OkHttp 5 (salti maggiori dello strato di rete, non
ambiente di compilazione), Room 3 (un pacchetto nuovo, una migrazione a sé), WorkManager (la
versione provata sul telefono sotto i widget), le icone Material 1.7.8 (l'ultima del set).

**Il crash nativo.** Con Robolectric 4.18.1 il terreno sotto il crash dei test di debug cambia:
il conto di «La CI che cade e passa al rilancio» (9 in 340 run) vale fino a qui, e riparte da
questo merge. La casella resta aperta: se non torna in qualche settimana lo dirà il conto, non
questo cambio.

**Non provato in locale.** Come il passo 1: la prova della build, dei test e di lint è la run
della PR. Non è la prova dell'app: la casella in «Aperto».

**Le run (PR #215 e #216, 10 dic 2026).** Verdi tutte e due, con l'APK di release minificato
costruito. Tre cose trovate lungo la strada, ognuna da una run rossa:

- passo 1: i test Robolectric delle due librerie non partivano (l'immagine detta in
  `robolectric.properties`, qui sopra);
- passo 2: `CompassSensorTest` non compilava, perché Robolectric 4.18 non ha più
  `ShadowSensorManager.createSensorEvent`; la lettura del vettore di rotazione si costruisce con
  `SensorEventBuilder`, stesso tipo di sensore e stessi quattro valori;
- Kotlin 2.4 avvisa di una decina di `!!` superflui (dominio e test): avvisi, non errori,
  lasciati dove sono perché non sono di questo lavoro.

**Le schermate del README**, ridisegnate sul runner dal commit del passo 2
(`readme-screenshots`, run 48578626695) e confrontate byte per byte con quelle committate:
**sedici su sedici identiche**, widget e notifica compresi. Dieci mesi di Compose e Material 3
1.5.0 non hanno spostato un pixel di quel che il README mostra; nessuna è da ricommittare.

## Dopo l'ambiente nuovo: il controllo del codice, e i test sull'immagine di Android 17 (committente, 10 dic 2026)

**La richiesta.** Mergiato l'ambiente di compilazione, il committente: «per Chiaro, che è la mia
app di punta, [...] fare un controllo se è necessario intervenire sul codice dopo l'upgrade
dell'ambiente di sviluppo. Verifica se ci sono upgrade, o altro consigliate da fare.» Alla lista
che ne è uscita: «Parti nell'ordine che hai proposto.» Niente è compilato in locale, come nei due
passi qui sopra: ogni misura è una run, su rami usa e getta poi cancellati.

**Il passo 2 non era su `main`.** La PR #216 era impilata sul ramo della #215 ed è stata mergiata
otto secondi dopo di lei, prima che GitHub ne spostasse la base: è finita nel ramo, poi
cancellato. L'ho trovato rileggendo `main` prima del controllo; gli stessi tre commit sono
entrati con la #217. Da qui in poi nessuna PR ha per base il ramo di un'altra.

**Quel che il controllo ha misurato** (sul codice della #217):

- avvisi del compilatore: 75 prima dell'ambiente nuovo, 150 dopo, nessun errore. I nuovi sono
  API che Material 3 1.5 depreca (`ListItem` in 12 punti, `rememberModalBottomSheetState` in 5,
  `Slider` in 2, `confirmValueChange` dello swipe in 1, `VisualTransformation` in
  `PlaceholderWords`) e una ventina di `!!` e simili che Kotlin 2.4 vede superflui;
- lint sull'app: 0 errori; dei 3720 avvisi 3624 sono i disegni Meteocons che il repo porta e
  l'APK no (voluto). Gradle con `--warning-mode all`: nessuna funzione deprecata;
- le librerie rimaste indietro, provate una per ramo: WorkManager 2.12.0 verde; OkHttp 5.5.1 con
  Retrofit 3.0.0 verde senza toccare il codice (APK +33 KB); i test sull'immagine di Android 17
  (`sdk=37`) rossi in quattro punti, che sono questo lavoro.

**I test sull'immagine di Android 17: quattro rossi, tre cause.** Misurati facendo girare gli
stessi test sulle due immagini, con le misure stampate.

1. **Due test del cielo da esplorare contavano i ridisegni dalla vista «sporca»**
   (`SkyExploreScreenTest`, la regola della batteria). Sull'immagine di Android 16 una finestra
   che chiede un disegno aspetta che il test la disegni, e resta sporca; su quella di Android 17
   Robolectric la disegna appena lo chiede, e sporca non la si trova mai. La pagina fa lo stesso
   sulle due: 1, 1, 2, 2, 3 disegni agli stessi passi. I test ora contano i disegni chiesti, quelli
   fatti più quello in attesa, che è la regola su entrambe. **Nessun cambio nell'app.**
2. **Le notifiche: cinque corpi su 300 finivano coi puntini** (`NotificationFitRenderTest`: 360 e
   384 dp, caratteri a 1,15 e 1,3). Qui l'app c'entra, per due cose:
   - il modello ridisegnato nel 2025, quello che l'immagine di Android 17 disegna, fa cominciare
     il contenuto a 72 dp e non a 52 (AOSP, `notification_2025_content_margin_start`, letto quel
     giorno): 248 dp di testo su uno schermo di 360 dove Android 16 ne dà 268. La quota del
     costruttore (il 92% della colonna, 246,6 dp) lo copre ancora da 342 dp in su, per 1,4 dp;
     ora una riga è misurata nella più stretta delle due (`RedesignedStartDp`);
   - `NotificationFit` misurava il testo alla grandezza esatta (32,8 px a 1,15 su uno schermo 2x)
     e la vista lo disegna a pixel interi (33): la stessa riga era 556 px per il calcolo e 574
     nella vista, **sulle due immagini**. I 20 dp di agio del modello di Android 16 lo
     nascondevano. Il pennello ora prende la grandezza della vista.

   Il test gira sulle due immagini d'ora in poi (`sdk = [36, 37]`): sono due modelli. Sul
   telefono del committente (One UI) il modello è del costruttore e la colonna misurata il 6 dic
   (269 dp a 384) non cambia; cambia di un pixel al più la grandezza a cui il calcolo misura.
3. **Il testo dell'immagine di Android 17 è più alto di qualche pixel**, con targetSdk 36 come
   con 37 (provato): è dell'immagine, non del target, e la pagina dei cambi di Android 17 non ne
   parla. Sul palco di stanotte il verdetto («A moonlit night», 40 sp su una riga di 48) occupa
   54 dp e non 50, e il palco scende da 368 a 364 dp, il 59,9% della tela dove
   `TonightStageTest` chiede più del 60 (su Android 16 passa col 60,5). Le schermate del README
   disegnate su quell'immagine cambiano in 14 su 16, di uno-quattro pixel dove c'è testo; niente
   è tagliato o sovrapposto (guardate affiancate). **Non toccato**: la soglia del 60% è una
   scelta di disegno, e spostare i test su quell'immagine vuol dire ridisegnare le schermate.
   In «Aperto».

**Quel che resta della lista**, nell'ordine dato: WorkManager 2.12.0 con le deprecazioni e la
pulizia; OkHttp 5 e Retrofit 3; il campo dei segnaposto (`VisualTransformation`) e le regole di
test v2, ognuno per conto suo. Di ognuno si scrive nella sua PR.

## WorkManager 2.12 e la pulizia dopo l'ambiente nuovo (committente, 10 dic 2026)

Il terzo lavoro della lista («Parti nell'ordine che hai proposto»). Una regola l'ha tenuto
stretto: **qui entra solo quel che non cambia niente di quel che il lettore vede o fa**. Quel
che cambia qualcosa è in «Aperto», da proporre con le immagini.

**Fatto.**

- **WorkManager 2.10.5 → 2.12.0.** Provato da solo su un ramo usa e getta prima di entrare: test,
  lint e APK minificato verdi. Il lavoro periodico non è toccato; sul telefono si guarda con
  l'APK di release (la casella che c'è già).
- **Gli avvisi di Kotlin 2.4 che non sono deprecazioni: 37, tutti tolti.** `!!` su valori che il
  compilatore sa già non nulli (`SkySights`, `AstronomyEngine`, sei test), tre condizioni sempre
  vere e una chiamata sicura superflua nelle pagine (`AlertsScreen`, `SkyScreen`, `SkyUiState`,
  `PlacesSheet`), un cast, sei `toDouble()` su un `Double`, tre `Json { }` creati a ogni uso nei
  test, un opt-in mancante. Nessuno cambia quel che il codice fa: è il compilatore che ora
  vede quel che prima andava detto.
- **Le due deprecazioni di Material 3 1.5 con la stessa semantica.** I due fogli che si aprono
  interi (l'editor di un avviso, i luoghi) passano da `rememberModalBottomSheetState(
  skipPartiallyExpanded = true)` a `rememberBottomSheetState` con i soli stati «chiuso» e
  «aperto»: letto nei sorgenti della 1.5.0, senza la sosta a metà la differenza tra le due
  funzioni non ha effetto. I due cursori (la soglia di un avviso, l'opacità di una card)
  passano alla forma con `SliderState`, col corpo che la funzione deprecata aveva dentro: lo
  stato ricordato sui passi e sull'intervallo, il valore detto a ogni composizione.
- **Diciassette risorse che nessuno legge**, dopo averle cercate per nome in tutto il repo: undici
  stringhe (in italiano e in inglese: `tl_sunrise` e le altre sei della linea del giorno di
  prima, `sky_too_far`, `timeline_rainbow_desc`, i due `warning_day_*_short`), i due colori
  del sole dell'anteprima dell'arco, i quattro stili dell'anteprima delle ore (`styles.xml`
  era solo loro, ed è tolto).
- `core/sync/build.gradle.kts`: `resources.srcDir` → `resources.directories.add`, l'ultima
  funzione deprecata nei file di build.

**Lasciato com'è, e perché.**

- I due controlli `SDK_INT >= S` che lint dice superflui: `ChiaroTheme` porta scritto perché
  resta (il giorno in cui l'app sostiene un'API più vecchia il compilatore non deve essere
  l'ultimo a saperlo), e `WidgetUi` è lo stesso controllo. La cartella `mipmap-anydpi-v26`
  idem: rinominarla non dà niente.
- I 12 `UseKtx` di lint (`createBitmap`, `toUri`): stile, non un difetto.
- Nei test, i campi della piattaforma deprecati che i test leggono apposta (`bigContentView`,
  `createBigContentView`: è il corpo che il sistema disegna) e `ShadowSensor` di Robolectric,
  che la 4.18 depreca senza che il test abbia ancora un altro modo di costruire il sensore.
- `VisualTransformation` (il campo dei segnaposto) e le regole di test v2: sono i lavori dopo.

**Gli avvisi del compilatore dopo questo passo** si leggono dalla run della PR: restano le
deprecazioni dette qui sopra e in «Aperto».

## OkHttp 5 e Retrofit 3 (committente, 10 dic 2026)

Il quarto lavoro della lista. **OkHttp 4.12.0 → 5.5.1, Retrofit 2.11.0 → 3.0.0**, senza una riga
di codice cambiata: il client dell'app (i tre orologi, lo User-Agent, il log in debug), le
quattro interfacce di Open-Meteo e le due fonti degli avvisi compilano e passano i loro test
come sono. La 4.12 è del 2023 e la 5 è la linea che riceve le correzioni; Retrofit 3 è Retrofit 2
su OkHttp 4.12 come minimo, e l'app gli dà la 5.5.1 (una sola versione nell'APK: letto
dall'albero delle dipendenze della build di release, dove per Android entra `okhttp-android`).

**Provato dal vivo, da un runner** (ship bar: un build verde non basta), con un test usa e getta
che costruisce il client come l'app e chiama le fonti vere, il 10 dic alle 18:02 UTC:

- Open-Meteo, Milano: previsione, testimoni, aria e ricerca dei luoghi, tutte 200 e lette dal
  convertitore nei loro DTO (la previsione con l'ora corrente giusta, 3,9° e 98% di umidità;
  «Milano» trovata in italiano). TLS 1.3, risposta compressa, HTTP/1.1;
- il bollettino della Protezione Civile: scoperta su GitHub (HTTP/2), lo zip del CAP da
  `raw.githubusercontent.com`, letto: il bollettino delle 13:48 di quel giorno;
- i livelli dell'Aeronautica Militare: l'Atom di MeteoAlarm e i CAP della Lombardia, letti: un
  giallo per nebbia dalle 18 del 10 alle 10 dell'11.

Il peso delle richieste non cambia (9,1 chiamate a fetch): stesse variabili, stesse richieste.
La prova è costata due fetch.

**Quel che la prova non dice.** Il runner è una JVM: sul telefono il TLS è quello di Android e
il codice è passato da R8. La build minificata è verde (la run di prova di oggi e quella
di questa PR) e l'APK pesa 33 KB in più; che le tre fonti rispondano dall'APK di release è la
casella che c'è già in «Aperto» («L'APK di release dopo l'ambiente di compilazione nuovo»), e
da questa PR è il suo punto più importante.

## I test di Compose sulle regole v2 (committente, 10 dic 2026)

Il quinto lavoro della lista, la sua metà meccanica. Compose 1.13 depreca `createComposeRule` e
`createAndroidComposeRule` per le loro gemelle in `androidx.compose.ui.test.junit4.v2`, che
fanno girare la composizione su un `StandardTestDispatcher`: le coroutine vanno in coda e non
partono subito, come in `runTest`. Trentacinque file di test cambiano una riga, l'import.

Il rischio era un test che contava, senza dirlo, su una coroutine partita subito. Misurato
prima di aprire la PR, su un ramo usa e getta: **tutti i 1492 test dell'app verdi alla prima**
(i due task, quello di resa sulle due immagini), nessuno toccato. E le schermate del README,
che lo stesso cambio avrebbe potuto spostare di un fotogramma: ridisegnate da un runner sulle
regole nuove, **16 su 16 identiche byte per byte** a quelle nel repo.

Gli avvisi del compilatore: 150 dopo l'ambiente nuovo, 101 dopo la pulizia (contati sulla run
della #219), 66 dopo questo passo. Sulla prima run di questa PR erano 76: dieci li aveva
portati OkHttp 5, dove il corpo di una risposta non è più annullabile (cinque punti nelle due
fonti degli avvisi, che controllavano un `null` che non può più arrivare). Tolti qui: i rami
erano già morti, niente cambia in quel che le fonti fanno. Quelli che restano sono le deprecazioni di Material 3 in
«Aperto», il campo dei segnaposto (il lavoro dopo) e i campi della piattaforma che i test
leggono apposta.

## Il campo dei segnaposto sul campo con lo stato (committente, 10 dic 2026)

Il quinto lavoro della lista, l'altra metà: l'unica deprecazione che toccava un comportamento
scritto a mano. Compose 1.13 depreca `VisualTransformation` e con lei la strada su cui stava il
campo del messaggio di un avviso (archivio 09, «15.8 — Le graffe diventano parole»): una trasformazione che dipingeva
`{current.temp_c}` come «la temperatura adesso» su un chip, una mappa degli offset fatta a mano
perché il cursore non entrasse nell'identificativo, e una regola che leggeva la cancellazione
di una graffa e toglieva il segnaposto intero.

**Prima di scrivere, misurato** (un test usa e getta su un runner, sul campo nuovo di Material
3 con `TextFieldState` e una `OutputTransformation` che sostituisce il segnaposto con le sue
parole). Un intervallo che la trasformazione ha sostituito, per il campo è un pezzo solo:

- il backspace dopo un chip e il tasto Canc prima lo tolgono intero, cursore dove cominciava;
- la strada della tastiera vera (`InputConnection`): alla tastiera arrivano le parole, mai
  l'identificativo, e il suo `deleteSurroundingText(1, 0)` dopo un chip toglie il segnaposto
  intero. Era il caso per cui esisteva `wholeDeletion`;
- le frecce saltano il chip; un tocco dentro il chip lascia il cursore a un suo bordo;
- **un caso restava aperto**: una selezione chiesta con gli offset del testo salvato (lo fa un
  servizio di accessibilità) metteva il cursore dentro l'identificativo, e la lettera dopo lo
  rompeva: «{curZrent.temp_c}» a schermo, proprio quel che il campo non deve mostrare.

**Fatto.** `PlaceholderChips` (la trasformazione d'uscita: le parole al posto del segnaposto,
poi il fondo del chip) e `PlaceholderCursor` (una trasformazione d'ingresso che chiude il caso
aperto: un cursore dentro un identificativo va dopo il chip, una selezione che finisce dentro
lo prende intero). La mappa degli offset e `wholeDeletion` sono tolte: le fa il campo.
Nell'editor il messaggio è lo stato del campo (`TextFieldState`, salvato come prima per avviso);
«Aggiungi un valore» scrive dove sta il cursore, come prima. Il campo è un composable suo,
`RuleMessageField`, perché un test lo possa tenere in mano.

**I test.** `PlaceholderWordsTest` tiene l'aritmetica rimasta (dove stanno i segnaposto, dove va
un cursore chiesto dentro). `PlaceholderFieldTest`, nuovo, tiene il campo ai comportamenti
misurati: nove test, tra cui la tastiera per la sua strada e una fila di tocchi lungo la prima
riga, chip compreso, nessuno dei quali lascia il cursore dentro un identificativo. Verdi su un
runner prima della PR.

**L'aspetto non cambia**: i due campi, vecchio e nuovo, disegnati uno sopra l'altro con lo stesso
messaggio su due righe, in chiaro e in scuro a 384 dp: stesse righe, stessi chip, stessa
etichetta e stesso testo d'aiuto. Nessuna schermata del README mostra l'editor.

**Quel che un runner non dice, e perché la PR è una bozza.** Il doppio tocco e la pressione
lunga aprono il menu della selezione, che nella sandbox non ha una superficie su cui
disegnarsi: non provati. Una tastiera vera fa più di cancellare e scrivere (le parole
suggerite, la composizione, lo scorrimento): la strada è quella provata, i casi no. La prova
sul telefono è in «Aperto», con l'APK di debug della run di questa PR; la PR resta bozza finché
non è fatta.

## Le prove sul telefono dopo il controllo (committente, 11 dic 2026)

Il committente ha mergiato le quattro PR pronte, in ordine (#218, #219, #220, #221: `main` a
`753e6a6e`, la sua run verde), e ha provato sul telefono: «Installato APK e fatto tutte le
verifiche. Mi sembra ok.» Chiesto quali, per chiudere le caselle giuste:

- **l'APK di release di `main`**: le pagine, i widget, le tre fonti che rispondono. Era il punto
  che la prova da un runner non poteva dire per OkHttp 5 (una JVM non è Android con R8);
- **il campo del messaggio di un avviso**, con l'APK di debug della bozza #222: i chip tra cui si
  scrive, quello che la tastiera cancella intero, la selezione, «Aggiungi un valore». Il doppio
  tocco e la pressione lunga erano quel che la sandbox non sapeva disegnare;
- **i due fogli e i due cursori** della #219 (l'editor di un avviso e i luoghi che si aprono
  interi; la soglia e l'opacità che si fermano sui passi).

Due caselle chiuse in «Aperto», e la #222 non è più una bozza. **Resta aperto** quel che chiede
un telefono con Android 17 o un Pixel, che non è tra le prove fatte: la notifica coi caratteri
grandi sul modello ridisegnato, e la card più grande col limite di memoria dei widget. Restano
da decidere i test sull'immagine di Android 17 e le deprecazioni di Material 3 che cambiano
qualcosa.

## I test sull'immagine di Android 17 (committente, 11 dic 2026)

«Io direi per l'1 di mettere le immagini di Android 17 (sul mio 24 Ultra di test ho Android 17)».
Ramo `claude/tests-on-android-17`, da `main` dopo la PR #222. **Cambia la decisione del 10 dic**
(qui sopra, «Dopo l'ambiente nuovo», punto 3: i test restavano su `sdk=36`): l'immagine dei test
è quella del livello a cui l'app punta.

### Cosa è cambiato

- **`robolectric.properties`** di `:app` e di `:core:data` (che `:core:sync` legge): `sdk=37`.
  `NotificationFitRenderTest` resta sulle due immagini: sono due modelli di notifica.
- **`TonightStageTest`, la riga del palco.** Chiedeva più dei sei decimi della tela (364,8 dp su
  608): un numero del test, scritto al 16.1 quando la misura dava 368 dp, che DESIGN non ha.
  DESIGN §8.8b dice che sul telefono di riferimento l'immagine prende **da 360 a 410 dp** secondo
  le righe che la notte ha, e il test ora chiede quello. Con il testo di Android 17 il verdetto è
  più alto di 4 dp e la notte della registrazione ha 364 dp: dentro la misura di DESIGN, sotto la
  riga di prima per meno di un dp. **Nessun cambio nell'app**: il palco è quel che le parole
  lasciano, mai meno di `StageMin`, come prima. DESIGN §8.8b dice ora con quale testo è stata
  presa la misura.
- **Le schermate del README**: tredici ridisegnate sull'immagine di Android 17, guardate una per
  una. Le due delle card sono uguali pixel per pixel e non cambiano. Dove c'è testo cambia di
  qualche pixel; l'hero di Oggi di sera è più alto di 4 dp (`today-night.png`, tagliata sopra il
  primo elemento della carta, passa da 924 a 932 px).
- **La notifica del README resta sull'immagine di Android 16** (`@Config(sdk = [36])` sul suo
  test). Applicato da un test, senza la tendina che lo colora, il modello di Android 17 disegna
  la linguetta che apre la notifica con la freccia del colore della linguetta, di giorno e di
  notte, e il titolo senza il suo peso: un'immagine di qualcosa che nessun telefono mostra.
  Quella di Android 16 è uguale pixel per pixel a quella in archivio. In «Aperto».
- **Il giorno della settimana si apre con la sua azione, non con un tocco** (`todayWeek`). Sull'
  immagine di Android 17 il tocco lasciava sulla riga l'onda della piattaforma a metà del suo
  svanire, su un orologio che il test non tiene: la riga usciva più scura, e non uguale da una
  run all'altra (211 e 212 su 255 nello stesso punto, in due run). Non è il fuoco: una prova a
  parte dà la finestra in modalità tocco e nessun fuoco dopo il tocco, sulle due immagini. È
  dell'ambiente di test, non dell'app.

### Come è stato verificato

Su un runner, niente compilato qui. Tutta la suite di `:app` (debug e il test delle notifiche),
di `:core:data` e di `:core:sync` sull'immagine nuova: **1 912 test, nessuno fallito**. Le
schermate disegnate tre volte: le quindici che non hanno un tocco sono uguali da una run
all'altra, quella della settimana lo è da quando si apre con l'azione.

### Cosa resta

- Sul telefono con Android 17 del committente (One UI): la card più grande che si ridisegna, e
  la notifica coi caratteri grandi, che lì è il modello del costruttore. Le due caselle sono in
  «Aperto» da ieri.
- L'onda che resta a metà è un fatto dell'immagine: un test che confronta i pixel dopo un tocco
  ne risente. Oggi nessuno lo fa (la suite è passata tre volte); chi ne scrive uno apre con
  l'azione, come qui.

## Material 3 1.5: le righe, i fogli a metà, lo scorrimento (committente, 11 dic 2026)

«Per il 2 di implementare (così siamo aggiornati) e fammi vedere le immagini prima e dopo». Ramo
`claude/material3-current-api`, sopra `claude/tests-on-android-17` (PR #223), base `main`. Chiude
la casella aperta il 10 dic («WorkManager 2.12 e la pulizia»), e **ne corregge due frasi**, lette
quel giorno dalle firme e oggi dai sorgenti della 1.5.0:

- la riga nuova **non è un altro disegno**. È la stessa riga con tre misure cambiate e gli
  angoli arrotondati di 4 dp; il disegno «Expressive» (la forma che cambia sotto il dito, i
  segmenti) è delle varianti con `onClick` e di `SegmentedListItem`, che qui non si usano;
- lo stato nuovo dei fogli **non cambia quel che si vede**. La sosta a metà c'è sempre, ma per
  un foglio più basso di mezzo schermo coincide con il foglio aperto, dove prima non c'era:
  il foglio sta nello stesso punto.

### Cosa è cambiato

- **Le dodici righe** (`ListItem` in Avvisi, Luoghi, Cielo, la guida del cielo) sulla variante
  che la 1.5 non depreca: il titolo è il contenuto in coda. Il tocco resta il `clickable` di
  chi chiama, sullo stesso nodo: niente cambia per TalkBack e per i test. Quel che la libreria
  cambia e che resta suo (DESIGN §6, «A list built out of `ListItem` looks right because it
  follows the platform»):
  - 12 dp e non 16 tra il disegno davanti e il testo, e prima di quel che sta in coda;
  - 10 dp sopra e sotto ogni riga. Erano 12 per una riga di tre righe di testo, che ora è 4 dp
    più bassa, e 8 per una di una o due, dove contano solo quando il contenuto supera
    l'altezza minima della riga (56 e 72 dp): lì la riga è 4 dp più alta, per esempio coi
    caratteri grandi;
  - un bottone in coda disposto ai suoi 40 dp e non tenuto a 48: la riga di una ricerca recente
    è alta 60 dp e non 64, la croce sta 4 dp più verso il bordo. **Il tocco resta largo 48 dp**
    (`RecentSearchRowTest`: un dito 3 dp fuori dal disegno toglie la ricerca e non la apre).
- **Gli angoli restano quadrati**, ed è l'unica cosa nostra (`rowShapes()`, in
  `ui/components`). Con gli angoli di 4 dp della libreria, disegnato prima di decidere: tra due
  righe sul fondo di un foglio il fondo si vedeva in una tacca a ogni capo, e sotto un luogo
  salvato si vedeva agli angoli il rosso che aspetta dietro lo scorrimento.
- **I tre fogli che si aprono a metà** (`ChiaroSheet`, l'evento del cielo, l'arcobaleno) chiedono
  lo stato con `rememberBottomSheetState(initialValue = SheetValue.Hidden)`.
- **Lo scorrimento che toglie un luogo** usa `onDismiss` di `SwipeToDismissBox`: il luogo è
  tolto quando la riga è uscita dallo schermo, non quando il dito la lascia. Lo stato della riga
  è **ricordato e non salvato**: salvato, terrebbe «scorsa via», e il luogo che «Annulla»
  rimette tornerebbe fuori dallo schermo e sarebbe tolto un'altra volta. `SavedPlacesSwipeTest`
  lo tiene: tolto una volta, rimesso al suo posto fermo, e uno scorrimento lasciato presto non
  toglie niente. Per il test `SavedAndRecents` è `internal`.

- **`SkyFootTest` misura la riga, non le sue parole.** Chiedeva 24 dp tra le parole
  dell'ultima riga di Cielo e il fondo della pagina: i 16 della pagina e gli 8 della riga, che
  erano della libreria e ora sono 10 (la prima run della PR: 26 dove chiedeva 24, 74 dove
  chiedeva 72). Il piede è della pagina: il test ora chiede i 16 dp sotto la riga, e quel che
  la riga tiene sotto le parole non lo riguarda. Misurato su un runner: 16 e 64, come deve.

### Le immagini, prima e dopo

Da un runner, sull'immagine di Android 17: le stesse composizioni dell'app disegnate sul ramo
prima del cambio e dopo, i fogli compresi (la finestra del foglio si disegna come quella della
pagina: è l'ultima di `WindowInspector.getGlobalWindowViews()`). Dieci immagini:

- **uguali pixel per pixel**: «Cosa guardare», «Aggiungi un valore», il luogo di un avviso, i
  risultati di una ricerca (righe di una o due righe senza disegni né bottoni);
- **diverse per le misure dette sopra**: le idee di un avviso, il catalogo del cielo (chiaro e
  scuro), la guida del cielo, i luoghi (chiaro e scuro);
- **i fogli a metà si aprono alla stessa altezza** prima e dopo (le idee, il catalogo).

Le sedici schermate del README non cambiano: nessuna mostra una di queste righe.

### Come è stato verificato

Su un runner: i due test nuovi e le immagini. Il resto della suite gira con la PR: la prima
run ha dato rossi i due di `SkyFootTest`, qui sopra, e nessun altro. Sul telefono
resta quel che un runner non dice, in «Aperto»: il gesto vero dello scorrimento con «Annulla», e
i fogli sotto il dito.

### Gli avvisi del compilatore

Erano 56 dopo la #222. Escono con questo passo le dodici righe, i tre fogli e lo scorrimento;
il numero nuovo si legge dalla run di questa PR, non si calcola.

## Le icone di Chiaro, la prova: le 28 condizioni (committente, 11 dic 2026)

«Mi piacerebbe inserire un nuovo set di icone che diano un'identità di Chiaro […] uno stile
semplice e con colori pastello con sfumature». Su una tavola dell'intero set (il linguaggio, le
28 condizioni, 37 segni di misure e cielo, su carta e su tema scuro) il committente ha approvato
il disegno lo stesso giorno: «Deve essere rifatto fedelmente nell'app […] Animazioni per ora non
le facciamo. Solo una variante, niente varianti piene o al tratto. Porta le condizioni nell'app
su un branch di prova». Ramo `claude/weather-icons-redesign-53a683`, base `main`, PR in bozza:
**è una prova da giudicare sul telefono, non un passo da unire.**

### La famiglia

- **Tre ore, una luce.** I tre colori sorgente dell'app (DESIGN §2.2) la dipingono: l'ora dorata
  è il sole e il fulmine, il cielo di giorno è l'acqua che cade, l'ora blu è la luna e le stelle;
  le nuvole sono la carta in ombra. Ogni forma chiusa ha una sola sfumatura, dal chiaro in alto
  a sinistra al pieno in basso a destra, la luce dell'icona dell'app.
- **Forma piena, contorno tono su tono.** Un riempimento pastello non tiene il 3:1 sulla carta
  (la nuvola sta sotto 2:1): il contorno, dello stesso colore e più scuro, regge il contrasto, e
  il riempimento porta il colore. Sul fondo scuro il riempimento basta e il contorno si
  schiarisce.
- **Sette mattoni**: sole, luna, nuvola, goccia, fiocco, fulmine e velo. Ogni stato è una loro
  composizione, quindi nessuno resta senza disegno e nessuno si compone da un'altra famiglia.
- **Il cielo sale a gradini**, come saliva: la nuvola è 0, 52%, 82% e 100% di sé dal sereno al
  coperto; quel che cade da un cielo chiuso cade da una nuvola sola; i rovesci tengono il sole
  o la luna dietro una nuvola più piccola.
- **Possibile è un segno in meno, e più chiaro**: due gocce o due fiocchi al 60%.

### Cosa è cambiato

- **`tools/draw_conditions.py`**, nuovo, disegna le 28 condizioni per un fondo chiaro e uno
  scuro: `res/drawable/ch_*.xml`, `chn_*.xml` (56 file) e `ui/icons/ChiaroConditions.kt`. La
  geometria è quella della tavola, unità per unità, in una scatola di 64. I vettoriali di
  Android non hanno le sfumature sulla scatola della forma, né i tratteggi, né i rimandi: lo
  strumento scrive ogni tracciato in unità assolute, dà a ogni sfumatura i due punti che la
  rifanno uguale, e disegna la nuvola punteggiata di «non disponibile» punto per punto.
  `--check` dice se i file sono quelli che disegna.
- **`ChiaroIcons.styledRes` guarda prima in `ChiaroConditions`**, con la stessa chiave delle
  quattro tabelle (l'id al tratto su fondo chiaro). La regola che dà a un codice il suo disegno
  (`conditionLineRes`) non si è mossa. Quindi il disegno nuovo arriva ovunque quell'id è chiesto:
  le condizioni nell'app e nei widget, e i segni che ne prendono in prestito una (la copertura,
  la neve, il temporale possibile, l'ora dorata).
- **Lo stile delle icone non sceglie più fra le condizioni**, che sono una variante sola, e
  **`movingRes` per loro risponde che non si muovono**: il gemello del disegno di Meteocons che
  hanno sostituito sarebbe un altro disegno che parte al posto loro. Le due impostazioni restano
  dove sono, e valgono ancora per i segni di Meteocons.
- **I disegni di Meteocons restano nel repo e nelle loro tabelle**, e i segni delle misure e
  del Cielo sono ancora i loro: per la durata della prova le due famiglie stanno insieme sulla
  stessa pagina.

### Le misure

Calcolate dallo strumento a ogni lancio (sotto 3:1 non scrive) e rimisurate sui file da
`ChiaroConditionsTest`, contro le superfici delle due vesti:

| | sulla carta | sul fondo scuro |
|---|---|---|
| sole e fulmine | `#C27A00` 3,29:1 | `#F2B544` 10,12:1 |
| nuvola, nebbia | `#7C8BB8` 3,20:1 | `#93A1CC` 7,24:1 |
| nuvola del temporale | `#63729C` 4,52:1 | `#7B89B5` 5,37:1 |
| luna | `#7A5FB0` 4,88:1 | `#A792DD` 6,88:1 |
| pioggia | `#2A86C0` 3,79:1 | `#7CC4EE` 9,69:1 |
| neve | `#5F7FD0` 3,68:1 | `#C3D0F7` 12,07:1 |
| stella | `#8A6FC2` 3,89:1 | `#D6C8F5` 11,86:1 |

**Una deviazione dichiarata.** I segni di uno stato possibile, al 60% come approvati, sulla
carta sono a 2,13:1 (pioggia) e 2,06:1 (neve), sotto il pavimento. La regola dei disegni
composti era «il 60%, o quanto il 3:1 permette» (archivio 08, «14.13»): qui tenere il 3:1
vorrebbe l'87% circa, cioè quasi nessuna differenza dal segno sicuro. Resta al 60% perché è il
disegno approvato e perché la possibilità la dice anche la forma, un segno in meno; è una
casella aperta, da guardare sul telefono.

### Cosa non è stato fatto, e perché

- **Le immagini del README non sono rigenerate**: ogni schermata ne cambierebbe, con le due
  famiglie insieme, per un ramo che è una prova. Si rigenerano con il passo che adotta la
  famiglia.
- **DESIGN §13.1 e il `CHANGELOG` non sono toccati**, per la stessa ragione: descrivono quel che
  si spedisce.
- **Il sole sulla scheda dei widget, quando il suo cielo è al più chiaro, sta sotto il 3:1.**
  Quel fondo arriva a Y 0,169 (`SkyInkContrast`, 4,8:1 per il bianco) e vuole un inchiostro a
  Y ≥ 0,61: il sole nuovo ha il contorno a 0,52 (2,6:1) e il riempimento da 0,56 a 0,85 (da
  2,8:1 a 4,1:1). È un conto a mano, non un test, e i colori restano quelli approvati: sulla
  scheda del mattino della registrazione si legge bene, a mezzogiorno d'estate va guardato sul
  telefono. È nelle caselle.

### Il contorno, un tracciato a parte

Il primo foglio disegnato dal renderer della piattaforma (quello dei widget e delle notifiche)
non aveva contorni. La piattaforma dipinge il riempimento e il tratto di un tracciato con un
solo pennello, e la sfumatura del riempimento resta sul pennello: un tratto a tinta unita esce
nella sfumatura del riempimento, e il contorno sparisce. Il renderer di Compose non lo fa,
quindi nell'app si sarebbe visto giusto e nei widget no. Lo strumento scrive il contorno di una
forma sfumata come **secondo tracciato**, senza riempimento: due tracciati non hanno un pennello
da condividere. `ChiaroConditionsTest` guarda il pixel del bordo del sole e della nuvola, che
è quello che lo dice.

### Come è stato verificato

- `ChiaroConditionsTest`, nuovo: ogni codice, di giorno e di notte, nei due stili e sui due
  fondi, arriva a un disegno della famiglia e non si muove; le due tabelle e i 56 file
  coincidono; ogni contorno tiene il 3:1 sulle superfici delle due vesti, con la sola eccezione
  dichiarata dei segni possibili; e la piattaforma li disegna come la tavola (inchiostro in ogni
  disegno, la sfumatura dall'alto a sinistra, l'alone che sfuma, il contorno nel suo inchiostro,
  la goccia possibile più chiara di quella sicura).
- Tre test delle tabelle di Meteocons (`MeteoconsSetsTest`, `ComposedIconsTest`,
  `ComposedFallsTest`) chiedevano a `movingRes` il gemello animato dei disegni sostituiti: ora
  lo chiedono alla tabella, dove resta.
- In locale: i test di `ui.icons` verdi, il foglio dei 56 disegni guardato contro la tavola, e
  tre schermate del README disegnate e guardate (Oggi, la settimana, i widget) senza
  registrarle. Il resto della suite e il lint girano con la PR.

## Le icone di Chiaro: tutta la famiglia (committente, 11 dic 2026)

«Ho provato l'apk generato dalla CI e le icone vanno benissimo. Puoi procedere con
l'aggiornamento di tutte le icone meteo. Verifica di non tralasciarne nessuna, anche per gli
eventi del cielo. Prova a vedere se è il caso di aggiornare anche le icone usate in basso per le
schede Oggi, Cielo e Avvisi.» Stesso ramo e stessa PR della prova (#225, ancora in bozza), che
da prova diventa il passo che adotta la famiglia. La run della prova è uscita verde: il rosso
visto in locale in `TonightStageTest` era la lentezza della macchina, come supposto.

### L'inventario

Oltre alle 28 condizioni, `ChiaroIcons` chiede altri **61 disegni**, e nessun altro file ne
nomina uno fuori da lì (cercato in tutti i sorgenti e i layout):

- **le misure, 11**: vento, umidità, precipitazioni, UV, pressione, il termometro del punto di
  rugiada, il freddo, la visibilità, la qualità dell'aria, i pollini, il fiocco del gelo;
- **l'UV graduato, 12**: da 1 a 11 e 11+;
- **i pollini per pianta e livello, 12**: graminacee, alberi, erbe, su quattro livelli;
- **il cielo, 18**: alba, tramonto, orizzonte, ora blu, il sorgere e il tramonto della luna, la
  luna piena che sorge, la stella, le due stelle, la luna con la stella, le tre stelle, la
  notte stellata, la meteora, le stelle cadenti, le due eclissi, l'arcobaleno, la luce zodiacale;
- **le fasi della luna, 8**.

Fuori dal percorso comune ce n'era una: l'anteprima del widget nel selettore
(`widget_now_preview.xml`) nominava il disegno di Meteocons per nome, e ora nomina il suo.

### Cosa è cambiato

- **Lo strumento è uno e cambia nome**: `tools/draw_icons.py` (era `draw_conditions.py`)
  disegna gli 89, e la tabella è `ChiaroFamily` (era `ChiaroConditions`). La tavola ne aveva
  37 dei 61; gli altri sono disegnati sulle sue regole:
  - **l'UV col numero**: un vettoriale non ha testo, quindi le cifre e «UV» sono tratti, come
    i segni piccoli della famiglia, in un inchiostro bruno che sta sul disco e non sul fondo;
  - **le tre piante dei pollini**: la spiga per le graminacee, l'albero, il rametto per le
    erbe, nel viola del fiore approvato con l'ambra di stelo e spiga (la famiglia non ha un
    verde, e non ne prende uno), sopra quattro punti, tanti pieni quanto il livello;
  - **la luce zodiacale**: due forme col contorno sembravano una pinna e una lapide; è una
    luce e non un corpo, quindi sfuma dall'orizzonte in su senza contorno, come l'alone del
    sole, e l'orizzonte e le stelle tengono il contrasto;
  - **le stelle cadenti**: due stelle con una scia ciascuna, dove la meteora è una stella con
    tre. Nessuna schermata le chiede oggi, ma `ChiaroIcons` le nomina.
- **Tratteggi e cubiche**: l'arco tratteggiato dell'ora blu è scritto trattino per trattino
  (un vettoriale non li ha), e la goccia porta le sue curve.
- **Niente lasciato fuori, per costruzione**: `ChiaroFamilyTest` legge i sorgenti e i layout
  dell'app e fallisce su un disegno di Meteocons nominato lì che la famiglia non ha; e cammina
  il catalogo del cielo, le fasi della luna e i codici del tempo.

### La barra in basso

**Non i disegni pastello.** La barra dice qual è la scheda aperta con una tinta sola: un
disegno coi suoi colori non cambierebbe con lei, perderebbe il sole sulla pillola ambra della
scheda aperta, e direbbe «c'è il sole» dove la barra vuol dire «le previsioni». Restano sagome
a una tinta, ma **nelle forme della famiglia**, disegnate dallo strumento:

- **Cielo**: la luna della famiglia con le sue stelle a quattro punte, al peso di Material
  (linea di 2 dp, 20 dp di disegno). Era la falce di Meteocons con tre stelle a cinque punte:
  la sola delle tre in cui la differenza si vede;
- **Oggi**: il sole coi raggi resta. Il sole della famiglia non li ha, ha un alone, e una
  tinta sola non disegna un alone: senza raggi sarebbe un cerchio. Ora lo disegna lo
  strumento, con le stesse misure, e non deriva più da un disegno di Meteocons;
- **Avvisi**: la campanella di Material resta. Non è meteo, ed è la stessa dei promemoria in
  tutta l'app.

### Le misure

Due inchiostri nuovi sul fondo: il vento `#54889D` 3,71:1 sulla carta e `#A9D3E2` 11,56:1 sul
fondo scuro, la luna eclissata `#B5584A` 4,48:1 e `#E9A196` 8,82:1. Il numero dell'UV sta sul
disco: `#7A4A00`, 4,34:1 sul tono pieno. **Le eccezioni dichiarate crescono di due**, entrambe
segni secondi accanto a uno che tiene il pavimento: l'eco sotto l'orizzonte (1,90:1) e le due
scie esterne della meteora (1,97:1), come sulla tavola. La tabella intera è in DESIGN §13.1.

### Le immagini del README

Rigenerate tutte e sedici: tredici cambiano e sono state guardate una per una; «Esplora»,
l'hero di notte e la notifica, che non mostrano icone meteo, escono identiche byte per byte.
Nessuna nuova: non c'è una schermata nuova.

### Come è stato verificato

- I test di `ui.icons` verdi in locale, con il foglio degli 89 disegni sui due fondi disegnato
  dal renderer della piattaforma e guardato a 96 px e a 32 px, la misura della riga delle ore.
- `ChiaroFamilyTest` in più: i punti dei pollini contati sui pixel, le fasi della luna
  illuminate dal lato giusto, dodici numeri dell'UV che sono dodici disegni.
- Il resto della suite, il lint e l'APK: con la run della PR.

### Cosa resta

In «Aperto», due caselle. La prova sul telefono, e **la famiglia di prima**: i suoi 4 164
file, i suoi strumenti e i suoi test restano nel repo, e le chiavi di `ChiaroIcons` sono
ancora i suoi id. Soprattutto **«Icone meteo» e «Icone animate» nelle impostazioni, e lo stile
delle icone nelle impostazioni dei widget, non cambiano più niente**, e il credito nomina una
famiglia che nessuno schermo mostra: è un interruttore che non fa quel che dice, e va tolto
prima del merge. Non è in questo passo perché toglie tre impostazioni, ed è una decisione del
committente.

## Le icone di Chiaro: la famiglia di prima esce dal repo (committente, 11 dic 2026)

«Sì, togli tutto», alla domanda se togliere in questa stessa PR le due impostazioni delle icone
e Meteocons dal repo. Stesso ramo e stessa PR (#225, in bozza). Cambia «Cosa resta» della
sezione qui sopra, «Le icone di Chiaro: tutta la famiglia»: quel che lì restava nel repo è
uscito, e la casella che lo teneva aperto è chiusa.

### Cosa è uscito

- **I disegni**: i 4 164 `mc3*.xml` e i due interpolatori `mc_ease_*`. `res/drawable` passa da
  4 362 file a 198: gli 89 della famiglia sui due fondi, 16 `ic_*`, le 4 anteprime dei widget.
- **Le quattro tabelle** (`MeteoconsSets`, `ComposedIcons`, `ComposedFalls`, `SkyMarks`) e **i
  dodici strumenti**: i due importatori, i tre compositori, `reanchor.py`, `shipped_icons.py`,
  `svg_paths.py`, `icon_ink.py`, `icon_filmstrip.py`, `diff_against_source.py`,
  `spike_mask_clip.py`. Nessuno strumento rimasto li importava.
- **Otto test**, che tenevano la famiglia di prima: `MeteoconsSetsTest`, `MeteoconScaleTest`,
  `ComposedIconsTest`, `ComposedFallsTest`, `SkyMarksTest`, `AnimatedIconTest`,
  `IconContrastTest`, `WidgetIconsTest`.
- **Le tre scelte**: «Icone meteo» (piene o al tratto) e «Icone animate» nelle impostazioni, lo
  stile delle icone nelle impostazioni di un widget; con loro `WeatherIcons`, `WidgetIcons`,
  dodici stringhe per lingua, e la frase della guida che le nominava. I valori salvati:
  `SettingsStore` li lascia nel file, come fa per le altre chiavi ritirate; `WidgetLookStore`
  toglie la chiave di una card la prima volta che la salva, la dimentica o la rimappa. Nessuna
  migrazione: l'app è in beta, e una chiave che nessuno legge non cambia niente.
- **La macchina delle icone che si muovono**: `MovingIcon`, `MovingIconView`,
  `LocalAnimatedIcons`, e in `TodayHero` il fermo durante il trascinamento del nastro, che
  serviva solo alle icone. **Restano** `LocalMotionPaused`, `PageScrolls` e `ReportScrolling`:
  li legge il cielo disegnato, che continua a fermarsi mentre la pagina scorre.
- **Il credito**: la riga «Set di icone meteo» nelle impostazioni, la frase del README, la riga
  e il file in `licenses/`.

### Le chiavi di `ChiaroIcons`

Un disegno si nomina con il suo id sul fondo chiaro (`R.drawable.ch_*`), e
`ChiaroIcons.onGround` dà quello del fondo su cui sta. `ChiaroFamily`, che lo strumento scrive,
tiene tre cose: `darkOf`, `byName`, `conditions`. I nomi che dicevano «line» sono cambiati:
`conditionDrawing`, `skyJobDrawing`, `moonPhaseDrawing`. `ChiaroFamilyTest` ha una prova in
più: **l'app nomina ogni disegno della famiglia e nessun altro disegno del meteo**, nei due
versi, e nessun file sotto `src/main` porta più un nome della famiglia di prima.

### Quel che il passo ha trovato, e non ha cambiato

**Il sole sulla card Cielo dei widget è sotto 3:1, ed è la cosa più pesante che resta.**
`IconContrastTest` asseriva che il sole tenesse 3:1 sul fondo più chiaro di quella card
(Y 0,169), ed è per quel sole che `SkyInkContrast` vale 4,8 e non 4,6. Il sole della famiglia
nuova lì misura **2,62:1 il contorno e da 4,12 a 2,78 il riempimento**. Il test è uscito con la
famiglia che misurava; al suo posto `ChiaroFamilyTest` fissa lo scarto dichiarato a 2,6, così
non può schiarire senza che un test lo dica. Misurati lo stesso giorno gli altri mattoni su
quel fondo: i toni chiari di tutte le sfumature tengono il pavimento (da 3,66 a 4,68:1), dei
toni pieni solo quello della nuvola (3,05; la goccia 1,78), e 9 contorni su 11 sono sotto. La
tabella è in DESIGN §13.1, con le tre vie d'uscita misurate a settembre e scartate allora. Se
2,6 basta a mezzogiorno lo dice il telefono: è nella casella della prova.

**Tre misure dei widget erano tarate sui disegni di prima**, e i disegni nuovi hanno altri
margini. Non le ho cambiate: sono quelle che il committente ha visto con la prova, e ha detto
che vanno benissimo. I commenti ora portano i numeri della famiglia nuova, misurati sui file
dello strumento:

| | tarata su | la famiglia nuova |
|---|---|---|
| `NowGlyphInk`, la quota di riquadro che l'inchiostro occupa in altezza | 0,69 per ogni disegno | da 0,47 (la luna velata) a 0,88; 0,74–0,78 con la nuvola e quel che cade |
| `NowGlyphShift`, 6 dp, perché l'inchiostro stia sul bordo delle parole | margine a sinistra 9,2% la nuvola, 15,5% il sole | 12,3% la nuvola, 25,6% il disco del sole (13,3% l'alone) |
| `WidgetCardPaddingLeading`, 4 dp | 6,5–9 unità su 64 di margine | 7,1–7,9; la falce della notte serena 29% contro 22,5% |

In pratica, su «A colpo d'occhio» di una riga (glifo di 42 dp): le gocce di una pioggia
finiscono 2–3 dp sotto il piede che la quota calcola, il sole di un rovescio comincia 2–4 dp
sopra la testa, e l'inchiostro di una nuvola sta poco più di un dp dentro il bordo delle
parole (15,2 dp contro i 14 del luogo). È nella casella della prova.

### I documenti

DESIGN §13.1 passa da 633 righe a 129: la famiglia, e in fondo quel che la famiglia
di prima ha insegnato e vale ancora (le ragioni della tabella, la scala delle misure, la regola
dei segni graduati, il fondo che la famiglia non supera). Il racconto di Meteocons, lungo, sta
nella storia del file. §7.1 dice che il cielo si muove e le icone no; §12 nomina
`ChiaroFamilyTest` al posto di `AnimatedIconTest`. STATES §8 descrive i disegni di oggi; VISION
§4.5 registra che l'opzione scelta è la terza; CLAUDE.md ha una regola sola al posto di quella
dei quattro strumenti. Gli archivi di `docs/planning/` e `docs/CHANGELOG-1.0.0.md` restano
com'erano: sono storia.

### Il fermo durante lo scorrimento (committente, lo stesso giorno)

«Verifica nel codice anche i punti dove c'è un controllo che in caso di icone animate attive
bloccava l'animazione durante gli scrolling per evitare lag. Questa cosa non serve più.
Controlla nel codice se c'è ancora e se va rimossa. Dovrebbero essere in più punti.»

**Per le icone non c'è più**, in nessuno dei cinque punti dov'era, tolti in questo passo:

1. `MovingIcon`, che nascondeva il gemello animato mentre la pagina si muoveva;
2. `HourStrip`, che fermava le icone delle sue celle mentre la striscia scorreva;
3. `CompactNow` in `PlaceHeader`, che teneva sempre ferma l'icona della barra;
4. `TodayScreen`, col fermo durante il trascinamento del nastro (`ribbonHeld`) e il fornitore
   attorno all'hero che ne teneva fuori il cielo;
5. `TodayHero`, che avvisava la pagina del dito sul nastro (`onRibbonHeld`).

**Resta lo stesso segnale, e oggi lo legge solo il cielo disegnato.** Due lettori, il canvas di
Oggi (`TodayHero`) e il palco del Cielo (`TonightSky`); quattro punti che lo danno: la lista di
Oggi e il pager tra i luoghi (`TodayScreen`), la lista del Cielo (`SkyScreen`), e ogni
striscia delle ore trascinata di lato (`HourStrip`, con `ReportScrolling` e `PageScrolls`).
**Non l'ho tolto**: non è più la regola delle icone ma quella del cielo (DESIGN §3.5, 15 ott
2026, quando il cielo è diventato uno shader su tutta la tela: «fermo, un solo fotogramma»
mentre la pagina o una sua striscia scorre). Il costo di quello shader su un telefono non è mai
stato letto, e il committente l'ha trovato fluido a occhio il 16 nov 2026 con il fermo in
funzione. Toglierlo cambia il cielo: le nuvole e la pioggia continuerebbero a muoversi mentre
si scorre, e se lo scorrimento ne risente si vede solo su un telefono. È una decisione sua, in
«Aperto».

Quel che è cambiato: il segnale stava in `ui/icons/ConditionIcon.kt`, il file delle icone, ed
è per questo che sembrava loro. Ora sta in `ui/components/SkyPause.kt`, accanto al cielo, e il
commento dice chi lo legge; `PageScrollsTest` lo segue. Nessun comportamento cambia.

### Le immagini del README

Rigenerate tutte e sedici: **cambia solo `settings.png`**, che mostrava «Weather icons» e
«Animated icons»; guardata, le due righe non ci sono più. Le altre quindici escono identiche
byte per byte, ed è la prova che il passo non ha cambiato quel che uno schermo mostra.

`todayFoldable` è caduto due volte con «Compose did not get idle in 60 seconds», nella run
intera e da solo. Non l'ho chiamato lentezza senza la controprova: sul commit di prima, in una
copia a parte, lo stesso test con `todayNow` davanti passa in 49,9 s; su questo albero, nello
stesso ordine, in 50,3 s, e l'immagine è la stessa byte per byte. È un test al limite dei 60 s
su questa macchina, e lo era già.

### Come è stato verificato

- `python tools/draw_icons.py --check`: i 181 file sono quelli che lo strumento disegna.
- In locale, verdi: i test di `ui.icons` (con la prova nuova sui nomi), `PageScrollsTest`,
  `SettingsScreenTest`, i test dei widget, delle notifiche e della guida, `NoRawColorTest`,
  `PaletteDocTest`, `StringsParityTest`, `SettingsStoreTest`, i test di disegno delle
  notifiche; l'APK di debug, che passa da 75 a 69 MB.
- **Il lint passa da 3 696 avvisi a 72**, zero errori: gli altri erano dei disegni usciti.
- La suite intera dell'app in locale non è arrivata in fondo (fermata dopo un quarto d'ora,
  la macchina è lenta): come per i passi prima, la dice la run della PR.
- Non provato: l'APK di release minificato, e niente su un telefono.

### Cosa resta

La prova sul telefono, in «Aperto», con tre punti in più, e una decisione: se il cielo resta
fermo mentre la pagina scorre. **Le animazioni**: il committente le
ha escluse «per ora»; se tornano, tornano sui disegni nuovi, e la macchina di prima (il gemello
fermo sotto ogni icona, il nascondersi mentre la pagina scorre) è nel repo fino al commit
`41bd52b1`.

## Le icone di Chiaro: la revisione delle dimensioni (committente, 11 dic 2026)

Chiesta dal committente dopo la risposta sulle due cose trovate e non cambiate: «Riguardo le
misure sono d'accordo con te e vanno riviste perché erano tarate per le vecchie icone. Ti ho
detto che andavano bene ma non relativamente alla dimensione. [...] per tarare le altre alcune
icone mi ricordo avevano zoom differenti (non so se poi è rimasto così). Fai un controllo
sulle dimensioni. Sui widget se si possono mettere più grandi senza sacrificare il resto del
layout meglio. Verifica anche nell'app.» Nella stessa PR della famiglia.

### Lo «zoom» di prima, e cosa ne è rimasto

**Non è rimasto niente, ed era nei disegni, non nel codice.** L'importatore della famiglia di
prima portava ogni disegno a una media geometrica di 0,69 del suo riquadro, qualunque cosa
mostrasse (11 set 2026): quello era lo zoom diverso per ogni icona. È uscito con i disegni.
Nel codice dell'app non c'è nessuna scala per singola icona, cercata in `ui/icons`, nelle righe
e nei widget: ogni schermo dà al disegno un riquadro e basta.

La famiglia nuova **non è normalizzata, e non deve esserlo**: la nuvola del cielo coperto è la
stessa da cui cade la pioggia, così una fila di ore non salta quando comincia a piovere.
Portare ogni disegno a una misura sola avrebbe ingrandito la nuvola sola e rimpicciolito
quella con le gocce.

### Cosa misuravano i disegni

L'inchiostro di ognuno degli 89, letto sui file che lo strumento scrive (larghezza, altezza e
media geometrica, in quote del riquadro; l'alone del sole è una luce e non conta):

| | larghezza × altezza | media |
|---|---|---|
| le otto fasi della luna | 0,44 × 0,44 | 0,44 |
| il sole da solo (sereno, l'UV e i suoi numeri, l'ora dorata) | 0,49 × 0,49 | 0,49 |
| il fiore dei pollini | 0,51 × 0,50 | 0,50 |
| la notte serena | 0,55 × 0,51 | 0,53 |
| il cielo coperto (la nuvola) | 0,75 × 0,50 | 0,62 |
| pioggia, neve, temporale | 0,75 × 0,74–0,78 | 0,75–0,77 |
| poco nuvoloso di giorno | 0,81 × 0,77 | 0,79 |
| rovesci di neve di notte | 0,75 × 0,88 | 0,81 |

Tutto quel che ha una nuvola riempie il riquadro come la famiglia di prima o di più. **Restava
piccolo solo un corpo da solo**: la tavola disegna un sole, 14,5 unità di raggio, uguale da
solo e accanto a una nuvola, e da solo lasciava vuoti tre quarti del riquadro. Sul confronto
delle immagini del README prima e dopo la famiglia nuova si vede: il sole dell'ora dorata nella
pagina Cielo, quello del «velato» nella barra di Oggi e nel widget di una riga. Una fase della
luna, nel riquadro da 20 dp di una riga dei widget, era un punto di 8,8 dp.

### Cosa è cambiato nei disegni

`alone()` in `tools/draw_icons.py` disegna più grande, attorno al suo centro, un corpo che sta
da solo. Il contorno resta di 2,25 unità: uno spessore solo in tutta la famiglia.

| | era | è |
|---|---|---|
| il sole da solo: sereno, velato, l'UV coi numeri, l'ora dorata | raggio 14,5, 0,49 del riquadro | raggio 18, 0,60 |
| le otto fasi della luna, la luna eclissata | raggio 13 e 14,5 | raggio 18, 0,60 |
| la notte serena, la luna del velato di notte, il sole eclissato, il fiore dei pollini | 0,50–0,55 | un quinto in più, 0,60–0,65 |

56 file su 181. Niente di ciò che ha una nuvola si è mosso, e il sole accanto a una nuvola
resta di 14,5: da solo ha tutto il riquadro, in compagnia lo divide. La media geometrica delle
28 condizioni va ora da 0,60 a 0,81 (era da 0,49). **È un distacco dalla tavola approvata**,
l'unico, e lo dico: la tavola mostrava i disegni uno per uno, non in fila alla misura di uno
schermo. Se sul telefono il sole da solo pare troppo, è un numero nello strumento
(`ALONE_DISC`).

### Nell'app: i gradini restano

`WeatherIconSize` (la striscia 32, le righe 34, la settimana 38, una pagina 42, l'indice della
guida 51) era tarata su disegni a 0,69; i nuovi con una nuvola stanno tra 0,62 e 0,81, quindi
allo stesso riquadro hanno lo stesso inchiostro o più. Mancava solo il corpo da solo, e si
aggiusta nel disegno, non nel gradino: un gradino alzato per il sole avrebbe alzato con lui
ogni nuvola. Dopo il cambio, nella striscia delle ore il sole sereno passa da 15,7 a 19,2 dp
di disco, nelle righe del Cielo e degli avvisi da 16,6 a 20,4, e una fase della luna da 15 a
20,4.

### Nei widget: più grandi dove la card aveva il posto

| | era | è | da dove viene il posto |
|---|---|---|---|
| la striscia delle ore | 32 dp | **36** | i 2 dp d'aria che aveva sopra e sotto |
| la riga dei giorni | 28 | **32** | gli stessi 2 dp |
| la lista delle ore sulla card stretta e alta | 24 | **28** | la riga è di 30 |
| le righe del Cielo | 20 | **22** | la riga è di 24 |
| il disegno accanto al numero, card di una riga | 42 (riga di riferimento) | 42 | non ce n'è |

**La striscia.** La sua altezza è quella su cui ogni riga della card è contata al dp. Provato
con i test del layout: 4 dp in più sulle ore tolgono il chip dell'allerta alla card di
riferimento quattro per due quando ha anche le massime; **2 dp in più sulle ore e 2 sui giorni
tolgono la riga dei giorni** alla card di tre righe larga tre celle (250 × 293) con allerta,
massime e pioggia. Quindi il disegno è cresciuto
dentro i suoi due vuoti: la striscia è alta quanto prima, e nessuna card perde o guadagna una
riga. L'aria tra il disegno e le sue due righe di testo ora è quella del disegno stesso:
l'inchiostro della famiglia non comincia mai sopra 0,066 del riquadro e non finisce mai sotto
0,947 (i rovesci di neve di notte), cioè 2,4 e 1,9 dp a 36; per una pioggia 5,0 e 4,3.
`ChiaroFamilyTest` tiene quei due limiti, così un disegno nuovo non può toccare il testo senza
che un test lo dica.

**La card di una riga non cresce, perché non ha dove.** Il riquadro è centrato sulle cifre
(committente, 8 dic 2026), e la prima cosa che un disegno più grande incontra è la riga del
luogo sopra. Sul disegno da 42 dp della riga di riferimento, sotto la riga del luogo restano
5,0 dp alla nuvola di una pioggia, 3,4 ai rovesci di giorno e **2,0 ai rovesci di notte**,
dove la regola ne chiede 3 (`NowGlyphPlaceAir`: «un dp letto come toccare»). Sulla riga da
96 dp del suo telefono, disegno da 57,9: 4,2 al minimo, e i rovesci di neve di notte finiscono
a 5,6 dp dal bordo della card. `NowGlyphInk` resta 0,69: alzarlo rimpicciolirebbe ogni cielo
per la punta della luna di un disegno, abbassarlo metterebbe quella luna nella riga del luogo.
I suoi disegni sono più grandi lo stesso dove erano piccoli: lì il sole è il sole da solo.

**Lo scarto dal bordo** (`NowGlyphShift`) passa da 6 a 5 dp, con la sua stessa regola: i
disegni più larghi stanno sul bordo delle parole, a 14 dp. I margini dei disegni nuovi sono
più larghi di quelli su cui il 6 era misurato (12,3% la nuvola, era 9,2%): con 6 l'inchiostro
della nuvola stava a 15,2 dp, con 5 sta a 14,2, i rovesci a 13,7, il sole a 17,4. Il dp torna
alla riga del numero.

`WidgetCardPaddingLeading` (4 dp) resta: è il rientro della card, e lo scarto qui sopra è
quello che lo corregge per i disegni.

### Quel che ho guardato e lasciato

- **Il sole accanto a una nuvola** resta di 14,5 unità: nella striscia delle ore il sole
  sereno o velato (18) è ora più grande di quello del «poco nuvoloso» accanto. È la regola
  detta sopra (da solo ha tutto il riquadro), e nelle immagini si legge come un cielo che si
  copre; lo scrivo perché è la prima cosa che l'occhio può notare.
- **La nuvola da sola** (coperto, 0,62) è il disegno più quieto della famiglia. Ingrandirla la
  farebbe saltare rispetto a quella della pioggia nella cella accanto: lasciata.
- **I 2,0 dp dei rovesci di notte** sotto la riga del luogo, sulla riga di riferimento: uno in
  meno della regola. Per rimetterlo servirebbe un disegno da 40 dp per tutti i cieli; non
  l'ho fatto, e va guardato sul telefono (in «Aperto»).

### Le immagini del README

Rigenerate tutte e sedici; **ne cambiano nove**, tutte guardate: `widgets.png` (la striscia a
36 dp, le righe di testo alla stessa altezza di prima al pixel, il sole velato più grande
accanto al numero), `widget-window.png` (le righe del Cielo a 22), `today-now.png`,
`today-foldable.png`, `today-week.png`, `today-day.png`, `today-details.png` (il sole velato
nella barra e nella striscia, quello dell'ora dorata nelle righe), `sky-tonight.png` e
`sky-ahead.png` (il sole dell'ora dorata, la luna piena del calendario). Le altre sette escono
identiche. `todayFoldable`, che il passo prima aveva trovato al limite dei 60 s, questa volta
è passato nella run intera.

### Come è stato verificato

- `python tools/draw_icons.py --check`: i 181 file sono quelli che lo strumento disegna.
- Una prova nuova in `ChiaroFamilyTest`, «the drawings fill their box, and keep the air the
  widgets count on», sul disegno fatto dalla piattaforma: i corpi da soli a 0,60, nessun
  disegno piccolo nel suo riquadro, l'inchiostro delle condizioni dentro 0,06–0,95 in altezza
  e 0,10–0,95 in larghezza. Tre punti di prova di quel file spostati sul disco da 18.
- `NowWidgetLayoutTest` con i numeri nuovi dello scarto (5 dp; 14,2 la nuvola, 17,4 il sole;
  il disegno della card di due celle su riga alta da 55,6 a 56,6 dp, perché lì è la larghezza
  a deciderlo). `TodayWidgetLayoutTest` **non è cambiato di una riga**: le altezze sono le
  stesse, ed è la prova che nessuna card perde o guadagna una sezione.
- In locale, verdi: i test dei widget e di `ui.icons`, `NoRawColorTest`, `PaletteDocTest`,
  `StringsParityTest`, i test delle notifiche e quelli di disegno delle notifiche, il lint
  (0 errori), l'APK di debug.
- Non provato: la suite intera dell'app in locale (la dice la run della PR), l'APK di release
  minificato, e niente su un telefono. **Le misure dei widget sono calcolate e disegnate da
  Robolectric, non viste su One UI**: la prova è sua.

### Cosa resta

La prova sul telefono, in «Aperto», coi punti nuovi di questo passo.

**L'archivio.** Con questa sezione il registro passa le 1 000 righe (1 030), la soglia di «Come
è fatto». Non l'ho archiviato in questo passo: le caselle aperte della prova sul telefono
rimandano a queste sezioni «qui sotto», e archiviarle prima che la prova sia fatta le
sposterebbe sotto i piedi di chi le sta leggendo. Si archivia come passo suo, dopo la prova e
il merge della PR.

## Il cielo resta fermo mentre la pagina scorre (committente, 11 dic 2026)

Il committente, sulla domanda lasciata aperta dal passo che ha tolto la famiglia di prima («Il
fermo durante lo scorrimento»): «direi di lasciare il fermo del cielo mentre la pagina scorre.
Forse evitiamo effetto a scatti indesiderato.» **Il fermo resta com'è**, e nessun codice
cambia: `ui/components/SkyPause.kt`, i due lettori (`TodayHero`, `TonightSky`) e i quattro
punti che danno il segnale.

Le ragioni, che sono anche le mie: il cielo è uno shader su tutta la tela e il suo costo su un
telefono non è mai stato letto; lo scorrimento è stato trovato fluido il 16 nov 2026 col fermo
in funzione, cioè la sola configurazione provata è questa; e quel che il fermo toglie è poco,
perché le nuvole si muovono piano e mentre si scorre l'occhio segue la pagina, non il cielo.
Toglierlo sarebbe stato scambiare una cosa certa con una da misurare, per un guadagno che
nessuno ha chiesto. Si riapre solo con una misura dei fotogrammi su un telefono, se un giorno
qualcuno vede il cielo fermarsi e gli dà fastidio.

## I segni della famiglia nella griglia dei dettagli (committente, 11 dic 2026)

Dopo la revisione delle dimensioni il committente ha chiesto un giro di controllo su icone e
risorse grafiche rimaste indietro. Tre punti trovati, nessuno toccato quel giorno; il giorno
stesso, provato l'APK della CI («va bene»): «Ora fai i punti 1. e 2. […] Il punto 3. aspettiamo
perché vorrei rivedere il layout del widget "A colpo d'occhio" specialmente in formato 4x1».
Questo è il punto 1; il 2 è la sezione qui sotto. Senza compilare in locale, a sua richiesta:
la CI della PR compila e prova.

**Cosa c'era.** Le dieci tessere dei dettagli di Oggi portavano in testa dieci glifi Material
al tratto, in un solo inchiostro, a 20 dp (`MetricIcons`; archivio 05, «Oggi: la seconda
revisione, da app premium», 15 ott 2026). La ragione di allora: dieci disegni colorati di dieci stili, a 34–38 dp, erano
la cosa più rumorosa della pagina, e tinti in un colore due diventavano uguali. Da allora le
stesse grandezze avevano due disegni: il glifo grigio nella griglia e il segno della famiglia
nel giorno aperto e negli avvisi.

**Cosa cambia quella decisione**, e perché: la ragione era i dieci stili e la misura, e non ne
resta nessuna delle due. La famiglia è una mano sola in tre colori pastello, e in testa a una
tessera sta piccola. Quindi i dieci glifi escono (`MetricIcons.kt` cancellato, 487 righe) e la
griglia prende i segni di `ChiaroIcons`, coi loro colori, senza tinta: due gocce per la
pioggia, il fiocco, il sole con «UV», le tre linee del vento, la nuvola, la goccia
dell'umidità, il quadrante della pressione, le barre della nebbia per la visibilità, i tre
sbuffi dell'aria, il fiore dei pollini. L'UV e i pollini **non sono graduati** qui: il numero
lo dice il valore, e a questa misura una cifra sul sole non si legge. Le due tessere della
guida seguono.

**La misura, scelta guardando.** Disegnate le dieci tessere a 20, 22 e 24 dp sui loro fondi
(i due abiti chiari, la carta scura, la tessera in evidenza), con Python ed Edge dai file
della famiglia, senza compilare. I disegni non riempiono il riquadro (0,60–0,75 del lato
lungo): a 20 dp sono 12–15 dp e le lettere «UV» una macchia; **a 24 dp sono 14–18 dp** accanto
a maiuscole di 10, e reggono tutti. L'etichetta tiene la riga: a 360 dp le restano circa 100 dp
(«Qualità aria» ne vuole 77), 61 accanto alla bussola del vento.

**Cosa costa, misurato.** I contorni della famiglia tengono 3:1 sulle due carte; il fondo di
una tessera è un passo più in là. Sul `surfaceContainer` chiaro i contorni stanno fra 2,89:1
(nuvola e nebbia; il sole 2,96) e 4,40; sul `secondaryContainer` chiaro della tessera in
evidenza fra 2,60 e 3,96, tre inchiostri su sette a 3 o più. Sui fondi scuri 3,48 almeno. Il
segno lì non è mai l'unico a dire la cosa: accanto c'è l'etichetta, ed è lei che TalkBack
legge. Lo dichiaro in DESIGN §8.6 e lo metto fra le cose da guardare sul telefono (punto 13
della casella «Tutta la famiglia sul telefono»).

**File.** `ui/components/MetricTile.kt` (il segno senza tinta, `EyebrowIcon` 24 dp),
`ui/today/TodayDetails.kt` (i dieci nomi), `ui/guide/GuideScreen.kt`, `MetricIcons.kt` via;
DESIGN §8.6 e §13.1, `licenses/README.md` (i dieci glifi Material non ci sono più; resta il
segnaposto dei widget), CHANGELOG. Nessuna stringa cambia, nessun test nominava i glifi.

**Cosa resta.** *(a)* Non compilato né provato in locale: la CI della PR è la prima a
compilarlo. *(b)* `today-details.png` del README cambia: va ridisegnata su un runner
(workflow «README screenshots») e guardata; `guide.png` solo se inquadra le due tessere.
**Fatto lo stesso giorno**: la run del workflow sul commit del passo ha compilato e disegnato
le sedici immagini; quindici sono uguali byte per byte a quelle nel repo (anche `guide.png`,
che non inquadra le tessere, e le due dei widget), `today-details.png` è la sola diversa ed è
entrata nel repo dopo averla guardata accanto a quella di prima: i segni a colori si leggono
tutti, più leggeri dei glifi al tratto che sostituiscono (la nuvola, il quadrante e gli
sbuffi sono i più chiari, come dice la misura), e le tessere sono 4 dp più alte in testa.
*(c)* Il punto 3 del giro, l'anteprima di «A colpo d'occhio» nel selettore, aspetta la
revisione del layout 4×1 che il committente vuole fare (casella nuova in «Aperto»).

## Il sole dell'icona dell'app nella luce della famiglia (committente, 11 dic 2026)

Il punto 2 del giro. Il sole dell'ora blu aveva tre raggi (archivio 11, «L'icona nuova: l'ora
blu», 9 nov 2026); il sole della famiglia non ne ha, ha l'alone. Era l'ultimo sole coi raggi
dell'app, con la sagoma della scheda «Oggi». Lo avevo segnalato dicendo che non l'avrei toccato
senza pensarci, perché l'icona segue le regole della serie delle cinque app; il committente ha
detto di farlo.

**Disegnato prima di scegliere**, alle misure vere (288, 96, 48, 32 px; l'icona a tema; la
barra di stato a 24 px), con Python ed Edge dallo script dell'icona:

- **A colori** l'alone regge, e dice l'ora blu meglio dei raggi: a quell'ora il sole è sotto
  l'orizzonte e quel che si vede è un chiarore. Ma **non con l'ambra delle icone**
  (`#FFC95A` al 50%): sul blu del badge, che è il suo complementare, si mescola in un grigio
  (`#A0A8A0` sopra il sole). Quattro luci a confronto; scelta un'ambra più chiara e più forte,
  `#FFE08A` all'80%, che lì resta una luce (`#D9CE9C`).
- **In un solo inchiostro** (icona a tema di Android 13+, barra di stato) senza raggi il mezzo
  disco sulla barra dell'orizzonte si legge come una campana da cucina, e l'alone disegnato ad
  anello come un arcobaleno. **Restano i tre raggi**: un inchiostro non disegna una luce, ed è
  la regola che la sagoma della scheda «Oggi» segue già (DESIGN §13.1).

**Cosa cambia**: `tools/draw_launcher_icon.py` disegna il sole a colori col raggio 14,5 (era
12,5) e l'alone di raggio 24, pieno fino a 0,6 e nullo al bordo, tagliato in cima al suolo così
che la fascia di cielo sotto il sole sia illuminata col resto; proporzione del sole delle icone
(14,5 su 23,5). L'angolo dell'alone è a 27,6 dal centro, dentro la linea chiave (28), e lì vale
zero. Solo `ic_launcher_foreground.xml` cambia nel disegno; `ic_launcher_monochrome.xml` e
`ic_stat_chiaro.xml` cambiano nel commento e basta (verificato sul diff), lo sfondo per niente.
Riletto il file vero dopo averlo scritto, reso alle stesse misure: è il disegno scelto.

**Cosa cambia della decisione del 9 nov**: l'ora blu resta, coi suoi tre segni e il suolo; il
sole perde i raggi dove ha i colori. Delle regole della serie resta tutto, con una eccezione
dichiarata (DESIGN §3.8): l'alone è la sola forma non illuminata dall'alto a sinistra, perché
è la luce; ed è ancora l'unico accento ambra.

**Cosa resta.** *(a)* Va visto sul telefono, sul launcher vero accanto alle altre icone, e
alle misure piccole (punto 14 della casella «Tutta la famiglia sul telefono»): un alone
sfumato a 32 px io l'ho visto solo in un rendering. *(b)* Le altre quattro app della serie
non hanno una luce nel loro segno: se l'alone qui stona accanto alle sorelle lo dice solo il
cassetto delle app. Tornare indietro è una riga nello script (`halo()` fuori, i raggi dentro)
e una sua esecuzione. *(c)* La notifica del README non cambia: l'icona di stato è la stessa.

## «A colpo d'occhio» di una riga: il disegno alto quanto la riga, il numero sopra il luogo (committente, 11 dic 2026)

Il committente, col suo 4×1 davanti: «mettere l'icona a sinistra a tutta grandezza senza la
scritta della località sopra. Deve essere grande fino a lasciare liberi i margini superiore e
inferiore predefiniti e anche a sinistra un margine uguale […]; a destra dell'icona in basso la
località (deve starci come nome massimo "Cavenago di Brianza" più il simbolo del GPS); a destra
sopra la località allineato a sinistra con la località metti la temperatura corrente nella
dimensione come è ora; i testi a destra del widget li lascerei così come sono. […] Dimmi anche
la tua opinione e se non sei d'accordo su qualcosa dimmelo prima di procedere».

### Cosa ho trovato, e dove non ero d'accordo

La direzione sì: è la forma che la card aveva fino al 15 nov 2026, e il luogo sopra la riga
teneva il disegno a quel che restava sotto (42 dp sulla riga di riferimento da 85, 58 sulla sua
da 96), il cielo più piccolo di una schermata dove le altre card disegnano il loro alto quanto
la card. Due cose no, misurate sulle larghezze vere:

- **La frase non resta com'è col luogo a 16 sp accanto al disegno.** «Cavenago di Brianza» col
  segno della posizione è 165 dp a 16 sp. Alla lettera (riquadro da 68 dp a 14 dal bordo) alla
  frase restavano 117 dp sulla sua card da 398, cioè tre righe e niente minima e massima, e
  70 su un 4×1 da 340, sotto il minimo di 104.
- **Il margine uguale va misurato sull'inchiostro, non sul riquadro.** I disegni tengono vuoto
  il 12,3% del riquadro a lato (la nuvola; 20,1% il sole da solo): col riquadro a 14 dp
  l'inchiostro di una nuvola sta a 21–22 dp dal bordo, e 8 dp di parole vanno a un margine che
  non si vede.

Quattro bozzetti sulla sua card (Python ed Edge, coi disegni veri): 1 oggi; 2 la richiesta alla
lettera; 3 il riquadro 8 dp più a sinistra, luogo a 16 sp (frase su 125 dp); 4 come il 3 col
luogo a 13 sp. **Ha scelto la 4.**

### Cosa cambia, e di quali sue decisioni

Cambia, per «A colpo d'occhio» di una riga e per la riga in cima alla card delle ore: «"A colpo
d'occhio" con il layout di "In parole"» (archivio 14, 15 nov 2026), «l'icona cinque dp più
dentro» (archivio 15, 16 nov), e dell'archivio 21 «Il nome della località all'altezza delle
etichette della famiglia» e «La review del giorno: il nome letto per primo» (7 dic), «Il numero
al tetto della famiglia, l'icona più grande» e «L'icona centrata sulle cifre, il numero fermo»
(8 dic). «In parole» non cambia in niente. Di quei giorni restano tre cose: il numero si ferma
ai 34 sp della famiglia, l'inchiostro della card sta tra due margini uguali, e il bordo destro
si riempie nell'ordine di «In parole».

- **Il disegno** è un riquadro alto la riga meno i 14 dp sopra e sotto, centrato: 57 dp sulla
  riga da 85 (erano 42,0), 68 sulla sua (57,9), 54 su 82, 73 su 101. A 6 dp dal bordo
  (`NowGlyphShift` da 5 a 2): l'inchiostro di una nuvola a 13,0 dp sulla riga di riferimento e
  a 14,4 sulla sua. Su due celle di una riga più alta di 89 dp cede larghezza al numero più
  largo (59,6 dp accanto a 34 sp): a 73 avrebbe lasciato il numero a 27,6 sp.
- **Il numero sopra il luogo**, allineati a sinistra, tra i due margini che la riga aveva
  (`rowMargin`, 19,4 dp): la testa delle cifre sotto il bordo alto quanto il piede del nome
  sopra quello basso. Il numero prende l'altezza che resta pagati la riga del nome e 4 dp
  d'aria (`NowRowLineAir`), fino a 34 sp: 29,07 sulla riga da 85 e 26,02 su quella da 82, dove
  erano 29,05 e 26,19, e 34 sulla sua: «nella dimensione come è ora» al decimo. **Il luogo a
  13 sp** (`NowRowPlaceSp`), Regular e in bianco pieno come prima.
- **I testi a destra tengono la larghezza che avevano finché il nome lo consente.** La colonna
  del numero e del luogo è larga quanto la riga del nome, misurata nel carattere del telefono
  col segno e 4 dp di scarto, mai meno del numero più largo e mai meno di quel che lascia alla
  frase la misura di «In parole» (132 dp sul 4×1 da 340, 174 sul suo). Un nome col segno fino
  a 107 dp non sposta niente a destra; uno più lungo prende dalla frase fino al suo minimo di
  104 dp, e oltre viene tagliato. Il suo lascia alla frase **151 dp** sulla sua card (avevo
  detto 155: sono i 4 dp di scarto che ogni misura della famiglia tiene) e sta intero, al dp,
  sul 4×1 da 340 con la frase a 104.
- **La forma**: la riga ha il bordo destro dove le parole accanto al disegno tengono i 104 dp
  della frase e ne lasciano 96 al numero e al nome: da 297 dp sulla riga di riferimento, quindi
  quattro celle su ogni griglia misurata (320 dp su una riga da 101, con 7 di scarto) e mai tre.

### Quel che ho deciso io dentro la variante, da dire

- **`placeLineWidth` torna** (tolta il 7 dic 2026, archivio 21, perché la colonna era diventata
  una larghezza fissa): la riga misura di nuovo, come fino al 15 nov. Una colonna fissa per il
  nome più lungo avrebbe tolto 28 dp alla frase anche a «Milano».
- **Coi dati vecchi** «Aggiornato…» sta sotto il nome ed è l'ultima riga; lo paga il numero,
  fino al suo minimo di 21 sp (sulla riga da 85 le tre righe sono 3,1 dp più alte della card
  tra i margini, che ne cedono metà ciascuno: 17,8 dp; sulla sua il numero è 24,9 sp coi
  margini interi). Sul 2×1 accanto al disegno ha 74 dp e la riga intera verrebbe tagliata
  sulle ore: lì dice l'età da sola, in forma breve («8 h fa», `markerTextFitting`).
- **TalkBack legge la temperatura e poi il luogo**, come sulla card a due righe: la card si
  legge come è scritta. Cambia per questa card la regola del 7 dic (il luogo per primo), che
  resta su «In parole».
- **La riga in cima alla card delle ore** è la stessa: il disegno da 57 dp e il numero a
  29,1 sp, dove teneva 33,2 accanto a 48,4 dp. Il suo conto non cambia (`todayHeroTextHeight`,
  68,7 dp: la riga nuova col numero al minimo ne chiede 66,0), quindi ogni card che disegnava
  la riga della pioggia o i giorni li disegna ancora.
- **L'anteprima del selettore** (`widget_now_preview.xml`) è ridisegnata in questa forma: era
  il punto 3 del giro delle icone, rimandato a questo layout.

### Come è stato verificato

**Niente compilato qui**, per sua indicazione («è molto lento… pusha tutto sulla PR e fai
partire la CI»). I numeri dei test vengono da una copia in Python dei conti, sulle dieci card
di una riga della tabella, a tre misure di carattere, coi dati freschi e vecchi: i due margini
uguali, le righe che riempiono la card al dp, il numero più largo dentro le parole. La CI
compila e prova. `NowWidgetLayoutTest` è riscritto per la riga (il riquadro, lo scarto, il
numero, i margini, la colonna, la forma), `WidgetRowMarginsTest` la disegna e la misura dove
stanno le viste (il riquadro tra i margini e a 6 dp, il numero dopo gli 8 dp, il segno del
luogo sotto la prima cifra, i due margini entro un dp: a quella densità un pixel è mezzo dp,
e tre arrotondamenti stanno tra il conto e le viste), `WidgetReadingOrderTest` tiene l'ordine
di lettura nuovo. DESIGN ha la regola dopo quelle del 7 e dell'8 dic, che restano di «In
parole»; il CHANGELOG dice la forma finale e non i passi.

### Cosa resta

Il telefono, tutto: la casella «"A colpo d'occhio" di una riga col disegno alto quanto la riga,
sul telefono», dieci punti. I due che non so: se il nome a 13 sp sotto un numero a 34 si legge
bene, e il 2×1, dove il nome ha meno posto di prima.

## Gelo stamattina: il mattino che gela non tace più (committente, 12 dic 2026)

**Il caso.** Cavenago di Brianza e Ornago, 12 dic 2026: gelo su prati e vetri delle auto dalle
06:30. La sera prima l'app diceva «Gelo stanotte…»; al mattino l'hero diceva «Sereno dal
pomeriggio, massima 7° verso le 15:00» e i widget «Quasi sereno, sereno dal pomeriggio», senza una
parola sul gelo. Verificato lo stesso giorno sulla risposta di Open-Meteo per Cavenago, registrata
alle 07:52 con le variabili dell'app e passata per il mapper e il motore veri (un test temporaneo,
non nel repository): aria fra −0,3° e −1,7° da mezzanotte alle 10:00, vento 2–8 km/h, suolo
stimato dalla regola fra −3° e −8°; a Linate nebbia gelata da −0 a −1°, a Orio cielo sereno e
−1/0° all'alba. La regola della brina scattava in ogni ora; la frase taceva per due porte, tutte e
due decise: il gradino del gelo è una previsione e tace quando l'ora gela già («lo dice il numero
dell'hero», il test `freezing now is the hero's number` e, dal 9 dic 2026, «05:10 niente, gela già»,
archivio 21, «La frase del mattino e il gelo della sera»), e la frase tranquilla prendeva la brina
del mattino solo con l'aria sopra zero (`takeUnless { airFreezes }`, archivio 21, «Le parole del
gelo, la brina del mattino e la brina sulle card»). Così i mattini più freddi erano gli unici di
gelo che la pagina non nominava, e uno più mite avrebbe detto «Brina stamattina».

**La domanda e il principio.** Il committente aveva in mente che la PR #212 lo facesse già: no,
diceva il contrario (sopra). Poi: i pro e i contro di «Gelo stamattina» contro il numero solo, una
scelta che dia valore aggiunto, nessuna informazione importante del mattino tolta per far posto a
gelo o brina, e il principio che la frase dice quello che viene dopo, con un'eccezione accettata
per brina e gelo, utili da sapere prima di uscire di casa.

**Il conteggio** (zero chiamate): sull'archivio della brina (`tools/measurements/frost-2025-10-01-
2026-11-30.json.gz`, la previsione del giorno stesso, la copertura media dei tre modelli), le regole
di oggi e quella proposta rifatte in Python, ora per ora, lette alle 06:30, 07:30, 08:30 e 09:30;
l'erba a 5 cm come verità a terra, nelle ore che restano del mattino. Lo script è di lavoro e non
sta nel repository: ritrova esattamente i numeri della brina del 10 dic 2026 (alle 06:30, inverno,
Insubria, 104 mattine su 450, giuste 78), che sono il suo controllo. Inverno (dicembre–febbraio),
alle 07:30:

| | Insubria | valli | altopiano |
|---|---:|---:|---:|
| «Brina stamattina», già oggi | 101/450 (22%) | 129/540 (24%) | 95/1080 (9%) |
| «Gelo stamattina», in più | 59/450 (13%) | 103/540 (19%) | 379/1080 (35%) |
| gelo o brina detti, in tutto (col gradino «Gelo, più intenso…») | 36% | 45% | 47% |
| «Gelo stamattina» giusto: l'erba a 0 °C o meno dopo | 58/59 (98%) | 101/103 (98%) | 363/379 (96%) |
| … e l'aria osservata a 0 °C o meno dopo | 95% | 92% | 92% |
| «Brina stamattina» giusta, per confronto | 77% | 83% | 53% |
| mattine con l'erba gelata che la frase nomina: prima → dopo | 40% → 69% | 35% → 66% | 13% → 82% |
| mattine di gelo con un cambio del cielo (che le card cedono) | 25/59 (42%) | 44/103 (43%) | 181/379 (48%) |

Le altre ore nello stesso verso (alle 06:30 in Insubria 12%, giusto 52 su 52; alle 09:30 9%).
D'autunno (ottobre–novembre) il gelo del mattino è raro, dal 2 al 6% delle mattine, giusto dal 93
al 100% delle volte. **I limiti**: stazioni svizzere (la Brianza non c'è: Insubria e valli le più
vicine); l'archivio non ha le precipitazioni, quindi le frequenze sono un tetto (in una mattina di
pioggia o neve la frase dice prima quella) e quante volte la brina o il gelo tolgono la prossima
pioggia non è contato; il cambio del cielo è ricostruito dalla sola copertura, senza velato né
nebbia.

**La decisione** (proposta e accettata: «Ok, implementa la tua proposta»):
1. **«Gelo stamattina»** («Frost this morning») quando nel mattino in corso l'aria dell'ora è a 0
   °C o meno: lo stesso posto e le stesse regole di «Brina stamattina» (`Headline.Calm.morningFrost`,
   con `airFreezes`), da mezzanotte all'ultima ora gelata della notte, alle 10:00 al più; sull'hero,
   sulle card («Quasi sereno, gelo stamattina»), sulla «Finestra» con il meteo dell'ora e nel
   riassunto del mattino. È una frase tranquilla: la pioggia, la nebbia in arrivo, il vento e la
   pioggia possibile vengono prima. Quando l'aria torna sopra zero col suolo ancora gelato lo
   stesso mattino dice «Brina stamattina». Il pomeriggio e la sera restano al numero e al
   gradino («Gelo stanotte»): un pomeriggio a −1° è il numero dell'hero.
2. **La seconda metà, dopo il gelo o la brina**: il cambio del cielo se c'è; altrimenti la
   prossima pioggia (o neve) se c'è, «Brina stamattina, prossima pioggia domani»; la massima con
   la sua ora solo se non c'è nessuna delle due. L'hero stampa la massima sopra la frase: è la
   metà che il gelo può prendere senza che la pagina perda un fatto, e la pioggia di domani non
   la dice nessun altro. Cambia la scelta del 10 dic 2026 (archivio 21, «Le due scelte lasciate al
   committente», punto 2) nel solo caso di un giorno di un cielo, che diceva la massima e taceva la
   pioggia. «Asciutto per i prossimi 7 giorni» non prende il posto della massima.
3. **Le card**: una proposizione dopo la parola del cielo, come per la brina dal 10 dic 2026; il
   gelo prende il posto del cambio del cielo fino all'ultima ora gelata, poi il cambio torna;
   quello che cade resta sempre lui. È la sola vera perdita, contata sopra (dal 42 al 48% delle
   mattine di gelo, il 5–6% delle mattine d'inverno in Insubria e nelle valli), accettata perché alle
   sette il ghiaccio è quello su cui si agisce.

**Cambiano**, dette: la regola «se gela adesso lo dice il numero» per il mattino (9 dic 2026 e
prima: resta per il gradino, che tace, e per il pomeriggio); la frase tranquilla che prendeva la
brina del mattino solo con l'aria sopra zero (10 dic 2026); la seconda metà del mattino di brina di
un cielo solo (10 dic 2026). Non cambiano: la soglia fra gelo e brina, il 6 e il vento della
regola, la sera, le parole della notte.

**Dove sta scritto.** `HeadlineEngine` (`calm`, `Headline.Calm.airFreezes`), `HeadlineText`
(`calm`, `frostRes`), `AlertNotifier.daySentence`, le stringhe IT/EN
(`headline_calm_freeze_morning`, la guida «La frase»); STATES §6 e §7, DESIGN §8.1 (la riga della
brina), VISION §3, il CHANGELOG.

**Come è stato verificato.** I test del motore (`HeadlineEngineTest`: il mattino che gela con la
massima, col cambio, che passa alla brina alle nove, sotto le nubi; la prossima pioggia dopo il
gelo, il cambio prima di lei, la massima con sette giorni asciutti; alle 05:10 il gradino tace e la
frase dice il gelo; la sera che gela resta al gradino), delle parole (`CalmTextTest`, IT), delle
card e della «Finestra» (`WindowWeatherTest`, EN), del riassunto del mattino (`AlertNotifierTest`);
verdi. La registrazione di Cavenago delle 07:52 di stamattina, ripassata col codice nuovo: hero
«Gelo stamattina, sereno dal pomeriggio» alle 07:55, 08:30 e 09:30, card «Quasi sereno, gelo
stamattina» (alle 09:30 «Nuvoloso, …»), «Finestra» «Gelo stamattina»; alle 10:30 «Prossima pioggia
giovedì, massima 7° verso le 15:00». Le immagini del README non cambiano: nella registrazione di
Milano (23 nov 2026, 09:30) nessuna ora del mattino gela, né all'aria né al suolo (il suolo
stimato non scende sotto +3,9°).

**L'ordine delle PR.** Il ramo parte dalla testa della PR #225 (le icone), non ancora unita: da
unire dopo di lei.

## Gelo stamattina: «adesso» è il numero dell'hero (committente, 12 dic 2026)

**La richiesta.** Nella review della PR #226, due punti lasciati «da sapere, non bloccanti»; il
committente ha chiesto un parere e poi: «Sì, aggiungi la correzione del punto 2 alla PR #226».

**1. Di notte, con l'aria già sotto zero, si perde l'ora del minimo: lasciato così.** Dalle 00
alle 06 la frase passa da «Gelo, più intenso verso le 06:00» a «Gelo stamattina» quando l'ora
gela. Chi legge a quell'ora deve sapere che gela, e l'ora del minimo è nella striscia delle ore;
tenerla chiederebbe una soglia nuova («più freddo di quanto?») non misurata: un mezzo grado è
rumore, e alle 07:30 di stamattina avrebbe detto «Gelo, più intenso verso le 08:00» per −1,2°
contro −1,7°, al posto di «Gelo stamattina, sereno dal pomeriggio». È la scelta già fatta per la
brina il 10 dic 2026, da mezzanotte.

**2. Il numero dell'hero e la frase leggevano due fonti: corretto.** Il gradino del gelo e la
frase tranquilla decidevano «gela adesso» sulla riga dell'ora (il valore all'ora intera, fino a
59 minuti prima), l'hero stampa il blocco `current` (il quarto d'ora). Vicino allo zero le due
cose si separano, di solito nell'ora del disgelo del mattino, e la frase poteva dire «Gelo
stamattina» sotto un hero a 1°, o «Brina stamattina» sotto uno a −1°. **Ora «adesso» è il numero
dell'hero** (`report.current.tempC`), per il gradino e per la frase: «Gelo stamattina» sotto 0° o
meno, «Brina stamattina» sopra. Un hero a 0° o meno prima delle 10:00 è un mattino di gelo anche
se le righe non gelano (prima taceva); la regola del suolo resta sulle righe, dove è misurata, e
non cambia. Quante volte succede non si conta: l'archivio ha solo le ore intere. Sulla
registrazione di stamattina non cambia niente (alle 07:52 il blocco era a −1,6°). `−0,4°` si
stampa già «0°» (`Formats.temperature`), e «0°, Gelo stamattina» non stona.

**Dove sta scritto.** `HeadlineEngine` (il cancello del gelo nella scala, `calm`), STATES §7,
DESIGN §8.1. **Come è stato verificato.** Nei test il report d'esempio teneva l'aria attuale del
campione, 18,5°: ora segue la prima ora, come il blocco all'inizio dell'ora (`HeadlineEngineTest.
report`). Un test nuovo, `whether the morning freezes now is the hero's number, not the hour's
row`: la riga a −0,3° col blocco a +1° è «Brina stamattina»; la riga a +0,4° col blocco a −0,6°
sotto un cielo coperto è «Gelo stamattina», dove prima non diceva niente; il gradino legge lo
stesso numero. Il riassunto del mattino (`AlertNotifierTest`) alle 05:00 con il blocco a 0° e a
+0,6°.
