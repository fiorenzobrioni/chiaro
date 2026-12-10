# PLANNING, archivio 21: 7-10 dicembre 2026: le notifiche che restano vere e se ne vanno da sole, il nome della località e il numero sulle card, la frase del mattino, il gelo e la brina nella frase

> Congelato il 10 dic 2026: un periodo chiuso del registro, spostato qui da `PLANNING.md`
> senza cambiarne una riga. Non si modifica. Il piano vivo è [`PLANNING.md`](../../PLANNING.md);
> l'indice di tutti i titoli è [`README.md`](README.md). Qui stanno, dopo l'archivio 20: la
> notifica dell'Aeronautica che parla da adesso, le notifiche degli avvisi che restano vere finché
> restano nel pannello e ogni notifica che se ne va quando quel che dice è finito, con la loro
> review; sulle card, il nome della località all'altezza delle etichette della famiglia, la frase
> che non si taglia più per massima e minima, il margine basso come quello alto e il nome intero
> con il segno della posizione, il numero al tetto della famiglia con l'icona più grande e i gradi
> ad anello, l'icona centrata sulle cifre; la card dell'Aeronautica che resta sulla pagina della
> posizione e i sette punti della sua review; la frase del mattino e il gelo della sera, con il
> picco del giorno e mezzogiorno che dividono la frase, e la parola di adesso sulle card; le prove
> sul telefono chiuse il 9 dicembre; la brina di Cavenago verificata e la variante del mattino
> misurata, che non vince; e la review di gelo e brina nella frase: l'ora dopo l'alba, il picco
> del giorno intero, «Gelo, più intenso verso le…» e «Gelo domattina», la brina del mattino e
> sulle card, sempre «brina stanotte» e il cambio del cielo dopo la brina.

---


## La notifica dell'Aeronautica parla da adesso (committente, 7 dic 2026)

Il committente: «Verifica il testo delle notifiche relative alle allerte dell'Aeronautica. Mi
sembra di aver visto nel testo riferimento ad allerte passate: ad esempio una notifica con
ieri... oggi... domani... Penso sia corretto così o meglio non visualizzare le passate? Verifica
anche nelle allerte della protezione civile».

**Cosa succedeva.** Nessun livello finito arriva alla notifica: il motore lascia cadere un avviso
alla sua scadenza (`AwarenessEngine.read`). Il «ieri» era una finestra **ancora in corso**, detta
intera con la forma del foglio. È il caso di ogni mattina di nebbia, e il feed registrato il 4 dic
2026 lo contiene (`italy_20261204.atom`, Lombardia): l'Aeronautica emette verso le 10:30, quando
la nebbia della notte (3 dic 20:00 → 4 dic 13:00, già notificata il giorno prima) ha ancora due ore,
e la notizia è la notte dopo (5 dic 01:00 → 13:00). La notifica diceva:

- aperta, «Nebbia, livello giallo:» sopra «Ieri 20:00 – oggi 13:00» e «Domani, 01:00 – 13:00»:
  un inizio alle spalle di chi legge, con cui non si fa niente;
- chiusa, «Nebbia, fino alle 13:00 · Aeronautica Militare»: le ore della finestra **che finisce**,
  già detta ieri, al posto di quelle della notte nuova che ha fatto suonare il telefono. Letta
  all'una, sembrava una notifica di qualcosa di già passato.

**Cosa cambia.** La notifica parla da adesso:

1. **La riga chiusa dà le ore della notizia.** `AwarenessNotification.news` porta, fenomeno per
   fenomeno, solo le finestre che hanno un giorno o un livello che nessuna notifica ha detto (gli
   stessi gettoni di `toldTokens`, letti finestra per finestra). La riga prende, fra i fenomeni al
   livello più alto, la prima finestra nuova a quel livello: «Nebbia, da domani alle 01:00 ·
   Aeronautica Militare». Se la notizia sta sotto un livello più alto già detto (un giallo nuovo
   sotto un arancione di ieri), la riga resta dell'arancione, come il titolo, con la sua prima
   finestra.
2. **Una finestra in corso si dice dalla sua fine**, con le parole della riga di Oggi
   (`AwarenessText.whenPhrase`): «Nebbia, livello giallo: fino alle 13:00», o sotto la testa
   «Fino alle 13:00» dove una riga non sta. Più corta, sta in riga: sul S24 Ultra (384 dp) le due
   finestre del 4 dic sono una riga ciascuna, dove «Ieri 20:00 – oggi 13:00» le mandava sotto la
   testa. Una finestra che deve venire resta intera («Domani, 01:00 – 13:00») e non
   può cominciare ieri. Vale anche per una finestra cominciata oggi: alle 19:54 «Fino a domani
   alle 11:00» invece di «Oggi 17:00 – domani 11:00» (il test del 6 dic cambia per questo).
3. **Il foglio resta com'è**: è la lettura dell'emittente, finestre intere con il loro inizio,
   «Ieri 20:00 – oggi 13:00» compreso.

La finestra in corso **resta** nella notifica, invece di toglierla: la notifica nuova sostituisce
quella di ieri (un id per regione), e una nebbia che continua fino all'una, o un vento fino a domani
sera, è in vigore adesso.

