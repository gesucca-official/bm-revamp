package com.gsc.bm.service.factories;

import com.gsc.bm.model.Character;
import com.gsc.bm.model.cards.Card;
import com.gsc.bm.model.cards.PrintedEffects;
import com.gsc.bm.model.cards.base.tokens.BrokenBottle;
import com.gsc.bm.model.game.ComPlayer;
import com.gsc.bm.model.game.Game;
import com.gsc.bm.model.game.Player;
import com.gsc.bm.model.game.bot.BotPlayer;
import com.gsc.bm.model.game.bot.BotPolicy;
import com.gsc.bm.model.game.bot.BotView;
import com.gsc.bm.model.game.bot.ComLevel;
import com.gsc.bm.model.game.bot.ComPolicies;
import com.gsc.bm.model.game.bot.LivePolicy;
import com.gsc.bm.model.game.bot.StarterList;
import com.gsc.bm.repo.external.UserDeckRecordKey;
import com.gsc.bm.repo.external.UserDecksRepository;
import com.gsc.bm.service.account.DeckRules;
import com.gsc.bm.service.catalog.LiveSet;
import com.gsc.bm.sim.DraftSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

/**
 * Players of the live game. SB-28 (D182 (1)): quick deals one of the five starters of the live set at random, base and advanced,
 * to every human and to the computer; open plays a deck the account saved. SB-29 (R01 2.1, D190): the human may choose a
 * category of the set document and the starter is drawn inside it; without a category, among all of them. SB-30a (R03 2.2,
 * D203): the computer is a {@link BotPlayer} at the level of the join, with the style of its character's sheet at Normale.
 * SB-30b V2 (R03 2.4, D229 (4)): Difficile and Maestro too; the public text of every card of the live set and the public lists
 * (starters, and the part of a custom deck that is public) are read once here, and {@link #attachComputers} recreates their
 * policies after every copy of a game.
 */
@Service
public class PlayerFactoryServiceImpl implements PlayerFactoryService {

    private final DraftSource set;
    private final List<String> starters;
    private final CharacterFactoryService characterFactoryService;
    private final UserDecksRepository userDecksRepo;
    private final CardFactoryService cards;
    private final Random random;
    private final ComPolicies policies;

    @Autowired
    public PlayerFactoryServiceImpl(LiveSet live, CharacterFactoryService characterFactoryService, UserDecksRepository userDecksRepo,
                                    CardFactoryService cards) {
        this(live, characterFactoryService, userDecksRepo, cards, new Random());
    }

    /** For the tests: a seeded {@link Random} makes the draws repeatable. */
    PlayerFactoryServiceImpl(LiveSet live, CharacterFactoryService characterFactoryService, UserDecksRepository userDecksRepo,
                             CardFactoryService cards, Random random) {
        this.set = live.set();
        this.starters = live.starters();
        this.characterFactoryService = characterFactoryService;
        this.userDecksRepo = userDecksRepo;
        this.cards = cards;
        this.random = random;
        // SB-30a (D203 (4)): every character with a starter has a style in the set file, checked at the start.
        Map<String, String> styles = new LinkedHashMap<>();
        for (String deck : starters) styles.put(set.characterOf(deck), set.characterBotStyle(set.characterOf(deck)));
        // SB-30b V2: the public text and lists for Difficile and Maestro, read once from the live set.
        Map<String, BotView.CardSeen> catalog = catalog();
        this.policies = new ComPolicies(styles, catalog, starterLists(catalog), customLists(catalog));
    }

    /**
     * V2: the public text of every card of the live set by binding, as the bot table reads it (an item with its consumed text),
     * plus the characters' items and the broken bottle token, built as the measures' catalog (sim/PublicCatalog). Card text is
     * public: no game or hand enters it.
     */
    private Map<String, BotView.CardSeen> catalog() {
        List<Card> all = new ArrayList<>();
        for (String binding : set.cardBindings()) all.add(cards.craftCard(binding));
        for (String id : set.characterIds()) all.addAll(characterFactoryService.craftCharacter(id).getItems());
        all.add(new BrokenBottle());
        Map<String, BotView.CardSeen> text = new HashMap<>();
        for (Card c : all) {
            BotView.CardSeen seen = BotView.publicText(c);
            PrintedEffects effects = c.isItem() ? PrintedEffects.consumedText(c) : seen.getEffects();
            text.putIfAbsent(c.getBindingName(), new BotView.CardSeen(seen.getName(), seen.getBinding(), seen.isItem(),
                    seen.isBasicAction(), seen.isLastResort(), seen.isCharacterBound(), seen.getPriority(), seen.getCanTarget(),
                    seen.getCost(), seen.getRole(), seen.getGains(), seen.getDamage(), seen.getDamageAmount(), seen.isLastBlow(), effects));
        }
        return Map.copyOf(text);
    }

