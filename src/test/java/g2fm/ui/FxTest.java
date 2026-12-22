package g2fm.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.StackPane;
import org.junit.jupiter.api.Test;

/** Kesik metin dedektörünün kendisi bozulursa arayüz testleri boşuna yeşil kalır; önce o sınanır. */
class FxTest {

    private static final String LONG_TEXT = "Bu etiket altmış piksele sığmayacak kadar uzun";

    @Test
    void squeezedLabelIsReported() throws Exception {
        List<String> found = Fx.call(() -> {
            Label label = new Label(LONG_TEXT);
            label.setMaxWidth(60);
            StackPane root = new StackPane(label);
            Fx.layout(root, 800, 100);
            return Fx.truncated(root);
        });

        assertEquals(List.of(LONG_TEXT), found);
    }

    @Test
    void freeLabelIsNotReported() throws Exception {
        List<String> found = Fx.call(() -> {
            StackPane root = new StackPane(new Label(LONG_TEXT));
            Fx.layout(root, 800, 100);
            return Fx.truncated(root);
        });

        assertEquals(List.of(), found);
    }

    /** Kısaltılması yasaklanmış etiket dar sütunda "…" olmaz, yandaki sütunun üstüne taşar. */
    @Test
    void overflowingTableCellIsReported() throws Exception {
        assertEquals(List.of(LONG_TEXT), truncatedInColumn("0x1"));
        assertEquals(List.of(), truncatedInColumn(LONG_TEXT));
    }

    private static List<String> truncatedInColumn(String widest) throws Exception {
        return Fx.call(() -> {
            TableView<Long> table = new TableView<>();
            table.getColumns().setAll(List.of(Tables.textColumn("Hex", widest, row -> LONG_TEXT, "mono")));
            table.getItems().setAll(0L);
            StackPane root = new StackPane(table);
            Fx.layout(root, 800, 400);
            return Fx.truncated(root);
        });
    }

    @Test
    void emptyTableCellsAreNotReported() throws Exception {
        List<String> found = Fx.call(() -> {
            TableColumn<String, String> column = new TableColumn<>("Hex");
            column.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue()));
            TableView<String> table = new TableView<>();
            table.getColumns().setAll(List.of(column));
            table.getItems().setAll("0x1", "", "0x3");
            StackPane root = new StackPane(table);
            Fx.layout(root, 400, 400);
            return Fx.truncated(root);
        });

        assertEquals(List.of(), found);
    }
}
