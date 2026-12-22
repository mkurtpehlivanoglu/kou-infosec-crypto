package g2fm.math;

import java.util.OptionalLong;

/**
 * x elemanının kuvvetleri: x⁰, x¹, x², …
 *
 * <p>Mertebe, x^k = 1 eşitliğini sağlayan en küçük k ≥ 1 sayısıdır; kuvvetler bu noktada başa döner. Mertebe 2^m − 1 ise x, sıfır
 * dışındaki bütün elemanları üretir; böyle bir x primitiftir.
 */
public final class PowersOfX {

    private final GaloisField field;
    private final Polynomial x;
    private final OptionalLong order;

    public PowersOfX(GaloisField field) {
        this.field = field;
        this.x = field.x();
        this.order = x.isZero() ? OptionalLong.empty() : OptionalLong.of(findOrder());
    }

    /** x elemanının mertebesi. f(x) = x ise x ≡ 0 olur; sıfırın kuvvetleri 1 değerine dönmez, mertebesi yoktur. */
    public OptionalLong order() {
        return order;
    }

    public boolean primitive() {
        return order.isPresent() && order.getAsLong() == groupSize();
    }

    /** Kuvvet tablosunun satır sayısı: x⁰ satırından x^mertebe = 1 satırına kadar. f(x) = x için yalnızca x⁰ = 1 ve x¹ = 0. */
    public long rowCount() {
        return order.orElse(1) + 1;
    }

    /**
     * x^exponent. Üssün ikilik yazımıyla, kare alıp çarparak bulunur; 2^62 büyüklüğünde bir üs için bile en çok 126 çarpma yeter.
     */
    public Polynomial power(long exponent) {
        if (exponent < 0) {
            throw new IllegalArgumentException("Üs negatif olamaz: " + exponent);
        }
        Polynomial result = Polynomial.ONE;
        Polynomial square = x;
        for (long rest = exponent; rest > 0; rest >>= 1) {
            if ((rest & 1) == 1) {
                result = field.multiply(result, square);
            }
            square = field.multiply(square, square);
        }
        return result;
    }

    /**
     * Lagrange teoremine göre mertebe 2^m − 1 sayısını böler. O sayıdan başlanır ve x^(n/p) = 1 kaldığı sürece asal bölen p atılır;
     * hiçbir asal atılamayınca kalan n en küçük üstür. Kuvvetleri tek tek yürümek m = 62 için bitmezdi.
     */
    private long findOrder() {
        long n = groupSize();
        for (long prime : PrimeFactors.ofMersenne(field.m())) {
            while (n % prime == 0 && power(n / prime).equals(Polynomial.ONE)) {
                n /= prime;
            }
        }
        return n;
    }

    /** Sıfır dışındaki elemanların sayısı: 2^m − 1. */
    private long groupSize() {
        return field.size() - 1;
    }
}
