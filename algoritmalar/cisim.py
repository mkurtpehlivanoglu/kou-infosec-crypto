"""BAŞLIK: Girilen indirgenemez polinom altında GF(2^m) elemanlarını üretme.

GF(2^m)'nin elemanları derecesi m'den küçük olan bütün polinomlardır; her
katsayı 0 ya da 1 olduğundan tam 2^m tane vardır: 0, 1, x, x+1, ...

Sıfır dışındaki elemanlar tek bir g elemanının (üreteç) kuvvetleridir:
g^0, g^1, ..., g^(2^m - 2).  x'in kendisi üreteçse P(x)'e "ilkel" denir.
"""

from dataclasses import dataclass

from algoritmalar.carpim import carp
from algoritmalar.polinom import cisim_polinomu_oku, derece, metne_cevir, mod
from algoritmalar.rabin import indirgenemez_mi

MAKS_M = 10  # 2^10 = 1024 eleman; DDT ve LAT 1024 x 1024 olur, daha büyüğü pratik değil


@dataclass
class Eleman:
    deger: int
    ikilik: str
    onaltilik: str
    polinom: str
    kuvvet: int | None   # g^k için k; 0 hiçbir kuvvete eşit değildir
    ters: int            # çarpmaya göre tersi; 0 için 0 kabul edilir


class GF2m:
    """GF(2^m) sonlu cismi."""

    def __init__(self, polinom: str | int) -> None:
        self.p = cisim_polinomu_oku(polinom) if isinstance(polinom, str) else polinom
        self.m = derece(self.p)
        if not 1 <= self.m <= MAKS_M:
            raise ValueError(f"Polinomun derecesi 1 ile {MAKS_M} arasında olmalı; "
                             f"{metne_cevir(self.p)[:60]} polinomunun derecesi {max(self.m, 0)}.")
        if not indirgenemez_mi(self.p):
            raise ValueError(f"{metne_cevir(self.p)} indirgenebilir (çarpanlarına ayrılıyor), cisim oluşturmaz.")
        self.boyut = 2 ** self.m
        self.ilkel_mi = self.mertebe(mod(0b10, self.p)) == self.boyut - 1
        self.uretec = self._uretec_bul()

    def mertebe(self, a: int) -> int:
        """a^k = 1 olan en küçük k > 0. (a = 0 için 0)"""
        if a == 0:
            return 0
        k, deger = 1, a
        while deger != 1:
            deger = self.carp(deger, a)
            k += 1
        return k

    def _uretec_bul(self) -> int:
        """Mertebesi 2^m - 1 olan ilk eleman: kuvvetleri sıfır dışındaki her elemanı verir."""
        for a in range(1, self.boyut):
            if self.mertebe(a) == self.boyut - 1:
                return a
        raise ValueError("Üreteç bulunamadı.")  # gerçek bir cisimde olmaz

    def elemanlar(self) -> list[int]:
        """Bütün elemanlar, değer sırasıyla."""
        return list(range(self.boyut))

    def kuvvetler(self) -> list[int]:
        """g^0, g^1, ..., g^(2^m - 2)."""
        liste, deger = [], 1
        for _ in range(self.boyut - 1):
            liste.append(deger)
            deger = self.carp(deger, self.uretec)
        return liste

    def eleman_tablosu(self, kuvvet_sirasi: bool = False) -> list[Eleman]:
        """Her elemanın bütün gösterimleri."""
        kuvvetler = self.kuvvetler()
        us_tablosu = {deger: k for k, deger in enumerate(kuvvetler)}
        sira = [0] + kuvvetler if kuvvet_sirasi else self.elemanlar()
        return [Eleman(e, self.ikilik(e), self.onaltilik(e), metne_cevir(e),
                       us_tablosu.get(e), self.ters(e)) for e in sira]

    # --- cisim işlemleri ---

    def topla(self, a: int, b: int) -> int:
        return a ^ b

    def carp(self, a: int, b: int) -> int:
        return carp(a, b, self.p)

    def us(self, a: int, n: int) -> int:
        """a^n, kare al ve çarp yöntemiyle. Negatif üs: önce ters alınır."""
        if n < 0:
            a, n = self.ters(a), -n
        sonuc = 1
        while n:
            if n & 1:
                sonuc = self.carp(sonuc, a)
            a = self.carp(a, a)
            n >>= 1
        return sonuc

    def ters(self, a: int) -> int:
        """a^-1 = a^(2^m - 2), çünkü a^(2^m - 1) = 1.  0'ın tersi yoktur, AES gibi 0 alınır."""
        return self.us(a, self.boyut - 2) if a else 0

    # --- yazdırma ---

    def ikilik(self, a: int) -> str:
        return f"{a:0{self.m}b}"

    def onaltilik(self, a: int) -> str:
        return f"0x{a:0{(self.m + 3) // 4}X}"


if __name__ == "__main__":
    cisim = GF2m("x^3+x+1")
    print(f"GF(2^{cisim.m}), P(x) = {metne_cevir(cisim.p)}, üreteç g = {metne_cevir(cisim.uretec)}")
    for e in cisim.eleman_tablosu():
        kuvvet = "-" if e.kuvvet is None else f"g^{e.kuvvet}"
        print(f"  {e.deger}  {e.ikilik}  {kuvvet:4} tersi = {e.ters}   {e.polinom}")
