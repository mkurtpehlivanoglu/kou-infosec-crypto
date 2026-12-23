package g2fm.text;

import static org.junit.jupiter.api.Assertions.assertEquals;

import g2fm.math.GaloisField;
import g2fm.math.Matrix;
import g2fm.math.Polynomial;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ExamplesTest {

    private static GaloisField field(long modulus) {
        return new GaloisField(new Polynomial(modulus));
    }

    /** Açılıştaki metinler quizdeki örneklerdir. */
    @Test
    void openingExamples() {
        GaloisField field = field(0x13);

        assertEquals("x^3+x+1", Examples.a(field));
        assertEquals("x^2+1", Examples.b(field));
        assertEquals("2 3 1 1\n1 2 3 1\n1 1 2 3\n3 1 1 2", Examples.matrixA(field));
        assertEquals("0xD\n0x1\n0x5\n0x4", Examples.matrixB(field));
    }

    @Test
    void termsThatDoNotFitAreDropped() {
        assertEquals("x+1", Examples.a(field(0xB)));
        assertEquals("x^2+1", Examples.b(field(0xB)));
        assertEquals("1", Examples.b(field(0x7)));
        assertEquals("0 1 1 1\n1 0 1 1\n1 1 0 1\n1 1 1 0", Examples.matrixA(field(0x3)));
        assertEquals("0x1\n0x1\n0x1\n0x0", Examples.matrixB(field(0x3)));
    }

    /** Örnek not da düşürmez: "10" gibi ikilik sanılabilecek bir değer içermez. */
    @ParameterizedTest
    @ValueSource(longs = {0x2, 0x3, 0x7, 0xB, 0x13, 0x25, 0x11B, 0x4000000020000001L})
    void everyFieldCanReadThem(long modulus) throws InputException {
        GaloisField field = field(modulus);
        ElementParser elements = new ElementParser(field, Language.TURKISH);

        assertEquals(Optional.empty(), elements.parse(Examples.a(field)).note());
        assertEquals(Optional.empty(), elements.parse(Examples.b(field)).note());
        Matrix a = new MatrixParser("A", field, Language.TURKISH).parse(Examples.matrixA(field)).value();
        Parsed<Matrix> b = new MatrixParser("B", field, Language.TURKISH).parse(Examples.matrixB(field));
        assertEquals(Optional.empty(), b.note());
        MatrixParser.requireMultipliable(a, b.value(), Language.TURKISH);
    }
}
