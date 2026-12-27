# PLANNING, archivio 24: 15-27 dicembre 2026: la 2.1.0 pubblicata, l'aria a zero, le review di Oggi e delle altre schermate, le icone e le frasi, e le regole riscritte con le loro misure

> Congelato il 27 dic 2026: un periodo chiuso del registro, spostato qui da `PLANNING.md`
> senza cambiarne una riga. Non si modifica. Il piano vivo è [`PLANNING.md`](../../PLANNING.md);
> l'indice di tutti i titoli è [`README.md`](README.md). Qui stanno, dopo l'archivio 23: la 2.1.0
> pubblicata; il feed vuoto dell'aria; le immagini del README; la nebbia di Cavenago dopo il 30
> novembre; gli sfondi dei widget; le review dell'app, del cielo disegnato, di Oggi e delle altre
> schermate; la review delle icone e delle frasi; le probabilità che si combinano, la nebbia come
> possibilità, i pollini dei prossimi giorni, le raffiche e il caldo misurati, il criterio del radar
> (la misura era in corso) e i testimoni ogni tre ore.

---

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

## L'app d'origine non è più chiamata per nome (committente, 17 dic 2026)

**Chiesto.** L'app da cui Chiaro è nato e due sorelle della serie sono progetti annullati, i
loro repository cancellati: i riferimenti rimasti nei repository vivi vanno tolti, e con loro il
file che legava Chiaro al suo upstream, perché i due progetti non si sincronizzano più. Sulla
profondità, chiesta prima di cominciare: tutti i file vivi, gli archivi no.

**Fatto.** Tolti `UPSTREAM.md` (il registro di dove veniva `:core`, già congelato il 23 set 2026)
e i due script `tools/seed_core.py` e `tools/seed_edits.py`, che giravano solo contro un checkout
dell'app d'origine. Nei file vivi (`CLAUDE.md`, `README.md`, `VISION.md`, `DESIGN.md`,
`docs/STATES.md`, questo file, i commenti del codice e dei file di build) l'app d'origine non ha
più il suo nome: è «the earlier app», e i link al suo repository non ci sono più. VISION §7.3 dice
che non esiste più; la riga sullo stile del README (`CLAUDE.md`) nomina la famiglia e non le due
sorelle. Nessuna riga di codice cambia: commenti e documenti.

**Non toccati, di proposito.** Gli archivi congelati (`docs/planning/NN-*.md`, con il loro
indice) e `docs/CHANGELOG-1.0.0.md` raccontano com'è andata e non si modificano: lì il nome
resta, e chi cerca la storia del core la trova nell'archivio della Fase 0 e nella storia di git
(`UPSTREAM.md` fino a questo commit).

**Verificato.** Una ricerca dei tre nomi e di `UPSTREAM.md` nei file tracciati, fuori dagli
archivi, non trova più nulla. La CI al push, perché i commenti toccano file compilati.

## La nebbia a Cavenago, dopo il 30 novembre (committente, 20 dic 2026)

**Il caso.** Il committente, oggi, sul posto: l'app dice «Nebbia» a Cavenago di Brianza, e la
nebbia c'è. Il luogo è quello del falso allarme da cui la regola dei due modelli è nata (archivio
15, «La nebbia: due modelli», 17 nov 2026) e del primo vero positivo, la sera stessa (archivio 16,
«La nebbia a Cavenago, vista la sera stessa»); questo è il primo dopo il 30 novembre, il giorno in
cui DWD ha tolto la visibilità a ICON, ICON-EU e ICON-D2.

**Il 30 novembre, nella sonda.** La sonda del 3 dic 2026 (`tools/measurements/probe-2026-12-03.json`,
`witness_nulls`) trova la visibilità di ICON-D2 nulla in tutte le ore a Milano, Torino, Trieste,
Bologna, Firenze e Ancona (il 2 nov era nulla nel 63,7%, oltre il suo orizzonte), e la sentinella
muta: la regola non la legge, e nessun commit ha toccato `:core:domain` o `:core:data` fra il 28
nov e il 2 dic. Il giorno è passato senza che l'app cambiasse, com'era deciso.

**Cosa vale e cosa no.** Un giorno, un luogo: un vero positivo, non una misura (la CSI della
regola resta lo 0,299 dei 26 aeroporti). Non ho letto i voti dei quattro testimoni né l'umidità
del modello dell'ora: Open-Meteo rifiutava l'indirizzo del container («Daily API request limit
exceeded», una chiamata, non ripetuta), come il 17 nov. Non so l'ora né cosa diceva il riquadro
della visibilità.

**La casella** «La nebbia dei due modelli, dal vivo dopo il 30 novembre» si chiude: la sonda e la
pagina che dice «Nebbia» dove la nebbia c'è, dopo quel giorno. Il riquadro della visibilità, non
visto, passa a una casella sua in «Aperto».

## Il riquadro che dice «Nebbia», e i voti di quella sera (committente, 21 dic 2026)

**Il caso.** Il committente, la sera, sul posto: ancora nebbia a Cavenago di Brianza, l'app la
dice, e il riquadro della visibilità porta la parola «Nebbia» al posto dei chilometri.

**I voti, letti questa volta** (Open-Meteo, una richiesta alle 22:17, la corsa di quel momento, che
può non essere quella che il telefono aveva in cache):

| Ora | Modello dell'ora (umidità, vento) | DMI | KNMI | UKMO | ECMWF | Voti |
|---|---|---|---|---|---|---|
| 18 | 95%, 3 km/h | 2,4 km | 2,4 km | 17,6 km | 10,1 km | 0 |
| 19 | 98%, 2 km/h | 160 m | 50 km | 15,8 km | 11,5 km | 2 |
| 20 | 100%, 2 km/h | 120 m | 220 m | 14,0 km | 16,2 km | 3 |
| 21 | 100%, 2 km/h | 440 m | 1,9 km | 12,2 km | 16,2 km | 2 |
| 22 | 99%, 3 km/h | 200 m | 620 m | 9,0 km | 16,2 km | 3 |
| 23 | 98%, 3 km/h | 120 m | 80 m | 8,5 km | 16,0 km | 3 |

La nebbia la vedono i due HARMONIE e l'aria satura del modello dell'ora; ECMWF e UKMO non la
vedono mai. L'umidità media dei modelli, senza la più alta e la più bassa, è 97% alle 19 e 99%
alle 22, sopra il 93% della regola.

**Il riquadro ha fatto la cosa giusta.** La visibilità di `best_match` era 16,2 km, la stessa di
ECMWF in ogni ora letta: dopo il 30 novembre, qui, il numero non manca, viene da un altro modello.
Senza il tetto del chilometro (`fogTileKm`) il riquadro avrebbe detto «16 km» con «prudenza in
strada» sotto, davanti a una nebbia vera. Da qui anche che i chilometri, in Italia, si vedranno
solo in una nebbia che vede anche ECMWF: più di rado della parola.

**Cosa vale e cosa no.** Un altro vero positivo, stesso luogo: non una misura. La casella resta
aperta per i soli chilometri. Nessuna riga di codice cambia.

## Gli sfondi dei widget senza bande (committente, 22 dic 2026)

**La richiesta.** Sul telefono la finitura Vetro mostrava delle bande («mi sembra che la sfumatura non
sia omogenea ma si vedano delle bande»), viste prima sulla card di Saldo; il codice è quello di
famiglia, e la correzione è stata chiesta anche qui.

**Le due cause.** Il Vetro aveva quattro fermate unite da tratti dritti, la seconda meno colorata
delle vicine: una striscia grigia a un terzo della card. E ogni sfondo, il cielo compreso, era dipinto
a un quarto dei pixel con il retino della piattaforma, che ingrandito diventava righe.

