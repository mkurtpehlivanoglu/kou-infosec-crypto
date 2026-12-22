package g2fm.math;

import java.util.ArrayList;
import java.util.List;

/**
 * Rabin indirgenemezlik testi ve ara değerleri. Test yalnızca burada yazılıdır; cisim kurulurken de test açıklanırken de bu kullanılır.
 *
 * <p>Dayandığı olgu: x^(2^k) − x polinomu, derecesi k sayısını bölen bütün indirgenemez polinomların çarpımıdır. Derecesi n olan
 * f, ancak ve ancak şu iki koşulla indirgenemezdir:
 * <ol>
 *   <li>n sayısının her p asal böleni için, k = n/p olmak üzere, gcd(f, x^(2^k) − x) = 1. Yani f polinomunun derecesi k sayısını
 *       bölen indirgenemez çarpanı yoktur.</li>
 *   <li>x^(2^n) ≡ x (mod f). Yani her indirgenemez çarpanın derecesi n sayısını böler ve hiçbir çarpan tekrar etmez.</li>
 * </ol>
 *
 * <p>Kayıt (record) değildir: kaydın kurucusu herkese açık olur, x⁴ + 1 için "indirgenemez" diyen bir rapor elle kurulabilirdi.
 */
public final class RabinReport {

    private final Polynomial f;
    private final List<Polynomial> squares;
    private final List<GcdCheck> gcdChecks;

    private RabinReport(Polynomial f, List<Polynomial> squares, List<GcdCheck> gcdChecks) {
        this.f = f;
        this.squares = List.copyOf(squares);
        this.gcdChecks = List.copyOf(gcdChecks);
    }

    /**
     * Birinci koşulun tek bir asal bölen için denetimi.
     *
     * @param prime      n sayısının asal böleni p
     * @param k          n / p
     * @param difference x^(2^k) − x (mod f)
     * @param gcd        f ile farkın en büyük ortak böleni
     */
    public record GcdCheck(int prime, int k, Polynomial difference, Polynomial gcd) {

        public boolean passed() {
            return gcd.equals(Polynomial.ONE);
        }
    }

    /** @throws IllegalArgumentException f sabitse */
    public static RabinReport of(Polynomial f) {
        int n = f.degree();
        if (n < 1) {
            throw new IllegalArgumentException("Sabit polinom sınanamaz");
        }
        List<Polynomial> squares = squares(f);
        List<GcdCheck> gcdChecks = PrimeFactors.of(n).stream()
                .map(prime -> gcdCheck(f, squares, prime.intValue()))
                .toList();
        return new RabinReport(f, squares, gcdChecks);
    }

    /** Sınanan polinom. */
    public Polynomial f() {
        return f;
    }

    /** Kare alma zinciri: j. eleman x^(2^j) mod f, j = 0 … n. */
    public List<Polynomial> squares() {
        return squares;
    }

    /** Birinci koşulun denetimleri, her asal bölen için bir tane. */
    public List<GcdCheck> gcdChecks() {
        return gcdChecks;
    }

    /** İkinci koşul: x^(2^n) ≡ x (mod f). */
    public boolean finalCheckPassed() {
        return squares.getLast().equals(squares.getFirst());
    }

    public boolean irreducible() {
        return finalCheckPassed() && gcdChecks.stream().allMatch(GcdCheck::passed);
    }

    /** Üs 2^n kadar büyük olsa da her kare alma üssü ikiye katladığı için n adım yeter. */
    private static List<Polynomial> squares(Polynomial f) {
        List<Polynomial> squares = new ArrayList<>();
        // f birinci derecedense x henüz indirgenmemiştir.
        Polynomial power = Polynomial.X.mod(f);
        squares.add(power);
        for (int j = 1; j <= f.degree(); j++) {
            power = power.timesMod(power, f);
            squares.add(power);
        }
        return squares;
    }

    private static GcdCheck gcdCheck(Polynomial f, List<Polynomial> squares, int prime) {
        int k = f.degree() / prime;
        // GF(2) üzerinde çıkarma da toplamadır.
        Polynomial difference = squares.get(k).plus(squares.getFirst());
        return new GcdCheck(prime, k, difference, f.gcd(difference));
    }
}
