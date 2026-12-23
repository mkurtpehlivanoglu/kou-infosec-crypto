package g2fm.ui;

import g2fm.text.Caption;
import g2fm.text.Explanation;
import g2fm.text.Language;
import java.util.function.Predicate;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Metni hiç kesilmeyen denetimler. JavaFX yer daralınca etiketi sessizce "…" ile kısaltır; bunu önleyen ayarlar tek yerdedir.
 */
final class Widgets {

    /** Bundan uzun polinom küçük puntoyla yazılır. */
    private static final int LONG_TEXT = 60;

    private Widgets() {
    }

    /** Uzun metin: genişliğe sığmayınca alt satıra geçer, yüksekliği hiç kısılmaz. */
    static Label paragraph(String text, String... styles) {
        Label label = styled(new Label(text), styles);
        label.setWrapText(true);
        label.setMinHeight(Region.USE_PREF_SIZE);
        return label;
    }

    /** {@link #paragraph(String, String...)} gibi; metin seçili dile bağlıdır. */
    static Label paragraph(ObservableValue<String> text, String... styles) {
        Label label = paragraph("", styles);
        label.textProperty().bind(text);
        return label;
    }

    /** Kısa metin: tek satırda kalır, genişliği hiç kısılmaz. */
    static Label fixed(String text, String... styles) {
        Label label = styled(new Label(text), styles);
        label.setMinWidth(Region.USE_PREF_SIZE);
        return label;
    }

    /** {@link #fixed(String, String...)} gibi; metin seçili dile bağlıdır. */
    static Label fixed(ObservableValue<String> text, String... styles) {
        Label label = fixed("", styles);
        label.textProperty().bind(text);
        return label;
    }

    /** Uzun metni küçük puntoyla yazar; kısa metne dönünce eski puntosu gelir. */
    static void shrinkIfLong(Label label, String longStyle) {
        label.getStyleClass().remove(longStyle);
        if (label.getText().length() > LONG_TEXT) {
            label.getStyleClass().add(longStyle);
        }
    }

    /** Bölüm başlığı ve altındaki açıklama. */
    static VBox section(String title, String hint) {
        return new VBox(4, fixed(title, "section-title"), paragraph(hint, "muted"));
    }

    /** {@link #section(String, String)} gibi; ikisi de seçili dile bağlıdır. */
    static VBox section(ObservableValue<String> title, ObservableValue<String> hint) {
        return new VBox(4, fixed(title, "section-title"), paragraph(hint, "muted"));
    }

    /**
     * Sığmayan içeriği kaydıran alan. Odak alır ki içinde düğme olmasa da klavyeyle kaydırılabilsin.
     *
     * @param name ekran okuyucunun, odak buraya gelince söyleyeceği ad
     */
    static ScrollPane scroll(String name, Node content) {
        ScrollPane scroll = new ScrollPane(content);
        scroll.setAccessibleText(name);
        scroll.setFocusTraversable(true);
        scroll.getStyleClass().add("plain-scroll");
        return scroll;
    }

    /** {@link #scroll(String, Node)} gibi; ekran okuyucunun söylediği ad seçili dile bağlıdır. */
    static ScrollPane scroll(ObservableValue<String> name, Node content) {
        ScrollPane scroll = scroll("", content);
        scroll.accessibleTextProperty().bind(name);
        return scroll;
    }

    /** Girdi geçersizken sonucun yerinde durur. Sonuçla birlikte yeniden kurulur, bu yüzden dile bağlanmaz. */
    static Node emptyResult(Language language) {
        return new VBox(6,
                fixed(Explanation.EMPTY_RESULT.in(language), "empty-title"),
                paragraph(Explanation.EMPTY_RESULT_HINT.in(language), "muted"));
    }

    /** Temanın adresi. */
    static String stylesheet() {
        return Widgets.class.getResource("g2fm.css").toExternalForm();
    }

    /** Metni değiştirir; boş etiket yer kaplamaz. */
    static void showText(Label label, String text) {
        label.setText(text);
        label.setVisible(!text.isEmpty());
        label.setManaged(!text.isEmpty());
    }

    static Button button(String text, Runnable action) {
        Button button = new Button(text);
        button.setMinWidth(Region.USE_PREF_SIZE);
        button.setOnAction(event -> action.run());
        return button;
    }

    /** {@link #button(String, Runnable)} gibi; yazısı seçili dile bağlıdır. */
    static Button button(ObservableValue<String> text, Runnable action) {
        Button button = button("", action);
        button.textProperty().bind(text);
        return button;
    }

    static Hyperlink link(String text, Runnable action) {
        Hyperlink link = new Hyperlink(text);
        link.getStyleClass().add("text-link");
        link.setMinWidth(Region.USE_PREF_SIZE);
        link.setOnAction(event -> action.run());
        return link;
    }

    /** {@link #link(String, Runnable)} gibi; yazısı seçili dile bağlıdır. */
    static Hyperlink link(ObservableValue<String> text, Runnable action) {
        Hyperlink link = link("", action);
        link.textProperty().bind(text);
        return link;
    }

    /**
     * Her sonuçla yeniden kurulur; böylece "Kopyalandı" yazısı yalnızca kopyalanan sonucun yanında kalır. Dil değişince de sonuç
     * yeniden kurulur; bu yüzden yazısı dile bağlanmaz.
     *
     * @param copy metni panoya yazar; yazamazsa false döner
     */
    static Hyperlink copyLink(String text, Predicate<String> copy, Language language) {
        Hyperlink link = link(Caption.COPY.in(language), () -> { });
        link.setOnAction(event -> link.setText((copy.test(text) ? Caption.COPIED : Caption.COPY_FAILED).in(language)));
        return link;
    }

    private static Label styled(Label label, String... styles) {
        label.getStyleClass().addAll(styles);
        return label;
    }
}
