package g2fm.ui;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;
import g2fm.text.Caption;
import g2fm.text.FieldFactory;
import g2fm.text.FieldText;
import g2fm.text.InputException;
import g2fm.text.Language;
import g2fm.text.ModulusParser;
import g2fm.text.Notation;
import g2fm.text.Parsed;
import g2fm.text.ReducibleException;
import java.util.function.Consumer;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Üst şerit: solda etkin cisim, sağda yeni cisim girişi.
 *
 * <p>Cisim, ekranlardaki girdilerin aksine her tuşta değil onaylanınca kurulur: bütün ekranları etkiler ve yarım yazılmış bir
 * polinomla değişmemelidir. Onaylanmamış değişiklik ve ret, kutunun altında yazar. m ayrıca sorulmaz: f(x) polinomunun derecesidir.
 *
 * <p>Dil değişince kutunun altındaki ileti yeni dilde yeniden üretilir; kutudaki metin ve etkin cisim değişmez.
 */
final class FieldBar extends HBox {

    private final ObservableValue<Language> language;
    private final Consumer<GaloisField> onAccepted;

    private final Label name = Widgets.fixed("", "field-title");
    private final Label modulus = Widgets.paragraph("", "field-poly");
    private final TextField input = new TextField();
    private final Label message = Widgets.paragraph("");
    private final Hyperlink whyLink;

    private GaloisField active;
    private Polynomial rejected;
    /** Kutunun altındaki ileti son onaylama denemesinden mi geliyor; öyleyse dil değişince deneme yeni dilde yinelenir. */
    private boolean messageFromSubmit;

    /**
     * @param onAccepted yeni cisim kurulunca çağrılır; {@code initial} için çağrılmaz
     * @param onExplain  reddedilen polinomun açıklaması istenince çağrılır
     * @param language   seçili dil
     */
    FieldBar(GaloisField initial, Consumer<GaloisField> onAccepted, Consumer<Polynomial> onExplain,
            ObservableValue<Language> language) {
        super(24);
        this.language = language;
        this.onAccepted = onAccepted;
        getStyleClass().add("header");
        setAlignment(Pos.TOP_LEFT);

        whyLink = Widgets.link(Texts.of(language, Caption.SHOW_WHY), () -> onExplain.accept(rejected));
        TextInputs.prepare(input, language);
        input.setText(Notation.typed(initial.modulus()));
        input.getStyleClass().add("poly-input");
        input.setOnAction(event -> submit());
        input.textProperty().addListener((property, before, now) -> showPending());

        VBox identity = new VBox(2, name, modulus);
        setHgrow(identity, Priority.ALWAYS);
        getChildren().addAll(identity, entry());
        show(initial);
        showPending();
        language.addListener((property, before, now) -> retranslateMessage());
    }

    private Node entry() {
        input.setPrefColumnCount(29);
        Label caption = Widgets.fixed(Texts.of(language, Caption.MODULUS_INPUT), "input-label");
        caption.setLabelFor(input);
        Button apply = Widgets.button(Texts.of(language, Caption.CONSTRUCT_FIELD), this::submit);
        apply.getStyleClass().add("primary");
        HBox fields = new HBox(8, new VBox(6, caption, input), apply);
        fields.setAlignment(Pos.BOTTOM_LEFT);

        // İleti şeridi genişletmez: genişliği kutu ile düğme belirler, ileti ona sarılır.
        message.setPrefWidth(0);
        message.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(message, Priority.ALWAYS);
        // Bağlantı iletinin altında değil yanında durur; şerit uzasaydı küçük ekranda sonuç matrisi sığmazdı.
        VBox entry = new VBox(6, fields, new HBox(12, message, whyLink));
        entry.setMinWidth(Region.USE_PREF_SIZE);
        return entry;
    }

    private void submit() {
        clearMessage();
        messageFromSubmit = true;
        try {
            Parsed<Polynomial> f = new ModulusParser(language.getValue()).parse(input.getText());
            GaloisField field = FieldFactory.create(f.value(), language.getValue());
            boolean changed = !field.equals(active);
            show(field);
            showMessage(f.note().orElse(""), "notice-text");
            // Aynı cisim yeniden dağıtılsaydı ekranlar baştan kurulur; kullanıcı tablodaki yerini ve seçimini yitirirdi.
            if (changed) {
                onAccepted.accept(field);
            }
        } catch (ReducibleException e) {
            reject(e);
            rejected = e.polynomial();
            showLink(true);
        } catch (InputException e) {
            reject(e);
        }
    }

    private void show(GaloisField field) {
        active = field;
        name.setText(FieldText.name(field));
        modulus.setText(FieldText.modulus(field));
        Widgets.shrinkIfLong(modulus, "field-poly-long");
    }

    private void reject(InputException e) {
        TextInputs.markFaulty(input, true);
        showMessage(FieldText.rejection(e.getMessage(), active, language.getValue()), "error-text");
    }

    /** Kutuda etkin cismin polinomu yazmıyorsa bunu söyler; önceki iletiyi siler. */
    private void showPending() {
        clearMessage();
        messageFromSubmit = false;
        if (!describesActiveField()) {
            showMessage(FieldText.pending(language.getValue()), "notice-text");
        }
    }

    /**
     * İletiyi yeni dilde yeniden üretir. Ret ya da not son onaylama denemesindense deneme yinelenir: kutudaki metin o zamandan beri
     * değişmediği için sonuç aynıdır, cisim yeniden dağıtılmaz (aynı cisim onaylanınca ekranlar değişmez, F3).
     */
    private void retranslateMessage() {
        if (messageFromSubmit) {
            submit();
        } else {
            showPending();
        }
    }

    /** Metin değil değer karşılaştırılır: 0x13 ile x^4+x+1 aynı cisimdir. */
    private boolean describesActiveField() {
        try {
            return new ModulusParser(language.getValue()).parse(input.getText()).value().equals(active.modulus());
        } catch (InputException e) {
            return false;
        }
    }

    private void clearMessage() {
        TextInputs.markFaulty(input, false);
        Widgets.showText(message, "");
        showLink(false);
    }

    private void showMessage(String text, String style) {
        message.getStyleClass().removeAll("error-text", "notice-text");
        message.getStyleClass().add(style);
        Widgets.showText(message, text);
    }

    private void showLink(boolean visible) {
        whyLink.setVisible(visible);
        whyLink.setManaged(visible);
    }
}
