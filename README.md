# G2FM

GF(2^m) sonlu cisimlerinde eleman üreten, iki elemanı ve iki matrisi çarpan, her sonucu adım adım gösteren bir masaüstü uygulaması.
Java ve JavaFX ile yazılmıştır.

Kullanıcı bir indirgenemez polinom f(x) girer; bütün hesaplar bu polinomla kurulan cisimde yapılır.

Arayüz Türkçe ve İngilizcedir; dil, sekme satırının sağındaki küçük `TR` ve `EN` düğmeleriyle değişir. Uygulama Türkçe açılır.

| Görev | Hesap | Ekran |
|---|---|---|
| Cismin elemanlarını üretmek | `GaloisField.elementAt` | Elemanlar |
| İki elemanı çarpmak | `GaloisField.multiply`, içinde `Polynomial.timesMod` | Çarpım |
| İki matrisi çarpmak | `MatrixProduct.of` | Matris çarpımı |
| f(x) indirgenemez mi? | `RabinReport` | İndirgenemezlik (Rabin) |

![Çarpım ekranı: AES cisminde 0x57 · 0x83 = 0xC1 ve adımları](docs/ekran.png)

## Çalıştırma

Yalnızca **JDK 21** gerekir. Gradle ayrıca kurulmaz; ilk çalıştırmada kendisi iner, bunun için internet gerekir.

| İş | Komut |
|---|---|
| Uygulamayı açmak | `.\gradlew.bat run` |
| Bütün testler | `.\gradlew.bat test` |
| Java kurulu olmayan bilgisayar için paket | `.\gradlew.bat appImage` |

Paket `build\dist\G2FM` klasörüne yazılır; içindeki `G2FM.exe` çift tıklanarak açılır. Klasör bir bütündür, birlikte kopyalanır.

Testler gerçek arayüz denetimlerini kurar, bu yüzden Windows masaüstü oturumu ister. Testte görünen "Unsupported JavaFX
configuration" uyarısı zararsızdır.

## Girdi yazımı

Her kutuya dört yazımdan biri girilebilir:

| Yazılan | Okunan | Not |
|---|---|---|
| `x^3+x+1` | `0xB` | Polinom; `x³` yazımı ve büyük `X` de olur |
| `0x57` | `0x57` | Onaltılık |
| `0b1011` | `0xB` | İkilik |
| `11` | `0xB` | Ön eksiz sayı onluktur |
| `1011` | `0x3F3` | Bu da onluktur; uygulama bunu not olarak hatırlatır |

Matriste satırlar yeni satırla ya da `;` ile, elemanlar boşlukla, virgülle ya da sekmeyle ayrılır: `1 2; 3 4`. Excel'den kopyalanan
hücreler olduğu gibi yapıştırılabilir.

Denemek için: f(x) = `0x11B` (AES cismi, m = 8), a = `0x57`, b = `0x83`. Sonuç `0xC1` çıkar; bu, AES standardındaki örnektir.

## Kodun düzeni

Bağımlılık tek yönlüdür: `ui → text → math`. Bunu `SourceRulesTest` denetler.

| Paket | İşi | Başlangıç için |
|---|---|---|
| `g2fm.math` | Hesap; metin ve ekran bilmez | `Polynomial`, `GaloisField`, `RabinReport` |
| `g2fm.text` | Girdiyi okur, sonucu ve iki dilli (Türkçe, İngilizce) cümleleri yazar | `PolynomialParser`, `Notation`, `Caption` |
| `g2fm.ui` | Yalnızca arayüz | `App`, `MultiplyScreen` |

Sınırlar kodda tek yerde durur; iletiler sayıyı oradan alır, bu tabloyu da `ReadmeTest` koda bağlar:

| Sınır | Değer | Sabit |
|---|---|---|
| En büyük m | 62 | `Polynomial.MAX_DEGREE` |
| Matrisin en çok satır ve sütun sayısı | 16 | `MatrixParser.MAX_SIZE` |
| Bütün elemanların tek tabloda durduğu en büyük m | 16 | `LogTable.MAX_M` |

Matris sınırı sayı değiştirilerek artırılabilir. m sınırı artırılamaz: polinomun katsayıları 64 bitlik bir `long` içinde durur.
