package g2fm.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

import g2fm.math.Matrix;
import g2fm.math.Polynomial;
import g2fm.text.Language;
import java.time.Duration;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;
import javafx.scene.Node;
import javafx.scene.control.Labeled;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MatrixGridTest {

    private MatrixGrid grid;
    private int selections;

    /** Düz çizgi |A| determinant demektir. Köşeli parantezin ucu üstte ve altta içe döner, ortası açıktır. */
    @Test
    void matrixHasSquareBrackets() throws Exception {
        Fx.call(() -> {
            grid = new MatrixGrid(() -> { });
            grid.show(new Matrix(List.of(List.of(Polynomial.ONE, Polynomial.X), List.of(Polynomial.X, Polynomial.ONE))), 8, Language.TURKISH);
            StackPane root = new StackPane(grid);
            Fx.layout(root, 400, 300);
            WritableImage image = grid.snapshot(null, null);
            int right = (int) image.getWidth() - 1;
            int bottom = (int) image.getHeight() - 1;
            Color ink = image.getPixelReader().getColor(1, bottom / 2);
            for (int y : List.of(0, bottom)) {
                assertEquals(ink, image.getPixelReader().getColor(7, y), "sol uç, y = " + y);
                assertEquals(ink, image.getPixelReader().getColor(right - 7, y), "sağ uç, y = " + y);
                assertNotEquals(ink, image.getPixelReader().getColor(right / 2, y), "orta, y = " + y);
            }
            return null;
        });
    }

    @Test
    void smallResultShowsPolynomialUnderHex() throws Exception {
        onGrid(() -> {
            grid.show(matrix(2, 2, 4, new Random(1)), 4, Language.TURKISH);
            assertTrue(cells().getFirst().getGraphic() instanceof Labeled);

            grid.show(matrix(2, 2, 8, new Random(1)), 8, Language.TURKISH);
            assertEquals(null, cells().getFirst().getGraphic());

            grid.show(matrix(MatrixGrid.POLYNOMIAL_MAX_SIZE + 1, 1, 4, new Random(1)), 4, Language.TURKISH);
            assertEquals(null, cells().getFirst().getGraphic());
        });
    }

    @Test
    void firstCellIsSelectedAtStart() throws Exception {
        onGrid(() -> {
            grid.show(matrix(3, 3, 4, new Random(1)), 4, Language.TURKISH);

            assertSelected(0, 0);
            assertEquals(0, selections);
        });
    }

    /** Yalnızca "0x8" okunsaydı hangi hücrede olunduğu anlaşılmazdı. */
    @Test
    void cellsAreSpokenWithTheirPlace() throws Exception {
        onGrid(() -> {
            grid.show(new Matrix(List.of(List.of(new Polynomial(1), new Polynomial(0x8)))), 4, Language.TURKISH);

            assertEquals(List.of("1. satır, 1. sütun: 0x1", "1. satır, 2. sütun: 0x8"),
                    Fx.all(grid, ToggleButton.class).stream().map(Node::getAccessibleText).toList());
        });
    }

    /** Fareyle seçim ekrana bildirilir; seçili hücreye yeniden basmak seçimi kaldırmaz. */
    @Test
    void clickSelectsCell() throws Exception {
        onGrid(() -> {
            grid.show(matrix(3, 3, 4, new Random(1)), 4, Language.TURKISH);

            cells().get(5).fire();
            assertSelected(1, 2);
            cells().get(5).fire();
            assertSelected(1, 2);
            assertEquals(2, selections);
        });
    }

    @Test
    void spaceKeySelectsCell() throws Exception {
        onGrid(() -> {
            grid.show(matrix(2, 2, 4, new Random(1)), 4, Language.TURKISH);
            Fx.layout(new StackPane(grid), 600, 400);

            Fx.press(cells().get(3), KeyCode.SPACE);

            assertSelected(1, 1);
            assertEquals(1, selections);
        });
    }

    /** Ok tuşu düğme grubunda seçimi değiştirir ama düğmeye basmış sayılmaz; yine de bildirilmezse adımlar eski hücrede kalır. */
    @Test
    void arrowKeySelectionIsReported() throws Exception {
        onGrid(() -> {
            grid.show(matrix(2, 2, 4, new Random(1)), 4, Language.TURKISH);
            Fx.layout(new StackPane(grid), 600, 400);

            Fx.press(cells().getFirst(), KeyCode.RIGHT);

            assertSelected(0, 1);
            assertEquals(1, selections);
        });
    }

    /** Yeniden gösterimde seçim yeni matriste de varsa korunur; yoksa ilk hücreye döner. Gösterim seçimi bildirmez. */
    @Test
    void selectionSurvivesWhileCellExists() throws Exception {
        onGrid(() -> {
            grid.show(matrix(3, 3, 4, new Random(1)), 4, Language.TURKISH);
            cells().get(4).fire();

            grid.show(matrix(3, 2, 4, new Random(2)), 4, Language.TURKISH);
            assertSelected(1, 1);

            grid.show(matrix(1, 1, 4, new Random(3)), 4, Language.TURKISH);
            assertSelected(0, 0);
            assertEquals(1, selections);
        });
    }

    /**
     * Sınır 32 yapılırsa ekran hazırdır: 32 × 32 sonuç düğüm ve süre sınırı içinde, kesilmeden çizilir. Önce bir kez çizilir: ilk
     * çizim JVM'i ısıtır, ölçülen ikincisidir.
     */
    @ParameterizedTest
    @ValueSource(ints = {4, 8, 62})
    void readyFor32(int m) throws Exception {
        onGrid(() -> {
            StackPane root = new StackPane(grid);
            grid.show(matrix(32, 32, m, new Random(m)), m, Language.TURKISH);
            Fx.layout(root, 12000, 4000);

            assertTimeout(Duration.ofSeconds(2), () -> {
                grid.show(matrix(32, 32, m, new Random(m + 1)), m, Language.TURKISH);
                Fx.layout(root, 12000, 4000);
            });
            assertTrue(Fx.nodeCount(grid) <= 4000, "düğüm sayısı " + Fx.nodeCount(grid));
            assertEquals(List.of(), Fx.truncated(grid));
        });
    }

    /** Ekrana bildirilen seçim ile çizilen seçim aynıdır ve yalnızca bir hücre seçilidir. */
    private void assertSelected(int row, int column) {
        assertEquals(List.of(row, column), List.of(grid.selectedRow(), grid.selectedColumn()));
        List<ToggleButton> selected = cells().stream().filter(ToggleButton::isSelected).toList();
        assertEquals(1, selected.size(), "seçili hücre sayısı");
        assertEquals(List.of(row, column), List.of(GridPane.getRowIndex(selected.getFirst()), GridPane.getColumnIndex(selected.getFirst())));
    }

    private List<ToggleButton> cells() {
        return Fx.all(grid, ToggleButton.class);
    }

    private void onGrid(Runnable check) throws Exception {
        Fx.call(() -> {
            selections = 0;
            grid = new MatrixGrid(() -> selections++);
            check.run();
            return null;
        });
    }

    private static Matrix matrix(int rows, int columns, int m, Random random) {
        return new Matrix(IntStream.range(0, rows).mapToObj(row -> IntStream.range(0, columns)
                .mapToObj(column -> new Polynomial(random.nextLong(1L << m))).toList()).toList());
    }
}
