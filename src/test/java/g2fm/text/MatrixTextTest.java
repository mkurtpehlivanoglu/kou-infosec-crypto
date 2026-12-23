package g2fm.text;

import static org.junit.jupiter.api.Assertions.assertEquals;

import g2fm.math.GaloisField;
import g2fm.math.Matrix;
import g2fm.math.MatrixProduct;
import g2fm.math.Polynomial;
import java.util.Collections;
import java.util.List;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;

class MatrixTextTest {

    private static final GaloisField FIELD = new GaloisField(new Polynomial(0x13));

    @Test
    void namesSizeAndResult() {
        Matrix column = column(0xB, 0x4, 0xA, 0x8);

        assertEquals("4 × 1", MatrixText.size(column));
        assertEquals("C = A × B (4 × 1)", MatrixText.resultTitle(column));
    }

    /** Kopyalanan matris kutuya yapıştırılınca aynı matris okunur (N9). */
    @Test
    void typedMatrixIsReadBack() throws InputException {
        Matrix matrix = new Matrix(List.of(List.of(new Polynomial(0xB), new Polynomial(0)), List.of(new Polynomial(10), new Polynomial(1))));

        assertEquals("0xB 0x0\n0xA 0x1", MatrixText.typed(matrix, 4));
        assertEquals(matrix, new MatrixParser("A", FIELD, Language.TURKISH).parse(MatrixText.typed(matrix, 4)).value());
    }

    /** İndisler 1'den başlar; biri 9'dan büyükse araya virgül girer (F14). */
    @Test
    void namesCellsFromOne() {
        assertEquals("C₁₁ = 1. satır · 1. sütun", MatrixText.cellTitle(0, 0, Language.TURKISH));
        assertEquals("C₂₁ = 2. satır · 1. sütun", MatrixText.cellTitle(1, 0, Language.TURKISH));
        assertEquals("C₁,₁₁ = 1. satır · 11. sütun", MatrixText.cellTitle(0, 10, Language.TURKISH));
        assertEquals("A₂₃·B₃₁", MatrixText.termName(1, 2, 0));
        assertEquals("2. satır, 1. sütun: 0x4", MatrixText.spokenCell(1, 0, "0x4", Language.TURKISH));
        assertEquals("C₂₁ = x³ + 1", MatrixText.cellPolynomial(1, 0, new Polynomial(0x9), 4));
    }

    @Test
    void writesTermsAndSum() {
        MatrixProduct product = MatrixProduct.of(FIELD, new Matrix(List.of(List.of(new Polynomial(2), new Polynomial(3)))),
                column(0xD, 0x1));
        List<MatrixProduct.Term> terms = product.terms(0, 0);

        assertEquals("0x2 · 0xD", MatrixText.factors(terms.getFirst(), 4));
        assertEquals("0x9 ⊕ 0x3", MatrixText.sum(terms, 4, 4));
    }

    /** Uzun toplam alt satırlara bölünür; tek satır olsaydı 16 × 16 matriste kartın sütununu genişletip sonuçları dışarı iterdi. */
    @Test
    void longSumIsBrokenIntoLines() {
        Matrix ones = new Matrix(List.of(Collections.nCopies(5, Polynomial.ONE)));
        MatrixProduct product = MatrixProduct.of(FIELD, ones, column(1, 1, 1, 1, 1));

        assertEquals("0x1 ⊕ 0x1 ⊕\n0x1 ⊕ 0x1 ⊕\n0x1", MatrixText.sum(product.terms(0, 0), 4, 2));
        assertEquals("0x1 ⊕ 0x1 ⊕ 0x1 ⊕ 0x1 ⊕ 0x1", MatrixText.sum(product.terms(0, 0), 4, 5));
    }

    private static Matrix column(long... values) {
        return new Matrix(LongStream.of(values).mapToObj(v -> List.of(new Polynomial(v))).toList());
    }
}
