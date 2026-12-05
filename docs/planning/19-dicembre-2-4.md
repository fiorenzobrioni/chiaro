# PLANNING, archivio 19: 2-4 dicembre 2026: la brina rifinita, i livelli dell'Aeronautica Militare (Fase 20), e la Fase 21 pianificata

> Congelato il 4 dic 2026: un periodo chiuso del registro, spostato qui da `PLANNING.md`
> senza cambiarne una riga. Non si modifica. Il piano vivo è [`PLANNING.md`](../../PLANNING.md);
> l'indice di tutti i titoli è [`README.md`](README.md). Qui stanno la review di controllo della
> Fase 19 e le correzioni, la brina senza disegno, nella frase della sera e sulla riga di domani, e
> vista dal vivo; la sonda del 3 dic senza allerte; la **Fase 20**, i livelli dell'Aeronautica
> Militare accanto all'allerta della Protezione Civile, intera: la decisione del 9 settembre che
> cambia, le misure, i sei passi (20.1 la fonte e Oggi, 20.2 Avvisi, 20.3 la notifica e il gradino
> nella frase, 20.4 i widget, 20.5 la sonda e la registrazione, 20.6 la chiusura con le condizioni
> di MeteoAlarm) e le prove sul telefono dello stesso giorno; e la **Fase 21**, «La giornata»,
> pianificata con i suoi otto step e non iniziata.

---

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

## 20.6 — La chiusura della Fase 20: le condizioni di MeteoAlarm, il testo dell'emittente, un foglio più corto (committente, 4 dic 2026)

Chiesto dal committente il 4 dic 2026: «Fai push e poi parti con l'ultimo punto 20.6 e chiudiamo
la fase». Il passo («Fase 20», «I passi») chiedeva le condizioni d'uso di MeteoAlarm rilette, il
testo dell'emittente nel foglio se regge, le immagini del README se c'è qualcosa da mostrare e la
rilettura.

### Le condizioni d'uso, rilette

Lette il 4 dic 2026 dalla pagina «Terms and conditions» di meteoalarm.org, aggiornata il 15 mar
2024 (il sito è un guscio JavaScript: il testo viene dall'API dei suoi contenuti,
`cms-visualization.meteoalarm.org/api/v1/content-pages/terms-and-conditions`). Il §5 concede l'uso
alle condizioni della CC BY 4.0, con requisiti in più. Ecco quel che chiedono e quel che l'app fa:

- **L'informazione modificata va ridistribuita insieme a quella non modificata.** L'app trasforma
  i livelli in parole sue («Livello giallo per nebbia»). Mancava il testo dell'emittente: ora c'è
  (sotto).
- **Con un paese solo va nominato il servizio nazionale**: «Aeronautica Militare» sta sulla riga,
  nel foglio, nella notifica e su Avvisi, dal 20.1.
- **L'ora di emissione**: nel foglio («Servizio Meteorologico dell'Aeronautica Militare, tramite MeteoAlarm · emesso il
  4 dicembre 2026, 11:18») e nella
  notifica espansa, dal 20.1 e dal 20.3.
- **Un'applicazione Internet rimanda a www.meteoalarm.org**: il bottone del foglio e la riga delle
  fonti in Impostazioni, dal 20.1.
- **La ridistribuzione operativa è in tempo reale**: ritardo medio sotto i 5 minuti, mai sopra i
  10. Il lavoro periodico guarda il feed al più una volta l'ora: per una pagina aperta non
  bastava. Ora la pagina guarda di nuovo ogni dieci minuti (sotto).
- **Una frase obbligatoria sui ritardi**, data in inglese: «Time delays between this website and
  the www.meteoalarm.org website are possible…». Ora sta nel foglio e nella guida (sotto).

Il §3 (la responsabilità) non chiede niente all'app. Il CAP stesso dice, nel suo `description`, che
i livelli non sono le allerte ufficiali, e l'app lo dice da sempre.

### Le decisioni del committente

