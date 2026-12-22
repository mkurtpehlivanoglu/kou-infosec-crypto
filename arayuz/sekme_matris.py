"""3. sekme: iki matrisin GF(2^m) üzerinde çarpımı."""

import tkinter as tk
from tkinter import ttk

from algoritmalar.matris import hucre_adimlari, matris_carp, matris_oku
from arayuz.araclar import KALIN, KENAR, KOD, SOLUK, RenkliMatris, Sekme, Tablo, yazi


class MatrisSekmesi(Sekme):
    ad = "3. Matris Çarpımı"

    def kur(self) -> None:
        yazi(self, "Her satırı ayrı satıra yaz, elemanları boşlukla ayır. Eleman 3, 0x3, 0b11 ya da x+1 biçiminde "
                   "olabilir.", renk=SOLUK).pack(fill=tk.X, pady=(0, 6))
        ust = ttk.Frame(self)
        ust.pack(fill=tk.X)
        self.kutular = []
        for ad, ornek in (("A", "2 3\n1 2"), ("B", "x 1\n3 x+1")):
            kolon = ttk.Frame(ust)
            kolon.pack(side=tk.LEFT, fill=tk.X, expand=True, padx=(0, 12))
            ttk.Label(kolon, text=f"{ad} matrisi", font=KALIN).pack(anchor=tk.W)
            kutu = tk.Text(kolon, height=5, width=20, font=KOD, relief=tk.FLAT, highlightthickness=1,
                           highlightbackground=KENAR)
            kutu.insert("1.0", ornek)
            kutu.pack(fill=tk.X)
            self.kutular.append(kutu)
        dugmeler = ttk.Frame(ust)
        dugmeler.pack(side=tk.LEFT, anchor=tk.S)
        ttk.Button(dugmeler, text="AES MixColumns örneği", command=self.aes_ornegi).pack(fill=tk.X, pady=(0, 6))
        ttk.Button(dugmeler, text="Matrisleri Çarp", style="Ana.TButton", command=self.calistir).pack(fill=tk.X)

        alt = ttk.Frame(self)
        alt.pack(fill=tk.BOTH, expand=True, pady=(10, 0))
        alt.columnconfigure((0, 1), weight=1, uniform="a")
        alt.rowconfigure(1, weight=1)
        yazi(alt, "C = A · B  (adımlarını görmek için hücreye tıkla)", font=KALIN).grid(row=0, column=0, sticky=tk.EW)
        self.c_matrisi = RenkliMatris(alt, self.hucre_goster)
        self.c_matrisi.grid(row=1, column=0, sticky=tk.NSEW, padx=(0, 12))
        self.hucre_baslik = yazi(alt, font=KALIN)
        self.hucre_baslik.grid(row=0, column=1, sticky=tk.EW)
        self.adimlar = Tablo(alt, [("k", 45), ("A[i][k]", 85), ("B[k][j]", 85), ("Çarpım", 85), ("Ara XOR", 100)])
        self.adimlar.grid(row=1, column=1, sticky=tk.NSEW)

    def yenile(self) -> None:
        c = self.uygulama.cisim
        self.A, self.B = (matris_oku(k.get("1.0", tk.END), c.m, ad) for k, ad in zip(self.kutular, "AB"))
        sonuc = matris_carp(self.A, self.B, c.p)
        self.c_matrisi.ciz(sonuc, 0, yazdir=c.onaltilik, hucre=58)
        self.uygulama.guncel.add(self)
        self.hucre_goster(0, 0)

    def hucre_goster(self, i: int, j: int) -> None:
        if not self.guncel_mi():
            return
        c = self.uygulama.cisim
        adimlar = hucre_adimlari(self.A, self.B, i, j, c.p)
        self.c_matrisi.sec(i, j)
        self.hucre_baslik.configure(text=f"C[{i}][{j}] = {c.onaltilik(adimlar[-1].toplam)}  nasıl bulundu?")
        self.adimlar.doldur([(s.k, *(c.onaltilik(v) for v in (s.a, s.b, s.carpim, s.toplam))) for s in adimlar])

    def aes_ornegi(self) -> None:
        for kutu, metin in zip(self.kutular, ("2 3 1 1\n1 2 3 1\n1 1 2 3\n3 1 1 2", "0xDB\n0x13\n0x53\n0x45")):
            kutu.delete("1.0", tk.END)
            kutu.insert("1.0", metin)
        self.uygulama.polinom_ayarla(8, "x^8+x^4+x^3+x+1")

    def temizle(self) -> None:
        self.c_matrisi.temizle()
        self.hucre_baslik.configure(text="")
        self.adimlar.doldur([])
