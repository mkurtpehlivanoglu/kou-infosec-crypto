"""[GRUP 3 — Problem 4] Arayüzün Türkçe/İngilizce metinleri.

Kaynak dil Türkçedir: kodda Türkçe kalıp yazılır, İngilizcesi aşağıdaki sözlükten bulunur.
"""

import re

INGILIZCE = {
    # Üst alan ve özet kartları
    "Kriptografi Laboratuvarı — GF(2^m), S-Kutusu, DDT & LAT":
        "Cryptography Laboratory — GF(2^m), S-Box, DDT & LAT",
    "🌙 Koyu Tema": "🌙 Dark Theme",
    "☀️ Açık Tema": "☀️ Light Theme",
    "▶ Sunumu Başlat": "▶ Start Presentation",
    "Polinom P(x):": "Polynomial P(x):",
    "Haritalama f(x):": "Mapping f(x):",
    "Hesapla": "Calculate",
    "Hesaplanıyor…": "Calculating…",
    "Hızlı Örnekler:": "Quick Examples:",
    "★ Gerçek AES (2001)": "★ Real AES (2001)",
    "Gerçek şifre: AES (Rijndael). Joan Daemen ve Vincent Rijmen tasarladı; NIST 2 Ekim 2000'de "
    "seçti, 26 Kasım 2001'de FIPS 197 standardı yaptı. Wi-Fi (WPA2) ve HTTPS'te kullanılır.":
        "Real cipher: AES (Rijndael) by Joan Daemen and Vincent Rijmen. Selected by NIST on "
        "2 October 2000, FIPS 197 since 26 November 2001. Used in Wi-Fi (WPA2) and HTTPS.",
    "Cisim & Boyut": "Field & Size",
    "Birebir (Evet/Hayır)": "Bijective (Yes/No)",
    "Max DDT (δ)": "Max DDT (δ)",
    "Max |LAT| & NLM (en fazla)": "Max |LAT| & NLM (upper bound)",
    "GF(2^{m}) • {n} eleman": "GF(2^{m}) • {n} elements",
    "Evet": "Yes",
    "Hayır": "No",
    " (%{oran})": " ({oran}%)",
    "Atla": "Skip",
    # Sekme adları ve tablo başlıkları
    "1. GF(2^m)": "1. GF(2^m)",
    "2. S-Kutusu": "2. S-Box",
    "3. DDT": "3. DDT",
    "4. LAT": "4. LAT",
    "5. S-Kutusu Şeması": "5. S-Box Diagram",
    "6. Sunum": "6. Presentation",
    "Ondalık": "Decimal",
    "Hex": "Hex",
    "İkili": "Binary",
    "Polinom": "Polynomial",
    "Kuvvet": "Power",
    "α gösterimi": "In terms of α",
    "Ters": "Inverse",
    "x (İkili)": "x (Binary)",
    "S(x) (İkili)": "S(x) (Binary)",
    # 1. GF(2^m)
    "Polinom Sırası": "Polynomial Order",
    "Kuvvet Sırası (α^k)": "Power Order (α^k)",
    "▶ α kuvvetlerini üret": "▶ Generate powers of α",
    "▶ ile {ad}^0 = 1'den başlayıp her adımda {ad} ile çarpılır (bitler sola kayar); derece m "
    "olursa P(x) ile XOR yapılır.":
        "Press ▶ to start from {ad}^0 = 1 and multiply by {ad} at each step (bits shift left); "
        "when the degree reaches m, XOR with P(x).",
    "Derece {m} oldu: {ad}^{m} = {kalan} kuralıyla indirgenir (P = {p} ile XOR)":
        "Degree reached {m}: reduce with {ad}^{m} = {kalan} (XOR with P = {p})",
    "{ad} ile çarpıldı (bitler sola kaydı), taşma yok":
        "Multiplied by {ad} (bits shifted left), no overflow",
    "{p} ile XOR yapıldı, taşan bit silindi": "XORed with {p}, the overflow bit is cleared",
    "{ad}^{k} = 1: sıfırdan farklı {k} elemanın hepsi üretildi, {ad} ilkel elemandır.":
        "{ad}^{k} = 1: all {k} nonzero elements were generated, {ad} is a primitive element.",
    "{ad}^{k} = 1: yalnızca {k} eleman üretildi, {ad} ilkel değil. Bu cismin üreteci {uretec}.":
        "{ad}^{k} = 1: only {k} elements were generated, {ad} is not primitive. "
        "The generator of this field is {uretec}.",
    # 2. S-kutusu
    "S-Kutusu Dizisi:": "S-Box Array:",
    "Kopyala": "Copy",
    "▶ S-kutusunu üret": "▶ Generate the S-box",
    "Her x için f(x) değerinin nasıl bulunduğunu adım adım izleyin.":
        "Watch step by step how f(x) is computed for each x.",
    "{p}  indirgenemez polinomu ve  X → {f}  haritalama fonksiyonu ile üretilmiş S-kutusu":
        "S-box generated with the irreducible polynomial  {p}  and the mapping function  X → {f}",
    "Giriş": "Input",
    "Çıkış": "Output",
    "S-kutusu tamamlandı: {n} girişin hepsi hesaplandı (birebir).":
        "S-box complete: all {n} inputs were computed (bijective).",
    "S-kutusu tamamlandı: {n} girişin hepsi hesaplandı (birebir değil).":
        "S-box complete: all {n} inputs were computed (not bijective).",
    # 3. DDT ve 4. LAT
    "Fark Dağılım Tablosu:   XOR(a, b) = #{ x ∈ GF(2^n) | S(x) ⊕ S(x ⊕ a) = b }":
        "Difference Distribution Table:   XOR(a, b) = #{ x ∈ GF(2^n) | S(x) ⊕ S(x ⊕ a) = b }",
    "Doğrusal Yaklaşım Tablosu:   LAT(Γa, Γb) = #{ x ∈ GF(2^n) | Γa•x = Γb•S(x) }"
    " − 2^(n−1)      NLM_S = 2^(n−1) − maks |LAT(Γa, Γb)|":
        "Linear Approximation Table:   LAT(Γa, Γb) = #{ x ∈ GF(2^n) | Γa•x = Γb•S(x) }"
        " − 2^(n−1)      NLM_S = 2^(n−1) − max |LAT(Γa, Γb)|",
    "Çıkış Farkı (b)": "Output Difference (b)",
    "Giriş Farkı (a)": "Input Difference (a)",
    "Çıkış Maskesi (Γb)": "Output Mask (Γb)",
    "Giriş Maskesi (Γa)": "Input Mask (Γa)",
    "Ders tablosu": "Lecture table",
    "Isı haritası": "Heat map",
    "Liste": "List",
    "Bir hücreye tıklayın: nasıl hesaplandığı sağda adım adım gösterilir.":
        "Click a cell to see on the right, step by step, how it is computed.",
    "Hücre hesabı": "Cell calculation",
    "▶ Adım adım": "▶ Step by step",
    "{n}×{n} tablo slayt biçiminde okunamayacak kadar büyük. 'Isı haritası' ya da 'Liste' "
    "görünümünü kullanın; hücreye tıklayınca hesabı yine sağdaki panelde görünür.":
        "The {n}×{n} table is too large to read in lecture format. Use the 'Heat map' or 'List' "
        "view; clicking a cell still shows its calculation in the right panel.",
    "Kırmızı: maks DDT (δ) = {enbuyuk} olan hücreler.":
        "Red: cells where max DDT (δ) = {enbuyuk}.",
    "Kırmızı: maks |LAT| = {enbuyuk} olan hücreler.": "Red: cells where max |LAT| = {enbuyuk}.",
    "XOR({a}, {b}) değerini elde edelim": "Let us compute XOR({a}, {b})",
    "S(x) ⊕ S(x ⊕ {a}) = {b} olan satırlar * ile işaretlidir.":
        "Rows with S(x) ⊕ S(x ⊕ {a}) = {b} are marked with *.",
    "LAT({a}, {b}) değerini elde edelim": "Let us compute LAT({a}, {b})",
    "Γa•x = Γb•S(x) eşitliğini sağlayan satırlar * ile işaretlidir.":
        "Rows satisfying Γa•x = Γb•S(x) are marked with *.",
    "{say} satır işaretli": "{say} rows marked",
    "NLM_S = 2^{us} − maks|LAT| = {yari} − {lat} = {nlm}":
        "NLM_S = 2^{us} − max|LAT| = {yari} − {lat} = {nlm}",
    "satır: a, sütun: b": "row: a, column: b",
    "satır: Γa, sütun: Γb": "row: Γa, column: Γb",
    "{deger}   (tıklayın: hesabı sağda)": "{deger}   (click: calculation on the right)",
    # 5. Şema
    "Giriş x:": "Input x:",
    "▶ Oynat": "▶ Play",
    "Bir giriş seçin ya da alttaki listeden tıklayın; bitlerin S-kutusundan geçip çıkışa gidişi "
    "gösterilir.":
        "Choose an input or click one in the list below to watch its bits pass through the S-box.",
    "GİRİŞ  x": "INPUT  x",
    "ÇIKIŞ  S(x)": "OUTPUT  S(x)",
    "S-KUTUSU": "S-BOX",
    "{n} elemanlı S-kutusunda tüm eşleme çizgileri birbirine girer; bu yüzden tam çizim {sinir} "
    "elemana kadar gösterilir. Yukarıdan istediğiniz girişi seçerek yolunu izleyebilirsiniz.":
        "In an S-box with {n} elements the mapping lines overlap, so the full drawing is shown "
        "only up to {sinir} elements. Choose any input above to follow its path.",
    "Tüm girişlerin eşlemesi: her ok bir x değerini S(x) değerine bağlar":
        "Mapping of all inputs: each arrow connects a value x to S(x)",
    "Giriş x": "Input x",
    "Çıkış S(x)": "Output S(x)",
    "Birebir değil: kırmızı çıkışlara birden fazla giriş gidiyor, gri çıkışlara hiçbir giriş "
    "gitmiyor.":
        "Not bijective: red outputs are reached by more than one input, gray outputs by none.",
    # 6. Sunum: düğmeler ve sahne adları
    "◀ Geri": "◀ Back",
    "Duraklat": "Pause",
    "Devam": "Resume",
    "İleri ▶": "Next ▶",
    "Sunumdan çık": "Exit",
    "Yol haritası": "Roadmap",
    "Cisim çarkı": "Field wheel",
    "S-kutusu": "S-box",
    "DDT": "DDT",
    "LAT": "LAT",
    "Sonuç": "Result",
    # Sunum: yol haritası
    "Polinomdan kriptanalize": "From polynomial to cryptanalysis",
    "Bir S-kutusu nasıl doğar, gücü nasıl ölçülür?":
        "How is an S-box created, and how is its strength measured?",
    "{n} eleman": "{n} elements",
    "fark saldırısı": "differential attack",
    "doğrusal saldırı": "linear attack",
    "ÜRETİM": "GENERATION",
    "KRİPTANALİZ": "CRYPTANALYSIS",
    "Her durağı sırayla canlandıralım": "Let us animate each stop in turn",
    # Sunum: cisim çarkı
    "GF(2^{m}): α çarkı": "GF(2^{m}): the α wheel",
    "Her adımda bir önceki eleman α ile çarpılır":
        "At each step the previous element is multiplied by α",
    "   (üreteç α = {uretec})": "   (generator α = {uretec})",
    "Taştı! x^{m} yerine {kalan} konur": "Overflow! x^{m} is replaced by {kalan}",
    "Bitler bir sola kaydı": "Bits shifted left by one",
    "Başlangıç": "Start",
    "α^{n} = 1: çark kapandı, 0 dışındaki {n} elemanın hepsi üretildi":
        "α^{n} = 1: the wheel is closed, all {n} nonzero elements were generated",
    # Sunum: S-kutusu
    "S-kutusu: her giriş bir yuvaya uçar": "S-box: every input flies to a slot",
    "S(x) = {f}   ·   sağdaki yuvalar çıkış değerleridir":
        "S(x) = {f}   ·   the slots on the right are the output values",
    "{x} / {n} giriş": "{x} / {n} inputs",
    "Birebir değil: {bos} yuva boş kaldı, kırmızı yuvalara birden fazla giriş düştü":
        "Not bijective: {bos} slots stayed empty, red slots received more than one input",
    "Her yuvaya tam bir giriş düştü: S-kutusu birebir, geri çözülebilir":
        "Every slot received exactly one input: the S-box is bijective and invertible",
    # Sunum: DDT
    "DDT: fark deneyi": "DDT: the difference experiment",
    "Girişleri hep {a} kadar farklı iki değer seç, çıkışların farkını say":
        "Pick pairs of inputs that differ by {a} and count the output differences",
    "kaç kez?": "how often?",
    "en yüksek = {maks}   (çıkış farkı {liste})": "highest = {maks}   (output difference {liste})",
    "δ = {d}: sütunlar ne kadar alçaksa saldırgan farkı o kadar zor tahmin eder":
        "δ = {d}: the lower the columns, the harder the difference is to predict",
    # Sunum: LAT
    "LAT: doğrusallık terazisi": "LAT: the linearity balance",
    "Γa = {a} ve Γb = {b} maskeleri seçili; giriş ve çıkış eşit mi?":
        "Masks Γa = {a} and Γb = {b} are selected; are input and output parity equal?",
    "denge": "balance",
    "● = {k} giriş": "● = {k} inputs",
    "denge noktası: 2^{us} = {yari}": "balance point: 2^{us} = {yari}",
    "eşit": "equal",
    "farklı": "different",
    "Denge = doğrusal ilişki yok. Bu S-kutusunda en büyük sapma {lat}":
        "Balance = no linear relation. The largest bias in this S-box is {lat}",
    # Sunum: sonuç
    "mavi: +   kırmızı: −": "blue: +   red: −",
    "belirgin renk: sık görülen fark": "strong color: frequent difference",
    "doğrusal değil": "nonlinear",
    "%{oran}": "{oran}%",
    "Birebir": "Bijective",
    "Birebir değil": "Not bijective",
    "En belirgin kareler saldırganın aradığı zayıf noktalardır":
        "The strongest squares are the weak points an attacker looks for",
    # Hata mesajlarının değişken içermeyen parçaları (Grup 1 ve Grup 2)
    "parantez, çarpma ve bölme yazılamaz, polinomu açık hâliyle girin (ör. x^4 + x + 1)":
        "parentheses, multiplication and division are not allowed, enter the expanded polynomial "
        "(e.g. x^4 + x + 1)",
    "katsayılar GF(2)'de yalnızca 0 ya da 1 olabilir (2 ≡ 0 mod 2, yani 2x^4 terimi aslında 0'dır)":
        "coefficients in GF(2) can only be 0 or 1 (2 ≡ 0 mod 2, so the term 2x^4 is actually 0)",
    "GF(2)'de çıkarma toplamayla aynıdır, '-' yerine '+' yazın":
        "subtraction equals addition in GF(2), write '+' instead of '-'",
    "terimler x^k, x ya da 1 biçiminde olmalı ve '+' ile ayrılmalı":
        "terms must be of the form x^k, x or 1, separated by '+'",
    "İfade beklenmedik şekilde bitti.": "The expression ended unexpectedly.",
    "Haritalama ifadesi boş olamaz.": "The mapping expression cannot be empty.",
    "Üs zinciri belirsiz; (x^2)^3 gibi parantezle yazın.":
        "Ambiguous exponent chain; use parentheses, e.g. (x^2)^3.",
}

