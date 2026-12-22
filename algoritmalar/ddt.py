"""BAŞLIK: DDT - Fark Dağılım Tablosu (diferansiyel kriptanaliz).

Soru: Girişi dx kadar değiştirirsem çıkış dy kadar kaç kez değişir?
    DDT[dx][dy] = S(x) XOR S(x XOR dx) = dy  eşitliğini sağlayan x sayısı

Saldırgan büyük değer arar, çünkü o fark yüksek olasılıkla oluşur.
Bu yüzden iyi bir S-kutusunda en büyük değer (dx = 0 satırı hariç) KÜÇÜK olmalıdır.
x ile x XOR dx aynı farkı verdiği için değerler çifttir; en küçük olabilecek üst değer 2'dir.
"""

from dataclasses import dataclass


def ddt_olustur(s: list[int]) -> list[list[int]]:
    n = len(s)
    ddt = [[0] * n for _ in range(n)]
    for dx in range(n):
        for x in range(n):
            dy = s[x] ^ s[x ^ dx]
            ddt[dx][dy] += 1
    return ddt


def en_buyuk_ddt(ddt: list[list[int]]) -> int:
    """dx = 0 satırı hariç en büyük değer (fark yoksa çıkış da değişmez, o satır bilgi vermez)."""
    return max(max(satir) for satir in ddt[1:])


@dataclass
class DdtAdimi:
    x: int
    x2: int        # x XOR dx
    sx: int
    sx2: int
    fark: int      # S(x) XOR S(x XOR dx)
    sayildi: bool  # fark == dy mi


def ddt_adimlari(s: list[int], dx: int, dy: int) -> list[DdtAdimi]:
    """DDT[dx][dy] hücresinin nasıl sayıldığını gösterir."""
    return [DdtAdimi(x, x ^ dx, s[x], s[x ^ dx], s[x] ^ s[x ^ dx], s[x] ^ s[x ^ dx] == dy)
            for x in range(len(s))]


if __name__ == "__main__":
    from algoritmalar.cisim import GF2m
    from algoritmalar.sbox import sbox_olustur

    tablo = ddt_olustur(sbox_olustur(GF2m("x^3+x+1"), "x^-1").tablo)
    print("GF(2^3), S(x) = x^-1 için DDT (satır dx, sütun dy):")
    for satir in tablo:
        print("  ", *satir)
    print("En büyük değer:", en_buyuk_ddt(tablo))
