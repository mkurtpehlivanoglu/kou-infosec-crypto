package g2fm.text;

import java.util.Locale;

/**
 * İki dilde yazılmış bir metin. Metinleri tutan enumlar bunu uygular: her sabit Türkçe ve İngilizce şablonu birlikte taşır, kurucu
 * ikisini de istediği için bir dil unutulamaz.
 *
 * <p>Şablondaki {@code %1$s}, {@code %2$s} … yerine sırayla verilen değerler konur. Yer tutucular numaralıdır, çünkü iki dilde
 * sözcük sırası farklıdır: "derecesi %1$s, en çok %2$s olabilir" ile "its degree is %1$s, but at most %2$s is allowed" aynı
 * değerleri başka yerlerde kullanır. İki şablonun aynı yer tutucuları kullandığını {@code BilingualTest} denetler.
 */
public interface Bilingual {

    /** Türkçe şablon. */
    String turkish();

    /** İngilizce şablon. */
    String english();

    /** Metnin verilen dildeki hâli; değerler şablondaki yerlerine konur. */
    default String in(Language language, Object... values) {
        // Locale.ROOT: yerel ayar Türkçe olsa da biçimleme dilden bağımsız kalsın.
        return String.format(Locale.ROOT, language.pick(turkish(), english()), values);
    }
}
