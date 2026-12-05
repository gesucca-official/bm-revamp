package com.gsc.bm.economy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.zone.ZoneOffsetTransition;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * EC-1b (R06a 2.6, EC-1p §3–§4, E11 (3), E12): the rewards of the matches on a real SQLite file, from finalized matches written as the
 * archive writes them. The expected amounts are written here from the model 1.0 (docs/economia/modello.md §5, §6), not read from
 * {@link RewardAmounts}.
 */
class EconomyRewardsTest {

    private static final String ALICE = "alice";
    private static final List<String> NORMALE = List.of("NORMALE");

    @TempDir Path directory;

    private EconomyRewardsFixture start() throws Exception {
        return new EconomyRewardsFixture(directory.resolve("application.sqlite"), null, 7);
    }

    private EconomyRewardsFixture withAlice() throws Exception {
        EconomyRewardsFixture f = start();
        f.account(ALICE);
        return f;
    }

    @Test
    void theDailyLadderOfWinsAndDefeats() throws Exception {
        EconomyRewardsFixture f = withAlice();
        for (int i = 1; i <= 11; i++) f.quick("w" + i, ALICE, "vittoria", f.rome(1, String.format("10:%02d:00", i)));
        for (int i = 1; i <= 12; i++) f.quick("l" + i, ALICE, i % 3 == 0 ? "pareggio" : i % 3 == 1 ? "sconfitta" : "forfait",
                f.rome(1, String.format("12:%02d:00", i)));
        f.rewards.settleAll();
        List<Long> wins = new ArrayList<>(), defeats = new ArrayList<>();
        for (int i = 1; i <= 11; i++) wins.add(f.tappi(ALICE, "partita:w" + i));
        for (int i = 1; i <= 12; i++) defeats.add(f.tappi(ALICE, "partita:l" + i));
        assertEquals(Arrays.asList(300L, 200L, 100L, 50L, 50L, 50L, 50L, 50L, 50L, 50L, 0L), wins);
        assertEquals(Arrays.asList(25L, 25L, 25L, 25L, 25L, 25L, 25L, 25L, 25L, 25L, 0L, 0L), defeats);
        // Every valid match has its operation (the eleventh win counts and pays nothing), with its result: draw and forfeit are defeats.
        var ops = f.ledger.operations(ALICE);
        assertEquals("vittoria", ops.stream().filter(o -> o.origin.equals("partita:w11")).findFirst().orElseThrow().result);
        assertEquals("pareggio", ops.stream().filter(o -> o.origin.equals("partita:l3")).findFirst().orElseThrow().result);
        assertEquals("sconfitta", ops.stream().filter(o -> o.origin.equals("partita:l2")).findFirst().orElseThrow().result);
        assertTrue(ops.stream().filter(o -> o.origin.equals("partita:l2")).findFirst().orElseThrow().data.contains("\"forfait\""));
        // Wins 950, defeats 250, and the missions: day 0 (the switch) and day 1 are open, the first two matches close them.
        assertEquals(List.of("TAPPI//=300"), f.of(ALICE, "giornaliera:" + f.rome(0, "12:00:00").atZone(EconomyRewardsFixture.ROME).toLocalDate()));
        assertEquals(List.of("TAPPI//=300"), f.of(ALICE, "giornaliera:" + f.rome(1, "12:00:00").atZone(EconomyRewardsFixture.ROME).toLocalDate()));
        assertEquals(950 + 250 + 600, f.economy.balance(ALICE, Asset.TAPPI));
        assertEquals("accreditata/valida", f.settlement("w11"));
    }

