package g2fm.math;

import java.util.ArrayList;
import java.util.List;

/**
 * İki matrisin cisim üzerindeki çarpımı.
 *
 * <p>C(i, j), A matrisinin i. satırı ile B matrisinin j. sütununun karşılıklı çarpımlarının toplamıdır. Sonuç da adımlar da aynı
 * {@link #terms} metodundan çıkar; gösterilen terimler sonuçla çelişemez.
 */
public final class MatrixProduct {

    private final GaloisField field;
    private final Matrix left;
    private final Matrix right;
    private final Matrix result;

    private MatrixProduct(GaloisField field, Matrix left, Matrix right) {
        this.field = field;
        this.left = left;
        this.right = right;
        this.result = multiply();
    }

    /** Toplamdaki bir terim: A(i, k) · B(k, j). */
    public record Term(Polynomial left, Polynomial right, Polynomial product) {
    }

    /** @throws IllegalArgumentException sol matrisin sütun sayısı sağın satır sayısına eşit değilse ya da bir eleman cisimde değilse */
    public static MatrixProduct of(GaloisField field, Matrix left, Matrix right) {
        if (left.columnCount() != right.rowCount()) {
            throw new IllegalArgumentException("Boyutlar uyumsuz: " + left.columnCount() + " sütun, " + right.rowCount() + " satır");
        }
        return new MatrixProduct(field, left, right);
    }

    public Matrix result() {
        return result;
    }

    /** Sonuç hücresinin terimleri; satır ve sütun 0'dan başlar. Bütün hücrelerinki saklanmaz, istenince yeniden hesaplanır. */
    public List<Term> terms(int row, int column) {
        List<Term> terms = new ArrayList<>();
        for (int k = 0; k < right.rowCount(); k++) {
            Polynomial a = left.at(row, k);
            Polynomial b = right.at(k, column);
            terms.add(new Term(a, b, field.multiply(a, b)));
        }
        return List.copyOf(terms);
    }

    private Matrix multiply() {
        List<List<Polynomial>> rows = new ArrayList<>();
        for (int row = 0; row < left.rowCount(); row++) {
            List<Polynomial> cells = new ArrayList<>();
            for (int column = 0; column < right.columnCount(); column++) {
                cells.add(sum(terms(row, column)));
            }
            rows.add(cells);
        }
        return new Matrix(rows);
    }

    private Polynomial sum(List<Term> terms) {
        Polynomial sum = Polynomial.ZERO;
        for (Term term : terms) {
            sum = field.add(sum, term.product());
        }
        return sum;
    }
}
