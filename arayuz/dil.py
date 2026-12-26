"""Arayüzün dili: kodda Türkçe yazılır, İngilizce seçiliyse karşılığı buradaki sözlükten bulunur.

    c("m = {m}", m=4)     metni seçili dile çevirir ve boşlukları doldurur
    hata_cevir(mesaj)     algoritmaların verdiği Türkçe hata mesajını çevirir

Yeni bir metin eklerken yapılacak tek şey INGILIZCE sözlüğüne karşılığını yazmaktır.
"""

import re

DILLER = (("tr", "Türkçe"), ("en", "English"))
_secili = "tr"

INGILIZCE = {
    # Pencerenin üst kısmı
    "GF(2^m), S-Kutusu, DDT ve LAT": "GF(2^m), S-Box, DDT and LAT",
    "İndirgenemez polinom P(x) =": "Irreducible polynomial P(x) =",
    "Uygula": "Apply",
    "Basit anlatım": "Simple explanations",
    "Nedenini göster": "Show why",
    "S(x) geçerli değil": "S(x) is not valid",
    "Geçerli bir cisim yok": "No valid field",
    "GF(2^{m}),  P(x) = {p},  {n} eleman": "GF(2^{m}),  P(x) = {p},  {n} elements",
    "m pozitif bir tam sayı olmalı.": "m must be a positive integer.",
    "m = {m} yazdın ama {p} polinomunun derecesi {d}. İkisi aynı olmalı.":
        "You entered m = {m}, but the degree of {p} is {d}. They must be equal.",
    "m en fazla {m} olabilir; DDT ve LAT 2^m x 2^m büyüdüğü için daha büyüğü çok yavaşlar.":
        "m can be at most {m}; DDT and LAT grow as 2^m x 2^m, so larger values would be very slow.",
    "▶ Adım adım göster": "▶ Show step by step",
    "■ Bitir": "■ Finish",

    # Başlangıç
    "Başlangıç": "Start",
    "Bu program ne yapar?": "What does this program do?",
    "Şifrelerin içindeki S-kutusunun nasıl üretildiğini ve ne kadar dayanıklı olduğunu gösterir. İlk kez "
    "kullanıyorsan aşağıdaki sırayı izle: her adım bir öncekinin sonucunu kullanır, düğmesi o sekmeyi açar.":
        "It shows how the S-box inside a cipher is built and how strong it is. If you are new, follow the order "
        "below: each step uses the result of the previous one, and its button opens that tab.",
    "▶ Küçük bir örnekle başla: GF(2³)": "▶ Start with a small example: GF(2³)",
    "Üzerinde çalışacağımız sayıları üretir.": "Creates the numbers we will work with.",
    "İki elemanı çarpar, taşan sonucu P(x) ile küçültür.":
        "Multiplies two elements and reduces an overflowing result with P(x).",
    "Aynı çarpmayı tablolar üzerinde yapar.": "Does the same multiplication on tables of numbers.",
    "Seçilen polinomun cisim kurmaya uygun olup olmadığını sınar.":
        "Checks whether the chosen polynomial can build a field.",
    "Yazdığın fonksiyondan değiştirme tablosu üretir.": "Builds a substitution table from the function you type.",
    "Girişteki küçük bir değişiklik çıkışı tahmin edilebilir mi değiştiriyor?":
        "Does a small change in the input change the output in a predictable way?",
    "Giriş ve çıkış bitleri arasında basit bir ilişki var mı?":
        "Is there a simple relation between input and output bits?",
    "Farklı fonksiyonların kutularını yan yana ölçer, en dayanıklısını bulur.":
        "Measures the boxes of different functions side by side and finds the strongest.",
    "Sözlük": "Glossary",
    "Terim": "Term",
    "Anlamı": "Meaning",
    "XOR (⊕)": "XOR (⊕)",
    "Bitler farklıysa 1, aynıysa 0. Burada toplama budur: 101 ⊕ 011 = 110":
        "1 if the bits differ, 0 if they are equal. This is our addition: 101 ⊕ 011 = 110",
    "Cisim, GF(2^m)": "Field, GF(2^m)",
    "Toplama, çarpma ve bölmenin yapılabildiği 2^m elemanlı küme":
        "A set of 2^m elements where you can add, multiply and divide",
    "Derece": "Degree",
    "Polinomdaki en büyük üs. x^3+x+1 için 3": "The largest exponent in a polynomial. For x^3+x+1 it is 3",
    "İndirgenemez": "Irreducible",
    "Daha küçük polinomların çarpımı olarak yazılamayan; asal sayının polinom hâli":
        "Cannot be written as a product of smaller polynomials; like a prime number",
    "Üreteç (g)": "Generator (g)",
    "Kuvvetleri alındıkça sıfır dışındaki bütün elemanları veren eleman":
        "An element whose powers give every nonzero element",
    "Ters (a⁻¹)": "Inverse (a⁻¹)",
    "a ile çarpılınca 1 veren eleman": "The element that gives 1 when multiplied by a",
    "Birebir": "Bijective",
    "Farklı girişler hep farklı çıkış verir; bu yüzden geri çözülebilir":
        "Different inputs always give different outputs, so it can be undone",
    "Fark (Δ)": "Difference (Δ)",
    "İki değerin XOR'u; hangi bitlerin değiştiğini gösterir":
        "The XOR of two values; it shows which bits changed",
    "Maske (a, b)": "Mask (a, b)",
    "Hangi bitlere bakılacağını seçer. 011: son iki bite bak":
        "Selects which bits to look at. 011: look at the last two bits",
    "Doğrusalsızlık": "Nonlinearity",
    "Kutunun basit denklemlerden ne kadar uzak olduğu; büyük olması iyidir":
        "How far the box is from simple equations; larger is better",

    # Elemanlar
    "1. Elemanlar": "1. Elements",
    "GF(2^m), içinde tam 2^m eleman olan küçük bir sayı dünyasıdır: toplama da çarpma da dışına çıkmaz. Her eleman "
    "0 ve 1'lerden oluşan bir bit dizisidir. x^2+1 ile 101 aynı elemanın iki yazılışıdır.":
        "GF(2^m) is a small world of exactly 2^m numbers: adding or multiplying never leaves it. Every element is a "
        "string of 0s and 1s. x^2+1 and 101 are two ways to write the same element.",
    "g^k sütunu, elemanın üretecin kaçıncı kuvveti olduğunu gösterir. Ters sütununda a · a⁻¹ = 1 olur; 0'ın tersi "
    "yoktur, 0 kabul edilir.":
        "The g^k column shows which power of the generator the element is. In the Inverse column a · a⁻¹ = 1; "
        "0 has no inverse and is taken as 0.",
    "Değer sırası": "Value order",
    "Kuvvet sırası (g⁰, g¹, ...)": "Power order (g⁰, g¹, ...)",
    "Onluk": "Decimal", "İkilik": "Binary", "Onaltılık": "Hex", "g^k": "g^k", "Ters": "Inverse",
    "Polinom": "Polynomial",
    "x bir üreteç, yani P(x) ilkel.": "x is a generator, so P(x) is primitive.",
    "x üreteç değil, yani P(x) indirgenemez ama ilkel değil.":
        "x is not a generator, so P(x) is irreducible but not primitive.",
    "GF(2^{m}) içinde 2^{m} = {n} eleman var. Üreteç g = {g}. {ilkel}":
        "GF(2^{m}) has 2^{m} = {n} elements. Generator g = {g}. {ilkel}",

    # Çarpım
    "2. Çarpım": "2. Multiplication",
    "İki elemanı çarpınca sonuç m bite sığmayabilir. O zaman P(x) devreye girer: taşan sonuç P(x) ile XOR'lanıp "
    "yeniden m bite iner. XOR, bitler farklıysa 1, aynıysa 0 demektir.":
        "The product of two elements may not fit in m bits. Then P(x) steps in: the overflowing result is XORed with "
        "P(x) and fits in m bits again. XOR means 1 if the bits differ, 0 if they are equal.",
    "Çarp": "Multiply",
    "Yöntem: b'nin bitlerine sağdan sola bakılır. Bit 1 ise a ara toplama XOR'lanır. Her adımda a, x ile çarpılır "
    "(sola kayar); derecesi m olursa P(x) ile XOR'lanıp indirgenir.":
        "Method: read the bits of b from right to left. If the bit is 1, XOR a into the running sum. At each step a is "
        "multiplied by x (shifted left); if its degree reaches m, it is reduced by XOR with P(x).",
    "b'nin biti": "Bit of b", "Bit": "Bit", "a · xⁱ": "a · xⁱ", "Eklenen": "Added", "Ara toplam": "Running sum",
    "a'nın kaydırılması": "Shifting a",
    "  (indirgeme gerekmez)": "  (no reduction needed)",
    "eklenmez": "not added",
    "son bit, gerek yok": "last bit, not needed",

    # Matris
    "3. Matris Çarpımı": "3. Matrix Product",
    "Okuldaki matris çarpımının aynısı: satır ile sütun karşılıklı çarpılır, sonuçlar toplanır. Tek fark, çarpmanın "
    "2. sekmedeki çarpma, toplamanın da XOR olmasıdır.":
        "The same matrix product you know from school: multiply a row by a column, then add. The only difference is "
        "that the multiplication is the one in tab 2 and the addition is XOR.",
    "Her satırı ayrı satıra yaz, elemanları boşlukla ayır. Eleman 3, 0x3, 0b11 ya da x+1 biçiminde olabilir.":
        "Write each row on its own line and separate elements with spaces. An element can be 3, 0x3, 0b11 or x+1.",
    "{ad} matrisi": "Matrix {ad}",
    "Örneği geri yükle": "Reload example",
    "Matrisleri Çarp": "Multiply Matrices",
    "C = A · B  (adımlarını görmek için hücreye tıkla)": "C = A · B  (click a cell to see its steps)",
    "k": "k", "A[i][k]": "A[i][k]", "B[k][j]": "B[k][j]", "Çarpım": "Product", "Ara XOR": "Running XOR",
    "C[{i}][{j}] = {c}  nasıl bulundu?": "How was C[{i}][{j}] = {c} found?",

    # Rabin
    "4. İndirgenemezlik (Rabin)": "4. Irreducibility (Rabin)",
    "İndirgenemez polinom, asal sayı gibidir: daha küçük polinomların çarpımı olarak yazılamaz. Cisim kurmak için "
    "böyle bir polinom gerekir, yoksa bazı elemanların tersi olmaz. Farkı görmek için x^4+x+1 ile x^4+1'i dene.":
        "An irreducible polynomial is like a prime number: it cannot be written as a product of smaller polynomials. "
        "A field needs such a polynomial, otherwise some elements have no inverse. Try x^4+x+1 and x^4+1 to see the "
        "difference.",
    "Test Et": "Test",
    "2. Her q için k = n/q alınır ve f ile x^(2^k) + x'in ortak böleni aranır. Ortak bölen 1 değilse f'nin daha küçük "
    "dereceli bir çarpanı vardır.":
        "2. For each q, take k = n/q and find the common divisor of f and x^(2^k) + x. If it is not 1, f has a factor "
        "of smaller degree.",
    "q": "q", "k = n/q": "k = n/q", "x^(2^k) + x  (mod f)": "x^(2^k) + x  (mod f)", "obeb(f, ·)": "gcd(f, ·)",
    "İki koşul da sağlanırsa f indirgenemezdir. Bütün bölenleri tek tek denemeye gerek kalmaz; bu yüzden "
    "x^128+x^7+x^2+x+1 gibi büyük polinomlarda bile hızlıdır.":
        "If both conditions hold, f is irreducible. There is no need to try every divisor, so the test is fast even "
        "for large polynomials such as x^128+x^7+x^2+x+1.",
    "Test için derecesi en az 1 olan bir polinom gir.": "Enter a polynomial of degree at least 1 to test.",
    "{f}  İNDİRGENEMEZ": "{f}  is IRREDUCIBLE",
    "{f}  İNDİRGENEBİLİR{carpim}": "{f}  is REDUCIBLE{carpim}",
    "yok (derecesi 1 olan polinom her zaman indirgenemez)": "none (a polynomial of degree 1 is always irreducible)",
    "1. Derece n = {n}, asal bölenleri q: {asallar}": "1. Degree n = {n}, its prime divisors q: {asallar}",
    "3. x^(2^{n}) mod f = {son}  →  x mod f'ye eşit ✓": "3. x^(2^{n}) mod f = {son}  →  equal to x mod f ✓",
    "3. x^(2^{n}) mod f = {son}  →  x mod f'ye eşit değil ✗":
        "3. x^(2^{n}) mod f = {son}  →  not equal to x mod f ✗",

    # S-kutusu
    "5. S-Kutusu": "5. S-Box",
    "S-kutusu bir değiştirme tablosudur: x girer, S(x) çıkar. Şifreler veriyi karıştırmak için bunu kullanır. Soldan "
    "bir satır seç, bitlerin nasıl değiştiğini sağda gör.":
        "An S-box is a substitution table: x goes in, S(x) comes out. Ciphers use it to scramble data. Pick a row on "
        "the left and see on the right how the bits change.",
    "Oluştur": "Create",
    "Kullanılabilir: x, sabitler (3, 0x3, 0b11), üreteç g, + · çarpma (* ya da yan yana), tam sayı üs (x^-1 = ters), "
    "ters(...), parantez.":
        "Allowed: x, constants (3, 0x3, 0b11), generator g, + · product (* or side by side), integer powers "
        "(x^-1 = inverse), inv(...), parentheses.",
    "Dizi:": "Array:",
    "Kopyala": "Copy",
    "Kopyalandı": "Copied",
    "x": "x", "x ikilik": "x binary", "S(x)": "S(x)", "S(x) ikilik": "S(x) binary",
    "Birebir: her çıkış tam bir kez geliyor, kutunun tersi alınabilir.":
        "Bijective: every output appears exactly once, so the box can be inverted.",
    "Birebir değil: {n} girişten yalnızca {k} farklı çıkış oluşuyor, tersi alınamaz. Tekrar eden çıkışlar kırmızı.":
        "Not bijective: {n} inputs give only {k} different outputs, so it cannot be inverted. Repeated outputs are "
        "red.",
    "S-kutusu": "S-box",

    # DDT ve LAT
    "Hesabını görmek için bir hücreye tıkla.": "Click a cell to see how it is calculated.",
    "[{i}][{j}] = {deger}   (hesabı için tıkla)": "[{i}][{j}] = {deger}   (click for the calculation)",
    "Sayılan satır: {k}": "Rows counted: {k}",
    "evet": "yes",
    "6. DDT": "6. DDT",
    "Soru şu: girişi Δx kadar değiştirirsem çıkış Δy kadar mı değişir? Hücredeki sayı, bunun kaç girişte olduğunu "
    "söyler. Sayı büyükse saldırgan değişimi kolayca tahmin eder; bu yüzden küçük sayılar iyidir.":
        "The question: if I change the input by Δx, does the output change by Δy? The number in a cell tells for how "
        "many inputs this happens. A large number is easy for an attacker to predict, so small numbers are good.",
    "DDT[Δx][Δy] = S(x) ⊕ S(x ⊕ Δx) = Δy eşitliğini sağlayan x sayısı.   Satır: Δx, sütun: Δy.   Sağda x' = x ⊕ Δx":
        "DDT[Δx][Δy] = number of x with S(x) ⊕ S(x ⊕ Δx) = Δy.   Row: Δx, column: Δy.   On the right x' = x ⊕ Δx",
    "x'": "x'", "S(x')": "S(x')", "Fark": "Diff.", "= Δy?": "= Δy?",
    "En büyük değer (Δx = 0 hariç): {d}.  Küçük olması iyidir (2'den küçük olamaz).  En olası farkın olasılığı: "
    "{d}/{n}.":
        "Largest value (except Δx = 0): {d}.  Smaller is better (it cannot be below 2).  Probability of the most "
        "likely difference: {d}/{n}.",
    "Çok zayıf: bir fark her zaman aynı sonucu veriyor.": "Very weak: one difference always gives the same result.",
    "Fark açısından olabilecek en iyi kutu.": "The best possible box against differences.",
    "DDT[{i}][{j}] = {k}  (yeşil satırların sayısı)": "DDT[{i}][{j}] = {k}  (number of green rows)",
    "7. LAT": "7. LAT",
    "Soru şu: girişten ve çıkıştan seçtiğim bitler ne sıklıkla eşit? a ve b hangi bitlere bakılacağını seçer. Yarı "
    "yarıya eşitse ilişki yoktur, hücre 0 olur. 0'dan uzak sayılar saldırgana ipucu verir; artı ya da eksi olması "
    "fark etmez.":
        "The question: how often are the chosen input and output bits equal? a and b select which bits to look at. If "
        "they are equal half of the time there is no relation and the cell is 0. Numbers far from 0 help an attacker, "
        "whether positive or negative.",
    "LAT[a][b] = (a·x = b·S(x) eşitliğini sağlayan x sayısı) − N/2.   Satır: a, sütun: b":
        "LAT[a][b] = (number of x with a·x = b·S(x)) − N/2.   Row: a, column: b",
    "a·x": "a·x", "b·S(x)": "b·S(x)", "Eşit mi?": "Equal?",
    "En büyük sapma: {e}.  Doğrusalsızlık = {yari} − {e} = {nl}.  Büyük olması iyidir.  (mavi: artı, kırmızı: eksi)":
        "Largest bias: {e}.  Nonlinearity = {yari} − {e} = {nl}.  Larger is better.  (blue: plus, red: minus)",
    "Çok zayıf: giriş ile çıkış arasında kesin bir doğrusal ilişki var.":
        "Very weak: there is an exact linear relation between input and output.",
    "LAT[{i}][{j}] = {esit} − {yari} = {sonuc}  (yeşil satır sayısı − N/2)":
        "LAT[{i}][{j}] = {esit} − {yari} = {sonuc}  (number of green rows − N/2)",

    # Karşılaştırma
    "8. Karşılaştırma": "8. Comparison",
    "Farklı fonksiyonların ürettiği kutuları yan yana ölçer. İyi bir kutu birebir olur, en büyük DDT değeri küçük, "
    "doğrusalsızlığı büyük çıkar. En dayanıklı olan yeşil gösterilir.":
        "Measures the boxes built by different functions side by side. A good box is bijective, with a small largest "
        "DDT value and a large nonlinearity. The strongest one is shown in green.",
    "Her satıra bir fonksiyon yaz (en fazla {n}). Hepsi üstteki P(x) ile hesaplanır.":
        "Write one function per line (at most {n}). All of them use the P(x) above.",
    "Karşılaştır": "Compare",
    "Birebir mi?": "Bijective?", "En büyük DDT": "Largest DDT", "En olası fark": "Likeliest diff.", "hayır": "no",
    "Bir satıra çift tıklarsan o fonksiyon 5. sekmede açılır; DDT ve LAT da ona göre hesaplanır.":
        "Double-click a row to open that function in tab 5; DDT and LAT are then calculated for it.",
    "Karşılaştırmak için en az bir fonksiyon yaz.": "Write at least one function to compare.",
    "En fazla {n} fonksiyon karşılaştırılabilir.": "At most {n} functions can be compared.",
    "{no}. satır: {hata}": "Line {no}: {hata}",
    "En dayanıklı: {adlar}": "Strongest: {adlar}",
    "Hiçbiri birebir değil; aralarında en dayanıklısı: {adlar}": "None is bijective; the strongest among them: {adlar}",
}