**La Protezione Civile** non ha il caso: `OfficialWarningEngine.forPlace` toglie i giorni prima di
oggi (nel fuso dell'emittente), le righe sono «Oggi:», «Domani:» o la data, e il solo «ieri» che
può comparire è l'ora del bollettino («bollettino di ieri alle 15:07»), che è giusta.

**Nessuna misura**: è un cambio di presentazione (regola del 7 dic 2026, «Come è fatto»).

**Verificato**: `AwarenessEngineTest` (la notizia è la notte nuova, non quella in corso già detta;
una finestra sotto il livello chiesto non è mai la notizia) e `AwarenessNotifierTest` (il 4 dic in
Lombardia alle 10:40: «Nebbia, da domani alle 01:00», poi «Nebbia, livello giallo: fino alle 13:00»
e «…: domani, 01:00 – 13:00», ogni riga intera e nessun «ieri», su un telefono e su una colonna
larga). Sul telefono resta da vedere (in «Aperto»).
DESIGN §8.13b «The notification» e il CHANGELOG lo dicono.

## Le notifiche degli avvisi restano vere finché restano nel pannello (committente, 7 dic 2026)

Dopo «La notifica dell'Aeronautica parla da adesso», qui sopra, il committente ha chiesto se far
sparire la notifica alla fine della sua ultima finestra fosse complicato o costasse batteria; e,
detto che una notifica letta il giorno dopo ha lo stesso problema con il testo vecchio e con il
nuovo («oggi», «domani», «ieri» sono del giorno in cui è arrivata), con il caso peggiore nella
Protezione Civile (arrivata alle 16 con «Domani: arancione», la mattina dopo dice lo stesso nel
giorno dell'arancione): «Fai entrambe e tieni la modifica com'è». Con lo screenshot di una notifica
arrivata alle 16:03 (Lombardia, nebbia «Oggi 19:00 – domani 07:00» e «Domani 19:00 – mer 9 07:00»,
emessa alle 11:12), dall'app senza le modifiche di oggi, per informazione.

**Cosa entra.**

1. **Se ne va da sola all'ultima ora** (`setTimeoutAfter`). L'Aeronautica alla fine della sua
   ultima finestra (`PlaceAwareness.endsAt`); la Protezione Civile alla mezzanotte, nel fuso
   dell'emittente, che chiude l'ultimo giorno graduato sopra il verde (`PlaceWarnings.endsAt`).
   Il timer è del sistema: l'app non viene svegliata, niente permessi. La notifica delle 16:03 qui
   sopra se ne sarebbe andata mercoledì 9 alle 07:00.
2. **Si riscrive quando le sue parole non sono più vere.** Ogni notifica porta il giorno
   dell'emittente per cui è stata scritta e, quella dell'Aeronautica, la fine della sua prima
   finestra (`NotificationRewrite`). A ogni giro del job, dopo la notizia (perché una notifica
   appena data non si scriva due volte), quelle **ancora nel pannello** scritte un giorno prima, o
   passate la fine di una finestra, si riscrivono da quel che hanno ancora da dire
   (`OfficialWarningEngine.standing`, `AwarenessEngine.standing`): **senza suono e senza
   heads-up, un rosso compreso** (`setSilent`, `setOnlyAlertOnce`), **con l'ora di quando sono
   arrivate** (`setWhen`), così non suonano e non risalgono il pannello. Senza più niente al
   livello scelto dal lettore, si tolgono. Una cancellata dal lettore non è nel pannello e non
   torna. La notifica delle 16:03, a mezzanotte e qualcosa: «Nebbia, fino alle 07:00» e «Oggi 19:00
   – domani 07:00»; alle 07:00 passate, la prima riga se ne va.
3. **La modifica di prima resta com'è.**

**Le scelte, e perché.**

- **Riscritta anche a fine finestra, per l'Aeronautica**, non solo a mezzanotte: è lo stesso
  meccanismo con una condizione in più, e senza, alle 15 la notifica della mattina diceva ancora
  «fino alle 13:00», la cosa passata che il committente aveva visto. La Protezione Civile ha giorni
  interi e cambia solo a mezzanotte.
- **Riscritta da quel che c'è adesso**, non dal testo di allora: per la Protezione Civile dal
  bollettino in mano, che può essere uno più nuovo arrivato senza notizie (allora non aveva
  suonato, e la notifica ora dice il bollettino vero); per l'Aeronautica dalla lettura in mano
  **anche se vecchia** (`AwarenessAnswer.Read.stale`): i suoi avvisi valgono fino alle loro ore, e
  quel che si riscrive è quel che la notifica già diceva, detto da adesso e senza quel che è
  finito. Quel che c'è di nuovo resta di `notificationFor`, con il suono, quando una lettura fresca
  lo conferma.
- **Per ogni luogo e ogni regione letti**, non solo quello attivo: una notifica può essere stata
  data per un luogo che allora era l'attivo.
- **Fra mezzanotte e il primo giro dopo** restano le parole vecchie: il job gira ogni ora (di
  più in Doze), ed è notte. Un risveglio a mezzanotte apposta costerebbe batteria per un'ora in
  cui nessuno guarda.
- **Interruttore spento** (degli avvisi o dei livelli): niente si riscrive, la notifica se ne va
  da sola alla sua ora.

**Nessuna misura**: presentazione (regola del 7 dic 2026).

**Verificato**: `OfficialWarningEngineTest` e `AwarenessEngineTest` (la fine, quel che resta da
dire), `OfficialWarningNotifierTest` e `AwarenessNotifierTest` (il timer; la riscrittura il giorno
dopo e dopo una finestra finita, muta e con l'ora di prima; lasciata com'è se ancora vera; tolta se
non resta niente; mai riportata se cancellata), `OfficialWarningsStepTest` e `AwarenessStepTest`
(il job passa ogni luogo e ogni regione, non con l'interruttore spento né in un giro che non
parla). Sul telefono resta da vedere (in «Aperto»). DESIGN §8.17 e il CHANGELOG lo dicono.

## Ogni notifica se ne va quando quel che dice è finito (committente, 7 dic 2026)

Dopo «Le notifiche degli avvisi restano vere finché restano nel pannello», qui sopra, il
committente ha chiesto di verificare se altre notifiche dell'app andassero impostate con una
scadenza. Proposta una tabella, una riga per notifica con la sua scadenza; risposta: «Procedi
così, e per il cielo lascia solo l'orario».

**Cosa entra.** Il timer è lo stesso degli avvisi (`setTimeoutAfter`, ora in
`NotificationViews.expireAt`): del sistema, l'app non viene svegliata.

1. **«In arrivo»** (temporale, burrasca, pioggia o neve, caldo): alla fine della sua sequenza di
   ore, la stessa finestra che la notifica aperta dice (`AlertDetails`), cioè un'ora dopo l'inizio
   della sua ultima ora; dove la sequenza arriva alla fine dei dati, alla fine dei dati; dove le ore
   sono già passate sotto un report in cache, un'ora dopo l'ora dell'avviso
   (`AlertNotifier.expiresAt`).
2. **Il riepilogo della mattina** alla mezzanotte che chiude il suo giorno; **quello della sera**
   alla mezzanotte che apre il giorno di cui parla: da lì «Domani» non è più vero, e la mattina
   porta il suo riepilogo. Nel fuso del luogo, quello delle ore.
3. **Le regole del lettore**, con quel che leggono (`RuleTrigger.until`, dato dal motore nel ramo
   che ha deciso il fingerprint, così le due cose non si separano): su oggi alla mezzanotte; su
   domani alla mezzanotte che chiude domani; sulle prossime ore alla fine della mezza giornata in
   cui ha parlato (12:00 o mezzanotte); con una fascia oraria alla fine della fascia, il giorno dopo
   per una fascia che passa la mezzanotte (`RuleWindows.occurrenceEnd`); con la luce al tramonto, e
   alla mezzanotte dove il sole non tramonta. Sulle condizioni di adesso (`current.*`, «vento oltre
   50 km/h») nessuna ora: la notifica si toglie al giro del job che trova la condizione falsa, quando
   il latch si riarma (`SyncNotifiers.withdrawRules`, `RuleNotifier.withdraw`), e solo quella data
   per quel latch, cioè per quel luogo.
4. **Il promemoria del cielo** alla fine della sua finestra, un istante 30 minuti dopo
   (`SkyReminderPlanner.over`); e dice **solo l'orario**: «Alle 18:32», dove diceva «Tra 30 minuti,
   alle 18:32», vero all'istante in cui arrivava e sbagliato a ogni lettura dopo.

**Le scelte, e perché.**

- **Una regola su un fatto del giorno con una fascia resta per il suo giorno**, non fino alla fine
  della fascia. La tabella diceva «con una fascia oraria alla fine della fascia», ma una regola su
  `today.*` o `tomorrow.*` parla una volta per data (archivio 04, 26 set 2026) e di quella data:
  «domani gelo» detto nella fascia 7–9 alle 9:01 è ancora vero, e toglierlo lì toglierebbe un avviso
  su domani la mattina prima. Alla fine della fascia vanno le regole che leggono le ore (`next_*`)
  o le condizioni di adesso, il cui «adesso» è quello della fascia.
- **Il giorno, se il momento del cielo non è oggi.** Con l'anticipo di un giorno (e con tre ore
  dopo le 21) il momento cade un altro giorno: l'orario da solo si leggerebbe come di oggi, e
  «domani» sarebbe sbagliato dalla mattina, lo stesso problema di «Tra 30 minuti». Allora il giorno
  della settimana: «Martedì alle 18:32» (`sky_notification_day_at`).
- **Mezz'ora per un istante**: abbastanza per chi guardava il cielo e non il telefono, poco
  perché il promemoria di un tramonto non si legga a sera inoltrata. Una finestra di cui non si
  ritrova la fine resta al lettore: chiuderla a occhio potrebbe toglierla a metà della notte che
  annuncia.
- **Nessun risveglio in più**: il timer è del sistema, la regola su `current.*` si toglie al giro
  che il job fa comunque, e il promemoria del cielo calcola la sua fine nell'allarme che già
  scatta (`SkyScheduler.occurrenceAt`, che prima calcolava solo per i momenti osservabili).

**Nessuna misura**: presentazione (regola del 7 dic 2026). **Nessuna richiesta in più**: il peso
resta 9.1 chiamate a fetch.

**Verificato**: `RuleEngineTest` (la fine di ogni regola: oggi, domani, prossime ore al mattino e
al pomeriggio, fascia, fascia oltre la mezzanotte, luce, fatto del giorno in una fascia; nessuna
fine per una regola istantanea), `RuleWindowTest` (la fine di una fascia, della luce, del giorno
polare; nessuna fine a finestra chiusa), `SkyReminderTest` (finestra, istante, finestra senza fine),
`AlertNotifierTest` (ogni tipo di avviso e i due riepiloghi; la sera delle 20 se ne va a mezzanotte
sul timer), `RuleNotifierTest` (il timer; tolta con il suo latch e solo con il suo),
`SkyNotifierTest` (l'orario, il giorno in inglese e in italiano, il timer), `WeatherSyncWorkerTest`
(il job passa i latch riarmati, e niente in un giro che non ne riarma). Sul telefono resta da
vedere (in «Aperto»). DESIGN §8.17 e il CHANGELOG lo dicono.

## La review delle notifiche di oggi (committente, 7 dic 2026)

Il committente: «Fai una review di controllo delle implementazioni fatte in questa sessione. Poi
apri la PR». Riletti i tre commit del giorno («La notifica dell'Aeronautica parla da adesso», «Le
notifiche degli avvisi restano vere finché restano nel pannello», «Ogni notifica se ne va quando
quel che dice è finito»), il dominio, il job e le notifiche.

**Corretti.**

1. **Il promemoria del cielo arrivato dopo il suo momento.** Un allarme inesatto trattenuto dal
   telefono (Doze, una notte lunga) può scattare dopo la fine del momento: il promemoria diceva
   «Tra 0 minuti» prima di oggi, e con la scadenza di oggi sarebbe rimasto nel pannello per sempre,
   perché un timer già passato non si imposta. Ora non si pubblica, e l'impronta brucia come per
   uno soppresso: l'occorrenza è decisa (`SkyReminderPlanner.late`, `SkyAlarmReceiver`).
2. **La fine di una fascia alle 24:00.** L'editor scrive una fascia fino a mezzanotte come 00:00,
   che passa la mezzanotte; un file danneggiato con 24:00 avrebbe fatto lanciare a
   `LocalTime.of(24, 0)` un'eccezione, che avrebbe fermato il giro delle regole. La fine ora si
   conta in minuti dal giorno in cui la fascia è cominciata (`RuleWindows.occurrenceEnd`).

**Riletti, e lasciati come sono.**

- **Una regola sulle prossime ore che parla alle 11:58** se ne va alle 12:00, e se resta vera
  riparla al giro dopo, nel secchio del pomeriggio, come prima di oggi. Quel che cambia è l'ora o
  meno senza notifica fra le due: è la scadenza decisa («alla fine della mezza giornata»), e la
  regola ha già due voci al giorno per questo.
- **Le finestre finite non restano** in una notifica dell'Aeronautica riscritta (`read` tiene solo
  gli avvisi non scaduti): la fine della prima finestra va avanti a ogni riscrittura, e la
  notifica non si riscrive a ogni giro.

**Nessuna misura**: presentazione. **Verificato**: `SkyReminderTest` (un promemoria dopo il suo
momento, uno senza fine), `RuleWindowTest` (la fascia fino alle 24:00), la suite intera e il lint.

## Il nome della località all'altezza delle etichette della famiglia (committente, 7 dic 2026)

Il committente, con lo screenshot della schermata home (il 4×1 di «A colpo d'occhio» sopra le card
2×2 della famiglia): «Ti chiedo se è possibile fare in modo che il margine superiore sia uguale a
quello delle app gemelle […] Il margine sinistro sembra già uguale alle altre app. Inoltre ti chiedo,
se sei d'accordo, a scrivere in bianco pieno il nome della località che ora sembra leggermente
grigio».

**Misurato.** Sullo screenshot le maiuscole del nome stavano a ~11 dp dal bordo alto della card,
quelle delle etichette della famiglia a ~17,5: ogni card della famiglia scrive la sua etichetta
dall'alto del margine di 14 dp delle parole, mentre una card a una riga centrava il nome e il numero
come un blocco solo nei 6 dp stretti (`WidgetCardPaddingSnug`). Il margine sinistro era già lo
stesso, 14 dp. Il grigio c'era: il nome era nell'inchiostro tenue, il bianco al 75% sulle tinte
(sul cielo era già bianco pieno dal 5 dic 2026).

**Deciso.**

1. **Il nome nell'inchiostro forte** (`PlaceLine`), su ogni card: l'etichetta della famiglia. Dalla
   frase, alla stessa misura, lo separano il peso (Regular contro Medium) e l'angolo in cui sta.
2. **Il nome al margine della famiglia sulle card a una riga** (`RowPlaceTop`, 14 dp; `RowPlace`):
   disegnato sopra il blocco a 14 dp dall'alto; il blocco tiene sopra il numero il posto del nome e
   gli 8 dp fino al margine (`rowPlaceRoom`), e **il numero paga gli 8 dp**: sul 4×1 di riferimento
   (85 dp) da 39,3 a 33,2 sp, circa i 34 dell'hero della famiglia, l'icona da 51,9 a 43,9 dp; la
   sua linea di base resta dov'era, ~16 dp sopra il bordo basso, dove stanno le ultime righe della
   famiglia. Vale per «A colpo d'occhio» a una riga e per la riga in alto del suo 4×2 con le ore, e
   per «In parole» a una riga.
3. **L'alternativa, misurata e lasciata**: tenere il numero a 39,3 sovrapponendo la riga del nome a
   quella del numero. Disegnata, lasciava un dp fra le gambe delle lettere e i raggi del sole:
   «Bergamo» toccava la sua icona, e la card con i dati vecchi era stretta.
4. **Quel che ne segue**, scritto con lei:
   - **Una card a una riga con i dati vecchi ha un suo minimo del numero, 21 sp**
     (`TextHeroStaleFloor`). Con «Aggiornato…» il 4×1 lascia al numero 29,4 dp, 22,2 sp, sotto i
     26 del minimo; a 26 la colonna voleva 78 dp su 73, e con il testo grande del telefono (1,15)
     88,5 su 85: il segno dei dati vecchi, l'ultima riga, tagliato. A 21 il 4×1 paga il suo conto
     al dp, e a 1,15 la colonna è 80,9 (un carattere più alto del 4% ci sta ancora). Il minimo di
     26 resta quello dei dati freschi e del cancello dell'icona: l'icona non va e viene con l'età
     dei dati (sui dati vecchi è la riga del numero, 29,4 dp).
   - **L'icona facoltativa di «In parole» a una riga è la riga del numero intera, o niente**, la
     regola di «A colpo d'occhio»: con il minimo di 48 dp che aveva sarebbe sparita da ogni card a
     una riga. A tre celle resta senza (36,2 dp d'aria contro 43,9: la decisione del 20 set 2026); a
     272 dp torna.
   - **L'icona di «A colpo d'occhio» a una riga sta 6 dp dentro il margine, non più 5**
     (`NowGlyphShift`): la regola del 16 nov 2026 su un'icona più piccola. A 5 l'inchiostro della
     nuvola stava a 13 dp; a 6 sta a 14,0, sul filo delle parole, il sole a 16,8. Non costa niente
     dove l'altezza decide il numero, cioè ovunque sotto i 90 dp.
   - **Il 4×2 con le ore tiene 30 sp** (`TodayHeroKeepSp`, `WidgetType.Display`), non più 34: il
     numero più grande che la sua riga in alto disegna è ora 33,2, e un minimo che la riga non può
     disegnare non è un minimo. Sul 4×2 il conto non cambia: la riga della pioggia c'è (92,3 dp
     contro 84,8) e lascia il posto al segno dei dati vecchi come prima; il segnale d'allerta non
     costa più niente alla riga (la sua colonna, 66,8, sta sotto i 68,7 del numero).

**Nessuna misura**: presentazione. **Verificato**: i test dei widget con i numeri nuovi
(`TextWidgetLayoutTest`, `NowWidgetLayoutTest`, `TodayWidgetLayoutTest`); le card disegnate e
guardate (nomi lunghi, «Bergamo» col sole, i dati vecchi, il 4×2 con le ore, «In parole» con
l'icona, due e tre celle); `widgets.png` del README rigenerata e guardata (gli altri disegni non
cambiano); la suite intera e il lint. Da provare sul telefono: la casella in «Aperto».

## Il nome della località in Medium (committente, 7 dic 2026)

Il committente, dopo il bianco pieno (qui sopra): «Sì, metti in Medium anche il nome di Chiaro»,
dopo che la data di Tempo era passata al Medium della «Spesa» di Tetto. Ogni card della famiglia
scrive in alto un'etichetta in Medium nell'inchiostro forte; il nome di Chiaro era Regular.

**Deciso.**

1. **Il nome in alto su una card è la sua etichetta, in Medium** (`PlaceLabelWeight`, `PlaceLine`):
   «A colpo d'occhio» a una riga e la riga in alto del suo 4×2 con le ore, ogni forma di «In
   parole». La card della finestra lo scriveva già così (`widget_window_name.xml`, peso 500).
2. **Cambia il punto 1 della sezione qui sopra** («Il nome della località all'altezza delle
   etichette della famiglia»): lì il nome si separava dalla frase per il peso (Regular contro
   Medium) e per l'angolo. Ora ha il tipo della frase, apposta, e lo separa **solo l'angolo**:
   l'etichetta in alto sopra il numero, la frase dall'altra parte o sotto il numero. In «In parole»
   il nome esce dai ranghi della tipografia (`TextWidgetLayout.kt`, la tabella): era il terzo, con
   gli estremi del giorno e la parola dell'allerta, che restano Regular nell'inchiostro tenue.
3. **Dove il nome chiude la frase resta Regular** (`label = false`): in fondo ad «A colpo d'occhio»
   2×2, sotto la frase, il Medium lo farebbe leggere come l'ultima riga della frase.
4. **La larghezza, misurata**: il volto dei test (Robolectric) misura Medium e Regular uguali, così
   la misura è sulle avanzate dei font Roboto: «Cavenago di Brianza» a 16 sp è 146,6 dp in Medium
   contro 145,3 in Regular (+0,9%), 166,6 con il segno della posizione e il suo spazio, dentro i 168
   della colonna del nome (`TextPlaceColumnIdeal`): resta intero sul 4×1 di riferimento, e la
   colonna non cambia. `placeLineWidth` misura nel peso dell'etichetta, il più largo dei due.

**Nessuna misura**: presentazione. **Verificato**: le card disegnate e guardate con il nome in
Medium (una riga, due e tre celle, il 4×2 con le ore, «In parole» in pila e a pannello, il 2×2 con
il nome in fondo in Regular, la posizione con «Cavenago di Brianza»); `widgets.png` del README
rigenerata e guardata; la suite intera e il lint. Da provare sul telefono: la casella in «Aperto».

## La frase non si taglia più per massima e minima (committente, 7 dic 2026)

Il committente, dopo il nome in Medium: «Sì, guarda la frase tagliata in «In parole» 4×1» (sullo
screenshot del README, «Umbrella / tomorrow from 2…» sopra «↑ 10° ↓ 5°»). Il taglio c'era già
prima del margine di oggi: è l'ordine in cui la colonna accanto al numero si riempie.

**Misurato.** La colonna della frase sul 4×1 di riferimento è 132 dp (340 meno i margini, i 12 dp
fra le colonne e i 168 del nome). L'ordine era: una riga di frase, l'allerta, massima e minima,
poi altre righe di frase; sugli 85 dp della riga ci stanno tre righe, quindi con massima e minima
la frase aveva due righe, sull'idea che ogni frase breve ne prenda due a quattro celle
(`SentenceSp`). Contate con il line breaker della piattaforma (`widgetTextLines`), una frase per
ogni tipo che una card stampa, a 132 dp: in italiano 26 su 35 ne prendono due, 9 tre o più
(«Possibile temporale nel pomeriggio», «Raffiche fino a 70 km/h verso le 21:00», «Pioggia e neve
per il resto del giorno», «Livello arancione per vento · Lombardia»…); in inglese 6 su 33
(«Umbrella tomorrow from 21:00»). Quelle venivano tagliate sull'ora.

**Deciso.**

1. **La frase prende le righe che le servono prima di massima e minima** (`TextRowPlan`,
   `fillColumn`, `sentenceNeeds`): una riga di frase, l'allerta, le righe che la frase richiede
   alla larghezza della colonna, poi massima e minima, poi le righe che restano (la vecchia rete di
   sicurezza, tenuta: se il telefono va a capo una parola prima, la riga c'è quando la card ce l'ha).
   Un giorno in cui la frase ha bisogno di tutta la colonna, massima e minima si fanno da parte, e
   tornano il giorno in cui la frase è più corta. Una frase tagliata sull'ora non dice niente;
   massima e minima restano nella pagina dell'app.
2. **L'allerta resta prima della seconda riga della frase**: è il fatto che una card non lascia per
   la prosa. Con un'allerta e una frase di due righe la card scrive le due righe e l'allerta, senza
   massima e minima (prima: una riga di frase tagliata, l'allerta, massima e minima).
3. **Le righe si contano**, non si stimano (`widgetTextLines`, in `WidgetUi`): lo `StaticLayout`
   della piattaforma alla misura, al peso e nel carattere della card, con le impostazioni di un
   `TextView` (strategia di alta qualità, niente sillabazione), 4 dp più stretto della colonna
   (`RowFitSlack`, il margine che ogni misura delle card tiene per un carattere un po' più largo dal
   lato del launcher). Un conteggio e non un layout: il `Text` va a capo da sé.
4. **Vale per le tre righe che riempiono la colonna così**: «In parole» a una riga, «A colpo
   d'occhio» a una riga e la riga in alto del suo 4×2 con le ore. Larghezza la stessa
   (`textSentenceColumn`): il margine di 4 dp dell'icona e i 10 che la colonna del nome restituisce
   fanno i 14 delle parole. La colonna del nome non cambia (168 dp, il nome più lungo intero).
5. **L'alternativa, lasciata**: stringere la colonna del nome al nome che tiene, così che con
   «Milano» la frase abbia ~200 dp. Avrebbe aiutato i nomi corti e non «Cavenago di Brianza», e la
   forma, il numero e l'icona della card sono calcolati su quella colonna: cambierebbero con il
   posto. Il taglio sarebbe rimasto proprio dove il nome è lungo.

**Nessuna misura dei dati**: presentazione. **Verificato**: i test del piano
(`TextWidgetLayoutTest`, `NowWidgetLayoutTest`) e del conteggio (`WidgetTextLinesTest`, con la
grafica nativa: con quella finta di Robolectric ogni testo sta su una riga); le card disegnate e
guardate; `widgets.png` del README rigenerata e guardata; la suite intera e il lint. Da provare sul
telefono: la casella in «Aperto».

## La review del giorno: il nome letto per primo, e le ore del 4×2 (committente, 7 dic 2026)

Il committente: «Intanto fai una review di controllo dell'implementazione fatta in questa
sessione». Rilette le quattro modifiche del giorno (il margine superiore, il nome in Medium, la
frase che non si taglia, la correzione del lint) e quella di Tempo (la data in Medium).

**Trovato.**

1. **TalkBack leggeva il nome per ultimo** sulle card a una riga e sul 4×2 con le ore: «6°, Domani
   ombrello dalle 21:00, Milano», dove ogni altra card dice prima il posto. Lo aveva introdotto il
   margine superiore della mattina: il nome era disegnato sopra il blocco del numero, ultimo figlio
   del suo box, e Android consegna a un lettore di schermo le viste di un contenitore ordinate per
   dove stanno e, a parità, prima la più alta; il blocco cominciava più in alto del nome ed era più
   alto. Non si corregge con l'ordine dei figli: si corregge mettendo il nome nel flusso.
2. **Il push di «La frase non si taglia più» era partito con il lint rosso** (`WrongConstant` su
   `setBreakStrategy`: la costante di `Layout` al posto di quella di `LineBreaker`): il comando
   concatenava il push senza guardare l'esito. Corretto subito dopo, e da allora il push parte solo
   se la suite e il lint sono verdi.
3. **Il resto regge**: i margini a 14 dp, il bilancio delle righe del 4×2 con le ore, i test del
   piano, il Medium dentro i 168 dp della colonna del nome, l'ordine di inizializzazione della card
   di Tempo. Due cose minime lasciate come sono: `placeLineWidth` non ha più chiamanti, e la frase
   si compone anche quando è spenta (una stringa, nessun disegno).

**Deciso.**

1. **Il nome nel flusso della colonna** (`RowLeading`, al posto di `RowPlace` e `PlaceLineRoom`): uno
   spazio fino al margine, il nome, e sotto, in un box che prende il resto, il numero centrato con i
   6 dp d'aria sotto. Il centro è quello di prima ma per una cosa: prima il posto del nome era la
   stima della sua riga (21,12 dp a 16 sp), ora è la riga vera del carattere (21,5 nel Roboto dei
   test), e il numero sta 1 dp più in basso nelle immagini del README. Il nome non si muove.
2. **Sul 4×2 con le ore la colonna non si allunga alla riga** (`NowHeroRow`, `cardHigh = false`):
   Glance trasforma un contenitore che avvolge il contenuto in uno che riempie appena un figlio
   riempie, e la riga in alto si prendeva la card e spingeva le ore fuori (visto nell'immagine del
   README, rigenerata durante la correzione). Lì la colonna è alta quanto il suo contenuto e la
   riga la centra, come centrava il blocco prima: il nome resta al margine finché la colonna è la
   più alta della riga, che è il caso del 4×2 di riferimento.
3. **Un test lo tiene** (`WidgetReadingOrderTest`): le card composte dalla registrazione di Milano
   nelle `RemoteViews` che riceve un launcher, applicate a una vista attaccata a una finestra, lette
   nell'ordine che la piattaforma dà a un servizio di accessibilità: il nome per primo su «A colpo
   d'occhio» e «In parole» a quattro e a due celle, e sul 4×2 con le ore il nome, poi il numero, e
   ogni testo dentro la card (le ore spinte fuori c'erano ancora nell'albero: solo la posizione le
   tradiva).

**Nessuna misura dei dati**: accessibilità e presentazione. **Verificato**: il test nuovo, che sul
codice della mattina leggeva il nome per ultimo; `widgets.png` del README rigenerata, confrontata
pixel per pixel con quella di prima (il numero 1 dp più in basso sulle card a una riga, la frase del
4×2 di un pixel; l'icona delle 11:00 ora uguale a quella delle 12:00, che è lo stesso disegno: prima
la cache del disegno la sfocava) e guardata; la suite intera e il lint. Da provare sul telefono: la
casella in «Aperto», ora con TalkBack.

## `placeLineWidth` tolta (committente, 7 dic 2026)

Il committente, dopo la review: «Togli anche placeLineWidth, non serve più». Misurava la riga del
nome con il segno della posizione; non ha più chiamanti da quando la riga a una cella di «A colpo
d'occhio» è diventata quella di «In parole» (4b5c755), e la colonna del nome è una larghezza fissa
(`TextPlaceColumnIdeal`, 168 dp) misurata una volta sul nome più lungo. Tolta; `placePinSize` e
`PlacePinGap` restano, li usa `PlaceLine`. La review l'aveva lasciata come una delle due cose minime
(qui sopra, «La review del giorno»): resta l'altra, la frase composta anche quando è spenta.


## Il margine basso come quello alto, e il nome intero con il segno della posizione (committente, 8 dic 2026)

Il committente, con lo schermo di casa del suo telefono (un widget meteo di Samsung sopra «A colpo
d'occhio» 4×1): «Ora la scritta della località se è lunga viene troncata… se c'è anche l'icona del
GPS la scritta "Cavenago di Brianza" viene troncata. Vorrei che questa scritta ci stia per intero,
se più lunga va bene troncare. Valuta anche tu se forse è meglio tornare ad uno stile di testo un
po' meno "vistoso" per la località. Inoltre voglio che rivedi un attimo il layout in modo che il
margine basso sia uguale a quello alto… Il margine superiore deve rimanere uguale a ora». E
un'opinione: la località sotto e icona e temperatura sopra starebbe meglio o peggio?

**Misurato sullo screenshot** (1080 × 2340, densità ~2,36): la card è ~398 × 96 dp; la cima delle
maiuscole del nome a 19,5 dp dall'alto, la linea di base del numero a 15,7 dp dal basso, il piede
del glifo a 12,7. Il widget di Samsung sopra è simmetrico, a meno di un dp.

1. **Il margine basso è quello alto** (`rowMargin`, `rowHeroLine`, `rowAir`, `RowLeading`). Il
   margine alto è lo spazio sopra le maiuscole del nome: i 14 dp del margine della famiglia e la
   parte della riga sopra una maiuscola, 19,4 dp in Roboto. La linea di base del numero ora sta
   alla stessa distanza dal fondo: le maiuscole in alto e le cifre in basso sono dove l'occhio misura
   un blocco di parole. **La linea di base e non il glifo**, perché i disegni finiscono ad altezze
   diverse (i raggi del sole, il piede piatto della nuvola, le gocce sotto): un margine misurato sul
   glifo cambierebbe con il tempo che fa. Provate tutte e due il giorno stesso, disegnate e messe a
   confronto: quella sul glifo lasciava il numero a 25,4 sp su 85 dp e a 22,9 su 82, sotto il
   pavimento. Il blocco ora pende dal fondo: dove il numero è al suo tetto (44 sp) quel che avanza
   va fra il nome e il numero, mai sotto la linea di base. Il margine alto non cambia (verificato:
   la cima delle maiuscole sta dov'era).
2. **Il numero paga di nuovo**: 29,0 sp sul 4×1 di riferimento da 85 dp (era 33,2; il glifo 38,3 dp
   da 43,9), 26,2 sui 82 dp di due launcher, 39,5 sui 96 dp del telefono del committente (era 41,6).
   I dati vecchi tengono l'aria della card fresca e pagano «Aggiornato…» con il numero: il piede del
   blocco non si muove quando i dati invecchiano, e sul riferimento il numero sta al suo pavimento
   (21 sp, era 22,2).
3. **Misurato nel carattere del telefono** (`RowFace`, `widgetRowFace`). La stima di Roboto
   (1,32 em di riga) metteva il numero 1,6 dp più in basso sul telefono del committente: la sua
   riga è più alta della stima, e un margine fuori di 1,6 dp non è simmetria. Il telefono misura il
   suo carattere (sopra e sotto la linea di base, e l'altezza di una «H»), come misurava già la
   discesa (`widgetTextDescentEm`); i test usano Roboto. `WidgetRowMarginsTest` disegna le card
   dalla registrazione e misura i due margini sulle viste vere: uguali entro mezzo dp (prima della
   misura del carattere la differenza era 1,1 dp nel Roboto dei test).
4. **Solo le card a una riga.** L'eroe del 4×2 con le ore ha le ore sotto, non il bordo della card:
   tiene il suo numero (33,2 sp, `cardBottom = false`). La forma di «A colpo d'occhio» si decide su
   quello stesso conto: con il numero più piccolo il glifo ci starebbe accanto a una frase anche a
   tre celle, ma a tre celle la card è il nome e il numero per disegno, non per un dp; il margine
   cambia il numero, mai la forma. «In parole» invece segue la sua regola del glifo (20 set 2026:
   solo nell'aria che la card lascia già): a tre celle con il numero a 29 sp l'aria accanto è 45 dp
   contro una riga di 38,3, e il glifo, se acceso, ora c'è anche lì.
5. **Il nome in Regular** (`PlaceWeight`, che sostituisce `PlaceLabelWeight` e il parametro
   `label`; cambia «Il nome della località in Medium», qui sopra). La mia valutazione, quella
   chiesta: sì, meglio meno vistoso. Il Medium è il peso delle etichette delle card della famiglia,
   ma quelle stanno sole in cima alla card; qui accanto al nome c'è la frase del giorno, 16 sp in
   Medium e nello stesso bianco, e due righe nello stesso carattere sulla stessa fila chiedono di
   essere lette insieme: sul telefono il nome gridava quanto la frase, che è la cosa per cui la card
   c'è. Il Regular tiene quel che il nome aveva guadagnato (il bianco pieno e la riga in alto, alla
   quota delle etichette della famiglia) e rimette l'ordine: il numero in grassetto, la frase in
   Medium, il nome in Regular. In fondo ad «A colpo d'occhio» alto due righe era già Regular. La
   «Finestra» resta in Medium: lì il nome è una didascalia su un'immagine, senza una frase del suo
   tipo accanto.
6. **La colonna del nome cresce oltre la card di riferimento** (`TextPlaceColumnRoomy`, 184 dp, e
   `TextSentenceColumnReference`, 132). I 168 dp tengono «⌖ Cavenago di Brianza» con 3 dp d'avanzo
   in Roboto, il carattere in cui erano misurati; quello del telefono, qualche percento più largo,
   lo tagliava sulle ultime lettere. Una card più larga del riferimento ora dà i suoi primi 16 dp al
   nome e il resto alla frase: il 4×1 di riferimento (340 dp) non cambia, 168 contro 132; quello del
   committente (398) ha 184 contro 174, con 19 dp d'avanzo per il nome (un ottavo). Il Regular ne
   rende un altro paio. `WidgetRowMarginsTest` disegna «Cavenago di Brianza» con il segno della
   posizione a 398 × 96 e a 340 × 85, su «A colpo d'occhio» e «In parole»: intero.
7. **L'opinione sull'inversione** (il nome sotto, icona e temperatura sopra), data in risposta e
   scritta qui: peggio. Il nome in alto è quel che allinea la card alle etichette della famiglia (il
   motivo del 7 dic); sotto, diventerebbe una didascalia, e la card sarebbe la copia del widget di
   Samsung che le sta sopra, con la stessa disposizione e un carattere diverso; e un glifo alto due
   righe come il suo toglierebbe larghezza proprio alla colonna del nome.

**Una cosa trovata, non fatta.** Il test «the largest font on the shortest row» contava, dal 7 dic,
gli 8 dp fra il margine stretto e quello della famiglia e non i 14 dal bordo: diceva 80,9 dp su 85 a
testo 1,15. Contati giusti sono 86,9: su un 4×1 da 85 dp, con i dati vecchi e il testo del telefono
a 1,15 o più, «Aggiornato…» perde parte della sua discesa (le code di «g» e «p»). Era così dal 7 dic,
e la correzione di oggi non lo cambia. I dp che restano sono quelli del numero sotto il suo
pavimento o del margine alto che il committente ha chiesto di tenere: due decisioni sue. Il test ora
lo dice com'è; la casella è in «Aperto».

`widgets.png` del README rigenerata e guardata: il nome in Regular, il numero a 26 sp sui 82 dp
della card del README, i due margini pari; il 4×2 con le ore com'era. 198 test del widget verdi.


## La card dell'Aeronautica resta sulla pagina della posizione (committente, 8 dic 2026)

Il committente, con due schermate di Oggi a Cavenago di Brianza (la pagina della posizione, «Livello
giallo per nebbia · Lombardia» nella seconda e non nella prima): «Ogni tanto mi sparisce la card con
l'allerta meteo. Se mi sposto su un'altra località e faccio refresh, quando torno indietro non vedo
più l'allerta meteo. Per rivederla ho due modi: fare un refresh, andare in Avvisi… Verifica se ci sono
altre condizioni in cui potrebbe non comparire quando invece dovrebbe».

**La causa.** La lettura dei livelli è un documento solo, riscritto intero a ogni lettura nuova e con
le sole regioni chieste (`AwarenessSource`, `areas = wanted`); una regione che non c'è è una pagina
senza card (`AwarenessEngine.forPlace`). La chiedevano, la schermata (`WarningRefresh`) e il job, per
«il luogo attivo e i luoghi salvati»: la posizione non è un luogo salvato, e con un'altra pagina
attiva restava fuori. Con gli altri luoghi fuori d'Italia la lettura lasciava il disco
(`clearAwareness`: nessun luogo in Italia); con un luogo in un'altra regione, la prima lettura nuova
(il timbro del feed cambiato) teneva solo quella. Tornati sulla posizione nessuno chiedeva di nuovo:
la pagina chiede quando parte, con attiva ancora la pagina di prima, e poi ogni dieci minuti. Un
trascinamento lì e Avvisi chiedevano con la posizione attiva, ed ecco perché la riportavano. Lo
stesso faceva il job dell'ora con una pagina salvata attiva: il «ogni tanto».

1. **I luoghi seguiti** (`CityStore.followed`): l'ultima posizione finché la posizione è accesa, e i
   luoghi salvati, cioè le pagine di Oggi. I documenti ufficiali si leggono per questi e per il luogo
   attivo, qualunque sia la pagina attiva: `WarningRefresh`, il job, i due passi. Per il bollettino
   cambiano la verifica d'inerzia (un luogo all'estero attivo con la posizione in Italia non spegne
   più il passo) e le notifiche riscritte del 7 dic («Ogni notifica se ne va quando quel che dice è
   finito»): una notifica postata per la posizione si riscrive anche con un'altra pagina attiva, come
   il commento di quel passo diceva già. Il costo in rete: una regione in più nella stessa lettura, e
   i CAP delle sole sue voci.
2. **Una richiesta durante un giro non si perde** (`WarningRefresh`). Chi arrivava mentre un altro
   giro era in rete tornava subito, scartato: le pagine che chiedono all'arrivo su Oggi, e soprattutto
   un trascinamento, che salta le cadenze e si perdeva senza una parola. Ora lascia un segno, e chi
   gira fa un giro ancora, forzato se fra le richieste assorbite c'era un trascinamento. Il secondo
   giro passa per le stesse cadenze del primo: va in rete solo per una regione mai letta o per un
   trascinamento (la testa del feed, 2–8 KB), oltre al controllo con ETag del bollettino che ogni
   richiesta fa già dalle 15:30 finché quello del giorno non c'è.
3. **La race rimasta fra i thread di Oggi** (`TodayViewModel`). Il lock del 4 dic (archivio 20,
   «Oggi perdeva la riga dell'Aeronautica al rientro: due preparazioni della pagina in gara») mette
   in fila le costruzioni, ma lo stato si cambiava fuori: il
   tick del minuto poteva leggere la lettura di prima, perdere il thread a favore del collector che
   scriveva quella nuova e la spediva, e poi scriverci sopra la risposta vecchia e spedirla. La card
   fuori dalla pagina, o su una lettura già sostituita, fino al tick dopo. Ora ogni cambio dello stato
   della pagina si fa dentro lo stesso lock (`push { … }`).

`WarningRefreshTest` rifà il caso sul feed registrato del 4 dic e sull'indice vero: la posizione a
Cavenago, un trascinamento su Lugano (prima: la lettura cancellata) e su Roma con il feed cambiato
(prima: il solo Lazio), e un trascinamento durante un giro, che ora fa il suo. `CityStoreTest` dice
quali sono i luoghi seguiti. I tre casi falliscono sul codice di prima.

### La review

Chiesta dal committente dopo il commit. Una cosa mia, corretta: il giro in più per le richieste
assorbite girava nella coroutine di chi lo faceva, e se quella era cancellata nel frattempo (una
pagina uscita mentre era in rete) il giro falliva subito e le richieste si perdevano lo stesso. Ora
quel giro va fino in fondo (`NonCancellable`): le richieste che porta sono di chiamanti già
tornati, e nessun altro le ha. Un test lo rifà, e fallisce senza la correzione.

Una cosa di prima, non fatta: gli id delle notifiche della Protezione Civile si scontrano fra luoghi
(`3000 + id % 1000`, la posizione a 3000), e la riscrittura del 7 dic agisce sulla notifica
sbagliata. Il cambio di oggi lo allarga appena: la posizione ora si riscrive anche con un'altra
pagina attiva, e si scontra solo con un luogo il cui id finisce in 000. La casella è in «Aperto».

## I sette punti della review, uno per uno (committente, 8 dic 2026)

Il committente, dopo «La review» qui sopra: «Sì, verifica i punti della review uno per uno e
correggi». Sono i sette punti che la review aveva seguito fino alle notifiche del 7 dic, fuori dal
cambio della card. Verificati nel codice: sei veri, corretti; uno no, con un test che lo tiene.

1. **Una regola sulle prossime ore se ne andava a mezza giornata.** Detta alle 11:50 per la
   pioggia alle 14, la sua scadenza era mezzogiorno: dieci minuti nel pannello, e nessuna voce fino
   al giro dopo del job. Ora se ne va **alla fine delle ore che ha letto** (`RuleEngine.readEnd`):
   `next_6h` alle 11:50 legge dalle 11 alle 16, e va alle 17:00; con un fatto del giorno accanto,
   alla più lontana delle due fini. L'impronta resta di mezza giornata: una voce la mattina e una il
   pomeriggio, come prima. **Cambia** la regola 3 di «Ogni notifica se ne va quando quel che dice è
   finito» (7 dic 2026, qui sopra: «sulle prossime ore alla fine della mezza giornata in cui ha
   parlato») e la prima voce di «Riletti, e lasciati come sono» in «La review delle notifiche di
   oggi» (7 dic 2026, qui sopra): «l'ora o meno senza notifica» era la notifica tolta con la pioggia
   ancora davanti.
2. **Due luoghi in una casella della Protezione Civile.** Ogni luogo ha ora la sua etichetta
   (`notify(tag, id)`, `warning:` più la chiave del luogo, `OfficialWarningNotifier.tagOf`) e lo
   stesso id: la notifica di un luogo non si scrive più sopra quella di un altro. Quel che è nel
   pannello all'aggiornamento, sotto il vecchio id (`legacyId`), è di un luogo solo se nessun altro
   luogo seguito ha lo stesso id; allora alla prima riscrittura passa sotto l'etichetta, e se ne
   è già arrivata una nuova la vecchia si toglie. Con due luoghi sullo stesso vecchio id non si
   sa di chi sia: resta com'è fino alla sua mezzanotte. La casella in «Aperto» è chiusa.
3. **Un canale silenziato toglieva il livello tenuto.** Arancione silenziato, giallo tenuto: una
   nebbia gialla nel pannello a cui la lettura aggiungeva un vento arancione si riscriveva sul
   canale arancione, la pubblicazione falliva, e la notifica si toglieva. Ora la riscrittura
   dell'Aeronautica **non scrive i livelli dei canali silenziati** e tiene il resto; quella della
   Protezione Civile, la cui griglia non si disegna senza il livello più alto, con il più alto
   silenziato e un altro aperto **resta com'è** fino alla sua mezzanotte. Senza niente su un
   canale aperto se ne va, come senza niente da dire.
4. **Una regione non letta diventava silenzio.** Con le voci di una regione illeggibili, la
   riscrittura trovava «niente da dire» e toglieva la notifica, un arancione compreso. Ora
   `AwarenessEngine.rewriteOf` risponde **«non letta»** (`AwarenessStanding.Unread`) e la notifica
   resta com'era, fino alla sua fine o a una lettura che la legga: la fonte fallisce chiusa, come
   a schermo.
5. **Una riscrittura da una lettura vecchia.** L'annuncio scarta una lettura di più di sei ore
   (un livello può essere stato ritirato), la riscrittura no, e poteva scrivere fenomeni mai
   annunciati. Scelto di **non** saltare la riscrittura sulla lettura vecchia: la notifica nel
   pannello dice comunque quel che diceva, e saltarla la lascerebbe con «oggi» di ieri, il
   problema del 7 dic. Ora una riscrittura dice **solo quel che la notifica diceva**, meno quel che
   è finito: la notifica porta i fenomeni detti con il loro livello (un extra), e un fenomeno che
   non portava o un livello più alto sono una notizia, che arriva con il suo suono o non arriva.
   Vale per ogni lettura, vecchia o no. Una notifica pubblicata prima di oggi, senza l'extra, si
   riscrive come prima una volta, e da lì lo porta.
6. **La luce dopo mezzanotte**, dove il sole tramonta dopo le 24: la review diceva che la fine
   trovata fosse il tramonto della notte dopo. **Non è così**: il tramonto si cerca dall'inizio
   della data (`AstronomyEngine.crossing` parte dalla sua mezzanotte), e il primo che trova è
   quello della notte in cui si è. Un test a 65,5°N al solstizio (il sole sotto l'orizzonte per poco
   più di un'ora verso l'una) lo tiene: la luce delle 00:05 finisce al tramonto di quella notte, e
   la luce della sera alla mezzanotte, dove comincia l'occorrenza del giorno dopo. Niente cambia
   nel codice.
7. **Le notifiche di un luogo o di una regione non più seguiti.** La riscrittura passava solo per
   i luoghi seguiti e le regioni lette: una notifica di un luogo tolto, o di una regione da cui la
   posizione è uscita, restava con «oggi» di ieri fino alla sua fine. Ora, quando è da riscrivere,
   se ne va: niente la legge più, e niente la può tenere vera. Anche quando non resta nessun luogo
   in Italia, o in una zona della Protezione Civile: prima il passo si fermava prima di riscrivere.

**Nessuna misura**: presentazione e notifiche, niente di nuovo sul tempo. **Nessuna richiesta in
più**: il peso resta 9.1 chiamate a fetch.

**Verificato**: `RuleEngineTest` (la fine delle prossime ore, con un fatto del giorno accanto),
`OfficialWarningNotifierTest` (un luogo per etichetta, due luoghi con lo stesso resto, il vecchio id
spostato sotto l'etichetta, il canale più alto silenziato, il luogo non più seguito),
`AwarenessNotifierTest` (niente fenomeni né livelli non portati, la regione non letta, la regione non
più letta, il canale silenziato), `AwarenessEngineTest` (`rewriteOf`, `only`), `RuleWindowTest` (la
luce dopo mezzanotte a 65,5°N), `AwarenessStepTest` e `OfficialWarningsStepTest` (nessun luogo
rimasto). I quattro test dei punti 3, 4 e 5 falliscono senza la correzione. La suite intera; il lint
lo fa la CI. Sul telefono si vede con le caselle che ci sono già in «Aperto», «Le notifiche degli
avvisi restano vere nel pannello» e «Le altre notifiche se ne vanno alla loro ora». DESIGN §8.17b e
il CHANGELOG lo dicono.

## Il numero al tetto della famiglia, l'icona più grande e i gradi ad anello (committente, 8 dic 2026)

Il committente, con lo screenshot della schermata home (il 4×1 di «A colpo d'occhio» sopra le card
della famiglia): «Ora la temperatura attuale mi sembra troppo grande da soffocare l'icona del meteo.
Tu cosa ne dici?». Proposta l'opzione A (il numero al più 34 sp, l'icona che prende l'altezza sotto
il nome), accettata: «L'opzione A va bene. Però prima di procedere ti chiedo due cose: il font
della temperatura attuale può essere un po' meno bold? […] il pallino indicativo dei gradi […] mi
sembra grande […] sembra un po' massiccio», con lo screenshot del widget di Samsung («la
temperatura è un po' più soft»). Proposta A1 (la cifra Bold, i gradi più piccoli), poi «Procedi».

**Misurato sugli screenshot** (densità ~2,37; la card 398 × 96 dp): il numero a ~39,5 sp, il suo
«6» alto 29 dp, l'inchiostro del sole ~35 dp, 1,2 volte le cifre; il numero di Passo accanto («5.798») a
34 sp. Il tratto sull'altezza delle cifre: 0,21 per Chiaro e Passo, 0,20 per Tetto, 0,17
per Samsung. Il «°» del telefono: il 48% dell'altezza delle cifre, con un tratto di 11 px contro i
14 del «6», una seconda cifra in piccolo; quello di Samsung il 38%, quello di Google Sans il 34%.

**Deciso.**

1. **Il numero di «A colpo d'occhio» a una riga si ferma all'hero della famiglia**, 34 sp
   (`NowRowHeroMax`, `WidgetType.Hero`, in `nowGlyphLineSp`): 34 sui 96 dp del committente (era
   39,5) e sui 101 dp di un altro launcher (era 44). Dove l'altezza decide già il numero non
   cambia niente: 29,0 sp sul 4×1 di riferimento da 85 dp, 26,2 sugli 82 dp.
2. **L'icona prende la fascia fra il nome e la linea di base** (`nowRowGlyphSize`,
   `nowRowGlyphBottom`): la cima del suo inchiostro 3 dp sotto la riga del nome
   (`NowGlyphPlaceAir`), il piede 1,5 dp sotto la linea di base del numero (`NowGlyphBaselineDrop`,
   dove il piede di un disegno si legge posato sulla riga), contata sull'inchiostro dei disegni
   Meteocons, il 69% della scatola dal 15,5% all'84,5% (`NowGlyphInk`, `NowGlyphInkTop`). Sui 96 dp
   57,9 dp accanto a 34 sp, l'inchiostro 1,65 volte le cifre; sul riferimento 42,0 (era 38,3); 65,2
   su 340 × 101; 55,6 su due celle da 101 dp, dove la ferma la larghezza della riga; 37,6 sugli 82
   dp. **Mai più piccola della riga del numero**: dove la fascia è più corta (i dati vecchi su una
   riga bassa, il testo grande del telefono) l'icona è quella riga, centrata, come prima, così non
   rimpicciolisce mai rispetto a ieri. Non sta più nella riga del numero ma sopra la colonna
   (`NowHeroRow`, un `Box` con la colonna e l'icona): la riga del numero tiene il posto dell'icona
   davanti a sé, e la sua linea di base resta dove la mette il margine basso (sezione qui sopra, «Il
   margine basso come quello alto»). Lo spostamento dal bordo resta 6 dp (`NowGlyphShift`):
   l'inchiostro della nuvola sta a 13,9 dp sul riferimento e a 15,3 sui 96 dp, quello del sole a
   16,5 e 19,0.
3. **Il 4×2 con le ore** prende la stessa regola sulla riga del suo numero, che non ha un fondo
   della card sotto: l'icona da 43,9 a 48,4 dp, il numero com'era (33,2 sp).
4. **«In parole» tiene il suo numero.** Proposto come «il numero al massimo a 34 sp sulle card a
   una riga con l'icona»: su «In parole» l'icona è facoltativa e la sua regola è che accenderla
   non cambia una parola né un numero (20 set 2026), e senza icona non c'è niente da far
   respirare. Il suo numero tiene il tetto di 44 sp (39,5 sui 96 dp del committente). Cambiano
   solo i gradi (punto 5).
5. **I gradi sono un anello disegnato** (`HeroFigure`, `widget_degree_ring.xml`, `DegreeRingShare`
   0,36, `DegreeRingGapEm` 0,04), sull'hero di ogni card: «A colpo d'occhio», «In parole», il 4×2
   con le ore. La cima sulla cima delle cifre, il 36% della loro altezza, il tratto un quarto della
   larghezza (2,2 dp a 34 sp, contro i ~5 della cifra), nell'inchiostro delle cifre. **Proposto «più
   piccoli e in Medium»**, cioè il «°» del carattere più piccolo e più leggero: fatto con un disegno,
   perché il segno del carattere sta dove lo mette il carattere del telefono, a un'altezza e in una
   proporzione che cambiano da telefono a telefono (il motivo per cui era grosso), mentre il disegno
   sta allo stesso posto e nella stessa proporzione su tutti; il suo tratto è quello di un Medium.
   Le cifre portano la descrizione della temperatura intera, così TalkBack dice «6°» una volta e
   l'anello niente (`WidgetReadingOrderTest` legge la descrizione). Gli altri numeri (massima e
   minima, le ore, a 16 sp) tengono il segno del carattere, che a quella misura è in proporzione.
6. **La cifra resta Bold.** Il parere dato: il Bold è il peso dei numeri grandi delle card della
   famiglia sulla stessa schermata (il tratto misurato al punto sopra), e un numero più leggero
   accanto ai loro si leggerebbe più sottile; quel che rende morbido il widget di Samsung è
   soprattutto il segno dei gradi piccolo. Il committente ha scelto A1.
7. **L'anello si posa con il carattere in grassetto del telefono, letto a 1000 px**
   (`widgetHeroFace`): a 100 px l'altezza di una «H» torna in pixel interi, 0,72 em dove quella di
   Roboto è 0,711, e sulla card disegnata l'anello stava mezzo dp sopra le cifre a 56 sp.
   `widgetRowFace` resta com'è: misura i margini che il committente ha detto giusti.

**Nessuna misura dei dati**: presentazione. **Nessuna richiesta in più**: il peso resta 9.1
chiamate a fetch.

**Verificato**: i test del piano con i numeri nuovi (`NowWidgetLayoutTest`: il numero fino a 34 sp,
la fascia sotto il nome, l'inchiostro fra il nome e la linea di base a ogni misura e testo, l'icona
e il numero più largo nella riga anche con i dati vecchi; `TodayWidgetLayoutTest`;
`TextWidgetLayoutTest`: l'anello); sulle viste come le riceve un launcher (`WidgetRowMarginsTest`:
l'anello sulla cima delle cifre e il suo lato, a un pixel, su «A colpo d'occhio» e «In parole» a una
riga e alti due; l'inchiostro dell'icona fra il nome e la linea di base; i due margini pari come
prima; `WidgetReadingOrderTest`: «6°» letto una volta); le card disegnate e guardate (398 × 96,
340 × 85, 82 e 101 dp, due e tre celle, i dati vecchi, «−12°», «In parole» con e senza icona, il 4×2
con le ore, le forme alte); `widgets.png` del README rigenerata, confrontata con quella di prima e
guardata (le altre immagini non cambiano); la suite intera (4 063 test) e il lint, verdi. Da provare
sul telefono: la casella in «Aperto».

## L'icona centrata sulle cifre, il numero fermo (committente, 8 dic 2026)

Il committente, con sei screenshot di «A colpo d'occhio» 4×1 (Hopedale, Wenzhou, La Clarita,
Cavenago di Brianza, Londra, Numazu): «Il layout generale è ottimo. Solo ti curioso se pensi che
alzare un attimo il testo della temperatura corrente lo renderà più centrato verticalmente con le
icone meteo. Adesso sembra un po' sfalsato verso il basso. Cosa ne pensi onestamente? Verifica anche
che rimanga graficamente corretta rispetto ai testi di destra». Il parere dato: lo sfalsamento c'è,
ma va abbassata l'icona e non alzato il numero, con il confronto delle tre varianti (com'è, il
numero 4 dp più su, l'icona 4 dp più giù) ricavato spostando i pixel dei suoi screenshot. «Procedi».

**Misurato sugli screenshot** (la card 398 × 96 dp, 2,35 px a dp): le cifre alte 56 px, da 282 a
338, il loro centro a 310; il centro dell'inchiostro delle icone fra 298 e 301,5 su tutte e sei,
cioè 10–11 px (~4,5 dp) più in alto. La nuvola di Londra finisce a 332, 6 px **sopra** la linea di
base: l'inchiostro di `mc3_cloudy` va dal 24,7% al 75,3% della scatola, mentre il piede era contato
sull'84,5% del sole (misurato sui drawable). Così l'icona non era né posata sulla riga delle cifre né
centrata su di loro, e il numero sembrava caduto. A destra: con la frase su due righe (Wenzhou, La
Clarita, Londra, Numazu) la linea di base di massima e minima è a 338 px, come quella del numero;
con una riga (Hopedale, Cavenago) la colonna di destra è centrata per conto suo, da 233 a 314. I due
margini: la cima della «L» di «Londra» 19,75 dp sotto la cima della card, la linea di base del
numero 20,6 dp sopra il fondo.

**Deciso.**

1. **Il numero non si muove.** Alzato di 4 dp, la sua linea di base si sarebbe staccata da quella di
   massima e minima in quattro card su sei, due righe a 4 dp l'una dall'altra in fondo alla card, e
   il margine basso non sarebbe più stato uguale all'alto (qui sopra, «Il margine basso come quello
   alto, e il nome intero con il segno della posizione»): 59 px contro 46.
2. **L'icona centrata sulle cifre** (`nowRowGlyphBottom`): il centro della sua scatola a mezza
   maiuscola sopra la linea di base del numero, mai sotto il piede della colonna. **La misura non
   cambia**: resta la fascia fra il nome e la linea di base della sezione qui sopra («Il numero al
   tetto della famiglia, l'icona più grande e i gradi ad anello», punto 2), che d'ora in poi
   dimensiona l'icona e non la posa più (`NowGlyphBaselineDrop` resta per la misura). Una regola
   sola per tutti i disegni: il loro corpo sta a metà della scatola (il sole, il sole con le nuvole,
   la notte serena, la nuvola, il coperto: 0,50, misurato sui drawable), e gocce, fiocchi e nebbia
   pendono sotto come una discesa, così l'icona non si sposta con il tempo che fa. Sul riferimento
   da 85 dp la scatola scende di 2,7 dp: i raggi del sole finiscono 4,2 dp sotto la linea di base e
   15,2 sopra il bordo, la loro cima 5,7 dp sotto la riga del nome (era 3). Sui 96 dp del
   committente scende di 6,4 dp: 7,9 sotto la linea di base, 11,5 sopra il bordo, 9,4 sotto il nome.
3. **Dove il piede della colonna la ferma, sta più in basso che può**, con il centro un po' sopra
   quello delle cifre: il 4×2 con le ore resta com'era (la sua colonna finisce alla discesa del
   numero, e la scatola già ci si posava), e un 4×1 da circa 100 dp in su (su 340 × 101 il centro
   1,1 dp sopra). L'icona che è la riga del numero (il testo grande sulle righe più basse) resta
   centrata su quella riga, 0,03 em sopra il centro delle cifre.

**Cosa aspettarsi sul telefono.** Sugli screenshot il numero sta ~0,85 dp più in alto di dove lo
mette il calcolo (20,6 dp sopra il fondo contro i 19,75 del margine alto, il carattere del telefono
contro la stima), e l'icona si posa sul numero calcolato: stimata ~1 dp (2 px) sotto il centro
esatto delle cifre, contro i ~4,5 dp sopra di adesso. Non corretto: è un dp, e il confronto lo dirà
il telefono (la casella in «Aperto»).

**Nessuna misura dei dati**: presentazione. **Nessuna richiesta in più**: il peso resta 9.1
chiamate a fetch.

**Verificato**: `NowWidgetLayoutTest` (la scatola centrata sulle cifre a ogni misura, testo e età
dei dati, o posata sul piede della colonna con il centro sopra quello delle cifre, mai sotto;
l'inchiostro sempre almeno 3 dp sotto la riga del nome; i numeri del riferimento, dei 96 dp e dei 101
qui sopra; le misure delle icone invariate); `TodayWidgetLayoutTest` (il 4×2 con le ore com'era, la
scatola sul piede della colonna); sulle viste come le riceve un launcher (`WidgetRowMarginsTest`: il
centro della scatola sul centro delle maiuscole delle cifre, a un pixel, su 398 × 96, 340 × 85 e
340 × 82). Le card disegnate e guardate su 398 × 96 e 340 × 85 con nuvola, pioggia, neve, sole,
sole con nuvola e nebbia: il centro dell'icona entro mezzo pixel (un quarto di dp) da quello delle
cifre. `widgets.png` del README rigenerata, confrontata con quella di prima e guardata: cambia solo
il 4×1 di «At a glance», il sole velato di Milano 2 px più giù e centrato sul «6» (prima 3,5 px
sopra); il 4×2 con le ore resta identico. La suite intera (4 063 test) e il lint, verdi. Da provare
sul telefono: la casella in «Aperto».

## La frase del mattino e il gelo della sera (committente, 9 dic 2026)

**Il caso.** Cavenago di Brianza, 9 dic 2026, alle 07:54 e ancora alle 08:45: l'hero e i widget
dicevano «Gelo verso le 05:00, minima 0°», di una notte a 21 ore, mentre la riga di Oggi della
settimana diceva «Coperto al mattino, quasi sereno dal pomeriggio». La domanda del committente: è
giusto per le regole e per logica, o appena svegli serve altro, «tipo mattinata nuvolosa»?

**Per le regole era giusto, per l'utilità no.** Il gradino del gelo (il quarto della scala) guardava
da adesso a domattina alle 10:00 a qualunque ora, e la frase non diceva di quale notte: alle otto
la notizia della giornata era la notte dopo, e il gelo non era nemmeno detto «stanotte». Contato
sull'archivio della brina della Fase 19 (`tools/measurements/frost-2025-10-01-2026-11-30.json.gz`,
la previsione del giorno stesso, dicembre 2025–febbraio 2026): alle 08:30 il gradino scattava nel
6–9% delle mattine d'inverno in Insubria e sull'altopiano, con una mediana di 21–24 ore fra la frase
e l'ora del gelo. Raro, e quando c'era parlava d'altro.

**Apple e Google, solo come confronto** (il committente: «solo come spunto, senza copiare, qui
teniamo la nostra identità»). In cima, al mattino, tutt'e due mettono la giornata: le prossime ore
e il cielo di oggi, con la notte e il domani più in basso o più tardi. Chiaro tiene la sua
forma: una frase sola prima di ogni numero, i fatti della previsione letti dal suo motore, mai una
frase di circostanza.

**Le decisioni** (proposte e accettate dal committente: «1. Cambio di frase al picco, come
consigliato 2. Sposta come consigliato 3. Va bene»):

1. **Il picco del giorno divide la frase** (`HeadlineEngine.dayAhead`). Prima della prima ora che
   stampa la massima di oggi, se è ancora avanti e almeno 1° più calda dell'ora in corso, la frase
   parla di oggi; dopo, di stanotte e di domani. È lo stesso interruttore che la frase tranquilla
   usava dal 12 ott 2026 (il picco, poi il campo di domani) e la brina dal 2 dic 2026: uno solo per
   tutta la frase. Un giorno piatto (nebbia, mezzo grado di guadagno) è oltre il picco dalla
   mattina: non ha caldo da pianificare, e la notte è la prossima cosa. Prima dell'alba il giorno è
   avanti.
2. **Il gelo della notte che viene si dice dal picco, con la sua notte.** Prima la notte in cui si
   è (fino alle 10:00 di oggi), poi, solo dal picco, quella che viene (fino alle 10:00 di domani).
   Le parole: «Gelo stanotte, minima 0° verso le 05:00»; dal tramonto, quando l'hero stampa già
   «Stanotte 0°» (`Tonight`, 7 dic 2026), «Gelo stanotte, più intenso verso le 05:00», per non dire
   due volte lo stesso numero (lo stesso numero della stessa riga, confrontato uguale); nella
   notte in cui si è, dopo mezzanotte, «Gelo verso le 05:00», che non ha bisogno di dire quale
   notte. Sulle card «Gelo stanotte, 0°» (le card non hanno la riga della sera dell'hero). In
   inglese «Frost tonight, low of 0° around 05:00», «Frost tonight, hardest around 05:00», «Frost
   around 05:00», «Frost tonight, 0°».
3. **Anche l'ombrello e il caldo di domani aspettano il picco** (i gradini 8 e 9): al mattino la
   frase tranquilla nomina già la pioggia di domani («Prossima pioggia domani») quando oggi non ha
   altro da dire, e la notizia di domani torna intera dal pomeriggio.
4. **La mattina tranquilla che cambia dice come** (`OpenDaySentence.turn`). Finché il giorno è
   avanti, se la riga di oggi della settimana ha due cieli o qualcosa che cade, la sua frase prende
   il posto della frase sull'asciutto, **senza il tratto che l'hero mostra già** (il tratto che
   contiene la parte del giorno in cui si è): sotto «Nuvoloso», «Quasi sereno dal pomeriggio,
   massima 8° verso le 13:00», e non «Coperto al mattino, …», che contraddirebbe la parola
   dell'hero con un sinonimo. Il periodo asciutto è della settimana e torna dopo il picco. Sulle
   card una proposizione sola: quel che cade, se c'è, altrimenti il primo cielo che viene («Quasi
   sereno dal pomeriggio»). La stessa frase arriva al riassunto del mattino
   (`TodayStateBuilder.todaySentence`). Contato sullo stesso archivio (`cloud_cover` della
   previsione, con il voto per parte del giorno della riga): una mattina su tre fra ottobre e
   aprile (35–37%) ha un cambio di cielo dopo le 09:00; la riga di oggi in due tratti era giusta
   il 61–65% delle volte dal mattino (misura del 6 dic 2026, archivio 20). Un giorno di un cielo
   solo e niente che cade resta alla frase sull'asciutto.

**Un limite accettato.** Nel riassunto della sera la riga chiusa ripete il numero del gelo che la
riga della notte, aperta, dice anche lei: la riga chiusa deve reggersi da sola.

**Dove sta scritto.** `HeadlineEngine` (la scala, `dayAhead`, `calm`), `OpenDaySentence.turn`,
`OpenDaySentenceText.brief`, `HeadlineText`, le stringhe IT/EN, `TodayStateBuilder` e
`AlertNotifier`; VISION §3.3, DESIGN §8.1 e la riga della brina, STATES §6 e §7, la guida («La
frase»), il CHANGELOG.

**Come è stato verificato.** I test del motore sulla giornata di Cavenago ora per ora (07:54 e
12:30 niente gelo; 13:10 «stanotte»; dal tramonto con la minima dell'hero; 00:30 la notte in cui si
è; 05:10 niente, gela già; un giorno piatto; l'ombrello e il caldo di domani dal picco; il cambio
della mattina e la sua assenza dopo il picco o con un cielo solo), quelli di `OpenDaySentence.turn`,
delle parole del gelo in italiano e in inglese, del cambio senza il tratto dell'ora e sulle card;
la suite intera e il lint. Le immagini del README rigenerate e guardate: cambiano `today-now`,
`today-foldable`, `widgets` e `notification-summary`. Nella registrazione di Milano (lunedì 23
novembre, 09:40, «Velato») la frase era l'ombrello di domani; ora è il cambio, «Nuvoloso in serata,
massima 10° verso le 14:00» sull'hero («Partly cloudy in the evening, high of 10° around 14:00»
nell'inglese del README), e «Nuvoloso in serata» sulle card e nel riassunto del mattino. È la
conseguenza voluta dei punti 3 e 4 insieme: un mattino che cambia dice il cambio, e la pioggia di
domani (88% sulla riga di martedì) torna nella frase dal picco.

## La parola di adesso sulle card (committente, 9 dic 2026)

**La domanda.** Nelle immagini rigenerate poco sopra le card dicevano «Partly cloudy in the
evening» come l'hero, ma l'hero ha sopra la frase la parola del cielo di adesso («High cloud») e le
card no: il cielo di adesso, a parole, non c'era. È giusto così?

**No, ed era un errore della sezione precedente.** Togliere il tratto di adesso dalla frase del
cambio ha senso solo dove la parola di adesso sta scritta subito sopra, cioè sull'hero. Sulle card
la frase del cambio aveva preso il posto proprio di quella parola, che un mattino tranquillo
stampava come ripiego (`NowWidget.sentence`, «il cielo di adesso, che è quello per cui la card
esiste»): su «In parole», che di serie non ha l'icona, il cielo di adesso era sparito del tutto; su
«A colpo d'occhio» restava solo l'icona, e quella del velato è sottile. Lo stesso nella riga
chiusa del riassunto del mattino, che ha il cielo di adesso solo da aperta.

**Le decisioni** (proposte e accettate: «Sì, implementa i tuoi suggerimenti»):

1. **Allineare quel che si dice, non la stringa.** Hero e card dicono le stesse due cose, il cielo
   di adesso e il cambio; l'hero su due righe, la card in una frase, nel suo registro breve.
2. **Sulle card la parola di adesso, poi il cambio**: «Velato, nuvoloso in serata»
   (`Headline.Calm.sayingNow`, `OpenDaySentence.Sentence.sayNow`); è la parola dell'hero e la prima
   proposizione della sua frase. Lo stesso nel riassunto del mattino: «Velato, nuvoloso in serata,
   massima 10° verso le 14:00.», e se non sta in una riga «Velato, nuvoloso in serata.». La
   «Finestra» con il meteo dell'ora no: la sua riga sopra dice già «6° · Velato»
   (`NowWidget.headline`, per le card che stampano la parola altrove).
3. **Un cambio verso il cielo di adesso non è un cambio** (`OpenDaySentence.turn`). Oltre al tratto
   in cui si è, si tacciono i tratti seguenti con la stessa parola del cielo di adesso (letta da
   `ConditionWord`, la stessa per l'hero e per la riga); se non resta niente da dire, nemmeno
   qualcosa che cade, non c'è cambio e torna la frase tranquilla. Sotto «Quasi sereno» una
   mattinata coperta nel complesso e un pomeriggio quasi sereno davano «Quasi sereno dal
   pomeriggio», un cambio che non c'è. Vale anche sull'hero. Prima del mattino si tace anche il
   mattino, se è il cielo della notte.

**Le alternative scartate.** Il solo «Velato» sulle card, come prima, perdeva il cambio che il
committente aveva chiesto al mattino. La frase intera della riga di oggi («Velato fino al
pomeriggio, nuvoloso in serata») è lunga per una card, e il suo primo tratto riassume la mattina e
può non essere l'icona dell'ora. Una riga in più sulle card con la parola, come l'hero, cambiava le
4×1 appena allineate al dp con la famiglia.

**Il costo.** La frase delle card si allunga di una parola: in italiano di solito due righe, i casi
lunghi tre («Poco nuvoloso, quasi sereno dal pomeriggio»), dove su «In parole» 4×1 la regola del
7 dic 2026 lascia la frase intera e toglie massima e minima. Il committente la segue sul telefono
nelle prossime settimane («se la frase si allunga mi va bene, la tengo controllata io»).

**Come è stato verificato.** I test di `OpenDaySentence.turn` (il tratto in cui si è, la notte
prima del mattino, il cambio verso il cielo di adesso che non c'è, quel che cade dopo che resta, un
terzo tratto), delle parole (la parola di adesso prima, nella forma intera e sulla card; prima del
mattino «Sereno, coperto al mattino»), del motore (il cambio con il suo codice di adesso; sotto
«Quasi sereno» nessun cambio e la frase tranquilla) e della frase tranquilla con `sayingNow`; la
suite intera e il lint. Le immagini del README rigenerate e guardate: cambiano `widgets` e
`notification-summary`, l'hero no. Le card e il riassunto dicono «High cloud, partly cloudy in the
evening». In inglese la frase va su tre righe sulle due 4×1, e su «In parole» massima e minima
escono, come vuole la regola del 7 dic 2026; in italiano «Velato, nuvoloso in serata» è più corta
(26 caratteri contro 40) e non l'ho disegnata. Nel riassunto aperto «Velato» si legge due volte,
nella prima riga e in «Adesso 6° · Velato»: è lo stesso limite accettato per il gelo della sera,
la riga chiusa deve reggersi da sola.

## La review della frase del mattino: mezzogiorno, l'alba e un test (committente, 9 dic 2026)

**La review** chiesta dal committente prima di chiudere la sessione ha trovato quattro cose, e il
committente ha chiesto di correggerle tutte («Sì, correggi tutti e quattro i punti»).

1. **Il gelo della notte dopo detto «stanotte» nel posto sbagliato.** La notte che viene si
   apriva con il solo picco del giorno passato. Un giorno che si raffredda da mezzanotte (un fronte
   freddo) ha il picco alle 00:00, e alle 00:30 la frase diceva «Gelo stanotte, minima −2° verso le
   05:00» di una notte a 28 ore, letta come quella in cui si è. Un giorno grigio e piatto (meno di
   un grado di guadagno, frequente in pianura padana d'inverno) è oltre il picco dalla mattina, e
   alle 08:00 tornava il caso di Cavenago, con «stanotte» che a colazione si legge come la notte
   appena passata. **Ora la notte che viene e il domani chiedono il picco e mezzogiorno**
   (`HeadlineEngine.nightAhead`, `LATER_FROM`): prima di tutti e due la frase è della giornata.
2. **Lo stesso per l'ombrello e il caldo di domani**, che dopo mezzanotte dicevano «domani» del
   giorno dopo quello appena cominciato. C'era da prima (scattavano a ogni ora); lo stesso cancello
   lo chiude. Lo stesso anche nella frase tranquilla: la brina della notte che viene e il campo di
   domani solo da mezzogiorno, «brina adesso» a ogni ora; il cambio della mattina vale fino a quel
   punto, così una mattina piatta che cambia dice il cambio, e prima di mezzogiorno non dice il
   domani.
3. **«Stanotte» per un'ora del mattino.** La notte che viene arriva alle 10:00 di domani, e un
   minimo alle 09:00 (un fronte del mattino) diventava «Gelo stanotte, … verso le 09:00». Ora
   «stanotte» solo per un'ora prima dell'alba del posto (`SkyAlmanac`, come `Tonight`); dopo l'alba
   la frase dice l'ora sola, «Gelo verso le 09:00».
4. **Un test per le card e la «Finestra».** Nessun test teneva la differenza fra le card, che dicono
   la parola di adesso prima del cambio, e la «Finestra» con il meteo dell'ora, che no: ora la tiene
   `WindowWeatherTest`, sulla Milano registrata alle 09:40, che ha proprio un cambio.

**Come è stato verificato.** I test nuovi del motore: un giorno piatto alle 08:00 (niente) e a
mezzogiorno («stanotte», 06:00); un giorno che si raffredda da mezzanotte, alle 00:30 (niente) e
alle 13:00 («stanotte», 05:00); un minimo alle 09:00 dopo l'alba di Brianza (senza «stanotte»); una
mattina piatta con il cambio e senza il campo di domani, che torna alle 13:00. I test della giornata
di Cavenago leggono ora l'alba in Brianza (il report d'esempio è New York). La suite intera e il
lint; le immagini del README rigenerate, che non cambiano perché la registrazione è un mattino con il
picco davanti.

## Le prove sul telefono, chiuse (committente, 9 dic 2026)

Prima del merge della PR #212 il committente: «chiudi tutti i punti relativi a prove da fare sul
telefono perché le ho fatte. Anche quelle passate. Mi rimangono fuori solo quelle relative a
TalkBack che per il momento non riesco a fare».

**Segnate fatte**, in «Aperto», le sedici caselle (quindici, dopo la riapertura detta sotto) delle prove sul telefono ancora aperte: l'icona
di «A colpo d'occhio» più dentro; le stelle cadenti; il cielo dei widget; 20.6; le notifiche che
vanno a capo fra le frasi (telefono e tablet); la frase di oggi e la riga della sera; la notifica
dell'Aeronautica che parla da adesso; le notifiche degli avvisi che restano vere nel pannello; le
altre notifiche che se ne vanno alla loro ora; la frase intera sulle card a una riga; il nome
all'altezza delle etichette della famiglia; il margine basso come quello alto; la card
dell'Aeronautica sulla posizione; il numero a 34 sp con l'icona più grande e i gradi ad anello;
l'icona centrata sulle cifre; la frase del mattino e il gelo della sera (la lunghezza della frase
sulle card la segue il committente nelle settimane di prova, come aveva detto). **Quest'ultima è
riaperta lo stesso giorno**: è nata in questa PR e il committente non l'ha ancora provata («Quelle
nate in questa PR non le ho ancora provate»); le altre quindici restano chiuse.

