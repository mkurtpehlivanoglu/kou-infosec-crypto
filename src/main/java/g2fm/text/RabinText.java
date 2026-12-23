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
    public static List<Section> explain(RabinReport report, Language language) {
        int n = report.f().degree();
        if (n == 1) {
            return List.of(conclusion(RabinExplanation.DEGREE_ONE.in(language), language));
        }
        return List.of(primes(report, language), gcdChecks(report, language), finalCheck(report, language),
                conclusion(verdict(report, language), language));
    }

    /** {@code f(x) = x⁴ + x + 1} */
    public static String heading(RabinReport report) {
        return "f(x) = " + write(report.f(), report.f().degree());
    }

    /** Kararın tek sözcüğü. */
    public static String tag(RabinReport report, Language language) {
        return (report.irreducible() ? Caption.IRREDUCIBLE : Caption.REDUCIBLE).in(language);
    }

    /** {@code Çarpanları: x · (x + 1)⁴} */
    public static String factors(List<Factor> factors, Language language) {
        return RabinExplanation.FACTORS.in(language, factors.stream().map(RabinText::factor).collect(Collectors.joining(" · ")));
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

    private static Section primes(RabinReport report, Language language) {
        int n = report.f().degree();
        String primes = report.gcdChecks().stream().map(check -> String.valueOf(check.prime())).collect(Collectors.joining(", "));
        return new Section(RabinExplanation.STEP_1_TITLE.in(language), List.of(
                new Line(Kind.MATH, RabinExplanation.STEP_1_DIVISORS.in(language, n, primes)),
                new Line(Kind.NOTE, RabinExplanation.STEP_1_NOTE.in(language))));
    }

    private static Section gcdChecks(RabinReport report, Language language) {
        int n = report.f().degree();
        List<Line> lines = new ArrayList<>();
        for (GcdCheck check : report.gcdChecks()) {
            int k = check.k();
            lines.add(new Line(Kind.HEAD, "p = " + check.prime() + ", k = n/p = " + k));
            lines.add(new Line(Kind.MATH, squarePower(k) + " ≡ " + write(report.squares().get(k), n) + " (mod f)"));
            lines.add(new Line(Kind.MATH, "h = " + squarePower(k) + " − x ≡ " + write(check.difference(), n) + " (mod f)"));
            lines.add(mark(check.passed(), "gcd(f, h) = " + write(check.gcd(), n)));
            lines.add(new Line(Kind.NOTE, check.passed()
                    ? RabinExplanation.GCD_PASSED.in(language, k)
                    : RabinExplanation.GCD_FAILED.in(language, squarePower(k), k, n)));
        }
        return new Section(RabinExplanation.STEP_2_TITLE.in(language), lines);
    }

    private static Section finalCheck(RabinReport report, Language language) {
        int n = report.f().degree();
        String last = write(report.squares().getLast(), n);
        boolean passed = report.finalCheckPassed();
        return new Section(RabinExplanation.STEP_3_TITLE.in(language, squarePower(n)), List.of(
                new Line(Kind.MATH, squarePower(n) + " ≡ " + last + " (mod f)"),
                mark(passed, RabinExplanation.REMAINDER.in(language, last) + (passed ? "" : " ≠ x")),
                new Line(Kind.NOTE, passed
                        ? RabinExplanation.FINAL_PASSED.in(language, squarePower(n), n)
                        : RabinExplanation.FINAL_FAILED.in(language, squarePower(n), n))));
    }

    /** Dört sonuçtan biri. İkinci adım kaldıysa üçüncüye bakmaya gerek yoktur: küçük bir çarpan zaten bulunmuştur. */
    private static String verdict(RabinReport report, Language language) {
        int n = report.f().degree();
        Optional<GcdCheck> failed = report.gcdChecks().stream().filter(check -> !check.passed()).findFirst();
        if (failed.isPresent()) {
            return RabinExplanation.SMALL_FACTOR.in(language, failed.get().k());
        }
        return (report.finalCheckPassed() ? RabinExplanation.BOTH_PASSED : RabinExplanation.LARGE_FACTORS).in(language, n);
    }

    private static Section conclusion(String text, Language language) {
        return new Section(RabinExplanation.CONCLUSION_TITLE.in(language), List.of(new Line(Kind.NOTE, text)));
    }

    private static Line mark(boolean passed, String claim) {
        return new Line(passed ? Kind.PASS : Kind.FAIL, claim);
    }

    private static String write(Polynomial value, int n) {
        return Notation.POLYNOMIAL.format(value, n);
    }
}
