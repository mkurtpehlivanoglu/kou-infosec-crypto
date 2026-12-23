package g2fm.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;
import g2fm.text.Language;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableColumnBase;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.skin.TableColumnHeader;
import javafx.scene.input.KeyCode;
import javafx.scene.text.Text;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * F22: dil değişince yalnızca yazılar değişir. Kullanıcının yazdığı metin, etkin cisim, sonuç, seçili hücre ve tablodaki yeri
 * yerinde kalır; gizli ekranlar da yeni dile geçer.
 */
class LanguageSwitchTest {

    private static final GaloisField LARGE = new GaloisField(new Polynomial(0x4000000020000001L));

    @Test
    void opensInTurkishWithOneLanguageSelected() throws Exception {
        List<String> selected = Fx.call(() -> languageButtons(App.createView(App.OPENING_FIELD)).stream()
                .filter(ToggleButton::isSelected).map(ToggleButton::getText).toList());

        assertEquals(List.of("TR"), selected);
    }

    /** Seçili dile yeniden basmak seçimi kaldırmaz; sekmeler gibi bir dil hep seçilidir. */
    @Test
    void selectedLanguageStaysSelectedWhenPressedAgain() throws Exception {
        Fx.call(() -> {
            MainView view = App.createView(App.OPENING_FIELD);
            Fx.choose(view, Language.ENGLISH);
            Fx.choose(view, Language.ENGLISH);

            assertEquals(Language.ENGLISH, view.language().getValue());
            assertEquals(List.of("EN"), languageButtons(view).stream().filter(ToggleButton::isSelected).map(ToggleButton::getText)
                    .toList());
            return null;
        });
    }

    /**
     * Dil bir ayardır, gidilecek bir yer değildir: seçici sekme satırının sağ ucunda, sekmelerden geniş bir boşlukla ayrı durur ve sekme
     * görünümünü almaz. Sağ kenarı "Cismi kur" düğmesininkiyle hizalıdır; satırı uzatmaz. İki dilde ve iki pencere boyunda da.
     */
    @ParameterizedTest
    @CsvSource({"1240, 820, TURKISH", "980, 680, TURKISH", "1240, 820, ENGLISH", "980, 680, ENGLISH"})
    void languageSwitchSitsApartAtRightEndOfTabRow(double width, double height, Language language) throws Exception {
        Fx.call(() -> {
            MainView view = App.createView(App.OPENING_FIELD);
            Fx.choose(view, language);
            Fx.layout(view, width, height);
            Bounds button = inScene(Fx.all(view.getTop(), Button.class).getFirst());
            Bounds lastTab = inScene(Fx.tabs(view).getLast());
            Bounds bar = inScene(languageButtons(view).getFirst().getParent());

            assertTrue(languageButtons(view).stream().noneMatch(choice -> choice.getStyleClass().contains("nav-button")));
            assertTrue(bar.getMinY() > lastTab.getMinY() && bar.getMaxY() < lastTab.getMaxY(), bar + " / " + lastTab);
            assertTrue(bar.getMinX() - lastTab.getMaxX() > 100, "sekmelere yakın: " + bar + " / " + lastTab);
            assertEquals(button.getMaxX(), bar.getMaxX(), 1);
            assertEquals(List.of(), Fx.truncated(view.getTop()));
            return null;
        });
    }