**Resta aperto, delle prove sul telefono, solo TalkBack**, raccolto in una casella sola («Le prove
con TalkBack, sul telefono»): le due caselle che lo contenevano (il nome all'altezza delle
etichette, il numero a 34 sp) sono chiuse per tutto il resto.

**Restano aperte, perché non sono prove sul telefono**, le caselle che aspettano un tempo o una
stagione, una misura o una decisione:

- dal vivo, quando il cielo lo porta: la nebbia dei due modelli, l'hero nelle ore da 0,1 mm,
  «Velato», la brina che resta da vedere (una sera di sola brina), i rovesci possibili, e
  d'estate il temporale senza la soglia, il temporale possibile, i rovesci e il cielo dei tre
  modelli;
- le misure: il cielo d'inverno contro il satellite (da febbraio 2027) e i rovesci in pianura
  padana ricontati con l'HSS (dopo l'estate 2027);
- un caso raro nel codice: il temporale possibile accanto a un'ora vuota;
- una decisione: «Aggiornato…» con il testo grande su un 4×1 basso.

## La brina di Cavenago del 9 dic 2026, verificata (committente, 9 dic 2026)

**Il caso.** La sera dell'8 dic 2026 l'app diceva la brina per il mattino a Cavenago di Brianza;
alle 08:00 del 9 il committente non ne ha vista su campi e alberi. Verificato lo stesso giorno, con
poche chiamate: la previsione di Open-Meteo per Cavenago (l'archivio del giorno stesso e la corsa
del giorno prima, la copertura dei due testimoni: 4 chiamate), i METAR di Linate e Orio al Serio
(2), e la stazione MeteoSwiss più vicina con l'aria a 5 cm sull'erba, Stabio, a 55 km.

