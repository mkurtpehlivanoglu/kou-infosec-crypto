"""1. sekme: GF(2^m) elemanları."""

import tkinter as tk
from tkinter import ttk

from algoritmalar.polinom import metne_cevir
from arayuz.araclar import SOLUK, Sekme, Tablo, yazi
from arayuz.dil import c


class ElemanlarSekmesi(Sekme):
    ad = "1. Elemanlar"
    basit = ("GF(2^m), içinde tam 2^m eleman olan küçük bir sayı dünyasıdır: toplama da çarpma da dışına çıkmaz. Her "
             "eleman 0 ve 1'lerden oluşan bir bit dizisidir. x^2+1 ile 101 aynı elemanın iki yazılışıdır.")

    def kur(self) -> None:
        self.aciklama = yazi(self)
        self.aciklama.pack(fill=tk.X)
        yazi(self, c("g^k sütunu, elemanın üretecin kaçıncı kuvveti olduğunu gösterir. "
                     "Ters sütununda a · a⁻¹ = 1 olur; 0'ın tersi yoktur, 0 kabul edilir."),
             renk=SOLUK).pack(fill=tk.X, pady=(2, 8))
        self.kuvvet_sirasi = tk.BooleanVar(self, False)
        self.girdiler = [self.kuvvet_sirasi]
        cubuk = ttk.Frame(self)
        cubuk.pack(fill=tk.X, pady=(0, 8))
        for metin, deger in (("Değer sırası", False), ("Kuvvet sırası (g⁰, g¹, ...)", True)):
            ttk.Radiobutton(cubuk, text=c(metin), variable=self.kuvvet_sirasi, value=deger,
                            command=self.calistir).pack(side=tk.LEFT, padx=(0, 14))
        self.tablo = Tablo(self, [("Onluk", 80), ("İkilik", 120), ("Onaltılık", 100), ("g^k", 90),
                                  ("Ters", 90), ("Polinom", 380)])
        self.tablo.pack(fill=tk.BOTH, expand=True)

    def yenile(self) -> None:
        cisim = self.uygulama.cisim
        ilkel = (c("x bir üreteç, yani P(x) ilkel.") if cisim.ilkel_mi else
                 c("x üreteç değil, yani P(x) indirgenemez ama ilkel değil."))
        self.aciklama.configure(text=c("GF(2^{m}) içinde 2^{m} = {n} eleman var. Üreteç g = {g}. {ilkel}", m=cisim.m,
                                       n=cisim.boyut, g=metne_cevir(cisim.uretec), ilkel=ilkel))
        self.tablo.doldur([
            (e.deger, e.ikilik, e.onaltilik, "-" if e.kuvvet is None else f"g^{e.kuvvet}",
             cisim.onaltilik(e.ters), e.polinom)
            for e in cisim.eleman_tablosu(self.kuvvet_sirasi.get())])

    def temizle(self) -> None:
        self.aciklama.configure(text="")
        self.tablo.doldur([])
