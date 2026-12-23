package g2fm.text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import g2fm.math.Polynomial;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ModulusParserTest {

    private final ModulusParser parser = new ModulusParser(Language.TURKISH);

    @ParameterizedTest
    @ValueSource(strings = {"0", "1", "x^0", "0x1"})
    void constantsAreRejected(String input) {
        assertEquals("Sabit polinom kullanılamaz; f(x) en az birinci dereceden olmalı.",
                assertThrows(InputException.class, () -> parser.parse(input)).getMessage());
    }

    /** İndirgenebilirlik burada denetlenmez: Rabin ekranı indirgenebilir polinomları da kabul eder. */
    @Test
    void reduciblePolynomialIsRead() throws InputException {
        assertEquals(new Polynomial(0x11), parser.parse("x^4+1").value());
    }

    @Test
    void noteIsKept() throws InputException {
        Parsed<Polynomial> parsed = parser.parse("11");

        assertEquals(new Polynomial(0xB), parsed.value());
        assertTrue(parsed.note().isPresent());
    }
}
