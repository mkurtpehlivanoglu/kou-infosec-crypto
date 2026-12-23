package g2fm.text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import g2fm.math.Factorization;
import g2fm.math.Polynomial;
import g2fm.math.RabinReport;
import g2fm.text.RabinText.Kind;
import g2fm.text.RabinText.Line;
import g2fm.text.RabinText.Section;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Gereksinimler M4: açıklama yalnızca kanıtlananı söyler. */
class RabinTextTest {

    /** Tek terimli tek indirgenemez x polinomudur; parantezsiz de yanlış okunmaz. */
    @Test
    void factorsAreWrittenAsProduct() {
        assertEquals("Çarpanları: (x² + x + 1) · (x³ + x + 1)", factors(0x31));
        assertEquals("Çarpanları: (x + 1)⁴", factors(0x11));
        assertEquals("Çarpanları: x · (x + 1)⁴", factors(0x22));
        assertEquals("Çarpanları: x¹² · (x + 1)", factors(0x3000));
    }

    /** Birinci derecede adım yoktur; tek cümle yeter. */
    @ParameterizedTest
    @ValueSource(longs = {0x2, 0x3})
    void firstDegreeNeedsNoSteps(long f) {
        assertEquals(List.of(new Section("Sonuç", List.of(new Line(Kind.NOTE,
                "Birinci dereceden bir polinom, daha küçük dereceli iki polinomun çarpımı olamaz: f indirgenemez.")))),
                explain(f));
    }

    @Test
    void bothChecksPass() {
        List<Section> sections = explain(0x13);

        assertEquals(List.of("Adım 1: n'nin asal bölenleri", "Adım 2: her p için gcd koşulu", "Adım 3: x¹⁶ ≡ x (mod f) mi?", "Sonuç"),
                sections.stream().map(Section::title).toList());
        assertEquals(List.of(
                new Line(Kind.MATH, "n = deg f = 4, asal bölenleri: 2"),
                new Line(Kind.NOTE, "Her p için k = n/p alınır. İkinci adım, f polinomunun, derecesi bu k değerlerinden birini bölen "
                        + "indirgenemez bir çarpanı olup olmadığına bakar. Derecesi n değerini bölmeyen indirgenemez çarpanları (örneğin "
                        + "beşinci dereceden bir polinomun ikinci dereceden çarpanını) üçüncü adım yakalar.")),
                sections.get(0).lines());
        assertEquals(List.of(
                new Line(Kind.HEAD, "p = 2, k = n/p = 2"),
                new Line(Kind.MATH, "x⁴ ≡ x + 1 (mod f)"),
                new Line(Kind.MATH, "h = x⁴ − x ≡ 1 (mod f)"),
                new Line(Kind.PASS, "gcd(f, h) = 1"),
                new Line(Kind.NOTE, "Ortak çarpan yok: f polinomunun, derecesi k = 2 değerini bölen indirgenemez bir çarpanı yok.")),
                sections.get(1).lines());
        assertEquals(List.of(
                new Line(Kind.MATH, "x¹⁶ ≡ x (mod f)"),
                new Line(Kind.PASS, "kalan = x"),
                new Line(Kind.NOTE, "f, x¹⁶ − x polinomunu bölüyor: bütün indirgenemez çarpanlarının derecesi n = 4 değerini bölüyor "
                        + "ve hiçbiri tekrar etmiyor.")),
                sections.get(2).lines());
        assertEquals("Üçüncü adıma göre her indirgenemez çarpanın derecesi n = 4 değerini böler ve çarpanlar tekrar etmez. İkinci adıma "
                + "göre derecesi n = 4 değerinden küçük olan böyle bir çarpan yok. İkisi birlikte: f indirgenemez.", conclusion(sections));
    }

