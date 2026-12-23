package g2fm.text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;
import org.junit.jupiter.api.Test;

class ElementParserTest {

    private final ElementParser parser = new ElementParser(new GaloisField(new Polynomial(0x13)), Language.TURKISH);

    @Test
    void elementOfFieldIsRead() throws InputException {
        assertEquals(new Polynomial(0xB), parser.parse("x^3+x+1").value());
    }

    @Test
    void valueOutsideFieldIsRejected() {
        assertEquals("x⁴ + x (0x12) bu cismin elemanı değil: derecesi 4, en çok 3 olabilir.", messageFor("x^4+x"));
    }

    /** 62 terimli polinom iletiyi 441 karaktere çıkarıp sonucu ekrandan iterdi. */
    @Test
    void longPolynomialIsWrittenInHex() {
        assertEquals("0x7FFFFFFFFFFFFFFF bu cismin elemanı değil: derecesi 62, en çok 3 olabilir.", messageFor("0x7FFFFFFFFFFFFFFF"));
    }

    /** 1011 yazan büyük olasılıkla ikilik demek istedi; ret iletisi bunu da söyler. */
    @Test
    void rejectionKeepsNote() {
        assertEquals("x⁹ + x⁸ + x⁷ + x⁶ + x⁵ + x⁴ + x + 1 (0x3F3) bu cismin elemanı değil: derecesi 9, en çok 3 olabilir. "
                + "\"1011\" onluk sayı olarak okundu. İkilik için 0b1011 yaz.", messageFor("1011"));
    }

    private String messageFor(String input) {
        return assertThrows(InputException.class, () -> parser.parse(input)).getMessage();
    }
}
