package g2fm.text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import g2fm.math.Factorization;
import g2fm.math.GaloisField;
import g2fm.math.LogTable;
import g2fm.math.Matrix;
import g2fm.math.Polynomial;
import g2fm.math.PowersOfX;
import g2fm.math.RabinReport;
import g2fm.text.RabinText.Section;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * gereksinimler.md 9: İngilizce iletiler birebir. Türkçe iletiler kendi testlerinde durur; burada aynı durumların İngilizcesi sınanır.
 * Her ileti gerçek ayrıştırıcıdan ve yazıcıdan geçer, böylece hangi ileti hangi durumda çıkar sorusu iki dilde de aynı kalır.
 */
class EnglishTextsTest {

    private static final Language EN = Language.ENGLISH;
    private static final GaloisField GF16 = new GaloisField(new Polynomial(0x13));
    private static final String EXAMPLES =
            "Enter a polynomial (x^3+x+1), a hexadecimal number (0xB), a binary number (0b1011), or a decimal number (11).";

    static Stream<Arguments> valueErrors() {
        return Stream.of(
                arguments("", "The input is empty. " + EXAMPLES),
                arguments("1 2", "\"1 2\" contains a space. Spaces are allowed only around the + sign."),
                arguments("f(x) = x^4 + x + 1", "\"f(x) = x^4 + x + 1\" could not be read: equals signs and brackets are not allowed. "
                        + "Enter only the value, for example, x^3+x+1 or 0xB."),
                arguments("0x-5", "\"0x-5\" contains a minus sign. Field elements cannot be negative; over GF(2), subtraction is "
                        + "written as +."),
                arguments("x^-1", "\"x^-1\" could not be read: an exponent cannot be negative. The exponent must be in the range "
                        + "0 to 62."),
                arguments("0xG1", "\"0xG1\" could not be read: the prefix 0x must be followed by at least one digit, and only "
                        + "0–9 and A–F may be used."),
                arguments("0x1+x", "\"0x1+x\" could not be read: a number written with 0x or 0b cannot be combined with +. "
                        + "Enter either a polynomial (x^3+x+1) or a single number (0xB)."),
                arguments("0b12", "\"0b12\" could not be read: the prefix 0b must be followed by at least one digit, and only "
                        + "0 and 1 may be used."),
                arguments("x++1", "\"x++1\" has a missing term. Each + sign must have a term on both sides."),
                arguments("2x", "\"2x\" is not a valid term. Terms must have the form 0, 1, x, or x^k."),
                arguments("5+3", "\"5\" cannot be a term of a polynomial: coefficients can only be 0 or 1. A decimal number "
                        + "cannot be combined with +; it must be written on its own."),
                arguments("x^63", "The exponent of \"x^63\" is too large. The exponent can be at most 62."),
                arguments("x+x^1", "The term \"x^1\" appears twice. Over GF(2), two equal terms cancel each other out; delete both "
                        + "or correct the mistyped exponent."),
                arguments("zz", "\"zz\" could not be read. " + EXAMPLES),
                arguments("00ab", "\"00ab\" could not be read. For hexadecimal, enter 0xAB."),
                arguments("9223372036854775808", "\"9223372036854775808\" is too large: its degree is 63, but the degree can be "
                        + "at most 62."),
                arguments("1".repeat(1200), "The input is too long: it has 1200 characters, but at most 1000 are allowed."));
    }

    /** E1–E14 (4.1). */
    @ParameterizedTest
    @MethodSource("valueErrors")
    void valueErrorsAreInEnglish(String input, String expected) {
        assertEquals(expected, assertThrows(InputException.class, () -> new PolynomialParser(EN).parse(input)).getMessage());
    }

    /** N notu da İngilizcedir; değer aynıdır. */
    @Test
    void decimalNoteIsInEnglish() throws InputException {
        assertEquals(new Parsed<>(new Polynomial(1011), Optional.of("\"1011\" was read as a decimal number. For binary, enter 0b1011.")),
                new PolynomialParser(EN).parse("1011"));
    }

    /** E12 ve E13. */
    @Test
    void elementAndModulusErrorsAreInEnglish() {
        assertEquals("x⁴ + x (0x12) is not an element of this field: its degree is 4, but the degree can be at most 3.",
                assertThrows(InputException.class, () -> new ElementParser(GF16, EN).parse("x^4+x")).getMessage());
        assertEquals("A constant polynomial cannot be used; f(x) must have degree at least 1.",
                assertThrows(InputException.class, () -> new ModulusParser(EN).parse("1")).getMessage());
        assertEquals("The exponent must be an integer in the range 0 to 15.",
                assertThrows(InputException.class, () -> new IntegerParser(InputMessage.EXPONENT.in(EN), 15, EN).parse("16"))
                        .getMessage());
    }

