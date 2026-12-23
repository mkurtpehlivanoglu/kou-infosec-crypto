package g2fm.rules;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import g2fm.math.LogTable;
import g2fm.math.Polynomial;
import g2fm.text.Language;
import g2fm.text.MatrixParser;
import g2fm.text.Notation;
import g2fm.text.PolynomialParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** README koda bağlıdır: yazdığı örnek, ad ya da komut kodda değişirse test kalır (K15). */
class ReadmeTest {

    /** Girdi tablosunun satırı: yazılan metin ve okunan değer. */
    private static final Pattern EXAMPLE = Pattern.compile("^\\| `([^`]+)` \\| `(0x[0-9A-F]+)` \\|", Pattern.MULTILINE);

    /** Sınıf adı, istenirse bir üyesiyle: {@code RabinReport}, {@code MatrixParser.MAX_SIZE}. */
    private static final Pattern CODE_NAME = Pattern.compile("`([A-Z][a-z]\\w*)(?:\\.(\\w+))?`");

    /** Depodaki bir dosyaya bağlantı: {@code [gereksinimler.md](gereksinimler.md)}. */
    private static final Pattern LINK = Pattern.compile("\\[[^\\]]+]\\((?!http)([^)]+)\\)");

    @Test
    void inputExamplesAreReadAsWritten() throws Exception {
        List<MatchResult> examples = EXAMPLE.matcher(readme()).results().toList();

        assertFalse(examples.isEmpty());
        for (MatchResult example : examples) {
            String read = Notation.HEX.format(new PolynomialParser(Language.TURKISH).parse(example.group(1)).value(), 0);
            assertEquals(example.group(2), read, example.group(1));
        }
    }

    @Test
    void codeNamesExist() throws IOException {
        List<MatchResult> names = CODE_NAME.matcher(readme()).results().toList();
        List<String> missing = new ArrayList<>();
        for (MatchResult name : names) {
            String source = sourceOf(name.group(1));
            if (source.isEmpty() || name.group(2) != null && !source.matches("(?s).*\\b" + name.group(2) + "\\b.*")) {
                missing.add(name.group());
            }
        }

        assertFalse(names.isEmpty());
        assertEquals(List.of(), missing);
    }

    @Test
    void requirementsAndCommandsAreWritten() throws IOException {
        String readme = readme();

        assertAll(Stream.of("JDK 21", "gradlew.bat run", "gradlew.bat test", "gradlew.bat appImage")
                .map(text -> () -> assertTrue(readme.contains(text), text)));
    }

    /** README sayıyı da yazar; sabit değişip burası unutulursa test kalır. */
    @Test
    void limitsMatchCode() throws IOException {
        Map<String, Integer> limits = Map.of(
                "Polynomial.MAX_DEGREE", Polynomial.MAX_DEGREE,
                "MatrixParser.MAX_SIZE", MatrixParser.MAX_SIZE,
                "LogTable.MAX_M", LogTable.MAX_M);
        String readme = readme();

        assertAll(limits.entrySet().stream().map(limit -> "| " + limit.getValue() + " | `" + limit.getKey() + "` |")
                .map(row -> () -> assertTrue(readme.contains(row), row)));
    }

    /** Resim de bir bağlantıdır; en az biri uygulamayı gösterir. */
    @Test
    void linkedFilesExist() throws IOException {
        List<String> links = LINK.matcher(readme()).results().map(link -> link.group(1)).toList();

        assertEquals(List.of(), links.stream().filter(link -> !Files.exists(Path.of(link))).toList());
        assertTrue(links.stream().anyMatch(link -> link.endsWith(".png")), links.toString());
    }

    private static String readme() throws IOException {
        return Files.readString(Path.of("README.md"));
    }

    /** Sınıfın kaynak metni; böyle bir sınıf yoksa boş. */
    private static String sourceOf(String className) throws IOException {
        try (Stream<Path> files = Files.walk(Path.of("src"))) {
            List<Path> found = files.filter(file -> file.endsWith(className + ".java")).toList();
            return found.isEmpty() ? "" : Files.readString(found.getFirst());
        }
    }
}
