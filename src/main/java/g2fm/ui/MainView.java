package g2fm.ui;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;
import java.util.List;
import java.util.function.Consumer;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Ana pencerenin içeriği: üst şerit, sekmeler ve açık ekran. Kabul edilen cismi bütün ekranlara dağıtır.
 *
 * <p>Ekranları yalnızca {@link Screen} olarak tanır; hangi ekranların olduğunu bilmez.
 */
final class MainView extends BorderPane {

    private final List<Screen> screens;
    private final ToggleGroup tabs = new ToggleGroup();
    private final StackPane content = new StackPane();
    private Consumer<Polynomial> explain = polynomial -> { };

    MainView(List<Screen> screens, GaloisField initial) {
        this.screens = List.copyOf(screens);
        VBox header = new VBox(new FieldBar(initial, this::showField, rejected -> explain.accept(rejected)), tabBar());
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

    /** Gizli ekranlar da güncellenir; böylece hiçbir sekmede eski cismin sonucu kalmaz. */
    private void showField(GaloisField field) {
        screens.forEach(screen -> screen.showField(field));
    }

    private HBox tabBar() {
        HBox bar = new HBox(4);
        bar.getStyleClass().add("nav");
        for (Screen screen : screens) {
            ToggleButton tab = new ToggleButton(screen.title());
            tab.getStyleClass().add("nav-button");
            tab.setMinWidth(Region.USE_PREF_SIZE);
            tab.setToggleGroup(tabs);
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
}
