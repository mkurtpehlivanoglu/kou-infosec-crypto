# Gereksinimler: G2FM, GF(2^m) sonlu cisim uygulaması

Bu belge uygulamanın **ne** yapacağını söyler.
Buradaki iletiler ve sayılar testlerde birebir beklenir. Belge ile kod ayrışırsa önce belge düzeltilir, sonra kod.

## 1. Amaç

Kullanıcı bir indirgenemez polinom girer. Uygulama bu polinomla GF(2^m) cismini kurar, elemanlarını üretir, iki elemanı ve
iki matrisi çarpar, her sonucun nasıl bulunduğunu adım adım gösterir.

| # | Quiz görevi | Karşılığı |
|---|---|---|
| Q1 | Girilen indirgenemez polinom altında GF(2^m) elemanlarını üretmek | `GaloisField.elementAt`, Elemanlar ekranı |
| Q2 | Girilen iki elemanın çarpımı | `GaloisField.multiply`, Çarpım ekranı |
| Q3 | Girilen polinom altında girilen iki matrisin çarpımı | `MatrixProduct.of`, Matris ekranı |
| Q4 | Hepsinin bir arayüzde çalışması | JavaFX uygulaması |

## 2. Genel koşullar

- **N1** Java 21, JavaFX, tek arayüz. Swing yok.
- **N2** SOLID. Her sınıfın tek sorumluluğu vardır; tek gerçekleştirimi olan şeye arayüz yazılmaz.
- **N3** Kod adları İngilizce; arayüz metni, Javadoc, yorum ve belgeler düzgün Türkçe.
- **N4** Her davranış, kendiliğinden geçen ya da kalan bir testle korunur.
- **N5** Temiz bir kopyada yalnızca JDK 21 ile `gradlew.bat run` ve `gradlew.bat test` çalışır (ilk çalıştırmada internet gerekir).
- **N6** 1 ≤ m ≤ 62. Matris şimdilik en çok 16 × 16.
- **N6a** Matris sınırı ve öteki boyut sınırları tek sabitle artırılabilir; bu belgedeki iletilerde geçen sınır sayıları bugünkü değerlerdir ve
  koddaki sabitten üretilir. Arayüz 32 × 32 matrise bugünden hazırdır. m sınırı bunun dışındadır (nedeni plan 2.1'de).
- **N7** En küçük sahne 980 × 680; açılış 1240 × 820. Pencere bundan küçültülemez. Ekran daha küçükse (örneğin %150 ölçekli Full HD ekran,
  görev çubuğu düşülünce 1280 × 672; sahneye 633 kalır) pencere ekran kadar açılır; başlık çubuğu hep görünür.
- **N7a** Bütün işler klavyeyle de yapılır: Tab her kutuya, düğmeye, tabloya ve kayan alana uğrar; matris kutusunda da sekme yazmaz, sonrakine geçer.
- **N7b** Her yazının zeminiyle karşıtlığı en az 4,5; kutu çerçevesinin, kaydırma çubuğunun, klavye odağının ve seçimin (sekme, tablo satırı, matris hücresi) en az 3'tür (WCAG 2.2 AA).
  Odak çerçevesinin dört kenarı da görünür; odak hiçbir şeyi yerinden oynatmaz. Odak
  alan her kutu, tablo ve kayan alanın ekran okuyucuya söylenen bir adı vardır; tablo hücreleri, bitler ve matris hücreleri de metinle okunur.
- **N8** Görünüm eski JavaFX arayüzüdür: aynı üst şerit, sekmeler, renkler, bit kareleri ve kartlar.
  Bugünkü ekran [docs/ekran.png](docs/ekran.png); değişen yerler plan 4.3'teki tabloda sayılır.
- **N9** Hex değerler her yerde `0x` ile yazılır. Ekrandaki hex, onluk ve polinom yazımı kutuya aynen geri yazılabilir. İkilik yazım yalnızca
  okumak içindir: dörtlü gruplanır ve `0b` taşımaz.

## 3. İşlevler

### 3.1 Cisim kurma
- **F1** Yalnızca f(x) girilir, "Cismi kur" düğmesi ya da Enter ile onaylanır. m ayrıca sorulmaz: f(x) polinomunun derecesidir ve üstteki `GF(2⁴)`
  adında görünür. Sabit ya da indirgenebilir polinom reddedilir.
- **F2** Etkin cisim her zaman vardır ve her zaman görünür. Açılışta m = 4, f(x) = x⁴ + x + 1.
- **F3** Ret durumunda etkin cisim değişmez ve bu açıkça yazılır. Etkin cisim yeniden onaylanırsa ekranlar da değişmez: tablo
  olduğu yerde kalır, seçim silinmez.
- **F4** f(x) = x geçerli bir cisimdir: {0, 1}; x ≡ 0 (mod f). x elemanının mertebesi yoktur, primitif değildir.
- **F5** Kutudaki f(x) etkin cisimden farklıysa ve henüz onaylanmadıysa şu yazı durur:
  `Henüz kurulmadı. "Cismi kur" düğmesine ya da Enter tuşuna bas.`
  Ret iletisi varken bu yazı görünmez. Kutu yeniden değişince ret iletisi silinir, yazı gelir.

### 3.2 Elemanlar
- **F6** Eleman tablosu: Hex, Onluk, Bitler, Üs, Polinom. Bitler m ≤ 16'da kare hücrelerle, üstünde dörtlü gruplu metinle (`01 0011`) gösterilir; bu kural bütün ekranlarda aynıdır. Bitin hangi katsayı olduğunu söyleyen ipucu balonu yalnızca çarpım sonucunun büyük karelerindedir: tabloda binlerce balon kaydırmayı yavaşlatırdı. Sıfırın üssü `—`; x'in kuvveti olmayanın üssü `kuvvet değil`.
- **F7** x'in kuvvetleri tablosu: Kuvvet, Hex, Polinom; x⁰ satırından x^mertebe = 1 satırına kadar (f = x için x⁰ = 1, x¹ = 0).
- **F8** m ≤ 16'da bütün elemanlar tek tablodadır. m > 16'da 65.536 satırlık pencere ve "Git" kutusuyla her elemana ve her kuvvete
  ulaşılır (not: `Tabloda aynı anda 65536 satır durur.`). "Git" kutusu tablo 256 satırı geçince görünür, Enter aynı satıra yeniden götürür; Üs sütunu gösterilmez ve sebebi yazılır:
  `Üs sütunu yalnızca m ≤ 16 iken gösterilir: üsler bir tablodan okunur, tablo da cisimdeki eleman sayısı kadar yer tutar.`
- **F9** Mertebe ve primitiflik her m için yazılır. Cümle içindeki büyük sayılar üçerli ayrılır: `65.536 eleman`. Kutuya yazılabilecek sayılar ayrılmaz; kutu noktalı sayıyı kabul etmez. Kuvvet tablosunun notu:
  - m ≤ 16: `Satırdan satıra x ile çarpılır; x⁴ ≡ x + 1 (mod f). Mertebe 15: sıfır dışındaki her eleman çıkar, x primitiftir.`
  - m > 16'da ilk cümle `Satırdan satıra x ile çarpılır (mod f).` olur; yoğun bir polinomun kuralı tabloyu tek satıra düşürürdü. f(x) zaten üstte durur.
  - Primitif değilse ikinci cümle: `Mertebe 5: sıfır dışındaki 15 elemandan yalnızca 5 tanesi çıkar, x primitif değildir.`
  - f(x) = x: `Bu cisimde x ≡ 0 (mod f), yani x sıfır elemanıdır. Sıfırın kuvvetleri 1 değerine dönmez: x'in mertebesi yoktur, x primitif değildir.`

### 3.3 Çarpım
- **F10** a, b ve a · b dört yazımla (bit, hex, onluk, polinom) alt alta gösterilir; altında m satırlık kaydır-ve-topla tablosu durur.
  En üstteki eşitlikte ve tablodaki ara değerlerde m ≤ 16'da polinom, üstünde hex yazılır; yoğun bir eşitlik sekiz satır tutup sonucu aşağı iter.
  Eşitlik `(x³ + x + 1) · (x² + 1) ≡ 1 (mod f)` biçimindedir: iki yan polinom olarak eşit değildir, mod f denktir. Yalnızca toplam
  biçimindeki çarpan paranteze alınır: `x · (x + 1) ≡ x² + x (mod f)`.
  Tablonun notu:
  `İlk satır a, sonraki her satır öncekinin x katıdır; derece 8 olunca x⁸ ≡ x⁴ + x³ + x + 1 (mod f) kuralıyla indirgenir. b'nin biti 1 olan satırlar XOR ile toplanır.`
  m = 1 iken: `Tablo tek satırdır: b'nin biti 1 ise a eklenir, 0 ise atlanır. İndirgeme gerekmez.`
  Girdilerden biri geçersizse sonucun yerinde şu yazar: `Sonuç burada görünecek. Girdiler geçerli olunca kendiliğinden hesaplanır.`

### 3.4 Matris çarpımı
- **F11** 4 × 4'e kadar sonuç matrisi, her üst şerit ve not durumunda dikey kaydırmadan görünür; bu, N7'deki 633 piksellik sahnede de geçerlidir. Dört satırlık girdi kutusunda, satırlar yana taşsa bile dikey çubuk çıkmaz. Terimlerin sonucu da yana kaydırmadan görünür. Daha büyüğü kendi alanının içinde kayar.
- **F12** Adımlar sonucun sağında, yalnızca seçili hücre için gösterilir. Hücre fareyle ya da ok tuşlarıyla seçilir; ok tuşuyla seçilen hücre görünür alana kayar. Yeniden hesapta seçili hücre
  hâlâ varsa korunur, yoksa C₁₁ seçilir.
- **F13** Sonuç matrisi köşeli parantez içindedir; düz çizgi determinant demektir. Sonuç hücresinde hex yazar; m ≤ 4 ve sonuç en çok 8 × 8 ise altında polinom da durur. Seçili hücrenin kartında terimler, bitleri (m ≤ 16) ve polinomları (m ≤ 8) durur;
  m > 8'de yalnızca toplamın polinomu kartın altında sarılarak yazılır. 980 × 680 pencerede, m = 8 açılış örneğinde kart yana taşmaz; terim sayısı artınca toplam satırı kartı genişletmez.
- **F14** Hücre adı `C₂₁` biçimindedir. İndislerden biri 9'dan büyükse araya virgül girer: `C₁,₁₁`.

### 3.5 İndirgenemezlik (Rabin)
- **F15** Her polinom (derece 1–62) için karar, adımlar, kare alma zinciri ve indirgenebilirse çarpanlar gösterilir. Derece 1 iken adım ve zincir
  yoktur, yalnızca sonuç yazar.
  Çarpanlar kararın hemen altında, küçükten büyüğe yazılır; tekrar eden çarpan üs alır, `x` çarpanı paranteze girmez:
  `Çarpanları: (x² + x + 1) · (x³ + x + 1)`, `Çarpanları: x · (x + 1)⁴`.
- **F16** Reddedilen polinomdan bu ekrana bağlantı vardır. Bu ekrandaki sonuç kendi kutusundaki polinoma aittir. Cisim kurulunca
  kutuya yeni f(x) yazılır; kullanıcı kutuya kendi polinomunu yazdıysa ona dokunulmaz.

### 3.6 Durum kuralı
- **F17** *Ekrandaki sonuç her zaman ekrandaki girdiye ve üstte yazan cisme aittir.* Sonuç her girdi ve cisim değişikliğinde kendiliğinden
  yeniden hesaplanır; "hesapla" düğmesi yoktur. Girdi geçersizse sonuç boşalır ve hata görünür. Kural gizli ekranlar için de geçerlidir.

- **F18** Kutular geçerli bir örnekle açılır. Kullanıcı örneğe dokunmadıysa cisim değişince örnek de yeni cisme uyar: örneklerin derecesi
  m ve üstünde olan terimleri atılır (m = 3'te `x^3+x+1` yerine `x+1`). Kullanıcının yazdığı metin hiç değiştirilmez, örneğin aynısı olsa
  bile; yeni cisme uymuyorsa hatası yazılır.
- **F19** Geçersiz metin duran her kutu kırmızı çerçeve alır. Üst şeritteki f(x) kutusu ayrıdır: yazarken değil, `Cismi kur` denenince kızarır; yarım yazılmış bir polinom hata sayılmaz.
- **F20** Her kutunun sağ tık menüsü Türkçedir: Geri al, Yinele, Kes, Kopyala, Yapıştır, Tümünü seç. O anda yapılamayacak iş sönük durur.
- **F21** Çarpımın ve sonuç matrisinin yanında `Kopyala` bağlantısı vardır. Panoya hex yazımı, matriste satır satır, konur; metin kutulara aynen
  yapıştırılabilir. Bağlantıda, sonuç değişene kadar `Kopyalandı` yazar; pano yazılamadıysa `Kopyalanamadı` yazar.

## 4. Girdi dilbilgisi

### 4.1 Tek değer

```
değer   = polinom | ("0x"|"0X") [0-9A-Fa-f]+ | ("0b"|"0B") [01]+ | [0-9]+
polinom = terim { "+" terim }        terim = "0" | "1" | X | X "^" [0-9]+ | X [⁰¹²³⁴⁵⁶⁷⁸⁹]+        X = "x" | "X"
```

İşlem sırası (ilk uyan hata verilir):
0. Kutuya yapıştırılan metindeki sekme, satır sonu ve öteki denetim karakterleri boşluğa çevrilir. JavaFX bunları haber vermeden siler; `1⇥2` yapıştırılınca 12 okunurdu (K5).
1. Her tür boşluk (sekme, U+00A0 ve U+200B, U+200E, U+00AD gibi görünmeyen biçim karakterleri dahil) normal boşluk sayılır, art arda gelenler teke iner; baştaki ve sondaki atılır. Boşsa E1. 1000 karakterden uzunsa E14.
2. `=`, parantez, köşeli ya da süslü parantez varsa E2a. Sonra `-`, `−` (U+2212), `–` (U+2013) ya da başka bir tire varsa: `^` işaretinden hemen sonraysa E3a, değilse E3.
3. `+` çevresindeki boşluk silinir. Geriye boşluk kaldıysa E2.
4. `+` varsa ve terimlerden biri `0x` / `0b` ile başlıyorsa E4a. Metin `0x` / `0b` ile başlıyorsa kalan basamaklar denetlenir: E4 / E5.
5. Yalnızca `[0-9]` ise onluktur. En az iki basamaklı ve yalnızca 0/1 içeriyorsa **her zaman** N notu düşülür.
6. `x`, `X` ya da `+` içeriyorsa polinomdur. Denetim sırası: eksik terim E6, geçersiz terim E7, üs E8, tekrar E9. `0` terimi tekrar sayılmaz.
7. Hiçbiri değilse E10. Metin yalnızca onaltılık basamaklardan oluşuyor ve 63 bite sığıyorsa E10a: ön eki unutulan onaltılık sayı en sık yapılan yanlıştır; genel örnekler yerine doğrusu yazılır. Sığmayan sayı önerilmez, önerilen metin de reddedilirdi. Sayı 63 bitten büyükse E11.

İletide girdiden alınan metin 40 karakterden uzunsa ilk 40 karakteri ve `…` yazılır; yoksa yapıştırılan uzun bir metnin iletisi ekranları pencerenin dışına iterdi.

| Kod | İleti (tırnak içindeki örnek, girdiden gelir) |
|---|---|
| E1 | `Girdi boş. Polinom (x^3+x+1), onaltılık (0xB), ikilik (0b1011) ya da onluk (11) yaz.` |
| E2 | `"1 2" içinde boşluk var. Boşluk yalnızca + işaretinin çevresinde olabilir.` |
| E2a | `"f(x) = x^4 + x + 1" okunamadı: eşittir işareti ve parantez yazılmaz. Yalnızca değeri yaz, örneğin x^3+x+1 ya da 0xB.` |
| E3 | `"0x-5" içinde eksi işareti var. Elemanlar negatif olmaz; GF(2) üzerinde çıkarma yerine + yazılır.` |
| E3a | `"x^-1" okunamadı: üs negatif olamaz. Üs 0 ile 62 arasında olmalı.` |
| E4 | `"0xG1" okunamadı: 0x ön ekinden sonra en az bir basamak olmalı; yalnızca 0-9 ve A-F kullanılır.` |
| E4a | `"0x1+x" okunamadı: 0x ve 0b ile yazılan sayı + ile toplanmaz. Ya bir polinom (x^3+x+1) ya da tek bir sayı (0xB) yaz.` |
| E5 | `"0b12" okunamadı: 0b ön ekinden sonra en az bir basamak olmalı; yalnızca 0 ve 1 kullanılır.` |
| E6 | `"x++1" içinde eksik terim var. Her + işaretinin iki yanında bir terim olmalı.` |
| E7 | `"2x" geçersiz terim. Terimler 0, 1, x ya da x^k biçiminde olmalı.` |
| E7a | `"2" bir polinomun terimi olamaz: katsayılar yalnızca 0 ya da 1 olur. Onluk sayı + ile toplanmaz, tek başına yazılır.` |
| E8 | `"x^63" üssü çok büyük. Üs en çok 62 olabilir.` |
| E9 | `"x" terimi ikinci kez geçiyor. GF(2) üzerinde iki eş terim birbirini götürür; ikisini de sil ya da yanlış yazılan üssü düzelt.` (tırnakta ikinci yazılan durur: `x+x^1` için `"x^1"`) |
| E10 | `"zz" okunamadı. Polinom (x^3+x+1), onaltılık (0xB), ikilik (0b1011) ya da onluk (11) yaz.` |
| E10a | `"F" okunamadı. Onaltılık için 0xF yaz.` (önerilen değer ekrandaki hex yazımıdır: `00ab` için `0xAB`) |
| E11 | `"9223372036854775808" çok büyük: derecesi 63, en çok 62 olabilir.` |
| E12 | `x⁴ + x (0x12) bu cismin elemanı değil: derecesi 4, en çok 3 olabilir.` (yalnızca eleman beklenen yerde; polinomun yazımı 40 karakteri geçerse yalnızca hex yazılır; N notu varsa sonuna eklenir) |
| E13 | `Sabit polinom kullanılamaz; f(x) en az birinci dereceden olmalı.` (f(x) ve Rabin kutuları) |
| E14 | `Girdi çok uzun: 1200 karakter var, en çok 1000 olabilir.` |
| N | `"1011" onluk sayı olarak okundu. İkilik için 0b1011 yaz.` |

| Girdi | Sonuç | Girdi | Sonuç |
|---|---|---|---|
| `x^4+x+1`, `x⁴+x+1`, ` x^4 + x + 1 `, `X^4+X+1`, `1+x+x^4` | 0x13 | `1 2`, `x^1 0`, `x ^2`, `0x1 3` | E2 |
| `0x13`, `0X13`, `0b10011`, `19` | 0x13 | `0x-5`, `-5`, `x^2-1`, `x^2 - 1`, `−3`, `–3`, `—3` / `x^-1`, `x^ −1` | E3 / E3a |
| `0`, `1`, `x`, `x^0`, `x⁰`, `x^1` | 0, 1, 2, 1, 1, 2 | `0x`, `0xG1` / `0x+5`, `0x1+1`, `0x1 + x`, `x+0x1`, `0b1+x` | E4 / E4a |
| `x+0`, `0+0`, `007` | 2, 0, 7 | `0b`, `0b12` / `f(x)=x+1`, `x + 1 (0x3)`, `x^{4}`, `[1]` | E5 / E2a |
| `x^62`, `x⁶²` | 0x4000000000000000 | `+x`, `x+`, `x++1` | E6 |
| `0x7FFFFFFFFFFFFFFF`, `9223372036854775807` | 2⁶³ − 1 | `2x`, `x2`, `x^`, `x²3`, `x^²`, `x*x+1` / `5+3`, `1 + 2`, `x+10` | E7 / E7a |
| `x²³` | 0x800000 | `x^63`, `x⁶³`, `x^99999999999` | E8 |
| `1011` | 1011 + N | `x+x`, `x^1+x`, `1+1`, `1+x^0` | E9 |
| `10`, `00` | 10 + N, 0 + N | `zz`, `3.5`, `1,2`, `²`, `٣`, `F0000000000000000` | E10 |
| | | `F`, `f`, `abc`, `12a`, `00ab`, `7FFFFFFFFFFFFFFF` | E10a |
| boş, yalnızca boşluk | E1 | `9223372036854775808`, `0x8000000000000000` | E11 |

### 4.2 Matris

1. Satırlar yeni satır (her tür satır sonu: `\n`, `\r\n`, `\r`, U+000B, U+2028 …) **ya da** `;` ile ayrılır. Kutuya yapıştırılan satır sonlarının hepsi `\n` olur. Yapıştırılan metin 1000 satırdan uzunsa art arda gelen boş satırları teke iner ve ilk 1000 satırı alınır; yoksa Excel'den kopyalanan bütün bir sütun (1.048.576 satır) pencereyi dondururdu. Sonuç değişmez: kalan satırlar da sınırı aşar. Boş metin satırı atlanır; metin satırının sonundaki tek `;` yok sayılır; `;` ile ayrılan boş satır hatadır. `;` çevresindeki boşluk ve sekme yalnızca boşluktur. Yalnızca sekmeden oluşan satır boş sayılmaz: Excel'in boş satırıdır, hatası söylenir.
2. `+` çevresindeki boşluk ayraç değildir. Hiçbir eleman `+` ile başlayamadığı için `x +1` yalnızca x + 1 olabilir.
3. Ayraç her matris satırı için ayrı seçilir. Satırda virgül varsa ayraç **yalnızca** virgüldür. Virgül yoksa ve sekme varsa ayraç **yalnızca** sekmedir: Excel hücreleri sekmeyle ayırır, boş hücre böyle fark edilir. İkisi de yoksa ayraç boşluktur.
4. Boyut sınırı (16) hücreler okunmadan denetlenir. Sonra her hücre 4.1 kurallarıyla okunur ve etkin cismin elemanı olmalıdır. En son satır uzunlukları karşılaştırılır.
5. İletideki satır numarası metin satırını değil **matris** satırını sayar (atlanan boş satırlar sayılmaz).

| Girdi (m = 4, `⏎` yeni satır, `⇥` sekme) | Sonuç |
|---|---|
| `1 2⏎3 4`, `1 2;3 4`, `1 2;⏎3 4;`, `1,2⏎3,4`, `1, 2⏎3, 4`, `1 2⏎⏎3 4⏎`, `1⇥2⏎3⇥4`, `1 2\r\n3 4` | [1 2 / 3 4] |
| `1, 2; 3 4`, `1⇥2;⇥3⇥4`, `1⇥2;3, 4` | [1 2 / 3 4] |
| `1⇥2;⇥` | [1 2] |
| `x +1` | [3] (1 × 1) |
| `x + 1 x^2`, `x+1, x^2` | [3 4] |
| `x^1 0` | [2 0] |
| `10 11` | [10 11] + `"10" gibi değerler onluk okundu. İkilik için 0b10 yaz.` (tırnakta böyle okunan ilk değer durur) |
| `1⇥⇥2; 3, 4` | `A matrisi, 1. satır, 2. sütun: değer yok.` |
| `1⇥2⏎⇥⏎3⇥4` | `A matrisi, 2. satır, 1. sütun: değer yok.` |
| `x + + 1` | `A matrisi, 1. satır, 1. sütun: ` + E6 (`"x + + 1"`) |
| 1000 karakterden uzun hücre | `A matrisi, 1. satır, 1. sütun: ` + E14 |
| `1,,2`, `1⇥⇥2` / `1,2,` / `,1` | `A matrisi, 1. satır, 2. sütun: değer yok.` / 3. sütun / 1. sütun |
| `1, 2 3`, `1⇥2 3` | `A matrisi, 1. satır, 2. sütun: ` + E2 (`"2 3"`) |
| `1 -2` | `A matrisi, 1. satır, 2. sütun: ` + E3 (`"-2"`) |
| `1 x^4` | `A matrisi, 1. satır, 2. sütun: ` + E12 |
| `1 2⏎⏎3 zz` | `A matrisi, 2. satır, 2. sütun: ` + E10 (`"zz"`) |
| `1 F` | `A matrisi, 1. satır, 2. sütun: ` + E10a (`"F"`, `0xF`) |
| `1 2;;3 4` / `;1 2` / `1 2⏎;⏎3 4` | `A matrisi, 2. satır boş.` / `A matrisi, 1. satır boş.` / `A matrisi, 2. satır boş.` |
| `1 2⏎3` | `A matrisi: 1. satırda 2, 2. satırda 1 eleman var; satırlar eşit uzunlukta olmalı.` |
| boş | `A matrisi boş. En az bir satır yaz.` |
| 17 satır / 17 sütun | `A matrisi çok büyük: 17 satır var, en çok 16 olabilir.` / `… 17 sütun var, …` |
| A 2 × 3, B 2 × 2 | `Boyutlar uyumsuz: A 2 × 3, B 2 × 2. A matrisinin sütun sayısı (3), B matrisinin satır sayısına (2) eşit olmalı.` |

### 4.3 Cisim ve "Git" kutuları

Tam sayı kutuları, kenar boşlukları atıldıktan sonra yalnızca `[0-9]+` kabul eder (`+4` ve `٤` reddedilir).

| f(x) | Sonuç |
|---|---|
| `x^4+x+1` | kabul, m = 4 |
| `x` ya da `x+1` | kabul, m = 1 |
| `11` | x³ + x + 1 + N, kabul, m = 3 |
| `x^63` | `"x^63" üssü çok büyük. Üs en çok 62 olabilir.` |
| `x^4+1` | `x⁴ + 1 indirgenebilir; cisim kurmaz.` + Rabin bağlantısı (`Nedenini göster`) |
| `1` | E13 |

- Her ret şu cümleyle biter: `Etkin cisim değişmedi: GF(2⁴).` Etkin f(x) zaten solda yazar. Reddedilen polinomun yazımı 40 karakteri
  geçerse hex yazılır; yoğun bir polinom birkaç satır tutar ve sonucu ekrandan iter.
- f(x) kutusunun iletisi altında durur; hatalı kutu kırmızı çerçeve alır. Cisim kabul edilirken N notu da bu satıra yazılır.
- Kuvvet tablosunun "Git" kutusu boş, `abc`, `16`, `4.5`, `-3`, `+4` için: `Üs, 0 ile 15 arasında bir tam sayı olmalı.`
  1000 karakterden uzun metin için E14 yazılır.

## 5. Metin kuralları

- **M1** Değişken bir sayıdan ya da polinomdan sonra Türkçe ek gelmez: "derecesi 62 olan", "k = 3 değerini bölen". Ek üreten kod yazılmaz.
  Ek yalnızca sabit harflerden sonra serbesttir: "x'in kuvvetleri", "n'nin asal bölenleri".
- **M2** ASCII Türkçe ("icin", "carpim") hiçbir yerde geçmez.
- **M3** Hiçbir metin sığmadığı için `…` ile kesilmez (iletideki uzun alıntı bilerek kısaltılır, 4.1). Uzun metin sarılır, tablo yatay kayar.
  Sağda görünmeyen içerik varken kenar solar ve `›` çıkar: yarım kalan x² + x + 1, x² + x diye okunmasın.
- **M4** Rabin açıklaması yalnızca kanıtlananı söyler. Metinlerde n ve k yerine değerleri yazılır (`n = 5 değerini`, M1); ikinci adımda
  birden çok k kaldıysa ilki yazılır. Derecesinden söz edilen çarpan her zaman **indirgenemez** çarpandır: x⁴ + x üçüncü adımı geçer, ama
  indirgenebilir x³ + x² + x çarpanının derecesi 4 değerini bölmez.
  - *n = 1:* `Birinci dereceden bir polinom, daha küçük dereceli iki polinomun çarpımı olamaz: f indirgenemez.`
  - *İki denetim de geçti:* `Üçüncü adıma göre her indirgenemez çarpanın derecesi n değerini böler ve çarpanlar tekrar etmez. İkinci adıma göre derecesi n değerinden küçük olan böyle bir çarpan yok. İkisi birlikte: f indirgenemez.`
  - *İkinci adım kaldı:* `f polinomunun, derecesi k değerini bölen en az bir indirgenemez çarpanı var: f indirgenebilir.`
  - *İkinci geçti, üçüncü kaldı:* `İkinci adıma göre derecesi n değerini bölen küçük bir indirgenemez çarpan yok; bu tek başına f indirgenemez demek değildir. f indirgenemez olsaydı üçüncü adım sağlanırdı; sağlanmadı. Demek ki f polinomunun, derecesi n değerini bölmeyen indirgenemez çarpanları var: f indirgenebilir.`

## 6. Ölçülebilir hedefler

| İşlem (değişiklikten yerleşim sonuna, ısınmış JVM) | Eski sürüm | Hedef | Testte kesin sınır |
|---|---|---|---|
| Çarpım ekranında bir tuş, m = 62 | – | ≤ 50 ms | 1 sn |
| Matris 16 × 16, bir tuş, her m | 30 sn (m = 8) | ≤ 250 ms | 2 sn |
| Matris 32 × 32, bir tuş, her m (sınır artırılırsa) | – | ≤ 400 ms | 2 sn |
| Cisim değişimi, dört ekran, her m | 16–17 sn (m = 12) | ≤ 500 ms | 2 sn |
| Tabloda tekerlek adımı | – | ≤ 16 ms | – |
| Ekran başına düğüm sayısı, 980 × 680, açılış girdileriyle | 120.000'e kadar | – | ≤ 2.500 |
| 32 × 32 matrisin düğüm sayısı | – | – | ≤ 4.000 |

Asıl koruma düğüm sayısıdır; makine hızına bağlı değildir. Pencere büyüdükçe görünen satır, dolayısıyla düğüm artar; bu yüzden sınır
sabit bir sahne boyu için verilir.

## 7. Giderilecek kusurlar (eski sürüm)

| # | Kusur |
|---|---|
| K1 | m ≥ 10'da kuvvetler listesinin sol tarafı `… …` görünüyor |
| K2 | m > 12 için elemanlar üretilmiyor |
| K3 | f(x) = x için "x^1 = 1, f primitif" deniyor |
| K4 | Uzun açıklamalar `…` ile kesiliyor |
| K5 | `1 2` → 12, `x^1 0` → x^10 okunuyor |
| K6 | m = 62'de "Çarp" düğmesi `…` oluyor, sonuç ekrana sığmıyor |
| K7 | Matriste `x +1` sessizce iki eleman okunuyor |
| K8 | Matriste `1 2;3 4` 1×4 okunuyor; `1,,2` fark edilmiyor |
| K9 | Sonuç matrisi ekranın dışında kalıyor |
| K10 | Arayüz saniyelerce donuyor |
| K11 | Cisim değişince eski sonuç ekranda kalıyor |
| K12 | Ret sonrası hangi cismin geçerli olduğu söylenmiyor |
| K13 | Testler yalnızca ekrana yazıyor |
| K14 | Matematik, ayrıştırma ve arayüz aynı sınıfta; kod iki yerde kopya |
| K15 | README koda uymuyor, Java sürümünü yazmıyor |
| K16 | Rabin açıklaması "Adım 2 geçti, küçük dereceli çarpan yok" diyor (karşı örnek x⁵ + x⁴ + 1) |
| K17 | Derleme aracı yok |
| K18 | Türkçe ek hataları ("62'e"), ASCII Türkçe karışık |
| K19 | Ön eksiz `1011` onluk okunuyor, uyarı her zaman çıkmıyor |
| K20 | `0x-5` için "Değer çok büyük" deniyor |

## 8. Kapsam dışı

m > 62; GF(p^m), p > 2; bölme, ters eleman, determinant; m > 16 için ayrık logaritma; dosyaya kaydetme; koyu tema;
başka dil; kurulum sihirbazı (MSI); macOS/Linux paketi; CI sunucusu.
