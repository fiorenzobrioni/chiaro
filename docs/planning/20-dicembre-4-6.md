# PLANNING, archivio 20: 4-6 dicembre 2026: dopo la Fase 20, i widget e le card dei pericoli rifiniti, i rovesci possibili, e il 21.1 della Fase 21

> Congelato il 6 dic 2026: un periodo chiuso del registro, spostato qui da `PLANNING.md`
> senza cambiarne una riga. Non si modifica. Il piano vivo è [`PLANNING.md`](../../PLANNING.md);
> l'indice di tutti i titoli è [`README.md`](README.md). Qui stanno, dopo la chiusura della Fase 20:
> l'archivio di MeteoAlarm dietro un accesso e i livelli dell'Aeronautica così come sono, senza la
> misura del 20.5; le prove vecchie della Fase 20 segnate fatte; la riga dell'Aeronautica persa al
> rientro su Oggi; il cielo dei widget più vivo, un solo bianco, la Finitura «Vetro» della
> «Finestra» e i nomi sul cielo in bianco pieno; l'ora di emissione in alto e sulle due card dei
> pericoli, diventate una famiglia sola; la riga della settimana che segue gli stati («15 mm,
> giornata bagnata» sotto un giorno asciutto); i testimoni scritti su un altro offset; i rovesci
> possibili con il loro disegno, e il quarto d'ora dell'hero lasciato com'è; le notifiche che
> vanno a capo dove le frasi si separano; e il **21.1** della Fase 21, «La giornata»: il conto
> delle righe della card e la misura della frase di oggi, con le proposte che aspettano il
> committente.

---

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

## I testimoni scritti su un altro offset non votano (committente, 5 dic 2026)

Il committente ha fatto leggere una proposta esterna di motore a più modelli (tre documenti, non
committati), da zero e senza le regole del repo. Della proposta **non si tiene niente** (decisione
sua, lo stesso giorno), e la valutazione non si annota, come questo file chiede. Ne resta un
difetto trovato nell'app mentre si verificava l'ora legale.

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

## I rovesci possibili, e il quarto d'ora dell'hero lasciato com'è (committente, 6 dic 2026)

Il committente ha ripreso i due segnali messi in «Da decidere» il giorno prima (l'ora bagnata
sbagliata sette volte su dieci al Sud, il quarto d'ora dell'hero che prende meno pioggia dell'ora
nella pianura padana): «spiegami meglio e dimmi se si possono sistemare in modo corretto, non solo
tamponare». Poi: «parti con la correzione del quarto d'ora sotto 0,4 mm; vorrei fare anche il
primo, i rovesci, mi sembra coerente con il resto dell'app. Riverifica bene prima di implementare».
Nessun download e nessuna misura nuova (sua indicazione del 5 dic): i file già scaricati il 5 dic
e i tre archivi `hazards-*` del repo.

### Il quarto d'ora sotto 0,4 mm: non fatto, perché la verifica non lo regge

- **La proposta.** I quarti di ICON-D2 sono arrotondati a 0,1 mm e sommati danno l'ora: sotto
  0,4 mm un quarto non ha posto per una forma, e l'hero avrebbe letto l'ora come dove i quattro
  quarti sono uguali (`cutInFour`). Contro i METAR dei sette aeroporti della pianura padana (12
  maggio – 4 dicembre 2026) alzava le piogge prese dal 51% al 58% e il CSI da 0,43 a 0,46.
- **La verifica.** Il CSI non conta i «no» giusti. Dove l'hero e l'ora non sono d'accordo — un
  quarto asciutto in un'ora bagnata, l'unico caso — la pioggia c'era il 47% delle volte: l'hero
  ha ragione più spesso dell'ora (53%), e sotto 0,4 mm, i casi che la proposta cambiava, il 56%.
  Sotto 0,4 mm il quarto distingue ancora: bagnato vede pioggia il 58% delle volte, asciutto il
  44%. L'accuratezza è la stessa (0,964 l'hero, 0,963 con la proposta), l'HSS preferisce l'ora:
  i punteggi non sono d'accordo fra loro, e la regola avrebbe scambiato casi giusti con un CSI
  migliore. **L'hero tiene il suo quarto.** Il 49% contro il 61% del 5 dic era vero e non era un
  difetto: meno piogge prese e meno piogge inventate.
- **Dove è scritto.** STATES §10, «The hero's quarter where it is computed». Il file della
  misura non è nel repo (era quello della misura del 5 dic): è un motivo per non cambiare, non
  una regola.

### I rovesci possibili: fatto