# algoritmalar/ içindeki hata mesajları: Türkçe desen -> İngilizce kalıp. \1, \2 kullanıcının yazdığı kısımlardır.
HATALAR = [(re.compile(desen, re.DOTALL), kalip) for desen, kalip in (
    (r"Boş girdi\. Örnek: (.*)", r"Empty input. Example: \1"),
    (r"Geçersiz girdi: '(.*)'\. Polinom .*",
     r"Invalid input: '\1'. Write a polynomial (x^3+x+1), hex (0xB), binary (0b1011) or decimal (25)."),
    (r"Sayı çok büyük\.", r"The number is too large."),
    (r"Üs en fazla (\d+) olabilir: '(.*)'", r"The exponent can be at most \1: '\2'"),
    (r"'(.*)' belirsiz: ikilik mi onluk mu\? .*",
     r"'\1' is ambiguous: binary or decimal? If binary, put 0b in front (0b\1) or write it as a polynomial."),
    (r"'(.*)' GF\(2\^(\d+)\) elemanı değil: derecesi (\d+), en fazla (\d+) olmalı\.",
     r"'\1' is not an element of GF(2^\2): its degree is \3, it must be at most \4."),
    (r"(.*) indirgenebilir \(çarpanlarına ayrılıyor\), cisim oluşturmaz\.",
     r"\1 is reducible (it can be factored), so it does not build a field."),
    (r"Boyutlar uyumsuz: A (\S+), B (\S+)\. .*",
     r"Sizes do not match: A \1, B \2. The number of columns of A must equal the number of rows of B."),
    (r"(\w) matrisi, (\d+)\. satır: iki virgül arasında eleman eksik\.",
     r"Matrix \1, row \2: an element is missing between two commas."),
    (r"(\w) matrisinin satırları eşit uzunlukta değil: 1\. satırda (\d+), (\d+)\. satırda (\d+) eleman var\.",
     r"The rows of matrix \1 have different lengths: row 1 has \2 elements, row \3 has \4."),
    (r"(\w) matrisi boş\.", r"Matrix \1 is empty."),
    (r"(\w) matrisi en fazla (\S+) olabilir\.", r"Matrix \1 can be at most \2."),
    (r"Haritalama fonksiyonu boş\. Örnek: (.*)", r"The mapping function is empty. Example: \1"),
    (r"Fonksiyon çok uzun \(en fazla (\d+) karakter\)\.", r"The function is too long (at most \1 characters)."),
    (r"Fonksiyonda tanınmayan karakter: '(.*)'", r"Unknown character in the function: '\1'"),
    (r"Fonksiyon yarım kalmış\.", r"The function is incomplete."),
    (r"'(.*)' bekleniyordu, '(.*)' yazılmış\.", r"Expected '\1' but found '\2'."),
    (r"Fonksiyonda beklenmeyen parça: '(.*)'", r"Unexpected part in the function: '\1'"),
    (r"Üs tam sayı olmalı, '(.*)' yazılmış\.", r"The exponent must be an integer, found '\1'."),
    (r"Art arda üs belirsiz, parantez kullan: (.*)", r"Repeated exponents are ambiguous, use parentheses: \1"),
    (r"(\S+) sabiti GF\(2\^(\d+)\) elemanı değil \(en fazla (\d+)\)\.",
     r"The constant \1 is not an element of GF(2^\2) (at most \3)."),
    (r"Çok fazla iç içe parantez var\.", r"Too many nested parentheses."),
)]
_HUCRE_HATASI = re.compile(r"(\w) matrisi, (\d+)\. satır (\d+)\. sütun: (.*)", re.DOTALL)


def dil_sec(kod: str) -> None:
    global _secili
    _secili = kod


def c(metin: str, **degerler) -> str:
    """Türkçe metni seçili dile çevirir, {ad} yerlerine verilen değerleri koyar."""
    if _secili == "en":
        metin = INGILIZCE.get(metin, metin)
    return metin.format(**degerler) if degerler else metin


def hata_cevir(mesaj: str) -> str:
    """Algoritmaların Türkçe hata mesajını seçili dile çevirir; tanımadığını olduğu gibi bırakır."""
    if _secili == "tr":
        return mesaj
    if e := _HUCRE_HATASI.fullmatch(mesaj):   # matris hücresindeki hata, içinde başka bir hata taşır
        return f"Matrix {e[1]}, row {e[2]}, column {e[3]}: {hata_cevir(e[4])}"
    for desen, kalip in HATALAR:
        if e := desen.fullmatch(mesaj):
            return e.expand(kalip)
    return mesaj
