# PLANNING.md — Chiaro

Il registro del lavoro: **ogni decisione e ogni deviazione si annotano con il motivo**
(regola della serie). Il perimetro del prodotto sta in `VISION.md`, il sistema di design in
`DESIGN.md`.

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
- **Il metodo: prima le fonti, poi una misura sola** (committente, 31 dic 2026, «Il metodo: prima le fonti»). Vale per ogni regola nuova sul tempo:
  1. **nasce da un principio noto**: una definizione, la letteratura, quel che dichiara chi fa il modello, con il rimando. Semplice, e una sola per tutti i luoghi e le stagioni finché si può;
  2. **una misura di controllo**, che non cerca la soglia migliore ma chiede «fa danni?». Se non ne fa, entra;
  3. **le differenze piccole si ignorano**, in meglio e in peggio: non si sceglie né si scarta una regola per esse;
  4. **si riapre** solo per un errore che il committente vede ripetersi o per un modello che cambia versione.
- **Le misure**, quando il punto 2 ne chiede una (committente, 7 dic 2026; archivio 20, «La frase sulla riga di oggi e la riga della sera
  dell'hero»):
  - **quando si fanno**: solo quando un cambio afferma qualcosa di nuovo sul tempo (uno stato, una
    soglia, una combinazione di modelli, una parola con il suo quando), mai per un cambio di
    presentazione;
  - **con che dati**: prima quel che c'è già, cioè gli archivi in `tools/measurements` e le misure
    scritte nel registro, nell'archivio o nella storia del ramo;
  - **quanto grandi**: la domanda che decide e solo quella, un periodo se uno basta, il costo in
    chiamate e minuti scritto prima di lanciare. Una misura grande si propone al committente, non si
    lancia;
  - **il criterio** (27 dic 2026, «Le probabilità si possono combinare»): scritto prima dei numeri,
    **una grandezza per volta** (la massima non aspetta la minima), con il **margine di peggioramento
    tollerato** in una fetta. Una fetta appena peggiore non chiude da sola quel che migliora altrove;
    una grandezza che non passa non si ritaglia sugli stessi dati: serve un periodo mai guardato.
  - **tre esiti** (31 dic 2026, «La pioggia dei testimoni: il piano della misura»): sì, no, **non si sa**, con l'incertezza accanto al numero. «Non si sa» lascia la regola che c'è e dice quale dato lo scioglierebbe; non è
    un permesso di riprovare sugli stessi dati finché non esce un sì.
  - **solo sui modelli in uso** (committente, 31 dic 2026, «Solo i modelli in uso»): **i dati di un modello che è cambiato non si usano**, né per scegliere né per decidere. Prima di ogni misura si guarda la tabella «Which version is in use» (STATES §12), si aggiorna dalle
    fonti, e si parte dal cambio più recente fra i modelli che la regola legge. Vale per una versione nuova e per un archivio o una griglia nuovi. Se i giorni sono pochi si dice «non si sa» e si aspetta, o la regola entra dalle fonti con quel che c'è; non si allunga il periodo all'indietro.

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
- **Dal 15 al 27 dic 2026**, senza una fase: l'aria a zero, le review di Oggi, delle altre schermate, delle icone e delle frasi, e le regole riscritte con le loro misure (PR #249). Tutto nell'archivio 24 (`docs/planning/24-dicembre-15-27.md`).
- **L'ultima ora del radar in movimento** (committente, 27 dic 2026): decisa e fatta lo stesso giorno, sulla pagina «Pioggia nei dintorni» («L'ultima ora del radar in movimento: fatta»). Restano le prove sul telefono.
- **La review della PR #251 e la riga del radar** (committente, 28 dic 2026): i difetti corretti e il radar sempre a un tocco, in fondo ai dettagli («La review della PR 251»). Restano le prove sul telefono.
- **Da decidere: se e quando** (dal 16 nov 2026). Non è una fase attiva e non è lavoro da fare: sono le funzioni che il committente non ha ancora deciso se fare, tutte o alcune, né quando. Stanno in fondo ad «Aperto», sotto il loro titolo; nessuna si comincia senza il suo via, e una che parte torna fra le caselle con la sua fase o il suo step.

## Aperto

Quel che resta da fare o da decidere, in un posto solo: una casella si apre qui, con il rimando
alla sezione del registro da cui nasce, e si chiude qui, con quella che la chiude.

- [ ] **La pioggia debole del radar coi due modelli** («Il radar sopra Segrate», 1 gen 2027): **in prova** dal committente, «per un po'». Da guardare: piove davvero e la cima è asciutta (l'errore nuovo), e le due prove in fondo a quella sezione.
- [ ] **Ogni ora coi voti, in Italia** («Ogni ora coi voti, in Italia: fatto, per le prossime 24 ore» e «Domani e dopodomani, due su tre», 31 dic 2026): le tre prove sul telefono, e un'ora di domani che cambia entrando nelle 24 ore.
- [ ] **I voti sulla pioggia e la temperatura dei giorni lontani, dal vivo** («I modelli di oggi: gli esiti», 31 dic 2026): le tre prove in fondo a quella sezione.
- [ ] **La mappa del radar, la terza fase** («Il fondo della mappa del radar», «La pioggia sulla mappa del radar», 29 dic 2026). Il fondo e la pioggia sono fatti; il fondo è provato dal committente sul telefono lo stesso giorno («molto bella»). La neve
  sulla mappa **non entra**: la misura ha detto no («Pioggia o neve sulla mappa: il risultato»). Il titolo è corretto («Il titolo del radar e il piede della pagina»). **Provato dal committente** sul telefono lo stesso giorno, con un cielo asciutto: tutto bene. **Resta da vedere dal vero**, alla prima occasione: il titolo «Pioggia o neve» con la pioggia sulle montagne, e la pioggia nei quattro blu.
- [x] **L'ultima ora del radar in movimento** («L'ultima ora del radar in movimento: il piano», 27 dic 2026). Fatta lo stesso giorno («L'ultima ora del radar in
  movimento: fatta»). **Provato dal committente il 28 dic 2026** con una pioggia vera, a Giarre: il giro va bene. **Da provare sul telefono**: da Wi-Fi e da rete mobile; il dito sui punti; il pieghevole aperto a metà giro; TalkBack.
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
- [x] **La nebbia dei due modelli, dal vivo dopo il 30 novembre** (archivio 15, «La nebbia: due
  modelli», 17 nov 2026): la sonda di dicembre (`Probe provider`) che trova vuota la visibilità
  di ICON in Italia, e l'app che non cambia nulla quel giorno; un mattino di nebbia padana in cui
  la pagina dice «Nebbia» dove due modelli la vedono, e il riquadro della visibilità con la
  parola dove il numero manca o supera il chilometro. Fatto il 20 dic 2026 (archivio 24, «La
  nebbia a Cavenago, dopo il 30 novembre»): la sonda del 3 dic e la nebbia vista dal committente;
  il riquadro resta nella casella che segue.
- [ ] **Il riquadro della visibilità in una nebbia, dal vivo** (archivio 24, «La nebbia a
  Cavenago, dopo il 30 novembre», 20 dic 2026): in un'ora di nebbia il riquadro con i chilometri
  dove sono di una nebbia (1 km o meno), «prudenza in strada» sotto, e la parola dello stato dove
  il numero manca o supera il chilometro. La parola è vista dal committente il 21 dic 2026 (archivio 24, «Il riquadro che dice «Nebbia», e i voti di quella sera»); restano i chilometri.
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
- [ ] **La 2.1.0 sopra la 2.0.0, sul telefono** (archivio 24, «La 2.1.0 pubblicata», 15 dic 2026):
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
- [ ] **Il feed vuoto dell'aria, dal vivo** (archivio 24, «L'aria a zero: il feed vuoto non è uno
  zero», 15 dic 2026): la prossima volta che Open-Meteo serve tutti gli inquinanti a zero, Oggi
  senza la scheda dell'aria e senza quella del polline, e il riepilogo del mattino senza la riga
  dell'aria. Non si può provocare: il 15 dic 2026 il feed è tornato prima che la regola fosse
  scritta. Fino ad allora la tengono i test, sui valori serviti quel giorno.