# Kullanıcının girdisini taşıyan hata mesajları: Türkçe desen ve İngilizce kalıp
HATALAR = (
    (r"Geçersiz polinom: '(.*)'", r"Invalid polynomial: '\1'"),
    (r"Desteklenmeyen derece \(2\.\.16 bekleniyor\): '(.*)'",
     r"Unsupported degree (expected 2..16): '\1'"),
    (r"Polinom indirgenebilir, indirgenemez olmalı: '(.*)'",
     r"The polynomial is reducible, it must be irreducible: '\1'"),
    (r"Tablolar en fazla GF\(2\^(\d+)\) için gösterilir: '(.*)'",
     r"Tables are shown only up to GF(2^\1): '\2'"),
    (r"Geçersiz ifade: '(.*)'", r"Invalid expression: '\1'"),
    (r"Hatalı sayı: (.*)", r"Malformed number: \1"),
    (r"İfadede geçersiz karakter: (.*) \(konum (\d+)\)",
     r"Invalid character in the expression: \1 (position \2)"),
    (r"(.*) bekleniyordu, (.*) bulundu\.", r"Expected \1, found \2."),
    (r"Sabit (.*) GF\(2\^(\d+)\) elemanı değil \(0 \.\. (\d+) aralığında olmalı\)\.",
     r"Constant \1 is not an element of GF(2^\2) (must be in 0 .. \3)."),
    (r"Parantezler en fazla (\d+) kat iç içe olabilir\.",
     r"Parentheses can be nested at most \1 levels deep."),
    (r"Sayı \((.*)\) yalnızca terimin başında yazılabilir; '\*' kullanın\.",
     r"The number (\1) may only appear at the start of a term; use '*'."),
    (r"Beklenmeyen ifade parçası: (.*)", r"Unexpected part in the expression: \1"),
    (r"Üs bir tam sayı olmalı, (.*) bulundu\.", r"The exponent must be an integer, found \1."),
    (r"Bilinmeyen isim: (.*)\. Kullanılabilenler: (.*)\.", r"Unknown name: \1. Available: \2."),
    (r"Beklenmeyen sembol: (.*)", r"Unexpected symbol: \1"),
)