**Cosa ha letto la regola** (`MorningFrost`, STATES §6): aria fra +1,2° e +2,0°, vento 2–3 km/h e
copertura media dei tre modelli fra 23% e 55% dalle 02:00 alle 05:00, cioè il suolo stimato fra
−1,2° e −3,3°: brina. Dalle 06:00 la copertura tornava all'84–99% e la regola taceva.

**Cosa è successo.** Linate e Orio: cielo sereno dalle 23:00 circa alle 03:30, aria fra 0° e +2°,
vento sotto i 4 nodi, a Linate aria satura e foschia; dalle 03:50 nubi basse a 750–1000 m (sparse,
poi a tratti coperto), l'aria che sale a +2/+3° alle 05:00 e a +3/+4° alle 08:00. Le nubi sono
arrivate un paio d'ore prima della previsione. A Stabio, rimasta serena, l'erba era fra −1° e −5°
da mezzanotte alle 09:30: lì la brina c'era di sicuro.

**La lettura, non una misura.** A Cavenago non c'è un'osservazione del suolo. Il quadro più
probabile: una brina leggera nelle ore piccole, sciolta sotto le nubi e l'aria a +3/+4° prima delle
08:00. La regola ha fatto quel per cui è misurata (una notte in cui il suolo gela in qualche ora,
il riferimento dell'archivio MeteoSwiss), ma le frasi promettono il mattino («Brina: possibile sul
vetro dell'auto al mattino» nella sintesi della sera, «brina al mattino» sulla riga di domani), e
questa notte il mattino non l'ha tenuta. In parte è la previsione delle nubi, sbagliata di due ore,
che nessuna regola corregge; in parte è la domanda a cui la regola risponde.

**Proposta, non lanciata** (le regole delle misure, «Come è fatto»): sull'archivio della brina che
c'è già (`tools/measurements/frost-2025-10-01-2026-11-30.json.gz`, zero chiamate, pochi minuti)
contare, contro «l'erba sotto zero all'alba», la regola com'è e una variante che chiede il suolo
gelato ancora nelle ultime ore prima dell'alba, con quante notti vere si perdono. Da decidere con il
committente.

## La brina del mattino: la variante misurata (committente, 9 dic 2026)

**La domanda.** Dopo la brina di Cavenago (qui sopra) il committente ha chiesto di misurare la
variante proposta, di ricontrollarla prima («deve essere una regola pensata attentamente e che
poggi su regole corrette»), e un parere sulla sua idea che una regola più rigida eviti più falsi
positivi.

**La variante, ricontrollata prima di misurarla.** La regola risponde a «il suolo gela in qualche
ora della notte?» ed è misurata contro quello (bersaglio A); le frasi promettono il mattino. La
variante chiede il suolo gelato (la stessa stima, aria − 6 × sereno, col vento fino a 12 km/h)
nelle ore in cui si guarda, da due ore prima dell'alba del luogo a un'ora dopo: la brina c'è al
mattino se il suolo è ancora sotto zero allora. Controlli: il 6 e il 12 non si ritoccano (dicono il
suolo, non l'ora); la finestra si prova a una, due e tre ore prima dell'alba, per non scegliere un
numero fortunato; il bersaglio nuovo **M** è l'erba a 0 °C o meno nelle stesse ore del mattino, la
domanda vera; si leggono a parte le notti in cui la previsione tiene l'aria sopra zero, quelle in cui
l'app dice «brina». Sull'archivio che c'è (`tools/measurements/frost-2025-10-01-2026-11-30.json.gz`,
zero chiamate), con `tools/analyze_frost.py --morning`, che rifà tutto.

**Il risultato: la variante no, la regola resta.** Contro M la regola dell'app fa quanto contro A e
dice la brina quante volte c'è (Insubria, inverno, giorno 1: HSS 0,62, FAR 0,26, bias 0,99). La
variante taglia qualche falso allarme e perde più mattine vere: HSS 0,59 a due ore, peggio in tutti
e quattro i casi dell'Insubria; sulle sole notti della brina 0,48 contro 0,54. La lettura: il gelo
delle ore piccole nella previsione dice il mattino meglio della previsione dell'alba, le cui nubi e
la cui aria sbagliano di ore, come a Cavenago, al contrario.

**La regola più rigida** (l'idea del committente), provata in tre forme sulle notti della brina,
contro M: k = 5 dà lo stesso punteggio con meno allarmi e meno brine vere (Insubria, inverno: HSS
0,54 come oggi, FAR da 0,34 a 0,26, ma una mattina gelata su quattro non detta, bias 0,76); due ore
di fila meglio in autunno e peggio in inverno; l'aria vicina alla rugiada molto peggio (0,35). Più
rigida vuol dire meno falsi positivi e altrettanti mancati: non più giusta. Oggi, sulle notti della
brina, una su tre al mattino non la tiene (FAR 0,34): è il prezzo di prenderne due su tre, e la
notte di Cavenago è una di quelle.

**Nessun cambio** alla regola né alle parole: «al mattino» è una promessa che la regola tiene quanto
«stanotte». Scritto in STATES §11, «The morning's frost», «The morning». k = 5 era un'opzione di
gusto (meno avvisi, più mattine gelate non dette), non un miglioramento: il committente ha deciso
di lasciare tutto com'è («Ok, lasciamo così»), il 6 e le parole. Anche «brina possibile» no: nell'app
«possibile» è delle cose giuste circa una volta su due (il temporale possibile, la pioggia
possibile), e la brina, giusta due volte su tre, sta con quelle dette senza riserve; il «possibile»
della sintesi della sera resta, perché dice il vetro, un po' più caldo dell'erba misurata.

## La frase del mattino provata sul telefono (committente, 9 dic 2026)

Il committente ha provato sul telefono, con l'APK della CI della PR #212, la frase del mattino e il
gelo della sera, la parola di adesso sulle card e le correzioni della review («Ho provato. Chiudi la
prova sul telefono»): la casella in «Aperto» è chiusa. Delle prove sul telefono resta aperta solo
quella con TalkBack. Poi l'unione a `main`.

## Il gelo: l'ora dopo l'alba e il picco del giorno intero (committente, 10 dic 2026)

**La richiesta.** Una review completa delle regole con cui «Gelo» e «Brina» arrivano alla frase
dell'hero di Oggi e ai widget, un parere («le ritieni corrette?») e un confronto con Apple e
Google. Poi: «Correggi i punti 1 e 2 e esponimi le tue proposte per i punti 3, 4 e 5».

**Come è stata contata.** Le regole lette nel codice (`HeadlineEngine`, `HeadlineText`,
`MorningFrost`, `Tonight`, `NowWidget.sentence`) e rifatte in Python sull'archivio della brina che
c'è già (`tools/measurements/frost-2025-10-01-2026-11-30.json.gz`, la previsione del giorno stesso,
27 stazioni, zero chiamate), ora per ora, come se la frase fosse letta alle HH:30. Gli script sono
di lavoro e non stanno nel repository: i numeri qui sotto sono i loro, non del motore Kotlin.
L'Insubria prima, le altre fasce nello stesso verso.

**Cosa regge.** Quando la frase dice «Gelo» l'aria osservata è scesa sotto zero in 67 notti su 71
dell'inverno in Insubria (94%). Il cancello del 9 dic 2026 (il picco e mezzogiorno) fa dire «Gelo
stanotte» entro le 14:30 in 70 sere su 71. Il numero non è mai detto due volte.

**Punto 1, corretto: «stanotte» finiva all'alba, la riga dell'hero un'ora dopo.** `Tonight` conta
nella notte l'ora dopo l'alba («dove il freddo tocca il fondo»), `HeadlineEngine.beforeDawn` si
fermava all'alba. Una notte serena ha il minimo proprio lì: letto alle 15:30, il minimo cadeva
nell'ora dopo l'alba in 7 sere di gelo su 71 d'inverno e in 9 su 27 d'autunno in Insubria (16% e
31% sull'altopiano, una su due in primavera), e la frase era «Gelo verso le 08:00» alle due del
pomeriggio, senza notte e senza minima, sotto un hero che dal tramonto stampava «Stanotte −2°» di
quella stessa ora: il caso di Cavenago del 9 dic 2026 da un'altra porta. **Ora un solo confine**,
`Tonight.inNight`, per la riga dell'hero e per la frase: «Gelo stanotte, minima −2° verso le
08:00», e dal tramonto «più intenso verso le 08:00». Il minimo di un fronte più tardi nel mattino
(dall'1 al 4% in Insubria) resta all'ora sola, come deciso il 9 dic 2026 («La review della frase
del mattino», punto 3), che questa sezione cambia solo nel confine: dall'alba all'ora dopo.

**Punto 2, corretto: il picco del giorno era letto sulle sole ore rimaste.** `todaysPeak` prendeva
la massima delle ore da adesso a mezzanotte: la sera, un'ora di un grado più calda di adesso (un
föhn, le nubi che arrivano) tornava a essere «il picco», il giorno tornava avanti, e per quell'ora
«Gelo stanotte» taceva; la frase tranquilla al suo posto avrebbe detto «massima 4° verso le 22:00»
di un giorno arrivato a 8° (letto nel codice, non visto a schermo). Contato: 8 sere di gelo su 71
d'inverno e 5 su 27 d'autunno in Insubria, 17 su 104 nelle valli, quasi tutte dopo le 16:00. **Ora
la massima è del giorno intero**, le ore passate comprese (`WeatherReport.hoursSoFar`), e il picco
è la prima ora rimasta che la stampa; se nessuna la stampa il picco è alle spalle. Dopo: 1 su 71 e
0 su 27 in Insubria, 5 su 104 nelle valli (quel che resta è un pomeriggio che scende e risale alla
sua massima, dove il picco è davvero ancora avanti). Vale per tutto quello che gira su `dayAhead`:
l'ombrello e il caldo di domani, il campo di domani, la brina, il cambio della mattina.
- **Non «la prima ora del giorno che stampa la massima»**, scartata: una notte mite che stampa lo
  stesso numero del pomeriggio (7,6° all'una, 8,0° alle 15:00) avrebbe messo il giorno alle spalle
  alle otto del mattino.
- **Quel che cambia al mattino**: un giorno che ha avuto la massima nella notte (un fronte) non
  dice più «massima 5° verso le 14:00» del rimbalzo del pomeriggio, che contraddiceva il «Massima
  6°» dell'hero: alle 08:30 succede nell'1% delle mattine in Insubria, fino al 3% nelle valli.
- **Un report senza ore passate** (letto a mezzanotte, o un test) si legge come prima.

**Proposto, non deciso** (i punti 3, 4 e 5 della review; la casella in «Aperto»):
3. **«Gelo verso le 06:00» si legge come un inizio**, come «Nebbia verso le…», ed è l'ora della
   minima: nella notte in cui si è, l'ora detta cade due ore o più dopo la prima ora sotto zero nel
   45% delle volte d'inverno in Insubria (24 su 37 alle 00:30).
4. **«Brina adesso» al mattino non esce**: 0 volte su 78 mattine d'inverno con la brina sul suolo
   alle 06:30 secondo la regola, perché il picco è avanti e tiene il posto (STATES §7, «By day the
   peak keeps its place»). Contato per la proposta: dove la regola dice il suolo gelato nell'ora,
   l'erba era a 0 °C o meno in quell'ora o nella seguente in 58 mattine su 78 d'inverno in
   Insubria alle 06:30 (74%; 79% alle 07:30; 73% d'autunno), nell'83% nelle valli e nel 56%
   sull'altopiano: «adesso» è una parola forte per un'ora, «stamattina» regge meglio.
5. **La brina non arriva alle card**, ed è spesso un gelo vero: nelle notti dette «brina» l'aria
   osservata è scesa sotto zero nel 45% dei casi d'inverno in Insubria (57 su 128; l'osservato è la
   minima dell'ora, e Stabio e Magadino sono conche fredde: un'indicazione, non una misura).

**Apple e Google, solo come confronto.** Nessuna delle due ha una parola né una regola per il gelo
o la brina: il gelo arriva come numero (la minima) o come allerta ufficiale, in cima alla pagina,
dove il paese la fornisce. Chiaro dice di più, con una regola misurata.

**Dove sta scritto.** `HeadlineEngine` (`inTheNight`, `todaysPeak`, `dayAhead`), `Tonight.inNight`,
`HeadlineEngineTest`; STATES §7, DESIGN §8.1, il CHANGELOG. Le stringhe non cambiano.

**Come è stato verificato.** Tre test nuovi del motore (`HeadlineEngineTest`): un minimo alle
08:00, minuti dopo l'alba di Brianza, è «stanotte» e con la minima dell'hero non ripete il numero;
la sera di Cavenago con 4,5° alle 22:00 sopra i 3° delle 20:00 non riapre il giorno (e senza le
ore passate sì, come prima); una notte mite che stampa la massima del pomeriggio non mette il
picco alle spalle, un fronte con la massima a mezzanotte sì. Il minimo di un fronte alle 09:00
resta senza «stanotte», con il suo test del 9 dic 2026. La suite intera e il lint, verdi. Il
riconteggio in Python sull'archivio, con le due regole nuove: i numeri scritti sopra. Le immagini
del README non sono rigenerate: nella registrazione di Milano (23 novembre, 09:40) la massima del
giorno è alle 14:00–15:00, davanti, nessuna ora passata la supera e nessuna ora gela. Da provare
sul telefono: la casella in «Aperto».

**Il registro ha passato le ~1 000 righe** (dal 7 dic 2026): l'archivio 21 è da fare, come passo
suo («Come è fatto»).

## Le parole del gelo, la brina del mattino e la brina sulle card (committente, 10 dic 2026)

**La richiesta.** Dopo le due correzioni qui sopra: «Sì, implementa tutte e tre le proposte», cioè
i punti 3, 4 e 5 della review. E una regola per il lavoro: dove una scelta dipende da una decisione
del 9 dic 2026 e la review consiglia altro, dirlo, perché le decisioni si possono cambiare:
«l'importante è fare una scelta migliore per l'utente che utilizza l'app».

**3. Le parole del gelo dicono che l'ora è della minima.** Nella notte in cui si è, «Gelo, più
intenso verso le 06:00» al posto di «Gelo verso le 06:00», sull'hero e sulle card: la stessa ora e
la stessa affermazione, con le parole che la sera usa già dal tramonto. La forma di prima era
quella di «Nebbia verso le…», la cui ora è un inizio, e si leggeva così: l'aria era sotto zero due
ore o più prima dell'ora detta nel 45% delle volte d'inverno in Insubria. Non l'ora d'inizio
(«Gelo dalle 02:00»): esclusa il 9 dic 2026, e l'ora in cui la previsione passa lo zero si sposta
di ore per mezzo grado (un giudizio, non una misura). **La minima di un fronte oltre l'ora dopo
l'alba** (`Headline.Frost.tomorrowMorning`), detta il pomeriggio prima, è «Gelo domattina, minima
−1° verso le 09:00», e sulle card «Gelo domattina, −1°»: l'ora sola, decisa il 9 dic 2026 («La
review della frase del mattino», punto 3), alle due del pomeriggio non diceva di quale giorno. Con
la minima sempre, anche dal tramonto, e questo è in più rispetto alla proposta: lo «Stanotte» dell'hero si ferma
all'ora dopo l'alba e quel numero non lo stampa mai.

**4. La brina del mattino in cui si è.** Da mezzanotte all'ultima ora di brina della notte in corso
(le 10:00 al più), con l'aria che resta sopra zero, la frase tranquilla **comincia** con la brina e
tiene il picco: «Brina stamattina, massima 8° verso le 13:00» (`Headline.Calm.morningFrost`). Al
suo posto cedono il periodo asciutto («Asciutto per i prossimi 7 giorni», «Prossima pioggia
domani») o il cambio del cielo della mattina, che tornano quando la brina è finita. **Un cambio
che porta qualcosa che cade resta lui**, e la brina tace: quel che cade oggi viene prima del gelo,
nella frase tranquilla come sulla scala. Tutto quel che dice la scala viene prima, come la sera.
- **«Stamattina», non «adesso».** Contato sull'archivio: dove la frase la dice alle 06:30, l'erba
  gela in qualche ora rimasta del mattino in 78 mattine su 104 d'inverno in Insubria (75%; 66%
  d'autunno), nell'84% nelle valli e nel 59% sull'altopiano; ora per ora («adesso») 74% in Insubria
  e 56% sull'altopiano. Alle 09:30, con una sola ora rimasta, sull'altopiano scende al 36%.
- **Quanto spesso**: alle 06:30 in 104 mattine d'inverno su 450 in Insubria (23%), quando la scala
  tace; prima del cambio, zero.
- **«Brina adesso» dopo mezzanotte non c'è più**: usciva solo nelle mattine piatte (il picco non
  avanti), ed è «Brina stamattina» anche lì. Resta la sera, dalle 18:00.
- **Cambia la decisione 4 del 9 dic 2026** («La frase del mattino e il gelo della sera»): nel
  mattino di brina il cambio del cielo non è detto. Detto al committente, con l'alternativa.

**5. La brina sulle card.** Le card dicono la brina dopo la parola del cielo di adesso, come
dicono il cambio della mattina: «Sereno, brina stanotte» la sera (e «Sereno, brina adesso»),
«Sereno, brina stamattina» al mattino (`Headline.Calm.sayingNow(nowCode)`, `HeadlineText.
frostBrief`). Sulla «Finestra» con il meteo dell'ora, che la parola la scrive sopra, la brina
sola, «Brina stanotte», **al posto della frase del cielo della notte** o del prossimo momento di
luce: è la riga che lì dice che cosa fa il giorno, come fa già con «Gelo stanotte, −2°». Fino a
ieri le card lasciavano la brina alla pagina dell'app (STATES §7, 2 dic 2026, che questa sezione
cambia), e una sera di brina diceva «Sereno» e basta. Il perché: nelle notti dette «brina» l'aria
osservata è scesa sotto zero nel 45% dei casi d'inverno in Insubria, non è una notizia minore.
**La soglia fra gelo e brina non si tocca**: con l'aria prevista fra 0° e 1° il gelo vero c'è stato
18 volte su 38, «Gelo» scenderebbe dal 94% di volte giuste, e il numero a schermo resterebbe +1°.

