"""3. sekme: iki matrisin GF(2^m) üzerinde çarpımı."""

import tkinter as tk
from tkinter import ttk

from algoritmalar.matris import hucre_adimlari, matris_carp, matris_oku
from arayuz.araclar import KALIN, KENAR, KOD, SOLUK, RenkliMatris, Sekme, Tablo, girdi_yaz, yazi
from arayuz.dil import c

ORNEK = (("A", "2 3\n1 2"), ("B", "x 1\n3 x+1"))


class MatrisSekmesi(Sekme):
    ad = "3. Matris Çarpımı"
    basit = ("Okuldaki matris çarpımının aynısı: satır ile sütun karşılıklı çarpılır, sonuçlar toplanır. Tek fark, "
             "çarpmanın 2. sekmedeki çarpma, toplamanın da XOR olmasıdır.")

    def kur(self) -> None:
        yazi(self, c("Her satırı ayrı satıra yaz, elemanları boşlukla ayır. Eleman 3, 0x3, 0b11 ya da x+1 biçiminde "
                     "olabilir."), renk=SOLUK).pack(fill=tk.X, pady=(0, 6))
        ust = ttk.Frame(self)
        ust.pack(fill=tk.X)
        self.kutular = []
        self.secili = None
        for ad, ornek in ORNEK:
            kolon = ttk.Frame(ust)
            kolon.pack(side=tk.LEFT, fill=tk.X, expand=True, padx=(0, 12))
            ttk.Label(kolon, text=c("{ad} matrisi", ad=ad), font=KALIN).pack(anchor=tk.W)
            kutu = tk.Text(kolon, height=5, width=20, font=KOD, relief=tk.FLAT, highlightthickness=1,
                           highlightbackground=KENAR)
            kutu.insert("1.0", ornek)
            kutu.pack(fill=tk.X)
            self.kutular.append(kutu)
        self.girdiler = self.kutular
        dugmeler = ttk.Frame(ust)
        dugmeler.pack(side=tk.LEFT, anchor=tk.S)
        ttk.Button(dugmeler, text=c("Örneği geri yükle"), command=self.ornegi_yukle).pack(fill=tk.X, pady=(0, 6))
        ttk.Button(dugmeler, text=c("Matrisleri Çarp"), style="Ana.TButton", command=self.calistir).pack(fill=tk.X)

        alt = ttk.Frame(self)
        alt.pack(fill=tk.BOTH, expand=True, pady=(10, 0))
        alt.columnconfigure((0, 1), weight=1, uniform="a")
        alt.rowconfigure(1, weight=1)
        yazi(alt, c("C = A · B  (adımlarını görmek için hücreye tıkla)"), font=KALIN).grid(row=0, column=0, sticky=tk.EW)
        self.c_matrisi = RenkliMatris(alt, self.hucre_goster)
        self.c_matrisi.grid(row=1, column=0, sticky=tk.NSEW, padx=(0, 12))
        self.hucre_baslik = yazi(alt, font=KALIN)
        self.hucre_baslik.grid(row=0, column=1, sticky=tk.EW)
        self.adimlar = Tablo(alt, [("k", 45), ("A[i][k]", 85), ("B[k][j]", 85), ("Çarpım", 85), ("Ara XOR", 100)])
        self.adimlar.grid(row=1, column=1, sticky=tk.NSEW)

    def yenile(self) -> None:
        cisim = self.uygulama.cisim
        self.A, self.B = (matris_oku(k.get("1.0", tk.END), cisim.m, ad) for k, ad in zip(self.kutular, "AB"))
        sonuc = matris_carp(self.A, self.B, cisim.p)
        self.c_matrisi.ciz(sonuc, 0, yazdir=cisim.onaltilik, hucre=58)
        self.uygulama.guncel.add(self)   # hücre gösterimi güncel veriyle çalışsın
        self.hucre_goster(0, 0)

    def hucre_goster(self, i: int, j: int) -> None:
        if not self.guncel_mi():
            return
        cisim = self.uygulama.cisim
        adimlar = hucre_adimlari(self.A, self.B, i, j, cisim.p)
        self.secili = i, j
        self.c_matrisi.sec(i, j)
        self.hucre_baslik.configure(text=c("C[{i}][{j}] = {c}  nasıl bulundu?", i=i, j=j,
                                      c=cisim.onaltilik(adimlar[-1].toplam)))
        self.adimlar.doldur([(s.k, *(cisim.onaltilik(v) for v in (s.a, s.b, s.carpim, s.toplam))) for s in adimlar])

    def ornegi_yukle(self) -> None:
        for kutu, (_ad, metin) in zip(self.kutular, ORNEK):
            girdi_yaz(kutu, metin)
        self.calistir()

    def secim(self) -> tuple[int, int] | None:
        return self.secili

    def secimi_yukle(self, secim: tuple[int, int]) -> None:
        self.hucre_goster(*secim)

    def temizle(self) -> None:
        self.c_matrisi.temizle()
        self.hucre_baslik.configure(text="")
        self.adimlar.doldur([])
