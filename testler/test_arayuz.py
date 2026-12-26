"""Arayüz testleri: pencereyi açar, sekmeleri ve hata durumlarını dener."""

import tkinter as tk
import unittest
from tkinter import ttk

from arayuz.araclar import degistir, girdi_yaz
from arayuz.dil import dil_sec
from arayuz.pencere import Uygulama


class ArayuzTesti(unittest.TestCase):
    def setUp(self):
        try:
            self.u = Uygulama()
        except tk.TclError as hata:
            self.skipTest(f"Ekran yok: {hata}")
        self.addCleanup(dil_sec, "tr")
        self.addCleanup(self.u.kok.destroy)
        self.hatalar = []
        self.u.kok.report_callback_exception = lambda *hata: self.hatalar.append(hata)
        self.sekmeleri_al()

    def sekmeleri_al(self):
        (_, self.elemanlar, self.carpim, self.matris, self.rabin, self.sbox, self.ddt, self.lat,
         self.karsilastir) = self.u.sekmeler

    def dil(self, kod):
        self.u.dil.set(kod)
        self.u.dili_degistir()
        self.u.kok.update()
        self.sekmeleri_al()

    def tearDown(self):
        self.assertEqual(self.hatalar, [])

    def ac(self, sekme):
        self.u.defter.select(sekme)
        self.u.kok.update()

    def hata(self) -> str:
        return self.u.hata_metni.cget("text")

    def test_butun_sekmeler_hatasiz_acilir(self):
        for m, polinom in ((3, "x^3+x+1"), (4, "x^4+x+1"), (8, "x^8+x^4+x^3+x+1")):
            self.u.polinom_ayarla(m, polinom)
            for sekme in self.u.sekmeler:
                self.ac(sekme)
                self.assertEqual(self.hata(), "", sekme.ad)

    def test_cisim_hatasi_rabin_sekmesinde_de_gorunur(self):
        self.ac(self.rabin)
        self.u.polinom_ayarla(3, "x^4+x+1")
        self.assertIn("derecesi 4", self.hata())

    def test_indirgenebilir_polinomun_nedeni_gosterilir(self):
        self.u.polinom_ayarla(4, "x^4+1")
        self.assertIn("indirgenebilir", self.hata())
        self.u.nedenini_goster()
        self.u.kok.update()
        self.assertIn("İNDİRGENEBİLİR", self.rabin.karar.cget("text"))

    def test_ddt_ve_lat_hangi_kutuyu_gosterdigini_yazar(self):
        self.ac(self.sbox)
        self.sbox.ornek("x^2")
        for sekme in (self.ddt, self.lat):
            self.ac(sekme)
            self.assertIn("S(x) = x^2", sekme.ozet.cget("text"))

    def test_ilk_secilen_hucre_en_buyuk_deger(self):
        self.sbox.ornek("5")   # sabit kutu: en büyük değerler ilk satır ya da sütunda
        self.ac(self.ddt)
        self.assertIn("= 16 ", self.ddt.hucre_baslik.cget("text"))
        self.ac(self.lat)
        self.assertIn("= -8 ", self.lat.hucre_baslik.cget("text"))

    def test_buyuk_derecede_dogru_hata(self):
        self.u.polinom_ayarla(12, "x^12+1")
        self.assertIn("en fazla 10", self.hata())
        self.assertFalse(self.u.neden_dugmesi.winfo_ismapped())

    def test_eski_tabloya_tiklamak_cokertmez(self):
        # DDT çizildikten sonra S-kutusu bozulursa, görünmeyen eski tabloya gelen olaylar yok sayılmalı.
        self.ac(self.ddt)
        self.ac(self.sbox)
        self.sbox.ornek("x^^")
        self.u.polinom_ayarla(4, "x^4+1")
        for sekme in (self.ddt, self.lat):
            sekme.hucre_goster(1, 1)
            sekme.uzerine_gelindi(1, 1)
        self.matris.hucre_goster(0, 0)
        self.sbox.sema_ciz()

    def test_dil_degisince_yazilanlar_ve_secim_korunur(self):
        self.u.polinom_ayarla(3, "x^3+x+1")
        self.sbox.ornek("x^3")
        degistir(self.carpim.a, "x^2")
        self.ac(self.ddt)
        self.ddt.hucre_goster(1, 3)
        for kod, baslik in (("en", "number of green rows"), ("tr", "yeşil satırların")):
            self.dil(kod)
            self.assertEqual(self.u.kok.nametowidget(self.u.defter.select()), self.ddt)
            self.assertEqual((self.u.polinom_kutusu.get(), self.sbox.ifade.get(), self.carpim.a.get()),
                             ("x^3+x+1", "x^3", "x^2"))
            self.assertIn("DDT[0x1][0x3]", self.ddt.hucre_baslik.cget("text"))
            self.assertIn(baslik, self.ddt.hucre_baslik.cget("text"))

    def test_ingilizcede_turkce_metin_kalmaz(self):
        self.dil("en")

        def metinler(parca):
            if isinstance(parca, ttk.Treeview):
                yield from (parca.heading(s, "text") for s in parca["columns"])
                yield from (str(d) for satir in parca.get_children() for d in parca.item(satir, "values"))
            elif isinstance(parca, tk.Canvas):
                yield from (parca.itemcget(i, "text") for i in parca.find_all() if parca.type(i) == "text")
            elif "text" in parca.keys():
                yield str(parca.cget("text"))
            for cocuk in parca.winfo_children():
                yield from metinler(cocuk)

        for polinom, ifade in (("x^3+x+1", "x^-1"), ("x^4+x+1", "x^3"), ("x^4+1", "x"), ("1011", "x")):
            self.u.polinom_ayarla(3 if "3" in polinom else 4, polinom)
            self.sbox.ornek(ifade)
            for sekme in self.u.sekmeler:
                self.ac(sekme)
                for metin in metinler(self.u.ana):
                    if metin != "Türkçe":
                        self.assertNotRegex(metin, "[çğıöşüÇĞİÖŞÜ]")

    def test_basit_anlatim_gizlenir(self):
        self.ac(self.ddt)
        self.assertTrue(self.ddt.anlatim.winfo_ismapped())
        self.u.basit_anlatim.set(False)
        self.u.anlatimi_degistir()
        self.dil("en")
        self.assertFalse(self.ddt.anlatim.winfo_ismapped())

    def test_adim_adim_gosterme_ayni_sonucla_biter(self):
        self.u.polinom_ayarla(3, "x^3+x+1")
        for sekme, tablo in ((self.carpim, self.carpim.tablo), (self.ddt, self.ddt.hucre_tablosu),
                             (self.lat, self.lat.hucre_tablosu)):
            self.ac(sekme)
            sekme.oynat.dur()
            once = [tablo.agac.item(s, "values") for s in tablo.agac.get_children()]
            for i in range(len(sekme.satirlar)):
                sekme.satir_goster(i)
            self.assertEqual([tablo.agac.item(s, "values") for s in tablo.agac.get_children()], once)
            sekme.oynat.bas()      # başlat
            self.assertEqual(len(tablo.agac.get_children()), 1)
            sekme.oynat.bas()      # hemen bitir
            self.assertEqual([tablo.agac.item(s, "values") for s in tablo.agac.get_children()], once)
            self.assertIsNone(sekme.oynat.bekleyen)

    def test_oynarken_dil_ve_cisim_degisebilir(self):
        for sekme_adi in ("carpim", "sbox", "ddt", "lat"):
            for degisiklik in (lambda: self.dil("en"), lambda: self.u.polinom_ayarla(4, "x^4+1"),
                               lambda: self.dil("tr"), lambda: self.u.polinom_ayarla(3, "x^3+x+1")):
                self.u.polinom_ayarla(3, "x^3+x+1")
                self.ac(getattr(self, sekme_adi))
                getattr(self, sekme_adi).oynat.bas()
                degisiklik()
                self.u.kok.after(20)
                self.u.kok.update()

    def test_polinom_listesi_m_ye_gore_dolar(self):
        for m, adet in (("3", 2), ("4", 3), ("8", 30), ("11", 0), ("", 0), ("a", 0)):
            degistir(self.u.m_kutusu, m)
            self.u.polinomlari_listele()
            self.assertEqual(len(self.u.polinom_kutusu["values"] or ()), adet, m)
        degistir(self.u.m_kutusu, "3")
        self.u.polinomlari_listele()
        self.u.polinom_kutusu.current(1)
        self.u.polinom_kutusu.event_generate("<<ComboboxSelected>>")
        self.u.kok.update()
        self.assertEqual(self.u.cisim.p, 0b1101)

    def test_ozet_satiri(self):
        self.assertEqual(self.u.ozet.cget("text"),
                         "S(x) = x^-1   |   Birebir: evet   |   En büyük DDT: 4   |   Doğrusalsızlık: 4")
        self.sbox.ornek("x^3")
        self.assertIn("Birebir: hayır   |   En büyük DDT: 2", self.u.ozet.cget("text"))
        self.sbox.ornek("x^^")
        self.assertEqual(self.u.ozet.cget("text"), "S(x) geçerli değil")
        self.u.polinom_ayarla(4, "x^4+1")
        self.assertEqual(self.u.ozet.cget("text"), "")
        self.sbox.ornek("x^-1")
        self.u.polinom_ayarla(9, "x^9+x+1")   # büyük cisimde ölçü, sekmesi açılınca gelir
        self.assertIn("En büyük DDT: –", self.u.ozet.cget("text"))
        self.ac(self.ddt)
        self.assertIn("En büyük DDT: 2   |   Doğrusalsızlık: –", self.u.ozet.cget("text"))
        self.ac(self.lat)
        self.assertIn("Doğrusalsızlık: 234", self.u.ozet.cget("text"))

    def test_cizilmemis_tablo_boyut_degisince_hata_vermez(self):
        self.ddt.matris._yeniden_sigdir()
        self.assertEqual(self.ddt.matris.matris, [])

    def test_16x16_tablo_kaydirmadan_sigar(self):
        if self.u.kok.winfo_screenheight() < 860:
            self.skipTest("Ekran küçük")
        for sekme in (self.ddt, self.lat):
            self.ac(sekme)
            sekme.matris._yeniden_sigdir()
            self.assertEqual(sekme.matris.tuval.yview(), (0.0, 1.0))
            self.assertEqual(sekme.matris.secili, sekme.secili)

    def test_fare_tekerlegi_polinomu_degistirmez(self):
        self.u.polinomlari_listele()
        self.u.polinom_kutusu.current(0)
        self.u.polinom_kutusu.event_generate("<MouseWheel>", delta=-120)
        self.u.kok.update()
        self.assertEqual(self.u.polinom_kutusu.get(), "x^4+x+1")

    def test_karsilastirma(self):
        self.ac(self.karsilastir)
        self.assertEqual(self.hata(), "")
        self.assertIn("x^-1,  2x^-1 + 1", self.karsilastir.sonuc.cget("text"))
        for metin, beklenen in (("", "en az bir"), ("x\n" * 9, "En fazla 8"), ("x\n\nx^", "3. satır")):
            girdi_yaz(self.karsilastir.fonksiyonlar, metin)
            self.karsilastir.calistir()
            self.assertIn(beklenen, self.hata())
            self.assertEqual(self.karsilastir.tablo.agac.get_children(), ())
        self.u.sbox_ac("x^2")
        self.u.kok.update()
        self.assertEqual(self.u.sbox_al().ifade, "x^2")

    def test_baslangic_dugmesi_ornegi_acar(self):
        self.u.sekmeler[0].ornekle_basla()
        self.u.kok.update()
        self.assertEqual(self.u.cisim.m, 3)
        self.assertEqual(self.u.kok.nametowidget(self.u.defter.select()), self.u.sekmeler[1])

    def test_hatadan_sonra_eski_sonuc_kalmaz(self):
        self.ac(self.carpim)
        degistir(self.carpim.a, "x^9")
        self.carpim.calistir()
        self.assertNotEqual(self.hata(), "")
        self.assertEqual(self.carpim.sonuc.cget("text"), "")
        degistir(self.carpim.a, "x")
        self.carpim.calistir()
        self.assertEqual(self.hata(), "")


if __name__ == "__main__":
    unittest.main()
