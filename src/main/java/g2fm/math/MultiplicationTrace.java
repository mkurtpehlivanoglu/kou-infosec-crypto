package g2fm.math;

import java.util.ArrayList;
import java.util.List;

/**
 * Kaydır-ve-topla yönteminin adımları.
 *
 * <p>Çarpımın kendisi buradan okunmaz; onu her yerde {@link GaloisField#multiply} verir. Burada aynı yol bir kez daha, ara
 * değerleri saklanarak yürünür. Son ara toplamın çarpıma eşit olduğu testlidir.
 */
public final class MultiplicationTrace {

    /**
     * @param index      adımın sırası i
     * @param bit        b polinomunda x^i terimi var mı; varsa kaydırılan değer toplama eklenir
     * @param shifted    a · x^i mod f
     * @param partialSum bu adımdan sonraki toplam
     */
    public record Step(int index, boolean bit, Polynomial shifted, Polynomial partialSum) {
    }

    private MultiplicationTrace() {
    }

    /**
     * b polinomunun her katsayısı için bir adım, toplam m adım.
     *
     * @throws IllegalArgumentException a ya da b cismin elemanı değilse
     */
    public static List<Step> steps(GaloisField field, Polynomial a, Polynomial b) {
        if (!field.contains(b)) {
            throw new IllegalArgumentException("İkinci çarpan cismin elemanı olmalı");
        }
        Polynomial x = field.x();
        List<Step> steps = new ArrayList<>();
        Polynomial shifted = a;
        Polynomial sum = Polynomial.ZERO;
        for (int i = 0; i < field.m(); i++) {
            boolean bit = b.hasTerm(i);
            if (bit) {
                sum = field.add(sum, shifted);
            }
            steps.add(new Step(i, bit, shifted, sum));
            shifted = field.multiply(shifted, x);
        }
        return List.copyOf(steps);
    }
}
