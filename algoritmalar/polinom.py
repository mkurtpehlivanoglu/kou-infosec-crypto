"""ORTAK TEMEL: GF(2) üzerindeki polinomlar.

Bir polinomu tek bir tamsayı olarak tutuyoruz: i. bit, x^i teriminin katsayısıdır.

    x^3 + x + 1  ->  1011 (ikilik)  ->  11 (onluk)

GF(2)'de 1 + 1 = 0 olduğu için toplama da çıkarma da XOR (^) işlemidir.
"""

import re

MAKS_US = 256      # x^1000000000 gibi bir girdi belleği doldurmasın diye üst sınır
MAKS_RAKAM = 300   # sayı biçimindeki girdinin en fazla uzunluğu


def derece(a: int) -> int:
    """Polinomun derecesi (en büyük üs). Sıfır polinomu için -1."""
    return a.bit_length() - 1


def mod(a: int, p: int) -> int:
    """a polinomunun p'ye bölümünden kalan (uzun bölme, çıkarma yerine XOR)."""
    if a < 0 or p <= 0:
        raise ValueError("Polinom negatif olamaz, bölen de sıfır olamaz.")
    while derece(a) >= derece(p):
        # p'yi, baş terimi a'nın baş terimiyle hizalanacak kadar kaydır ve çıkar.
        a ^= p << (derece(a) - derece(p))
    return a


def bol(a: int, p: int) -> int:
    """a polinomunun p'ye bölümünden çıkan bölüm."""
    if p <= 0:
        raise ValueError("Bölen sıfır olamaz.")
    bolum = 0
    while derece(a) >= derece(p):
        fark = derece(a) - derece(p)
        bolum ^= 1 << fark
        a ^= p << fark
    return bolum


def obeb(a: int, b: int) -> int:
    """İki polinomun en büyük ortak böleni (Öklid algoritması)."""
    while b:
        a, b = b, mod(a, b)
    return a


def metne_cevir(a: int) -> str:
    """Tamsayıyı polinom olarak yazar: 11 -> 'x^3 + x + 1'."""
    terimler = []
    for i in range(derece(a), -1, -1):
        if a >> i & 1:
            terimler.append("1" if i == 0 else "x" if i == 1 else f"x^{i}")
    return " + ".join(terimler) or "0"


def ust_simge_cevir(metin: str) -> str:
    """x⁴ ve x⁻¹ gibi yazımları x^4 ve x^-1 biçimine çevirir."""
    duz = str.maketrans("⁰¹²³⁴⁵⁶⁷⁸⁹⁻", "0123456789-")
    return re.sub("[⁰¹²³⁴⁵⁶⁷⁸⁹⁻]+", lambda e: "^" + e.group().translate(duz), metin)


def polinom_oku(metin: str) -> int:
    """Kullanıcının yazdığını tamsayıya çevirir.

    Kabul edilen biçimler: x^3+x+1 (polinom), 0xB (onaltılık), 0b1011 (ikilik), 11 (onluk).
    """
    t = ust_simge_cevir(metin).strip().lower()
    if not t:
        raise ValueError("Boş girdi. Örnek: x^3+x+1")
    hata = ValueError(f"Geçersiz girdi: '{metin.strip()[:40]}'. Polinom (x^3+x+1), onaltılık (0xB), "
                      "ikilik (0b1011) ya da onluk (25) yaz.")

    if re.fullmatch(r"0x[0-9a-f]+|0b[01]+|[0-9]+", t):
        if len(t) > MAKS_RAKAM:
            raise ValueError("Sayı çok büyük.")
        taban = {"0x": 16, "0b": 2}.get(t[:2], 10)
        deger = int(t, taban)
        if derece(deger) > MAKS_US:
            raise ValueError("Sayı çok büyük.")
        return deger

    deger = 0
    for terim in t.split("+"):
        terim = terim.strip()
        if terim == "0":
            continue
        if terim == "1":
            us = 0
        elif terim == "x":
            us = 1
        elif re.fullmatch(r"x\s*\^\s*[0-9]{1,6}", terim):
            us = int(terim.split("^")[1])
        else:
            raise hata
        if us > MAKS_US:
            raise ValueError(f"Üs en fazla {MAKS_US} olabilir: '{terim}'")
        deger ^= 1 << us      # aynı terim iki kez yazılırsa 1 + 1 = 0 olur
    return deger


def cisim_polinomu_oku(metin: str) -> int:
    """Cismi kuran polinomu okur; 1011 gibi iki anlama gelebilen yazımı kabul etmez."""
    t = metin.strip()
    if re.fullmatch("[01]{2,}", t):
        raise ValueError(f"'{t[:40]}' belirsiz: ikilik mi onluk mu? İkilikse başına 0b koy (0b{t[:40]}) "
                         "ya da polinom olarak yaz.")
    return polinom_oku(metin)


def eleman_oku(metin: str, m: int) -> int:
    """GF(2^m) elemanı okur; derecesi m'den küçük olmalıdır."""
    deger = polinom_oku(metin)
    if derece(deger) >= m:
        raise ValueError(f"'{metin.strip()[:40]}' GF(2^{m}) elemanı değil: derecesi {derece(deger)}, "
                         f"en fazla {m - 1} olmalı.")
    return deger


if __name__ == "__main__":
    p = polinom_oku("x^3+x+1")
    print("x^3+x+1 sayı olarak:", p, "=", bin(p))
    print("x^4 mod (x^3+x+1) =", metne_cevir(mod(0b10000, p)))
