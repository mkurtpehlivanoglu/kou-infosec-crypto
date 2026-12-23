package g2fm.ui;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import g2fm.text.Language;
import java.util.List;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.image.Image;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.Test;

class AppTest {

    /** Sınır sahneye aittir: pencerenin çerçevesi ve başlık çubuğu ayrıca yer kaplar. */
    @Test
    void windowCannotShrinkBelowSmallestScene() throws Exception {
        Stage stage = Fx.call(AppTest::openApp);
        try {
            Fx.call(() -> {
                // Sonuç, testin koştuğu bilgisayarın ekranına bağlı olmasın.
                App.fitToScreen(stage, new Rectangle2D(0, 0, 4000, 3000));
                stage.setWidth(300);
                stage.setHeight(200);
                return null;
            });
            // Yeni boyutu işletim sistemi bildirir; hemen okunursa eski boyut görülür.
            Thread.sleep(500);
            double[] size = Fx.call(() -> new double[] {stage.getScene().getWidth(), stage.getScene().getHeight()});

            assertAll(
                    () -> assertEquals(980, size[0], 2, "genişlik"),
                    () -> assertEquals(680, size[1], 2, "yükseklik"));
        } finally {
            Fx.call(() -> {
                stage.close();
                return null;
            });
        }
    }

    /** %150 ölçekli Full HD ekranda çalışma alanı budur; açılış boyu sığmaz. Başlık çubuğu dışarıda kalsaydı pencere taşınamazdı. */
    @Test
    void windowFitsIntoSmallScreen() throws Exception {
        Rectangle2D screen = new Rectangle2D(60, 40, 1280, 672);
        Stage stage = Fx.call(AppTest::openApp);
        try {
            Fx.call(() -> {
                App.fitToScreen(stage, screen);
                return null;
            });
            Thread.sleep(500);
            Rectangle2D window = Fx.call(() -> new Rectangle2D(stage.getX(), stage.getY(), stage.getWidth(), stage.getHeight()));

            assertTrue(screen.contains(window), window.toString());
        } finally {
            Fx.call(() -> {
                stage.close();
                return null;
            });
        }
    }

    /** Ölçekli ekranda sınırlar kesirlidir: 33,6 + 1246,4 − 1246,4 bilgisayarda 33,6'dan küçük çıkar. */
    @Test
    void roundingErrorDoesNotPreventOpening() throws Exception {
        Stage stage = Fx.call(AppTest::openApp);

        Fx.call(() -> {
            try {
                App.fitToScreen(stage, new Rectangle2D(33.6, 33.6, 1246.4, 1246.4));
                assertEquals(33.6, stage.getX(), 1);
                return null;
            } finally {
                stage.close();
            }
        });
    }

    /** Sınırlar pencere açılırken de konur; yalnızca {@code fitToScreen} sınansaydı çağrısı silinince kimse fark etmezdi. */
    @Test
    void openedWindowHasSmallestSize() throws Exception {
        Fx.call(() -> {
            Stage stage = openApp();
            try {
                Rectangle2D screen = Screen.getPrimary().getVisualBounds();
                assertTrue(stage.getMinWidth() >= Math.min(980, screen.getWidth()), "genişlik " + stage.getMinWidth());
                assertTrue(stage.getMinHeight() >= Math.min(680, screen.getHeight()), "yükseklik " + stage.getMinHeight());
                return null;
            } finally {
                stage.close();
            }
        });
    }

    /** Simge verilmezse görev çubuğunda Java'nın genel simgesi görünür. Küçük boy ayrıca verilir: büyüğün küçültülmüşü okunmaz. */
    @Test
    void windowHasIcon() throws Exception {
        List<Image> icons = Fx.call(() -> {
            Stage stage = openApp();
            try {
                return List.copyOf(stage.getIcons());
            } finally {
                stage.close();
            }
        });

        assertEquals(List.of(32.0, 256.0), icons.stream().map(Image::getWidth).toList());
        assertTrue(icons.stream().noneMatch(Image::isError));
    }