    static Stream<Arguments> matrixErrors() {
        return Stream.of(
                arguments("", "Matrix A is empty. Enter at least one row."),
                arguments("1 2;;3 4", "Row 2 of matrix A is empty."),
                arguments("1,,2", "Matrix A, row 1, column 2: no value."),
                arguments("1 2\n\n3 zz", "Matrix A, row 2, column 2: \"zz\" could not be read. " + EXAMPLES),
                arguments("1 x^4", "Matrix A, row 1, column 2: x⁴ (0x10) is not an element of this field: its degree is 4, but "
                        + "the degree can be at most 3."),
                arguments("1 2\n3", "Matrix A: the number of entries is 2 in row 1 but 1 in row 2; all rows must have the same "
                        + "length."),
                arguments("1\n".repeat(17), "Matrix A is too large: it has 17 rows, but at most 16 are allowed."),
                arguments("1 ".repeat(17), "Matrix A is too large: it has 17 columns, but at most 16 are allowed."));
    }

    /** 4.2 */
    @ParameterizedTest
    @MethodSource("matrixErrors")
    void matrixErrorsAreInEnglish(String input, String expected) {
        assertEquals(expected, assertThrows(InputException.class, () -> new MatrixParser("A", GF16, EN).parse(input)).getMessage());
    }

    @Test
    void matrixNotesAndMismatchAreInEnglish() throws InputException {
        assertEquals(Optional.of("Values such as \"10\" were read as decimal numbers. For binary, enter 0b10."),
                new MatrixParser("A", GF16, EN).parse("10 11").note());
        Matrix twoByThree = new MatrixParser("A", GF16, EN).parse("1 0 1\n0 1 0").value();
        Matrix twoByTwo = new MatrixParser("B", GF16, EN).parse("1 0\n0 1").value();
        assertEquals("Incompatible dimensions: A is 2 × 3, B is 2 × 2. The number of columns of A (3) must equal the number of "
                + "rows of B (2).",
                assertThrows(InputException.class, () -> MatrixParser.requireMultipliable(twoByThree, twoByTwo, EN)).getMessage());
    }

    /** 4.3 ve F5. */
    @Test
    void fieldMessagesAreInEnglish() {
        String reason = assertThrows(ReducibleException.class, () -> FieldFactory.create(new Polynomial(0x11), EN)).getMessage();
        assertEquals("x⁴ + 1 is reducible; it does not define a field.", reason);
        assertEquals("x⁴ + 1 is reducible; it does not define a field. The active field remains GF(2⁴).",
                FieldText.rejection(reason, GF16, EN));
        assertEquals("The field has not been constructed yet. Press \"Construct field\" or Enter.", FieldText.pending(EN));
    }

    /** F6–F9 */
    @Test
    void tableNotesAreInEnglish() {
        GaloisField nonPrimitive = new GaloisField(new Polynomial(0x1F));
        GaloisField large = new GaloisField(new Polynomial(0x4000000020000001L));
        GaloisField zeroX = new GaloisField(Polynomial.X);
        assertEquals("16 elements. The leftmost bit is the coefficient of the highest-degree term.", ElementsText.elements(GF16, EN));
        assertEquals("4,611,686,018,427,387,904 elements. The leftmost bit is the coefficient of the highest-degree term. "
                + "The Exponent column is shown only when m ≤ 16: exponents are read from a table that has one entry for each "
                + "element of the field.", ElementsText.elements(large, EN));
        assertEquals("The table holds 65,536 rows at a time.", ElementsText.window(65536, EN));
        assertEquals("Each row is the previous row multiplied by x; x⁴ ≡ x + 1 (mod f). Order 15: every nonzero element appears, "
                + "so x is a primitive element.", ElementsText.powers(GF16, new PowersOfX(GF16), EN));
        assertEquals("Each row is the previous row multiplied by x; x⁴ ≡ x³ + x² + x + 1 (mod f). Order 5: only 5 of the 15 "
                + "nonzero elements appear, so x is not a primitive element.",
                ElementsText.powers(nonPrimitive, new PowersOfX(nonPrimitive), EN));
        assertEquals("In this field, x ≡ 0 (mod f), so x is the zero element. The powers of zero never return to 1: x has no "
                + "multiplicative order and is not a primitive element.", ElementsText.powers(zeroX, new PowersOfX(zeroX), EN));
        assertEquals("not a power", ElementsText.exponent(new LogTable(nonPrimitive), new Polynomial(0x3), EN));
    }

