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
    lancia. **Grande** (committente, 16 dic 2026) è oltre 1 000 chiamate pesate o oltre un'ora di
    runner; si scarica in parallelo, entro i limiti al minuto del fornitore, o in più corse.
- **I cerchi** (committente, 16 dic 2026; qui sotto, «Le regole delle misure»):
  - **l'ordine**: Nord Italia → Italia → Europa → mondo. Il **Nord Italia** è il primo cerchio: si
    misura per primo e decide per primo. È fatto dalle otto regioni (Valle d'Aosta, Piemonte, Liguria,
    Lombardia, Trentino-Alto Adige, Veneto, Friuli Venezia Giulia, Emilia-Romagna), che l'app legge
    dalla zona di allerta del luogo (`WarningZoneIndex`). Le stazioni appena oltre confine, nello
    stesso clima (il Ticino, i Grigioni italiani), possono servire da prova; il cerchio dove una
    modifica si applica resta italiano. Non è retroattiva: le regole già entrate restano dove sono;
  - **dove vale una modifica**: solo nei cerchi, e dentro un cerchio nelle fasce (pianura, rilievo,
    montagna), dove la sua misura l'ha fatta vincere; altrove resta quel che c'era. Una modifica che
    vale ovunque si misura in ogni cerchio e non ne peggiora nessuno;
  - **Milano città è una riga di guardia, non un cerchio**: le sue stazioni urbane si stampano in
    ogni misura del Nord, nei periodi in cui ci sono, e una regola che le peggiora oltre il margine
    non entra in pianura. Milano da sola non decide niente;
  - **«vale anche altrove?»**: ogni modifica entrata in un cerchio apre una casella per il cerchio
    successivo.
- **Le decisioni di una misura** (committente, 16 dic 2026):
  - **il minimo**: di norma una cella (cerchio, fascia, giorno di anticipo) decide solo con almeno 3
    stazioni, 1 000 ore per periodo e, per la pioggia, 30 ore bagnate osservate, salvo un minimo
    diverso scritto nel criterio prima dei dati (la nebbia e la brina contano eventi, non ore). Sotto,
    si stampa e non decide;
  - **gli intervalli**: il criterio chiede il margine in ogni periodo che fa decidere e, sui periodi
    insieme, l'intervallo al 95% della differenza (bootstrap a blocchi di 7 giorni consecutivi, gli
    stessi per tutte le stazioni) sopra lo zero;
  - **un'ipotesi caduta si riprova** solo su dati che non esistevano quando il suo criterio è stato
    scritto; sugli stessi dati, cercare sottoinsiemi resta vietato.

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
- **Dal 12 al 15 dic 2026**, senza una fase: il gelo della sera che gela già e la nebbia prima del gelo (PR #227-#229), la review della frase del giorno con il suo piano portato in fondo, le card la sera e la percepita accanto alla parola del cielo (PR #230), la review del README con l'aria del riepilogo (PR #231) e la 2.1.0. Tutto nell'archivio 23 (`docs/planning/23-verso-2.1.0.md`), da «Gelo stanotte: la sera che gela già» a «La 2.1.0». Restano le prove sul telefono di quei giorni.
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
- [x] **Da decidere: «brina adesso» la sera, e il cambio del cielo nel mattino di brina** (archivio
  21, 10 dic 2026, «Le parole del gelo, la brina del mattino e la brina sulle card», «Lasciato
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
- [ ] **«Gelo stanotte» della sera che gela già, sul telefono e dal vivo** (archivio 23, «Gelo
  stanotte: la sera che gela già», 12 dic 2026). Una sera con l'hero a 0° o meno e la notte che
  gela: sull'hero «…, gelo stanotte» in fondo alla frase tranquilla, sulle card «Sereno, gelo
  stanotte», sulla «Finestra» «Gelo stanotte», nel riassunto della sera «Gelo stanotte.» (o
  «Prossima pioggia …, gelo stanotte.»). Prima, con l'aria sopra zero, «Gelo stanotte, minima …»
  o «Gelo domattina, …» come oggi. Una sera sotto zero con la nebbia in arrivo: la nebbia.
- [x] **Da decidere: il gelo della sera sotto la nebbia in arrivo** (archivio 23, «La review di gelo
  e brina: la parola della settimana e quel che il gelo della sera copre», 12 dic 2026). Misurato:
  nella pianura padana il gradino «Gelo stanotte» copre la nebbia in arrivo in una sera di gelo su
  cinque, e la nebbia coperta c'era due volte su tre. Proposta: il gelo dopo la nebbia nella scala.
  Deciso e fatto lo stesso giorno (archivio 23, «Il gelo dopo la nebbia, e la nebbia gelata»); il gelo
  resta sopra l'ombrello di domani.
- [ ] **La nebbia prima del gelo, sul telefono e dal vivo** (archivio 23, «Il gelo dopo la nebbia, e
  la nebbia gelata», 12 dic 2026): una sera con la nebbia in arrivo e la notte che gela, la frase
  «Nebbia verso le …» (o «Nebbia gelata verso le …» con l'aria sotto zero) e il gelo su «Stanotte»,
  sulla riga di domani («gelo al mattino») e nel riassunto della sera; la riga di domani della
  settimana con «gelo al mattino» dopo una notte di gelo, «brina al mattino» dopo una di brina.
- [ ] **«Gelo stamattina» prima della nebbia della sera, sul telefono** (archivio 23, «Gelo
  stamattina prima della nebbia che viene dopo», 12 dic 2026): un mattino con l'hero sotto zero e
  la nebbia prevista nel pomeriggio o in serata, «Gelo stamattina, …» fino all'ultima ora gelata e
  poi «Nebbia verso le …»; una nebbia gelata dello stesso mattino, «Nebbia gelata verso le …».
- [ ] **La frase dopo la review, sul telefono e dal vivo** (archivio 23, «La frase del giorno dopo la
  review: sei correzioni, la brina misurata, il piano del resto», 13 dic 2026). Un temporale in corso
  («Temporale fino alle … circa») e uno senza pioggia («Temporali possibili verso le …»); una pioggia
  del pomeriggio che va oltre la mezzanotte («Pioggia almeno fino alle …»); una pioggia che diventa
  neve, sull'hero e sulle card; un giorno con l'allerta arancione di domani e un temporale oggi (la
  frase dice il temporale, il chip l'allerta dove la card ha una riga), e uno di sole con l'allerta di
  domani («Allerta arancione domani · temporali» sulle card); una card che cambia frase fra due sync
  senza aprire l'app (l'allarme del ridisegno), e quel che costa in batteria in una giornata.
  Dal 14 dic 2026 (archivio 23, «La review della PR #230»): una burrasca in corso che un temporale
  raccoglie («Raffiche fino a …, temporale verso le …», mai «in calo»); un mattino quieto con
  un'ora da ombrello domani sotto un giorno che resta «Nuvoloso» («Prossima pioggia domani», e dal
  picco «Domani ombrello …»); la card che cambia frase entro dieci minuti dal momento giusto a
  schermo acceso, e che continua a cambiarla con il telefono senza rete da più di tre ore.
- [x] **Il piano dei punti rimasti della review della frase** (archivio 23, stessa sezione, «Il piano
  dei punti rimasti», quattordici passi). Chiuso il 13 dic 2026: tutti fatti o chiusi con la loro
  misura (archivio 23, «Il piano della review della frase: la chiusura»). Il 4 detto all'ora, il 5 non
  adottato, il 12a resta «gelo», il 14 il chip «Arancione domani».
- [ ] **La pioggia delle prossime due ore all'ora, e il chip di domani, sul telefono** (archivio 23, «Il
  piano della review della frase: la chiusura», 13 dic 2026). Dove ci sono i quarti, un pomeriggio
  asciutto con la pioggia in arrivo: «Possibile pioggia debole entro un'ora» e, più lontana, «… verso
  le 16:00» all'ora tonda (dal 14 dic 2026 l'inizio è una possibilità e non dice «almeno fino alle…»:
  archivio 23, «La review della PR #230»); sotto la pioggia, «La pioggia potrebbe smettere entro un'ora», con «poi riprendere»
  se la scheda mostra una pausa; la nota della scheda («anche di un'ora»). Sulle card, un giorno con
  l'allerta solo di domani: «Arancione domani» col segno, e sul 4×1 largo senza il segno se la riga
  è stretta; TalkBack legge «Allerta arancione domani».
- [ ] **Le card la sera, sul telefono** (archivio 23, «Le card: la coppia della sera e i numeri della
  frase», 13 dic 2026, e «… la coppia della sera a parole», 14 dic 2026). Dopo il tramonto, con la
  coppia accesa: a parole su ogni card, «Notte … · domani …» sul 4×1 del committente, «Stanotte …» su
  un 2×2, e a mezzanotte di nuovo le frecce del giorno, senza aprire l'app; una notte di gelo «Gelo
  stanotte» senza il numero sopra la coppia, «Gelo stanotte, minima …» dove la coppia è spenta; un
  giorno di caldo «Domani caldo, percepiti …»; il nome e la nota «Massima e minima» nelle impostazioni
  del widget; un carattere di sistema più grande, dove la coppia scende alla forma più corta.
- [ ] **La percepita accanto alla parola del cielo, sul telefono** (archivio 23, «L'hero: la percepita
  accanto alla parola del cielo», 14 dic 2026): «Sereno · percepiti −1°» sulla stessa linea di base,
  e la riga sotto «Massima … · minima …» o la sera «Stanotte … · domani …»; col testo al 130% una
  parola lunga che manda la percepita su una riga sua; il nastro trascinato, dove la percepita si fa
  da parte e niente si sposta; TalkBack.
- [ ] **L'aria del riepilogo, sul telefono** (archivio 23, «La review del README contro l'app, e l'aria
  del riepilogo», 15 dic 2026): il riepilogo del mattino di un luogo in Europa dice dell'aria lo
  stesso numero del riquadro di Oggi, con la stessa frase.
- [ ] **La 2.1.0 sopra la 2.0.0, sul telefono** (qui sotto, «La 2.1.0 pubblicata», 15 dic 2026):
  l'APK della release installato sopra la 2.0.0; restano i luoghi, gli avvisi scritti, i widget
  sulla schermata home con le icone nuove e le impostazioni; la versione nelle impostazioni dice
  2.1.0.
- [ ] **Il gelo senza l'ora, sul telefono** (archivio 23, «Il gelo senza l'ora della minima», 13 dic
  2026): una sera di gelo, «Gelo stanotte, minima …» dal picco e «Gelo stanotte» dal tramonto; dopo
  mezzanotte con l'aria sopra zero «Gelo stamattina»; il riassunto della sera con «Stanotte minima … ·
  Gelo: …» in una riga o impilata dove le frasi si incontrano; la nebbia in arrivo per parte del giorno.
  Le caselle qui sopra del 9–12 dic 2026 sul gelo e sulla nebbia descrivono le forme di allora, con
  l'ora («minima … verso le …», «più intenso verso le …», «Nebbia verso le …»): le stesse situazioni
  dicono ora le forme senza l'ora, e la prova è quella.
- [ ] **Il feed vuoto dell'aria, dal vivo** (qui sotto, «L'aria a zero: il feed vuoto non è uno
  zero», 15 dic 2026): la prossima volta che Open-Meteo serve tutti gli inquinanti a zero, Oggi
  senza la scheda dell'aria e senza quella del polline, e il riepilogo del mattino senza la riga
  dell'aria. Non si può provocare: il 15 dic 2026 il feed è tornato prima che la regola fosse
  scritta. Fino ad allora la tengono i test, sui valori serviti quel giorno.