**Lasciato al committente** (la casella in «Aperto»):
- **«Brina adesso» la sera** (Fase 19.3, 2 dic 2026): ora per ora regge il 61–76% delle volte in
  Insubria e il 39–51% sull'altopiano (l'erba a 0 °C o meno nell'ora o nella seguente). La proposta:
  «brina stanotte» sempre, che è la notte misurata.
- **Nel mattino di brina, il cambio del cielo o il picco.** Fatto come proposto e accettato: la
  brina e il picco. L'alternativa: la brina e il cambio, quando c'è («Brina stamattina, quasi
  sereno dal pomeriggio»), perché la massima l'hero la stampa già e il cambio no.

**Le decisioni del 9 dic 2026, rilette.** Confermate: il picco e mezzogiorno che dividono la
frase; il gelo della notte che viene dal pomeriggio, con «stanotte», la minima e la sua ora, e
dal tramonto «più intenso»; l'ombrello e il caldo di domani dal picco; la parola di adesso sulle
card prima del cambio; un cambio verso il cielo di adesso che non è un cambio; la regola della
brina con il 6 e le parole «al mattino». Cambiate oggi, tutte dette: il confine di «stanotte»
(dall'alba all'ora dopo), come si legge il picco (la massima del giorno intero), le parole del
gelo nella notte in cui si è, il minimo di un fronte («domattina» con la minima), il cambio del
cielo che nel mattino di brina cede il posto.

