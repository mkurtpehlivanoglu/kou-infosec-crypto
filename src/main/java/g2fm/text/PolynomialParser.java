package g2fm.text;

import g2fm.math.Polynomial;
import java.math.BigInteger;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Tek bir değeri okur: polinom, onaltılık, ikilik ya da onluk.
 *
 * <p>Denetimlerin sırası önemlidir: ilk uyan hata yazılır. Örneğin eksi işareti ön ekten önce denetlenir, yoksa {@code 0x-5} için
 * "basamak eksik" denirdi. Parantez de boşluktan önce denetlenir, yoksa {@code f(x) = x+1} için "boşluk var" denirdi.
 */
public final class PolynomialParser implements Parser<Polynomial> {

    public static final int MAX_LENGTH = 1000;
    /** İletide alıntılanan metnin sınırı; daha uzunu üst şeridi büyütüp ekranları pencereden taşırırdı. */
    static final int MAX_QUOTED = 40;

    private static final String EXAMPLES = "Polinom (x^3+x+1), onaltılık (0xB), ikilik (0b1011) ya da onluk (11) yaz.";
    private static final Pattern MINUS = Pattern.compile("[\\p{Pd}−]");
    private static final Pattern NEGATIVE_EXPONENT = Pattern.compile("\\^ ?[\\p{Pd}−]");
    private static final Pattern SURROUNDINGS = Pattern.compile("[=(){}\\[\\]]");
    private static final Pattern PREFIXED_TERM = Pattern.compile("(^|\\+)0[xXbB]");
    private static final Pattern TERM = Pattern.compile("[01]|[xX](\\^[0-9]+|[" + Digits.SUPERSCRIPTS + "]+)?");

    @Override
    public Parsed<Polynomial> parse(String text) throws InputException {
        String input = Blanks.normalize(text);
        if (input.isEmpty()) {
            throw new InputException("Girdi boş. " + EXAMPLES);
        }
        requireMaxLength(input);
        if (SURROUNDINGS.matcher(input).find()) {
            throw new InputException(quote(input) + " okunamadı: eşittir işareti ve parantez yazılmaz. Yalnızca değeri yaz, "
                    + "örneğin x^3+x+1 ya da 0xB.");
        }
        if (NEGATIVE_EXPONENT.matcher(input).find()) {
            throw new InputException(quote(input) + " okunamadı: üs negatif olamaz. Üs 0 ile " + Polynomial.MAX_DEGREE
                    + " arasında olmalı.");
        }
        if (MINUS.matcher(input).find()) {
            throw new InputException(quote(input)
                    + " içinde eksi işareti var. Elemanlar negatif olmaz; GF(2) üzerinde çıkarma yerine + yazılır.");
        }
        String compact = input.replaceAll(" *\\+ *", "+");
        // Kalan boşluk silinmez: "1 2" sessizce 12 okunurdu.
        if (compact.contains(" ")) {
            throw new InputException(
                    quote(input) + " içinde boşluk var. Boşluk yalnızca + işaretinin çevresinde olabilir.");
        }
        return read(input, compact);
    }

    /** Tam sayı kutusu da bunu kullanır; sınır ve ileti tek yerde kalır. */
    static void requireMaxLength(String input) throws InputException {
        if (input.length() > MAX_LENGTH) {
            throw new InputException(
                    "Girdi çok uzun: " + input.length() + " karakter var, en çok " + MAX_LENGTH + " olabilir.");
        }
    }

    /** Yazım biçimini seçer. {@code input} yalnızca iletide alıntılanır. */
    private static Parsed<Polynomial> read(String input, String compact) throws InputException {
        if (compact.contains("+") && PREFIXED_TERM.matcher(compact).find()) {
            throw new InputException(quote(input) + " okunamadı: 0x ve 0b ile yazılan sayı + ile toplanmaz. "
                    + "Ya bir polinom (x^3+x+1) ya da tek bir sayı (0xB) yaz.");
        }
        if (compact.matches("0[xX].*")) {
            return withoutNote(readPrefixed(input, compact, 16, "[0-9A-Fa-f]+", "0-9 ve A-F"));
        }
        if (compact.matches("0[bB].*")) {
            return withoutNote(readPrefixed(input, compact, 2, "[01]+", "0 ve 1"));
        }
        if (compact.matches("[0-9]+")) {
            return new Parsed<>(toPolynomial(input, new BigInteger(compact)), noteForDecimal(compact));
        }
        if (compact.matches(".*[xX+].*")) {
            return withoutNote(readTerms(input, List.of(compact.split("\\+", -1))));
        }
        throw new InputException(quote(input) + " okunamadı. " + hint(compact));
    }

