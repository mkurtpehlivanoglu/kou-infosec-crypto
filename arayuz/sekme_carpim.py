"""2. sekme: iki elemanın çarpımı, adım adım."""

import tkinter as tk
from tkinter import ttk

from algoritmalar.carpim import carp, carpim_adimlari
from algoritmalar.polinom import eleman_oku, metne_cevir
from arayuz.araclar import BASLIK, MAVI, SOLUK, OynatDugmesi, Sekme, Tablo, giris, yazi
from arayuz.dil import c


class CarpimSekmesi(Sekme):
    ad = "2. Çarpım"
    basit = ("İki elemanı çarpınca sonuç m bite sığmayabilir. O zaman P(x) devreye girer: taşan sonuç P(x) ile "
             "XOR'lanıp yeniden m bite iner. XOR, bitler farklıysa 1, aynıysa 0 demektir.")

    def kur(self) -> None:
        satir = ttk.Frame(self)
        satir.pack(fill=tk.X)
        ttk.Label(satir, text="a =").pack(side=tk.LEFT)
        self.a = giris(satir, "x^2+1", 24, self.calistir)
        self.a.pack(side=tk.LEFT, padx=(6, 16))
        ttk.Label(satir, text="b =").pack(side=tk.LEFT)
        self.b = giris(satir, "x+1", 24, self.calistir)
        self.b.pack(side=tk.LEFT, padx=(6, 16))
        ttk.Button(satir, text=c("Çarp"), style="Ana.TButton", command=self.calistir).pack(side=tk.LEFT)
        self.oynat = OynatDugmesi(satir, lambda: len(self.satirlar), self.satir_goster, self.hepsini_goster)
        self.oynat.pack(side=tk.LEFT, padx=(10, 0))
        self.girdiler = [self.a, self.b]
        self.satirlar: list[tuple[tuple, str]] = []   # (sütunlar, renk etiketi)
        self.sonuc = yazi(self, font=BASLIK, renk=MAVI)
        self.sonuc.pack(fill=tk.X, pady=(12, 4))
        yazi(self, c("Yöntem: b'nin bitlerine sağdan sola bakılır. Bit 1 ise a ara toplama XOR'lanır. Her adımda a, "
                     "x ile çarpılır (sola kayar); derecesi m olursa P(x) ile XOR'lanıp indirgenir."),
             renk=SOLUK).pack(fill=tk.X, pady=(0, 8))
        self.tablo = Tablo(self, [("b'nin biti", 90), ("Bit", 60), ("a · xⁱ", 130), ("Eklenen", 170),
                                  ("Ara toplam", 130), ("a'nın kaydırılması", 420)])
        self.tablo.pack(fill=tk.BOTH, expand=True)

    def yenile(self) -> None:
        cisim = self.uygulama.cisim
        a, b = eleman_oku(self.a.get(), cisim.m), eleman_oku(self.b.get(), cisim.m)
        sonuc = carp(a, b, cisim.p)
        self.sonuc.configure(text=f"({metne_cevir(a)}) · ({metne_cevir(b)}) = {metne_cevir(sonuc)}"
                                  f"      [{cisim.onaltilik(a)} · {cisim.onaltilik(b)} = {cisim.onaltilik(sonuc)}]")
        self.satirlar = []
        for adim in carpim_adimlari(a, b, cisim.p):
            kayma = f"{adim.kaydirilmis:0{cisim.m + 1}b}"
            if adim.indirgendi:
                kayma += f" XOR {cisim.p:b} = {cisim.ikilik(adim.kaydirilmis ^ cisim.p)}"
            else:
                kayma += c("  (indirgeme gerekmez)")
            if adim.bit_no == cisim.m - 1:
                kayma = c("son bit, gerek yok")
            eklenen = f"XOR {cisim.ikilik(adim.a)}" if adim.bit else c("eklenmez")
            satir = (f"b{adim.bit_no}", adim.bit, cisim.ikilik(adim.a), eklenen, cisim.ikilik(adim.sonuc), kayma)
            self.satirlar.append((satir, "iyi" if adim.bit else ""))
        self.hepsini_goster()

    def satir_goster(self, i: int) -> None:
        if i == 0:
            self.tablo.doldur([])
        self.tablo.agac.see(self.tablo.ekle(*self.satirlar[i]))

    def hepsini_goster(self) -> None:
        self.oynat.dur()
        self.tablo.doldur([s for s, _ in self.satirlar], [e for _, e in self.satirlar])

    def temizle(self) -> None:
        self.sonuc.configure(text="")
        self.satirlar = []
        self.hepsini_goster()
