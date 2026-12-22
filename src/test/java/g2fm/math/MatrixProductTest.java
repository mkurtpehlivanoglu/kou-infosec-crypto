package g2fm.math;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import g2fm.math.MatrixProduct.Term;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;

class MatrixProductTest {

    private static final GaloisField GF16 = new GaloisField(new Polynomial(0x13));
    private static final GaloisField AES = new GaloisField(new Polynomial(0x11B));
    private static final long T = 0x4000000020000001L;
    private static final long[][] MIX_COLUMNS = {{2, 3, 1, 1}, {1, 2, 3, 1}, {1, 1, 2, 3}, {3, 1, 1, 2}};

    /** Uygulamanın açılış örneği. */
    @Test
    void multipliesMatrixByColumn() {
        MatrixProduct product = MatrixProduct.of(GF16, matrix(MIX_COLUMNS), column(0xD, 0x1, 0x5, 0x4));

        assertEquals(column(0xB, 0x4, 0xA, 0x8), product.result());
        assertEquals(List.of(term(2, 0xD, 9), term(3, 1, 3), term(1, 5, 5), term(1, 4, 4)), product.terms(0, 0));
    }

    /** FIPS-197, MixColumns: db 13 53 45 sütunu 8e 4d a1 bc olur. */
    @Test
    void matchesPublishedMixColumnsExample() {
        assertEquals(column(0x8E, 0x4D, 0xA1, 0xBC),
                MatrixProduct.of(AES, matrix(MIX_COLUMNS), column(0xDB, 0x13, 0x53, 0x45)).result());
    }

    /** Satır soldaki matristen, sütun sağdakinden gelir. */
    @Test
    void combinesRowOfLeftWithColumnOfRight() {
        MatrixProduct product = MatrixProduct.of(
                GF16, matrix(new long[][] {{1, 2}, {3, 4}}), matrix(new long[][] {{5, 6}, {7, 8}}));

        assertEquals(matrix(new long[][] {{0xB, 0x5}, {0x0, 0xC}}), product.result());
        assertEquals(List.of(term(1, 6, 6), term(2, 8, 3)), product.terms(0, 1));
        assertEquals(List.of(term(3, 5, 0xF), term(4, 7, 0xF)), product.terms(1, 0));
    }

    /** Boyutları farklı matrislerde, en büyük cisimde, bağımsız hesapla karşılaştırılır. */
    @Test
    void agreesWithSlowMathInLargestField() {
        GaloisField field = new GaloisField(new Polynomial(T));
        Random random = new Random(5);
        for (int repeat = 0; repeat < 20; repeat++) {
            long[][] left = random(random, 5, 3);
            long[][] right = random(random, 3, 4);

            assertEquals(matrix(slowProduct(left, right)), MatrixProduct.of(field, matrix(left), matrix(right)).result());
        }
    }

    @Test
    void termsCannotBeChanged() {
        List<Term> terms = MatrixProduct.of(GF16, column(2), column(3)).terms(0, 0);

        assertThrows(UnsupportedOperationException.class, terms::clear);
    }

    @Test
    void rejectsMismatchedSizesAndForeignElements() {
        Matrix twoByThree = matrix(new long[][] {{1, 2, 3}, {4, 5, 6}});
        Matrix twoByTwo = matrix(new long[][] {{1, 2}, {3, 4}});

        assertThrows(IllegalArgumentException.class, () -> MatrixProduct.of(GF16, twoByThree, twoByTwo));
        assertThrows(IllegalArgumentException.class, () -> MatrixProduct.of(GF16, column(1), column(0x10)));
    }

    private static long[][] slowProduct(long[][] left, long[][] right) {
        long[][] result = new long[left.length][right[0].length];
        for (int row = 0; row < left.length; row++) {
            for (int column = 0; column < right[0].length; column++) {
                for (int k = 0; k < right.length; k++) {
                    result[row][column] ^= SlowMath.multiply(left[row][k], right[k][column], T);
                }
            }
        }
        return result;
    }

    private static long[][] random(Random random, int rows, int columns) {
        return IntStream.range(0, rows).mapToObj(row -> random.longs(columns, 0, 1L << 62).toArray()).toArray(long[][]::new);
    }

    private static Matrix matrix(long[][] rows) {
        return new Matrix(Arrays.stream(rows).map(row -> LongStream.of(row).mapToObj(Polynomial::new).toList()).toList());
    }

    private static Matrix column(long... values) {
        return new Matrix(LongStream.of(values).mapToObj(value -> List.of(new Polynomial(value))).toList());
    }

    private static Term term(long left, long right, long product) {
        return new Term(new Polynomial(left), new Polynomial(right), new Polynomial(product));
    }
}