    /**
     * Ön eki unutulan onaltılık sayı en sık yapılan yanlıştır; genel örnekler yerine doğrusu söylenir. Ön eksiz onaltılık kabul
     * edilmez: {@code 10} hem onluk hem onaltılık okunabilirdi. 63 bite sığmayan sayı önerilmez, önerilen metin de reddedilirdi.
     */
    private static String hint(String compact) {
        if (compact.matches("[0-9A-Fa-f]+")) {
            BigInteger value = new BigInteger(compact, 16);
            if (value.bitLength() - 1 <= Polynomial.MAX_DEGREE) {
                return "Onaltılık için " + Notation.HEX.format(new Polynomial(value.longValueExact()), 0) + " yaz.";
            }
        }
        return EXAMPLES;
    }

    private static Polynomial readPrefixed(String input, String compact, int radix, String digits, String allowed)
            throws InputException {
        String value = compact.substring(2);
        if (!value.matches(digits)) {
            throw new InputException(quote(input) + " okunamadı: " + compact.substring(0, 2)
                    + " ön ekinden sonra en az bir basamak olmalı; yalnızca " + allowed + " kullanılır.");
        }
        return toPolynomial(input, new BigInteger(value, radix));
    }

    private static Polynomial toPolynomial(String input, BigInteger value) throws InputException {
        int degree = value.bitLength() - 1;
        if (degree > Polynomial.MAX_DEGREE) {
            throw new InputException(quote(input) + " çok büyük: derecesi " + degree + ", en çok "
                    + Polynomial.MAX_DEGREE + " olabilir.");
        }
        return new Polynomial(value.longValueExact());
    }

    /** Ön eksiz 0 ve 1 dizisi onluktur, ama yazan ikilik düşünmüş olabilir. */
    private static Optional<String> noteForDecimal(String digits) {
        return digits.matches("[01]{2,}")
                ? Optional.of(quote(digits) + " onluk sayı olarak okundu. İkilik için 0b" + shorten(digits) + " yaz.")
                : Optional.empty();
    }

    /** Önce bütün terimlerin yazımı, sonra üsleri, en son tekrarları denetlenir; iletinin hangi hatayı söyleyeceği böyle sabit kalır. */
    private static Polynomial readTerms(String input, List<String> terms) throws InputException {
        if (terms.contains("")) {
            throw new InputException(
                    quote(input) + " içinde eksik terim var. Her + işaretinin iki yanında bir terim olmalı.");
        }
        for (String term : terms) {
            if (term.matches("[0-9]+") && !TERM.matcher(term).matches()) {
                throw new InputException(quote(term) + " bir polinomun terimi olamaz: katsayılar yalnızca 0 ya da 1 olur. "
                        + "Onluk sayı + ile toplanmaz, tek başına yazılır.");
            }
            if (!TERM.matcher(term).matches()) {
                throw new InputException(
                        quote(term) + " geçersiz terim. Terimler 0, 1, x ya da x^k biçiminde olmalı.");
            }
        }
        for (String term : terms) {
            if (exponentOf(term).compareTo(BigInteger.valueOf(Polynomial.MAX_DEGREE)) > 0) {
                throw new InputException(
                        quote(term) + " üssü çok büyük. Üs en çok " + Polynomial.MAX_DEGREE + " olabilir.");
            }
        }
        Polynomial sum = Polynomial.ZERO;
        for (String term : terms) {
            if (term.equals("0")) {
                continue;
            }
            int exponent = exponentOf(term).intValueExact();
            if (sum.hasTerm(exponent)) {
                throw new InputException(quote(term) + " terimi ikinci kez geçiyor. GF(2) üzerinde iki eş terim "
                        + "birbirini götürür; ikisini de sil ya da yanlış yazılan üssü düzelt.");
            }
            sum = sum.plus(Polynomial.monomial(exponent));
        }
        return sum;
    }

    /** Terimin üssü; sabit terimler için 0. Üs çok basamaklı yazılmış olabilir, bu yüzden int değil BigInteger okunur. */
    private static BigInteger exponentOf(String term) {
        return switch (term) {
            case "0", "1" -> BigInteger.ZERO;
            case "x", "X" -> BigInteger.ONE;
            default -> new BigInteger(Digits.fromSuperscript(term.substring(1).replace("^", "")));
        };
    }

    private static Parsed<Polynomial> withoutNote(Polynomial value) {
        return new Parsed<>(value, Optional.empty());
    }

    static String quote(String text) {
        return "\"" + shorten(text) + "\"";
    }

    static String shorten(String text) {
        if (text.length() <= MAX_QUOTED) {
            return text;
        }
        // 😀 gibi simgeler iki karakterle saklanır; yarısı kalacaksa simge bütünüyle bırakılır.
        int end = Character.isHighSurrogate(text.charAt(MAX_QUOTED - 1)) ? MAX_QUOTED - 1 : MAX_QUOTED;
        return text.substring(0, end) + "…";
    }
}
