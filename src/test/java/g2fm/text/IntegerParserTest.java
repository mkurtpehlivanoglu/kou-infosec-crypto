package g2fm.text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class IntegerParserTest {

    private final IntegerParser parser = new IntegerParser("Üs", 62, Language.TURKISH);

    @ParameterizedTest
    @CsvSource(ignoreLeadingAndTrailingWhitespace = false, value = {"4,4", " 4 ,4", "0,0", "62,62", "007,7"})
    void readsNumberInRange(String input, long expected) throws InputException {
        assertEquals(expected, parser.parse(input).value());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "abc", "63", "4.5", "-3", "+4", "٤", "4 2", "99999999999999999999"})
    void everythingElseGetsSameMessage(String input) {
        assertEquals("Üs, 0 ile 62 arasında bir tam sayı olmalı.",
                assertThrows(InputException.class, () -> parser.parse(input)).getMessage());
    }

    /** Sınır olmasa 10 milyon karakterlik metin pencereyi saniyelerce dondururdu. */
    @Test
    void lengthLimitIsInclusive() throws InputException {
        int limit = PolynomialParser.MAX_LENGTH;

        assertEquals(7, parser.parse(" " + "0".repeat(limit - 1) + "7 ").value());
        assertEquals("Girdi çok uzun: " + (limit + 1) + " karakter var, en çok " + limit + " olabilir.",
                assertThrows(InputException.class, () -> parser.parse("0".repeat(limit) + "7")).getMessage());
    }

    @Test
    void wholeLongRangeIsSupported() throws InputException {
        IntegerParser exponent = new IntegerParser("Üs", Long.MAX_VALUE, Language.TURKISH);

        assertEquals(Long.MAX_VALUE, exponent.parse("9223372036854775807").value());
        assertEquals("Üs, 0 ile 9223372036854775807 arasında bir tam sayı olmalı.",
                assertThrows(InputException.class, () -> exponent.parse("9223372036854775808")).getMessage());
    }
}
