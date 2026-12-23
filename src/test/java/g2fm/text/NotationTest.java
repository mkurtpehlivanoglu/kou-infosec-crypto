package g2fm.text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import g2fm.math.Polynomial;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class NotationTest {

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            0x13               | 8  | HEX        | 0x13
            0xAB               | 8  | HEX        | 0xAB
            0x0                | 8  | HEX        | 0x0
            0x13               | 8  | DECIMAL    | 19
            0x13               | 8  | BINARY     | 0001 0011
            0x13               | 5  | BINARY     | 1 0011
            0x0                | 1  | BINARY     | 0
            0x0                | 0  | BINARY     | 0
            0x13               | 4  | BINARY     | 1 0011
            0x13               | 8  | POLYNOMIAL | x⁴ + x + 1
            0x0                | 8  | POLYNOMIAL | 0
            0x1                | 8  | POLYNOMIAL | 1
            0x4000000020000001 | 62 | POLYNOMIAL | x⁶² + x²⁹ + 1
            """)
    void formatsValue(long bits, int m, Notation notation, String expected) {
        assertEquals(expected, notation.format(new Polynomial(bits), m));
    }

    /** Yeni bir yazım eklenirse bu test onu da kendiliğinden kapsar. */
    @ParameterizedTest
    @EnumSource
    void everyNotationWritesZero(Notation notation) {
        assertFalse(notation.format(Polynomial.ZERO, 4).isBlank());
    }

    /** Üst simgeler klavyeyle yazılamaz; kutuya konan metin düzenlenebilir olmalıdır. */
    @ParameterizedTest
    @CsvSource({"0x13, x^4+x+1", "0x0, 0", "0x1, 1", "0x4000000020000001, x^62+x^29+1"})
    void typedFormUsesOnlyKeyboardCharacters(long bits, String expected) throws InputException {
        Polynomial p = new Polynomial(bits);

        assertEquals(expected, Notation.typed(p));
        assertEquals(p, new PolynomialParser(Language.TURKISH).parse(Notation.typed(p)).value());
    }

    @Test
    void binaryHasOneDigitPerCoefficient() {
        String digits = Notation.BINARY.format(Polynomial.ONE, 62).replace(" ", "");

        assertEquals("0".repeat(61) + "1", digits);
    }

    /** Girdi kutusunun altında: okunan polinom ve onaltılık yazımı. */
    @Test
    void previewShowsPolynomialAndHex() {
        assertEquals("x⁵ + x⁴ + 1   (0x31)", Notation.preview(new Polynomial(0x31)));
        assertEquals("0   (0x0)", Notation.preview(Polynomial.ZERO));
    }
}
