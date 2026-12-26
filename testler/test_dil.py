"""Çeviri testleri: arayüzdeki her metnin ve algoritmaların her hatasının İngilizcesi olmalı."""

import ast
import string
import unittest
from pathlib import Path

from algoritmalar.cisim import GF2m
from algoritmalar.matris import matris_carp, matris_oku
from algoritmalar.polinom import cisim_polinomu_oku, eleman_oku
from algoritmalar.sbox import sbox_olustur
from arayuz import sekme_baslangic
from arayuz.dil import INGILIZCE, c, dil_sec, hata_cevir
from arayuz.pencere import SEKMELER

ARAYUZ = Path(__file__).parent.parent / "arayuz"


def bosluklar(metin: str) -> set:
    return {ad for _, ad, _, _ in string.Formatter().parse(metin) if ad}


class DilTesti(unittest.TestCase):
    def setUp(self):
        self.addCleanup(dil_sec, "tr")

    def test_koddaki_her_metnin_cevirisi_var(self):
        metinler = {m for s in SEKMELER for m in (s.ad, s.basit, getattr(s, "formul", "")) if m}
        metinler |= set(sekme_baslangic.ADIMLAR) | {m for satir in sekme_baslangic.SOZLUK for m in satir}
        for dosya in ARAYUZ.glob("*.py"):
            for dugum in ast.walk(ast.parse(dosya.read_text(encoding="utf-8"))):
                if isinstance(dugum, ast.Call) and getattr(dugum.func, "id", "") == "c" and dugum.args:
                    if isinstance(dugum.args[0], ast.Constant):
                        metinler.add(dugum.args[0].value)
        self.assertGreater(len(metinler), 80)
        self.assertEqual({m for m in metinler if m not in INGILIZCE}, set())

    def test_bosluklar_iki_dilde_ayni(self):
        for turkce, ingilizce in INGILIZCE.items():
            if "{" in turkce:
                self.assertEqual(bosluklar(turkce), bosluklar(ingilizce), turkce)

    def test_dil_secimi(self):
        self.assertEqual(c("Uygula"), "Uygula")
        dil_sec("en")
        self.assertEqual(c("Uygula"), "Apply")

    def test_hata_mesajlari_cevrilir(self):
        g = GF2m("x^4+x+1")
        denemeler = [lambda t=t: cisim_polinomu_oku(t) for t in ("", "1011", "y+1", "x^999", "9" * 5000, "x^²")]
        denemeler += [lambda: eleman_oku("x^5", 4), lambda: GF2m("x^4+1")]
        denemeler += [lambda t=t: matris_oku(t, 4, "A") for t in ("", "1,,2", "1 2\n3", "1 x^7", "1 q", "1 " * 17)]
        denemeler += [lambda: matris_carp([[1, 2]], [[1]], 0b10011)]
        denemeler += [lambda t=t: sbox_olustur(g, t) for t in (
            "", "x" * 201, "x$", "x+", "(x", "(x+1", "x)", "(x 2)", "x^x", "x^2^3", "16", "(" * 40 + "x", "ters x")]
        for deneme in denemeler:
            with self.assertRaises(ValueError) as yakalanan:
                deneme()
            mesaj = str(yakalanan.exception)
            dil_sec("tr")
            self.assertEqual(hata_cevir(mesaj), mesaj)
            dil_sec("en")
            self.assertNotEqual(hata_cevir(mesaj), mesaj)
            self.assertNotRegex(hata_cevir(mesaj), "[çğışöüÇĞİŞÖÜ]")


if __name__ == "__main__":
    unittest.main()
