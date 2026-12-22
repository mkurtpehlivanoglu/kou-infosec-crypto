package g2fm.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import javafx.css.PseudoClass;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableRow;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Background;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Renkler ve klavye odağı. Sınırlar WCAG 2.2 AA düzeyinindir: yazıda 4,5, kutu çerçevesinde ve odakta 3. */
class ReadabilityTest {

    private static final double TEXT = 4.5;
    private static final double SHAPE = 3;

    /** Geçerli, geçersiz ve notlu girdilerle her ekranın bütün yazıları. */
    @ParameterizedTest
    @ValueSource(strings = {"", "x^99", "10"})
    void everyTextIsReadable(String input) throws Exception {
        Set<String> weak = new HashSet<>();
        for (long modulus : new long[] {0x13, 0x11B, 0x4000000020000001L}) {
            onEveryScreen(modulus, view -> {
                if (!input.isEmpty()) {
                    Fx.all(view, TextInputControl.class).forEach(box -> box.setText(input));
                    Fx.all(view.getTop(), Button.class).getFirst().fire();
                    Fx.layout(view, 1240, 820);
                }
                for (Text text : Fx.all(view, Text.class)) {
                    if (isShown(text) && !text.getText().isBlank()) {
                        Color background = backgroundOf(text);
                        double contrast = contrast(blend((Color) text.getFill(), opacityOf(text), background), background);
                        if (contrast < TEXT) {
                            weak.add(text.getText() + " " + text.getParent().getStyleClass() + " " + Math.round(contrast * 100) / 100.0);
                        }
                    }
                }
            });
        }
        assertEquals(Set.of(), weak);
    }

    /** Beyaz kutuyu açık zeminden ayıran yalnızca çerçevesidir. */
    @Test
    void inputsAndScrollBarsStandOut() throws Exception {
        onEveryScreen(0x4000000020000001L, view -> {
            for (TextInputControl input : Fx.all(view, TextInputControl.class)) {
                Color border = (Color) input.getBorder().getStrokes().getFirst().getTopStroke();
                assertTrue(contrast(border, backgroundOf(input.getParent())) >= SHAPE, "çerçeve " + border);
            }
            for (ScrollBar bar : Fx.all(view, ScrollBar.class)) {
                if (isShown(bar)) {
                    Region thumb = (Region) bar.lookup(".thumb");
                    Color fill = (Color) thumb.getBackground().getFills().getLast().getFill();
                    assertTrue(contrast(fill, backgroundOf(bar.getParent())) >= SHAPE, "çubuk " + fill);
                }
            }
        });
    }

    /** Klavyeyle gezen kullanıcı nerede olduğunu görmelidir. Odak, çevre uzunluğu kadar noktayı belirgin biçimde değiştirir. */
    @Test
    void keyboardFocusIsVisible() throws Exception {
        List<String> invisible = new ArrayList<>();
        onEveryScreen(0x13, view -> {
            Fx.all(view, TextField.class).getFirst().requestFocus();
            Set<Node> visited = new HashSet<>();
            while (visited.add(view.getScene().getFocusOwner())) {
                Fx.press(view.getScene().getFocusOwner(), KeyCode.TAB);
            }
            // Pencere açılmadığı için odaktaki denetim odak görünümünü kendiliğinden almaz; burada tek tek verilir.
            for (Node node : visited) {
                WritableImage plain = view.snapshot(new SnapshotParameters(), null);
                setFocusLook(node, true);
                view.applyCss();
                WritableImage focused = view.snapshot(new SnapshotParameters(), null);
                setFocusLook(node, false);
                view.applyCss();
                Bounds bounds = node.getLayoutBounds();
                long changed = changedPixels(plain, focused);
                if (changed < bounds.getWidth() + bounds.getHeight()) {
                    invisible.add(node.getStyleClass() + " " + changed);
                }
            }
        });
        assertEquals(List.of(), invisible);
    }

    /** Pencereyi dolduran bir alanın çerçevesi dışarıya çizilseydi üç kenarı pencerenin dışında kalırdı. */
    @Test
    void scrollAreaFocusShowsFourSides() throws Exception {
        List<String> hidden = new ArrayList<>();
        onEveryScreen(0x13, view -> {
            for (ScrollPane area : Fx.all(view, ScrollPane.class)) {
                if (!area.isFocusTraversable()) {
                    continue;
                }
                WritableImage plain = view.getScene().snapshot(null);
                setFocusLook(area, true);
                WritableImage focused = view.getScene().snapshot(null);
                setFocusLook(area, false);
                Bounds box = area.localToScene(area.getLayoutBounds());
                double width = box.getWidth();
                double height = box.getHeight();
                if (changedPixels(plain, focused, around(box.getMinX(), box.getMinY(), width, 0)) < width / 2
                        || changedPixels(plain, focused, around(box.getMinX(), box.getMaxY(), width, 0)) < width / 2
                        || changedPixels(plain, focused, around(box.getMinX(), box.getMinY(), 0, height)) < height / 2
                        || changedPixels(plain, focused, around(box.getMaxX(), box.getMinY(), 0, height)) < height / 2) {
                    hidden.add(area.getAccessibleText());
                }
            }
        });
        assertEquals(List.of(), hidden);
    }

