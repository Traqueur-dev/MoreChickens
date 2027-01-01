package fr.traqueur.morechickens;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Keeps the documentation true: its Java examples compile, its links lead somewhere, it lists every message and the example packs
 * follow the machines.
 */
class DocumentationTest {

    private static final Path DOCS = Path.of("docs");
    private static final List<Path> PACKS = Stream.of("resource-pack", "item-plugins/nexo", "item-plugins/oraxen",
            "item-plugins/itemsadder", "item-plugins/craftengine").map(Path.of("examples")::resolve).toList();
    private static final Pattern JAVA_BLOCK = Pattern.compile("```java\\R(.*?)```", Pattern.DOTALL);
    private static final Pattern CLASS_NAME = Pattern.compile("public class (\\w+)");
    private static final Pattern LINK = Pattern.compile("]\\((?!https?:)([^)#]*)(?:#([^)]+))?\\)");
    private static final Pattern TITLE = Pattern.compile("^#+ (.+)$", Pattern.MULTILINE);
    private static final Pattern MODEL = Pattern.compile("(?:item|chicken|curtain)-model: \"morechickens:([^\"]+)\"");
    private static final Pattern MESSAGE_ROW = Pattern.compile("^\\| `([a-z-]+)` \\|", Pattern.MULTILINE);

    @Test
    void javaExamplesCompile(@TempDir Path folder) throws IOException {
        List<Path> sources = new ArrayList<>();
        for (Path page : pages()) {
            Matcher block = JAVA_BLOCK.matcher(Files.readString(page));
            while (block.find()) {
                Matcher name = CLASS_NAME.matcher(block.group(1));
                assertTrue(name.find(), "an example of " + page + " is not a complete class");
                sources.add(Files.writeString(folder.resolve(name.group(1) + ".java"), block.group(1)));
            }
        }
        assertFalse(sources.isEmpty(), "no example found");

        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        DiagnosticCollector<JavaFileObject> problems = new DiagnosticCollector<>();
        try (StandardJavaFileManager files = compiler.getStandardFileManager(problems, null, null)) {
            compiler.getTask(null, files, problems,
                    List.of("-proc:none", "-d", folder.toString(), "-classpath", System.getProperty("java.class.path")),
                    null, files.getJavaFileObjectsFromPaths(sources)).call();
        }
        assertEquals(List.of(), problems.getDiagnostics().stream()
                .filter(problem -> problem.getKind() == Diagnostic.Kind.ERROR)
                .map(Object::toString)
                .toList());
    }

    @Test
    void linksLeadSomewhere() throws IOException {
        List<String> broken = new ArrayList<>();
        for (Path page : pages()) {
            Matcher link = LINK.matcher(Files.readString(page));
            while (link.find()) {
                Path target = link.group(1).isEmpty() ? page : page.resolveSibling(link.group(1));
                if (!Files.exists(target) || link.group(2) != null && !anchors(target).contains(link.group(2))) {
                    broken.add(page + ": " + link.group());
                }
            }
        }
        assertEquals(List.of(), broken);
    }

    @Test
    void everyMessageIsListed() throws IOException {
        List<String> listed = MESSAGE_ROW.matcher(Files.readString(DOCS.resolve("messages.md"))).results()
                .map(row -> row.group(1))
                .sorted()
                .toList();
        List<String> expected = Arrays.stream(Messages.values())
                .map(message -> message.name().toLowerCase(Locale.ROOT).replace('_', '-'))
                .sorted()
                .toList();
        assertEquals(expected, listed);
    }

    @Test
    void examplePacksOnlyChangeTheLooks() throws IOException {
        for (Path pack : PACKS) {
            Path files = pack.resolve("plugins/MoreChickens");
            for (String file : List.of("config.yml", "chickens.yml", "machines/roost.yml", "machines/breeder.yml", "machines/collector.yml")) {
                assertEquals(withoutLooks(Path.of("src/main/resources", file)), withoutLooks(files.resolve(file)), pack + ", " + file);
            }
        }
    }

    @Test
    void examplePacksHaveTheModelsOfTheirFiles() throws IOException {
        for (Path pack : PACKS) {
            Path assets;
            try (Stream<Path> folders = Files.walk(pack)) {
                assets = folders.filter(folder -> folder.endsWith("assets/morechickens")).findFirst().orElseThrow();
            }
            for (String file : List.of("config.yml", "chickens.yml", "machines/roost.yml", "machines/breeder.yml")) {
                List<String> models = MODEL.matcher(Files.readString(pack.resolve("plugins/MoreChickens").resolve(file))).results()
                        .map(model -> model.group(1))
                        .toList();
                assertFalse(models.isEmpty(), "no model in " + file + " of " + pack);
                for (String model : models) {
                    Path item = assets.resolve("items").resolve(model + ".json");
                    assertTrue(Files.exists(item), item + " does not exist");
                }
            }
        }
    }

