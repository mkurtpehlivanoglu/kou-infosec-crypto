package g2fm.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

import g2fm.math.Fields;
import g2fm.math.GaloisField;
import g2fm.math.LogTable;
import g2fm.math.Polynomial;
import java.time.Duration;
import java.util.List;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ElementsScreenTest {

    private static final GaloisField AES = new GaloisField(new Polynomial(0x11B));
    private static final GaloisField LARGEST = new GaloisField(new Polynomial(0x4000000020000001L));

    private ElementsScreen screen;

    @Test
    void listsAllElementsOfOpeningField() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            assertEquals(List.of("Hex", "Onluk", "Bitler", "Üs", "Polinom"), heads(elements()));
            assertEquals(16, elements().getItems().size());
            assertEquals(List.of("0x0", "0", "0", "0", "0", "0", "—", "0"), rows(elements()).get(0));
            assertEquals(List.of("0x1", "1", "0", "0", "0", "1", "x⁰", "1"), rows(elements()).get(1));
            assertEquals(List.of("0xB", "11", "1", "0", "1", "1", "x⁷", "x³ + x + 1"), rows(elements()).get(11));
            assertEquals(List.of("0xF", "15", "1", "1", "1", "1", "x¹²", "x³ + x² + x + 1"), rows(elements()).get(15));
        });
    }

    @Test
    void listsPowersUntilTheyReturnToOne() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            assertEquals(List.of("Kuvvet", "Hex", "Polinom"), heads(powers()));
            assertEquals(16, rows(powers()).size());
            assertEquals(List.of("x⁰", "0x1", "1"), rows(powers()).get(0));
            assertEquals(List.of("x⁴", "0x3", "x + 1"), rows(powers()).get(4));
            assertEquals(List.of("x¹⁵", "0x1", "1"), rows(powers()).get(15));
            assertTrue(allTexts().contains("Mertebe 15"), allTexts());
        });
    }

    /** Açılış penceresinde kuvvetlerin 1 değerine döndüğü son satır da kaydırmadan görünür. */
    @Test
    void wholeCycleFitsOpeningWindow() throws Exception {
        Fx.call(() -> {
            MainView view = App.createView(App.OPENING_FIELD);
            Fx.layout(view, 1240, 820);
            TableView<?> table = Fx.all(view, TableView.class).get(1);
            TableRow<?> last = Fx.tableRows(table).getLast();

            assertEquals(List.of("x¹⁵", "0x1", "1"), Fx.visibleTexts(last));
            assertTrue(last.localToScene(last.getLayoutBounds()).getMaxY() <= table.localToScene(table.getLayoutBounds()).getMaxY());
            return null;
        });
    }

    /** x primitif değilse bazı elemanlar kuvvetler arasında çıkmaz. */
    @Test
    void marksElementsThatAreNotPowers() throws Exception {
        onScreen(new GaloisField(new Polynomial(0x1F)), () -> {
            assertEquals("kuvvet değil", rows(elements()).get(3).get(6));
            assertEquals("x⁴", rows(elements()).get(15).get(6));
            assertEquals(6, rows(powers()).size());
            assertTrue(allTexts().contains("Mertebe 5:"), allTexts());
        });
    }

    /** f(x) = x: x burada sıfırdır. */
    @Test
    void powersOfZeroNeverReturnToOne() throws Exception {
        onScreen(new GaloisField(new Polynomial(0x2)), () -> {
            assertEquals(List.of(List.of("0x0", "0", "0", "—", "0"), List.of("0x1", "1", "1", "x⁰", "1")), rows(elements()));
            assertEquals(List.of(List.of("x⁰", "0x1", "1"), List.of("x¹", "0x0", "0")), rows(powers()));
            assertTrue(allTexts().contains("x ≡ 0 (mod f)"), allTexts());
            assertTrue(allTexts().contains("x primitif değildir"), allTexts());
        });
    }

    /** Açılıştaki 16 elemanın hepsi kaydırmadan görünür. */
    @Test
    void openingFieldIsVisibleWhole() throws Exception {
        Fx.call(() -> {
            MainView view = App.createView(App.OPENING_FIELD);
            Fx.layout(view, 1240, 820);
            TableView<?> table = Fx.all(view, TableView.class).getFirst();
            List<TableRow<?>> rows = Fx.tableRows(table);

            assertEquals(16, rows.size());
            double bottom = rows.getLast().localToScene(0, rows.getLast().getHeight()).getY();
            assertTrue(bottom <= table.localToScene(0, table.getHeight()).getY(), "son satır " + bottom);
            return null;
        });
    }

    /** Hücrelerin içeriği çizimdir; metni ayrıca verilmezse ekran okuyucu tabloyu boş sanır. */
    @Test
    void tablesAreSpoken() throws Exception {
        onScreen(App.OPENING_FIELD, () -> {
            layout();
            assertEquals("Elemanlar, değer sırasıyla", elements().getAccessibleText());
            assertEquals("x'in kuvvetleri", powers().getAccessibleText());
            TableRow<?> last = Fx.tableRows(elements()).getLast();
            assertEquals(List.of("0xF", "15", "1111", "x¹²", "x³ + x² + x + 1"),
                    Fx.all(last, TableCell.class).stream().map(Node::getAccessibleText).toList());
        });
    }

    /** Eski sürüm m > 12 için tablo göstermiyordu. */
    @Test
    void everyElementOfMediumFieldIsListed() throws Exception {
        onScreen(new GaloisField(new Polynomial(0x201B)), () -> {
            assertEquals(8192, elements().getItems().size());
            gotoInputs().getFirst().setText("x^12");
            assertTrue(rows(elements()).stream().anyMatch(row -> row.getFirst().equals("0x1000")));
            assertFalse(allTexts().contains("Tabloda aynı anda"), allTexts());
        });
        onScreen(Fields.ofDegree(LogTable.MAX_M), () -> {
            assertEquals(1 << LogTable.MAX_M, elements().getItems().size());
            assertTrue(heads(elements()).contains("Üs"));
            assertEquals(2, gotoInputs().size());
        });
    }

    @Test
    void largestFieldIsReachableToLastElementAndPower() throws Exception {
        onScreen(LARGEST, () -> {
            assertEquals(List.of("Hex", "Onluk", "Bitler", "Polinom"), heads(elements()));
            assertTrue(allTexts().contains("Üs sütunu yalnızca m ≤ " + LogTable.MAX_M + " iken gösterilir"), allTexts());

            gotoInputs().get(0).setText("0x3FFFFFFFFFFFFFFF");
            List<String> last = rows(elements()).getLast();
            assertEquals(List.of("0x3FFFFFFFFFFFFFFF", "4611686018427387903"), last.subList(0, 2));
            assertTrue(last.getLast().startsWith("x⁶¹ + x⁶⁰ + "), last.toString());

            gotoInputs().get(0).setText("x^61");
            assertTrue(rows(elements()).stream().anyMatch(row -> row.getFirst().equals("0x2000000000000000")));

            gotoInputs().get(1).setText("62");
            assertTrue(rows(powers()).contains(List.of("x⁶²", "0x20000001", "x²⁹ + 1")), rows(powers()).toString());

            // x'in mertebesi: kuvvetlerin 1 değerine ilk döndüğü yer.
            gotoInputs().get(1).setText("1537228672809129301");
            assertEquals(List.of("x¹⁵³⁷²²⁸⁶⁷²⁸⁰⁹¹²⁹³⁰¹", "0x1", "1"), rows(powers()).getLast());
        });
    }

    @Test
    void gotoBoxesExplainInvalidTargets() throws Exception {
        onScreen(LARGEST, () -> {
            gotoInputs().get(0).setText("x^62");
            gotoInputs().get(1).setText("1537228672809129302");

            assertTrue(allTexts().contains("bu cismin elemanı değil: derecesi 62, en çok 61 olabilir."), allTexts());
            assertTrue(allTexts().contains("Üs, 0 ile 1537228672809129301 arasında bir tam sayı olmalı."), allTexts());
        });
    }

    /** En geniş yazılar son satırlardadır; orada da hiçbir hücre yandaki sütuna taşmaz. */
    @ParameterizedTest
    @ValueSource(longs = {0x2, 0x13, 0x1F, 0x11B, 0x409, 0x1002B, 0x1100B, 0x4000000020000001L, 0x7FFFFFFFFFFFFEE5L})
    void widestRowsFitTheirColumns(long modulus) throws Exception {
        onScreen(new GaloisField(new Polynomial(modulus)), () -> {
            for (TableView<?> table : List.of(elements(), powers())) {
                for (int row = 0; row < table.getItems().size(); row += Math.max(1, table.getItems().size() / 50)) {
                    table.scrollTo(row);
                    layout();
                }
                table.scrollTo(table.getItems().size() - 1);
                layout();
            }
            if (modulus > 0x1FFFF) {
                gotoInputs().get(0).setText("0x3FFFFFFFFFFFFFFF");
                gotoInputs().get(1).setText("1488888888888888888");
                layout();
            }
        });
    }

    /** Uzak bir elemana gidilmişken küçük cisme geçilince tablo boş kalmaz. */
    @Test
    void smallFieldStartsFromBeginningAfterLargeOne() throws Exception {
        onScreen(LARGEST, () -> {
            gotoInputs().get(0).setText("0x3FFFFFFFFFFFFFFF");
            gotoInputs().get(1).setText("1000000");
            layout();

            screen.showField(App.OPENING_FIELD);

            assertEquals(16, rows(elements()).size());
            assertEquals("0x0", rows(elements()).getFirst().getFirst());
            assertEquals(16, rows(powers()).size());
            assertTrue(gotoInputs().isEmpty());
        });
    }

    /** Yoğun polinomda, en küçük pencerede de iki tablo okunur kalır. */
    @Test
    void tablesStayUsableInWorstCase() throws Exception {
        Fx.call(() -> {
            MainView view = App.createView(new GaloisField(new Polynomial(0x7FFFFFFFFFFFFEE5L)));
            Fx.layout(view, 980, 680);

            for (TableView<?> table : Fx.all(view, TableView.class)) {
                assertTrue(Fx.tableRows(table).size() >= 5, "görünen satır " + Fx.tableRows(table).size());
                assertTrue(table.localToScene(table.getLayoutBounds()).getMaxX() <= 980);
            }
            return null;
        });
    }

    /** Cisim değişiminin en pahalı hâli: tablonun sınırındaki cisimde bütün elemanların üssü yürünür. */
    @Test
    void largestLogTableDoesNotFreeze() throws Exception {
        onScreen(AES, () -> assertTimeout(Duration.ofSeconds(2), () -> {
            screen.showField(Fields.ofDegree(LogTable.MAX_M));
            layout();
        }));
    }

    private void onScreen(GaloisField field, Runnable check) throws Exception {
        Fx.call(() -> {
            screen = new ElementsScreen(Fx.turkish());
            screen.showField(field);
            layout();
            check.run();
            return null;
        });
    }

    /** Ekran geniştir ki bütün sütunlar çizilsin; dar pencereyi {@link ScreenContractTest} sınar. */
    private void layout() {
        Fx.layout((Parent) screen.node(), 2400, 900);
        assertEquals(List.of(), Fx.truncated(screen.node()));
    }

    /** Satırlar sıra numarasına göre üretilir; başlığa basınca sıralansaydı "Git" yanlış satıra giderdi. */
    @Test
    void columnsCanBeNeitherSortedNorMoved() throws Exception {
        Fx.call(() -> {
            screen = new ElementsScreen(Fx.turkish());
            screen.showField(new GaloisField(new Polynomial(0x11B)));
            for (TableView<?> table : List.of(elements(), powers())) {
                assertTrue(table.getColumns().stream().noneMatch(column -> column.isSortable() || column.isReorderable()));
            }
            return null;
        });
    }

    private TableView<?> elements() {
        return Fx.all(screen.node(), TableView.class).get(0);
    }

    private TableView<?> powers() {
        return Fx.all(screen.node(), TableView.class).get(1);
    }

    private static List<String> heads(TableView<?> table) {
        return table.getColumns().stream().map(column -> column.getText()).toList();
    }

    private List<List<String>> rows(TableView<?> table) {
        layout();
        return Fx.tableRows(table).stream().map((TableRow<?> row) -> Fx.visibleTexts(row)).toList();
    }

    private List<TextField> gotoInputs() {
        return Fx.all(screen.node(), TextField.class).stream().filter(input -> input.getParent().isVisible()).toList();
    }

    private String allTexts() {
        layout();
        return String.join("\n", Fx.visibleTexts(screen.node()));
    }
}
