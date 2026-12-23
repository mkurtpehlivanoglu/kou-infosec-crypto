package g2fm.text;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;

/** Bir cismi anlatan cümleler. */
public final class FieldText {

    private FieldText() {
    }

    /** Kutudaki cisim henüz onaylanmamışken görünür. Düğmenin adı ondaki yazıdan alınır ki ikisi ayrışmasın. */
    public static String pending(Language language) {
        return InputMessage.PENDING.in(language, Caption.CONSTRUCT_FIELD.in(language));
    }

    /** {@code GF(2⁴)} */
    public static String name(GaloisField field) {
        return "GF(2" + Digits.superscript(field.m()) + ")";
    }

    /** {@code f(x) = x⁴ + x + 1} */
    public static String modulus(GaloisField field) {
        return "f(x) = " + Notation.POLYNOMIAL.format(field.modulus(), field.m());
    }

    /** {@code x⁴ ≡ x + 1 (mod f)}: f(x) ≡ 0 olduğu için en büyük terim, geri kalan terimlere denktir. */
    public static String rule(GaloisField field) {
        Polynomial highest = Polynomial.monomial(field.m());
        return Notation.POLYNOMIAL.format(highest, field.m()) + " ≡ "
                + Notation.POLYNOMIAL.format(field.modulus().plus(highest), field.m()) + " (mod f)";
    }

    /** Ret iletisi. Kullanıcı hangi cisimle hesap yapıldığını bilsin diye etkin cisim her zaman eklenir; f(x) zaten üstte yazar. */
    public static String rejection(String reason, GaloisField active, Language language) {
        return InputMessage.REJECTED.in(language, reason, name(active));
    }
}
