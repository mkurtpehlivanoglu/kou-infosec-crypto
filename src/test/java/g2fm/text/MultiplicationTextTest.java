package g2fm.text;

import static org.junit.jupiter.api.Assertions.assertEquals;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;
import org.junit.jupiter.api.Test;

class MultiplicationTextTest {

    private static final GaloisField AES = new GaloisField(new Polynomial(0x11B));

    /** İki yan polinom olarak eşit değildir; "=" yazılsaydı yanlış olurdu. */
    @Test
    void equationShowsOperandsAndProduct() {
        assertEquals("(x⁶ + x⁴ + x² + x + 1) · (x⁷ + x + 1) ≡ x⁷ + x⁶ + 1 (mod f)",
                equation(Notation.POLYNOMIAL));
    }

    /** Parantez yalnızca toplam biçimindeki çarpana gerekir. */
    @Test
    void hexEquationNeedsNoParentheses() {
        assertEquals("0x57 · 0x83 ≡ 0xC1 (mod f)", equation(Notation.HEX));
    }

    /** Tek terim toplam değildir: (1) · (x) yazılmaz. */
    @Test
    void singleTermNeedsNoParentheses() {
        assertEquals("1 · (x + 1) ≡ x + 1 (mod f)", MultiplicationText.equation(AES, Notation.POLYNOMIAL, Polynomial.ONE,
                new Polynomial(3), new Polynomial(3)));
        assertEquals("x⁷ · 0 ≡ 0 (mod f)", MultiplicationText.equation(AES, Notation.POLYNOMIAL, new Polynomial(0x80),
                Polynomial.ZERO, Polynomial.ZERO));
    }

    private static String equation(Notation notation) {
        return MultiplicationText.equation(AES, notation, new Polynomial(0x57), new Polynomial(0x83), new Polynomial(0xC1));
    }

    @Test
    void explanationNamesReductionRule() {
        assertEquals("İlk satır a, sonraki her satır öncekinin x katıdır; derece 8 olunca x⁸ ≡ x⁴ + x³ + x + 1 (mod f) kuralıyla "
                + "indirgenir. b'nin biti 1 olan satırlar XOR ile toplanır.", MultiplicationText.explanation(AES, Language.TURKISH));
    }

    /** Tek satırlık tabloda x ile çarpma da indirgeme de yoktur. */
    @Test
    void explanationOfSingleRow() {
        assertEquals("Tablo tek satırdır: b'nin biti 1 ise a eklenir, 0 ise atlanır. İndirgeme gerekmez.",
                MultiplicationText.explanation(new GaloisField(new Polynomial(0b11)), Language.TURKISH));
    }
}