- [ ] **La registrazione principale del README in un mattino sereno** (qui sotto, «Le immagini del
  README: il giorno si sceglie, i dati no», 15 dic 2026, punto 1): un mattino sereno con la sera e
  la notte serene dietro, **prima delle 12**, `python tools/record_readme_data.py` (o il workflow
  `README screenshots` con `record: main`, e la registrazione dal suo artifact); guardare la
  scheda dell'aria; `MilanRecording.night` alla sera di quel giorno; riallineare i test che
  leggono i fatti della sera del 23 nov (19 in 9 classi, contati lì) e rilanciare la suite intera;
  ridisegnare tutte le immagini, guardarle, e riscrivere nel README i testi alternativi che
  descrivono il cielo di allora. `MilanGoldenHour` va ripresa lo stesso giorno, o resta di un
  giorno suo.
- [ ] **Una scena di pioggia al posto dell'hero di notte** (stessa sezione, punto 4): in un giorno
  di pioggia vera, `python tools/record_readme_data.py --scene rain`, un `Recording("readme/rain")`
  accanto a `MilanGoldenHour`, l'immagine dell'hero disegnata da lì al posto di `today-night.png`,
  con la sua didascalia. Se la principale nuova ha già la sera serena, si decide allora quale
  delle due immagini di Oggi cede il posto.
- [ ] **Il workflow che registra, lanciato una volta** (stessa sezione, «Non verificato»):
  `README screenshots` a mano con `record: golden`, quando è su `main`: la registrazione
  nell'artifact `readme-recording`, le immagini in `readme-screenshots`.
- [ ] **La riverifica delle regole che leggono più modelli** («Come è fatto», «Le misure»; qui sotto,
  «Le regole delle misure»): la nebbia dei due modelli (17 nov 2026), il cielo dei tre (22 nov 2026)
  e la brina sulla loro copertura (2 dic 2026), rimisurate entro un anno dall'entrata, o prima se la
  sonda vede cambiare uno dei loro modelli.
- [ ] **La pioggia di ICON-CH2 e di ICON-2I sul rilievo e in montagna dal giorno 3** (qui sotto, «I
  modelli a km al Nord: il verdetto»): lo step che il criterio apre. Prima del disegno, la misura che
  manca: `best_match` con la sua soglia del 20%, com'è servito, contro gli stessi pluviometri. Non si
  comincia senza il via del committente.
- [ ] **Un archivio di quel che le fonti non tengono** (qui sotto, «Il Nord prima di tutto», punto 2):
  le stazioni di ARPA Lombardia, che l'API tiene circa sette mesi, e la probabilità di pioggia di
  ICON-CH2, se l'archivio delle previsioni non la tiene. Prima di luglio 2027, o l'inverno 2026-27 di
  Milano città è perso.
- [ ] **La minima della pianura nella temperatura dal secondo giorno** (stessa sezione, punto 3; qui
  sotto, «La minima della pianura: il criterio, scritto prima dei dati»): il criterio è scritto; si
  scarica l'inverno 2026-27 a marzo 2027 (Milano città prima di luglio, quando l'API di ARPA
  Lombardia lo perde), si stampa, e si decide a settembre 2027 con l'estate.
- [ ] **La probabilità di pioggia di un ensemble a km, al Nord** (stessa sezione, punto 4): dopo
  l'estate 2027, con l'archivio del punto 2.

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