**Cosa cambia** (DESIGN §2.7 e §2.8; cambia la pittura decisa nell'archivio 18, «Una finitura per lo
sfondo dei widget», e nell'archivio 20, «Il cielo dei widget più vivo, e la finitura anche lì»):

- il Vetro è una curva sola; sul cielo passa per il colore di mezzo del cielo, che resta il suo;
- le macchie di Luce e Aurora sfumano senza spigoli;
- lo sfondo è dipinto ai pixel della card, con la grana, e gli sfondi di un aggiornamento si dividono
  3 MB (`groundScale`): oltre un certo peso Android chiude l'app che li manda;
- il cielo semplice non ha più un'immagine sua, 80 pixel per lato stirati sulla card: è uno sfondo
  come gli altri. `rememberSkyBitmap` e il parametro `skyBitmap` delle card non ci sono più.

**Il costo.** Una card 4×2 finita, o con il cielo, porta circa 1,8 MB invece di 110 KB a ogni
ridisegno; quando si ridisegna non cambia. La «Finestra» ha un'immagine sua e non è toccata.

**Verificato qui**: i test dei widget, della «Finestra» e delle finiture; guardate le card finite e il
cielo a nove ore del giorno. `GroundPainterTest` ha tre misure nuove: nessuna striscia lungo il
Vetro, ogni riga della card dipinta al suo colore nei tre canali al 100% e al 60%, e il peso che le
misure di un aggiornamento si dividono. Le immagini del README, ridisegnate, non cambiano. La suite
intera, il lint e la build minificata sono quelli della CI sul ramo.

**Non visto qui**: un telefono. La casella è in «Aperto».

## La review dell'app: otto difetti, corretti con i loro test (committente, 23 dic 2026)

**La richiesta.** «Fai una review completa dell'app per verificare che non ci siano bug o errori nel
codice», poi «correggi tutti e otto i difetti con i test». La suite era verde: nessuno degli otto era
coperto.

**I promemoria del cielo che si perdevano.** L'allarme è uno solo, e quello dopo si cercava «dopo
adesso»: due momenti che cominciano insieme (l'alba e l'ora d'oro del mattino, il crepuscolo civile e
l'ora blu) diventavano un promemoria solo, e un allarme trattenuto dal telefono era sostituito dal
successivo se nel frattempo l'app partiva o passava la sincronizzazione. L'allarme resta uno, ma ora
risponde di **tutto** quel che è scaduto quando suona (`SkyReminderPlanner.due`), e l'app ricorda per
quando era armato (`SkyAlertStateStore.armedFor`): uno passato e non ancora arrivato si riarma, non si
salta. Vale anche dopo un riavvio, fino a un giorno indietro, e solo se il momento non è finito. Un
tentativo per promemoria: con le notifiche spente non si riprova all'infinito.

**La notte di ventisette ore.** Dove l'orologio corre avanti sul sole il crepuscolo di una sera arriva
dopo mezzanotte, cioè nella data dopo. La notte prendeva il crepuscolo *della data*, quello della sera
prima: ad Aosta 19 notti fra metà aprile e metà agosto 2027, a Parigi 57, a Santiago 68, con una
finestra buia in pieno giorno, e ad Amsterdam Orione alle 14. Ora una notte sta **fra due mezzogiorni
solari** (`AstronomyEngine.sunNight`), sulla stessa griglia del giorno di calendario: dove il
crepuscolo cade prima di mezzanotte l'istante è lo stesso al millisecondo. La usano la finestra buia,
le meteore, «cosa vedere», la luce cinerea, la luna piena al crepuscolo, le congiunzioni e la notte
bianca dell'esploratore. Con lei cambiano le domande fatte fra mezzanotte e quel crepuscolo: «stanotte»
è ancora la sera appena passata, e la prossima finestra è quella che sta per aprirsi.

**Gli altri sei.**

- «Annulla» nell'elenco dei luoghi: il messaggio non aveva una durata, quindi non scadeva mai, e con due
  rimozioni di fila rimetteva la prima. Ora l'offerta è sempre sull'ultima cosa fatta e se ne va da sola
  (`offerUndo`), come già in Avvisi e in Cielo; e gli avvisi del luogo tolto si spengono, come il 15.13
  voleva (archivio 10).
- Avvisi vuota con la rete lenta: la pagina aspettava i documenti prima di dire quel che ha su disco.
- L'elenco dei luoghi in Celsius per tutti: l'unità viaggia con la riga.
- «Oggi il sole non sorge», detto da TalkBack sotto il sole di mezzanotte: due orari che mancano non
  dicono quale dei due cieli sia, ora lo dice il giorno solare.
- L'orologio riportato indietro: una lettura dal futuro ha un'età negativa, sotto ogni soglia, ed era
  «fresca» finché l'ora non recuperava. Ora non lo è mai (`WeatherFreshness.isFresh`), per il meteo, per
  i due feed degli avvisi e per le attese dopo un errore.
- Lo storico che non si scrive (memoria piena) non fa più fallire una previsione arrivata.

**Lasciato com'è**: sopra i 60 gradi circa l'ora blu della sera, quando finisce dopo mezzanotte, manca
ancora; e il nastro di Oggi, nei minuti fra mezzanotte e quel crepuscolo, è già del colore della notte.
Sono luce del giorno di calendario, non la notte, e nessuno dei due è fra gli otto.

**Nessuna misura** e nessuna richiesta in più: il peso resta 9.1 chiamate a fetch.

**Verificato**: 32 test nuovi. In una copia del codice le correzioni sono state annullate, e i test di
ognuna falliscono. Le immagini del README non cambiano: Milano, a dicembre, in Celsius.

**Non visto qui**: un telefono. La casella è in «Aperto».

## La review del cielo disegnato, dei widget e della guida (committente, 23 dic 2026)

**La richiesta.** «Sistema le due imprecisioni minori che hai trovato, se pensi vadano sistemate», e la
review di quel che la prima aveva visto solo in parte: «il disegno del cielo, i layout dei widget e la
guida».

**Le due imprecisioni** (cambia il «Lasciato com'è» della sezione qui sopra). L'ora d'oro e l'ora blu
della sera prendono i due estremi dalla stessa discesa del sole (`SkyAlmanac.goldenEvening` e
`blueEvening`, su `sunNight`) e non dalla stessa data: a Trondheim in maggio l'ora blu passa la
mezzanotte e non si perde più, in Cielo e nell'agenda di Oggi. Il nastro di Oggi apre la giornata sulla
luce che il suo primo confine *lascia*: fra mezzanotte e il crepuscolo della sera prima è crepuscolo.

**Il cielo disegnato.**

- **Le nuvole andavano contro il vento.** Il banco e il velo erano letti con il segno opposto a quello
  della neve e della pioggia. Misurato sui pixel: con il vento a destra il banco andava a sinistra.
- **Le nuvole saltavano a ogni cambio di vento.** Lo spostamento era tempo per velocità, quindi il vento
  nuovo valeva anche per i minuti già passati: con la pagina aperta da dieci minuti e 10 km/h di
  differenza, 1 800 dp. Ora si somma fotogramma per fotogramma (`carried`).

**I widget.**

- **«Domani» per qualunque giorno** nella Finestra: una luna piena fra dieci giorni, o una finestra
  aperta la sera prima. Ora la data (con l'anno, se è un altro) o «adesso».
- **Il testo al massimo**: le righe delle ore e dei momenti erano contate alla misura del testo e
  disegnate alte 30 e 24 dp, e la temperatura aveva 40 dp a qualunque misura.
- **La Finestra e il limite di memoria** (archivio 22, «il limite di memoria delle bitmap dei widget»):
  il conto era su due taglie, e un pieghevole ne chiede quattro. Le immagini di un aggiornamento stanno
  ora in uno schermo di pixel e mai oltre 14 MB, e se non ci stanno cedono tutte la stessa parte. Su un
  telefono non cambia niente. Dal conto, non da un crash visto.
- **L'anteprima di «In parole»** nel selettore era ferma alle misure di settembre.

**La guida.**

- Il capitolo dei widget prometteva la card girata al contrario (tolta il 15 nov 2026), «nessun
  segnaposto» su una card che ce l'ha dal 19 set, un ridisegno allo scoccare dell'ora che non c'è; il
  ripristino parlava di uno storico che è uscito con il Diario.
- «La richiesta del meteo è l'unica cosa che Chiaro manda» non era vero: manda anche le parole cercate,
  e scarica i due feed italiani. Ora lo dice.
- Le pagine degli eventi, ricontate: l'ora blu dura 10–20 minuti fra 40° e 50° (diceva 20–40) e finisce
  con il crepuscolo civile (diceva che comincia lì); il crepuscolo civile a 45° dura 29 minuti agli
  equinozi e 37 a giugno; l'alba di fine marzo si sposta di 1,9 minuti al giorno; l'ora d'oro a 60° in
  giugno dura 80 minuti, non «ore»; il tramonto più tardo cade dopo il solstizio (26 giugno a 45°);
  l'alba più tarda due settimane dopo, non una; Vienna (48,2°) non ha notti bianche, Praga sì.
- Un trattino rovinato («â») nella pagina inglese della luna piena al crepuscolo.

**Le Tauridi meridionali** al 5–6 novembre (longitudine solare 223°, radiante 52° +15°) e non al 10
ottobre: la lista dell'IMO nei calendari 2026 e 2027. La loro pagina diceva già novembre. Gli altri
dodici sciami sono entro un grado dalla lista del 2027 (Delta Aquaridi e Alfa Capricornidi 128° contro
127°), e restano.

**Nessuna richiesta in più**: 9.1 chiamate a fetch.

**Verificato**: la suite intera e il lint. Le immagini del README, ridisegnate, non cambiano: il vento non
si vede in una figura ferma. Il test del verso delle nuvole falliva prima della correzione. Letti senza
trovare difetti: l'esploratore a tutto schermo, l'hero di Stanotte, la bussola, le impostazioni dei
widget.

**Non visto qui**: un telefono. La casella è in «Aperto».

## La review grafica di Oggi: il primo passaggio (committente, 24 dic 2026)

**La richiesta.** Una review del design e dell'uso di Oggi: se va modernizzata, che cosa è sbagliato o
migliorabile, «non aggiungere inutile rumore, solo valore aggiunto». La risposta: l'impianto resta, niente
ridisegno; due testi che dicevano il falso, quattro difetti di impaginazione, tre scelte da cambiare e tre
ritocchi. Il committente ha chiesto il primo passaggio: i sei difetti e i ritocchi.

**Quel che era falso.**

- **«Umidità 94% · Aria asciutta e frizzante»**: la frase leggeva solo il punto di rugiada. Ora legge anche
  l'umidità, e la temperatura per «frizzante» (le soglie e i motivi in DESIGN §8.6). È la frase di un
  riquadro, non uno stato: nessuna misura.
- **«Massima 23% verso le 19:00», letta alle 19:00**, era l'ora di domani: ora dice «domani». Le ore piccole
  lette prima che comincino restano senza: alle 21:00 «verso le 02:00» è la notte che viene.

**L'impaginazione.** La barra in basso e quella laterale sul colore della pagina (erano sul colore delle
card, che ci si fondevano dentro); l'icona di un giorno asciutto all'altezza del suo giorno, a parità di
riga; i valori di due riquadri vicini sulla stessa linea di base; «Tra 6 ore» al posto di «Il prossimo, oggi ·
tra 6 h 19 min». Quest'ultima **cambia** «Il prossimo, oggi» e il conto alla rovescia dell'etichetta
(archivio 05, `05-ottobre-1-19.md`, 15 ott 2026) e vale anche per Cielo: una funzione sola, minuti sotto le
tre ore e ore intere oltre.

**I ritocchi.** «0 mm»; l'ingranaggio sul margine delle card, nelle tre schede; nell'hero «più caldo verso le
14:00» senza ripetere la massima.

**Deviazioni da quel che la review diceva.**

- La massima resta nella frase del riepilogo del mattino, che chiuso non la stampa altrove, e nella
  differenza da ieri («massima 26°, 4° più di ieri»), che senza la sua cifra non si legge.
- Anche i pollini «Assenti» non accendono più un gradino: accanto a uno «0 mm» che non ne accende era la
  stessa imprecisione. I gradini sono i quattro livelli che ci sono.
- La frase dell'hero su due righe è bilanciata: lasciava «14:00» da solo.

**Nessuna richiesta in più**: 9.1 chiamate a fetch.

**Il secondo passaggio** è nella sezione che segue.

## La review grafica di Oggi: il secondo passaggio (committente, 24 dic 2026)

**La richiesta.** Le tre scelte della review, viste prima in tre tavole prima e dopo disegnate dall'app
(chiaro e scuro, Oggi e Cielo): «porta nell'app tutti e tre i punti, con la frase della pressione
accorciata».

- **I riquadri dei dettagli**: prima che cosa vuol dire il numero, poi il fatto che ci sta dietro, piccolo; e
  subito sotto la scala, non in fondo. **Cambia** «Punto 4: i dettagli uniformi» (archivio 05,
  `05-ottobre-1-19.md`, 15 ott 2026), che ancorava la conseguenza in fondo, in piccolo. «In aumento: tempo
  in miglioramento» e, per simmetria, «In calo: tempo in peggioramento».
- **Il verdetto nelle righe**: sotto il nome e senza pillola (`VerdictLine`), su Oggi, nei momenti e nel
  calendario di Cielo, e nella guida che lo spiega. **Cambia** la riga sua sotto l'orologio, tenuta il 9 nov
  2026 (archivio 11, «Oggi: il foglio») per la larghezza della pillola: senza, ci sta. La pillola resta dove il
  verdetto è da solo (la barra di Cielo, l'esploratore, l'anteprima delle impostazioni).
- **Il fondo del cielo all'ora d'oro**: il velo sotto il testo prende il rosso del tramonto quanto il cielo
  basso è caldo (`footScrimFor`). Il contratto di DESIGN §3.6 tiene: 5,27:1 nel caso peggiore. Sulla rampa,
  più in alto, le righe perdono il 2-3% di contrasto: detto al committente con le tavole.

**Verificato** su immagini a 360dp, al 160% di testo, sul pieghevole, e con la suite intera e il lint. Nessuna
richiesta in più: 9.1 chiamate a fetch.

## La review grafica delle altre schermate: le correzioni (committente, 25 dic 2026)

**La richiesta.** «Prima fai review di Cielo e Avvisi. Poi mancano anche Impostazioni e altre schermate», e
poi il via al primo passaggio. Viste in italiano a 360dp: Cielo con il catalogo e la pagina di un evento,
Avvisi con le idee e l'editor, Impostazioni, Luoghi, la guida, il primo avvio, la configurazione dei widget.

- **Cielo**: le due righe della notte di luna non si smentiscono più.
- **Avvisi**: il verbo nelle frasi delle regole (**cambia** la scelta del 25 set 2026, «l'italiano si legge
  bene senza»), «sono» per le raffiche e i millimetri, in inglese anche; la card dice «Protezione Civile» e
  la zona sta in fondo, piccola; la fascia del bollettino ha il cielo delle sue ore e non il giallo
  dell'allerta; i disegni accanto al titolo, gli interruttori in una colonna sola.
- **Impostazioni**: «la card Stanotte», che non c'è più dal 16.1; la barra non si tinge scorrendo (**cambia**
  la review del 30 ott 2026); l'anteprima sul colore delle righe.
- **Luoghi e il catalogo di Cielo**: un fondo solo, e i luoghi a segmenti.
- **La configurazione dei widget**: le card del colore di Impostazioni, il nome del colore allineato.

**Da quel che la review diceva cambia una cosa**: la notte di luna tiene due righe, scritte come quelle delle
altre notti, e non una sola: in una la percentuale della luna non ci stava.

**Non visto**: i fogli dell'allerta, dell'Aeronautica, della pioggia e dell'arcobaleno. Nessuna richiesta in
più: 9.1 chiamate a fetch.

**Il secondo passaggio** è nella sezione che segue.

## La review grafica delle altre schermate: il secondo passaggio (committente, 25 dic 2026)

**La richiesta.** Quattro tavole prima e dopo, disegnate dall'app, e «porta nell'app tutte e quattro».

- **Cielo**: «Esplora» è una pillola chiara con il segno della scheda; il cielo della notte di un evento si
  apre dalla sua pagina. **Cambia** il link sotto le righe di «In arrivo» (16.9, archivio 13,
  `13-novembre-12.md`): costa un tocco in più, detto al committente con la tavola.
- **Avvisi**: due righe a interruttore, orari e ultimo scatto di una regola su una riga sola. I dettagli
  tolti erano già tutti nel capitolo Avvisi della guida; la proposta di tenerli «a un tocco» non si è fatta,
  perché la riga è un interruttore e avrebbe voluto un'icona in più.
- **Impostazioni**: la privacy è una riga che si apre, Informazioni sono tre righe, i crediti hanno una
  pagina (`CreditsKey`), con tutte le fonti e i loro link. **Cambia** la card della privacy del 23 set 2026.
- **Il primo avvio**: il cielo dell'app in testa alle tre pagine, d'esempio come quello di Impostazioni, e
  meno parole. **Cambia** «nessuna immagine» (archivio 14, 12 nov 2026).

**Verificato** a 360dp nelle due lingue e nei due temi, al 180% di testo, su un pieghevole e su un telefono
di traverso; la suite intera e il lint. Nessuna richiesta in più: 9.1 chiamate a fetch.

## I testi lunghi e i quattro fogli mai visti (committente, 25 dic 2026)

**La richiesta**: «Prima completa i testi lunghi e i fogli sullo stesso ramo».

- **La guida**: da circa 5 400 parole a 2 600 in italiano (2 700 in inglese), il paragrafo più lungo da 522 a
  118. È uscito quello che le schermate dicono da sole e le istruzioni dei comandi, che VISION §5.7 le
  vietava già; il nastro del giorno ha un titolo suo. Sono rimaste intere le cose che nessuna schermata
  dice: su cosa è un verdetto, cosa un modello non può sapere, le tre nuvole, le due voci sui pericoli
  (con «non sono l'allerta ufficiale») e le fonti. La card di Oggi prometteva «due minuti»: non lo dice più.
- **Le note dei widget**: una riga o due ciascuna, erano fino a quattro.
- **I quattro fogli** (allerta, Aeronautica Militare, pioggia, arcobaleno), disegnati e guardati: pioggia e
  arcobaleno restano com'erano. I due dei pericoli prendono il titolo degli altri (`headlineSmall`), e
  quello della Protezione Civile dice chi e quando sotto il titolo, come l'altro dal 5 dic. La data intera
  e la licenza restano in fondo (decisione dell'11 set 2026).

Nessuna richiesta in più: 9.1 chiamate a fetch.

## La guida a capitoli e la freccia verso l'esterno (committente, 25 dic 2026)

**La richiesta**: allineare Chiaro a quello che si è fatto lo stesso giorno in Passo, Saldo e Tempo, dove i
capitoli chiusi e la freccia esistevano già (in Tempo dal 24 dic).

- **La guida si apre sulla mappa delle tre schermate e su sette titoli chiusi**; un tocco apre un capitolo e
  lascia gli altri come sono. TalkBack sente un titolo, se è aperto, e l'azione per cambiarlo. I testi non
  cambiano. È uno stato della pagina (`rememberSaveable`): tornando dalla guida agli eventi il capitolo è
  ancora aperto.
- **In Impostazioni una freccia in alto a destra** (`ic_outward`, disegnata qui: l'app non porta
  `material-icons-extended`) segna le righe che escono da Chiaro: la lingua, il codice, i crediti. La freccia
  semplice resta a «Dati e riconoscimenti», che apre una pagina dell'app.

**Verificato**: `GuideScreenTest`, nuovo (i titoli chiusi, un capitolo che si apre e si chiude, le due fonti
del capitolo Avvisi); le pagine guardate nei due temi e al 180% di testo; la suite intera e il lint. Nessuna
richiesta in più: 9.1 chiamate a fetch.

## Un'ora sola, una temperatura sola (committente, 25 dic 2026)

**La richiesta.** Dal tablet, sotto «Pioviggine gelata verso le 08:00.»: «Verso le 08:00», «Temperatura da
-1° a -1°»; «non c'è range tra -1 e -1». Proposte le due correzioni, il sì.

- **La temperatura**: quando minima e massima si leggono uguali la riga è «Temperatura -1°». Su un'ora sola
  succedeva sempre, su più ore quando i due estremi si arrotondano allo stesso grado: decide il grado
  scritto, nell'unità del lettore. Una funzione sola per maltempo, pioggia, vento e caldo (`temperatureLine`).
- **L'ora**: un pericolo di un'ora sola non ha più la riga delle ore, che la frase chiusa ha già detto
  (`hoursLine`); nel caldo resta il cosa fare. **Cambia** le righe di 14.6 (archivio 08,
  `08-ottobre-27-28.md`) e i loro gemelli; `notif_detail_hour` e `notif_detail_heat_hour` escono.

**Verificato**: quattro test nuovi in `AlertNotifierTest` (un'ora sola nelle due lingue; più ore, in °C e in
°F; vento e pioggia); la suite intera e il lint. Nessuna richiesta in più: 9.1 chiamate a fetch.

## Un nome solo per la pioviggine gelata, e gli altri «da X a X» (committente, 25 dic 2026)

**La richiesta**: «Puoi sistemare anche quelle due cose, così finiamo bene il lavoro?», le due lasciate dalla
sezione sopra.

- **La frase di Oggi dice la parola dell'ora**: «Pioviggine gelata verso le 08:00», come l'icona e la
  notifica (`Headline.Severe.drizzle`, sul modello di `possible`), nella pagina, nei widget e nei riassunti.
  In corso, un'ora di pioggia gelata nella stessa durata la fa «Pioggia gelata»: il nome più grave.
- **Il grafico della giornata per TalkBack**: «temperatura intorno a 3°» quando i due estremi si leggono uguali.
- **Trovato per strada**, lo stesso difetto nella frase tranquilla della sera: «domani tra 3° e 3°» è «domani
  intorno a 3°».

**Verificato**: quattro test nuovi (il motore, le due frasi, il grafico) e le due righe della frase più lunga
sul widget 4×1; la suite intera e il lint. Nessuna richiesta in più: 9.1 chiamate a fetch.

## Un pericolo, un nome (committente, 25 dic 2026)

**La richiesta**: «Si, allineali come proposto da te», sui tre nomi che la pagina e la notifica davano ancora
diversi alla stessa ora.

- **Dalla notifica alla pagina**: «Temporale forte» (era «Temporale») e «Rovesci forti» (era «Pioggia forte»).
- **Dalla pagina alla notifica**: «Neve fitta» per i rovesci di neve forti, perché «Rovesci di neve» non dice
  che è forte. L'icona e la striscia delle ore tengono la parola dell'ora, «Rovesci di neve».
- **Una tabella sola** (`WeatherText.severe`), letta da tutte e due: `Headline.Severe.word` prende il posto di
  `possible` e di `drizzle`, e le dodici stringhe della frase, copie delle parole delle condizioni, escono.
  **Cambia** la regola della sezione sopra per un pericolo in corso: se nella durata la parola cambia si dice il
  nome generale, che è vero per tutta («Pioggia gelata», «Temporale»). Per la pioviggine non cambia niente.

**Verificato**: due test nuovi (la notifica e la pagina danno lo stesso nome a ogni codice di «Maltempo»; le
parole della frase), le frasi più lunghe in due righe sul widget 4×1; la suite intera e il lint. Nessuna
richiesta in più: 9.1 chiamate a fetch.

## Il backup detto nella riga della privacy, e solo cifrato (committente, 26 dic 2026)

**La richiesta**: se portare qui il backup di Android fatto in Saldo, e controllare il testo della privacy di ogni
app. Il backup c'era già dal 21 set 2026 (archivio 04, «Il backup diventa una decisione, e la riga della privacy
dice quel che succede»).

- **Quel che non era vero**: «Luoghi, avvisi e impostazioni restano sul telefono». Con il backup acceso una copia
  è nell'account Google, e nessuna schermata lo diceva. **Cambia** la decisione dell'archivio 04 di tenere il backup
  fuori dalla nota: rimandava alla guida, che non ne parla. La riga chiusa ora dice chi tiene i dati, quella aperta
  finisce sul backup.
- **Solo cifrato** (`disableIfNoEncryptionCapabilities`): senza blocco schermo Android non ha con che cifrare, e la
  copia nel cloud non si fa. Il passaggio diretto da telefono a telefono non cambia.
- **Le ricerche recenti restano fuori** (`search_history`), dal cloud e dal passaggio diretto: non sono un luogo
  tenuto né una scelta, e su un telefono nuovo non servono.
- **Il resto del testo** è stato riletto contro il codice, ed è giusto: gli indirizzi chiamati sono quelli detti, e la
  posizione che va a Open-Meteo è arrotondata a due decimali.

**Verificato**: `BackupRulesTest`, che tiene le regole a quel che il testo promette, e la riga aperta guardata in
italiano a 360 dp. Nessuna richiesta in più: 9.1 chiamate a fetch. **Non visto qui**: un backup su un telefono.

## La pioggia che gela, e la notte per prima (committente, 26 dic 2026)

**La richiesta.** Da Bellusco, la sera di una pioviggine gelata prevista: ad alcuni di quelli a cui il committente
fa provare l'app «pioggia gelata» crea confusione. Se il termine è giusto, che alternative ci sono, se lo stato va
tenuto. Poi: «Sì, procedi con tutte le modifiche proposte».

- **Il nome**: «Pioggia che gela», «Pioviggine che gela». È il nome dell'Aeronautica Militare; la sua «pioggia
  gelata» sono i granuli di ghiaccio, già solidi quando cadono. «Gelicidio» sta nella guida. «Nebbia gelata» resta.
- **Una possibilità, finché è in arrivo**: il codice è giusto 12 ore su 34, 16 entro un'ora (STATES §11). Lo dicono la
  frase di Oggi, la notifica e il giorno aperto; sulle card «Forse…», perché «Possibile…» spingeva l'ora alla quarta
  riga. La casella dell'ora e il fenomeno in corso tengono il nome semplice. **Cambia** «Un pericolo, un nome» (25
  dic 2026) solo in questo: la tabella resta una, `WeatherText.severeAhead`.
- **Che cosa farne**: «: strade e marciapiedi ghiacciati» dopo la frase della pagina, e la prima riga della notifica
  aperta, «Strade e marciapiedi possono ghiacciare: prudenza».
- **L'icona**: le gocce sopra una lastra di ghiaccio. **Cambia** 14.13 (archivio 08): il cristallo accanto alle gocce
  era quasi il disegno di «Pioggia e neve».
- **La notte per prima** nella frase del giorno aperto: «quasi sereno in serata, pioviggine gelata nella notte, gelo
  al mattino» parlava delle 00 e delle 01 di quel giorno e si leggeva come la notte dopo. **Cambia** l'ordine del 31
  ott 2026 (archivio 10, «La frase del giorno aperto») e il gelo «ultima parte» della 19.3 (archivio 18): il gelo del
  mattino aveva lo stesso difetto e sta con il cielo del mattino; sotto una «nebbia gelata» non si dice, lo dice il nome.

Nessuna misura nuova: quella del codice c'era. **Verificato**: test nuovi sulle frasi nelle due lingue, le righe sulla card 4×1, le
due pagine guardate in italiano a 360 dp, le immagini del README rifatte e uguali; la suite intera e il lint. Nessuna
richiesta in più: 9.1 chiamate a fetch. **Non visto qui**: l'icona e la notifica su un telefono.

## La nebbia del primo mattino (committente, 26 dic 2026)

**La richiesta.** Dalla domanda su chi vince fra nebbia e pioggia che gela: d'inverno una nebbia fra le 6 e le 8 che
poi si alza non entra nella frase del giorno aperto. «Procedi con la correzione della nebbia all'alba, ma prima
rivalutala bene per essere sicuro della correttezza».

**Perché mancava**: il cielo del mattino lo votano le ore di luce (archivio 10, «La frase del giorno aperto»), giusto
per le nuvole e non per una nebbia, che conta anche al buio.

**Il criterio, scritto prima dei numeri**: la clausola entra se è vera almeno quanto il «Nebbia al mattino» che la frase
dice già. **La misura** (`--early-fog`, gli archivi che c'erano, zero chiamate; STATES §11): 48% contro 62%. Come
certezza **non passa**, e il testo proposto («Nebbia all'alba») cambia in due punti:

- **«Possibile»**: vera una volta su due, come il temporale possibile del giorno.
- **«Al primo mattino», non «all'alba»**: una nebbia delle 6 e delle 7 con il sole alle 08:01 all'alba non c'è più.

**La regola**: due ore o più di nebbia fra le 6, le 7 e le 8 con il sole ancora giù, in un mattino la cui parola non è
la nebbia, fino al terzo giorno. «Possibile nebbia al primo mattino, poi sereno al mattino, coperto dal pomeriggio». La
stessa regola senza guardare il sole dice 12 mattine in più e 4 giuste: non scelta. Una nebbia dalle 6 alle 12 resta
«Nebbia al mattino». La frase in cima a Oggi non cambia: la nebbia in arrivo ha il suo gradino, e sotto un pericolo tace.

**Verificato**: la misura; test nuovi sulla regola e sulle frasi nelle due lingue; le immagini del README
rifatte e uguali; la suite intera e il lint. Nessuna richiesta in più: 9.1 chiamate a fetch. **Non visto qui**: un
mattino così sul telefono.

## L'icona del giorno e un'ora sola (committente, 26 dic 2026)

**La richiesta.** Bellusco, alle 19:44: domenica porta l'icona della pioviggine gelata per l'unica ora che ne ha, le 00.
«Sì, procedi con la regola delle due ore: per quali condizioni meteo vale? Ma prima verifica cosa fanno le app meteo
Premium relativamente all'icona del giorno».

**Le altre app**, dalle loro pagine: The Weather Company ha un'icona per il giorno (7–19) e una per la notte; AccuWeather
un'icona per il giorno e una per la notte; Apple un riassunto del giorno e, a parte, il giorno e la notte; Pirate Weather
conta dalle 6 alle 6 e per vento e visibilità chiede metà delle ore di una parte del giorno; Visual Crossing le condizioni
«dominanti o più significative». Nessuna delle prime tre pubblica come sceglie, e nessuna dice un minimo di ore per la
pioggia che gela.

**Vale solo per la pioggia e la pioviggine che gelano** (56, 57, 66, 67). La misura (`--hazard-hours`, zero chiamate;
STATES §11): con un'ora sola viste 1 giorno su 7, con due o più 7 su 8. Pioggia forte e neve forte con un'ora sola sono
giuste 14 su 14, e il temporale d'estate quasi quanto con più ore (68% contro 77%): tengono il giorno. **Cambia** «un
pericolo prende il giorno» (archivio 02, Fase 13b) solo per il ghiaccio.

**Trovato per strada**, e sistemato perché l'etichetta non lo copre più: «Asciutto per i prossimi 7 giorni» sopra un'ora
di pioviggine che gela senza quantità; «Qualche goccia, niente di serio» sotto i millimetri di un giorno che gela, che ora
dice «Può gelare a terra: prudenza».

**Limite**: due ore a cavallo della mezzanotte sono una per giorno, e non prendono nessuno dei due.

**Verificato**: la misura; test nuovi sulla regola, sul mapper e sulle due righe; le immagini del
README rifatte e uguali; la suite intera e il lint. Nessuna richiesta in più: 9.1 chiamate a fetch. **Non visto qui**: un
giorno così sul telefono.

## La review dell'icona e della frase del giorno (committente, 26 dic 2026)

**La richiesta.** «Comincio a essere un po' indeciso su questo lavoro. Troppe modifiche e sembra che ci stiamo
concentrando troppi su pioggia gelata […] fermati e fai una review approfondita delle regole di scelta dell'icona del
giorno e della frase». Poi, sui quattro punti proposti: «Sì, procedi. Sui temporali notturni cosa consigli?».

**Come**: il motore e le frasi veri dell'app sui giorni dei tre archivi, 4 447 righe «domani» lette alle 18:20 e
altrettante frasi in cima alle 7:20 e alle 18:20, com'erano su `main` e com'erano sul ramo. L'impressione era giusta: la
pioggia che gela prende l'icona di 14 giorni su 4 447.

- **Un pericolo si dice delle sue parti del giorno.** Oltre le due clausole la parola più grave prendeva ogni parte in
  cui cade qualcosa: «Neve fitta tutto il giorno» per un'ora, 44 clausole di pericolo su 304. **Cambia** «mai un elenco»
  della frase (archivio 10): si uniscono le clausole degli altri, e quelle dei pericoli solo se sono più di due.
- **L'icona della riga è il giorno dalle 6** (`RestOfDay.icon`), per ogni stato, i temporali compresi: consigliato e
  approvato così. Le app con due icone mettono la notte nella sua; Chiaro ne ha una. Un temporale detto solo prima delle
  6 si è sentito dopo 6 volte su 50. Lo stato del giorno tiene la notte, per la frase, la prossima pioggia, i
  millimetri, i riassunti e le regole. **Cambia** «un pericolo prende il giorno, anche di notte» (archivio 02, Fase
  13b), per il disegno solo. La percentuale di pioggia resta quella del giorno intero, l'unico segno della notte sulla
  riga chiusa.
- **«A tratti»** solo della clausola che lo è (63 frasi), e **«temporali possibili»** non accanto a un temporale nella
  stessa parte (13).
- **Tolte due regole di oggi**, delle sezioni sopra: le due ore di pioggia che gela, troppo specifica e che contava le
  ore del provider e non quelle della striscia, e la nebbia del primo mattino, vera una volta su due. Le misure
  restano in STATES §11 e nello strumento. Restano «Può gelare a terra: prudenza» e tutto il resto.

**Dopo**, gli stessi giorni: i quattro difetti a zero, ogni giorno ha la sua frase (6 non l'avevano), e l'icona di pioggia
è vera il 94%, l'84% e il 95% delle volte dov'era 90%, 75% e 88%; in cambio 73 giorni perdono un'icona che dalle 6
aveva ragione (STATES §11). **Resta**: una frase su dodici oltre i 90 caratteri.

**Verificato**: il confronto qui sopra; test nuovi sull'icona, sui pericoli e su «a tratti»; le
immagini del README rifatte e uguali; la suite intera e il lint. Nessuna richiesta in più: 9.1 chiamate a fetch. **Non
visto qui**: la settimana su un telefono.

## La review delle icone e delle frasi, contro le app premium (committente, 26 dic 2026)

**La richiesta.** «Fai una review completa sulle regole di scelta dell'icona meteo del giorno e delle regole di
creazioni delle frasi nel hero, nelle strisce delle giornate e nei widget. Valuta la correttezza delle scelte in base
all'utilità per l'utente», prendendo spunto dalle app premium. Poi: «Vorrei fare tutti i punti da 1 a 8. Poi valutiamo
bene anche i minori in seconda passata».

**Come**: il motore vero sui tre archivi, letto alle 7:20, 13:20 e 18:20 con sette giorni davanti (4 216 giorni,
12 648 letture), contro i METAR; e i documenti delle altre app. L'icona dalle 6 a mezzanotte ha retto: contro la
finestra 7–19 di The Weather Company vince in ogni stagione. I difetti erano nelle frasi.

1. **Il pericolo di domani ha il suo gradino** (`Headline.DangerAhead`): «Domani possibile temporale nel pomeriggio», e
   quello di stasera letto a colazione. La sera prima di un'icona di pericolo la frase non lo nominava 151 volte su 199:
   ora 22, tutte con qualcosa di più vicino da dire. AccuWeather mette in testa l'evento più notevole del periodo. La
   «prossima pioggia» di un giorno di temporali è «Possibili temporali giovedì».
2. **Il caldo da 35 °C e dopo ogni pericolo.** **Cambia** la 14.6 (archivio 07), che lo diceva da 32 e prima della nebbia: era
   la frase del 57% delle mattine d'estate in Italia, ora del 27%. Anche le righe dei riassunti leggono 35.
3. **La pioggia che torna**: «Pausa verso le 10:00, poi ancora pioggia dalle 15:00», e lo stesso per l'ombrello e per i quarti
   d'ora. Un'ora asciutta sola non è una pausa; la pioggia dell'alba dopo non è un ritorno.
4. **Il temporale in arrivo è una possibilità**, nella pagina, sulle card, nella notifica e nel giorno aperto: giusto entro
   un'ora 161 volte su 370. **Cambia** «Un pericolo, un nome» (25 dic 2026) come la pioggia che gela.
5. **Le card tranquille dicono la prossima pioggia**: «Sereno, pioggia domani». **Cambia** «I widget non cambiano» (archivio 05).
   La finestra, che ha la parola del cielo su una riga sua, tiene la frase del Cielo.
6. **La percentuale è delle ore dell'icona**, dalle 6. **Cambia** la sezione sopra, che la lasciava del giorno intero come
   unico segno della notte sulla riga chiusa.
7. **La riga di oggi ha un disegno notturno** quando restano solo ore di buio, anche sui widget.
8. **Prima quel che cade, poi il cielo**, al massimo tre clausole: «Pioggia in serata, prima quasi sereno». **Cambia** l'ordine
   della frase del giorno aperto (archivio 10); sotto un'icona di cielo resta com'era.

**Deviazioni dal proposto**: «Pioggia possibile» non è un pericolo e non entra nel punto 1; sulle card il temporale di domani
non dice «forte», che spingeva via la parte del giorno; le frasi di quattro clausole restano l'1%, dove due piogge e un
temporale possibile stanno sotto un'icona di cielo.

**Prima e dopo**, con gli stessi numeri: STATES §11, «The sentences after the review». La percepita è ricostruita senza il
sole, e negli archivi non ci sono raffiche: la quota del caldo è un ordine di grandezza, e la burrasca di domani è provata
solo dai test.

**Verificato**: test nuovi sui gradini, sulle frasi nelle due lingue, sulla percentuale, sulla notte della riga di oggi e
sulle righe che le card reggono; le immagini della settimana del README rifatte e guardate; la suite intera e il lint.
Nessuna richiesta in più: 9.1 chiamate a fetch. **Non visto qui**: le card e la settimana su un telefono.

## I minori della review (committente, 26 dic 2026)

**La richiesta**: «procedi con i minori, partendo da «Ombrello» e «Rovesci»», i quattro lasciati dalla sezione sopra.

- **«Qualche goccia», non «Ombrello»** (`AlertEngine.isFewDrops`): un episodio che non farebbe bagnato un giorno, sotto 1 mm e
  tre ore, la soglia con cui la riga della settimana lo dice già. Sta in basso nella scala, prima della pioggia possibile, e se
  più tardi serve l'ombrello si dice quello. Misurato intorno all'ora detta: cade qualcosa l'81% delle volte, più di una pioggia
  debole l'8%; gli ombrelli rimasti 94% e 26%. **La notifica suona come prima**, con le stesse parole e una chiave sua: due
  gocce alle dieci non zittiscono l'ombrello di mezzogiorno.
- **«Qualche goccia nel pomeriggio» sotto un'icona di nuvola**: dalle 6 il registro è quello dell'icona, e la notte che ha fatto
  bagnato il giorno tiene la sua parola. I 24 giorni sono zero. Dal quarto giorno, senza parti, resta com'era.
- **Il temporale di un giorno aperto ha il sole dietro la nuvola** (`RestOfDay.open`, due disegni nuovi): almeno metà delle ore di
  luce né chiuse, né di nebbia, né bagnate. Solo nel giorno, sulla riga e sui widget; un'ora di temporale resta un cielo chiuso.
  AccuWeather e The Weather Company hanno un disegno a parte per lo stesso giorno. **Cambia** «una nuvola e niente sole» (25
  set 2026) per il giorno.
- **Il segno del vento sulla riga chiusa** (`RestOfDay.galeKph`): dalla soglia di «Maltempo» del luogo. **Un segno e non un'icona del
  vento**, come fanno le altre app: il cielo del giorno vale ancora il suo disegno. **Cambia** «la riga del giorno non cambia
  per il vento» (14.7, archivio 07). Non sui giorni dei widget, che sotto l'icona non hanno una riga.

**Non fatto, visto per strada**: la pioggia di un giorno per lo più aperto ha ancora la nuvola chiusa (83 giorni su 844).

**Verificato**: test nuovi sulle gocce, sul registro, sul giorno aperto, sulla burrasca e sui disegni; le righe guardate a 360 dp in
chiaro, in scuro e al 130% di carattere; la suite intera e il lint. Nessuna richiesta in più: 9.1 chiamate a fetch. **Non visto
qui**: un telefono; la burrasca non è misurata, gli archivi non hanno raffiche.

## Le poche gocce tacciono, e la pioggia con il sole (committente, 26 dic 2026)

**La richiesta**: «fai tacere la notifica per poche gocce e sistema l'icona della pioggia», le due cose lasciate aperte dalla
sezione sopra.

- **La notifica «Pioggia in arrivo» non suona per poche gocce** (`AlertEngine.isFewDrops`). **Cambia** la sezione sopra, dove
  suonava con le parole giuste: quelle parole e la loro chiave escono. L'ombrello dello stesso mezzo giorno suona come prima.
- **La pioggia di un giorno per lo più aperto ha il sole dietro la nuvola**: il disegno dei rovesci, che c'era, sulla riga e sui
  widget (83 giorni su 434 di pioggia o pioviggine). La parola resta quella della pioggia, e l'ora resta a cielo chiuso.
- **Anche la neve** (committente, lo stesso giorno, «sistema anche la neve»): il disegno dei rovesci di neve, 5 giorni su 53.

**Verificato**: test aggiornati sulla notifica e sui disegni; le immagini del README rifatte e uguali; la suite intera e il lint.
Nessuna richiesta in più: 9.1 chiamate a fetch.

## Le probabilità si possono combinare, e una fetta non blocca tutto (committente, 27 dic 2026)

**La richiesta.** Una review delle regole con l'occhio di un meteorologo, poi: «vorrei ritoccare anche il codice per
renderlo aderente all'adeguamento delle regole». Due regole cambiano.

**1. Il divieto di media vale per le quantità, non per le probabilità.** Il motivo scritto («la media di due piogge è una
pioviggine che nessun modello ha previsto») è dei millimetri. **Cambia** la decisione 2 della Fase 18 (archivio 17) e la
riga di `CLAUDE.md`: una probabilità si può combinare, con la sua misura, come ogni altro numero.

**2. Una fetta che peggiora non chiude da sola uno step.** La media della temperatura (18.2) è uscita per la sola minima
estiva in pianura padana. Il criterio si scrive **per grandezza**, con un **margine di peggioramento tollerato** deciso
prima dei numeri («Le misure», in testa a questo file). Non riapre la 18.2: sceglierne ora un pezzo sugli stessi dati è
quel che la regola vieta. Il suo passo è in «Da decidere».

### La percentuale del giorno: il criterio, scritto prima dei dati

La riga della settimana stampa la più alta delle ore dalle sei. Il giorno può bagnarsi in una qualunque delle sue ore:
la più alta è il minimo di quel che può essere, non la stima. Sui tre archivi già visti (4 770 giorni) dice 52% dov'era
scritto 20-40%.

**La regola**: se fra quelle ore una è bagnata per il modello (≥ 0,1 mm a ≥ 20%, la regola 3 di STATES), la percentuale
è a metà fra la più alta e 100: l'ensemble è un voto, il modello di casa l'altro. Altrimenti resta la più alta. **Solo oggi
e domani**: quell'ora vede pioggia nel 79% e nel 78% dei giorni in pianura padana al giorno 1 e 2, poi nel 62% (49%
d'estate); altrove 88%, 87%, 79%.

**Scartata sugli stessi archivi**: la pioggia di IFS e UKMO come voti in più. Con lo stesso pavimento guadagna meno
dell'1% e costa 0,4 chiamate.

**Il criterio**, su due stagioni che nessuno ha guardato (1 feb – 31 mag e 26 ott – 24 dic 2026, 26 aeroporti,
`tools/measure_day_chance.py`, ~335 chiamate, pochi minuti). Entra se:

- (a) il Brier su «cade qualcosa in un'ora o più» scende di almeno il 3% sull'insieme;
- (b) nessuna delle quattro fette (stagione, pianura padana o altrove) sale di più di 0,003;
- (c) nei giorni con un'ora bagnata, detto e visto distano al più 5 punti.

### L'esito: entra

Quattro fette su quattro migliorano, 4 672 giorni (la tabella in STATES §11, «The day's chance»):

- (a) il Brier scende del 5,9% (0,1144 → 0,1076): **sì**;
- (b) nessuna fetta sale: **sì**;
- (c) nei 1 507 giorni con un'ora bagnata detto 92%, visto 91% (prima diceva 83%): **sì**.

**Dove non guadagna**, scritto in STATES: sulla pioggia di due ore o più il punteggio è pari, e in pianura padana in
primavera e d'estate peggiora; oggi dopo le 21 dice un po' troppo. **Un costo visivo**: le nuvole con il 50% o più accanto passano da
300 a 424 giorni su 4 770, e piove come prima, il 67% delle volte.

- **Il codice**: `RestOfDay.chancePct` con `near`, solo la riga di oggi e di domani. Ore, icona, notifiche, riassunti e
  regole del lettore leggono i numeri di prima.
- **Deviazione**: il download è passato a un runner (`Measure day chance`), perché l'indirizzo del container condiviso
  aveva finito le chiamate del giorno. Nessuna richiesta in più nell'app: 9.1 chiamate a fetch.

**Verificato**: test nuovi sulla regola e sul terzo giorno; la suite intera e il lint; due immagini del README rifatte e guardate (domani 93% → 97%). **Non visto qui**: la settimana su un telefono.

## La nebbia è una possibilità, e i pollini dei prossimi giorni (committente, 27 dic 2026)

**La richiesta.** I punti 3 e 4 dell'ordine consigliato dalla review delle regole.

**Un fatto o una possibilità: sei volte su dieci.** Una frase afferma quel che arriva se è vera almeno sei volte su dieci,
la soglia che la regola 4 usa già; sotto dice «possibile» (STATES §7, la tabella). Guardate tutte, una sola era fuori posto: la
**nebbia in arrivo**, vista nella parte del giorno detta il 42% delle volte (305 su 730, `--fog-ahead`, zero chiamate).

- «Possibile nebbia in serata», «Possibile nebbia gelata domattina» (sulle card «Forse…», come la pioviggine che gela).
  **Cambia** «Nebbia in serata» del 13 dic 2026 (archivio 23), che aveva visto lo stesso numero e deciso solo la parte del giorno.
- Nella frase del giorno aperto «possibile nebbia al mattino», anche se il mattino da solo passerebbe (63%): conta le nebbie
  che la notte ha già fatto, e una che comincia al mattino si vede il 37%. Due certezze sulla stessa pagina no.
- Restano un fatto la nebbia in corso e il giorno tutto di nebbia. Il gelo del mattino non diventa una possibilità: «gelo al
  mattino con possibile nebbia». Davanti a un cielo «prima» non si scrive: «prima possibile nebbia» è un'altra cosa.
- L'ordine della scala non cambia: una nebbia gelata viene ancora prima del gelo della notte, che resta nel numero dell'hero.
- **Fuori dalla regola, detto in STATES**: le ore della striscia, la burrasca mai misurata, la prossima pioggia oltre il quinto
  giorno in pianura padana.

**I pollini di oggi e dei due o tre giorni dopo** (`POLLEN_DAYS` 4, `DailyForecast.pollen`): una riga nei fatti del giorno aperto,
«Pollini alti: graminacee e alberi», da «moderati» in su come l'UV, con la pianta al suo livello. Sotto non si scrive: uno zero
di un giorno avanti è quel che un feed vuoto sembrerebbe. Il riquadro legge oggi per data, così un rapporto di ieri non dice i
pollini di ieri. Quanti
giorni lo decide l'ora della corsa: alle 9 del 27 dic il quarto aveva 2 ore su 24, e sotto le dodici un giorno non ha una
media e non si scrive. **Peso invariato**: nove variabili, i giorni non pesano fino a quattordici; 9.1 chiamate a fetch. **Non
misurato**: quanto il modello sbagli a tre giorni, perché dei pollini il provider non tiene le corse passate.
**Non fatto**: la qualità dell'aria dei prossimi giorni, che chiede il monossido ora per ora come testimone e un decimo di chiamata.

**Verificato**: test nuovi sulla nebbia nelle due frasi, sul gelo accanto, sui pollini per giorno e sulla riga; due test che
affermavano la nebbia di domani come un fatto, aggiornati; la suite intera (2 684, nessuno fallito) e il lint; le immagini del README
rifatte e uguali; la richiesta dell'aria provata dal vivo a Milano. **Non visto qui**: un telefono, e una stagione di polline.

## Le raffiche e il caldo: la misura (committente, 27 dic 2026)

**La richiesta.** «Sì, parti così. La misura se ritieni che sia corretta approvala tu e lanciala.» Sono i due pericoli che
suonano con una soglia che ha una fonte (14.6 e 14.7, archivio 08) e nessuna verifica: quella misura contava le notifiche.

**I dati** (`tools/measure_gales_heat.py`, workflow `Measure gales and heat`, ~4 000 chiamate su un runner, meno di un'ora):

- **le raffiche** di `best_match`, il giorno 1 e quel che si diceva il giorno prima, in 41 aeroporti (i 26 di sempre e 15
  dove il vento conta, Trieste, Genova, Olbia, Trapani, Marsiglia) e in 14 stazioni di MeteoSwiss; ott 2025 – apr 2026
  per scegliere, giu – 24 dic 2026 per controllare;
- **il caldo** nelle 27 città dei bollettini del Ministero della Salute, tre estati: per ora solo la previsione.

### I criteri, scritti prima dei numeri

**Le raffiche**, per giorno del luogo: detto è una raffica alla soglia (70 km/h), visto è una raffica di 70 km/h. Il METAR
guarda dieci minuti ogni trenta e vede meno: la sua soglia è 70 per **k**, il rapporto mediano fra il massimo del METAR e quello
di MeteoSwiss a Zurigo e a Ginevra nei giorni da 50 km/h in su. **k si calcola per primo**, e non dalle previsioni.

- (a) **un fatto o una possibilità**: se i giorni detti sono visti meno di 6 volte su 10, la frase e la notifica dicono
  «possibili raffiche»; lo stesso, da sé, per il giorno prima («domani»);
- (b) **la soglia** cambia solo se un'altra fra 60 e 100 alza il CSI di almeno 0,03 nel primo periodo **e** nel secondo, e in
  nessuna fetta (Italia, resto d'Europa, Svizzera) lo abbassa di più di 0,02;
- (c) **il numero**: se la raffica detta è fuori da quella vista di più del 15% (mediana, sui giorni detti), «fino a» si rivede.

**Il caldo**, per giorno e città: la verità è il livello 2 o 3 del bollettino. Candidate: la percepita da 33 a 40 per due ore; la
stessa al secondo giorno di fila; la stessa con una notte che non scende sotto 20, 22 o 24 °C; la temperatura media del giorno.
Si sceglie sul 2024 e il 2025 e si controlla sul 2026. Entra se il CSI sale di almeno 0,05 e nessuna fetta (nord, centro, sud e
isole) lo perde di più di 0,05. **I bollettini mancano ancora** (arrivati lo stesso giorno, sotto): il sito del Ministero respinge gli accessi automatici, e
l'archivio in CSV di onData sta in un repository che la sessione non può leggere. Senza, la regola del caldo non si tocca.

### L'esito: le raffiche restano come sono, il caldo aspetta

Dati interi: 55 stazioni, 22 907 giorni, 27 città (STATES §11, «The gales»).

- (a) **La burrasca resta un fatto**: dei giorni detti è vista l'82% (k 0,81), il 77% detta il giorno prima.
- (b) **La soglia resta 70, e qui il criterio passava**: con il k scritto prima, 0,81, i 60 km/h alzavano il CSI in tutti e due i
  periodi senza abbassarlo in nessuna fetta. Non li metto, e il motivo è un difetto del mio criterio: k sceglieva i giorni sulla stazione vera, che
  lo abbassa. Scelti sui due, è 0,83–0,89; a 0,88 i 60 perdono in Italia, a 0,95 vince 70, e in Svizzera, dove k non serve, il
  guadagno è zero e 0,03. Suonerebbe due volte e mezzo tanto. Per riaprirla serve il massimo orario vero in Italia.
- (c) **«Fino a» tiene il suo numero**: visto su detto 1,09, e 1,01 con k 0,88.
- **Il limite vero è il contrario di quello che si temeva**: non i falsi allarmi ma i silenzi, fra una burrasca su due e due su tre.
  In pianura padana è debole da tutte e due le parti: 27 giorni detti, 10 visti.

**Il caldo suona spesso**: il 29% dei giorni d'estate nelle 27 città, a Roma il 49% (57, 40 e 76 giorni nelle tre estati), a Milano
il 31%; l'85% sta in serie di tre giorni o più, e ogni giorno ha la sua notifica. Se abbia ragione lo dicono solo i bollettini,
quindi **la regola non si tocca**; se debba suonare ogni giorno di una serie è una scelta di prodotto, da decidere.

**Niente cambia nell'app**: 9.1 chiamate a fetch, nessuna notifica diversa.

## Il caldo contro i bollettini (committente, 27 dic 2026)

**Da dove nasce.** La misura qui sopra aspettava i livelli del Ministero della Salute; il committente ha autorizzato la lettura
dell'archivio di onData (CC-BY 4.0). L'estratto 2024–2026 sta in `tools/measurements/heat-bulletins.csv`, con la fonte in testa.

**L'esito: la soglia resta 35 °C per due ore** (STATES §11, «The heat»). È la migliore delle 43 provate sugli anni di scelta (CSI
0,49), e nel 2026 nessuna la supera dei 0,05 chiesti: la più alta fa 0,57 contro 0,56. Giusta il 63% delle volte, quindi un fatto;
suona nell'84% dei giorni di livello 3. Il sospetto della review, che una soglia nata per l'indice del DWD non reggesse su questo, **è
smentito dai numeri**; e la durata e la notte, che la review diceva mancanti, provate non aggiungono.

**Dove non regge**: una soglia sola per tutte le città. Reggio Calabria 20% di giorni giusti, Messina 22%, Napoli 33%; Campobasso ne dice
33 su 108. È il passo da fare su un'estate nuova, in «Aperto».

**La notifica, ogni giorno o no**: da decidere, con questi numeri (27 città, tre estati; una serie a rischio è annunciata se suona in
uno dei suoi giorni o il giorno prima):

| La notifica suona | Per estate | Roma | Milano | Serie a rischio annunciate |
|---|---:|---:|---:|---:|
| ogni giorno (oggi) | 34 | 58 | 37 | 86% |
| all'inizio, e quando passa 38 °C | 9 | 8 | 10 | 66% |
| **lo stesso, con un richiamo ogni tre giorni** | 15 | 23 | 17 | **82%** |

**Fatta** (committente, lo stesso giorno: «sì, procedi con il richiamo ogni tre giorni»), `AlertEngine.HEAT_QUIET_DAYS`. **Cambia** «una per
giornata di caldo» della 14.6 (archivio 08).

- **Deviazione, in meglio**: la tabella chiede se ieri era caldo, e il motore non lo sa, legge solo le ore da adesso. La regola
  scritta guarda quando ha suonato: mai due volte in tre giorni, salvo il primo a 38 °C percepiti per due ore. Misurata prima di
  scriverla (`--heat`): 15,2 notifiche per estate, Roma 23, Milano 17, l'83% delle serie a rischio.
- L'impronta porta «:38» quando ha suonato a quel livello; quelle già scritte sul telefono si leggono come prima.
- La frase di Oggi, le card e i riassunti dicono il caldo ogni giorno, come prima.

## Il radar: R1, la misura (committente, 27 dic 2026)

**La richiesta.** «Procedi con la misura del radar»: il punto 5 della review delle regole, l'R1 scritto il 22 nov 2026 (archivio 17,
«Il radar: valutato, da decidere»). La voce era sparita da «Da decidere» senza una decisione.

**Cambia la strada, in meglio.** R1 chiedeva settimane di raccolta da LibreWXR, da concordare con chi lo tiene. Esiste ora un archivio
pubblico del mosaico della Protezione Civile, **IT-DPC-SRI** (Franch et al., feb 2026; 2010–2025, 1 km, ogni 5 minuti, CC BY-SA 4.0):
sei mesi già passati, nessuno da disturbare. `tools/measure_radar.py`, workflow `Measure radar`, ~8 800 immagini e ~320 chiamate a Open-Meteo.

**Le condizioni vere**: l'immagine è di 10 o 20 minuti prima, come sul telefono. 24 aeroporti italiani, giugno–agosto e
ottobre–dicembre 2025. La verità è il METAR: cade qualcosa alla stazione, adesso. L'app è il suo hero: il quarto d'ora dove
`best_match` lo calcola, l'ora dove è tagliata in quattro, bagnato da 0,1 mm/h a ≥ 20%.

### Il criterio, scritto prima dei numeri

Si sceglie su giugno, luglio, ottobre e novembre; si controlla su **agosto e dicembre**. Le regole: il radar da solo, il radar o l'app, il
radar dove vede e l'app altrove; con 0,1, 0,2, 0,5 e 1 mm/h, sul pixel, su 3 e su 5 km. Vince il CSI più alto nei mesi di scelta.
**R2 («Piove adesso» dal radar) si propone solo se**, nei mesi di controllo:

- (a) il CSI sale di almeno **0,10** sull'hero di oggi;
- (b) né la pianura padana né il resto d'Italia scendono, e nessuna delle due stagioni;
- (c) quando dice pioggia ha ragione almeno quanto l'app, con tre punti di tolleranza.

Si stampano senza decidere: quanto spesso il radar non vede il luogo; la pioviggine che non sente; e la stessa immagine letta come
previsione a 30 e 60 minuti contro i quarti dell'app, che è la domanda di R3.

## I testimoni ogni tre ore (committente, 27 dic 2026)

**La richiesta.** «Intanto procedi con i testimoni ogni tre ore», il punto 2 della review; la loro pioggia ne era già uscita («Le
probabilità si possono combinare»).

- **Perché**: IFS e UKMO hanno una corsa ogni sei ore, e a ogni aggiornamento pesavano 2,8 chiamate su 9,1. Il limite gratuito è
  per indirizzo, e dietro un operatore mobile l'indirizzo è di molti.
- **Il peso**: 9,1 l'aggiornamento che li chiede, **6,3 quelli in mezzo, 7,2 in media** con un lavoro ogni ora. Un luogo passa da circa 218
  a 174 chiamate al giorno, un quinto in meno.
- **La trappola, evitata**: l'app riconosce un testimone che è `best_match` stesso dai numeri uguali. Con un `best_match` nuovo e i
  testimoni di prima non sarebbero più uguali, e a Londra o a Oslo quel modello avrebbe votato due volte. Accanto ai testimoni si tiene
  il `best_match` con cui sono arrivati (`WitnessedBestDto`), e il confronto legge quello.
- **Deviazioni, in meglio**: chiesti di nuovo subito quando non coprono le ore della previsione (il giorno dopo, il cambio dell'ora);
  tenuti fino a sei ore se la risposta non arriva, dove prima un'ora senza risposta era senza nebbia. Due ore e tre quarti, non tre,
  perché un lavoro ogni ora non aspetti la quarta.
- **Non misurato**: KNMI ha una corsa ogni ora, e il suo voto può essere più vecchio di tre. Nessun archivio tiene una corsa per età.

**Verificato**: cinque test nuovi (il doppio voto, la cadenza, il `best_match` tenuto, le ore che non coincidono, la risposta che manca).
**Non visto qui**: un telefono.
