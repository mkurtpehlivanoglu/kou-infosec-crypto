package g2fm.text;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Named.named;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;
import java.util.Random;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** Her ayrıştırıcı ya değer döner ya {@link InputException} atar. Başka hata, kullanıcıya açıklanamayan bir çökme demektir. */
class ParserContractTest {

    /** Dilbilgisinin harfleri. Rastgele Unicode ilk denetimde elenir ve geri kalan kodu hiç sınamazdı. */
    private static final String ALPHABET = "00112345679xxxXbBaF^^+++-;, \t\n⁰¹²³⁶";

    static Stream<Named<Parser<?>>> parsers() {
        GaloisField field = new GaloisField(new Polynomial(0x13));
        return Stream.of(
                named("polinom", new PolynomialParser(Language.TURKISH)),
                named("modül", new ModulusParser(Language.TURKISH)),
                named("eleman", new ElementParser(field, Language.TURKISH)),
                named("tam sayı", new IntegerParser("Üs", 1 << 16, Language.TURKISH)),
                named("matris", new MatrixParser("A", field, Language.TURKISH)));
    }

    @ParameterizedTest
    @MethodSource("parsers")
    void returnsValueOrExplains(Parser<?> parser) {
        Random random = new Random(6);
        int accepted = 0;
        for (int i = 0; i < 10_000; i++) {
            String input = randomText(random);
            try {
                assertNotNull(parser.parse(input).value());
                accepted++;
            } catch (InputException e) {
                assertFalse(e.getMessage().isBlank(), input);
            }
        }
        assertTrue(accepted > 100 && accepted < 9_900, "kabul edilen: " + accepted);
    }

    private static String randomText(Random random) {
        StringBuilder text = new StringBuilder();
        int length = random.nextInt(9);
        for (int i = 0; i < length; i++) {
            text.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return text.toString();
    }
}