Riletto il 15 dic 2026, all'archivio 23, con la 2.1.0: le caselle nate dal 12 dic 2026 rimandano all'archivio 23 (`docs/planning/23-verso-2.1.0.md`); nessuna fase è attiva; restano aperte 32 caselle: dodici prove dal vivo o misure che aspettano il tempo o la stagione (la nebbia dei due modelli, l'hero nelle ore da 0,1 mm, «Velato», la brina, i rovesci possibili, e la prossima estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre modelli; i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, il cielo d'inverno contro il satellite, che aspetta febbraio 2027), la causa del crash nativo dei test di debug, e diciannove prove sul telefono, che la 2.1.0 pubblica senza aspettare (archivio 23, «La 2.1.0», «Che cosa questa versione pubblica senza una prova sul telefono»): quelle dell'8-10 dic 2026 («Aggiornato…» con il testo grande, il gelo dell'ora dopo l'alba, le parole del gelo, TalkBack), quelle del 10-12 dic 2026 (le due notifiche, le righe dopo Material 3 1.5, tutta la famiglia delle icone, «A colpo d'occhio» di una riga, «Gelo stamattina») e quelle di questo periodo (il gelo della sera e la nebbia prima del gelo, la frase dopo la review, la pioggia delle prossime due ore all'ora, le card la sera, la percepita accanto alla parola del cielo, l'aria del riepilogo, il gelo senza l'ora); nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 12 dic 2026, all'archivio 22 (il registro aveva passato le 1 000 righe, a PR #225 e #226 unite): le caselle nate dal 10 dic 2026 rimandano all'archivio 22 (`docs/planning/22-dicembre-10-12.md`); nessuna fase è attiva; restano aperte la causa del crash nativo dei test di debug, le prove sul telefono di questi giorni (la notifica coi caratteri grandi su Android 17 o un Pixel, la notifica del README sul modello di Android 17, le righe e lo scorrimento dopo Material 3 1.5, tutta la famiglia delle icone, «A colpo d'occhio» di una riga, «Gelo stamattina» sul telefono e dal vivo) e quelle del 10 dic 2026 (il gelo dell'ora dopo l'alba e la sera che non tace; le parole del gelo, la brina del mattino e sulle card), «Aggiornato…» con il testo grande su un 4×1 basso e le prove con TalkBack, le prove dal vivo delle fasi passate (la nebbia dei due modelli, l'hero nelle ore da 0,1 mm, «Velato», la brina, i rovesci possibili, e la prossima estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre modelli), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 10 dic 2026, all'archivio 21 (il registro aveva passato le 1 000 righe): le caselle nate dal 7 dic 2026 rimandano all'archivio 21 (`docs/planning/21-dicembre-7-10.md`); nessuna fase è attiva; le prove sul telefono fino all'8 dic 2026 sono state segnate fatte dal committente il 9 dic 2026; restano aperte le prove sul telefono del 10 dic 2026 (il gelo dell'ora dopo l'alba e la sera che non tace; le parole del gelo, la brina del mattino e sulle card), «Aggiornato…» con il testo grande su un 4×1 basso e le prove con TalkBack, le prove dal vivo delle fasi passate (la nebbia dei due modelli, l'hero nelle ore da 0,1 mm, «Velato», la brina, i rovesci possibili, e la prossima estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre modelli), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 7 dic 2026, all'archivio 20 (il registro aveva passato le 1 000 righe): le caselle nate dal 4 dic 2026 rimandano all'archivio 20 (`docs/planning/20-dicembre-4-7.md`); la Fase 21 non si fa, e al suo posto sono entrate la frase sulla riga di oggi e la riga della sera dell'hero, con la loro prova sul telefono; nessuna fase è attiva; restano aperte le prove sul telefono del 20.6 (con le card dei pericoli), del cielo dei widget, delle notifiche che vanno a capo e quelle più vecchie (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), le prove dal vivo delle fasi passate (la nebbia dei due modelli, l'hero nelle ore da 0,1 mm, «Velato», la brina, i rovesci possibili, e la prossima estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre modelli), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 4 dic 2026, all'archivio 19, a Fase 20 chiusa (il registro aveva passato le 1 000 righe): le caselle nate dal 2 dic 2026 rimandano all'archivio 19 (`docs/planning/19-dicembre-2-4.md`), dove sta anche la descrizione degli step della Fase 21, pianificata e non iniziata; nessuna fase è attiva; restano aperte la prova sul telefono del 20.6, una prova sul telefono più vecchia (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), le prove dal vivo delle fasi passate (la nebbia dei due modelli, l'hero nelle ore da 0,1 mm, «Velato», la brina, e la prossima estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre modelli), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 2 dic 2026, all'archivio 18, a Fase 19 chiusa (il registro aveva passato le 1 000 righe): le caselle nate dal 23 nov 2026 rimandano all'archivio 18 (`docs/planning/18-novembre-23-dicembre-2.md`); nessuna fase è attiva; restano aperte una prova sul telefono (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), le prove dal vivo delle fasi passate (la nebbia dei due modelli dopo il 30 novembre, l'hero nelle ore da 0,1 mm, «Velato», e la prossima estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre modelli d'estate) e una della Fase 19 (la brina, dal vivo, quest'inverno), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 23 nov 2026, all'archivio 17, a Fase 18 chiusa (il registro aveva passato le 1 000 righe): le caselle nate dal 19 nov 2026 rimandano all'archivio 17 (`docs/planning/17-novembre-19-23.md`); nessuna fase è attiva; restano aperte due prove sul telefono (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), le prove dal vivo delle fasi passate (la nebbia dei due modelli dopo il 30 novembre, l'hero nelle ore da 0,1 mm, «Velato», e la prossima estate il temporale senza la soglia, il temporale possibile e i rovesci) e una della Fase 18 (il cielo dei tre modelli d'estate e nella nebbia), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 19 nov 2026, all'archivio 16, a Fase 17 chiusa (il registro aveva passato le 1 000 righe): le caselle nate dal 17 nov 2026 rimandano all'archivio 16 (`docs/planning/16-novembre-17-19.md`); nessuna fase è attiva; restano aperte due prove sul telefono (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), sei prove dal vivo (la nebbia dei due modelli dopo il 30 novembre, l'hero nelle ore da 0,1 mm, «Velato», e la prossima estate il temporale senza la soglia, il temporale possibile e i rovesci) e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia, e il temporale dedotto dalla CAPE ne è uscito, fatto. Riletto il 17 nov 2026, all'archivio 15, dopo il merge della review del motore (PR #181): le caselle nate dal 16 nov 2026 rimandano all'archivio 15 (`docs/planning/15-novembre-16-17.md`); nessuna fase è attiva; restano aperte una prova sul telefono (l'icona di «A colpo d'occhio» più dentro), tre prove dal vivo (la nebbia dei due modelli dopo il 30 novembre, l'hero nelle ore da 0,1 mm, il temporale senza la soglia la prossima estate), il cielo d'inverno contro il satellite, che aspetta febbraio 2027, e «Velato», misurato e rimandato a una sessione sua, con il passo scritto nell'archivio 15; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge, gli avvisi ufficiali fuori dall'Italia e, dal 17 nov 2026, il temporale dedotto dalla CAPE. Riletto il 16 nov 2026, all'archivio 14, a registro chiuso: le caselle nate dal 12 nov 2026 rimandano all'archivio 14 (`docs/planning/14-novembre-12-16.md`); la Fase 16 e la Fase 14 sono chiuse e nessuna fase è attiva; restano aperte una prova sul telefono (quel che cade nell'hero del Cielo) e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia, che non sono lavoro finché il committente non lo dice. Riletto il 12 nov 2026, all'archivio 13, all'inizio del 16.11: le caselle nate dal 12 nov 2026 rimandano all'archivio 13 (`docs/planning/13-novembre-12.md`), la descrizione degli step della Fase 16 resta nell'archivio 11 (16.11 aperto: «Fase 16», «Gli step»); restano aperte le prove sul telefono (la revisione di Oggi, l'hero, 16.8, 16.9, e 16.10 che decide se «Punta il telefono» si tiene), il peso della cifra da confermare, la trasmissione di Gadgetbridge decisa e da fare, 14.12 in attesa e il cielo d'inverno contro il satellite; due proposte non decise, la nebbia, il temporale e la meteora nella finestra e nell'hero del Cielo, e il fuso della macchina nelle immagini dei widget del README. Riletto il 12 nov 2026, all'archivio 12, all'inizio del 16.8: le caselle nate dal 10 nov 2026 rimandano all'archivio 12 (`docs/planning/12-novembre-10-11.md`), la descrizione degli step della Fase 16 resta nell'archivio 11 (16.8–16.11 aperti: «Fase 16», «Gli step»); restano aperte le prove sul telefono (la revisione di Oggi, l'hero, le due caselle del 16.4, 16.5, 16.6, 16.7, la notte bianca), il peso della cifra e «Costellazioni» accesa da confermare, la trasmissione di Gadgetbridge decisa e da fare, 14.12 in attesa e il cielo d'inverno contro il satellite; due proposte non decise, la nebbia, il temporale e la meteora nella finestra e nell'hero del Cielo, e il fuso della macchina nelle immagini dei widget del README. Riletto il 10 nov 2026, all'archivio 11, all'inizio del 16.3: le caselle nate dal 2 nov 2026 rimandano all'archivio 11 (`docs/planning/11-novembre-2-10.md`), dove sta anche la descrizione degli step della Fase 16 (16.3–16.11 aperti: «Fase 16», «Gli step»); restano aperte le prove sul telefono (la revisione di Oggi, l'hero, 16.1, 16.2), il peso della cifra da confermare, la trasmissione di Gadgetbridge decisa e da fare, 14.12 in attesa e il cielo d'inverno contro il satellite; una proposta non decisa, la nebbia, il temporale e la meteora nella finestra e nell'hero del Cielo. Riletto il 2 nov 2026, all'archivio 10, con la 2.0.0: le caselle chiuse dal 29 ott 2026 (15.13, 15.14) rimandano all'archivio 10 (`docs/planning/10-verso-2.0.0.md`); restano aperte 14.12, in attesa, e il cielo d'inverno contro il satellite, che aspetta dicembre; nessuna proposta non decisa. Riletto il 29 ott 2026, dopo la rilettura della Fase 15: aperte 15.13 e 15.14, la coda; e come prima 14.12, in attesa, e il cielo d'inverno contro il satellite, che aspetta dicembre; nessuna proposta non decisa. Riletto il 29 ott 2026, all'archivio 09: le caselle della Fase 15 sono tutte chiuse (in `docs/planning/09-ottobre-28-29.md`), restano aperte 14.12, in attesa, e il cielo d'inverno contro il satellite, che aspetta dicembre; nessuna proposta non decisa. Riletto il 28 ott 2026, all'archivio 08, lo stesso giorno dell'apertura della Fase 15: le caselle sopra sono della Fase 14 (14.12 in attesa) e della Fase 15 (in `docs/planning/08-ottobre-27-28.md`), nessuna proposta non decisa. Riletto il 27 ott 2026, all'archivio 07: le caselle della Fase 14, nessuna proposta non decisa. Fino al 26 ott 2026 nessuna casella aperta (riletto il 22 ott 2026, all'archivio 06):
le ultime chiuse quel giorno stanno in `docs/planning/06-ottobre-20-22.md`, «Cielo: la finestra
reale nella card Stanotte», «Il widget «Momenti del cielo» va via», «Le notifiche: ogni riga nella
forma che sta in una riga», «Il widget «Le prossime ore» va via».

---

## Registro dal 15 dic 2026, dopo l'archivio 23

## La 2.1.0 pubblicata (committente, 15 dic 2026)

**La richiesta.** «Ho unito le due PR, crea il tag v2.1.0».

**Il tag c'era già.** Unite la #231 e la #232, `v2.1.0` era su `origin` prima che qui si creasse:
punta al merge della #232 su `main` (`8b7df95d`), ed è nato con una release del committente
(l'autore è lui, non il workflow), pubblicata alle 12:01 (11:01:32Z), un secondo prima che
`release.yml` partisse. Non è stato ricreato né spostato. Cambia
l'archivio 23 (`docs/planning/23-verso-2.1.0.md`), «La 2.1.0», «Il tag», che lo diceva «creato da
qui per delega»: lo ha creato il committente, come `v2.0.0`.

**Che cosa ha fatto `release.yml`.** Partito dal tag, verde in dodici minuti (11:01–11:13Z): i test,
il lint, l'APK firmato con la chiave vera. La release creata a mano aveva il testo vuoto e nessun
file; il workflow l'ha riempita con la sezione `[2.1.0]` del CHANGELOG (119 righe) e con
`chiaro-v2.1.0.apk` (8,5 MB), `chiaro-v2.1.0.apk.sha256` e `mapping-v2.1.0.txt`. Per quei dodici
minuti la pagina dell'ultima release è stata vuota: un tag spinto da riga di comando non la crea
prima che i file ci siano.

**Verificato sul file pubblicato**, scaricato dalla release: il checksum corrisponde
(`sha256sum -c`); il certificato di firma è quello del README (SHA-256 `7B:05:E2:47…8E:7B:22`,
`apksigner verify --print-certs`); il pacchetto è `com.callbackdev.chiaro`, `versionCode` 4,
`versionName` 2.1.0, minSdk 33, targetSdk 37.

**Non verificato.** L'aggiornamento vero, la 2.1.0 installata sopra la 2.0.0 su un telefono: una
casella in «Aperto».

## L'aria a zero: il feed vuoto non è uno zero (committente, 15 dic 2026)

**La richiesta.** Dalla review delle immagini del README, lo stesso giorno: una registrazione di
Milano delle 13:15 portava «Qualità dell'aria 0 · Aria pulita». «Fai un'analisi del problema degli
inquinanti dell'aria e verifica se è un problema noto di OpenMeteo o se quei dati non sono più
erogati dal servizio», poi: «Prepara la protezione su un ramo separato. Fatta in modo che non
compaia la scheda solo se i dati sono veramente mancanti, se i dati sono invece veramente a 0
deve comunque uscire la scheda». La issue a Open-Meteo non si apre (sua decisione: «magari è una
cosa che si risolve nei prossimi giorni»; si è risolta lo stesso pomeriggio).

**Che cosa è successo.** Dal 14 dic 2026 alle 11:35 UTC al 15 dic alle 13:29 UTC Open-Meteo ha
servito 0 per ogni inquinante del modello europeo dell'aria (`cams_europe`: PM2.5, PM10, NO₂,
ozono, SO₂, CO, polveri) e 0 per l'indice europeo; l'indice USA, che è una media sulle 24 ore,
è sceso in un giorno (a Milano da 136 a 19 nelle 24 ore del 14, poi 0). In tutto il dominio
(Milano, Berlino, Madrid, Reykjavik, Istanbul, Mosca, Il Cairo), non fuori (New York, Tokyo), e
non nel modello globale
(`domains=cams_global`, Milano a 51 nelle stesse ore). Il servizio non è dismesso: i due run
giornalieri del 14 e del 15 erano stati scritti vuoti, ogni inquinante un file di 267 680 byte
nel bucket pubblico dove i giorni prima ne aveva da 10 a 18 MB, la stessa misura del polline
d'ontano, che d'inverno è tutto zeri. Uno zero scritto è un valore, non un null. Alle 13:29 UTC
del 15 il run è stato riscritto e le ore del buco riempite. Nessuna issue né discussione sul
repository del fornitore in quei due giorni; il precedente è la #2331 del 15 nov 2026, lo stesso
feed fermo a un run vecchio per uno scaricamento fallito da Copernicus.

**Che cosa ha detto l'app.** Per circa 26 ore, in Europa: «0 · Aria pulita» su Oggi, la stessa
riga nel riepilogo del mattino del 15, e 0 nelle regole dei lettori che leggono l'aria. A Milano
l'aria di quelle ore, letta dopo il riempimento, era fra 49 e 80 sulla scala europea.

**La misura.** Diciotto luoghi, 92 giorni prima del buco (13 set – 13 dic 2026), 39 744 ore, con
l'aria più pulita che il fornitore abbia (Tahiti, McMurdo, Punta Arenas, Kiruna, Reykjavik,
Tromsø, Tórshavn, Lerwick, Zermatt, Nuuk, Honolulu, Hobart, Anchorage) accanto a Milano, Berlino,
Lisbona, New York e al bordo del dominio europeo. 18 richieste all'API dell'aria da qui, una
volta, più altrettante per il monossido.

| | minimo | ore a zero |
|---|---|---|
| indice europeo | 6 | 0 |
| indice USA | 9 | 0 |
| ozono | 0,0 | molte (di notte in città) |
| monossido di carbonio | 39 µg/m³ | 0 |

**La regola.** Uno zero vero deve restare a schermo, quindi lo zero dell'indice da solo non
decide niente. Decide un gas che nell'aria vera non manca mai: il monossido di carbonio, che
torna nella richiesta dell'aria (era uscito il 17 nov 2026 con gli altri cinque inquinanti,
perché nessuno lo leggeva) come testimone e non come numero da stampare. Il feed è vuoto quando
il monossido è esattamente 0 **e** uno dei due indici è 0 con lui (`WeatherReportMapper.isEmptyFeed`):
l'indice europeo cade a 0 dalla prima ora di un run vuoto, quindi la regola vale anche nel primo
giorno, quando l'indice USA sta ancora scendendo ed è una media di ore vere e ore vuote. Con un
feed vuoto il report non ha aria e non ha polline (i pollini sono colonne della stessa risposta:
i loro zeri direbbero «Nessuno»), e quindi le due schede non si disegnano, la riga del riepilogo
non si scrive e la variabile delle regole non si risolve, come per ogni report senza aria. Un
indice a 0 con il monossido presente è lo zero dell'aria e si stampa. E il monossido a 0 con gli
indici in piedi non nasconde niente: è il dubbio del committente a regola scritta («non vorrei
che quel valore sia a zero ma i dati aqi corretti e non mi visualizza la scheda»), ed è il motivo
per cui il testimone non decide mai da solo.

