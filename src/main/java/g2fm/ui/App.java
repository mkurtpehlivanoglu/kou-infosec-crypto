package g2fm.ui;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;
import g2fm.text.Caption;
import g2fm.text.Explanation;
import g2fm.text.Language;
import java.util.List;
import java.util.Map;
import javafx.application.Application;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import javafx.scene.input.Clipboard;
import javafx.scene.input.DataFormat;
import javafx.stage.Screen;
import javafx.stage.Stage;

/** Uygulamanın girişi: nesneleri kurup bağlar, pencereyi açar. */
public final class App extends Application {

    static final GaloisField OPENING_FIELD = new GaloisField(new Polynomial(0x13));
    /** Seçim saklanmaz (dosyaya kaydetme kapsam dışı); uygulama her açılışta Türkçe başlar. */
    static final Language OPENING_LANGUAGE = Language.TURKISH;
    private static final double OPENING_WIDTH = 1240;
    private static final double OPENING_HEIGHT = 820;
    private static final double MIN_WIDTH = 980;
    private static final double MIN_HEIGHT = 680;

    @Override
    public void start(Stage stage) {
        MainView view = createView(OPENING_FIELD);
        Scene scene = new Scene(view, OPENING_WIDTH, OPENING_HEIGHT);
        scene.getStylesheets().add(Widgets.stylesheet());
        stage.titleProperty().bind(Texts.of(view.language(), Caption.WINDOW_TITLE));
        // Büyük simge küçültülünce bulanır; başlık çubuğu ve görev çubuğu için küçüğü ayrıca verilir.
        stage.getIcons().addAll(new Image(resource("icon-32.png")), new Image(resource("icon-256.png")));
        stage.setScene(scene);
        stage.show();
        fitToScreen(stage, Screen.getPrimary().getVisualBounds());
        showUnexpectedErrors(stage, view.language());
    }

    /**
     * Bütün ekranlar burada kurulur ve pencereye bağlanır; başka hiçbir sınıf somut bir ekran tanımaz. Seçili dil de burada tek bir
     * değer olarak kurulur: ekranlar onu izler, dil düğmeleri onu değiştirir.
     */
    static MainView createView(GaloisField initial) {
        ObjectProperty<Language> language = new SimpleObjectProperty<>(OPENING_LANGUAGE);
        RabinScreen rabin = new RabinScreen(language);
        MainView view = new MainView(List.of(new ElementsScreen(language), new MultiplyScreen(App::copy, language),
                new MatrixScreen(App::copy, language), rabin), initial, language);
        view.onExplain(rejected -> {
            rabin.test(rejected);
            view.open(rabin);
        });
        return view;
    }

    /** @return pano başka bir programda kilitliyse false */
    private static boolean copy(String text) {
        return Clipboard.getSystemClipboard().setContent(Map.of(DataFormat.PLAIN_TEXT, text));
    }

    private static String resource(String name) {
        return App.class.getResource(name).toExternalForm();
    }

    /**
     * Pencerenin küçülmesini sınırlar; ekrandan büyükse onu ekrana sığdırır. Stage ölçüleri çerçeve ve başlık çubuğunu da sayar;
     * onların payı ancak pencere açıldıktan sonra bilinir.
     *
     * @param screen ekranın görev çubuğu dışında kalan alanı
     */
    static void fitToScreen(Stage stage, Rectangle2D screen) {
        double frameWidth = stage.getWidth() - stage.getScene().getWidth();
        double frameHeight = stage.getHeight() - stage.getScene().getHeight();
        stage.setMinWidth(Math.min(MIN_WIDTH + frameWidth, screen.getWidth()));
        stage.setMinHeight(Math.min(MIN_HEIGHT + frameHeight, screen.getHeight()));

        stage.setWidth(Math.min(stage.getWidth(), screen.getWidth()));
        stage.setHeight(Math.min(stage.getHeight(), screen.getHeight()));
        // Math.clamp kullanılmaz: pencere ekran kadarken üst sınır, yuvarlama yüzünden alt sınırdan küçük çıkabilir ve o zaman hata atar.
        stage.setX(Math.max(screen.getMinX(), Math.min(stage.getX(), screen.getMaxX() - stage.getWidth())));
        stage.setY(Math.max(screen.getMinY(), Math.min(stage.getY(), screen.getMaxY() - stage.getHeight())));
    }

    /**
     * Yakalanmayan hata bir program hatasıdır. JavaFX onu yalnızca konsola yazar; kullanıcı hiçbir şey olmadığını sanırdı.
     * Tek pencere kullanılır: hata her çizimde yinelenirse ekran pencerelerle dolmaz.
     */
    private static void showUnexpectedErrors(Stage stage, ObservableValue<Language> language) {
        // Başlık ve düğme ayrıca verilir; JavaFX'in kendi yazıları yalnızca İngilizcedir ve dil değişince yenilenmez.
        ButtonType ok = new ButtonType(Caption.OK.in(language.getValue()), ButtonBar.ButtonData.OK_DONE);
        Alert alert = new Alert(Alert.AlertType.ERROR, "", ok);
        alert.initOwner(stage);
        alert.titleProperty().bind(Texts.of(language, Caption.ERROR_TITLE));
        alert.headerTextProperty().bind(Texts.of(language, Explanation.UNEXPECTED_ERROR));
        // ButtonType değişmez bir nesnedir; düğmenin yazısı düğmenin kendisinden değiştirilir.
        ((Button) alert.getDialogPane().lookupButton(ok)).textProperty().bind(Texts.of(language, Caption.OK));
        Thread.currentThread().setUncaughtExceptionHandler((thread, error) -> {
            error.printStackTrace();
            alert.setContentText(error.toString());
            alert.show();
        });
    }
}
