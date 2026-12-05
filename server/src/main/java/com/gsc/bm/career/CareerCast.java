package com.gsc.bm.career;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gsc.bm.service.catalog.LiveSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import static java.util.Collections.unmodifiableMap;

/**
 * CA-0f, F3: the link character → starter of the live set, from the cast of the careers (tools/carriere/cast.json, copied by pom.xml
 * under {@value #RESOURCE}, the only place it lives; F0 wrote it). Only {@code id} and {@code starter} are read, once at start. A starter
 * that is not among the live ones is logged as an error and dropped: its character has no starter, so the careers that name it cannot be
 * played. A cast that cannot be read leaves every character without a starter; the server starts anyway.
 * <p>
 * CA-1m (R08a 2.7): also the regular cards of every live starter, one binding per copy, against which the lists of {@code Mazzo} are
 * checked ({@link CareerDecks#conformita}).
 */
@Component
public class CareerCast {

    public static final String RESOURCE = "career-cast/cast.json";
    private static final Logger LOG = LoggerFactory.getLogger(CareerCast.class);

    private final Map<String, String> starters;
    private final Map<String, List<String>> regular;

    @Autowired
    public CareerCast(LiveSet live) { this(read(), live.starters(), live.set()::regularOf); }

    /** For tests: the cast JSON as bytes (null: no cast), against these live starters, whose regular cards are unknown (empty). */
    static CareerCast of(byte[] cast, Collection<String> live) { return new CareerCast(cast, live, s -> List.of()); }

    /** For tests: as {@link #of(byte[], Collection)}, with the regular cards of every live starter. */
    static CareerCast of(byte[] cast, Collection<String> live, Function<String, List<String>> regularOf) {
        return new CareerCast(cast, live, regularOf);
    }

    private CareerCast(byte[] cast, Collection<String> live, Function<String, List<String>> regularOf) {
        Map<String, List<String>> cards = new LinkedHashMap<>();
        for (String s : live) cards.put(s, List.copyOf(regularOf.apply(s)));
        this.regular = unmodifiableMap(cards);
        Map<String, String> out = new LinkedHashMap<>();
        if (cast != null) {
            try {
                JsonNode personaggi = new ObjectMapper().readTree(cast).path("personaggi");
                personaggi.fields().forEachRemaining(e -> {
                    JsonNode starter = e.getValue().path("starter");
                    if (!starter.isTextual()) return;
                    if (live.contains(starter.textValue())) out.put(e.getKey(), starter.textValue());
                    else LOG.error("Career cast: the starter {} of {} is not a live starter; the character has none", starter.textValue(), e.getKey());
                });
            } catch (IOException e) {
                LOG.error("Career cast not readable: no character has a starter", e);
            }
        }
        this.starters = unmodifiableMap(out);
        LOG.info("Career cast: {} characters with a live starter {}", starters.size(), starters);
    }

    private static byte[] read() {
        try (InputStream in = new ClassPathResource(RESOURCE).getInputStream()) {
            return in.readAllBytes();
        } catch (IOException e) {
            LOG.error("Career cast {} not found: no character has a starter", RESOURCE, e);
            return null;
        }
    }

    /** The live starter of the character, if it has one. */
    public Optional<String> starter(String character) { return Optional.ofNullable(starters.get(character)); }

    public Map<String, String> starters() { return starters; }

    /** CA-1m: the regular cards of every live starter (the keys are the live starters), one binding per copy. */
    public Map<String, List<String>> regular() { return regular; }
}
