package g2fm.text;

import static org.junit.jupiter.api.Assertions.assertEquals;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FieldTextTest {

    private static final GaloisField FIELD = new GaloisField(new Polynomial(0x13));

    @Test
    void describesFieldInFullAndInShort() {
        assertEquals("GF(2⁴)", FieldText.name(FIELD));
        assertEquals("f(x) = x⁴ + x + 1", FieldText.modulus(FIELD));
    }

    /** Birinci dereceden f için x de indirgenir; f = x iken sıfıra denktir. */
    @ParameterizedTest
    @CsvSource({"0x13, x⁴ ≡ x + 1 (mod f)", "0x3, x ≡ 1 (mod f)", "0x2, x ≡ 0 (mod f)"})
    void ruleRewritesHighestPower(long modulus, String expected) {
        assertEquals(expected, FieldText.rule(new GaloisField(new Polynomial(modulus))));
    }

    @Test
    void rejectionEndsWithActiveField() {
        assertEquals("x⁴ + 1 indirgenebilir; cisim kurmaz. Etkin cisim değişmedi: GF(2⁴).",
                FieldText.rejection("x⁴ + 1 indirgenebilir; cisim kurmaz.", FIELD, Language.TURKISH));
    }
}
