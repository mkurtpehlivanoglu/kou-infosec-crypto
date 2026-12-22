package g2fm.ui;

import g2fm.math.Polynomial;
import g2fm.text.Notation;
import java.util.function.LongFunction;
import java.util.stream.Stream;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;

/** Tablo sütunları. Her satırın değeri kendi sıra numarasıdır; hücre, göstereceğini o numaradan üretir. */
final class Tables {

    /** Hücrenin iki yanındaki boşluk ve küçük bir pay. */
    private static final double PADDING = 28;

    private Tables() {
    }

    /** @param widest sütunda yazabilecek en geniş metin; genişlik ona göre ölçülür ki hiçbir hücre "…" ile kesilmesin */
    static TableColumn<Long, Long> textColumn(
            String title, String widest, LongFunction<String> text, String... styles) {
        return column(title, Widgets.fixed(widest, styles), text, index -> Widgets.fixed(text.apply(index), styles));
    }

    /** @param m gösterilecek bit sayısı */
    static TableColumn<Long, Long> bitColumn(String title, int m, LongFunction<Polynomial> value) {
        return column(title, Bits.of(Polynomial.ZERO, m, false), index -> Notation.BINARY.format(value.apply(index), m),
                index -> Bits.of(value.apply(index), m, false));
    }

    /** @param spoken hücrenin ekran okuyucuya söylenen metni; içerik çizim olduğu için JavaFX onu kendisi bulamaz */
    private static TableColumn<Long, Long> column(
            String title, Node widest, LongFunction<String> spoken, LongFunction<Node> content) {
        TableColumn<Long, Long> column = new TableColumn<>(title);
        double width = widthOf(Widgets.fixed(title, "table-head"), widest);
        column.setPrefWidth(width);
        column.setMinWidth(width);
        column.setReorderable(false);
        column.setSortable(false);
        column.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue()));
        column.setCellFactory(unused -> new TableCell<>() {
            @Override
            protected void updateItem(Long index, boolean empty) {
                super.updateItem(index, empty);
                setGraphic(empty ? null : content.apply(index));
                setAccessibleText(empty ? null : spoken.apply(index));
            }
        });
        return column;
    }

    /** Yazı tipi ve punto temadadır; genişlik bu yüzden temayla çizilmiş örnekler üzerinde ölçülür. */
    private static double widthOf(Node... samples) {
        Group root = new Group(samples);
        new Scene(root).getStylesheets().add(Widgets.stylesheet());
        root.applyCss();
        return Stream.of(samples).mapToDouble(sample -> sample.prefWidth(-1)).max().orElseThrow() + PADDING;
    }
}
