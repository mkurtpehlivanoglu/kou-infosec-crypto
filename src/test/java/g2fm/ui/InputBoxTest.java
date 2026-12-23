package g2fm.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import g2fm.text.InputException;
import g2fm.text.Parsed;
import g2fm.text.Parser;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import org.junit.jupiter.api.Test;

/** Kutu hangi ayrıştırıcıyla çalıştığını bilmez; burada sahte bir ayrıştırıcı yeter. */
class InputBoxTest {

    /** "7" okunur, "?7" notla okunur, gerisi hatadır. */
    private static final Parser<Integer> DIGITS = text -> {
        String digits = text.replace("?", "");
        if (!digits.matches("[0-9]+")) {
            throw new InputException("\"" + text + "\" okunamadı.");
        }
        return new Parsed<>(Integer.valueOf(digits), text.equals(digits) ? Optional.empty() : Optional.of("Emin misin?"));
    };

    private static InputBox<Integer> box(String text) {
        InputBox<Integer> box = new InputBox<>(Texts.untranslated("a"), new TextField(text), value -> "değer " + value, Fx.turkish());
        box.setParser(DIGITS);
        return box;
    }

    /** Kutunun altında görünen satırlar; etiket ve yazılan metin hariç. */
    private static List<String> lines(InputBox<?> box) {
        Fx.layout(box, 400, 200);
        return Fx.visibleTexts(box).stream().skip(2).toList();
    }

    @Test
    void validTextIsDescribed() throws Exception {
        Fx.call(() -> {
            InputBox<Integer> box = box("7");

            assertEquals(Optional.of(7), box.value());
            assertEquals(List.of("değer 7"), lines(box));
            return null;
        });
    }

    @Test
    void noteIsShownWithDescription() throws Exception {
        Fx.call(() -> {
            InputBox<Integer> box = box("?7");

            assertEquals(Optional.of(7), box.value());
            assertEquals(List.of("değer 7", "Emin misin?"), lines(box));
            return null;
        });
    }

    /** Hatada eski değer kalsaydı ekran, kutuda yazmayan bir girdinin sonucunu gösterirdi. */
    @Test
    void invalidTextClearsValueAndExplains() throws Exception {
        Fx.call(() -> {
            InputBox<Integer> box = box("7");
            box.setText("yedi");

            assertEquals(Optional.empty(), box.value());
            assertEquals(List.of("\"yedi\" okunamadı."), lines(box));

            box.setText("8");
            assertEquals(Optional.of(8), box.value());
            assertEquals(List.of("değer 8"), lines(box));
            return null;
        });
    }

    @Test
    void changeIsAnnouncedOnceAfterValueIsUpdated() throws Exception {
        Fx.call(() -> {
            InputBox<Integer> box = box("7");
            List<Optional<Integer>> seen = new ArrayList<>();
            box.onChange(() -> seen.add(box.value()));

            box.setText("8");
            box.setText("yok");

            assertEquals(List.of(Optional.of(8), Optional.empty()), seen);
            return null;
        });
    }

    /** Cisim değişince ayrıştırıcı da değişir; kutudaki metin aynı kalsa bile anlamı değişebilir. */
    @Test
    void newParserRereadsTextSilently() throws Exception {
        Fx.call(() -> {
            InputBox<Integer> box = box("7");
            List<String> announced = new ArrayList<>();
            box.onChange(() -> announced.add("değişti"));

            box.setParser(text -> new Parsed<>(70, Optional.empty()));

            assertEquals(Optional.of(70), box.value());
            assertEquals(List.of("değer 70"), lines(box));
            assertEquals(List.of(), announced);
            return null;
        });
    }

    /** Kullanıcı örneğin aynısını kendisi yazdıysa o artık örnek değildir (F18). */
    @Test
    void typedTextEqualToExampleIsKept() throws Exception {
        Fx.call(() -> {
            TextField input = new TextField();
            InputBox<Integer> box = new InputBox<>(Texts.untranslated("a"), input, value -> "", Fx.turkish());
            box.setParser(DIGITS, "8");
            input.setText("");
            input.setText("8");
            box.setParser(DIGITS, "9");

            assertEquals("8", input.getText());
            return null;
        });
    }

    /** Programın yazdığı örnek yeni cisme uyar; kullanıcının yazdığı hiç değişmez (F18). */
    @Test
    void exampleIsReplacedUntilUserTypes() throws Exception {
        Fx.call(() -> {
            TextField input = new TextField("7");
            InputBox<Integer> box = new InputBox<>(Texts.untranslated("a"), input, value -> "değer " + value, Fx.turkish());
            box.setParser(DIGITS);
            List<String> announced = new ArrayList<>();
            box.onChange(() -> announced.add(input.getText()));

            box.setParser(DIGITS, "8");
            assertEquals("8", input.getText());
            assertEquals(Optional.of(8), box.value());
            assertEquals(List.of(), announced, "cisim değişimini ekran zaten kendisi işler");

            input.setText("5");
            box.setParser(DIGITS, "9");
            assertEquals("5", input.getText());
            assertEquals(Optional.of(5), box.value());
            assertEquals(List.of("5"), announced);

            box.setText("6");
            box.setParser(DIGITS, "4");
            assertEquals("4", input.getText(), "setText ile program yazdı; bu da örnektir");
            return null;
        });
    }

    @Test
    void faultyInputIsMarked() throws Exception {
        Fx.call(() -> {
            TextField input = new TextField("yok");
            InputBox<Integer> box = new InputBox<>(Texts.untranslated("a"), input, value -> "", Fx.turkish());
            box.setParser(DIGITS);
            input.setText("hâlâ yok");
            assertEquals(1, input.getStyleClass().stream().filter("input-error"::equals).count());

            input.setText("7");
            assertFalse(input.getStyleClass().contains("input-error"));
            return null;
        });
    }

    @Test
    void longUnbrokenTextIsWrappedInsideBox() throws Exception {
        Fx.call(() -> {
            InputBox<Integer> box = box("y".repeat(900));
            StackPane root = new StackPane(box);
            // Yükseklik de dardır: etiket sarılsa bile yer bulamayınca kısaltılabilir.
            Fx.layout(root, 300, 200);

            assertEquals(List.of(), Fx.truncated(root));
            for (Node label : Fx.all(root, Label.class)) {
                assertTrue(label.getBoundsInParent().getMaxX() <= 300, "sağ kenar " + label.getBoundsInParent().getMaxX());
            }
            assertTrue(Fx.all(root, Label.class).getLast().getHeight() > 200, "ileti tek satırda kaldı");
            return null;
        });
    }
}
