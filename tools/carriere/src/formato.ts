// CA-0a, Fase A: abbozzo del formato dei dati di una carriera (proposta in docs/design/carriere/prototipo-fase-a.md).
// Questi tipi sono lo schema leggibile; in Fase B diventano anche un controllo di validità con messaggi per percorso.
// Tutti i nomi sono in italiano come i documenti delle carriere; gli identificativi sono minuscoli con trattini.

/** La versione del formato (docs/carriere/formato.md): la scrive ogni carriera convertita e ogni pacchetto. */
export const FORMATO = '1.0';

/** Formato 0.3 (F5): la rarità della carta che un nodo offre alla prima vittoria valida, come si scrive in `[Carta: …]` ridotta a id. */
export const CARTE = ['comune', 'non-comune', 'rara'] as const;
export type CartaNodo = typeof CARTE[number];

/**
 * Formato 0.3 (F7): le tappe dell'account, elenco chiuso. `pvp` viene dallo sblocco `pvp` e non si scrive; `tutorial` e `primo-finale`
 * valgono solo nella carriera indicata (DC27 (4)).
 */
export const TAPPE = ['tutorial', 'pvp', 'primo-finale', 'superboss', 'cento-per-cento'] as const;
export const TAPPE_DI_CARRIERA: Record<string, string> = {'tutorial': 'tutorial', 'primo-finale': 'principale'};

/** Una carriera convertita: un grafo di nodi (le tappe della mappa) con achievement e sblocchi obbligatori. */
export type Carriera = {
  formato: typeof FORMATO;
  id: string;
  titolo: string;
  fonte: string;               // file markdown da cui viene
  inizio: string;              // id del primo nodo
  obbligatori: string[];       // sblocchi che ogni percorso fino a una fine «completata» deve dare
  nodi: Nodo[];
  achievement: Achievement[];
};

/** Un nodo è una tappa della mappa: una sequenza di passi senza rami, che finisce con un'uscita. */
export type Nodo = {
  id: string;
  etichetta: string;           // «Scena 1», «B»: come lo chiama l'autore
  titolo: string;              // come appare sulla mappa
  segreto?: true;              // non disegnato sulla mappa finché non lo si è visto in un giro
  // Mockup della principale 0.3.2: una «tasca», una scena che si apre perdendo e pende dal nodo perso, senza strade proprie sulla bacheca
  // (la storia riprende dal nodo perso). «[Nodo: segreto; tasca]».
  tasca?: true;
  condizione?: Condizione;     // per entrarci (oltre all'arco che ci porta)
  passi: Passo[];
  uscita: Uscita;
  riga: number;
};

/** Dove porta la fine di un nodo, un'opzione di una scelta o una sconfitta. */
export type Destinazione =
  | {nodo: string; da?: 'scelta'}  // da: 'scelta' rientra nel nodo saltando fino alla sua scelta (ritorno alla scelta)
  | {fine: Esito; finale?: string};  // finale: titolo di una fine con nome (P7), per distinguere più fini con lo stesso esito

export type Esito = 'completata' | 'fallita';

/**
 * Uscita dal nodo dopo l'ultimo passo. Se l'ultimo passo è una scelta con destinazioni, l'uscita è 'scelta'. Mockup della principale 0.3:
 * uscite condizionate («→ Fine: completata, X [Se …]», una per riga), vale la prima la cui condizione vale.
 */
export type Uscita = {verso: Destinazione} | {scelta: true} | {condizionate: {se?: Condizione; verso: Destinazione}[]};

/** Le uscite di un nodo come lista (una sola, senza condizione, per un'uscita semplice; nessuna se esce da una scelta). */
export const usciteDi = (n: Nodo): {se?: Condizione; verso: Destinazione}[] =>
  'verso' in n.uscita ? [{verso: n.uscita.verso}] : 'condizionate' in n.uscita ? n.uscita.condizionate : [];

export type Passo =
  | Battuta
  | {tipo: 'narrazione'; testo: string; se?: Condizione; riga: number}
  | {tipo: 'messaggio'; da?: string; testo: string; se?: Condizione; riga: number}
  | {tipo: 'regia'; nota: string; riga: number}                       // testo libero dell'autore: non si legge, non fa nulla
  | {tipo: 'sfondo'; sfondo: string; variante?: string; riga: number}
  | {tipo: 'sprite'; sprite: string; posa?: string; azione: 'entra' | 'esce' | 'posa'; riga: number}
  | {tipo: 'effetto'; effetto: 'scossa' | 'sfarfallio'; variante?: string; riga: number}
  | {tipo: 'suono'; suono: string; riga: number}                      // fuori dal prototipo: tenuto per CA-0
  // Mockup della principale (14 novembre 2026): segno e sblocco possono avere una condizione, «[Se …] [Sblocca: …]», per gli starter
  // garantiti («chi ancora non ha preso le tue parti lo fa qui») e per chi gioca una partita a seconda della strada fatta.
  | {tipo: 'segno'; segno: string; valore: string; se?: Condizione; riga: number}
  | {tipo: 'sblocco'; sblocco: string; se?: Condizione; riga: number}
  | {tipo: 'achievement'; achievement: string; riga: number}
  | {tipo: 'tappa'; tappa: string; riga: number}                     // formato 0.3: una tappa dell'account (F7)
  | Partita
  | Catena
  | Scelta;

