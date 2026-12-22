package g2fm.math;

import java.util.Arrays;
import java.util.OptionalInt;

/**
 * Her elemanın x tabanındaki üssü: x^e = a eşitliğindeki e.
 *
 * <p>Tek bir elemanın üssünü bulmak ayrık logaritma problemidir; kuvvetleri tek tek denemekten hızlı yöntemleri vardır (bebek
 * adımı-dev adımı, Pohlig–Hellman). Burada bütün elemanların üssü istendiğinden hiçbirine gerek yoktur: x'in kuvvetleri bir kez
 * sırayla yürünür, her adımda bir üs yazılır.
 */
public final class LogTable {

    /** Tablo 2^m sayı tutar; bundan büyük cisimde kurulmaz. */
    public static final int MAX_M = 16;

    private static final int NONE = -1;

    private final GaloisField field;
    /** Elemanın bitleri dizideki yeridir. */
    private final int[] exponents;

    public LogTable(GaloisField field) {
        if (field.m() > MAX_M) {
            throw new IllegalArgumentException("Üs tablosu en çok m = " + MAX_M + " için kurulur: " + field.m());
        }
        this.field = field;
        this.exponents = new int[Math.toIntExact(field.size())];
        Arrays.fill(exponents, NONE);
        Polynomial x = field.x();
        Polynomial power = Polynomial.ONE;
        // Kuvvetler 1 değerine dönünce ya da f(x) = x için sıfıra düşünce durulur.
        for (int e = 0; !power.isZero() && exponents[indexOf(power)] == NONE; e++) {
            exponents[indexOf(power)] = e;
            power = field.multiply(power, x);
        }
    }

    /** Eleman sıfırsa ya da x'in kuvveti değilse boş. */
    public OptionalInt exponentOf(Polynomial element) {
        if (!field.contains(element)) {
            throw new IllegalArgumentException("Eleman cismin içinde olmalı");
        }
        int exponent = exponents[indexOf(element)];
        return exponent == NONE ? OptionalInt.empty() : OptionalInt.of(exponent);
    }

    private static int indexOf(Polynomial element) {
        return (int) element.bits();
    }
}
