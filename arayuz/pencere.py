"""Ana pencere: polinom bir kez girilir, bütün sekmeler aynı cismi kullanır."""

import tkinter as tk
from tkinter import ttk

from algoritmalar.cisim import MAKS_M, GF2m
from algoritmalar.polinom import cisim_polinomu_oku, derece, metne_cevir
from algoritmalar.rabin import indirgenemez_mi
from algoritmalar.sbox import SKutusu, sbox_olustur
from arayuz.araclar import BASLIK, KIRMIZI, KIRMIZI_ZEMIN, MAVI, YAZI, Sekme, degistir, giris, stil_kur, yazi
from arayuz.sekme_carpim import CarpimSekmesi
from arayuz.sekme_ddt import DdtSekmesi
from arayuz.sekme_elemanlar import ElemanlarSekmesi
from arayuz.sekme_lat import LatSekmesi
from arayuz.sekme_matris import MatrisSekmesi
from arayuz.sekme_rabin import RabinSekmesi
from arayuz.sekme_sbox import SboxSekmesi

SEKMELER = (ElemanlarSekmesi, CarpimSekmesi, MatrisSekmesi, RabinSekmesi, SboxSekmesi, DdtSekmesi, LatSekmesi)
ORNEKLER = (("GF(2³)", 3, "x^3+x+1"), ("GF(2⁴)", 4, "x^4+x+1"), ("AES GF(2⁸)", 8, "x^8+x^4+x^3+x+1"))