    /** Odak çerçevesi yer kaplasaydı klavyeyle gezerken ekran titrerdi. */
    @Test
    void focusMovesNothing() throws Exception {
        Set<String> moved = new HashSet<>();
        onEveryScreen(0x13, view -> {
            for (Node node : Fx.all(view, Node.class)) {
                if (node.isFocusTraversable() && isShown(node)) {
                    Bounds before = node.localToScene(node.getLayoutBounds());
                    setFocusLook(node, true);
                    Fx.layout(view, 1240, 820);
                    if (!before.equals(node.localToScene(node.getLayoutBounds()))) {
                        moved.add(node.getStyleClass().toString());
                    }
                    setFocusLook(node, false);
                    Fx.layout(view, 1240, 820);
                }
            }
        });
        assertEquals(Set.of(), moved);
    }

    /** Seçili hücre ve satır yalnızca açık bir zeminle ayrılsaydı projektörde görünmezdi. */
    @Test
    void selectionStandsOut() throws Exception {
        onEveryScreen(0x13, view -> {
            for (ToggleButton tab : Fx.all(view.getTop(), ToggleButton.class)) {
                if (tab.isSelected()) {
                    Color line = (Color) tab.getBorder().getStrokes().getFirst().getBottomStroke();
                    assertTrue(contrast(line, backgroundOf(tab.getParent())) >= SHAPE, "sekme " + line);
                }
            }
            for (Node node : Fx.all(view.getCenter(), Node.class)) {
                if (node.getStyleClass().contains("matrix-cell") || node instanceof TableRow<?> row && row.getIndex() == 2) {
                    selectLook(node, false);
                    WritableImage plain = view.getScene().snapshot(null);
                    selectLook(node, true);
                    WritableImage selected = view.getScene().snapshot(null);
                    selectLook(node, false);
                    Bounds box = node.localToScene(node.getLayoutBounds());
                    assertTrue(changedPixels(plain, selected, box) >= box.getHeight(), node.getStyleClass().toString());
                }
            }
        });
    }

    private static void selectLook(Node node, boolean on) {
        node.pseudoClassStateChanged(PseudoClass.getPseudoClass("selected"), on);
    }

    /** Çizginin çevresi: çerçeve kenarın biraz içine ya da dışına çizilmiş olabilir. */
    private static Bounds around(double x, double y, double width, double height) {
        return new BoundingBox(x - 5, y - 5, width + 10, height + 10);
    }

    private static void setFocusLook(Node node, boolean on) {
        node.pseudoClassStateChanged(PseudoClass.getPseudoClass("focused"), on);
        node.pseudoClassStateChanged(PseudoClass.getPseudoClass("focus-visible"), on);
    }

    private static long changedPixels(WritableImage before, WritableImage after) {
        return changedPixels(before, after, new BoundingBox(0, 0, before.getWidth(), before.getHeight()));
    }

    private static long changedPixels(WritableImage before, WritableImage after, Bounds area) {
        PixelReader first = before.getPixelReader();
        PixelReader second = after.getPixelReader();
        long changed = 0;
        for (int y = (int) Math.max(0, area.getMinY()); y < Math.min(before.getHeight(), area.getMaxY()); y++) {
            for (int x = (int) Math.max(0, area.getMinX()); x < Math.min(before.getWidth(), area.getMaxX()); x++) {
                if (first.getArgb(x, y) != second.getArgb(x, y) && contrast(first.getColor(x, y), second.getColor(x, y)) >= SHAPE) {
                    changed++;
                }
            }
        }
        return changed;
    }

    private static void onEveryScreen(long modulus, Consumer<MainView> check) throws Exception {
        for (int i = 0; i < 4; i++) {
            int tab = i;
            Fx.call(() -> {
                MainView view = App.createView(new GaloisField(new Polynomial(modulus)));
                Fx.all(view.getTop(), ToggleButton.class).get(tab).fire();
                Fx.layout(view, 1240, 820);
                check.accept(view);
                return null;
            });
        }
    }

    private static boolean isShown(Node node) {
        return node == null || node.isVisible() && isShown(node.getParent());
    }

    /** En yakın boyalı zemin. Üst üste iki dolgu varsa sonuncusu görünür. */
    private static Color backgroundOf(Node node) {
        for (Node at = node; at != null; at = at.getParent()) {
            Background background = at instanceof Region region ? region.getBackground() : null;
            if (background != null && !background.getFills().isEmpty()
                    && background.getFills().getLast().getFill() instanceof Color color && color.getOpacity() == 1) {
                return color;
            }
        }
        throw new AssertionError("Zemin bulunamadı: " + node);
    }

    private static double opacityOf(Node node) {
        return node == null ? 1 : node.getOpacity() * opacityOf(node.getParent());
    }

    private static Color blend(Color ink, double opacity, Color background) {
        return background.interpolate(ink, opacity);
    }

    /** WCAG karşıtlık oranı: 1 ile 21 arası. */
    private static double contrast(Color a, Color b) {
        double first = luminance(a);
        double second = luminance(b);
        return (Math.max(first, second) + 0.05) / (Math.min(first, second) + 0.05);
    }

    private static double luminance(Color color) {
        return 0.2126 * linear(color.getRed()) + 0.7152 * linear(color.getGreen()) + 0.0722 * linear(color.getBlue());
    }

    private static double linear(double channel) {
        return channel <= 0.04045 ? channel / 12.92 : Math.pow((channel + 0.055) / 1.055, 2.4);
    }
}
