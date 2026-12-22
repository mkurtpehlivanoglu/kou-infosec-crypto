"""BAŞLIK: GF(2^m) içinde iki elemanın çarpımı (kaydır ve topla).

Fikir: b = x^2 + 1 ise  a*b = a*x^2 + a*1.  Yani b'nin 1 olan her biti için
a'nın kaydırılmış hâlini topluyoruz. Kaydırınca derece m'ye ulaşırsa P(x) ile
XOR'layıp yeniden m bitin içine indiriyoruz (P(x) = 0 kabul ediliyor).
"""

from dataclasses import dataclass

from algoritmalar.polinom import derece, metne_cevir, mod


def carp(a: int, b: int, p: int) -> int:
    """(a * b) mod p."""
    m = derece(p)
    a, b = mod(a, p), mod(b, p)
    sonuc = 0
    while b:
        if b & 1:             # b'nin en sağdaki biti 1 ise a'yı sonuca ekle
            sonuc ^= a
        b >>= 1               # b'nin sıradaki bitine geç
        a <<= 1               # a'yı x ile çarp (bir sola kaydır)
        if a >> m & 1:        # derece m oldu: P(x) ile indirge
            a ^= p
    return sonuc


@dataclass
class CarpimAdimi:
    bit_no: int         # b'nin kaçıncı biti
    bit: int            # o bitin değeri
    a: int              # a * x^bit_no (indirgenmiş)
    sonuc: int          # bu adımdan sonraki ara toplam
    kaydirilmis: int    # a << 1, indirgenmeden önce
    indirgendi: bool    # P(x) ile XOR yapıldı mı


def carpim_adimlari(a: int, b: int, p: int) -> list[CarpimAdimi]:
    """carp() ile aynı işlem; anlatmak için her adımı kaydeder."""
    m = derece(p)
    a, b = mod(a, p), mod(b, p)
    sonuc, adimlar = 0, []
    for i in range(m):
        bit = b >> i & 1
        if bit:
            sonuc ^= a
        kaydirilmis = a << 1
        indirgendi = bool(kaydirilmis >> m & 1)
        adimlar.append(CarpimAdimi(i, bit, a, sonuc, kaydirilmis, indirgendi))
        a = kaydirilmis ^ p if indirgendi else kaydirilmis
    return adimlar


if __name__ == "__main__":
    aes = 0x11B  # x^8 + x^4 + x^3 + x + 1
    print("AES standardındaki örnek: 0x57 * 0x83 =", hex(carp(0x57, 0x83, aes)), "(beklenen 0xc1)")
    print("\nGF(2^3), P = x^3+x+1:  (x^2+1) * (x+1)")
    for adim in carpim_adimlari(0b101, 0b011, 0b1011):
        print(f"  bit {adim.bit_no} = {adim.bit}   a = {metne_cevir(adim.a):12} ara toplam = {metne_cevir(adim.sonuc)}")