class Uygulama:
    def __init__(self) -> None:
        self.cisim: GF2m | None = None
        self.sbox: SKutusu | None = None
        self.cisim_hatasi = ""
        self.indirgenebilir = False       # girilen polinom indirgenebilir olduğu için mi reddedildi
        self.guncel: set[Sekme] = set()   # sonucu şu anki cisim ve S-kutusuyla uyumlu sekmeler

        self.kok = tk.Tk()
        self.kok.title("GF(2^m), S-Kutusu, DDT ve LAT")
        # Küçük ekranda pencerenin altı görev çubuğunun arkasında kalmasın.
        en, boy = min(1180, self.kok.winfo_screenwidth() - 40), min(780, self.kok.winfo_screenheight() - 120)
        self.kok.geometry(f"{en}x{boy}+{(self.kok.winfo_screenwidth() - en) // 2}+20")
        self.kok.minsize(940, 560)
        stil_kur(self.kok)
        ana = ttk.Frame(self.kok, padding=14)
        ana.pack(fill=tk.BOTH, expand=True)
        self._ust_kismi_kur(ana)

        self.defter = ttk.Notebook(ana)
        self.defter.pack(fill=tk.BOTH, expand=True, pady=(10, 0))
        self.sekmeler = [sinif(self.defter, self) for sinif in SEKMELER]
        for sekme in self.sekmeler:
            self.defter.add(sekme, text=sekme.ad)
        self.rabin = next(s for s in self.sekmeler if isinstance(s, RabinSekmesi))
        self.sbox_sekmesi = next(s for s in self.sekmeler if isinstance(s, SboxSekmesi))
        self.defter.bind("<<NotebookTabChanged>>", lambda _olay: self.sekme_acildi())
        self.polinom_degisti()

    def _ust_kismi_kur(self, ana: ttk.Frame) -> None:
        satir = ttk.Frame(ana)
        satir.pack(fill=tk.X)
        ttk.Label(satir, text="m =").pack(side=tk.LEFT)
        self.m_kutusu = giris(satir, "4", 4, self.polinom_degisti)
        self.m_kutusu.pack(side=tk.LEFT, padx=(6, 14))
        ttk.Label(satir, text="İndirgenemez polinom P(x) =").pack(side=tk.LEFT)
        self.polinom_kutusu = giris(satir, "x^4+x+1", 30, self.polinom_degisti)
        self.polinom_kutusu.pack(side=tk.LEFT, padx=(6, 10))
        ttk.Button(satir, text="Uygula", style="Ana.TButton", command=self.polinom_degisti).pack(side=tk.LEFT)
        for ad, m, polinom in reversed(ORNEKLER):
            ttk.Button(satir, text=ad, command=lambda m=m, p=polinom: self.polinom_ayarla(m, p)).pack(
                side=tk.RIGHT, padx=(6, 0))
        self.aktif = yazi(ana, font=BASLIK, renk=MAVI)
        self.aktif.pack(fill=tk.X, pady=(10, 0))
        self.hata_seridi = tk.Frame(ana, bg=KIRMIZI_ZEMIN, padx=10, pady=6)
        self.hata_metni = tk.Label(self.hata_seridi, bg=KIRMIZI_ZEMIN, fg=KIRMIZI, font=YAZI, justify=tk.LEFT,
                                   anchor=tk.W, wraplength=760)
        self.hata_metni.pack(side=tk.LEFT, fill=tk.X, expand=True)
        self.neden_dugmesi = ttk.Button(self.hata_seridi, text="Nedenini göster", command=self.nedenini_goster)

    # --- ortak veriler ---

    def polinom_ayarla(self, m: int, polinom: str) -> None:
        degistir(self.m_kutusu, str(m))
        degistir(self.polinom_kutusu, polinom)
        self.polinom_degisti()

    def polinom_degisti(self) -> None:
        self.cisim, self.sbox, self.cisim_hatasi = None, None, ""
        self.indirgenebilir = False
        self.guncel.clear()
        try:
            self.cisim = self._cismi_kur()
        except ValueError as hata:
            self.cisim_hatasi = str(hata)
            self.aktif.configure(text="Geçerli bir cisim yok")
        else:
            self.aktif.configure(text=f"GF(2^{self.cisim.m}),  P(x) = {metne_cevir(self.cisim.p)},  "
                                      f"{self.cisim.boyut} eleman")
        self.sekme_acildi()

    def _cismi_kur(self) -> GF2m:
        metin = self.polinom_kutusu.get()
        p = cisim_polinomu_oku(metin)
        m = self.m_kutusu.get().strip()
        if not (m.isascii() and m.isdigit() and len(m) < 4 and int(m) >= 1):
            raise ValueError("m pozitif bir tam sayı olmalı.")
        if derece(p) != int(m):
            raise ValueError(f"m = {int(m)} yazdın ama {metne_cevir(p)[:80]} polinomunun derecesi {max(derece(p), 0)}. "
                             "İkisi aynı olmalı.")
        if int(m) > MAKS_M:   # önce bu: "Nedenini göster" düğmesi yanlış hataya çıkmasın
            raise ValueError(f"m en fazla {MAKS_M} olabilir; DDT ve LAT 2^m x 2^m büyüdüğü için daha büyüğü çok yavaşlar.")
        if not indirgenemez_mi(p):
            degistir(self.rabin.f, metin)
            self.indirgenebilir = True
        return GF2m(p)

    def sbox_al(self) -> SKutusu:
        """Geçerli cisim ve fonksiyon için S-kutusu (bir kez hesaplanır, saklanır)."""
        if self.sbox is None:
            self.sbox = sbox_olustur(self.cisim, self.sbox_sekmesi.ifade.get())
        return self.sbox

    def sbox_degisti(self) -> None:
        self.sbox = None
        self.guncel -= {s for s in self.sekmeler if isinstance(s, (SboxSekmesi, DdtSekmesi, LatSekmesi))}
        self.sekme_acildi()

    # --- sekmeler ve hatalar ---

    def sekme_acildi(self) -> None:
        """Yalnızca açık olan sekme hesaplanır; DDT ve LAT gereksiz yere beklenmez."""
        sekme = self.kok.nametowidget(self.defter.select())
        if sekme in self.guncel:
            self.hata_goster(self.cisim_hatasi)
        else:
            self.sekmeyi_yenile(sekme)

    def sekmeyi_yenile(self, sekme: Sekme) -> None:
        self.guncel.discard(sekme)
        if self.cisim is None and sekme is not self.rabin:
            sekme.temizle()
            self.hata_goster(self.cisim_hatasi)
            return
        self.kok.configure(cursor="watch")
        self.kok.update_idletasks()
        try:
            sekme.yenile()
        except ValueError as hata:
            self.guncel.discard(sekme)
            sekme.temizle()
            self.hata_goster(str(hata))
        else:
            self.guncel.add(sekme)
            self.hata_goster(self.cisim_hatasi)   # Rabin sekmesi geçerli cisim olmadan da çalışır
        finally:
            self.kok.configure(cursor="")

    def hata_goster(self, metin: str) -> None:
        self.hata_metni.configure(text=metin)
        self.neden_dugmesi.pack_forget()
        if self.indirgenebilir and self.defter.select() != str(self.rabin):
            self.neden_dugmesi.pack(side=tk.RIGHT, padx=(10, 0))
        if metin:
            self.hata_seridi.pack(fill=tk.X, pady=(10, 0), after=self.aktif)
        else:
            self.hata_seridi.pack_forget()

    def nedenini_goster(self) -> None:
        self.guncel.discard(self.rabin)
        self.defter.select(self.rabin)

    def calistir(self) -> None:
        self.kok.mainloop()
