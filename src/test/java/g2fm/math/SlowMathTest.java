package g2fm.math;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** Karşılaştırma ölçütünün kendisi de yayımlanmış değerlerle sınanır. */
class SlowMathTest {

    /** a, b, f, a · b mod f. İlk iki satır FIPS-197 belgesindendir. */
    static Stream<Arguments> knownProducts() {
        long sparse62 = 0x4000000020000001L;
        return Stream.of(
                arguments(0x57L, 0x83L, 0x11BL, 0xC1L),
                arguments(0x57L, 0x13L, 0x11BL, 0xFEL),
                arguments(0x123456789ABCDEFL, 0xFEDCBA987654321L, sparse62, 0x775CBD978B29238L),
                arguments(0x3FFFFFFFFFFFFFFFL, 0x3FFFFFFFFFFFFFFFL, sparse62, 0x2BFFFFFFEAAAAAAAL),
                arguments(0x2000000000000000L, 0x2L, sparse62, 0x20000001L));
    }

    @ParameterizedTest
    @MethodSource("knownProducts")
    void matchesPublishedProducts(long a, long b, long f, long expected) {
        assertEquals(expected, SlowMath.multiply(a, b, f));
    }
}
