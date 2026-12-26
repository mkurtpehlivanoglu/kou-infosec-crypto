"""5. sekme: haritalama fonksiyonundan S-kutusu."""

import tkinter as tk
from tkinter import ttk

from arayuz.araclar import (KALIN, KENAR, KIRMIZI, KOD, MAVI, METIN, SOLUK, YESIL, ZEMIN, OynatDugmesi, Sekme, Tablo,
                            degistir, giris, yazi)
from arayuz.dil import c


class SboxSekmesi(Sekme):
    ad = "5. S-Kutusu"
    basit = ("S-kutusu bir değiştirme tablosudur: x girer, S(x) çıkar. Şifreler veriyi karıştırmak için bunu kullanır. "
             "Soldan bir satır seç, bitlerin nasıl değiştiğini sağda gör.")

    def kur(self) -> None:
        satir = ttk.Frame(self)
        satir.pack(fill=tk.X)
        ttk.Label(satir, text="S(x) =").pack(side=tk.LEFT)
        self.ifade = giris(satir, "x^-1", 26, self.uygulama.sbox_degisti)
        self.ifade.pack(side=tk.LEFT, padx=(6, 12))
        self.girdiler = [self.ifade]
        ttk.Button(satir, text=c("Oluştur"), style="Ana.TButton",
                   command=self.uygulama.sbox_degisti).pack(side=tk.LEFT, padx=(0, 16))
        for ornek in ("x^-1", "x^3", "x^2", "2x^-1 + 1"):
            ttk.Button(satir, text=ornek, command=lambda o=ornek: self.ornek(o)).pack(side=tk.LEFT, padx=(0, 6))
        self.oynat = OynatDugmesi(satir, lambda: len(self.tablo.agac.get_children()), self.satir_sec,
                                  lambda: self.oynat.dur())
        self.oynat.pack(side=tk.RIGHT)
        yazi(self, c("Kullanılabilir: x, sabitler (3, 0x3, 0b11), üreteç g, + · çarpma (* ya da yan yana), "
                     "tam sayı üs (x^-1 = ters), ters(...), parantez."), renk=SOLUK).pack(fill=tk.X, pady=(6, 2))
        self.durum = yazi(self, font=KALIN)
        self.durum.pack(fill=tk.X)
        liste = ttk.Frame(self)
        liste.pack(fill=tk.X, pady=(4, 8))
        ttk.Label(liste, text=c("Dizi:")).pack(side=tk.LEFT)
        self.dizi = ttk.Entry(liste, font=KOD, state="readonly")
        self.dizi.pack(side=tk.LEFT, fill=tk.X, expand=True, padx=6)
        self.kopya = ttk.Button(liste, text=c("Kopyala"), command=self.kopyala)
        self.kopya.pack(side=tk.LEFT)

        alt = ttk.Frame(self)
        alt.pack(fill=tk.BOTH, expand=True)
        alt.columnconfigure((0, 1), weight=1, uniform="a")
        alt.rowconfigure(0, weight=1)
        self.tablo = Tablo(alt, [("x", 90), ("x ikilik", 120), ("S(x)", 90), ("S(x) ikilik", 130)])
        self.tablo.grid(row=0, column=0, sticky=tk.NSEW, padx=(0, 12))
        self.tablo.agac.bind("<<TreeviewSelect>>", lambda _olay: self.sema_ciz())
        self.sema = tk.Canvas(alt, bg=ZEMIN, highlightthickness=1, highlightbackground=KENAR)
        self.sema.grid(row=0, column=1, sticky=tk.NSEW)
        self.sema.bind("<Configure>", lambda _olay: self.sema_ciz())

    def ornek(self, ifade: str) -> None:
        degistir(self.ifade, ifade)
        self.uygulama.sbox_degisti()

    def yenile(self) -> None:
        self.oynat.dur()
        cisim, s = self.uygulama.cisim, self.uygulama.sbox_al()
        if s.birebir:
            self.durum.configure(text=c("Birebir: her çıkış tam bir kez geliyor, kutunun tersi alınabilir."), fg=YESIL)
        else:
            self.durum.configure(text=c("Birebir değil: {n} girişten yalnızca {k} farklı çıkış oluşuyor, tersi "
                                        "alınamaz. Tekrar eden çıkışlar kırmızı.", n=cisim.boyut, k=len(set(s.tablo))), fg=KIRMIZI)
        self._dizi_yaz("[" + ", ".join(cisim.onaltilik(y) for y in s.tablo) + "]")
        sayilar = [0] * cisim.boyut
        for y in s.tablo:
            sayilar[y] += 1
        self.tablo.doldur([(cisim.onaltilik(x), cisim.ikilik(x), cisim.onaltilik(y), cisim.ikilik(y)) for x, y in enumerate(s.tablo)],
                          ["kotu" if sayilar[y] > 1 else "" for y in s.tablo])
        self.satir_sec(min(2, cisim.boyut - 1))

    def satir_sec(self, x: int) -> None:
        satir = self.tablo.agac.get_children()[x]
        self.tablo.agac.selection_set(satir)
        self.tablo.agac.see(satir)

    def secim(self) -> int | None:
        secili = self.tablo.agac.selection()
        return self.tablo.agac.index(secili[0]) if secili else None

    def secimi_yukle(self, secim: int) -> None:
        self.satir_sec(secim)

    def sema_ciz(self) -> None:
        """Seçili x'in bitlerini kutuya girerken, S(x)'in bitlerini çıkarken çizer."""
        t = self.sema
        t.delete("all")
        x = self.secim()
        if x is None or not self.guncel_mi():
            return
        cisim, s = self.uygulama.cisim, self.uygulama.sbox
        orta = t.winfo_width() / 2
        kare = min(26, max(12, (t.winfo_height() - 100) / cisim.m - 6))
        boy = cisim.m * (kare + 6)
        ust = max(44, (t.winfo_height() - boy) / 2)
        sol, sag = orta - 70, orta + 70
        t.create_rectangle(sol, ust - 6, sag, ust + boy, outline=MAVI, width=2, fill="#EFF6FF")
        t.create_text(orta, ust + boy / 2 - 10, text=c("S-kutusu"), font=KALIN, fill=MAVI)
        t.create_text(orta, ust + boy / 2 + 10, text=s.ifade, font=KOD, fill=METIN, width=130)
        self._bitleri_ciz("x", x, sol - 70, kare, ust, (sol - 70 + kare, sol))
        self._bitleri_ciz("S(x)", s.tablo[x], sag + 70 - kare, kare, ust, (sag, sag + 70 - kare))

    def _bitleri_ciz(self, ad: str, deger: int, sol: float, kare: float, ust: float, ok: tuple[float, float]) -> None:
        t, cisim = self.sema, self.uygulama.cisim
        t.create_text(sol + kare / 2, ust - 22, text=f"{ad} = {cisim.onaltilik(deger)}", font=KALIN, fill=METIN)
        for i, bit in enumerate(cisim.ikilik(deger)):
            y = ust + i * (kare + 6)
            dolu = bit == "1"
            t.create_rectangle(sol, y, sol + kare, y + kare, outline=MAVI, fill=MAVI if dolu else ZEMIN)
            t.create_text(sol + kare / 2, y + kare / 2, text=bit, font=KALIN, fill=ZEMIN if dolu else MAVI)
            t.create_line(ok[0] + 3, y + kare / 2, ok[1] - 3, y + kare / 2, fill=MAVI, arrow=tk.LAST)

    def kopyala(self) -> None:
        self.clipboard_clear()
        self.clipboard_append(self.dizi.get())
        self.kopya.configure(text=c("Kopyalandı"))
        self.kopya.after(1200, lambda: self.kopya.winfo_exists() and self.kopya.configure(text=c("Kopyala")))

    def _dizi_yaz(self, metin: str) -> None:
        self.dizi.configure(state="normal")
        degistir(self.dizi, metin)
        self.dizi.configure(state="readonly")

    def temizle(self) -> None:
        self.oynat.dur()
        self.durum.configure(text="")
        self._dizi_yaz("")
        self.tablo.doldur([])
        self.sema.delete("all")