    /**
     * Tab tuşu f(x) kutusundan "Cismi kur" düğmesine, sonra açık sekmeye, en son seçili dile gider: ekrandaki sıra budur. Dil
     * grubuna seçili düğmeden girilir, öteki dil ok tuşuyla seçilir (düğme grubu böyle gezilir).
     */
    @Test
    void keyboardReachesLanguageAfterTabs() throws Exception {
        List<String> order = Fx.call(() -> {
            MainView view = App.createView(App.OPENING_FIELD);
            Fx.layout(view, 1240, 820);
            Fx.all(view.getTop(), TextField.class).getFirst().requestFocus();
            List<String> visited = new ArrayList<>();
            for (int i = 0; i < 4; i++) {
                Node focused = view.getScene().getFocusOwner();
                visited.add(focused instanceof Labeled labeled ? labeled.getText() : "f(x)");
                Fx.press(focused, KeyCode.TAB);
            }
            ToggleButton turkish = languageButtons(view).getFirst();
            turkish.requestFocus();
            Fx.press(turkish, KeyCode.RIGHT);
            visited.add("→ " + view.language().getValue());
            return visited;
        });

        assertEquals(List.of("f(x)", "Cismi kur", "Elemanlar", "TR", "→ ENGLISH"), order);
    }

    /** Ekran okuyucu düğmeyi kısaltmayla değil, dilin kendi adıyla söyler. */
    @Test
    void languageButtonsHaveSpokenNames() throws Exception {
        List<String> names = Fx.call(() -> languageButtons(App.createView(App.OPENING_FIELD)).stream()
                .map(ToggleButton::getAccessibleText).toList());

        assertEquals(List.of("Türkçe", "English"), names);
    }

    /** İngilizceye geçip dönünce her ekran, gizli olanlar da, açılıştaki Türkçe yazılarına harfi harfine döner. */
    @Test
    void switchingBackRestoresEveryTurkishText() throws Exception {
        Fx.call(() -> {
            MainView view = App.createView(App.OPENING_FIELD);
            List<String> before = textsOfEveryTab(view);
            Fx.tabs(view).getFirst().fire();
            Fx.choose(view, Language.ENGLISH);
            Fx.choose(view, Language.TURKISH);

            assertEquals(before, textsOfEveryTab(view));
            return null;
        });
    }

    /** Dil düğmesine ilk ekrandayken basılır; öteki ekranlar o sırada gizlidir ama yine de İngilizceye geçer. */
    @Test
    void hiddenScreensFollowTheLanguage() throws Exception {
        Fx.call(() -> {
            MainView view = App.createView(App.OPENING_FIELD);
            Fx.choose(view, Language.ENGLISH);
            Fx.tabs(view).get(3).fire();
            Fx.layout(view, 1240, 820);

            assertTrue(Fx.visibleTexts(view.getCenter()).contains("Rabin's irreducibility test"));
            assertTrue(Fx.visibleTexts(view.getCenter()).contains("irreducible"));
            return null;
        });
    }

    @Test
    void typedInputsAndResultStay() throws Exception {
        Fx.call(() -> {
            MainView view = App.createView(App.OPENING_FIELD);
            Fx.tabs(view).get(1).fire();
            Fx.layout(view, 1240, 820);
            List<TextField> operands = Fx.all(view.getCenter(), TextField.class);
            operands.get(0).setText("x^2");
            operands.get(1).setText("0x3");
            Fx.layout(view, 1240, 820);
            String equation = equation(view);

            Fx.choose(view, Language.ENGLISH);
            Fx.layout(view, 1240, 820);

            assertEquals(List.of("x^2", "0x3"), Fx.all(view.getCenter(), TextField.class).stream().map(TextField::getText).toList());
            assertEquals("x² · (x + 1) ≡ x³ + x² (mod f)", equation);
            assertEquals(equation, equation(view));
            return null;
        });
    }

    /** Hata iletisini ayrıştırıcı yazar; dil değişince metin yeniden okunur, kırmızı çerçeve kalır. */
    @Test
    void inputErrorIsRewrittenInNewLanguage() throws Exception {
        Fx.call(() -> {
            MainView view = App.createView(App.OPENING_FIELD);
            Fx.tabs(view).get(1).fire();
            TextField a = Fx.all(view.getCenter(), TextField.class).getFirst();
            a.setText("zz");
            Fx.choose(view, Language.ENGLISH);
            Fx.layout(view, 1240, 820);

            assertTrue(errors(view).contains("\"zz\" could not be read. Enter a polynomial (x^3+x+1), a hexadecimal number (0xB), "
                    + "a binary number (0b1011), or a decimal number (11)."), errors(view).toString());
            assertTrue(a.getStyleClass().contains("input-error"));
            assertTrue(Fx.visibleTexts(view.getCenter()).contains("The result will appear here."));
            return null;
        });
    }

