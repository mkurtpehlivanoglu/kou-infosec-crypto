package g2fm.text;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;

/** Çarpım ekranının eşitliği ve açıklaması. */
public final class MultiplicationText {

    private MultiplicationText() {
    }

    /** {@code (x³ + x + 1) · (x² + 1) ≡ 1 (mod f)} ya da {@code 0xB · 0x5 ≡ 0x1 (mod f)} */
    public static String equation(GaloisField field, Notation notation, Polynomial a, Polynomial b, Polynomial product) {
        return factor(field, notation, a) + " · " + factor(field, notation, b) + " ≡ "
                + notation.format(product, field.m()) + " (mod f)";
    }

    /** Toplam parantezsiz yazılsaydı çarpma yalnızca son terime ait görünürdü. */
    private static String factor(GaloisField field, Notation notation, Polynomial a) {
        String text = notation.format(a, field.m());
        return text.contains("+") ? "(" + text + ")" : text;
    }

    /** Kaydır-ve-topla tablosunun okunuşu. Tabloda m satır vardır; m = 1 iken x ile çarpılan satır yoktur. */
    public static String explanation(GaloisField field, Language language) {
        if (field.m() == 1) {
            return Explanation.SHIFT_AND_ADD_SINGLE_ROW.in(language);
        }
        return Explanation.SHIFT_AND_ADD.in(language, field.m(), FieldText.rule(field));
    }

    /** Büyük bit karesinin ipucu balonu: {@code x³ katsayısı: 1}. */
    public static String coefficient(int exponent, boolean bit, Language language) {
        return Explanation.COEFFICIENT.in(language, "x" + Digits.superscript(exponent), bit ? "1" : "0");
    }
}