**Dove non regge.** Una risposta senza il monossido (una in cache da prima di questo cambio) è
creduta com'è, zero compreso. Un run con alcuni inquinanti vuoti e altri no passerebbe, perché
gli indici non sarebbero 0. Che i pollini di un run vuoto siano a zero è dedotto dai file (tutti
alla misura del vuoto), non visto: a dicembre sono a zero comunque. E uno zero vero la misura non
l'ha mai incontrato: la regola lo tiene aperto, non lo ha visto passare.

**Il peso.** L'aria passa da 8 a 9 variabili e resta 1 chiamata (una richiesta pesa di più solo
oltre le dieci): la somma del fetch resta 9,1. Misurato sulla richiesta dell'app com'è ora, il
contatore del fornitore la conta 1 (`X-RateLimit-Cost: 1.0`). La lista entra nella chiave della cache
(`OpenMeteoAirQualityApi.REQUEST`): una voce presa con la lista di prima non è un colpo fresco e
si richiede.

**Non fatto.** Il ripiego sul modello globale quando l'europeo è vuoto: 45 km invece di 11, numeri
diversi, e senza polline; un numero di un altro modello al posto di una scheda che manca non è
stato chiesto.

**Verificato.** I test del mapper sui valori serviti durante il buco, letti quel giorno (Milano,
15 dic 13:00: 0, 0, 0,0; l'ora delle 23:00 UTC del 14: indice europeo 0 con l'USA ancora a
19), sullo zero vero, sulla risposta senza testimone, sul monossido a zero da solo, e sul nome
del campo letto dalla risposta del fornitore com'è scritta (un nome sbagliato lascerebbe il
testimone a null e il feed vuoto creduto). Verdi i test di `:core:domain` (602), `:core:data`
(358) e `:core:sync` (60); quelli di `:app` qui non sono arrivati in fondo (la macchina li ha
fermati per la memoria, senza un test caduto fin lì) e girano nella CI della PR. **Non
verificato**: il buco dal vivo con questa versione, perché il feed è tornato prima che fosse
scritta; una casella in «Aperto».

