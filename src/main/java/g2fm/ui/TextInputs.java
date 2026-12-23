package g2fm.ui;

import g2fm.text.Blanks;
import g2fm.text.Caption;
import g2fm.text.Language;
import java.util.function.UnaryOperator;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ObservableBooleanValue;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;

/** Penceredeki bütün metin kutularının ortak davranışı. */
final class TextInputs {

    private TextInputs() {
    }

    /**
     * Yapıştırılan ayraçları korur ve sağ tık menüsünü seçili dilde yazar.
     *
     * <p>JavaFX sekmeyi, satır sonunu ve öteki denetim karakterlerini kutuya girerken haber vermeden siler: Excel'den yapıştırılan iki
     * hücre, 1 ile 2, kutuda 12 olurdu. Süzgeç metni silinmeden önce görür ve bunları boşluğa ya da yeni satıra çevirir.
     */
    static void prepare(TextInputControl input, ObservableValue<Language> language) {
        UnaryOperator<String> keepSeparators = input instanceof TextArea ? Blanks::onSeveralLines : Blanks::onOneLine;
        input.setTextFormatter(new TextFormatter<>(change -> {
            if (change.isContentChange()) {
                change.setText(keepSeparators.apply(change.getText()));
                // Windows'un iki karakterlik satır sonu bire iner; imleç eski uzunluğa göre kalsaydı sonraki metnin içine kayardı.
                int end = change.getRangeStart() + change.getText().length();
                change.selectRange(Math.min(change.getAnchor(), end), Math.min(change.getCaretPosition(), end));
            }
            return change;
        }));
        // JavaFX'in kendi menüsü Türkçeye çevrilmemiştir ve dil değişince yenilenmez.
        BooleanBinding nothingSelected = input.selectedTextProperty().isEmpty();
        input.setContextMenu(new ContextMenu(
                item(Texts.of(language, Caption.UNDO), input::undo, input.undoableProperty().not()),
                item(Texts.of(language, Caption.REDO), input::redo, input.redoableProperty().not()),
                item(Texts.of(language, Caption.CUT), input::cut, nothingSelected),
                item(Texts.of(language, Caption.COPY), input::copy, nothingSelected),
                item(Texts.of(language, Caption.PASTE), input::paste, new SimpleBooleanProperty(false)),
                item(Texts.of(language, Caption.SELECT_ALL), input::selectAll, input.textProperty().isEmpty())));
    }

    /** Geçersiz metin duran kutuya kırmızı çerçeve koyar ya da çerçeveyi kaldırır. */
    static void markFaulty(TextInputControl input, boolean faulty) {
        // Stil listesi aynı adı birkaç kez tutabilir; önce silinir ki tek kalsın.
        input.getStyleClass().remove("input-error");
        if (faulty) {
            input.getStyleClass().add("input-error");
        }
    }

    /** @param impossible doğruyken öğe sönük durur ve seçilemez */
    private static MenuItem item(ObservableValue<String> text, Runnable action, ObservableBooleanValue impossible) {
        MenuItem item = new MenuItem();
        item.textProperty().bind(text);
        item.setOnAction(event -> action.run());
        item.disableProperty().bind(impossible);
        return item;
    }
}
