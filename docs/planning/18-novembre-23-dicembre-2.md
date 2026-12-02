# PLANNING, archivio 18: 23 novembre-2 dicembre 2026: il nastro trascinato indietro, il sole e la luna dell'hero, le finiture dei widget, e la Fase 19

> Congelato il 2 dic 2026: un periodo chiuso del registro, spostato qui da `PLANNING.md`
> senza cambiarne una riga. Non si modifica. Il piano vivo è [`PLANNING.md`](../../PLANNING.md);
> l'indice di tutti i titoli è [`README.md`](README.md). Qui stanno il nastro di Oggi e quello del
> Cielo trascinati indietro, il piede delle tre pagine, il sole e la luna dell'hero con le loro
> review, «Stanotte» che resta sulla notte di fuori, le finiture dei widget e la loro prova, la CI
> sul mirror di Google, i widget che seguono le impostazioni, le prove sul telefono di fine
> novembre; e la **Fase 19**, la brina del mattino, intera: la valutazione del widget
> «Parabrezza», che non si fa, e le decisioni del committente, gli step (19.1 la misura, 19.2 la
> regola con k = 6, 19.3 le frasi, 19.4 il vetro della «Finestra», 19.5 la chiusura).

---

## Il nastro di Oggi si trascina anche indietro (committente, 23 nov 2026)

Il committente ha chiesto perché il nastro dell'hero si trascina solo verso le ore che vengono e
non verso quelle già passate, se farlo è semplice e se aggiunge valore o solo rumore («non
sarebbe bello vedere la sera com'è andata la giornata?»). La risposta: nessun limite tecnico, una
scelta scritta in DESIGN §4 il 9 nov 2026 (archivio 11, «Oggi e il motore del cielo: la revisione
da app premium») sulla premessa che il report non tenesse nessuna ora prima di quella in corso.
La premessa era vera del report e non della risposta: Open-Meteo, senza `past_days`, risponde
dalla mezzanotte del luogo, il motore degli stati legge già tutta la serie, e il mapper scartava
le ore prima di quella in corso all'ultimo passo (ne teneva tre per «Nell'ultima ora»). La cache
su disco tiene la risposta grezza, quindi le ore ci sono anche offline. Il parere: valore, purché
la riga sotto la cifra non prometta «com'è andata», perché quelle ore sono la stima dei modelli
e non una misura, e la sera chi legge era lì.

Il committente ha deciso: farlo, con il meteo completo all'indietro (pioggia, neve e il resto),
«comunque una stima», sempre secondo le regole del motore dell'app, senza complessità eccessiva
nel codice; e ha chiesto se servisse una misura prima o se bastasse applicare le regole del
motore ai dati passati.

### Serve una misura? No, e perché

- **Nessuna regola nuova.** Le ore passate sono le stesse righe delle ore future, con gli stessi
  campi, lette dallo stesso `WeatherStateEngine` con le stesse soglie (STATES), la stessa nebbia
  a due voti, lo stesso cielo dei tre modelli (18.3). La regola di `CLAUDE.md` chiede una misura
  per ogni regola che deriva uno stato e per ogni combinazione che diventa un numero: qui non
  nasce né l'una né l'altra.
- **Il dato è il migliore che l'app ha.** Un'ora passata è servita dalla corsa più recente che
  l'ha coperta, poche ore prima al massimo: un anticipo più corto di qualunque ora futura che
  l'app mostra già senza un cancello di misura.
- **Quel che una misura direbbe non cambia il codice.** Contro i METAR direbbe quanto spesso la
  pioggia di un'ora passata c'era davvero, cioè quanto vale la parola «stima»; ma la parola resta
  «stima» comunque, e il committente vuole il meteo completo comunque. Il parere del 23 nov
  («farei quella misura prima di scegliere la parola») è superato dalla decisione: la parola è
  scelta, ed è onesta per costruzione.
- **Dove una misura servirebbe**: se l'app dicesse «è piovuto» invece di «stima», o se un'ora
  passata diventasse un numero altrove (un avviso, un totale del giorno). Nessuna delle due cose
  è fatta.

### Cosa è cambiato

- [x] **`WeatherReport.hoursSoFar`**: le ore di oggi già chiuse, dalla mezzanotte del luogo
  all'ora in corso esclusa, con lo stato del motore come ogni ora. Un campo a parte e non dentro
  `hourly`, perché `hourly[0]` è l'ora in corso per contratto e lo leggono i motori, gli avvisi,
  le regole e i widget: nessuno di loro cambia.
- [x] **Il mapper** le costruisce con lo stesso `mapHourly` delle ore future (un limite
  superiore in più), dal primo slot del giorno del luogo, controllato e non presunto.
- [x] **`WeatherRecency.trim`** sposta in `hoursSoFar` un'ora che finisce invece di buttarla, e
  toglie quelle che non sono di oggi: la lista non supera mai un giorno, e niente di nuovo va su
  disco. Un report fresco esce ancora identico, la stessa istanza.
- [x] **L'hero**: il nastro cammina le ore piene di oggi da entrambe le parti di adesso
  (`TodayStateBuilder.hoursBehind`, `scrubTarget`, `ribbonStep` per le due azioni di TalkBack,
  che passano dalle ore indietro ad adesso e alle ore avanti); l'ora in corso resta di adesso. Un'ora passata
  disegna il suo cielo con `skyOf`, che lo sapeva già fare (il sole e la luna dove stavano, la
  pioggia, la neve, la nebbia, il temporale dello stato), e sotto la cifra dice «Stima delle
  9:00» dove un'ora futura dice «Previsione delle 18:00».
- [x] **Il tratto passato del nastro ha il suo cielo**, ancora al 60%: il canvas riceve le ore
  di oggi intere. La riga di oggi nella settimana resta il resto della giornata (deciso il 23 nov
  2026, archivio 17, «Le tre cose del 23 nov 2026») e non cambia.
- [x] La guida (IT/EN), DESIGN §4 (due punti), il KDoc del nastro, il CHANGELOG (la voce
  «Drag the day» non ancora rilasciata, ampliata).

### Decisioni e deviazioni

- **Cambia** DESIGN §4 del 9 nov 2026 (archivio 11, «Oggi e il motore del cielo: la revisione da
  app premium», «Il nastro si trascina»: «cammina le ore intere di oggi ancora davanti»), per il
  motivo detto sopra: la premessa non era del dato ma del report.
- **Cambia** il punto «Nothing is invented» di DESIGN §4 (archivio 05, «Il nastro del cielo»,
  12 ott 2026) per il canvas: il tratto passato era luce sola perché l'app non aveva il cielo di
  quelle ore; ora lo ha, e la luce sola disegnava sereno una mattina coperta.
- **«Stima», non «com'è andata»**, né un'etichetta diversa per la pioggia: il committente vuole
  il meteo completo, e una parola sola per l'ora intera dice di chi è tutto quel che c'è sopra.
- **Un telefono offline dal giorno prima** cammina all'indietro le ore di stamattina del fetch
  di ieri: previsioni a più di un giorno, non stime a poche ore. Non c'è un ramo per loro: il
  chip dell'età sopra dice già quanto è vecchio il dato, e «stima» resta vera.
- **«Pioggia possibile» su un'ora passata** (lo stato `RAIN_LIKELY`: ≥ 60% senza un millimetro
  misurabile) resta com'è: è la parola del motore per quell'ora, e sotto «Stima delle …» si legge
  per quel che è.
- **Il costo**: zero chiamate in più (le ore erano già nella risposta, la somma resta 9,1 a
  fetch), nessuna migrazione, al più ventiquattro righe in memoria per luogo.


### Come è stato verificato

- `WeatherReportMapperTest` (+1): le ore di oggi prima di quella in corso sono a parte, dalle
  00:00 alle 13:00, con la pioggia della 13-14 letta come pioggia dal motore; a mezzanotte non ce
  n'è nessuna.
- `WeatherRecencyTest` (+2): un'ora che finisce entra nelle ore di oggi dopo quelle del mapper;
  un telefono offline dal giorno prima tiene le ore di oggi già passate e perde quelle di ieri.
  Un report fresco esce ancora identico (`WeatherNowTest`).
- `RibbonScrubTest` (+4, uno riscritto): le ore indietro sono quelle piene di oggi prima
  dell'ora in corso; il dito nel tratto già speso si ferma sull'ora sotto di sé, sull'etichetta
  dell'ora in corso su adesso; le due azioni vanno indietro, passano da adesso e proseguono, e si
  fermano agli estremi; un'ora passata disegna la sua nebbia, la sua pioggia con i suoi
  millimetri e la sua neve, con il sole dove stava; il nastro del canvas parte da mezzanotte con
  la pioggia del mattino, e la riga di oggi della settimana resta il temporale del pomeriggio.
- Tutti i test di unità (dominio 528, dati 327, sync 34, app 1 262) e `:app:lintDebug` verdi.
- Le immagini del README rigenerate e guardate: cambiano `today-now.png`, `today-night.png` e
  `today-foldable.png`, solo nel tratto passato del nastro, che a Milano è il mattino coperto e
  nebbioso della registrazione invece di un'alba limpida. `widgets.png` usciva diversa in 850
  pixel dell'icona del sole velato, identica a occhio, da un codice che questa modifica non tocca:
  rumore del disegno, lasciata com'era. Le didascalie restano vere.

## Il piede di Oggi va a capo sul punto (committente, 23 nov 2026)

Il committente ha chiesto di sistemare la riga in fondo a Oggi, «Aggiornato alle …», che va a
capo in modo indesiderato. La causa: da 18.3 (archivio 17, «18.3», 22-23 nov 2026) la riga dice
quasi sempre «Aggiornato alle 09:40 · dati Open-Meteo, nuvole da più modelli», che a 12sp misura
362 dp in Google Sans e 381 in Inter (in inglese 379 e 398), contro i 328-380 dp che un telefono
lascia dentro i margini; il paragrafo andava a capo dove capitava e lasciava «modelli» o «più
modelli» soli sotto. L'immagine `today-details.png` del README lo mostrava («models» da solo).

### Cosa è cambiato

- [x] **Una riga dove ci sta, altrimenti due spezzate sul punto**: `DataFooter` passa a
  `FittingText` (il componente del 15 ott 2026 che sceglie la prima variante che sta su una riga,
  misurata alla larghezza vera, nella lingua e nella dimensione del carattere del lettore) due
  varianti: la riga intera, e «Aggiornato alle 09:40» con sotto «Dati Open-Meteo, nuvole da più
  modelli». Alla dimensione di carattere più grande, dove nemmeno l'ora sta su una riga, la
  seconda va a capo fra le parole, come prima.
- [x] **Le stringhe in due pezzi**: `today_updated_at`, `today_data_source`,
  `today_data_source_clouds` (IT/EN) al posto di `today_updated_footer` e
  `today_updated_footer_clouds`; il « · » fra i due è del codice, come fra le cifre dell'hero.
