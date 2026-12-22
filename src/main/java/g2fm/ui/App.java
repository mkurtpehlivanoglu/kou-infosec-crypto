package g2fm.ui;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;
import g2fm.text.StatusText;
import java.util.List;
import java.util.Map;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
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
    private static final double OPENING_WIDTH = 1240;
    private static final double OPENING_HEIGHT = 820;
    private static final double MIN_WIDTH = 980;
    private static final double MIN_HEIGHT = 680;

    @Override
    public void start(Stage stage) {
        Scene scene = new Scene(createView(OPENING_FIELD), OPENING_WIDTH, OPENING_HEIGHT);
        scene.getStylesheets().add(Widgets.stylesheet());
        stage.setTitle("GF(2^m) Sonlu Cisim");
        // Büyük simge küçültülünce bulanır; başlık çubuğu ve görev çubuğu için küçüğü ayrıca verilir.
        stage.getIcons().addAll(new Image(resource("icon-32.png")), new Image(resource("icon-256.png")));
        stage.setScene(scene);
        stage.show();
        fitToScreen(stage, Screen.getPrimary().getVisualBounds());
        showUnexpectedErrors(stage);
    }

    /** Bütün ekranlar burada kurulur ve pencereye bağlanır; başka hiçbir sınıf somut bir ekran tanımaz. */
    static MainView createView(GaloisField initial) {
        RabinScreen rabin = new RabinScreen();
        MainView view = new MainView(List.of(new ElementsScreen(), new MultiplyScreen(App::copy), new MatrixScreen(App::copy),
                rabin), initial);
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
    private static void showUnexpectedErrors(Stage stage) {
        // Başlık ve düğme ayrıca verilir; JavaFX'in kendi yazıları İngilizcedir.
        Alert alert = new Alert(Alert.AlertType.ERROR, "", new ButtonType("Tamam", ButtonBar.ButtonData.OK_DONE));
        alert.initOwner(stage);
        alert.setTitle("Hata");
        alert.setHeaderText(StatusText.UNEXPECTED_ERROR);
        Thread.currentThread().setUncaughtExceptionHandler((thread, error) -> {
            error.printStackTrace();
            alert.setContentText(error.toString());
            alert.show();
        });
    }
}
