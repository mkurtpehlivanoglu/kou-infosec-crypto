package g2fm.math;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class GaloisFieldTest {

    private static final GaloisField AES = field(0x11B);

    static Stream<GaloisField> fieldsUpToDegree4() {
        return fieldsUpToDegree(4);
    }

    static Stream<GaloisField> fieldsUpToDegree8() {
        return fieldsUpToDegree(8);
    }

    private static Stream<GaloisField> fieldsUpToDegree(int degree) {
        return IrreducibleSieve.upToDegree(degree).stream().mapToObj(GaloisFieldTest::field);
    }

    @ParameterizedTest
    @ValueSource(longs = {0, 1, 0x11, 0x31})
    void constantAndReducibleModuliAreRejected(long bits) {
        Polynomial modulus = new Polynomial(bits);

        assertThrows(IllegalArgumentException.class, () -> new GaloisField(modulus));
    }

    /** m = 1 iken x cismin elemanı değildir: f = x ise 0, f = x + 1 ise 1 olur. */
    @Test
    void xIsReducedInSmallestFields() {
        assertEquals(List.of(Polynomial.ZERO, Polynomial.ONE, Polynomial.X, Polynomial.X),
                List.of(field(0x2).x(), field(0x3).x(), field(0x7).x(), AES.x()));
    }

    @Test
    void sizeIsPowerOfTwo() {
        assertEquals(8, AES.m());
        assertEquals(256, AES.size());
        assertEquals(0x4000000000000000L, field(0x4000000020000001L).size());
    }

    @Test
    void elementsAreDistinctAndInValueOrder() {
        GaloisField field = field(0x409);

        List<Polynomial> elements = elements(field);

        assertEquals(1024, elements.stream().distinct().count());
        assertEquals(Polynomial.ZERO, elements.getFirst());
        assertEquals(new Polynomial(1023), elements.getLast());
        assertTrue(elements.stream().allMatch(field::contains));
    }

    @ParameterizedTest
    @ValueSource(longs = {-1, 256})
    void indexOutsideFieldIsRejected(long index) {
        assertThrows(IllegalArgumentException.class, () -> AES.elementAt(index));
    }

    @Test
    void operationsRejectNonMembers() {
        Polynomial outside = new Polynomial(0x100);

        assertFalse(AES.contains(outside));
        assertThrows(IllegalArgumentException.class, () -> AES.add(outside, Polynomial.ONE));
        assertThrows(IllegalArgumentException.class, () -> AES.add(Polynomial.ONE, outside));
        assertThrows(IllegalArgumentException.class, () -> AES.multiply(outside, Polynomial.ONE));
        assertThrows(IllegalArgumentException.class, () -> AES.multiply(Polynomial.ONE, outside));
    }

    /** FIPS-197 belgesindeki örnekler. */
    @Test
    void matchesPublishedAesValues() {
        assertEquals(new Polynomial(0xD4), AES.add(new Polynomial(0x57), new Polynomial(0x83)));
        assertEquals(new Polynomial(0xC1), AES.multiply(new Polynomial(0x57), new Polynomial(0x83)));
        assertEquals(new Polynomial(0xFE), AES.multiply(new Polynomial(0x57), new Polynomial(0x13)));
    }

    /** Cisim olmanın tanımı: birleşme, dağılma ve sıfır dışındaki her elemanın tersi. */
    @ParameterizedTest
    @MethodSource("fieldsUpToDegree4")
    void fieldLawsHold(GaloisField field) {
        List<Polynomial> elements = elements(field);
        for (Polynomial a : elements) {
            for (Polynomial b : elements) {
                assertEquals(field.multiply(a, b), field.multiply(b, a));
                for (Polynomial c : elements) {
                    assertEquals(field.multiply(field.multiply(a, b), c), field.multiply(a, field.multiply(b, c)));
                    assertEquals(field.multiply(a, field.add(b, c)), field.add(field.multiply(a, b), field.multiply(a, c)));
                }
            }
            assertTrue(a.isZero() || elements.stream().anyMatch(b -> field.multiply(a, b).equals(Polynomial.ONE)));
        }
    }

    /** Küçük Fermat teoreminin cisim karşılığı: a^(2^m) = a. */
    @ParameterizedTest
    @MethodSource("fieldsUpToDegree8")
    void everyElementReturnsAfterMSquarings(GaloisField field) {
        elements(field).forEach(a -> assertEquals(a, squared(field, a, field.m())));
    }

    @Test
    void randomElementsReturnAfterMSquaringsInLargestField() {
        GaloisField field = field(0x4000000020000001L);
        Random random = new Random(3);
        for (int i = 0; i < 200; i++) {
            Polynomial a = field.elementAt(random.nextLong(field.size()));

            assertEquals(a, squared(field, a, field.m()));
        }
    }

    /** f = x geçerli bir cisimdir: {0, 1}. x bu cismin elemanı değildir. */
    @Test
    void modulusXGivesTwoElements() {
        GaloisField field = field(0x2);

        assertEquals(List.of(Polynomial.ZERO, Polynomial.ONE), elements(field));
        assertEquals(Polynomial.ZERO, field.add(Polynomial.ONE, Polynomial.ONE));
        assertEquals(Polynomial.ONE, field.multiply(Polynomial.ONE, Polynomial.ONE));
        assertFalse(field.contains(Polynomial.X));
    }

    private static GaloisField field(long modulus) {
        return new GaloisField(new Polynomial(modulus));
    }

    private static List<Polynomial> elements(GaloisField field) {
        return LongStream.range(0, field.size()).mapToObj(field::elementAt).toList();
    }

    private static Polynomial squared(GaloisField field, Polynomial a, int times) {
        Polynomial power = a;
        for (int i = 0; i < times; i++) {
            power = field.multiply(power, power);
        }
        return power;
    }
}
