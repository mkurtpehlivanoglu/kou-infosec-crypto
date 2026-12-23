package g2fm.text;

import g2fm.math.GaloisField;
import g2fm.math.Matrix;
import g2fm.math.Polynomial;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Bir matris okur (gereksinimler 4.2). Satırlar yeni satırla ya da {@code ;} ile, hücreler boşluk, virgül ya da sekmeyle ayrılır; her
 * hücre etkin cismin bir elemanıdır.
 *
 * <p>Denetimlerin sırası: önce satırlar, sonra boyut, sonra hücreler, en son satır uzunlukları. Boyut hücrelerden önce denetlenir
 * ki büyük bir yapıştırmada ilk hatalı hücre değil asıl sorun söylensin.
 */
public final class MatrixParser implements Parser<Matrix> {

    /** Satır ve sütun sınırı. İletiler ve testler sayıyı buradan alır. */
    public static final int MAX_SIZE = 16;

    private final String name;
    private final ElementParser elements;
    private final Language language;

    /**
     * @param name     iletide geçen ad, örneğin "A"
     * @param language iletilerin dili
     */
    public MatrixParser(String name, GaloisField field, Language language) {
        this.name = name;
        this.elements = new ElementParser(field, language);
        this.language = language;
    }

    /** Çarpılabilmek için A matrisinin sütun sayısı B matrisinin satır sayısına eşit olmalıdır. */
    public static void requireMultipliable(Matrix a, Matrix b, Language language) throws InputException {
        if (a.columnCount() != b.rowCount()) {
            throw new InputException(InputMessage.MATRIX_MISMATCH.in(language, MatrixText.size(a), MatrixText.size(b),
                    a.columnCount(), b.rowCount()));
        }
    }

    @Override
    public Parsed<Matrix> parse(String text) throws InputException {
        if (Blanks.normalize(text).isEmpty()) {
            throw error(InputMessage.MATRIX_EMPTY, name);
        }
        List<String> rows = rows(text);
        requireAtMostMax(rows.size(), InputMessage.MATRIX_TOO_MANY_ROWS);
        List<List<String>> cells = rows.stream().map(MatrixParser::cells).toList();
        requireAtMostMax(cells.stream().mapToInt(List::size).max().orElseThrow(), InputMessage.MATRIX_TOO_MANY_COLUMNS);

        List<List<Polynomial>> values = new ArrayList<>();
        Optional<String> noted = Optional.empty();
        for (int row = 0; row < cells.size(); row++) {
            List<Polynomial> rowValues = new ArrayList<>();
            for (int column = 0; column < cells.get(row).size(); column++) {
                String cell = cells.get(row).get(column);
                Parsed<Polynomial> parsed = read(cell, row, column);
                if (noted.isEmpty() && parsed.note().isPresent()) {
                    noted = Optional.of(cell);
                }
                rowValues.add(parsed.value());
            }
            values.add(rowValues);
        }
        requireEqualLengths(values);
        return new Parsed<>(new Matrix(values), noted.map(this::decimalNote));
    }

    /** Matris satırları. Boş metin satırı atlanır; {@code ;} ile ayrılmış boş satır ise yazım hatasıdır. */
    private List<String> rows(String text) throws InputException {
        List<String> rows = new ArrayList<>();
        for (String line : text.split("\\R", -1)) {
            String content = Blanks.normalizeExceptTabs(line);
            // Yalnızca sekmeden oluşan satır Excel'in boş satırıdır; atlanmaz ki hatası söylensin.
            if (content.isBlank() && !content.contains("\t")) {
                continue;
            }
            if (content.contains(";")) {
                rows.addAll(semicolonRows(content, rows.size()));
            } else {
                rows.add(content);
            }
        }
        return rows;
    }

    /** Tek metin satırına {@code ;} ile yazılmış satırlar. Excel {@code ;} koymaz; çevresindeki sekme boş hücre değil boşluktur. */
    private List<String> semicolonRows(String line, int rowsBefore) throws InputException {
        List<String> rows = new ArrayList<>(Arrays.stream(line.split(";", -1)).map(String::strip).toList());
        // Satır sonundaki tek ";" bir yazım alışkanlığıdır, boş bir satır değildir.
        if (rows.getLast().isEmpty()) {
            rows.removeLast();
        }
        int empty = rows.indexOf("");
        if (empty >= 0) {
            throw error(InputMessage.MATRIX_ROW_EMPTY, name, rowsBefore + empty + 1);
        }
        return rows;
    }

    /**
     * Bir satırın hücreleri. Virgül varsa yalnızca o, yoksa ve sekme varsa yalnızca o ayraçtır; böylece boş hücre fark edilir ve
     * {@code 1, 2 3} içindeki boşluk ikinci hücrenin hatası olur. + çevresindeki boşluk ayırmaz: hiçbir eleman + ile başlamadığı
     * için {@code x +1} yalnızca x + 1 olabilir.
     */
    private static List<String> cells(String row) {
        String[] parts;
        if (row.contains(",")) {
            parts = row.split(",", -1);
        } else if (row.contains("\t")) {
            parts = row.split("\t", -1);
        } else {
            parts = row.strip().split("(?<!\\+) (?!\\+)");
        }
        return Arrays.stream(parts).map(Blanks::normalize).toList();
    }

    private Parsed<Polynomial> read(String cell, int row, int column) throws InputException {
        if (cell.isEmpty()) {
            throw error(InputMessage.MATRIX_CELL, name, row + 1, column + 1, InputMessage.MATRIX_CELL_EMPTY.in(language));
        }
        try {
            return elements.parse(cell);
        } catch (InputException e) {
            throw error(InputMessage.MATRIX_CELL, name, row + 1, column + 1, e.getMessage());
        }
    }

    /** @param tooMany satır ya da sütun için ileti */
    private void requireAtMostMax(int count, InputMessage tooMany) throws InputException {
        if (count > MAX_SIZE) {
            throw error(tooMany, name, count, MAX_SIZE);
        }
    }

    private void requireEqualLengths(List<List<Polynomial>> rows) throws InputException {
        int first = rows.getFirst().size();
        for (int row = 1; row < rows.size(); row++) {
            if (rows.get(row).size() != first) {
                throw error(InputMessage.MATRIX_UNEQUAL_ROWS, name, first, row + 1, rows.get(row).size());
            }
        }
    }

    /** Her hücre için ayrı not yazılsaydı 16 × 16 matriste 256 not olurdu; ilk örnek yeter. */
    private String decimalNote(String cell) {
        return InputMessage.MATRIX_DECIMAL_NOTE.in(language, PolynomialParser.quote(cell), PolynomialParser.shorten(cell));
    }

    private InputException error(InputMessage message, Object... values) {
        return new InputException(message.in(language, values));
    }
}
