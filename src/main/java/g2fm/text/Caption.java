package g2fm.text;

/**
 * Arayüzün kısa ve sabit yazıları: sekme, başlık, sütun, düğme, bağlantı ve menü adları. Değer almazlar. İngilizcede yalnızca ilk
 * sözcük büyük harfle başlar (Microsoft Writing Style Guide, "sentence-style capitalization").
 *
 * <p>Dile bağlı olmayan matematik yazıları ({@code a · b}, {@code x^(2^j)}, {@code mod f}, {@code hex}) burada değil, kullanıldıkları
 * yerde durur; çevrilecek bir şeyleri yoktur.
 */
public enum Caption implements Bilingual {

    WINDOW_TITLE("GF(2^m) Sonlu Cisim", "GF(2^m) Finite Field"),
    ERROR_TITLE("Hata", "Error"),
    OK("Tamam", "OK"),

    // Üst şerit
    MODULUS_INPUT("İndirgenemez polinom f(x)", "Irreducible polynomial f(x)"),
    CONSTRUCT_FIELD("Cismi kur", "Construct field"),
    SHOW_WHY("Nedenini göster", "Show why"),

    // Sekmeler
    ELEMENTS_TAB("Elemanlar", "Elements"),
    MULTIPLICATION_TAB("Çarpım", "Multiplication"),
    MATRIX_TAB("Matris çarpımı", "Matrix multiplication"),
    RABIN_TAB("İndirgenemezlik (Rabin)", "Irreducibility (Rabin)"),

    // Elemanlar ekranı
    ELEMENTS_TABLE("Elemanlar, değer sırasıyla", "Elements, in order of value"),
    GO_TO_ELEMENT("Elemana git", "Go to element"),
    POWERS_TABLE("x'in kuvvetleri", "Powers of x"),
    GO_TO_POWER("Kuvvete git", "Go to power"),
    HEX_COLUMN("Hex", "Hex"),
    DECIMAL_COLUMN("Onluk", "Decimal"),
    BITS_COLUMN("Bitler", "Bits"),
    EXPONENT_COLUMN("Üs", "Exponent"),
    POLYNOMIAL_COLUMN("Polinom", "Polynomial"),
    POWER_COLUMN("Kuvvet", "Power"),
    /** x tabanında üssü olmayan elemanın üs hücresi; sütunun en geniş metni budur. */
    NOT_A_POWER("kuvvet değil", "not a power"),

    // Çarpım ekranı
    MULTIPLICATION_TITLE("İki elemanın çarpımı", "Product of two elements"),
    MULTIPLICATION_RESULT("Çarpımın sonucu ve adımları", "Product and its steps"),
    SHIFT_AND_ADD("Kaydır ve topla adımları", "Shift-and-add steps"),
    COEFFICIENT_HEAD("b'nin xⁱ katsayısı", "coefficient of xⁱ in b"),
    PARTIAL_SUM_HEAD("ara toplam", "partial sum"),
    ADDED("eklenir", "added"),
    SKIPPED("atlanır", "skipped"),

    // Matris ekranı
    MATRIX_TITLE("İki matrisin çarpımı", "Product of two matrices"),
    MATRIX_A("A matrisi", "Matrix A"),
    MATRIX_B("B matrisi", "Matrix B"),
    CELL_STEPS("Seçili hücrenin adımları", "Steps for the selected cell"),
    SUM("⊕ toplam", "⊕ sum"),

    // Rabin ekranı
    RABIN_TITLE("Rabin indirgenemezlik testi", "Rabin's irreducibility test"),
    RABIN_INPUT("Test edilecek polinom f(x)", "Polynomial f(x) to test"),
    SQUARING_CHAIN("Kare alma zinciri", "Repeated squaring"),
    IRREDUCIBLE("indirgenemez", "irreducible"),
    REDUCIBLE("indirgenebilir", "reducible"),

    // Kopyalama bağlantısı ve sağ tık menüsü
    COPY("Kopyala", "Copy"),
    COPIED("Kopyalandı", "Copied"),
    COPY_FAILED("Kopyalanamadı", "Could not copy"),
    UNDO("Geri al", "Undo"),
    REDO("Yinele", "Redo"),
    CUT("Kes", "Cut"),
    PASTE("Yapıştır", "Paste"),
    SELECT_ALL("Tümünü seç", "Select all");

    private final String turkish;
    private final String english;

    Caption(String turkish, String english) {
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
