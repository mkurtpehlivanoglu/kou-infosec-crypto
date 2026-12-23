package g2fm.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;
import g2fm.text.Language;
import g2fm.text.Notation;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.control.ToggleButton;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Her ekranın uyduğu kurallar. Yeni ekran {@link App#createView} listesine eklenince kendiliğinden sınanır.
 *
 * <p>Ekran tek başına değil bütün pencerede ölçülür; yoksa üst şeridin kapladığı yer görülmezdi.
 */
class ScreenContractTest {

    private static final double WIDTH = 980;
    private static final double HEIGHT = 680;
    private static final int MAX_NODES = 2500;
    /** Sayıdan ya da simgeden sonra gelen ek: "62'ye". "x'in" doğru yazımdır. */
    private static final Pattern SUFFIX_AFTER_VALUE = Pattern.compile("[^\\p{L}]['’]\\p{L}");

    @Test
    void thereAreScreensToCheck() throws Exception {
        assertTrue(Fx.call(() -> tabs(App.createView(App.OPENING_FIELD)).size()) > 0);
    }

    @ParameterizedTest
    @ValueSource(longs = {0x2, 0x3, 0x7, 0x13, 0x1F, 0x11B, 0x409, 0x1002B, 0x4000000020000001L, 0x7FFFFFFFFFFFFEE5L})
    void everyScreenIsReadableInSmallestWindow(long modulus) throws Exception {
        onEveryScreen(modulus, view -> {
            assertEquals(List.of(), Fx.truncated(view));
            assertEquals(List.of(), Fx.visibleTexts(view).stream()
                    .filter(text -> SUFFIX_AFTER_VALUE.matcher(text).find()).toList());
            assertTrue(Fx.nodeCount(view) <= MAX_NODES, "düğüm sayısı " + Fx.nodeCount(view));
            for (Button button : Fx.all(view, Button.class)) {
                Bounds bounds = button.localToScene(button.getLayoutBounds());
                assertTrue(bounds.getMaxX() <= WIDTH && bounds.getMaxY() <= HEIGHT, button.getText() + " " + bounds);
            }
        });
    }

    /**
     * Ekran yalnızca etkin cismi anlatır, öncekinden iz taşımaz (F17).
     *
     * <p>Metinler sıralanır: tablolar satır düğümlerini yeniden kullanırken yerlerini değiştirir.
     */
    @ParameterizedTest
    @ValueSource(longs = {0x2, 0x3, 0x7, 0x13, 0x1F, 0x11B, 0x409, 0x1002B, 0x4000000020000001L, 0x7FFFFFFFFFFFFEE5L})
    void screenShowsOnlyActiveField(long modulus) throws Exception {
        onEveryScreen(modulus, view -> {
            int tab = selectedTab(view);
            List<String> direct = sortedTexts(view);

            MainView switched = App.createView(App.OPENING_FIELD);
            Fx.choose(switched, view.language().getValue());
            tabs(switched).get(tab).fire();
            Fx.layout(switched, WIDTH, HEIGHT);
            submit(switched, new Polynomial(modulus));

            assertEquals(direct, sortedTexts(switched));
        });
    }

    /** Kullanıcı hiçbir şey yazmadıysa hiçbir ekran hatayla açılmaz; örnekler cisme uyar (F18). */
    @ParameterizedTest
    @ValueSource(longs = {0x2, 0x3, 0x7, 0xB, 0x13, 0x1F, 0x4000000020000001L})
    void examplesAreValidInEveryField(long modulus) throws Exception {
        onEveryScreen(0x13, view -> {
            submit(view, new Polynomial(modulus));
            Fx.layout(view, WIDTH, HEIGHT);

            assertEquals(List.of(), Fx.all(view, Label.class).stream()
                    .filter(label -> label.getStyleClass().contains("error-text") && label.isVisible()).map(Label::getText).toList());
        });
    }

    /** Fare olmadan da her kutuya, düğmeye, tabloya ve kayan alana ulaşılır; hiçbir kutu Tab tuşunu yutmaz. */
    @ParameterizedTest
    @ValueSource(longs = {0x13, 0x4000000020000001L})
    void everythingIsReachableWithTab(long modulus) throws Exception {
        onEveryScreen(modulus, view -> {
            Fx.all(view, TextField.class).getFirst().requestFocus();
            Set<Node> visited = new HashSet<>();
            while (visited.add(view.getScene().getFocusOwner())) {
                Fx.press(view.getScene().getFocusOwner(), KeyCode.TAB);
            }

            List<Control> missed = Fx.all(view, Control.class).stream()
                    .filter(control -> control instanceof TextInputControl || control instanceof Button
                            || control instanceof TableView || control.getStyleClass().contains("plain-scroll"))
                    .filter(control -> isShown(control) && !visited.contains(control)).toList();
            assertEquals(List.of(), missed);
        });
    }

    /** Odak alan kutu, tablo ve kayan alanların hepsinin ekran okuyucuya söylenecek bir adı vardır. */
    @ParameterizedTest
    @ValueSource(longs = {0x13, 0x4000000020000001L})
    void everythingFocusableHasName(long modulus) throws Exception {
        onEveryScreen(modulus, view -> {
            Set<Node> labeled = Fx.all(view, Label.class).stream().map(Label::getLabelFor).filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            assertEquals(List.of(), Fx.all(view, Control.class).stream()
                    .filter(control -> control instanceof TextInputControl || control instanceof TableView
                            || control.getStyleClass().contains("plain-scroll"))
                    .filter(control -> !labeled.contains(control)
                            && (control.getAccessibleText() == null || control.getAccessibleText().isBlank())).toList());
        });
    }

    /** Çubuk, içerik taşınca belirir; kalınlığı sıfır olsaydı kullanıcı sağda sütun kaldığını göremez, oraya fareyle gidemezdi. */
    @ParameterizedTest
    @ValueSource(longs = {0x13, 0x1002B, 0x4000000020000001L})
    void scrollBarsCanBeSeen(long modulus) throws Exception {
        onEveryScreen(modulus, view -> {
            for (ScrollBar bar : Fx.all(view, ScrollBar.class)) {
                if (isShown(bar)) {
                    assertTrue(Math.min(bar.getWidth(), bar.getHeight()) >= 8, bar + " " + bar.getWidth() + " × " + bar.getHeight());
                }
            }
        });
    }

    private static boolean isShown(Node node) {
        return node == null || node.isVisible() && isShown(node.getParent());
    }

    /** Her ekran her dilde sınanır: İngilizce yazılar daha uzun olabilir, kesilmemeli ve pencereden taşmamalıdır. */
    private static void onEveryScreen(long modulus, Consumer<MainView> check) throws Exception {
        GaloisField field = new GaloisField(new Polynomial(modulus));
        int count = Fx.call(() -> tabs(App.createView(field)).size());
        for (Language language : Language.values()) {
            for (int i = 0; i < count; i++) {
                int tab = i;
                Fx.call(() -> {
                    MainView view = App.createView(field);
                    Fx.choose(view, language);
                    tabs(view).get(tab).fire();
                    Fx.layout(view, WIDTH, HEIGHT);
                    check.accept(view);
                    return null;
                });
            }
        }
    }

    private static List<String> sortedTexts(MainView view) {
        Fx.layout(view, WIDTH, HEIGHT);
        return Fx.visibleTexts(view).stream().sorted().toList();
    }

    private static void submit(MainView view, Polynomial f) {
        Fx.all(view.getTop(), TextField.class).getFirst().setText(Notation.typed(f));
        Fx.all(view.getTop(), Button.class).getFirst().fire();
    }

    private static List<ToggleButton> tabs(MainView view) {
        return Fx.tabs(view);
    }

    private static int selectedTab(MainView view) {
        return tabs(view).stream().map(ToggleButton::isSelected).toList().indexOf(true);
    }
}