export type Battuta = {
  tipo: 'battuta';
  chi: string;                 // id del personaggio o della figura in ombra (cast.json)
  nome?: string;               // nome mostrato, se l'autore usa un alias («Un amico»)
  espressione?: string;        // assente per le figure in ombra
  fuoriCampo?: true;           // nome senza ritratto
  testo: string;               // con {giocatore} ancora da sostituire
  se?: Condizione;
  stacchi?: {chi: string; espressione: string}[];  // la battuta arriva a pezzi, con stacchi su chi ascolta
  interrotta?: true;           // la battuta dopo entra prima che questa finisca
  riga: number;
};

/** Al posto della partita, nel prototipo: «vinci» e «perdi». Dopo la vittoria i passi del nodo continuano. */
export type Partita = {
  tipo: 'partita';
  id: string;                  // «partita-1»
  modo: 'duello' | 'ffa';
  giocatore: Rif;              // chi prende le parti del giocatore (D14)
  avversari: Rif[] | {altriFra: string[]};  // {altriFra}: tutti al tavolo tranne il giocatore (il giocatore non è mai «a scelta» qui)
  modificatori?: string[];     // modificatori di incontro dichiarati: id del catalogo (docs/carriere/modificatori.md, F5 e F11)
  ritento?: Battuta[];         // battute prima di ritentare, sempre saltabili
  sconfitta?: Destinazione;    // assente: si ritenta; presente: la sconfitta apre un ramo
  carta?: CartaNodo;           // formato 0.3: la rarità della carta del nodo (F5)
  riga: number;
};

/**
 * Mockup della principale 0.3.7 (III5, il boss finale): una partita a catena. Ogni personaggio sbloccato in quel giro fa un duello contro lo
 * stesso avversario, uno alla volta nell'ordine che sceglie il giocatore, senza ritento. Si vince solo se vincono tutti; la prima sconfitta
 * finisce la catena e porta alla sconfitta (obbligatoria). Prima di ogni duello l'avversario ha una battuta per chi gioca.
 * Nel markdown: «→ Partita N, a catena: … contro X», «[Catena: …]» (la regola, a parole), «[Sconfitta: → …]» e, per ogni personaggio,
 * «[Catena, prima di Y] **X** (espressione): battuta».
 */
export type Catena = {
  tipo: 'catena';
  id: string;                  // «partita-iii5»
  avversario: Rif;
  // Chi può essere in catena: i personaggi con una battuta «prima di». `sblocco`: lo starter da avere preso in questo giro per esserci
  // (assente per chi viene dal tutorial: Mara e Spazienzio, sempre in catena). Il convertitore lo ricava dalla convenzione `starter-<id>`.
  giocatori: {personaggio: string; sblocco?: string; prima?: Battuta}[];
  modificatori?: string[];
  sconfitta: Destinazione;     // la prima sconfitta finisce la catena
  carta?: CartaNodo;           // formato 0.3: la rarità della carta del nodo, per tutta la catena (F5)
  riga: number;
};

/**
 * Un personaggio fisso o quello scritto in un segno (per esempio il personaggio scelto). Mockup della principale 0.3: «a scelta fra …», il
 * giocatore sceglie il personaggio prima della partita (non è una scelta di storia); con un segno davanti («{x} o a scelta fra …») la scelta
 * c'è solo se il segno non è assegnato.
 */
export type Rif = {personaggio: string} | {segno: string} | {sceltaFra: string[]; segno?: string};

export type Scelta = {
  tipo: 'scelta';
  modo: 'muta' | 'messaggio';  // muta: con chi andare (D14, D16); messaggio: risposta scritta sul telefono
  domanda?: string;
  // Mockup della principale 0.3: «→ Scelta muta, se c'è: …». Senza opzioni visibili si salta; le opzioni senza destinazione proseguono
  // nel nodo, fino alle sue uscite (la rivincita S2, offerta solo dopo il finale F1).
  facoltativa?: true;
  opzioni: Opzione[];          // o tutte con destinazione (la scelta chiude il nodo) o nessuna (lascia solo segni)
  riga: number;
};

export type Opzione = {
  etichetta: string;
  chi?: string;                // per la scelta muta: il personaggio che si offre
  se?: Condizione;             // opzione visibile solo se...
  segni?: Record<string, string>;
  sblocchi?: string[];
  verso?: Destinazione;
};

/** Condizioni senza linguaggio di scripting: segni, nodi visti, esiti, più «e», «o» e «non». */
export type Condizione =
  | {segno: string; uguale?: string}   // senza uguale: il segno ha un valore qualsiasi
  | {visto: string}                    // in questo giro
  | {vinto: string}                    // partita vinta in questo giro (id del nodo)
  | {perso: string}                    // partita persa almeno una volta in questo giro
  | {esplorato: string}                // in un giro qualsiasi (dato dell'account)
  | {achievement: string}
  | {finale: string}                   // finale visto in un giro qualsiasi (id: il titolo in minuscolo con trattini, o l'esito)
  | {non: Condizione}
  | {tutti: Condizione[]}
  | {uno: Condizione[]};

