package g2fm.text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import g2fm.math.Polynomial;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

/** gereksinimler.md 4.1: tablonun her hücresi bir durumdur, iletiler birebirdir. */
class PolynomialParserTest {

    private static final String EXAMPLES =
            "Polinom (x^3+x+1), onaltılık (0xB), ikilik (0b1011) ya da onluk (11) yaz.";

    private final PolynomialParser parser = new PolynomialParser(Language.TURKISH);

    static Stream<Arguments> acceptedWithoutNote() {
        return Stream.of(
                values(0x13, "x^4+x+1", "x⁴+x+1", " x^4 + x + 1 ", "X^4+X+1", "1+x+x^4"),
                values(0x13, "0x13", "0X13", "0b10011", "0B10011", "19"),
                values(0x13, "\tx^4 + x+ 1\r\n", "\uFEFFx^4+x+1", "x^4\u200B + x + 1\u2060"),
                values(0x57, "\u200E0x57", "0x57\u200F", "\u00AD0x57", "\u202A0x57\u202C"),
                values(0, "0", "0+0", "0x0", "0b0"),
                values(1, "1", "x^0", "x⁰"),
                values(2, "x", "x^1", "x+0"),
                values(7, "007"),
                values(0xAB, "0xab", "0xAB"),
                values(0x4000000000000000L, "x^62", "x⁶²"),
                values(0x7FFFFFFFFFFFFFFFL, "0x7FFFFFFFFFFFFFFF", "9223372036854775807"),
                values(0x800000, "x²³")).flatMap(s -> s);
    }

    private static Stream<Arguments> values(long expected, String... inputs) {
        return Stream.of(inputs).map(input -> arguments(input, expected));
    }

    @ParameterizedTest
    @MethodSource("acceptedWithoutNote")
    void readsValue(String input, long expected) throws InputException {
        assertEquals(new Parsed<>(new Polynomial(expected), Optional.empty()), parser.parse(input));
    }

    /** Ön eksiz 0 ve 1 dizisi ikilik sanılabilir; onluk okunduğu her zaman söylenir. */
    @ParameterizedTest
    @ValueSource(strings = {"1011", "10", "00", " 11 "})
    void binaryLookingDecimalGetsNote(String input) throws InputException {
        String digits = input.strip();
        String note = "\"" + digits + "\" onluk sayı olarak okundu. İkilik için 0b" + digits + " yaz.";

        assertEquals(new Parsed<>(new Polynomial(Long.parseLong(digits)), Optional.of(note)), parser.parse(input));
    }

    static Stream<Arguments> rejected() {
        return Stream.of(
                errors("Girdi boş. " + EXAMPLES, "", "   ", "\t \n"),
                quoted("\"%s\" içinde boşluk var. Boşluk yalnızca + işaretinin çevresinde olabilir.",
                        "1 2", "x^1 0", "x ^2", "0x1 3"),
                quoted("\"%s\" içinde eksi işareti var. Elemanlar negatif olmaz; GF(2) üzerinde çıkarma yerine + yazılır.",
                        "0x-5", "-5", "x^2-1", "x^2 - 1", "−3", "–3", "—3", "\u20113"),
                quoted("\"%s\" okunamadı: üs negatif olamaz. Üs 0 ile " + Polynomial.MAX_DEGREE + " arasında olmalı.", "x^-1", "x^ −1", "x^4+x^–2"),
                quoted("\"%s\" okunamadı: eşittir işareti ve parantez yazılmaz. Yalnızca değeri yaz, örneğin x^3+x+1 ya da 0xB.",
                        "f(x) = x^4 + x + 1", "x⁴ + x + 1 (0x13)", "x^{4}", "[1]", "x=2", "x^(-1)"),
                quoted("\"%s\" okunamadı: 0x ön ekinden sonra en az bir basamak olmalı; yalnızca 0-9 ve A-F kullanılır.",
                        "0x", "0xG1"),
                quoted("\"%s\" okunamadı: 0x ve 0b ile yazılan sayı + ile toplanmaz. Ya bir polinom (x^3+x+1) ya da tek bir sayı "
                        + "(0xB) yaz.", "0x+5", "0x1+1", "0x1 + x", "x+0x1", "0b1+x", "x+0B1"),
                quoted("\"%s\" okunamadı: 0b ön ekinden sonra en az bir basamak olmalı; yalnızca 0 ve 1 kullanılır.",
                        "0b", "0b12"),
                quoted("\"%s\" içinde eksik terim var. Her + işaretinin iki yanında bir terim olmalı.",
                        "+x", "x+", "x++1", "+"),
                quoted("\"%s\" geçersiz terim. Terimler 0, 1, x ya da x^k biçiminde olmalı.",
                        "2x", "x2", "x^", "x²3", "x^²"),
                errors("\"x*x\" geçersiz terim. Terimler 0, 1, x ya da x^k biçiminde olmalı.", "x*x+1"),
                notATerm("5", "5+3"),
                notATerm("2", "1 + 2"),
                notATerm("10", "x+10"),
                errors("\"1 2\" içinde boşluk var. Boşluk yalnızca + işaretinin çevresinde olabilir.", "1\u200B2", "1\u200E2", "1   2", "1\t\n2"),
                quoted("\"%s\" üssü çok büyük. Üs en çok 62 olabilir.", "x^63", "x⁶³", "x^99999999999"),
                repeated("x", "x+x"),
                repeated("x", "x^1+x"),
                repeated("x^1", "x+x^1"),
                repeated("1", "1+1"),
                repeated("x^0", "1+x^0"),
                quoted("\"%s\" okunamadı. " + EXAMPLES, "zz", "3.5", "1,2", "²", "٣", "F0000000000000000", "800000000000000A"),
                bareHex("0xF", "F", "f"),
                bareHex("0xABC", "abc"),
                bareHex("0x12A", "12a"),
                bareHex("0xAB", "00ab"),
                bareHex("0x7FFFFFFFFFFFFFFF", "7FFFFFFFFFFFFFFF"),
                quoted("\"%s\" çok büyük: derecesi 63, en çok 62 olabilir.", "9223372036854775808", "0x8000000000000000"))
                .flatMap(s -> s);
    }

