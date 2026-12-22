package g2fm.text;

import g2fm.math.Factorization.Factor;
import g2fm.math.Polynomial;
import g2fm.math.RabinReport;
import g2fm.math.RabinReport.GcdCheck;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Rabin testinin adım adım açıklaması (gereksinimler M4). Yalnızca kanıtlananı söyler: ikinci adımın geçmesi tek başına f
 * indirgenemez demek değildir. Derecesinden söz edilen çarpan her zaman indirgenemez çarpandır; indirgenebilir çarpanlar için cümleler
 * yanlış olurdu.
 */
public final class RabinText {

    /** Testin kendisi; ekranın başında durur. */
    public static final String CRITERION = "n. dereceden f, GF(2) üzerinde ancak ve ancak şu iki koşul sağlanırsa indirgenemezdir: "
            + "n'nin her p asal böleni için gcd(f, x^(2^(n/p)) − x) = 1 ve x^(2^n) ≡ x (mod f).";

    /** Kare alma zincirinin okunuşu. */
    public static final String CHAIN_HINT = "İlk satır x, sonraki her satır bir öncekinin karesi, mod f. Üs çok büyük olsa da "
            + "yalnızca n kez kare alınır. Testte kullanılan satırlar kalın.";

    /** Satırın ekrandaki rolü. */
    public enum Kind {
        /** Bölüm içinde alt başlık; ardından gelen satırlar bir sonraki alt başlığa kadar ona aittir. */
        HEAD,
        /** Bir eşitlik. */
        MATH,
        /** Düz açıklama. */
        NOTE,
        /** Sağlanan koşul. */
        PASS,
        /** Sağlanmayan koşul. */
        FAIL
    }

    public record Line(Kind kind, String text) {
    }

    public record Section(String title, List<Line> lines) {

        public Section {
            lines = List.copyOf(lines);
        }
    }

    private RabinText() {
    }

    /** Bölümler sırayla: üç adım ve sonuç. Birinci derecede yalnızca sonuç vardır. */
    public static List<Section> explain(RabinReport report) {
        int n = report.f().degree();
        if (n == 1) {
            return List.of(conclusion(
                    "Birinci dereceden bir polinom, daha küçük dereceli iki polinomun çarpımı olamaz: f indirgenemez."));
        }
        return List.of(primes(report), gcdChecks(report), finalCheck(report), conclusion(verdict(report)));
    }

    /** {@code f(x) = x⁴ + x + 1} */
    public static String heading(RabinReport report) {
        return "f(x) = " + write(report.f(), report.f().degree());
    }

    /** Kararın tek sözcüğü. */
    public static String tag(RabinReport report) {
        return report.irreducible() ? "indirgenemez" : "indirgenebilir";
    }

    /** {@code Çarpanları: x · (x + 1)⁴} */
    public static String factors(List<Factor> factors) {
        return "Çarpanları: " + factors.stream().map(RabinText::factor).collect(Collectors.joining(" · "));
    }

    /**
     * x^(2^j) yazımı: x, x², x⁴, x⁸ …
     *
     * @throws IllegalArgumentException j, 0 ile en büyük derece arasında değilse; 2^j daha büyük j için long türüne sığmaz
     */
    public static String squarePower(int j) {
        if (j < 0 || j > Polynomial.MAX_DEGREE) {
            throw new IllegalArgumentException("Kare alma sayısı 0 ile " + Polynomial.MAX_DEGREE + " arasında olmalı: " + j);
        }
        return j == 0 ? "x" : "x" + Digits.superscript(1L << j);
    }

    private static String factor(Factor factor) {
        Polynomial polynomial = factor.polynomial();
        String text = write(polynomial, polynomial.degree());
        String base = polynomial.equals(Polynomial.X) ? text : "(" + text + ")";
        return factor.multiplicity() == 1 ? base : base + Digits.superscript(factor.multiplicity());
    }

    private static Section primes(RabinReport report) {
        int n = report.f().degree();
        String primes = report.gcdChecks().stream().map(check -> String.valueOf(check.prime())).collect(Collectors.joining(", "));
        return new Section("Adım 1: n'nin asal bölenleri", List.of(
                new Line(Kind.MATH, "n = deg f = " + n + ", asal bölenleri: " + primes),
                new Line(Kind.NOTE, "Her p için k = n/p alınır. İkinci adım, f polinomunun, derecesi bu k değerlerinden birini bölen "
                        + "indirgenemez bir çarpanı olup olmadığına bakar. Derecesi n değerini bölmeyen indirgenemez çarpanları (örneğin "
                        + "beşinci dereceden bir polinomun ikinci dereceden çarpanını) üçüncü adım yakalar.")));
    }