- **Dieci minuti a schermo** (domanda di questa sessione, risposta «10 min a schermo»): una pagina
  che mostra i livelli, Oggi o Avvisi, guarda di nuovo il feed ogni dieci minuti finché resta
  aperta. Il lavoro periodico resta all'ora.
  - Il conto è sui server di MeteoAlarm, non su Open-Meteo: la testa dell'Atom (2–8 KB) quando non è
    cambiato, il feed intero (circa 12 KB) e i CAP nuovi quando lo è. Il peso di una sincronizzazione su Open-Meteo resta 9,1 chiamate.
  - Una notifica può quindi arrivare fino a un'ora dopo l'emissione. La frase sui ritardi lo
    copre, e ascoltare più spesso in background costerebbe batteria a tutti per un giallo.
- **Il testo dell'emittente: descrizione e istruzione** («Va bene come dici al punto 1:
  Descrizione e istruzione»).
- **«Cosa vuol dire» nel foglio**: «mi sembra troppo verbosa e vederla ogni volta che si apre la
  scheda può annoiare. Si può fare diversamente o mettere qualcosa di sintetico? Se pensi sia
  meglio lasciare cosi dimmelo tranquillamente.» **Accorciata, non tolta.** Erano tre righe; ora
  sono due frasi: «Quanto sarà intenso il fenomeno sull'intera regione. Non è l'allerta
  ufficiale, che è quella della Protezione Civile.»
  - Perché non tolta: è l'unica riga del foglio in cui l'app spiega il livello con parole sue, e
    tiene le due cose che sono la sua regola (la regione intera, e non l'allerta).
  - Perché più corta: il testo dell'emittente ora dice per esteso, sotto, che i livelli non sono
    le allerte ufficiali, e il resto del vecchio paragrafo lo ripeteva.
- **Nella notifica** («Nella notifica come vedi nello screenshot però è un po troppo e non la
  metterei affatto»): **tolta**. Lo screenshot del committente mostrava la vista espansa tagliata
  dal sistema dentro quel paragrafo, con la fonte e l'ora di emissione mai visibili. Ora la vista
  espansa è una riga per finestra, poi la fonte. Il titolo dice già «Livello» e mai «Allerta», e
  il foglio dice il resto a un tocco.

### Cosa c'è

- **Il testo dell'emittente nel foglio**, sotto il divisore, piccolo (`bodySmall`, in
  `onSurfaceVariant`), con il titolo «Il testo dell'Aeronautica Militare». Sono il `description` e
  l'`instruction` del CAP come sono scritti, nella lingua dell'app quando il CAP ce l'ha (ha
  l'italiano e l'inglese), altrimenti in inglese, altrimenti nella prima che c'è. In italiano:
  - il `description`: «Sono previsti fenomeni meteorologici di moderata intensità», con la sua
    nota fra parentesi;
  - l'`instruction`: «STARE (RIMANERE) ATTENTI. Tenersi aggiornati…».

  Un testo per livello ancora in vigore, il più alto per primo, dall'emissione più recente; la
  parola del livello sopra ciascuno solo quando sono più d'uno. **Non si mostrano `event` e
  `headline`** («Giallo Nebbia Allerta», «Allerta Nebbia Giallo per l'Italia - …»): dicono
  «Allerta», che questa superficie non dice mai, e non aggiungono niente che la riga non dica già.
  Senza testo scritto non c'è il blocco.
  - Nel modello: `CapInfo` prende `language`, `description` e `instruction`; `AwarenessNotice`
    prende i suoi `texts`; `PlaceAwareness` prende `issuerTexts`. `OfficialWarningStore` li
    salva, perché il foglio si apre anche senza rete.
- **La frase sui ritardi**, sotto la fonte. È quella delle condizioni, con «questa app» per «this
  website»: «Sono possibili ritardi tra questa app e il sito www.meteoalarm.org. Per le
  informazioni più aggiornate pubblicate dai servizi meteorologici nazionali che vi partecipano,
  consulta www.meteoalarm.org.» In inglese è la frase originale. Una versione breve sta nella
  guida, accanto alle fonti, e un'altra nei crediti del README.
- **Il passo della pagina**: `AwarenessFetchPolicy.OnScreen`, dieci minuti, accanto a `Every`,
  l'ora del lavoro periodico. `shouldFetch` prende il passo come parametro. `WarningRefresh`, che
  è la richiesta di una pagina, lo passa ad `AwarenessStep`.
  - **Oggi** chiede di nuovo sul suo tick del minuto, quando sono passati dieci minuti dall'ultima
    richiesta.
  - **Avvisi**, che finora non chiedeva niente e leggeva solo quel che c'era, ora chiede
    all'apertura e ogni dieci minuti finché è guardata.
  - **In risparmio energetico** nessuna delle due chiede di nuovo, una volta che ha una lettura in
    mano, come le altre riletture di Oggi.
- **DESIGN §8.13b** riscritto per il foglio, la notifica e il passo; aggiornati VISION §5.2, il
  CHANGELOG, CLAUDE.md («Two voices») e i crediti del README.

### Il README

**Nessuna immagine nuova**: la registrazione di Milano non ha livelli dell'Aeronautica, e la regola
del README vieta i dati inventati. La riga sui livelli c'è già dal 20.1, fra le funzioni, nella
tabella delle fonti e nei crediti; ai crediti si aggiunge la frase sui ritardi. Un'immagine si
potrà fare con una registrazione nuova in un giorno di giallo, che è un cambiamento suo
(«README screenshots», «Re-record the data»).

### Una correzione al 20.5

Il 20.5 scrive «MeteoAlarm non ha un archivio libero». Cercando le condizioni d'uso nel codice del
sito è comparso un indirizzo `archive.meteoalarm.org/api/v1`, che il sito sembra usare per gli
utenti registrati. **Non è stato provato**, e non si sa se è libero né cosa tiene. La frase del
20.5 va letta come «nessun archivio libero trovato»: se quell'API desse il passato senza
registrazione, la misura del 20.5 potrebbe partire dagli inverni passati invece di aspettare tre
settimane. Va guardato prima di leggere la misura, nella sua casella.

### Come è stato verificato, e cosa no

- **I test**:
  - `AwarenessSourceTest`: il CAP registrato dà descrizione e istruzione come sono scritte, in
    tutte e due le lingue, e il negozio le salva e le rilegge.
  - `AwarenessEngineTest`:
    - una pagina guarda di nuovo dopo dieci minuti, il lavoro dopo un'ora;
    - un testo per livello, il più alto per primo, dall'emissione più recente;
    - nessun testo, nessun blocco.
  - `AwarenessNotifierTest`: la vista espansa ha cinque righe e nessuna dice «Cosa vuol dire».
  - Passano anche `AwarenessStepTest`, `AwarenessTextTest`, i test di `AlertsViewModel` e di
    `TodayViewModel`, e la suite intera con il lint.
- **Il foglio disegnato** in Robolectric, in italiano e in inglese, di giorno, con il CAP vero
  della nebbia in Emilia-Romagna del 3 dic 2026: guardato.
  - L'ordine: la regione, il fenomeno con le due finestre, «Cosa vuol dire» in due frasi, il
    divisore, il testo dell'Aeronautica, la fonte con l'ora, la frase sui ritardi, il bottone.
  - Il disegno di notte non è riuscito: una classe di prova accetta un solo `setContent`. Usa gli
    stessi ruoli di colore del giorno.
- **Non fatto**: il telefono (la casella sotto), e un passo di dieci minuti visto dal vivo contro
  i log di rete.

### La Fase 20, chiusa

Sei passi in un giorno, sul ramo `claude/aeronautica-avvisi-4dic` (PR #197):
- 20.1, la fonte, il modello e Oggi;
- 20.2, Avvisi che dice anche l'assenza;
- 20.3, la notifica e il gradino nella frase;
- 20.4, i widget;
- 20.5, la sonda e la registrazione;
- 20.6, questa chiusura.

Restano aperte quattro prove sul telefono (20.1 il segno nuovo e la scadenza, 20.3, 20.4, 20.6) e
la misura del 20.5, che comincia dal merge. Il registro aveva passato le 1 000 righe e la fase è
chiusa: si archivia qui (archivio 19).