export type Achievement = {
  id: string;
  titolo: string;
  descrizione: string;
  nascosto?: true;             // «???» finché non arriva un indizio
  quando?: Condizione;         // altrimenti lo dà un passo [Achievement: …]
  indizi: {testo: string; se?: Condizione}[];  // progressivi: si mostra l'ultimo la cui condizione vale
};

/** Come si muove un personaggio: maglia (testa e busto piegati) o movimento (l'immagine intera), per espressione. */
export type ModoAnimazione = 'maglia' | 'movimento';
/** Punti di controllo della maglia, in frazioni del ritratto: perno del collo, zona della testa che gira, zona del busto che respira. */
export type Controlli = {perno: {u: number; v: number}; testa: {u: number; raggio: number; sopra: number; sotto: number}; busto: {da: number; a: number}; aspetto: number};
export type AnimazioneCast = {modo: ModoAnimazione; espressioni?: Record<string, ModoAnimazione>; maglia?: Controlli};
/** Dove cercare la bocca: un'ellisse in frazioni del ritratto (centro u, v e semiassi). */
export type ZonaBocca = {u: number; v: number; ru: number; rv: number};
/** La bocca del cast: la zona del personaggio e, se un'espressione ha la bocca altrove, la sua zona (solo per quella). */
export type BoccaCast = ZonaBocca & {espressioni?: Record<string, ZonaBocca>};

/** Cast condiviso fra le carriere (tools/carriere/cast.json), scritto dalla regia: nomi, espressioni, velocità, asset. */
export type Cast = {
  radiceAsset: string;
  // espressioniFuture: previste ma ancora senza ritratto (P8); il convertitore le rifiuta con un messaggio che lo dice.
  // ripieghi (mockup 0.3.7): un'espressione scritta nei dialoghi ma senza ritratto, verso quella che si mostra al suo posto; «*» vale
  // per ogni espressione che non c'è (i cartoncini segnaposto). Il convertitore la accetta con un avviso che dice il ripiego.
  // Fase F: animazione (modo per tutte le espressioni, con le eccezioni, e i punti di controllo della maglia), bocca (dove cercare la
  // bocca nel ritratto, per la versione «-bocca»), stacco (l'espressione di chi ascolta Piera, se il ritratto c'è), verticale (quanto
  // alzare il ritratto in verticale, in frazioni dell'altezza dello schermo).
  personaggi: Record<string, {nome: string; alias?: string[]; ombra?: true; espressioni?: string[]; espressioniFuture?: string[];
    ripieghi?: Record<string, string>;
    velocita?: number; ritratto?: string; sprite?: string; inScena?: true; animazione?: AnimazioneCast; bocca?: BoccaCast; stacco?: string;
    verticale?: {alza: number};
    // CA-0f, F0: l'id dello starter del set che il personaggio usa quando gioca (sets/base.json). Resta fuori da castUsato: non è
    // della storia, e nessun pacchetto cambia. Lo controlla src/starter.ts.
    starter?: string;
    // Fase G: per un'espressione consegnata con il fondo sporco, l'espressione dello stesso personaggio da cui prendere la trasparenza.
    alfa?: Record<string, string>;
    // Fase I: quanto vanno veloci le sue animazioni (ondeggiare, maglia, bocca, entrate e uscite), come `velocita` per il testo: 1 normale,
    // meno di 1 più lente (Piera, che parla lentissima, si muove lentissima).
    tempoAnimazioni?: number;
    // Mockup della principale: un ritratto segnaposto (un cartoncino con il primo piano dell'identikit, in prototipi/carriere/segnaposto),
    // senza maglia né bocca (si muove con il movimento procedurale), finché il personaggio non ha i suoi ritratti di scena.
    segnaposto?: true}>;
  // insegna: la scritta che il client sovrappone (gli sfondi non hanno scritte), in frazioni dello sfondo; spenta nelle varianti elencate.
  // ripieghi (mockup 0.3.7): un'ambientazione scritta nei dialoghi ma senza immagine («al buio», «dentro il Dimmi Di Sì»), verso la
  // variante che si mostra al suo posto («» è l'immagine di base). Il convertitore la accetta con un avviso.
  sfondi: Record<string, {file: string; varianti?: Record<string, string>; ripieghi?: Record<string, string>;
    insegna?: {testo: string; x: number; y: number; larghezza: number; spentaIn?: string[]}}>;
  // Dove il lettore posa lo sprite, in frazioni della scena: x del centro, y dei piedi, altezza (la specifica lascia la scala al client).
  // verticale: in verticale, piedi e altezza in frazioni dello schermo, per ancorare la figura come i ritratti, con la parte bassa
  // dietro la finestra (secondo giro della Fase C: la combriccola sembrava volare).
  sprite: Record<string, {pose: Record<string, string>; x: number; piedi: number; altezza: number; verticale?: {piedi: number; altezza: number}}>;
};

export type Problema = {riga: number; livello: 'errore' | 'avviso'; messaggio: string};