## Le immagini del README: il giorno si sceglie, i dati no (committente, 15 dic 2026)

**La richiesta.** «Fai una review degli screenshot che compaiono nel README.md»: sono veri ma non
fanno vedere «quello che realmente l'app può visualizzare. Intendo schermate più belle e
accattivanti. Ad esempio la schermata Cielo di ora fa vedere solo la luna e non si vedono stelle
perché c'è copertura di nuvole al 48%». Chiedeva se sostituirne alcune, senza farne di più, e
proponeva dati di Milano inventati con una nota nel README che lo dicesse. Poi, sul parere qui
sotto: «Sì, procedi con la nuova registrazione e l'esploratore al posto della guida. Fai tutti e
4 i punti».

**Il parere, che è diventato la regola.** La diagnosi è giusta, il rimedio no. Una sera coperta
ritratta bene fa sembrare povera un'app che di sera serena disegna le stelle, i pianeti e tre
verdetti buoni; ma i dati inventati tolgono al README la frase che lo distingue («from real
data»), vogliono una nota sotto ogni immagine, e lo stesso risultato si ha scegliendo il giorno.
Quindi **«No invented data» resta**, e accanto entra: **il giorno e l'ora di una registrazione si
scelgono per quel che mostrano; quel che il fornitore ha risposto non si tocca mai** (`CLAUDE.md`,
«README screenshots»; il README lo dice sotto le immagini). Cambia la regola del 25 set 2026 in un
punto solo: prima si riregistrava solo quando alla registrazione mancava un campo.

**I quattro punti.**

1. **La registrazione principale in un mattino sereno. Non fatta: una casella.** La prova è
   stata fatta: Milano registrata il 15 dic alle 13:15, serena al 3%, e tutte le immagini
   disegnate da lì (non entrate nel repo). Viene quel che si voleva: l'hero sereno con «Next rain
   Thursday», tre verdetti «Great», il Cielo stellato, l'esploratore con Saturno, la luna al 36% e
   le costellazioni, la settimana dal sole alla pioggia. Tre cose l'hanno fermata. Il riepilogo
   del mattino è l'allerta trovata nel momento della registrazione, e fuori dalla sua finestra
   (6–12) `notificationSummary` cade: la principale si registra **prima delle 12**. La scheda
   dell'aria diceva 0: era il feed vuoto di quel giorno (qui sopra, «L'aria a zero»). E la
   registrazione principale è la Milano che leggono una trentina di test dell'app
   (`MilanRecording`): misurato su tutta la suite con quella del 13:15 al posto di quella del 23
   nov, **19 test su 1 524 cadono, in 9 classi** (`TonightStageTest` 5, `SkyMomentsRowsTest` 3,
   `WindowPainterTest` 3, `SkyHeroPageTest` 2, `WindowWeatherTest` 2, `SkyStaleVerdictsTest`,
   `TodayAgendaTest`, `TodayRibbonTest` e `SettingsScreenTest` 1 ciascuno): leggono fatti di
   quella sera, la luna quasi piena, il cielo coperto, «6° · High cloud». Una riregistrazione è
   un cambio suo, con quei test riallineati e la suite intera rilanciata.
2. **L'esploratore al posto della guida. Fatto.** `guide.png` esce (una pagina di testo: non
   mostra niente che il README non dica già) e al suo posto entra `sky-explore-event.png`: la
   notte di un evento come la apre «See that night's sky», con il foglio della cosa aperto. Dalla
   registrazione del 23 nov è la notte delle Geminidi, guardando a sud, con le costellazioni e le
   stelle col nome: oltre l'orizzonte della previsione il cielo è l'astronomia sola e lo dice
   («Drawn without clouds»), quindi le nuvole di quella sera non la toccano. Il numero delle
   immagini non cambia.
3. **Il pieghevole all'ora dorata. Fatto**, da una **scena**: una seconda registrazione vera,
   di un altro momento, letta da una sola immagine: `readme/golden/`, Milano il 15 dic 2026
   alle 16:08, serena, mezz'ora prima del tramonto (`MilanGoldenHour`). Non un'ora più tarda
   disegnata dalla registrazione del mattino: la pagina porterebbe a schermo l'età di quei dati
   («Updated 6 hours ago», visto nella prova). Una prima presa alle 15:38 era troppo presto, il
   cielo ancora azzurro: l'ora dorata dell'app comincia tre quarti d'ora prima del tramonto, e
   la scena si prende nella sua seconda metà. È presa con la lista dell'aria di qui sopra, a
   feed tornato: l'aria è quella vera (73 sulla scala europea).