    private static Stream<Arguments> errors(String message, String... inputs) {
        return Stream.of(inputs).map(input -> arguments(input, message));
    }

    private static Stream<Arguments> quoted(String template, String... inputs) {
        return Stream.of(inputs).map(input -> arguments(input, template.replace("%s", input)));
    }

    /** Onluk 2 tek başına geçerlidir; yalnızca "geçersiz terim" denseydi kullanıcı nedenini anlamazdı. */
    private static Stream<Arguments> notATerm(String term, String input) {
        return errors("\"" + term + "\" bir polinomun terimi olamaz: katsayılar yalnızca 0 ya da 1 olur. Onluk sayı + ile toplanmaz, "
                + "tek başına yazılır.", input);
    }

    /** Ön eki unutulan onaltılık sayının doğrusu ekrandaki yazımla önerilir; 63 bite sığmayan önerilmez (E10a). */
    private static Stream<Arguments> bareHex(String suggested, String... inputs) {
        return quoted("\"%s\" okunamadı. Onaltılık için " + suggested + " yaz.", inputs);
    }

    private static Stream<Arguments> repeated(String term, String input) {
        return errors("\"" + term + "\" terimi ikinci kez geçiyor. GF(2) üzerinde iki eş terim birbirini götürür; "
                + "ikisini de sil ya da yanlış yazılan üssü düzelt.", input);
    }

    @ParameterizedTest
    @MethodSource("rejected")
    void explainsWhyInputIsRejected(String input, String message) {
        assertEquals(message, assertThrows(InputException.class, () -> parser.parse(input)).getMessage());
    }

    /** Bir girdide birkaç hata varsa hangisinin yazılacağı gereksinimlerde sabittir: E6, E7, E8, E9. */
    @ParameterizedTest
    @MethodSource("severalErrors")
    void firstRuleInOrderWins(String input, String expectedStart) {
        assertMessageStarts(expectedStart, input);
    }

    static Stream<Arguments> severalErrors() {
        return Stream.of(
                arguments("2x++x^63", "\"2x++x^63\" içinde eksik terim var."),
                arguments("x+x+x^63+2x", "\"2x\" geçersiz terim."),
                arguments("x+x+x^63", "\"x^63\" üssü çok büyük."));
    }

    @Test
    void lengthLimitIsInclusive() throws InputException {
        int limit = PolynomialParser.MAX_LENGTH;

        assertEquals(Polynomial.ONE, parser.parse(" " + "0".repeat(limit - 1) + "1 ").value());

        String tooLong = "0".repeat(limit + 1);
        assertEquals("Girdi çok uzun: " + (limit + 1) + " karakter var, en çok " + limit + " olabilir.",
                assertThrows(InputException.class, () -> parser.parse(tooLong)).getMessage());
    }

    /** 😀 gibi simgeler iki karakterle saklanır; ikisinin arasından kesilseydi ekranda kutu çıkardı. */
    @Test
    void shortQuoteKeepsSymbolsWhole() {
        String kept = "q".repeat(PolynomialParser.MAX_QUOTED - 1);

        assertEquals(kept + "…", PolynomialParser.shorten(kept + "😀q"));
    }

    /** İleti, yapıştırılan metin kadar uzasaydı ekranları pencerenin dışına iterdi. */
    @Test
    void longTextIsQuotedInShort() throws InputException {
        String longest = "q".repeat(PolynomialParser.MAX_QUOTED);

        assertMessageStarts("\"" + longest + "\" okunamadı.", longest);
        assertMessageStarts("\"" + longest + "…\" okunamadı.", longest + "q");

        String zeros = "0".repeat(PolynomialParser.MAX_QUOTED);
        assertEquals("\"" + zeros + "…\" onluk sayı olarak okundu. İkilik için 0b" + zeros + "… yaz.",
                parser.parse(zeros + "11").note().orElseThrow());
    }

    private void assertMessageStarts(String expectedStart, String input) {
        String message = assertThrows(InputException.class, () -> parser.parse(input)).getMessage();

        assertEquals(expectedStart, message.substring(0, expectedStart.length()));
    }

    /** Ekranda yazan her değer kutuya geri yazılabilmelidir (N9). İkilik ekranda ön eksiz ve gruplu durur. */
    @ParameterizedTest
    @EnumSource
    void readsBackWhatNotationWrites(Notation notation) throws InputException {
        Random random = new Random(5);
        for (int i = 0; i < 1000; i++) {
            Polynomial p = new Polynomial(random.nextLong() >>> (1 + random.nextInt(Polynomial.MAX_DEGREE + 1)));
            String written = notation.format(p, 8);
            String input = notation == Notation.BINARY ? "0b" + written.replace(" ", "") : written;

            assertEquals(p, parser.parse(input).value(), input);
        }
    }
}
