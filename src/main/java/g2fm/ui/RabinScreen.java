package g2fm.ui;

import g2fm.math.Factorization;
import g2fm.math.GaloisField;
import g2fm.math.Polynomial;
import g2fm.math.RabinReport;
import g2fm.text.ModulusParser;
import g2fm.text.Notation;
import g2fm.text.RabinText;
import g2fm.text.RabinText.Kind;
import g2fm.text.RabinText.Line;
import g2fm.text.RabinText.Section;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Bir polinomun indirgenemezliği, Rabin testiyle adım adım: karar, adımlar ve kare alma zinciri. Kutudaki polinom etkin cisimden
 * bağımsızdır; indirgenebilir polinom da sınanır.
 */
final class RabinScreen implements Screen {

    private static final String TITLE = "Rabin indirgenemezlik testi";

    /** Zincirde polinom bu dereceye kadar yazılır; üstünde zincir adımlara yer bırakmaz, değer hex sütununda okunur. */
    static final int CHAIN_POLYNOMIAL_MAX_N = 8;

    /** Zincir bundan dar olmaz; tablosu daha genişse tablonun genişliğini alır. */
    static final double CHAIN_MIN_WIDTH = 340;

    private final InputBox<Polynomial> polynomial;
    private final VBox result = new VBox(20);
    private final ScrollPane page;

    RabinScreen() {
        TextField input = new TextField();
        input.getStyleClass().add("operand-input");
        input.setPrefColumnCount(20);
        // Kutu yazdıkça genişleyip daralmaz; uzun ön izleme altında sayfa genişliğinde sarılır.
        input.setMaxWidth(Region.USE_PREF_SIZE);
        polynomial = new InputBox<>("Test edilecek polinom f(x)", input, Notation::preview);
        polynomial.onChange(this::refresh);

        VBox content = new VBox(16,
                Widgets.section(TITLE, RabinText.CRITERION),
                polynomial,
                result);
        content.getStyleClass().add("page");
        page = Widgets.scroll(TITLE, content);
        page.setFitToWidth(true);
        page.getStyleClass().add("page-scroll");
    }

    @Override
    public String title() {
        return "İndirgenemezlik (Rabin)";
    }

    @Override
    public Node node() {
        return page;
    }

    /** Yeni cismin f(x) polinomu sınanır. Kullanıcı kendi polinomunu yazdıysa o kalır; sonuç zaten kutudaki polinoma aittir. */
    @Override
    public void showField(GaloisField field) {
        polynomial.setParser(new ModulusParser(), Notation.typed(field.modulus()));
        refresh();
    }

    /** Polinomu kutuya yazar; sonuç kutudaki metinden kendiliğinden hesaplanır. */
    void test(Polynomial f) {
        polynomial.setText(Notation.typed(f));
    }

    /** Sonucu değiştiren tek yol. Girdi geçersizse eski sonuç ekranda kalmaz. */
    private void refresh() {
        if (polynomial.value().isEmpty()) {
            result.getChildren().setAll(Widgets.emptyResult());
            return;
        }
        RabinReport report = RabinReport.of(polynomial.value().get());
        VBox steps = new VBox(16);
        RabinText.explain(report).forEach(section -> steps.getChildren().add(card(section)));
        HBox.setHgrow(steps, Priority.ALWAYS);
        HBox body = new HBox(28, steps);
        // Birinci derecede adım yoktur; zincir de kullanılmaz.
        if (report.f().degree() > 1) {
            body.getChildren().add(chain(report));
        }
        result.getChildren().setAll(verdict(report), body);
    }

    private Node verdict(RabinReport report) {
        Label heading = Widgets.paragraph(RabinText.heading(report), "math", "equation");
        Widgets.shrinkIfLong(heading, "equation-long");
        Label tag = Widgets.fixed(RabinText.tag(report), "chip", report.irreducible() ? "chip-ok" : "chip-bad");
        HBox top = new HBox(14, heading, tag);
        top.setAlignment(Pos.CENTER_LEFT);
        VBox verdict = new VBox(8, top);
        if (!report.irreducible()) {
            Label factors = Widgets.paragraph(RabinText.factors(Factorization.of(report.f())), "math", "factor-line");
            Widgets.shrinkIfLong(factors, "equation-long");
            verdict.getChildren().add(factors);
        }
        verdict.getStyleClass().addAll("verdict", report.irreducible() ? "verdict-ok" : "verdict-bad");
        return verdict;
    }

