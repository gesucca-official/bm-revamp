package com.gsc.bm.economy;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gsc.bm.economy.EconomyLedger.Movement;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * EC-1b (E12 (2)): the amounts of the server are those of the model 1.0, the parameters of its simulator
 * (tools/economia/parametri-modello-1.0.json); R06a cites them and holds none.
 */
class EconomyRewardAmountsTest {

    @Test
    void theAmountsAreThoseOfTheModel() throws Exception {
        JsonNode m = new ObjectMapper().readTree(new File("../tools/economia/parametri-modello-1.0.json")).path("modello");
        assertEquals("1.0", m.path("versione").asText());
        JsonNode p = m.path("partite");
        List<Integer> wins = new ArrayList<>();
        p.path("vittorie_tappi").forEach(n -> wins.add(n.asInt()));
        assertEquals(wins, RewardAmounts.WINS);
        assertEquals(wins.stream().mapToInt(Integer::intValue).sum(), RewardAmounts.DAILY_WIN_CAP);
        assertEquals(p.path("sconfitta_tappi").asInt(), RewardAmounts.DEFEAT);
        assertEquals(p.path("tetto_sconfitte").asInt(), RewardAmounts.REWARDED_DEFEATS);
        assertEquals(p.path("min_turni").asInt(), MatchValidity.VALID_TURNS);
        assertEquals("Normale", p.path("livello_minimo").asText());
        // Wins, defeats and the daily mission: 1,500 a day, 2,100 with three missions in arrears (modello §6).
        assertEquals(p.path("massimo_tappi").asInt(), RewardAmounts.DAILY_WIN_CAP + RewardAmounts.DEFEAT * RewardAmounts.REWARDED_DEFEATS
                + RewardAmounts.DAILY_MISSION);
        assertEquals(p.path("massimo_con_arretrati").asInt(), RewardAmounts.DAILY_WIN_CAP
                + RewardAmounts.DEFEAT * RewardAmounts.REWARDED_DEFEATS + RewardAmounts.DAILY_MISSION * RewardAmounts.OPEN_DAILY_MISSIONS);
        JsonNode missions = m.path("missioni");
        assertEquals(missions.path("giornaliera").path("tappi").asInt(), RewardAmounts.DAILY_MISSION);
        assertEquals(missions.path("giornaliera").path("arretrati_max").asInt(), RewardAmounts.OPEN_DAILY_MISSIONS);
        assertEquals(missions.path("settimanale").path("vittorie").asInt(), RewardAmounts.WEEKLY_WINS);
        assertEquals(missions.path("settimanale").path("buste").asInt(), RewardAmounts.WEEKLY_PACKS);
        assertEquals(missions.path("settimanale").path("denti").asInt(), RewardAmounts.WEEKLY_TEETH);
        assertEquals(m.path("nodi").path("scelte").asInt(), RewardAmounts.NODE_OFFER);
        assertEquals(m.path("nodi").path("tappi_rivincita").asInt(), RewardAmounts.REPEATED_NODE);
        assertEquals(m.path("achievement").path("set_completo_denti").asInt(), RewardAmounts.COMPLETE_SET_TEETH);
        // The milestones: the ids of CA-0f F5, the amounts of the model.
        Map<String, String> ids = Map.of("tutorial", "tutorial", "pvp", "pvp", "primo_finale", "primo-finale",
                "cento_percento", "cento-per-cento", "superboss", "superboss");
        assertEquals(ids.size(), m.path("tappe").size());
        m.path("tappe").fields().forEachRemaining(e -> {
            List<Movement> expected = new ArrayList<>();
            JsonNode t = e.getValue();
            if (t.has("buste")) expected.add(new Movement(Asset.BUSTA, "", RewardAmounts.ORDINARY, t.path("buste").asLong()));
            if (t.has("tappi")) expected.add(new Movement(Asset.TAPPI, "", "", t.path("tappi").asLong()));
            if (t.has("jolly")) expected.add(new Movement(Asset.JOLLY, "", "", t.path("jolly").asLong()));
            if (t.has("denti")) expected.add(new Movement(Asset.DENTI_GUADAGNATI, "", "", t.path("denti").asLong()));
            List<Movement> actual = new ArrayList<>(RewardAmounts.MILESTONES.get(ids.get(e.getKey())));
            actual.sort((a, b) -> a.asset.compareTo(b.asset));
            expected.sort((a, b) -> a.asset.compareTo(b.asset));
            assertEquals(expected, actual, e.getKey());
        });
    }
}