- [ ] **La registrazione principale del README in un mattino sereno** (archivio 24, «Le immagini del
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
- [ ] **Gli sfondi senza bande, sul telefono** (archivio 24, «Gli sfondi dei widget senza bande», 22 dic 2026): il
  Vetro su una 4×2, su un colore e sullo scuro, al 100% e al 60%, senza striscia e senza gradini;
  Luce e Aurora; la card con il cielo, di giorno e di notte; la card ancora al suo posto dopo un
  ridisegno e dopo aver girato il telefono.
- [ ] **Gli otto difetti corretti, sul telefono** (archivio 24, «La review dell'app: otto difetti, corretti con i loro
  test», 23 dic 2026): alba e ora d'oro del mattino con lo stesso anticipo, due notifiche; due luoghi
  tolti di fila e «Annulla», che rimette il secondo; Avvisi aperta con la rete lenta; e, d'estate, la
  finestra buia di un luogo come Parigi, dopo mezzanotte e a mezzogiorno.
- [ ] **Le nuvole nel verso del vento, sul telefono** (archivio 24, «La review del cielo disegnato, dei widget e della
  guida», 23 dic 2026): con la neve o la pioggia, che vanno dalla stessa parte; il dito sul nastro di
  Oggi, senza che le nuvole saltino; la Finestra 4×4, nitida, su un pieghevole aperto e chiuso; gli
  elenchi delle card con il testo al massimo.

- [ ] **La review grafica di Oggi, sul telefono** (archivio 24, «La review grafica di Oggi: il primo
  passaggio», 24 dic 2026): la barra in basso sul colore della pagina, nei due temi; i valori dei
  dettagli su una linea sola (lo scarto di 2dp era misurato qui, non visto su un telefono); la frase
  dell'hero su due righe.
- [ ] **Il secondo passaggio, sul telefono** (archivio 24, «La review grafica di Oggi: il secondo passaggio»,
  24 dic 2026): il fondo del cielo a un'ora d'oro vera, serena e con le nuvole, e il passaggio dal
  giorno; il verdetto senza pillola letto di fretta, nei due temi, su Oggi e su Cielo.

- [ ] **La review grafica delle altre schermate, sul telefono** (archivio 24, «La review grafica delle altre
  schermate: le correzioni», 25 dic 2026): Luoghi, con una riga trascinata via (il rosso dietro) e una
  spostata con il dito; Avvisi con un'allerta vera in testa.
- [ ] **Il secondo passaggio sulle altre schermate, sul telefono** (archivio 24, «La review grafica delle altre
  schermate: il secondo passaggio», 25 dic 2026): il primo avvio su un'installazione nuova, con il cielo
  che passa da una pagina all'altra, le icone della barra di stato e il testo al massimo; «Guarda il cielo»
  dalla pagina di un evento, e il ritorno.
- [ ] **La guida, da rileggere sul telefono** (archivio 24, «I testi lunghi e i quattro fogli mai visti» e «La guida a
  capitoli», 25 dic 2026): dimezzata e a capitoli, il committente la legge una volta per intero e dice se manca
  qualcosa che cercava; con TalkBack, un capitolo si apre e si chiude.
- [x] **I minori della review, in seconda passata** (archivio 24, «La review delle icone e delle frasi», 26 dic 2026). Fatti lo stesso
  giorno (archivio 24, «I minori della review»).
- [ ] **Il caldo con la soglia del luogo** (archivio 24, «Il caldo contro i bollettini», 27 dic 2026): 35 °C valgono poco
  sulle coste del Sud e mancano il rischio in collina. Una soglia che conosca l'estate del luogo, da provare sull'estate 2027.
- [ ] **La notifica del caldo che non suona ogni giorno, dal vivo** (archivio 24, «Il caldo contro i bollettini», 27 dic 2026): una
  serie dell'estate 2027, l'avviso il primo giorno, il richiamo al quarto e il silenzio in mezzo.
- [ ] **I pollini dei prossimi giorni, dal vivo** (archivio 24, «La nebbia è una possibilità, e i pollini dei prossimi giorni»,
  27 dic 2026): da febbraio, con l'ontano, la riga nei giorni aperti e d'accordo con il riquadro di oggi.
- [ ] **«Possibile nebbia» sul telefono** (stessa sezione): l'hero, il giorno aperto e le card, dove la frase è più lunga.
- [ ] **La percentuale di oggi e domani, sul telefono** (archivio 24, «Le probabilità si possono combinare», 27 dic 2026): un
  giorno con un'ora bagnata, la riga più alta della sua striscia; e una nuvola con una percentuale alta accanto, se si capisce.
- [ ] **Le frasi nuove sul telefono** (stessa sezione, 26 dic 2026): la card «Sereno, pioggia domani», la riga di oggi di
  notte, una sera prima di un temporale, una pioggia con la pausa; il temporale con il sole e il segno del vento sulla riga.
- [x] **«Qualche goccia» deve suonare?** (archivio 24, «I minori della review», 26 dic 2026). No, deciso lo stesso giorno (archivio 24, «Le poche gocce
  tacciono, e la pioggia con il sole»).

- [ ] **La pioviggine sulla mappa, sul telefono** («La pioviggine del radar: la fascia sulla mappa, e il risultato», 30 dic 2026): il velo di giorno e di notte, la scala in una riga, «Solo pioggia molto debole» sotto una pioviggine vera.
- [ ] **La pioggia dal radar, sul telefono e dal vivo** («Il radar nell'app», 27 dic 2026): un giorno di pioggia in Italia, la cima di Oggi
  contro la finestra; la riga in fondo con l'ora dell'immagine; **da rete mobile, da Wi-Fi e dall'estero** (il 22 nov il servizio aveva risposto
  «Access Denied» a questo container, il 27 dic no); e la richiesta alla Protezione Civile, da spedire: con l'ultima ora in movimento, le 18 richieste a tocco sono la cosa da chiedere.
- [ ] **Il radar di riserva e l'ora a cinque minuti, sul telefono** («Il radar di riserva: i file del sito», 29 dic 2026): la mappa e i widget con il servizio fermo, la scritta in fondo alla pagina, il giro di tredici immagini. E quando il
  servizio riparte: che la scritta torni «servizio dati», e quanto pesa e quanto ci mette l'ora con le 36 richieste, che oggi è una stima (il doppio delle 18 misurate il 27 dic).
- [ ] **Il radar fuori dall'Italia, sul telefono e dal vivo** (31 dic 2026, «Il radar fuori d'Italia: la pagina, R-E4»): un luogo d'Europa con la pioggia e uno senza, la scheda, la riga, la pagina a 25 e 75 km, l'ultima ora; da rete mobile, quanto ci mette e quanto scarica; Atene («Non copre questo luogo»), San Marino. la cima e un widget che dicono la pioggia vista solo dal radar. **Resta** R-E6 (l'estate): R-E5 è misurata sulla regola com'è nell'app, e passa («la seconda misura», in fondo). Prima era: «da decidere» (29 dic 2026; misurato il 31, «Il radar fuori d'Italia: l'esito»). OPERA si può usare (senza chiave, CC BY 4.0, una riserva), e a dicembre la regola «aggiunge una pioggia, non la toglie» **passa**. Restano al committente: se farlo, con quale fondo della mappa, e il filtro degli echi
  fissi (Budapest), che vuole giorni nuovi. L'estate non si sa. In Italia resta il radar della Protezione Civile: a Roma, Napoli, Firenze, Palermo e Cagliari OPERA non vede.
- [ ] **La riga del radar e il foglio intero, sul telefono** («La review della PR 251», 28 dic 2026): **provate dal committente lo stesso giorno** la riga e la pagina con un cielo asciutto, a Milano, e la scheda con la pioggia, a Giarre. Restano: «Riprova» senza rete, il ritorno
  all'app dopo un minuto con il foglio aperto, una pioggia entro 5 km sulla scheda. **E dopo un temporale vero**, d'estate: se a dieci minuti le celle saltano, passare a cinque (36 richieste, fino a 1,6 MB).
- [ ] **La pioggia nei dintorni, sul telefono** («L'immagine del radar nei dintorni», 27 dic 2026): la scheda sotto le prossime due ore, il foglio nei
  due temi, lo zoom fra 25 e 75 km, un luogo di mare e uno di confine, un carattere grande, il collegamento alla mappa della Protezione Civile. (L'immagine per il README è fatta: «Le parole del
  radar, la sua immagine e il README», 27 dic 2026.)
- [ ] **Le allerte degli Stati Uniti, sul telefono e dal vivo** («Le allerte del National Weather
  Service», 27 dic 2026): un luogo negli Stati Uniti con un'allerta in vigore: la scheda su Oggi, il
  foglio col testo del servizio, la risposta in Avvisi, la frase del giorno con un watch o un warning,
  la notifica una volta sola, e che se ne vada quando il servizio la toglie; in italiano e in inglese.

### Da decidere: se e quando

Fuori dalle fasi attive dal 16 nov 2026: il committente non ha ancora deciso se farle, tutte o
alcune, né quando. Niente qui si comincia senza il suo via. Dal 27 dic 2026 ogni voce porta **il parere** di chi l'ha
valutata, chiesto dal committente («tieni a mente le idee non iniziate con a fianco la tua opinione»); sono in ordine di quanto
le farei.

- **La qualità dell'aria dei prossimi giorni** (archivio 24, «La nebbia è una possibilità, e i pollini dei prossimi giorni», «Non fatto»).
  **Parere: sì, piccola**, come i pollini: una riga nel giorno aperto e solo quando l'aria è cattiva. Serve a chi corre o ha l'asma, un
  decimo di chiamata. Prima, quanto la previsione dell'aria coglie i giorni cattivi.
- **La temperatura della media di tre modelli, dal quarto giorno, una grandezza per volta** (dal 27 dic 2026, archivio 24,
  «Le probabilità si possono combinare»). Sugli archivi la massima migliora in sei fette su sei (3–16%), la minima in
  cinque e peggiora dell'8% nell'estate della pianura padana. Da decidere su un periodo mai guardato, con il margine
  scritto prima e la striscia oraria che resta d'accordo con la massima. **Cambia** la chiusura della 18.2 (archivio 17).
  **Parere: vale una misura, non una fretta.** Il guadagno è qualche decimo di grado dal quarto giorno in poi, che quasi nessuno nota; ma è
  gratis in chiamate, perché i testimoni si chiedono già. Solo la massima, e solo se passa sul periodo nuovo.
- **Il caldo con la soglia del luogo** (casella in «Aperto»). **Parere: giusta, e da non anticipare.** Senza l'estate 2027 sarebbe una soglia
  cucita sui dati che l'hanno suggerita.
- **Gli avvisi ufficiali fuori dall'Italia, a chiusura garantita** (era lo step 14.12 della
  Fase 14; archivio 07, «Fase 14 — Il motore contro i motori premium», e archivio 08, «14.12
  resta in attesa», 28 ott 2026). Aspettava una base di lettori in Europa; dal 16 nov 2026 non
  è più uno step di una fase. Dal 27 dic 2026 gli **Stati Uniti** sono fatti, con il National Weather
  Service («Le allerte del National Weather Service»): resta il resto d'Europa.
  **Parere: solo con lettori là, e un Paese alla volta**, dove un'autorità risponde per un punto come fa il NWS. Il difetto della Fase 12
  veniva dalle aree da far combaciare: rifarla per tutta l'Europa insieme vuol dire riprenderselo.
- **Il meteo di Chiaro ad altre app con la trasmissione di Gadgetbridge** (issue #72). Era
  «decisa, da fare quando c'è spazio» (archivio 11, «Il meteo di Chiaro ad altre app: la
  trasmissione di Gadgetbridge», 2 nov 2026); dal 16 nov 2026 il se e il quando tornano da
  decidere. Il come resta quello scritto allora, se si fa: `ACTION_GENERIC_WEATHER`, spenta di
  default, gli stati di Chiaro e non il `weather_code`, nessuna richiesta in più se il job gira
  già, niente coordinate, un intent esplicito per app. L'issue resta aperta: lì è scritto che
  si farà, senza data.
  **Parere: per ultima.** Serve a chi ha un orologio con Gadgetbridge, pochi lettori; è piccola e innocua, ma ogni strada in più verso
  altre app è una cosa da mantenere. La farei se qualcuno la chiede nell'issue.

Uscite da questa lista il 6 dic 2026, il giorno dopo esserci entrate: **l'ora bagnata del modello
fuori dalla pianura padana** e **il quarto d'ora dell'hero nella pianura padana**, rimisurate e
decise (archivio 20, «I rovesci possibili, e il quarto d'ora dell'hero lasciato com'è», 6 dic 2026).

Uscito da questa lista il 19 nov 2026, perché fatto: **il temporale dedotto dalla CAPE** (archivio
15, «La review del motore, punto 4»), partito lo stesso giorno come step 17.4 e 17.5 della Fase
17, una possibilità del giorno e non un pericolo dell'ora (archivio 16, «17.4», «17.5» e «17.8»).

Riletto il 27 dic 2026, all'archivio 24: i rimandi alle sezioni dal 15 al 27 dic 2026 dicono ora «archivio 24»; aperte 54 caselle.

Riletto il 15 dic 2026, all'archivio 23, con la 2.1.0: le caselle nate dal 12 dic 2026 rimandano all'archivio 23 (`docs/planning/23-verso-2.1.0.md`); nessuna fase è attiva; restano aperte 32 caselle: dodici prove dal vivo o misure che aspettano il tempo o la stagione (la nebbia dei due modelli, l'hero nelle ore da 0,1 mm, «Velato», la brina, i rovesci possibili, e la prossima estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre modelli; i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, il cielo d'inverno contro il satellite, che aspetta febbraio 2027), la causa del crash nativo dei test di debug, e diciannove prove sul telefono, che la 2.1.0 pubblica senza aspettare (archivio 23, «La 2.1.0», «Che cosa questa versione pubblica senza una prova sul telefono»): quelle dell'8-10 dic 2026 («Aggiornato…» con il testo grande, il gelo dell'ora dopo l'alba, le parole del gelo, TalkBack), quelle del 10-12 dic 2026 (le due notifiche, le righe dopo Material 3 1.5, tutta la famiglia delle icone, «A colpo d'occhio» di una riga, «Gelo stamattina») e quelle di questo periodo (il gelo della sera e la nebbia prima del gelo, la frase dopo la review, la pioggia delle prossime due ore all'ora, le card la sera, la percepita accanto alla parola del cielo, l'aria del riepilogo, il gelo senza l'ora); nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 12 dic 2026, all'archivio 22 (il registro aveva passato le 1 000 righe, a PR #225 e #226 unite): le caselle nate dal 10 dic 2026 rimandano all'archivio 22 (`docs/planning/22-dicembre-10-12.md`); nessuna fase è attiva; restano aperte la causa del crash nativo dei test di debug, le prove sul telefono di questi giorni (la notifica coi caratteri grandi su Android 17 o un Pixel, la notifica del README sul modello di Android 17, le righe e lo scorrimento dopo Material 3 1.5, tutta la famiglia delle icone, «A colpo d'occhio» di una riga, «Gelo stamattina» sul telefono e dal vivo) e quelle del 10 dic 2026 (il gelo dell'ora dopo l'alba e la sera che non tace; le parole del gelo, la brina del mattino e sulle card), «Aggiornato…» con il testo grande su un 4×1 basso e le prove con TalkBack, le prove dal vivo delle fasi passate (la nebbia dei due modelli, l'hero nelle ore da 0,1 mm, «Velato», la brina, i rovesci possibili, e la prossima estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre modelli), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 10 dic 2026, all'archivio 21 (il registro aveva passato le 1 000 righe): le caselle nate dal 7 dic 2026 rimandano all'archivio 21 (`docs/planning/21-dicembre-7-10.md`); nessuna fase è attiva; le prove sul telefono fino all'8 dic 2026 sono state segnate fatte dal committente il 9 dic 2026; restano aperte le prove sul telefono del 10 dic 2026 (il gelo dell'ora dopo l'alba e la sera che non tace; le parole del gelo, la brina del mattino e sulle card), «Aggiornato…» con il testo grande su un 4×1 basso e le prove con TalkBack, le prove dal vivo delle fasi passate (la nebbia dei due modelli, l'hero nelle ore da 0,1 mm, «Velato», la brina, i rovesci possibili, e la prossima estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre modelli), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 7 dic 2026, all'archivio 20 (il registro aveva passato le 1 000 righe): le caselle nate dal 4 dic 2026 rimandano all'archivio 20 (`docs/planning/20-dicembre-4-7.md`); la Fase 21 non si fa, e al suo posto sono entrate la frase sulla riga di oggi e la riga della sera dell'hero, con la loro prova sul telefono; nessuna fase è attiva; restano aperte le prove sul telefono del 20.6 (con le card dei pericoli), del cielo dei widget, delle notifiche che vanno a capo e quelle più vecchie (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), le prove dal vivo delle fasi passate (la nebbia dei due modelli, l'hero nelle ore da 0,1 mm, «Velato», la brina, i rovesci possibili, e la prossima estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre modelli), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 4 dic 2026, all'archivio 19, a Fase 20 chiusa (il registro aveva passato le 1 000 righe): le caselle nate dal 2 dic 2026 rimandano all'archivio 19 (`docs/planning/19-dicembre-2-4.md`), dove sta anche la descrizione degli step della Fase 21, pianificata e non iniziata; nessuna fase è attiva; restano aperte la prova sul telefono del 20.6, una prova sul telefono più vecchia (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), le prove dal vivo delle fasi passate (la nebbia dei due modelli, l'hero nelle ore da 0,1 mm, «Velato», la brina, e la prossima estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre modelli), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 2 dic 2026, all'archivio 18, a Fase 19 chiusa (il registro aveva passato le 1 000 righe): le caselle nate dal 23 nov 2026 rimandano all'archivio 18 (`docs/planning/18-novembre-23-dicembre-2.md`); nessuna fase è attiva; restano aperte una prova sul telefono (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), le prove dal vivo delle fasi passate (la nebbia dei due modelli dopo il 30 novembre, l'hero nelle ore da 0,1 mm, «Velato», e la prossima estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre modelli d'estate) e una della Fase 19 (la brina, dal vivo, quest'inverno), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 23 nov 2026, all'archivio 17, a Fase 18 chiusa (il registro aveva passato le 1 000 righe): le caselle nate dal 19 nov 2026 rimandano all'archivio 17 (`docs/planning/17-novembre-19-23.md`); nessuna fase è attiva; restano aperte due prove sul telefono (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), le prove dal vivo delle fasi passate (la nebbia dei due modelli dopo il 30 novembre, l'hero nelle ore da 0,1 mm, «Velato», e la prossima estate il temporale senza la soglia, il temporale possibile e i rovesci) e una della Fase 18 (il cielo dei tre modelli d'estate e nella nebbia), i rovesci in pianura padana da ricontare dopo l'estate 2027, il temporale possibile accanto a un'ora vuota, e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia. Riletto il 19 nov 2026, all'archivio 16, a Fase 17 chiusa (il registro aveva passato le 1 000 righe): le caselle nate dal 17 nov 2026 rimandano all'archivio 16 (`docs/planning/16-novembre-17-19.md`); nessuna fase è attiva; restano aperte due prove sul telefono (l'icona di «A colpo d'occhio» più dentro, le stelle cadenti), sei prove dal vivo (la nebbia dei due modelli dopo il 30 novembre, l'hero nelle ore da 0,1 mm, «Velato», e la prossima estate il temporale senza la soglia, il temporale possibile e i rovesci) e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia, e il temporale dedotto dalla CAPE ne è uscito, fatto. Riletto il 17 nov 2026, all'archivio 15, dopo il merge della review del motore (PR #181): le caselle nate dal 16 nov 2026 rimandano all'archivio 15 (`docs/planning/15-novembre-16-17.md`); nessuna fase è attiva; restano aperte una prova sul telefono (l'icona di «A colpo d'occhio» più dentro), tre prove dal vivo (la nebbia dei due modelli dopo il 30 novembre, l'hero nelle ore da 0,1 mm, il temporale senza la soglia la prossima estate), il cielo d'inverno contro il satellite, che aspetta febbraio 2027, e «Velato», misurato e rimandato a una sessione sua, con il passo scritto nell'archivio 15; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge, gli avvisi ufficiali fuori dall'Italia e, dal 17 nov 2026, il temporale dedotto dalla CAPE. Riletto il 16 nov 2026, all'archivio 14, a registro chiuso: le caselle nate dal 12 nov 2026 rimandano all'archivio 14 (`docs/planning/14-novembre-12-16.md`); la Fase 16 e la Fase 14 sono chiuse e nessuna fase è attiva; restano aperte una prova sul telefono (quel che cade nell'hero del Cielo) e il cielo d'inverno contro il satellite, che aspetta febbraio 2027; nessuna proposta non decisa; «Da decidere: se e quando» tiene la trasmissione di Gadgetbridge e gli avvisi ufficiali fuori dall'Italia, che non sono lavoro finché il committente non lo dice. Riletto il 12 nov 2026, all'archivio 13, all'inizio del 16.11: le caselle nate dal 12 nov 2026 rimandano all'archivio 13 (`docs/planning/13-novembre-12.md`), la descrizione degli step della Fase 16 resta nell'archivio 11 (16.11 aperto: «Fase 16», «Gli step»); restano aperte le prove sul telefono (la revisione di Oggi, l'hero, 16.8, 16.9, e 16.10 che decide se «Punta il telefono» si tiene), il peso della cifra da confermare, la trasmissione di Gadgetbridge decisa e da fare, 14.12 in attesa e il cielo d'inverno contro il satellite; due proposte non decise, la nebbia, il temporale e la meteora nella finestra e nell'hero del Cielo, e il fuso della macchina nelle immagini dei widget del README. Riletto il 12 nov 2026, all'archivio 12, all'inizio del 16.8: le caselle nate dal 10 nov 2026 rimandano all'archivio 12 (`docs/planning/12-novembre-10-11.md`), la descrizione degli step della Fase 16 resta nell'archivio 11 (16.8–16.11 aperti: «Fase 16», «Gli step»); restano aperte le prove sul telefono (la revisione di Oggi, l'hero, le due caselle del 16.4, 16.5, 16.6, 16.7, la notte bianca), il peso della cifra e «Costellazioni» accesa da confermare, la trasmissione di Gadgetbridge decisa e da fare, 14.12 in attesa e il cielo d'inverno contro il satellite; due proposte non decise, la nebbia, il temporale e la meteora nella finestra e nell'hero del Cielo, e il fuso della macchina nelle immagini dei widget del README. Riletto il 10 nov 2026, all'archivio 11, all'inizio del 16.3: le caselle nate dal 2 nov 2026 rimandano all'archivio 11 (`docs/planning/11-novembre-2-10.md`), dove sta anche la descrizione degli step della Fase 16 (16.3–16.11 aperti: «Fase 16», «Gli step»); restano aperte le prove sul telefono (la revisione di Oggi, l'hero, 16.1, 16.2), il peso della cifra da confermare, la trasmissione di Gadgetbridge decisa e da fare, 14.12 in attesa e il cielo d'inverno contro il satellite; una proposta non decisa, la nebbia, il temporale e la meteora nella finestra e nell'hero del Cielo. Riletto il 2 nov 2026, all'archivio 10, con la 2.0.0: le caselle chiuse dal 29 ott 2026 (15.13, 15.14) rimandano all'archivio 10 (`docs/planning/10-verso-2.0.0.md`); restano aperte 14.12, in attesa, e il cielo d'inverno contro il satellite, che aspetta dicembre; nessuna proposta non decisa. Riletto il 29 ott 2026, dopo la rilettura della Fase 15: aperte 15.13 e 15.14, la coda; e come prima 14.12, in attesa, e il cielo d'inverno contro il satellite, che aspetta dicembre; nessuna proposta non decisa. Riletto il 29 ott 2026, all'archivio 09: le caselle della Fase 15 sono tutte chiuse (in `docs/planning/09-ottobre-28-29.md`), restano aperte 14.12, in attesa, e il cielo d'inverno contro il satellite, che aspetta dicembre; nessuna proposta non decisa. Riletto il 28 ott 2026, all'archivio 08, lo stesso giorno dell'apertura della Fase 15: le caselle sopra sono della Fase 14 (14.12 in attesa) e della Fase 15 (in `docs/planning/08-ottobre-27-28.md`), nessuna proposta non decisa. Riletto il 27 ott 2026, all'archivio 07: le caselle della Fase 14, nessuna proposta non decisa. Fino al 26 ott 2026 nessuna casella aperta (riletto il 22 ott 2026, all'archivio 06):
le ultime chiuse quel giorno stanno in `docs/planning/06-ottobre-20-22.md`, «Cielo: la finestra
reale nella card Stanotte», «Il widget «Momenti del cielo» va via», «Le notifiche: ogni riga nella
forma che sta in una riga», «Il widget «Le prossime ore» va via».

---

## Registro dal 27 dic 2026, dopo l'archivio 24

## Le allerte del National Weather Service (committente, 27 dic 2026)

**La richiesta.** «Intanto procedi con le allerte NWS», il punto 7 della review: un luogo negli Stati Uniti non aveva alcuna allerta
ufficiale, e il servizio che le emette le dà gratis, senza chiave e di pubblico dominio. Cambia in parte «14.12 resta in attesa»
(archivio 08): il resto d'Europa resta dov'è.

**Perché qui non torna il difetto della Fase 12.** Allora un'area che non trovava riscontro diceva «nessuna allerta» (VISION §12.8). Qui si
chiede un **punto** e la geometria la fa il servizio: non c'è una tabella nostra che possa mancare un'area. Quel che resta si chiude sul sicuro:
una voce che non si legge rende la lettura «non leggibile», una lettura non arrivata lascia la precedente con la sua età, e «Nessuna allerta in
vigore» si dice solo di una lettura intera e di meno di due ore.

**Le decisioni.**
- **Un modello suo** (`UsAlert`), non altri valori nel bollettino della Protezione Civile: là tre rischi con un livello al giorno, qui decine di
  eventi con inizio e fine. Le superfici, l'interruttore «Avvisami delle allerte» e i due canali sono gli stessi: è l'allerta ufficiale del
  luogo, e un luogo ne ha una delle due.
- **La classe è l'ultima parola dell'evento**: warning rosso, watch arancione, tutto il resto giallo. Non la `severity` del CAP: è la gravità
  stimata del fenomeno, mentre la classe è quel che si chiede di fare, ed è la parola che radio e telefono usano là.
- **Le parole**: in inglese il nome del servizio; in italiano «Allerta», «Preallerta», «Attenzione» e il fenomeno. Il testo del servizio è
  citato intero e non tradotto; si uniscono solo gli a capo, messi a 69 caratteri per una stampante.
- **Fuori gli avvisi per chi è in mare** (Small Craft, Gale, Storm Warning…): il punto di San Juan il 27 dic ne riportava uno per la città. Fuori anche
  quel che non è tempo (minori scomparsi, guasti telefonici). Un evento del tempo senza una parola nostra si mostra col suo nome.
- **Una notifica per allerta**: ogni aggiornamento ha un identificativo nuovo, quindi si riconosce dal numero del VTEC; il watch che diventa
  warning è un'altra e suona. Senza VTEC (uno «Special Weather Statement»): una al giorno per ufficio e nome. Se il servizio la toglie, la notifica
  se ne va.
- **La frase del giorno**: un warning o un watch di oggi in testa, quello di domani dopo l'ora grave di oggi, come la Protezione Civile.
  Un advisory resta sulla scheda, ma se è di acqua o di neve zittisce «Asciutto per i prossimi giorni». I widget prendono la frase, nessun chip.

**Il limite, detto nell'app.** Uno sguardo l'ora nel lavoro condiviso (ogni dieci minuti a pagina aperta): l'allerta per un tornado vive mezz'ora e può
sfuggire. Il foglio, la guida e il README lo dicono e rimandano agli avvisi di emergenza del telefono. Un controllo più fitto vorrebbe un
servizio sempre acceso o un server, che la regola della batteria esclude.

**Il costo.** Una richiesta l'ora per luogo negli Stati Uniti: 230 byte senza allerte, circa 25 KB con tre. Non tocca il conto di Open-Meteo. Il
servizio vede il luogo arrotondato a un chilometro circa, e la riga della privacy lo dice.

**La sonda** mensile rilegge i campi (`tools/probe_nws.py`): il 27 dic 2026, 566 allerte nel paese, 556 col VTEC, 33 nomi, nessuna voce
illeggibile.

**Verificato**: i test nuovi (motore, fonte su otto voci vere, passo del lavoro, pagina Avvisi, parole, notifica, frase del giorno) e la suite
intera col lint; scheda e foglio di Oggi disegnati e guardati in italiano e in inglese.
**Non visto qui**: un telefono, e un'allerta che arriva dal vivo.

## Il radar: R1, il risultato (27 dic 2026)

**L'esito: il radar passa il criterio** scritto prima dei numeri (archivio 24, «Il radar: R1, la misura»). 196 235 rapporti di 24 aeroporti, sei
mesi del 2025. Nei mesi di scelta ha vinto «il massimo su 5 km, da 0,5 mm/h, e l'app dove il radar non vede»; nei mesi di controllo, agosto e
dicembre (65 347 rapporti, 4 260 con pioggia):

| | l'app: giusti / presi / CSI | il radar: giusti / presi / CSI |
|---|---|---|
| tutti | 59% / 55% / 0,40 | **70% / 72% / 0,55** |
| pianura padana | 82% / 55% / 0,49 | 75% / 68% / 0,55 |
| resto d'Italia | 47% / 55% / 0,34 | 66% / 75% / 0,54 |
| agosto | 44% / 35% / 0,24 | 62% / 83% / 0,55 |
| dicembre | 63% / 61% / 0,45 | 73% / 68% / 0,55 |

- (a) +0,15 di CSI, ne chiedeva 0,10; (b) né le due zone né le due stagioni scendono; (c) giusti 70% contro 59%.
- **D'estate cambia l'app**: ad agosto l'hero vede un terzo delle piogge in corso, il radar più di quattro su cinque.
- **Dove non aiuta**, letto e non nascosto: la pianura padana di dicembre, 0,56 → 0,52. Là la pioggia è pioviggine, e il radar sente circa il 28% di
  quella d'autunno e d'inverno. In tutta la pianura è anche giusto meno spesso dell'app (75% contro 82%), perché ne prende di più. Il criterio
  guardava le zone e le stagioni, non il loro incrocio: la regola resta una, e non si ritaglia sugli stessi dati.
- **R3, la stessa immagine come previsione**: fra 30 minuti batte ancora l'app (0,50 contro 0,40), fra 60 quasi non più (0,42 contro 0,40) e in
  pianura perde (0,45 contro 0,49). Un «smette fra venti minuti» dal radar è plausibile, un «fra un'ora» no.

**Quel che manca è la fonte dal vivo**, non la prova. L'archivio finisce al 2025. L'API del radar della Protezione Civile ha rifiutato le richieste da
questo ambiente; LibreWXR è il servizio di una persona sola, con termini per uso interattivo ordinario; ArcoDataHub vuole una chiave. Nessuna delle
tre soddisfa oggi «gratis, senza chiave» con termini che reggano un'app. **R2 non si comincia** finché il committente non sceglie: sta in «Da decidere».
I dati restano in `tools/measurements/radar-2025.json.gz`.

**Un limite della prova**: gli aeroporti sono in pianura o sulla costa. Di un paese in valle, dove il monte copre il radar, non dice niente; il
radar non vedeva il luogo nello 0,5% dei casi in pianura padana e nel 7,5% altrove.

## Il radar nell'app (committente, 27 dic 2026)

**La richiesta.** «Prepara il testo della richiesta alla Protezione Civile. Ma intanto non possiamo implementare nell'app? […] La licenza la riporta?»

**Corregge la sezione qui sopra.** Vi è scritto che manca una fonte dal vivo che regga un'app: non era vero. La licenza era già in VISION §12.5
dal 9 set 2026, e la documentazione dell'API non era stata riletta.
- **La licenza** (dpc-radar.readthedocs.io, «Termini di licenza», letta il 27 dic 2026): CC BY-SA, «è consentito copiarli, distribuirli, modificarli e
  utilizzarli anche per fini commerciali, a condizione di citare la fonte Radar-DPC e di rilasciare eventuali opere derivate con la stessa licenza».
- **L'API** è descritta come «utile […] per il lavoro con i servizi esposti da parte di applicazioni di terze parti», senza chiave.
- **Il rifiuto** del 22 nov 2026 non si ripete: oggi risponde, da questo stesso ambiente. Perché allora no, non si sa.
- **Quel che non è scritto**: quante richieste sono ammesse, da quali reti, e chi avvisare. È la domanda della lettera, non un divieto.

**Come si legge.** L'immagine SRI è un GeoTIFF di 478 KB, 1 km, un'immagine ogni 5 minuti, 7–12 minuti dopo. Il file sta su un deposito che serve
intervalli di byte: bastano l'indice in fondo e cinque righe su 1 400, **circa 15 KB** in cinque richieste, 0,7 secondi. Il lettore è nostro (`RadarImage`):
Android non ne ha uno, e una libreria per un file solo sarebbe troppo. La proiezione cade sul quadrato giusto in 24 aeroporti su 24. L'intestazione
`origin` è quella che la documentazione chiede; il nome del client resta quello di Chiaro.

**Le decisioni.**
- **La regola è quella misurata**, senza aggiunte (STATES §5): 0,5 mm/h entro 5 km, immagine di 25 minuti al più.
- **Due prudenze che la misura non aveva**: un temporale o una pioggia che gela di adesso non si tolgono; la forza della pioggia viene dal quadrato
  del luogo, non dal massimo lì intorno.
- **Solo l'adesso di Oggi.** Non i widget, ridisegnati una volta l'ora; non le ore, il giorno, le notifiche né le regole del lettore. Un widget può quindi
  dire «Coperto» mentre Oggi dice «Pioggia»: ognuno è vero alla sua ora.
- **La frase di una pioggia che la previsione non aveva** è il fatto solo: «Sta piovendo: lo vede il radar». Quando smette non lo sa chi non l'ha vista cominciare.
  Se l'ora in corso è bagnata anche per il modello, resta la frase di sempre con la sua fine.
- **Un'aggiunta, mai una dipendenza**: un errore, un file cambiato, un luogo non visto, e parla il modello come prima. Niente su disco.
- **Il costo**: cinque richieste ogni cinque minuti al massimo, solo con Oggi aperta e non col risparmio energetico. Non tocca Open-Meteo.
- **La privacy**: il servizio vede chiedere una striscia alta cinque chilometri e larga quanto l'Italia, mai il luogo.

**Visto disegnando la pagina**, e corretto: le due righe del piede una sull'altra; «Niente ombrello oggi» nella scheda sotto una pioggia in corso.

**Verificato**: i test della regola, del lettore su pezzi dell'immagine vera, della frase; una lettura dal vivo di Milano, Roma e Palermo; la pagina guardata.
**Non visto qui**: un telefono, una rete mobile, una connessione dall'estero, e una pioggia vera contro la finestra.

## La riga del radar che manca, e le idee sul radar (committente, 27 dic 2026)

**La richiesta.** Che chi guarda Oggi capisca, con discrezione, quando il radar non c'è; il parere accanto alle idee non iniziate; e due domande:
se il radar può dire altro, e se un'immagine della zona ha valore, «niente over engineering o rumore».

**La riga.** In fondo a Oggi, al posto dell'attribuzione del radar, solo in Italia e solo dopo il primo sguardo:
- «Radar non disponibile: vale la previsione»: nessuna risposta, o l'ultima immagine ha più di 25 minuti;
- «Il radar ora non vede questo luogo: vale la previsione»: l'immagine c'è e quel punto no. In una valle in ombra «non disponibile» sarebbe stato
  per sempre, e falso;
- «Radar in pausa (risparmio energetico): vale la previsione»: l'app non l'ha chiesto, e trascinando in basso lo chiede.
Non in alto e senza colore: la pagina vale quanto valeva prima del radar. **Trovato scrivendola**: un'immagine che non vedeva più il luogo teneva
in piedi quella di prima; ora il radar cieco è una risposta, e un file illeggibile un'altra (`RadarLook`).

**Che cos'altro può dire il radar.** Uno sguardo ai dati di R1 (stazioni asciutte all'istante, 183 165 rapporti; **esplorativo**: nessun criterio scritto prima):

| la previsione dice | il radar, entro 10 km | casi | piove entro 30 min | entro 60 min |
|---|---|---:|---:|---:|
| pioggia entro un'ora | niente | 3 908 | 6% | **16%** |
| pioggia entro un'ora | qualcosa | 1 274 | 23% | 39% |
| pioggia entro un'ora | forte, o già sul luogo | 1 822 | 30–44% | 48–57% |
| asciutto | niente | 167 623 | 0% | 1% |
| asciutto | qualcosa, anche forte | 6 389 | 8–14% | 14–23% |

- **Vale**: la prima riga, più di metà delle volte che la previsione dà pioggia entro un'ora. È in cima a «Da decidere».
- **Rumore**: «c'è pioggia vicina» sotto una previsione asciutta. Non arriva quattro volte su cinque.
- **Non c'è**: i fulmini e l'indice dei temporali forti, elencati nella documentazione, dall'API tornano vuoti (27 dic 2026).
- **Non ora**: la grandine (`POH`), che gli aeroporti non bastano a misurare, e un falso allarme di grandine costa caro; la pioggia caduta
  nell'ultima ora (`SRT1`), radar e pluviometri insieme: più vera di quella del modello che il riquadro dice già, ma nessuno la cerca lì.
- **Mai**: una notifica «sta per piovere», che vorrebbe un controllo ogni cinque minuti in sottofondo; le card, ridisegnate una volta l'ora.

**L'immagine della zona**: il parere è in «Da decidere». Il peso, su un'immagine vera di oggi: 60 km di lato 19 KB in media, 100 km 31, 150 km 45 (al
massimo 49, 80 e 114).

**Verificato**: i test delle tre assenze, del radar cieco contro il file illeggibile, della pagina col servizio spento e col risparmio energetico;
le righe guardate in italiano e in inglese.

## La pioggia tra poco: la misura (committente, 27 dic 2026)

**La richiesta.** «Procedi con la misura della pioggia tra poco. Valuta bene l'implementazione, deve essere di qualità e da app premium.»

**La domanda.** Quando l'app annuncia pioggia che comincia entro un'ora e il radar non ne vede nei dintorni, l'annuncio va tolto? Il primo sguardo
(«La riga del radar che manca, e le idee sul radar») diceva 16 volte su 100 a 10 km, ma toglieva anche 3 delle 10 piogge annunciate e
arrivate: il raggio giusto è probabilmente più largo, e si sceglie qui.

**Che cos'è un annuncio**, come l'app lo dice: dove legge i quarti d'ora (dal 43,6° N in su) il primo quarto bagnato, 0,1 mm/h con l'ora ad
almeno il 20%, che comincia entro 60 minuti; altrove l'ora da ombrello, 70% e più di qualche goccia. Il momento conta solo se l'hero
adesso è asciutto, cioè se il radar non vede pioggia sul luogo (`RadarNow`). **È arrivata** se un METAR dell'ora che segue riporta
precipitazione, o la riporta finita da poco (gruppo RE).

**«Niente nei dintorni»**: il massimo entro R km sotto una soglia (0,1, 0,2, 0,5 o 1 mm/h), con almeno il 90% di quel raggio visto dal radar. R: 5,
10, 15, 20, 30, 50 km.

### Il criterio, scritto prima dei numeri

Si sceglie su giugno–agosto e ottobre–dicembre 2025: fra le regole che lì perdono al più il **20%** delle piogge annunciate e arrivate, e che
tolgono annunci avverati al più il **20%** delle volte, quella che ne toglie di più. Il 20% non è cucito qui: è la soglia sotto cui l'app non dice pioggia
(`PROBABLE_PCT`). Si controlla su mesi **mai guardati**: gennaio–maggio e settembre 2025, giugno–agosto 2024. Entra solo se lì:

- (a) degli annunci tolti se ne avvera al più il **20%**, e al più il **25%** al Nord, al Centro-Sud, d'estate e nel resto dell'anno (fette con almeno 100
  annunci tolti);
- (b) gli annunci che restano hanno ragione almeno **10 punti** più spesso di tutti quelli di prima;
- (c) le piogge annunciate e perse sono al più il **25%**;
- (d) toglie almeno **un annuncio su quattro**: meno non vale una regola in più.

Se nel 2024 la probabilità non è archiviata, quell'estate conta per i soli quarti d'ora, come l'app fa quando la probabilità manca. Si stampano senza decidere: i
30 e i 120 minuti, e quanto spesso arriva senza annuncio una pioggia che il radar vede vicina.

**Il costo**: ~22 000 immagini d'archivio e ~800 chiamate a Open-Meteo, da un runner. Workflow `Measure radar soon`.

## La riga del radar rifatta, e i widget che dicono lo stesso (committente, 27 dic 2026)

**Dal telefono**, la prima prova vera: a Belluno, su Wi-Fi, il radar arriva e la sua ora è giusta. E quattro osservazioni, tutte accolte.

- **La licenza va nelle impostazioni**, con le altre: riga «Radar della pioggia», che apre la pagina della piattaforma con i suoi termini. La CC BY-SA
  ammette l'attribuzione «in qualunque modo ragionevole»; in fondo a Oggi resta di chi è il radar. Mancava anche il National Weather Service: aggiunto.
- **La riga in fondo stava male**: due righe di un secondo paragrafo, con un altro spazio. Ora è una riga in più dello stesso, nel suo registro.
- **«Pioggia di adesso» sembrava dire che piove.** Ora la riga dice solo un fatto, come «nuvole da più modelli»: «Radar della Protezione Civile, immagine
  delle 14:35». Scartata «pioggia dal radar»: la pioggia delle ore viene da Open-Meteo, e sarebbe stata falsa.
- **Il widget diceva «Ombrello verso le 16:00» mentre Oggi diceva «Sta piovendo».** Corregge «Il radar nell'app», che lasciava fuori le card dicendo
  «ognuno è vero alla sua ora»: chi guarda vede due risposte alla stessa domanda.

**Come le card seguono il radar.**
- **Uno sguardo solo per tutta l'app** (`RadarSource.last`), tenuto un'ora nella cache: una card è spesso disegnata da un processo appena nato.
- **Quando la parola cambia, si ridisegnano subito** (`RadarRefresh`), chiunque abbia guardato, la pagina o il lavoro periodico.
- **Il lavoro periodico guarda il radar** per i luoghi delle card in Italia: circa 15 KB a giro, e niente se non c'è una card.
- **Quando l'immagine invecchia**, 25 minuti, l'allarme che già ridisegna le frasi scadute la richiede, ma solo dove radar e previsione erano in
  disaccordo: una pioggia che dura non torna nuvola. A schermo spento non sveglia niente; col risparmio energetico non chiede.
- **Quel che resta**: una card può non sapere di una pioggia cominciata dopo l'ultimo giro del lavoro, un'ora di solito. Aprendo l'app si
  corregge da sola. Guardare più spesso in sottofondo costerebbe la batteria.

**Verificato**: lo stesso sguardo dà la stessa parola a pagina e card; la card torna alla previsione al minuto in cui l'immagine scade; il lavoro non chiede
niente senza card e non ridisegna se la parola è la stessa; lo sguardo resta dopo la morte del processo; le righe del piede guardate in italiano e in inglese.
**Da provare sul telefono**: una pioggia con la card sulla schermata.

## L'immagine del radar nei dintorni (committente, 27 dic 2026)

**La richiesta.** «Procedi con l'immagine del radar della zona. Fai un lavoro da designer e mettilo bene e in maniera coerente e nel posto giusto nella
schermata. Confermi i due livelli di zoom?» La specifica è in DESIGN §8.3d; qui le scelte e i loro perché.

- **Due livelli, confermati: 25 e 75 km.** Un quadrato del radar è un chilometro: più vicino di 25 km si ingrandiscono i quadrati, non si vede di più.
  75 km sono circa un'ora di strada per una pioggia che si muove. Più lontano è un'altra domanda, da mappa. È un'immagine sola: cambiare livello è uno zoom, senza attesa.
- **Nel posto giusto**: sotto «Pioggia nelle prossime 2 ore», sopra le ore. Prima *quando*, poi *dove*. Una scheda, non un'immagine a tutta pagina: spingerebbe le ore
  fuori dallo schermo per dire una cosa sola.
- **Solo quando c'è pioggia**: entro 25 km, o entro 75 se la pagina parla già di pioggia. Un quadrato isolato non conta: è spesso l'eco di un monte.
- **Due righe che l'immagine non lascia indovinare**: distanza e direzione, e poi quanta e quanto forte. Mai «in arrivo».
- **Nessuna mappa da fuori**: i confini sono le zone di allerta che l'app aveva già, unite per regione; le città, solo i comuni, vengono da GeoNames. 42 KB nell'app, zero richieste.
- **Il costo, misurato dal vivo**: l'immagine intera pesa da 50 KB (Roma, Palermo) a 135 (Belluno, Domodossola), più di quanto stimato. Quindi in due passi: prima le righe entro
  25 km, da 25 a 50 KB, e le altre solo se lì piove o se la pagina parla già di pioggia. Le card e il lavoro restano a 15.

**Disegnato e corretto guardandolo**, su due immagini d'archivio (il fronte di Roma del 2 dic 2025, i rovesci di Torino del 1° lug 2025) e una di oggi: i nomi impastati dal loro
alone; il punto del luogo, blu sul blu, ora è il segno del nastro; i quartieri fra le città; i confini doppi; i bordi a scalini.

**Verificato**: i test di quando la sezione c'è, delle parole, dell'immagine, della carta, dei contrasti, e della lettura con la zona intorno.

## La pioggia tra poco: il risultato (27 dic 2026)

**Non passa, e non entra.** Il criterio era scritto prima dei numeri («La pioggia tra poco: la misura»). Nei mesi di scelta ha vinto «niente entro 15 km da 0,2 mm/h»; nei
mesi mai guardati (269 582 momenti asciutti, 8 190 annunci di pioggia entro un'ora):

| | annunci tolti | fra i tolti, arrivate | i restanti hanno ragione | prima | piogge perse |
|---|---|---|---|---|---|
| tutti | 20% | 18% | 53% | 46% | 8% |
| Nord, i quarti d'ora | 19% | 19% | 55% | 48% | 7% |
| Centro-Sud, le ore | 22% | 17% | 49% | 42% | 9% |
| estate 2024 | 22% | 8% | 38% | 31% | 6% |
| resto dell'anno | 20% | 20% | 56% | 49% | 8% |

- **Tiene** su (a), quel che toglie era quasi sempre a torto, e su (c), perde poche piogge. **Manca** (b), sette punti invece di dieci, e (d), un annuncio su cinque invece di uno
  su quattro: poco, per una regola in più.
- **E degli annunci tolti il 37% si avvera entro due ore**: spesso la pioggia era solo in ritardo, e la frase sarebbe sparita per poi tornare.
- **Il primo sguardo prometteva troppo**, 16 su 100 e più di metà dei casi, perché contava ogni ora appena bagnata: contando gli annunci che l'app fa davvero, i più deboli
  non ci sono. La soglia non si sposta ora: il margine era stato scritto per questo.
- **Quel che serviva a chi legge c'è già**: «Pioggia nei dintorni» mostra se la pioggia annunciata è vicina o no, e lascia giudicare.
- **Una cosa imparata**: senza annuncio, con la pioggia entro 10 km, arriva entro un'ora 24 volte su 100. Conferma che la scheda non deve dire «in arrivo».

I dati restano in `tools/measurements/radar-soon.json.gz` (`analyze_against_metar.py --radar-soon`).

## I 25 km della scheda, controllati (committente, 27 dic 2026)

**La domanda.** «25 km pensi siano sufficienti come soglia per visualizzare l'immagine?» **Sì, restano**, e ora con i numeri: erano una scelta mia. Sui dati di
`radar-soon.json.gz`, luoghi asciutti, la pioggia più vicina e quanto spesso arriva:

| la più vicina | entro un'ora | entro due ore | la scheda comparirebbe |
|---|---:|---:|---:|
| fino a 10 km | 32% | 42% | 12% del tempo |
| 10–20 km | 12% | 21% | 18% |
| 20–30 km | 5% | 11% | 24% |
| 30–50 km | 2% | 5% | 34% |

Oltre i 25–30 km la pioggia quasi non arriva, e la scheda starebbe lì un terzo del tempo a dirlo. La percentuale del tempo conta anche i quadrati isolati, che l'app
scarta: la vera è un po' più bassa. Il caso in cui più lontano serve ha già la sua regola: se la pagina parla di pioggia, bastano 75 km.

**Estesa all'ombrello entro due ore** (committente, lo stesso giorno: «sì, estendila all'ombrello entro due ore»). «La pagina parla di pioggia» al Nord comprendeva le prossime due ore,
al Centro-Sud no, solo perché lì nessun modello calcola il quarto d'ora. Ora vale anche l'ora da ombrello che comincia entro due ore, letta sulle ore e non sulla frase, che
un'allerta può aver preso. Non oltre: di una pioggia delle 19 il radar di mezzogiorno non dice niente.

## La verifica finale delle card contro Oggi (committente, 27 dic 2026)

**La richiesta.** Che le card siano allineate a Oggi quando entra in gioco il radar. Con lo stesso sguardo dicono la stessa cosa in tutte le 56 situazioni provate: Nord e
Centro-Sud; previsione asciutta, bagnata, bagnata più tardi, temporale; radar asciutto, debole, forte, vecchio, cieco, muto, assente. Stesso stato, frasi che non si contraddicono.
- **Un ritardo, trovato e corretto**: una card si ridisegnava quando cambiava *se* piove, non *quanto*, e una pioggia passata da leggera a forte vi restava «leggera» fino
  all'allarme successivo. Ora il confronto è sullo stato che la card mostra (`RadarNow.word`): asciutto, o la pioggia con la sua forza. Una pioggia che resta della stessa forza non ridisegna niente.

## La review della PR 249: dieci correzioni (committente, 27 dic 2026)

**La richiesta.** Una review di controllo della PR 249 già in `main`, poi «correggi tutti i dieci punti con i test». Il primo è il solo grave, ed è uscito dal feed
vero, non dai test: la prova registrata non aveva nessuna allerta annullata.

**Le allerte degli Stati Uniti** (corregge «Le allerte del National Weather Service»).
- **Un'allerta annullata restava in vigore, e suonava.** L'app scartava i messaggi «Cancel»; il servizio lascia fra quelle in vigore, per ore, anche annullamenti
  che si chiamano «Alert». Alle 16:05 UTC, ad Arcata, un «High Surf Advisory» annullato da un'ora e mezza era ancora servito, con la sua fine di prima. Lo dice il VTEC:
  una riga di sole azioni `CAN`, `EXP` o `UPG` non è un'allerta (`UsAlertEngine.isClosed`).
- **«Fino a nuovo avviso» solo dove lo dice il servizio**, che lo scrive come un'ora di zeri: le 32 voci senza fine e con un VTEC sono tutte così. Uno «Special
  Weather Statement» o un «Air Quality Alert» non nominano una fine, e finiscono col loro testo.
- **La notifica dice quel che vale ancora.** Prima se ne andava solo quando non restava niente, e solo per il luogo attivo. Ora ogni giro riscrive, senza suono, quelle
  rimaste nella tendina di ogni luogo seguito, come fa per i livelli dell'Aeronautica: esce l'allerta tolta, cambiano le ore; se ne va quella di un luogo rimosso.
  Mai un'allerta che non aveva già detto, mai quella che chi legge ha scartato. Una lettura non intera non toglie niente.
- **La chiave passa l'anno.** Il numero del VTEC riparte a gennaio e la riga non dice di che anno è: una piena in corso avrebbe suonato di nuovo il 1° gennaio. Un evento che
  continua tiene la chiave con cui è stato letto. Senza VTEC, il giorno è quello dell'ufficio e non quello di Greenwich, che negli Stati Uniti cambia la sera.
- **«Freezing Spray Advisory» è per chi è in mare**, come la sua sorella maggiore, che era già fuori.
- **Una voce illeggibile si dice anche accanto a una che si legge**, su Avvisi e nel foglio; e da sola ha una scheda su Oggi. Era un silenzio.

**Il radar** (corregge «Il radar nell'app» e «La riga del radar rifatta»).
- **I cinque secondi dell'allarme delle card ora valgono.** Una chiamata bloccante non sente l'annullamento: con un limite di 1 secondo tornava dopo 8. Ora la richiesta cade
  quando chi chiede smette di aspettare, e di quello sguardo non resta niente.
- **Col risparmio energetico Oggi legge lo sguardo delle card**: l'immagine più nuova che l'app ha già, sua o del lavoro periodico. «In pausa» solo se non ce n'è una buona.
- **«Piove qui» solo se lo vede anche il radar.** Sotto un temporale che è della sola previsione la scheda dice la pioggia più vicina.

**Le misure.** Il merge aveva rilanciato su `main` le due del radar, che ricominciano da zero: annullate. Ora partono solo a mano, e una corsa a cui manca un aeroporto non
prende il posto dell'archivio. Le altre completano il file che c'è, e un merge non costa niente: restano come sono.

**Guardato e lasciato**: la probabilità di oggi a tarda sera, un po' alta, è già misurata e scritta (`docs/STATES.md` §11).

**Verificato**: un test per ogni correzione (la guardia degli script delle misure, provata a mano), la suite intera e il lint. **Non visto qui**: la notifica riscritta su un
telefono vero, con un'allerta che il servizio ritira.

## Le parole del radar, la sua immagine e il README (committente, 27 dic 2026)

**Tre richieste**, dal telefono (Trieste, un giorno senza pioggia), approvate prima di farle.

**«Dati delle», non «immagine delle».** In fondo a Oggi la riga diceva «immagine delle 16:50», e chi leggeva cercava un'immagine che senza pioggia non c'è. Ora:
«Radar della Protezione Civile, dati delle 16:50». Lo stesso nella guida. «Immagine» resta alla pagina del radar, che si apre solo quando l'immagine c'è.

**L'immagine del radar nel README** (`today-radar.png`): la pagina «Pioggia nei dintorni» di Pisa, alle 18:00 di oggi.
- **La città è quella in cui pioveva**: a Milano no, e aspettarla non aveva una data. Il committente ha scelto così. Le altre immagini restano di Milano, e il README lo dice.
- **Una scena vera** (`--scene rain --place Pisa`, `RainScene`): la previsione e l'immagine del radar dello stesso momento, il file intero com'è servito (540 KB), letto dal
  lettore dell'app a pezzi. Registrata su un runner (`readme-screenshots.yml`, voce `rain`): Open-Meteo qui rispondeva 429.
- **È anche il caso per cui il radar c'è**: ogni ora della sera data asciutta, e un rovescio sulla città. Un test ordinario lo tiene (`RainSceneTest`).
- Si apre a 25 km, la distanza che la pagina sceglie da sola con la pioggia così vicina.

**Il README riletto contro l'app.** Le sedici immagini ridisegnate sono uguali al byte. Corretto quel che era rimasto a prima del radar e delle allerte americane: «The data» e lo schema
citavano solo Open-Meteo; l'introduzione non diceva il radar; «fuori di proposito» ora distingue le mappe da sfogliare dalla pioggia intorno al luogo; `licenses/README.md` diceva
che l'app non mostra immagini del radar.
**Lasciato**: nei dettagli di Milano manca la riga del radar, perché la registrazione è del 23 novembre. Rifarla cambia ogni immagine e una trentina di test: si farà con la prossima.

## Il collegamento alla mappa della Protezione Civile (committente, 27 dic 2026)

**La richiesta.** «Sì, aggiungi il collegamento alla mappa ufficiale. Progetta bene questa implementazione anche nei testi.»

- **Dove**: in fondo alla pagina «Pioggia nei dintorni», sotto di chi è l'immagine, come nei fogli delle allerte. Non sulla scheda né in fondo a Oggi: chi lo cerca ha già
  aperto l'immagine e ne vuole di più.
- **Che cosa apre**: `radar.protezionecivile.it/?productType=SRI`. Aperto da un telefono, il sito parte dalla riflettività (VMI, in dBZ), un'altra immagine dello stesso
  momento: a chi arriva dalla nostra pagina sembrerebbe smentirla. Il parametro l'ha il sito stesso, e apre la pioggia in mm/h che Chiaro legge.
- **Il luogo resta sul telefono**: il sito si apre su tutta l'Italia, e l'indirizzo non dice dove si trova chi legge. La riga della privacy non cambia.
- **Le parole**: «Apri la mappa della Protezione Civile», «Open the Protezione Civile map». Dice di chi è e che si esce; nessuna riga in più sulla pagina. Che cosa ci si trova,
  tutta l'Italia e le ultime tre ore da rivedere, lo dice la guida; in inglese anche che il sito è in italiano.

**Verificato**: il sito aperto in un browser da telefono, con e senza parametro; un test tocca il collegamento e legge l'indirizzo; l'immagine del README ridisegnata e guardata.

## L'ultima ora del radar in movimento: il piano (committente, 27 dic 2026)

**La richiesta.** «L'animazione mettila in planning come prossima cosa da implementare. Metti le tue raccomandazioni di come farla.» **Decisa, non cominciata.** Cambia
«nessuna animazione» (VISION §3.2) e «no past frames» (§12.5).

**La domanda a cui risponde**: da che parte va. L'immagine ferma dice dov'è la pioggia, e la distanza da sola inganna: entro 10 km arriva entro un'ora il 32% delle volte («I 25 km della
scheda, controllati»). Il movimento lo mostra senza che l'app prometta niente, perché è tutto già successo.

**Quanto costa, misurato il 27 dic 2026** (sette immagini, una ogni dieci minuti, le righe entro 75 km):

| | dati | richieste | tempo |
|---|---:|---:|---:|
| Pisa, una alla volta | 478 KB | 29 | 13 s |
| Udine, tre alla volta | 969 KB | 29 | 5 s |

Nessun errore in queste due corse; lo stesso giorno, con cinque richieste insieme, qualche 503. A immagine sono quattro richieste: l'indirizzo, l'intestazione, l'indice (12 KB) e le righe.

**Le raccomandazioni.**
- **Solo sulla pagina, e solo se chiesta.** La pagina si apre ferma sull'ultima immagine, come ora; un tasto fa partire l'ora. Niente sulla scheda, sulle card o nel lavoro periodico:
  un mega non si spende per chi non l'ha chiesto. Col risparmio energetico il tasto c'è, perché toccarlo è chiederlo, come tirare giù la pagina.
- **Un'ora, sette immagini, una ogni dieci minuti.** Ogni cinque costerebbe il doppio; a 50 km/h una pioggia fa 8 km in dieci minuti, otto quadrati, e il movimento si legge. Più indietro
  dell'ora non serve alla domanda, e c'è la loro mappa.
- **Un giro, poi si ferma sull'ultima.** Dalla più vecchia, circa mezzo secondo l'una, un secondo e mezzo sull'ultima. Nessun giro infinito: si ripete toccando. Sotto l'immagine, una barra
  con sette tacche da scorrere col dito, che si fermano sulle immagini e mai in mezzo.
- **L'ora di ogni immagine sempre in vista**, grande e a cifre fisse, sulla pagina e non nel disegno. La frase in cima («Piove qui», distanza e lato) resta quella dell'ultima immagine e non
  cambia mentre scorre: è la risposta di adesso.
- **Niente fra un'immagine e l'altra.** Un taglio netto: una pioggia disegnata a metà strada non l'ha vista nessuno. Per lo stesso motivo niente freccia, niente «in arrivo», niente
  fotogrammi dopo l'ultimo. Una direzione a parole sarebbe un'affermazione nuova sul tempo: solo con una misura sua, e non in questo passo.
- **Quel che manca si vede.** Un'immagine che non arriva lascia la sua tacca vuota, e non si ripete la precedente sotto un'altra ora. Con meno di quattro su sette non si parte, e la pagina dice
  che le immagini di prima non sono arrivate. I quadrati che il radar non vede cambiano da un'immagine all'altra: si disegnano per ciascuna.
- **Il movimento ridotto** (`reducedMotion`): il tasto non c'è, resta la barra. TalkBack: la barra dice l'ora dell'immagine e se in quella piove sul luogo.
- **La rete**: `RadarSource.hour(city, now)`, un flusso che dà le immagini man mano, sulla stessa `ask` che cade quando chi chiede se ne va: chiuso il foglio, finite le richieste. L'ultima è già in
  mano. Due alla volta, non cinque; una riprova sola dopo un errore. In memoria soltanto, legate alla pagina aperta: niente su disco.
- **La memoria**: un'immagine disegnata a otto pixel il chilometro pesa 5,8 MB, sette 41. In movimento quattro pixel, 1,5 MB l'una; ferma, otto come ora.
- **Il mosaico non sta sempre fermo**: `RadarArea` porta il suo angolo, e ogni immagine si disegna con il proprio.

**I passi.**
- **R-A, i dati**: `RadarHour` in `:core:domain` (le immagini in ordine, i buchi, quando basta per partire) e `RadarSource.hour`, con i test su pezzi veri: un'ora intera, un buco, un 503, il foglio
  chiuso a metà.
- **R-B, la pagina**: il tasto, la barra, l'ora; chiaro e scuro, carattere grande, pieghevole, movimento ridotto; guardata su un'ora d'archivio con un fronte e su una di rovesci.
- **R-C, i testi e i documenti**: guida, DESIGN §8.3d, VISION, README, CHANGELOG. L'immagine del README resta ferma.

**Prima di cominciare**: la pagina di oggi vista sul telefono in un giorno di pioggia, da rete mobile, e la risposta della Protezione Civile sui limiti d'uso (la richiesta è ancora da spedire, in «Aperto»):
29 richieste a tocco sono la cosa da chiedere.
**È fatta quando**: parte entro 5 secondi su Wi-Fi, sta sotto 1 MB, un'immagine mancante si vede come tale, e chiusa la pagina non resta né una richiesta né un file.
**Nessuna misura contro gli aeroporti**: non afferma niente di nuovo sul tempo, mostra immagini vere con la loro ora.

## L'ultima ora del radar in movimento: fatta (committente, 27 dic 2026)

**La richiesta.** «Prima analizza e convalida e se necessario correggi o modifica il piano e poi implementa. Fai un lavoro di qualità da app premium e cura tutti i dettagli
soprattutto di UI/UX.» Il piano è la sezione qui sopra. Le sue due attese, la pagina vista sul telefono e la risposta della Protezione Civile, non ci sono ancora state: il
committente ha dato il via, e restano in «Aperto».

**Le correzioni al piano, dal servizio vero.**
- **Un'ora che non c'è torna con un'altra immagine, senza errore.** Chiesta quella delle 21:12, il servizio dà quella delle 21:10. Senza un controllo il piano avrebbe fatto proprio quel che
  vietava: la precedente sotto un'altra ora. L'ora vera è nel nome del file (`SRI/27-12-2026-21-10.tif`, UTC): se non è quella chiesta, è un buco.
- **Tre richieste a immagine, non quattro.** L'indice sta in fondo al file ed è lungo sempre uguale, 11 814 byte in più di venti immagini di tre giorni: letto il primo, degli altri si chiede subito la
  fine. Se un giorno cambia, si torna alla strada lunga. Vale anche per lo sguardo di sempre, che dal secondo in poi ne fa quattro.
- **Il costo misurato con il codice dell'app**, da questo ambiente: 18 richieste, due immagini alla volta.

| | dati | tempo |
|---|---:|---:|
| Pisa, rovesci | 313 KB | 1,3–2,4 s |
| Udine | 556 KB | 1,2–1,6 s |
| Roma, pioggia estesa | 546 KB | 1,3–1,9 s |

- **Trenta secondi al più**, poi quel che manca è un buco: con una rete muta le due prove di ogni immagine sarebbero durate minuti.
- **Il secondo e mezzo sull'ultima non serviva**: con un giro solo l'ultima resta. La sosta, un secondo, è sulla prima, dove l'occhio deve capire che si è tornati indietro di un'ora.
- **Col movimento ridotto un tasto ci vuole**, perché senza non arriva niente da scorrere: scarica, non parte, e lascia la barra.
- **La pagina lasciata aperta**, che il piano non diceva. Il radar ha un'immagine ogni cinque minuti e l'ora una ogni dieci: quella di mezzo si lascia passare, alla successiva l'ora avanza di un passo
  senza scaricare niente. Se il passo si perde, la pagina torna ferma sull'ultima. Così la frase in cima e l'ultima tacca sono sempre della stessa immagine.
- **Girato o aperto il telefono**, le immagini restano (`retain`); chiusa la pagina se ne vanno, con le richieste.

**Disegnata e corretta guardandola**, sull'ora di rovesci di Pisa e su quella di pioggia estesa di Roma, dello stesso giorno:
- **la barra c'è da subito**, con le tacche tenui: comparendo al tocco faceva crescere il foglio, e l'immagine saliva sotto il dito;
- **l'ora sta sotto l'immagine**, accanto al tasto, con quanto è indietro: «17:20», «30 minuti prima». Dalla nota in fondo l'ora è uscita, che scorrendo sarebbe stata un'altra;
- **le righe dell'attesa sono corte** («Arrivano le immagini…», «Immagini non arrivate»): più lunghe andavano a capo e spostavano la pagina;
- una riga «Un'immagine non è arrivata» è stata provata e tolta: lo dicono il cerchio vuoto, la guida e TalkBack.

**Quel che resta com'era nel piano**: niente fra un'immagine e l'altra, nessuna freccia, nessun «in arrivo», nessuna scritta sul dopo. Niente su scheda, card o lavoro periodico, niente su disco.

**La sonda** mensile guarda in più che l'immagine di un'ora prima ci sia e che il suo nome dica la sua ora: se il nome cambia, l'ora in movimento tace, e la sonda diventa rossa.

**Verificato**: i test dell'ora (buchi, passi, l'immagine dopo), della fonte su pezzi veri (un'ora intera, un'ora che non c'è, un 503 una volta e due, la rete muta, chi smette di guardare a metà),
della pagina (il giro una volta sola, il buco saltato, il dito, i passi di TalkBack, il movimento ridotto, la pagina chiusa, il telefono girato, da Oggi al tocco con il luogo giusto); la suite intera, il lint e la
versione minimizzata; la sonda dal vivo; la pagina guardata in chiaro, in scuro, col carattere a 1,3 e a 2.
**Non visto qui**: un telefono, una rete mobile, TalkBack dal vivo.

## La review della PR 251, e il radar sempre a un tocco (committente, 28 dic 2026)

**La richiesta.** Una review della PR 251 già in `main`, sei opinioni e una domanda: la scheda del radar solo con la pioggia o sempre? Poi: «difetti e voce fissa», e «riga di testo o card come quelle dei dettagli?».

**I difetti, provati uno per uno prima di correggerli.**
- **Il foglio si apriva a metà.** Su uno schermo da 832 dp «L'ultima ora» stava a 912 e l'immagine era tagliata. Ora si apre intero, come Luoghi e Avvisi.
- **Tornando all'app dopo cinque secondi il radar ripartiva da niente**: l'hero passava da pioggia a sereno finché la risposta non arrivava, la scheda spariva, il foglio si chiudeva con l'ora scaricata. L'ultimo sguardo ora vive
  quanto il ViewModel, e a freddo Oggi parte da quello delle card, se ha meno di 25 minuti.
- **Il segno del luogo copriva la pioggia più vicina.** Da Anterselva, sul telefono: «A 4 km», e il primo azzurro disegnato era a 7,8. Sulla scheda da 150 km l'alone ne copriva 8. La scheda ora ha la distanza con cui si apre la
  pagina (25 km se la pioggia è entro 12), con un anello che dice la scala, e il segno è un anello aperto.
- **Il foglio si chiudeva da solo** quando la pioggia usciva dai 25 km (cambia «L'immagine del radar nei dintorni»). Ora lo chiude solo chi legge.
- **Un dito sul giro poteva finire su un'altra immagine**: il giro, in attesa, non ricontrollava di essere stato fermato.
- **Un passo perso buttava via l'ora** (cambia «Se il passo si perde, la pagina torna ferma sull'ultima»): ora è un buco. La frase e le ore si contano sempre dall'ultima immagine che c'è, non da quella su cui finisce l'ora in
  mano, e «Ultima immagine» non resta più indietro di cinque minuti.
- **La mappa restava vuota un attimo** a ogni immagine nuova, e **la pagina saltava** quando una scheda compariva sopra chi leggeva: la lista ora ha le chiavi.
- **Un quadrato isolato si disegnava e non si diceva**: sotto «nessuna pioggia vista» sarebbe stata una contraddizione. Ora vale la stessa regola per le due cose.

**La voce fissa.** Né sempre in alto né solo con la pioggia: una mappa vuota ogni giorno è rumore, e la sola assenza non dice se è asciutto o se il radar manca. La sezione sopra le ore resta com'era; in più l'ultima riga dei
dettagli, sempre (DESIGN §8.3d).
- **Una card larga, non una tessera e non una riga di testo.** Le tessere sono un numero e che cosa farne, e non si toccano: una sola che si apre sarebbe un'eccezione che nessuno indovina, e la decima lascerebbe la griglia dispari. Il testo
  sulla carta è il registro del piè di pagina, e non sembra una cosa da toccare. Un segmento della stessa griglia, largo quanto lei e con la freccia, sta con i dettagli e dice che si apre.
- **Il costo di un giorno asciutto non cambia**: i 25 km che si leggevano già. I 75 si chiedono aprendo la pagina, e fino ad allora «Entro 75 km» è spento.
- **Le righe del radar che manca lasciano il piè di pagina** (cambia «La riga del radar rifatta»): le dice la riga del radar, che sta subito sopra e può anche riprovare. In fondo resta di chi sono i dati e di quando.
- Un disegno nuovo nella famiglia, `radar`: sono 92.

**Il nome del luogo sopra il titolo della pagina** (committente, lo stesso giorno, dopo averla provata sul telefono): il foglio intero copre quello in cima a Oggi. Non sulla mappa: al centro serve la pioggia. Sta nell'aria sotto la maniglia,
e niente si sposta né si rimpicciolisce (un test lo tiene).

**Lasciato com'è**: un'ora, sette immagini, ogni dieci minuti, fino a un temporale vero; l'altezza della scheda, che era fra le opinioni e non fra i difetti.

**Verificato**: un test per ogni difetto, più la riga in ogni suo stato, la pagina che aspetta, non risponde e resta asciutta, i 25 km che non diventano 75; la suite intera, il lint e la versione minimizzata; scheda, riga e pagina guardate
in chiaro e in scuro. Sul telefono l'ha provata il committente, con un cielo asciutto. Un test della PR 251 («chi smette di guardare lascia cadere la richiesta») è caduto una volta sotto carico, per una corsa sua: ora aspetta che la richiesta lenta sia partita.

**Un'ora o un'ora e mezza?** (committente, lo stesso giorno, prima della prova con la pioggia): resta un'ora. A 50 km/h sono già 50 km, e un rovescio di novanta minuti fa spesso non c'è più; il limite è il salto fra due
immagini, non la durata. Se un temporale vero andrà a scatti, prima i cinque minuti (13 immagini, 36 richieste).

## Il radar di riserva: i file del sito, e l'ora a cinque minuti (committente, 29 dic 2026)

**Il guasto.** Dalla tarda mattina del 28 dic 2026 il servizio della Protezione Civile dà 503: l'ultima immagine dichiarata resta quella delle 10:10 UTC (una volta è stata del 22), i link già dati sono scaduti. Le immagini intanto
nascono come sempre: il sito le mostra, il WebSocket le annuncia, ArcoDataHub vede fermo tutto quel che passa dal servizio. Il telefono, il PC del committente e questo ambiente ricevono lo stesso errore.

**La richiesta.** Prima «vorrei fare soluzioni documentate», e aspettare; poi, dopo un giorno: «vorrei implementare questa soluzione come riserva, un lavoro pulito e preciso», con scritto in piccolo da dove arrivano i dati, e
l'animazione ogni cinque minuti da entrambe le strade.

**I file del sito** (`RadarTiles`). `…/SRI/AAAA/MM/GG/HHMM/7/x/y/sri.webp`, i riquadri della mappa del web, 256 per 256: sembrano immagini e sono dati, il rosso è la pioggia da 0 a 100 mm/h (lo dice il codice del sito, `srcMin:0,srcMax:100`),
il trasparente è dove il radar non vede.
- **Non è una strada documentata per le altre app**: la documentazione chiama pubblico quell'archivio per un altro file, e dice che il sito si disegna da riquadri WebP, non dove né come si leggono. Per questo è la riserva e mai la prima, un file
  di forma diversa non è un'immagine, e la sonda mensile ne guarda uno.
- **Regolari**: 288 immagini su 288 in un giorno di guasto, pronte da 7,2 a 7,6 minuti dopo la loro ora, tutti i riquadri insieme. Restano due settimane. Un'immagine di un luogo è uno, due o quattro file, pochi KB.
- **Sugli stessi quadrati del servizio**: chi disegna e chi legge non sa distinguerle. Misurate sull'unica immagine avuta per le due strade (27 dic, 16:50 UTC): stessa copertura, nessuno sfasamento, metà dei quadrati bagnati di Pisa entro 0,16 mm/h e
  il 90% entro 0,7. L'arrotondamento è 0,2; il resto è sui fianchi dei rovesci, che i file smussano.
- **«Piove adesso» regge** (il criterio scritto prima: ancora meglio della sola previsione, in quel che dice e in quel che vede): 72% e 69% contro 59% e 55% (`docs/STATES.md` §11).

**Come si passa dall'una all'altra.** Prima il servizio, sempre. Se dà errore, o la sua ultima immagine ha più di 25 minuti, subito il sito; se tace, dopo quattro secondi per la pagina e due per una card, che ne ha cinque in tutto. Al giro dopo si riprova
il servizio: quando riparte, si torna da soli. L'ora in movimento segue la strada della sua ultima immagine, e se il servizio cade a metà passa al sito senza chiedergli dodici volte. Un'immagine più vecchia di quella in mano non la sostituisce.

**La scritta** (DESIGN §8.3d): in fondo alla pagina del radar, una riga in più del credito. Non «API» e «sito»: la prima è gergo.

**L'ora ogni cinque minuti** (cambia «Un'ora o un'ora e mezza?» e «L'ultima ora del radar in movimento: il piano»): tredici immagini, 36 richieste, circa un megabyte dal servizio e pochi KB dal sito. Tre decimi di secondo l'una, il giro dura quattro secondi e
mezzo. I nuclei di pioggia forte che non toccano più dov'erano prima passano dal 31% al 12% (499 celle dell'estate 2025): era già leggibile a dieci, ora scorre.

