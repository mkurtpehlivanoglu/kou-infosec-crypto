package g2fm.ui;

import g2fm.text.Language;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.event.EventType;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Labeled;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableRow;
import javafx.scene.control.ToggleButton;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Region;
import javafx.scene.text.Text;

/** Arayüz testlerinin ortak araçları. Pencere açmadan gerçek denetimleri yerleştirir ve okur. */
final class Fx {

    static {
        CountDownLatch started = new CountDownLatch(1);
        Platform.startup(started::countDown);
        // Bir test penceresini kapatınca JavaFX durmasın; sonraki testler aynı iş parçacığını kullanır.
        Platform.setImplicitExit(false);
        try {
            started.await();
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }

    private Fx() {
    }

    /** Türkçe başlayan, değiştirilebilir bir dil değeri; ekranlar ve kutular onu izler. */
    static ObjectProperty<Language> turkish() {
        return new SimpleObjectProperty<>(Language.TURKISH);
    }

    /** Üst şeridin sekme düğmeleri, soldan sağa; dil düğmeleri sayılmaz. */
    static List<ToggleButton> tabs(MainView view) {
        return all(view.getTop(), ToggleButton.class).stream().filter(button -> !(button.getUserData() instanceof Language)).toList();
    }

    /** Dil düğmesine basar; kullanıcının yaptığı gibi. */
    static void choose(MainView view, Language language) {
        all(view.getTop(), ToggleButton.class).stream().filter(button -> button.getUserData() == language).findFirst()
                .orElseThrow().fire();
    }

    /** İşi arayüz iş parçacığında yapar; oradaki hatayı teste taşır. */
    static <T> T call(Callable<T> work) throws Exception {
        FutureTask<T> task = new FutureTask<>(work);
        Platform.runLater(task);
        try {
            return task.get();
        } catch (ExecutionException e) {
            switch (e.getCause()) {
                case Error error -> throw error;
                case Exception exception -> throw exception;
                default -> throw e;
            }
        }
    }

    /**
     * Kökü uygulamanın temasıyla, verilen boyutta yerleştirir.
     *
     * <p>Tablo, yatay kaydırma çubuğunu ve görünen sütunlarını ilk yerleşimden sonra belirler; uygulama bunu bir sonraki karede
     * tamamlar. Burada ikinci kareyi ikinci yerleşim karşılar.
     */
    static void layout(Parent root, double width, double height) {
        if (root.getScene() == null) {
            new Scene(root, width, height).getStylesheets().add(Widgets.stylesheet());
        }
        root.resize(width, height);
        for (int frame = 0; frame < 2; frame++) {
            root.applyCss();
            root.layout();
        }
    }

    /** Odaktaki denetimde bir tuşa basıp bırakır. Denetim önce {@link #layout} ile çizilmelidir; tuşları çizimi dinler. */
    static void press(Node focused, KeyCode code) {
        String character = code == KeyCode.SPACE ? " " : "";
        for (EventType<KeyEvent> type : List.of(KeyEvent.KEY_PRESSED, KeyEvent.KEY_RELEASED)) {
            focused.fireEvent(new KeyEvent(type, character, code.getName(), code, false, false, false, false));
        }
    }

    static int nodeCount(Node node) {
        return all(node, Node.class).size();
    }

    /** Ağaçtaki, verilen türden bütün düğümler; yukarıdan aşağıya, soldan sağa. */
    static <T extends Node> List<T> all(Node node, Class<T> type) {
        List<T> found = new ArrayList<>();
        if (type.isInstance(node)) {
            found.add(type.cast(node));
        }
        if (node instanceof Parent parent) {
            parent.getChildrenUnmodifiable().forEach(child -> found.addAll(all(child, type)));
        }
        return found;
    }

    /** Ekranda görünen, boş olmayan metinler. Önce {@link #layout} çağrılmalıdır. */
    static List<String> visibleTexts(Node node) {
        List<String> found = new ArrayList<>();
        if (!node.isVisible() || node instanceof TableRow<?> row && isBelowTable(row)) {
            return found;
        }
        if (node instanceof Text text && !text.getText().isEmpty()) {
            found.add(text.getText());
        }
        if (node instanceof Parent parent) {
            parent.getChildrenUnmodifiable().forEach(child -> found.addAll(visibleTexts(child)));
        }
        return found;
    }

    /** Yatay çubuk belirince tablo, görünen alanın altında kalan satır nesnesini atmayabilir. Satır kırpılır, ekranda görünmez. */
    private static boolean isBelowTable(TableRow<?> row) {
        Parent rows = row.getParent();
        if (rows == null || !(rows.getParent() instanceof Region area)) {
            return false;
        }
        return row.localToScene(0, 0).getY() >= area.localToScene(0, area.getHeight()).getY();
    }

    /** Tablonun ekranda çizilmiş, boş olmayan satırları; yukarıdan aşağıya. Önce {@link #layout} çağrılmalıdır. */
    static List<TableRow<?>> tableRows(Node table) {
        List<TableRow<?>> rows = new ArrayList<>();
        for (TableRow<?> row : all(table, TableRow.class)) {
            if (row.isVisible() && !row.isEmpty() && !isBelowTable(row)) {
                rows.add(row);
            }
        }
        rows.sort(Comparator.comparingInt(TableRow::getIndex));
        return rows;
    }

    /**
     * Ekranda bütünüyle okunmayan metinler: JavaFX sığmayan etiketin sonuna üç nokta koyar; tablo hücresine sığmayan içerik ise
     * yandaki sütunun üstüne taşar.
     */
    static List<String> truncated(Node node) {
        List<String> found = new ArrayList<>();
        collectTruncated(node, found);
        return found;
    }

    private static void collectTruncated(Node node, List<String> found) {
        if (!node.isVisible()) {
            return;
        }
        // Boş tablo hücresinde iki metin zaten farklıdır (null ve ""); kısaltma sayılmaz.
        if (node instanceof Labeled labeled && labeled.getText() != null && !labeled.getText().isEmpty()) {
            for (Node child : labeled.getChildrenUnmodifiable()) {
                if (child instanceof Text drawn && !drawn.getText().equals(labeled.getText())) {
                    found.add(labeled.getText());
                }
            }
        }
        if (node instanceof TableCell<?, ?> cell && cell.getGraphic() != null) {
            Insets padding = cell.getInsets();
            if (cell.getGraphic().prefWidth(-1) > cell.getWidth() - padding.getLeft() - padding.getRight()) {
                found.addAll(visibleTexts(cell.getGraphic()));
            }
        }
        if (node instanceof Parent parent) {
            parent.getChildrenUnmodifiable().forEach(child -> collectTruncated(child, found));
        }
    }
}
