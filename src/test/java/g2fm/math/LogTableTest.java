package g2fm.math;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;
import java.util.List;
import java.util.OptionalInt;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class LogTableTest {

    @Test
    void primitiveXGivesEveryNonzeroElementAnExponent() {
        assertEquals(exponents(-1, 0, 1, 4, 2, 8, 5, 10, 3, 14, 9, 7, 6, 13, 11, 12), allExponents(0x13));
    }

    /** 0x1F: x⁵ = 1 olduğu için yalnızca beş elemanın üssü vardır. */
    @Test
    void elementsOutsidePowersOfXHaveNoExponent() {
        assertEquals(exponents(-1, 0, 1, -1, 2, -1, -1, -1, 3, -1, -1, -1, -1, -1, -1, 4), allExponents(0x1F));
    }

    /** f = x iken x⁰ = 1 ve x¹ = 0 olur; sıfırın üssü yine de yazılmaz, çünkü x², x³ de sıfırdır. */
    @Test
    void zeroNeverHasAnExponent() {
        assertEquals(exponents(-1, 0), allExponents(0x2));
    }

    /** Tablo, kuvvet almanın tersidir; mertebe kadar farklı eleman üs alır. */
    @ParameterizedTest
    @MethodSource
    void invertsPowersOfX(GaloisField field) {
        PowersOfX powers = new PowersOfX(field);
        LogTable table = new LogTable(field);

        for (int e = 0; e < powers.order().orElseThrow(); e++) {
            assertEquals(OptionalInt.of(e), table.exponentOf(powers.power(e)));
        }
        assertEquals(powers.order().orElseThrow(), LongStream.range(0, field.size())
                .filter(i -> table.exponentOf(field.elementAt(i)).isPresent()).count());
    }

    private static List<GaloisField> invertsPowersOfX() {
        return List.of(new GaloisField(new Polynomial(0x11B)), new GaloisField(new Polynomial(0x1053)), Fields.ofDegree(LogTable.MAX_M));
    }

    @Test
    void largerFieldsAndForeignElementsAreRejected() {
        GaloisField tooLarge = Fields.ofDegree(LogTable.MAX_M + 1);
        LogTable table = new LogTable(new GaloisField(new Polynomial(0x13)));

        assertThrows(IllegalArgumentException.class, () -> new LogTable(tooLarge));
        assertThrows(IllegalArgumentException.class, () -> table.exponentOf(new Polynomial(0x10)));
    }

    /** Bütün elemanların üsleri, değer sırasıyla. */
    private static List<OptionalInt> allExponents(long modulus) {
        GaloisField field = new GaloisField(new Polynomial(modulus));
        LogTable table = new LogTable(field);
        return LongStream.range(0, field.size()).mapToObj(i -> table.exponentOf(field.elementAt(i))).toList();
    }

    /** −1, üssü olmayan eleman demektir. */
    private static List<OptionalInt> exponents(int... values) {
        return Arrays.stream(values).mapToObj(v -> v < 0 ? OptionalInt.empty() : OptionalInt.of(v)).toList();
    }
}
