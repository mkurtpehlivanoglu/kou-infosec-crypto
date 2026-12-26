"""BAŞLIK: Polinom indirgenemez mi? (Rabin testi)

n. dereceden f polinomu GF(2) üzerinde indirgenemezdir ancak ve ancak:
  1) n'nin her asal böleni q için  obeb(f, x^(2^(n/q)) + x) = 1
  2) x^(2^n) = x (mod f)

Neden işe yarar: x^(2^k) + x, derecesi k'yi bölen BÜTÜN indirgenemez polinomların
çarpımıdır. 1. koşul f'nin küçük dereceli çarpanı olmadığını, 2. koşul da
f'nin x^(2^n) + x'i böldüğünü gösterir.
"""

from dataclasses import dataclass

from algoritmalar.carpim import carp
from algoritmalar.polinom import bol, derece, metne_cevir, mod, obeb

X = 0b10  # x polinomu


def asal_bolenler(n: int) -> list[int]:
    """n'nin farklı asal bölenleri: 12 -> [2, 3]."""
    bolenler, q = [], 2
    while n > 1:
        if n % q == 0:
            bolenler.append(q)
            while n % q == 0:
                n //= q
        q += 1
    return bolenler


def x_ussu(k: int, f: int) -> int:
    """x^(2^k) mod f: x'ten başla, k kez karesini al."""
    sonuc = mod(X, f)
    for _ in range(k):
        sonuc = carp(sonuc, sonuc, f)
    return sonuc


@dataclass
class ObebAdimi:
    asal: int     # q
    k: int        # n / q
    h: int        # x^(2^k) + x  (mod f)
    obeb: int     # obeb(f, h); 1 olmalı


@dataclass
class RabinSonucu:
    f: int
    n: int
    asallar: list[int]
    obeb_adimlari: list[ObebAdimi]
    son_deger: int            # x^(2^n) mod f; x'e eşit olmalı
    kosul1: bool              # bütün obeb'ler 1 mi
    kosul2: bool              # x^(2^n) = x (mod f) mi

    @property
    def indirgenemez(self) -> bool:
        return self.kosul1 and self.kosul2


def rabin_testi(f: int) -> RabinSonucu:
    """Rabin testini çalıştırır ve bütün ara sonuçları döndürür."""
    n = derece(f)
    if n < 1:  # 0 ve 1 sabittir, indirgenemez sayılmaz
        return RabinSonucu(f, n, [], [], 0, False, False)
    asallar = asal_bolenler(n)
    adimlar = []
    for q in asallar:
        k = n // q
        h = x_ussu(k, f) ^ mod(X, f)
        adimlar.append(ObebAdimi(q, k, h, obeb(f, h)))
    son = x_ussu(n, f)
    kosul1 = all(a.obeb == 1 for a in adimlar)
    kosul2 = son == mod(X, f)
    return RabinSonucu(f, n, asallar, adimlar, son, kosul1, kosul2)


def indirgenemez_mi(f: int) -> bool:
    return rabin_testi(f).indirgenemez


def indirgenemezler(m: int) -> list[int]:
    """Derecesi m olan bütün indirgenemez polinomlar, küçükten büyüğe."""
    return [f for f in range(2 ** m, 2 ** (m + 1)) if indirgenemez_mi(f)]


def carpanlara_ayir(f: int) -> list[int]:
    """f'nin indirgenemez çarpanları (deneme bölmesi). Sadece göstermek içindir."""
    carpanlar, d = [], 2
    while derece(f) >= 1:
        if 2 * derece(d) > derece(f):   # daha küçük çarpan kalmadı: f'nin kendisi
            carpanlar.append(f)
            break
        if mod(f, d) == 0:
            carpanlar.append(d)
            f = bol(f, d)
        else:
            d += 1
    return carpanlar


if __name__ == "__main__":
    for f in (0b10011, 0b10101, 0x11B, 0b100000001):
        durum = "indirgenemez" if indirgenemez_mi(f) else "indirgenebilir"
        print(f"{metne_cevir(f):28} {durum:15}", " * ".join(f"({metne_cevir(c)})" for c in carpanlara_ayir(f)))
