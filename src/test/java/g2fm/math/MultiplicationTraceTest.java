package g2fm.math;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import g2fm.math.MultiplicationTrace.Step;
import java.util.List;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;

class MultiplicationTraceTest {

    private static final GaloisField AES = new GaloisField(new Polynomial(0x11B));

    /** FIPS-197: 0x57 · 0x83 = 0xC1. Kaydırılan sütunun ilk beş değeri de belgede yazar. */
    @Test
    void recordsEveryShiftAndPartialSum() {
        List<Step> steps = MultiplicationTrace.steps(AES, new Polynomial(0x57), new Polynomial(0x83));

        assertEquals(IntStream.range(0, 8).boxed().toList(), column(steps, Step::index));
        assertEquals(List.of(true, true, false, false, false, false, false, true), column(steps, Step::bit));
        assertEquals(polynomials(0x57, 0xAE, 0x47, 0x8E, 0x07, 0x0E, 0x1C, 0x38), column(steps, Step::shifted));
        assertEquals(polynomials(0x57, 0xF9, 0xF9, 0xF9, 0xF9, 0xF9, 0xF9, 0xC1), column(steps, Step::partialSum));
    }

    /** Anlatılan yolun son ara toplamı, cismin çarpmasının sonucudur. */
    @Test
    void lastPartialSumIsProductForEveryDegree() {
        Random random = new Random(4);
        for (int m = 1; m <= Polynomial.MAX_DEGREE; m++) {
            GaloisField field = randomField(random, m);
            for (int i = 0; i < 20; i++) {
                Polynomial a = field.elementAt(random.nextLong(field.size()));
                Polynomial b = field.elementAt(random.nextLong(field.size()));

                List<Step> steps = MultiplicationTrace.steps(field, a, b);

                assertEquals(m, steps.size());
                assertEquals(field.multiply(a, b), steps.getLast().partialSum());
            }
        }
    }

    @Test
    void stepsCannotBeChanged() {
        List<Step> steps = MultiplicationTrace.steps(AES, Polynomial.ONE, Polynomial.ONE);

        assertThrows(UnsupportedOperationException.class, steps::clear);
    }

    @Test
    void nonMembersAreRejected() {
        Polynomial outside = new Polynomial(0x100);

        assertThrows(IllegalArgumentException.class, () -> MultiplicationTrace.steps(AES, outside, Polynomial.ONE));
        assertThrows(IllegalArgumentException.class, () -> MultiplicationTrace.steps(AES, Polynomial.ONE, outside));
    }

    private static GaloisField randomField(Random random, int m) {
        while (true) {
            Polynomial f = new Polynomial((1L << m) | random.nextLong(1L << m));
            if (RabinReport.of(f).irreducible()) {
                return new GaloisField(f);
            }
        }
    }

    private static <T> List<T> column(List<Step> steps, Function<Step, T> value) {
        return steps.stream().map(value).toList();
    }

    private static List<Polynomial> polynomials(long... bits) {
        return LongStream.of(bits).mapToObj(Polynomial::new).toList();
    }
}