4. **Una scena di pioggia al posto dell'hero di notte. Non fatta: una casella.** Vuole un giorno
   di pioggia vera, e il 15 dic Milano era serena; la previsione di quel giorno la dà da giovedì
   17 a domenica 20.

**Le scene, come sono fatte.** `MilanRecording` era un oggetto con la cartella scritta dentro: è
diventato `Recording(cartella)`, con `MilanRecording` e `MilanGoldenHour` come sue due istanze;
nessun test che legge `MilanRecording` cambia. `tools/record_readme_data.py --scene <nome>` scrive
in `app/src/test/resources/readme/<nome>/`, e avverte quando una principale è presa dopo le 12 e
quando il feed dell'aria è vuoto (la stessa prova dell'app, qui sopra: le immagini verrebbero
senza l'aria e senza il polline). Il workflow `README screenshots`, lanciato a
mano, può registrare prima di disegnare (`record`: `main` o `golden`) e carica la registrazione
accanto alle immagini: il mattino sereno o l'ora dorata non aspettano che qualcuno sia a una
macchina con il repository. Niente viene committato da lì, come prima.

**Verificato.** Dopo il cambio a `Recording`, tutta la classe `ReadmeScreenshots` ridisegnata: le
14 immagini non toccate escono identiche al byte a quelle committate. Le due nuove sono state
guardate. **Non verificato**: il workflow con `record`, che si può lanciare a mano solo quando è
su `main`.

## Il Nord prima di tutto (committente, 16 dic 2026)

**La richiesta.** Migliorare la previsione dove l'app si usa di più, il Nord Italia: le cose da fare
scritte come punti, e per prima la misura dei modelli a km fuori da `best_match` («Parti con la
misura»).

**Da dove si parte.** Già misurato: ICON-2I non batte `best_match` sugli aeroporti (archivio 08,
«14.4»); la media di tre modelli sulla temperatura dal secondo giorno cade solo per la minima della
pianura padana (archivio 17, «18.2»); una correzione statica guadagna al più 0,1 °C (archivio 17,
«Fase 18», «Cosa ho trovato», punto 6). Mai misurato: ICON-CH1 e ICON-CH2, esclusi nella Fase 18 per
analogia; nessun modello fuori dagli aeroporti (valli, laghi, montagna, il centro di una città).

**I punti, in ordine.**

1. **I modelli a km al Nord.** ICON-CH1, ICON-CH2 e ICON-2I contro `best_match` per giorno di
   anticipo, in pianura, sul rilievo e in montagna, con Milano città come riga a sé. Il criterio è
   qui sotto, scritto prima dei dati; il verdetto nella sezione che segue.
2. **Un archivio di quel che le fonti non tengono.** L'API di ARPA Lombardia tiene circa sette mesi
   (il 16 dic 2026 parte dal 17 mag 2026): l'inverno 2026-27 di Milano città si misura solo se lo si
   conserva prima di luglio 2027. La probabilità di pioggia di ICON-CH2 va conservata se l'archivio
   delle previsioni non la tiene, da verificare prima. Un workflow che committa un file al mese,
   nessuna chiamata nell'app.
3. **La minima della pianura nella temperatura dal secondo giorno.** La media di tre modelli perde
   solo sulla minima in pianura padana, le notti d'inversione che i globali smussano. L'ipotesi: la
   media di giorno e per la massima, `best_match` nelle notti stabili (vento debole, cielo sereno,
   soglie scritte prima), sull'inverno 2026-27, che nessuno ha visto: un'ipotesi caduta riprovata su
   dati nuovi («Come è fatto», «Le decisioni di una misura»).
4. **La probabilità di pioggia di un ensemble a km, al Nord.** Nelle prime 48 ore quella di ICON-CH2
   al posto di quella di `best_match`, per la soglia del 20% e per la percentuale a schermo; dopo
   l'estate 2027, con l'archivio del punto 2.

### I modelli a km al Nord: il criterio, scritto prima dei dati

Committato prima che lo strumento scarichi una riga, come in 14.4 e 14.10.

*Le stazioni.* Tre reti, ciascuna con la sua verità, e ogni modello misurato sulla stessa:

