package g2fm.text;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;
import java.util.stream.Collectors;
import java.util.stream.LongStream;
import java.util.stream.Stream;

/**
 * Kutuların örnek girdileri. Cismin derecesi küçükse örneklerin sığmayan büyük terimleri atılır; böylece ekranlar hiçbir cisimde
 * hatayla açılmaz.
 */
public final class Examples {

    private static final long A = 0xB;
    private static final long B = 0x5;
    /** A MixColumns matrisidir: AES'te her sütun bununla çarpılır. */
    private static final long[][] MATRIX_A = {{2, 3, 1, 1}, {1, 2, 3, 1}, {1, 1, 2, 3}, {3, 1, 1, 2}};
    private static final long[][] MATRIX_B = {{0xD}, {0x1}, {0x5}, {0x4}};

    private Examples() {
    }

    public static String a(GaloisField field) {
        return Notation.typed(fitted(field, A));
    }

    public static String b(GaloisField field) {
        return Notation.typed(fitted(field, B));
    }

    public static String matrixA(GaloisField field) {
        return matrix(field, MATRIX_A, Notation.DECIMAL);
    }

    public static String matrixB(GaloisField field) {
        return matrix(field, MATRIX_B, Notation.HEX);
    }

    private static String matrix(GaloisField field, long[][] rows, Notation notation) {
        return Stream.of(rows)
                .map(row -> LongStream.of(row).mapToObj(bits -> notation.format(fitted(field, bits), field.m()))
                        .collect(Collectors.joining(" ")))
                .collect(Collectors.joining("\n"));
    }

    /** Derecesi m ve üstünde olan terimleri atar: x^m ile bölümden kalan. */
    private static Polynomial fitted(GaloisField field, long bits) {
        return new Polynomial(bits).mod(Polynomial.monomial(field.m()));
    }
}