**Trovato scrivendola**: le immagini dell'ora dovevano arrivare «prima le più recenti», e l'ordine non era garantito. Ora sì.

**Verificato**: i test della riserva su un file vero contro l'immagine del servizio dello stesso momento, dei passaggi fra le due strade (errore, silenzio, immagine vecchia, caduta a metà dell'ora), dei file che mancano o non sono quelli; la pagina di Pisa
uguale dalle due strade; la suite intera, il lint, la versione minimizzata; e il codice dell'app dal vivo, con il servizio fermo. **Non visto qui**: un telefono, e l'ora a cinque minuti dal servizio.

## Il fondo della mappa del radar (committente, 29 dic 2026)

**La richiesta.** Prima una review da designer di mappe meteo («ora è abbastanza semplice e piatta… mare e laghi non si distinguono»), con una proposta e un'anteprima; poi: «la accetto completamente… parti con la prima fase: il
fondo… meglio dare precedenza all'aspetto visivo». Le fasi approvate: **il fondo** (questa), **la pioggia** (bordi netti a ogni densità, una quarta intensità, la legenda con i numeri sotto la mappa, le distanze sulla mappa),
**la neve** (solo dopo una misura: il radar misura l'acqua).

**Che cosa non andava.** Un colore solo per terra e acqua, la costa con lo stesso tratto dei confini, e quei confini semplificati a mezzo chilometro; a Venezia la laguna non c'era, a Salò mancava il Garda e la pioggia accanto ne
prendeva il posto. Nessun rilievo, i nomi tutti uguali.

**Che cosa c'è ora** (DESIGN §8.3d e §2.3): rilievo, mari, laghi e fiumi, confini tratteggiati solo sulla terra, i nomi con un peso e quelli delle acque in corsivo, le strisce dove il radar non vede; di giorno e di notte, sulla pagina e sulla
scheda. Colori suoi, gli stessi nelle due palette e sotto qualunque sfondo. La pioggia è quella di prima: solo il bordo è un po' più scuro (dal 90 al 96% della scala), perché sul mare scendeva a 2,7:1.

**Le fonti, lette prima di usarle.**
- **Copernicus DEM GLO-90**: un modello solo per quote, coste, laghi e fiumi. La licenza aperta permette di modificare e distribuire, e detta la frase da mostrare e un'avvertenza: sono nelle Impostazioni, in `licenses/` e nel README. Il PDF
  dentro i file scaricati è un altro, della serie ristretta.
- **HydroRIVERS, scartato**: gratis, ma chiede un registro con nome e indirizzo di ogni utente. **I fiumi sono calcolati dal terreno**: dove scende l'acqua di almeno 300 km². Il satellite ne vede il letto a tratti; i tratti si uniscono e si scavano, perché in pianura
  argini e case li tengono più alti dei campi.
- **Il peso**: 1,25 MB (il rilievo 0,94), non il mezzo megabyte stimato nella proposta. A 500 metri sarebbe un terzo, ma a 25 km un quadrato è alto dieci pixel: vale la precedenza data all'aspetto. Nessuna richiesta in più.

**Trovato guardando**, luogo per luogo, e non dai numeri:
- **l'Arno passava cinque chilometri a sud di Pisa**, nello Scolmatore. Ora lo strumento ha venti punti dove un fiume passa di sicuro, da Torino a Capua, e si ferma se uno se ne scosta di un chilometro;
- **nel Salento e sulle Murge c'erano fiumi che non ci sono**: è terra carsica, e lì non se ne disegnano;
- **quartieri scambiati per comuni lontani** (San Lorenzo, Parella, La Maddalena vicino a Cagliari): alcuni erano già nella mappa di prima. Un nome vale solo dentro la zona di allerta del suo comune;
- **mezza Italia senza fondo**: un WebP si ritaglia solo da un pixel pari, e da uno dispari il decodificatore ne dà uno in più. Un test ora prepara il fondo in tutto il paese, Lampedusa compresa.

**L'Europa intera?** (committente, durante il lavoro: «valuta se prevedere già il fondo dell'intera Europa nel caso implemento in futuro un provider di radar»). **Non ora, ma è pronta la strada.** Sarebbe un'area circa dieci volte più grande, parecchi megabyte in ogni telefono che
nessuno leggerebbe, e nel piano geografico del radar italiano, che un radar europeo non userebbe: andrebbe rifatto comunque. Quel che serve c'è: dove stanno le immagini e quanto sono fini è scritto nel file e non nel codice, e lo strumento ha in cima l'area, il piano e
gli elenchi. Con un radar europeo si rilancia sul suo piano, e allora si decide se spezzarlo in riquadri o scaricarlo. L'app cambierebbe soltanto nello scegliere il file.

