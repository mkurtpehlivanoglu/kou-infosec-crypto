package g2fm.ui;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;
import g2fm.text.Language;
import java.util.List;
import java.util.function.Consumer;
import javafx.beans.property.ObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Pos;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Ana pencerenin içeriği: üst şerit, sekmeler, dil seçicisi ve açık ekran. Kabul edilen cismi bütün ekranlara dağıtır.
 *
 * <p>Ekranları yalnızca {@link Screen} olarak tanır; hangi ekranların olduğunu bilmez. Dili ekranlara dağıtmaz: ekranlar aynı dil
 * değerini kurulurken alır ve kendileri izler.
 */
final class MainView extends BorderPane {

    private final List<Screen> screens;
    private final ObjectProperty<Language> language;
    private final ToggleGroup tabs = new ToggleGroup();
    private final ToggleGroup languages = new ToggleGroup();
    private final StackPane content = new StackPane();
    private Consumer<Polynomial> explain = polynomial -> { };

    /** @param language seçili dil; dil düğmeleri onu değiştirir */
    MainView(List<Screen> screens, GaloisField initial, ObjectProperty<Language> language) {
        this.screens = List.copyOf(screens);
        this.language = language;
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox bar = new HBox(tabBar(), gap, languageSwitch());
        bar.setAlignment(Pos.CENTER_LEFT);
        // Seçici sekmeler kadar uzamasın; kendi küçük boyunda ortada dursun.
        bar.setFillHeight(false);
        bar.getStyleClass().add("nav");
        VBox header = new VBox(new FieldBar(initial, this::showField, rejected -> explain.accept(rejected), language), bar);
        header.getStyleClass().add("header-wrap");
        content.getStyleClass().add("content");
        setTop(header);
        setCenter(content);
        showField(initial);
        this.screens.stream().findFirst().ifPresent(this::open);
    }

    /** Reddedilen polinomun açıklaması istenince çağrılır. Kurucuya verilmez, çünkü yapılacak iş bu nesneyi de kullanır. */
    void onExplain(Consumer<Polynomial> action) {
        explain = action;
    }

    void open(Screen screen) {
        tabs.selectToggle(tabs.getToggles().get(screens.indexOf(screen)));
    }

    /** Seçili dil; pencerenin başlığı gibi bu görünümün dışındaki yazılar da buna bağlanır. */
    ObservableValue<Language> language() {
        return language;
    }

    /** Gizli ekranlar da güncellenir; böylece hiçbir sekmede eski cismin sonucu kalmaz. */
    private void showField(GaloisField field) {
        screens.forEach(screen -> screen.showField(field));
    }

    private HBox tabBar() {
        HBox bar = new HBox(4);
        for (Screen screen : screens) {
            ToggleButton tab = new ToggleButton();
            tab.getStyleClass().add("nav-button");
            tab.setMinWidth(Region.USE_PREF_SIZE);
            tab.setToggleGroup(tabs);
            tab.textProperty().bind(Texts.of(language, screen.title()));
            tab.setUserData(screen);
            bar.getChildren().add(tab);
        }
        tabs.selectedToggleProperty().addListener((property, before, now) -> {
            if (now == null) {
                // Açık sekmeye yeniden basılınca seçim kalkar; bir sekme hep seçili kalmalıdır.
                tabs.selectToggle(before);
            } else {
                content.getChildren().setAll(((Screen) now.getUserData()).node());
            }
        });
        return bar;
    }

    /**
     * Sekme satırının sağ ucunda bitişik, küçük TR ve EN düğmeleri. Sekmelerden ayrı görünür: dil bir ayardır, gidilecek bir yer
     * değildir. "Cismi kur" düğmesinin yanında durmaz; o cismi değiştirir, bu yalnızca yazıları.
     */
    private HBox languageSwitch() {
        HBox bar = new HBox();
        bar.setMinWidth(Region.USE_PREF_SIZE);
        for (Language choice : Language.values()) {
            ToggleButton button = new ToggleButton();
            button.getStyleClass().add("language-button");
            button.setMinWidth(Region.USE_PREF_SIZE);
            button.setToggleGroup(languages);
            button.setText(choice.code());
            // Ekran okuyucu "TR" yerine dilin kendi adını söyler.
            button.setAccessibleText(choice.nativeName());
            button.setUserData(choice);
            button.setSelected(choice == language.get());
            bar.getChildren().add(button);
        }
        bar.getChildren().getFirst().getStyleClass().add("first");
        languages.selectedToggleProperty().addListener((property, before, now) -> {
            if (now == null) {
                // Seçili dile yeniden basılınca seçim kalkar; bir dil hep seçili kalmalıdır.
                languages.selectToggle(before);
            } else {
                language.set((Language) now.getUserData());
            }
        });
        return bar;
    }
}
