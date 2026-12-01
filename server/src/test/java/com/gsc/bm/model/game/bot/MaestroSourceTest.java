package com.gsc.bm.model.game.bot;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SB-30b B5c, §4 of the design, part 1: the type boundary of the Maestro. Its classes import only the Java collections, the
 * serialization marker and the functional interfaces, and use from the bot package only the public inputs (views, legal moves,
 * card text, starter lists, the memory) and the other policies: never the engine's game, players, characters or moves, never
 * reflection, never {@code BotView.of} (which reads a game).
 */
class MaestroSourceTest {

    static final List<String> CLASSES = List.of("PublicMemory", "WorldSampler", "MaestroPolicy", "StarterList", "LivePolicy");
    static final Set<String> ALLOWED_IMPORTS = Set.of("java.io.Serializable", "java.util.ArrayList", "java.util.Collections",
            "java.util.HashMap", "java.util.LinkedHashMap", "java.util.List", "java.util.Map", "java.util.Objects",
            "java.util.Random", "java.util.Set", "java.util.TreeMap", "java.util.TreeSet", "java.util.function.LongSupplier");
    static final Pattern FORBIDDEN = Pattern.compile(
            "\\b(Game|Player|ComPlayer|BotPlayer|Character|Move|Card|AbstractCard)\\b|java\\.lang\\.reflect|getDeclared|setAccessible|getMethod|getField|"
                    + "Class\\.forName|BotView\\.of\\(|com\\.gsc\\.bm\\.(?!model\\.game\\.bot\\b)");

    static Path source(String name) {
        Path p = Path.of("src/main/java/com/gsc/bm/model/game/bot", name + ".java");
        return Files.exists(p) ? p : Path.of("server").resolve(p);
    }

    @Test
    void theMaestroReadsOnlyPublicInputs() throws Exception {
        List<String> problems = new ArrayList<>();
        for (String name : CLASSES) {
            String text = Files.readString(source(name), StandardCharsets.UTF_8);
            Matcher imports = Pattern.compile("(?m)^import\\s+(static\\s+)?([\\w.*]+);").matcher(text);
            while (imports.find()) if (!ALLOWED_IMPORTS.contains(imports.group(2))) problems.add(name + ": import " + imports.group(2));
            String code = text.replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("//[^\\n]*", "").replaceAll("\"(\\\\.|[^\"\\\\])*\"", "\"\"")
                    .replaceAll("(?m)^(package|import)\\s.*$", "");
            Matcher bad = FORBIDDEN.matcher(code);
            while (bad.find()) problems.add(name + ": " + bad.group());
        }
        assertTrue(problems.isEmpty(), problems.toString());
    }

    @Test
    void theCheckCatchesAForbiddenInput() {
        String leak = "import com.gsc.bm.model.game.Game;\nclass X { Object g(Game game) { return BotView.of(game, \"a\"); } }";
        Matcher bad = FORBIDDEN.matcher(leak.replaceAll("(?m)^(package|import)\\s.*$", ""));
        assertTrue(bad.find());
        assertFalse(ALLOWED_IMPORTS.contains("com.gsc.bm.model.game.Game"));
    }
}
