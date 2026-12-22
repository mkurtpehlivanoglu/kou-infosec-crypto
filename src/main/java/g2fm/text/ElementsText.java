package g2fm.text;

import g2fm.math.GaloisField;
import g2fm.math.LogTable;
import g2fm.math.Polynomial;
import g2fm.math.PowersOfX;
import java.util.OptionalInt;

/** Eleman ve kuvvet tablolarının notları ile üs sütununun yazımı. */
public final class ElementsText {

    /** x tabanında üssü olmayan elemanın üs hücresi. Sütunun en geniş metni budur. */
    public static final String NOT_A_POWER = "kuvvet değil";

    private ElementsText() {
    }

    /** Eleman tablosunun notu. */
    public static String elements(GaloisField field) {
        String note = Digits.count(field.size()) + " eleman. Bitlerde en soldaki basamak en yüksek derecenin katsayısıdır.";
        if (field.m() <= LogTable.MAX_M) {
            return note;
        }
        return note + " Üs sütunu yalnızca m ≤ " + LogTable.MAX_M
                + " iken gösterilir: üsler bir tablodan okunur, tablo da cisimdeki eleman sayısı kadar yer tutar.";
    }

    /** Tablo aralığın yalnızca bir bölümünü gösterirken notun sonuna eklenir. */
    public static String window(int rows) {
        return "Tabloda aynı anda " + Digits.count(rows) + " satır durur.";
    }

    /** Kuvvet tablosunun notu: kural, mertebe ve x'in primitif olup olmadığı. */
    public static String powers(GaloisField field, PowersOfX powers) {
        if (powers.order().isEmpty()) {
            return "Bu cisimde " + FieldText.rule(field) + ", yani x sıfır elemanıdır. Sıfırın kuvvetleri 1 değerine dönmez: "
                    + "x'in mertebesi yoktur, x primitif değildir.";
        }
        long order = powers.order().getAsLong();
        // Yoğun bir polinomun kuralı dar sütunda sekiz satır tutup tabloyu ekrandan iterdi.
        String reduction = field.m() <= LogTable.MAX_M ? "; " + FieldText.rule(field) : " (mod f)";
        return "Satırdan satıra x ile çarpılır" + reduction + ". Mertebe " + Digits.count(order) + ": sıfır dışındaki "
                + (powers.primitive()
                        ? "her eleman çıkar, x primitiftir."
                        : Digits.count(field.size() - 1) + " elemandan yalnızca " + Digits.count(order)
                                + " tanesi çıkar, x primitif değildir.");
    }

    /** {@code x⁴} */
    public static String power(long exponent) {
        return "x" + Digits.superscript(exponent);
    }

    /** Elemanın x tabanındaki üssü. Sıfır hiçbir kuvvet olamaz; öteki elemanlar x primitif değilse kuvvetler arasında çıkmayabilir. */
    public static String exponent(LogTable logs, Polynomial element) {
        if (element.isZero()) {
            return "—";
        }
        OptionalInt exponent = logs.exponentOf(element);
        return exponent.isPresent() ? power(exponent.getAsInt()) : NOT_A_POWER;
    }
}
