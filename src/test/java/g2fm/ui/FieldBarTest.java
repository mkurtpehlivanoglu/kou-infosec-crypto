package g2fm.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import g2fm.math.GaloisField;
import g2fm.math.Polynomial;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class FieldBarTest {

    private static final GaloisField INITIAL = new GaloisField(new Polynomial(0x13));
    private static final String UNCHANGED = " Etkin cisim değişmedi: GF(2⁴).";
    private static final String PENDING = "Henüz kurulmadı. \"Cismi kur\" düğmesine ya da Enter tuşuna bas.";

    private final List<GaloisField> accepted = new ArrayList<>();
    private final List<Polynomial> explained = new ArrayList<>();
    private FieldBar bar;

    @Test
    void showsInitialFieldWithoutAnnouncingIt() throws Exception {
        onBar(() -> {
            assertEquals(List.of("GF(2⁴)", "f(x) = x⁴ + x + 1"), texts().subList(0, 2));
            assertEquals(List.of("x^4+x+1"), Fx.all(bar, TextField.class).stream().map(TextField::getText).toList());
            assertEquals("", message());
            assertEquals(List.of(), accepted);
        });
    }

    /** m ayrıca sorulmaz; polinomun derecesidir (F1). */
    @Test
    void acceptedFieldIsShownAndAnnouncedOnce() throws Exception {
        onBar(() -> {
            submit("0x11B");

            assertEquals(List.of(new GaloisField(new Polynomial(0x11B))), accepted);
            assertEquals(List.of("GF(2⁸)", "f(x) = x⁸ + x⁴ + x³ + x + 1"), texts().subList(0, 2));
            assertEquals("", message());
        });
    }

    @Test
    void noteAppearsWhenFieldIsAccepted() throws Exception {
        onBar(() -> {
            submit("11");

            assertEquals(new Polynomial(0xB), accepted.getFirst().modulus());
            assertEquals("\"11\" onluk sayı olarak okundu. İkilik için 0b11 yaz.", message());
        });
    }

    /** Yeniden dağıtılsaydı ekranlar baştan kurulur, tablo ilk satıra dönerdi (F3). */
    @Test
    void sameFieldIsNotAnnouncedAgain() throws Exception {
        onBar(() -> {
            submit("0x13");
            assertEquals(List.of(), accepted, "açılıştaki cisim");

            submit("0b1011");
            submit("11");
            assertEquals(List.of(new GaloisField(new Polynomial(0xB))), accepted);
            assertEquals("\"11\" onluk sayı olarak okundu. İkilik için 0b11 yaz.", message());
        });
    }

    @Test
    void reduciblePolynomialIsRejectedWithLinkToExplanation() throws Exception {
        onBar(() -> {
            submit("x^4+1");

            assertEquals(List.of(), accepted);
            assertEquals("GF(2⁴)", texts().getFirst());
            assertEquals("x⁴ + 1 indirgenebilir; cisim kurmaz." + UNCHANGED, message());

            link().fire();
            assertEquals(List.of(new Polynomial(0x11)), explained);
        });
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            x^63  | "x^63" üssü çok büyük. Üs en çok 62 olabilir.
            1     | Sabit polinom kullanılamaz; f(x) en az birinci dereceden olmalı.
            x^4+1 | x⁴ + 1 indirgenebilir; cisim kurmaz.
            """)
    void rejectionMarksBoxAndNamesActiveField(String f, String reason) throws Exception {
        onBar(() -> {
            submit(f);

            assertEquals(reason + UNCHANGED, message());
            assertTrue(marked());
            assertEquals(List.of(), accepted);
        });
    }

    @Test
    void linkIsOfferedOnlyForReduciblePolynomial() throws Exception {
        onBar(() -> {
            submit("x^4+1");
            assertTrue(link().isVisible());

            submit("1");
            assertFalse(link().isVisible());
        });
    }

    @Test
    void enterSubmits() throws Exception {
        onBar(() -> {
            input().setText("0xB");
            Fx.layout(bar, 980, 260);

            Fx.press(input(), KeyCode.ENTER);

            assertEquals(1, accepted.size());
        });
    }

    /** Hesap canlı olduğu için kullanıcı cismin de yazarken değiştiğini sanabilir (F5). */
    @Test
    void unsubmittedChangeIsPointedOut() throws Exception {
        onBar(() -> {
            input().setText("x^4+x^3+1");
            assertEquals(PENDING, message());

            input().setText("0x13");
            assertEquals("", message(), "farklı yazılmış ama aynı polinom");
        });
    }

    /** Yarım yazılmış metin hata sayılmaz; hata yalnızca onaylanınca söylenir. */
    @ParameterizedTest
    @ValueSource(strings = {"x^", ""})
    void unreadableTextIsPendingUntilSubmitted(String f) throws Exception {
        onBar(() -> {
            input().setText(f);

            assertEquals(PENDING, message());
            assertFalse(marked());
        });
    }

    @Test
    void rejectionIsReplacedWhenBoxChangesAgain() throws Exception {
        onBar(() -> {
            submit("x^4+1");
            assertFalse(texts().contains(PENDING));

            input().setText("x^4+x");

            assertEquals(PENDING, message());
            assertFalse(marked());
            assertFalse(link().isVisible());
        });
    }

    private void onBar(Runnable check) throws Exception {
        Fx.call(() -> {
            bar = new FieldBar(INITIAL, accepted::add, explained::add, Fx.turkish());
            check.run();
            return null;
        });
    }

    private void submit(String f) {
        input().setText(f);
        Fx.all(bar, Button.class).getFirst().fire();
    }

    private TextField input() {
        return Fx.all(bar, TextField.class).getFirst();
    }

    private Hyperlink link() {
        return Fx.all(bar, Hyperlink.class).getFirst();
    }

    private boolean marked() {
        return input().getStyleClass().contains("input-error");
    }

    private List<String> texts() {
        Fx.layout(bar, 980, 260);
        return Fx.visibleTexts(bar);
    }

    /** Düğmeden sonra, bağlantıdan önce gelen ortak satır; görünmüyorsa boş. */
    private String message() {
        List<String> texts = texts();
        int next = texts.indexOf("Cismi kur") + 1;
        return next < texts.size() ? texts.get(next) : "";
    }
}
