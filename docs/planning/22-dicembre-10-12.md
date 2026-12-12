# PLANNING, archivio 22: 10-12 dicembre 2026: l'ambiente di compilazione al livello del giorno, le icone di Chiaro, «A colpo d'occhio» di una riga, e «Gelo stamattina»

> Congelato il 12 dic 2026: un periodo chiuso del registro, spostato qui da `PLANNING.md`
> senza cambiarne una riga. Non si modifica. Il piano vivo è [`PLANNING.md`](../../PLANNING.md);
> l'indice di tutti i titoli è [`README.md`](README.md). Qui stanno, dopo l'archivio 21: la CI
> che cade e passa al rilancio; l'ambiente di compilazione portato al livello del giorno (Gradle,
> AGP 9 e Kotlin, poi le librerie, Robolectric e targetSdk 37), il controllo del codice che lo
> segue, WorkManager 2.12, OkHttp 5 e Retrofit 3, i test di Compose sulle regole v2 e il campo dei
> segnaposto; le prove sul telefono dopo il controllo e i test sull'immagine di Android 17;
> Material 3 1.5 con le righe, i fogli a metà e lo scorrimento; le icone di Chiaro, dalla prova
> sulle 28 condizioni alla famiglia intera, la famiglia di prima che esce dal repo e la revisione
> delle dimensioni; il cielo che resta fermo mentre la pagina scorre, i segni della famiglia nella
> griglia dei dettagli e il sole dell'icona dell'app; «A colpo d'occhio» di una riga; e «Gelo
> stamattina», il mattino che gela e non taceva più, con «adesso» letto sul numero dell'hero.

---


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
