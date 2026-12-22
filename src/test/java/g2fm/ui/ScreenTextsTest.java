package g2fm.ui;

import java.util.stream.Collectors;
import javafx.scene.Node;
import javafx.scene.control.ToggleButton;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Açılıştaki her yazı, göründüğü sırayla ve birebir. Öteki testler belirli metinleri arar; burada yanlış yazılmış ya da yerleri
 * karışmış bir başlık da yakalanır. Sayılar elle hesaplanabilir: f(x) = x⁴ + x + 1.
 */
class ScreenTextsTest {

    @Test
    void header() throws Exception {
        assertEquals("GF(2⁴) | f(x) = x⁴ + x + 1 | İndirgenemez polinom f(x) | x^4+x+1 | Cismi kur | Elemanlar | "
                + "Çarpım | Matris çarpımı | İndirgenemezlik (Rabin)", Fx.call(() -> written(open(0).getTop())));
    }

    @Test
    void elements() throws Exception {
        assertEquals("""
                Elemanlar, değer sırasıyla | 16 eleman. Bitlerde en soldaki basamak en yüksek derecenin katsayısıdır.
                Hex | Onluk | Bitler | Üs | Polinom
                0x0 | 0 | 0 | 0 | 0 | 0 | — | 0
                0x1 | 1 | 0 | 0 | 0 | 1 | x⁰ | 1
                0x2 | 2 | 0 | 0 | 1 | 0 | x¹ | x
                0x3 | 3 | 0 | 0 | 1 | 1 | x⁴ | x + 1
                0x4 | 4 | 0 | 1 | 0 | 0 | x² | x²
                0x5 | 5 | 0 | 1 | 0 | 1 | x⁸ | x² + 1
                0x6 | 6 | 0 | 1 | 1 | 0 | x⁵ | x² + x
                0x7 | 7 | 0 | 1 | 1 | 1 | x¹⁰ | x² + x + 1
                0x8 | 8 | 1 | 0 | 0 | 0 | x³ | x³
                0x9 | 9 | 1 | 0 | 0 | 1 | x¹⁴ | x³ + 1
                0xA | 10 | 1 | 0 | 1 | 0 | x⁹ | x³ + x
                0xB | 11 | 1 | 0 | 1 | 1 | x⁷ | x³ + x + 1
                0xC | 12 | 1 | 1 | 0 | 0 | x⁶ | x³ + x²
                0xD | 13 | 1 | 1 | 0 | 1 | x¹³ | x³ + x² + 1
                0xE | 14 | 1 | 1 | 1 | 0 | x¹¹ | x³ + x² + x
                0xF | 15 | 1 | 1 | 1 | 1 | x¹² | x³ + x² + x + 1
                x'in kuvvetleri | Satırdan satıra x ile çarpılır; x⁴ ≡ x + 1 (mod f). Mertebe 15: sıfır dışındaki her eleman çıkar, \
                x primitiftir.
                Kuvvet | Hex | Polinom
                x⁰ | 0x1 | 1
                x¹ | 0x2 | x
                x² | 0x4 | x²
                x³ | 0x8 | x³
                x⁴ | 0x3 | x + 1
                x⁵ | 0x6 | x² + x
                x⁶ | 0xC | x³ + x²
                x⁷ | 0xB | x³ + x + 1
                x⁸ | 0x5 | x² + 1
                x⁹ | 0xA | x³ + x
                x¹⁰ | 0x7 | x² + x + 1
                x¹¹ | 0xE | x³ + x² + x
                x¹² | 0xF | x³ + x² + x + 1
                x¹³ | 0xD | x³ + x² + 1
                x¹⁴ | 0x9 | x³ + 1
                x¹⁵ | 0x1 | 1""", screen(0));
    }

    @Test
    void multiplication() throws Exception {
        assertEquals("""
                İki elemanın çarpımı | Elemanı polinom (x^3+x+1), onaltılık yani hex (0xB), ikilik (0b1011) ya da onluk (11) olarak yaz.
                a | x^3+x+1 | x³ + x + 1   (0xB) | × | b | x^2+1 | x² + 1   (0x5)
                (x³ + x + 1) · (x² + 1) ≡ 1 (mod f) | Kopyala
                a | 1 | 0 | 1 | 1 | 0xB | = 11 | x³ + x + 1
                b | 0 | 1 | 0 | 1 | 0x5 | = 5 | x² + 1
                a · b | 0 | 0 | 0 | 1 | 0x1 | = 1 | 1
                Kaydır ve topla adımları | İlk satır a, sonraki her satır öncekinin x katıdır; derece 4 olunca x⁴ ≡ x + 1 (mod f) kuralıyla \
                indirgenir. b'nin biti 1 olan satırlar XOR ile toplanır.
                i | b'nin xⁱ katsayısı | a · xⁱ mod f | ara toplam
                0 | 1 | x³ + x + 1 | eklenir | x³ + x + 1
                1 | 0 | x² + 1 | atlanır | x³ + x + 1
                2 | 1 | x³ + x | eklenir | 1
                3 | 0 | x² + x + 1 | atlanır | 1""", screen(1));
    }