    @Test
    void stylesheetIsApplied() throws Exception {
        Object paper = Fx.call(() -> {
            Stage stage = openApp();
            try {
                stage.getScene().getRoot().applyCss();
                return ((Region) stage.getScene().getRoot())
                        .getBackground().getFills().getFirst().getFill();
            } finally {
                stage.close();
            }
        });

        assertEquals(Color.web("#F1F3F0"), paper);
    }

    @Test
    void openingFieldIsGf16() throws Exception {
        List<String> texts = Fx.call(() -> {
            MainView view = App.createView(App.OPENING_FIELD);
            Fx.layout(view, 980, 680);
            return Fx.visibleTexts(view);
        });

        assertEquals(List.of("GF(2⁴)", "f(x) = x⁴ + x + 1"), texts.subList(0, 2));
    }

    /** Pencerenin başlığı da seçili dildedir (F22). */
    @Test
    void windowTitleFollowsLanguage() throws Exception {
        List<String> titles = Fx.call(() -> {
            Stage stage = openApp();
            try {
                String turkish = stage.getTitle();
                Fx.choose((MainView) stage.getScene().getRoot(), Language.ENGLISH);
                return List.of(turkish, stage.getTitle());
            } finally {
                stage.close();
            }
        });

        assertEquals(List.of("GF(2^m) Sonlu Cisim", "GF(2^m) Finite Field"), titles);
    }

    /** Hata penceresi de seçili dilde açılır; JavaFX'in kendi yazıları yalnızca İngilizce olduğundan hepsi ayrıca verilir. */
    @Test
    void unexpectedErrorFollowsLanguage() throws Exception {
        Stage stage = Fx.call(AppTest::openApp);
        try {
            Fx.call(() -> {
                Fx.choose((MainView) stage.getScene().getRoot(), Language.ENGLISH);
                return null;
            });
            Platform.runLater(() -> {
                throw new IllegalStateException("deneme hatası");
            });

            Stage dialog = Fx.call(() -> (Stage) Window.getWindows().stream()
                    .filter(window -> window != stage && window.isShowing()).findFirst().orElseThrow());
            DialogPane pane = (DialogPane) dialog.getScene().getRoot();

            assertEquals("Error", dialog.getTitle());
            assertEquals("An unexpected error occurred. It was caused by the program, not by your input.", pane.getHeaderText());
            assertEquals("OK", ((Button) pane.lookupButton(pane.getButtonTypes().getFirst())).getText());
        } finally {
            Fx.call(() -> {
                Thread.currentThread().setUncaughtExceptionHandler(null);
                List.copyOf(Window.getWindows()).forEach(Window::hide);
                return null;
            });
        }
    }

    /** Yakalanmayan hata yalnızca konsola yazılsaydı kullanıcı düğmenin neden çalışmadığını bilemezdi. */
    @Test
    void unexpectedErrorIsShownToUser() throws Exception {
        Stage stage = Fx.call(AppTest::openApp);
        try {
            Platform.runLater(() -> {
                throw new IllegalStateException("deneme hatası");
            });

            List<Window> dialogs = Fx.call(() -> Window.getWindows().stream()
                    .filter(window -> window != stage && window.isShowing()).toList());

            assertEquals(1, dialogs.size());
            assertEquals(stage, ((Stage) dialogs.getFirst()).getOwner(), "sahipsiz pencere ana pencerenin arkasında kalabilir");
            assertEquals("Hata", ((Stage) dialogs.getFirst()).getTitle());
            assertEquals(List.of("Tamam"), ((DialogPane) dialogs.getFirst().getScene().getRoot()).getButtonTypes().stream()
                    .map(ButtonType::getText).toList());
            assertTrue(((DialogPane) dialogs.getFirst().getScene().getRoot()).getContentText().contains("deneme hatası"));
        } finally {
            Fx.call(() -> {
                Thread.currentThread().setUncaughtExceptionHandler(null);
                List.copyOf(Window.getWindows()).forEach(Window::hide);
                return null;
            });
        }
    }

    private static Stage openApp() {
        Stage stage = new Stage();
        stage.setOpacity(0);
        new App().start(stage);
        return stage;
    }
}