**Dove sta scritto.** `HeadlineEngine` (`Headline.Frost.tomorrowMorning`, `Headline.Calm.
morningFrost` e `nowCode`, `calm`), `HeadlineText` (`frostBrief`), le stringhe IT/EN
(`headline_frost`, `headline_frost_morning`, `headline_frost_morning_brief`,
`headline_calm_frost_morning`, la guida), `NowWidget.sentence`, `AlertNotifier.daySentence`;
STATES §7, DESIGN §8.1 e la riga della brina, il CHANGELOG.

## Le due scelte lasciate al committente: sempre «brina stanotte», e il cambio dopo la brina (committente, 10 dic 2026)

**La richiesta.** Sulle due scelte lasciate aperte qui sopra («Le parole del gelo, la brina del
mattino e la brina sulle card», «Lasciato al committente»): «ti dò l'ok per cambiarli. 1. Ok.
2. Direi la seconda che dà più informazione. La temperatura massima è già visibile nell'hero.»

**1. «Brina adesso» non c'è più.** La sera la brina è «brina stanotte» anche quando è già a terra,
sull'hero, sulle card («Sereno, brina stanotte») e nei riassunti. Cambia la forma della Fase 19.3
del 2 dic 2026 (`Headline.Calm.Warmth.Frost(ongoing)`, ora un oggetto senza campi; la stringa
`headline_calm_frost_now` tolta). Il perché, contato sull'archivio: dove la frase diceva «adesso»,
l'erba era a 0 °C o meno in quell'ora o nella seguente 19 volte su 25 alle 18:30, 27 su 44 alle
20:30 e 31 su 44 alle 22:30 d'inverno in Insubria (61–76%), e 39–51% sull'altopiano; «stanotte» è
la notte su cui la regola è misurata. Dopo mezzanotte resta «Brina stamattina».