class Dil:
    """Seçili dili tutar; çağrıldığında Türkçe kalıbı o dile çevirip doldurur."""

    def __init__(self) -> None:
        self.kod = "tr"

    def __call__(self, metin: str, **degerler: object) -> str:
        if self.kod == "en":
            metin = INGILIZCE.get(metin, metin)
        return metin.format(**degerler) if degerler else metin

    def hata(self, mesaj: str) -> str:
        """Grup 1 ve Grup 2'nin Türkçe hata mesajını seçili dile çevirir."""
        if self.kod == "tr":
            return mesaj
        govde, ayrac, neden = mesaj.rpartition("' — ")
        if not ayrac:
            return self._parca(mesaj)
        # Polinom ipuçları '; ' ile birleşir; tek parça tanınan nedenler bölünmez.
        cevrilen = self._parca(neden)
        if cevrilen == neden:
            cevrilen = "; ".join(self._parca(p) for p in neden.split("; "))
        return self._parca(govde + "'") + " — " + cevrilen

    def _parca(self, metin: str) -> str:
        if metin in INGILIZCE:
            return INGILIZCE[metin]
        for desen, kalip in HATALAR:
            if eslesme := re.fullmatch(desen, metin, re.DOTALL):
                return eslesme.expand(kalip)
        return metin