    @Test
    void onlyValidMatchesOfTheRewardedModesGiveSomething() throws Exception {
        EconomyRewardsFixture f = withAlice();
        f.account("bob");
        Instant t = f.rome(1, "09:00:00");
        f.match("q-normale", "quick1vCom", ALICE, NORMALE, 3, "vittoria", t);
        f.match("q-difficile", "quick1vCom", ALICE, List.of("DIFFICILE"), 3, "vittoria", t.plusSeconds(60));
        f.match("q-maestro", "quick1vCom", ALICE, List.of("MAESTRO"), 5, "sconfitta", t.plusSeconds(120));
        f.match("o-normale", "open1vCom", ALICE, NORMALE, 4, "vittoria", t.plusSeconds(180));
        f.match("q-facile", "quick1vCom", ALICE, List.of("FACILE"), 9, "vittoria", t.plusSeconds(240));
        f.match("o-facile", "open1vCom", ALICE, List.of("FACILE"), 9, "vittoria", t.plusSeconds(250));
        f.match("q-null", "quick1vCom", ALICE, Arrays.asList((String) null), 9, "vittoria", t.plusSeconds(260));
        f.match("q-2turni", "quick1vCom", ALICE, NORMALE, 2, "vittoria", t.plusSeconds(300));
        f.match("q-riavvio", "quick1vCom", ALICE, NORMALE, 6, "riavvio", t.plusSeconds(360));
        f.match("q-1v1", "quick1v1", ALICE, List.of(), 6, "vittoria", t.plusSeconds(420));
        f.match("q-ffa", "quickFFA", ALICE, List.of("NORMALE", "NORMALE"), 6, "vittoria", t.plusSeconds(480));
        f.match("ghost", "quick1vCom", "nobody", NORMALE, 6, "vittoria", t.plusSeconds(500));
        f.rewards.settleAll();
        assertEquals(300, f.tappi(ALICE, "partita:q-normale"));
        assertEquals(200, f.tappi(ALICE, "partita:q-difficile"));
        assertEquals(25, f.tappi(ALICE, "partita:q-maestro"));
        assertEquals(100, f.tappi(ALICE, "partita:o-normale"));
        for (String none : List.of("q-facile", "o-facile", "q-null", "q-2turni", "q-riavvio", "q-1v1", "q-ffa"))
            assertNull(f.of(ALICE, "partita:" + none), none);
        assertEquals("senza-premio/livello sotto Normale", f.settlement("q-facile"));
        assertEquals("senza-premio/livello sotto Normale", f.settlement("q-null"));
        assertEquals("senza-premio/meno di 3 turni del giocatore", f.settlement("q-2turni"));
        assertEquals("senza-premio/draw da riavvio", f.settlement("q-riavvio"));
        assertEquals("senza-premio/modalità senza premi", f.settlement("q-1v1"));
        assertEquals("senza-premio/modalità senza premi", f.settlement("q-ffa"));
        assertEquals("senza-premio/account inesistente", f.settlement("ghost"));
        assertEquals("accreditata/valida", f.settlement("o-normale"));
        // Four valid matches: missions of day 0 and day 1 closed by the first two; nothing for bob, who did not play.
        assertEquals(2, f.ledger.operations(ALICE).stream().filter(o -> o.kind.equals("giornaliera")).count());
        assertTrue(f.ledger.operations("bob").stream().allMatch(o -> o.kind.equals("starter")), "bob did not play");
    }

    @Test
    void careerMatchesFollowTheirRowAndTheTrialCareerGivesNothing() throws Exception {
        EconomyRewardsFixture f = withAlice();
        Instant t = f.rome(2, "09:00:00");
        f.career("c-win", ALICE, true, "vittoria", 4, true, t, true);
        f.fact(ALICE, "ripetizione:c-win", "c-win", t, "{\"partite\":[\"c-win\"]}");
        f.career("c-prova", ALICE, false, "vittoria", 4, true, t.plusSeconds(60), true);
        f.career("c-short", ALICE, true, "vittoria", 2, false, t.plusSeconds(120), true);
        f.career("c-riavvio", ALICE, true, "riavvio", 5, false, t.plusSeconds(180), false);
        f.closeCareer("c-riavvio", "riavvio", 5, false, t.plusSeconds(180));
        f.career("c-forfait", ALICE, true, "forfait", 3, true, t.plusSeconds(240), true);
        f.rewards.settleAll();
        assertEquals(300, f.tappi(ALICE, "partita:c-win"));
        assertEquals(10, f.tappi(ALICE, "ripetizione:c-win"));
        assertNull(f.of(ALICE, "partita:c-prova"));
        assertEquals("senza-premio/carriera senza premi", f.settlement("c-prova"));
        assertEquals("senza-premio/meno di 3 turni del giocatore", f.settlement("c-short"));
        assertEquals("senza-premio/draw da riavvio", f.settlement("c-riavvio"));
        assertEquals(25, f.tappi(ALICE, "partita:c-forfait"));
        assertTrue(f.ledger.operations(ALICE).stream().filter(o -> o.origin.equals("partita:c-forfait")).findFirst().orElseThrow()
                .data.contains("\"forfait\""));
    }

