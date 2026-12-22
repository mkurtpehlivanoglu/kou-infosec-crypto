package g2fm.math;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Bir polinomun indirgenemez çarpanları. Cisim kurmak için gerekmez; indirgenebilir bir polinomun neden öyle olduğunu gösterir.
 *
 * <p>{@link RabinReport} ile aynı olguya dayanır: x^(2^k) − x, derecesi k sayısını bölen bütün indirgenemez polinomların
 * çarpımıdır. k = 1'den başlayıp bulunan çarpanlar f'den silinirse, f ile bunun ortak böleninde yalnızca derecesi tam k olan
 * çarpanlar kalır.
 */
public final class Factorization {

    /** @param multiplicity çarpanın kaç kez geçtiği, en az 1 */
    public record Factor(Polynomial polynomial, int multiplicity) {
    }

    private Factorization() {
    }

    /**
     * Çarpanlar, {@code bits} değerine göre küçükten büyüğe.
     *
     * @throws IllegalArgumentException f sabitse
     */
    public static List<Factor> of(Polynomial f) {
        if (f.degree() < 1) {
            throw new IllegalArgumentException("Sabit polinomun çarpanı yoktur");
        }
        List<Factor> factors = new ArrayList<>();
        Polynomial rest = f;
        Polynomial power = Polynomial.X;
        for (int k = 1; 2 * k <= rest.degree(); k++) {
            power = power.timesMod(power, rest);
            // GF(2) üzerinde çıkarma da toplamadır.
            Polynomial product = rest.gcd(power.plus(Polynomial.X));
            for (Polynomial factor : split(product, k)) {
                int multiplicity = 0;
                while (rest.mod(factor).isZero()) {
                    rest = rest.dividedBy(factor);
                    multiplicity++;
                }
                factors.add(new Factor(factor, multiplicity));
            }
            power = power.mod(rest);
        }
        // Kalanın derecesi k ve daha küçük çarpanı yoktur; iki çarpana derecesi yetmediği için kendisi indirgenemezdir.
        if (rest.degree() > 0) {
            factors.add(new Factor(rest, 1));
        }
        factors.sort(Comparator.comparingLong(factor -> factor.polynomial().bits()));
        return List.copyOf(factors);
    }

    /**
     * Hepsi k. dereceden olan farklı indirgenemezlerin çarpımını çarpanlarına böler.
     *
     * <p>Bir r polinomunun izi r + r² + r⁴ + … (k terim), k. dereceden her çarpanın altında 0 ya da 1'dir. İzin 0 olduğu çarpanlar
     * gcd içinde toplanır, ötekiler bölümde kalır.
     *
     * <p>x, x³, …, x^(2k−1) kuvvetlerinden biri her zaman böler. Hepsinin izi iki farklı çarpanda eşit olsaydı, Newton
     * özdeşliklerinden o iki çarpanın çarpımında yalnızca çift üsler kalırdı; böyle bir polinom tam karedir, oysa çarpanlar farklıdır.
     */
    private static List<Polynomial> split(Polynomial product, int k) {
        if (product.degree() <= k) {
            return product.degree() == k ? List.of(product) : List.of();
        }
        for (int j = 1; j < 2 * k; j += 2) {
            Polynomial part = product.gcd(trace(Polynomial.monomial(j), k, product));
            if (part.degree() > 0 && part.degree() < product.degree()) {
                List<Polynomial> factors = new ArrayList<>(split(part, k));
                factors.addAll(split(product.dividedBy(part), k));
                return factors;
            }
        }
        throw new IllegalArgumentException("Polinom " + k + ". dereceden farklı çarpanların çarpımı değil");
    }

    /** r + r² + r⁴ + … + r^(2^(k−1)) (mod modulus) */
    private static Polynomial trace(Polynomial r, int k, Polynomial modulus) {
        Polynomial sum = Polynomial.ZERO;
        Polynomial power = r;
        for (int i = 0; i < k; i++) {
            sum = sum.plus(power);
            power = power.timesMod(power, modulus);
        }
        return sum;
    }
}
