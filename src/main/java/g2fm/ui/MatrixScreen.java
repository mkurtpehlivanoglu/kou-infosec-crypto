package g2fm.ui;

import g2fm.math.GaloisField;
import g2fm.math.Matrix;
import g2fm.math.MatrixProduct;
import g2fm.text.Bilingual;
import g2fm.text.Caption;
import g2fm.text.Examples;
import g2fm.text.Explanation;
import g2fm.text.InputException;
import g2fm.text.Language;
import g2fm.text.MatrixParser;
import g2fm.text.MatrixText;
import java.util.function.Predicate;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** İki matrisin çarpımı: girdiler, sonuç matrisi ve seçili hücrenin adımları. */
final class MatrixScreen implements Screen {

    /** Dört satır ve altlarında yatay çubuk: AES'in 4 × 4 matrisi kaydırmadan okunur, uzun satırlar da dikey çubuk getirmez. */
    private static final double INPUT_HEIGHT = 106;

    private final ObservableValue<Language> language;
    private final InputBox<Matrix> a;
    private final InputBox<Matrix> b;
    private final Label mismatch = Widgets.paragraph("", "error-text");
    private final HBox resultTitle = new HBox(12);
    private final MatrixGrid grid = new MatrixGrid(this::showSteps);
    private final ScrollPane matrix = Widgets.scroll("", grid);
    private final ScrollPane steps;
    private final HBox result;
    private final VBox resultArea = new VBox();
    private final VBox page;
    private final Predicate<String> copy;
    private GaloisField field;
    private MatrixProduct product;

    /**
     * @param copy     "Kopyala" bağlantısının metni vereceği yer; yazamazsa false döner
     * @param language seçili dil; değişince sonuç yeni dilde yeniden yazılır
     */
    MatrixScreen(Predicate<String> copy, ObservableValue<Language> language) {
        this.copy = copy;
        this.language = language;
        a = matrixInput(Caption.MATRIX_A);
        b = matrixInput(Caption.MATRIX_B);
        steps = Widgets.scroll(Texts.of(language, Caption.CELL_STEPS), null);
        a.onChange(this::refresh);
        b.onChange(this::refresh);
        steps.setFitToWidth(true);
        resultTitle.setAlignment(Pos.BASELINE_LEFT);

        matrix.addEventFilter(KeyEvent.KEY_PRESSED, this::moveSelection);
        ScrollCue matrixArea = new ScrollCue(matrix);
        matrixArea.getStyleClass().add("on-paper");
        ScrollCue stepsArea = new ScrollCue(steps);
        VBox left = new VBox(8, resultTitle, matrixArea);
        VBox right = new VBox(8, Widgets.fixed(Texts.of(language, Caption.CELL_STEPS), "section-title"), stepsArea);
        VBox.setVgrow(matrixArea, Priority.ALWAYS);
        VBox.setVgrow(stepsArea, Priority.ALWAYS);
        // Dar pencerede ikisi de kendi içinde yana kayar; adımlar okunur kalacak kadar yer tutar.
        left.setMinWidth(280);
        right.setMinWidth(440);
        right.setPrefWidth(560);
        HBox.setHgrow(right, Priority.ALWAYS);
        result = new HBox(20, left, right);
        VBox.setVgrow(result, Priority.ALWAYS);
        VBox.setVgrow(resultArea, Priority.ALWAYS);

        HBox inputs = new HBox(20, a, b);
        inputs.setMinHeight(Region.USE_PREF_SIZE);
        page = new VBox(6,
                Widgets.section(Texts.of(language, Caption.MATRIX_TITLE), Texts.of(language, Explanation.MATRIX_HINT)),
                inputs, mismatch, resultArea);
        page.getStyleClass().addAll("page", "page-tight");
        language.addListener((property, before, now) -> showLanguage(now));
    }

    @Override
    public Bilingual title() {
        return Caption.MATRIX_TAB;
    }

    @Override
    public Node node() {
        return page;
    }

    @Override
    public void showField(GaloisField field) {
        this.field = field;
        Language now = language.getValue();
        a.setParser(new MatrixParser("A", field, now), Examples.matrixA(field));
        b.setParser(new MatrixParser("B", field, now), Examples.matrixB(field));
        refresh();
    }