- **La causa del segnale.** L'ora bagnata del Sud non sbaglia perché è il Sud: sbaglia il
  rovescio, ovunque. Divise per la regola dei rovesci dell'app (CAPE ≥ 100, o un episodio di
  una o due ore con CAPE ≥ 10), le ore di rovescio sbagliano l'ora esatta più delle altre in
  ogni zona (estate 2026: pianura padana 52% contro 26%, resto d'Europa 42% contro 23%), e al Sud
  quattro ore bagnate su cinque sono rovesci. Lo stesso rovescio è giusto sul giorno (pioveva
  quel giorno in nove casi su dieci): il modello sa che ci saranno, non quando passano sul punto.
  Parte del 70% era anche il metodo: ogni METAR contro l'ora intera, dove un METAR vede dieci
  minuti; contato per ora, il Sud è al 61%.
- **La verifica.** `tools/analyze_against_metar.py --possible-showers` (nuovo, sui tre archivi
  `hazards-*`), solo Europa e solo le ore con due METAR, perché ogni classe sia vista nello
  stesso modo. Fra i rovesci, quelli **leggeri (sotto 2,5 mm/h) sotto il 60%** vedono pioggia il
  34% delle volte (pianura padana 33%, resto d'Italia 24%, resto d'Europa 44%; inverno 31%,
  estate 32%, ottobre 39%), quanto le ore che la regola 4 chiama «Pioggia possibile» (39%),
  contro il 58% degli altri rovesci e il 55% di una pioggia non rovescio allo stesso 60% sotto 1
  mm. Sotto metà in ogni fetta di almeno cinquanta ore; sopra, su poche: l'ottobre della pianura
  padana (64% di 25) e l'inverno fuori dall'Italia (51% di 43). **I giorni**: quelli che queste
  ore da sole fanno «Rovesci» hanno visto pioggia in 45 su 52 (9 su 10, 14 su 20, 22 su 22), sul
  giorno del luogo. Nessuna soglia nuova: il 60% è quello della regola 4 (`LIKELY_PCT`), il 2,5
  è la pioggia leggera dell'AMS, il rovescio è quello della regola 3 dal 19 nov.
- **La regola** (STATES §3 regola 3, §5, §6, §7, §10, §11 «Possible showers»). Un rovescio
  leggero (80) sotto il 60% è **1080 «Rovesci possibili»** (`WmoCode.SHOWERS_POSSIBLE`,
  `WeatherStateEngine.possibleShower`): una possibilità dell'ora come la regola 4 (`likely`, non
  bagnata, niente «sta piovendo», il disegno della pioggia possibile, `ComposedFalls.rainPossible`,
  senza disegno nuovo) e **un rovescio del giorno** (`WmoCode.ofDay`, `WmoCode.fallsInDay`): il
  giorno conta queste ore come rovesci per l'etichetta (`DayLabel`), le ore della pioggia
  (`FallHours`, la riga di conseguenza), le ore dei millimetri e la quota neve (il mapper,
  `RestOfDay`), e il «secco per N giorni» dell'hero (`HeadlineEngine.calm`). Così un giorno di soli
  rovesci possibili porta «Rovesci» e la sua frase dice «rovesci possibili nel pomeriggio»: il
  rovescio del giorno, la finestra delle ore, che è la proposta del 5 dic. L'hero (il blocco
  corrente) segue la riga, come per il rovescio dal 19 nov. Nella sezione delle prossime due ore un
  quarto misurabile in un'ora di rovesci possibili prende lo stato dell'ora, come per il gelicidio:
  la sezione non mette un'ora precisa a una pioggia che l'ora non sa mettere (su un file non
  tenuto, i quarti bagnati di ICON-D2 dentro quelle ore vedevano pioggia una volta su cinque).
  Senza probabilità il rovescio resta tale; i rovesci di neve non cambiano (mai misurati); 81 e 82
  si dicono come prima. L'ombrello (≥ 70%) e il «Maltempo» non sono toccati: queste ore non ne
  facevano parte.
- **Cosa cambia a schermo.** Le ore di rovescio leggero sotto il 60% nella striscia, nei widget e
  nell'hero dicono «Rovesci possibili» con le gocce chiare; la fascia non le segna come pioggia e
  il cielo disegnato non fa piovere; la frase del giorno aperto le dice possibili, con le parti del
  giorno. Il giorno, i suoi numeri e le sue righe restano quelli di prima. Il peso delle richieste
  non cambia (9,1): nessuna variabile nuova.
- **Il codice tolto.** In `analyze_against_metar.py` le dieci copie del caricatore dei file in
  `main`, una per opzione, sono diventate una sola con la tabella `REPORTS`. Nel codice dell'app
  nessun codice morto trovato nei file toccati.
- **Come è stato verificato.** `WeatherStateEngineTest` (la regola, i suoi confini al 60% e a 2,5,
  senza probabilità, la neve, il presente, `ofDay` e `fallsInDay`), `WmoCodeTest` (la tabella e
  l'id `showers_possible`), `NowcastEngineTest` (nessun quarto bagnato in un'ora di rovesci
  possibili, l'ora dopo come prima), `RestOfDayTest` (il giorno che porta «Rovesci», le sue ore, la
  quota neve e la riga; un'ora sola che non fa il giorno), `WeatherReportMapperTest` (le righe, il
  presente e il giorno di una risposta vera); i test che fissavano un rovescio leggero a 50%
  dicono ora il loro 70–80%; `ConditionIconsTest` e `ComposedFallsTest` portano la 1080 al disegno
  della pioggia possibile. I test di tutti i moduli e il lint passano. Le immagini del README,
  rigenerate, non cambiano: nessuna ora che mostrano cambia stato, e la sola
  differenza uscita (850 pixel di antialiasing nelle due icone del velato di `widgets.png`, la stessa
  icona) non è stata tenuta.
- **Resta aperto, detto in STATES §10.** Due METAR l'ora vedono un rovescio di dieci minuti meno di
  una pioggia di un'ora, e quanto meno nessuno l'ha misurato: la regola poggia sul confronto fra
  classi contate allo stesso modo, non sul 34% da solo. Fuori dall'Europa i METAR sono uno l'ora e
  la regola non è misurata. Un disegno proprio del rovescio possibile (le gocce chiare con il sole)
  è un lavoro dei compositori di icone, se il committente lo vuole.

## Il rovescio possibile ha il suo disegno (committente, 6 dic 2026)

Il committente, letto il resoconto della sezione qui sopra: «Il disegno dell'icona del rovescio è
sempre con il sole? Se un'icona propria dà un tocco più premium all'app fallo. Fai un bel lavoro di
design.» Sì: di giorno il rovescio (80, 81) è il «poco nuvoloso» con tre gocce sotto la nuvola
(`sun-half-cloud-rain-day`), di notte lo stesso con la falce. Il rovescio possibile (1080), nato
qualche ora prima, prendeva invece la pioggia possibile, la nuvola chiusa della pioviggine: accanto
a un'ora di rovescio vero l'ora cambiava cielo, il sole spariva, dove cambiava solo quanto è sicura
la pioggia. Questa sezione cambia il punto «Cosa cambia a schermo» della sezione qui sopra (le gocce
chiare erano quelle della nuvola chiusa) e il suo «Resta aperto» sul disegno, che si chiude qui.

- **Il disegno.** `sun-half-cloud-rain-possible-day/-night`: il rovescio senza la goccia di mezzo
  (restano la prima e la terza, simmetriche sotto la nuvola) e con le due rimaste schiarite. È la
  regola con cui la famiglia disegna già una possibilità (la pioggia possibile è la pioviggine meno
  la goccia di mezzo, più chiara), sul cielo a cui lo stato appartiene: un rovescio del giorno, una
  possibilità dell'ora. Sulla scala del cielo 2 → 1080 → 80 aggiunge una cosa alla volta, le gocce e
  poi la loro certezza. Guardati sul foglio di `tools/icon_filmstrip.py --foglio 32,38,52`, a
  densità 3, nelle quattro facce, di giorno e di notte, accanto al «poco nuvoloso», al rovescio,
  alla pioggia possibile e alla pioggia: a 32 dp due gocce chiare contro tre piene si contano e si
  vedono; l'animazione cade come quella del rovescio, con le gocce che non tornano piene.
