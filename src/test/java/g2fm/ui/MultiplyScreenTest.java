package g2fm.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;
import g2fm.math.RabinReport;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MultiplyScreenTest {

    private static final GaloisField AES = new GaloisField(new Polynomial(0x11B));
    private static final GaloisField LARGEST = new GaloisField(new Polynomial(0x4000000020000001L));
    private static final int STEP_HEADS = 4;
    private static final int STEP_COLUMNS = 5;

    private MultiplyScreen screen;
    private final List<String> copied = new ArrayList<>();

    @Test
    void opensWithExample() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            assertEquals("(x³ + x + 1) · (x² + 1) ≡ 1 (mod f)", texts(".equation").getFirst());
            assertEquals(List.of("a", "1", "0", "1", "1", "0xB", "= 11", "x³ + x + 1",
                    "b", "0", "1", "0", "1", "0x5", "= 5", "x² + 1",
                    "a · b", "0", "0", "0", "1", "0x1", "= 1", "1"), texts(".forms"));
            assertEquals(4, steps().size());
        });
    }

    /** FIPS-197 örneği: 57 · 83 = C1. */
    @Test
    void showsProductInFourNotationsWithSteps() throws Exception {
        onScreen(AES, () -> {
            write("0x57", "0x83");

            assertEquals(List.of("a · b", "1", "1", "0", "0", "0", "0", "0", "1", "0xC1", "= 193", "x⁷ + x⁶ + 1"),
                    texts(".forms").subList(24, 36));
            assertEquals(8, steps().size());
            assertEquals(List.of("1", "1", "x⁷ + x⁵ + x³ + x² + x", "eklenir", "x⁷ + x⁶ + x⁵ + x⁴ + x³ + 1"), steps().get(1));
            assertEquals(List.of("2", "0", "x⁶ + x² + x + 1", "atlanır", "x⁷ + x⁶ + x⁵ + x⁴ + x³ + 1"), steps().get(2));
            assertEquals(List.of("7", "1", "x⁵ + x⁴ + x³", "eklenir", "x⁷ + x⁶ + 1"), steps().getLast());
        });
    }

    /** Sınırın iki yanı: ona kadar dört yazım tek satırdadır, bir üstünde polinom alta iner. */
    @Test
    void polynomialMovesBelowExactlyAboveLimit() throws Exception {
        for (int m : List.of(MultiplyScreen.ONE_LINE_MAX_M, MultiplyScreen.ONE_LINE_MAX_M + 1)) {
            onScreen(firstFieldOfDegree(m), () -> {
                write("x+1", "1");
                boolean below = topOf("x + 1", ".forms") > topOf("0x3", ".forms") + 10;
                assertEquals(m > MultiplyScreen.ONE_LINE_MAX_M, below, "m = " + m);
            });
        }
    }

    private static GaloisField firstFieldOfDegree(int m) {
        return LongStream.range(1L << m, 2L << m).mapToObj(Polynomial::new)
                .filter(f -> RabinReport.of(f).irreducible()).findFirst().map(GaloisField::new).orElseThrow();
    }

    /** Bitler, hex ve onluk aynı satırda durur; yalnızca polinom alta iner. */
    @Test
    void longPolynomialMovesBelowOtherNotations() throws Exception {
        onScreen(new GaloisField(new Polynomial(0x1002B)), () -> {
            write("0xFFFF", "0xABCD");

            double hex = topOf("0xFFFF", ".forms");
            assertEquals(hex, topOf("= 65535", ".forms"), 10);
            assertEquals(hex, topOf("1", ".forms"), 10);
            assertTrue(topOf("x¹⁵ + x¹³ + x¹¹ + x⁹ + x⁸ + x⁷ + x⁶ + x³ + x² + 1", ".forms") > topOf("0xABCD", ".forms") + 10);
        });
    }

    /** Kare çizilemeyecek kadar çok bit varken de dört yazım durur; eşitlik ve adımlar hex yazılır. */
    @Test
    void largestFieldKeepsAllNotationsAndWritesRestInHex() throws Exception {
        onScreen(LARGEST, () -> {
            write("0x123456789ABCDEF", "x");

            assertEquals("0x123456789ABCDEF · 0x2 ≡ 0x2468ACF13579BDE (mod f)", texts(".equation").getFirst());

            List<String> product = texts(".forms").subList(10, 15);
            assertEquals(List.of("a · b", "00 0010 0100 0110 1000 1010 1100 1111 0001 0011 0101 0111 1001 1011 1101 1110",
                    "0x2468ACF13579BDE", "= 163971058432973790"), product.subList(0, 4));
            assertTrue(product.getLast().startsWith("x⁵⁷ + x⁵⁴ + "), product.getLast());
            assertEquals(62, steps().size());
            assertEquals(List.of("1", "1", "0x2468ACF13579BDE", "eklenir", "0x2468ACF13579BDE"), steps().get(1));
        });
    }

    @Test
    void resultFollowsInputWithoutButton() throws Exception {
        onScreen(AES, () -> {
            write("0x57", "0x83");
            inputs().getFirst().setText("0x1");

            assertEquals("1 · (x⁷ + x + 1) ≡ x⁷ + x + 1 (mod f)", texts(".equation").getFirst());
        });
    }

    /** Aynı girdinin sonucu cisme bağlıdır: 0x11D ile 57 · 83 = 31. */
    @Test
    void resultFollowsField() throws Exception {
        onScreen(AES, () -> {
            write("0x57", "0x83");
            screen.showField(new GaloisField(new Polynomial(0x11D)));

            assertTrue(texts(".forms").contains("0x31"), texts(".forms").toString());
        });
    }

    @Test
    void invalidInputLeavesNoResult() throws Exception {
        onScreen(AES, () -> {
            write("0x57", "1 2");

            assertEquals(List.of("Sonuç burada görünecek.", "Girdiler geçerli olunca kendiliğinden hesaplanır."),
                    texts(".result-area"));
            assertTrue(texts(".page").contains("\"1 2\" içinde boşluk var. Boşluk yalnızca + işaretinin çevresinde olabilir."));

            write("0x57", "0x83");
            assertEquals(8, steps().size());
        });
    }

    /** Küçük cisme geçince eski eleman cismin dışında kalır; eski sonuç ekranda duramaz. */
    @Test
    void operandOutsideNewFieldClearsResult() throws Exception {
        onScreen(AES, () -> {
            write("0x57", "0x83");
            screen.showField(App.OPENING_FIELD);

            assertEquals("Sonuç burada görünecek.", texts(".result-area").getFirst());
        });
    }

    /** Üst şerit ve girdi açıklamaları en uzun hâlindeyken bile sonuç, en küçük pencerede kaydırmadan görünür. */
    @Test
    void resultStaysVisibleInWorstCase() throws Exception {
        Fx.call(() -> {
            MainView view = App.createView(new GaloisField(new Polynomial(0x7FFFFFFFFFFFFEE5L)));
            Fx.all(view, ToggleButton.class).stream().filter(tab -> tab.getText().equals("Çarpım")).findFirst().orElseThrow().fire();
            List<TextField> inputs = Fx.all(view, TextField.class);
            inputs.get(0).setText("0x7FFFFFFFFFFFFFFF");
            Fx.all(view, Button.class).getFirst().fire();
            inputs.get(1).setText("0x3FFFFFFFFFFFFFFF");
            inputs.get(2).setText("0x3FFFFFFFFFFFFFFE");
            Fx.layout(view, 980, 680);

            assertEquals(List.of(), Fx.truncated(view));
            Node scroll = view.lookup(".plain-scroll");
            assertTrue(bottomOf(view.lookup(".equation")) <= bottomOf(scroll));
            assertTrue(bottomOf(scroll) <= 680);
            return null;
        });
    }

    /** Adımlar kaydırmadan da görünür; görünmeseydi kullanıcı altta bir tablo olduğunu anlamazdı. */
    @ParameterizedTest
    @CsvSource({"0x13, 980, 680, 2", "0x11B, 980, 680, 1", "0x13, 1240, 820, 4", "0x11B, 1240, 820, 4", "0x1002B, 1240, 820, 2"})
    void firstStepsAreVisible(long modulus, double width, double height, int expected) throws Exception {
        Fx.call(() -> {
            MainView view = App.createView(new GaloisField(new Polynomial(modulus)));
            Fx.all(view, ToggleButton.class).stream().filter(tab -> tab.getText().equals("Çarpım")).findFirst().orElseThrow().fire();
            Fx.layout(view, width, height);

            double bottom = bottomOf(view.lookup(".plain-scroll"));
            long visible = Fx.all(view.lookup(".steps"), Label.class).stream()
                    .filter(label -> List.of("eklenir", "atlanır").contains(label.getText()) && bottomOf(label) <= bottom).count();
            assertTrue(visible >= expected, visible + " adım görünüyor");
            return null;
        });
    }

    /** Hedef 50 ms'dir; testteki sınır, yavaş bir makinede de geçsin diye geniştir. */
    @Test
    void keystrokeIsFastInLargestField() throws Exception {
        onScreen(LARGEST, () -> {
            write("0x123456789ABCDEF", "0xFEDCBA987654321");
            texts(".steps");

            assertTimeout(Duration.ofSeconds(1), () -> {
                inputs().getFirst().setText("0x123456789ABCDE");
                texts(".steps");
            });
        });
    }

    /** AES örneğinin sekiz adımı açılış penceresinde kaydırmadan okunur; README'deki resim de budur. */
    @Test
    void aesStepsFitOpeningWindow() throws Exception {
        Fx.call(() -> {
            MainView view = App.createView(AES);
            Fx.tabs(view).get(1).fire();
            List<TextField> inputs = Fx.all(view.getCenter(), TextField.class);
            inputs.get(0).setText("0x57");
            inputs.get(1).setText("0x83");
            Fx.layout(view, 1240, 820);

            assertTrue(bottomOf(view.lookup(".steps")) <= bottomOf(view.lookup(".plain-scroll")),
                    bottomOf(view.lookup(".steps")) + " > " + bottomOf(view.lookup(".plain-scroll")));
            return null;
        });
    }

    /** b'nin 0 olan katsayısı toplama girmez; o satırın ara değerleri soluk yazılır. */
    @Test
    void skippedStepsAreFaded() throws Exception {
        onScreen(AES, () -> {
            write("0x57", "0x83");
            Fx.layout((Parent) screen.node(), 1240, 820);
            List<Label> values = Fx.all(screen.node().lookup(".steps"), Label.class).stream()
                    .filter(label -> label.getStyleClass().contains("math")).toList();
            List<Boolean> faded = values.stream().map(label -> label.getOpacity() < 1).toList();

            // 0x83 = 1000 0011: 0, 1 ve 7. katsayılar 1'dir. Her satırda iki ara değer vardır.
            assertEquals(Stream.of(false, false, true, true, true, true, true, false).flatMap(f -> Stream.of(f, f)).toList(), faded);
        });
    }

    /** Pano başka bir programda kilitliyse yazılamaz; "Kopyalandı" yalan olurdu. */
    @Test
    void failedCopyIsTold() throws Exception {
        Fx.call(() -> {
            screen = new MultiplyScreen(text -> false, Fx.turkish());
            screen.showField(AES);
            copyLink().fire();

            assertEquals("Kopyalanamadı", copyLink().getText());
            return null;
        });
    }

    /** Panoya değil verilen yere yazar; test kullanıcının panosunu bozmaz. */
    @Test
    void resultIsCopiedInHex() throws Exception {
        onScreen(AES, () -> {
            write("0x57", "0x83");
            copyLink().fire();

            assertEquals(List.of("0xC1"), copied);
            assertEquals("Kopyalandı", copyLink().getText());

            write("0x57", "1");
            assertEquals("Kopyala", copyLink().getText(), "yeni sonuç henüz kopyalanmadı");
        });
    }

    private Hyperlink copyLink() {
        Fx.layout((Parent) screen.node(), 980, 680);
        return Fx.all(screen.node(), Hyperlink.class).getFirst();
    }

    private static double bottomOf(Node node) {
        return node.localToScene(node.getLayoutBounds()).getMaxY();
    }

    private void onScreen(GaloisField field, Runnable check) throws Exception {
        Fx.call(() -> {
            screen = new MultiplyScreen(copied::add, Fx.turkish());
            screen.showField(field);
            check.run();
            return null;
        });
    }

    private void write(String a, String b) {
        inputs().get(0).setText(a);
        inputs().get(1).setText(b);
    }

    private List<TextField> inputs() {
        return Fx.all(screen.node(), TextField.class);
    }

    /** Verilen stildeki parçanın görünen metinleri. */
    private List<String> texts(String selector) {
        Fx.layout((Parent) screen.node(), 980, 600);
        return Fx.visibleTexts(screen.node().lookup(selector));
    }

    /** Metnin, verilen parçadaki ilk geçtiği yerin üst kenarı. */
    private double topOf(String text, String selector) {
        Fx.layout((Parent) screen.node(), 980, 600);
        return Fx.all(screen.node().lookup(selector), Label.class).stream()
                .filter(label -> label.getText().equals(text)).findFirst().orElseThrow()
                .localToScene(0, 0).getY();
    }

    /** Adım tablosunun satırları, başlık hariç. */
    private List<List<String>> steps() {
        List<String> cells = texts(".steps");
        return IntStream.range(0, cells.size() / STEP_COLUMNS)
                .mapToObj(row -> STEP_HEADS + row * STEP_COLUMNS)
                .map(start -> cells.subList(start, start + STEP_COLUMNS)).toList();
    }
}