    /** V2 (D85 (3)): the public list of every starter by character binding, as the measures build it (sim/PublicLists). */
    private Map<String, StarterList> starterLists(Map<String, BotView.CardSeen> catalog) {
        Map<String, StarterList> lists = new LinkedHashMap<>();
        for (String deck : starters) {
            Starter s = new Starter(deck);
            List<BotView.CardSeen> fixed = new ArrayList<>(), regular = new ArrayList<>();
            fixed.add(text(catalog, s.basic));
            for (Card c : s.bound) fixed.add(text(catalog, c));
            for (Card c : s.regular) regular.add(text(catalog, c));
            regular.sort(Comparator.comparing(BotView.CardSeen::getName));
            String character = s.character.getBindingName();
            lists.put(character, new StarterList(character, fixed, text(catalog, s.lastResort), regular));
        }
        return lists;
    }

    /**
     * V2 (D232 (6)): what a custom deck of each character of the set shows by itself ({@link ComPolicies#customList}): its basic,
     * its bound cards only when it has exactly two available, no last resort.
     */
    private Map<String, StarterList> customLists(Map<String, BotView.CardSeen> catalog) {
        Map<String, StarterList> lists = new LinkedHashMap<>();
        for (String id : set.characterIds()) {
            String basic = set.characterBasic(id);
            if (basic == null) continue;
            List<BotView.CardSeen> bound = new ArrayList<>();
            for (String binding : new java.util.TreeSet<>(set.cardBindings())) {
                Card c = cards.craftCard(binding);
                if (c.isCharacterBound() && id.equals(c.getBoundToCharacter())) bound.add(text(catalog, c));
            }
            lists.put(id, ComPolicies.customList(id, text(catalog, cards.craftCard(basic)), bound));
        }
        return lists;
    }

    private static BotView.CardSeen text(Map<String, BotView.CardSeen> catalog, Card c) {
        return catalog.getOrDefault(c.getBindingName(), BotView.publicText(c));
    }

    /**
     * V2: recreates the policies of the live Difficile and Maestro of the game. The seats and their characters are public; a seat
     * plays a custom deck when the mode says so (open: the human), computers always play a starter.
     */
    @Override
    public void attachComputers(Game game, long maestroLimitNanos) {
        Map<String, String> characters = characters(game);
        Set<String> custom = customSeats(game);
        for (Player p : game.getPlayers().values())
            if (p instanceof BotPlayer && ((BotPlayer) p).livePolicy() != null)
                policies.attach(((BotPlayer) p).livePolicy(), p.getPlayerId(), characters, custom, maestroLimitNanos);
    }

    /** V2: the character of every seat, by player id (public). */
    static Map<String, String> characters(Game game) {
        Map<String, String> characters = new LinkedHashMap<>();
        for (Player p : game.getPlayers().values()) characters.put(p.getPlayerId(), p.getCharacter().getBindingName());
        return characters;
    }

    /** V2: the seats that play a custom deck: in open the human (the mode is public); computers always play a starter. */
    static Set<String> customSeats(Game game) {
        Set<String> custom = new LinkedHashSet<>();
        for (Player p : game.getPlayers().values())
            if (!(p instanceof ComPlayer) && "open1vCom".equals(game.getType())) custom.add(p.getPlayerId());
        return custom;
    }

    @Override
    public Player craftComPlayer(String category, ComLevel level) {
        if (!level.offered()) throw new ComLevel.UnknownLevelException(level.name());
        Starter s = new Starter(randomStarter(category));
        return new BotPlayer("ComPlayer_" + random.nextInt(10000), s.character, s.basic, s.bound, s.lastResort, s.regular,
                new Random(random.nextLong()), policies.policyFor(level, s.character.getBindingName()), level);
    }

    /** SB-30a: the policies of the live computers (for the tests). */
    public ComPolicies policies() { return policies; }

    @Override
    public Player craftRandomPlayer(String playerId, String category) {
        Starter s = new Starter(randomStarter(category));
        return new Player(playerId, s.character, s.basic, s.bound, s.lastResort, s.regular);
    }

    @Override
    public Player craftOpenPlayer(String username, String deckId) {
        // One persisted snapshot; all runtime objects are newly crafted from its bindings.
        var deck = userDecksRepo.findById(new UserDeckRecordKey(username, deckId))
                .orElseThrow(() -> new ValueNotFoundException("Deck unavailable")).getDeck();
        var basic = cards.craftCard(deck.getBasicActionCardClazz());
        var bound = deck.getCharacterBoundCardsClazz().stream().map(cards::craftCard).collect(Collectors.toList());
        var lastResort = cards.craftCard(deck.getLastResortCardClazz());
        var regular = deck.getRegularCardsClazz().stream().map(cards::craftCard).collect(Collectors.toList());
        // R02 1.12: a deck saved under older rules stays in the account but is not used to play (D20).
        DeckRules.check(deck.getCharacterClazz(), basic, bound, lastResort, regular);
        return new Player(username, characterFactoryService.craftCharacter(deck.getCharacterClazz()),
                basic, bound, lastResort, regular);
    }