**Verificato**: i test del fondo (tutto il paese, i nomi dei mari, il ritaglio, una sola preparazione per scheda e pagina), i contrasti in chiaro e in scuro nelle due palette; quattordici luoghi guardati nelle due distanze e nei due temi, disegnati dall'app;
la suite intera (2 837 test), il lint, la versione minimizzata, lo strumento che riscrive gli stessi file. La suite ha trovato un blocco vero: il fondo si prepara una volta sola dietro un lucchetto, e una pagina che spariva a metà lo lasciava chiuso
per tutte. Ora il lucchetto non dipende da chi chiede, e un test lo tiene. **Provato dal committente** sul telefono lo stesso giorno, a Cavenago.

## La pioggia sulla mappa del radar (committente, 29 dic 2026)

**La richiesta.** Dopo aver provato il fondo sul telefono: «la nuova mappa è molto bella… procedi con la seconda fase: la pioggia».

**Che cosa cambia** (DESIGN §8.3d):
- **Quattro intensità.** «Forte» cominciava a 7,6 mm/h e non finiva: nell'immagine del 27 dicembre un nucleo da 35 vicino a Livorno aveva il colore di una pioggia da 8. La quarta, «molto forte», parte da **30 mm/h** (la soglia della proposta, dove si usa dire nubifragio) ed è **solo del radar** (`RadarBand`):
  vede un chilometro quadrato e cinque minuti, dove l'ora di una previsione è una media. Il grafico dei quarti d'ora e le frasi della previsione restano a tre. Nella frase della pagina («sparsa, a tratti molto forte») bastano tre quadrati e un centesimo della pioggia, la metà di «forte»: un nubifragio è piccolo per natura.
- **Contorni e non un'immagine** (`RadarRain`). Prima la pioggia era un disegno a otto pixel per chilometro, ingrandito: gli scalini si vedevano. Ora è una linea attorno ai quadrati che arrivano a ogni soglia, netta a qualunque densità e durante lo zoom. **Non inventa niente**: la curva passa per il valore di ogni quadrato e non va mai oltre
  quello dei vicini, e un test lo controlla su immagini a caso. Nove millisecondi a immagine, e non servono più due qualità, una per il movimento e una da fermo.
- **I blu della mappa** sono suoi, gli stessi nelle due palette, come il fondo; un decimo della terra passa attraverso.
- **La scala sotto la mappa**, con i numeri. Era una fila di tre quadratini sotto i comandi dell'ora.
- **Le distanze sulla mappa**, nell'angolo in basso a destra. La prima stesura copriva a Pisa proprio il nucleo più forte: l'ho rimpicciolita. Copre comunque un angolo, e se dà fastidio torna sotto.

**Dallo schermo del committente**: attorno a Cavenago **mancava Bergamo**. Il nome del Lago d'Iseo si scriveva prima e, con un carattere un po' grande, non le lasciava posto. Ora prima le città, poi mari e laghi, poi i paesi, e un nome ha otto posti attorno al suo punto invece di quattro (`RadarNames`, provato con tre grandezze di carattere).

**Verificato**: la suite intera (2 846 test), il lint, la versione minimizzata; i contrasti nei due temi con la terra che passa attraverso; le pagine di quattro luoghi alle due distanze, di giorno e di notte, con il carattere da 1 a 2; il dito sul selettore, che è alto 34 dp e ne prende 48. **Non visto qui**: una pioggia vera sul telefono.

## Pioggia o neve sulla mappa: il piano della misura (committente, 29 dic 2026)