    /** F10 */
    @Test
    void multiplicationTextsAreInEnglish() {
        GaloisField aes = new GaloisField(new Polynomial(0x11B));
        assertEquals("The first row is a, and each subsequent row is the previous row multiplied by x; when the degree reaches 8, "
                + "the row is reduced using x⁸ ≡ x⁴ + x³ + x + 1 (mod f). The rows where the bit of b is 1 are added with XOR.",
                MultiplicationText.explanation(aes, EN));
        assertEquals("The table has a single row: a is added if the bit of b is 1 and skipped if it is 0. No reduction is needed.",
                MultiplicationText.explanation(new GaloisField(new Polynomial(0b11)), EN));
        assertEquals("coefficient of x³: 1", MultiplicationText.coefficient(3, true, EN));
    }

    /** F12–F14 */
    @Test
    void matrixCellTextsAreInEnglish() {
        assertEquals("C₂₁ = row 2 · column 1", MatrixText.cellTitle(1, 0, EN));
        assertEquals("C₁,₁₁ = row 1 · column 11", MatrixText.cellTitle(0, 10, EN));
        assertEquals("Row 2, column 1: 0x4", MatrixText.spokenCell(1, 0, "0x4", EN));
    }

    /** M4: dört sonucun İngilizcesi, gereksinimlerdeki karşı örneklerle. */
    @Test
    void rabinVerdictsAreInEnglish() {
        assertEquals("A polynomial of degree 1 cannot be the product of two polynomials of lower degree: f is irreducible.",
                verdict(0x3));
        assertEquals("By Step 3, the degree of every irreducible factor divides n = 4, and no factor is repeated. By Step 2, "
                + "there is no such factor of degree less than n = 4. Together, they show that f is irreducible.", verdict(0x13));
        assertEquals("f has at least one irreducible factor whose degree divides k = 2: f is reducible.", verdict(0x11));
        // x⁵ + x⁴ + 1 = (x² + x + 1)(x³ + x + 1): ikinci adımı geçer, üçüncüde kalır (K16).
        assertEquals("By Step 2, f has no irreducible factor whose degree is less than n and divides n = 5; this alone does not mean that "
                + "f is irreducible. If f were irreducible, the condition in Step 3 would hold; it does not. Hence, f has "
                + "irreducible factors whose degree does not divide n = 5: f is reducible.", verdict(0x31));
    }

    @Test
    void rabinStepsAreInEnglish() {
        List<Section> sections = RabinText.explain(RabinReport.of(new Polynomial(0x31)), EN);

        assertEquals(List.of("Step 1: prime divisors of n", "Step 2: gcd condition for each p", "Step 3: is x³² ≡ x (mod f)?",
                "Conclusion"), sections.stream().map(Section::title).toList());
        assertEquals("n = deg f = 5, prime divisors: 5", sections.get(0).lines().get(0).text());
        assertEquals("No common factor: f has no irreducible factor whose degree divides k = 1.",
                sections.get(1).lines().getLast().text());
        assertEquals("remainder = x³ + x² + 1 ≠ x", sections.get(2).lines().get(1).text());
        assertEquals("f does not divide x³² − x: either an irreducible factor of f is repeated, or f has an irreducible factor "
                + "whose degree does not divide n = 5.", sections.get(2).lines().get(2).text());
        assertEquals("There is a common factor. x⁴ − x is the product of all irreducible polynomials whose degree divides k = 2. "
                + "Since gcd ≠ 1, f has at least one of them as a factor, and the degree of that factor is less than n = 4.",
                RabinText.explain(RabinReport.of(new Polynomial(0x11)), EN).get(1).lines().getLast().text());
        assertEquals("Factorization: x · (x + 1)⁴", RabinText.factors(Factorization.of(new Polynomial(0x22)), EN));
        assertEquals(List.of("irreducible", "reducible"),
                List.of(RabinText.tag(RabinReport.of(new Polynomial(0x13)), EN), RabinText.tag(RabinReport.of(new Polynomial(0x11)), EN)));
    }

    private static String verdict(long f) {
        return RabinText.explain(RabinReport.of(new Polynomial(f)), EN).getLast().lines().getFirst().text();
    }
}
