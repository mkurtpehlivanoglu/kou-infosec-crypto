package g2fm.ui;

import g2fm.math.MatrixProduct;
import g2fm.math.Polynomial;
import g2fm.text.Caption;
import g2fm.text.Language;
import g2fm.text.MatrixText;
import g2fm.text.Notation;
import java.util.List;
import javafx.geometry.VPos;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Sonuç matrisinin bir hücresinin nasıl hesaplandığı: terimler, altlarında toplam. */
final class StepCard extends VBox {

    /** Terimlerin polinomu bu dereceye kadar yazılır; üstünde yalnızca toplamın polinomu, sarılarak yazılır. */
    static final int POLYNOMIAL_MAX_M = 8;

    /** Toplamın bir satırındaki terim sayısı. 4 × 4 matrisin toplamı tek satırda kalır; uzun hex değerlerinde kart buna yetmez. */
    static final int TERMS_PER_LINE = 4;
    static final int LONG_TERMS_PER_LINE = 2;

    private final GridPane table = new GridPane();
    private final int m;
    /** Bitler kare çizilemeyecek kadar çoksa hex yazımı da uzundur. */
    private final boolean longHex;
    private int line;

    /**
     * Satır ve sütun 0'dan başlar. Kart her seçimde ve her sonuçta yeniden kurulur; bu yüzden yazıları dile bağlanmaz.
     *
     * @param language kartın dili
     */
    StepCard(MatrixProduct product, int row, int column, int m, Language language) {
        super(10);
        this.m = m;
        longHex = m > Bits.MAX_CELLS;
        table.setHgap(8);
        table.setVgap(6);

        List<MatrixProduct.Term> terms = product.terms(row, column);
        Polynomial sum = product.result().at(row, column);
        for (int k = 0; k < terms.size(); k++) {
            MatrixProduct.Term term = terms.get(k);
            addOperation(Widgets.fixed(MatrixText.termName(row, k, column), "math", "muted"), MatrixText.factors(term, m), longHex);
            addResult(term.product(), false);
        }
        Region rule = new Region();
        rule.getStyleClass().add("sum-rule");
        table.add(rule, 0, line++, GridPane.REMAINING, 1);
        addOperation(Widgets.fixed(Caption.SUM.in(language), "math", "small-math"),
                MatrixText.sum(terms, m, longHex ? LONG_TERMS_PER_LINE : TERMS_PER_LINE), true);
        addResult(sum, true);

        getChildren().addAll(Widgets.fixed(MatrixText.cellTitle(row, column, language), "math", "strong"), table);
        if (m > POLYNOMIAL_MAX_M) {
            getChildren().add(Widgets.paragraph(MatrixText.cellPolynomial(row, column, sum, m), "math", "small-math"));
        }
        getStyleClass().addAll("forms", "cell-card");
    }

    /** @param wide uzun işlem bütün sütunlara yayılır, sonucu alt satıra iner; kendi sütununda dursaydı sonuçları sağa iterdi */
    private void addOperation(Label name, String operation, boolean wide) {
        // Cambria: Consolas'ta ⊕ yoktur, yerine gelen yazı tipi onu okunmayacak kadar küçük çizer. Kalın Cambria'da da yoktur.
        Label written = Widgets.fixed(operation, "math", "small-math");
        GridPane.setValignment(name, VPos.TOP);
        table.add(name, 0, line);
        table.add(written, 1, line, wide ? GridPane.REMAINING : 1, 1);
        if (wide) {
            line++;
        }
    }

    /** Sonucun hex yazımı, bitleri ve polinomu. Toplamda hex öne çıkar, terimlerde polinom geri çekilir. */
    private void addResult(Polynomial value, boolean total) {
        Label hex = Widgets.fixed(Notation.HEX.format(value, m), "mono", "strong", "step-result");
        if (total) {
            hex.getStyleClass().add("sum-hex");
        }
        table.add(Widgets.fixed("=", "muted"), 2, line);
        table.add(hex, 3, line);
        if (!longHex) {
            table.add(Bits.of(value, m), 4, line);
        }
        if (m <= POLYNOMIAL_MAX_M) {
            Label formula = Widgets.fixed(Notation.POLYNOMIAL.format(value, m), "math", "small-math");
            if (!total) {
                formula.getStyleClass().add("muted");
            }
            table.add(formula, 5, line);
        }
        line++;
    }
}
