-- EC-1a (E11, E12, E13): the economy ledger and the collection of every account, from the proposal EC-1p (docs/reports/ec/ec-1.md §2, §5,
-- draft docs/reports/ec/ec-1/schema.sql). Balances, copies and rights are sums of movements or keys: nothing here stores a total.
-- Append-only in the database, not only in the code: no UPDATE, no DELETE and no REPLACE (a REPLACE deletes the old row without the delete
-- triggers, so an insert whose key is already there is refused by its own trigger). No reward in EC-1a: ECO003 and ECO004 stay empty until
-- EC-1b, and ECO005 gets its first row (the switch «premi») in EC-1b's migration.

-- One row per operation. C_ORIGIN is the key of the origin, written once per account: starter:<starter> (endowment or unlock, the first one
-- wins and is written in J_DATA), partita:<gameId>, ripetizione:<gameId>, giornaliera:<day>, settimanale:<monday>, fatto:<CAR003 key>,
-- scelta:<CAR003 key>, set-completo:<set>; EC-2: acquisto:, apertura:, jolly:, vendita: with the request id, mazzo-prova:<character>.
-- T_KIND is the text before the first colon; T_KIND and the assets are Java enums, with no CHECK, so a new kind does not rebuild the table.
-- T_DAY and T_WEEK (the Monday) are of Europe/Rome at T_AT (RomeCalendar).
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
    CHECK (C_ORIGIN LIKE T_KIND || ':_%'),
    UNIQUE (C_USERNAME, C_ORIGIN),
    UNIQUE (N_ID, C_USERNAME)
);;
CREATE INDEX IX_ECO001_DAY ON ECO001_OPERATIONS(C_USERNAME, T_KIND, T_DAY);;
CREATE INDEX IX_ECO001_WEEK ON ECO001_OPERATIONS(C_USERNAME, T_KIND, T_WEEK);;

-- The rows of an operation: credits positive, debits negative; an operation with no rows is allowed. T_ASSET: TAPPI, DENTI_GUADAGNATI,
-- DENTI_COMPRATI, JOLLY, COPIA (C_ITEM = the card or character), BUSTA (C_ITEM = ordinaria|personaggio; C_SET empty if the set is chosen
-- when it is opened), APERTURA (+1 per pack opened: the counter of the jolly), STARTER (C_ITEM = the starter), MAZZO_PROVA, TITOLO.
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

-- EC-1b: the three cards offered by a node, drawn once in the transaction that credits the fact; the choice is the operation scelta:<key>.
CREATE TABLE ECO003_NODE_OFFERS (
    C_USERNAME TEXT NOT NULL,
    C_ORIGIN TEXT NOT NULL,
    C_SET TEXT NOT NULL,
    T_RARITY TEXT NOT NULL CHECK (T_RARITY IN ('COMMON', 'UNCOMMON', 'RARE')),
    J_CARDS TEXT NOT NULL CHECK (json_array_length(J_CARDS) = 3),
    PRIMARY KEY (C_USERNAME, C_ORIGIN),
    FOREIGN KEY (C_USERNAME, C_ORIGIN) REFERENCES ECO001_OPERATIONS(C_USERNAME, C_ORIGIN)
);;

-- EC-1b: one row per finalized match already looked at, with or without a reward; what is missing here is still to settle.
CREATE TABLE ECO004_SETTLED_MATCHES (
    C_GAME_ID TEXT NOT NULL PRIMARY KEY REFERENCES LOG004_MATCH_REGISTRY(C_GAME_ID),
    T_RESULT TEXT NOT NULL CHECK (T_RESULT IN ('accreditata', 'senza-premio')),
    T_REASON TEXT NOT NULL,
    T_AT TEXT NOT NULL
);;

-- EC-1b: the instants things were switched on («premi»).
CREATE TABLE ECO005_SWITCHES (
    T_NAME TEXT NOT NULL PRIMARY KEY,
    T_AT TEXT NOT NULL
);;

