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
    private static final Pattern JAVA_BLOCK = Pattern.compile("```java\\R(.*?)```", Pattern.DOTALL);
    private static final Pattern CLASS_NAME = Pattern.compile("public class (\\w+)");
    private static final Pattern LINK = Pattern.compile("]\\((?!https?:)([^)#]*)(?:#([^)]+))?\\)");
    private static final Pattern TITLE = Pattern.compile("^#+ (.+)$", Pattern.MULTILINE);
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
    void examplePacksOnlyChangeTheBlockOfTheMachines() throws IOException {
        for (String plugin : List.of("nexo", "itemsadder", "craftengine")) {
            for (String machine : List.of("roost", "breeder", "collector")) {
                assertEquals(withoutBlock(Path.of("src/main/resources/machines", machine + ".yml")),
                        withoutBlock(Path.of("examples/item-plugins", plugin, "plugins/MoreChickens/machines", machine + ".yml")));
            }
        }
    }

    private static List<String> withoutBlock(Path machine) throws IOException {
        return Files.readAllLines(machine).stream().filter(line -> !line.startsWith("  block:")).toList();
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
