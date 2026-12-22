package g2fm.text;

import g2fm.math.Polynomial;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.LongFunction;

/** Bir elemanın ekrandaki dört yazımı. */
public enum Notation {

    /** {@code 0x13}. Ön ek her zaman yazılır; ön eksiz {@code 10} kutuya geri yazılınca onluk okunurdu. */
    HEX {
        @Override
        public String format(Polynomial a, int m) {
            // Türkçe yerel ayarda i harfi İ olur; büyük harfe çevirme dilden bağımsız yapılır.
            return "0x" + Long.toHexString(a.bits()).toUpperCase(Locale.ROOT);
        }
    },

    /** {@code 19} */
    DECIMAL {
        @Override
        public String format(Polynomial a, int m) {
            return Long.toString(a.bits());
        }
    },

    /** {@code 0001 0011}: m basamak, sağdan dörtlü gruplu. Her grup bir hex basamağıdır. */
    BINARY {
        @Override
        public String format(Polynomial a, int m) {
            StringBuilder text = new StringBuilder();
            // Sıfırın derecesi −1'dir; en az bir basamak yazılmazsa metin boş kalırdı.
            for (int i = Math.max(0, Math.max(m - 1, a.degree())); i >= 0; i--) {
                text.append(a.hasTerm(i) ? '1' : '0');
                if (i > 0 && i % 4 == 0) {
                    text.append(' ');
                }
            }
            return text.toString();
        }
    },

    /** {@code x⁴ + x + 1} */
    POLYNOMIAL {
        @Override
        public String format(Polynomial a, int m) {
            return String.join(" + ", terms(a, Digits::superscript));
        }
    };

    /** İletide polinom olarak yazılan en uzun metin. */
    private static final int LONGEST_IN_MESSAGE = 40;

    /** @param m ikilik yazımdaki en az basamak sayısı; öteki yazımlar kullanmaz */
    public abstract String format(Polynomial a, int m);

    /** Klavyeyle yazılan biçim: {@code x^4+x+1}. Girdi kutusuna konan metinde kullanılır; üst simgeli metin düzenlenemez. */
    public static String typed(Polynomial a) {
        return String.join("+", terms(a, exponent -> "^" + exponent));
    }

    /** Girdi kutusunun altındaki ön izleme: {@code x³ + x + 1   (0xB)}. Kullanıcı yazdığının nasıl okunduğunu iki biçimde görür. */
    public static String preview(Polynomial a) {
        // İki yazım da m'yi kullanmaz.
        return POLYNOMIAL.format(a, 0) + "   (" + HEX.format(a, 0) + ")";
    }

    /** İletideki yazım: polinom; uzunsa hex, yoksa ileti birkaç satır tutup sonucu ekrandan iterdi. */
    static String brief(Polynomial a) {
        String polynomial = POLYNOMIAL.format(a, 0);
        return polynomial.length() <= LONGEST_IN_MESSAGE ? polynomial : HEX.format(a, 0);
    }

    /** Terimler, büyük üsten küçüğe. Sıfır polinomunun tek terimi "0" yazılır. */
    private static List<String> terms(Polynomial a, LongFunction<String> power) {
        List<String> terms = new ArrayList<>();
        for (int i = a.degree(); i >= 0; i--) {
            if (a.hasTerm(i)) {
                terms.add(switch (i) {
                    case 0 -> "1";
                    case 1 -> "x";
                    default -> "x" + power.apply(i);
                });
            }
        }
        return terms.isEmpty() ? List.of("0") : terms;
    }
}
