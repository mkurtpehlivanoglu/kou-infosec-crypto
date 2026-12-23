package g2fm.text;

/**
 * Ekranların yönergeleri, tablo notları ve sonuç açıklamaları (gereksinimler 3.2–3.4). Değerleri {@link ElementsText},
 * {@link MultiplicationText}, {@link MatrixText} ve {@link FieldText} yerleştirir; sabit yönergeleri arayüz doğrudan okur.
 */
public enum Explanation implements Bilingual {

    /** Girdi geçersizken sonucun yerinde durur (F10). */
    EMPTY_RESULT("Sonuç burada görünecek.",
            "The result will appear here."),
    EMPTY_RESULT_HINT("Girdiler geçerli olunca kendiliğinden hesaplanır.",
            "It is computed automatically once the inputs are valid."),
    /** Yakalanmayan bir hatanın penceresinde, hatanın kendi iletisinin üstünde durur. */
    UNEXPECTED_ERROR("Beklenmeyen bir hata oldu. Bu, girdinden değil programdan kaynaklanıyor.",
            "An unexpected error occurred. It was caused by the program, not by your input."),

    // Elemanlar ekranı (F6–F9)
    /** {@code %1$s}: cismin eleman sayısı. */
    ELEMENTS_NOTE("%1$s eleman. Bitlerde en soldaki basamak en yüksek derecenin katsayısıdır.",
            "%1$s elements. The leftmost bit is the coefficient of the highest-degree term."),
    /** {@code %1$s}: üs sütununun adı, {@code %2$s}: sütunun gösterildiği en büyük m. */
    EXPONENT_COLUMN_HIDDEN("%1$s sütunu yalnızca m ≤ %2$s iken gösterilir: üsler bir tablodan okunur, tablo da cisimdeki eleman sayısı "
            + "kadar yer tutar.",
            "The %1$s column is shown only when m ≤ %2$s: exponents are read from a table that has one entry for each element "
                    + "of the field."),
    /** {@code %1$s}: tabloda aynı anda duran satır sayısı. */
    TABLE_WINDOW("Tabloda aynı anda %1$s satır durur.",
            "The table holds %1$s rows at a time."),
    /** {@code %1$s}: {@code x⁴ ≡ x + 1 (mod f)} kuralı. */
    POWERS_STEP_RULE("Satırdan satıra x ile çarpılır; %1$s.",
            "Each row is the previous row multiplied by x; %1$s."),
    POWERS_STEP("Satırdan satıra x ile çarpılır (mod f).",
            "Each row is the previous row multiplied by x (mod f)."),
    /** {@code %1$s}: mertebe. */
    PRIMITIVE("Mertebe %1$s: sıfır dışındaki her eleman çıkar, x primitiftir.",
            "Order %1$s: every nonzero element appears, so x is a primitive element."),
    /** {@code %1$s}: mertebe, {@code %2$s}: sıfır dışındaki eleman sayısı. */
    NOT_PRIMITIVE("Mertebe %1$s: sıfır dışındaki %2$s elemandan yalnızca %1$s tanesi çıkar, x primitif değildir.",
            "Order %1$s: only %1$s of the %2$s nonzero elements appear, so x is not a primitive element."),
    /** f(x) = x; {@code %1$s}: {@code x ≡ 0 (mod f)} kuralı. */
    X_IS_ZERO("Bu cisimde %1$s, yani x sıfır elemanıdır. Sıfırın kuvvetleri 1 değerine dönmez: x'in mertebesi yoktur, x primitif "
            + "değildir.",
            "In this field, %1$s, so x is the zero element. The powers of zero never return to 1: x has no multiplicative order "
                    + "and is not a primitive element."),

    // Çarpım ekranı (F10)
    MULTIPLICATION_HINT("Elemanı polinom (x^3+x+1), onaltılık yani hex (0xB), ikilik (0b1011) ya da onluk (11) olarak yaz.",
            "Enter each element as a polynomial (x^3+x+1), in hexadecimal (0xB), in binary (0b1011), or in decimal (11)."),
    /** {@code %1$s}: m, {@code %2$s}: indirgeme kuralı. */
    SHIFT_AND_ADD("İlk satır a, sonraki her satır öncekinin x katıdır; derece %1$s olunca %2$s kuralıyla indirgenir. b'nin biti 1 olan "
            + "satırlar XOR ile toplanır.",
            "The first row is a, and each subsequent row is the previous row multiplied by x; when the degree reaches %1$s, "
                    + "the row is reduced using %2$s. The rows where the bit of b is 1 are added with XOR."),
    SHIFT_AND_ADD_SINGLE_ROW("Tablo tek satırdır: b'nin biti 1 ise a eklenir, 0 ise atlanır. İndirgeme gerekmez.",
            "The table has a single row: a is added if the bit of b is 1 and skipped if it is 0. No reduction is needed."),
    /** Büyük bit karesinin ipucu balonu; {@code %1$s}: xⁱ, {@code %2$s}: bit. */
    COEFFICIENT("%1$s katsayısı: %2$s",
            "coefficient of %1$s: %2$s"),

    // Matris ekranı (F11–F14)
    MATRIX_HINT("Satırları alt alta yaz ya da ; ile ayır; elemanların arasına boşluk ya da virgül koy. Toplama XOR, çarpma mod f "
            + "yapılır.",
            "Enter each row on a new line or separate the rows with ;. Separate the entries with spaces or commas. Addition is "
                    + "XOR, and multiplication is performed mod f."),
    /** {@code %1$s}: hücrenin adı, {@code %2$s}: satır, {@code %3$s}: sütun; ikisi de 1'den başlar. */
    CELL_TITLE("%1$s = %2$s. satır · %3$s. sütun",
            "%1$s = row %2$s · column %3$s"),
    /** Ekran okuyucunun söylediği; {@code %3$s}: hücredeki değer. */
    SPOKEN_CELL("%1$s. satır, %2$s. sütun: %3$s",
            "Row %1$s, column %2$s: %3$s");

    private final String turkish;
    private final String english;

    Explanation(String turkish, String english) {
        this.turkish = turkish;
        this.english = english;
    }

    @Override
    public String turkish() {
        return turkish;
    }

    @Override
    public String english() {
        return english;
    }
}
