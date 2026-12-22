package g2fm.math;

import java.math.BigInteger;

/**
 * Çarpmanın bağımsız ikinci yolu: önce indirgemeden tam çarpım, sonra uzun bölme.
 *
 * <p>Uygulama her adımda kaydırıp indirger. İki yolun ortak kodu ve ortak veri tipi yoktur; aynı hatayı birlikte yapamazlar.
 */
final class SlowMath {

    private SlowMath() {
    }

    static long multiply(long a, long b, long f) {
        return remainder(product(a, b), BigInteger.valueOf(f)).longValueExact();
    }

    /** İndirgenmemiş tam çarpım. */
    static BigInteger product(long a, long b) {
        BigInteger sum = BigInteger.ZERO;
        for (int i = 0; i < Long.SIZE; i++) {
            if (BigInteger.valueOf(b).testBit(i)) {
                sum = sum.xor(BigInteger.valueOf(a).shiftLeft(i));
            }
        }
        return sum;
    }

    private static BigInteger remainder(BigInteger value, BigInteger f) {
        BigInteger rest = value;
        while (rest.bitLength() >= f.bitLength()) {
            rest = rest.xor(f.shiftLeft(rest.bitLength() - f.bitLength()));
        }
        return rest;
    }
}
