package g2fm.ui;

import g2fm.math.GaloisField;
import g2fm.math.MultiplicationTrace;
import g2fm.math.Polynomial;
import g2fm.text.ElementParser;
import g2fm.text.Examples;
import g2fm.text.MultiplicationText;
import g2fm.text.Notation;
import java.util.List;
import java.util.function.Predicate;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** İki elemanın çarpımı: girdiler, sonucun dört yazımı ve kaydır-ve-topla adımları. */
final class MultiplyScreen implements Screen {

    /** Bu dereceye kadar bir değerin dört yazımı tek satıra sığar; üstünde polinom alt satıra iner. */
    static final int ONE_LINE_MAX_M = 8;

    private final InputBox<Polynomial> a = operand("a");
    private final InputBox<Polynomial> b = operand("b");
    private final VBox result = new VBox(10);
    private final VBox page;
    private final Predicate<String> copy;
    private GaloisField field;

    /** @param copy "Kopyala" bağlantısının metni vereceği yer; yazamazsa false döner */
    MultiplyScreen(Predicate<String> copy) {
        this.copy = copy;
        a.onChange(this::refresh);
        b.onChange(this::refresh);
        result.getStyleClass().add("result-area");

        ScrollPane scroll = Widgets.scroll("Çarpımın sonucu ve adımları", result);
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        page = new VBox(12,
                Widgets.section("İki elemanın çarpımı", MultiplicationText.HINT),
                new HBox(16, a, Widgets.fixed("×", "op-sign"), b),
                scroll);
        page.getStyleClass().addAll("page", "page-tight");
    }

    @Override
    public String title() {
        return "Çarpım";
    }

    @Override
    public Node node() {
        return page;
    }

    @Override
    public void showField(GaloisField field) {
        this.field = field;
        ElementParser elements = new ElementParser(field);
        a.setParser(elements, Examples.a(field));
        b.setParser(elements, Examples.b(field));
        refresh();
    }

    private InputBox<Polynomial> operand(String name) {
        TextField input = new TextField();
        input.getStyleClass().add("operand-input");
        InputBox<Polynomial> box = new InputBox<>(name, input, Notation::preview);
        box.getStyleClass().add("operand");
        box.shareRowWidth();
        return box;
    }

    /** Sonucu değiştiren tek yol. Girdi geçersizse eski sonuç ekranda kalmaz. */
    private void refresh() {
        if (a.value().isEmpty() || b.value().isEmpty()) {
            result.getChildren().setAll(Widgets.emptyResult());
            return;
        }
        Polynomial left = a.value().get();
        Polynomial right = b.value().get();
        Polynomial product = field.multiply(left, right);

        Label equation = Widgets.paragraph(
                MultiplicationText.equation(field, compactNotation(), left, right, product), "math", "equation");
        Widgets.shrinkIfLong(equation, "equation-long");
        HBox top = new HBox(16, equation, Widgets.copyLink(write(Notation.HEX, product), copy));
        top.setAlignment(Pos.CENTER_LEFT);
        result.getChildren().setAll(
                new VBox(8, top, forms(left, right, product)),
                new VBox(8,
                        Widgets.section("Kaydır ve topla adımları", MultiplicationText.explanation(field)),
                        steps(MultiplicationTrace.steps(field, left, right))));
    }

    private Node forms(Polynomial left, Polynomial right, Polynomial product) {
        GridPane forms = new GridPane();
        forms.getStyleClass().add("forms");
        forms.setHgap(18);
        forms.setVgap(field.m() <= ONE_LINE_MAX_M ? 6 : 12);
        forms.addRow(0, form("a", left));
        forms.addRow(1, form("b", right));
        forms.addRow(2, form("a · b", product, "strong"));
        return forms;
    }

    /** Bir değerin adı ve dört yazımı. */
    private Node[] form(String name, Polynomial value, String... emphasis) {
        Label caption = Widgets.fixed(name, "math", "form-name");
        Node bits = Bits.of(value, field.m(), true);
        Label hex = Widgets.fixed(write(Notation.HEX, value), "mono", "form-hex");
        Label decimal = Widgets.fixed("= " + write(Notation.DECIMAL, value), "mono", "muted");
        Label polynomial = Widgets.paragraph(write(Notation.POLYNOMIAL, value), "math");
        List.of(caption, decimal, polynomial).forEach(label -> label.getStyleClass().addAll(emphasis));
        if (field.m() <= ONE_LINE_MAX_M) {
            return new Node[] {caption, bits, hex, decimal, polynomial};
        }
        VBox stacked = new VBox(2, new FlowPane(18, 6, bits, hex, decimal), polynomial);
        GridPane.setHgrow(stacked, Priority.ALWAYS);
        GridPane.setValignment(caption, VPos.TOP);
        return new Node[] {caption, stacked};
    }

    private Node steps(List<MultiplicationTrace.Step> steps) {
        GridPane table = new GridPane();
        table.getStyleClass().add("steps");
        table.setHgap(22);
        // AES'in sekiz adımı açılış penceresine bu aralıkla sığar.
        table.setVgap(4);
        String[] heads = {"i", "b'nin xⁱ katsayısı", "a · xⁱ mod f", "", "ara toplam"};
        for (int column = 0; column < heads.length; column++) {
            table.add(Widgets.fixed(heads[column], "steps-head"), column, 0);
        }
        for (MultiplicationTrace.Step step : steps) {
            table.addRow(step.index() + 1,
                    Widgets.fixed(String.valueOf(step.index()), "mono"),
                    Widgets.fixed(step.bit() ? "1" : "0", "bit", step.bit() ? "bit-on" : "bit-off"),
                    intermediate(step.shifted(), step.bit()),
                    Widgets.fixed(step.bit() ? "eklenir" : "atlanır", step.bit() ? "tag-add" : "muted"),
                    intermediate(step.partialSum(), step.bit()));
        }
        return table;
    }

    private Label intermediate(Polynomial value, boolean added) {
        Notation notation = compactNotation();
        Label label = Widgets.paragraph(write(notation, value), notation == Notation.POLYNOMIAL ? "math" : "mono");
        if (!added) {
            label.getStyleClass().add("faded");
        }
        return label;
    }

    /** Eşitliğin ve ara değerlerin yazımı. Büyük cisimde hex: 62 terimli polinomlar sonucu ekrandan iterdi. */
    private Notation compactNotation() {
        return field.m() <= Bits.MAX_CELLS ? Notation.POLYNOMIAL : Notation.HEX;
    }

    private String write(Notation notation, Polynomial value) {
        return notation.format(value, field.m());
    }
}
