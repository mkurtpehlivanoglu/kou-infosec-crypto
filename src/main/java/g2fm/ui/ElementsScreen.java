package g2fm.ui;

import g2fm.math.GaloisField;
import g2fm.math.LogTable;
import g2fm.math.Polynomial;
import g2fm.math.PowersOfX;
import g2fm.text.ElementParser;
import g2fm.text.ElementsText;
import g2fm.text.IntegerParser;
import g2fm.text.Notation;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.Node;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

/** Cismin bütün elemanları ve x'in kuvvetleri, yan yana iki tabloda. */
final class ElementsScreen implements Screen {

    /** Açılıştaki cismin 16 elemanı bu yükseklikte kaydırmadan görünür; bit kareleri de sığar. */
    private static final int ROW_HEIGHT = 30;

    private final RangeTable elements = new RangeTable("Elemanlar, değer sırasıyla", "Elemana git", ROW_HEIGHT);
    private final RangeTable powers = new RangeTable("x'in kuvvetleri", "Kuvvete git", ROW_HEIGHT);
    private final HBox page = new HBox(28, elements, powers);

    ElementsScreen() {
        // Son iki bit her değeri aldıktan sonra üsttekiler değişir; çizgi bu kümeleri ayırır.
        elements.separateEvery(4);
        HBox.setHgrow(elements, Priority.ALWAYS);
        powers.getStyleClass().add("side-panel");
        powers.setPrefWidth(400);
        powers.setMinWidth(340);
        page.getStyleClass().add("page");
    }

    @Override
    public String title() {
        return "Elemanlar";
    }

    @Override
    public Node node() {
        return page;
    }

    @Override
    public void showField(GaloisField field) {
        showElements(field);
        showPowers(field);
    }

    private void showElements(GaloisField field) {
        int m = field.m();
        // Bütün bitleri 1 olan eleman her yazımda en uzundur.
        Polynomial longest = field.elementAt(field.size() - 1);
        List<TableColumn<Long, Long>> columns = new ArrayList<>(List.of(
                Tables.textColumn("Hex", Notation.HEX.format(longest, m),
                        i -> Notation.HEX.format(field.elementAt(i), m), "mono"),
                Tables.textColumn("Onluk", Notation.DECIMAL.format(longest, m),
                        i -> Notation.DECIMAL.format(field.elementAt(i), m), "mono"),
                Tables.bitColumn("Bitler", m, field::elementAt)));
        if (m <= LogTable.MAX_M) {
            LogTable logs = new LogTable(field);
            columns.add(Tables.textColumn("Üs", ElementsText.NOT_A_POWER,
                    i -> ElementsText.exponent(logs, field.elementAt(i)), "math"));
        }
        // Polinom en sondadır: sığmayınca yalnızca o kayar, öteki sütunlar yerinde kalır.
        columns.add(Tables.textColumn("Polinom", Notation.POLYNOMIAL.format(longest, m),
                i -> Notation.POLYNOMIAL.format(field.elementAt(i), m), "math"));

        ElementParser parser = new ElementParser(field);
        elements.show(ElementsText.elements(field), field.size(), columns, text -> parser.parse(text).map(Polynomial::bits));
    }

    private void showPowers(GaloisField field) {
        int m = field.m();
        PowersOfX ofX = new PowersOfX(field);
        Polynomial longest = field.elementAt(field.size() - 1);
        long last = ofX.rowCount() - 1;
        powers.show(ElementsText.powers(field, ofX), ofX.rowCount(),
                List.of(Tables.textColumn("Kuvvet", ElementsText.power(last), ElementsText::power, "math"),
                        Tables.textColumn("Hex", Notation.HEX.format(longest, m),
                                e -> Notation.HEX.format(ofX.power(e), m), "mono", "muted"),
                        Tables.textColumn("Polinom", Notation.POLYNOMIAL.format(longest, m),
                                e -> Notation.POLYNOMIAL.format(ofX.power(e), m), "math")),
                new IntegerParser("Üs", last));
    }
}
