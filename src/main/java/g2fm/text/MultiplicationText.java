package g2fm.text;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;

/** Çarpım ekranının eşitliği ve açıklaması. */
public final class MultiplicationText {

    /** Ekranın başındaki yönerge. */
    public static final String HINT =
            "Elemanı polinom (x^3+x+1), onaltılık yani hex (0xB), ikilik (0b1011) ya da onluk (11) olarak yaz.";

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
    public static String explanation(GaloisField field) {
        if (field.m() == 1) {
            return "Tablo tek satırdır: b'nin biti 1 ise a eklenir, 0 ise atlanır. İndirgeme gerekmez.";
        }
        return "İlk satır a, sonraki her satır öncekinin x katıdır; derece " + field.m() + " olunca " + FieldText.rule(field)
                + " kuralıyla indirgenir. b'nin biti 1 olan satırlar XOR ile toplanır.";
    }
}
