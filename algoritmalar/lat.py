"""BAŞLIK: LAT - Doğrusal Yaklaşım Tablosu (doğrusal kriptanaliz).

Soru: Girişin a ile seçilen bitlerinin XOR'u, çıkışın b ile seçilen bitlerinin
XOR'una kaç kez eşit oluyor?
    LAT[a][b] = (a.x = b.S(x) eşitliğini sağlayan x sayısı) - N/2

Rastgele bir kutuda eşitlik yarı yarıya tutar, yani değer 0'a yakındır.
0'dan uzak değer (artı ya da eksi) saldırgana doğrusal bir ilişki verir.
"""

from dataclasses import dataclass


def parite(a: int) -> int:
    """a'nın 1 olan bitlerinin sayısı tekse 1, çiftse 0 (bitlerinin XOR'u)."""
    return a.bit_count() & 1


def lat_hucresi(s: list[int], a: int, b: int) -> int:
    """Tek bir hücre, doğrudan tanımdan."""
    n = len(s)
    esit = sum(parite(a & x) == parite(b & s[x]) for x in range(n))
    return esit - n // 2


def walsh_hadamard(v: list[int]) -> list[int]:
    """Hızlı Walsh-Hadamard dönüşümü.

    Sonuçtaki a. değer = toplam( v[x] * (-1)^(a.x) ).  İkişer ikişer toplam ve
    fark alarak, hepsini tek tek toplamaya göre çok daha hızlı hesaplar.
    """
    v, adim = list(v), 1
    while adim < len(v):
        for bas in range(0, len(v), 2 * adim):
            for i in range(bas, bas + adim):
                v[i], v[i + adim] = v[i] + v[i + adim], v[i] - v[i + adim]
        adim *= 2
    return v


def lat_olustur(s: list[int]) -> list[list[int]]:
    """Bütün tablo.

    Her hücreyi tanımdan saymak N^3 işlem ister (m = 8 için yaklaşık 16,7 milyon).
    Bunun yerine her b sütununu tek Walsh-Hadamard dönüşümüyle buluyoruz:
        dönüşüm[a] = (eşit olanlar) - (eşit olmayanlar) = 2 * LAT[a][b]
    """
    n = len(s)
    lat = [[0] * n for _ in range(n)]
    for b in range(n):
        isaretler = [-1 if parite(b & s[x]) else 1 for x in range(n)]
        for a, deger in enumerate(walsh_hadamard(isaretler)):
            lat[a][b] = deger // 2
    return lat


def en_buyuk_lat(lat: list[list[int]]) -> int:
    """[0][0] hücresi hariç mutlak değerce en büyük sapma."""
    return max(abs(deger) for a, satir in enumerate(lat) for b, deger in enumerate(satir) if a or b)


def dogrusalsizlik(lat: list[list[int]]) -> int:
    """N/2 - en büyük sapma. Büyük olması iyidir, 0 ise kutu doğrusal bir ilişki içerir."""
    return len(lat) // 2 - en_buyuk_lat(lat)


@dataclass
class LatAdimi:
    x: int
    sx: int
    sol: int     # a.x
    sag: int     # b.S(x)
    esit: bool


def lat_adimlari(s: list[int], a: int, b: int) -> list[LatAdimi]:
    """LAT[a][b] hücresinin nasıl sayıldığını gösterir."""
    adimlar = []
    for x in range(len(s)):
        sol, sag = parite(a & x), parite(b & s[x])
        adimlar.append(LatAdimi(x, s[x], sol, sag, sol == sag))
    return adimlar


if __name__ == "__main__":
    from algoritmalar.cisim import GF2m
    from algoritmalar.sbox import sbox_olustur

    tablo = lat_olustur(sbox_olustur(GF2m("x^3+x+1"), "x^-1").tablo)
    print("GF(2^3), S(x) = x^-1 için LAT (satır a, sütun b):")
    for satir in tablo:
        print("  ", *(f"{deger:3}" for deger in satir))
    print("En büyük sapma:", en_buyuk_lat(tablo), "  doğrusalsızlık:", dogrusalsizlik(tablo))
