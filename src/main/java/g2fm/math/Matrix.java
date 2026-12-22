package g2fm.math;

import java.util.List;

/**
 * Polinomlardan oluşan, değişmez, dikdörtgen tablo.
 *
 * <p>Hangi cisme ait olduğunu bilmez; elemanların cisimde olup olmadığını çarpma denetler.
 *
 * @param rows satırlar, yukarıdan aşağıya
 */
public record Matrix(List<List<Polynomial>> rows) {

    public Matrix {
        // Yalnızca dış liste kopyalansaydı satırlar dışarıdan değiştirilebilirdi.
        rows = rows.stream().map(List::copyOf).toList();
        if (rows.isEmpty() || rows.getFirst().isEmpty()) {
            throw new IllegalArgumentException("Matrisin en az bir elemanı olmalı");
        }
        int width = rows.getFirst().size();
        if (rows.stream().anyMatch(row -> row.size() != width)) {
            throw new IllegalArgumentException("Bütün satırlar eşit uzunlukta olmalı");
        }
    }

    public int rowCount() {
        return rows.size();
    }

    public int columnCount() {
        return rows.getFirst().size();
    }

    /** Satır ve sütun 0'dan başlar. */
    public Polynomial at(int row, int column) {
        return rows.get(row).get(column);
    }
}
