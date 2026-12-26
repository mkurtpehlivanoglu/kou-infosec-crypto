"""S-kutusu, DDT ve LAT testleri."""

import random
import unittest

from algoritmalar.cisim import GF2m
from algoritmalar.karsilastir import en_iyiler, olc
from algoritmalar.ddt import ddt_adimlari, ddt_olustur, en_buyuk_ddt
from algoritmalar.lat import dogrusalsizlik, en_buyuk_lat, lat_adimlari, lat_hucresi, lat_olustur, parite
from algoritmalar.sbox import sbox_olustur

C4 = GF2m("x^4+x+1")


class SboxTesti(unittest.TestCase):
    def tablo(self, ifade: str) -> list[int]:
        return sbox_olustur(C4, ifade).tablo

    def test_ayni_anlama_gelen_yazimlar(self):
        for grup in (("x^-1", "x^(-1)", "x**-1", "ters(x)", "inv(X)", "x⁻¹", "x^14"),
                     ("2x", "2*x", "x*2", "0x2 x", "0b10*x", "-2*x", "2 * -x", "x+3x", "g x", "gx", "xg", "02x"),
                     ("3(x+1)", "3*x - 3"),
                     ("xx", "x^2", "x x"),
                     ("(x^2)^3", "x^6", "x*x^5", "x^+6", "x^(+6)")):
            for ifade in grup:
                self.assertEqual(self.tablo(ifade), self.tablo(grup[0]), ifade)

    def test_islem_onceligi(self):
        beklenen = [C4.carp(2, C4.us(x, 3)) ^ 1 for x in range(16)]
        self.assertEqual(self.tablo("2x^3+1"), beklenen)

    def test_hatali_ifadeler(self):
        for ifade in ("", " ", "x+", "x^", "(x+1", "x)", "y", "2 3", "x/2", "x^2^3", "x^1.5", "x^x", "16", "0x",
                      "0x^2", "0b2", "ters x", "ters()", "()", "(" * 100 + "x" + ")" * 100, "x+" * 5000 + "x"):
            with self.assertRaises(ValueError, msg=ifade[:20]):
                sbox_olustur(C4, ifade)

    def test_birebirlik(self):
        self.assertTrue(sbox_olustur(C4, "x^-1").birebir)
        self.assertFalse(sbox_olustur(C4, "x^3").birebir)
        self.assertFalse(sbox_olustur(C4, "5").birebir)


class DdtLatTesti(unittest.TestCase):
    def ornekler(self):
        rastgele = random.Random(1)
        yield list(range(16))
        yield [5] * 16
        yield [rastgele.randrange(16) for _ in range(16)]
        yield sbox_olustur(C4, "x^-1").tablo

    def test_ddt_tanima_uyar(self):
        for s in self.ornekler():
            ddt = ddt_olustur(s)
            for dx in range(16):
                self.assertEqual(sum(ddt[dx]), 16)
                for dy in range(16):
                    self.assertEqual(ddt[dx][dy], sum(a.sayildi for a in ddt_adimlari(s, dx, dy)))

    def test_lat_hizli_yontem_tanimla_ayni(self):
        for s in self.ornekler():
            lat = lat_olustur(s)
            for a in range(16):
                for b in range(16):
                    self.assertEqual(lat[a][b], lat_hucresi(s, a, b))
                    self.assertEqual(lat[a][b], sum(d.esit for d in lat_adimlari(s, a, b)) - 8)

    def test_ddt_ve_lat_birbirini_dogrular(self):
        # Bilinen bağıntı: N^2 * DDT[dx][dy] = toplam (2*LAT[a][b])^2 * (-1)^(a.dx + b.dy)
        for s in self.ornekler():
            ddt, lat = ddt_olustur(s), lat_olustur(s)
            for dx in range(16):
                for dy in range(16):
                    toplam = sum((2 * lat[a][b]) ** 2 * (-1) ** (parite(a & dx) + parite(b & dy))
                                 for a in range(16) for b in range(16))
                    self.assertEqual(toplam, 256 * ddt[dx][dy])

    def test_present_sifresinin_kutusu(self):
        present = [0xC, 5, 6, 0xB, 9, 0, 0xA, 0xD, 3, 0xE, 0xF, 8, 4, 7, 1, 2]
        self.assertEqual(en_buyuk_ddt(ddt_olustur(present)), 4)
        self.assertEqual(en_buyuk_lat(lat_olustur(present)), 4)

    def test_aes_cisminde_ters_alma(self):
        s = sbox_olustur(GF2m(0x11B), "x^-1").tablo
        lat = lat_olustur(s)
        self.assertEqual((en_buyuk_ddt(ddt_olustur(s)), en_buyuk_lat(lat), dogrusalsizlik(lat)), (4, 16, 112))

    def test_dogrusal_kutu_en_kotu_degerleri_verir(self):
        s = sbox_olustur(C4, "x^2").tablo
        self.assertEqual((en_buyuk_ddt(ddt_olustur(s)), dogrusalsizlik(lat_olustur(s))), (16, 0))


class KarsilastirmaTesti(unittest.TestCase):
    def test_olcumler_ve_en_iyi(self):
        cisim = GF2m("x^4+x+1")
        ters, kare, kup = (olc(cisim, i) for i in ("x^-1", "x^2", "x^3"))
        self.assertEqual((ters.birebir, ters.en_buyuk_ddt, ters.dogrusalsizlik), (True, 4, 4))
        self.assertEqual((kare.birebir, kare.en_buyuk_ddt, kare.dogrusalsizlik), (True, 16, 0))
        self.assertEqual((kup.birebir, kup.en_buyuk_ddt, kup.dogrusalsizlik), (False, 2, 4))
        self.assertEqual(en_iyiler([ters, kare, kup]), [ters])   # x^3 daha küçük DDT verir ama birebir değil
        self.assertEqual(en_iyiler([kup]), [kup])
        self.assertEqual(en_iyiler([]), [])


if __name__ == "__main__":
    unittest.main()