    /** Bir bölümün kartı. Alt başlıktan sonraki satırlar, bir sonraki alt başlığa kadar onun bloğuna girer. */
    private static Node card(Section section) {
        VBox card = new VBox(10, Widgets.paragraph(section.title(), "step-title"));
        VBox target = card;
        for (Line line : section.lines()) {
            if (line.kind() == Kind.HEAD) {
                target = new VBox(6);
                target.getStyleClass().add("sub-block");
                card.getChildren().add(target);
            }
            target.getChildren().add(line(line));
        }
        card.getStyleClass().add("forms");
        return card;
    }

    private static Node line(Line line) {
        return switch (line.kind()) {
            case HEAD -> Widgets.paragraph(line.text(), "math", "strong");
            case MATH -> Widgets.paragraph(line.text(), "math");
            case NOTE -> Widgets.paragraph(line.text(), "muted");
            case PASS, FAIL -> {
                boolean passed = line.kind() == Kind.PASS;
                HBox mark = new HBox(10, Widgets.fixed(passed ? "✓" : "✗", "mark", passed ? "mark-ok" : "mark-bad"),
                        Widgets.paragraph(line.text(), "math", "strong"));
                mark.setAlignment(Pos.CENTER_LEFT);
                yield mark;
            }
        };
    }

    /** x'in art arda kareleri; testin kullandığı satırlar (her k ve n) kalın yazılır. */
    private static Node chain(RabinReport report) {
        int n = report.f().degree();
        boolean polynomials = n <= CHAIN_POLYNOMIAL_MAX_N;
        Set<Integer> used = Stream.concat(report.gcdChecks().stream().map(RabinReport.GcdCheck::k), Stream.of(n))
                .collect(Collectors.toSet());
        GridPane table = new GridPane();
        table.getStyleClass().add("steps");
        table.setHgap(18);
        table.setVgap(6);
        List<String> heads = polynomials ? List.of("j", "x^(2^j)", "mod f", "hex") : List.of("j", "x^(2^j)", "mod f (hex)");
        for (int column = 0; column < heads.size(); column++) {
            table.add(Widgets.fixed(heads.get(column), "steps-head"), column, 0);
        }
        for (int j = 0; j <= n; j++) {
            Polynomial square = report.squares().get(j);
            List<Label> row = new ArrayList<>(List.of(Widgets.fixed(String.valueOf(j), "mono", "chain-index"),
                    Widgets.fixed(RabinText.squarePower(j), "math")));
            if (polynomials) {
                // Sarılmaz: tablo, dolayısıyla zincir, en uzun satır kadar genişler.
                row.add(Widgets.fixed(Notation.POLYNOMIAL.format(square, n), "math"));
            }
            row.add(Widgets.fixed(Notation.HEX.format(square, n), "mono", "muted"));
            if (used.contains(j)) {
                row.forEach(label -> label.getStyleClass().add("chain-key"));
            }
            table.addRow(j + 1, row.toArray(Node[]::new));
        }
        VBox heading = Widgets.section("Kare alma zinciri", RabinText.CHAIN_HINT);
        // En küçük genişlik zincire değil başlığına verilir: zincir hem bundan hem de hücreleri daralmayan tablodan dar olmaz.
        // Zincire verilseydi tablonun genişliğini ezerdi; sayfa yana kaymadığı için taşan sütun okunmazdı.
        heading.setMinWidth(CHAIN_MIN_WIDTH);
        VBox chain = new VBox(10, heading, table);
        chain.getStyleClass().add("chain");
        chain.setPrefWidth(420);
        return chain;
    }
}
