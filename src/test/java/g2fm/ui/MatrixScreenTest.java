package g2fm.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;
import g2fm.text.Language;
import g2fm.text.MatrixParser;
import g2fm.text.MatrixText;
import g2fm.text.Notation;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javafx.geometry.Bounds;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Labeled;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class MatrixScreenTest {

    private static final GaloisField AES = new GaloisField(new Polynomial(0x11B));
    private static final long DENSE = 0x7FFFFFFFFFFFFEE5L;

    private MatrixScreen screen;
    private final List<String> copied = new ArrayList<>();

    /** Açılış örneği: MixColumns matrisi, GF(2⁴) içinde. */
    @Test
    void opensWithExample() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            assertEquals(List.of("0xB", "0x4", "0xA", "0x8"), cellTexts());
            assertTrue(texts().contains("C = A × B (4 × 1)"), texts().toString());
            assertEquals(List.of("C₁₁ = 1. satır · 1. sütun",
                    "A₁₁·B₁₁", "0x2 · 0xD", "=", "0x9", "x³ + 1",
                    "A₁₂·B₂₁", "0x3 · 0x1", "=", "0x3", "x + 1",
                    "A₁₃·B₃₁", "0x1 · 0x5", "=", "0x5", "x² + 1",
                    "A₁₄·B₄₁", "0x1 · 0x4", "=", "0x4", "x²",
                    "⊕ toplam", "0x9 ⊕ 0x3 ⊕ 0x5 ⊕ 0x4", "=", "0xB", "x³ + x + 1"), cardTexts());
        });
    }

    /** Adımlar yalnızca seçili hücre içindir (F12). */
    @Test
    void selectedCellShowsItsSteps() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            cells().get(1).fire();

            assertEquals("C₂₁ = 2. satır · 1. sütun", cardTexts().getFirst());
            assertTrue(cardTexts().containsAll(List.of("A₂₁·B₁₁", "A₂₄·B₄₁", "0x4")), cardTexts().toString());
        });
    }

    /** Hücre hâlâ varsa seçim korunur, yoksa C₁₁ seçilir. */
    @Test
    void recalculationKeepsSelectionWhileCellExists() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            cells().get(1).fire();

            matrixInput(1).setText("0xD\n0x1\n0x5\n0x5");
            assertEquals("C₂₁ = 2. satır · 1. sütun", cardTexts().getFirst());

            matrixInput(0).setText("1");
            matrixInput(1).setText("x");
            assertEquals(List.of("0x2"), cellTexts());
            assertEquals("C₁₁ = 1. satır · 1. sütun", cardTexts().getFirst());
        });
    }

    /** Noktalı virgül satır ayırır; okunan boyut sonucun başlığında yazar ki yanlış okuma hemen görülsün (K8). */
    @Test
    void semicolonSeparatesRows() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            matrixInput(0).setText("1 2;3 4");
            matrixInput(1).setText("1 0;0 1");

            assertEquals(List.of("0x1", "0x2", "0x3", "0x4"), cellTexts());
            assertTrue(texts().contains("C = A × B (2 × 2)"), texts().toString());
        });
    }

    @Test
    void mismatchedSizesLeaveNoOldResult() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            matrixInput(0).setText("1 2;3 4");

            assertEquals(List.of(), cells());
            assertTrue(texts().contains("Boyutlar uyumsuz: A 2 × 2, B 4 × 1. A matrisinin sütun sayısı (2), "
                    + "B matrisinin satır sayısına (4) eşit olmalı."), texts().toString());
            assertTrue(texts().contains("Sonuç burada görünecek."), texts().toString());

            matrixInput(1).setText("1 0;0 1");
            assertEquals(4, cells().size());
            assertTrue(!texts().toString().contains("Boyutlar uyumsuz"), texts().toString());
        });
    }

    /** FIPS-197, MixColumns: durum matrisinin ilk sütunu d4 bf 5d 30, sonuç 04 66 81 e5. */
    @Test
    void aesMixColumns() throws Exception {
        onScreen(AES, () -> {
            matrixInput(1).setText("0xD4 0xE0 0xB8 0x1E\n0xBF 0xB4 0x41 0x27\n0x5D 0x52 0x11 0x98\n0x30 0xAE 0xF1 0xE5");

            List<String> cells = cellTexts();
            assertEquals(List.of("0x4", "0x66", "0x81", "0xE5"), List.of(cells.get(0), cells.get(4), cells.get(8), cells.get(12)));
            assertTrue(cardTexts().containsAll(List.of("0xB3", "x⁷ + x⁵ + x⁴ + x + 1")), cardTexts().toString());
        });
    }

    /**
     * Büyük cisimde kartın polinomları kalkar; yalnızca toplamın polinomu sarılarak yazılır (F13). m = 10'da 2 · D indirgenmez:
     * C₁₁ = 0x1A ⊕ 0x3 ⊕ 0x5 ⊕ 0x4 = 0x18.
     */
    @Test
    void largeFieldWritesOnlySumPolynomial() throws Exception {
        onScreen(new GaloisField(new Polynomial(0x409)), () -> {
            List<String> card = cardTexts();
            assertTrue(card.containsAll(List.of("0x1A", "0x18", "C₁₁ = x⁴ + x³")), card.toString());
            assertTrue(!card.contains("x⁴ + x³ + x"), card.toString());
        });
    }

    /** Dört satır kaydırmadan okunur. Uzun satırlarda yatay çubuk çıkar; onun yeri de hazır olmalı, yoksa dikey çubuğu da getirir. */
    @Test
    void fourRowsFitIntoInputs() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            layout();
            List<ScrollBar> bars = Fx.all(screen.node(), TextArea.class).stream()
                    .flatMap(input -> Fx.all(input, ScrollBar.class).stream()).filter(ScrollBar::isVisible).toList();
            assertEquals(List.of(), bars);
        });
        onScreen(new GaloisField(new Polynomial(0x4000000020000001L)), () -> {
            matrixInput(0).setText(dense(4, 4, 62, new Random(5)));
            layout();
            assertEquals(List.of(Orientation.HORIZONTAL), Fx.all(matrixInput(0), ScrollBar.class).stream()
                    .filter(ScrollBar::isVisible).map(ScrollBar::getOrientation).toList());
        });
    }

    /** Kayan alanlar odak alır; adları olmasaydı ekran okuyucu nereye gelindiğini söyleyemezdi. */
    @Test
    void scrollAreasHaveNames() throws Exception {
        onScreen(App.OPENING_FIELD, () -> assertEquals(List.of("C = A × B (4 × 1)", "Seçili hücrenin adımları"),
                Fx.all(screen.node(), ScrollPane.class).stream().filter(scroll -> scroll.getStyleClass().contains("plain-scroll"))
                        .map(Node::getAccessibleText).toList()));
    }

    /** Tab ileri, Shift+Tab geri gider; ikisi de kutuya sekme yazmaz. */
    @Test
    void shiftTabGoesBack() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            String before = matrixInput(1).getText();
            matrixInput(1).requestFocus();
            matrixInput(1).fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.TAB, true, false, false, false));

            assertSame(matrixInput(0), matrixInput(0).getScene().getFocusOwner());
            assertEquals(before, matrixInput(1).getText());
        });
    }

    @Test
    void elementsOutsideNewFieldAreRejected() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            matrixInput(0).setText("2 3;1 1");
            matrixInput(1).setText("1;x");
            screen.showField(new GaloisField(new Polynomial(0x3)));

            assertEquals(List.of(), cells());
            assertTrue(texts().contains("A matrisi, 1. satır, 1. sütun: x (0x2) bu cismin elemanı değil: derecesi 1, en çok 0 olabilir."),
                    texts().toString());
            assertTrue(texts().contains("B matrisi, 2. satır, 1. sütun: x (0x2) bu cismin elemanı değil: derecesi 1, en çok 0 olabilir."),
                    texts().toString());
        });
    }

    /** Ok tuşları seçimi matriste taşır, kenarda durur; adımlar hep seçili hücrenindir. */
    @Test
    void arrowKeysMoveSelection() throws Exception {
        int size = MatrixParser.MAX_SIZE;
        onScreen(App.OPENING_FIELD, () -> {
            matrixInput(0).setText(dense(size, size, 4, new Random(1)));
            matrixInput(1).setText(dense(size, size, 4, new Random(2)));
            cells().getFirst().requestFocus();

            press(KeyCode.DOWN, 1);
            press(KeyCode.RIGHT, 2);
            assertEquals("C₂₃ = 2. satır · 3. sütun", cardTexts().getFirst());
            press(KeyCode.LEFT, 1);
            press(KeyCode.UP, 5);
            assertEquals("C₁₂ = 1. satır · 2. sütun", cardTexts().getFirst());

            press(KeyCode.DOWN, 2 * size);
            press(KeyCode.RIGHT, 2 * size);
            assertEquals(MatrixText.cellTitle(size - 1, size - 1, Language.TURKISH), cardTexts().getFirst());
            assertTrue(cells().getLast().isSelected());
        });
    }

    /** Matris iki yönde de taşarken ok tuşuyla gidilen her hücre görünen alana kayar. */
    @Test
    void arrowKeysScrollToSelectedCell() throws Exception {
        int size = MatrixParser.MAX_SIZE;
        onScreen(App.OPENING_FIELD, () -> {
            matrixInput(0).setText(dense(size, size, 4, new Random(1)));
            matrixInput(1).setText(dense(size, size, 4, new Random(2)));
            Parent page = (Parent) screen.node();
            Fx.layout(page, 800, 500);
            Node scroll = page.lookup(".plain-scroll");
            List<ToggleButton> cells = Fx.all(page, ToggleButton.class);
            assertFalse(isInside(scroll, cells.get(size - 1)), "son sütun baştan görünüyor; test bir şey sınamaz");
            assertFalse(isInside(scroll, cells.get(size * (size - 1))), "son satır baştan görünüyor; test bir şey sınamaz");

            cells.getFirst().requestFocus();
            for (int i = 1; i < size; i++) {
                Fx.press(page.getScene().getFocusOwner(), KeyCode.DOWN);
                Fx.press(page.getScene().getFocusOwner(), KeyCode.RIGHT);
                Fx.layout(page, 800, 500);
                assertTrue(isInside(scroll, cells.get(i * size + i)), (i + 1) + ". satır ve sütun");
            }
        });
    }

    /** Açılış örneğinin kartı en küçük pencereye sığar; yana kaydırmadan okunur. */
    @Test
    void openingCardFitsSmallestWindow() throws Exception {
        Fx.call(() -> {
            MainView view = App.createView(AES);
            openMatrix(view);
            Fx.layout(view, 980, 680);
            assertEquals(List.of(), Fx.all(view.getCenter(), ScrollBar.class).stream()
                    .filter(bar -> bar.getOrientation() == Orientation.HORIZONTAL && bar.isVisible()).toList());
            return null;
        });
    }

    /** Toplam bütün sütunlara yayılır; 16 terimin toplamı işlem sütununu genişletip sonuçları sağa itmez. */
    @Test
    void longSumDoesNotPushResults() throws Exception {
        int size = MatrixParser.MAX_SIZE;
        onScreen(AES, () -> {
            matrixInput(0).setText(dense(size, size, 8, new Random(1)));
            matrixInput(1).setText(dense(size, size, 8, new Random(2)));
            layout();
            List<Labeled> card = Fx.all(screen.node().lookup(".cell-card"), Labeled.class);
            Labeled operation = card.get(2);
            Labeled equals = card.get(3);
            assertEquals("=", equals.getText());
            double gap = equals.localToScene(0, 0).getX() - operation.localToScene(operation.getWidth(), 0).getX();
            assertTrue(gap < 30, "işlem ile = arası " + gap);
        });
    }

    /** Excel'de bir sütunun tamamı 1.048.576 satırdır; yapıştırılınca pencere donmaz, boyut iletisi çıkar. */
    @Test
    void wholeExcelColumnDoesNotFreezeTheWindow() throws Exception {
        int rows = 1 << 20;
        onScreen(App.OPENING_FIELD, () -> {
            Parent page = (Parent) screen.node();
            Fx.layout(page, 1240, 820);
            TextArea input = matrixInput(0);
            assertTimeout(Duration.ofSeconds(2), () -> {
                input.replaceText(0, input.getLength(), "1\r\n".repeat(rows));
                Fx.layout(page, 1240, 820);
            });
            assertTrue(texts().stream().anyMatch(text -> text.startsWith("A matrisi çok büyük: ")
                    && text.endsWith(", en çok " + MatrixParser.MAX_SIZE + " olabilir.")), texts().toString());

            // Aradaki boş satırlar sayılmaz: sondaki dolu satır sessizce atılsaydı başka bir matris okunurdu.
            input.replaceText(0, input.getLength(), "1 2" + "\r\n".repeat(rows) + "3 4\r\n");
            assertEquals("1 2\n3 4\n", input.getText());
        });
    }

    /**
     * Sütunların genişliği eşit değilken de seçilen hücre bütünüyle görünür: ilk sekiz sütunda 0x1, öbürlerinde uzun hex yazar. Zaten
     * görünen hücre alanı kaydırmaz.
     */
    @ParameterizedTest
    @ValueSource(ints = {980, 1240})
    void selectedCellIsWhollyVisibleWhenColumnsDiffer(int width) throws Exception {
        int size = MatrixParser.MAX_SIZE;
        String identity = IntStream.range(0, size).mapToObj(i -> IntStream.range(0, size).mapToObj(j -> i == j ? "1" : "0")
                .collect(Collectors.joining(" "))).collect(Collectors.joining("\n"));
        String mixed = IntStream.range(0, size).mapToObj(i -> IntStream.range(0, size)
                .mapToObj(j -> j < size / 2 ? "0x1" : "0x" + Long.toHexString(DENSE)).collect(Collectors.joining(" ")))
                .collect(Collectors.joining("\n"));
        onScreen(new GaloisField(new Polynomial(DENSE)), () -> {
            matrixInput(0).setText(identity);
            matrixInput(1).setText(mixed.replace(Long.toHexString(DENSE), Long.toHexString(DENSE >> 1)));
            Parent page = (Parent) screen.node();
            Fx.layout(page, width, 680);
            ScrollPane scroll = (ScrollPane) page.lookup(".plain-scroll");
            List<ToggleButton> cells = Fx.all(page, ToggleButton.class);
            cells.getFirst().requestFocus();
            int at = 0;
            for (KeyCode key : List.of(KeyCode.RIGHT, KeyCode.DOWN, KeyCode.LEFT, KeyCode.UP)) {
                int step = switch (key) {
                    case RIGHT -> 1;
                    case DOWN -> size;
                    case LEFT -> -1;
                    default -> -size;
                };
                for (int i = 1; i < size; i++) {
                    at += step;
                    boolean visible = isWhollyInside(scroll, cells.get(at));
                    double before = scroll.getHvalue() + scroll.getVvalue();
                    Fx.press(page.getScene().getFocusOwner(), key);
                    Fx.layout(page, width, 680);
                    assertTrue(isWhollyInside(scroll, cells.get(at)), key + ", hücre " + at);
                    if (visible) {
                        assertEquals(before, scroll.getHvalue() + scroll.getVvalue(), 1e-9, key + ", görünen hücre " + at);
                    }
                }
            }
        });
    }

    /**
     * Sonuç, en küçük ekranda ve en kalabalık üst şeritte de görünür (K9). 633: %150 ölçekli Full HD ekranda görev çubuğu ile
     * başlık çubuğundan sonra sahneye kalan yükseklik. En çok yeri m = 4 ister: hücrelerde polinom da yazar.
     *
     * @param rejected denenip reddedilen f(x); ret iletisi ve bağlantısı üst şeridi uzatır. Boşsa denenmez
     * @param noted    girdiler onluk sanılabilecek sayılardır; kutuların altında not durur
     */
    @ParameterizedTest
    @CsvSource({"0x13,,false", "0x13,0x12,false", "0x13,,true", "0x13,0x12,true", "0x11B,0x101,true", "0x1002B,0x10001,true",
        "0x7FFFFFFFFFFFFEE5,,false", "0x7FFFFFFFFFFFFEE5,0x7FFFFFFFFFFFFFFF,true"})
    void resultStaysVisible(long modulus, String rejected, boolean noted) throws Exception {
        Fx.call(() -> {
            MainView view = App.createView(new GaloisField(new Polynomial(modulus)));
            if (rejected != null) {
                Fx.all(view.getTop(), TextField.class).getFirst().setText(rejected);
                Fx.all(view.getTop(), Button.class).getFirst().fire();
            }
            openMatrix(view);
            int m = new Polynomial(modulus).degree();
            List<TextArea> inputs = Fx.all(view, TextArea.class);
            inputs.get(0).setText(noted ? "10 11 1 0\n11 10 1 1\n1 0 10 11\n10 1 11 0" : dense(4, 4, m, new Random(1)));
            inputs.get(1).setText(noted ? "11 10 1 0\n10 10 1 1\n0 1 10 11\n1 1 11 10" : dense(4, 4, m, new Random(2)));
            Fx.layout(view, 980, 633);

            assertEquals(List.of(), Fx.truncated(view));
            Node matrix = view.lookup(".matrix-bracket");
            Node scroll = matrix.getParent();
            while (!(scroll instanceof ScrollPane)) {
                scroll = scroll.getParent();
            }
            assertTrue(bottomOf(matrix) <= bottomOf(scroll) + 1, bottomOf(matrix) + " > " + bottomOf(scroll));
            assertTrue(bottomOf(scroll) <= 633);
            assertFalse(Fx.all(scroll, ScrollBar.class).stream()
                    .anyMatch(bar -> bar.isVisible() && bar.getOrientation() == Orientation.VERTICAL), "dikey çubuk çıktı");
            return null;
        });
    }

    /** Adımların asıl bilgisi terimin sonucudur; kart ne kadar genişlerse genişlesin sonuç kaydırmadan görünür. */
    @ParameterizedTest
    @CsvSource({"0x13, 980", "0x11B, 980", "0x1002B, 980", "0x7FFFFFFFFFFFFEE5, 980", "0x7FFFFFFFFFFFFEE5, 1240"})
    void stepResultsStayVisible(long modulus, double width) throws Exception {
        Fx.call(() -> {
            MainView view = App.createView(new GaloisField(new Polynomial(modulus)));
            openMatrix(view);
            int m = new Polynomial(modulus).degree();
            Fx.all(view, TextArea.class).get(0).setText(dense(4, 4, m, new Random(1)));
            Fx.all(view, TextArea.class).get(1).setText(dense(4, 4, m, new Random(2)));
            Fx.layout(view, width, 820);

            List<Node> results = List.copyOf(view.lookupAll(".step-result"));
            assertEquals(5, results.size());
            double right = view.localToScene(width, 0).getX() - 32;
            for (Node result : results) {
                assertTrue(result.localToScene(result.getLayoutBounds()).getMaxX() <= right,
                        result.localToScene(result.getLayoutBounds()).getMaxX() + " > " + right);
            }
            return null;
        });
    }

    private static void openMatrix(MainView view) {
        Fx.all(view.getTop(), ToggleButton.class).stream().filter(tab -> tab.getText().equals("Matris çarpımı"))
                .findFirst().orElseThrow().fire();
    }

    /** En büyük matris de takılmadan hesaplanır ve kesilmeden çizilir. */
    @ParameterizedTest
    @ValueSource(longs = {0x13, 0x11B, 0x4000000020000001L})
    void fullSizeMatrix(long modulus) throws Exception {
        GaloisField field = new GaloisField(new Polynomial(modulus));
        int size = MatrixParser.MAX_SIZE;
        onScreen(field, () -> {
            matrixInput(0).setText(dense(size, size, field.m(), new Random(3)));
            String right = dense(size, size, field.m(), new Random(4));
            matrixInput(1).setText(right);
            layout();
            cells().getLast().fire();

            assertTimeout(Duration.ofSeconds(2), () -> {
                matrixInput(1).setText(right.replaceFirst("0x[0-9A-F]+", "0x1"));
                layout();
            });
            assertEquals(size * size, cells().size());
        });
    }

    private void onScreen(GaloisField field, Runnable check) throws Exception {
        Fx.call(() -> {
            screen = new MatrixScreen(copied::add, Fx.turkish());
            screen.showField(field);
            layout();
            check.run();
            return null;
        });
    }

    private void layout() {
        Fx.layout((Parent) screen.node(), 1240, 820);
        assertEquals(List.of(), Fx.truncated(screen.node()));
    }

    private void press(KeyCode code, int times) {
        for (int i = 0; i < times; i++) {
            Fx.press(screen.node().getScene().getFocusOwner(), code);
        }
        layout();
    }

    private static boolean isInside(Node area, Node node) {
        Bounds visible = area.localToScene(area.getLayoutBounds());
        Bounds bounds = node.localToScene(node.getLayoutBounds());
        return visible.contains(bounds.getCenterX(), bounds.getCenterY());
    }

    /** Bir piksellik yuvarlama payıyla hücrenin tamamı görünen alandadır; kaydırma çubuğunun altı görünen sayılmaz. */
    private static boolean isWhollyInside(ScrollPane scroll, Node node) {
        Node viewport = scroll.lookup(".viewport");
        Bounds visible = viewport.localToScene(viewport.getLayoutBounds());
        Bounds bounds = node.localToScene(node.getLayoutBounds());
        return bounds.getMinX() >= visible.getMinX() - 1 && bounds.getMaxX() <= visible.getMaxX() + 1
                && bounds.getMinY() >= visible.getMinY() - 1 && bounds.getMaxY() <= visible.getMaxY() + 1;
    }

    private TextArea matrixInput(int index) {
        return Fx.all(screen.node(), TextArea.class).get(index);
    }

    private List<ToggleButton> cells() {
        layout();
        return Fx.all(screen.node(), ToggleButton.class);
    }

    private List<String> cellTexts() {
        return cells().stream().map(ToggleButton::getText).toList();
    }

    /** Kartın yazıları; bit kareleri sayılmaz. */
    private List<String> cardTexts() {
        layout();
        return Fx.all(screen.node().lookup(".cell-card"), Labeled.class).stream()
                .filter(label -> label.isVisible() && !label.getStyleClass().contains("bit"))
                .map(Labeled::getText).toList();
    }

    private List<String> texts() {
        layout();
        return Fx.visibleTexts(screen.node());
    }

    @Test
    void resultIsCopiedAsMatrixInput() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            copyLink().fire();

            assertEquals(List.of("0xB\n0x4\n0xA\n0x8"), copied);
            assertEquals("Kopyalandı", copyLink().getText());

            matrixInput(1).setText("1\n0\n0\n0");
            assertEquals("Kopyala", copyLink().getText(), "yeni sonuç henüz kopyalanmadı");
        });
    }

    private Hyperlink copyLink() {
        return Fx.all(screen.node(), Hyperlink.class).getFirst();
    }

    private static double bottomOf(Node node) {
        Bounds bounds = node.localToScene(node.getLayoutBounds());
        return bounds.getMaxY();
    }

    /** Her hücresi cismin en geniş yazımına yakın, rastgele bir matris. */
    private static String dense(int rows, int columns, int m, Random random) {
        return IntStream.range(0, rows).mapToObj(row -> IntStream.range(0, columns)
                .mapToObj(column -> Notation.HEX.format(new Polynomial(random.nextLong(1L << m) | (1L << (m - 1))), m))
                .collect(Collectors.joining(" "))).collect(Collectors.joining("\n"));
    }
}
