package g2fm.math;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class MatrixTest {

    private static final Polynomial ONE = Polynomial.ONE;
    private static final Polynomial X = Polynomial.X;
    private static final Polynomial ZERO = Polynomial.ZERO;

    @Test
    void readsCellsByRowAndColumn() {
        Matrix matrix = new Matrix(List.of(List.of(ONE, X, ZERO), List.of(ZERO, ZERO, X)));

        assertEquals(2, matrix.rowCount());
        assertEquals(3, matrix.columnCount());
        assertEquals(X, matrix.at(0, 1));
        assertEquals(X, matrix.at(1, 2));
        assertEquals(ZERO, matrix.at(1, 0));
    }

    @Test
    void rejectsShapesThatAreNotRectangles() {
        assertThrows(IllegalArgumentException.class, () -> new Matrix(List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Matrix(List.of(List.of())));
        assertThrows(IllegalArgumentException.class, () -> new Matrix(List.of(List.of(ONE, X), List.of(ONE))));
        assertThrows(IllegalArgumentException.class, () -> new Matrix(List.of(List.of(ONE), List.of(ONE, X))));
    }

    /** Matris kurulduktan sonra değişmez: ne verilen listeler ne de okunan satırlar üzerinden. */
    @Test
    void neverChanges() {
        List<Polynomial> row = new ArrayList<>(List.of(ONE, X));
        List<List<Polynomial>> rows = new ArrayList<>(List.of(row));
        Matrix matrix = new Matrix(rows);

        row.set(0, ZERO);
        rows.add(List.of(X, X));

        assertEquals(new Matrix(List.of(List.of(ONE, X))), matrix);
        assertThrows(UnsupportedOperationException.class, () -> matrix.rows().getFirst().set(0, ZERO));
    }
}
