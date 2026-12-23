package g2fm.text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DigitsTest {

    @Test
    void countIsGroupedByThree() {
        assertEquals("0", Digits.count(0, Language.TURKISH));
        assertEquals("999", Digits.count(999, Language.TURKISH));
        assertEquals("1.024", Digits.count(1024, Language.TURKISH));
        assertEquals("4.611.686.018.427.387.904", Digits.count(1L << 62, Language.TURKISH));
        assertEquals("1,024", Digits.count(1024, Language.ENGLISH));
        assertEquals("4,611,686,018,427,387,904", Digits.count(1L << 62, Language.ENGLISH));
    }

    @Test
    void superscriptCoversEveryDigit() {
        assertEquals("⁶²", Digits.superscript(62));
        assertEquals("¹²³⁴⁵⁶⁷⁸⁹⁰", Digits.superscript(1234567890));
    }

    /** C₁₁₁ hem (1, 11) hem (11, 1) okunabilirdi; indislerden biri iki basamaklıysa araya virgül girer. */
    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            2  | 1  | ₂₁
            9  | 9  | ₉₉
            1  | 11 | ₁,₁₁
            11 | 1  | ₁₁,₁
            """)
    void indexStaysUnambiguous(int row, int column, String expected) {
        assertEquals(expected, Digits.index(row, column));
    }

    /** Ekranda 0. satır yoktur; 0 tabanlı indisi çevirmeyi unutan kod sessizce yanlış hücre yazmamalı. */
    @Test
    void negativeNumbersAndZeroIndexesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> Digits.superscript(-1));
        assertThrows(IllegalArgumentException.class, () -> Digits.index(0, 1));
        assertThrows(IllegalArgumentException.class, () -> Digits.index(1, 0));
    }
}