    @Override
    public Player craftCareerAlly(String username, String deck, String deckId) {
        String character = set.characterOf(starter(deck));
        if (deckId == null) {
            Starter s = new Starter(deck);
            return new Player(username, s.character, s.basic, s.bound, s.lastResort, s.regular);
        }
        var saved = userDecksRepo.findById(new UserDeckRecordKey(username, deckId))
                .orElseThrow(() -> new ValueNotFoundException("Deck unavailable")).getDeck();
        if (!character.equals(saved.getCharacterClazz()))
            throw new IllegalArgumentException("Il mazzo " + deckId + " non è di " + set.characterName(character));
        return craftOpenPlayer(username, deckId); // R02, as open: a deck that breaks it is refused
    }

    @Override
    public Player craftCareerAlly(String username, String deck, String deckId, List<String> regular) {
        if (deckId != null) throw new IllegalArgumentException("Con il modificatore Mazzo l'alleato gioca lo starter (R08a)");
        Starter s = new Starter(starter(deck), mazzo(regular));
        return new Player(username, s.character, s.basic, s.bound, s.lastResort, s.regular);
    }

    @Override
    public Player craftCareerComputer(String deck, ComLevel level) {
        return careerComputer(deck, level, null, UnaryOperator.identity());
    }

    @Override
    public Player craftCareerComputer(String deck, ComLevel level, List<String> regular) {
        return careerComputer(deck, level, mazzo(regular), UnaryOperator.identity());
    }

    @Override
    public Player craftCareerComputer(String deck, ComLevel level, List<String> regular, UnaryOperator<BotPolicy> bersagli) {
        Objects.requireNonNull(bersagli, "bersagli");
        return careerComputer(deck, level, regular == null ? null : mazzo(regular), bersagli);
    }

    /** CA-1m: a regular deck of a {@code Mazzo}, never null nor empty (the career checked it against the starter, R08a 2.7). */
    private static List<String> mazzo(List<String> regular) {
        if (regular == null || regular.isEmpty()) throw new IllegalArgumentException("Mazzo senza carte");
        return List.copyOf(regular);
    }

    private Player careerComputer(String deck, ComLevel level, List<String> regular, UnaryOperator<BotPolicy> wrap) {
        if (!level.offered()) throw new ComLevel.UnknownLevelException(level.name());
        Starter s = new Starter(starter(deck), regular);
        return new BotPlayer("ComPlayer_" + random.nextInt(10000), s.character, s.basic, s.bound, s.lastResort, s.regular,
                new Random(random.nextLong()), wrap.apply(policies.policyFor(level, s.character.getBindingName())), level);
    }

    /** CA-0f, F3: a starter of the live set, or an {@link IllegalArgumentException}. */
    private String starter(String deck) {
        if (deck == null || !starters.contains(deck)) throw new IllegalArgumentException("Starter sconosciuto: " + deck);
        return deck;
    }

    @Override
    public String checkCategory(String category) {
        if (category == null || category.isBlank()) return null;
        if (starters.stream().noneMatch(d -> category.equals(set.deckCategory(d))))
            throw new IllegalArgumentException("Categoria sconosciuta: " + category + " (note: " + categories() + ")");
        return category;
    }

    private String categories() {
        return starters.stream().map(set::deckCategory).distinct().collect(Collectors.joining(", "));
    }

    /**
     * D182 (1), R01 2.1: one of the starters of the live set, all with the same chance; with a category, one of that category
     * starters. The categories are those of the set file: none is named here.
     */
    String randomStarter(String category) {
        List<String> pool = category == null ? starters
                : starters.stream().filter(d -> category.equals(set.deckCategory(d))).collect(Collectors.toList());
        if (pool.isEmpty()) throw new IllegalArgumentException("Categoria sconosciuta: " + category + " (note: " + categories() + ")");
        return pool.get(random.nextInt(pool.size()));
    }

    private final class Starter {
        final Character character;
        final Card basic, lastResort;
        final List<Card> bound, regular;

        Starter(String deck) { this(deck, null); }

        /** CA-1m (R08a 2.7): with {@code list} (a {@code Mazzo}) the regular deck is that list; null, the starter's, as always. */
        Starter(String deck, List<String> list) {
            character = characterFactoryService.craftCharacter(set.characterOf(deck));
            basic = cards.craftCard(set.basicOf(deck));
            bound = set.boundOf(deck).stream().map(cards::craftCard).collect(Collectors.toList());
            lastResort = cards.craftCard(set.lastResortOf(deck));
            regular = (list == null ? set.regularOf(deck) : list).stream().map(cards::craftCard).collect(Collectors.toList());
        }
    }
}