    /**
     * CA-1m (DC43 (6), R06a 2.7): a valid tutorial victory gives only the facts of its first victory: no ladder (the next career win is still
     * the first of the day), no daily mission, no weekly win; its defeats and short victories are not valid.
     */
    @Test
    void aValidTutorialVictoryGivesOnlyItsFirstVictoryFacts() throws Exception {
        EconomyRewardsFixture f = withAlice();
        Instant t = f.rome(2, "09:00:00");
        f.tutorial("t-win", ALICE, "vittoria", 4, t);
        f.fact(ALICE, "vittoria:tutorial:n", "t-win", t, "{\"rarita\":\"COMMON\",\"set\":\"base\",\"partite\":[\"t-win\"]}");
        f.tutorial("t-lost", ALICE, "sconfitta", 5, t.plusSeconds(60));
        f.tutorial("t-short", ALICE, "vittoria", 2, t.plusSeconds(120));
        for (int i = 0; i < 7; i++) f.tutorial("t-" + i, ALICE, "vittoria", 3, t.plusSeconds(180 + i));
        f.rewards.settleAll();
        assertEquals("senza-premio/tutorial: solo i fatti di prima vittoria", f.settlement("t-win"));
        assertNull(f.of(ALICE, "partita:t-win"));
        assertEquals(List.of(), f.of(ALICE, "fatto:vittoria:tutorial:n"));
        assertEquals(3, f.rewards.offer(ALICE, "vittoria:tutorial:n").size());
        assertEquals("senza-premio/livello sotto Normale", f.settlement("t-lost"));
        assertEquals("senza-premio/meno di 3 turni del giocatore", f.settlement("t-short"));
        assertEquals("senza-premio/tutorial: solo i fatti di prima vittoria", f.settlement("t-6"));
        assertTrue(f.ledger.operations(ALICE).stream().noneMatch(o -> List.of("partita", "giornaliera", "settimanale").contains(o.kind)),
                "eight valid tutorial wins: no ladder, no mission, no weekly win");
        // The next career win is the first of the day: 300 tappi, and it closes the first daily mission.
        f.career("c-win", ALICE, true, "vittoria", 3, true, t.plusSeconds(600), true);
        f.rewards.settleAll();
        assertEquals(300, f.tappi(ALICE, "partita:c-win"));
        assertEquals(1, f.ledger.operations(ALICE).stream().filter(o -> o.kind.equals("giornaliera")).count());
    }

    @Test
    void aCareerMatchWaitsForItsRowAndSoDoTheLaterMatchesOfItsPlayer() throws Exception {
        EconomyRewardsFixture f = withAlice();
        f.account("bob");
        Instant t = f.rome(1, "09:00:00");
        f.career("c-open", ALICE, true, "vittoria", 3, true, t, false);
        f.quick("later", ALICE, "vittoria", t.plusSeconds(60));
        f.quick("bob1", "bob", "vittoria", t.plusSeconds(90));
        f.rewards.settleAll();
        assertNull(f.settlement("c-open"));
        assertNull(f.settlement("later"), "settled in order of end: it waits behind the open career row");
        assertEquals(300, f.tappi("bob", "partita:bob1"));
        f.closeCareer("c-open", "vittoria", 3, true, t);
        f.rewards.settleAll();
        assertEquals(300, f.tappi(ALICE, "partita:c-open"));
        assertEquals(200, f.tappi(ALICE, "partita:later"));
    }

