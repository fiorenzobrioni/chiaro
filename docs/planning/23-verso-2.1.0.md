# PLANNING, archivio 23: 12-15 dicembre 2026: il gelo e la nebbia nella frase, la review della frase del giorno e il suo piano, le card la sera, la percepita nell'hero, la review del README, e la 2.1.0

> Congelato il 15 dic 2026: un periodo chiuso del registro, spostato qui da `PLANNING.md`
> senza cambiarne una riga. Non si modifica. Il piano vivo è [`PLANNING.md`](../../PLANNING.md);
> l'indice di tutti i titoli è [`README.md`](README.md). Qui stanno, dopo l'archivio 22: «Gelo
> stanotte» della sera che gela già, il gelo dopo la nebbia e la nebbia gelata, «Gelo stamattina»
> prima della nebbia che viene dopo, gelo e brina nelle notifiche; la frase del giorno dopo la
> review, con le sei correzioni, la brina misurata e il piano dei punti rimasti portato in fondo (i
> passi senza misure nuove, le misure, la sessione sul runner, la chiusura); il gelo senza l'ora
> della minima; le card con la coppia della sera, a numeri e poi a parole; la percepita accanto
> alla parola del cielo nell'hero; il telefono del committente rimisurato; la review della PR
> #230; la review del README contro l'app, con l'aria del riepilogo; e la 2.1.0.

---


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