    @Test
    void examplePacksHaveTheSameChickens() throws IOException {
        Map<String, String> expected = null;
        for (Path pack : PACKS) {
            Path assets;
            try (Stream<Path> folders = Files.walk(pack)) {
                assets = folders.filter(folder -> folder.endsWith("assets/morechickens")).findFirst().orElseThrow();
            }
            String roost = Files.readString(assets.resolve("items/roost_chicken.json"));
            Map<String, String> chickens = new TreeMap<>();
            try (Stream<Path> items = Files.list(assets.resolve("items/chicken"))) {
                for (Path item : items.toList()) {
                    String type = item.getFileName().toString().replace(".json", "");
                    chickens.put(type, Files.readString(item));
                    assertTrue(roost.contains("morechickens:block/roost_chicken/" + type + "\""), type + " is not in the roost of " + pack);
                    for (String file : List.of("models/item/chicken/%s.json", "models/block/roost_chicken/%s.json",
                            "textures/item/chicken/%s.png", "textures/block/chicken/%s.png")) {
                        assertTrue(Files.exists(assets.resolve(file.formatted(type))), file.formatted(type) + " is not in " + pack);
                    }
                }
            }
            if (expected == null) {
                expected = chickens;
            }
            assertEquals(expected, chickens, pack.toString());
        }
    }

    @Test
    void examplePacksKeepTheSlotsOfTheMenus() throws IOException {
        for (Path pack : PACKS) {
            for (String file : List.of("machines/roost.yml", "machines/breeder.yml", "machines/collector.yml")) {
                assertEquals(slots(Path.of("src/main/resources", file)), slots(pack.resolve("plugins/MoreChickens").resolve(file)), pack + ", " + file);
            }
        }
    }

    /** How many times each letter is in the layout of a menu. */
    private static Map<Character, Long> slots(Path file) throws IOException {
        Map<Character, Long> slots = Files.readAllLines(file).stream()
                .filter(line -> line.startsWith("    - \""))
                .flatMap(line -> line.strip().substring(3).chars().mapToObj(letter -> (char) letter))
                .filter(Character::isLetter)
                .collect(Collectors.groupingBy(letter -> letter, TreeMap::new, Collectors.counting()));
        assertFalse(slots.isEmpty(), "no layout in " + file);
        return slots;
    }

    @Test
    void everyChickenHasItsExampleModel() throws IOException {
        Path example = Path.of("examples/bettermodel/plugins");
        Path chickens = example.resolve("MoreChickens/chickens.yml");
        assertEquals(withoutLooks(Path.of("src/main/resources/chickens.yml")), withoutLooks(chickens));

        List<String> models = Pattern.compile("^    model: (\\S+)$", Pattern.MULTILINE).matcher(Files.readString(chickens)).results()
                .map(model -> model.group(1) + ".bbmodel")
                .sorted()
                .toList();
        try (Stream<Path> files = Files.list(example.resolve("BetterModel/models"))) {
            assertEquals(files.map(file -> file.getFileName().toString()).sorted().toList(), models);
        }
    }

    private static List<String> withoutLooks(Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        boolean menu = false;
        for (String line : Files.readAllLines(file)) {
            if (!line.isEmpty() && !line.startsWith(" ")) {
                menu = line.equals("menu:");
            }
            if (!menu && !line.startsWith("  block:") && !line.strip().startsWith("item-model:") && !line.startsWith("    model:")
                    && !line.startsWith("  chicken-model:") && !line.startsWith("  curtain-model:")) {
                lines.add(line);
            }
        }
        return lines;
    }

    private static List<Path> pages() throws IOException {
        try (Stream<Path> docs = Files.list(DOCS)) {
            return Stream.concat(Stream.of(Path.of("README.md")), docs.filter(page -> page.toString().endsWith(".md")))
                    .toList();
        }
    }

    // As GitHub does: lower case, no punctuation, and a dash for each space
    private static List<String> anchors(Path page) throws IOException {
        return TITLE.matcher(Files.readString(page)).results()
                .map(title -> title.group(1).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9 _-]", "").replace(' ', '-'))
                .collect(Collectors.toList());
    }
}
