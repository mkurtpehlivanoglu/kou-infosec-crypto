package g2fm.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import g2fm.text.ElementsText;
import g2fm.text.IntegerParser;
import g2fm.text.Language;
import java.util.List;
import java.util.stream.IntStream;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;

class RangeTableTest {

    private static final long HUGE = 1L << 62;

    private RangeTable table;

    @Test
    void smallRangeIsShownWholeWithoutGotoBox() throws Exception {
        onTable(3, () -> {
            assertEquals(List.of(List.of("satır 0"), List.of("satır 1"), List.of("satır 2")), rows());
            assertEquals(List.of("Başlık", "açıklama", "Sütun"), texts().subList(0, 3));
            assertEquals(List.of(), selected());
        });
    }

    @Test
    void hugeRangeStartsAtFirstRow() throws Exception {
        onTable(HUGE, () -> {
            assertEquals(List.of("satır 0"), rows().getFirst());
            assertEquals(List.of(), selected());
            assertTrue(texts().contains("Satıra git"), texts().toString());
            assertTrue(texts().contains("açıklama " + ElementsText.window(RowWindow.MAX_ROWS, Language.TURKISH)), texts().toString());
        });
    }

    /** Kaydırarak aramak uzayınca "git" kutusu gelir. Aralık bütünüyle tablodaysa pencereden söz edilmez. */
    @Test
    void longWholeRangeHasGotoBoxOnly() throws Exception {
        onTable(RangeTable.SCROLL_ONLY_ROWS, () -> assertFalse(texts().contains("Satıra git"), texts().toString()));
        onTable(RangeTable.SCROLL_ONLY_ROWS + 1, () -> {
            assertTrue(texts().containsAll(List.of("Satıra git", "açıklama")), texts().toString());
            gotoInput().setText(String.valueOf(RangeTable.SCROLL_ONLY_ROWS));
            assertEquals(List.of((long) RangeTable.SCROLL_ONLY_ROWS), selected());
        });
    }

    @Test
    void everyRowIsReachable() throws Exception {
        onTable(HUGE, () -> {
            for (long target : new long[] {HUGE - 1, 1L << 40, 0, 70_000}) {
                gotoInput().setText(Long.toString(target));

                assertEquals(List.of(target), selected());
                assertTrue(rows().contains(List.of("satır " + target)), target + " görünmüyor: " + rows());
            }
            assertTrue(Fx.nodeCount(table) <= 600, "düğüm sayısı " + Fx.nodeCount(table));
        });
    }

    /** Pencere hangi boyda olursa olsun gidilen satırın tamamı görünür; tablo bir satır eksik kaysaydı son eleman hiç görünmezdi. */
    @Test
    void targetRowIsWholeAtAnyHeight() throws Exception {
        Fx.call(() -> {
            for (int height = 300; height < 340; height += 3) {
                table = new RangeTable(Texts.untranslated("Başlık"), Texts.untranslated("Satıra git"), 38, Fx.turkish());
                show(HUGE);
                Fx.layout(table, 420, height);
                for (long target : new long[] {HUGE - 1, 70_000, HUGE - 2, 0, HUGE - 1}) {
                    gotoInput().setText(Long.toString(target));
                    Fx.layout(table, 420, height);

                    assertTrue(isWhole(target), "yükseklik " + height + ", satır " + target);
                }
            }
            return null;
        });
    }

    private boolean isWhole(long index) {
        Node rows = table.lookup(".virtual-flow");
        Bounds visible = rows.localToScene(rows.getLayoutBounds());
        return Fx.tableRows(table).stream().filter(row -> row.getItem().equals(index))
                .map(row -> row.localToScene(row.getLayoutBounds()))
                .anyMatch(row -> row.getMinY() >= visible.getMinY() - 1 && row.getMaxY() <= visible.getMaxY() + 1);
    }

