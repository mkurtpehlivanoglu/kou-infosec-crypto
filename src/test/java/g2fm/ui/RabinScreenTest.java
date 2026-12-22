package g2fm.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;
import g2fm.text.Notation;
import java.time.Duration;
import java.util.List;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class RabinScreenTest {

    private static final GaloisField AES = new GaloisField(new Polynomial(0x11B));
    private static final long DENSE = 0x7FFFFFFFFFFFFEE5L;

    private RabinScreen screen;

    /** Açılışta etkin cismin f(x) polinomu sınanır. */
    @Test
    void testsActiveModulus() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            assertEquals("x^4+x+1", input().getText());
            assertEquals(List.of("indirgenemez"), chips(screen.node()));
            assertTrue(texts().containsAll(List.of("f(x) = x⁴ + x + 1", "x⁴ + x + 1   (0x13)", "Adım 1: n'nin asal bölenleri",
                    "Kare alma zinciri")), texts().toString());
        });
    }

    /** K16'nın karşı örneği: ikinci adım geçer, üçüncü kalır. Zincirde testin kullandığı satırlar (k = 1, n = 5) kalındır. */
    @Test
    void onlyThirdStepCatchesFactorsOfOtherDegree() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            input().setText("x^5+x^4+1");

            assertEquals(List.of("indirgenebilir"), chips(screen.node()));
            assertEquals(List.of("✓", "✗"), marks());
            assertTrue(texts().contains("kalan = x³ + x² + 1 ≠ x"), texts().toString());
            assertEquals(List.of("1", "5"), Fx.all(screen.node(), Label.class).stream()
                    .filter(label -> label.getStyleClass().containsAll(List.of("chain-key", "chain-index")))
                    .map(Label::getText).toList());
        });
    }

    /** Çarpanlar yalnızca indirgenebilir polinomda yazılır (F15). */
    @Test
    void reduciblePolynomialShowsItsFactors() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            assertTrue(texts().stream().noneMatch(text -> text.startsWith("Çarpanları")), texts().toString());

            input().setText("x^5+x^4+1");
            assertTrue(texts().contains("Çarpanları: (x² + x + 1) · (x³ + x + 1)"), texts().toString());
        });
    }

    /** Uzun çarpan satırı, uzun başlık gibi küçük puntoyla yazılır; yoksa adımları ekranın altına iterdi. */
    @Test
    void longFactorLineIsAsSmallAsLongHeading() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            input().setText("0x7FFFFFFFFFFFFFFF");
            texts();

            assertEquals(labelStartingWith("f(x) = ").getFont().getSize(), labelStartingWith("Çarpanları: ").getFont().getSize());
        });
    }

    @Test
    void constantIsRejectedAndLeavesNoOldResult() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            input().setText("1");

            assertEquals(List.of(), chips(screen.node()));
            assertTrue(texts().containsAll(List.of("Sabit polinom kullanılamaz; f(x) en az birinci dereceden olmalı.",
                    "Sonuç burada görünecek.")), texts().toString());
            assertFalse(texts().contains("Kare alma zinciri"), texts().toString());
        });
    }

    /** Birinci derecede adım da zincir de yoktur; tek cümle yeter. */
    @Test
    void firstDegreeNeedsOneSentence() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            input().setText("x+1");

            assertEquals(List.of("indirgenemez"), chips(screen.node()));
            assertTrue(texts().contains(
                    "Birinci dereceden bir polinom, daha küçük dereceli iki polinomun çarpımı olamaz: f indirgenemez."), texts().toString());
            assertFalse(texts().contains("Kare alma zinciri"), texts().toString());
        });
    }

    /** Ekrandaki sonuç kutudaki polinoma aittir; kullanıcı bir şey yazmadıysa cisim değişince kutuya yeni f gelir (F16). */
    @Test
    void newFieldReplacesPolynomial() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            screen.showField(AES);

            assertEquals("x^8+x^4+x^3+x+1", input().getText());
            assertTrue(texts().contains("f(x) = x⁸ + x⁴ + x³ + x + 1"), texts().toString());
        });
    }

    /** Kullanıcının yazdığı polinom cisim kurulunca silinmez; sonuç zaten kutudaki polinoma aittir (F16). */
    @Test
    void typedPolynomialSurvivesNewField() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            input().setText("0x31");
            screen.showField(AES);

            assertEquals("0x31", input().getText());
            assertTrue(texts().contains("f(x) = x⁵ + x⁴ + 1"), texts().toString());
        });
    }

    /** Reddedilen polinomun bağlantısı bu ekranı o polinomla açar; etkin cisim değişmez (F16). */
    @Test
    void rejectedPolynomialOpensHere() throws Exception {
        Fx.call(() -> {
            MainView view = App.createView(App.OPENING_FIELD);
            Fx.all(view.getTop(), TextField.class).getFirst().setText("x^4+1");
            Fx.all(view.getTop(), Button.class).getFirst().fire();
            Fx.all(view.getTop(), Hyperlink.class).getFirst().fire();
            Fx.layout(view, 1240, 820);

            ToggleButton selected = Fx.all(view.getTop(), ToggleButton.class).stream().filter(ToggleButton::isSelected)
                    .findFirst().orElseThrow();
            assertEquals("İndirgenemezlik (Rabin)", selected.getText());
            assertEquals("x^4+1", Fx.all(view.getCenter(), TextField.class).getFirst().getText());
            assertEquals(List.of("indirgenebilir"), chips(view.getCenter()));
            return null;
        });
    }

    /** En uzun polinomlar dar ekranda da kesilmeden çizilir. Sayfa yana kaymaz; sağ kenarı aşan yazı okunmaz. */
    @ParameterizedTest
    @ValueSource(longs = {DENSE, 0x7FFFFFFFFFFFFFFFL, 0x4000000000000003L})
    void longestPolynomialsFit(long f) throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            input().setText(Notation.typed(new Polynomial(f)));
            Fx.layout((Parent) screen.node(), 980, 520);

            assertEquals(List.of(), Fx.truncated(screen.node()));
            assertEquals(List.of(), beyondRightEdge());
            assertEquals(1, chips(screen.node()).size());
        });
    }

    /** Önce bir kez çizilir: ilk çizim JVM'i ısıtır, ölçülen ikinci tuştur. Sınır, yavaş bir makinede de geçsin diye geniştir. */
    @Test
    void keystrokeIsFastForLongestPolynomials() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            input().setText(Notation.typed(new Polynomial(DENSE)));
            Fx.layout((Parent) screen.node(), 980, 520);

            assertTimeout(Duration.ofSeconds(1), () -> {
                input().setText(Notation.typed(new Polynomial(0x7FFFFFFFFFFFFFFFL)));
                Fx.layout((Parent) screen.node(), 980, 520);
            });
        });
    }

    /** Kutu yazdıkça genişleyip daralmaz; uzun ön izleme kutunun altında sayfa genişliğinde sarılır. */
    @Test
    void inputKeepsItsWidth() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            input().setText("x+1");
            double narrow = input().getWidth();
            input().setText(Notation.typed(new Polynomial(DENSE)));

            assertEquals(narrow, input().getWidth());
        });
    }

    /** Geniş pencerede adımlar yer kaplasa da zincir okunur genişlikte kalır. */
    @Test
    void chainKeepsReadableWidth() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            input().setText("x^6+x^5+x^4+x^3+x^2+x");
            texts();

            Node chain = screen.node().lookup(".chain");
            assertTrue(chain.getLayoutBounds().getWidth() >= RabinScreen.CHAIN_MIN_WIDTH, chain.getLayoutBounds().toString());
        });
    }

    /** Zincirde polinom sınıra kadar yazılır; üstünde satırlar çok uzar ve değer yalnızca hex okunur. */
    @Test
    void chainWritesPolynomialsUpToLimit() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            input().setText(Notation.typed(Polynomial.monomial(RabinScreen.CHAIN_POLYNOMIAL_MAX_N).plus(Polynomial.ONE)));
            assertTrue(texts().containsAll(List.of("mod f", "hex")), texts().toString());

            input().setText(Notation.typed(Polynomial.monomial(RabinScreen.CHAIN_POLYNOMIAL_MAX_N + 1).plus(Polynomial.ONE)));
            assertTrue(texts().contains("mod f (hex)"), texts().toString());
            assertFalse(texts().contains("hex"), texts().toString());
        });
    }

    /** Sınırdaki en uzun polinomlar da en küçük pencerede tek satırda durur; sarılan satırlar zinciri okunmaz yapardı. */
    @Test
    void chainRowsStayOnOneLine() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            for (long low : new long[] {0x1B, 0x2D, 0xFF}) {
                input().setText(Notation.typed(Polynomial.monomial(RabinScreen.CHAIN_POLYNOMIAL_MAX_N).plus(new Polynomial(low))));
                Fx.layout((Parent) screen.node(), 980, 520);

                List<Label> cells = Fx.all(screen.node().lookup(".chain .steps"), Label.class);
                double oneLine = cells.getFirst().getHeight();
                assertEquals(List.of(), cells.stream().filter(cell -> cell.getHeight() > 1.8 * oneLine).map(Label::getText).toList());
                assertEquals(List.of(), beyondRightEdge());
            }
        });
    }

    private void onScreen(GaloisField field, Runnable check) throws Exception {
        Fx.call(() -> {
            screen = new RabinScreen();
            screen.showField(field);
            check.run();
            return null;
        });
    }

    /** Kaydırma alanı içeriğini ancak sahneye konunca ağaca ekler; bu yüzden önce yerleşim yapılır. */
    private TextField input() {
        Fx.layout((Parent) screen.node(), 1240, 660);
        return Fx.all(screen.node(), TextField.class).getFirst();
    }

    private List<String> texts() {
        Fx.layout((Parent) screen.node(), 1240, 660);
        assertEquals(List.of(), Fx.truncated(screen.node()));
        return Fx.visibleTexts(screen.node());
    }

    private List<String> marks() {
        texts();
        return Fx.all(screen.node(), Label.class).stream().filter(label -> label.getStyleClass().contains("mark"))
                .map(Label::getText).toList();
    }

    private List<String> beyondRightEdge() {
        ScrollPane page = (ScrollPane) screen.node();
        double right = page.localToScene(page.getLayoutBounds()).getMinX() + page.getViewportBounds().getWidth();
        return Fx.all(page, Labeled.class).stream()
                .filter(label -> label.isVisible() && label.localToScene(label.getLayoutBounds()).getMaxX() > right + 0.5)
                .map(Labeled::getText).toList();
    }

    private Label labelStartingWith(String start) {
        return Fx.all(screen.node(), Label.class).stream().filter(label -> label.getText().startsWith(start)).findFirst().orElseThrow();
    }

    private static List<String> chips(Node node) {
        return Fx.all(node, Label.class).stream().filter(label -> label.isVisible() && label.getStyleClass().contains("chip"))
                .map(Label::getText).toList();
    }
}
