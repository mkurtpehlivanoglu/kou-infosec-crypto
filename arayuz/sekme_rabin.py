"""4. sekme: Rabin indirgenemezlik testi, adım adım. Üstteki cisimden bağımsız çalışır."""

import tkinter as tk
from tkinter import ttk

from algoritmalar.polinom import cisim_polinomu_oku, metne_cevir
from algoritmalar.rabin import carpanlara_ayir, rabin_testi
from arayuz.araclar import BASLIK, KALIN, KIRMIZI, SOLUK, YESIL, Sekme, Tablo, giris, yazi
from arayuz.dil import c

CARPAN_SINIRI = 32   # deneme bölmesi büyük derecede çok yavaştır


class RabinSekmesi(Sekme):
    ad = "4. İndirgenemezlik (Rabin)"
    basit = ("İndirgenemez polinom, asal sayı gibidir: daha küçük polinomların çarpımı olarak yazılamaz. Cisim kurmak "
             "için böyle bir polinom gerekir, yoksa bazı elemanların tersi olmaz. Farkı görmek için x^4+x+1 ile "
             "x^4+1'i dene.")
    cisim_gerekli = False

    def kur(self) -> None:
        satir = ttk.Frame(self)
        satir.pack(fill=tk.X)
        ttk.Label(satir, text="f(x) =").pack(side=tk.LEFT)
        self.f = giris(satir, "x^4+x+1", 40, self.calistir)
        self.f.pack(side=tk.LEFT, padx=(6, 12))
        self.girdiler = [self.f]
        ttk.Button(satir, text=c("Test Et"), style="Ana.TButton", command=self.calistir).pack(side=tk.LEFT)
        self.karar = yazi(self, font=BASLIK)
        self.karar.pack(fill=tk.X, pady=(12, 8))
        self.adim1 = yazi(self, font=KALIN)
        self.adim1.pack(fill=tk.X)
        yazi(self, c("2. Her q için k = n/q alınır ve f ile x^(2^k) + x'in ortak böleni aranır. Ortak bölen 1 değilse "
                     "f'nin daha küçük dereceli bir çarpanı vardır."), font=KALIN).pack(fill=tk.X, pady=(10, 4))
        self.tablo = Tablo(self, [("q", 50), ("k = n/q", 80), ("x^(2^k) + x  (mod f)", 420), ("obeb(f, ·)", 330)],
                           yukseklik=4)
        self.tablo.pack(fill=tk.X)
        self.adim3 = yazi(self, font=KALIN)
        self.adim3.pack(fill=tk.X, pady=(10, 4))
        yazi(self, c("İki koşul da sağlanırsa f indirgenemezdir. Bütün bölenleri tek tek denemeye gerek kalmaz; "
                     "bu yüzden x^128+x^7+x^2+x+1 gibi büyük polinomlarda bile hızlıdır."),
             renk=SOLUK).pack(fill=tk.X, pady=(6, 0))

    def yenile(self) -> None:
        f = cisim_polinomu_oku(self.f.get())
        s = rabin_testi(f)
        if s.n < 1:
            raise ValueError(c("Test için derecesi en az 1 olan bir polinom gir."))
        ad = metne_cevir(f)
        if s.indirgenemez:
            self.karar.configure(text=c("{f}  İNDİRGENEMEZ", f=ad), fg=YESIL)
        else:
            carpim = ""
            if s.n <= CARPAN_SINIRI:
                carpim = "  =  " + " · ".join(f"({metne_cevir(carpan)})" for carpan in carpanlara_ayir(f))
            self.karar.configure(text=c("{f}  İNDİRGENEBİLİR{carpim}", f=ad, carpim=carpim), fg=KIRMIZI)
        asallar = ", ".join(map(str, s.asallar)) or c("yok (derecesi 1 olan polinom her zaman indirgenemez)")
        self.adim1.configure(text=c("1. Derece n = {n}, asal bölenleri q: {asallar}", n=s.n, asallar=asallar))
        self.tablo.doldur(
            [(a.asal, a.k, metne_cevir(a.h), f"{metne_cevir(a.obeb)}  {'✓' if a.obeb == 1 else '✗'}")
             for a in s.obeb_adimlari],
            ["iyi" if a.obeb == 1 else "kotu" for a in s.obeb_adimlari])
        son = metne_cevir(s.son_deger)
        self.adim3.configure(text=c("3. x^(2^{n}) mod f = {son}  →  x mod f'ye eşit ✓", n=s.n, son=son) if s.kosul2
                             else c("3. x^(2^{n}) mod f = {son}  →  x mod f'ye eşit değil ✗", n=s.n, son=son))

    def temizle(self) -> None:
        for etiket in (self.karar, self.adim1, self.adim3):
            etiket.configure(text="")
        self.tablo.doldur([])
