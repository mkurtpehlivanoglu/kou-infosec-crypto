package g2fm.text;

import g2fm.math.Matrix;
import g2fm.math.MatrixProduct.Term;
import g2fm.math.Polynomial;
import java.util.List;

/** Matris ekranının yazıları. Satır ve sütun kodda 0 tabanlıdır; ekranda 1'den başlar. */
public final class MatrixText {

    /** Ekranın başındaki yönerge. */
    public static final String HINT = "Satırları alt alta yaz ya da ; ile ayır; elemanların arasına boşluk ya da virgül koy. "
            + "Toplama XOR, çarpma mod f yapılır.";

    private MatrixText() {
    }

    /** {@code 2 × 3}: satır sayısı ve sütun sayısı. */
    public static String size(Matrix matrix) {
        return matrix.rowCount() + " × " + matrix.columnCount();
    }

    /** Matris kutusuna yazılacak biçim: hücreler boşlukla, satırlar yeni satırla ayrılır. */
    public static String typed(Matrix matrix, int m) {
        StringBuilder text = new StringBuilder();
        for (int row = 0; row < matrix.rowCount(); row++) {
            for (int column = 0; column < matrix.columnCount(); column++) {
                text.append(column > 0 ? " " : row > 0 ? "\n" : "").append(Notation.HEX.format(matrix.at(row, column), m));
            }
        }
        return text.toString();
    }

    /** {@code C = A × B (4 × 1)} */
    public static String resultTitle(Matrix result) {
        return "C = A × B (" + size(result) + ")";
    }

    /** {@code C₂₁ = 2. satır · 1. sütun} */
    public static String cellTitle(int row, int column) {
        return cell(row, column) + " = " + (row + 1) + ". satır · " + (column + 1) + ". sütun";
    }

    /** Ekran okuyucunun söylediği: {@code 2. satır, 1. sütun: 0x4}. */
    public static String spokenCell(int row, int column, String value) {
        return (row + 1) + ". satır, " + (column + 1) + ". sütun: " + value;
    }

    /** Hücrenin k. teriminin adı: {@code A₂₃·B₃₁}. */
    public static String termName(int row, int k, int column) {
        return "A" + Digits.index(row + 1, k + 1) + "·B" + Digits.index(k + 1, column + 1);
    }

    /** {@code 0x2 · 0xD} */
    public static String factors(Term term, int m) {
        return Notation.HEX.format(term.left(), m) + " · " + Notation.HEX.format(term.right(), m);
    }

    /**
     * Terim çarpımlarının toplamı: {@code 0x9 ⊕ 0x3}. Toplama XOR'dur; ⊕ bunu sıradan toplamadan ayırır.
     *
     * @param termsPerLine bu kadar terimden sonra alt satıra geçilir
     */
    public static String sum(List<Term> terms, int m, int termsPerLine) {
        StringBuilder text = new StringBuilder();
        for (int k = 0; k < terms.size(); k++) {
            if (k > 0) {
                text.append(k % termsPerLine == 0 ? " ⊕\n" : " ⊕ ");
            }
            text.append(Notation.HEX.format(terms.get(k).product(), m));
        }
        return text.toString();
    }

    /** Büyük cisimde kartın altına yazılan tek polinom: {@code C₂₁ = x³ + 1}. */
    public static String cellPolynomial(int row, int column, Polynomial value, int m) {
        return cell(row, column) + " = " + Notation.POLYNOMIAL.format(value, m);
    }

    private static String cell(int row, int column) {
        return "C" + Digits.index(row + 1, column + 1);
    }
}