    @Test
    void selectedMatrixCellStays() throws Exception {
        Fx.call(() -> {
            MainView view = App.createView(App.OPENING_FIELD);
            Fx.tabs(view).get(2).fire();
            Fx.layout(view, 1240, 820);
            List<ToggleButton> cells = Fx.all(view.getCenter(), ToggleButton.class);
            cells.get(2).fire();
            Fx.choose(view, Language.ENGLISH);
            Fx.layout(view, 1240, 820);

            assertTrue(Fx.all(view.getCenter(), ToggleButton.class).get(2).isSelected());
            assertTrue(Fx.visibleTexts(view.getCenter()).contains("C₃₁ = row 3 · column 1"));
            assertEquals("Row 3, column 1: 0xA", Fx.all(view.getCenter(), ToggleButton.class).get(2).getAccessibleText());
            return null;
        });
    }

    /** Büyük cisimde "git" kutusuyla uzak bir satıra gidilmişse dil değişince tablo başa dönmez. */
    @Test
    void tablePositionAndSelectionStay() throws Exception {
        Fx.call(() -> {
            MainView view = App.createView(LARGE);
            Fx.layout(view, 1240, 820);
            TextField gotoElement = Fx.all(view.getCenter(), TextField.class).getFirst();
            gotoElement.setText("0x123456789");
            TableView<?> table = Fx.all(view.getCenter(), TableView.class).getFirst();
            List<?> rows = List.copyOf(table.getItems());
            Object selected = table.getSelectionModel().getSelectedItem();

            Fx.choose(view, Language.ENGLISH);
            Fx.layout(view, 1240, 820);

            assertEquals(rows, List.copyOf(table.getItems()));
            assertEquals(selected, table.getSelectionModel().getSelectedItem());
            assertEquals("0x123456789", gotoElement.getText());
            assertTrue(Fx.visibleTexts(view.getCenter()).contains("Go to element"));
            assertEquals(List.of("Hex", "Decimal", "Bits", "Polynomial"),
                    table.getColumns().stream().map(TableColumnBase::getText).toList());
            return null;
        });
    }

    /** Ret iletisi yeni dilde yeniden yazılır; etkin cisim ve "Nedenini göster" bağlantısı kalır. */
    @Test
    void rejectionIsRewrittenAndActiveFieldStays() throws Exception {
        Fx.call(() -> {
            MainView view = App.createView(App.OPENING_FIELD);
            Fx.all(view.getTop(), TextField.class).getFirst().setText("x^4+1");
            Fx.all(view.getTop(), Button.class).getFirst().fire();
            Fx.choose(view, Language.ENGLISH);
            Fx.layout(view, 1240, 820);

            List<String> header = Fx.visibleTexts(view.getTop());
            assertTrue(header.contains("x⁴ + 1 is reducible; it does not define a field. The active field remains GF(2⁴)."),
                    header.toString());
            assertTrue(header.contains("Show why"));
            assertEquals("GF(2⁴)", header.getFirst());
            Hyperlink why = Fx.all(view.getTop(), Hyperlink.class).getFirst();
            assertTrue(why.isVisible());
            return null;
        });
    }

    @Test
    void pendingNoticeIsRewritten() throws Exception {
        Fx.call(() -> {
            MainView view = App.createView(App.OPENING_FIELD);
            Fx.all(view.getTop(), TextField.class).getFirst().setText("x^5+x^2+1");
            Fx.choose(view, Language.ENGLISH);
            Fx.layout(view, 1240, 820);

            assertTrue(Fx.visibleTexts(view.getTop())
                    .contains("The field has not been constructed yet. Press \"Construct field\" or Enter."));
            return null;
        });
    }

