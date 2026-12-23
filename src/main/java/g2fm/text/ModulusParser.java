package g2fm.text;

import g2fm.math.Polynomial;

/** f(x) polinomunu okur: en az birinci dereceden. İndirgenebilirliğe bakmaz; Rabin ekranı indirgenebilir polinomu da inceler. */
public final class ModulusParser implements Parser<Polynomial> {

    private final PolynomialParser polynomials;
    private final Language language;

    /** @param language iletilerin dili */
    public ModulusParser(Language language) {
        this.polynomials = new PolynomialParser(language);
        this.language = language;
    }

    @Override
    public Parsed<Polynomial> parse(String text) throws InputException {
        Parsed<Polynomial> parsed = polynomials.parse(text);
        if (parsed.value().degree() < 1) {
            throw new InputException(InputMessage.CONSTANT_MODULUS.in(language));
        }
        return parsed;
    }
}
