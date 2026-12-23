package g2fm.text;

/**
 * Arayüzün dili. Metinlerin iki dildeki yazımı {@link Bilingual} enumlarında durur; dil yalnızca hangisinin okunacağını seçer.
 * Böylece hiçbir sınıf "dil Türkçeyse şunu yaz" diye dallanmaz.
 */
public enum Language {

    TURKISH("TR", "Türkçe", '.'),
    ENGLISH("EN", "English", ',');

    private final String code;
    private final String nativeName;
    private final char thousandsSeparator;

    Language(String code, String nativeName, char thousandsSeparator) {
        this.code = code;
        this.nativeName = nativeName;
        this.thousandsSeparator = thousandsSeparator;
    }

    /** Dil düğmesinde yazan kısaltma: {@code TR}, {@code EN}. */
    public String code() {
        return code;
    }

    /**
     * Dilin kendi dilindeki adı. Ekran okuyucu düğmeyi bununla söyler; Türkçe arayüzde "English" düğmesi de İngilizce okunur ki
     * dili bilmeyen kullanıcı da bulsun.
     */
    public String nativeName() {
        return nativeName;
    }

    /** Cümle içindeki büyük sayının binlik ayracı: Türkçede 65.536, İngilizcede 65,536. */
    char thousandsSeparator() {
        return thousandsSeparator;
    }

    /** İki yazımdan bu dilinkini seçer. Dile göre seçim yalnızca burada yapılır. */
    String pick(String turkish, String english) {
        return this == TURKISH ? turkish : english;
    }
}
