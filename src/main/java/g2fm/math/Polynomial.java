package g2fm.math;

/**
 * Katsayıları GF(2) içinde olan polinom.
 *
 * <p>Her katsayı bir bittir: {@code bits} sayısının i. biti x^i teriminin katsayısıdır. Örneğin x⁴ + x + 1 = 10011₂ = 0x13.
 *
 * @param bits katsayılar; negatif olamaz
 */
public record Polynomial(long bits) {

    /** En büyük derece. {@code long} işaretli bir sayıdır; x^63 terimi işaret bitine denk gelirdi. */
    public static final int MAX_DEGREE = 62;

    public static final Polynomial ZERO = new Polynomial(0);
    public static final Polynomial ONE = new Polynomial(1);
    public static final Polynomial X = new Polynomial(2);

    public Polynomial {
        if (bits < 0) {
            throw new IllegalArgumentException("Derece en çok " + MAX_DEGREE + " olabilir");
        }
    }

    /** Tek terimli polinom: x^exponent. */
    public static Polynomial monomial(int exponent) {
        // Java kaydırma miktarını 64'e göre indirger; denetim olmasa 1L << 64 sessizce 1 olurdu.
        if (exponent < 0 || exponent > MAX_DEGREE) {
            throw new IllegalArgumentException("Üs 0 ile " + MAX_DEGREE + " arasında olmalı: " + exponent);
        }
        return new Polynomial(1L << exponent);
    }

    /** En büyük üs; sıfır polinomu için −1. */
    public int degree() {
        return Long.SIZE - 1 - Long.numberOfLeadingZeros(bits);
    }

    public boolean isZero() {
        return bits == 0;
    }

    /** x^exponent teriminin katsayısı 1 mi? */
    public boolean hasTerm(int exponent) {
        return exponent >= 0 && exponent <= MAX_DEGREE && (bits >>> exponent & 1) == 1;
    }

    /** Toplam. GF(2) üzerinde 1 + 1 = 0 olduğu için toplama da çıkarma da XOR işlemidir. */
    public Polynomial plus(Polynomial other) {
        return new Polynomial(bits ^ other.bits);
    }

    /** Uzun bölmenin bölümü. */
    public Polynomial dividedBy(Polynomial divisor) {
        return divide(divisor).quotient();
    }

    /** Uzun bölmenin kalanı; derecesi bölenin derecesinden küçüktür. */
    public Polynomial mod(Polynomial divisor) {
        return divide(divisor).remainder();
    }

    /** En büyük ortak bölen (Öklid algoritması). */
    public Polynomial gcd(Polynomial other) {
        Polynomial a = this;
        Polynomial b = other;
        while (!b.isZero()) {
            Polynomial remainder = a.mod(b);
            a = b;
            b = remainder;
        }
        return a;
    }

    /**
     * Çarpımın {@code modulus} ile bölümünden kalan. Projede gösterilen her çarpımı bu metot bulur: cisim, matris ve Rabin testi
     * bunu kullanır.
     *
     * <p>Kaydır-ve-topla: {@code other} polinomunun her x^i terimi için {@code this · x^i} toplanır. x ile çarpmak bir bit sola
     * kaydırmaktır; derece modülünkine ulaşınca modül hemen çıkarılır, böylece ara değer hiç büyümez.
     *
     * @throws IllegalArgumentException modül sabitse ya da çarpanlardan birinin derecesi modülünkinden küçük değilse
     */
    public Polynomial timesMod(Polynomial other, Polynomial modulus) {
        int m = modulus.degree();
        if (m < 1 || degree() >= m || other.degree() >= m) {
            throw new IllegalArgumentException("Modül sabit olamaz; çarpanların derecesi onunkinden küçük olmalı");
        }
        long sum = 0;
        long shifted = bits;
        for (long rest = other.bits; rest != 0; rest >>>= 1) {
            if ((rest & 1) == 1) {
                sum ^= shifted;
            }
            shifted <<= 1;
            if ((shifted >>> m & 1) == 1) {
                shifted ^= modulus.bits;
            }
        }
        return new Polynomial(sum);
    }

    private record Division(Polynomial quotient, Polynomial remainder) {
    }

    /** Uzun bölme: kalanın en büyük terimi, bölenin kaydırılmış katı çıkarılarak yok edilir. */
    private Division divide(Polynomial divisor) {
        if (divisor.isZero()) {
            throw new ArithmeticException("Sıfır polinomuna bölünemez");
        }
        long quotient = 0;
        long remainder = bits;
        for (int shift = degree() - divisor.degree(); shift >= 0; shift--) {
            if ((remainder >>> (shift + divisor.degree()) & 1) == 1) {
                remainder ^= divisor.bits << shift;
                quotient |= 1L << shift;
            }
        }
        return new Division(new Polynomial(quotient), new Polynomial(remainder));
    }
}
