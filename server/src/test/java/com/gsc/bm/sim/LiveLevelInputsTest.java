package com.gsc.bm.sim;

import com.gsc.bm.model.game.bot.BotView;
import com.gsc.bm.model.game.bot.ComPolicies;
import com.gsc.bm.model.game.bot.StarterList;
import com.gsc.bm.repo.external.UserDecksRepository;
import com.gsc.bm.repo.internal.CardKeywordsRecord;
import com.gsc.bm.repo.internal.CardKeywordsRepository;
import com.gsc.bm.service.catalog.LiveSet;
import com.gsc.bm.service.factories.CardFactoryServiceImpl;
import com.gsc.bm.service.factories.CharacterFactoryServiceImpl;
import com.gsc.bm.service.factories.PlayerFactoryServiceImpl;
import com.gsc.bm.service.view.ViewExtractorService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * SB-30b V2 (D231 (1)): the live factory gives Difficile and Maestro the same public inputs as the measures of B6 (the ladder
 * builds them with {@link PublicCatalog} and {@link PublicLists}): every card text the measures know is the same in the live
 * catalog, and the five starter lists are equal. The live catalog has more cards (the whole set, for custom decks).
 */
class LiveLevelInputsTest {

    @Test
    void theLiveFactoryReadsTheSamePublicTextAndListsAsTheLadder() throws Exception {
        Draft draft = Draft.load(List.of(MaestroMeasure.LIVE));
        Map<String, BotView.CardSeen> measured = PublicCatalog.of(draft);
        Map<String, StarterList> lists = PublicLists.of(draft);

        LiveSet live = new LiveSet();
        CardKeywordsRepository keywords = mock(CardKeywordsRepository.class);
        CardKeywordsRecord keyword = mock(CardKeywordsRecord.class);
        when(keyword.getHtml()).thenReturn("keyword");
        when(keywords.findById(anyString())).thenReturn(Optional.of(keyword));
        ComPolicies policies = new PlayerFactoryServiceImpl(live, new CharacterFactoryServiceImpl(live, mock(ViewExtractorService.class)),
                mock(UserDecksRepository.class), new CardFactoryServiceImpl(live, keywords)).policies();

        for (Map.Entry<String, BotView.CardSeen> e : measured.entrySet())
            assertEquals(e.getValue(), policies.catalog().get(e.getKey()), e.getKey());
        assertTrue(policies.catalog().size() > measured.size(), "the whole set: " + policies.catalog().size() + " > " + measured.size());
        assertEquals(lists.keySet(), policies.starters().keySet());
        int lost = 0;
        for (String character : lists.keySet()) {
            StarterList a = lists.get(character), b = policies.starters().get(character);
            assertEquals(a.getFixed(), b.getFixed(), character);
            assertEquals(a.getLastResort(), b.getLastResort(), character);
            assertEquals(20, b.getRegular().size(), character + ": the 20 regular cards of the starter (R02)");
            // The measures read the list from a fresh player (Random(0)): a third item drawn at the setup pushes the first out of
            // its two item slots, and that copy is missing from their list. Only items may be missing, nothing else differs.
            List<BotView.CardSeen> missing = new java.util.ArrayList<>(b.getRegular());
            for (BotView.CardSeen c : a.getRegular()) assertTrue(missing.remove(c), character + ": " + c.getName());
            for (BotView.CardSeen c : missing) assertTrue(c.isItem(), character + ": " + c.getName());
            lost += missing.size();
        }
        System.out.println("sb30b v2 inputs: live catalog " + policies.catalog().size() + " cards (measures " + measured.size()
                + "); items missing from the measures' starter lists: " + lost);
        assertEquals(1, lost, "one item copy, in one starter list of the measures");
    }
}
