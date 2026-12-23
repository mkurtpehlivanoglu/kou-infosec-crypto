package g2fm.ui;

import g2fm.text.ElementsText;
import g2fm.text.Language;
import g2fm.text.Parser;
import java.util.List;
import java.util.stream.LongStream;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * 0'dan başlayan bir aralığın tablosu. Uzun aralıkta bir satıra doğrudan gidilebilsin diye "git" kutusu açılır. Aralık tabloya
 * sığmayacak kadar büyükse yalnızca bir {@link RowWindow} gösterilir; o zaman öteki satırlara ulaşmanın tek yolu bu kutudur.
 */
final class RangeTable extends VBox {

    /** Bundan uzun aralıkta bir satırı kaydırarak aramak zahmetlidir; "git" kutusu açılır. */
    static final int SCROLL_ONLY_ROWS = 256;

    private final Label note = Widgets.paragraph("", "muted");
    private final TableView<Long> table = new TableView<>();
    private final TextField target = new TextField("0");
    private final InputBox<Long> gotoBox;
    private final ObservableValue<Language> language;
    private long total;

    /**
     * @param title     tablonun başlığı; seçili dile bağlıdır
     * @param gotoLabel kutunun etiketi, örneğin "Elemana git"
     * @param language  notun ve kutunun dili
     */
    RangeTable(ObservableValue<String> title, ObservableValue<String> gotoLabel, int rowHeight,
            ObservableValue<Language> language) {
        super(10);
        this.language = language;
        table.getStyleClass().add("element-table");
        table.setFixedCellSize(rowHeight);
        table.accessibleTextProperty().bind(title);
        ScrollCue scrolled = new ScrollCue(table);
        setVgrow(scrolled, Priority.ALWAYS);

        target.getStyleClass().add("operand-input");
        gotoBox = new InputBox<>(gotoLabel, target, index -> "", language);
        gotoBox.onChange(() -> gotoBox.value().ifPresent(this::goTo));
        // Tablo elle kaydırıldıysa sayı değişmeden de Enter ile geri dönülür.
        target.setOnAction(event -> gotoBox.value().ifPresent(this::goTo));
        getChildren().addAll(new VBox(4, Widgets.fixed(title, "section-title"), note), gotoBox, scrolled);
    }

    /**
     * Tabloyu yeni içerikle baştan gösterir.
     *
     * @param total      aralıktaki satır sayısı
     * @param gotoParser kutudaki metni satır sırasına çevirir
     */
    void show(String noteText, long total, List<TableColumn<Long, Long>> columns, Parser<Long> gotoParser) {
        this.total = total;
        boolean longRange = total > SCROLL_ONLY_ROWS;
        gotoBox.setVisible(longRange);
        gotoBox.setManaged(longRange);
        retranslate(noteText, columns, gotoParser);
        target.setText("0");
        goTo(0);
        table.getSelectionModel().clearSelection();
    }

    /**
     * Yazıları yeni dilde gösterir. Aralık aynı kaldığı için tablo baştan kurulmaz: görünen satırlar, seçim ve "git" kutusundaki
     * metin yerinde kalır; kutunun iletisi yeni dilde yeniden okunur.
     *
     * @param columns aynı sütunlar, başlıkları ve hücre yazıları yeni dilde
     */
    void retranslate(String noteText, List<TableColumn<Long, Long>> columns, Parser<Long> gotoParser) {
        note.setText(total > RowWindow.MAX_ROWS
                ? noteText + " " + ElementsText.window(RowWindow.MAX_ROWS, language.getValue())
                : noteText);
        table.getColumns().setAll(columns);
        gotoBox.setParser(gotoParser);
    }

    /** Okumayı kolaylaştırmak için her {@code rows} satırdan sonra kalın çizgi çeker. Tablo gösterilmeden önce çağrılır. */
    void separateEvery(int rows) {
        table.setRowFactory(unused -> new TableRow<>() {
            @Override
            protected void updateItem(Long index, boolean empty) {
                super.updateItem(index, empty);
                getStyleClass().remove("group-end");
                if (!empty && (index + 1) % rows == 0 && index + 1 < total) {
                    getStyleClass().add("group-end");
                }
            }
        });
    }

    private void goTo(long index) {
        RowWindow window = RowWindow.around(index, total);
        table.getItems().setAll(LongStream.range(window.start(), window.start() + window.size()).boxed().toList());
        int row = window.rowOf(index);
        table.getSelectionModel().clearAndSelect(row);
        // JavaFX bazı tablo boylarında son satıra kaydırırken bir satır eksik kalır; satır sayısı verilince tam sona iner.
        table.scrollTo(row == window.size() - 1 ? window.size() : row);
    }
}
