package g2fm.math;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigInteger;
import java.time.Duration;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;

class PrimeFactorsTest {

    @Test
    void repeatedPrimesAreListedOnce() {
        assertEquals(Set.of(), PrimeFactors.of(1));
        assertEquals(Set.of(2L, 3L, 5L), PrimeFactors.of(60));
        assertEquals(Set.of(7L), PrimeFactors.of(49));
    }

    /** Tanımın kendisiyle karşılaştırma: n sayısını bölen ve 1 ile kendisinden başka böleni olmayan sayılar. */
    @Test
    void matchesDefinition() {
        for (long n = 1; n <= 500; n++) {
            long number = n;
            Set<Long> expected = new TreeSet<>(LongStream.rangeClosed(2, n)
                    .filter(p -> number % p == 0)
                    .filter(p -> LongStream.range(2, p).noneMatch(d -> p % d == 0))
                    .boxed().toList());

            assertEquals(expected, PrimeFactors.of(n));
        }
    }

    @Test
    void mersenneFactorsOfKnownDegrees() {
        assertEquals(Set.of(), PrimeFactors.ofMersenne(1));
        assertEquals(Set.of(3L, 5L), PrimeFactors.ofMersenne(4));
        assertEquals(Set.of(179951L, 3203431780337L), PrimeFactors.ofMersenne(59));
        assertEquals(Set.of(2305843009213693951L), PrimeFactors.ofMersenne(61));
        assertEquals(Set.of(3L, 715827883L, 2147483647L), PrimeFactors.ofMersenne(62));
    }

    /** Bulunan her sayı asaldır ve hepsi bölününce geriye 1 kalır: eksik ya da fazla bölen yoktur. */
    @Test
    void mersenneFactorsAreCompleteForEveryDegree() {
        assertTimeout(Duration.ofSeconds(2), () -> {
            for (int m = 1; m <= Polynomial.MAX_DEGREE; m++) {
                long rest = (1L << m) - 1;
                for (long prime : PrimeFactors.ofMersenne(m)) {
                    assertTrue(BigInteger.valueOf(prime).isProbablePrime(50), prime + " asal değil, m = " + m);
                    assertEquals(0, rest % prime, prime + " bölmüyor, m = " + m);
                    while (rest % prime == 0) {
                        rest /= prime;
                    }
                }
                assertEquals(1, rest, "m = " + m);
            }
        });
    }

    @Test
    void numbersBelowOneAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> PrimeFactors.of(0));
        assertThrows(IllegalArgumentException.class, () -> PrimeFactors.ofMersenne(0));
    }
}
