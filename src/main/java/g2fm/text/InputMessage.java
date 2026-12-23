package g2fm.text;

/**
 * Girdi kutularının iletileri: hatalar ve notlar (gereksinimler 4.1–4.3). Parantezdeki kod gereksinimlerdeki tablonun satırıdır.
 * Girdiden alınan metin {@code %1$s} yerine tırnaklı ve kısaltılmış olarak konur.
 */
public enum InputMessage implements Bilingual {

    /** E1 ve E10'un sonundaki yönerge. */
    EXAMPLES("Polinom (x^3+x+1), onaltılık (0xB), ikilik (0b1011) ya da onluk (11) yaz.",
            "Enter a polynomial (x^3+x+1), a hexadecimal number (0xB), a binary number (0b1011), or a decimal number (11)."),
    /** E1; {@code %1$s}: {@link #EXAMPLES}. */
    EMPTY("Girdi boş. %1$s",
            "The input is empty. %1$s"),
    /** E2 */
    SPACE("%1$s içinde boşluk var. Boşluk yalnızca + işaretinin çevresinde olabilir.",
            "%1$s contains a space. Spaces are allowed only around the + sign."),
    /** E2a */
    SURROUNDINGS("%1$s okunamadı: eşittir işareti ve parantez yazılmaz. Yalnızca değeri yaz, örneğin x^3+x+1 ya da 0xB.",
            "%1$s could not be read: equals signs and brackets are not allowed. Enter only the value, for example, x^3+x+1 or 0xB."),
    /** E3 */
    MINUS("%1$s içinde eksi işareti var. Elemanlar negatif olmaz; GF(2) üzerinde çıkarma yerine + yazılır.",
            "%1$s contains a minus sign. Field elements cannot be negative; over GF(2), subtraction is written as +."),
    /** E3a; {@code %2$s}: en büyük üs. */
    NEGATIVE_EXPONENT("%1$s okunamadı: üs negatif olamaz. Üs 0 ile %2$s arasında olmalı.",
            "%1$s could not be read: an exponent cannot be negative. The exponent must be in the range 0 to %2$s."),
    /** E4 ve E5; {@code %2$s}: ön ek, {@code %3$s}: {@link #HEX_DIGITS} ya da {@link #BINARY_DIGITS}. */
    PREFIX_DIGITS("%1$s okunamadı: %2$s ön ekinden sonra en az bir basamak olmalı; yalnızca %3$s kullanılır.",
            "%1$s could not be read: the prefix %2$s must be followed by at least one digit, and only %3$s may be used."),
    HEX_DIGITS("0-9 ve A-F",
            "0–9 and A–F"),
    BINARY_DIGITS("0 ve 1",
            "0 and 1"),
    /** E4a */
    PREFIXED_SUM("%1$s okunamadı: 0x ve 0b ile yazılan sayı + ile toplanmaz. Ya bir polinom (x^3+x+1) ya da tek bir sayı (0xB) yaz.",
            "%1$s could not be read: a number written with 0x or 0b cannot be combined with +. "
                    + "Enter either a polynomial (x^3+x+1) or a single number (0xB)."),
    /** E6 */
    MISSING_TERM("%1$s içinde eksik terim var. Her + işaretinin iki yanında bir terim olmalı.",
            "%1$s has a missing term. Each + sign must have a term on both sides."),
    /** E7 */
    INVALID_TERM("%1$s geçersiz terim. Terimler 0, 1, x ya da x^k biçiminde olmalı.",
            "%1$s is not a valid term. Terms must have the form 0, 1, x, or x^k."),
    /** E7a */
    DECIMAL_TERM("%1$s bir polinomun terimi olamaz: katsayılar yalnızca 0 ya da 1 olur. Onluk sayı + ile toplanmaz, tek başına yazılır.",
            "%1$s cannot be a term of a polynomial: coefficients can only be 0 or 1. "
                    + "A decimal number cannot be combined with +; it must be written on its own."),
    /** E8; {@code %2$s}: en büyük üs. */
    EXPONENT_TOO_LARGE("%1$s üssü çok büyük. Üs en çok %2$s olabilir.",
            "The exponent of %1$s is too large. The exponent can be at most %2$s."),
    /** E9 */
    REPEATED_TERM("%1$s terimi ikinci kez geçiyor. GF(2) üzerinde iki eş terim birbirini götürür; ikisini de sil ya da yanlış yazılan "
            + "üssü düzelt.",
            "The term %1$s appears twice. Over GF(2), two equal terms cancel each other out; delete both or correct the mistyped "
                    + "exponent."),
    /** E10 ve E10a; {@code %2$s}: {@link #EXAMPLES} ya da {@link #BARE_HEX}. */
    UNREADABLE("%1$s okunamadı. %2$s",
            "%1$s could not be read. %2$s"),
    /** E10a: ön eki unutulan onaltılık sayının doğrusu; {@code %1$s}: ekrandaki hex yazımı. */
    BARE_HEX("Onaltılık için %1$s yaz.",
            "For hexadecimal, enter %1$s."),
    /** E11; {@code %2$s}: değerin derecesi, {@code %3$s}: en büyük derece. */
    VALUE_TOO_LARGE("%1$s çok büyük: derecesi %2$s, en çok %3$s olabilir.",
            "%1$s is too large: its degree is %2$s, but the degree can be at most %3$s."),
    /** E12; {@code %1$s}: polinom, gerekiyorsa yanında hex. */
    NOT_IN_FIELD("%1$s bu cismin elemanı değil: derecesi %2$s, en çok %3$s olabilir.",
            "%1$s is not an element of this field: its degree is %2$s, but the degree can be at most %3$s."),
    /** E13 */
    CONSTANT_MODULUS("Sabit polinom kullanılamaz; f(x) en az birinci dereceden olmalı.",
            "A constant polynomial cannot be used; f(x) must have degree at least 1."),
    /** E14; {@code %1$s}: metnin uzunluğu, {@code %2$s}: sınır. */
    TOO_LONG("Girdi çok uzun: %1$s karakter var, en çok %2$s olabilir.",
            "The input is too long: it has %1$s characters, but at most %2$s are allowed."),
    /** N; {@code %2$s}: kısaltılmış rakamlar. */
    DECIMAL_NOTE("%1$s onluk sayı olarak okundu. İkilik için 0b%2$s yaz.",
            "%1$s was read as a decimal number. For binary, enter 0b%2$s."),

