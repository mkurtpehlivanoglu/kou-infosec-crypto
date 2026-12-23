package g2fm.text;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** İki dilli metinlerin derleyicinin göremediği kuralları: iki şablon aynı değerleri kullanır ve hiçbir metin çevrilmeden kalmaz. */
class BilingualTest {

    private static final Pattern PLACEHOLDER = Pattern.compile("%(\\d+)\\$s");
    /** Numarasız yer tutucu ya da tek başına {@code %}: değerler iki dilde başka sırayla gelirdi. */
    private static final Pattern OTHER_PERCENT = Pattern.compile("%(?!\\d+\\$s)");
    private static final Pattern TURKISH_LETTER = Pattern.compile("[çğıöşüÇĞİÖŞÜ]");
    /** İki dilde aynı yazılan adlar. Başka bir metin iki dilde aynıysa çevrilmesi unutulmuştur. */
    private static final Set<Bilingual> SAME_IN_BOTH = Set.of(Caption.HEX_COLUMN);

    static Stream<Bilingual> texts() {
        return Stream.of(Caption.values(), InputMessage.values(), Explanation.values(), RabinExplanation.values())
                .flatMap(Stream::of);
    }

    @ParameterizedTest
    @MethodSource("texts")
    void bothLanguagesUseTheSameValues(Bilingual text) {
        Set<Integer> turkish = placeholders(text.turkish());

        assertAll(
                () -> assertEquals(turkish, placeholders(text.english()), "İngilizce şablon başka değerler kullanıyor"),
                () -> assertEquals(IntStream.rangeClosed(1, turkish.size()).boxed().toList(), List.copyOf(turkish),
                        "yer tutucular 1'den başlayıp boşluksuz sıralanmalı"),
                () -> assertFalse(OTHER_PERCENT.matcher(text.turkish()).find(), text.turkish()),
                () -> assertFalse(OTHER_PERCENT.matcher(text.english()).find(), text.english()));
    }

    @ParameterizedTest
    @MethodSource("texts")
    void everyTextIsTranslated(Bilingual text) {
        assertAll(
                () -> assertFalse(TURKISH_LETTER.matcher(text.english()).find(), "İngilizce metinde Türkçe harf: " + text.english()),
                () -> assertTrue(SAME_IN_BOTH.contains(text) || !text.turkish().equals(text.english()),
                        "iki dilde aynı: " + text.english()),
                () -> assertEquals(text.turkish().strip(), text.turkish(), "baştaki ya da sondaki boşluk"),
                () -> assertEquals(text.english().strip(), text.english(), "baştaki ya da sondaki boşluk"),
                () -> assertFalse(text.english().contains("  "), "çift boşluk: " + text.english()));
    }

    /** Cümle olan metin iki dilde de noktayla biter ya da ikisinde de bitmez; biri unutulursa yanındaki cümleye yapışır. */
    @ParameterizedTest
    @MethodSource("texts")
    void sentencesEndAlikeInBothLanguages(Bilingual text) {
        assertEquals(text.turkish().endsWith("."), text.english().endsWith("."), text.english());
    }

    @Test
    void valuesGoWhereTheirLanguagePutsThem() {
        assertEquals("x⁴ + x (0x12) bu cismin elemanı değil: derecesi 4, en çok 3 olabilir.",
                InputMessage.NOT_IN_FIELD.in(Language.TURKISH, "x⁴ + x (0x12)", 4, 3));
        assertEquals("x⁴ + x (0x12) is not an element of this field: its degree is 4, but the degree can be at most 3.",
                InputMessage.NOT_IN_FIELD.in(Language.ENGLISH, "x⁴ + x (0x12)", 4, 3));
    }

    /** Yerel ayar Türkçe olsa da biçimleme değeri değiştirmez (testler Türkçe yerel ayarla koşar). */
    @Test
    void formattingDoesNotDependOnLocale() {
        assertEquals("Order 1234567: every nonzero element appears, so x is a primitive element.",
                Explanation.PRIMITIVE.in(Language.ENGLISH, 1234567));
    }

    private static Set<Integer> placeholders(String template) {
        Set<Integer> found = new TreeSet<>();
        Matcher matcher = PLACEHOLDER.matcher(template);
        while (matcher.find()) {
            found.add(Integer.parseInt(matcher.group(1)));
        }
        return found;
    }
}
