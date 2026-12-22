"""2. sekme: iki elemanın çarpımı, adım adım."""

import tkinter as tk
from tkinter import ttk

from algoritmalar.carpim import carp, carpim_adimlari
from algoritmalar.polinom import eleman_oku, metne_cevir
from arayuz.araclar import BASLIK, MAVI, SOLUK, Sekme, Tablo, giris, yazi


class CarpimSekmesi(Sekme):
    ad = "2. Çarpım"

    def kur(self) -> None:
        satir = ttk.Frame(self)
        satir.pack(fill=tk.X)
        ttk.Label(satir, text="a =").pack(side=tk.LEFT)
        self.a = giris(satir, "x^2+1", 24, self.calistir)
        self.a.pack(side=tk.LEFT, padx=(6, 16))
        ttk.Label(satir, text="b =").pack(side=tk.LEFT)
        self.b = giris(satir, "x+1", 24, self.calistir)
        self.b.pack(side=tk.LEFT, padx=(6, 16))
        ttk.Button(satir, text="Çarp", style="Ana.TButton", command=self.calistir).pack(side=tk.LEFT)
        self.sonuc = yazi(self, font=BASLIK, renk=MAVI)
        self.sonuc.pack(fill=tk.X, pady=(12, 4))
        yazi(self, "Yöntem: b'nin bitlerine sağdan sola bakılır. Bit 1 ise a ara toplama XOR'lanır. Her adımda a, "
                   "x ile çarpılır (sola kayar); derecesi m olursa P(x) ile XOR'lanıp indirgenir.",
             renk=SOLUK).pack(fill=tk.X, pady=(0, 8))
        self.tablo = Tablo(self, [("b'nin biti", 90), ("Bit", 60), ("a · xⁱ", 130), ("Eklenen", 170),
                                  ("Ara toplam", 130), ("a'nın kaydırılması", 420)])
        self.tablo.pack(fill=tk.BOTH, expand=True)

    def yenile(self) -> None:
        c = self.uygulama.cisim
        a, b = eleman_oku(self.a.get(), c.m), eleman_oku(self.b.get(), c.m)
        sonuc = carp(a, b, c.p)
        self.sonuc.configure(text=f"({metne_cevir(a)}) · ({metne_cevir(b)}) = {metne_cevir(sonuc)}"
                                  f"      [{c.onaltilik(a)} · {c.onaltilik(b)} = {c.onaltilik(sonuc)}]")
        satirlar, etiketler = [], []
        for adim in carpim_adimlari(a, b, c.p):
            kayma = f"{adim.kaydirilmis:0{c.m + 1}b}"
            if adim.indirgendi:
                kayma += f" XOR {c.p:b} = {c.ikilik(adim.kaydirilmis ^ c.p)}"
            else:
                kayma += "  (indirgeme gerekmez)"
            satirlar.append((f"b{adim.bit_no}", adim.bit, c.ikilik(adim.a),
                             f"XOR {c.ikilik(adim.a)}" if adim.bit else "eklenmez",
                             c.ikilik(adim.sonuc), kayma if adim.bit_no < c.m - 1 else "son bit, gerek yok"))
            etiketler.append("iyi" if adim.bit else "")
        self.tablo.doldur(satirlar, etiketler)

    def temizle(self) -> None:
        self.sonuc.configure(text="")
        self.tablo.doldur([])
