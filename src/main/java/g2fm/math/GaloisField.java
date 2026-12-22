package g2fm.math;

/**
 * GF(2^m) cismi. Elemanları, derecesi m sayısından küçük olan polinomlardır; işlemler mod f yapılır.
 *
 * <p>Nesne varsa cisim geçerlidir: f indirgenebilir olsaydı bazı elemanların tersi olmaz, yapı cisim sayılmazdı. Bu yüzden denetim
 * kurucudadır; elinde cisim olan hiçbir sınıf onu yeniden denetlemez.
 *
 * @param modulus indirgenemez polinom f(x)
 */
public record GaloisField(Polynomial modulus) {

    public GaloisField {
        if (!RabinReport.of(modulus).irreducible()) {
            throw new IllegalArgumentException("Cisim yalnızca indirgenemez polinomla kurulur");
        }
    }

    /** Cismin derecesi: f(x) polinomunun derecesi. */
    public int m() {
        return modulus.degree();
    }

    /** x'in bu cisimdeki değeri. m = 1 iken x cismin elemanı değildir, kalanı alınır; öteki cisimlerde x'in kendisidir. */
    public Polynomial x() {
        return Polynomial.X.mod(modulus);
    }

    /** Eleman sayısı: 2^m. */
    public long size() {
        return Polynomial.monomial(m()).bits();
    }

    /**
     * Elemanları değer sırasıyla üretir. Derecesi m sayısından küçük polinomların katsayıları, 0 ile 2^m − 1 arasındaki sayıların
     * ikilik yazımıyla birebir eşleşir; bu yüzden sıra numarası elemanın kendisidir.
     */
    public Polynomial elementAt(long index) {
        if (index < 0 || index >= size()) {
            throw new IllegalArgumentException("Böyle bir eleman yok: " + index);
        }
        return new Polynomial(index);
    }

    public boolean contains(Polynomial a) {
        return a.degree() < m();
    }

    /** Toplam. Derece büyümediği için indirgeme gerekmez. */
    public Polynomial add(Polynomial a, Polynomial b) {
        requireMembers(a, b);
        return a.plus(b);
    }

    public Polynomial multiply(Polynomial a, Polynomial b) {
        requireMembers(a, b);
        return a.timesMod(b, modulus);
    }

    private void requireMembers(Polynomial a, Polynomial b) {
        if (!contains(a) || !contains(b)) {
            throw new IllegalArgumentException("İşlenenler cismin elemanı olmalı");
        }
    }
}