- [x] DESIGN §8 («The page's last line»), l'immagine `today-details.png` rigenerata e guardata.

### Decisioni e deviazioni

- **Spezzata sul punto e non accorciata**: «nuvole da più modelli» dice da dove viene il cielo
  (18.3), e toglierlo sui telefoni stretti nasconderebbe la fonte proprio dove è più usata.
- **La seconda riga con la maiuscola**: è l'inizio di una riga, come la prima cifra del
  sottotitolo dell'hero.
- **Nessuna voce nel CHANGELOG**: la variante con le nuvole è di 18.3, non ancora rilasciata, e
  quella di prima stava su una riga (214-245 dp); il difetto non è mai uscito.


### Come è stato verificato

- `today-details.png` rigenerata e guardata: «Updated at 09:35» e sotto «Open-Meteo data, clouds
  from several models», dove prima «models» restava solo sulla seconda riga. Le altre immagini
  non cambiano (`widgets.png` compresa: la differenza di pochi pixel della sezione sopra era
  davvero rumore).
- I test dell'app (1 262) e `:app:lintDebug` verdi; le stringhe nuove sono in tutte e due le
  lingue.

## La review del nastro a due versi, e le correzioni (committente, 23 nov 2026)

Il committente ha chiesto una review di controllo delle due modifiche della giornata (il nastro
che si trascina indietro e il piede di Oggi), e poi di sistemare tutto sullo stesso branch. Sei
punti; il piede non ne aveva.

### Cosa è cambiato

- [x] **Il giorno del cambio d'ora** (il difetto vero). L'ora trascinata era tenuta per la sua
  etichetta: il 25 ottobre due ore si chiamano 02:00, e dalla prima il passo successivo trovava
  la seconda uguale e non si muoveva più, così con TalkBack le ore dalle 03:00 in poi non si
  raggiungevano andando avanti. Con le ore passate il caso durava tutto il giorno, non più solo
  la notte. Ora l'ora è tenuta per il suo istante (`HourlyForecast.at`), come fanno già
  `WeatherRecency` e la striscia; `ribbonStep` è generico. Con il dito le due 02:00 stanno nello
  stesso punto del nastro e si tocca la prima: un giorno di 25 ore su un nastro di 24 non ha
  posto per entrambe, e le azioni le raggiungono tutte e due.
- [x] **`TodayUiState.Content.nowAt`**, l'istante di adesso accanto all'ora del luogo: le ore
  davanti e dietro si leggono sugli istanti. Dietro è un'ora la cui FINE è passata per
  l'orologio del telefono, la regola di `WeatherRecency`: le ore del report sono tagliate all'ora
  del provider, che un telefono con l'orologio indietro non ha raggiunto, e l'ora in cui il
  telefono si trova restava fra le passate come «Stima». Davanti, la notte del cambio d'ora, la
  seconda 02:00 alle 02:30 della prima volta mancava: per l'etichetta non era «dopo».
- [x] **«Stima dalla previsione» sotto un'ora trascinata** (c'era già, per le ore davanti):
  la riga parla dei numeri di adesso, che con un'ora trascinata non sono sul canvas, e sotto
  «Stima delle 09:00» erano due stime di due ore. Si fa da parte tenendo la sua riga (alfa 0,
  niente semantica): nulla si muove quando il dito si posa (DESIGN §4, una riga per una riga), e
  lo screen reader non la legge.
- [x] **Le azioni di TalkBack sono solo quelle che muovono**: alle 23:30 non c'è «Ora
  successiva», a mezzanotte e mezza non c'è «Ora precedente» (prima c'era, e non faceva niente),
  e un'azione risponde se si è mossa.
- [x] **Quattro commenti** che dicevano ancora la regola di prima: sopra il nastro in
  `TodayHero`, `skyOf`, `hoursAhead`, `ribbonColorStops`. La nota «Offline» del `CLAUDE.md`
  resta vera (le ore passate escono da `hourly`) e non si tocca.

### Decisioni e deviazioni

- **Il cielo passato del nastro non porta la parola «stima»**, ed è una scelta: il nastro è
  «una raffigurazione e non una codifica» (DESIGN §4), e nemmeno il tratto futuro dice
  «previsione»; quel che è stima lo dice l'hero per ogni ora chiesta («Stima delle 9:00»), lo
  dice la guida, e il tratto passato resta al 60%. Una parola sul nastro, o nella sua descrizione
  vocale, direbbe una cosa sola su ventiquattro ore che il dito legge una per una.
- **Un test Compose e non solo funzioni pure** per le azioni e la riga della stima
  (`TodayRibbonTest`, sulla Milano registrata del README): quel che si verifica è quel che
  TalkBack trova sul nodo del nastro, e quel che resta scritto sotto la cifra.

### Come è stato verificato

- `RibbonScrubTest` (+2): le due 02:00 del 25 ottobre sono due passi; un'ora che il telefono non
  ha finito non è dietro, qualunque cosa dica l'ora del provider (13:00 contro le 12:30 del
  telefono), e la prossima è davanti; da adesso, senza ore davanti, il passo avanti resta fermo.
- `TodayRibbonTest` (nuovo, 3): due ore dopo il fetch «Stima dalla previsione» c'è; un passo
  indietro porta «Estimate for …» e la riga non si trova più, né scritta né letta; tornati ad
  adesso ricompare. Alle 09:40 si fanno nove passi indietro, fino a mezzanotte, e lì resta
  offerta solo «Ora successiva»; alle 23:30 solo «Ora precedente».

## Il sole e la luna dell'hero: la review e tre correzioni (committente, 24 nov 2026)

Il committente ha chiesto una review di come sono disegnati il sole e la luna nell'hero di Oggi
(posizione nelle ore della giornata, disegno, colori, realismo, texture), la spiegazione di come
funziona oggi, e proposte solo dove aggiungono valore e non rumore, «l'app a un livello premium
dal design pulito». Letti `SkyBodies.kt`, lo shader, `SkyColumn` e DESIGN §8.1c, la review è
stata fatta sulle immagini dello shader vero (un test usa-e-getta sul modello di
`SkyShaderPixelTest`, cancellato alla fine: il sole a otto altezze nei due abiti e sotto cinque
cieli, la luna a sette fasi di notte, di giorno, al crepuscolo, bassa, dietro velo e banco) e
sui numeri del motore (la traccia del sole ogni venti minuti a Milano d'inverno e d'estate, a
Huaraz, Singapore, Mumbai, Tromsø e Sydney). Tre proposte, e il committente le ha approvate
tutte e tre: «implementa 1, 2 e 3».

### Cosa ha trovato la review

- **Il disegno regge**: il sole a media altezza con il suo alone, dietro un cumulo, sotto il
  velo e sotto il coperto; la luna piena con i mari, la falce girata come la vede il luogo, la
  luna dietro le nuvole. Nessuna texture: tutto aritmetica, i mari sono nove gaussiane.
- **Ai tropici il sole saltava da un bordo all'altro a mezzogiorno** (il difetto). La regola
  metteva chi legge di fronte all'equatore; fra i tropici, nei mesi in cui il sole culmina dal
  lato del polo, il sole gli stava alle spalle. A Huaraz il 24 nov 2026, col sole a 79°: 0,87
  della larghezza tutta la mattina, 1,00 alle 11:40, 0,00 alle 12:00, 0,13 tutto il pomeriggio.
  A Huaraz è così da metà ottobre a fine febbraio; a Singapore da marzo a settembre.
- **La parte in ombra della luna si vedeva sempre**: al 14% del volto a ogni fase e a ogni
  ora. Al 3% di fase una palla grigia con un filo di luce, a metà una moneta a due toni, di
  giorno un disco chiaro sull'azzurro, e una luna nuova accanto al sole un fantasma che nel
  cielo non c'è. La pagina Cielo dice già quando la luce cinerea si vede: una falce fra l'1% e
  il 18%, al crepuscolo o prima dell'alba (archivio 03, la voce «Luce cinerea»).
- **La luna bassa non si scaldava**: il sole arrossisce negli ultimi 12°, la luna restava
  bianco-azzurra fino all'orizzonte. VISION chiama la luna piena che sorge «a huge orange disc».
- **Due cose minori, sistemate con la seconda**: la luna di giorno aveva un alone (0,55), e il
  suo disco passava da 0,95 a 0,55 nel minuto dell'alba, uno scatto che il canvas copriva con
  una planata.

### Cosa è cambiato

- [x] **Chi legge guarda il sole di mezzogiorno** (`facesNorth`, `SkyBodies.kt`): a nord se il
  luogo è a sud della latitudine su cui sta il sole (`AstronomyEngine.sunDeclination`, nuova,
  letta al mezzogiorno del giorno: un giorno, un verso). Fuori dai tropici è l'emisfero, tutti
  i giorni dell'anno, e nessuna immagine si muove. `SkySnapshot.southern` diventa
  `facingNorth`; le stelle, il lato del vento e la luce delle nuvole leggono lo stesso valore e
  girano con lui. Il passo più grande in venti minuti: Huaraz da 1,00 a 0,08, Singapore il 21
  giugno da 1,00 a 0,04, Mumbai il 10 giugno da 0,95 a 0,18 (un sole a 86°, la cui direzione
  gira davvero così in fretta).