    /** Kutulardaki metin, cisim ve seçili hücre aynı kalır; iletiler ve sonuç yeni dilde yeniden yazılır. */
    private void showLanguage(Language now) {
        a.setParser(new MatrixParser("A", field, now));
        b.setParser(new MatrixParser("B", field, now));
        refresh();
    }

    /** Sonucu değiştiren tek yol. Girdi geçersizse ya da boyutlar uyuşmazsa eski sonuç ekranda kalmaz. */
    private void refresh() {
        Language now = language.getValue();
        Widgets.showText(mismatch, "");
        if (a.value().isEmpty() || b.value().isEmpty()) {
            resultArea.getChildren().setAll(Widgets.emptyResult(now));
            return;
        }
        try {
            MatrixParser.requireMultipliable(a.value().get(), b.value().get(), now);
        } catch (InputException e) {
            Widgets.showText(mismatch, e.getMessage());
            resultArea.getChildren().setAll(Widgets.emptyResult(now));
            return;
        }
        product = MatrixProduct.of(field, a.value().get(), b.value().get());
        String title = MatrixText.resultTitle(product.result());
        resultTitle.getChildren().setAll(Widgets.fixed(title, "section-title"),
                Widgets.copyLink(MatrixText.typed(product.result(), field.m()), copy, now));
        matrix.setAccessibleText(title);
        grid.show(product.result(), field.m(), now);
        showSteps();
        resultArea.getChildren().setAll(result);
    }

    /**
     * Ok tuşları seçimi matriste taşır. JavaFX'e bırakılsaydı aşağı ok da sağdaki hücreye geçerdi, seçilen hücre de görünen alanın
     * dışında kalabilirdi.
     */
    private void moveSelection(KeyEvent event) {
        int row = grid.selectedRow();
        int column = grid.selectedColumn();
        switch (event.getCode()) {
            case UP -> row--;
            case DOWN -> row++;
            case LEFT -> column--;
            case RIGHT -> column++;
            default -> {
                return;
            }
        }
        event.consume();
        if (row < 0 || column < 0 || row >= product.result().rowCount() || column >= product.result().columnCount()) {
            return;
        }
        grid.select(row, column);
        // Sütunların genişliği eşit olmayabilir; bu yüzden hücrenin sırasına değil ekrandaki yerine bakılır.
        Bounds cell = grid.selectedBounds();
        Bounds view = matrix.getViewportBounds();
        matrix.setHvalue(scrollTo(matrix.getHvalue(), grid.getWidth(), view.getWidth(), cell.getMinX(), cell.getMaxX()));
        matrix.setVvalue(scrollTo(matrix.getVvalue(), grid.getHeight(), view.getHeight(), cell.getMinY(), cell.getMaxY()));
    }

    /**
     * Bir yönde [from, to] aralığını gösteren en yakın kaydırma değeri; aralık zaten görünüyorsa değer değişmez.
     *
     * @param value   şimdiki değer, 0 ile 1 arasında
     * @param content içeriğin boyu
     * @param view    görünen alanın boyu
     */
    private static double scrollTo(double value, double content, double view, double from, double to) {
        double hidden = content - view;
        if (hidden <= 0) {
            return value;
        }
        double start = value * hidden;
        if (from < start) {
            return from / hidden;
        }
        return to > start + view ? (to - view) / hidden : value;
    }

    /** Seçili hücrenin adım kartı. Sonucu değiştirmez; yalnızca hangi hücrenin adımlarının görüneceğini seçer. */
    private void showSteps() {
        steps.setContent(new StepCard(product, grid.selectedRow(), grid.selectedColumn(), field.m(), language.getValue()));
    }

    private InputBox<Matrix> matrixInput(Caption label) {
        TextArea input = new TextArea();
        input.getStyleClass().add("matrix-input");
        input.setPrefHeight(INPUT_HEIGHT);
        input.setMinHeight(INPUT_HEIGHT);
        // Çok satırlı kutuda Tab metne sekme yazar, kutudan Ctrl+Tab çıkar. Burada sekmenin işi yoktur; Tab da çıkarır.
        input.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.TAB && !event.isControlDown() && !event.isShiftDown()) {
                event.consume();
                input.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.TAB, false, true, false, false));
            }
        });
        // Okunan boyut sonucun başlığında ve uyumsuzluk iletisinde yazar; kutunun altında ayrıca yer kaplamaz.
        InputBox<Matrix> box = new InputBox<>(Texts.of(language, label), input, matrix -> "", language);
        box.shareRowWidth();
        return box;
    }
}
