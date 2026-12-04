-- CA-0f, F5 (DC12, DC27, DC28): the facts of the careers, once per account. A fact says what happened and when; EC-1 turns facts into
-- movements and balances, by their key. C_KEY is unique per account and starts with the kind: vittoria:<carriera>:<nodo> (first valid win
-- of the node), ripetizione:<gameId> (a valid win of a node already won), tappa:<id>, sblocco:<id>, achievement:<carriera>:<id>,
-- interfaccia:<id> (declared by the client, never rewarded). T_KIND is a Java enum, with no list here: a new kind does not rebuild the table.
-- T_DAY and T_WEEK (the Monday) are of Europe/Rome at T_AT; a fact of a match takes the instant the match ended. Append-only.
CREATE TABLE CAR003_FACTS (
    N_ID INTEGER PRIMARY KEY AUTOINCREMENT,
    C_USERNAME TEXT NOT NULL REFERENCES USR001_CREDENTIALS(C_USERNAME),
    C_KEY TEXT NOT NULL,
    T_KIND TEXT NOT NULL,
    C_CAREER TEXT NOT NULL,
    N_VERSION INTEGER NOT NULL,
    C_NODE TEXT,
    C_GAME_ID TEXT REFERENCES CAR002_MATCHES(C_GAME_ID),
    T_AT TEXT NOT NULL,
    T_DAY TEXT NOT NULL,
    T_WEEK TEXT NOT NULL,
    J_DATA TEXT NOT NULL DEFAULT '{}',
    CHECK (C_KEY LIKE T_KIND || ':_%'),
    UNIQUE (C_USERNAME, C_KEY)
);;
CREATE INDEX IX_CAR003_DAY ON CAR003_FACTS(C_USERNAME, T_KIND, T_DAY);;
CREATE TRIGGER CAR003_NO_UPDATE BEFORE UPDATE ON CAR003_FACTS
BEGIN SELECT RAISE(ABORT, 'career facts are append-only'); END;;
CREATE TRIGGER CAR003_NO_DELETE BEFORE DELETE ON CAR003_FACTS
BEGIN SELECT RAISE(ABORT, 'career facts are append-only'); END;;
