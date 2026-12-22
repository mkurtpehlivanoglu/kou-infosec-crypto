"""DDT ve LAT sekmelerinin ortak görünümü: solda renkli tablo, sağda seçili hücrenin hesabı."""

import tkinter as tk
from tkinter import ttk

from arayuz.araclar import KALIN, MAVI, SOLUK, RenkliMatris, Sekme, Tablo, yazi


class TabloSekmesi(Sekme):
    formul = ""
    sutunlar: list[tuple[str, int]] = []

    def hesapla(self, s: list[int]) -> tuple[list[list[int]], int, str]:
        """(tablo, en büyük değer, özet metni)"""
        raise NotImplementedError

    def adimlar(self, s: list[int], i: int, j: int) -> tuple[str, list[tuple], list[bool]]:
        """(başlık, satırlar, hangi satırlar sayıldı)"""
        raise NotImplementedError

    def kur(self) -> None:
        yazi(self, self.formul, renk=SOLUK).pack(fill=tk.X)
        self.ozet = yazi(self, font=KALIN, renk=MAVI)
        self.ozet.pack(fill=tk.X, pady=(4, 8))
        alt = ttk.Frame(self)
        alt.pack(fill=tk.BOTH, expand=True)
        alt.columnconfigure(0, weight=3, uniform="a")
        alt.columnconfigure(1, weight=2, uniform="a")
        alt.rowconfigure(1, weight=1)
        self.uzerinde = yazi(alt, renk=SOLUK)
        self.uzerinde.grid(row=0, column=0, sticky=tk.EW)
        self.matris = RenkliMatris(alt, self.hucre_goster, self.uzerine_gelindi)
        self.matris.grid(row=1, column=0, sticky=tk.NSEW, padx=(0, 12))
        self.hucre_baslik = yazi(alt, font=KALIN)
        self.hucre_baslik.grid(row=0, column=1, sticky=tk.EW)
        self.hucre_tablosu = Tablo(alt, self.sutunlar)
        self.hucre_tablosu.grid(row=1, column=1, sticky=tk.NSEW)

    def yenile(self) -> None:
        tablo, en_buyuk, ozet = self.hesapla(self.uygulama.sbox_al().tablo)
        self.ozet.configure(text=f"S(x) = {self.uygulama.sbox_al().ifade}   |   {ozet}")
        self.uzerinde.configure(text="Hesabını görmek için bir hücreye tıkla.")
        self.matris.ciz(tablo, en_buyuk)
        # Başlangıçta, [0][0] dışındaki en büyük değerli hücreyi göster.
        self.uygulama.guncel.add(self)   # hücre gösterimi güncel veriyle çalışsın
        n = len(tablo)
        i, j = max(((i, j) for i in range(n) for j in range(n) if i or j), key=lambda h: abs(tablo[h[0]][h[1]]))
        self.hucre_goster(i, j)

    def hucre_goster(self, i: int, j: int) -> None:
        if not self.guncel_mi():
            return
        baslik, satirlar, sayilan = self.adimlar(self.uygulama.sbox_al().tablo, i, j)
        self.matris.sec(i, j)
        self.hucre_baslik.configure(text=baslik)
        self.hucre_tablosu.doldur(satirlar, ["iyi" if s else "" for s in sayilan])

    def uzerine_gelindi(self, i: int, j: int) -> None:
        if not self.guncel_mi():
            return
        yaz = self.uygulama.cisim.onaltilik
        self.uzerinde.configure(text=f"[{yaz(i)}][{yaz(j)}] = {self.matris.matris[i][j]}   (hesabı için tıkla)")

    def temizle(self) -> None:
        for etiket in (self.ozet, self.uzerinde, self.hucre_baslik):
            etiket.configure(text="")
        self.matris.temizle()
        self.hucre_tablosu.doldur([])
