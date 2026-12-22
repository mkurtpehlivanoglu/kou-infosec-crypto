package g2fm.math;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class PolynomialTest {

    @ParameterizedTest
    @CsvSource({"0, -1", "1, 0", "2, 1", "0x11B, 8", "0x4000000000000000, 62", "0x7FFFFFFFFFFFFFFF, 62"})
    void degreeIsHighestTerm(long bits, int degree) {
        assertEquals(degree, new Polynomial(bits).degree());
    }

    @ParameterizedTest
    @ValueSource(longs = {-1, Long.MIN_VALUE})
    void negativeBitsAreRejected(long bits) {
        assertThrows(IllegalArgumentException.class, () -> new Polynomial(bits));
    }

    @Test
    void monomialHasSingleTerm() {
        assertEquals(new Polynomial(1), Polynomial.monomial(0));
        assertEquals(new Polynomial(0x4000000000000000L), Polynomial.monomial(62));
    }

    /** Java kaydırma miktarını 64'e göre indirger: denetim olmasa monomial(64) sessizce 1 olurdu. */
    @ParameterizedTest
    @ValueSource(ints = {-1, 63, 64})
    void monomialOutsideRangeIsRejected(int exponent) {
        assertThrows(IllegalArgumentException.class, () -> Polynomial.monomial(exponent));
    }

    @Test
    void hasTermReadsCoefficients() {
        Polynomial p = new Polynomial(0x13);

        assertTrue(p.hasTerm(0));
        assertTrue(p.hasTerm(1));
        assertFalse(p.hasTerm(2));
        assertTrue(p.hasTerm(4));
        assertFalse(p.hasTerm(64));
        assertFalse(p.hasTerm(-64));
    }

    @Test
    void onlyZeroIsZero() {
        assertTrue(Polynomial.ZERO.isZero());
        assertFalse(Polynomial.ONE.isZero());
    }

    @Test
    void equalTermsCancelInSum() {
        assertEquals(new Polynomial(0b0110), new Polynomial(0b1010).plus(new Polynomial(0b1100)));
        assertEquals(Polynomial.ZERO, Polynomial.X.plus(Polynomial.X));
    }

    @Test
    void divisionGivesQuotientAndRemainder() {
        Polynomial f = new Polynomial(0x13);
        Polynomial divisor = new Polynomial(0x7);

        assertEquals(new Polynomial(0x6), f.dividedBy(divisor));
        assertEquals(new Polynomial(0x1), f.mod(divisor));
    }

    /** a = q · d + r ve derece(r) < derece(d). q · d çarpımı derece 62'yi aşmadığı için toplamlardan kurulur. */
    @Test
    void divisionIdentity() {
        Random random = new Random(1);
        for (int i = 0; i < 10_000; i++) {
            Polynomial a = randomPolynomial(random);
            Polynomial divisor = randomNonZero(random);
            Polynomial quotient = a.dividedBy(divisor);
            Polynomial remainder = a.mod(divisor);

            long sum = remainder.bits();
            for (int k = 0; k <= quotient.degree(); k++) {
                if (quotient.hasTerm(k)) {
                    sum ^= divisor.bits() << k;
                }
            }
            assertEquals(a.bits(), sum);
            assertTrue(remainder.degree() < divisor.degree());
        }
    }

    @Test
    void divisionByZeroIsRejected() {
        assertThrows(ArithmeticException.class, () -> Polynomial.X.mod(Polynomial.ZERO));
        assertThrows(ArithmeticException.class, () -> Polynomial.X.dividedBy(Polynomial.ZERO));
    }

    @Test
    void gcdFindsCommonFactor() {
        Polynomial a = new Polynomial(0x31);

        assertEquals(new Polynomial(0x7), a.gcd(new Polynomial(0x15)));
        assertEquals(a, a.gcd(Polynomial.ZERO));
        assertEquals(a, Polynomial.ZERO.gcd(a));
    }

    @ParameterizedTest
    @MethodSource("g2fm.math.SlowMathTest#knownProducts")
    void timesModMatchesPublishedProducts(long a, long b, long f, long expected) {
        assertEquals(new Polynomial(expected), new Polynomial(a).timesMod(new Polynomial(b), new Polynomial(f)));
    }

    @Test
    void timesModMatchesSlowMath() {
        Random random = new Random(2);
        for (int m = 1; m <= Polynomial.MAX_DEGREE; m++) {
            for (int i = 0; i < 500; i++) {
                long f = (1L << m) | random.nextLong(1L << m);
                long a = random.nextLong(1L << m);
                long b = random.nextLong(1L << m);

                Polynomial product = new Polynomial(a).timesMod(new Polynomial(b), new Polynomial(f));

                assertEquals(SlowMath.multiply(a, b, f), product.bits(), () -> a + " * " + b + " mod " + f);
            }
        }
    }

    @ParameterizedTest
    @CsvSource({"0x20, 0x2, 0x7", "0x2, 0x20, 0x7", "0x4, 0x1, 0x7", "1, 1, 1", "0, 0, 0"})
    void timesModRejectsUnreducedFactorsAndConstantModulus(long a, long b, long f) {
        Polynomial left = new Polynomial(a);
        Polynomial right = new Polynomial(b);
        Polynomial modulus = new Polynomial(f);

        assertThrows(IllegalArgumentException.class, () -> left.timesMod(right, modulus));
    }

    private static Polynomial randomPolynomial(Random random) {
        return new Polynomial(random.nextLong() >>> (1 + random.nextInt(Polynomial.MAX_DEGREE + 1)));
    }

    private static Polynomial randomNonZero(Random random) {
        Polynomial p = randomPolynomial(random);
        return p.isZero() ? Polynomial.ONE : p;
    }
}