- **La chiarezza è una sola.** Le gocce prendono l'alfa della pioggia possibile, letto da
  `compose_falls.py` (`alpha_for`: 0,60 sui fondi chiari, 0,65 sugli scuri, il 3:1 di DESIGN §10),
  e i fotogrammi dell'alfa del gemello animato sono moltiplicati per la stessa funzione, che
  `compose_falls.py` ora espone (`lightened`) invece di tenerla dentro `targets`: due strumenti, una
  regola. Rieseguito, `compose_falls.py` riscrive i suoi 33 file identici.
- **Chi lo disegna.** `compose_sun_cloud.py`, che possiede i rovesci: una ricetta in più con `drop`
  (la goccia tolta, che deve esistere nella sorgente o lo strumento si ferma, perché non ne tolga
  un'altra in silenzio) e `light`. Rieseguito, dei suoi file esistenti cambia solo il commento in
  testa ai sedici dei rovesci di pioggia, «Le gocce sono quelle» al posto di «quelli».
- **L'app.** `ChiaroIcons`: la 1080 prende `ComposedIcons.showersPossibleDay/Night`, non più
  `ComposedFalls.rainPossible`. Il peso dell'APK cresce dei sedici disegni nuovi, come per ogni
  composto.
- **Come è stato verificato.** `ComposedIconsTest` tiene il composto nuovo alla lettera come gli
  altri (il sole, la nuvola, le gocce della sorgente meno quella di mezzo, i colori), e un test
  nuovo tiene la chiarezza delle due gocce, ferme e animate, uguale a quella di `rain-possible`
  nella stessa faccia: alterato a mano un alfa a 0,7, il test è diventato rosso, e lo strumento ha
  riscritto il file. `ConditionIconsTest` porta la 1080 al disegno nuovo di giorno e di notte;
  `ComposedFallsTest` torna ai suoi sei codici. I test di tutti i moduli e il lint passano. Le
  immagini del README non cambiano: nessuna ora che mostrano è un rovescio possibile (rigenerate
  nella sezione qui sopra, con il cambio di stato, erano rimaste uguali).
- **Documenti.** STATES §3 (regola 3) e §8, DESIGN §13.1 (il paragrafo nuovo dopo i rovesci, e la
  pioggia possibile che non nomina più la 1080), CLAUDE.md (quel che `compose_sun_cloud.py`
  possiede), il commento di `shipped_icons.py`, il CHANGELOG. In «Aperto» la prova dal vivo.

## Le notifiche vanno a capo dove le frasi si separano (committente, 6 dic 2026)

Il committente, da uno screenshot del suo Galaxy S24 Ultra (sabato 5 dic, 19:54: la sintesi della
sera a Cavenago di Brianza e il giallo per nebbia dell'Aeronautica, aperti): «si potrebbero
formattare in modo da non avere a capo indesiderati? Senza perdere informazioni. […] Se su
dispositivi più piccoli non si riesce a formattare meglio lascia pure così, ma su telefono come il
mio di prova e su tablet sistema questa cosa.»

### La causa

- **Sotto il grafico** (la sintesi, la pioggia, il maltempo, il caldo, il vento, l'allerta, il
  promemoria del cielo) le righe sono «fatto · conseguenza», e `NotificationFit` sceglie la prima
  forma che sta su una riga, altrimenti la lunga (archivio 06, «Le notifiche: la misura prima di
  spedire, la frase del giorno, il nastro e la scena» e «Le notifiche: ogni riga nella forma che sta
  in una riga», 21 e 22 ott 2026). La lunga la spezzava la vista, dove finiva la larghezza: «Stanotte minima -1° verso le 04:00 · Gelo:» sopra
  «ghiaccio sui vetri al mattino», «Domani alba 07:47, tramonto 16:38 · 1 minuto» sopra «di luce
  in meno di oggi».
- **La notifica dell'Aeronautica** non ha grafico: quel che il pannello mostra è il suo testo lungo,
  che nessuno impaginava. «Nebbia, fino a domani alle 11:00 ·» sopra «Aeronautica Militare», «oggi
  17:00 – domani» sopra «11:00», «lun 7» sopra «11:00», «Servizio Meteorologico dell'Aeronautica»
  sopra «Militare, tramite MeteoAlarm · emesso il 5» sopra «dic 2026, 10:33».
- **Robolectric fa gli stessi a capo** a 384 dp, con le due notifiche ricostruite (una prova non
  salvata, a 360, 384, 411, 600, 800 dp e a 1280 × 800, in italiano e in inglese).
- **La larghezza era giusta.** Sullo screenshot il testo di One UI 8 a 384 dp va da 85 a 354 dp,
  269 dp; la stima (il 92% dei 292 dp del modello di Android) dà 268,6. Il 92% era un'ipotesi
  dichiarata come tale (archivio 06, 21 ott 2026, la prima delle due sezioni qui sopra): ora è
  misurato.
- **Il tablet, trovato dalla stessa prova.** Il grafico è largo quanto la colonna e tiene le sue
  proporzioni: 137 dp di altezza a 600 dp, 192 a 800, 322 a un 1280 in orizzontale. A 800 il
  conto delle righe dava zero, e sotto il grafico non c'era niente; a 600 il corpo passava i
  256 dp e il sistema lo tagliava in fondo, senza puntini. E la larghezza del testo era quella
  del tablet in verticale (708 dp a 800), dove in orizzontale il pannello è diviso e le notifiche
  ne hanno metà.

### Cosa cambia

1. **Una riga che non sta si divide al «·»** (`NotificationFit.stackings`): il fatto sopra la
   sua conseguenza, ogni parte una riga che comincia come una frase («Bollettino delle 15:07»,
   non «bollettino»). L'ordine delle forme è quello delle card (5 dic 2026, «L'ora di emissione
   anche sulla card dell'Aeronautica»): meno righe prima, e a parità di righe la frase intera prima
   di quella breve. Così la forma breve su una riga vince ancora sulla lunga divisa, come deciso
   il 22 ott (archivio 06, la seconda delle due sezioni qui sopra): nel conto delle righe sotto il grafico una riga in più ne toglie una
   dopo. Dove nessuna forma ha tutte le righe su una riga (una frase più lunga di una riga: un
   telefono stretto, un carattere grande) resta la lunga, spezzata dalla vista come prima, divisa
   al «·» solo se non costa righe: la frase lunga comincia la sua riga invece di seguire il
   puntino. Vale per ogni corpo con il grafico. Il testo lungo di quelle notifiche (orologio,
   auto, schermata di blocco) resta com'era, una riga per fatto. Sul S24 la sera diventa
   «Stanotte minima -1° verso le 04:00» / «Gelo: ghiaccio sui vetri al mattino» / «Domani alba
   07:47, tramonto 16:38» / «1 minuto di luce in meno di oggi»: le stesse parole, le stesse quattro
   righe.
2. **La notifica dell'Aeronautica si impagina** (`AwarenessNotifier.bigText`): la riga sopra la
   sua emittente («Nebbia, fino a domani alle 11:00» / «Aeronautica Militare»); le finestre una
   riga ciascuna dove stanno tutte, altrimenti il fenomeno e il livello sopra le sue finestre
   («Nebbia, livello giallo:» / «Oggi 17:00 – domani 11:00» / «Domani 17:00 – lun 7 11:00», una
   testata sola per le finestre di seguito dello stesso fenomeno e livello); la fonte intera, poi
   sopra la sua ora, poi con il nome diviso dove lo consente («Servizio Meteorologico» /
   «dell'Aeronautica Militare, tramite MeteoAlarm» / «Emesso il 5 dic 2026, 10:33»), poi con
   «tramite MeteoAlarm» su una riga sua. Mai dentro un nome, una data o un'ora. Le stringhe nuove:
   `notif_awareness_window_head`, `notif_awareness_source_split` e `_narrow`,
   `notif_awareness_issued`. La riga chiusa non cambia (il sistema le dà una riga e taglia il
   resto), il foglio nemmeno. Il caso dello screenshot: nove righe a vista prima, otto ora con il
   carattere di One UI (una testata sola sopra due finestre), nove con quello di Robolectric, più
   largo, dove la fonte prende quattro righe.
3. **La larghezza di un tablet** (`NotificationFit.textColumnDp`): la più stretta delle due, il
   pannello in verticale e la metà del pannello diviso in orizzontale, con i margini di AOSP
   (`values-sw600dp-port` 48 e 16 per lato, `values-sw720dp-port` 80 e 40, `values-sw600dp-land`
   24 e poi 16 per lato della metà; letti il 6 dic 2026): 492 dp di colonna a 800 × 1280, 356 a
   600 × 960. Una notifica si scrive una volta e si legge in tutte e due le posizioni; sbagliare
   stretti costa una riga divisa che sarebbe stata intera, mai una riga spezzata dentro una frase.
   Il telefono non cambia: la sua colonna è quella in verticale, e in orizzontale non è più
   stretta. Sul tablet la stessa larghezza vale anche per la frase della riga chiusa delle due
   sintesi (`firstThatFits`), che prima si misurava sui 651 dp della verticale e in orizzontale
   poteva finire tagliata dal sistema.
4. **Il grafico si ferma a 95 dp** (`notif_chart_max_height`, `NotificationFit.MaxPictureDp`, il
   massimo dei 65–95 dp di DESIGN §8.17) e sta all'inizio della colonna, sotto il bordo del testo
   (`fitStart` al posto di `fitCenter`). Sul telefono è il grafico di prima, largo quanto la
   colonna; a 800 dp la sintesi della sera passa da nessuna riga a quattro, sotto un grafico alto
   95 dp e largo 350. Il conto delle righe usa la stessa altezza.

### Quel che resta com'era

- **Un telefono stretto, un carattere grande**: una riga senza «·» più lunga di una riga va a capo
  come prima («Domani pioggia dalle 21:00 in poi, fino a» sopra «93%» a 360 dp), e così una
  conseguenza più lunga di una riga, come «Fuori solo la mattina e la sera, acqua spesso» con il
  carattere di Robolectric a 384 (con quello di One UI, più stretto, ci sta). Come ha detto il
  committente.
- **I margini di un tablet di Samsung** non li ho misurati: sono quelli di AOSP, con lo stesso 8%
  in meno. Un'ipotesi, detta come tale: lo screenshot di un tablet la conferma o la corregge.
- **Il telefono in orizzontale**: il grafico si ferma a 95 dp anche lì (prima arrivava a 200), e il
  conto delle righe resta quello della verticale.

### Come è stato verificato

- La prova non salvata qui sopra, prima e dopo, con il testo di ogni riga a vista e le immagini
  dei corpi a 384 e a 800 dp, guardate.
- `NotificationFitTest`: sei test nuovi (la riga divisa al «·», l'ordine delle forme, la frase
  troppo lunga, la maiuscola, la colonna di un tablet, il grafico fermato e le righe che restano).
  `AwarenessNotifierTest` ora con la grafica nativa (quella vecchia non misura il testo): il test
  del 20.3 su una larghezza da tablet, due nuovi a 384 dp (ogni riga su una riga, divisa fra le
  frasi; il caso dello screenshot con una testata sola). `NotificationFitRenderTest`: anche 600 e
  800 dp nel controllo che nessun corpo finisca con i puntini, e un test nuovo: da 384 dp in su nessuna riga a vista
  comincia o finisce con il «·», e una riga con il «·» va a capo solo se dividerla costerebbe
  righe. È lui che ha trovato la riga del caldo, la cui conseguenza da sola è più lunga di una
  riga: da lì il ripiego del punto 1.
- Il README: `notification-summary.png` rigenerata. Il testo è lo stesso (le righe del mattino di
  Milano stanno tutte su una riga), il grafico si sposta di una frazione di pixel (`fitStart`):
  diverso nei pixel, non a occhio.
- I test di tutti i moduli (`test :app:testDebugUnitTest`) e il lint passano: 0 errori, nessun avviso nuovo (il `ContentDescription` delle due immagini di `notification_expanded` c'era già: la descrizione la mette il codice).
- **Non fatto**: il telefono e un tablet. In «Aperto».
- **Documenti**: DESIGN §8.17, il CHANGELOG.


## 21.1 — Il conto e la misura (committente, 6 dic 2026)

Il committente: «Inizia l'implementazione della fase 21 con il primo punto 21.1.» Lo step è
nell'archivio 19 («Fase 21 — «La giornata»: la panoramica del giorno su Oggi», «21.1 — Il conto e
la misura»): sapere, prima di disegnare, se la card ha qualcosa da dire e se la frase di oggi
regge. Nessuna riga di codice dell'app: un test che si accende solo a richiesta, due strumenti, un
rapporto in più nello strumento della misura contro i METAR, i dati.

### In breve

- **La card, secondo il criterio.** Sulla pianura padana **entra d'inverno e d'estate**, come il
  piano chiedeva di contare: d'inverno per le righe (55,8% dei giorni alle 7) e per la frase
  (64,1%), d'estate per le righe (99,4%). **A ottobre non entra**: una riga nel 10,0% dei giorni,
  la frase più dell'icona nel 43,3%. Non è nemmeno rumore come lo scrive il piano (la sola icona
  nel 53,8% dei giorni, sotto i due terzi), ma lo diventa senza il cielo in due tratti, che la
  misura della frase non regge: 74,3%. Fuori dalla pianura padana entra in ogni gruppo e in ogni
  periodo. Ottobre l'avevo aggiunto io ai due periodi del piano, e reso decisivo prima dei
  numeri: così, alla lettera, il verdetto sulla pianura padana è «non entra». **Lo decide il
  committente**, e propongo una regola per giorno invece che per stagione (sotto, «Quel che ne
  leggo»).
- **Le righe, tipo per tipo**: **sì** per il temporale possibile, il vento, l'aria, l'UV, il
  polline, il caldo e la brina; **no** per la finestra della pioggia e la pioggia possibile, che
  l'hero e «Il resto della giornata» dicono già (79% e 17% la finestra, 58% e 42% il possibile).
- **Ore o parti: parti**, come proposto. Le ore della pioggia le dicono già l'hero (78–79%) o «Il
  resto della giornata» (15–18%); nessuno nel 3–7% dei casi.
- **La frase di oggi**: quel che cade, detto con la sua parte, regge in ogni periodo (79–91%), con
  una fetta che non regge, detta: l'estate in Italia. **Il cielo in due tratti non regge**: nei
  giorni che cambiano cielo è giusto nel 61–65% delle parti, e dalle 13 nel 52–57%.

### Come si conta

- **I dati.** `tools/measure_day_brief.py` chiede a Open-Meteo, per 39 aeroporti (sette della
  pianura padana, sei del resto d'Italia, tredici d'Europa, tredici del resto del mondo), le tre
  richieste dell'app con le loro variabili, lette dal codice come fa
  `tools/record_readme_data.py`: la previsione (`OpenMeteoForecastApi`), i testimoni
  (`OpenMeteoWitnessApi`, i modelli e le variabili della nebbia e del cielo), l'aria e il polline
  (`OpenMeteoAirQualityApi`). La previsione e i testimoni vengono dalla Historical Forecast API,
  l'aria dal suo archivio, sui tre periodi della misura contro i METAR (inverno 2025-26, estate
  2026, ottobre 2026), con un giorno prima (la massima di ieri) e sette dopo (la settimana
  dell'ultimo giorno). Peso: 105,5 chiamate per aeroporto, circa 4 100 in tutto, con il limite
  dell'ora rispettato dallo strumento. Il workflow `Measure day brief` li scarica su un runner e li
  mette nel ramo: `tools/measurements/daybrief-<periodo>.json.gz`, 117 risposte triple, nessuna
  mancante, tutte con testimoni e aria.
- **Il conto.** `DayBriefCount` (un test di `:app`, in `app/src/test/.../measure/`, acceso con
  `CHIARO_DAY_BRIEF_COUNT=1` e saltato da ogni altro giro, come le immagini del README) fa, per
  ogni aeroporto e giorno, alle 7, alle 13 e alle 19 sull'orologio del luogo, quel che fa il
  telefono: la risposta tagliata a quel che un fetch a quell'ora contiene (dalla mezzanotte del
  luogo, la settimana), il blocco `current` vuoto, che il mapper sostituisce con la stima
  dell'ora come fa con un blocco bucato (`CurrentEstimate`), l'aria di quell'ora e il polline di
  quel giorno; poi `WeatherReportMapper.map` e `TodayStateBuilder.build`. Dalla pagina che ne
  esce prende: il gradino dell'hero; i fatti del giorno sopra le soglie della regola 3, ciascuno
  con le funzioni che l'app ha già (`EveningDetails.tomorrowRain`, `tomorrowRainPeak` dal 50%,
  `PossibleStorm.ahead`, `notableDetail` per vento, aria, UV e polline, `EveningDetails.heatPeak`,
  `MorningFrost.ahead`), sulle ore che restano; chi li dice già (regola 2: l'hero per il suo
  gradino, letto come i `saysRain`, `saysHeat` e `saysStorm` del notificatore; «Il resto della
  giornata» per l'inizio e la fine della pioggia); la frase della forma di oggi
  (`OpenDaySentence`, sulle ore che restano) contro l'icona della riga. 21 528 momenti, nessuno
  senza pagina; scritti in `tools/measurements/daybrief-count.json.gz`.
- **Le tabelle.** `tools/analyze_day_brief.py`, scritto e committato prima di lanciare il conto
  (76f4533), con il criterio del piano reso operativo: (a) almeno una riga alle 7 in almeno un
  giorno su tre; (b) la frase più dell'icona alle 7 in almeno un giorno su due (due tratti di
  cielo, una caduta che non sia «tutto il giorno» nel registro pieno, il temporale possibile);
  rumore se la sola icona (la frase uguale all'icona, nessuna riga) passa i due giorni su tre;
  letto sulla pianura padana in ciascun periodo; un tipo di riga è un «sì» se è una riga in almeno
  il 2% dei momenti, alle 7 o alle 13, in un periodo, nella pianura padana o sui 39 aeroporti.
  Dopo i primi numeri (inverno ed estate) si sono aggiunte due descrizioni, che non cambiano il
  criterio: (b) e il rumore senza il cielo in due tratti, e il vento diviso fra le sue due soglie.
- **La frase di oggi.** `python tools/analyze_against_metar.py --today-sentence
  tools/measurements/metar-*.json.gz`, sugli archivi della misura contro i METAR (26 aeroporti).

### La card alle 7: quante righe, e cosa dice la frase

Le righe sono i fatti sopra soglia che né l'hero né «Il resto della giornata» dicono; la card ne
disegna al più quattro (regola 4). «La frase più dell'icona»: due tratti di cielo, una caduta con
la sua parte, il temporale possibile. «Solo l'icona»: nessuna riga e una frase che dice quel che
l'icona dice.

| alle 7 | momenti | 0 righe | 1 | 2 | 3 | 4 e più | la frase più dell'icona | solo l'icona |
|---|---|---|---|---|---|---|---|---|
| pianura padana, inverno | 434 | 44,2% | 47,2% | 8,5% | 0 | 0 | 64,1% | 9,4% |
| pianura padana, estate | 644 | 0,6% | 50,8% | 37,9% | 9,2% | 1,6% | 26,1% | 0 |
| pianura padana, ottobre | 210 | **90,0%** | 9,5% | 0,5% | 0 | 0 | 43,3% | **53,8%** |
| resto d'Italia, inverno | 372 | 70,4% | 28,8% | 0,8% | 0 | 0 | 58,9% | 32,3% |
| resto d'Italia, estate | 552 | 0 | 70,3% | 27,5% | 2,0% | 0,2% | 8,9% | 0 |
| resto d'Italia, ottobre | 180 | 53,3% | 41,1% | 5,6% | 0 | 0 | 28,3% | 37,8% |
| Europa, inverno | 806 | 36,5% | 55,0% | 8,6% | 0 | 0 | 71,0% | 9,3% |
| Europa, estate | 1 196 | 24,0% | 45,6% | 25,6% | 4,4% | 0,4% | 48,2% | 7,4% |
| Europa, ottobre | 390 | 60,8% | 36,2% | 3,1% | 0 | 0 | 67,9% | 22,6% |
| mondo, inverno | 806 | 18,4% | 44,3% | 28,7% | 6,3% | 2,4% | 52,4% | 8,7% |
| mondo, estate | 1 196 | 1,8% | 39,9% | 33,4% | 20,2% | 4,7% | 69,2% | 0 |
| mondo, ottobre | 390 | 14,9% | 42,3% | 25,1% | 9,2% | 8,5% | 57,9% | 7,9% |
| tutti, inverno | 2 418 | 37,1% | 46,0% | 14,1% | 2,1% | 0,8% | 61,7% | 12,7% |
| tutti, estate | 3 588 | 8,7% | 48,4% | 30,7% | 10,2% | 2,0% | 45,2% | 2,5% |
| tutti, ottobre | 1 170 | 49,6% | 34,2% | 10,3% | 3,1% | 2,8% | 54,1% | 25,6% |

Alle 13 e alle 19 si stampano e non decidono (alle 19 la card è della sera, 21.5): alle 13 la
pianura padana ha la sola icona nel 45,4% dei giorni d'inverno, nello 0,2% d'estate e nel 63,3% a
ottobre; alle 19, su tutti gli aeroporti, nel 53,0%.

**Il criterio, alle 7** (a: una riga ≥ 1/3; b: la frase più dell'icona ≥ 1/2; rumore: la sola
icona > 2/3). Le ultime due colonne sono la descrizione aggiunta dopo i primi numeri: la stessa
frase senza il cielo in due tratti.

| alle 7 | (a) | (b) | rumore | verdetto | (b) senza il cielo in due tratti | rumore, idem |
|---|---|---|---|---|---|---|
| pianura padana, inverno | 55,8% | 64,1% | 9,4% | entra | 25,3% | 26,7% |
| pianura padana, estate | 99,4% | 26,1% | 0 | entra | 21,1% | 0,2% |
| pianura padana, ottobre | **10,0%** | **43,3%** | 53,8% | **non entra** | 21,4% | **74,3%** |
| resto d'Italia, inverno | 29,6% | 58,9% | 32,3% | entra | 41,1% | 46,2% |
| resto d'Italia, estate | 100% | 8,9% | 0 | entra | 6,5% | 0 |
| resto d'Italia, ottobre | 46,7% | 28,3% | 37,8% | entra | 23,3% | 41,1% |
| Europa, inverno · estate · ottobre | 63,5 · 76,0 · 39,2% | 71,0 · 48,2 · 67,9% | 9,3 · 7,4 · 22,6% | entra | 38,3 · 30,1 · 45,1% | 22,6 · 14,0 · 37,2% |
| mondo, inverno · estate · ottobre | 81,6 · 98,2 · 85,1% | 52,4 · 69,2 · 57,9% | 8,7 · 0 · 7,9% | entra | 31,3 · 59,1 · 47,9% | 15,6 · 0,3 · 11,8% |
| tutti, inverno · estate · ottobre | 62,9 · 91,3 · 50,4% | 61,7 · 45,2 · 54,1% | 12,7 · 2,5 · 25,6% | entra | 34,1 · 34,5 · 38,5% | 24,6 · 4,8 · 36,0% |

### Le righe, tipo per tipo

Quota dei momenti alle 7 in cui il fatto è una riga (sopra soglia e non detto da altri).

| tipo di riga | pianura padana: inverno · estate · ottobre | tutti: inverno · estate · ottobre | |
|---|---|---|---|
| la finestra della pioggia (l'ombrello) | 0 · 0,6 · 0% | 0,3 · 0,9 · 0,5% | **no**: al più 1,6% (tutti, estate, alle 13). Sopra soglia nel 20,0% dei momenti: la dice l'hero nel 79%, «Il resto della giornata» nel 17% |
| la pioggia possibile (dal 50%) | 0 · 0 · 0% | 0 · 0 · 0% | **no**: mai. Sopra soglia nell'8,6%: l'hero 58%, «Il resto della giornata» 42% |
| il temporale possibile | 0 · 0,6 · 1,9% | 3,0 · 7,7 · 6,2% | **sì**, al più 7,9% (tutti, estate, alle 13) |
| il vento (39 km/h, raffiche 62) | 1,6 · 20,8 · 4,8% | 20,8 · 25,9 · 19,0% | **sì**, ma quasi solo raffiche (sotto, «Il vento, da cosa») |
| l'aria (scadente per i sensibili) | 25,3 · 0 · 2,9% | 13,3 · 3,9 · 8,3% | **sì**; alle 13 la pianura padana d'estate 57,5% |
| l'UV (da 6) | 0 · **97,8** · 0% | 14,2 · 83,9 · 29,1% | **sì** |
| il polline (alto) | 0 · 32,5 · 0% | 0 · 10,5 · 0% | **sì** |
| il caldo (percepiti 32°) | 0 · 8,1 · 0% | 3,6 · 15,5 · 8,7% | **sì**; l'hero lo dice già nel 64% dei giorni d'estate in pianura padana |
| la brina (o il gelo) | **37,3** · 0 · 1,0% | 28,4 · 0,1 · 3,8% | **sì** |

Da leggere con le tabelle:

- **La brina alle 7 è quella di stamattina, ancora in corso**: `MorningFrost.ahead` alle 7 legge il
  resto della notte fino alle 10 (archivio 18, Fase 19), e l'hero la dice solo se l'aria è sotto
  zero e non lo è già ora. Alle 13 la brina è quella di stanotte, e l'hero la dice quasi sempre
  (45,9% di 53,0% in pianura padana d'inverno; riga nel 7,1%).
- **L'aria è quella dell'ora**, perché l'app chiede l'indice dell'ora e non una previsione del
  giorno (regola 8: nessuna richiesta in più). D'estate l'ozono in pianura padana non c'è alle 7 e
  c'è alle 13 (0% e 57,5%); d'inverno il particolato c'è al mattino (25,3% alle 7, 13,6% alle 13).
- **L'UV d'estate è una riga di ogni giorno**: 97,8% in pianura padana, 83,9% su tutti. È la soglia
  dell'app (`notableDetail`, da 6), e una soglia nuova entra solo con la sua misura (regola 3):
  non la tocco, la segnalo per le tavole del 21.3.
- **Le quantità fuori elenco** (la tessera dei Dettagli, non una riga della card): la neve da 1 cm
  nello 0–1,9% dei momenti alle 7, la pioggia da 10 mm nel 3,8–6,6%.
- **I dati c'erano**: UV, raffiche, percepita, CAPE, aria e testimoni nel 100% dei momenti; il
  polline (CAMS, solo Europa) in 12 dei 13 aeroporti europei e in nessuno fuori.

### Il vento, da cosa

`notableDetail` accende il vento quando quel che la tessera mostra (la raffica dove conta,
`gustsMaterial`, se no il vento medio) arriva a 39 km/h, o quando la raffica arriva a 62. Letta sul
giorno, la riga viene quasi tutta dalla prima soglia applicata alla raffica:

| righe del vento, alle 7 | in tutto | il vento medio da 39 | la raffica da 62 | solo la raffica fra 39 e 61 |
|---|---|---|---|---|
| pianura padana, inverno · estate · ottobre | 1,6 · 20,8 · 4,8% | 0 · 0 · 0% | 0,2 · 3,0 · 0% | 1,4 · 17,9 · 4,8% |
| tutti, inverno · estate · ottobre | 20,8 · 25,9 · 19,0% | 0,3 · 0,1 · 0,4% | 0,9 · 1,3 · 0,8% | 19,6 · 24,5 · 17,8% |

Con la lettura stretta (il vento medio da 39 o la raffica da 62: «vento forte» e «burrasca») la riga
è lo 0–3,0% dei momenti; resta un «sì» (3,0% in pianura padana d'estate, le raffiche dei
temporali). Quale delle due letture usa la card è una scelta del 21.2, in «Aperto».

### Ore o parti

La finestra della pioggia sopra la soglia dell'ombrello, su tutti gli aeroporti e i tre periodi:
alle 7, 1 554 finestre, dette dall'hero nel 79,2% e da «Il resto della giornata» nel 17,9%, da
nessuno nel 2,9%; alle 13, 1 312, 78,0%, 14,9% e 7,1%. Le ore le dicono già: **la frase della card
resta alle parti**, come la settimana. La proposta del piano è confermata.

### La frase di oggi, contro il satellite e i METAR

La frase è quella di `OpenDaySentence`, rifatta nello strumento come in `--sky-ties` e
`--wet-timing`: per parti (mattina 6–12, pomeriggio 12–18, sera 18–24), sul giorno intero, dalle 7
e dalle 13 (le parti passate non si dicono, e una parte cominciata si legge sulle sue ore che
restano). Il giorno 0 è l'archivio.

- **Il cielo**: la parte è giusta se il look detto (il più frequente delle sue ore, a parità il più
  leggero, come nell'app; di giorno sulle ore di luce, la sera su tutte) è quello che il satellite
  vede più spesso nelle stesse ore. Accanto, «l'icona»: le stesse parti dette tutte con il solo
  look del giorno, cioè quel che la riga dice già. Poi i soli **giorni che cambiano cielo**, quelli
  in cui la frase dice due tratti, cioè più dell'icona. D'inverno il satellite non c'è (l'archivio
  di Open-Meteo parte da febbraio 2026): il cielo si misura sull'estate e su ottobre.
- **Quel che cade**: la parte detta (20% e almeno 0,1 mm, una o due corse, la regola della frase) è
  vera se il METAR vede cadere qualcosa nelle sue ore che restano, dentro la finestra che il METAR
  copre.

| | giorno intero | dalle 7 | dalle 13 |
|---|---|---|---|
| **il cielo, tutte le parti** — estate 2026 | 88,3% (l'icona 87,7%), 5 040 parti | 88,3% (87,6%) | 86,3% (87,4%), 2 805 |
| ottobre 2026 | 80,8% (78,8%), 1 305 | 80,8% (78,8%) | 80,2% (78,4%), 657 |
| **il cielo, i giorni che cambiano** — estate 2026 | **64,8%** (62,0%), 1 139 | **64,6%** (61,8%) | **52,3%** (59,4%), 434 |
| ottobre 2026 | **61,5%** (56,1%), 481 | **61,5%** (56,1%) | **56,5%** (49,1%), 161 |
| pianura padana, i giorni che cambiano — estate | 65,5% (70,1%), 194 | 66,2% (68,2%) | 50,8% (61,9%), 63 |
| ottobre | 65,0% (51,0%), 143 | 65,0% (51,0%) | 61,4% (54,5%), 44 |
| **quel che cade** — inverno 2025-26 | 88,8% di 689 | 88,4% di 627 | 85,6% di 527 |
| estate 2026 | 80,3% di 528 | 79,1% di 465 | 80,2% di 420 |
| ottobre 2026 | 91,4% di 290 | 89,6% di 288 | 87,9% di 239 |
| pianura padana — inverno · estate · ottobre | 83,0 · **68,5** · 90,2% | 85,4 · **63,6** · 92,5% | 85,0 · **65,8** · 90,0% |
| resto d'Italia — estate | **43,6%** di 39 | **47,4%** di 38 | **37,5%** di 32 |

Il criterio (due volte su tre, in ciascun periodo; archivio 19, «21.1»):

- **Quel che cade, con la sua parte, regge**: in ogni periodo, sul giorno intero, dalle 7 e dalle
  13. Il giorno intero rifà il 90% dell'archivio 10 (inverno e ottobre). La fetta dove non regge,
  detta: **l'estate in Italia**, la pianura padana al 64–69% (sotto i due terzi di uno a tre punti)
  e il resto d'Italia al 38–47% su 32–39 parti, cioè i rovesci di un pomeriggio che un aeroporto
  vede o non vede.
- **Il cielo regge su tutte le parti, ma lì dice quel che dice l'icona** (88% contro 88% d'estate,
  81% contro 79% a ottobre): quasi tutte le parti sono di giorni di un cielo solo.
- **Il cielo in due tratti non regge.** Nei giorni che cambiano cielo, i soli in cui la frase dice
  più dell'icona, è giusto nel 61–65% delle parti dal mattino (un po' più dell'icona, 56–62%) e nel
  52–57% dalle 13, d'estate meno dell'icona (52,3% contro 59,4%). In pianura padana, d'estate, meno
  dell'icona anche sul giorno intero (65,5% contro 70,1%); a ottobre molto meglio (65,0% contro
  51,0%), ma sotto i due terzi.

### Quel che ne leggo, e quel che propongo

Decide il committente; le caselle sono in «Aperto».

1. **La card, per giorno e non per stagione.** Il criterio del piano dà un verdetto per stagione, e
   le stagioni della pianura padana dicono cose opposte: d'inverno e d'estate la card ha quasi
   sempre qualcosa (la brina e l'aria d'inverno, l'UV, il polline, il vento e il caldo d'estate),
   a ottobre quasi mai. Propongo di non chiudere la fase e di estendere la regola 5: **la card non
   si disegna nei giorni in cui direbbe solo l'icona** (nessuna riga, e una frase che dice quel che
   la riga di oggi dice già). Con la frase com'è oggi: assente nel 53,8% dei giorni di ottobre in
   pianura padana, nel 9,4% d'inverno, mai d'estate; senza il cielo in due tratti (il punto 3): nel
   74,3%, 26,7% e 0,2%. La pagina di un giorno calmo d'autunno resta com'è adesso.
2. **Le righe**: sì per sette tipi, no per la pioggia, la finestra e il possibile. Le due righe
   della pioggia non si disegnano nelle tavole come stato comune; il motore (21.2) tiene i due
   fatti, perché la sintesi del mattino li legge.
3. **Il cielo della frase della card: un tratto solo**, perché due non passano la soglia del piano
   (61–65%, dalle 13 52–57%). La frase della card dice più dell'icona solo con una caduta e la sua
   parte, o con il temporale possibile. Non è peggio dell'icona dal mattino, ma la soglia è quella.
   La stessa domanda vale per la frase della settimana (i giorni 1–6 dicono due tratti, e sui
   giorni che cambiano cielo non sono mai stati misurati, solo sui pareggi: archivio 17, «Le tre
   cose del 23 nov 2026»): fuori da questo step, la segnalo.
4. **Il vento: la lettura stretta**, il vento medio da 39 o la raffica da 62, perché «vento forte»
   e «burrasca» sono quelle due cose; la soglia della tessera, letta sul giorno, fa una riga «vento»
   di una raffica da 40 in un giorno di vento medio a 15 (il 18–25% dei momenti). Non cambia la
   tessera, che legge l'ora. È una lettura nuova sul giorno, quindi entra in STATES con la sua riga
   (regola 3), al 21.2.
5. **L'UV**: resta la soglia dell'app; le tavole (21.3) mostrano una card d'estate che lo ha ogni
   giorno, e lì si decide se una riga di ogni giorno è una riga.

### Le deviazioni, e perché

- **I dati scaricati da un runner**, come per la brina (archivio 18, «19.1»): da questo container
  Open-Meteo rispondeva «Daily API request limit exceeded» sia alla previsione sia all'archivio.
  Il primo giro ha passato i suoi 150 minuti con 75 delle 117 risposte (gli handshake TLS
  scadevano a decine) e le ha committate; il secondo, partito con il push che toglie il buffer
  all'output, ha finito il resto in pochi minuti.
- **Il conto è un test che resta nel repo**, acceso a richiesta, invece di un programma buttato
  dopo l'uso: il 21.2 lo rilancia sul `DayBrief` (i fatti devono essere gli stessi) e il 21.8 lo
  confronta con la settimana dal vivo.
- **Ottobre**, il terzo periodo degli archivi METAR, aggiunto all'inverno e all'estate del piano e
  reso decisivo prima dei numeri: è lui che fa il «non entra». Detto qui sopra, con le due letture.
- **Quel che l'archivio non ha**: è l'ultima corsa ora per ora, quindi le ore dopo le 7 hanno un
  anticipo più corto di quello che il telefono aveva alle 7. Il conto dice cosa la card avrebbe
  detto su una buona previsione, non quanto sbaglia una previsione del mattino; la verità della
  frase è quella della misura contro i METAR. Mancano anche i quarti d'ora (letti spenti), gli
  avvisi della Protezione Civile e i livelli dell'Aeronautica: i gradini Official e Awareness non
  compaiono, e con loro la card avrebbe qualche riga in meno.
- **Un offset per risposta**: l'API storica applica a tutta la risposta l'offset del giorno della
  richiesta, e l'estate arriva in ora solare. Il mapper rilegge le ore (`ProviderClock`) e i fatti
  della card leggono le ore (`RestOfDay`); solo la massima e la minima del giorno del fornitore, e
  la massima di ieri, sono su un giorno spostato di un'ora, e nessuna entra in un fatto.

### Come è stato verificato, e cosa no

- Il conto prima su un archivio finto fatto dalla registrazione di Milano del README (36 momenti,
  tutte le tabelle), poi su quello vero: 21 528 momenti, nessuno senza pagina; rilanciato dopo aver
  aggiunto i campi del vento, le tabelle sono identiche.
- `--today-sentence`: il giorno intero rifà il 90% delle cadute dell'archivio 10.
- **Non fatto**: nessuna riga dell'app, quindi niente telefono; il cielo d'inverno, che aspetta il
  satellite di febbraio 2027 (già in «Aperto»).
- **Nessun documento** dell'app cambia (STATES, DESIGN, CHANGELOG): niente arriva allo schermo.
