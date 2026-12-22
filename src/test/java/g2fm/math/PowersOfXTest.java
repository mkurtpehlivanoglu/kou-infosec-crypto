package g2fm.math;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;
import java.util.BitSet;
import java.util.List;
import java.util.OptionalLong;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PowersOfXTest {

    private static final long LARGEST_GROUP = (1L << 62) - 1;

    /** 0x1F: x⁵ = 1 olduğu için x yalnızca 5 elemanı üretir; 0x13: x sıfır dışındaki 15 elemanın hepsini üretir. */
    @ParameterizedTest
    @CsvSource({
        "0x13, 15, true", "0x1F, 5, false", "0x11B, 51, false", "0x11D, 255, true", "0x3, 1, true",
        "0x4000000020000001, 1537228672809129301, false", "0x7FFFFFFFFFFFFEE5, 4611686018427387903, true"})
    void orderIsSmallestExponentGivingOne(long modulus, long order, boolean primitive) {
        PowersOfX powers = powers(modulus);

        assertEquals(OptionalLong.of(order), powers.order());
        assertEquals(primitive, powers.primitive());
        assertEquals(order + 1, powers.rowCount());
        assertEquals(Polynomial.ONE, powers.power(order));
    }

    /** f = x iken x ≡ 0 (mod f): kuvvetleri 1, 0, 0, … olur ve bir daha 1 olmaz. */
    @Test
    void zeroHasNoOrder() {
        PowersOfX powers = powers(0x2);

        assertEquals(OptionalLong.empty(), powers.order());
        assertFalse(powers.primitive());
        assertEquals(2, powers.rowCount());
        assertEquals(List.of(Polynomial.ONE, Polynomial.ZERO, Polynomial.ZERO),
                Stream.of(0L, 1L, 2L).map(powers::power).toList());
    }

    @Test
    void powersFollowEachOther() {
        PowersOfX powers = powers(0x13);

        assertEquals(List.of(1L, 2L, 4L, 8L, 3L, 6L, 12L, 11L, 5L, 10L, 7L, 14L, 15L, 13L, 9L, 1L),
                Stream.iterate(0L, e -> e < powers.rowCount(), e -> e + 1).map(e -> powers.power(e).bits()).toList());
    }

    /** x⁶¹ · x = x⁶² ≡ x²⁹ + 1; x^(2⁶² − 1) ise Fermat kuralından 1 olur. */
    @Test
    void powerReachesFarExponents() {
        PowersOfX powers = powers(0x4000000020000001L);

        assertEquals(new Polynomial(0x20000001), powers.power(62));
        assertEquals(Polynomial.ONE, powers.power(LARGEST_GROUP));
        assertEquals(Polynomial.X, powers.power(LARGEST_GROUP + 1));
    }

    @Test
    void negativeExponentIsRejected() {
        PowersOfX powers = powers(0x13);

        assertThrows(IllegalArgumentException.class, () -> powers.power(-1));
    }

    /** Derece ≤ 13 bütün cisimlerde: mertebe tek tek yürüyerek bulunanla, primitif sayıları yayımlanmış diziyle (A011260) aynı. */
    @Test
    void agreesWithWalkingUpToDegree13() {
        BitSet irreducible = IrreducibleSieve.upToDegree(13);
        int[] primitives = new int[14];
        for (int f = irreducible.nextSetBit(3); f >= 0; f = irreducible.nextSetBit(f + 1)) {
            PowersOfX powers = powers(f);

            assertEquals(OptionalLong.of(walk(f)), powers.order(), "f = " + f);
            if (powers.primitive()) {
                primitives[IrreducibleSieve.degree(f)]++;
            }
        }

        assertEquals("[0, 1, 1, 2, 2, 6, 6, 18, 16, 48, 60, 176, 144, 630]", Arrays.toString(primitives));
    }

    /** x ile çarpa çarpa 1 değerine dönene kadar atılan adım sayısı. */
    private static long walk(int f) {
        int top = Integer.highestOneBit(f);
        int value = 1;
        long steps = 0;
        do {
            value <<= 1;
            if ((value & top) != 0) {
                value ^= f;
            }
            steps++;
        } while (value != 1);
        return steps;
    }

    private static PowersOfX powers(long modulus) {
        return new PowersOfX(new GaloisField(new Polynomial(modulus)));
    }
}