    private static Section gcdChecks(RabinReport report) {
        int n = report.f().degree();
        List<Line> lines = new ArrayList<>();
        for (GcdCheck check : report.gcdChecks()) {
            int k = check.k();
            lines.add(new Line(Kind.HEAD, "p = " + check.prime() + ", k = n/p = " + k));
            lines.add(new Line(Kind.MATH, squarePower(k) + " ≡ " + write(report.squares().get(k), n) + " (mod f)"));
            lines.add(new Line(Kind.MATH, "h = " + squarePower(k) + " − x ≡ " + write(check.difference(), n) + " (mod f)"));
            lines.add(mark(check.passed(), "gcd(f, h) = " + write(check.gcd(), n)));
            lines.add(new Line(Kind.NOTE, check.passed()
                    ? "Ortak çarpan yok: f polinomunun, derecesi k = " + k + " değerini bölen indirgenemez bir çarpanı yok."
                    : "Ortak çarpan var. " + squarePower(k) + " − x, derecesi k = " + k + " değerini bölen bütün indirgenemez "
                            + "polinomların çarpımıdır. gcd ≠ 1 olduğu için f bunlardan en az birini çarpan olarak içerir; o çarpanın "
                            + "derecesi n = " + n + " değerinden küçüktür."));
        }
        return new Section("Adım 2: her p için gcd koşulu", lines);
    }

    private static Section finalCheck(RabinReport report) {
        int n = report.f().degree();
        String last = write(report.squares().getLast(), n);
        boolean passed = report.finalCheckPassed();
        return new Section("Adım 3: " + squarePower(n) + " ≡ x (mod f) mi?", List.of(
                new Line(Kind.MATH, squarePower(n) + " ≡ " + last + " (mod f)"),
                mark(passed, "kalan = " + last + (passed ? "" : " ≠ x")),
                new Line(Kind.NOTE, passed
                        ? "f, " + squarePower(n) + " − x polinomunu bölüyor: bütün indirgenemez çarpanlarının derecesi n = " + n
                                + " değerini bölüyor ve hiçbiri tekrar etmiyor."
                        : "f, " + squarePower(n) + " − x polinomunu bölmüyor: ya indirgenemez bir çarpanı tekrar ediyor ya da derecesi n = " + n
                                + " değerini bölmeyen indirgenemez bir çarpanı var.")));
    }

    /** Dört sonuçtan biri. İkinci adım kaldıysa üçüncüye bakmaya gerek yoktur: küçük bir çarpan zaten bulunmuştur. */
    private static String verdict(RabinReport report) {
        int n = report.f().degree();
        Optional<GcdCheck> failed = report.gcdChecks().stream().filter(check -> !check.passed()).findFirst();
        if (failed.isPresent()) {
            return "f polinomunun, derecesi k = " + failed.get().k() + " değerini bölen en az bir indirgenemez çarpanı var: f indirgenebilir.";
        }
        if (report.finalCheckPassed()) {
            return "Üçüncü adıma göre her indirgenemez çarpanın derecesi n = " + n + " değerini böler ve çarpanlar tekrar etmez. "
                    + "İkinci adıma göre derecesi n = " + n + " değerinden küçük olan böyle bir çarpan yok. İkisi birlikte: "
                    + "f indirgenemez.";
        }
        return "İkinci adıma göre derecesi n = " + n + " değerini bölen küçük bir indirgenemez çarpan yok; bu tek başına f "
                + "indirgenemez demek değildir. f indirgenemez olsaydı üçüncü adım sağlanırdı; sağlanmadı. Demek ki f polinomunun, derecesi n = " + n
                + " değerini bölmeyen indirgenemez çarpanları var: f indirgenebilir.";
    }

    private static Section conclusion(String text) {
        return new Section("Sonuç", List.of(new Line(Kind.NOTE, text)));
    }

    private static Line mark(boolean passed, String claim) {
        return new Line(passed ? Kind.PASS : Kind.FAIL, claim);
    }

    private static String write(Polynomial value, int n) {
        return Notation.POLYNOMIAL.format(value, n);
    }
}
