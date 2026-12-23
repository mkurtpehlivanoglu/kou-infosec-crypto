package g2fm.text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import g2fm.math.GaloisField;
import g2fm.math.Matrix;
import g2fm.math.Polynomial;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Gereksinimler 4.2 tablosu, satır satır. */
class MatrixParserTest {

    private static final int LIMIT = MatrixParser.MAX_SIZE;

    private final MatrixParser parser = new MatrixParser("A", new GaloisField(new Polynomial(0x13)), Language.TURKISH);

    @ParameterizedTest
    @ValueSource(strings = {"1 2\n3 4", "1 2;3 4", "1 2;\n3 4;", "1,2\n3,4", "1, 2\n3, 4", "1 2\n\n3 4\n", "1\t2\n3\t4",
        "1 2\r\n3 4", "  1   2 \n 3 4  ", "1 2 ; 3 4", "1 2\r3 4", "1 2\u000B3 4", "1 2\u20283 4", "1\t2;3\t4", "1 \t 2\n3 4", "1, 2; 3 4", "1\t2;\t3\t4", "1\t2;3, 4",
        "1 2;3 4;\t"})
    void rowsAreSeparatedByNewLineOrSemicolon(String text) throws InputException {
        assertEquals(matrix(new long[][] {{1, 2}, {3, 4}}), parser.parse(text).value());
    }

    /** Hiçbir eleman + ile başlamaz; bu yüzden + çevresindeki boşluk iki elemanı ayıramaz (K7). */
    @Test
    void plusJoinsTerms() throws InputException {
        assertEquals(matrix(new long[][] {{3}}), parser.parse("x +1").value());
        assertEquals(matrix(new long[][] {{3, 4}}), parser.parse("x + 1 x^2").value());
        assertEquals(matrix(new long[][] {{3, 4}}), parser.parse("x+1, x^2").value());
    }

    /** Boşluk her zaman ayraçtır; x^1 0 sessizce x¹⁰ okunmaz (K5). */
    @Test
    void spaceSeparatesCells() throws InputException {
        assertEquals(matrix(new long[][] {{2, 0}}), parser.parse("x^1 0").value());
    }

    @Test
    void decimalZeroOneValuesGetOneNote() throws InputException {
        Parsed<Matrix> parsed = parser.parse("10 11");

        assertEquals(matrix(new long[][] {{10, 11}}), parsed.value());
        assertEquals(Optional.of("\"10\" gibi değerler onluk okundu. İkilik için 0b10 yaz."),
                parsed.note());
        assertEquals(Optional.empty(), parser.parse("0b10 3").note());
    }

    @Test
    void commaLeavesNoCellEmpty() {
        assertEquals("A matrisi, 1. satır, 2. sütun: değer yok.", messageFor("1,,2"));
        assertEquals("A matrisi, 1. satır, 3. sütun: değer yok.", messageFor("1,2,"));
        assertEquals("A matrisi, 1. satır, 1. sütun: değer yok.", messageFor(",1"));
    }

    /** Excel hücreleri sekmeyle ayırır; boş hücre sessizce atlansaydı sağındaki değerler bir sütun kayardı. */
    @Test
    void tabLeavesNoCellEmpty() {
        assertEquals("A matrisi, 1. satır, 2. sütun: değer yok.", messageFor("1\t\t2"));
        assertEquals("A matrisi, 2. satır, 1. sütun: değer yok.", messageFor("1\t2\n\t3"));
        assertEquals("A matrisi, 1. satır, 2. sütun: \"2 3\" içinde boşluk var. Boşluk yalnızca + işaretinin çevresinde olabilir.",
                messageFor("1\t2 3"));
    }

    /** Ayraç her matris satırında ayrı seçilir; başka satırdaki virgül, sekmeyle bırakılan boş hücreyi gizleyemez. */
    @Test
    void commaInAnotherRowDoesNotHideEmptyCell() {
        assertEquals("A matrisi, 1. satır, 2. sütun: değer yok.", messageFor("1\t\t2; 3, 4"));
        assertEquals("A matrisi, 2. satır, 2. sütun: değer yok.", messageFor("1,2;3\t\t4"));
    }

    /** Excel'in boş satırı yalnızca sekmelerdir. Atlansaydı 3 × 3 seçim haber verilmeden 2 × 3 olurdu. */
    @Test
    void emptySpreadsheetRowIsNotSkipped() {
        assertEquals("A matrisi, 2. satır, 1. sütun: değer yok.", messageFor("1\t2\t3\n\t\t\n4\t5\t6"));
    }

    /** Hücre, tek değer kutusuyla aynı kurallardan geçer: yazıldığı gibi alıntılanır ve uzunluğu yazıldığı gibi ölçülür. */
    @Test
    void cellIsReadAsWritten() {
        assertEquals("A matrisi, 1. satır, 1. sütun: \"x + + 1\" içinde eksik terim var. Her + işaretinin iki yanında bir terim olmalı.",
                messageFor("x + + 1"));
        assertEquals("A matrisi, 1. satır, 1. sütun: Girdi çok uzun: 1041 karakter var, en çok 1000 olabilir.",
                messageFor("0 + ".repeat(260) + "1"));
    }

