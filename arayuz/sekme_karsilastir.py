"""8. sekme: birkaç fonksiyonun S-kutularını yan yana karşılaştırır."""

import tkinter as tk
from tkinter import ttk

from algoritmalar.karsilastir import Olcum, en_iyiler, olc
from arayuz.araclar import KALIN, KENAR, KOD, SOLUK, YESIL, Sekme, Tablo, yazi
from arayuz.dil import c, hata_cevir

ORNEK = "x^-1\nx^3\nx^2\n2x^-1 + 1"
MAKS_FONKSIYON = 8   # m = 10'da bir kutunun DDT ve LAT'ı yaklaşık 2 saniye sürer
SUTUNLAR = [("S(x)", 260), ("Birebir mi?", 130), ("En büyük DDT", 150), ("En olası fark", 150), ("Doğrusalsızlık", 160)]


class KarsilastirSekmesi(Sekme):
    ad = "8. Karşılaştırma"
    basit = ("Farklı fonksiyonların ürettiği kutuları yan yana ölçer. İyi bir kutu birebir olur, en büyük DDT değeri "
             "küçük, doğrusalsızlığı büyük çıkar. En dayanıklı olan yeşil gösterilir.")

    def kur(self) -> None:
        yazi(self, c("Her satıra bir fonksiyon yaz (en fazla {n}). Hepsi üstteki P(x) ile hesaplanır.",
                     n=MAKS_FONKSIYON), renk=SOLUK).pack(fill=tk.X, pady=(0, 6))
        ust = ttk.Frame(self)
        ust.pack(fill=tk.X)
        self.fonksiyonlar = tk.Text(ust, height=6, width=40, font=KOD, relief=tk.FLAT, highlightthickness=1,
                                    highlightbackground=KENAR)
        self.fonksiyonlar.insert("1.0", ORNEK)
        self.fonksiyonlar.pack(side=tk.LEFT)
        self.girdiler = [self.fonksiyonlar]
        ttk.Button(ust, text=c("Karşılaştır"), style="Ana.TButton", command=self.calistir).pack(
            side=tk.LEFT, anchor=tk.S, padx=(12, 0))
        self.sonuc = yazi(self, font=KALIN, renk=YESIL)
        self.sonuc.pack(fill=tk.X, pady=(10, 4))
        # Tablodan önce yerleşir ki pencere küçülünce yazı değil tablo kısalsın
        yazi(self, c("Bir satıra çift tıklarsan o fonksiyon 5. sekmede açılır; DDT ve LAT da ona göre hesaplanır."),
             renk=SOLUK).pack(side=tk.BOTTOM, fill=tk.X, pady=(6, 0))
        self.tablo = Tablo(self, SUTUNLAR)
        self.tablo.pack(fill=tk.BOTH, expand=True)
        self.tablo.agac.bind("<Double-1>", self.sekmede_ac)
        self.olcumler: list[Olcum] = []

    def yenile(self) -> None:
        self.temizle()
        satirlar = [(no, s.strip()) for no, s in enumerate(self.fonksiyonlar.get("1.0", tk.END).splitlines(), 1)
                    if s.strip()]
        if not satirlar:
            raise ValueError(c("Karşılaştırmak için en az bir fonksiyon yaz."))
        if len(satirlar) > MAKS_FONKSIYON:
            raise ValueError(c("En fazla {n} fonksiyon karşılaştırılabilir.", n=MAKS_FONKSIYON))
        cisim, olcumler = self.uygulama.cisim, []
        for no, ifade in satirlar:
            try:
                olcumler.append(olc(cisim, ifade))
            except ValueError as hata:
                raise ValueError(c("{no}. satır: {hata}", no=no, hata=hata_cevir(str(hata)))) from None
        self.olcumler, iyiler = olcumler, en_iyiler(olcumler)
        self.tablo.doldur([(o.ifade, c("evet") if o.birebir else c("hayır"), o.en_buyuk_ddt,
                            f"{o.en_buyuk_ddt}/{cisim.boyut}", o.dogrusalsizlik) for o in olcumler],
                          ["iyi" if o in iyiler else "" for o in olcumler])
        adlar = ",  ".join(dict.fromkeys(o.ifade for o in iyiler))
        self.sonuc.configure(text=c("En dayanıklı: {adlar}", adlar=adlar) if iyiler[0].birebir else
                             c("Hiçbiri birebir değil; aralarında en dayanıklısı: {adlar}", adlar=adlar))

    def sekmede_ac(self, olay: tk.Event) -> None:
        satir = self.tablo.agac.identify_row(olay.y)
        if satir and self.guncel_mi():
            self.uygulama.sbox_ac(self.olcumler[self.tablo.agac.index(satir)].ifade)

    def temizle(self) -> None:
        self.olcumler = []
        self.sonuc.configure(text="")
        self.tablo.doldur([])
