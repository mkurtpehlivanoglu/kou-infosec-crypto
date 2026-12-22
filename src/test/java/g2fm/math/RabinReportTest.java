package g2fm.math;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import g2fm.math.RabinReport.GcdCheck;
import java.util.BitSet;
import java.util.List;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class RabinReportTest {

    @Test
    void irreduciblePolynomialPassesBothChecks() {
        RabinReport report = RabinReport.of(new Polynomial(0x13));

        assertEquals(polynomials(0x2, 0x4, 0x3, 0x5, 0x2), report.squares());
        assertEquals(List.of(new GcdCheck(2, 2, new Polynomial(0x1), Polynomial.ONE)), report.gcdChecks());
        assertTrue(report.finalCheckPassed());
        assertTrue(report.irreducible());
    }

    /** x⁵ + x⁴ + 1 = (x² + x + 1)(x³ + x + 1): ikinci adım bunu yakalayamaz, çünkü 2 ve 3 sayıları 5 sayısını bölmez. */
    @Test
    void onlyFinalCheckCatchesFactorsOfOtherDegrees() {
        RabinReport report = RabinReport.of(new Polynomial(0x31));

        assertTrue(report.gcdChecks().stream().allMatch(GcdCheck::passed));
        assertEquals(polynomials(0x2, 0x4, 0x10, 0x1F, 0x19, 0xD), report.squares());
        assertFalse(report.finalCheckPassed());
        assertFalse(report.irreducible());
    }

    /** Kararı dışarıdan değiştirmenin yolu yoktur: elle rapor kurulamaz, listeleri de değiştirilemez. */
    @Test
    void reportCannotBeForged() {
        RabinReport report = RabinReport.of(new Polynomial(0x13));

        assertEquals(0, RabinReport.class.getConstructors().length);
        assertThrows(UnsupportedOperationException.class, () -> report.squares().clear());
        assertThrows(UnsupportedOperationException.class, () -> report.gcdChecks().clear());
    }

    @Test
    void gcdCheckCatchesFactorOfDividingDegree() {
        RabinReport report = RabinReport.of(new Polynomial(0x11));

        assertEquals(List.of(new GcdCheck(2, 2, new Polynomial(0x3), new Polynomial(0x3))), report.gcdChecks());
        assertFalse(report.gcdChecks().getFirst().passed());
        assertFalse(report.irreducible());
    }

    /** n = 12 için asal bölenler 2 ve 3, denetlenen üsler 6 ve 4. */
    @Test
    void everyPrimeDivisorOfDegreeIsChecked() {
        List<GcdCheck> checks = RabinReport.of(new Polynomial(0x1053)).gcdChecks();

        assertEquals(List.of(2, 3), checks.stream().map(GcdCheck::prime).toList());
        assertEquals(List.of(6, 4), checks.stream().map(GcdCheck::k).toList());
    }

    @ParameterizedTest
    @ValueSource(longs = {0x2, 0x3})
    void firstDegreePolynomialsNeedNoGcdCheck(long bits) {
        RabinReport report = RabinReport.of(new Polynomial(bits));

        assertEquals(List.of(), report.gcdChecks());
        assertTrue(report.irreducible());
    }

    @ParameterizedTest
    @ValueSource(longs = {0, 1})
    void constantsAreRejected(long bits) {
        Polynomial constant = new Polynomial(bits);

        assertThrows(IllegalArgumentException.class, () -> RabinReport.of(constant));
    }

    @Test
    void agreesWithSieveUpToDegree13() {
        BitSet expected = IrreducibleSieve.upToDegree(13);

        for (int bits = 2; bits < 2 << 13; bits++) {
            assertEquals(expected.get(bits), RabinReport.of(new Polynomial(bits)).irreducible(), "polinom " + bits);
        }
    }

    /** En büyük derecede bilinen iki indirgenemez ve bir indirgenebilir polinom. */
    @Test
    void worksAtLargestDegree() {
        assertTrue(RabinReport.of(new Polynomial(0x4000000020000001L)).irreducible());
        assertTrue(RabinReport.of(new Polynomial(0x7FFFFFFFFFFFFEE5L)).irreducible());
        assertFalse(RabinReport.of(new Polynomial(0x7FFFFFFFFFFFFFFFL)).irreducible());
    }

    private static List<Polynomial> polynomials(long... bits) {
        return LongStream.of(bits).mapToObj(Polynomial::new).toList();
    }
}
