package g2fm.math;

import java.util.BitSet;

/**
 * İndirgenemez polinomların bağımsız listesi: iki küçük polinomun çarpımı olan her polinomu işaretler, geriye indirgenemezler kalır.
 *
 * <p>Asal sayı eleğinin polinom karşılığıdır; Rabin testiyle ortak kodu yoktur.
 */
final class IrreducibleSieve {

    private IrreducibleSieve() {
    }

    /** Derecesi 1 ile {@code maxDegree} arasında olan bütün indirgenemezler; i. bit, katsayıları i olan polinomdur. */
    static BitSet upToDegree(int maxDegree) {
        int end = 2 << maxDegree;
        BitSet irreducible = new BitSet(end);
        irreducible.set(2, end);
        for (int a = 2; a < end; a++) {
            for (int b = a; b < end && degree(a) + degree(b) <= maxDegree; b++) {
                irreducible.clear(product(a, b));
            }
        }
        return irreducible;
    }

    static int degree(int polynomial) {
        return Integer.toBinaryString(polynomial).length() - 1;
    }

    private static int product(int a, int b) {
        int sum = 0;
        for (int i = 0; i <= degree(b); i++) {
            if ((b >> i & 1) == 1) {
                sum ^= a << i;
            }
        }
        return sum;
    }
}