    /** Sonuç hücresinde polinom hex yazımının altında görünür, ama düğüm ağacında ondan önce gelir. */
    @Test
    void matrix() throws Exception {
        assertEquals("""
                İki matrisin çarpımı | Satırları alt alta yaz ya da ; ile ayır; elemanların arasına boşluk ya da virgül koy. \
                Toplama XOR, çarpma mod f yapılır.
                A matrisi | 2 3 1 1⏎1 2 3 1⏎1 1 2 3⏎3 1 1 2
                B matrisi | 0xD⏎0x1⏎0x5⏎0x4
                C = A × B (4 × 1) | Kopyala
                x³ + x + 1 | 0xB
                x² | 0x4
                x³ + x | 0xA
                x³ | 0x8
                Seçili hücrenin adımları
                C₁₁ = 1. satır · 1. sütun
                A₁₁·B₁₁ | 0x2 · 0xD | = | 0x9 | 1 | 0 | 0 | 1 | x³ + 1
                A₁₂·B₂₁ | 0x3 · 0x1 | = | 0x3 | 0 | 0 | 1 | 1 | x + 1
                A₁₃·B₃₁ | 0x1 · 0x5 | = | 0x5 | 0 | 1 | 0 | 1 | x² + 1
                A₁₄·B₄₁ | 0x1 · 0x4 | = | 0x4 | 0 | 1 | 0 | 0 | x²
                ⊕ toplam | 0x9 ⊕ 0x3 ⊕ 0x5 ⊕ 0x4 | = | 0xB | 1 | 0 | 1 | 1 | x³ + x + 1""", screen(2));
    }

    @Test
    void rabin() throws Exception {
        assertEquals("""
                Rabin indirgenemezlik testi | n. dereceden f, GF(2) üzerinde ancak ve ancak şu iki koşul sağlanırsa indirgenemezdir: \
                n'nin her p asal böleni için gcd(f, x^(2^(n/p)) − x) = 1 ve x^(2^n) ≡ x (mod f).
                Test edilecek polinom f(x) | x^4+x+1 | x⁴ + x + 1   (0x13)
                f(x) = x⁴ + x + 1 | indirgenemez
                Adım 1: n'nin asal bölenleri
                n = deg f = 4, asal bölenleri: 2
                Her p için k = n/p alınır. İkinci adım, f polinomunun, derecesi bu k değerlerinden birini bölen indirgenemez bir çarpanı \
                olup olmadığına bakar. Derecesi n değerini bölmeyen indirgenemez çarpanları (örneğin beşinci dereceden bir polinomun \
                ikinci dereceden çarpanını) üçüncü adım yakalar.
                Adım 2: her p için gcd koşulu
                p = 2, k = n/p = 2
                x⁴ ≡ x + 1 (mod f)
                h = x⁴ − x ≡ 1 (mod f)
                ✓ | gcd(f, h) = 1
                Ortak çarpan yok: f polinomunun, derecesi k = 2 değerini bölen indirgenemez bir çarpanı yok.
                Adım 3: x¹⁶ ≡ x (mod f) mi?
                x¹⁶ ≡ x (mod f)
                ✓ | kalan = x
                f, x¹⁶ − x polinomunu bölüyor: bütün indirgenemez çarpanlarının derecesi n = 4 değerini bölüyor ve hiçbiri tekrar etmiyor.
                Sonuç
                Üçüncü adıma göre her indirgenemez çarpanın derecesi n = 4 değerini böler ve çarpanlar tekrar etmez. İkinci adıma göre \
                derecesi n = 4 değerinden küçük olan böyle bir çarpan yok. İkisi birlikte: f indirgenemez.
                Kare alma zinciri | İlk satır x, sonraki her satır bir öncekinin karesi, mod f. Üs çok büyük olsa da yalnızca n kez kare alınır. Testte \
                kullanılan satırlar kalın.
                j | x^(2^j) | mod f | hex
                0 | x | x | 0x2
                1 | x² | x² | 0x4
                2 | x⁴ | x + 1 | 0x3
                3 | x⁸ | x² + 1 | 0x5
                4 | x¹⁶ | x | 0x2""", screen(3));
    }

    /** Beklenen metinde satır sonu da ayraçtır; tablo satırları böylece alt alta yazılabilir. */
    private static void assertEquals(String expected, String actual) {
        Assertions.assertEquals(expected.replace("\n", " | "), actual);
    }

    private static String screen(int tab) throws Exception {
        return Fx.call(() -> written(open(tab).getCenter()));
    }

    private static MainView open(int tab) {
        MainView view = App.createView(App.OPENING_FIELD);
        Fx.all(view.getTop(), ToggleButton.class).get(tab).fire();
        Fx.layout(view, 1240, 820);
        return view;
    }

    private static String written(Node node) {
        return Fx.visibleTexts(node).stream().map(text -> text.replace("\n", "⏎")).collect(Collectors.joining(" | "));
    }
}
