"""BAŞLIK: Kullanıcının haritalama fonksiyonuna göre S-kutusu oluşturma.

S-kutusu bir tablodur: her x girişi için S(x) çıkışını tutar. Burada S(x),
kullanıcının yazdığı ifadenin GF(2^m) içinde hesaplanmasıyla bulunur.

Yazılabilenler:
    x            değişken
    5 0x5 0b101  sabitler (GF(2^m) elemanı)
    g            cismin üreteci
    + -          ikisi de XOR
    * ya da yan yana yazma (2x, gx, 3(x+1))
    ^ ya da **   tam sayı üs, negatif olabilir (x^-1 = ters)
    ters(...)    çarpmaya göre ters
    ( )          parantez
"""

import re
from dataclasses import dataclass

from algoritmalar.cisim import GF2m
from algoritmalar.polinom import ust_simge_cevir

PARCA = re.compile(r"\s*(0x[0-9a-f]+|0b[01]+|(?!0[xb])[0-9]+|ters|inv|[a-zα]|\*\*|[-+*^()])", re.IGNORECASE)
MAKS_UZUNLUK = 200
MAKS_DERINLIK = 30


@dataclass
class SKutusu:
    ifade: str
    tablo: list[int]   # tablo[x] = S(x)
    birebir: bool      # her çıkış tam bir kez mi geliyor (tersi alınabilir mi)


def parcala(ifade: str) -> list[str]:
    """'2x^-1 + 1' -> ['2', 'x', '^', '-', '1', '+', '1']"""
    ifade = ust_simge_cevir(ifade).strip()
    if not ifade:
        raise ValueError("Haritalama fonksiyonu boş. Örnek: x^-1")
    if len(ifade) > MAKS_UZUNLUK:
        raise ValueError(f"Fonksiyon çok uzun (en fazla {MAKS_UZUNLUK} karakter).")
    parcalar, konum = [], 0
    while konum < len(ifade):
        eslesme = PARCA.match(ifade, konum)
        if not eslesme:
            raise ValueError(f"Fonksiyonda tanınmayan karakter: '{ifade[konum:].strip()[0]}'")
        parcalar.append("^" if eslesme[1] == "**" else eslesme[1].lower())
        konum = eslesme.end()
    return parcalar


def sayi_oku(parca: str) -> int:
    taban = {"0x": 16, "0b": 2}.get(parca[:2], 10)
    return int(parca, taban)


class Hesaplayici:
    """İfadeyi tek bir x değeri için hesaplar.

    İşlem önceliği için her seviye bir alttakini çağırır:
        toplam -> carpim -> us -> tekil
    Yani önce parantez ve sayılar, sonra üs, sonra çarpma, en son toplama yapılır.
    """

    def __init__(self, parcalar: list[str], cisim: GF2m, x: int) -> None:
        self.parcalar, self.cisim, self.x = parcalar, cisim, x
        self.konum = 0
        self.derinlik = 0

    def siradaki(self) -> str:
        """Sıradaki parçaya bakar ama ilerlemez; parça bittiyse boş metin."""
        return self.parcalar[self.konum] if self.konum < len(self.parcalar) else ""

    def al(self) -> str:
        parca = self.siradaki()
        if not parca:
            raise ValueError("Fonksiyon yarım kalmış.")
        self.konum += 1
        return parca

    def bekle(self, beklenen: str) -> None:
        parca = self.al()
        if parca != beklenen:
            raise ValueError(f"'{beklenen}' bekleniyordu, '{parca}' yazılmış.")

    def hesapla(self) -> int:
        sonuc = self.toplam()
        if self.siradaki():
            raise ValueError(f"Fonksiyonda beklenmeyen parça: '{self.siradaki()}'")
        return sonuc

    def toplam(self) -> int:
        sonuc = self.carpim()
        while self.siradaki() in ("+", "-"):
            self.al()
            sonuc = self.cisim.topla(sonuc, self.carpim())
        return sonuc

    def carpim(self) -> int:
        sonuc = self.isaretli()
        while self.siradaki() == "*" or self.siradaki() == "(" or self.siradaki().isalpha():
            if self.siradaki() == "*":
                self.al()
            sonuc = self.cisim.carp(sonuc, self.isaretli())
        return sonuc

    def isaretli(self) -> int:
        while self.siradaki() in ("+", "-"):   # GF(2^m)'de -a = a, işaret bir şey değiştirmez
            self.al()
        return self.us()

    def us(self) -> int:
        taban = self.tekil()
        if self.siradaki() != "^":
            return taban
        self.al()
        parantez = self.siradaki() == "("
        if parantez:
            self.al()
        negatif = self.siradaki() == "-"
        if self.siradaki() in ("+", "-"):
            self.al()
        sayi = self.al()
        if not sayi[0].isdigit():
            raise ValueError(f"Üs tam sayı olmalı, '{sayi}' yazılmış.")
        if parantez:
            self.bekle(")")
        if self.siradaki() == "^":
            raise ValueError("Art arda üs belirsiz, parantez kullan: (x^2)^3")
        us = sayi_oku(sayi)
        return self.cisim.us(taban, -us if negatif else us)

    def tekil(self) -> int:
        parca = self.al()
        if parca == "x":
            return self.x
        if parca in ("g", "a", "α"):
            return self.cisim.uretec
        if parca in ("ters", "inv"):
            self.bekle("(")
            return self.cisim.ters(self.parantez_ici())
        if parca == "(":
            return self.parantez_ici()
        if parca[0].isdigit():
            sabit = sayi_oku(parca)
            if sabit >= self.cisim.boyut:
                raise ValueError(f"{parca} sabiti GF(2^{self.cisim.m}) elemanı değil "
                                 f"(en fazla {self.cisim.boyut - 1}).")
            return sabit
        raise ValueError(f"Fonksiyonda beklenmeyen parça: '{parca}'")

    def parantez_ici(self) -> int:
        self.derinlik += 1
        if self.derinlik > MAKS_DERINLIK:
            raise ValueError("Çok fazla iç içe parantez var.")
        sonuc = self.toplam()
        self.bekle(")")
        self.derinlik -= 1
        return sonuc


def sbox_olustur(cisim: GF2m, ifade: str) -> SKutusu:
    """Her x için S(x)'i hesaplar ve tabloya yazar."""
    parcalar = parcala(ifade)
    tablo = [Hesaplayici(parcalar, cisim, x).hesapla() for x in cisim.elemanlar()]
    birebir = len(set(tablo)) == len(tablo)   # tekrar eden çıkış yoksa birebirdir
    return SKutusu(ifade.strip(), tablo, birebir)


if __name__ == "__main__":
    for fonksiyon in ("x^-1", "x^3", "2x^-1 + 1"):
        s = sbox_olustur(GF2m("x^4+x+1"), fonksiyon)
        print(f"S(x) = {fonksiyon:10} {s.tablo}  birebir: {'evet' if s.birebir else 'hayır'}")
