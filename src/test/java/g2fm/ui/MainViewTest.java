package g2fm.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;
import g2fm.text.Bilingual;
import g2fm.text.PolynomialParser;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import org.junit.jupiter.api.Test;

class MainViewTest {

    private static final GaloisField INITIAL = new GaloisField(new Polynomial(0x13));

    /** Kendisine verilen cisimleri yazar; içeriği yalnızca adıdır. */
    private static final class FakeScreen implements Screen {

        private final String title;
        private final Label node;
        private final List<GaloisField> shown = new ArrayList<>();

        FakeScreen(String title) {
            this.title = title;
            this.node = new Label("içerik: " + title);
        }

        @Override
        public Bilingual title() {
            return new Bilingual() {
                @Override
                public String turkish() {
                    return title;
                }

                @Override
                public String english() {
                    return title;
                }
            };
        }

        @Override
        public Node node() {
            return node;
        }

        @Override
        public void showField(GaloisField field) {
            shown.add(field);
        }
    }

    private List<FakeScreen> screens;
    private MainView view;

    @Test
    void firstScreenOpensAndEveryScreenGetsInitialField() throws Exception {
        onView(() -> {
            assertEquals("içerik: Elemanlar", openContent());
            screens.forEach(screen -> assertEquals(List.of(INITIAL), screen.shown));
        });
    }

    /** Gizli ekranlar da yeni cismi hemen alır; sonradan açılınca eski sonuç görünmez (F17). */
    @Test
    void acceptedFieldReachesEveryScreenOnce() throws Exception {
        onView(() -> {
            submit("0xB");

            GaloisField accepted = new GaloisField(new Polynomial(0xB));
            screens.forEach(screen -> assertEquals(List.of(INITIAL, accepted), screen.shown));
        });
    }

    @Test
    void rejectedFieldReachesNoScreen() throws Exception {
        onView(() -> {
            submit("x^4+1");

            screens.forEach(screen -> assertEquals(List.of(INITIAL), screen.shown));
        });
    }

    @Test
    void tabsSwitchScreens() throws Exception {
        onView(() -> {
            tab(1).fire();
            assertEquals("içerik: Çarpım", openContent());

            view.open(screens.get(2));
            assertEquals("içerik: Matris çarpımı", openContent());
            assertTrue(tab(2).isSelected());
        });
    }

    /** Geçiş düğmesi ikinci kez basılınca seçimi kaldırır; sekmede bu, hiçbir sekmenin seçili görünmemesi demek olurdu. */
    @Test
    void openTabStaysSelectedWhenPressedAgain() throws Exception {
        onView(() -> {
            tab(0).fire();

            assertTrue(tab(0).isSelected());
            assertEquals("içerik: Elemanlar", openContent());
        });
    }

    @Test
    void explanationLinkPassesRejectedPolynomial() throws Exception {
        onView(() -> {
            List<Polynomial> explained = new ArrayList<>();
            view.onExplain(explained::add);
            submit("x^4+1");

            Fx.all(view, Hyperlink.class).getFirst().fire();

            assertEquals(List.of(new Polynomial(0x11)), explained);
        });
    }

    /** En uzun polinom etkinken uzun bir ret iletisi de görünse ekranlara yer kalmalıdır. */
    @Test
    void barLeavesRoomInWorstCase() throws Exception {
        onView(() -> {
            submit("0x7FFFFFFFFFFFFEE5");
            submit("0x7FFFFFFFFFFFFFFF");
            Fx.layout(view, 980, 680);

            double height = view.getTop().getLayoutBounds().getHeight();
            assertTrue(height <= 260, "üst şerit " + height + " px");
            assertEquals(List.of(), Fx.truncated(view));
            Fx.all(view.getTop(), Button.class).forEach(button -> assertTrue(rightEdge(button) <= 980, button.getText()));
        });
    }

    /** Yanlışlıkla yapıştırılan uzun metin, sekmeleri ve ret nedenini pencerenin dışına itmemelidir. */
    @Test
    void longestUnreadableTextKeepsTabsInWindow() throws Exception {
        onView(() -> {
            submit("0x7FFFFFFFFFFFFEE5");
            submit("0x" + "W".repeat(PolynomialParser.MAX_LENGTH - 2));
            Fx.layout(view, 980, 680);

            double height = view.getTop().getLayoutBounds().getHeight();
            assertTrue(height <= 260, "üst şerit " + height + " px");
            assertEquals(List.of(), Fx.truncated(view));
        });
    }

    private void onView(Runnable check) throws Exception {
        Fx.call(() -> {
            screens = Stream.of("Elemanlar", "Çarpım", "Matris çarpımı", "İndirgenemezlik (Rabin)")
                    .map(FakeScreen::new).toList();
            view = new MainView(List.copyOf(screens), INITIAL, Fx.turkish());
            check.run();
            return null;
        });
    }

    private void submit(String f) {
        Fx.all(view.getTop(), TextField.class).getFirst().setText(f);
        Fx.all(view.getTop(), Button.class).getFirst().fire();
    }

    private ToggleButton tab(int index) {
        return Fx.tabs(view).get(index);
    }

    private String openContent() {
        Fx.layout(view, 980, 680);
        return String.join("|", Fx.visibleTexts(view.getCenter()));
    }

    private static double rightEdge(Node node) {
        return node.localToScene(node.getLayoutBounds()).getMaxX();
    }
}
