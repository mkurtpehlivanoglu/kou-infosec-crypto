"""BAŞLIK: İki matrisin GF(2^m) üzerinde çarpımı.

Bildiğimiz satır x sütun kuralı; yalnızca çarpma GF(2^m) çarpması, toplama XOR:
    C[i][j] = A[i][0]*B[0][j]  XOR  A[i][1]*B[1][j]  XOR ...
AES'in MixColumns adımı tam olarak budur.
"""

import re
from dataclasses import dataclass

from algoritmalar.carpim import carp
from algoritmalar.polinom import eleman_oku

Matris = list[list[int]]
MAKS_BOYUT = 16


def matris_carp(a: Matris, b: Matris, p: int) -> Matris:
    """C = A x B, GF(2^m) üzerinde."""
    if len(a[0]) != len(b):
        raise ValueError(f"Boyutlar uyumsuz: A {len(a)}x{len(a[0])}, B {len(b)}x{len(b[0])}. "
                         "A'nın sütun sayısı B'nin satır sayısına eşit olmalı.")
    c = [[0] * len(b[0]) for _ in a]
    for i in range(len(a)):
        for j in range(len(b[0])):
            for k in range(len(b)):
                c[i][j] ^= carp(a[i][k], b[k][j], p)
    return c


@dataclass
class HucreAdimi:
    k: int
    a: int           # A[i][k]
    b: int           # B[k][j]
    carpim: int      # A[i][k] * B[k][j]
    toplam: int      # buraya kadarki XOR


def hucre_adimlari(a: Matris, b: Matris, i: int, j: int, p: int) -> list[HucreAdimi]:
    """C[i][j] hücresinin nasıl hesaplandığını adım adım verir."""
    toplam, adimlar = 0, []
    for k in range(len(b)):
        carpim = carp(a[i][k], b[k][j], p)
        toplam ^= carpim
        adimlar.append(HucreAdimi(k, a[i][k], b[k][j], carpim, toplam))
    return adimlar


def matris_oku(metin: str, m: int, ad: str) -> Matris:
    """Her satırı ayrı satıra, elemanları boşluk ya da virgülle ayrılmış matrisi okur."""
    matris: Matris = []
    for satir in metin.splitlines():
        if not satir.strip():
            continue
        # "x^2 + 1" gibi boşluklu yazılan polinomu tek eleman say
        satir = re.sub(r"\s*([+^])\s*", r"\1", satir.strip())
        if re.search(r"[,;]\s*[,;]", satir):
            raise ValueError(f"{ad} matrisi, {len(matris) + 1}. satır: iki virgül arasında eleman eksik.")
        elemanlar = []
        for parca in re.split(r"[,;\s]+", satir.strip(",; ")):
            try:
                elemanlar.append(eleman_oku(parca, m))
            except ValueError as hata:
                raise ValueError(f"{ad} matrisi, {len(matris) + 1}. satır {len(elemanlar) + 1}. sütun: {hata}") from None
        if matris and len(matris[0]) != len(elemanlar):
            raise ValueError(f"{ad} matrisinin satırları eşit uzunlukta değil: 1. satırda {len(matris[0])}, "
                             f"{len(matris) + 1}. satırda {len(elemanlar)} eleman var.")
        matris.append(elemanlar)
    if not matris:
        raise ValueError(f"{ad} matrisi boş.")
    if len(matris) > MAKS_BOYUT or len(matris[0]) > MAKS_BOYUT:
        raise ValueError(f"{ad} matrisi en fazla {MAKS_BOYUT}x{MAKS_BOYUT} olabilir.")
    return matris


if __name__ == "__main__":
    # AES MixColumns: beklenen sonuç 8e 4d a1 bc
    A = [[2, 3, 1, 1], [1, 2, 3, 1], [1, 1, 2, 3], [3, 1, 1, 2]]
    B = [[0xDB], [0x13], [0x53], [0x45]]
    print("MixColumns sonucu:", [hex(satir[0]) for satir in matris_carp(A, B, 0x11B)])
