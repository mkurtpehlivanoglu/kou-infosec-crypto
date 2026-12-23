package g2fm.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Derleyicinin göremediği proje kuralları: katman yönü ve metinlerin dili. */
class SourceRulesTest {

    private static final Path MAIN = Path.of("src", "main");
    private static final Path PACKAGES = MAIN.resolve(Path.of("java", "g2fm"));
    private static final Path README = Path.of("README.md");

    /** Yön: ui → text → math. Alt katman üsttekinin adını bile bilmez. */
    @Test
    void layersPointInward() {
        List<String> found = new ArrayList<>();
        found.addAll(matches(filesUnder(PACKAGES.resolve("math")), "\\b(javafx\\.|g2fm\\.(text|ui)\\b)"));
        found.addAll(matches(filesUnder(PACKAGES.resolve("text")), "\\b(javafx\\.|g2fm\\.ui\\b)"));

        assertEquals(List.of(), found);
    }

    @Test
    void noSwing() {
        assertEquals(List.of(), matches(filesUnder(MAIN), "\\bjavax?\\.(swing|awt)\\b"));
    }

    /**
     * Değişken bir değerin son sesi bilinmez, doğru ek seçilemez: "62'ye" ama "63'e". Şablondaki yer tutucu numaralı da olabilir:
     * {@code %1$s'ye}.
     */
    @Test
    void noSuffixAfterVariable() {
        assertEquals(List.of(), matches(filesUnder(MAIN), "\"['’]\\p{L}|%(\\d+\\$)?[sd]['’]\\p{L}"));
    }

    /** "sonucu" ve "sonuca" doğru yazımdır (ç yumuşar); bu yüzden "sonuc" yalnızca u ya da a gelmiyorsa hatadır. */
    @Test
    void noAsciiTurkish() {
        List<Path> files = new ArrayList<>(filesUnder(MAIN));
        if (Files.exists(README)) {
            files.add(README);
        }
        String words = "icin|degil|carpim|carpan|sonuc(?![ua])|satir|sutun|gecersiz|gore|yalnizca|deger|buyuk|kucuk";

        assertEquals(List.of(), matches(files, "(?i)(?<!\\p{L})(" + words + ")\\p{L}*"));
    }

    /** Cümleler {@code text} paketindedir; arayüz yalnızca başlık ve düğme adı yazar. Yorumlar aranmaz. */
    @Test
    void interfaceWritesNoSentences() {
        assertEquals(List.of(), matches(filesUnder(PACKAGES.resolve("ui")),
                "^(?!\\s*(\\*|/\\*|//)).*\"[^\"]*[\\p{L}\\d)]\\.( [^\"]*)?\""));
    }

    /** Nesneleri {@code App} kurar; kurduğu sınıflar onu tanısaydı bağımlılık halka olurdu. */
    @Test
    void nothingDependsOnApp() {
        List<Path> files = filesUnder(PACKAGES).stream().filter(file -> !file.endsWith("App.java")).toList();

        assertEquals(List.of(), matches(files, "^(?!\\s*(\\*|/\\*|//)).*\\bApp\\b"));
    }

    /** Hesap katmanı kendisini kimin kullandığını bilmez; yorumları da öyle. */
    @Test
    void mathDoesNotMentionScreens() {
        assertEquals(List.of(), matches(filesUnder(PACKAGES.resolve("math")), "(?iu)(?<!\\p{L})(ekran|arayüz)\\p{L}*"));
    }

    /** Tarama yanlış klasöre bakarsa bütün kurallar boşuna yeşil kalır. */
    @Test
    void scanSeesTheSources() {
        assertFalse(filesUnder(PACKAGES).isEmpty());
    }

    private static List<Path> filesUnder(Path folder) {
        if (!Files.exists(folder)) {
            return List.of();
        }
        try (Stream<Path> paths = Files.walk(folder)) {
            // Resim metin değildir. Öteki her dosya okunur ki yeni bir metin türü denetimden kaçmasın.
            return paths.filter(file -> Files.isRegularFile(file) && !file.toString().endsWith(".png")).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Desene uyan her yer, "dosya:satır: metin" biçiminde. */
    private static List<String> matches(List<Path> files, String regex) {
        Pattern pattern = Pattern.compile(regex);
        List<String> found = new ArrayList<>();
        for (Path file : files) {
            List<String> lines = read(file);
            for (int i = 0; i < lines.size(); i++) {
                Matcher matcher = pattern.matcher(lines.get(i));
                if (matcher.find()) {
                    found.add(file + ":" + (i + 1) + ": " + matcher.group());
                }
            }
        }
        return found;
    }

    private static List<String> read(Path file) {
        try {
            return Files.readAllLines(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
