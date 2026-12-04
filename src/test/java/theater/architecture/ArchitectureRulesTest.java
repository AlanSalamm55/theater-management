package theater.architecture;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * The dependency matrix in docs/milestone-3/03-layered-package-architecture.md, as a test.
 * Reads every main source file and fails on an import that points the wrong way.
 *
 *   ui -> application, domain        (ui.CompositionRoot may also import infrastructure)
 *   application -> domain
 *   infrastructure -> domain
 *   domain -> nothing of ours outside domain
 */
class ArchitectureRulesTest {

    private static final Path MAIN = Path.of("src", "main", "java", "theater");
    private static final Pattern IMPORT = Pattern.compile("^import\\s+(?:static\\s+)?theater\\.(\\w+)", Pattern.MULTILINE);
    private static final String COMPOSITION_ROOT = "CompositionRoot.java";

    private static final Map<String, Set<String>> ALLOWED = Map.of(
            "domain", Set.of("domain"),
            "application", Set.of("application", "domain"),
            "infrastructure", Set.of("infrastructure", "domain"),
            "ui", Set.of("ui", "application", "domain"));

    @Test
    void noLayerImportsALayerItMustNotKnow() throws IOException {
        List<String> violations = new ArrayList<>();
        try (Stream<Path> files = Files.walk(MAIN)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".java")).toList()) {
                String layer = MAIN.relativize(file).getName(0).toString();
                Matcher m = IMPORT.matcher(Files.readString(file));
                while (m.find()) {
                    String target = m.group(1);
                    boolean rootException = file.endsWith(COMPOSITION_ROOT) && target.equals("infrastructure");
                    if (!ALLOWED.getOrDefault(layer, Set.of()).contains(target) && !rootException) {
                        violations.add(MAIN.relativize(file) + " imports theater." + target);
                    }
                }
            }
        }
        assertEquals(List.of(), violations);
    }

    @Test
    void everySourceFileLivesInAKnownLayer() throws IOException {
        try (Stream<Path> files = Files.walk(MAIN)) {
            List<String> strays = files.filter(p -> p.toString().endsWith(".java"))
                    .map(p -> MAIN.relativize(p))
                    .filter(p -> p.getNameCount() < 2 || !ALLOWED.containsKey(p.getName(0).toString()))
                    .map(Path::toString)
                    .toList();
            assertEquals(List.of(), strays);
        }
    }
}