    /** x⁴ + 1 = (x + 1)⁴: x + 1 ortak çarpandır. */
    @Test
    void secondStepFails() {
        List<Section> sections = explain(0x11);

        assertEquals(List.of(
                new Line(Kind.HEAD, "p = 2, k = n/p = 2"),
                new Line(Kind.MATH, "x⁴ ≡ 1 (mod f)"),
                new Line(Kind.MATH, "h = x⁴ − x ≡ x + 1 (mod f)"),
                new Line(Kind.FAIL, "gcd(f, h) = x + 1"),
                new Line(Kind.NOTE, "Ortak çarpan var. x⁴ − x, derecesi k = 2 değerini bölen bütün indirgenemez polinomların "
                        + "çarpımıdır. gcd ≠ 1 olduğu için f bunlardan en az birini çarpan olarak içerir; o çarpanın derecesi "
                        + "n = 4 değerinden küçüktür.")),
                sections.get(1).lines());
        assertEquals("f polinomunun, derecesi k = 2 değerini bölen en az bir indirgenemez çarpanı var: f indirgenebilir.", conclusion(sections));
    }

    /** x⁵ + x⁴ + 1 = (x² + x + 1)(x³ + x + 1): çarpanların derecesi 5 değerini bölmez; yalnızca üçüncü adım yakalar (K16). */
    @Test
    void onlyThirdStepFails() {
        List<Section> sections = explain(0x31);

        assertEquals(List.of(Kind.HEAD, Kind.MATH, Kind.MATH, Kind.PASS, Kind.NOTE), kinds(sections.get(1)));
        assertEquals(List.of(
                new Line(Kind.MATH, "x³² ≡ x³ + x² + 1 (mod f)"),
                new Line(Kind.FAIL, "kalan = x³ + x² + 1 ≠ x"),
                new Line(Kind.NOTE, "f, x³² − x polinomunu bölmüyor: ya indirgenemez bir çarpanı tekrar ediyor ya da derecesi n = 5 "
                        + "değerini bölmeyen indirgenemez bir çarpanı var.")),
                sections.get(2).lines());
        assertEquals("İkinci adıma göre derecesi n = 5 değerini bölen küçük bir indirgenemez çarpan yok; bu tek başına f indirgenemez demek değildir. "
                + "f indirgenemez olsaydı üçüncü adım sağlanırdı; sağlanmadı. Demek ki f polinomunun, derecesi n = 5 değerini bölmeyen "
                + "indirgenemez çarpanları var: f indirgenebilir.", conclusion(sections));
    }

    /** Birden çok k kaldıysa sonuç ilkini söyler. x⁶ + x⁵ + x⁴ + x³ + x² + x = x(x + 1)(x² + x + 1)²: p = 2 ve p = 3 kalır. */
    @Test
    void firstFailingKIsNamed() {
        List<Section> sections = explain(0x7E);

        assertEquals(List.of(Kind.FAIL, Kind.FAIL), sections.get(1).lines().stream().map(Line::kind)
                .filter(kind -> kind == Kind.PASS || kind == Kind.FAIL).toList());
        assertEquals("f polinomunun, derecesi k = 3 değerini bölen en az bir indirgenemez çarpanı var: f indirgenebilir.", conclusion(sections));
    }

    @Test
    void severalPrimesHaveTheirOwnBlocks() {
        assertEquals(List.of("p = 2, k = n/p = 3", "p = 3, k = n/p = 2"), explain(0x43).get(1).lines().stream()
                .filter(line -> line.kind() == Kind.HEAD).map(Line::text).toList());
        assertEquals(new Line(Kind.MATH, "n = deg f = 6, asal bölenleri: 2, 3"), explain(0x43).getFirst().lines().getFirst());
    }

    /** Derece 8'e kadar her polinomda ✓ ve ✗ işaretleri raporun denetimleriyle, sonuç da kararıyla aynıdır. */
    @Test
    void marksAgreeWithReport() {
        for (long bits = 0x2; bits < 0x200; bits++) {
            RabinReport report = RabinReport.of(new Polynomial(bits));
            List<Section> sections = RabinText.explain(report, Language.TURKISH);
            String verdict = report.irreducible() ? "f indirgenemez." : "f indirgenebilir.";

            assertEquals(true, conclusion(sections).endsWith(verdict), Long.toHexString(bits));
            if (report.f().degree() > 1) {
                List<Boolean> expected = Stream.concat(report.gcdChecks().stream().map(RabinReport.GcdCheck::passed),
                        Stream.of(report.finalCheckPassed())).toList();
                List<Boolean> marks = sections.stream().flatMap(section -> section.lines().stream())
                        .filter(line -> line.kind() == Kind.PASS || line.kind() == Kind.FAIL)
                        .map(line -> line.kind() == Kind.PASS).toList();
                assertEquals(expected, marks, Long.toHexString(bits));
            }
        }
    }

