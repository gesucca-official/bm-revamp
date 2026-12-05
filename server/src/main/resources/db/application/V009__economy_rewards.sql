-- EC-1b (E11 point 4, E12, EC-1p §3 «Accensione»): the rewards are switched on now. The instant is the row «premi» of ECO005; the matches
-- already concluded get no reward (a row «senza-premio» in ECO004, so the settlement never looks at them). A match recovered from the
-- journal after this migration but ended before it is recognised by the instant of its OUTCOME (recordedAt before the switch). The career
-- facts written before the switch stay to settle: only the one-off ones are credited (first wins, milestones, unlocks), never repetitions.
INSERT INTO ECO005_SWITCHES VALUES ('premi', strftime('%Y-%m-%dT%H:%M:%fZ', 'now'));;
INSERT INTO ECO004_SETTLED_MATCHES
SELECT C_GAME_ID, 'senza-premio', 'prima dell''accensione', strftime('%Y-%m-%dT%H:%M:%fZ', 'now')
FROM LOG004_MATCH_REGISTRY WHERE N_OUTCOME_SEQUENCE IS NOT NULL;;