    /** Tablo elle kaydırıldıktan sonra kutudaki sayı değişmeden de o satıra dönülebilmeli. */
    @Test
    void enterReturnsToTheSameRow() throws Exception {
        onTable(HUGE, () -> {
            gotoInput().setText("500");
            rows();
            Fx.all(table, TableView.class).getFirst().scrollTo(0);
            assertFalse(rows().contains(List.of("satır 500")), "tablo kaymadı");

            Fx.press(gotoInput(), KeyCode.ENTER);

            assertTrue(rows().contains(List.of("satır 500")), rows().toString());
        });
    }

    @Test
    void invalidTargetLeavesTableWhereItIs() throws Exception {
        onTable(HUGE, () -> {
            gotoInput().setText("500000");
            gotoInput().setText("500000x");

            assertEquals(List.of(500_000L), selected());
            assertTrue(texts().contains("Satır, 0 ile 4611686018427387903 arasında bir tam sayı olmalı."), texts().toString());
        });
    }

    /** Uzak bir satırdayken içerik değişirse tablo baştan ve tam görünür. */
    @Test
    void newContentStartsFromBeginning() throws Exception {
        onTable(HUGE, () -> {
            gotoInput().setText(Long.toString(HUGE - 1));
            rows();
            show(16);

            assertEquals(IntStream.range(0, 16).mapToObj(i -> List.of("satır " + i)).toList(), rows());
            assertEquals(List.of(), selected());

            show(HUGE);
            assertEquals("0", gotoInput().getText());
            assertEquals(List.of("satır 0"), rows().getFirst());
        });
    }

    /** Dörder satırlık kümeler çizgiyle ayrılır; en alttaki satırın altına çizgi gelmez. */
    @Test
    void groupsAreSeparated() throws Exception {
        onTable(12, () -> assertEquals(List.of(3L, 7L), groupEnds()));
        onTable(4, () -> assertEquals(List.of(), groupEnds()));
    }

    /** Satır nesneleri yeniden kullanılır; kaydırınca eski çizgi yanlış satırda kalmamalıdır. */
    @Test
    void separatorsFollowRowsAfterJump() throws Exception {
        onTable(HUGE, () -> {
            for (long target : new long[] {70_001, 3, HUGE - 1}) {
                gotoInput().setText(Long.toString(target));
                Fx.layout(table, 420, 620);

                assertEquals(Fx.tableRows(table).stream().map(row -> (Long) row.getItem())
                        .filter(index -> index % 4 == 3 && index != HUGE - 1).toList(), groupEnds());
            }
        });
    }

    private List<Long> groupEnds() {
        return Fx.tableRows(table).stream()
                .filter(row -> row.getStyleClass().contains("group-end")).map(row -> (Long) row.getItem()).toList();
    }

    private void onTable(long total, Runnable check) throws Exception {
        Fx.call(() -> {
            table = new RangeTable(Texts.untranslated("Başlık"), Texts.untranslated("Satıra git"), 30, Fx.turkish());
            table.separateEvery(4);
            show(total);
            // Kullanıcı kutuya ancak tablo çizildikten sonra yazabilir.
            Fx.layout(table, 420, 620);
            check.run();
            return null;
        });
    }

    private void show(long total) {
        table.show("açıklama", total, List.of(Tables.textColumn("Sütun", "satır " + (total - 1), i -> "satır " + i, "mono")),
                new IntegerParser("Satır", total - 1, Language.TURKISH));
    }

    private TextField gotoInput() {
        return Fx.all(table, TextField.class).getFirst();
    }

    private List<String> texts() {
        Fx.layout(table, 420, 620);
        assertEquals(List.of(), Fx.truncated(table));
        return Fx.visibleTexts(table);
    }

    private List<List<String>> rows() {
        Fx.layout(table, 420, 620);
        return Fx.tableRows(table).stream().map(Fx::visibleTexts).toList();
    }

    private List<?> selected() {
        TableView<?> view = Fx.all(table, TableView.class).getFirst();
        return List.copyOf(view.getSelectionModel().getSelectedItems());
    }
}
