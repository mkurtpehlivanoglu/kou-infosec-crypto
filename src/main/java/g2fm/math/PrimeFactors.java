package g2fm.math;

import java.math.BigInteger;
import java.util.Collections;
import java.util.SortedSet;
import java.util.TreeSet;

/** Tam sayıların asal bölenleri. */
final class PrimeFactors {

    /** Asallık testinin yanılma olasılığı en çok 2^−50. */
    private static final int CERTAINTY = 50;

    private PrimeFactors() {
    }

    /**
     * {@code n} sayısının farklı asal bölenleri, küçükten büyüğe.
     *
     * <p>Küçük bölenler sırayla tüketilir. Geriye kalan asalsa hemen durulur; yoksa büyük bir asal kaldığında karekökü kadar
     * boş deneme yapılırdı.
     */
    static SortedSet<Long> of(long n) {
        if (n < 1) {
            throw new IllegalArgumentException("Sayı en az 1 olmalı: " + n);
        }
        SortedSet<Long> primes = new TreeSet<>();
        long rest = n;
        long divisor = 2;
        while (rest > 1) {
            if (BigInteger.valueOf(rest).isProbablePrime(CERTAINTY)) {
                divisor = rest;
            }
            while (rest % divisor != 0) {
                divisor++;
            }
            primes.add(divisor);
            while (rest % divisor == 0) {
                rest /= divisor;
            }
        }
        return Collections.unmodifiableSortedSet(primes);
    }

    /**
     * 2^m − 1 sayısının farklı asal bölenleri, küçükten büyüğe.
     *
     * <p>m çiftse 2^m − 1 = (2^(m/2) − 1)(2^(m/2) + 1) olduğu için çok daha küçük iki sayıya bölünür. Bu yapılmadan m = 62 için
     * 715.827.883 sayısına kadar tek tek denenirdi.
     */
    static SortedSet<Long> ofMersenne(int m) {
        if (m < 1 || m > Polynomial.MAX_DEGREE) {
            throw new IllegalArgumentException("Derece 1 ile " + Polynomial.MAX_DEGREE + " arasında olmalı: " + m);
        }
        if (m % 2 == 1) {
            return of((1L << m) - 1);
        }
        SortedSet<Long> primes = new TreeSet<>(ofMersenne(m / 2));
        primes.addAll(of((1L << m / 2) + 1));
        return Collections.unmodifiableSortedSet(primes);
    }
}
