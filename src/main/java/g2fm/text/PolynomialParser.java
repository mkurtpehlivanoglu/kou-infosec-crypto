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

    private static final Pattern MINUS = Pattern.compile("[\\p{Pd}−]");
    private static final Pattern NEGATIVE_EXPONENT = Pattern.compile("\\^ ?[\\p{Pd}−]");
    private static final Pattern SURROUNDINGS = Pattern.compile("[=(){}\\[\\]]");
    private static final Pattern PREFIXED_TERM = Pattern.compile("(^|\\+)0[xXbB]");
    private static final Pattern TERM = Pattern.compile("[01]|[xX](\\^[0-9]+|[" + Digits.SUPERSCRIPTS + "]+)?");

    private final Language language;

    /** @param language iletilerin dili */
    public PolynomialParser(Language language) {
        this.language = language;
    }

    @Override
    public Parsed<Polynomial> parse(String text) throws InputException {
        String input = Blanks.normalize(text);
        if (input.isEmpty()) {
            throw error(InputMessage.EMPTY, InputMessage.EXAMPLES.in(language));
        }
        requireMaxLength(input, language);
        if (SURROUNDINGS.matcher(input).find()) {
            throw error(InputMessage.SURROUNDINGS, quote(input));
        }
        if (NEGATIVE_EXPONENT.matcher(input).find()) {
            throw error(InputMessage.NEGATIVE_EXPONENT, quote(input), Polynomial.MAX_DEGREE);
        }
        if (MINUS.matcher(input).find()) {
            throw error(InputMessage.MINUS, quote(input));
        }
        String compact = input.replaceAll(" *\\+ *", "+");
        // Kalan boşluk silinmez: "1 2" sessizce 12 okunurdu.
        if (compact.contains(" ")) {
            throw error(InputMessage.SPACE, quote(input));
        }
        return read(input, compact);
    }

    /** Tam sayı kutusu da bunu kullanır; sınır ve ileti tek yerde kalır. */
    static void requireMaxLength(String input, Language language) throws InputException {
        if (input.length() > MAX_LENGTH) {
            throw new InputException(InputMessage.TOO_LONG.in(language, input.length(), MAX_LENGTH));
        }
    }

    /** Yazım biçimini seçer. {@code input} yalnızca iletide alıntılanır. */
    private Parsed<Polynomial> read(String input, String compact) throws InputException {
        if (compact.contains("+") && PREFIXED_TERM.matcher(compact).find()) {
            throw error(InputMessage.PREFIXED_SUM, quote(input));
        }
        if (compact.matches("0[xX].*")) {
            return withoutNote(readPrefixed(input, compact, 16, "[0-9A-Fa-f]+", InputMessage.HEX_DIGITS));
        }
        if (compact.matches("0[bB].*")) {
            return withoutNote(readPrefixed(input, compact, 2, "[01]+", InputMessage.BINARY_DIGITS));
        }
        if (compact.matches("[0-9]+")) {
            return new Parsed<>(toPolynomial(input, new BigInteger(compact)), noteForDecimal(compact));
        }
        if (compact.matches(".*[xX+].*")) {
            return withoutNote(readTerms(input, List.of(compact.split("\\+", -1))));
        }
        throw error(InputMessage.UNREADABLE, quote(input), hint(compact));
    }

    /**
     * Ön eki unutulan onaltılık sayı en sık yapılan yanlıştır; genel örnekler yerine doğrusu söylenir. Ön eksiz onaltılık kabul
     * edilmez: {@code 10} hem onluk hem onaltılık okunabilirdi. 63 bite sığmayan sayı önerilmez, önerilen metin de reddedilirdi.
     */
    private String hint(String compact) {
        if (compact.matches("[0-9A-Fa-f]+")) {
            BigInteger value = new BigInteger(compact, 16);
            if (value.bitLength() - 1 <= Polynomial.MAX_DEGREE) {
                return InputMessage.BARE_HEX.in(language, Notation.HEX.format(new Polynomial(value.longValueExact()), 0));
            }
        }
        return InputMessage.EXAMPLES.in(language);
    }

    private Polynomial readPrefixed(String input, String compact, int radix, String digits, InputMessage allowed)
            throws InputException {
        String value = compact.substring(2);
        if (!value.matches(digits)) {
            throw error(InputMessage.PREFIX_DIGITS, quote(input), compact.substring(0, 2), allowed.in(language));
        }
        return toPolynomial(input, new BigInteger(value, radix));
    }

    private Polynomial toPolynomial(String input, BigInteger value) throws InputException {
        int degree = value.bitLength() - 1;
        if (degree > Polynomial.MAX_DEGREE) {
            throw error(InputMessage.VALUE_TOO_LARGE, quote(input), degree, Polynomial.MAX_DEGREE);
        }
        return new Polynomial(value.longValueExact());
    }

    /** Ön eksiz 0 ve 1 dizisi onluktur, ama yazan ikilik düşünmüş olabilir. */
    private Optional<String> noteForDecimal(String digits) {
        return digits.matches("[01]{2,}")
                ? Optional.of(InputMessage.DECIMAL_NOTE.in(language, quote(digits), shorten(digits)))
                : Optional.empty();
    }

    /** Önce bütün terimlerin yazımı, sonra üsleri, en son tekrarları denetlenir; iletinin hangi hatayı söyleyeceği böyle sabit kalır. */
    private Polynomial readTerms(String input, List<String> terms) throws InputException {
        if (terms.contains("")) {
            throw error(InputMessage.MISSING_TERM, quote(input));
        }
        for (String term : terms) {
            if (term.matches("[0-9]+") && !TERM.matcher(term).matches()) {
                throw error(InputMessage.DECIMAL_TERM, quote(term));
            }
            if (!TERM.matcher(term).matches()) {
                throw error(InputMessage.INVALID_TERM, quote(term));
            }
        }
        for (String term : terms) {
            if (exponentOf(term).compareTo(BigInteger.valueOf(Polynomial.MAX_DEGREE)) > 0) {
                throw error(InputMessage.EXPONENT_TOO_LARGE, quote(term), Polynomial.MAX_DEGREE);
            }
        }
        Polynomial sum = Polynomial.ZERO;
        for (String term : terms) {
            if (term.equals("0")) {
                continue;
            }
            int exponent = exponentOf(term).intValueExact();
            if (sum.hasTerm(exponent)) {
                throw error(InputMessage.REPEATED_TERM, quote(term));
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

    private InputException error(InputMessage message, Object... values) {
        return new InputException(message.in(language, values));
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
