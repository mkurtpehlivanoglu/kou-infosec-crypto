package g2fm.ui;

import g2fm.math.Polynomial;
import g2fm.text.Language;
import g2fm.text.MultiplicationText;
import g2fm.text.Notation;
import java.util.Optional;
import javafx.geometry.Pos;
import javafx.scene.AccessibleRole;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;

/** Bir elemanın bitlerini çizer; en soldaki bit en yüksek derecedir. */
final class Bits {

    /** Bundan çok bit kare olarak çizilmez: satır ekrana sığmaz, her kare de ayrı bir düğümdür. */
    static final int MAX_CELLS = 16;

    private Bits() {
    }

    /** Tablo ve adım kartındaki küçük kareler. */
    static Node of(Polynomial value, int m) {
        return draw(value, m, Optional.empty());
    }

    /** Çarpım sonucundaki büyük kareler; hangi katsayı oldukları balonda, verilen dilde yazar. */
    static Node large(Polynomial value, int m, Language language) {
        return draw(value, m, Optional.of(language));
    }

    /** @param tooltips büyük karelerin balon dili; boşsa kareler küçüktür ve balonsuzdur */
    private static Node draw(Polynomial value, int m, Optional<Language> tooltips) {
        if (m > MAX_CELLS) {
            return Widgets.fixed(Notation.BINARY.format(value, m), "mono");
        }
        HBox cells = new HBox(tooltips.isPresent() ? 4 : 3);
        cells.setAlignment(Pos.CENTER_LEFT);
        // Ekran okuyucu kareleri tek tek değil bir sayı olarak okur.
        cells.setAccessibleRole(AccessibleRole.TEXT);
        cells.setAccessibleText(Notation.BINARY.format(value, m));
        for (int i = m - 1; i >= 0; i--) {
            cells.getChildren().add(cell(i, value.hasTerm(i), tooltips));
        }
        return cells;
    }

    private static Label cell(int exponent, boolean on, Optional<Language> tooltips) {
        Label cell = new Label(on ? "1" : "0");
        cell.getStyleClass().addAll("bit", on ? "bit-on" : "bit-off");
        // Tabloda binlerce kare vardır; her birine balon kurmak kaydırmayı yarı yarıya yavaşlatırdı.
        tooltips.ifPresent(language -> {
            cell.getStyleClass().add("bit-large");
            cell.setTooltip(new Tooltip(MultiplicationText.coefficient(exponent, on, language)));
        });
        return cell;
    }
}