    /** The daily cap: wins and repeated nodes together never pass 950 tappi; the expected amounts come from a model of the rule. */
    @Test
    void winsAndRepeatedNodesStayWithinTheDailyCap() throws Exception {
        EconomyRewardsFixture f = withAlice();
        int[] ladder = {300, 200, 100, 50, 50, 50, 50, 50, 50, 50};
        long total = 0;
        List<Long> expected = new ArrayList<>(), got = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            Instant t = f.rome(1, String.format("08:%02d:00", i));
            f.career("r" + i, ALICE, true, "vittoria", 3, true, t, true);
            f.fact(ALICE, "ripetizione:r" + i, "r" + i, t, "{}");
            long win = Math.max(0, Math.min(i < 10 ? ladder[i] : 0, 950 - total));
            total += win;
            long rep = Math.max(0, Math.min(10, 950 - total));
            total += rep;
            expected.add(win);
            expected.add(rep);
        }
        f.rewards.settleAll();
        for (int i = 0; i < 12; i++) {
            got.add(f.tappi(ALICE, "partita:r" + i));
            got.add(f.tappi(ALICE, "ripetizione:r" + i));
        }
        assertEquals(expected, got);
        assertEquals(950, got.stream().mapToLong(Long::longValue).sum());
        assertEquals(List.of(300L, 10L, 200L, 10L, 100L, 10L), got.subList(0, 6));
        // The next day the ladder and the cap start again.
        f.career("next", ALICE, true, "vittoria", 3, true, f.rome(2, "08:00:00"), true);
        f.fact(ALICE, "ripetizione:next", "next", f.rome(2, "08:00:00"), "{}");
        f.rewards.settleAll();
        assertEquals(300, f.tappi(ALICE, "partita:next"));
        assertEquals(10, f.tappi(ALICE, "ripetizione:next"));
    }

    /** Daylight saving time: the day and the week are those of Rome at the end of the match, in summer time too. */
    @Test
    void theDayAndTheWeekOfRomeAcrossTheChangeToSummerTime() throws Exception {
        EconomyRewardsFixture f = withAlice();
        ZoneOffsetTransition spring = EconomyRewardsFixture.ROME.getRules().nextTransition(f.on.plusSeconds(86_400));
        while (!spring.isGap()) spring = EconomyRewardsFixture.ROME.getRules().nextTransition(spring.getInstant());
        // The change is a Sunday at 01:00 UTC (02:00 → 03:00 in Rome).
        Instant change = spring.getInstant();
        LocalDate sunday = change.atOffset(ZoneOffset.UTC).toLocalDate();
        Instant saturdayLate = sunday.minusDays(1).atTime(23, 30).toInstant(ZoneOffset.UTC);   // Sunday 00:30 in Rome (+1)
        Instant sundayEarly = sunday.atTime(0, 30).toInstant(ZoneOffset.UTC);                  // Sunday 01:30 in Rome (+1)
        Instant sundayLate = sunday.atTime(21, 59).toInstant(ZoneOffset.UTC);                  // Sunday 23:59 in Rome (+2)
        Instant mondayEarly = sunday.atTime(22, 30).toInstant(ZoneOffset.UTC);                 // Monday 00:30 in Rome (+2)
        f.quick("a", ALICE, "vittoria", saturdayLate);
        f.quick("b", ALICE, "vittoria", sundayEarly);
        f.quick("c", ALICE, "vittoria", sundayLate);
        f.quick("d", ALICE, "vittoria", mondayEarly);
        f.rewards.settleAll();
        assertEquals(List.of(300L, 200L, 100L, 300L), List.of(f.tappi(ALICE, "partita:a"), f.tappi(ALICE, "partita:b"),
                f.tappi(ALICE, "partita:c"), f.tappi(ALICE, "partita:d")));
        Map<String, String> days = new java.util.HashMap<>(), weeks = new java.util.HashMap<>();
        for (var op : f.ledger.operations(ALICE)) { days.put(op.origin, op.day); weeks.put(op.origin, op.week); }
        assertEquals(sunday.toString(), days.get("partita:a"));
        assertEquals(sunday.toString(), days.get("partita:c"));
        assertEquals(sunday.plusDays(1).toString(), days.get("partita:d"));
        assertEquals(sunday.minusDays(6).toString(), weeks.get("partita:c"));
        assertEquals(sunday.plusDays(1).toString(), weeks.get("partita:d"));
    }

    /** The weekly mission at the seventh valid win of the week, Monday to Sunday in Rome, once. */
    @Test
    void theWeeklyMissionAtTheSeventhWinOfTheWeek() throws Exception {
        EconomyRewardsFixture f = withAlice();
        LocalDate monday = f.rome(7, "12:00:00").atZone(EconomyRewardsFixture.ROME).toLocalDate()
                .with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));
        java.util.function.BiFunction<LocalDate, String, Instant> at = (d, time) ->
                d.atTime(java.time.LocalTime.parse(time)).atZone(EconomyRewardsFixture.ROME).toInstant();
        for (int i = 0; i < 6; i++) f.quick("w" + i, ALICE, "vittoria", at.apply(monday.plusDays(i), "12:00:00"));
        f.quick("loss", ALICE, "sconfitta", at.apply(monday.plusDays(6), "10:00:00"));
        f.quick("nextMonday", ALICE, "vittoria", at.apply(monday.plusDays(7), "00:00:00"));
        f.rewards.settleAll();
        assertNull(f.of(ALICE, "settimanale:" + monday), "six wins and a defeat in the week, the seventh win is the next Monday");
        f.quick("sunday", ALICE, "vittoria", at.apply(monday.plusDays(6), "23:59:59"));
        f.quick("eighth", ALICE, "vittoria", at.apply(monday.plusDays(6), "23:59:59.5"));
        f.rewards.settleAll();
        assertEquals(List.of("BUSTA//ordinaria=1", "DENTI_GUADAGNATI//=10"), f.of(ALICE, "settimanale:" + monday));
        var weekly = f.ledger.operations(ALICE).stream().filter(o -> o.kind.equals("settimanale")).collect(java.util.stream.Collectors.toList());
        assertEquals(1, weekly.size());
        assertTrue(weekly.get(0).data.contains("\"sunday\""));
        assertNull(f.of(ALICE, "settimanale:" + monday.plusDays(7)));
        // The next week, seven wins all on its Monday: the seventh opens the weekly mission of that Monday, not of the week before.
        for (int i = 1; i <= 6; i++) f.quick("m" + i, ALICE, "vittoria", at.apply(monday.plusDays(7), String.format("0%d:00:00", i)));
        f.rewards.settleAll();
        assertEquals(List.of("BUSTA//ordinaria=1", "DENTI_GUADAGNATI//=10"), f.of(ALICE, "settimanale:" + monday.plusDays(7)));
    }

    /** One daily mission a day, at most three open; a valid match closes only the oldest (E12 (1)). */
    @Test
    void theDailyMissionsAndTheirArrears() throws Exception {
        EconomyRewardsFixture f = start();
        f.clock.now = f.rome(3, "08:00:00"); // the account and its endowment on day 3
        f.account(ALICE);
        f.economy.ensure(ALICE);
        java.util.function.IntFunction<String> day = d -> f.rome(d, "12:00:00").atZone(EconomyRewardsFixture.ROME).toLocalDate().toString();
        // Day 5: open are days 3, 4 and 5 (three, from the endowment); four valid matches and an invalid one.
        f.match("bad", "quick1vCom", ALICE, List.of("FACILE"), 5, "vittoria", f.rome(5, "09:00:00"));
        for (int i = 1; i <= 4; i++) f.quick("m" + i, ALICE, "sconfitta", f.rome(5, "10:0" + i + ":00"));
        f.rewards.settleAll();
        List<String> missions = new ArrayList<>();
        for (var op : f.ledger.operations(ALICE)) if (op.kind.equals("giornaliera")) missions.add(op.origin + "<" + op.gameId);
        assertEquals(List.of("giornaliera:" + day.apply(3) + "<m1", "giornaliera:" + day.apply(4) + "<m2",
                "giornaliera:" + day.apply(5) + "<m3"), missions);
        // Day 9: days 7, 8 and 9 are open (6 is lost: at most three); one match closes the oldest.
        f.quick("n1", ALICE, "vittoria", f.rome(9, "10:00:00"));
        f.rewards.settleAll();
        assertEquals(List.of("TAPPI//=300"), f.of(ALICE, "giornaliera:" + day.apply(7)));
        assertNull(f.of(ALICE, "giornaliera:" + day.apply(6)));
        assertNull(f.of(ALICE, "giornaliera:" + day.apply(8)));
        // Day 0 to 2 were before the account: never open.
        assertNull(f.of(ALICE, "giornaliera:" + day.apply(2)));
    }

    /** The day of a match is the day it ended, also when it is settled later (after midnight, after a restart). */
    @Test
    void theInstantIsTheEndOfTheMatchNotTheSettlement() throws Exception {
        EconomyRewardsFixture f = withAlice();
        Instant end = f.rome(1, "23:59:30");
        f.quick("late", ALICE, "vittoria", end);
        f.clock.now = f.rome(2, "00:10:00");
        f.rewards.settleAll();
        var op = f.ledger.operations(ALICE).stream().filter(o -> o.origin.equals("partita:late")).findFirst().orElseThrow();
        assertEquals(end.toString(), op.at);
        assertEquals(end.atZone(EconomyRewardsFixture.ROME).toLocalDate().toString(), op.day);
        f.quick("next", ALICE, "vittoria", f.rome(2, "00:20:00"));
        f.rewards.settleAll();
        assertEquals(300, f.tappi(ALICE, "partita:next"), "a new day");
    }

    /** Settling again, a second service on the same file, a restart: nothing doubled, nothing lost; a failure writes nothing of the match. */
    @Test
    void aRepeatedSettlementOrARestartNeitherDoublesNorLoses() throws Exception {
        Path file = directory.resolve("application.sqlite");
        EconomyRewardsFixture first = new EconomyRewardsFixture(file, null, 1);
        first.account(ALICE);
        first.quick("g1", ALICE, "vittoria", first.rome(1, "10:00:00"));
        assertEquals(1, first.rewards.settleAll());
        assertEquals(0, first.rewards.settleAll());
        var before = first.jdbc.queryForList("SELECT * FROM ECO002_MOVEMENTS ORDER BY rowid");
        // A stop between the outcome and the credit: g2 finalized, never settled; the next start settles it once.
        first.quick("g2", ALICE, "vittoria", first.rome(1, "11:00:00"));
        EconomyRewardsFixture second = new EconomyRewardsFixture(file, null, 2);
        second.rewards.start();
        second.rewards.start();
        first.rewards.settleAll();
        assertEquals(before, second.jdbc.queryForList("SELECT * FROM ECO002_MOVEMENTS WHERE rowid <= ? ORDER BY rowid", before.size()),
                "movements already written never change");
        assertEquals(200, second.tappi(ALICE, "partita:g2"));
        assertEquals(1, second.jdbc.queryForObject("SELECT COUNT(*) FROM ECO001_OPERATIONS WHERE C_ORIGIN='partita:g2'", Integer.class));
        // A failure in the middle of a match (the daily mission refused): nothing of that match is written, and it is retried.
        boolean[] fail = {true};
        EconomyRewardsFixture third = new EconomyRewardsFixture(file, null, 3, jdbc -> new EconomyLedger(jdbc) {
            @Override public boolean write(Operation op) {
                if (fail[0] && op.kind == OperationKind.GIORNALIERA) throw new IllegalStateException("disk full");
                return super.write(op);
            }
        });
        third.quick("g3", ALICE, "vittoria", third.rome(2, "10:00:00"));
        third.rewards.settleAll();
        assertNull(third.of(ALICE, "partita:g3"));
        assertNull(third.settlement("g3"));
        fail[0] = false;
        third.rewards.settleAll();
        assertEquals(300, third.tappi(ALICE, "partita:g3"));
        assertNotNull(third.of(ALICE, "giornaliera:" + third.rome(2, "10:00:00").atZone(EconomyRewardsFixture.ROME).toLocalDate()));
        assertEquals("accreditata/valida", third.settlement("g3"));
    }
}
