package g2fm.text;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;
import g2fm.math.RabinReport;

/** Kullanıcının yazdığı f(x) polinomundan cisim kurar; kurulamıyorsa nedenini söyler. */
public final class FieldFactory {

    private FieldFactory() {
    }

    /** @throws ReducibleException f indirgenebilirse */
    public static GaloisField create(Polynomial f) throws ReducibleException {
        // Kurucu da aynı testi koşar ama programcı hatası atar; kullanıcıya açıklanacak hata burada üretilir. Test en uzun
        // polinomda 0,04 ms sürer; onu bir kez koşmak için kurucudaki denetimi kaldırmaya değmez.
        if (!RabinReport.of(f).irreducible()) {
            throw new ReducibleException(Notation.brief(f) + " indirgenebilir; cisim kurmaz.", f);
        }
        return new GaloisField(f);
    }
}