- **METAR** (Iowa Environmental Mesonet): Linate, Malpensa, Orio al Serio, Caselle, Villafranca,
  Bologna, Tessera, Bolzano, Aosta, Genova. La temperatura del rapporto più vicino all'ora entro 30
  minuti contro quella del modello all'ora; l'ora bagnata come in 14.4 (un fenomeno in caduta sulla
  stazione nell'ora).
- **MeteoSwiss** (SwissMetNet, Open Government Data): Lugano, Stabio, Magadino, Locarno-Monti,
  Grono, Biasca, Comprovasco, Cevio, Poschiavo, Vicosoprano, Sion, Visp, Samedan, Segl-Maria. Il
  valore orario è la media dell'ora che finisce all'ora indicata (verificato il 16 dic 2026 sui file
  a dieci minuti di Lugano), confrontato con la media del modello fra l'ora prima e l'ora; la pioggia
  è la somma della stessa ora.
- **ARPA Lombardia** (dati.lombardia.it, CC0; ora solare, UTC+1 tutto l'anno): **Milano città**
  (Brera, Juvara, Lambrate, Zavattari), Como, Lecco, Varese, Luino, Sondrio, Morbegno, Tirano,
  Chiavenna, Bormio. Il valore a dieci minuti dell'ora intera contro il modello all'ora; la pioggia
  è la somma dei dieci minuti dell'ora.

Un'ora è bagnata nell'osservazione con un fenomeno in caduta (METAR) o con almeno 0,2 mm (un
pluviometro, uno scatto), nel modello con almeno 0,1 mm, la soglia dell'app; nessuna probabilità,
che ICON-CH e ICON-2I nell'archivio non hanno.

*Le fasce*, da una regola che l'app può calcolare per ogni luogo con una chiamata all'Elevation API
di Open-Meteo: la quota del punto e quella di sedici punti a 5 e 10 km nelle otto direzioni; il
**rilievo** è la più alta meno la più bassa delle diciassette. **Montagna**: il punto a 1 000 m o più.
**Rilievo**: il resto, con un rilievo di 400 m o più (valli, laghi, Prealpi, costa ligure).
**Pianura**: il resto. Ogni stazione va nella fascia che la regola le dà, non in quella che le si
darebbe a mano; lo strumento la stampa. **Milano città** sta in pianura e ha anche una riga sua.

*I modelli e i giorni.* Il giorno 1 è l'archivio delle previsioni, il giorno N la Previous Runs API
(`previous_day(N−1)`), come in 14.4 e 14.10. `best_match` dal giorno 1 al 5; ICON-CH1 1–2; ICON-CH2
1–5; ICON-2I 1–3; ICON-D2 (1–2) e ICON-EU (1–5) si stampano accanto e non decidono. Dove un modello
non arriva (fuori dal dominio, oltre l'orizzonte, una corsa che la Previous Runs API non ha) la cella
è vuota, non uno zero.

*I periodi.* **Inverno**, 1 dic 2025–31 gen 2026, e **estate**, 1 giu–31 ago 2026, decidono; ARPA
Lombardia c'è solo dal 17 mag 2026, e per Milano città decidono l'estate e l'**autunno**, 1 set–29
nov 2026, che per le altre reti non si scarica. Il 30 nov 2026 DWD ha cambiato la griglia di ICON-D2:
`best_match` di oggi è un po' diverso da quello misurato, e lo si dice dove serve.

*Le misure*, per modello, fascia, giorno di anticipo e periodo: l'errore medio assoluto della
temperatura oraria; quello della minima e della massima del giorno UTC (gli estremi delle ore della
serie, il giorno con almeno 18 ore osservate); il CSI dell'ora bagnata. L'intervallo al 95% è un
bootstrap a blocchi di 7 giorni consecutivi, gli stessi per tutte le stazioni, 2 000 ricampionamenti,
seme fisso.

*La decisione*, per ogni cella (un modello, una fascia, un giorno di anticipo):

- **La temperatura** di quel modello entra nella cella se (a) in **ciascuno** dei due periodi che
  decidono il suo errore orario è più basso di quello di `best_match` di almeno **0,15 °C**; (b) sui
  due periodi insieme l'intervallo al 95% del guadagno sta sopra lo zero; (c) né la minima né la
  massima peggiorano di più di 0,05 °C sui due periodi insieme; (d) in pianura, Milano città
  (estate e autunno insieme) non peggiora di più di 0,05 °C.
- **La pioggia** di quel modello entra nella cella se (a) in ciascuno dei due periodi, con almeno 30
  ore bagnate osservate, il CSI sale di almeno **0,03**; (b) l'intervallo al 95% della differenza sui
  due periodi insieme sta sopra lo zero; (c) in pianura, il CSI di Milano città non scende di più di
  0,02.
- Una cella con meno di tre stazioni, o meno di 1 000 ore in un periodo, si stampa e **non decide**.
  Due modelli che passano la stessa cella: quello che guadagna di più.
- **Che cosa vuol dire.** Una cella che passa apre uno step con il suo disegno (come l'app riconosce
  la fascia, quante chiamate costa, come resta coerente lo stato dell'ora, che legge la fase dalla
  temperatura e dalla neve dello stesso modello): la misura da sola non cambia l'APK. Nessuna cella
  che passa: i modelli a km fuori da `best_match` restano fuori al Nord, misurati e non per
  analogia.
- Dopo i numeri non si cercano sottoinsiemi (una stazione, un mese, un'ora) in cui un modello
  vinca. Si stampano, senza decidere: ICON-D2 e ICON-EU, l'autunno delle stazioni lombarde fuori da
  Milano, ogni stazione, l'errore medio con il segno, la notte (18–06 UTC) e il giorno, POD e FAR.

*Il costo*, scritto prima di lanciare (la regola delle misure, 7 dic 2026). Una richiesta per
stazione e periodo all'archivio (sei modelli, due variabili: 1,2 chiamate ogni due settimane) e una
alle corse precedenti (32 colonne: 3,2): circa 20 chiamate pesate a stazione d'inverno, 29 d'estate
e d'autunno. Dieci METAR e quattordici stazioni svizzere per due periodi, tredici lombarde per due:
**circa 1 900 chiamate pesate al più**, più sette all'Elevation API, sul runner (workflow `Measure
north`), in meno di un'ora; zero nell'app. È più grande di 14.4 (1 050) e di 14.10 (1 196): il
committente ha chiesto di partire.

## I modelli a km al Nord: il verdetto (committente, 16 dic 2026)

Il punto 1 della sezione qui sopra: il criterio committato prima dei dati (`f39d69c`), lo strumento
`tools/measure_north.py`, il workflow `Measure north` e l'analisi `tools/analyze_north.py`, che lo
applica così com'è.

**I dati.** Inverno: 24 stazioni su 24 (dieci METAR, quattordici MeteoSwiss). Estate: 37 su 37 (le
tredici lombarde in più). Autunno: 7 su 13, Milano città intera, Como, Lecco e Varese: il download è
stato fermato dopo 3 ore e 55 minuti, su richiesta del committente, e mancavano solo stazioni che si
stampano e non decidono. Le ore lunghe non erano i limiti di Open-Meteo (un solo 429) ma risposte
lente, da 3 a 5 minuti a stazione: da qui la regola della misura grande in più corse. ICON-CH1 non ha
il giorno 2 nella Previous Runs API, e la sua cella è vuota. Le fasce date dalla regola: pianura dieci
stazioni, rilievo ventidue (Orio al Serio compreso), montagna cinque.

**La temperatura: no, in ogni cella.** Errore medio assoluto orario, inverno ed estate insieme, °C:

| Fascia | Giorno | `best_match` | ICON-CH1 | ICON-CH2 | ICON-2I |
|---|---:|---:|---:|---:|---:|
| pianura | 1 | **0,97** | 1,10 | 1,17 | 1,48 |
| pianura | 2 | **1,22** | — | 1,50 | 1,49 |
| pianura | 3 | **1,37** | — | 1,58 | 1,54 |
| rilievo | 1 | 1,42 | **1,37** | 1,67 | 2,00 |
| rilievo | 3 | 2,04 | — | **2,01** | 2,05 |
| montagna | 1 | 1,87 | **1,85** | 1,91 | 2,29 |
| montagna | 3 | 2,15 | — | **2,01** | 2,28 |
| montagna | 5 | 2,35 | — | **2,17** | — |

- In **pianura** `best_match` (che al Nord nei giorni 1–2 è ICON-D2, uguale ora per ora) è il
  migliore a ogni giorno; ICON-2I è il peggiore, come in 14.4.
- Sul **rilievo** ICON-CH1 al giorno 1 guadagna 0,07 °C d'inverno e 0,05 d'estate, l'intervallo
  sopra lo zero, ma il criterio ne chiedeva 0,15.
- In **montagna** ICON-CH2 dal giorno 3 guadagna 0,20–0,28 °C d'estate e niente d'inverno: il
  criterio chiedeva entrambi i periodi.

**La pioggia: quattro celle passano**, tutte dal giorno 3 e fuori dalla pianura (ΔCSI per
inverno / estate, intervallo al 95% dei due periodi insieme):

| Cella | ΔCSI inverno | ΔCSI estate | IC 95% |
|---|---:|---:|---|
| ICON-CH2, rilievo, giorno 3 | +0,061 | +0,054 | +0,027…+0,098 |
| ICON-CH2, rilievo, giorno 5 | +0,063 | +0,040 | +0,036…+0,083 |
| ICON-CH2, montagna, giorno 3 | +0,059 | +0,058 | +0,020…+0,087 |
| ICON-2I, rilievo, giorno 3 | +0,036 | +0,046 | +0,012…+0,083 |

Non passano il giorno 4 di ICON-CH2 sul rilievo (+0,025 d'inverno), i giorni 4–5 in montagna e
nessuna cella di pianura. Milano città non decide nessuna di queste celle, che non sono di pianura.

**Che cosa apre, e con quali cautele.** Il criterio dice che una cella che passa apre uno step con il
suo disegno, e che la misura da sola non cambia l'APK. Prima di disegnarlo restano tre cose:

1. **La misura è senza la probabilità**, come in 14.4: l'ora è bagnata per un modello da 0,1 mm.
   L'app invece legge `best_match` con la soglia del 20%, che toglie gran parte delle sue ore false
   (d'estate, al giorno 5, `best_match` senza soglia segna pioggia in 3 214 ore di pianura con 670
   ore bagnate osservate). Lo step comincia con la misura che manca: `best_match` **come l'app lo
   mostra**, con la soglia, contro gli stessi pluviometri delle celle che passano.
2. **Il giorno 3 e il giorno 5 sì e il giorno 4 no** sono il segno di un guadagno vicino al
   margine, non di un modello chiaramente migliore. Si dice, e non si va a cercare perché.
3. **Lo stato dell'ora** legge quantità, neve e temperatura dello stesso modello: cambiare la sola
   pioggia renderebbe incoerenti la fase e la parola. Il disegno dice se cambia l'ora intera.

**Milano città, stampato e non deciso** (estate e autunno, giorno 1): `best_match` sbaglia di
1,09 °C, ICON-CH1 di 1,23, ICON-CH2 di 1,26 e ICON-2I di 1,64. Tutti i modelli sono più freddi della
città: `best_match` di 0,75 °C in media. Non è uniforme: di notte a Brera e a Juvara è 1–1,4 °C sotto
(l'isola di calore), a Lambrate 0,3–0,4 °C sopra, a Zavattari 2 °C sotto anche di giorno, che fa
pensare a come è installata la stazione. Una correzione urbana sarebbe un'ipotesi nuova, da misurare
con un criterio suo e sapendo dove stanno le stazioni; non è uno step.

**Che cosa non cambia.** Nessun codice dell'app, nessuna stringa, nessuna immagine. I modelli a km
fuori da `best_match` restano fuori dalla temperatura al Nord, misurati e non più per analogia.

## Le regole delle misure: il Nord Italia al centro, Milano di guardia (committente, 16 dic 2026)

**La richiesta.** Tenere dentro le regole il miglioramento di tutta Italia, dell'Europa e del mondo,
con un ordine a cerchi che parte dal Nord Italia e non da Milano; le regole proposte, rilette e
scritte con il suo ok.

**Deciso**, ed è scritto dove si legge:

- in «Come è fatto», «Le misure»: la misura grande (oltre 1 000 chiamate pesate o un'ora di runner)
  dentro «quanto grandi»; «I cerchi», con Milano città come riga di guardia della pianura e «vale
  anche altrove?»; «Le decisioni di una misura», con il minimo per decidere, gli intervalli e
  l'ipotesi caduta riprovata su dati nuovi;
- in `CLAUDE.md`: il Nord Italia come centro d'uso; un modello che non è `best_match` vale per l'ora
  intera o per un numero che gli stati non leggono, mai per la sola temperatura, quantità o neve di
  un'ora (il cielo dei tre modelli, una combinazione misurata, resta la nuvola dell'ora); la
  riverifica entro un anno di ogni regola che sceglie o combina modelli, con la sua casella in
  «Aperto».

**Perché il Nord e non Milano.** Milano da sola non regge una decisione: quattro stazioni urbane che
dicono cose diverse (a Zavattari 2 °C sotto di giorno, a Lambrate sopra di notte) e nessun inverno
urbano. Il Nord è dove `best_match` è ICON-D2 nei primi due giorni, e la misura di oggi vi ha avuto 37
stazioni. Milano resta come guardia, perché di notte la città ha un regime suo che gli aeroporti non
vedono, e lì sta gran parte dei lettori. Il criterio dei modelli a km resta com'era scritto: la sua
condizione (d) è già questa guardia.

## La minima della pianura: il criterio, scritto prima dei dati (committente, 16 dic 2026)

**La richiesta.** Il punto 3 di «Il Nord prima di tutto»: «Scrivilo con attenzione e committalo già
tu con le tue scelte». Committato prima che una sola ora dell'inverno 2026-27 sia scaricata o
guardata: è un'ipotesi caduta riprovata su dati nuovi («Come è fatto», «Le decisioni di una
misura»).

**Da dove viene.** La temperatura dal secondo giorno come media di `best_match`, IFS e UKMO (archivio
17, «18.2») toglieva l'11% dell'errore ai giorni 5–7, e non è entrata per una sola condizione: la
minima in pianura padana peggiorava, 1,48 → 1,68 °C ai giorni 4–7 d'estate. È il comportamento che ci
si aspetta dove l'aria fredda ristagna di notte: i due globali, a 9–10 km, smussano l'inversione che
ICON-D2 e ICON-EU tengono meglio. L'ipotesi è che la media serva di giorno e nuoccia nelle notti calme.

**La regola misurata**, fissata ora. Per ogni ora:

- T = T_bm + w · m · (T_media − T_bm), con T_media la media di `best_match`, IFS (`ecmwf_ifs`) e UKMO
  (`ukmo_global_deterministic_10km`), un testimone che è `best_match` stesso o che manca fuori (archivio
  17, «Fase 18», «Decisioni prese oggi», punto 3), e w la rampa A di 18.2: zero fino a 24 ore, in linea
  retta fino a uno a 72, piena dopo; nella misura h = 12 + 24 · (N − 1) per il giorno N.
- m = 0 in un'**ora di notte calma**, 0,5 nell'ora prima e in quella dopo un tratto di notte calma,
  1 altrimenti (il mezzo passo evita un salto di un grado sul grafico delle ore).
- **Notte calma**: il sole sotto l'orizzonte nel luogo, o nella prima ora dopo l'alba, che è l'ora
  della minima; e il vento a 10 m di `best_match` in quell'ora, nella stessa corsa, a **12 km/h o
  meno**, la calma che l'app usa già per la nebbia e la brina (STATES §2, `CALM_KPH`). La corsa è
  quella che l'app avrebbe avuto: nessuna osservazione entra nella regola. Le nuvole non c'entrano:
  il ristagno sotto la nebbia è un'inversione quanto quello di una notte serena.
- La minima e la massima del giorno sono gli estremi delle ore della serie con la regola, come
  scritto in 18.2; l'app sposterebbe i propri estremi della stessa differenza.

**Dove decide.** Il primo cerchio, Nord Italia, fascia pianura: gli aeroporti che la regola delle
fasce mette in pianura (Linate, Malpensa, Caselle, Villafranca, Bologna, Tessera; Orio al Serio è sul
rilievo), con Milano città (Brera, Juvara, Lambrate, Zavattari) come guardia. Nessun altro cerchio e
nessun'altra fascia: lì la regola non vale finché non è misurata («I cerchi»).

**I periodi**, entrambi senza un solo dato oggi: **inverno**, 1 dic 2026–28 feb 2027, e **estate**,
1 giu–31 ago 2027. L'inverno si scarica a marzo 2027 e si stampa senza decidere; si decide a settembre
2027 con i due. L'estate 2026, l'inverno 2025-26 e l'ottobre 2026, che hanno fatto cadere 18.2, si
possono stampare e non decidono.

**La decisione.** La regola entra nel Nord in pianura se, in **ciascuno** dei due periodi:

- (a) l'errore medio assoluto orario dei giorni 5–7 insieme scende di almeno il **5%** rispetto a
  `best_match`;
- (b) in nessun giorno da 1 a 7 sale di più di **0,02 °C**;
- (c) la minima e la massima dei giorni 4–7 insieme **non peggiorano**;

e inoltre:

- (d) sui due periodi insieme, l'intervallo al 95% del guadagno orario dei giorni 5–7 sta sopra lo
  zero (bootstrap a blocchi di 7 giorni consecutivi, gli stessi per tutte le stazioni, 2 000
  ricampionamenti, seme fisso);
- (e) a Milano città, sui due periodi insieme, né l'errore orario dei giorni 5–7 né quello della
  minima dei giorni 4–7 salgono di più di **0,05 °C**.

Il minimo per decidere è quello di norma: 3 stazioni e 1 000 ore a periodo; sotto, «non decide».
Si stampano, senza decidere: la quota delle ore di notte che la regola dice calme; la media senza
eccezione (la rampa A di 18.2) sugli stessi dati; ogni aeroporto; la notte e il giorno. Dopo i numeri
non si cerca un'altra soglia di vento, un'altra rampa o un sottoinsieme in cui passi.

**Che cosa vuol dire.** Se passa, apre uno step con il suo disegno: i numeri della temperatura dal
secondo giorno al Nord in pianura, la percepita ricalcolata da lì, gli stati che continuano a leggere
la temperatura del modello dell'ora (`CLAUDE.md`, la regola dell'ora intera: è un numero che lo stato
non legge), la fascia riconosciuta dall'app, e una casella per il cerchio successivo. Se non passa,
la media della temperatura resta fuori anche al Nord, e non si riprova sugli stessi dati.

**Il costo**, scritto prima: le corse da uno a sette giorni di `best_match` (temperatura e vento),
IFS e UKMO (temperatura) per sei aeroporti e quattro stazioni di Milano, circa 400 chiamate pesate a
periodo sul runner, sotto la soglia della misura grande; i METAR e le osservazioni di ARPA Lombardia
non pesano su Open-Meteo. Nessuna chiamata nell'app.