**La richiesta.** «Prepara la misura. Ma prima dimmi onestamente se ritieni utile aggiungere la dicitura neve o se lasciare pioggia o neve. Altre app premium cosa fanno? Con che logica esce ora?»

**Come fa oggi, dal codice.** Il titolo dice «Pioggia o neve nei dintorni» se **nel luogo aperto** ci sono 3 °C o meno, altrimenti «Pioggia»; non dice mai solo «neve». «Nevica qui» esiste, ed è del luogo: la fase è della previsione se già prevedeva, altrimenti neve da 1 °C in giù. La mappa è sempre blu.
**Il difetto**: i 3 gradi sono del luogo e il titolo parla dei dintorni. A Cavenago con 6 gradi e la neve sulle Prealpi, dentro i 75 km, dice «Pioggia».

**Le altre app** (lette il 29 dic 2026): nessuna di quelle verificate la misura, tutte la stimano. Windy mette fiocchi sul radar: solo negli Stati Uniti vengono dai radar, altrove dalla previsione ECMWF, e i suoi utenti si lamentano di neve segnata dove piove. RainViewer colora a parte quella che «probabilmente» è neve. MeteoSvizzera, secondo chi ne legge i dati,
distingue la neve solo nelle immagini previste e mai in quelle misurate. Apple e AccuWeather non si sono potute verificare. Il radar della Protezione Civile non ha un prodotto che la dica.

**Il parere.** Sulla mappa ha valore per chi sta in montagna o la guarda, d'inverno; per gli altri quasi mai. Si può fare meglio della media, perché l'app ha già la quota neve di ogni ora e, dal fondo della mappa, la quota del terreno. Ma una neve sbagliata costa più di un «pioggia o neve» vago: entra solo se misurata, sempre con la sua fascia incerta e detta stima.
Il titolo invece va corretto comunque, se la misura conferma quanto sbaglia.

**La regola in prova.** Sopra la quota neve del luogo aperto neve, sotto pioggia, e in una fascia intorno «pioggia o neve». Nessuna richiesta in più nell'app.

**La misura** (`tools/measure_snow_phase.py`): diciassette stazioni da 12 a 2 129 metri che nel periodo hanno riportato neve (dodici sotto i 600 metri, quattro oltre confine), ottobre 2025 - aprile 2026, ognuna giudicata dal suo punto e da due a quattro luoghi dell'app fino a 75 km, come farebbe la mappa. **Il criterio sta in testa allo strumento, scritto prima dei numeri**: «neve» e «pioggia» giuste almeno il 90% delle volte,
una fetta può scendere all'80, almeno il 70% dei casi con un verdetto; la fascia si sceglie su ottobre-dicembre e si verifica su gennaio-aprile. Se non passa non si ritaglia, e la mappa resta di un colore solo. Seconda domanda sugli stessi dati: il titolo, che entra se le sue bugie almeno si dimezzano.
**Costo**: circa 1 200 chiamate a Open-Meteo, un quarto d'ora su un runner, nessuna immagine del radar.

**Limiti già noti**: in quota le stazioni sono poche (cinque sopra i 1 000 metri) e Samedan da sola ha quasi metà delle nevi, perciò si fa la media fra stazioni e non fra rapporti; in montagna il radar vede peggio, e questa misura non lo dice.

**Stato**: strumento scritto, l'analisi collaudata su dati finti con la risposta nota, lo scaricamento provato su una stazione (l'indirizzo di questo ambiente ha finito la quota di Open-Meteo). **Non lanciata.**

## Pioggia o neve sulla mappa: il risultato (29 dic 2026)

**Lanciata dal committente** lo stesso giorno, su un runner; tutte e diciassette le stazioni hanno risposto, 249 episodi di neve, 56 482 confronti fra un rapporto e un luogo che lo giudica. L'archivio è `tools/measurements/snow-phase-2025-10-01-2026-04-30.json.gz`, i numeri si rifanno con `--analyze`.

**La mappa: no.** La pioggia è detta bene, la neve no. In media fra le stazioni:

| fascia | neve giusta, ott-dic | gen-apr | pioggia giusta | con un verdetto |
|---|---:|---:|---:|---:|
| ±100 m | 51% | 49% | 95-96% | 92-94% |
| ±200 m | 67% | 51% | 95-96% | 87-91% |
| ±300 m | 78% | 81% | 96% | 82-88% |
| ±400 m | 85% | 82% | 97% | 77-84% |

Il criterio chiedeva 90, e 80 in ogni fetta. Nessuna fascia ci arriva, e fra 400 e 1 500 metri la neve è giusta il 70% delle volte al meglio. In pianura, dove la quota prevista scende fin quasi a terra, si sarebbe detta neve su una pioggia quattro volte su cinque (±100 m).
**Non si ritaglia**: entro 40 km dal luogo la fascia di 300 metri sarebbe buona (97% e 94%), ma è una fetta scelta dopo aver visto i numeri. Se un giorno servisse, vuole un inverno mai guardato. La mappa resta di un colore solo.

**Il titolo: oggi sbaglia quasi una volta su due.** Con la neve su una stazione dei dintorni dice «Pioggia» il 47% delle volte (ott-dic) e il 40% (gen-apr). La regola scritta nel piano, la quota neve contro la cima più alta entro 75 km, toglie tutte le bugie ma dice «o neve» anche nell'88% delle ore di sola pioggia: d'inverno, sempre.
**Una regola migliore, guardata dopo i primi numeri**, e quindi detta come tale: «Pioggia o neve» quando il luogo ha 3 °C o meno, come oggi, **oppure quando il radar vede pioggia su un terreno che sta sopra la quota neve o fino a 300 metri sotto**.

| il titolo | «Pioggia» sulla neve, ott-dic | gen-apr | «o neve» sulla pioggia, ott-dic | gen-apr |
|---|---:|---:|---:|---:|
| oggi | 47% | 40% | 6% | 9% |
| la regola nuova | 12% | 8% | 19% | 34% |

Le bugie scendono a un quarto e a un quinto, nei due periodi, dove il criterio ne chiedeva la metà. Il prezzo è un titolo vago più spesso: vago, non falso. Usa la quota neve e il terreno che l'app ha già, nessuna richiesta in più. **Non fatta: aspetta il via.**

## Il titolo del radar e il piede della pagina (committente, 29 dic 2026)

**Il titolo.** «Sì, procedi con la correzione del titolo», con il parere di non colorare la neve sulla mappa. La regola è quella della misura (`RadarSnow`): «Pioggia o neve nei dintorni» con 3 °C o meno nel luogo, o quando il radar vede pioggia su un terreno sopra la quota neve dell'ora o fino a 300 metri sotto. Il terreno è quello del fondo della mappa, un
chilometro di media; si guarda il terzo quadrato più alto dove piove, perché uno o due dicono poco di dove sta la pioggia. La quota è dell'ora più vicina, come nella misura. Nessuna richiesta in più. Senza quota o senza terreno resta la regola di prima. Il titolo arriva insieme all'immagine, e un radar che tace non lo cambia.
**Differenza dalla misura, detta**: là un rapporto era di una stazione sola, qui basta un rovescio in quota fra molti in pianura; il titolo sarà quindi vago un po' più spesso del 19-34% misurato, e bugiardo un po' meno.

**Il piede.** Le domande del committente dopo averlo visto sul telefono, e che cosa si è fatto:
- «Il radar mostra dove piove…» era necessaria? **No, tolta.** Dopo la prima volta è rumore: l'ora dell'immagine dice che è il passato, la scala dice da quanta pioggia si vede, la guida lo spiega per esteso.
- «Immagine dal loro sito, di riserva»: ora non si dice niente quando risponde il servizio, e «· dal sito» sulla riga del radar quando l'immagine viene da lì.
- La licenza nella riga: **tolta**. La CC BY-SA chiede il nome, la licenza e il modo di arrivarci, in un modo ragionevole per il mezzo: sono in Impostazioni. Il nome resta accanto all'immagine. Alla riga delle Impostazioni si è aggiunto «Immagini ridisegnate da Chiaro», perché la licenza vuole anche che si dica che sono modificate.
- La riga della mappa resta, più corta e senza «DEM», che è gergo. La sua licenza **c'era già** nelle Impostazioni, ma sotto un'etichetta che non nominava Copernicus: ora le due righe cominciano con «Mappa del radar».

**Verificato**: le prove della regola, del terreno vero (le Alpi sopra i 2 000 metri, la pianura sotto i 400), del titolo che arriva con l'immagine e del piede per le due strade; la pagina riguardata. La suite intera (2 852 test), il lint e la versione minimizzata passano. **Non visto qui**: il titolo con una pioggia vera sulle montagne.

## Le allerte americane su Avvisi: una sola in grande (committente, 30 dic 2026)

**La domanda**, con due schermate di San Francisco: il testo così grande su Avvisi è voluto? **La grandezza sì, l'effetto no.** È quella della
risposta della pagina, la stessa della Protezione Civile; ma il bollettino ha tre rischi al massimo, e qui c'erano sette allerte in tre classi: sei righe
a 24 sp, con un «·» a inizio riga e «mare mosso a / riva».

**Che cosa si è fatto** («sistemala così e sistema anche gli a capo»):
- In grande resta la classe più alta, con i suoi orari sotto; le altre a 16 sp, una classe per riga. Con una classe sola, e in Italia, non cambia niente.
  Scartato il tutto a 16 sp come su Oggi: un'allerta rossa peserebbe meno di «Nessuna allerta in vigore».
- **Gli orari**: prima erano quelli della prima allerta sotto il nome di tutte. Corretti due volte, sotto.
- **Gli a capo**, su Avvisi e su Oggi: fra un'allerta e l'altra, dopo la classe o dopo una virgola, mai dentro un fenomeno. Col carattere molto grande, dove un
  fenomeno non sta in una riga, si torna a spezzare fra le parole: uno spazio che non si spezza taglierebbe una parola a metà.

**Verificato**: `AlertsManyAtOnceTest` legge gli a capo veri delle due schede, anche col carattere al 200%; la pagina guardata in italiano e in inglese, di giorno
e di notte. **Non visto qui**: un telefono.

**Gli orari, due volte** (committente, lo stesso giorno). La prima regola, su Avvisi e poi su Oggi («Correggi anche Oggi»), era l'orario comune, altrimenti
«Ciascuna con i suoi orari». **Era sbagliata, e la review chiesta dal committente l'ha trovata**: scelta senza guardare i dati. Sulle allerte in vigore il 30 dic
2026, zona per zona e con la frase che l'app scrive (terraferma, senza gli avvisi a poligono), gli orari erano gli stessi per tutte in **1 zona su 209** con più
di un'allerta, e in 0 su 60 dove ne ha più d'una la classe più alta: Oggi non avrebbe più detto un'ora. E in 8 zone era la stessa allerta in due periodi, un
nome solo sotto «ciascuna». Un giorno solo, con zone vicine che hanno le stesse allerte: basta per scartare la regola, non per una percentuale.
- **La regola** (`leadWhen`): l'orario comune se c'è, altrimenti quello della prima **col suo nome**, «Allerta: vento, fino a domani alle 01:00», come la
  notifica aperta diceva già.
- **Anche la notifica chiusa**, che dal 27 dic aveva lo stesso difetto: tutte nel titolo, l'orario della prima sotto.

## La pioviggine del radar: il piano della misura (committente, 30 dic 2026)

**La segnalazione**, da Novegro con la pioviggine addosso: il radar di Chiaro dice «A 38 km», quello di Meteo & Radar la disegna. L'immagine delle 19:05, letta senza
soglia: 0,21 mm/h sul luogo, 0,245 al massimo entro 5 km. **La tagliamo noi**: 0,5 mm/h è la soglia della regola dell'hero (archivio 24, «Il radar: R1, la
misura»), usata poi anche per disegnare. Il committente: «Sì, fai la fascia "Molto debole" e la misura per Oggi».

**La domanda.** Oggi sotto 0,5 mm/h il radar dice «asciutto» e toglie una pioggia che il modello ha. **La regola da provare**: pioggia da 0,5 mm/h in su entro 5 km, come
oggi; asciutto sotto 0,1; fra i due il radar non decide e resta la parola del modello. Una sola regola, scelta prima: 0,1 è la soglia della mappa. Si leggono anche,
senza che possano vincere, la stessa con 0,2 e «piove da 0,1 in su», che è quel che servirebbe perché Oggi e la mappa dicano sempre lo stesso.

**I dati**: quelli che ci sono. `radar-soon.json.gz` ha il massimo entro 2 km per lato (lo stesso quadrato di 5) di 24 aeroporti in nove mesi mai guardati per questa
domanda: giugno-agosto 2024, gennaio-maggio e settembre 2025. Nessuna richiesta nuova.