    /** "Git" kutusu (4.3); {@code %1$s}: {@link #EXPONENT} gibi bir özne, {@code %2$s}: üst sınır. */
    INTEGER_RANGE("%1$s, 0 ile %2$s arasında bir tam sayı olmalı.",
            "%1$s must be an integer in the range 0 to %2$s."),
    /** Kuvvet tablosunun "Git" kutusunda iletinin öznesi. */
    EXPONENT("Üs",
            "The exponent"),

    /** f(x) indirgenebilir (4.3). */
    REDUCIBLE("%1$s indirgenebilir; cisim kurmaz.",
            "%1$s is reducible; it does not define a field."),
    /** Her ret iletisinin sonu (4.3); {@code %1$s}: ret nedeni, {@code %2$s}: etkin cismin adı. */
    REJECTED("%1$s Etkin cisim değişmedi: %2$s.",
            "%1$s The active field remains %2$s."),
    /** F5; {@code %1$s}: cismi kuran düğmenin adı. */
    PENDING("Henüz kurulmadı. \"%1$s\" düğmesine ya da Enter tuşuna bas.",
            "The field has not been constructed yet. Press \"%1$s\" or Enter."),

    /** Matris (4.2); {@code %1$s}: matrisin adı, A ya da B. */
    MATRIX_EMPTY("%1$s matrisi boş. En az bir satır yaz.",
            "Matrix %1$s is empty. Enter at least one row."),
    MATRIX_ROW_EMPTY("%1$s matrisi, %2$s. satır boş.",
            "Row %2$s of matrix %1$s is empty."),
    /** Hücrenin yeri ve hatası; {@code %4$s}: hücrenin iletisi. */
    MATRIX_CELL("%1$s matrisi, %2$s. satır, %3$s. sütun: %4$s",
            "Matrix %1$s, row %2$s, column %3$s: %4$s"),
    MATRIX_CELL_EMPTY("değer yok.",
            "no value."),
    MATRIX_TOO_MANY_ROWS("%1$s matrisi çok büyük: %2$s satır var, en çok %3$s olabilir.",
            "Matrix %1$s is too large: it has %2$s rows, but at most %3$s are allowed."),
    MATRIX_TOO_MANY_COLUMNS("%1$s matrisi çok büyük: %2$s sütun var, en çok %3$s olabilir.",
            "Matrix %1$s is too large: it has %2$s columns, but at most %3$s are allowed."),
    /**
     * Satırlar eşit uzunlukta değil; {@code %2$s}: ilk satırın, {@code %4$s}: {@code %3$s}. satırın eleman sayısı. İngilizcede
     * sayıdan sonra ad gelmez: "1 entries" yazılmasın.
     */
    MATRIX_UNEQUAL_ROWS("%1$s matrisi: 1. satırda %2$s, %3$s. satırda %4$s eleman var; satırlar eşit uzunlukta olmalı.",
            "Matrix %1$s: the number of entries is %2$s in row 1 but %4$s in row %3$s; all rows must have the same length."),
    /** A ile B çarpılamaz; {@code %1$s}, {@code %2$s}: boyutlar, {@code %3$s}: A'nın sütun, {@code %4$s}: B'nin satır sayısı. */
    MATRIX_MISMATCH("Boyutlar uyumsuz: A %1$s, B %2$s. A matrisinin sütun sayısı (%3$s), B matrisinin satır sayısına (%4$s) eşit olmalı.",
            "Incompatible dimensions: A is %1$s, B is %2$s. The number of columns of A (%3$s) must equal the number of rows of B (%4$s)."),
    /** Matristeki N notu; {@code %1$s}: onluk okunan ilk hücre, {@code %2$s}: kısaltılmış rakamlar. */
    MATRIX_DECIMAL_NOTE("%1$s gibi değerler onluk okundu. İkilik için 0b%2$s yaz.",
            "Values such as %1$s were read as decimal numbers. For binary, enter 0b%2$s.");

    private final String turkish;
    private final String english;

    InputMessage(String turkish, String english) {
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
