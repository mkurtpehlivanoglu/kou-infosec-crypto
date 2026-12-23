package g2fm.text;

/**
 * Rabin testinin cümleleri (gereksinimler M4). Cümleler yalnızca kanıtlananı söyler; derecesinden söz edilen çarpan her zaman
 * indirgenemez çarpandır. n ve k yerine değerleri yazılır. Cümleleri {@link RabinText} seçer ve yerleştirir.
 */
public enum RabinExplanation implements Bilingual {

    /** Testin kendisi; ekranın başında durur. */
    CRITERION("n. dereceden f, GF(2) üzerinde ancak ve ancak şu iki koşul sağlanırsa indirgenemezdir: n'nin her p asal böleni için "
            + "gcd(f, x^(2^(n/p)) − x) = 1 ve x^(2^n) ≡ x (mod f).",
            "A polynomial f of degree n is irreducible over GF(2) if and only if both of the following conditions hold: "
                    + "gcd(f, x^(2^(n/p)) − x) = 1 for every prime divisor p of n, and x^(2^n) ≡ x (mod f)."),
    /** Kare alma zincirinin okunuşu. */
    CHAIN_HINT("İlk satır x, sonraki her satır bir öncekinin karesi, mod f. Üs çok büyük olsa da yalnızca n kez kare alınır. Testte "
            + "kullanılan satırlar kalın.",
            "The first row is x, and each subsequent row is the square of the previous one, mod f. Although the exponent grows "
                    + "very large, only n squarings are needed. The rows used in the test are shown in bold."),
    /** {@code %1$s}: çarpanlar, {@code x · (x + 1)⁴}. */
    FACTORS("Çarpanları: %1$s",
            "Factorization: %1$s"),

    STEP_1_TITLE("Adım 1: n'nin asal bölenleri",
            "Step 1: prime divisors of n"),
    /** {@code %1$s}: n, {@code %2$s}: asal bölenler. */
    STEP_1_DIVISORS("n = deg f = %1$s, asal bölenleri: %2$s",
            "n = deg f = %1$s, prime divisors: %2$s"),
    STEP_1_NOTE("Her p için k = n/p alınır. İkinci adım, f polinomunun, derecesi bu k değerlerinden birini bölen indirgenemez bir "
            + "çarpanı olup olmadığına bakar. Derecesi n değerini bölmeyen indirgenemez çarpanları (örneğin beşinci dereceden bir "
            + "polinomun ikinci dereceden çarpanını) üçüncü adım yakalar.",
            "For each p, let k = n/p. Step 2 checks whether f has an irreducible factor whose degree divides one of these values "
                    + "of k. Irreducible factors whose degree does not divide n (for example, a factor of degree 2 of a polynomial "
                    + "of degree 5) are detected in Step 3."),

    STEP_2_TITLE("Adım 2: her p için gcd koşulu",
            "Step 2: gcd condition for each p"),
    /** {@code %1$s}: k. */
    GCD_PASSED("Ortak çarpan yok: f polinomunun, derecesi k = %1$s değerini bölen indirgenemez bir çarpanı yok.",
            "No common factor: f has no irreducible factor whose degree divides k = %1$s."),
    /** {@code %1$s}: x^(2^k), {@code %2$s}: k, {@code %3$s}: n. */
    GCD_FAILED("Ortak çarpan var. %1$s − x, derecesi k = %2$s değerini bölen bütün indirgenemez polinomların çarpımıdır. gcd ≠ 1 olduğu "
            + "için f bunlardan en az birini çarpan olarak içerir; o çarpanın derecesi n = %3$s değerinden küçüktür.",
            "There is a common factor. %1$s − x is the product of all irreducible polynomials whose degree divides k = %2$s. "
                    + "Since gcd ≠ 1, f has at least one of them as a factor, and the degree of that factor is less than n = %3$s."),

    /** {@code %1$s}: x^(2^n). */
    STEP_3_TITLE("Adım 3: %1$s ≡ x (mod f) mi?",
            "Step 3: is %1$s ≡ x (mod f)?"),
    /** {@code %1$s}: x^(2^n) mod f. */
    REMAINDER("kalan = %1$s",
            "remainder = %1$s"),
    /** {@code %1$s}: x^(2^n), {@code %2$s}: n. */
    FINAL_PASSED("f, %1$s − x polinomunu bölüyor: bütün indirgenemez çarpanlarının derecesi n = %2$s değerini bölüyor ve hiçbiri tekrar "
            + "etmiyor.",
            "f divides %1$s − x: the degree of every irreducible factor of f divides n = %2$s, and no factor is repeated."),
    FINAL_FAILED("f, %1$s − x polinomunu bölmüyor: ya indirgenemez bir çarpanı tekrar ediyor ya da derecesi n = %2$s değerini bölmeyen "
            + "indirgenemez bir çarpanı var.",
            "f does not divide %1$s − x: either an irreducible factor of f is repeated, or f has an irreducible factor whose degree "
                    + "does not divide n = %2$s."),

    CONCLUSION_TITLE("Sonuç",
            "Conclusion"),
    DEGREE_ONE("Birinci dereceden bir polinom, daha küçük dereceli iki polinomun çarpımı olamaz: f indirgenemez.",
            "A polynomial of degree 1 cannot be the product of two polynomials of lower degree: f is irreducible."),
    /** İkinci adım kaldı; {@code %1$s}: kalan ilk k. */
    SMALL_FACTOR("f polinomunun, derecesi k = %1$s değerini bölen en az bir indirgenemez çarpanı var: f indirgenebilir.",
            "f has at least one irreducible factor whose degree divides k = %1$s: f is reducible."),
    /** İki denetim de geçti; {@code %1$s}: n. */
    BOTH_PASSED("Üçüncü adıma göre her indirgenemez çarpanın derecesi n = %1$s değerini böler ve çarpanlar tekrar etmez. İkinci adıma "
            + "göre derecesi n = %1$s değerinden küçük olan böyle bir çarpan yok. İkisi birlikte: f indirgenemez.",
            "By Step 3, the degree of every irreducible factor divides n = %1$s, and no factor is repeated. By Step 2, there is no "
                    + "such factor of degree less than n = %1$s. Together, they show that f is irreducible."),
    /** İkinci geçti, üçüncü kaldı; {@code %1$s}: n. */
    LARGE_FACTORS("İkinci adıma göre derecesi n = %1$s değerini bölen küçük bir indirgenemez çarpan yok; bu tek başına f indirgenemez "
            + "demek değildir. f indirgenemez olsaydı üçüncü adım sağlanırdı; sağlanmadı. Demek ki f polinomunun, derecesi n = %1$s "
            + "değerini bölmeyen indirgenemez çarpanları var: f indirgenebilir.",
            "By Step 2, f has no irreducible factor whose degree is less than n and divides n = %1$s; this alone does not mean that f is "
                    + "irreducible. If f were irreducible, the condition in Step 3 would hold; it does not. Hence, f has irreducible "
                    + "factors whose degree does not divide n = %1$s: f is reducible.");

    private final String turkish;
    private final String english;

    RabinExplanation(String turkish, String english) {
        this.turkish = turkish;
        this.english = english;
    }

    @Override
    public String turkish() {
        return turkish;
    }

    @Override
    public String english() {
        return english;
    }
}
