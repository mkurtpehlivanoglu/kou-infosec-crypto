package g2fm.math;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import g2fm.math.Factorization.Factor;
import java.util.BitSet;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class FactorizationTest {

    /** K16'nın karşı örneği: x⁵ + x⁴ + 1 = (x² + x + 1)(x³ + x + 1). */
    @Test
    void factorsOfDifferentDegrees() {
        assertEquals(List.of(factor(0x7, 1), factor(0xB, 1)), factorsOf(0x31));
        assertEquals(List.of(factor(0x2, 1), factor(0x3, 1), factor(0x7, 1)), factorsOf(0x12));
    }

    @Test
    void repeatedFactorsAreCounted() {
        assertEquals(List.of(factor(0x7, 2)), factorsOf(0x15));
        assertEquals(List.of(factor(0x3, 4)), factorsOf(0x11));
        assertEquals(List.of(factor(0x2, 62)), factorsOf(0x4000000000000000L));
    }

    @ParameterizedTest
    @ValueSource(longs = {0x2, 0x3, 0x1F, 0x13, 0x4000000020000001L, 0x7FFFFFFFFFFFFEE5L})
    void irreduciblePolynomialIsItsOwnFactor(long f) {
        assertEquals(List.of(factor(f, 1)), factorsOf(f));
    }

    /** En zor durum: 31. dereceden iki çarpan. Deneme bölmesi bunu milyarlarca adımda bulurdu. */
    @Test
    void twoLargeFactorsOfEqualDegree() {
        assertEquals(List.of(factor(0x80000009L, 1), factor(0x80000041L, 1)), factorsOf(0x4000002400000249L));
    }

    @ParameterizedTest
    @ValueSource(longs = {0, 1})
    void constantsAreRejected(long bits) {
        Polynomial constant = new Polynomial(bits);

        assertThrows(IllegalArgumentException.class, () -> Factorization.of(constant));
    }

    @Test
    void everyPolynomialUpToDegree13() {
        BitSet irreducible = IrreducibleSieve.upToDegree(13);

        for (int f = 2; f < 2 << 13; f++) {
            List<Factor> factors = factorsOf(f);
            assertProductIs(f, factors);
            assertTrue(factors.stream().allMatch(factor -> irreducible.get((int) factor.polynomial().bits())), "polinom " + f);
        }
    }

    @Test
    void randomPolynomialsOfLargestDegree() {
        Random random = new Random(7);

        for (int i = 0; i < 2_000; i++) {
            long f = 1L << Polynomial.MAX_DEGREE | random.nextLong(1L << Polynomial.MAX_DEGREE);
            List<Factor> factors = factorsOf(f);
            assertProductIs(f, factors);
            assertTrue(factors.stream().allMatch(factor -> RabinReport.of(factor.polynomial()).irreducible()), "polinom " + f);
        }
    }

    /** Çarpım f'yi verir; çarpanlar farklıdır ve küçükten büyüğe sıralıdır. */
    private static void assertProductIs(long f, List<Factor> factors) {
        long product = 1;
        for (Factor factor : factors) {
            for (int i = 0; i < factor.multiplicity(); i++) {
                product = SlowMath.product(product, factor.polynomial().bits()).longValueExact();
            }
        }
        assertEquals(f, product);
        List<Long> bits = factors.stream().map(factor -> factor.polynomial().bits()).toList();
        assertEquals(bits.stream().distinct().sorted().toList(), bits, "polinom " + f);
    }

    private static List<Factor> factorsOf(long f) {
        return Factorization.of(new Polynomial(f));
    }

    private static Factor factor(long bits, int multiplicity) {
        return new Factor(new Polynomial(bits), multiplicity);
    }
}
