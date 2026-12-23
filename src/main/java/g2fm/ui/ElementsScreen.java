package g2fm.ui;

import g2fm.math.GaloisField;
import g2fm.math.LogTable;
import g2fm.math.Polynomial;
import g2fm.math.PowersOfX;
import g2fm.text.Bilingual;
import g2fm.text.Caption;
import g2fm.text.ElementParser;
import g2fm.text.ElementsText;
import g2fm.text.InputMessage;
import g2fm.text.IntegerParser;
import g2fm.text.Language;
import g2fm.text.Notation;
import g2fm.text.Parser;
import java.util.ArrayList;
import java.util.List;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

/**
 * Cismin bütün elemanları ve x'in kuvvetleri, yan yana iki tabloda. Dil değişince tablolar baştan kurulmaz; yalnızca yazıları
 * yenilenir, kullanıcının gittiği satır ve seçimi yerinde kalır.
 */
final class ElementsScreen implements Screen {

    /** Açılıştaki cismin 16 elemanı bu yükseklikte kaydırmadan görünür; bit kareleri de sığar. */
    private static final int ROW_HEIGHT = 30;

    private final ObservableValue<Language> language;
    private final RangeTable elements;
    private final RangeTable powers;
    private final HBox page;
    private GaloisField field;
    /** x'in kuvvetleri cisim başına bir kez hesaplanır; dil değişince yeniden hesaplanmaz. */
    private PowersOfX ofX;

    ElementsScreen(ObservableValue<Language> language) {
        this.language = language;
        elements = new RangeTable(Texts.of(language, Caption.ELEMENTS_TABLE), Texts.of(language, Caption.GO_TO_ELEMENT),
                ROW_HEIGHT, language);
        powers = new RangeTable(Texts.of(language, Caption.POWERS_TABLE), Texts.of(language, Caption.GO_TO_POWER),
                ROW_HEIGHT, language);
        page = new HBox(28, elements, powers);
        // Son iki bit her değeri aldıktan sonra üsttekiler değişir; çizgi bu kümeleri ayırır.
        elements.separateEvery(4);
        HBox.setHgrow(elements, Priority.ALWAYS);
        powers.getStyleClass().add("side-panel");
        powers.setPrefWidth(400);
        powers.setMinWidth(340);
        page.getStyleClass().add("page");
        language.addListener((property, before, now) -> retranslate());
    }

    @Override
    public Bilingual title() {
        return Caption.ELEMENTS_TAB;
    }

    @Override
    public Node node() {
        return page;
    }

    @Override
    public void showField(GaloisField field) {
        this.field = field;
        ofX = new PowersOfX(field);
        Language now = language.getValue();
        elements.show(ElementsText.elements(field, now), field.size(), elementColumns(now), elementParser(now));
        powers.show(ElementsText.powers(field, ofX, now), ofX.rowCount(), powerColumns(now), powerParser(now));
    }

    /** Aynı cismin tabloları yeni dilin yazılarıyla. */
    private void retranslate() {
        Language now = language.getValue();
        elements.retranslate(ElementsText.elements(field, now), elementColumns(now), elementParser(now));
        powers.retranslate(ElementsText.powers(field, ofX, now), powerColumns(now), powerParser(now));
    }

    private List<TableColumn<Long, Long>> elementColumns(Language now) {
        int m = field.m();
        GaloisField f = field;
        // Bütün bitleri 1 olan eleman her yazımda en uzundur.
        Polynomial longest = f.elementAt(f.size() - 1);
        List<TableColumn<Long, Long>> columns = new ArrayList<>(List.of(
                Tables.textColumn(Caption.HEX_COLUMN.in(now), Notation.HEX.format(longest, m),
                        i -> Notation.HEX.format(f.elementAt(i), m), "mono"),
                Tables.textColumn(Caption.DECIMAL_COLUMN.in(now), Notation.DECIMAL.format(longest, m),
                        i -> Notation.DECIMAL.format(f.elementAt(i), m), "mono"),
                Tables.bitColumn(Caption.BITS_COLUMN.in(now), m, f::elementAt)));
        if (m <= LogTable.MAX_M) {
            LogTable logs = new LogTable(f);
            columns.add(Tables.textColumn(Caption.EXPONENT_COLUMN.in(now), Caption.NOT_A_POWER.in(now),
                    i -> ElementsText.exponent(logs, f.elementAt(i), now), "math"));
        }
        // Polinom en sondadır: sığmayınca yalnızca o kayar, öteki sütunlar yerinde kalır.
        columns.add(Tables.textColumn(Caption.POLYNOMIAL_COLUMN.in(now), Notation.POLYNOMIAL.format(longest, m),
                i -> Notation.POLYNOMIAL.format(f.elementAt(i), m), "math"));
        return columns;
    }

    private Parser<Long> elementParser(Language now) {
        ElementParser parser = new ElementParser(field, now);
        return text -> parser.parse(text).map(Polynomial::bits);
    }

    private List<TableColumn<Long, Long>> powerColumns(Language now) {
        int m = field.m();
        PowersOfX ofX = this.ofX;
        Polynomial longest = field.elementAt(field.size() - 1);
        long last = ofX.rowCount() - 1;
        return List.of(Tables.textColumn(Caption.POWER_COLUMN.in(now), ElementsText.power(last), ElementsText::power, "math"),
                Tables.textColumn(Caption.HEX_COLUMN.in(now), Notation.HEX.format(longest, m),
                        e -> Notation.HEX.format(ofX.power(e), m), "mono", "muted"),
                Tables.textColumn(Caption.POLYNOMIAL_COLUMN.in(now), Notation.POLYNOMIAL.format(longest, m),
                        e -> Notation.POLYNOMIAL.format(ofX.power(e), m), "math"));
    }

    private Parser<Long> powerParser(Language now) {
        return new IntegerParser(InputMessage.EXPONENT.in(now), ofX.rowCount() - 1, now);
    }
}
