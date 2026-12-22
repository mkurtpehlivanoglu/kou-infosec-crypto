package g2fm.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Beklenen değerler pencere boyundan türetilir; sınır değişince test de onunla değişir. */
class RowWindowTest {

    private static final int MAX = RowWindow.MAX_ROWS;
    private static final long HUGE = 1L << 62;

    @Test
    void smallRangeIsShownWhole() {
        assertWindow(0, 16, new RowWindow(0, 16), 0);
        assertWindow(15, 16, new RowWindow(0, 16), 15);
        assertWindow(MAX - 1, MAX, new RowWindow(0, MAX), MAX - 1);
    }

    @Test
    void targetIsCenteredInHugeRange() {
        assertWindow(1L << 40, HUGE, new RowWindow((1L << 40) - MAX / 2, MAX), MAX / 2);
    }

    /** Pencere aralığın iki ucunda da dışarı taşmaz. */
    @Test
    void windowStaysInsideRange() {
        assertWindow(0, MAX + 1L, new RowWindow(0, MAX), 0);
        assertWindow(MAX, MAX + 1L, new RowWindow(1, MAX), MAX - 1);
        assertWindow(HUGE - 1, HUGE, new RowWindow(HUGE - MAX, MAX), MAX - 1);
    }

    private static void assertWindow(long target, long total, RowWindow expected, int expectedRow) {
        RowWindow window = RowWindow.around(target, total);

        assertEquals(expected, window);
        assertEquals(expectedRow, window.rowOf(target));
    }
}
