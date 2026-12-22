package g2fm.ui;

import g2fm.math.Polynomial;
import g2fm.text.Digits;
import g2fm.text.Notation;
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

    /** @param large çarpım sonucundaki büyük kareler için; hangi katsayı oldukları balonda yazar */
    static Node of(Polynomial value, int m, boolean large) {
        if (m > MAX_CELLS) {
            return Widgets.fixed(Notation.BINARY.format(value, m), "mono");
        }
        HBox cells = new HBox(large ? 4 : 3);
        cells.setAlignment(Pos.CENTER_LEFT);
        // Ekran okuyucu kareleri tek tek değil bir sayı olarak okur.
        cells.setAccessibleRole(AccessibleRole.TEXT);
        cells.setAccessibleText(Notation.BINARY.format(value, m));
        for (int i = m - 1; i >= 0; i--) {
            cells.getChildren().add(cell(i, value.hasTerm(i), large));
        }
        return cells;
    }

    private static Label cell(int exponent, boolean on, boolean large) {
        String digit = on ? "1" : "0";
        Label cell = new Label(digit);
        cell.getStyleClass().addAll("bit", on ? "bit-on" : "bit-off");
        if (large) {
            cell.getStyleClass().add("bit-large");
            // Tabloda binlerce kare vardır; her birine balon kurmak kaydırmayı yarı yarıya yavaşlatırdı.
            cell.setTooltip(new Tooltip("x" + Digits.superscript(exponent) + " katsayısı: " + digit));
        }
        return cell;
    }
}
