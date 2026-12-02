-- EC-1p: BOZZA mai eseguita sul database del server, allegata a docs/reports/ec/ec-1.md. Non e' una migrazione: il numero Vnnn si assegna all'avvio di EC-1a
-- ed EC-1b, dopo quelle di F3 e F5. Solo costrutti di SQLite 3.32 (sqlite-jdbc del progetto); separatore «;;» come V002–V005.

-- ===== EC-1a: registro, collezione, dotazioni =====

-- Una riga per operazione. C_ORIGIN e' la chiave dell'origine: per account si scrive una volta sola (INSERT ... ON CONFLICT DO NOTHING;
-- 0 righe = gia' fatta, non si scrive altro). Chiavi e righe:
--   starter:<starter>                                 STARTER e le sue copie: una chiave sola per dotazione e sblocco (id del set, es.
--                                                     starter-pino); vince la prima origine, scritta in J_DATA; le altre non scrivono nulla
--   partita:<gameId>                                  TAPPI della scala (anche zero righe); con T_RESULT: da qui i conteggi
--   ripetizione:<gameId>                              TAPPI del nodo rivinto
--   giornaliera:<giorno>                              300 TAPPI
--   settimanale:<lunedi'>                             1 BUSTA ordinaria, 10 DENTI_GUADAGNATI
--   fatto:<chiave CAR003>                             premi della tappa, oppure offerta in ECO003 (prima vittoria del nodo)
--   scelta:<chiave CAR003>                            1 COPIA
--   set-completo:<set>                                50 DENTI_GUADAGNATI, TITOLO
--   EC-2, solo rappresentate: acquisto:, apertura:, jolly:, vendita: + id della richiesta; mazzo-prova:<personaggio>
-- Nell'apertura: BUSTA -1, APERTURA +1, COPIE, e JOLLY +1 se le aperture diventano multiple di 10. Nella vendita: COPIA -n e la valuta.
-- T_KIND e' il testo prima dei due punti; T_KIND e T_ASSET sono enum Java, senza CHECK:
-- cosmetici e articoli futuri non devono ricostruire la tabella. T_DAY e T_WEEK (lunedi') sono di Europe/Rome, nell'istante del fatto.
CREATE TABLE ECO001_OPERATIONS (
    N_ID INTEGER PRIMARY KEY AUTOINCREMENT,
    C_USERNAME TEXT NOT NULL REFERENCES USR001_CREDENTIALS(C_USERNAME),
    C_ORIGIN TEXT NOT NULL,
    T_KIND TEXT NOT NULL,
    T_AT TEXT NOT NULL,
    T_DAY TEXT NOT NULL,
    T_WEEK TEXT NOT NULL,
    C_GAME_ID TEXT,
    T_RESULT TEXT CHECK (T_RESULT IS NULL OR T_RESULT IN ('vittoria', 'sconfitta', 'pareggio')),
    J_DATA TEXT NOT NULL DEFAULT '{}',
    UNIQUE (C_USERNAME, C_ORIGIN),
    UNIQUE (N_ID, C_USERNAME)
);;
CREATE INDEX IX_ECO001_DAY ON ECO001_OPERATIONS(C_USERNAME, T_KIND, T_DAY);;
CREATE INDEX IX_ECO001_WEEK ON ECO001_OPERATIONS(C_USERNAME, T_KIND, T_WEEK);;

-- Le righe dell'operazione: accrediti positivi, addebiti negativi. Un'operazione senza righe e' lecita (undicesima vittoria: conta, non paga).
-- T_ASSET: TAPPI, DENTI_GUADAGNATI, DENTI_COMPRATI, JOLLY, COPIA (C_ITEM = identificatore della carta), BUSTA (C_ITEM = ordinaria|personaggio;
-- C_SET = '' se il set si sceglie all'apertura), APERTURA (+1 per busta aperta: contatore del jolly), STARTER, MAZZO_PROVA, TITOLO.
CREATE TABLE ECO002_MOVEMENTS (
    N_OPERATION INTEGER NOT NULL,
    C_USERNAME TEXT NOT NULL,
    T_ASSET TEXT NOT NULL,
    C_SET TEXT NOT NULL DEFAULT '',
    C_ITEM TEXT NOT NULL DEFAULT '',
    N_QTY INTEGER NOT NULL CHECK (N_QTY <> 0),
    PRIMARY KEY (N_OPERATION, T_ASSET, C_SET, C_ITEM),
    FOREIGN KEY (N_OPERATION, C_USERNAME) REFERENCES ECO001_OPERATIONS(N_ID, C_USERNAME)
);;
CREATE INDEX IX_ECO002_BALANCE ON ECO002_MOVEMENTS(C_USERNAME, T_ASSET, C_SET, C_ITEM);;

-- Le tre carte offerte da un nodo: estratte una volta, nella transazione che accredita il fatto. La scelta e' l'operazione «scelta:<chiave>».
CREATE TABLE ECO003_NODE_OFFERS (
    C_USERNAME TEXT NOT NULL,
    C_ORIGIN TEXT NOT NULL,
    C_SET TEXT NOT NULL,
    T_RARITY TEXT NOT NULL CHECK (T_RARITY IN ('COMMON', 'UNCOMMON', 'RARE')),
    J_CARDS TEXT NOT NULL CHECK (json_array_length(J_CARDS) = 3),
    PRIMARY KEY (C_USERNAME, C_ORIGIN),
    FOREIGN KEY (C_USERNAME, C_ORIGIN) REFERENCES ECO001_OPERATIONS(C_USERNAME, C_ORIGIN)
);;

-- Una riga per partita finalizzata e gia' guardata, con o senza premio: cio' che manca qui e' da liquidare (anche dopo un crash).
CREATE TABLE ECO004_SETTLED_MATCHES (
    C_GAME_ID TEXT NOT NULL PRIMARY KEY REFERENCES LOG004_MATCH_REGISTRY(C_GAME_ID),
    T_RESULT TEXT NOT NULL CHECK (T_RESULT IN ('accreditata', 'senza-premio')),
    T_REASON TEXT NOT NULL,
    T_AT TEXT NOT NULL
);;

-- Istanti di accensione («premi» con EC-1b).
CREATE TABLE ECO005_SWITCHES (
    T_NAME TEXT NOT NULL PRIMARY KEY,
    T_AT TEXT NOT NULL
);;

-- Append-only, nel database e non solo nel codice.
CREATE TRIGGER ECO001_NO_UPDATE BEFORE UPDATE ON ECO001_OPERATIONS BEGIN SELECT RAISE(ABORT, 'economy operations are immutable'); END;;
CREATE TRIGGER ECO001_NO_DELETE BEFORE DELETE ON ECO001_OPERATIONS BEGIN SELECT RAISE(ABORT, 'economy operations are immutable'); END;;
CREATE TRIGGER ECO002_NO_UPDATE BEFORE UPDATE ON ECO002_MOVEMENTS BEGIN SELECT RAISE(ABORT, 'economy movements are immutable'); END;;
CREATE TRIGGER ECO002_NO_DELETE BEFORE DELETE ON ECO002_MOVEMENTS BEGIN SELECT RAISE(ABORT, 'economy movements are immutable'); END;;
CREATE TRIGGER ECO003_NO_UPDATE BEFORE UPDATE ON ECO003_NODE_OFFERS BEGIN SELECT RAISE(ABORT, 'node offers are immutable'); END;;
CREATE TRIGGER ECO003_NO_DELETE BEFORE DELETE ON ECO003_NODE_OFFERS BEGIN SELECT RAISE(ABORT, 'node offers are immutable'); END;;
CREATE TRIGGER ECO004_NO_UPDATE BEFORE UPDATE ON ECO004_SETTLED_MATCHES BEGIN SELECT RAISE(ABORT, 'settlements are immutable'); END;;
CREATE TRIGGER ECO004_NO_DELETE BEFORE DELETE ON ECO004_SETTLED_MATCHES BEGIN SELECT RAISE(ABORT, 'settlements are immutable'); END;;
CREATE TRIGGER ECO005_NO_UPDATE BEFORE UPDATE ON ECO005_SWITCHES BEGIN SELECT RAISE(ABORT, 'switches are immutable'); END;;
CREATE TRIGGER ECO005_NO_DELETE BEFORE DELETE ON ECO005_SWITCHES BEGIN SELECT RAISE(ABORT, 'switches are immutable'); END;;
-- Righe solo nell'ultima operazione scritta: una vecchia non si allunga.
CREATE TRIGGER ECO002_ONLY_LAST BEFORE INSERT ON ECO002_MOVEMENTS
WHEN NEW.N_OPERATION <> (SELECT MAX(N_ID) FROM ECO001_OPERATIONS)
BEGIN SELECT RAISE(ABORT, 'economy operation is closed'); END;;
-- Nessun saldo sotto zero, qualunque sia il codice che spende.
CREATE TRIGGER ECO002_NO_DEBT BEFORE INSERT ON ECO002_MOVEMENTS
WHEN NEW.N_QTY < 0 AND NEW.N_QTY + (SELECT COALESCE(SUM(N_QTY), 0) FROM ECO002_MOVEMENTS
    WHERE C_USERNAME = NEW.C_USERNAME AND T_ASSET = NEW.T_ASSET AND C_SET = NEW.C_SET AND C_ITEM = NEW.C_ITEM) < 0
BEGIN SELECT RAISE(ABORT, 'economy balance below zero'); END;;

-- ===== EC-1b: accensione dei premi (E11.4) =====
-- Le partite gia' concluse non danno premi; i fatti di carriera precedenti restano da accreditare (DC12). Una partita recuperata dal journal
-- dopo questa migrazione ma finita prima si riconosce dall'istante dell'OUTCOME (recordedAt < T_AT).
INSERT INTO ECO005_SWITCHES VALUES ('premi', strftime('%Y-%m-%dT%H:%M:%fZ', 'now'));;
INSERT INTO ECO004_SETTLED_MATCHES
SELECT C_GAME_ID, 'senza-premio', 'prima dell''accensione', strftime('%Y-%m-%dT%H:%M:%fZ', 'now')
FROM LOG004_MATCH_REGISTRY WHERE N_OUTCOME_SEQUENCE IS NOT NULL;;

-- ===== Letture (non sono parte della migrazione) =====
-- Saldo:       SELECT COALESCE(SUM(N_QTY),0) FROM ECO002_MOVEMENTS WHERE C_USERNAME=? AND T_ASSET='TAPPI';
-- Copie:       SELECT C_SET, C_ITEM, SUM(N_QTY) FROM ECO002_MOVEMENTS WHERE C_USERNAME=? AND T_ASSET='COPIA' GROUP BY C_SET, C_ITEM;
-- Jolly a:     10 - (SUM(N_QTY) di APERTURA) % 10.
-- Scala:       SELECT COUNT(*) FROM ECO001_OPERATIONS WHERE C_USERNAME=? AND T_KIND='partita' AND T_DAY=? AND T_RESULT='vittoria';
-- Tetto 950:   somma dei TAPPI positivi del giorno delle operazioni «partita» vinte e «ripetizione».
-- Mercato:     somma dei DENTI_GUADAGNATI della settimana delle operazioni «vendita» (tetto 30).
-- Da liquidare: SELECT r.C_GAME_ID FROM LOG004_MATCH_REGISTRY r WHERE r.N_OUTCOME_SEQUENCE IS NOT NULL
--              AND NOT EXISTS (SELECT 1 FROM ECO004_SETTLED_MATCHES s WHERE s.C_GAME_ID = r.C_GAME_ID);
