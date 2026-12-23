package g2fm.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;
import g2fm.text.Blanks;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.control.ToggleButton;
import org.junit.jupiter.api.Test;

/** Yapıştırma {@code replaceSelection} ile denenir: {@code paste()} panodaki metni ona verir, kullanıcının panosuna dokunulmaz. */
class TextInputsTest {

    private static String pasted(TextInputControl input, String text) {
        TextInputs.prepare(input, Fx.turkish());
        input.selectAll();
        input.replaceSelection(text);
        return input.getText();
    }

    /** JavaFX ayraçları haber vermeden siler; "1⇥2" 12 olurdu (K5). */
    @Test
    void separatorsBecomeSpacesInSingleLine() throws Exception {
        Fx.call(() -> {
            for (String separator : List.of("\t", "\n", "\r", "\r\n", "\u000B", "\u001F", "\u0085", "\u2028")) {
                assertEquals("1 2", pasted(new TextField("eski"), "1" + separator + "2"));
            }
            assertEquals("x^4 + x+1", pasted(new TextField("eski"), "x^4 + x+1"));
            return null;
        });
    }

    @Test
    void everyLineEndStartsNewLineInTextArea() throws Exception {
        Fx.call(() -> {
            for (String end : List.of("\n", "\r", "\r\n", "\u000B", "\f", "\u0085", "\u2028")) {
                assertEquals("1 2\n3 4", pasted(new TextArea("eski"), "1 2" + end + "3 4"));
            }
            // Excel'in sütun ayracı korunur; boş hücreyi ayrıştırıcı ondan anlar.
            assertEquals("1\t\t2", pasted(new TextArea("eski"), "1\t\t2"));
            assertEquals("1 2", pasted(new TextArea("eski"), "1\u001F2"));
            return null;
        });
    }

    /** Satır sonu iki karakterden bire iner; imleç yapıştırılan metnin sonunda kalmalı, kutudaki eski metnin içine kaymamalı. */
    @Test
    void longPasteIsCutOnlyPastTheLimit() throws Exception {
        Fx.call(() -> {
            String lines = "1\n".repeat(Blanks.MAX_PASTED_LINES - 1) + "1";
            assertEquals(lines, pasted(new TextArea(), lines));
            assertEquals(lines + "\n", pasted(new TextArea(), lines + "\n2"));

            // Baştaki boş satır bütünüyle silinseydi önündeki 1 ile arkasındaki 2, 12 olurdu.
            TextArea input = new TextArea("1");
            TextInputs.prepare(input, Fx.turkish());
            input.appendText("\n".repeat(Blanks.MAX_PASTED_LINES) + "2");
            assertEquals("1\n2", input.getText());
            return null;
        });
    }

    @Test
    void caretStaysAfterPastedText() throws Exception {
        Fx.call(() -> {
            TextArea input = new TextArea("5 6");
            TextInputs.prepare(input, Fx.turkish());
            input.positionCaret(0);

            input.replaceSelection("1 2\r\n3 4\r\n");

            assertEquals("1 2\n3 4\n5 6", input.getText());
            assertEquals(8, input.getCaretPosition());
            assertEquals(8, input.getAnchor());

            input.selectRange(5, 2);
            assertEquals(5, input.getAnchor(), "seçim metni değiştirmez; geriye doğru da yapılabilir");
            assertEquals(2, input.getCaretPosition());
            return null;
        });
    }

    /** Yapılamayacak iş menüde sönük durur; kendi menümüz JavaFX'inkinin yerini alırken bunu kaybetmemeli. */
    @Test
    void menuOffersOnlyWhatIsPossible() throws Exception {
        Fx.call(() -> {
            TextField input = new TextField("12");
            TextInputs.prepare(input, Fx.turkish());
            assertEquals(List.of("Yapıştır", "Tümünü seç"), enabledIn(input));

            input.selectAll();
            assertEquals(List.of("Kes", "Kopyala", "Yapıştır", "Tümünü seç"), enabledIn(input));

            input.replaceSelection("3");
            assertEquals(List.of("Geri al", "Yapıştır", "Tümünü seç"), enabledIn(input));

            input.getContextMenu().getItems().getFirst().fire();
            assertEquals("12", input.getText());
            assertTrue(enabledIn(input).contains("Yinele"));
            return null;
        });
    }

    /** Pencerenin her kutusu hazırlanmış olmalı; biri unutulursa kusur yalnızca o kutuda geri gelir. */
    @Test
    void everyInputOfTheWindowIsPrepared() throws Exception {
        Fx.call(() -> {
            MainView view = App.createView(new GaloisField(new Polynomial(0x4000000020000001L)));
            List<Integer> counts = new ArrayList<>();
            for (ToggleButton tab : Fx.tabs(view)) {
                tab.setSelected(true);
                Fx.layout(view, 980, 680);
                counts.add(Fx.all(view.getCenter(), TextInputControl.class).size());
                for (TextInputControl input : Fx.all(view, TextInputControl.class)) {
                    input.selectAll();
                    input.replaceSelection("1\t2");
                    assertEquals(input instanceof TextField ? "1 2" : "1\t2", input.getText(), tab.getText());
                    assertEquals(List.of("Geri al", "Yinele", "Kes", "Kopyala", "Yapıştır", "Tümünü seç"), menuOf(input), tab.getText());
                }
            }
            // İki "git" kutusu, a ve b, A ve B, f(x): ekranda olmayan kutu denenmemiş olurdu.
            assertEquals(List.of(2, 2, 2, 1), counts);
            return null;
        });
    }

    private static List<String> enabledIn(TextInputControl input) {
        return input.getContextMenu().getItems().stream().filter(item -> !item.isDisable()).map(MenuItem::getText).toList();
    }

    private static List<String> menuOf(TextInputControl input) {
        ContextMenu menu = input.getContextMenu();
        return menu == null ? List.of() : menu.getItems().stream().map(MenuItem::getText).filter(Objects::nonNull).toList();
    }
}
