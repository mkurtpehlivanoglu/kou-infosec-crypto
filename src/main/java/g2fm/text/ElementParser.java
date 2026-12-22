package g2fm.text;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;

/** Verilen cismin bir elemanını okur. Cisim değişince yeni ayrıştırıcı kurulur; nesnenin değişen durumu yoktur. */
public final class ElementParser implements Parser<Polynomial> {

    private final PolynomialParser polynomials = new PolynomialParser();
    private final GaloisField field;

    public ElementParser(GaloisField field) {
        this.field = field;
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
            throw new InputException(brief + (brief.equals(hex) ? "" : " (" + hex + ")") + " bu cismin elemanı değil: derecesi "
                    + value.degree() + ", en çok " + (field.m() - 1) + " olabilir."
                    + parsed.note().map(note -> " " + note).orElse(""));
        }
        return parsed;
    }
}
