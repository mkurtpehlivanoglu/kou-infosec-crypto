package g2fm.text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FieldFactoryTest {

    @ParameterizedTest
    @CsvSource({"4, 0x13", "1, 0x2", "1, 0x3", "3, 0xB", "62, 0x4000000020000001"})
    void degreeOfIrreduciblePolynomialBecomesM(int m, long modulus) throws InputException {
        GaloisField field = FieldFactory.create(new Polynomial(modulus), Language.TURKISH);

        assertEquals(new Polynomial(modulus), field.modulus());
        assertEquals(m, field.m());
    }

    /** Ekran bu polinomla Rabin açıklamasına bağlantı verir; o yüzden hata polinomu da taşır. */
    @Test
    void reduciblePolynomialIsReportedWithItself() {
        Polynomial f = new Polynomial(0x11);

        ReducibleException e = assertThrows(ReducibleException.class, () -> FieldFactory.create(f, Language.TURKISH));

        assertEquals("x⁴ + 1 indirgenebilir; cisim kurmaz.", e.getMessage());
        assertEquals(f, e.polynomial());
    }

    /** Yoğun bir polinom iletide birkaç satır tutar; 40 karakteri geçince hex yazılır. */
    @Test
    void longReduciblePolynomialIsWrittenInHex() {
        assertEquals("x¹⁰ + x + 1 indirgenebilir; cisim kurmaz.", messageFor(0x403));
        assertEquals("0x7FFF indirgenebilir; cisim kurmaz.", messageFor(0x7FFF));
    }

    private static String messageFor(long bits) {
        return assertThrows(ReducibleException.class, () -> FieldFactory.create(new Polynomial(bits), Language.TURKISH)).getMessage();
    }
}
