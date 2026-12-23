package g2fm.text;

import java.util.Locale;

/** Üst ve alt simge rakamları: x⁶², C₂₁. */
public final class Digits {

    /** i. karakter, i rakamının üst simgesidir. Unicode'da ¹, ² ve ³ ötekilerden ayrı yerde durduğu için liste elle yazılır. */
    static final String SUPERSCRIPTS = "⁰¹²³⁴⁵⁶⁷⁸⁹";
    private static final String SUBSCRIPTS = "₀₁₂₃₄₅₆₇₈₉";

    private Digits() {
    }

    /** @throws IllegalArgumentException n negatifse */
    public static String superscript(long n) {
        if (n < 0) {
            throw new IllegalArgumentException("Üs negatif olamaz: " + n);
        }
        return write(n, SUPERSCRIPTS);
    }

    /**
     * Matris hücresinin indisi, 1 tabanlı: ₂₁. C₁₁₁ iki türlü okunabileceği için iki basamaklı indiste araya virgül girer.
     *
     * @throws IllegalArgumentException satır ya da sütun 1'den küçükse
     */
    public static String index(int row, int column) {
        if (row < 1 || column < 1) {
            throw new IllegalArgumentException("İndisler 1'den başlar: " + row + ", " + column);
        }
        String separator = row > 9 || column > 9 ? "," : "";
        return write(row, SUBSCRIPTS) + separator + write(column, SUBSCRIPTS);
    }

    /** Üst simge rakamlarını normal rakama çevirir; öteki karakterlere dokunmaz. */
    static String fromSuperscript(String text) {
        StringBuilder plain = new StringBuilder();
        for (char c : text.toCharArray()) {
            int digit = SUPERSCRIPTS.indexOf(c);
            plain.append(digit < 0 ? String.valueOf(c) : String.valueOf(digit));
        }
        return plain.toString();
    }

    /**
     * Cümle içindeki adet: Türkçede 65.536, İngilizcede 65,536. Kutuya yazılabilecek sayılar böyle yazılmaz; kutu ayraçlı sayıyı kabul
     * etmez.
     */
    static String count(long n, Language language) {
        return String.format(Locale.ROOT, "%,d", n).replace(',', language.thousandsSeparator());
    }

    private static String write(long n, String digits) {
        StringBuilder text = new StringBuilder();
        for (char digit : Long.toString(n).toCharArray()) {
            text.append(digits.charAt(digit - '0'));
        }
        return text.toString();
    }
}