- [x] **La parte in ombra della luna è il cielo** (`earthshineShare`): la luce cinerea tutta su
  una falce dell'8% o meno, niente dal 35%, e solo al buio, dal sole sull'orizzonte (niente) a
  −6° (tutta); a metà della forza di prima, 0,07 in luce lineare (`EarthshineLight`,
  `MoonMark.earthshine`, l'uniform `uEarthshine`). **La luna di giorno non ha alone**, e il suo
  disco impallidisce con la luce del giorno, da 0,95 alla fine del crepuscolo civile a 0,55 col
  sole a sei gradi (`moonVeil` legge il `day` della scena, non più un sì o no sull'orizzonte).
- [x] **La luna bassa si scalda** (`horizonWarmth`, una regola per i due corpi: niente dai 12°
  in su, tutto sull'orizzonte): il volto va da `MoonFace` a `SkyPalette.MoonLow`, `#F4C98A`, e
  l'alone con lui (`MoonMark.color`).
- [x] **L'esploratore disegna la stessa luna** (`SkyExploreScreen`): la luce cinerea con la
  stessa regola e il volto scaldato vicino all'orizzonte. La sua forza resta 0,14: quel disegno
  mescola colori e lo shader luce, e la stessa resa vuole due numeri.
- [x] **DESIGN** §8.1c (la regola nuova di «across», la parte in ombra, i quattro colori, e il
  paragrafo «The review of 24 nov 2026» con le misure, le prove scartate e il limite che
  resta), §3.9 (la camera delle stelle e il lato del vento, che seguono chi legge) e §8.8d
  (la luna dell'esploratore); **CHANGELOG** (due voci in «Fixed», una in «Added»).
- [x] **README**: tre immagini rigenerate e guardate una per una, tutte e tre nel disco della
  luna e basta. `today-night.png` (96 pixel, 7 livelli al più) e `widget-window.png` (164
  pixel, 8 livelli): la luna quasi piena del 23 novembre perde l'orlo in ombra. `sky-explore.png`
  (1 568 pixel, 13 livelli al più): la luna dell'esploratore sotto la nuvola non ha più sotto
  di sé il disco della luce cinerea, ed è appena meno chiara. `widgets.png` usciva diversa in
  due icone della striscia delle ore, che questo lavoro non tocca: rumore, come il 23 nov 2026,
  e non è stata toccata.

### Decisioni e deviazioni

- **Cambiano due scelte dell'archivio**: «il sole e la luna nel cielo», di traverso «per
  azimut visto guardando l'equatore» (archivio 04, `docs/planning/04-verso-1.1.0.md`, «La
  schermata Oggi, review grafica, blocchi 4–7 e il resto», 23 set 2026), e la parte in ombra
  «al 14% sopra il cielo» dell'esploratore (archivio 12, `docs/planning/12-novembre-10-11.md`,
  «16.6 — L'esploratore: la camera libera e il cielo a tutto schermo»), che riprendeva il 14%
  dell'hero. Il 14% a ogni fase era una semplificazione, non una misura; la regola nuova è
  quella dell'evento del Cielo.
- **Il verso di chi legge è dell'hero di Oggi soltanto**, in questo primo taglio: la finestra
  e la pagina Cielo guardano dove scelgono loro (la luna, il radiante) e per il resto tengono
  l'emisfero; `WindowSky.of` leggeva il valore dall'hero e ora lo legge dalla latitudine,
  com'era. La review di controllo ha portato il verso nuovo anche nella finestra di giorno
  (sezione qui sotto).
- **Il nome `southern` resta** nei parametri di `skyScene`, `bodyAcross` e `StarField`: è il
  quadro di chi sta a sud e guarda a nord, e lo passano anche la finestra e il Cielo con il loro
  emisfero. Rinominarlo erano 78 occorrenze in 22 file per una parola; il commento di `bodyAcross`
  dice che cosa passa Oggi.
- **Due limiti scritti**, e il primo era sbagliato: «la luna ai tropici può passare dal lato
  che chi legge non guarda e restare a un bordo, come prima» diceva questa riga, e al
  committente era stato detto «un caso raro». Non era come prima e non era raro: la review di
  controllo l'ha contato (sezione qui sotto) e corretto. Resta vero il secondo: nei due giorni
  l'anno in cui il sole passa allo zenit il quadro si gira, a mezzanotte.
- **Provato e scartato**, su un'immagine accanto a quella in uso: il disco del sole basso meno
  sovraesposto (da 3× a 1× o 0,6× sull'orizzonte: un disco giallo piatto, senza più la
  bruciatura che lo fa luce) e l'alone limitato da ogni bordo della fascia invece che dal più
  vicino (una cupola tagliata dritta). Il sole non è stato toccato.
- **Un limite che resta**: in cima alla fascia, un mezzogiorno d'estate, il sole ha poco più
  del suo disco, e il tetto di luminanza che si chiude al bordo porta l'orlo alto del disco da
  255 a 239. Lo cambia solo una fascia più alta, cioè l'altezza dell'hero: non proposto.
- **Nessuna richiesta nuova al provider**: il peso di un fetch resta 9,1 chiamate.

### Come è stato verificato

- `SolarEventsTest` (+1): la declinazione ai solstizi e all'equinozio, e a Huaraz il sole di
  mezzogiorno alto quanto la distanza dalla sua latitudine lascia.
- `SkyBodiesTest` (+5): la luna impallidisce senza scatti; la luce cinerea è di una falce
  sottile e della notte; il calore dell'orizzonte negli ultimi 12°; chi legge guarda il sole di
  mezzogiorno (Milano e Sydney tutto l'anno, Huaraz, Singapore e Mumbai secondo la stagione);
  ai tropici il sole attraversa il canvas una volta, minuto per minuto, mai più di un ventesimo
  della larghezza per minuto, al centro a mezzogiorno e mai su un bordo, e con la regola di
  prima saltava (il test lo misura, più di 0,8).
- `SkySceneTest` (+1) e `SkyTransitionTest`: la scena porta la luce cinerea e il colore, e fra
  due cieli si mescolano come il resto.
- `SkyShaderPixelTest` (+2), sui pixel dello shader: la parte in ombra di una mezza luna e di
  una luna di giorno è il cielo accanto (entro 0,015 di luminanza; era circa 0,12 sopra), quella di
  una falce del 5% no; il volto a 1° è caldo, a 6° a metà, a 20° il bianco di prima.
- Tutti i test (domain 529, data 327, sync 34, app 1 275) e `:app:lintDebug` verdi, in
  locale. Sul telefono resta la casella in «Aperto».

## La review di controllo del sole e della luna, e le correzioni (committente, 24 nov 2026)

Aperta la PR #191, il committente ha chiesto una review di controllo di quel che era stato
fatto. La review ha riletto il diff riga per riga (nessun errore di codice in shader,
transizione, esploratore e finestra) e ha rifatto due conti che la prima non aveva fatto: la
luna ai tropici minuto per minuto su un mese, e la luna bassa disegnata alla luce. Ne sono
usciti due difetti, il primo introdotto dal lavoro stesso e descritto male al committente («un
caso raro»). Il committente ha deciso: correggere tutti e due, correggere le cose minori (i
documenti, `sky-explore.png`), e sul simbolo della luna della pagina Cielo «decidi tu».

### Cosa ha trovato

- **Ai tropici ora saltava la luna** (la regressione). La luna piena sta di fronte al sole,
  quindi ha la declinazione opposta: nei mesi in cui il canvas si è girato verso il sole di
  mezzogiorno è la luna luminosa a passare alle spalle di chi legge. Contate, su trenta giorni,
  le notti in cui il disco salta da un bordo all'altro in un minuto:

  | Luogo, periodo | sole, prima | sole, dopo il primo taglio | luna di notte, prima | luna di notte, dopo |
  |---|---|---|---|---|
  | Huaraz, 10 nov – 9 dic 2026 | 30 su 30 | 0 | 0 su 27 | 11 su 27 |
  | Singapore, giugno 2026 | 30 su 30 | 0 | 0 su 28 | 14 su 28 |
  | Mumbai, giugno 2026 | 30 su 30 | 0 | 0 su 28 | 13 su 28 |
  | Milano, giugno e dicembre | 0 | 0 | 0 | 0 |

  A Huaraz le notti dal 18 al 28 novembre, dal 67% alla luna piena e ritorno; la notte del 24
  il disco sta su un bordo 188 minuti su 639. Nell'altra metà dell'anno il difetto della luna
  c'era già, per geometria e non contato (a Huaraz, a giugno, la luna piena culmina a sud, alle
  spalle di chi guarda a nord). E il sole di
  mezzanotte a Tromsø saltava ogni notte, con l'una e con l'altra regola: la prima review
  l'aveva visto nella traccia e non l'aveva detto.
- **La luna bassa ambra alla luce**: disegnata dallo shader col sole a +3° e a +0,5°, quasi
  spariva nel cielo arancio in cui sorge (bianca si vedeva); di giorno, col sole a 30° e la
  luna a 3°, era un disco grigio-beige sull'azzurro. Al buio e nel crepuscolo scuro era quella
  approvata.
- **`sky-explore.png`**: la parte illuminata della luna dell'esploratore, sotto la nuvola,
  era fino a 13 livelli meno chiara. Effetto non voluto: il disco della luce cinerea stava
  sotto tutto il disco, anche sotto la parte illuminata.
- **Mentre si correggeva, un terzo caso**: con le due regole a posto, un anno intero contato
  minuto per minuto mostrava ancora passi grandi quando un corpo passa quasi allo zenit, dove
  la direzione gira di mezzo giro in due minuti. La luna in 22–28 giorni l'anno ai tropici,
  fino a 0,74 della larghezza in un minuto (Mumbai, 12 giugno, a 89,9°); il sole nei suoi
  10–15 giorni di zenit, fino a 0,38. Al committente era stato detto «zero salti nel
  campione», vero sopra la soglia di 0,5 nei mesi contati e non nell'anno.

### Cosa è cambiato

- [x] **Alle spalle di chi legge un corpo riattraversa il canvas** (`bodyAcross`): nei 60° che
  la scala non tiene, 30° da una parte e dall'altra del punto alle spalle, va dal suo bordo al
  centro e all'altro bordo, dove prima stava fermo sul bordo e al punto alle spalle saltava.
  Fino a 150° da dove si guarda non cambia nulla.
- [x] **Allo zenit un corpo sta verso il centro** (`bodyAcross` con l'altezza): dai 75° in su
  la distanza dal centro si accorcia come la distanza dallo zenit, `cos(altezza)`, fino a
  niente sulla verticale. Sotto i 75° è il posto della direzione, identico. Ricontato l'anno
  2026 intero a Huaraz, Singapore e Mumbai: nessun minuto sopra un ventesimo della larghezza,
  il più grande 0,018 per la luna e 0,005 per il sole. A Milano non muove niente (nessun corpo
  arriva a 75°); a Roma la luna di 0,004 al più, a Palermo di 0,026, il sole in nessuna delle
  tre.
- [x] **Il calore della luna solo al buio** (`moonWarmth` = `horizonWarmth` per quel che resta
  della notte, `daylight`): tutto dalla fine del crepuscolo civile, niente col sole a sei
  gradi. Di giorno la luna è il bianco che era.
- [x] **La finestra di giorno guarda come l'hero** (`WindowScene.bandNorth`): di giorno il sole
  e la luna della finestra stanno nella stessa fascia dell'hero, e ai tropici le due avrebbero
  disegnato un sole solo da due parti, con le nuvole contro. Di notte la finestra e il Cielo
  guardano dove sceglie la loro camera e tengono l'emisfero, com'era. Non era stato chiesto: è
  una conseguenza del primo taglio trovata correggendo.
- [x] **La luna dell'esploratore**: la parte illuminata tiene sotto di sé lo strato che aveva
  tutto il disco, così sotto un velo è chiara com'era; in `sky-explore.png` la parte illuminata
  torna quella di `main`, e resta diverso solo l'orlo in ombra, come nelle altre due.
- [x] **I documenti**: DESIGN §8.1c (le tre regole di posizione con i conti, il calore al
  buio, la finestra di giorno) e §8.8d; CHANGELOG; la riga «come prima» e quella sulla finestra
  della sezione qui sopra, corrette dove stavano con il rimando a questa; la casella in
  «Aperto» con la luna di Huaraz e la finestra.

### Decisioni e deviazioni

- **Il simbolo della luna della pagina Cielo resta com'è** (`MoonBadge`, il disco intero al
  16% sotto la fase e la percentuale): è lo schema di una fase, non il cielo, e senza il disco
  intero una falce del 4% con «4%» sotto non dice di che cosa è il quattro per cento.
- **Lo zenit dai 75° e non dai 60°**, dove finisce la fascia: da 60° la regola spostava i corpi
  a Milano fino a 0,037 della larghezza nelle ore centrali d'estate, per un difetto che a
  Milano non c'è. Da 75° il Nord Italia è intatto e i tropici sono a posto lo stesso (da 60°:
  0,009 il passo più grande; da 75°: 0,018).
- **Un solo verso per il giorno, non uno di giorno e uno di notte.** Il verso migliore per la
  notte sarebbe l'opposto (la parte notturna dell'eclittica culmina dal lato opposto al sole),
  ma girare il quadro al crepuscolo specchierebbe la luna già sorta, il lato del vento e la luce
  dell'orizzonte in un colpo solo. Con le due regole di `bodyAcross` un corpo alle spalle
  riattraversa in un'ora o due, senza salti: basta.
- **Quel che resta**: nei due giorni l'anno in cui il sole passa allo zenit di un luogo il
  quadro si gira, a mezzanotte, e la luna e le stelle con lui.

### Come è stato verificato

- `SkyBodiesTest` (+3, e due riscritti): la piega alle spalle, continua su tutta la bussola nei
  due versi; il corpo allo zenit verso il centro e, sotto i 75°, identico al posto della
  direzione; il calore della luna al buio; un mese ai tropici minuto per minuto per sole e
  luna, i giorni del 2026 in cui passano più vicini allo zenit, il sole di mezzanotte e la luna
  che non tramonta a Tromsø: nessun minuto sopra un ventesimo della larghezza.
- `SkySceneTest`: di giorno la luna bassa è `MoonFace`, al tramonto a metà.
- Le misure della review (il mese ai tropici con le tre regole, l'anno intero prima e dopo lo
  zenit, la luna bassa alla luce nei due abiti) sono state fatte con test usa-e-getta sul
  motore e sullo shader veri, cancellati alla fine.
- Tutti i test (domain 529, data 327, sync 34, app 1 278) e `:app:lintDebug` verdi, in
  locale. Le immagini del README rigenerate: `sky-explore.png` ora diversa da quella di `main` solo nell'orlo in ombra della luna (120 pixel, 12 livelli al più; erano 1 568 e 13), `today-night.png` e `widget-window.png` identiche a quelle del primo commit, `widgets.png` questa volta identica a `main`.

## La review finale delle correzioni, e il piede di Oggi (committente, 24 nov 2026)

Provato l'apk della PR #191 («mi sembra ok»), il committente ha chiesto una review finale delle
correzioni e una verifica in più: in fondo alla pagina Oggi, sotto la riga «Aggiornato alle…»
(su due righe sul suo telefono), «sembra che c'è uno spazio di troppo, o una riga vuota».

### La review finale

- Riletto il secondo commit riga per riga (la piega alle spalle, lo zenit, il calore al buio,
  la finestra di giorno, la luna dell'esploratore): nessun errore. La CI della PR è verde.
- **Tre commenti dicevano ancora «guarda l'equatore»** dove ora non è più tutta la regola
  (`TodayUiState`, il radiante; `StarField.facing`; `WindowScene.facing`): corretti. Gli altri
  che lo dicono parlano del parametro, che resta l'emisfero per chi lo passa così.
- **Una frase della guida non era più vera ai tropici** (`guide_today_p1`, IT/EN): le stelle
  di Oggi erano «il cielo che hai davanti guardando a sud (a nord, sotto l'equatore)». A Huaraz,
  sotto l'equatore, da metà ottobre a fine febbraio il canvas guarda a sud. Ora: «guardando a
  sud (a nord, dove a mezzogiorno il sole sta a nord)». Era l'unico testo a schermo che dice da
  che parte guarda il cielo.

### Il piede di Oggi: lo spazio c'era

- **La causa**: la lista di Oggi teneva sotto l'ultima riga anche l'altezza della barra di
  navigazione del sistema (`contentPadding = WindowInsets.navigationBars`), scritta quando la
  pagina arrivava fino al piede della finestra. Da quando la shell lascia libera sotto le
  pagine l'altezza della sua barra, quella del sistema compresa (`MainScreens`, `barHeight`),
  quell'altezza era contata due volte: sul telefono, sotto l'ultima riga, i 16 dp di DESIGN
  §8 più una fascia vuota alta quanto la barra di sistema (48 dp con i tre tasti, meno con i
  gesti, secondo il telefono), cioè una riga e più. Cielo e Avvisi finiscono sui loro 16 dp.
- **Non si vedeva nelle immagini del README** perché lì la barra di sistema non ha altezza.
- [x] **Corretto**: la lista tiene l'altezza della barra di sistema solo accanto al rail di una
  finestra larga (§8.12c), dove la pagina arriva davvero al piede della finestra; sopra la
  barra della shell finisce sui suoi 16 dp.
- [x] **`TodayFootTest`** (nuovo, 3): dà un'altezza alla barra di sistema sulla Milano
  registrata e misura quel che resta sotto l'ultima riga. Prima della correzione, con 48 px di
  barra: 64 px invece di 16. Dopo: 16 sopra la barra della shell, 16 + 48 accanto al rail.
- **Non toccato**: lo snackbar di Oggi tiene lo stesso margine di sistema e sul telefono sta
  più in alto di quanto servirebbe; è un avviso che passa, non una riga della pagina.

### Come è stato verificato

- Tutti i test (domain 529, data 327, sync 34, app 1 281) e `:app:lintDebug` verdi, in
  locale: nella corsa intera due test di Avvisi sono caduti per il noto `AccessDeniedException`
  di DataStore su Windows (un file temporaneo che non si rinomina) e rilanciati da soli sono
  verdi. Nessuna immagine del README cambia: `guide.png` non mostra quella frase, e
  `widgets.png` è uscita di nuovo diversa in due icone della striscia delle ore, il rumore
  già visto il 23 nov e nella prima corsa di oggi, e non è stata toccata. Sul telefono: il piede
  di Oggi è da riguardare con l'apk della PR, nella sua casella in «Aperto».

## Lo snackbar di Oggi e il piede di Cielo: una regola per i tre tab (committente, 24 nov 2026)

Il committente: «se lo ritieni giusto correggi anche la snackbar di Oggi», e la verifica del
piede di Cielo «così chiudiamo il controllo» (Avvisi a vista gli sembra giusto).

- **Lo snackbar di Oggi: giusto correggerlo.** Stesso doppio conto della lista: teneva l'altezza
  della barra di sistema sopra la barra della shell, e sul telefono stava più in alto di
  quella misura rispetto agli snackbar di Cielo e Avvisi.
- **Il piede di Cielo sul telefono è giusto**: sotto l'ultima riga (l'ingresso alla guida) ci
  sono i 16 dp della pagina e gli 8 della riga, 24, e la pagina non legge la barra di sistema.
  Lo stesso per Avvisi, dal codice e dal test.
- **Trovato misurando: su una finestra larga è il contrario.** Accanto al rail la pagina arriva
  al piede della finestra, e Cielo e Avvisi non tenevano niente per la barra di sistema:
  l'ultima riga ci finiva sotto (48 dp con i tre tasti). Oggi lì era già giusto.
- [x] **Una regola sola, detta dalla shell** (`LocalPageFoot`, `pageFoot(rail)` in `NavRail.kt`,
  data da `MainScreens` ai tre tab): sotto l'ultima riga di una pagina e sotto il suo snackbar
  c'è l'altezza della barra di sistema accanto al rail, niente sopra la barra in basso. Oggi,
  Cielo e Avvisi la leggono; nessuno dei tre tab legge più da sé la barra di sistema.
- [x] **Test**: `TodayFootTest` (3), `SkyFootTest` (2) e `AlertsFootTest` (1) misurano quel che
  resta sotto l'ultima riga sopra la barra e accanto al rail. In quello di Oggi la barra di
  sistema riceve davvero un'altezza, e la pagina non la conta; in Cielo e Avvisi l'altezza
  data alla vista non arriva alla pagina del test (qualcosa la richiede di nuovo al sistema,
  che in Robolectric risponde zero), e il valore è dato come lo dà la shell.
- **Non verificabile qui**: quanto è alta la barra di sistema su un tablet vero, con i gesti e
  con i tre tasti. La regola usa l'altezza che il sistema dichiara, come fa il rail.
- DESIGN §8 («The page's last line»), CHANGELOG, la casella in «Aperto».
- Tutti i test (domain 529, data 327, sync 34, app 1 284) e `:app:lintDebug` verdi, in
  locale; nessuna immagine del README cambia.

## Il nastro di Cielo indietro: le prime ore della notte erano sereno (committente, 24 nov 2026)

Il committente: «Nell'hero della schermata Cielo ogni tanto quando trascino sulla fascia per
scorrere le ore, quando vado nelle ore indietro mi visualizza cielo sereno anche se le
previsioni sono diverse. Ad esempio come ora a Milano» (alle 19:20), «verifica attentamente e
correggi».

- **La causa**: le ore della notte (`Tonight.hours`, `SkyStateBuilder.nightHours`) erano lette
  solo da `report.hourly`, che comincia all'ora del fetch. Su una notte in corso le prime ore,
  dal crepuscolo all'ora del fetch, non c'erano, e un dito tornato lì non trovava un'ora:
  `betweenHours` dava null, il canvas leggeva `?: 0f`, copertura zero, un campo di stelle sotto
  un coperto. La riga sotto il verdetto non diceva niente delle nuvole (giusto, non le aveva),
  e il nastro stesso disegnava quel tratto senza grigio. Stasera a Milano la notte astronomica
  comincia prima delle 19 (il test lo verifica) e il report delle 19:10 comincia alle 19: il
  tratto dal crepuscolo alle 19 era sereno. «Ogni tanto» perché succede solo a notte in corso e solo nel tratto
  prima del fetch.
- **Il dato c'era**: dal 23 nov 2026 il report tiene le ore di oggi già chiuse
  (`WeatherReport.hoursSoFar`, «Il nastro di Oggi si trascina anche indietro»), che il nastro di
  Oggi percorre all'indietro come stima. Il Cielo non le leggeva.
- [x] **`nightHours` prende anche `hoursSoFar`**: le ore della notte già passate, un'ora per
  riga (dove le due liste si sovrapponessero vince quella avanti), ognuna segnata
  `NightHour.estimate`. Il canvas, il nastro e la lettura sotto il dito le hanno; l'hero, la
  notte di un'altra data, Esplora la stessa notte.
- [x] **Sono la stima, e lo dicono**, come su Oggi: la riga sotto il verdetto apre con «Stima
  delle 18:40» (la stringa di Oggi, `hero_estimate_at`); in Esplora la riga dell'ora dice
  «Stima: nuvole 95%» (`explore_estimate_cloud`) e la scheda di un oggetto la stessa frase
  al posto del verdetto.
- [x] **Non decidono niente**: il verdetto della notte e il tratto più sereno leggono ancora
  `hourly` soltanto (sono una previsione, come per una notte passata, che non ha verdetto); la
  nuvolosità media sotto una notte senza finestra (`meanCloud`) lascia fuori le ore stimate, e il
  widget della finestra ora legge la stessa funzione invece di una sua copia; in Esplora un'ora
  stimata non ha il verdetto dell'ora.
- **Il resto del buco, dopo mezzanotte**: `hoursSoFar` è di oggi (`WeatherRecency.trim` toglie
  quelle di ieri, e la risposta di Open-Meteo comincia alla mezzanotte del luogo), quindi alle
  01:00 le ore della sera prima non ci sono più dopo il primo fetch. Per quelle ore non c'è
  niente di onesto da disegnare: il canvas resta senza nuvole come prima, ma **la riga sotto il
  dito dice «disegnato senza nuvole»** (`sky_scrub_no_clouds`), la regola che Esplora ha già
  per un'ora che la previsione non raggiunge (DESIGN §8.8b, 16.7). Non tenere il dito fuori da
  quel tratto: il nastro resta dal crepuscolo all'alba sui due schermi, e il silenzio sul tratto
  era la bugia, non il tratto.
- **Non fatto, e perché**: chiedere a Open-Meteo `past_days=1` coprirebbe anche la sera prima
  dopo mezzanotte senza costo in chiamate (8 giorni restano sotto le due settimane), ma sposta
  l'inizio di ogni serie oraria e giornaliera della risposta, il mapper, i testimoni e la
  sonda: un cambiamento del livello dati per sei ore di nastro dopo mezzanotte, da decidere a
  parte se il committente lo vuole.
- **Test**: `TonightNightTest` (le ore della notte con quelle passate, la stima, la media senza
  di loro) e `SkyStateBuilderTest` (tre: la sera di Milano del 24 nov alle 19:20 con il
  crepuscolo coperto e stimato; il verdetto, il tratto più sereno e la media uguali con o senza
  le ore passate; dopo mezzanotte le ore della sera non inventate).
- La guida (IT/EN, Stanotte ed Esplora), DESIGN §8.8b, il CHANGELOG, la casella in «Aperto».
- Tutti i test (domain 529, data 327, sync 34, app 1 288) e `:app:lintDebug` verdi, nel
  container. Nessuna immagine del README cambia: sono disegnate la mattina, a notte non ancora
  cominciata, e la notte di Esplora è il suo mezzo, tutto ore avanti.

## La review di controllo del nastro di Cielo indietro (committente, 24 nov 2026)

Il committente: «fai una review di controllo dell'implementazione fatta in questa sezione».
Riletto il percorso intero (`nightHours`, il canvas, il nastro, la riga sotto il dito, Esplora
e la sua scheda, il widget della finestra, chi altro legge `Tonight.hours`) contro il report
come Cielo lo riceve: `ReportKeeper` lo dà **non tagliato** e ricostruisce la pagina a ogni
minuto. Due cose da correggere e un test che passava per il motivo sbagliato.

- [x] **«Stima» seguiva la provenienza, non l'orologio.** Era stima solo un'ora di
  `hoursSoFar`. Con un report che il telefono non ha potuto aggiornare (offline, un refresh
  fallito) le ore già passate stanno ancora in `hourly`: sotto il dito dicevano «19:30 · nuvole
  95%» senza «Stima», e in Esplora avevano il verdetto dell'ora, mentre Oggi, che taglia il
  report sull'orologio (`WeatherRecency.trim`), alla stessa ora dice «Stima delle 19:00».
  Corretto: `nightHours` riceve `now` e un'ora di `hourly` finita entro `now` è stima anche lei.
  La pagina si ricostruisce a ogni minuto (il tick del `ReportKeeper`), quindi la parola cambia
  entro il minuto in cui l'ora finisce. La media delle nuvole sotto una notte senza finestra
  lascia fuori anche quelle; il verdetto della notte resta com'era (legge `hourly`, e su un report
  oltre la soglia di vecchiaia si rifiuta già).
- [x] **La scheda di Esplora perdeva l'ora.** Su un'ora stimata la scheda di un oggetto metteva
  «Stima: nuvole 12%» al posto del verdetto, il cui chip diceva anche l'ora («Ottimo, nuvole 12%
  alle 21:35»); la scheda prende il posto del pannello con l'orario, e l'ora non era scritta da
  nessuna parte. Ora la scheda dice «Stima delle 21:35 · nuvole 12%», come la riga dell'hero.
- [x] **Il test della riga di Saturno in Esplora** (`SkyExploreScreenTest`, «a row takes the sky
  to the thing's hour…») si aspettava il verdetto alle 21:35 con la pagina alle 23:00: passava
  perché il report del test è di mezzogiorno e quell'ora stava in `hourly`. Nell'app, con un
  report fresco, le 21:35 sono già una stima, e prima di questa sezione erano sereno senza
  nuvole. Il test ora chiede la riga della stima con la sua ora, e che il verdetto non ci sia.
- **Verificato e giusto**: `hoursSoFar` e `hourly` sono disgiunti per costruzione (il mapper
  taglia all'indice dell'ora in corso) e la fusione li tiene in ordine comunque; un report di
  prima del 23 nov non ha `hoursSoFar` e la notte resta com'era; TalkBack legge la stessa riga
  («Stima delle …» compreso); il nastro grigia il tratto passato al 60% come il resto; la pioggia,
  la neve, la nebbia e il temporale di un'ora stimata cadono sul canvas come su Oggi; le immagini
  del README restano quelle (mattina, notte non cominciata).
- **Lasciato com'è**: «Stima delle 0:40» dopo mezzanotte è la stringa di Oggi, che ha la stessa
  forma per le sue ore dalla mezzanotte; se va cambiata, va cambiata per tutte e due.
- **Test**: `TonightNightTest` (le ore di un report non aggiornato stimate dall'orologio),
  `SkyStateBuilderTest` (nuovo: il report delle 19:10 letto alle 21:20, le 19 e le 20 stima, le
  21 no), `SkyExploreScreenTest` (la riga di Saturno). DESIGN §8.8b (una riga).
- Tutti i test (domain 529, data 327, sync 34, app 1 289) e `:app:lintDebug` verdi, nel
  container.

## «Stanotte» è stanotte: l'hero del Cielo resta sulla notte di fuori (committente, 27 nov 2026)

Il committente, venerdì 27 nov 2026 alle 20:20: l'hero del Cielo diceva «Stanotte, sabato 28
novembre». Era la notte dopo. A Milano, tre giorni dopo la luna piena, la finestra di buio
della sera (la notte astronomica meno la luna) andava dalle 18:29 alle 19:33, misurata con
`SkyScheduler.darkNight`; l'hero prendeva la notte da `SkyUpcoming`, che fa passare ogni momento
finito al successivo, e alle 20:20 la finestra era finita: data, cielo e verdetto erano quelli
del 28 (18:28–20:56), sotto la parola della notte di fuori. Succedeva ogni sera dopo la luna
piena, dal sorgere della luna a mezzanotte, e dopo mezzanotte fino all'alba.

- [x] **La notte dell'hero si sceglie sulla notte astronomica**, dal crepuscolo all'alba, non
  sulla sua finestra (`SkyStateBuilder.tonight`): quella di ieri finché la sua alba non è
  passata, quella di oggi altrimenti. Una notte senza crepuscolo (notte bianca, notte polare)
  non copre nulla, e resta la risposta di oggi con la sua ragione, come prima. Cambia il KDoc
  di `tonight` che chiedeva all'hero e alla riga della finestra di dire la stessa notte: la riga
  della finestra seguita continua a passare a domani (risponde «quando è la prossima»), l'hero
  dice «com'è stanotte». Il widget della finestra legge lo stesso `Tonight`.
- [x] **Una finestra finita in una notte in corso non ha verdetto** (`Tonight.windowPassed`):
  sarebbe un giudizio su ore passate, come per una notte finita. Al suo posto «Il buio è finito»
  (bianco, senza segno, come le notti senza finestra), sotto le nuvole medie delle ore che
  restano (`meanCloud`, che non legge le stime), poi «Buio dalle 18:29 alle 19:33» e «La luna è
  sorta alle 19:33», con la sua percentuale. Il nastro resta, e il dito ci scorre come prima. La barra
  dice la stessa parola, semplice; il widget della finestra «Buio finito · luna … · nuvole …» e non «Chiaro di luna tutta la notte» di una notte la cui prima ora era buia.
- **Lasciato com'è**: dove la luna sale e poi tramonta prima dell'alba resta un secondo tratto
  buio, più corto della finestra (che è il più lungo); la pagina non lo annuncia, come già non
  lo disegnava il nastro (`moonUpRanges` tiene la luna su dalla fine della finestra all'alba).
  La frase della luna è al passato e non dice «fino all'alba», così resta vera anche lì.
- **Il meteo delle ore passate sotto il dito** (domanda del committente lo stesso giorno):
  prima di mezzanotte c'è già, come stima, da «Il nastro di Cielo indietro» (24 nov 2026), e
  questa correzione lo rende visibile tutta la sera, perché la notte di fuori ora resta
  sull'hero. Dopo mezzanotte no: la risposta del provider comincia dalla mezzanotte del luogo
  (`hoursSoFar` è di oggi), e le ore della sera prima sono disegnate senza nuvole, e lo dicono
  (lasciato com'era: chiederle vuol dire `past_days=1` nella richiesta). **Deciso con il
  committente lo stesso giorno: resta così.** Dopo mezzanotte conta la notte che resta, che
  c'è tutta; le ore della sera sono passate e sarebbero una stima, e la pagina dice che non le
  ha invece di inventarle. Il costo (il mapper, i giorni, il quarto d'ora, i testimoni della
  nebbia, il peso misurato) non vale sei ore di stima. Si riapre solo se l'uso mostra che
  quelle ore servono, come lavoro a parte con la sua misura.
- Test: `SkyStateBuilderTest` (tre nuovi: Milano 27 nov 2026 alle 20:20, alle 18:50 e il
  mattino dopo, prima e dopo l'alba). La guida (IT/EN, «Stanotte»), DESIGN §8.8b, il CHANGELOG.

## Una finitura per lo sfondo dei widget (committente, 1 dic 2026)

Il committente, per tutta la famiglia, dopo aver provato le finiture sulle card del contapassi:
«le differenze tra le finiture si vedono e mantengono un aspetto premium e pulito. Procedi a
implementare anche nelle altre app della suite». Proposte su un canvas di design il 30 nov 2026
(cinque finiture, tre tenute), riviste dopo la prima prova sul telefono (la prima Luce e la prima
Aurora non si distinguevano da una card piatta), e fatte qui sulla card di Chiaro, che le altre
app avevano copiato.

- `WidgetFinish` e `widgetGround` in `ui/theme/WidgetFinish.kt`: la finitura calcolata in OKLCH
  dal colore della card, l'inchiostro, quello tenue e quello della freschezza tenuti a 4,6:1 su
  ogni colore dipinto, ogni finitura che sposta la card di almeno 0,06 in OKLab
  (`WidgetFinishTest`, sui sette colori e sulle superfici dei due vestiti). `GroundPainter` in
  `widget/` la dipinge (il fondo a un quarto dei pixel, il filo del Vetro a piena risoluzione).
  `WidgetLook.finish`, salvato per widget (`finish_<id>`), dimenticato con il widget e spostato
  con lui al ripristino (`remap`); una card messa prima resta piatta, e una nuova parte piatta.
- Quel che è solo di Chiaro: **il cielo**. È già una luce sua, il gradiente calcolato per
  quell'ora sotto lo scrim di §3.6: sopra non si dipinge nessuna finitura, e nelle impostazioni
  il gruppo «Finitura» non compare scegliendo il cielo (una scelta che non cambia niente non si
  offre). La scelta resta salvata, come il colore, per quando si torna a una card semplice. «La
  finestra» non ha sfondo né finitura: il suo fondo è il suo disegno.
- Nelle impostazioni del widget un gruppo «Finitura» dopo lo sfondo, quattro riquadri affiancati
  (due sopra due con il testo grande). In inglese Flat, Glow, Glass, Aurora; in italiano Piatta,
  Luce, Vetro, Aurora.
- Guardate le card con le quattro finiture, disegnate come le immagini del README (le
  `RemoteViews` vere, su un colore, su chiaro e su scuro, a una riga e a due), con un test
  temporaneo non committato: Chiaro non ha una galleria dei widget, e le immagini del README
  restano quelle (card piatte; le impostazioni non hanno un'immagine).

DESIGN §2.7; README e CHANGELOG; una casella in «Aperto» per il telefono.

## Le finiture riviste: l'Aurora due luci, il filo in tre pezzi (committente, 1 dic 2026)

Il committente ha chiesto una revisione delle finiture su tutta la famiglia, partendo da Passo:
«una review delle implementazioni fatte sia dal punto di vista del codice (correttezza ed
eventuale presenza di bug) sia dal punto di vista grafico: se le ritieni corrette o se possono
essere migliori e più incisive, sempre mantenendo un design premium e pulito»; poi «sistemi nel
modo migliore anche tutte le minuzie che hai trovato, per mantenere l'app ad un livello premium
e curata in ogni dettaglio. Lo stesso lavoro deve essere fatto per tutte le altre app». Fatta e
provata sul telefono in Passo («ho provato l'apk ed è tutto ok»), è portata qui: il codice delle
finiture è lo stesso, e ogni punto è stato verificato su Chiaro prima di toccarlo.

Nessun bug che fermi un merge. Misurato sulle card di Chiaro disegnate come le riceve un
launcher, pixel per pixel contro la card piatta (OKLab, il contenuto escluso): la Luce 0,06 su
ogni colore, il Vetro 0,04, **l'Aurora 0,033 sul verde, 0,037 sull'ocra, 0,047 sulla
terracotta**, la più debole delle tre dove dovrebbe essere la più vivace, e a 0,05 dalla Luce.
La causa: da arancio a verde il suo secondo angolo era il colore della card reso più profondo,
«più profondo e più pieno» dove l'sRGB non ha un verde o un ocra più pieno da dare; su quelle
card l'Aurora era la Luce con una tinta.

- **L'Aurora, due luci.** Il secondo angolo è il colore della card come luce, più pieno e
  chiaro quanto gli inchiostri permettono (la sorgente della Luce, nell'angolo opposto), e
  un'Aurora non scurisce niente: la profondità è la forma della Luce. Il primo angolo gira più
  lontano (il verde fino a un verde mare-blu, 52°); la terracotta gira verso l'ambra, dove un
  rosso ha spazio prima dell'oliva, invece che verso un rosa che nessuna card calda ha. Ora
  0,042 / 0,048 / 0,051 dalla card piatta e **0,098 / 0,097 / 0,100 dalla Luce** su verde, ocra
  e terracotta. (In Passo la prima prova, con il secondo angolo ancora più profondo, finiva più
  vicina alla Luce di prima: scartata lì.) Blu, azzurro, verde mare, viola e le superfici non
  cambiano; le card piatte e la Luce sono identiche pixel per pixel.
- **Il piede del Vetro sulla card chiara** prende la tinta dello schema (era il grigio della
  superficie, un'ombra: #D8DCE1, ora #CFDCEE).
- **Il filo del Vetro in tre pezzi**: la striscia dipinta a piena larghezza pesava più del
  fondo sotto (circa 275 KB contro 110 KB su una card 4×2, a densità 2,6 e angolo di 28 dp),
  proprio quel che il fondo a un quarto dei pixel evita. La card porta i due capi e una fetta
  del tratto dritto, stirata tra loro: un sesto del peso, lo stesso filo entro un livello di
  alfa. Dove la card si legge da destra a sinistra (la lingua del telefono, o dell'app) una
  riga parte da destra e metterebbe ogni capo nell'angolo dell'altro, girato al contrario
  (visto così in una card composta in arabo, prima che arrivasse a un telefono): lì la card
  porta la striscia intera, che è uguale dai due lati.
- **Una sola immagine a ogni opacità.** La finitura era calcolata per gli inchiostri con cui la
  card scriveva, e una card trasparente non ne vincolava nessuno: a 49% la luce della Luce
  saltava sotto il dito e non era più quella del suo riquadro. Ora è calcolata per gli
  inchiostri del fondo a piena solidità, a qualunque opacità, che la assottiglia soltanto. A
  opacità zero non c'è finitura (si spedivano bitmap vuoti a ogni ridisegno). Il cielo resta
  senza, come prima.
- **Un inchiostro sotto la soglia** ha diritto a quel che gli dà la card piatta (`Shades`): uno
  solo liberava ogni colore da tutti e tre. Nessun vestito ha una card così; uno schema preso
  dallo sfondo può averla.
- **I riquadri nelle impostazioni**: quattro su una riga da un telefono di 360 dp (un riquadro
  tiene 64 dp al testo normale; erano 72, e a 360 dp ne mancavano due), due sopra due con il
  testo più grande. Qui gli schemi erano già ricordati, quindi i quattro non si ridipingevano a
  ogni composizione come in Passo; ora hanno comunque per chiave quel che dipingono.
- **Test**: `GroundPainterTest`, sul bitmap dipinto (ogni finitura a 0,03 in media dalla card
  piatta e da ciascuna delle altre; Luce e Aurora a 0,06 su un colore; una sola immagine a ogni
  opacità; niente sul cielo; i pezzi del filo contro la striscia intera, e il loro peso);
  `WidgetFinishTest` (l'Aurora non scurisce un colore e non gira nessuna tinta all'oliva,
  qualunque colore; il piede del Vetro; l'inchiostro sotto soglia); `WidgetConfigChoicesTest`
  (ogni finitura offerta, una riga da 360 dp); in `testDebug` `WidgetFinishCardsTest` (il filo
  nei due angoli, anche con la card da destra a sinistra, e le card con ogni finitura
  disegnate in `app/build/widget-finishes` da guardare: il test temporaneo della sezione
  sopra, ora nel repo) e `WidgetFinishSectionTest` (un riquadro scelto e tenuto, una riga a
  360 dp, due sopra due al doppio del testo). Lo 0,06 di `WidgetFinishTest` è detto per quel
  che è: dove arriva la tavolozza, un colore che può stare in un angolo solo.
- Le immagini del README non cambiano: le card lì hanno il cielo o sono piatte, e le
  impostazioni di un widget non hanno un'immagine.

DESIGN §2.7; la casella in «Aperto» aggiornata, non spuntata.

## Le finiture provate sul telefono (committente, 1 dic 2026)

L'APK del commit `e629038c` (PR #194). Il committente, dopo la stessa revisione provata in Passo
e portata sulle altre app della famiglia: «Ho fatto tutte le prove indicate per tutte le app.
Puoi chiudere tutti i punti dei test sul telefono». Le prove indicate per Chiaro erano quelle
della casella (ogni finitura su «A colpo d'occhio» e su «In parole», il filo del Vetro lungo
l'angolo del launcher, i quattro riquadri, il gruppo che sparisce scegliendo il cielo), le
quattro della revisione (l'Aurora su verde, terracotta e ocra, distinta dalla Luce; il filo
senza giunture dove i tre pezzi si incontrano; una card sotto il 50% di opacità; i riquadri su
una riga) e una sua: l'icona del sole, ambra, su una card terracotta con l'Aurora. La casella in
«Aperto» è spuntata.

Il piano non si archivia. Il committente ha chiesto anche di archiviare i piani oltre la soglia,
su una mia segnalazione che questo lo fosse. La segnalazione era sbagliata: contava le 1 220
righe dell'intero file contro le ~1 000 che «Come è fatto» fissa per il solo registro, che con
questa voce ne ha circa 750. Non si archivia niente, e al committente è stato detto.

## La CI passa dal mirror di Google (committente, 1 dic 2026)

Il committente, dopo due giri di CI della famiglia fermati lo stesso giorno dal 429 di Maven
Central prima che partisse un test (l'immagine Android di Robolectric su un'app, un jar di
Robolectric su un'altra): «fai quelle modifiche così chiudiamo quel fastidioso problema alla
radice. Fallo per tutti i repo».

- **Ogni giro di Gradle chiede prima al mirror di Google di Maven Central.**
  `tools/maven-mirror.init.gradle.kts`, scritto per le macchine dove Maven Central risponde 429,
  è copiato nella cartella `init.d` di Gradle da un passo di `android-ci.yml`, di `release.yml`
  e di `readme-screenshots.yml`: nessun comando può dimenticarlo. Provato qui prima del push,
  con la configuration cache accesa: `:core:domain:test` con le dipendenze rilette ha fatto 342
  richieste al mirror e nessuna a `repo.maven.apache.org`.
- **I trigger non cambiano.** Nelle altre app un ramo con una pull request girava due volte a
  ogni push; qui il workflow parte solo su `push` e girava già una volta.

Il push di questa modifica fa partire anche `readme-screenshots.yml`, che parte quando cambia
il suo stesso file: disegna le immagini e le carica come artefatto, non committa niente.
CLAUDE.md dice del mirror.

## I widget seguono le loro impostazioni (committente, 1 dic 2026)

Il committente, dei widget di tutta la famiglia: «quando modifico un widget, nelle dimensioni o
nelle impostazioni (colore, opacità, finitura), uscendo poi con "Fatto" o con back, non sempre
aggiorna il widget subito. Spesso devo aspettare molti secondi o magari il risveglio dallo
stand-by. Il codice corrente di ridisegno è corretto o no?». Letto prima in Passo, sul sorgente
di Glance 1.2.0, corretto lì e provato dal committente su un Samsung S24 Ultra con One UI 9.5
(«il ridisegno non è istantaneo ma comunque meglio di prima»); poi «replica la correzione sulle
altre quattro app», dopo una rilettura della prima che ha messo a posto due cose. Qui arriva la
forma riletta.

### Cosa è cambiato

- **Salvare e ridipingere è lavoro del processo.** Giravano nello scope della schermata, che
  finisce con la schermata: una scelta seguita subito da «Fatto» o da back poteva essere salvata
  e mai ridipinta, o nemmeno salvata. In Chiaro le scelte sono due, l'aspetto e il luogo del
  widget, e tutte e due passano ora da `SettingsWork` (`ChiaroWidgets.applyFromSettings`): i
  salvataggi uno alla volta, nell'ordine in cui sono chiesti; il ridisegno segue il suo
  salvataggio, fuori dal thread principale, e nessun salvataggio aspetta un ridisegno.
- **Il widget si assesta quando la schermata si chiude.** Niente lo ridipingeva in quel momento,
  e una richiesta persa lo lasciava com'era finché qualcos'altro non lo ridipingeva. Ora è
  ridipinto una volta in più a `onPause` («Fatto», back, il gesto home), dopo ogni salvataggio
  ancora in corso, se la visita ha cambiato qualcosa.

### Decisioni e deviazioni

- `ConfigContent` dice di ogni scelta a chi la ospita (`onChanged`): è l'activity a sapere
  quando si esce.
- Non raggiunto, e detto al committente: il secondo o i pochi che una sessione nuova di Glance
  impiega a disegnare, e il ridimensionamento, che è lavoro di Glance. Un ridisegno fallito
  continua a non dire niente: niente log per ora, parola del committente.

### Come è stato verificato

`SettingsWorkTest`, cinque casi: la scelta fatta mentre la schermata si chiude, l'ordine dei
salvataggi, il salvataggio che non aspetta un ridisegno, il ridisegno di chiusura dopo ogni
salvataggio, un salvataggio che fallisce. I comandi della CI: `./gradlew test
:app:testDebugUnitTest`, `:app:lintDebug`, `:app:assembleDebug`. Una casella in «Aperto» per il
telefono; `CHANGELOG.md`.

## I widget che seguono le impostazioni, provati sul telefono (committente, 1 dic 2026)

L'APK del commit `bf8eb03a` (PR #194). Il committente, di tutta la famiglia: «Tranne Saldo
tutto provato», e «chiudi i punti aperti delle prove di tutte le app (a parte Saldo)». Le prove
indicate per Chiaro: una scelta e subito «Fatto»; una scelta e subito back; l'opacità
trascinata e poi il gesto home; un luogo cambiato; più scelte di fila, e ogni volta sulla home
il widget mostrato dalle impostazioni. In Passo, dello stesso lavoro, aveva detto «il ridisegno
non è istantaneo ma comunque meglio di prima»: quel che resta è il tempo che una sessione di
Glance impiega a disegnare. La casella in «Aperto» è spuntata.

## Il parabrezza no, la brina sì: la Fase 19 (committente, 1 dic 2026)

Il committente ha chiesto di valutare, per fattibilità e per valore, un widget nuovo: la vista dal
parabrezza dell'auto, col vetro ghiacciato, bagnato o asciutto secondo il meteo, le montagne
all'orizzonte, il cielo e la visibilità di adesso, e sopra, a scelta, località, condizione, frase
del giorno, minima e massima, allerte ufficiali. Le tavole della valutazione (il verdetto, i
quattro parabrezza disegnati, la controproposta) sono un canvas del committente su claude.ai:
https://claude.ai/artifact/GXhZP9pkzHrLsmeE5ep3dt.

### La valutazione

- **Il widget è rumore.** Il cielo, le nuvole, la pioggia, la neve, la nebbia, la località, la
  frase e l'allerta li ha già «La finestra»; minima e massima stanno su «A colpo d'occhio» e «In
  parole». Il parabrezza è la finestra con una cornice sopra, e il 13 ott 2026 i widget sono scesi
  da cinque a tre proprio perché due erano un altro a un'altra misura. La cornice (tetto, montanti,
  cruscotto, specchietto) copre oltre un terzo di una 4×2 per dire «auto» e niente sul tempo.
- **Due aggiunte sono contro le regole.** Le montagne sono inventate (un orizzonte vero vuole un
  modello del terreno, una fonte nuova) e coprono la parte bassa del cielo, dove stanno l'alba, il
  tramonto e la luna bassa che la finestra tiene al loro posto per poterli verificare. La
  visibilità come distanza non c'è: quella di `best_match` non è letta, e la foschia da 1 a 5 km è
  sbagliata nel 78% delle ore (STATES §10); resta la nebbia, sì o no, che la finestra disegna già.
- **Il segnale è il vetro.** «Devo grattare il parabrezza domattina?» è una domanda vera d'inverno,
  e l'app la risponde solo con l'aria a 2 m a 0 °C o meno: la frase «Gelo verso le…»
  (`HeadlineEngine`, `FROST_C`), la riga della minima «Gelo: ghiaccio sui vetri al mattino»
  (`WeatherText.nightMeaning`) e l'idea «Ghiaccio domattina». Il vetro però sotto un cielo sereno
  e senza vento si raffredda sotto l'aria e gela anche con +2 o +3 °C; con l'aria secca o col vento
  può restare pulito a −3 °C. Va detto la sera prima, non disegnato la mattina.

### Le decisioni del committente

- **Niente parabrezza.** Vale la controproposta: la brina come stato del mattino, scritto in
  STATES con la sua misura, detto dove la domanda nasce (la frase di Oggi, la notifica della sera,
  l'idea «Ghiaccio domattina», la riga della minima) e mostrato sul bordo del vetro della
  «Finestra», con «Brina dalle …» scritto nell'immagine come «Dietro le nuvole».
- **Le gocce di pioggia sul vetro restano fuori** finché la brina non è fatta.
- **La brina non va sul cielo grande di Oggi**, per ora.
- **Uno switch nelle impostazioni della «Finestra»** per accendere e spegnere la brina sul vetro.
  Proposto **acceso di default** (da confermare al 19.4): è la previsione, come l'avviso ufficiale
  che i widget offrono e tengono acceso, e una brina che il lettore deve andare a cercare è la
  domanda di stamattina detta a chi non l'ha chiesta. «Il tempo dell'ora» e «Dietro le nuvole»
  sono spenti perché cambiano il soggetto della figura; la brina non lo cambia, ci sta sul bordo.
  Se «Dietro le nuvole» la toglie insieme al tempo dell'ora o la lascia, perché sta sul vetro e non
  in cielo, si decide al 19.4.

### Fase 19 — La brina: i passi

Sul ramo `claude/youthful-hypatia-xd344l`. Un passo comincia solo quando quello prima è chiuso,
e **il 19.1 decide se la fase continua**: se nessuna regola batte quella di oggi in Insubria, la
fase si chiude lì e si scrive perché, come la foschia (STATES §10).

- **19.1 La misura.** `tools/measure_frost.py` (sul runner, `Measure frost`) e
  `tools/analyze_frost.py`: la previsione di `best_match` contro il suolo osservato da MeteoSwiss,
  inverno 2025-26 per scegliere e autunno 2026 per controllare; la regola di oggi, la superficie
  del modello, la regola dell'irraggiamento. Solo strumenti e documenti: l'APK è quello di prima.
- **19.2 La regola.** Una sezione nuova in `docs/STATES.md` (soglie, motivo, misura, la fetta dove
  non vale, «il suolo a 0 °C non è ancora il vetro bianco»), il codice in `:core:domain` con i suoi
  test. Uno stato della notte e del mattino, come il temporale possibile: mai l'icona di un'ora. Se
  la regola vince con `soil_temperature_0cm`, la richiesta cresce di 0,1 chiamate e la somma nuova
  si scrive qui.
- **19.3 Le frasi.** La frase di Oggi, la notifica della sera, l'idea «Ghiaccio domattina» e la
  riga della minima leggono lo stato, ciascuna con la sua aritmetica («aria a +1°, sereno, vento
  calmo»); IT ed EN.
- **19.4 Il vetro della finestra.** Uno strato di brina sul bordo in `WindowPainter`, nel disegno
  con lo shader e nel fallback, solo la notte e il mattino in cui la regola lo dice, con la scritta
  nell'immagine; lo switch nelle impostazioni del widget.
- **19.5 La chiusura.** La fase riletta, STATES, DESIGN, VISION §5.9, la guida, il CHANGELOG;
  `widget-window.png` si rigenera solo se la registrazione di Milano ha una notte di brina, perché
  il README non inventa.

### 19.1 — La misura: le fonti e lo strumento

**Le fonti.** I METAR non dicono né la brina né il suolo. Cercate il 1 dic 2026:

- **MeteoSwiss** (Open Government Data, gratuita, senza chiave): la minima oraria dell'aria a 5 cm
  sull'erba (`tre005hn`) in 82 stazioni attive (l'inventario `ogd-smn_meta_datainventory.csv`),
  con la minima a 2 m e la rugiada a 2 m; il Ticino compreso, cioè il bordo della pianura padana.
  **È la fonte della misura.**
- **DWD**, i dati giornalieri: la minima a 5 cm (`TGK`) in 574 stazioni, ma su un giorno da
  mezzanotte a mezzanotte, che taglia la notte in due. Resta una verifica incrociata se la misura
  svizzera non basta. La brina osservata vera e propria (`REIF`, «weather_phenomena») finisce con
  le osservazioni manuali: l'ultima stazione fra le 1 048 dell'archivio chiude nel 2011, e l'unica
  rimasta, Berlino-Dahlem, ha la colonna vuota.
- **Le stazioni stradali** (Digitraffic, Finlandia): scartate, la strada non è il vetro e la
  Finlandia non è la pianura padana.

**Il sondaggio** che ha deciso la fonte, sulle due stazioni ticinesi, gennaio–marzo e
ottobre–novembre 2026, giorni UTC: col suolo a 0 °C o meno Stabio 81 giorni e Magadino 72, con
l'aria a 2 m a 0 °C o meno 38 e 41. La regola di oggi ne vede la metà. Un sondaggio, non la misura.

**Lo strumento** scarica per 27 stazioni in quattro fette (Insubria, altopiano, valli sotto i
700 m, montagna sopra i 1 000 m) le osservazioni orarie e la previsione di `best_match` come
l'app la chiede: l'archivio (il giorno 1) con temperatura e rugiada a 2 m, copertura, vento a 10 m
e la superficie del modello; le corse precedenti (`previous_day1`) senza la superficie, che lì è
nulla. **Peso**: 39 chiamate a stazione, circa 1 050 in tutto. Gira sul runner perché da questo
container Open-Meteo rispondeva «Daily API request limit exceeded»: l'indirizzo è condiviso.

**L'analisi** guarda la notte della frase di Oggi, dalle 18 alle 10 ora locale; due bersagli
(A il suolo gelato, B il suolo gelato con l'aria abbastanza umida da posare ghiaccio, un controllo
di sensibilità); tre regole (R0 l'aria a 0 °C, oggi; R1 la superficie del modello; Rk l'aria meno
k gradi di cielo sereno e calmo, con o senza la condizione sulla rugiada, una griglia scelta
sull'inverno in pianura e nelle valli per l'HSS e letta sull'autunno). I numeri vanno nella
sezione che chiude il passo.

## 19.1 — La misura della brina: i numeri (committente, 1 dic 2026)

Il download è girato sul runner (`Measure frost`, run 46748079778) e ha committato
`tools/measurements/frost-2025-10-01-2026-11-30.json.gz` (2,3 MB): 27 stazioni, osservazioni e
previsioni complete in ogni ora dei due periodi (Vaduz in autunno al 98%), la superficie del
modello compresa. L'analisi è `python tools/analyze_frost.py`.

**Il passo è superato: la Fase 19 continua.** La regola dell'irraggiamento batte quella di oggi
in ogni fetta, in tutti e due i periodi, anche nell'autunno che non ha visto, e anche detta un
giorno prima.

### Le notti viste

Dalle 18 alle 10, ora locale; il suolo è la minima a 5 cm sull'erba, l'aria quella a 2 m.

| Fetta | Inverno 2025-26: notti, suolo ≤ 0, aria ≤ 0 | Autunno 2026: notti, suolo ≤ 0, aria ≤ 0 |
|---|---|---|
| Insubria | 1 055, 379, 193 | 300, 60, 20 |
| Altopiano | 2 531, 1 263, 703 | 720, 134, 61 |
| Valli | 1 266, 678, 387 | 358, 84, 35 |
| Montagna | 844, 710, 623 | 240, 156, 117 |

In Insubria il suolo gela il doppio delle notti dell'aria d'inverno, il triplo d'autunno.

### Le regole

Bersaglio A (il suolo gelato), HSS, e fra parentesi POD / FAR; il giorno 1 è l'archivio, «prima»
la corsa di un giorno prima. Rk è la scelta della griglia: in qualche ora della notte
`t2 − 6 × (1 − copertura/100) ≤ 0` col vento a 10 km/h o meno.

| Fetta, periodo | R0, oggi | R1, superficie del modello | Rk | R0 prima | Rk prima |
|---|---|---|---|---|---|
| Insubria, inverno | 0,29 (0,24 / 0,00) | 0,49 (0,44 / 0,05) | **0,62** (0,76 / 0,25) | 0,18 | **0,57** |
| Insubria, autunno | 0,17 (0,12 / 0,00) | 0,44 (0,35 / 0,09) | **0,60** (0,67 / 0,31) | 0,08 | **0,58** |
| Pianura e valli, inverno | 0,38 (0,38 / 0,03) | 0,47 (0,49 / 0,05) | **0,65** (0,77 / 0,15) | 0,34 | **0,61** |
| Pianura e valli, autunno | 0,36 (0,27 / 0,01) | 0,45 (0,35 / 0,05) | **0,61** (0,65 / 0,27) | 0,31 | **0,58** |
| Montagna, inverno | 0,50 (0,76 / 0,00) | 0,30 (0,65 / 0,04) | **0,67** (0,95 / 0,05) | 0,50 | **0,66** |
| Montagna, autunno | 0,46 (0,56 / 0,02) | 0,42 (0,58 / 0,08) | **0,68** (0,91 / 0,12) | 0,46 | **0,71** |

Oggi l'app vede in Insubria una notte di suolo gelato su quattro, d'autunno una su otto, e quando
la dice non sbaglia mai: un'aria a 0 °C gela quasi sempre anche il suolo. Rk le
contiene tutte (sottrae, non aggiunge) e ne vede tre su quattro; il prezzo è una notte detta su
quattro, d'autunno su tre, in cui il suolo resta sopra lo zero.

**La curva di k** (pianura e valli, giorno 1, HSS sull'inverno → sull'autunno): 0 → 0,38 / 0,36;
2 → 0,47 / 0,46; 4 → 0,61 / 0,56; **5 → 0,64 / 0,63; 6 → 0,65 / 0,61**; 8 → 0,62 / 0,60;
10 → 0,59 / 0,52. Un altipiano fra 5 e 6, dentro la griglia.

**Bersaglio B** (il suolo gelato con la rugiada a non più di 1 °C sotto il suolo): lo stesso
ordine, in pianura e valli Rk 0,61 contro R0 0,34 d'inverno e 0,58 contro 0,33 d'autunno.
**Dove non vale**: in montagna d'inverno, sul bersaglio B, Rk 0,39 contro R0 0,40. Lassù l'aria
secca lascia il suolo gelato senza brina, e Rk la dice troppo spesso (bias 1,23).

### Decisioni e deviazioni

- **La griglia allargata dopo la prima corsa.** La prima griglia arrivava a k = 6 e sceglieva 6, il
  suo bordo: un massimo sul bordo non è una scelta. Allargata fino a 10, e col vento a 12 km/h
  (la calma che legge la nebbia, `FOG_CALM_KPH`): il massimo resta dentro, fra 5 e 6.
- **Restano al 19.2, con i numeri qui sopra:**
  - **k = 5 o k = 6.** Si equivalgono (0,64 / 0,63 contro 0,65 / 0,61). Il 5 dice la brina meno
    volte (bias 0,80 contro 0,90, FAR 0,11 contro 0,15). Ed è il bersaglio a pesare: il vetro di
    un'auto è più caldo dell'erba, e una regola tarata sull'erba lo dice più spesso di quanto
    capiti al vetro.
  - **La soglia del vento.** 10 o 12 km/h guadagnano 0,01 su nessuna soglia: o si riusa la calma
    della nebbia, che ha la sua ragione fisica, o non se ne mette nessuna.
- **Fuori, per misura:**
  - la condizione sulla rugiada, che non entra mai fra le migliori;
  - la superficie del modello (R1), che fa peggio di Rk e costerebbe 0,1 chiamate.

  La regola legge temperatura, copertura e vento, che l'app già chiede: **peso invariato**.
- **Detta la sera prima tiene:** un giorno prima Rk perde 0,02–0,05, R0 di più.
- **Non misurato**: il vetro stesso. Il bersaglio è il suolo, e la sezione di STATES lo dirà.

### Come è stato verificato

`python tools/analyze_frost.py` sul file del runner; lo strumento di download provato prima qui
sulle sole osservazioni (`--observations-only`, Stabio e Davos), e l'analisi su un file finto con
le osservazioni al posto delle previsioni, dove la superficie del modello vale 1,00 come deve.
Solo strumenti e documenti: l'APK è quello di prima.

## Le prove sul telefono di fine novembre, chiuse (committente, 1 dic 2026)

Il committente: «i 6 punti in planning prima di 19.1 se sono verifiche sul telefono sono state
già fatte». Le sei caselle aperte in «Aperto» prima di quelle della Fase 19 sono tutte prove sul
telefono o dal vivo, e sono spuntate:

- il nastro di Oggi trascinato indietro;
- il sole e la luna dell'hero;
- il piede di Oggi;
- il piede delle tre pagine sul tablet;
- il nastro di Cielo trascinato indietro;
- il cielo dei tre modelli nella nebbia.

**Una deviazione.** La casella del cielo dei tre modelli chiedeva anche «un giorno d'estate di
cumuli e di sole». Da quando è stata aperta (23 nov 2026) un giorno d'estate non è capitato, per
cui quella metà non può essere stata provata. Resta aperta in una casella sua, che aspetta
l'estate 2027, come le altre prove d'estate di «Aperto».

## 19.2 — La regola della brina (committente, 1–2 dic 2026)

**Fatta, con k = 6.** `MorningFrost` in `:core:domain`: una notte, dalle 18 della sera prima
alle 10, gela il suolo quando in qualche ora l'aria a 2 m meno 6 °C di cielo sereno e calmo è a
0 °C o meno, `t − 6 × (1 − copertura/100) × calma ≤ 0`, calma col vento a 12 km/h o meno (la
calma della nebbia), la copertura quella dell'ora come l'app la ha. Una frase sulla notte, mai
uno stato: nessuna icona, nessuna parola d'ora, niente «Maltempo». STATES §2, §6, §10 e §11
(«The morning's frost»); `MorningFrostTest`, 13 casi.

### Cosa è cambiato rispetto al 19.1

- **La misura rifatta sulla copertura che l'app legge.** Il 19.1 aveva misurato con la copertura
  del solo `best_match`, ma dal 22 nov 2026 la copertura di un'ora nell'app è la media di
  `best_match`, IFS e UKMO (STATES, regola 6). Una regola misurata su un dato che non legge non è
  la regola che gira. Lo strumento completa il file che c'è con le coperture dei due testimoni,
  archivio e un giorno prima, senza riscaricare il resto (circa 1 050 chiamate, sul runner), e
  l'analisi legge la media di default (`--cloud best` per la vecchia).
- **Sulla media k = 5 cede d'autunno.** D'inverno in pianura e valli 5, 6 e 7 si equivalgono
  (Heidke 0,64); d'autunno, che la regola non ha visto, in Insubria 5 fa 0,48, 6 fa 0,54, 7 fa
  0,62. La media di tre modelli è raramente un cielo senza nuvole, e una notte serena vi si legge
  un po' più grigia. **Il committente ha scelto 6** (2 dic 2026), che cambia la sua scelta del
  1 dic (k = 5, presa sui numeri di `best_match`): uguale o migliore di 5 ovunque tranne la
  montagna d'inverno (0,71 contro 0,73), e ancora sotto la frequenza del suolo (bias 0,86 in
  pianura e valli d'inverno), dove 7 la dice tante volte quante gela il suolo.
- **I numeri della regola** (bersaglio A, giorno 1): Insubria 0,29 → 0,60 d'inverno e
  0,17 → 0,54 d'autunno, la sera prima 0,57 e 0,55; altopiano 0,46 → 0,68 e 0,50 → 0,74; valli
  0,25 → 0,58 e 0,25 → 0,56; montagna 0,50 → 0,71 e 0,46 → 0,71. La tabella intera in STATES §11.

### Decisioni e deviazioni

- **Il workflow rifà il push sopra un ramo che si è mosso.** Il codice del 19.2 è stato
  pubblicato mentre il runner scaricava le coperture: il suo push sarebbe stato rifiutato. La
  prima corsa è stata annullata, il workflow ora fa `git pull --rebase` prima del push (la
  misura tocca solo il suo file), e la seconda corsa ha committato.
- **Il codice del 19.3 è stato committato prima che il 19.2 fosse chiuso**, per non lasciare
  lavoro fuori dal ramo mentre la misura girava: la regola valeva con k = 5, e il passaggio a 6
  è un commit dopo, con i test che lo dicono.
- **Il peso della richiesta non cambia**: la regola legge temperatura, copertura e vento, già
  chiesti. La superficie del modello, che avrebbe aggiunto 0,1 chiamate, fa peggio della regola.

## 19.3 — Le frasi della brina (committente, 1 dic 2026)

**Una frase per notte** (committente). Dove l'aria gela la frase di Oggi resta «Gelo verso le…,
minima…», com'era; dove resta sopra zero e la notte gela il vetro, «Brina sui vetri dalle…,
minima…» (la prima ora di brina, e l'aria più fredda della notte, che dice perché la notizia è il
vetro), «Brina sui vetri, minima…» quando la brina è già sopra; nei widget «Brina dalle…»; in
testa alle due sintesi come ogni frase. La riga della notte della sintesi della sera dice «Brina:
vetri bianchi al mattino» dove diceva «Notte fredda, cappotto se esci» (sotto zero resta «Gelo:
ghiaccio sui vetri al mattino»). Le regole hanno `next_6h.frost` e `next_12h.frost`: di notte la
regola, di giorno l'aria sola (`MorningFrost.frosty`), con la prima ora come `{trigger.time}`.

### Decisioni e deviazioni

- **«Ghiaccio domattina» legge il vetro**: `next_12h.frost == sì`, messaggio «Vetri bianchi: brina
  o ghiaccio dalle {trigger.time}.». Le regole già fatte dall'idea tengono il loro testo, l'aria a
  0 °C con cui sono state scritte; non combaciano più con l'idea, che si può quindi aggiungere di
  nuovo, e il loro disegno resta la brina per la regola dei disegni (una temperatura che scende
  a zero). Una regola sul vetro ha la brina come disegno.
- **La frase di giorno non parla della notte dopo**: legge la notte in corso o la prossima dalle
  ore che restano (`MorningFrost.ahead`), come il gelo legge da adesso alle 10 di domani.
- **Le immagini del README non cambiano.** La registrazione di Milano (23 nov 2026, 09:30) ha una
  notte di brina sola, quella fra il 28 e il 29 novembre, che nessuna figura legge: la frase alle
  09:30 guarda la notte del 23. Curiosità della stessa notte: la copertura del solo `best_match`
  è al 100% e non gela, quella dei tre modelli è fra il 40 e il 60% e gela, la ragione per cui la
  regola si misura sulla copertura che l'app legge.
- La guida (IT/EN, «La frase») dice «gelo entro domattina o brina sui vetri in una notte serena e
  calma».

### Come è stato verificato

`HeadlineEngineTest` (la notte serena e calma, una frase per notte, la brina già sul vetro),
`NightMeaningTest`, `RunTemplatesTest` (l'idea attraverso il motore), `RuleVariablesTest`,
`AlertNotifierTest` (la sintesi della sera); la suite intera e il lint il 1 dic 2026.

## 19.4 — Il vetro della «Finestra» (committente, 1 dic 2026)

Nelle notti di brina, dalla sera finché la brina se ne va, l'immagine della «Finestra» si fa
bianca dai bordi verso il centro, come un vetro brinato, e in alto a destra c'è scritto «Brina
dalle 03:00», poi «Brina sui vetri»; uno switch suo nelle impostazioni, «Brina sui vetri».
Dipinto sul canvas dell'immagine sopra il cielo, così il cielo dello shader e quello del
fallback hanno lo stesso vetro; la striscia della didascalia resta pulita. DESIGN §3, VISION §5.9,
la guida.

### Decisioni e deviazioni

- **Lo switch è acceso di default** (proposto il 1 dic, confermato dal committente con il via al
  19.2): è la previsione, come l'avviso ufficiale.
- **«Dietro le nuvole» toglie la brina**: il cielo senza il tempo dell'ora è senza quel che quel
  tempo fa al vetro, e le parole della card tengono tutte e due. **Di giorno niente brina**: la
  notte dopo sarebbe un disegno ore avanti rispetto al cielo su cui sta.
- **Il disegno, in tre giri guardati.** Il primo aveva quattro «felci» di cristallo, che si
  leggevano come frecce; il secondo una grana con stelle a sei punte, che si leggevano come neve,
  un altro stato; il terzo una grana di trattini sottili. **Poi il committente: «si vede un po'
  troppo l'ellisse sfumata al centro… dovrebbe sfumare in maniera invisibile».** Il bianco
  partiva con una rampa diritta, e l'occhio disegna il suo angolo come un contorno: ora cresce
  come una potenza (2,5) dal 30% della via, piatto dove comincia, fino al 75% di bianco agli
  angoli; la grana segue la stessa curva al quadrato, così nessun trattino resta solo in mezzo
  al cielo, dove sembrerebbe pioggia. Misurato lungo la riga centrale: +99, 61, 38, 18, 6, 1, 0
  di luminanza dal bordo verso il centro, nessuno scalino.
- **La nota su una pillola del velo del cielo**: l'angolo in cui sta è il più bianco del vetro,
  dove lettere bianche con l'alone non bastano.

### Come è stato verificato

`WindowFrostTest` (Robolectric, grafica nativa): la brina della sera con la sua ora e quella già
sul vetro, accesa di default e assente da spenta, dietro le nuvole e di giorno, l'angolo più
chiaro e la striscia della didascalia identica a quella senza brina; i test della «Finestra» che
c'erano. Le immagini, con lo shader e con il fallback, guardate a ogni giro.

## 19.5 — La chiusura della Fase 19 (committente, 2 dic 2026)

**La Fase 19 è chiusa.** Riletta contro i suoi passi:

- **19.1** la misura: chiusa il 1 dic, superata, poi rifatta nel 19.2 sulla copertura vera;
- **19.2** la regola: k = 6 per scelta del committente sulla misura rifatta;
- **19.3** le frasi: una per notte, con l'idea «Ghiaccio domattina» che legge il vetro;
- **19.4** il vetro della «Finestra»: lo switch acceso di default, il bianco senza contorno.

I documenti: STATES (§2, §6, §7, §10, §11, la storia), DESIGN (la frase, la riga della notte,
l'idea, il vetro), VISION (le idee, §5.9 con la proposta del parabrezza lasciata fuori), la guida
(IT/EN), il CHANGELOG (`[Unreleased]`), il README (la frase di Oggi, la «Finestra», il dato
controllato anche contro il suolo). Le immagini del README non cambiano (19.3). Resta una prova dal
vivo in «Aperto», d'inverno, sul telefono.

Il registro dal 23 nov 2026 aveva passato le 1 000 righe: è l'archivio 18
(`docs/planning/18-novembre-23-dicembre-2.md`), e «Aperto» è stato riletto.
