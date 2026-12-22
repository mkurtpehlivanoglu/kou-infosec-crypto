package g2fm.text;

/** Boşluk ve satır sonu temizliği. */
public final class Blanks {

    /** Çok satırlı kutuya bir kerede girebilecek satır sayısı. Matris sınırından büyüktür ki kesilen metin yine "çok büyük" desin. */
    public static final int MAX_PASTED_LINES = 1000;

    private Blanks() {
    }

    /**
     * Her tür boşluğu normal boşluğa çevirir, art arda gelenleri teke indirir, baştakileri ve sondakileri atar. Web sayfasından ya da
     * Word'den yapıştırılan metinde gözle ayırt edilemeyen bölünmez boşluk (U+00A0) ya da hiç görünmeyen biçim karakterleri
     * (U+200B, U+200E, U+00AD) bulunabilir; (?U) olmadan {@code \s} ilkini tanımaz, ötekileri {@code \p{Cf}} tanır.
     */
    static String normalize(String text) {
        return text.replaceAll("(?U)[\\s\\p{Cf}]+", " ").strip();
    }

    /** {@link #normalize} gibi, ama sekmeye dokunmaz ve uçları atmaz: matriste sekme iki hücreyi ayırır, baştaki de boş hücre açar. */
    static String normalizeExceptTabs(String text) {
        return text.replaceAll("(?U)[\\s\\p{Cf}&&[^\t]]+", " ");
    }

    /** Tek satırlık kutuya girecek metin: satır sonu, sekme ve öteki denetim karakterleri boşluk olur. */
    public static String onOneLine(String text) {
        return text.replaceAll("\\R|\\p{Cntrl}", " ");
    }

    /** Çok satırlı kutuya girecek metin: her tür satır sonu {@code \n} olur. Sekme kalır; Excel'in sütun ayracıdır. */
    public static String onSeveralLines(String text) {
        return atMostMaxLines(text.replaceAll("\\R", "\n").replaceAll("[\\p{Cntrl}&&[^\n\t]]", " "));
    }

    /**
     * JavaFX yüz binlerce satırı yerleştirirken pencere donar. Önce boş satırlar teke iner: Excel'de seçilen bütün bir sütunda aşağıdaki
     * dolu bir hücre sessizce atılmasın. Baştaki ve sondaki satır sonu kalır, yoksa yapıştırılan metin kutudakiyle birleşirdi.
     */
    private static String atMostMaxLines(String text) {
        if (lengthOfMaxLines(text) == text.length()) {
            return text;
        }
        String dense = text.replaceAll("\n[ \n]*\n", "\n");
        return dense.substring(0, lengthOfMaxLines(dense));
    }

    /** İlk {@link #MAX_PASTED_LINES} satırın, sondaki satır sonuyla birlikte uzunluğu. */
    private static int lengthOfMaxLines(String text) {
        int end = 0;
        for (int line = 0; line < MAX_PASTED_LINES; line++) {
            int next = text.indexOf('\n', end);
            if (next < 0) {
                return text.length();
            }
            end = next + 1;
        }
        return end;
    }
}
