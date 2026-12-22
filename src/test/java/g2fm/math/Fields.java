package g2fm.math;

import java.util.stream.LongStream;

/** Sınır değerlerinden türeyen cisimler; sınır değişince testler kendiliğinden yeni sınırı dener. */
public final class Fields {

    private Fields() {
    }

    /** Verilen dereceden en küçük indirgenemez polinomun cismi. Birinci dereceden büyük indirgenemezlerin sabit terimi 1'dir. */
    public static GaloisField ofDegree(int m) {
        return LongStream.iterate(Polynomial.monomial(m).bits() + 1, bits -> bits + 2)
                .mapToObj(Polynomial::new).filter(f -> RabinReport.of(f).irreducible())
                .findFirst().map(GaloisField::new).orElseThrow();
    }
}
