package g2fm.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;
import g2fm.text.MatrixParser;
import java.util.List;
import java.util.stream.Stream;
import javafx.geometry.Bounds;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleButton;
import javafx.scene.text.Text;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Sağ kenarda kesilen içerik, devamı olduğunu gösterir (M3). */
class ScrollCueTest {

    private static final int ELEMENTS = 0;
    private static final int MATRIX = 2;

    /** En küçük pencerede AES tablosunun polinomları kenarda kesilir: 0x7 satırı x² + x diye okunmasın. */
    @Test
    void cutPolynomialIsMarked() throws Exception {
        Fx.call(() -> {
            ScrollCue elements = cues(open(0x11B, ELEMENTS, 980)).getFirst();

            assertTrue(cutTexts(elements).contains("x² + x + 1"), cutTexts(elements).toString());
            assertTrue(mark(elements).isVisible());
            return null;
        });
    }

    /** Sona kayınca gizli bir şey kalmaz; içerik sığıyorsa işaret hiç çıkmaz. */
    @Test
    void markDisappearsAtTheEndAndWhenEverythingFits() throws Exception {
        Fx.call(() -> {
            MainView view = open(0x11B, ELEMENTS, 980);
            ScrollCue elements = cues(view).getFirst();
            ScrollBar across = across(elements);
            across.setValue(across.getMax() / 2);
            assertTrue(mark(elements).isVisible(), "yarı yolda");
            across.setValue(across.getMax());
            Fx.layout(view, 980, 680);
            assertFalse(mark(elements).isVisible(), "sonda");
            assertEquals(List.of(), cutTexts(elements));

            assertFalse(mark(cues(open(0x13, ELEMENTS, 1240)).getFirst()).isVisible(), "sığıyor");
            return null;
        });
    }

    /** Hangi ekranda, hangi cisimde olursa olsun yana kayan her alan işaretlidir. 16 × 16 matriste iki alan da taşar. */
    @ParameterizedTest
    @ValueSource(longs = {0x2, 0x13, 0x11B, 0x1002B, 0x7FFFFFFFFFFFFEE5L})
    void everySidewaysScrollIsMarked(long modulus) throws Exception {
        Fx.call(() -> {
            for (int tab = 0; tab < 4; tab++) {
                MainView view = open(modulus, tab, 980);
                if (tab == MATRIX) {
                    String full = ("1 ".repeat(MatrixParser.MAX_SIZE) + "\n").repeat(MatrixParser.MAX_SIZE);
                    Fx.all(view.getCenter(), TextArea.class).forEach(input -> input.setText(full));
                    Fx.layout(view, 980, 680);
                }
                List<ScrollBar> marked = cues(view).stream().filter(cue -> mark(cue).isVisible()).map(ScrollCueTest::across).toList();
                List<ScrollBar> sideways = Fx.all(view.getCenter(), ScrollBar.class).stream()
                        .filter(bar -> bar.getOrientation() == Orientation.HORIZONTAL && bar.isVisible()).toList();
                assertEquals(sideways, marked, tab + ". ekran");
            }
            return null;
        });
    }

    /** İşaret başlığı ve kaydırma çubuklarını örtmez, tıklamayı da yutmaz. */
    @Test
    void markCoversNeitherHeaderNorBars() throws Exception {
        Fx.call(() -> {
            ScrollCue elements = cues(open(0x11B, ELEMENTS, 980)).getFirst();
            Bounds mark = onScene(mark(elements));
            Stream.concat(Stream.of(elements.lookup(".column-header-background")),
                            Fx.all(elements, ScrollBar.class).stream().filter(Node::isVisible))
                    .forEach(part -> {
                        Bounds other = onScene(part);
                        assertTrue(mark.getMinY() >= other.getMaxY() - 1 || mark.getMaxY() <= other.getMinY() + 1
                                || mark.getMaxX() <= other.getMinX() + 1, part + " " + other + " " + mark);
                    });
            assertTrue(mark(elements).isMouseTransparent());
            return null;
        });
    }

    private static MainView open(long modulus, int tab, double width) {
        MainView view = App.createView(new GaloisField(new Polynomial(modulus)));
        Fx.all(view.getTop(), ToggleButton.class).get(tab).fire();
        Fx.layout(view, width, 680);
        return view;
    }

    private static List<ScrollCue> cues(MainView view) {
        return Fx.all(view.getCenter(), ScrollCue.class);
    }

    private static Node mark(ScrollCue cue) {
        return cue.lookup(".scroll-cue");
    }

    private static ScrollBar across(ScrollCue cue) {
        return Fx.all(cue, ScrollBar.class).stream().filter(bar -> bar.getOrientation() == Orientation.HORIZONTAL).findFirst().orElseThrow();
    }

    /** Alanın sağ kenarını aşan hücre yazıları. */
    private static List<String> cutTexts(ScrollCue cue) {
        double right = onScene(cue).getMaxX();
        return Fx.tableRows(cue).stream().flatMap(row -> Fx.all(row, Text.class).stream())
                .filter(text -> onScene(text).getMaxX() > right).map(Text::getText).toList();
    }

    private static Bounds onScene(Node node) {
        return node.localToScene(node.getLayoutBounds());
    }
}
