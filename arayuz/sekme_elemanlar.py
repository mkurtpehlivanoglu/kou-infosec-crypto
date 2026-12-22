"""1. sekme: GF(2^m) elemanları."""

import tkinter as tk
from tkinter import ttk

from algoritmalar.polinom import metne_cevir
from arayuz.araclar import SOLUK, Sekme, Tablo, yazi


class ElemanlarSekmesi(Sekme):
    ad = "1. Elemanlar"

    def kur(self) -> None:
        self.aciklama = yazi(self)
        self.aciklama.pack(fill=tk.X)
        yazi(self, "g^k sütunu, elemanın üretecin kaçıncı kuvveti olduğunu gösterir. "
                   "Ters sütununda a · a⁻¹ = 1 olur; 0'ın tersi yoktur, 0 kabul edilir.",
             renk=SOLUK).pack(fill=tk.X, pady=(2, 8))
        self.kuvvet_sirasi = tk.BooleanVar(self, False)
        cubuk = ttk.Frame(self)
        cubuk.pack(fill=tk.X, pady=(0, 8))
        for metin, deger in (("Değer sırası", False), ("Kuvvet sırası (g⁰, g¹, ...)", True)):
            ttk.Radiobutton(cubuk, text=metin, variable=self.kuvvet_sirasi, value=deger,
                            command=self.calistir).pack(side=tk.LEFT, padx=(0, 14))
        self.tablo = Tablo(self, [("Onluk", 80), ("İkilik", 120), ("Onaltılık", 100), ("g^k", 90),
                                  ("Ters", 90), ("Polinom", 380)])
        self.tablo.pack(fill=tk.BOTH, expand=True)

    def yenile(self) -> None:
        cisim = self.uygulama.cisim
        ilkel = ("x bir üreteç, yani P(x) ilkel." if cisim.ilkel_mi else
                 "x üreteç değil, yani P(x) indirgenemez ama ilkel değil.")
        self.aciklama.configure(text=f"GF(2^{cisim.m}) içinde 2^{cisim.m} = {cisim.boyut} eleman var. "
                                     f"Üreteç g = {metne_cevir(cisim.uretec)}. {ilkel}")
        self.tablo.doldur([
            (e.deger, e.ikilik, e.onaltilik, "-" if e.kuvvet is None else f"g^{e.kuvvet}",
             cisim.onaltilik(e.ters), e.polinom)
            for e in cisim.eleman_tablosu(self.kuvvet_sirasi.get())])

    def temizle(self) -> None:
        self.aciklama.configure(text="")
        self.tablo.doldur([])
