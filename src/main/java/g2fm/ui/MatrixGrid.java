package g2fm.ui;

import g2fm.math.Matrix;
import g2fm.math.Polynomial;
import g2fm.text.Language;
import g2fm.text.MatrixText;
import g2fm.text.Notation;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

/**
 * Köşeli parantez içinde bir matris. Her hücre seçilebilir bir düğmedir; her an tam olarak bir hücre seçilidir.
 */
final class MatrixGrid extends HBox {

    /** Hücrede hex altına polinom bu dereceye kadar yazılır; daha uzunu hücreyi genişletip matrisi sığmaz yapar. */
    static final int POLYNOMIAL_MAX_M = 4;

    /** Hücrede polinom matris bu boydayken de yazılır; her hücre bir satır uzadığı için büyük matriste kalkar. */
    static final int POLYNOMIAL_MAX_SIZE = 8;

    private final GridPane cells = new GridPane();
    private final Runnable onSelect;
    private int columnCount;
    private int selectedRow;
    private int selectedColumn;

    /** @param onSelect kullanıcı bir hücre seçince çağrılır */
    MatrixGrid(Runnable onSelect) {
        this.onSelect = onSelect;
        cells.getStyleClass().add("matrix");
        getChildren().add(cells);
        getStyleClass().add("matrix-bracket");
        // Parantez matrisin iki yanında durur; kutu genişlerse uzaklaşmasın.
        setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
    }

    /**
     * Matrisi çizer. Seçili hücre yeni matriste de varsa seçili kalır, yoksa ilk hücre seçilir. Seçimi duyurmaz: matrisi veren
     * ekran adımları zaten yeniden çizecektir.
     *
     * @param language ekran okuyucunun hücreyi söylediği dil
     */
    void show(Matrix matrix, int m, Language language) {
        if (selectedRow >= matrix.rowCount() || selectedColumn >= matrix.columnCount()) {
            selectedRow = 0;
            selectedColumn = 0;
        }
        boolean polynomials = m <= POLYNOMIAL_MAX_M
                && Math.max(matrix.rowCount(), matrix.columnCount()) <= POLYNOMIAL_MAX_SIZE;
        columnCount = matrix.columnCount();
        ToggleGroup group = new ToggleGroup();
        cells.getChildren().clear();
        for (int row = 0; row < matrix.rowCount(); row++) {
            for (int column = 0; column < matrix.columnCount(); column++) {
                ToggleButton cell = cell(matrix.at(row, column), m, polynomials);
                cell.setAccessibleText(MatrixText.spokenCell(row, column, cell.getText(), language));
                cell.setToggleGroup(group);
                cells.add(cell, column, row);
            }
        }
        cellAt(selectedRow, selectedColumn).setSelected(true);
        // Düğmeler değil grup dinlenir: klavyeyle yapılan seçim düğmeye basmış sayılmaz, ama grubun seçimini değiştirir.
        group.selectedToggleProperty().addListener((property, before, now) -> {
            if (now == null) {
                // Seçili hücreye yeniden basılınca seçim kalkar; adımları gösterilecek bir hücre her zaman olmalı.
                group.selectToggle(before);
            } else {
                selectedRow = GridPane.getRowIndex((Node) now);
                selectedColumn = GridPane.getColumnIndex((Node) now);
                onSelect.run();
            }
        });
    }

    /** Hücreyi seçer ve klavye odağını ona verir; satır ve sütun 0'dan başlar. */
    void select(int row, int column) {
        ToggleButton cell = cellAt(row, column);
        cell.setSelected(true);
        cell.requestFocus();
    }

    /** 0 tabanlı. */
    int selectedRow() {
        return selectedRow;
    }

    /** 0 tabanlı. */
    int selectedColumn() {
        return selectedColumn;
    }

    /** Seçili hücrenin bu kutu içindeki yeri. */
    Bounds selectedBounds() {
        return cells.localToParent(cellAt(selectedRow, selectedColumn).getBoundsInParent());
    }

    /** Hücreler {@link #show} içinde satır satır eklenir. */
    private ToggleButton cellAt(int row, int column) {
        return (ToggleButton) cells.getChildren().get(row * columnCount + column);
    }

    private static ToggleButton cell(Polynomial value, int m, boolean polynomial) {
        ToggleButton cell = new ToggleButton(Notation.HEX.format(value, m));
        cell.getStyleClass().add("matrix-cell");
        cell.setMinWidth(Region.USE_PREF_SIZE);
        // Sütundaki bütün hücreler aynı genişlikte vurgulanır.
        cell.setMaxWidth(Double.MAX_VALUE);
        if (polynomial) {
            cell.setGraphic(Widgets.fixed(Notation.POLYNOMIAL.format(value, m), "math", "cell-poly"));
            cell.setContentDisplay(ContentDisplay.BOTTOM);
        }
        return cell;
    }
}
