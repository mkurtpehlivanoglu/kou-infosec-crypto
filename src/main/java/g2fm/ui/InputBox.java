package g2fm.ui;

import g2fm.text.InputException;
import g2fm.text.Language;
import g2fm.text.Parsed;
import g2fm.text.Parser;
import java.util.Optional;
import java.util.function.Function;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputControl;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Etiketli girdi kutusu. Metni her tuşta okur; altında ya okunan değerin açıklaması (varsa notla) ya da hata durur.
 *
 * <p>Hangi ayrıştırıcıyla çalıştığını bilmez. Cisim ya da dil değişince ekran yeni bir ayrıştırıcı verir; iletinin dilini
 * ayrıştırıcı belirler.
 */
final class InputBox<T> extends VBox {

    private final TextInputControl input;
    private final Function<T, String> describe;
    private final Label description = Widgets.paragraph("", "math", "preview");
    private final Label note = Widgets.paragraph("", "notice-text");
    private final Label error = Widgets.paragraph("", "error-text");

    private Parser<T> parser;
    /** Kutudaki metni kullanıcı mı yazdı; öyleyse örnekle aynı olsa bile değiştirilmez. */
    private boolean typedByUser;
    private Optional<T> value = Optional.empty();
    private Runnable change = () -> { };

    /**
     * İlk okuma {@link #setParser} çağrılınca yapılır.
     *
     * @param label    kutunun adı; seçili dile bağlıdır
     * @param input    tek ya da çok satırlı metin kutusu
     * @param describe okunan değeri kutunun altına yazar
     * @param language sağ tık menüsünün dili
     */
    InputBox(ObservableValue<String> label, TextInputControl input, Function<T, String> describe,
            ObservableValue<Language> language) {
        super(6);
        this.input = input;
        this.describe = describe;
        TextInputs.prepare(input, language);
        Label caption = Widgets.fixed(label, "input-label");
        caption.setLabelFor(input);
        getChildren().addAll(caption, input, description, note, error);
        input.textProperty().addListener((property, before, now) -> {
            typedByUser = true;
            read();
            change.run();
        });
    }

    /** Metni hemen yeniden okur. Değişikliği duyurmaz: ayrıştırıcıyı veren ekran zaten yeniden hesaplayacaktır. */
    void setParser(Parser<T> parser) {
        this.parser = parser;
        read();
    }

    /**
     * Ayrıştırıcıyla birlikte örneği de değiştirir. Kullanıcının yazdığı metne dokunulmaz. Örneğin yazılması da duyurulmaz: ekranın
     * öteki kutusu o anda hâlâ eski cisme göre okunmuş bir değer tutuyor olabilir.
     */
    void setParser(Parser<T> parser, String example) {
        if (!typedByUser) {
            this.parser = parser;
            Runnable announce = change;
            change = () -> { };
            setText(example);
            change = announce;
        }
        setParser(parser);
    }

    /** Kutudaki metnin değeri; metin geçersizse boş. */
    Optional<T> value() {
        return value;
    }

    /** Metni program yazar; kullanıcı dokunmadıkça örnek sayılır. */
    void setText(String text) {
        input.setText(text);
        typedByUser = false;
    }

    /** Metin değişip yeniden okunduktan sonra çağrılır. */
    void onChange(Runnable action) {
        change = action;
    }

    /** Yan yana duran kutular, içlerindeki metin ne olursa olsun eşit genişlikte kalır. */
    void shareRowWidth() {
        setPrefWidth(0);
        HBox.setHgrow(this, Priority.ALWAYS);
    }

    private void read() {
        try {
            Parsed<T> parsed = parser.parse(input.getText());
            value = Optional.of(parsed.value());
            show(describe.apply(parsed.value()), parsed.note().orElse(""), "");
        } catch (InputException e) {
            value = Optional.empty();
            show("", "", e.getMessage());
        }
    }

    private void show(String descriptionText, String noteText, String errorText) {
        TextInputs.markFaulty(input, !errorText.isEmpty());
        Widgets.showText(description, descriptionText);
        Widgets.showText(note, noteText);
        Widgets.showText(error, errorText);
    }
}
