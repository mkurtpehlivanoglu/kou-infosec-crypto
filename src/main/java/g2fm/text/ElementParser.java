package g2fm.text;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;

/**
 * Verilen cismin bir elemanını okur. Cisim ya da dil değişince yeni ayrıştırıcı kurulur; nesnenin değişen durumu yoktur.
 */
public final class ElementParser implements Parser<Polynomial> {

    private final PolynomialParser polynomials;
    private final GaloisField field;
    private final Language language;

    /** @param language iletilerin dili */
    public ElementParser(GaloisField field, Language language) {
        this.polynomials = new PolynomialParser(language);
        this.field = field;
        this.language = language;
    }

    /**
     * Derece aşımı sessizce mod f indirgenmez: kullanıcı yazdığından başka bir elemanla hesap yapıldığını fark etmezdi.
     */
    @Override
    public Parsed<Polynomial> parse(String text) throws InputException {
        Parsed<Polynomial> parsed = polynomials.parse(text);
        Polynomial value = parsed.value();
        if (!field.contains(value)) {
            String brief = Notation.brief(value);
            String hex = Notation.HEX.format(value, field.m());
            String written = brief.equals(hex) ? brief : brief + " (" + hex + ")";
            throw new InputException(InputMessage.NOT_IN_FIELD.in(language, written, value.degree(), field.m() - 1)
                    + parsed.note().map(note -> " " + note).orElse(""));
        }
        return parsed;
    }
}