    /** JavaFX'in kendi menüsü dil değişince yenilenmez; kutuların menüsü ise seçili dildedir (F20). */
    @Test
    void contextMenusFollowTheLanguage() throws Exception {
        Fx.call(() -> {
            MainView view = App.createView(App.OPENING_FIELD);
            Fx.choose(view, Language.ENGLISH);
            for (ToggleButton tab : Fx.tabs(view)) {
                tab.fire();
                Fx.layout(view, 980, 680);
                for (TextInputControl input : Fx.all(view, TextInputControl.class)) {
                    assertEquals(List.of("Undo", "Redo", "Cut", "Copy", "Paste", "Select all"), menuOf(input), tab.getText());
                }
            }
            return null;
        });
    }

    @Test
    void matrixLabelsFollowTheLanguage() throws Exception {
        Fx.call(() -> {
            MainView view = App.createView(App.OPENING_FIELD);
            Fx.tabs(view).get(2).fire();
            Fx.all(view.getCenter(), TextArea.class).getFirst().setText("1 2\n3");
            Fx.choose(view, Language.ENGLISH);
            Fx.layout(view, 1240, 820);

            assertTrue(errors(view).contains("Matrix A: the number of entries is 2 in row 1 but 1 in row 2; all rows must have the "
                    + "same length."), errors(view).toString());
            return null;
        });
    }

    private static Bounds inScene(Node node) {
        return node.localToScene(node.getBoundsInLocal());
    }

    private static List<ToggleButton> languageButtons(MainView view) {
        return Fx.all(view.getTop(), ToggleButton.class).stream().filter(button -> button.getUserData() instanceof Language).toList();
    }

    private static List<String> textsOfEveryTab(MainView view) {
        Fx.layout(view, 1240, 820);
        List<String> texts = new ArrayList<>(Fx.visibleTexts(view.getTop()));
        for (ToggleButton tab : Fx.tabs(view)) {
            tab.fire();
            Fx.layout(view, 1240, 820);
            texts.addAll(textsInRowOrder(view.getCenter()));
        }
        return texts;
    }

    /**
     * {@link Fx#visibleTexts} gibi, ama tablo satırlarını ekrandaki sıralarıyla okur. Sütunlar yeniden verilince tablo satır
     * nesnelerini ağaçta başka sırayla tutabilir; ekranda görünen sıra yine dizine göredir.
     */
    private static List<String> textsInRowOrder(Node node) {
        List<String> found = new ArrayList<>();
        if (!node.isVisible()) {
            return found;
        }
        if (node instanceof TableView<?> table) {
            Fx.all(table, TableRow.class).stream().filter(row -> row.isVisible() && row.getIndex() >= 0
                    && row.getIndex() < table.getItems().size()).sorted(Comparator.comparingInt(row -> row.getIndex()))
                    .forEach(row -> found.addAll(Fx.visibleTexts(row)));
            Fx.all(table, TableColumnHeader.class).forEach(header -> found.addAll(Fx.visibleTexts(header)));
            return found;
        }
        if (node instanceof Text text && !text.getText().isEmpty()) {
            found.add(text.getText());
        }
        if (node instanceof Parent parent) {
            parent.getChildrenUnmodifiable().forEach(child -> found.addAll(textsInRowOrder(child)));
        }
        return found;
    }

    private static String equation(MainView view) {
        return Fx.all(view.getCenter(), Label.class).stream().filter(label -> label.getStyleClass().contains("equation"))
                .findFirst().orElseThrow().getText();
    }

    private static List<String> errors(MainView view) {
        return Fx.all(view, Label.class).stream().filter(label -> label.getStyleClass().contains("error-text") && label.isVisible())
                .map(Label::getText).toList();
    }

    private static List<String> menuOf(TextInputControl input) {
        ContextMenu menu = input.getContextMenu();
        return menu == null ? List.of() : menu.getItems().stream().map(MenuItem::getText).filter(Objects::nonNull).toList();
    }
}
