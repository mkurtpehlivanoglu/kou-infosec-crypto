"""Polinom okuma, çarpım, Rabin ve cisim testleri."""

import unittest

from algoritmalar.carpim import carp, carpim_adimlari
from algoritmalar.cisim import GF2m
from algoritmalar.polinom import bol, cisim_polinomu_oku, derece, metne_cevir, mod, polinom_oku
from algoritmalar.rabin import carpanlara_ayir, indirgenemez_mi

AES = 0x11B


class PolinomTesti(unittest.TestCase):
    def test_butun_yazimlar_ayni_sayiyi_verir(self):
        for metin in ("x^3+x+1", " X^3 + x + 1 ", "x³+x+1", "0xB", "0b1011", "11", "x^3+x+1+0"):
            self.assertEqual(polinom_oku(metin), 11, metin)

    def test_metne_cevirip_geri_okuma(self):
        for a in range(600):
            self.assertEqual(polinom_oku(metne_cevir(a)), a)

    def test_hatali_girdiler(self):
        for metin in ("", "  ", "y+1", "x^", "x++1", "+", "-3", "0x", "0xZZ", "0b12", "2x", "1_0", "1 1",
                      "x^1000000000", "9" * 5000, "x^257"):
            with self.assertRaises(ValueError, msg=metin):
                polinom_oku(metin)

    def test_belirsiz_yazim_cisim_polinomu_olamaz(self):
        with self.assertRaises(ValueError):
            cisim_polinomu_oku("1011")
        self.assertEqual(cisim_polinomu_oku("0b1011"), 11)


class CarpimTesti(unittest.TestCase):
    def test_aes_standardindaki_ornekler(self):
        self.assertEqual(carp(0x57, 0x83, AES), 0xC1)
        self.assertEqual(carp(0x57, 0x13, AES), 0xFE)

    def test_once_carpip_sonra_kalan_almakla_ayni(self):
        for p in (0b111, 0b1011, 0b10011, 0b11111):
            for a in range(1 << derece(p)):
                for b in range(1 << derece(p)):
                    uzun = 0
                    for i in range(derece(p)):
                        if b >> i & 1:
                            uzun ^= a << i
                    self.assertEqual(carp(a, b, p), mod(uzun, p))

    def test_adimlarin_sonu_sonuca_esit(self):
        for a, b in ((0x57, 0x83), (0, 5), (255, 255), (1, 1)):
            self.assertEqual(carpim_adimlari(a, b, AES)[-1].sonuc, carp(a, b, AES))


class RabinTesti(unittest.TestCase):
    def test_butun_bolenleri_denemekle_ayni(self):
        for f in range(2, 2048):
            beklenen = all(mod(f, d) for d in range(2, 1 << (derece(f) // 2 + 1)))
            self.assertEqual(indirgenemez_mi(f), beklenen, metne_cevir(f))

    def test_indirgenemez_polinom_sayilari(self):
        # Bilinen sayılar: derece 1..10
        sayilar = [sum(indirgenemez_mi(f) for f in range(1 << n, 2 << n)) for n in range(1, 11)]
        self.assertEqual(sayilar, [2, 1, 2, 3, 6, 9, 18, 30, 56, 99])

    def test_buyuk_polinom_ve_sabitler(self):
        self.assertTrue(indirgenemez_mi(polinom_oku("x^128+x^7+x^2+x+1")))
        self.assertFalse(indirgenemez_mi(0))
        self.assertFalse(indirgenemez_mi(1))

    def test_carpanlar_carpilinca_polinomu_verir(self):
        for f in range(2, 600):
            kalan = f
            for c in carpanlara_ayir(f):
                self.assertTrue(indirgenemez_mi(c))
                self.assertEqual(mod(kalan, c), 0)
                kalan = bol(kalan, c)
            self.assertEqual(kalan, 1)


class CisimTesti(unittest.TestCase):
    def test_cisim_kurallari(self):
        for polinom in ("x+1", "x^2+x+1", "x^3+x+1", "x^4+x+1", "x^4+x^3+x^2+x+1", "x^8+x^4+x^3+x+1"):
            c = GF2m(polinom)
            self.assertEqual(sorted(c.kuvvetler()), list(range(1, c.boyut)))   # üreteç hepsini üretir
            for a in range(1, c.boyut):
                self.assertEqual(c.carp(a, c.ters(a)), 1)
            self.assertEqual(c.ters(0), 0)

    def test_ilkel_olan_ve_olmayan(self):
        self.assertTrue(GF2m("x^4+x+1").ilkel_mi)
        aes = GF2m(AES)
        self.assertFalse(aes.ilkel_mi)
        self.assertEqual(aes.uretec, 3)
        self.assertEqual(aes.ters(0x53), 0xCA)

    def test_us_alma(self):
        c = GF2m("x^4+x+1")
        for a in range(1, 16):
            beklenen = 1
            for n in range(20):
                self.assertEqual(c.us(a, n), beklenen)
                self.assertEqual(c.carp(c.us(a, -n), beklenen), 1)
                beklenen = c.carp(beklenen, a)

    def test_tablo(self):
        tablo = GF2m("x^3+x+1").eleman_tablosu()
        self.assertEqual((tablo[5].ikilik, tablo[5].polinom, tablo[5].kuvvet, tablo[5].ters), ("101", "x^2 + 1", 6, 2))
        self.assertIsNone(tablo[0].kuvvet)

    def test_gecersiz_cisimler(self):
        for polinom in ("x^4+1", "x^4+x^2+1", "0", "1", "x^11+x^2+1", "x^200"):
            with self.assertRaises(ValueError, msg=polinom):
                GF2m(polinom)
        with self.assertRaisesRegex(ValueError, "indirgenebilir"):
            GF2m("x^4+1")


if __name__ == "__main__":
    unittest.main()
