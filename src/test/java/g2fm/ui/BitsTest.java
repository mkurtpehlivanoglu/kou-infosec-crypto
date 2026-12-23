package g2fm.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import g2fm.math.Polynomial;
import g2fm.text.Language;
import java.util.List;
import java.util.stream.IntStream;
import javafx.scene.AccessibleRole;
import javafx.scene.Node;
import javafx.scene.control.Label;
import org.junit.jupiter.api.Test;

class BitsTest {

    private static final Polynomial VALUE = new Polynomial(0x13);

    @Test
    void smallFieldDrawsOneCellPerCoefficientFromHighestDegree() throws Exception {
        List<Label> cells = cells(8);

        assertEquals(List.of("0", "0", "0", "1", "0", "0", "1", "1"), cells.stream().map(Label::getText).toList());
        assertEquals(List.of(3, 6, 7), IntStream.range(0, 8).boxed()
                .filter(i -> cells.get(i).getStyleClass().contains("bit-on")).toList());
    }

    /** Tabloda her karenin balonu olsaydı kaydırma yarı yarıya yavaşlardı; balon yalnızca büyük karelerdedir. */
    @Test
    void onlyLargeCellsExplainTheirCoefficient() throws Exception {
        List<Label> large = Fx.all(Fx.call(() -> Bits.large(VALUE, 8, Language.TURKISH)), Label.class);

        assertEquals("x⁷ katsayısı: 0", large.getFirst().getTooltip().getText());
        assertEquals("x¹ katsayısı: 1", large.get(6).getTooltip().getText());
        assertTrue(cells(8).stream().allMatch(cell -> cell.getTooltip() == null));
    }

    @Test
    void cellsAreReplacedByGroupedTextAboveLimit() throws Exception {
        assertEquals(Bits.MAX_CELLS, cells(Bits.MAX_CELLS).size());

        List<Label> text = cells(Bits.MAX_CELLS + 1);

        assertEquals(1, text.size());
        assertEquals("0 0000 0000 0001 0011", text.getFirst().getText());
    }

    /** Ekran okuyucu 16 ayrı "0" ve "1" yerine tek bir ikilik sayı okur. */
    @Test
    void bitsAreSpokenAsOneNumber() throws Exception {
        Node bits = Fx.call(() -> Bits.of(VALUE, 8));

        assertEquals(AccessibleRole.TEXT, bits.getAccessibleRole());
        assertEquals("0001 0011", bits.getAccessibleText());
    }

    private static List<Label> cells(int m) throws Exception {
        Node bits = Fx.call(() -> Bits.of(VALUE, m));
        return Fx.all(bits, Label.class);
    }
}
