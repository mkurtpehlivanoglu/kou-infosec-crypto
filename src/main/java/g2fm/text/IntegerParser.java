package g2fm.text;

import java.math.BigInteger;
import java.util.Optional;

/** 0 ile verilen üst sınır arasında bir tam sayı okur. */
public final class IntegerParser implements Parser<Long> {

    private final String name;
    private final long max;
    private final Language language;

    /**
     * @param name     iletinin öznesi, iletiyle aynı dilde; örneğin {@link InputMessage#EXPONENT}
     * @param language iletilerin dili
     */
    public IntegerParser(String name, long max, Language language) {
        this.name = name;
        this.max = max;
        this.language = language;
    }

    @Override
    public Parsed<Long> parse(String text) throws InputException {
        String digits = Blanks.normalize(text);
        // Aşağıdaki desen çok uzun metinde yavaştır: 10 milyon sıfır pencereyi saniyelerce dondururdu.
        PolynomialParser.requireMaxLength(digits, language);
        // Long.parseLong "+4" ve "٤" girdilerini de kabul ederdi. 19 basamak bütün long değerlerine yeter.
        if (digits.matches("0*[0-9]{1,19}")) {
            BigInteger value = new BigInteger(digits);
            if (value.compareTo(BigInteger.valueOf(max)) <= 0) {
                return new Parsed<>(value.longValueExact(), Optional.empty());
            }
        }
        throw new InputException(InputMessage.INTEGER_RANGE.in(language, name, max));
    }
}