CREATE TRIGGER ECO001_NO_UPDATE BEFORE UPDATE ON ECO001_OPERATIONS BEGIN SELECT RAISE(ABORT, 'economy operations are immutable'); END;;
CREATE TRIGGER ECO001_NO_DELETE BEFORE DELETE ON ECO001_OPERATIONS BEGIN SELECT RAISE(ABORT, 'economy operations are immutable'); END;;
CREATE TRIGGER ECO001_NO_REPLACE BEFORE INSERT ON ECO001_OPERATIONS
WHEN EXISTS (SELECT 1 FROM ECO001_OPERATIONS WHERE N_ID = NEW.N_ID OR (C_USERNAME = NEW.C_USERNAME AND C_ORIGIN = NEW.C_ORIGIN))
BEGIN SELECT RAISE(ABORT, 'economy operations are immutable'); END;;
CREATE TRIGGER ECO002_NO_UPDATE BEFORE UPDATE ON ECO002_MOVEMENTS BEGIN SELECT RAISE(ABORT, 'economy movements are immutable'); END;;
CREATE TRIGGER ECO002_NO_DELETE BEFORE DELETE ON ECO002_MOVEMENTS BEGIN SELECT RAISE(ABORT, 'economy movements are immutable'); END;;
CREATE TRIGGER ECO002_NO_REPLACE BEFORE INSERT ON ECO002_MOVEMENTS
WHEN EXISTS (SELECT 1 FROM ECO002_MOVEMENTS WHERE N_OPERATION = NEW.N_OPERATION AND T_ASSET = NEW.T_ASSET AND C_SET = NEW.C_SET
    AND C_ITEM = NEW.C_ITEM)
BEGIN SELECT RAISE(ABORT, 'economy movements are immutable'); END;;
CREATE TRIGGER ECO003_NO_UPDATE BEFORE UPDATE ON ECO003_NODE_OFFERS BEGIN SELECT RAISE(ABORT, 'node offers are immutable'); END;;
CREATE TRIGGER ECO003_NO_DELETE BEFORE DELETE ON ECO003_NODE_OFFERS BEGIN SELECT RAISE(ABORT, 'node offers are immutable'); END;;
CREATE TRIGGER ECO003_NO_REPLACE BEFORE INSERT ON ECO003_NODE_OFFERS
WHEN EXISTS (SELECT 1 FROM ECO003_NODE_OFFERS WHERE C_USERNAME = NEW.C_USERNAME AND C_ORIGIN = NEW.C_ORIGIN)
BEGIN SELECT RAISE(ABORT, 'node offers are immutable'); END;;
CREATE TRIGGER ECO004_NO_UPDATE BEFORE UPDATE ON ECO004_SETTLED_MATCHES BEGIN SELECT RAISE(ABORT, 'settlements are immutable'); END;;
CREATE TRIGGER ECO004_NO_DELETE BEFORE DELETE ON ECO004_SETTLED_MATCHES BEGIN SELECT RAISE(ABORT, 'settlements are immutable'); END;;
CREATE TRIGGER ECO004_NO_REPLACE BEFORE INSERT ON ECO004_SETTLED_MATCHES
WHEN EXISTS (SELECT 1 FROM ECO004_SETTLED_MATCHES WHERE C_GAME_ID = NEW.C_GAME_ID)
BEGIN SELECT RAISE(ABORT, 'settlements are immutable'); END;;
CREATE TRIGGER ECO005_NO_UPDATE BEFORE UPDATE ON ECO005_SWITCHES BEGIN SELECT RAISE(ABORT, 'switches are immutable'); END;;
CREATE TRIGGER ECO005_NO_DELETE BEFORE DELETE ON ECO005_SWITCHES BEGIN SELECT RAISE(ABORT, 'switches are immutable'); END;;
CREATE TRIGGER ECO005_NO_REPLACE BEFORE INSERT ON ECO005_SWITCHES
WHEN EXISTS (SELECT 1 FROM ECO005_SWITCHES WHERE T_NAME = NEW.T_NAME)
BEGIN SELECT RAISE(ABORT, 'switches are immutable'); END;;
-- Rows only on the last operation written: an old operation never grows.
CREATE TRIGGER ECO002_ONLY_LAST BEFORE INSERT ON ECO002_MOVEMENTS
WHEN NEW.N_OPERATION <> (SELECT MAX(N_ID) FROM ECO001_OPERATIONS)
BEGIN SELECT RAISE(ABORT, 'economy operation is closed'); END;;
-- No balance below zero, whatever code spends.
CREATE TRIGGER ECO002_NO_DEBT BEFORE INSERT ON ECO002_MOVEMENTS
WHEN NEW.N_QTY < 0 AND NEW.N_QTY + (SELECT COALESCE(SUM(N_QTY), 0) FROM ECO002_MOVEMENTS
    WHERE C_USERNAME = NEW.C_USERNAME AND T_ASSET = NEW.T_ASSET AND C_SET = NEW.C_SET AND C_ITEM = NEW.C_ITEM) < 0
BEGIN SELECT RAISE(ABORT, 'economy balance below zero'); END;;