    /** Süre boşluk sayısının karesiyle büyüseydi yapıştırılan bir metin pencereyi dondururdu. */
    @Test
    void longBlanksAreReadQuickly() {
        for (String text : List.of("1" + " ".repeat(100_000) + "2", "1 2;" + "\t".repeat(100_000))) {
            assertEquals(matrix(new long[][] {{1, 2}}),
                    assertTimeoutPreemptively(Duration.ofSeconds(1), () -> parser.parse(text)).value());
        }
    }

    /** İleti hücrenin yerini söyler; satır numarası atlanan boş metin satırlarını saymaz. */
    @Test
    void cellErrorsTellWhere() {
        assertEquals("A matrisi, 1. satır, 2. sütun: \"2 3\" içinde boşluk var. Boşluk yalnızca + işaretinin çevresinde olabilir.",
                messageFor("1, 2 3"));
        assertEquals("A matrisi, 1. satır, 2. sütun: \"-2\" içinde eksi işareti var. Elemanlar negatif olmaz; GF(2) üzerinde "
                + "çıkarma yerine + yazılır.", messageFor("1 -2"));
        assertEquals("A matrisi, 1. satır, 2. sütun: x⁴ (0x10) bu cismin elemanı değil: derecesi 4, en çok 3 olabilir.",
                messageFor("1 x^4"));
        assertEquals("A matrisi, 2. satır, 2. sütun: \"zz\" okunamadı. Polinom (x^3+x+1), onaltılık (0xB), ikilik (0b1011) ya da "
                + "onluk (11) yaz.", messageFor("1 2\n\n3 zz"));
        assertEquals("A matrisi, 1. satır, 2. sütun: \"F\" okunamadı. Onaltılık için 0xF yaz.", messageFor("1 F"));
    }

    @Test
    void semicolonLeavesNoRowEmpty() {
        assertEquals("A matrisi, 2. satır boş.", messageFor("1 2;;3 4"));
        assertEquals("A matrisi, 1. satır boş.", messageFor(";1 2"));
        assertEquals("A matrisi, 2. satır boş.", messageFor("1 2\n;\n3 4"));
        // Sondaki tek ";" yok sayılır, ikincisi boş bir satır açar.
        assertEquals("A matrisi, 2. satır boş.", messageFor("1 2;;"));
        assertEquals("A matrisi, 3. satır boş.", messageFor("1 2\n3 4; ;"));
    }

    @Test
    void rowsMustHaveEqualLength() {
        assertEquals("A matrisi: 1. satırda 2, 2. satırda 1 eleman var; satırlar eşit uzunlukta olmalı.", messageFor("1 2\n3"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  ", "\n\n", "\t\r\n"})
    void emptyMatrixIsRejected(String text) {
        assertEquals("A matrisi boş. En az bir satır yaz.", messageFor(text));
    }

    /** Boyut, hücreler okunmadan denetlenir; büyük bir yapıştırmada ilk hatalı hücre değil asıl sorun söylenir. */
    @Test
    void sizeIsCheckedBeforeCells() {
        assertEquals("A matrisi çok büyük: " + (LIMIT + 1) + " satır var, en çok " + LIMIT + " olabilir.",
                messageFor(String.join("\n", IntStream.rangeClosed(0, LIMIT).mapToObj(i -> "abc").toList())));
        assertEquals("A matrisi çok büyük: " + (LIMIT + 1) + " sütun var, en çok " + LIMIT + " olabilir.",
                messageFor(IntStream.rangeClosed(0, LIMIT).mapToObj(i -> "abc").collect(Collectors.joining(" "))));
    }

    @Test
    void largestMatrixIsAccepted() throws InputException {
        String row = IntStream.range(0, LIMIT).mapToObj(i -> "0xF").collect(Collectors.joining(" "));
        Matrix matrix = parser.parse(String.join(";", IntStream.range(0, LIMIT).mapToObj(i -> row).toList())).value();

        assertEquals(LIMIT, matrix.rowCount());
        assertEquals(LIMIT, matrix.columnCount());
    }

    @Test
    void sizesMustFitForProduct() throws InputException {
        Matrix twoByThree = parser.parse("1 2 3\n4 5 6").value();
        Matrix twoByTwo = parser.parse("1 2\n3 4").value();

        assertEquals("Boyutlar uyumsuz: A 2 × 3, B 2 × 2. A matrisinin sütun sayısı (3), B matrisinin satır sayısına (2) eşit olmalı.",
                assertThrows(InputException.class, () -> MatrixParser.requireMultipliable(twoByThree, twoByTwo, Language.TURKISH)).getMessage());
        MatrixParser.requireMultipliable(twoByTwo, twoByThree, Language.TURKISH);
    }

    /** Ad iletiden gelir; iki kutu aynı sınıfı kullanır. */
    @Test
    void nameComesFromBox() {
        assertEquals("B matrisi boş. En az bir satır yaz.",
                assertThrows(InputException.class, () -> new MatrixParser("B", new GaloisField(new Polynomial(0x13)), Language.TURKISH).parse(""))
                        .getMessage());
    }

    private String messageFor(String text) {
        return assertThrows(InputException.class, () -> parser.parse(text)).getMessage();
    }

    private static Matrix matrix(long[][] rows) {
        return new Matrix(Arrays.stream(rows).map(row -> LongStream.of(row).mapToObj(Polynomial::new).toList()).toList());
    }
}
