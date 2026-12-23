package g2fm.text;

import static org.junit.jupiter.api.Assertions.assertEquals;

import g2fm.math.GaloisField;
import g2fm.math.LogTable;
import g2fm.math.Polynomial;
import g2fm.math.PowersOfX;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ElementsTextTest {

    @Test
    void elementsNoteTellsCountAndHowToReadBits() {
        assertEquals("16 eleman. Bitlerde en soldaki basamak en yüksek derecenin katsayısıdır.",
                ElementsText.elements(field(0x13), Language.TURKISH));
    }

    /** Üs sütunu kalkınca sebebi yazılır (F8). */
    @Test
    void elementsNoteExplainsMissingExponents() {
        assertEquals("4.611.686.018.427.387.904 eleman. Bitlerde en soldaki basamak en yüksek derecenin katsayısıdır. "
                        + "Üs sütunu yalnızca m ≤ " + LogTable.MAX_M + " iken gösterilir: üsler bir tablodan okunur, "
                        + "tablo da cisimdeki eleman sayısı kadar yer tutar.",
                ElementsText.elements(field(0x4000000020000001L), Language.TURKISH));
    }

    /** Mertebe ve primitiflik her cisimde yazılır (F9). f(x) = x için mertebe yoktur (F4). */
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "0x13 | Satırdan satıra x ile çarpılır; x⁴ ≡ x + 1 (mod f). "
            + "Mertebe 15: sıfır dışındaki her eleman çıkar, x primitiftir.",
        "0x1F | Satırdan satıra x ile çarpılır; x⁴ ≡ x³ + x² + x + 1 (mod f). "
            + "Mertebe 5: sıfır dışındaki 15 elemandan yalnızca 5 tanesi çıkar, x primitif değildir.",
        "0x3 | Satırdan satıra x ile çarpılır; x ≡ 1 (mod f). "
            + "Mertebe 1: sıfır dışındaki her eleman çıkar, x primitiftir.",
        "0x2 | Bu cisimde x ≡ 0 (mod f), yani x sıfır elemanıdır. "
            + "Sıfırın kuvvetleri 1 değerine dönmez: x'in mertebesi yoktur, x primitif değildir."})
    void powersNoteTellsOrderAndPrimitivity(long modulus, String expected) {
        GaloisField field = field(modulus);

        assertEquals(expected, ElementsText.powers(field, new PowersOfX(field), Language.TURKISH));
    }

    /** Yoğun bir polinomun kuralı dar sütunda sekiz satır tutup tabloyu ekrandan iterdi. */
    @Test
    void powersNoteIsShortInLargeField() {
        GaloisField field = field(0x7FFFFFFFFFFFFEE5L);

        assertEquals("Satırdan satıra x ile çarpılır (mod f). "
                        + "Mertebe 4.611.686.018.427.387.903: sıfır dışındaki her eleman çıkar, x primitiftir.",
                ElementsText.powers(field, new PowersOfX(field), Language.TURKISH));
    }

    @Test
    void countsAreGroupedInSentences() {
        GaloisField field = field(0x1100B);

        assertEquals("Tabloda aynı anda 65.536 satır durur.", ElementsText.window(65536, Language.TURKISH));
        assertEquals("65.536 eleman.", ElementsText.elements(field, Language.TURKISH).substring(0, 14));
    }

    @Test
    void writesPower() {
        assertEquals("x⁰", ElementsText.power(0));
        assertEquals("x¹", ElementsText.power(1));
        assertEquals("x⁴⁶¹¹⁶⁸⁶⁰¹⁸⁴²⁷³⁸⁷⁹⁰³", ElementsText.power(4611686018427387903L));
    }

    /** Sıfırın üssü olamaz; x'in kuvveti olmayan elemanın üssü yoktur. İkisi ayrı yazılır (F6). */
    @ParameterizedTest
    @CsvSource({"0x13, 0, —", "0x13, 1, x⁰", "0x13, 3, x⁴", "0x1F, 3, kuvvet değil", "0x1F, 15, x⁴", "0x2, 1, x⁰"})
    void writesExponentOfElement(long modulus, long element, String expected) {
        assertEquals(expected, ElementsText.exponent(new LogTable(field(modulus)), new Polynomial(element), Language.TURKISH));
    }

    private static GaloisField field(long modulus) {
        return new GaloisField(new Polynomial(modulus));
    }
}