**2. Nel mattino di brina, dopo la brina il cambio del cielo.** Quando il giorno cambia, la
seconda metà è il cambio e la massima non è detta: «Brina stamattina, quasi sereno dal
pomeriggio». Quando il giorno tiene un cielo solo resta la massima: «Brina stamattina, massima 8°
verso le 13:00». Il perché è del committente: la massima l'hero la stampa sopra la frase (e i
riassunti nella riga sotto, «Minima …, massima …»), il cambio non lo dice nessun altro. Si perde
l'ora del picco, che resta nelle ore.
- **Cade l'eccezione scritta qui sopra** («un cambio che porta qualcosa che cade resta lui, e la
  brina tace»): era la regola di quando una delle due cedeva. Ora si dicono tutte e due, la brina
  prima perché è del mattino: «Brina stamattina, coperto dal pomeriggio, qualche goccia in
  serata». Non è nella risposta del committente parola per parola: è la stessa scelta portata al
  caso vicino, e gli è stata detta. Quante volte capita non è contato: l'archivio della brina
  non ha le precipitazioni.
- **Senza la parola del cielo di adesso** dopo la brina, anche nel riassunto del mattino: la
  brina ha già detto il mattino.
- **Le card non cambiano**: hanno posto per una frase dopo la parola del cielo, ed è la brina
  («Sereno, brina stamattina»); se il cambio porta qualcosa che cade, quello («Sereno, qualche
  goccia in serata»), come prima.
- **Il riassunto del mattino**, se la frase intera non entra nella riga chiusa, tiene la brina
  sola, prima del cambio o della massima soli.

**Dove sta scritto.** `HeadlineEngine.calm` e `Headline.Calm` (`morningFrost` con `turn`,
`Warmth.Frost`), `HeadlineText` (`calm`, il ramo breve), `AlertNotifier.daySentence` (l'ordine
delle forme), le stringhe IT/EN; STATES §7, DESIGN §8.1 e la riga della brina, VISION §3, il
CHANGELOG.