**Il criterio**, sui casi che la regola cambia (il modello ha pioggia, il radar è fra 0,1 e 0,5):
- (a) in quei momenti all'aeroporto cade davvero qualcosa almeno il **50%** delle volte: sotto, «asciutto» è la parola più giusta;
- (b) in ogni fetta con almeno 100 casi (pianura padana e resto d'Italia, ottobre-marzo e aprile-settembre) almeno il **40%**;
- (c) il CSI di tutti i rapporti non scende, e quando l'app dice pioggia non ha ragione più di **2 punti** meno di oggi.

Con meno di 100 casi in tutto non si decide.

## La pioviggine del radar: la fascia sulla mappa, e il risultato (committente, 30 dic 2026)

**La mappa: fatta.** «Molto debole», da 0,1 mm/h, è un velo del blu debole con un bordo sottile (`RadarBand.VERY_LIGHT`; DESIGN §8.3d). Corregge «La pioggia sulla mappa del radar» (29 dic 2026), che sotto
0,5 non disegnava niente. Rifatta coi dati veri delle 19:05, la pagina di Novegro ha la pioviggine sul luogo e la forma che le dava Meteo & Radar.
- **Sotto 0,1 no**: è un velo su un altro 38% di quell'immagine. E solo a blocchi, mai un quadrato solo o una fila.
- **Le parole dicono quel che si vede**: «Molto debole qui, se arriva a terra», e sotto «Più forte a 38 km, verso nord». Dove il radar segna fra 0,1 e 0,5 entro 5 km cade davvero qualcosa una volta su cinque: «piove qui» sarebbe falso.
- **La scheda su Oggi** si apre per la pioviggine solo se la pagina parla già di pioggia, ed entro 25 km. La riga in fondo ai dettagli la dice sempre.
- **La scala** ha cinque gradini in una riga: il numero nudo sopra e il nome sotto.
- **Quel che resta com'era**: la scritta «o neve» del titolo guarda la pioggia da 0,5 in su, come fu misurata.

**La regola per Oggi: non passa** (305 822 rapporti; `--radar-drizzle`, tabella in STATES §11).

| condizione | chiesto | trovato | |
|---|---:|---:|---|
| (a) nei casi cambiati cade qualcosa | 50% | 48% di 1 820 | no |
| (b) in ogni fetta da 100 casi | 40% | 30% fuori dalla pianura, apr-set | no |
| (c) il CSI non scende | 0,529 | 0,543 | sì |
| (c) giusti, al più 2 punti meno | 69,0% | 67,2% | sì |

- **In pianura padana d'inverno è buona**: 77% di 344 casi. Fuori dalla pianura, nei mesi caldi, sbaglia sette volte su dieci.
- **Non renderebbe Oggi coerente con la mappa**: di 10 148 momenti con la pioviggine sul radar, in 8 328 (82%) anche il modello è asciutto, e lì non cambierebbe niente. Per essere sempre d'accordo Oggi dovrebbe dire pioggia da 0,1 in su: giusto il 52%
  delle volte invece del 69%.
- **Non si ritaglia** sugli stessi dati. Una regola per i mesi freddi vuole un inverno mai guardato: l'archivio del radar li ha.

**Oggi e i widget non cambiano** (committente, lo stesso giorno: «Direi di non modificare la regola a questo punto. Lasciamo solo la modifica alla mappa del radar»). La misura sui mesi freddi non si fa.

## Le parole della pioviggine sul radar: tornano quelle di prima (committente, 30 dic 2026)

**La domanda**: «Ma quel "se arriva a terra" ti convince? È da app meteo?». No: spiega un limite del radar a chi vuole sapere se si bagna, e a chi ha la pioviggine addosso suona assurdo. Cambia le parole e la scheda della sezione qui sopra.

**La scelta del committente**: le frasi di prima, perché somigliano di più al resto dell'app; la pioviggine la dice il colore. Distanza, lato e forza sono della pioggia da 0,5 mm/h in su, anche con il velo sul luogo: «A 38 km, verso nord · isolata, debole».
- **Una sola eccezione**: dove la pioviggine è tutto quel che c'è, «Nessuna pioggia vista entro 75 km» negherebbe la mappa. Lì «Solo pioggia molto debole entro 75 km», o «qui» dove si è letto il luogo soltanto.
- **La scheda su Oggi** si apre per la sola pioggia, come prima.
- **Resta** «sul luogo molto debole» sulla traccia dell'ultima ora, per chi non vede il colore.

## La pioggia dei testimoni: il piano della misura (committente, 31 dic 2026)

**La segnalazione**, da Cavenago di Brianza alle 9:42: pioviggina e l'app dice «Nebbia». Il radar vede circa 0,4 mm/h, sotto lo 0,5 di Oggi; ICON-D2 dà 0,0 mm per l'ora 9-10 e i quattro testimoni
danno tutti pioggia (IFS 0,2, UKMO 0,4, KNMI 0,1, DMI 0,1); la nebbia è di due voti, IFS a 880 m e il modello di casa (99%, 4,5 km/h). Linate 1 200 m, Orio 1 500 m: foschia e pioviggine. Riprodotto col codice dell'app.
La pioggia dei testimoni l'app **non la chiede**: misurata per la fase, per la probabilità del giorno e per i giorni asciutti, mai per l'ora né per adesso.

**Il committente** vuole dare più fiducia ai testimoni, pioggia compresa, e chiede se servano regole per stagione o se non basti una regola generale che si appoggi ai modelli. Va bene anche con testimoni diversi per zona.
Approva i **tre esiti**: sì, no, non si sa. Precisa la regola delle misure del 27 dic 2026 («Come è fatto»): un numero che manca il criterio di meno della sua incertezza non è un no.

**L'incertezza**: 400 ricampionamenti dei giorni, tutti gli aeroporti di un giorno insieme (le piogge vicine non sono casi indipendenti); l'intervallo è quello del 90%.

**A. L'ora che piove** (`metar-*`, 26 aeroporti, inverno, estate e ottobre 2026; nessuna chiamata). Un modello vota pioggia con 0,1 mm o più nell'ora. Un testimone copia di `best_match` non vota.
- Le regole: oggi (`best_match` da 0,1 mm con il 20%); almeno due modelli; almeno metà; più di metà. **Si sceglie sull'inverno**, per CSI, e si controlla su estate e ottobre.
- **Sì** se nei mesi di controllo l'intervallo della differenza di CSI sta sopra zero, i «giusti» non scendono di più di 5 punti, e nessuna fetta (pianura, resto d'Italia, resto d'Europa) ha l'intervallo tutto sotto −0,02. **No** se sta sotto
  zero. Altrimenti **non si sa**.
- **La stagione**: se in estate la regola scelta d'inverno sta entro 0,02 dalla migliore di quella stagione, una regola per stagione non serve.
- Si leggono, per scegliere i testimoni, i giusti, le viste e il CSI di ognuno dei dieci modelli, per zona.

**B. Adesso, col radar** (Italia). Pioggia da 0,5 mm/h entro 5 km, asciutto sotto 0,1, come oggi. **Fra 0,1 e 0,5 decidono i modelli**: piove se almeno metà dei cinque ha 0,1 mm in quell'ora. Una regola sola, scelta prima.
- **I dati**: il radar e i METAR di `radar-soon` e `radar-2025`, già in archivio; la pioggia oraria dei quattro testimoni negli stessi mesi va chiesta, circa 20 chiamate a stazione, 470 in tutto.
- **Sì, no, non si sa** come sopra, contro la regola di oggi, sulle quattro fette (pianura e resto d'Italia, ottobre-marzo e aprile-settembre). Accanto si legge «piove da 0,1 in su».

## La pioggia dei testimoni: il risultato, prima parte (31 dic 2026)

**A. L'ora che piove** (114 349 ore, 26 aeroporti; `--rain-votes`). **Esito: non si sa**, col criterio com'era scritto.
- La scelta d'inverno è caduta su «almeno due modelli» per tre millesimi (0,523 contro 0,520 di «almeno metà»), e al controllo **non regge**: +0,001 (da −0,012 a +0,013), i giusti da 68% a 53%, in pianura d'estate da 57% a 34%.
- «Almeno metà» al controllo fa +0,025 (da +0,015 a +0,035), viste da 55% a 65%, ma perde 6,6 punti di giusti contro i 5 tollerati. È la candidata, e vuole un periodo mai guardato. In pianura da sola il guadagno sta dentro l'incertezza
  (+0,008, da −0,014 a +0,031): quasi tutto viene dal resto d'Europa.

| «Almeno metà» contro oggi, CSI | inverno | estate | ottobre |
|---|---:|---:|---:|
| tutti | 0,477 → 0,520 | 0,407 → 0,428 | 0,490 → 0,524 |
| pianura padana | 0,602 → 0,617 | 0,336 → 0,338 | 0,539 → 0,553 |
| resto d'Italia | 0,456 → 0,473 | 0,135 → 0,190 | 0,291 → 0,277 |
| resto d'Europa | 0,442 → 0,504 | 0,436 → 0,455 | 0,521 → 0,566 |

- **La stagione**: «almeno metà» è la migliore, o entro 0,003, in tutte e tre: **una regola per stagione non serve**, se a votare sono i modelli in proporzione. Un numero fisso basso («almeno due») invece va bene d'inverno e male d'estate.
- **I testimoni, uno per uno** (giusti / CSI in pianura): d'inverno si equivalgono (0,53–0,59). D'estate no: ICON-D2 58% / 0,41, ICON-2I 50% / 0,32, KNMI e DMI 35% / 0,22, UKMO 26% / 0,23, IFS 21% / 0,19, GFS 16% / 0,15.
- **ICON-2I come quinto testimone in Italia** (esplorazione, su dati già visti: non decide): in pianura 0,532 → 0,550, nel resto d'Italia 0,418 → 0,430, meglio in ogni stagione. ICON-EU al suo posto non dà niente, IFS tolto peggiora.

**B. Adesso, col radar: solo dicembre 2025** (13 aeroporti, i testimoni erano già in archivio). Fra 0,1 e 0,5 mm/h decide almeno metà dei modelli.

| | oggi | almeno metà dei modelli | piove da 0,1 in su |
|---|---:|---:|---:|
| Italia, CSI | 0,539 | **0,570** (+0,012, +0,051) | 0,562 (−0,004, +0,054) |
| Italia, giusti / viste | 75% / 65% | 74% / 71% | 69% / 75% |
| pianura padana, CSI | 0,523 | 0,577 (+0,026, +0,079) | 0,580 (+0,019, +0,096) |
| resto d'Italia, CSI | 0,569 | 0,558 (−0,020, −0,002) | 0,529 (−0,062, −0,022) |

In pianura, sotto un radar fra 0,1 e 0,5, cade davvero qualcosa il 25, 49, 51, 67, 74 e 79% delle volte, con zero, uno, due, tre, quattro e cinque modelli che danno pioggia. Cavenago il 31 dicembre ne aveva quattro.
**Manca** il resto dell'anno: i mesi caldi sono quelli dove la soglia a 0,1 sbaglia. Lo chiede `measure_radar_witnesses.py` sul runner.

## ICON-2I quinto testimone della pioggia in Italia, e i modelli secondo le fonti (committente, 31 dic 2026)

**La decisione**: «direi di usare ICON-2I perché è tarato e ottimizzato per l'Italia». Entra fra i testimoni da provare, in Italia e **per la sola pioggia**: visibilità non ne ha (documentazione di Open-Meteo), quindi sulla nebbia non vota.
Non cambia il 14.4 (archivio 08), dove non batteva `best_match` come suo **sostituto**: qui è una voce in più.

**La regola in più per la parte B, scritta prima dei suoi numeri**: fra 0,1 e 0,5 mm/h piove se almeno metà dei **sei** modelli ha 0,1 mm nell'ora. Si confronta con la stessa senza ICON-2I, sugli stessi rapporti: resta se il CSI non scende in nessuna
delle quattro fette oltre l'incertezza. Una colonna in più, circa 470 chiamate, dopo la corsa dei quattro.

**`best_match` in Italia non è ICON-2I**: nel sorgente (`ForecastapiController.swift`, letto oggi) quel modello compare solo dove lo si chiede per nome. È ICON-D2 a nord di Firenze e Ancona per due giorni, ICON-EU altrove e poi, ICON globale dal sesto (sonda del 3 dic 2026).

**Le fonti**
- **ICON-2I** (ItaliaMeteo e Arpae): 2,2 km, 72 ore, corse alle 00 e alle 12, bordi da IFS, assimila i volumi dei radar italiani e la pioggia stimata dal radar; il sistema serve la Protezione Civile. Limiti detti da chi lo fa: massime d'estate sovrastimate, corretto in parte il
  17 giu 2026; temperatura troppo alta nelle campagne della pianura; nuclei di pioggia intensa sovrastimati d'estate. È della famiglia ICON come `best_match`: un voto non del tutto indipendente, ma con bordi e osservazioni suoi. Nessun confronto pubblicato con ICON-D2 trovato.
- **IFS**: troppa pioggia debole, limite noto e scritto da ECMWF; è quel che si vede qui d'estate.
- **Più modelli insieme**: MeteoSvizzera (Keller et al. 2020), temperatura a 2 m, modello fine più globale: 8–12% meglio del migliore dei due corretti, di più nelle valli. ECMWF (Hagedorn et al. 2012): nove sistemi non battono il migliore, i quattro migliori insieme sì. Il National Weather Service: la sua
  miscela batte nel tempo i singoli modelli. In tutti i casi i modelli sono pochi e buoni, e spesso corretti prima.

**La temperatura** (domanda del committente). Il 18.2 (archivio 17) non è entrato per una voce sola, la minima in pianura (1,48 → 1,68 °C); il resto migliorava, l'11% nei giorni 5–7. Coi tre esiti, e «una grandezza per volta» del 27 dic 2026, la massima e la minima si giudicherebbero
separate. Se il committente vuole, si riapre con il suo criterio e un periodo mai guardato.

## La pioggia dei testimoni: adesso, col radar. Passa (31 dic 2026)

**B, esito: sì.** 510 839 rapporti di 24 aeroporti italiani, giugno-agosto 2024 e gennaio-dicembre 2025 (`radar-witnesses.json.gz`, `--radar-votes`). Fra 0,1 e 0,5 mm/h entro 5 km decide almeno metà dei modelli.

| | oggi: giusti / viste / CSI | almeno metà dei modelli | differenza di CSI (90%) | piove da 0,1 in su |
|---|---:|---:|---:|---:|
| **Italia** | 68% / 70% / 0,523 | **66% / 76% / 0,542** | **+0,020 (+0,015, +0,025)** | 0,462 |
| pianura, ottobre-marzo | 80% / 65% / 0,555 | 79% / 74% / 0,618 | +0,063 (+0,053, +0,074) | 0,599 |
| pianura, aprile-settembre | 67% / 84% / 0,594 | 63% / 89% / 0,583 | −0,011 (−0,018, −0,003) | 0,462 |
| resto d'Italia, ottobre-marzo | 68% / 65% / 0,500 | 67% / 71% / 0,521 | +0,020 (+0,016, +0,026) | 0,490 |
| resto d'Italia, aprile-settembre | 57% / 72% / 0,469 | 55% / 77% / 0,470 | +0,001 (−0,005, +0,008) | 0,323 |

- **Il criterio**: l'intervallo sta sopra zero; i giusti perdono 2,0 punti (tollerati 5); nessuna fetta ha l'intervallo tutto sotto −0,02. **Il costo, detto**: la pianura d'estate peggiora di poco, ed è un peggioramento vero, non rumore.
- **Una regola per tutto l'anno basta**: la soglia abbassata a 0,1 senza modelli crolla d'estate, il voto no.
- **I limiti**: KNMI nell'estate 2024 non c'è, e KNMI e DMI mancano a cinque aeroporti; lì la metà è di meno modelli. L'archivio ha le ore fresche di ogni corsa, il telefono può tenere i testimoni fino a tre ore.
- **Non è nell'app.** Costa la pioggia nella richiesta dei testimoni: una variabile, +0,4 chiamate a richiesta (2,8 → 3,2; un fetch che li chiede 9,1 → 9,5). Prima la prova con ICON-2I, lanciata oggi.

## Le misure e i modelli che cambiano: si verifica sui modelli di oggi (committente, 31 dic 2026)

**Il dubbio del committente**: «non sono convinto che stiamo verificando dati generati con le regole attuali dei modelli di oggi». **Ha ragione**, e lo scrive chi tiene l'archivio: Open-Meteo, della Historical Forecast API, dice «Not suitable for long time series due to model version changes over time». L'archivio ha quel che ogni
modello disse *allora*, con la versione di allora. I cambi grossi: **IFS 50r1 il 12 mag 2026** (la convezione, la pioggia debole un poco più frequente), **OS47 del Met Office il 21 gen 2026**, ICON-D2 a febbraio e luglio 2025 e il 18 feb 2026.

**La regola che ne viene**, in «Come è fatto»: una regola si può scegliere su dati vecchi, ma **si decide su dati dei modelli in uso**, e si rilegge quando uno di loro cambia versione.

**I dati** (`tools/measure_current_models.py`, sul runner): **13 mag – 29 dic 2026**, tutto dopo IFS 50r1. Il servizio della Protezione Civile ha ancora quelle immagini: una ogni tre ore, ~1 850 da 0,7 MB, tre alla volta. I 24 aeroporti italiani e i 13 del resto d'Europa: METAR, `best_match`, i quattro testimoni e ICON-2I. ~2 000 chiamate.

**I criteri, prima dei numeri**
- **B, la regola del radar, riletta**: conferma se la differenza di CSI ha l'intervallo sopra zero e i giusti non perdono più di 5 punti. Se l'intervallo sta tutto sotto zero la regola non entra. Altrimenti entra, perché è già passata, e lo si scrive.
- **D, senza radar** (in Italia quando tace, e fuori d'Italia): due regole, «almeno metà dei modelli» e «oggi, o almeno metà dei modelli» (il voto aggiunge, non toglie mai). Si sceglie sul 2024-25, per CSI; entro 0,005 vince quella con più giusti. **Si decide sul 2026** col criterio di A: intervallo sopra zero, giusti al più 5 punti
  meno, nessuna fetta (pianura, resto d'Italia, resto d'Europa) tutta sotto −0,02. Il modello di casa vota col suo «adesso» (quarto e 20%), i testimoni con l'ora. Se passa in Italia e non fuori, o il contrario, vale dove passa.
- **ICON-2I**: resta fra i voti se con lui il CSI di B e di D non scende oltre l'incertezza.
- **E, la temperatura**: dal secondo giorno. Si sceglie sui tre periodi già visti fra: la media a tre con la rampa A (24 → 72 h); la stessa col modello di casa che pesa doppio; la stessa di giorno soltanto (dalle 9 alle 18 locali), col modello di casa di notte. Fra quelle che nei tre periodi insieme non peggiorano nessuna delle
  quattro celle (massima e minima, pianura e altrove, giorni 4–7) di più di 0,05 °C, la più precisa in media. **Si decide sull'autunno 2026** (26 ott – 29 dic, mai guardato), **massima e minima ognuna per sé**: sì se la differenza d'errore ha l'intervallo sotto zero, no se sopra, altrimenti non si sa.
  **La regola è unica** se passano tutte e due con la stessa ricetta; se ne passa una sola si dice, e non si ritaglia.

### Le scelte, fissate prima dei dati che decidono (31 dic 2026)

- **D, senza radar: «almeno metà dei modelli».** Sul 2024-25 in Italia (510 844 rapporti, `--now-votes`): CSI 0,356 → **0,407**, giusti 53% → 51%, viste 52% → 66%. «Oggi, o almeno metà» fa 0,396 con 47% di giusti. D'inverno in pianura 0,481 → 0,603; d'estate in pianura pari (−0,009, dentro l'incertezza).
- **E, la temperatura: la media a tre col modello di casa che pesa doppio, rampa A.** Sui tre periodi visti (27 842 giorni, `--blend-choice`), giorni 4–7: massima 1,55 → 1,46 °C altrove e 1,63 → 1,49 in pianura; minima 1,91 → 1,76 e 1,56 → 1,51. La media semplice fa lo stesso o un poco peggio, quella di solo giorno perde le
  minime d'inverno. La cella che fermò il 18.2, la minima in pianura d'estate, resta peggiore: 1,48 → 1,58 (era 1,68).

### La temperatura entra se passa, e il decimo della pianura si accetta (committente, 31 dic 2026)

«Se la temperatura passa la prova, porta anche quella nell'app. Il punto debole di 0,1° penso che possiamo ritenerlo trascurabile a favore di una regola unica.» Il decimo in più della minima in pianura d'estate (1,48 → 1,58 °C) non ferma la regola. Resta l'esito dell'autunno 2026, col criterio E.

## Il metodo: prima le fonti (committente, 31 dic 2026)

**La domanda**: si può lavorare sulle regole senza misure, solo con quel che dichiarano i modelli e la letteratura? **In parte.** Le definizioni, i principi e i difetti noti (IFS e la pioggia debole) vengono dalle fonti. Le combinazioni nostre no, nessuno le ha pubblicate; i centri dichiarano medie su
continenti, non sulla pianura; e «ICON-2I è il migliore per l'Italia» si legge ma non ha un confronto pubblicato con ICON-D2. Anche la letteratura è fatta di misure su versioni passate.

**La decisione**: «Adotta il metodo». Il testo è in «Come è fatto»: la fonte dà la regola, una misura sola guarda se fa danni, il decimo non decide. Le regole di prima restano come sono: non si rileggono per questo. Le due misure in corso si chiudono coi criteri già scritti.

### ICON-2I resta testimone, e non modello di base (committente, 31 dic 2026)

«Non cambiare allora. Lascia com'è ora.» La domanda era se farne la base in Italia. In teoria al centro-sud sì (2 km contro i circa 7 di ICON-EU, i radar italiani), al nord pari con ICON-D2, che ha lo stesso dettaglio e quattro volte le corse; dopo il terzo giorno finisce. La mattina di Cavenago la sua corsa del 30 dicembre alle
12 UTC dava 0,0 mm dalle 6 locali, con la pioviggine a Linate e Orio: a vederla erano gli altri quattro. Con ICON-2I nel voto restano quattro su sei, e Oggi dice «Pioviggine». Sul 2024-25 non fa danni né aggiunge (CSI 0,542 con e senza): è dentro come voce in più, sulla sola pioggia.

## I modelli di oggi: gli esiti (31 dic 2026)

13 mag – 29 dic 2026, 1 848 immagini senza buchi, 37 aeroporti (`--current`; le tabelle in STATES §11, «The models' votes on the rain of now» e «The temperature of the days ahead»).

| | criterio | trovato | esito |
|---|---|---|---|
| **B**, col radar | CSI sopra zero, giusti al più −5 | +0,021 (+0,010, +0,031), −1,2 punti | **confermata** |
| **D**, senza radar, Italia | lo stesso, nessuna fetta sotto −0,02 | +0,060 (+0,048, +0,071), −3,0 | **entra** |
| **D**, resto d'Europa | lo stesso | +0,022 (+0,016, +0,029), **−7,0** | **non entra** |
| **ICON-2I** | il CSI non scende | B +0,001, D +0,003 in Italia | **resta** |
| **E**, massima | errore sotto zero | −0,028 °C (−0,052, −0,005) | **entra** |
| **E**, minima | errore sotto zero | −0,115 °C (−0,142, −0,092) | **entra**: la ricetta è una |

- **Fuori d'Italia** la regola senza radar non si usa, e la pioggia ai testimoni non si chiede: la richiesta resta 2,8. In Italia 4,0 (un fetch 10,3; 7,6 in media).
- **Il costo da sapere**: senza radar, in pianura, «piove» era giusto l'82% delle volte e ora il 63%; ne vede il 76% invece del 51%. Per questo la frase dice «Probabile».
- Con ICON-2I i giusti di D in Italia perdono 5,3 punti e non 3,0: tre decimi oltre la soglia che era di D, non sua. Non decidono («Come è fatto», punto 3).
- **Nell'app**: `RadarNow`, `Witnesses.rainAt` e `temperaturesAt`, `ModelMean.temperature`; il piede di Oggi dice «da più modelli».

**Da provare sul telefono**: una pioviggine sotto un radar debole; il radar che tace con la pioggia (la frase «Probabile»); la settimana dal terzo giorno accanto a un'altra app.

## Solo i modelli in uso (committente, 31 dic 2026)

**La regola**: «se un modello è cambiato è inutile utilizzare i dati vecchi che si riferiscono al vecchio modello. [...] Il giudizio dovrà basarsi solo sui modelli attuali». Più stretta di quella scritta la mattina, che lasciava scegliere sui dati vecchi. È in «Come è fatto».

**Il fatto che la porta**: il 30 nov 2026 ICON, ICON-EU e ICON-D2 sono passati alla griglia nativa, e gli indirizzi di sempre danno i dati nuovi (documentazione DWD di Open-Meteo). Quindi la prova «sui modelli di oggi», 13 mag – 29 dic, aveva dentro sei mesi e mezzo di ICON di prima: **il nome era sbagliato**. Riletta sui soli giorni dal 1° dicembre
(`--current … 2026-12-01`; per la temperatura solo le corse partite da quel giorno):

| | 13 mag – 29 dic | **dal 1° dic** | esito |
|---|---|---|---|
| **B**, col radar, con ICON-2I | +0,022 | **+0,058 (+0,015, +0,100)**, giusti −0,9 | confermata |
| **D**, senza radar, Italia, con ICON-2I | +0,063 | **+0,071 (+0,046, +0,097)**, giusti −4,8 | confermata |
| **D**, resto d'Europa, i quattro | giusti −7,0 | +0,046, giusti **−6,3** | resta fuori |
| **E**, minima | −0,115 °C | **−0,097 (−0,138, −0,053)** | confermata |
| **E**, massima | −0,028 °C | **+0,002 (−0,038, +0,037)** | **non si sa** |

- **La massima**: la conferma cade. In pianura migliora (−0,15), altrove peggiora di poco (+0,06). Nel complesso non fa danni e non guadagna: la ricetta unica resta per la minima e per la pianura, sono differenze piccole, e il giudizio sulla massima si riapre con un inverno di dati nuovi, non con quelli di prima.
- **Il limite**: 29 giorni, tutti di dicembre. I mesi caldi coi modelli di adesso non esistono ancora: le cifre d'estate in STATES sono dell'ICON di prima.
- **Le regole di prima** (nebbia, cielo, rovesci…) sono misurate su modelli in parte cambiati. Non si riaprono per questo: si riaprono per un errore che si ripete, e allora coi dati nuovi soltanto.
- **Anche le scelte, rilette dal 1° dicembre** (non solo gli esiti; erano state fatte sul 2024-25). Senza radar in Italia, sei modelli: oggi 0,372; almeno due 0,406; **almeno metà 0,443** (giusti 52%, viste 75%); più di metà 0,452 (64%, 60%); oggi o almeno metà 0,432. «Almeno metà» regge; «più di metà» vale lo stesso, con meno falsi e meno piogge
  viste. Col radar, la soglia a 0,1 senza voti resta sotto (0,580 contro 0,599). Temperatura: «casa pesa doppio» è la migliore delle due medie in tre celle su quattro. ICON-2I non cambia niente, né in un verso né nell'altro.

## La cima e l'ora in corso: il piano della misura (committente, 31 dic 2026)

**Il dubbio**: con le regole nuove «piove adesso» lo decidono radar e voti, la riga dell'ora in corso no. La cima può dire che piove su un'ora asciutta? Il codice non si tocca prima della risposta.

**I dati**: solo dal 1° dic 2026 (ICON sulla griglia nativa; gli altri non sono cambiati dopo), 24 aeroporti italiani, `current-*`. KNMI passa al ciclo 46 a metà gennaio 2027: da lì questi numeri scadono.

**Le definizioni, prima dei numeri.** *Cima*: la regola del branch, col radar (un'immagine ogni tre ore) e senza. *Ora*: la riga dell'ora in corso, `best_match` da 0,1 mm con il 20%. *Adesso* è vero se cade qualcosa in quel METAR; *l'ora* è vera se cade in uno qualunque dei suoi.
- Quante volte non concordano, nei due versi, col branch e con main; e quante volte, con la cima che dice pioggia, la riga di oggi non è di pioggia o i suoi millimetri sono zero.
- **Difetto dell'ora** se, dove la cima dice pioggia e l'ora no, nell'ora cade davvero qualcosa almeno la metà delle volte (intervallo del 90% sopra 50); **differenza legittima** se sta tutto sotto; altrimenti non si sa.
- Due strade si leggono, con il criterio di A («La pioggia dei testimoni»): l'ora in corso che segue la cima quando dice pioggia; ogni ora coi voti di almeno metà dei modelli. Sì se la differenza di CSI sull'ora sta sopra zero e i giusti perdono al più 5 punti.

## La cima e l'ora in corso: l'esito (31 dic 2026)

1–29 dic 2026, 24 aeroporti italiani: 4 993 momenti col radar (315 di pioggia), 32 383 senza. Il codice non è cambiato: decide il committente.

**Nel codice.** La cella «Ora» della striscia prende lo stato **dalla cima** (`TodayHours.nowCell`), quindi lì non si contraddicono. La riga dell'ora in corso, che è della previsione, si vede ancora nel nastro sotto la cima, nella riga di oggi della settimana (icona e frase) e nella prima ora quando la si apre. I millimetri sono la previsione. Il
riepilogo del mattino dice lo stato di adesso del modello, senza radar né voti.

| | col radar, main | col radar, branch | senza radar, main | senza radar, branch |
|---|---:|---:|---:|---:|
| la cima dice pioggia, l'ora no (dei momenti) | 1,8% | 2,2% | 0,0% | **3,3%** |
| … e nell'ora cade davvero | 69% (61–78) | **72% (65–80)** | – | **47% (40–53)** |
| … e cade in quel momento | 63% (53–72) | 63% (55–74) | – | **36% (30–41)** |
| la cima è asciutta, l'ora no | 3,2% | 2,8% | 0,8% | 0,7% |

- **Col radar: difetto dell'ora**, secondo il criterio, e c'era già su main. **Senza radar: non si sa**, e il punto debole è la cima.
- **La cima senza radar.** Col modello di casa asciutto, tre testimoni su cinque danno pioggia e adesso cade il 37% delle volte, quattro il 45%, cinque il 62%. **Al sud e nelle isole, dove KNMI e DMI mancano, ne bastano due su tre: 18%.** «Probabile» lì è falso.
- **L'ora in corso che segue la cima, nei due versi**: CSI dell'ora +0,151 (+0,110, +0,192) col radar, giusti da 66% a 85%; +0,076 (+0,049, +0,099) senza, giusti da 65% a 62%. Sul solo bollettino successivo, che la cima non ha usato, +0,147 e +0,044. **Passa.** Seguirla solo quando dice pioggia non passa senza radar (−5,9 punti).
- **Ogni ora coi voti, in Italia**, il «non si sa» di «La pioggia dei testimoni: il risultato, prima parte»: ora CSI 0,409 → 0,478, +0,069 (+0,043, +0,092), giusti da 63% a 59%. **Passa, in Italia, sul primo giorno di previsione e in dicembre.** Dei 38 giorni su 696 che diventerebbero di pioggia, 32 hanno visto pioggia in due ore o più, ma 34 hanno
  meno di 1 mm previsto. Fuori d'Italia resta non si sa. KNMI passa al ciclo 46 a metà gennaio 2027: dopo si rilegge.

## L'ora in corso segue la cima, e senza radar ci vuole più di metà (committente, 31 dic 2026)

**Fatte B e C** di «La cima e l'ora in corso: l'esito»: «Si, procedi con B e C».
- **B**: dove il radar o i voti hanno parlato, lo stato dell'ora in corso è quello della cima, nei due versi (`RadarNow.withHour`, `HourlyForecast.saidByNow`). Solo lo stato: millimetri e percentuale restano della previsione, un pericolo dell'ora non si toglie. La frase «Sta piovendo: lo vede il radar» resta, perché l'ora che ripete la cima è sempre una pioggia che la previsione non aveva.
- **C**: senza radar piove con **più** di metà dei modelli, e almeno tre che rispondono. Giusti 52% → 64%, viste 75% → 60%. Quando aggiunge una pioggia cade il 53% delle volte e non il 36%; quando ne toglie una ha ragione tre volte su quattro. La frase dice «Possibile».
- **Resta fuori** il riepilogo del mattino e la riga «adesso» delle notifiche, che leggono solo il modello.

**D, ogni ora coi voti: si può fare senza aspettare KNMI**, e la soglia giusta è la stessa di C. Primo giorno di previsione, dicembre, 16 644 ore, 1 308 di pioggia:

| | ore di pioggia prese | ore false | giusti / viste | CSI |
|---|---:|---:|---:|---:|
| oggi | 699 | 403 | 63% / 53% | 0,409 |
| almeno metà | 934 | 647 | 59% / 71% | 0,478 |
| **più di metà** | 742 | **301** | 71% / 57% | 0,461 |
| due di tre (casa, ICON-2I, IFS) col 20% | 777 | 411 | 65% / 59% | 0,452 |

Al sud e nelle isole «più di metà» non guadagna (0,287 → 0,295) e «due di tre» sì (0,322). KNMI è un voto su sei: il suo cambio si rilegge, non si aspetta. **Aperto**: i giorni dopo il primo, i millimetri di un'ora che casa dà asciutta, gli avvisi.

## Ogni ora coi voti, in Italia: il piano (committente, 31 dic 2026)

**La richiesta**: «Fai D», in una PR sua, sopra quella della cima. **La regola viene dalle fonti** (più modelli buoni insieme battono il migliore; IFS dà troppa pioggia debole, quindi non basta uno) e dalla decisione su C: **un'ora è di pioggia se la dà più di metà dei modelli che rispondono, almeno tre**. La stessa per l'adesso senza radar e per le ore.

**Come entra**
- **Casa asciutta, più di metà bagnati**: l'ora piove, a qualunque probabilità. I millimetri sono **di un modello**, il valore di mezzo fra quelli che piovono (il più basso dei due): mai una media. La fase è quella della temperatura, perché la neve ai testimoni non si chiede. Entrano nella somma del giorno.
- **Casa bagnata, non più di metà**: «Pioggia possibile», «Neve possibile» o «Rovesci possibili», stati che ci sono già. I suoi millimetri restano nella somma. **Un pericolo non si toglie mai**: pioggia forte, neve forte, temporale, gelicidio.
- Un rovescio debole sotto il 60% resta «possibile» anche a maggioranza: quella regola è dell'estate, e l'estate coi modelli di oggi non c'è.
- Fuori d'Italia, e con meno di tre voti, non cambia niente. Nessuna chiamata in più.

**La misura di controllo, prima dei numeri.** Il primo giorno è già misurato («L'ora in corso segue la cima, e senza radar ci vuole più di metà»): giusti 63% → 71%, viste 53% → 57%, ore false −25%. Mancano il secondo e il terzo: le corse di uno e due giorni prima (`previous-runs-api`), 24 aeroporti italiani, 1–29 dic 2026, ~120 chiamate sul runner.
La probabilità dei giorni prima non è archiviata: per tutte e due le regole è quella dell'ultima corsa. **La regola vale fino all'ultimo giorno in cui non fa danni**: l'intervallo del CSI non tutto sotto zero, i giusti al più 5 punti meno, e nessuna delle tre zone (pianura, resto del nord e centro, sud e isole) tutta sotto −0,02.

## Ogni ora coi voti, in Italia: fatto, per le prossime 24 ore (31 dic 2026)

**L'esito sui giorni dopo** (`hour-votes.json.gz`, `--hour-votes`; tabella in STATES §11, «Every hour by the votes»): con le corse fresche CSI 0,409 → 0,461 e ore false 403 → 301; a un giorno 0,395 → 0,388; a due 0,385 → 0,383. Per la lettera del criterio la regola «non fa danni» fino al terzo giorno, ma **non guadagna niente**, e al sud e nelle isole a un
giorno perde (−0,042, da −0,080 a −0,007). **Più stretto del criterio**: si ferma a 24 ore dal rapporto (`HourVotes.REACH_HOURS`), dove il guadagno c'è. Attenzione al nome: «primo giorno», nell'archivio, sono le prime ore di ogni corsa; fra le 6 e le 24 ore il guadagno sta fra i due.

**Deviazioni dal piano**: le ore che solo casa vede hanno due stati nuovi, 1062 e 1072, con la parola e il disegno di «Pioggia possibile» e «Neve possibile», perché devono contare nel giorno (giorni di pioggia presi dal 53% al 61%, giusti 91%); 1061 e 1071 non contano.
La frase «Possibile pioggia in questo momento» resta anche quando i voti hanno la pioggia nell'ora: nessuno l'ha vista.

**Da decidere (committente): domani e dopodomani.** Un'altra regola, due di tre fra casa, ICON-2I e IFS col 20%, lì guadagna: 0,395 → 0,425 (+0,009, +0,047) a un giorno, 0,385 → 0,406 (+0,011, +0,031) a due, senza perdere al sud. Sulle ore fresche vale come questa (0,452), con più ore false (411 contro 301).

**Costo**: nessuna chiamata. **Da provare sul telefono**: un'ora «Pioggia possibile» nella striscia; un giorno di pioggia fatto di ore possibili; le notifiche della pioggia, che ora leggono i voti.

## Domani e dopodomani, due su tre (committente, 31 dic 2026)

**«Procedi»**, dopo la domanda «pensaci ancora e dimmi se sei sicuro». Dalle 24 alle 72 ore un'ora è di pioggia se la danno due fra casa, ICON-2I e IFS, col 20% (`HourVotes.farAgreed`, `farMissed`; STATES §3, regola 3c, e §11).
- **I controlli fatti per dubitarne**: senza la probabilità, che nell'archivio è più fresca del vero, il guadagno è lo stesso (+0,030 e +0,028); in nessuna zona perde; delle ore che aggiunge piove il 56% a un giorno, di quelle che fa «possibili» il 33%. Contro: dal 1° al 10 dicembre, a un giorno, 0,248 → 0,217 su 107 ore.
- **I testimoni non cambiano**: stessi modelli, stessa richiesta, nessuna chiamata. Nebbia, nuvole e temperatura come prima. Sulla pioggia oltre le 24 ore non votano Met Office, KNMI e DMI.
- **Il passaggio fra le due regole**: non concordano su 3,2 ore ogni 100, circa 4 su 10 di quelle in cui almeno una vede pioggia. Fra il giorno prima e la corsa fresca un'ora cambia 3,7 volte su 100; con casa sola erano 3,0. Una regola sola costerebbe 110 ore false in più nelle prime 24.
- **Se ICON-2I manca**, casa decide da sola.

## Il radar che spariva a caso: la riga di 1 023 voci (committente, 31 dic 2026)

**La segnalazione**, provando l'APK di main: «non mi funziona più il radar». **Non viene dalle regole nuove**, e il servizio rispondeva: è un difetto della lettura, lì dal 27 dicembre. Le righe dell'immagine sono compresse in LZW; quando l'ultimo codice di una riga è quello che allarga i codici da 10 a 11 bit, il file scrive la fine
ancora a 10, e la lettura buttava una riga già completa. Una riga così entro 75 km e la pagina del radar non aveva immagine; entro 25, neanche la scheda; una delle cinque sul luogo, e la cima passava alla strada di riserva.
- **Quanto spesso**: nelle immagini provate, nessuna riga da stamattina alle 12:25 UTC, una o due su 1 400 in quattro delle cinque fra le 12:55 e le 13:25. Dipende da quanto è lunga la riga compressa.
- **La correzione**: una riga è letta quando è scritto il suo ultimo byte. Dodici immagini intere, 16 800 righe, identiche byte per byte a quelle di una libreria indipendente; una riga vera delle 13:10 è nel test.
- **La sonda mensile non lo vedeva**: guarda l'indice del file, non le righe.

## Il radar fuori d'Italia: il piano della misura (committente, 31 dic 2026)

**La richiesta**: estendere il radar all'Europa con OPERA, la rete dei servizi meteo europei. La valutazione dello stesso giorno dice che si può (senza chiave, CC BY 4.0, una riserva su un altro fornitore, copertura quasi intera), con un dubbio: **vede poco**. Il codice dell'app non si tocca prima della risposta.

**Quel che si era già visto, da dire prima del criterio**: il radar da solo contro 40 aeroporti, un'immagine ogni tre ore. Da 0,5 mm/h in 6 km è giusto l'82% delle volte a dicembre e il 72% ad agosto, e vede il 29% e il 53% delle piogge. Il modello negli stessi momenti **non** era stato guardato.

**La regola, dalle fonti**: OPERA dà la pioggia dal fascio più basso, che lontano dal radar passa sopra la pioggia debole e la neve; il suo «undetect» è «sotto il rumore», non «asciutto» (scheda NIMBUS, 13 giu 2024). Quindi un'eco è una prova e un silenzio no. **Fuori d'Italia il radar aggiunge una pioggia e non la toglie mai**:
piove se lo dice il modello di casa, come oggi, **o** se il radar ha 0,5 mm/h o più nei nove quadrati di 2 km intorno al luogo. La soglia è quella dell'app; una regola sola, per tutti i luoghi.

**I dati**: dal **1° al 29 dic 2026**, perché `best_match` nel centro dell'Europa è ICON, sulla griglia nativa dal 30 novembre. I 40 aeroporti della valutazione, 26 paesi, nessuno in Italia. Un'immagine RATE ogni 75 minuti, che così passa per tutti i quarti (~560, da 2 MB), contro il METAR **da 13 a 28 minuti dopo**: è l'età che un'immagine ha
sul telefono, perché esce dopo 12-13 minuti e ne viene una ogni 15. Il modello è l'«adesso» di `--current`. ~170 chiamate a Open-Meteo.

**Il criterio, prima dei numeri**
- **Sì** se la differenza di CSI con oggi ha l'intervallo del 90% sopra zero, i giusti perdono al più 5 punti, e nessuna fetta (isole britanniche, Europa di mezzo, penisola iberica, nord, est) ha l'intervallo tutto sotto −0,02. **No** se l'intervallo sta sotto zero o i giusti perdono di più. Altrimenti **non si sa**.
- **E dove la regola cambia qualcosa** (modello asciutto, radar bagnato) deve cadere davvero qualcosa almeno la metà delle volte: è la frase «lo vede il radar», e non può essere falsa più che vera.
- **Si leggono e non decidono**: la regola italiana com'è (il radar decide nei due versi, coi voti fra 0,1 e 0,5), per dire perché non si copia; «aggiunge» anche fra 0,1 e 0,5 con almeno metà dei modelli, che costerebbe la pioggia dei testimoni.
- **L'estate** coi modelli in uso non esiste ancora: su quella la risposta è «non si sa», qualunque cosa dica dicembre.

## Il radar fuori d'Italia: l'esito (31 dic 2026)

**Passa, a dicembre.** 1–29 dic 2026, 40 aeroporti, 532 immagini (25 mancano nell'archivio, quasi tutte del 21 dicembre), 10 637 momenti, 1 906 con qualcosa che cade (`--opera`). L'app non è cambiata: decide il committente.

| | giusti | viste | CSI | differenza (90%) |
|---|---:|---:|---:|---:|
| oggi, il modello di casa | 76,5% | 54,6% | 0,467 | |
| **il radar aggiunge, non toglie** | 73,5% | 60,4% | **0,496** | **+0,029 (+0,020, +0,038)** |
| la regola italiana com'è | 81,6% | 48,3% | 0,435 | −0,032 (−0,051, −0,015) |
| aggiunge, e coi voti fra 0,1 e 0,5 | 72,7% | 63,2% | 0,511 | +0,043 (+0,032, +0,057) |

- **Il criterio**: l'intervallo sta sopra zero; i giusti perdono 3,0 punti (tollerati 5); nessuna fetta è sotto −0,02: isole britanniche +0,016, Europa di mezzo **+0,062**, penisola iberica +0,027, nord +0,013, est +0,028. Nelle isole e nella penisola iberica l'intervallo comprende lo zero.
- **Dove la regola cambia qualcosa** cade davvero il **54%** delle volte (47–61), su 205 momenti: passa la metà, ma l'intervallo la comprende. Il guadagno è vero e piccolo.
- **La regola italiana non si copia**: fa peggio del modello. Dove il modello ha pioggia e il radar niente, cade davvero nel 54% dei 514 momenti: il silenzio di OPERA non dice asciutto, come diceva la fonte. Solo nell'Europa di mezzo farebbe bene (+0,063), quanto quella che aggiunge soltanto.
- **Il punto debole è Budapest**: 57 dei 205 momenti, giusti 11. Sono echi: a 5 km dall'aeroporto un quadrato ha 0,5 mm/h o più in tutte le 77 immagini guardate, e altri isolati vanno e vengono. Senza Budapest sarebbe il 68%, detto per capire e non per decidere. Il rimedio naturale è quello che la mappa ha già, un quadrato solo non
  è una pioggia (`RadarArea.isRain`); nell'hero va provato **su giorni nuovi**, non su questi.
- **«Aggiunge, coi voti»** farebbe un poco meglio, e costa la pioggia dei testimoni a ogni luogo d'Europa: 0,4 chiamate a richiesta. Era fra le cose da leggere, non da decidere.
- **L'estate: non si sa**, coi modelli in uso non esiste ancora.

**Quel che si è imparato sul servizio.** I file si aprono per nome, a pezzi: 4,7 KB di testata e di solito un riquadro da 70 a 230 KB. L'API con interfaccia conta gli anonimi (200 richieste), i file no. L'11 novembre il fornitore è caduto e dall'8 dicembre gli indirizzi sono nuovi; il 30 dicembre alla riserva mancavano sei ore, alla fonte due
immagini. Nel GeoTIFF «sotto il rumore» è NaN e «non coperto» −9999000: letti come fa `RadarImage` sarebbero la stessa cosa, e un cielo asciutto diventerebbe «non coperto». Un'immagine ha fino a 28 minuti: `RadarNow.MAX_AGE`, 25, andrebbe portato a 30.

## Il radar fuori d'Italia: il piano (committente, 31 dic 2026)

**Le domande del committente**: le fasce di pioggia ci sono, i confini sono grossolani, l'animazione regge, lo sfondo può essere come quello italiano, quanto pesa. Guardato disegnando immagini OPERA vere col metodo di `RadarRain` e i suoi colori, prima di scrivere il piano. **Niente è cominciato**: aspetta il via.

- **Le fasce** sono le cinque di `RadarBand`: OPERA è in mm/h.
- **I confini**: la stessa pioggia di Linate (28 ago 2026) a 1 e a 2 km si distingue appena, anche a 25 km. Più dei quadrati si vede il rumore di OPERA: puntini e buchi isolati.
- **Il movimento**: fra due immagini la pioggia si sposta di 8 km a dicembre e 12 ad agosto (mediana di 67 casi), 18-19 nei casi veloci. A 75 km si segue; a 25 km salta.
- **I valori falsi**: ognuna delle 79 immagini guardate ha quadrati oltre 30 mm/h, fino a 1 089. Sono echi, e una fascia «molto forte» su un'eco è la pagina che mente.
- **Lo sfondo, stimato** dai file italiani (2,2 byte al km² per il rilievo a 250 m): Europa intera circa 12 MB a 250 m, **circa 6-7 a 500 m**. L'APK della 2.1.0 è di 8,5.

**Le scelte proposte**
1. **In Italia non cambia niente**: Protezione Civile, 1 km, cinque minuti, il suo sfondo e la sua riserva. OPERA non è nemmeno una seconda riserva in Italia: a Roma, Napoli, Firenze, Palermo e Cagliari non vede.
2. **Prima la mappa, poi l'hero.** La mappa non dipende dal filtro degli echi; l'hero e i widget sì.
3. **Lo sfondo a 250 m, come in Italia** (deciso dal committente, 31 dic 2026: «voglio la qualità e la coerenza nell'app»; la proposta era 500). Costa **9,8 MB** (misurato in R-E2; le stime erano state 12 e poi 7-8). Se sta dentro l'app o si scarica lo decide il committente davanti a quel numero.
4. **L'ultima ora a 25 e a 75 km**, come in Italia (deciso dal committente lo stesso giorno; la proposta era solo a 75). Cinque immagini vere col taglio netto: a 25 km la pioggia salta, e non si inventa niente in mezzo. Si propone che la pagina, premuto «L'ultima ora», parta alla distanza in cui si è, come oggi.

**Gli step, uno per chat**
- [x] **R-E1, lo sfondo di prova.** **Fatto il 31 dic 2026** (la sezione qui sotto). `gen_radar_map.py` nel piano di OPERA (Lambert equivalente, 55 N 10 E) su due zone sole, Parigi e le Alpi austriache, a 250 m, disegnate dall'app nei due temi accanto a una italiana. Esce il peso vero al km², e quindi quello dell'Europa. **Qui il committente guarda e decide** se stanno dentro l'app o si scaricano; se
  non convince ci si ferma senza aver toccato l'app.
- [x] **R-E2, lo sfondo di tutta l'Europa coperta** **Fatto il 31 dic 2026** (la sezione in fondo). (mancava dalla prima stesura del piano: l'ha trovato il committente). Tutto quel che OPERA vede, più il bordo che un luogo di confine mostra, con lo stesso stile. Tre cose che l'Italia non aveva: **va spezzato in riquadri**, perché intero sarebbe 15 200 × 17 600 pixel e un WebP arriva a 16 383, e perché le linee e i
  nomi non si leggano tutti a ogni apertura; **i nomi** in italiano e in inglese di città, mari e laghi, senza un elenco dei comuni che tolga i quartieri; **i confini**, da una fonte più fine di Natural Earth, che a 25 km si vede spigolosa; **i fiumi**, con i punti di controllo per i grandi e le zone carsiche dove non si disegnano. Il terreno si scarica a blocchi. Si guarda paese per paese, come per l'Italia.
- [x] **R-E3, il lettore.** **Fatto il 31 dic 2026** (la sezione in fondo). Un `OperaImage` accanto a `RadarImage`: GeoTIFF a riquadri di 512, deflate, due bande, letto per pezzi (testata 4,7 KB, poi uno o più riquadri). NaN è asciutto, −9999000 non coperto. Il nome del file si calcola dall'ora; 404 è «non ancora», e si prova il quarto prima. La riserva di ECMWF dopo la fonte. Una domanda ogni
  quindici minuti, età massima 30 solo per OPERA. `RadarArea` impara quanto è grande un quadrato e di quanto il suo nord è girato (13° a Lisbona, 28° a Reykjavik). San Marino e il Vaticano al radar italiano: OPERA lì non vede, e oggi non hanno nessun radar. La sonda mensile controlla i due indirizzi e la forma del file.
- [x] **R-E4, la pagina.** **Fatto il 31 dic 2026** (la sezione in fondo). Dove copre lo dice l'immagine e non il paese (Grecia, Albania, Turchia, Cipro e Canarie: «non coperto»). Il quadrato solo non si disegna e un tetto ai valori, scelto dalle fonti. Le parole: «il radar vede pioggia», mai «non piove», perché il suo silenzio non è asciutto. I crediti nelle impostazioni, in fondo alla pagina e in fondo a Oggi sono già pronti (R-E3): restano guida, privacy e README, in italiano e
  in inglese. **Trovato dal vivo**: dentro una pioggia piena OPERA lascia buchi di un quadrato solo (Berlino, 31 dic), il contrario dell'eco isolata: si decide se disegnarli. Con cinque immagini il giro va più lento.
- [x] **R-E5, l'hero e i widget.** **Fatto il 31 dic 2026**, e misurato la sera stessa (le due sezioni in fondo). «Aggiunge e non toglie» («Il radar fuori d'Italia: l'esito»), col quadrato solo scartato. **Prima** la misura su gennaio 2027, giorni mai guardati: il criterio è lo stesso, e il «cade davvero» dove la regola cambia deve avere l'intervallo sopra la metà. KNMI cambia a metà gennaio: conta solo per la variante coi voti, che non si
  fa. Se non passa, resta la mappa. **Gennaio non è indispensabile** (domanda del committente, 31 dic 2026): la regola il suo criterio l'ha passato a dicembre; a volere dati mai guardati è il filtro dei quadrati soli, scelto dopo aver visto Budapest. Vanno bene anche **altri 40 aeroporti negli stessi giorni**, che nessuno ha guardato: stessi giorni vuol dire stesso tempo, e lo si dirà nell'esito. Aspetta il via.
- [ ] **R-E6, l'estate.** La stessa misura a luglio 2027.

**Che cosa può andare storto**: OPERA che cade (l'11 novembre, il 21 dicembre), e allora la riga dice «non risponde», come oggi in Italia; i dati per chi ha un widget, fino a 230 KB a sguardo contro 15: in R-E5 si legge solo il pezzo di riquadro che serve, e si misura.

## Il radar fuori d'Italia: lo sfondo di prova, R-E1 (31 dic 2026)

**Fatto** `tools/gen_radar_map_eu.py`: usa il terreno, l'acqua, i fiumi e il rilievo di `gen_radar_map.py`, che non è cambiato, sul piano di OPERA. Parigi, Innsbruck e Salisburgo a 250 m, disegnate dall'app (`RadarMap`) nei due temi, a 25 e 75 km, accanto a Milano e Bolzano, e Parigi con una pioggia OPERA vera. **L'app non è cambiata**: i file di prova sono stati negli
asset solo il tempo di disegnare. Il giudizio sull'aspetto è del committente.

- **Lo stile è lo stesso**: rilievo, laghi, fiumi, nomi e colori non si distinguono da quelli italiani.
- **Il peso**: Parigi 14 KB, Salisburgo 51, Innsbruck 68 per 150 × 150 km. L'Europa è molta pianura e mare: 48 riquadri a caso nell'area che OPERA vede danno **6,5 MB** di immagini (90%: 5,1–8,1); acque, fiumi, confini e nomi, in proporzione, circa 1 MB. **In tutto 7-8 MB, un APK intorno ai 16.**
- **I nomi**: Parigi, Monaco di Baviera, Salisburgo in italiano, coi nomi inglesi accanto, presi da GeoNames. I quartieri si tolgono da soli dove GeoNames dà il codice del comune (gli arrondissement di Parigi erano città); dove non lo dà si vedrà in R-E2.
- **I fiumi** passano dai dieci punti di controllo. A Meaux la Marna taglia un'ansa stretta di 1,3 km.
- **I confini sono il difetto**: Natural Earth è grossolana, e a 25 km il confine fra Tirolo e Baviera fa uno scalino. In Italia vengono dalle zone di allerta, più fini. Da scegliere in R-E2 leggendo le licenze: OpenStreetMap (ODbL) o i confini 1:1 milione di Eurostat (EuroGeographics).
- **Il nord** qui è quello del piano, girato di 6° a Parigi e di 1-2° in Austria: si raddrizza nell'app, in R-E3.

## Il radar fuori d'Italia: lo sfondo dell'Europa, R-E2 (31 dic 2026)

**Fatto**: `tools/gen_radar_map_eu.py` scrive in `app/src/main/assets/radar_eu/` tutta la terra che OPERA vede, meno l'Italia, e i 110 km intorno: 86 riquadri di 400 km, di cui 8 di solo mare. `RadarLand` li legge e `RadarArea` dice in quale piano sta (`RadarPlane`). **Chi usa l'app non vede ancora niente**: nessuna immagine OPERA si legge prima di R-E3.

- **I riquadri.** Le tre immagini finiscono all'orlo e un luogo ne legge fino a quattro; linee e nomi arrivano 90 km oltre, così se ne legge uno solo.
- **Il peso: 9,8 MB nell'APK** (6,4 le immagini, 3,4 le linee), non 7-8: le linee del bordo ci sono due volte, e coste e laghi del Nord pesano. L'APK minimizzato misurato è di **19,8 MB**: 9,8 di Europa, e il resto è l'app di oggi (8,5 la 2.1.0, più lo sfondo italiano arrivato dopo).
- **I confini** sono di OpenStreetMap (ODbL) come li pubblica Overture Maps, che li dà già divisi fra terra e mare. Quelli di Eurostat no: la licenza vieta l'uso commerciale a chi riceve i file. In Francia, Germania, Austria si vedono le regioni e i Länder; dove il livello è quello dei comuni (Slovenia, Malta, Baltici) solo gli stati.
- **I fiumi** passano da 62 punti di controllo su 62, da Lisbona a Riga. Si calcolano a blocchi con 400 km di margine. **Nel carso dinarico** un tratto si disegna solo se il satellite ne vede il letto: a Logatec l'acqua è sottoterra.
- **I nomi**: 10 300 città, in italiano e in inglese, i mari di Natural Earth e i laghi di GeoNames. Un quartiere si riconosce dal codice, che comincia come quello di una città più grande, e dalla distanza (Varsavia, Londra, Madrid). In Finlandia vale il nome finlandese. Una dozzina di nomi è corretta a mano, in cima allo strumento.
- **Guardate** 36 città a 25 e 75 km. Trovato guardando: aloni chiari nel Baltico, attorno a isolotti che a 75 km non si disegnano; davanti a Nizza «Mar Mediterraneo» invece di «Mar Ligure»; «Piccolo Wannsee» su tutta la Havel.
- **Verificato**: sei test nuovi (terra sotto oltre cento città, i mari, i nomi, il confine fra due riquadri, i due piani che non si confondono); la suite intera, 2 888 test, il lint, la versione minimizzata; `gen_radar_map.py --check`, in pari.

**Resta com'è fino a R-E3**: il nord è quello del piano, inclinato di 13° a Lisbona.

## Il radar fuori d'Italia: il lettore, R-E3 (31 dic 2026)

**Fatto**: `RadarSource` legge le immagini di EUMETNET OPERA come quelle della Protezione Civile, con le stesse regole di chi le chiede. **Chi usa l'app fuori d'Italia non vede ancora niente**: le pagine e i widget chiedono solo dove `RadarNow.covers`. **San Marino e il Vaticano** hanno da oggi il radar italiano.

- **La lettura.** Il nome del file è la sua ora; 404 vuol dire «non ancora» e si prova il quarto prima. Due richieste: la testata (6 KB) e il riquadro, di cui si scarica solo fin dove serve. **Dal vivo**, undici luoghi alle 17:40: da 0,3 a 1,4 secondi, da 43 a 232 KB; l'ultima ora, quattro immagini, 0,6 secondi e 170-240 KB.
- **La riserva** di ECMWF risponde quando la prima cade, non ha l'immagine o tace da quattro secondi (due per un widget); allora sono in viaggio tutte e due e vale chi arriva, perché su una rete lenta la prima sta scaricando.
- **Il ritmo**: con un'immagine in mano non si chiede finché non può essercene un'altra (28 minuti dopo la sua ora). `RadarMosaic` tiene passo, età massima (30 minuti, 25 in Italia) e quante immagini ha l'ultima ora (cinque).
- **I quadrati restano quelli veri**, da 2 km: si pensava di portarli a 1 km col nord in alto, ma voleva dire inventare valori in mezzo. Si gira quel che si disegna e si dice (`RadarTurn`): il fondo, i contorni, le righe del «non coperto», i nomi, «a nord-est».
- **I riquadri dello sfondo rifatti**: girato, un luogo vede più lontano negli angoli, e il margine delle linee, che era di 90 km, arriva a 116 dove il piano pende di più, in Islanda. Pesa 0,2 MB in più.
- **Un quadrato solo non è una pioggia nemmeno sul luogo**, per OPERA (Budapest). In Italia ogni quadrato vicino conta come prima.
- **L'hero non si tocca**: `RadarNow.apply` e la parola dei widget ignorano un'immagine OPERA, con un test.
- **I crediti** (committente, lo stesso giorno: «metti quello che serve in ciascun punto e nello stile di quelli già presenti»). In Dati e riconoscimenti: «Radar della pioggia nel resto d'Europa» (EUMETNET OPERA, CC BY 4.0) e «Mappa del radar: confini fuori d'Italia» (OpenStreetMap, Overture, ODbL); la riga di prima dice «in Italia». In fondo alla pagina del radar e in fondo a Oggi i nomi seguono l'immagine; si vedranno con R-E4.
- **La sonda mensile** guarda i due magazzini (`tools/probe_opera.py`): scatta se cambia la forma del file, o se tacciono tutti e due.

**Verificato**: ventitré test nuovi, su un pezzo vero di immagine con i valori letti da un altro programma; le mappe dal vivo guardate a Berlino, Lubiana, Amsterdam, Ginevra, Praga, Lisbona e Reykjavik; Atene risponde «non coperto»; San Marino e il Vaticano visti dal radar italiano. La suite intera, 2 911 test, il lint, la versione minimizzata (20,0 MB). Le immagini del README non cambiano.

## Il radar fuori d'Italia: la pagina, R-E4 (31 dic 2026)

**Fatto**: fuori d'Italia Oggi ha la scheda «Pioggia nei dintorni», la riga in fondo ai dettagli e la pagina del radar, con le immagini di EUMETNET OPERA. L'hero, i widget e le notifiche restano della previsione: è R-E5.

- **Dove.** Ovunque l'immagine arrivi (`RadarSource.mosaicOf`); se un radar vede il luogo lo dice l'immagine. Atene ha la riga «Non copre questo luogo», e lo si richiede una volta l'ora: un riquadro ogni quarto d'ora per sentirselo ripetere erano 110 KB buttati. New York non ha niente, come prima.
- **«Il radar vede pioggia qui»**, sotto una cima che non lo dice: con le regole italiane sarebbe stato «A 1 km, verso nord». Se lo dice anche la cima, «Piove qui».
- **I buchi si chiudono.** La domanda era se disegnarli. Su 122 immagini di agosto e dicembre un quadrato su mille (205 su 188 653) fa il 44% dei buchi, e buca più di metà delle volte: è un traliccio o una pala mascherati nei dati, non un cielo asciutto. Prende il **minimo** dei suoi otto vicini. È la pulizia che ogni rete fa («speckle»).
- **I picchi soli si abbassano.** Il 7% dei quadrati oltre 30 mm/h non ha due vicini forti: valgono quanto il secondo dei vicini. **Nessun tetto ai valori**, che il piano prevedeva: sopra 30 la fascia è una sola, e un tetto non cambierebbe niente a schermo.
- **Il valore del luogo resta quello del file**: la regola è stata misurata su quello.
- **L'ultima ora** va a 0,7 secondi a immagine (0,3 in Italia): sono cinque, e l'occhio deve ritrovare la pioggia.
- **Le parole**: guida, privacy, README e note di rilascio, nelle due lingue. La guida dice perché la cima non lo segue: a dicembre quel radar perdeva due piogge su tre.
- **La riga di Copernicus nei riconoscimenti** (committente, lo stesso giorno: «si può ridurre… o è necessario che sia così lunga?»). La licenza (art. 6) detta l'avviso parola per parola e vuole con lui la frase sulla responsabilità, ma non dice dove: la riga ora è di due righe come le altre e si apre sul testo intero, come quella della privacy.
- **Un'immagine nuova nel README: no.** La pagina è la stessa di Pisa, e il README lo dice a parole.

**Che cosa manca ancora fuori d'Italia**: la cima di Oggi, l'ora in corso e i widget non sentono il radar. Dove il radar vede una pioggia che il modello non ha (due momenti su cento, a dicembre), lo dicono la scheda, la riga e la pagina, e la cima no.

**Verificato**: sei test nuovi; la suite intera, 2 917 test, il lint, la versione minimizzata (20,0 MB); le pagine disegnate dal vivo per Lubiana, Berlino, Ginevra, Amsterdam e Atene. **Non provato su un telefono**: la casella è in «Aperto».

## Il radar fuori d'Italia: la cima e i widget, R-E5 (committente, 31 dic 2026)

**La richiesta**: «Vorrei farlo come è ora per italia. Senza misura per ora. Tu cosa ne dici?». **Il parere**, accettato («Procedi così»): sì senza un'altra misura, e come in Italia **tranne che in un verso**. Fuori d'Italia il radar **aggiunge** una pioggia e non la toglie: la regola italiana copiata, a dicembre, faceva peggio di oggi (CSI 0,435 contro
0,467), perché dove il modello ha pioggia e OPERA no, piove davvero il 54% delle volte.

**Che cosa cambia nel piano**: la misura con cui doveva cominciare questo step non si è fatta. La regola aveva già passato il suo criterio («Il radar fuori d'Italia: l'esito»); a non essere misurato è il filtro, e si tiene per un'altra ragione, qui sotto.

- **La cima** dice «Piove: lo vede il radar» sopra una previsione asciutta, con la forza del quadrato del luogo; l'ora in corso la segue. Una pioggia della previsione che il radar non vede resta. Fra 0,1 e 0,5 mm/h non decide niente.
- **I widget** leggono lo stesso sguardo di Oggi, e il lavoro in sottofondo chiede l'immagine anche per i loro luoghi fuori d'Italia: da 45 a 230 KB a giro, contro i 15 italiani. È il prezzo del riquadro intero, che è compresso tutto insieme.
- **Un quadrato solo non è una pioggia**: la mappa non lo disegna, e una cima che dice «lo vede il radar» sopra una mappa vuota sarebbe la pagina che si contraddice.
- **«Il radar vede pioggia qui»**, nato e tolto lo stesso giorno: serviva sotto una cima asciutta, che ora non c'è più.
- **Le notifiche** non lo leggono, come in Italia.
- **Il rischio**: quando è solo il radar a vederla può sbagliare; a dicembre, senza il filtro, quasi una volta su due, su due momenti in cento. **La guida lo dice col motivo** e non con la parola «sbaglia» (committente, lo stesso giorno: chi legge potrebbe perdere fiducia): a volte la pioggia che vede è già passata, o non arriva a terra.

**Rifatta la sera stessa** (la sezione qui sotto), invece che a gennaio. Il testo di prima: da rifare a gennaio 2027 su giorni mai guardati: con il filtro, il «cade davvero» dove la regola cambia deve stare sopra la metà con tutto l'intervallo. Se no, si torna a R-E4: è un ramo di `RadarNow.apply`.

**Verificato**: i test nuovi (la pioggia aggiunta e mai tolta, l'ora in corso, la parola dei widget, la scheda e il widget che leggono la stessa cosa in quaranta punti dell'Islanda); la suite intera, 2 921 test, il lint, la versione minimizzata (20,0 MB). **Non provato su un telefono.**

## Il radar fuori d'Italia: la seconda misura (committente, 31 dic 2026)

**La richiesta**: «la misura puoi farla ora senza aspettare gennaio?». Sì, su luoghi mai guardati. R-E5 è già nell'app: questa dice se resta. **Scritto prima dei numeri.**

**La regola è quella dell'app, senza ritocchi**: piove se lo dice il modello di casa o se il radar ha 0,5 mm/h o più nei nove quadrati intorno al luogo, **contando solo i quadrati bagnati con almeno due vicini bagnati**.

**I dati**: **altri 40 aeroporti**, degli stessi paesi e nelle stesse cinque fette, scelti dalla carta e non dai numeri; dal 1° al **30** dic 2026; un'immagine ogni 75 minuti, mezz'ora dopo quelle della prima misura, contro il METAR da 13 a 28 minuti dopo. **Il limite, detto prima**: le settimane sono le stesse, quindi anche le perturbazioni.

**Il criterio**
- **Resta**, e gennaio non serve, se: la differenza di CSI con oggi ha l'intervallo del 90% sopra zero; i giusti perdono al più 5 punti; nessuna fetta ha l'intervallo tutto sotto −0,02; e dove la regola cambia qualcosa cade davvero **più della metà delle volte, con tutto l'intervallo**.
- **Esce**, e si torna a R-E4, se la differenza ha l'intervallo sotto zero, se i giusti perdono di più, o se quel «cade davvero» sta sotto la metà con tutto l'intervallo.
- **Altrimenti non si sa**: resta com'è, per la scelta già fatta dal committente, e si rilegge a gennaio.
- **Il filtro** è giusto se di quel che toglie cade davvero meno della metà. Se no, lo si dice e decide il committente: nell'app c'è anche perché la mappa quei quadrati non li disegna.
- **Si leggono e non decidono**: i primi 40 aeroporti col filtro (Budapest compresa), già visti; e gli aeroporti che pesano di più.

### L'esito (31 dic 2026)

**Passa: la regola resta, e gennaio non serve.** 40 aeroporti nuovi, 552 immagini (24 mancano), 10 922 momenti, 1 781 con qualcosa che cade.

| | giusti | viste | CSI | differenza (90%) |
|---|---:|---:|---:|---:|
| oggi, il modello di casa | 68,0% | 56,2% | 0,444 | |
| **la regola dell'app** | 67,8% | 61,5% | **0,476** | **+0,032 (+0,025, +0,039)** |
| senza togliere i quadrati soli | 67,5% | 62,4% | 0,480 | +0,035 (+0,029, +0,042) |

- **Dove la regola cambia qualcosa** cade davvero il **66%** delle volte (61–71), su 144 momenti: sopra la metà con tutto l'intervallo. I giusti perdono 0,2 punti.
- **Nessuna fetta perde**: isole britanniche +0,034, Europa di mezzo +0,057, penisola iberica +0,013 (l'unica con lo zero nell'intervallo), nord +0,015, est +0,028.
- **Il filtro non passa la sua riga, per un soffio**: di quel che toglie cade davvero la metà esatta, 15 momenti su 30 (35–63), e si era chiesto meno della metà. Nei primi 40 aeroporti, già visti, era il 36% di 99. **Si tiene** (committente, 1 gen 2027), com'era il parere: nei luoghi nuovi non costa quasi niente, dove ci sono echi fissi serve molto, e la cima resta d'accordo con la mappa.
- **I primi 40 col filtro** (si leggono e basta): +0,020 (+0,015, +0,026), e dove la regola cambia cade il 63% (55–72) contro il 49 senza. Budapest non è più fra gli aeroporti che pesano.
- **Il limite**: le settimane sono quelle della prima misura. **L'estate resta da misurare** (R-E6).

## La review del radar europeo: sei difetti corretti (committente, 1 gen 2027)

**La richiesta**: «Fai una review delle implementazioni fatte nella PR 260», e poi «Sì, correggi i sei difetti e i documenti». Le misure, rifatte sui dati del repo, tornano tutte; la regola «aggiunge e non toglie» resta. In Italia non cambia niente.

- **Un luogo senza il codice del paese** (il telefono non ha saputo dare un nome alla posizione) finiva sotto OPERA anche a Roma, dove OPERA non vede: «Non copre questo luogo». Ora, dove arriva anche l'immagine italiana, non ha nessun radar finché il paese non si sa, come prima della PR; dove non arriva è Europa.
  Il rettangolo italiano comprende anche Lubiana, Zurigo e Nizza: lì, senza codice, niente radar. È il prezzo di non indovinare.
- **San Marino e il Vaticano** avevano la regola italiana e non i voti, che si chiedevano solo per «IT»: una pioviggine fra 0,1 e 0,5 mm/h era sempre asciutta. Ora ai testimoni si chiede la pioggia anche lì, e con quella valgono i voti delle ore (STATES §3, 3b e 3c): sono dentro l'Italia, e pesano come lei, 4,0 chiamate invece di 2,8.
- **L'ora in corso fuori d'Italia** restava asciutta quando radar e previsione dicevano tutti e due pioggia adesso. Ora segue la cima.
- **Un'immagine sola che non vede il luogo** valeva un'ora senza radar. Ora ce ne vogliono due di fila. A dicembre, a Iași, è successo venti volte; il 31 dicembre, in 13 città, nessuna.
- **Una richiesta fallita** con un'immagine in mano si rifà dopo cinque minuti, come in Italia, e non quando può esserci l'immagine dopo.
- **Uno sguardo sa di quale radar è**: quello di OPERA non torna più come italiano quando il paese di un luogo si viene a sapere.

**Quanto scarica un widget fuori d'Italia**, misurato dal vivo su 30 città e 22 ore: in media da 23 KB (Dublino, Lubiana) a 236 (Copenaghen) a sguardo; con un lavoro l'ora **1,7 MB al giorno nella città di mezzo**, da 0,5 a 5,7. I 45-230 KB di R-E5 erano di meno luoghi. Senza widget il lavoro non chiede il radar. La pagina: 117 KB nella città di mezzo, fino a 389.

**Verificato**: un test per ognuno dei sei; la suite intera, 2 925 test, il lint, la versione minimizzata (20,0 MB). **Non provato su un telefono.**

## Il radar sopra Segrate: la pioggia debole vuole due modelli (committente, 1 gen 2027)

**La segnalazione**, da Segrate Tregarezzo, le 18:10: «non piove, è sera ed è coperto. L'app dà pioggia ma penso che è per il radar. Forse dopo le ultime tarature è troppo aggressivo e ribalta quello che vedono i testimoni».

**È così, ma non per le ultime tarature.** La regola che ha parlato è la prima, del 27 dicembre: da 0,5 mm/h in su il radar basta da solo. I voti del 31 dicembre valgono sotto 0,5.
- **Il radar**: entro 5 km niente fino alle 17:35, poi 1,49 mm/h alle 17:45, 1,25 alle 17:50, 1,12 alle 18:00, e pioggia debole su tutta la zona.
- **I modelli**: fra le 17 e le 18 nessuno dei sei ha pioggia; fra le 18 e le 19 uno, IFS, con 0,1 mm. Letti dai file aperti di Open-Meteo, perché l'API aveva finito le chiamate del giorno per l'indirizzo del container.
- **A terra**, alle 17:50: Linate senza pioggia; Malpensa senza pioggia sotto 1,16 mm/h, con le nubi a 1 700-2 600 m; Torino senza pioggia sotto 1,15.
- **Mezz'ora dopo**, alle 18:20, la regola nuova contro i METAR: Linate asciutta, un voto su sei, **giusta**; Torino con pioggia debole, cinque voti su sei, **giusta**; Malpensa asciutta, due voti su sei (IFS e DMI), **sbagliata**: lì direbbe ancora pioggia.
- **Il motivo**: pioggia in quota davanti a una perturbazione, che si asciuga prima di arrivare a terra. Il radar misura l'acqua dov'è il suo fascio. La NOAA la chiama «false light precipitation» e la toglie con l'umidità di un modello (MRMS).

**La regola**: fra 0,5 e 2,5 mm/h entro 5 km piove se almeno **due** dei modelli hanno 0,1 mm nell'ora. Da 2,5 in su il radar basta; sotto 0,5 tutto come prima. Con meno di tre modelli che rispondono basta il radar, com'era. Nessuna soglia nuova: 2,5 è dove finisce la pioggia debole dell'app, e due modelli e mai uno è la regola della nebbia. Solo in
Italia: nel resto d'Europa i testimoni della pioggia non si chiedono.

**La misura**: dicembre 2026, il primo mese dei modelli in uso, un'immagine ogni mezz'ora (1 392, nessuna mancante), 24 aeroporti, 31 331 momenti. Nessuna chiamata a Open-Meteo. Le tabelle in STATES §11, «A light rain on the radar».

| criterio, scritto prima di leggere dicembre | trovato | |
|---|---:|---|
| dove la regola cambia, cade qualcosa meno della metà delle volte | 39% di 175 | sì |
| il CSI non scende | 0,573 → 0,570, −0,003 (−0,019, +0,004) | **no, per tre millesimi** |
| le piogge viste perdono al più 5 punti | 72,2% → 68,7% | sì |
| nessuna fetta con l'intervallo tutto sotto −0,02 | pianura +0,006, resto d'Italia −0,010 (−0,032, +0,003) | sì |

- **È un pareggio, e si entra da pareggio** («Il metodo: prima le fonti»: una misura chiede se fa danni, e le differenze piccole non decidono). Quel che cambia è il verso dell'errore: «piove» è giusto il 77% delle volte invece del 74, e su cento piogge se ne vedono tre o quattro in meno.
- **Con un modello solo** il CSI sta un soffio sopra (+0,003), ma la sera di Segrate resta sbagliata: il modello era IFS, che di pioggia debole ne dà troppa per sua stessa ammissione.
- **Detto per intero**: la candidata era «metà dei modelli», come sotto 0,5. Cambiata prima di leggere dicembre, perché sugli archivi dei modelli di prima perdeva nove piogge viste su cento. Dicembre lo conferma: −0,017.
- **L'estate non si sa**: i rovesci che i modelli non hanno sono il caso a rischio. Sui modelli di prima (maggio-novembre 2026) la regola guadagna, 0,534 → 0,559.

**A schermo**: «Il radar vede pioggia qui», nata e tolta il 31 dicembre, torna per il suo caso: una cima asciutta con la pioggia sulla mappa. Senza, la scheda avrebbe detto «A 1 km» e la riga «Nessuna pioggia vista qui», che è falso. La guida, nelle due lingue, dice il perché e porta i numeri di dicembre.

**Da provare dal vivo**: una sera come questa (la cima asciutta, la scheda che dice che la vede il radar), e una pioggia debole vera all'inizio, per vedere quanto tardi arriva la parola.

**Verificato**: un test nuovo della regola e i casi della frase; la suite intera, 2 926 test, e il lint. La versione minimizzata non è stata rifatta: nessuna libreria e nessuna classe nuova. **Non provato su un telefono.**

**In prova** (committente, lo stesso giorno): «se sei convinto possiamo provarla per un po'». Resta la regola dei due modelli.
- **Nessuna frase in più.** Dove il radar vede una pioggia debole e i modelli no, piove il 39% delle volte, e la proposta era dirlo sotto la cima: «Possibile pioggia debole: la vede solo il radar». Il committente: «potrebbe creare confusione e sfiducia». Lo dice la scheda del radar e basta.
- **La fascia «molto debole» resta sulla mappa**, riletta sul quadrato del luogo e non più entro 5 km: dove c'è il velo cade qualcosa il 63% delle volte a dicembre 2026 (453 momenti), il 44% in ottobre-dicembre 2025, il **14% d'estate** (giugno-agosto 2025, 1 716). Fra il 10 e il 14% delle piogge si vede solo lì.
  La mappa della Protezione Civile sfuma da trasparente a pieno fra 1 e 5 mm/h (lo dice il codice del suo sito, non una pagina: il motivo non è scritto), e serve a «conoscere le zone dove sono in corso fenomeni di un certo rilievo». Arpae Emilia-Romagna ha cinque gradini come i nostri, «molto debole» fra 0,2 e 1 mm/h. **Il dubbio è l'estate**: si riguarda coi primi mesi caldi.
