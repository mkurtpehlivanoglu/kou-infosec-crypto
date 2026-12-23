package g2fm.text;

import g2fm.math.GaloisField;
import g2fm.math.LogTable;
import g2fm.math.Polynomial;
import g2fm.math.PowersOfX;
import java.util.OptionalInt;

/** Eleman ve kuvvet tablolarının notları ile üs sütununun yazımı. */
public final class ElementsText {

    private ElementsText() {
    }

    /** Eleman tablosunun notu. */
    public static String elements(GaloisField field, Language language) {
        String note = Explanation.ELEMENTS_NOTE.in(language, Digits.count(field.size(), language));
        if (field.m() <= LogTable.MAX_M) {
            return note;
        }
        return note + " " + Explanation.EXPONENT_COLUMN_HIDDEN.in(language, Caption.EXPONENT_COLUMN.in(language), LogTable.MAX_M);
    }

    /** Tablo aralığın yalnızca bir bölümünü gösterirken notun sonuna eklenir. */
    public static String window(int rows, Language language) {
        return Explanation.TABLE_WINDOW.in(language, Digits.count(rows, language));
    }

    /** Kuvvet tablosunun notu: kural, mertebe ve x'in primitif olup olmadığı. */
    public static String powers(GaloisField field, PowersOfX powers, Language language) {
        if (powers.order().isEmpty()) {
            return Explanation.X_IS_ZERO.in(language, FieldText.rule(field));
        }
        String order = Digits.count(powers.order().getAsLong(), language);
        // Yoğun bir polinomun kuralı dar sütunda sekiz satır tutup tabloyu ekrandan iterdi.
        String step = field.m() <= LogTable.MAX_M
                ? Explanation.POWERS_STEP_RULE.in(language, FieldText.rule(field))
                : Explanation.POWERS_STEP.in(language);
        String orderSentence = powers.primitive()
                ? Explanation.PRIMITIVE.in(language, order)
                : Explanation.NOT_PRIMITIVE.in(language, order, Digits.count(field.size() - 1, language));
        return step + " " + orderSentence;
    }

    /** {@code x⁴} */
    public static String power(long exponent) {
        return "x" + Digits.superscript(exponent);
    }

    /** Elemanın x tabanındaki üssü. Sıfır hiçbir kuvvet olamaz; öteki elemanlar x primitif değilse kuvvetler arasında çıkmayabilir. */
    public static String exponent(LogTable logs, Polynomial element, Language language) {
        if (element.isZero()) {
            return "—";
        }
        OptionalInt exponent = logs.exponentOf(element);
        return exponent.isPresent() ? power(exponent.getAsInt()) : Caption.NOT_A_POWER.in(language);
    }
}