    /**
     * Derece 10'a kadar her polinomda geçen adımların cümleleri, deneme bölmesiyle bulunan çarpanlara uyar. Cümle "indirgenemez"
     * demiyorsa bütün çarpanlar için doğru olmalıdır; x⁴ + x ve 0x405 bu sözcük olmadan yanlış çıkar.
     */
    @Test
    void sentencesOfPassedStepsAreTrue() {
        for (long bits = 0x4; bits < 0x800; bits++) {
            RabinReport report = RabinReport.of(new Polynomial(bits));
            List<Polynomial> all = divisors(report.f());
            List<Polynomial> irreducible = all.stream().filter(a -> divisors(a).size() == 1).toList();
            List<Section> sections = RabinText.explain(report, Language.TURKISH);
            List<String> notes = sections.get(1).lines().stream().filter(line -> line.kind() == Kind.NOTE).map(Line::text).toList();
            for (int i = 0; i < notes.size(); i++) {
                RabinReport.GcdCheck check = report.gcdChecks().get(i);
                if (check.passed()) {
                    List<Polynomial> named = notes.get(i).contains("indirgenemez") ? irreducible : all;
                    assertEquals(List.of(), named.stream().filter(a -> check.k() % a.degree() == 0).toList(), report.f() + notes.get(i));
                }
            }
            if (report.finalCheckPassed()) {
                String note = sections.get(2).lines().getLast().text();
                List<Polynomial> named = note.contains("indirgenemez") ? irreducible : all;
                assertEquals(List.of(), named.stream().filter(a -> report.f().degree() % a.degree() != 0).toList(), report.f() + note);
            }
        }
    }

    /** Derecesi en az 1 olan bütün bölenler, polinomun kendisi de. */
    private static List<Polynomial> divisors(Polynomial f) {
        return LongStream.range(2, 2L << f.degree()).mapToObj(Polynomial::new).filter(a -> f.mod(a).isZero()).toList();
    }

    @Test
    void headingAndTagNameTheResult() {
        RabinReport irreducible = RabinReport.of(new Polynomial(0x13));
        RabinReport reducible = RabinReport.of(new Polynomial(0x31));

        assertEquals("f(x) = x⁴ + x + 1", RabinText.heading(irreducible));
        assertEquals(List.of("indirgenemez", "indirgenebilir"), List.of(RabinText.tag(irreducible, Language.TURKISH), RabinText.tag(reducible, Language.TURKISH)));
    }

    @Test
    void squarePowersDoubleTheExponent() {
        assertEquals(List.of("x", "x²", "x⁴", "x³²", "x²¹⁴⁷⁴⁸³⁶⁴⁸"), Stream.of(0, 1, 2, 5, 31).map(RabinText::squarePower).toList());
    }

    /** 1L << 64 yeniden 1 olur; denetlenmeseydi x^(2^64) sessizce x¹ yazılırdı. */
    @ParameterizedTest
    @ValueSource(ints = {-1, Polynomial.MAX_DEGREE + 1, 64})
    void squarePowerOutsideChainIsRejected(int j) {
        assertThrows(IllegalArgumentException.class, () -> RabinText.squarePower(j));
    }

    /** Açıklama bir kez kurulur; elinde listeyi tutan biri sonradan değiştiremez. */
    @Test
    void sectionKeepsItsOwnLines() {
        List<Line> lines = new ArrayList<>(List.of(new Line(Kind.NOTE, "bir")));
        Section section = new Section("Sonuç", lines);
        lines.clear();

        assertEquals(List.of(new Line(Kind.NOTE, "bir")), section.lines());
    }

    private static List<Section> explain(long f) {
        return RabinText.explain(RabinReport.of(new Polynomial(f)), Language.TURKISH);
    }

    private static String conclusion(List<Section> sections) {
        Section last = sections.getLast();
        assertEquals("Sonuç", last.title());
        return last.lines().getFirst().text();
    }

    private static List<Kind> kinds(Section section) {
        return section.lines().stream().map(Line::kind).toList();
    }

    private static String factors(long f) {
        return RabinText.factors(Factorization.of(new Polynomial(f)), Language.TURKISH);
    }
}
