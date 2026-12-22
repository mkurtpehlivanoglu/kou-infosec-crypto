"""Sekmelerin ortak kullandığı görünüm parçaları (renkler, tablo, renkli matris)."""

import tkinter as tk
from tkinter import ttk

ZEMIN, KART, KENAR = "#FFFFFF", "#F1F5F9", "#CBD5E1"
METIN, SOLUK = "#0F172A", "#475569"
MAVI, KIRMIZI, YESIL = "#1D4ED8", "#B91C1C", "#15803D"
YESIL_ZEMIN, KIRMIZI_ZEMIN = "#DCFCE7", "#FEE2E2"

YAZI, KALIN, BASLIK = ("Segoe UI", 10), ("Segoe UI", 10, "bold"), ("Segoe UI", 13, "bold")
KUCUK, KOD = ("Segoe UI", 9), ("Consolas", 11)


def stil_kur(kok: tk.Tk) -> None:
    s = ttk.Style(kok)
    s.theme_use("clam")
    s.configure(".", background=ZEMIN, foreground=METIN, font=YAZI)
    s.configure("TButton", background=KART, bordercolor=KENAR, padding=(10, 5))
    s.map("TButton", background=[("active", KENAR)])
    s.configure("Ana.TButton", background=MAVI, foreground="#FFFFFF", font=KALIN, padding=(14, 6))
    s.map("Ana.TButton", background=[("active", "#1E40AF")])
    s.configure("TEntry", fieldbackground=ZEMIN, bordercolor=KENAR, padding=5)
    s.configure("TNotebook", background=ZEMIN, bordercolor=KENAR)
    s.configure("TNotebook.Tab", background=KART, foreground=SOLUK, padding=(12, 7))
    s.map("TNotebook.Tab", background=[("selected", ZEMIN)], foreground=[("selected", MAVI)])
    s.configure("Treeview", background=ZEMIN, fieldbackground=ZEMIN, rowheight=25, font=KOD, bordercolor=KENAR)
    s.configure("Treeview.Heading", background=KART, font=KALIN, padding=4)
    s.map("Treeview", background=[("selected", "#DBEAFE")], foreground=[("selected", METIN)])


def yazi(ust: tk.Misc, metin: str = "", font=YAZI, renk: str = METIN) -> tk.Label:
    """Sola yaslı, pencere daralınca alt satıra geçen etiket."""
    e = tk.Label(ust, text=metin, font=font, fg=renk, bg=ZEMIN, justify=tk.LEFT, anchor=tk.W)
    e.bind("<Configure>", lambda olay: e.configure(wraplength=max(olay.width - 4, 80)))
    return e


def giris(ust: tk.Misc, metin: str, genislik: int, enter) -> ttk.Entry:
    """Enter'a basınca verilen işi yapan metin kutusu."""
    e = ttk.Entry(ust, width=genislik, font=KOD)
    e.insert(0, metin)
    e.bind("<Return>", lambda _olay: enter())
    return e


def degistir(kutu: ttk.Entry, metin: str) -> None:
    kutu.delete(0, tk.END)
    kutu.insert(0, metin)


class Tablo(ttk.Frame):
    """Kaydırma çubuklu tablo. Satırlar 'iyi' ya da 'kotu' olarak renklendirilebilir."""

    def __init__(self, ust: tk.Misc, sutunlar: list[tuple[str, int]], yukseklik: int = 10) -> None:
        super().__init__(ust)
        kodlar = [str(i) for i in range(len(sutunlar))]
        self.agac = ttk.Treeview(self, columns=kodlar, show="headings", height=yukseklik)
        for i, (kod, (baslik, genislik)) in enumerate(zip(kodlar, sutunlar)):
            self.agac.heading(kod, text=baslik)
            self.agac.column(kod, width=genislik, minwidth=40, anchor=tk.CENTER, stretch=i == len(kodlar) - 1)
        self.agac.tag_configure("iyi", background=YESIL_ZEMIN)
        self.agac.tag_configure("kotu", background=KIRMIZI_ZEMIN)
        dikey = ttk.Scrollbar(self, orient=tk.VERTICAL, command=self.agac.yview)
        yatay = ttk.Scrollbar(self, orient=tk.HORIZONTAL, command=self.agac.xview)
        self.agac.configure(yscrollcommand=dikey.set, xscrollcommand=yatay.set)
        self.rowconfigure(0, weight=1)
        self.columnconfigure(0, weight=1)
        self.agac.grid(row=0, column=0, sticky=tk.NSEW)
        dikey.grid(row=0, column=1, sticky=tk.NS)
        yatay.grid(row=1, column=0, sticky=tk.EW)

    def doldur(self, satirlar: list[tuple], etiketler: list[str] | None = None) -> None:
        self.agac.delete(*self.agac.get_children())
        for i, satir in enumerate(satirlar):
            self.agac.insert("", tk.END, values=satir, tags=(etiketler[i],) if etiketler else ())


def karistir(hedef: str, oran: float) -> str:
    """Beyazdan hedef renge doğru, oran kadar koyulaşan renk."""
    kanallar = [int(hedef[i:i + 2], 16) for i in (1, 3, 5)]
    return "#" + "".join(f"{round(255 + (k - 255) * oran):02x}" for k in kanallar)


class RenkliMatris(ttk.Frame):
    """DDT, LAT ve matris sonucu için: değer büyüdükçe koyulaşan, tıklanabilen hücreler."""

    SAYI_SINIRI = 32   # bundan büyük tabloda sayılar sığmaz, sadece renk çizilir

    def __init__(self, ust: tk.Misc, tiklaninca, uzerindeyken=None) -> None:
        super().__init__(ust)
        self.tiklaninca, self.uzerindeyken = tiklaninca, uzerindeyken
        self.matris: list[list[int]] = []
        self.tuval = tk.Canvas(self, bg=ZEMIN, highlightthickness=1, highlightbackground=KENAR)
        dikey = ttk.Scrollbar(self, orient=tk.VERTICAL, command=self.tuval.yview)
        yatay = ttk.Scrollbar(self, orient=tk.HORIZONTAL, command=self.tuval.xview)
        self.tuval.configure(yscrollcommand=dikey.set, xscrollcommand=yatay.set)
        self.rowconfigure(0, weight=1)
        self.columnconfigure(0, weight=1)
        self.tuval.grid(row=0, column=0, sticky=tk.NSEW)
        dikey.grid(row=0, column=1, sticky=tk.NS)
        yatay.grid(row=1, column=0, sticky=tk.EW)
        self.tuval.bind("<Button-1>", lambda o: self._bildir(o, self.tiklaninca))
        self.tuval.bind("<Motion>", lambda o: self._bildir(o, self.uzerindeyken))

    def temizle(self) -> None:
        self.matris = []
        self.tuval.delete("all")

    def ciz(self, matris: list[list[int]], en_buyuk: int, yazdir=str, hucre: int | None = None) -> None:
        self.temizle()
        self.matris, n, k = matris, len(matris), len(matris[0])
        sayili = n <= self.SAYI_SINIRI
        self.hucre = hucre or (max(26, min(44, 420 // n)) if sayili else max(1, 600 // n))
        self.kenar = 34 if sayili else 4
        if sayili:
            self._sayili_ciz(n, k, en_buyuk, yazdir)
        else:
            self._resim_ciz(en_buyuk)
        self.tuval.configure(scrollregion=(0, 0, self.kenar + k * self.hucre + 8, self.kenar + n * self.hucre + 8))
        self.tuval.xview_moveto(0)
        self.tuval.yview_moveto(0)

    def _renk(self, deger: int, en_buyuk: int) -> tuple[str, float]:
        oran = min(1.0, abs(deger) / en_buyuk) * 0.85 if en_buyuk else 0.0
        return karistir(KIRMIZI if deger < 0 else MAVI, oran), oran

    def _sayili_ciz(self, n: int, k: int, en_buyuk: int, yazdir) -> None:
        h, kenar, t = self.hucre, self.kenar, self.tuval
        for j in range(k):
            t.create_text(kenar + j * h + h / 2, kenar / 2, text=f"{j:X}", font=KUCUK, fill=SOLUK)
        for i in range(n):
            t.create_text(kenar / 2, kenar + i * h + h / 2, text=f"{i:X}", font=KUCUK, fill=SOLUK)
            for j in range(k):
                deger = self.matris[i][j]
                renk, oran = self._renk(deger, en_buyuk)
                x, y = kenar + j * h, kenar + i * h
                t.create_rectangle(x, y, x + h, y + h, fill=renk, outline=KENAR)
                t.create_text(x + h / 2, y + h / 2, text=yazdir(deger), font=YAZI,
                              fill="#FFFFFF" if oran > 0.5 else METIN)

    def _resim_ciz(self, en_buyuk: int) -> None:
        # Binlerce dikdörtgen yerine tek resim: büyük tabloda pencere donmasın diye.
        renkler = {d: self._renk(d, en_buyuk)[0] for satir in self.matris for d in satir}
        resim = tk.PhotoImage(width=len(self.matris), height=len(self.matris))
        resim.put(" ".join("{" + " ".join(renkler[d] for d in satir) + "}" for satir in self.matris))
        self.resim = resim.zoom(self.hucre)   # referans tutulmazsa resim silinir
        self.tuval.create_image(self.kenar, self.kenar, image=self.resim, anchor=tk.NW)

    def sec(self, i: int, j: int) -> None:
        """Seçili hücrenin çevresine çerçeve çizer."""
        self.tuval.delete("secim")
        x, y = self.kenar + j * self.hucre, self.kenar + i * self.hucre
        self.tuval.create_rectangle(x, y, x + self.hucre, y + self.hucre, outline="#F59E0B", width=3, tags="secim")

    def _bildir(self, olay: tk.Event, yapilacak) -> None:
        """Farenin altındaki hücreyi bulur ve yapılacak işi o hücreyle çağırır."""
        if not self.matris or yapilacak is None:
            return
        i = int((self.tuval.canvasy(olay.y) - self.kenar) // self.hucre)
        j = int((self.tuval.canvasx(olay.x) - self.kenar) // self.hucre)
        if 0 <= i < len(self.matris) and 0 <= j < len(self.matris[0]):
            yapilacak(i, j)


class Sekme(ttk.Frame):
    """Bütün sekmelerin temeli. uygulama: ortak cismi ve S-kutusunu tutan pencere."""

    ad = ""

    def __init__(self, ust: tk.Misc, uygulama) -> None:
        super().__init__(ust, padding=12)
        self.uygulama = uygulama
        self.kur()

    def kur(self) -> None:
        """Sekmenin parçalarını yerleştirir (bir kez çalışır)."""

    def yenile(self) -> None:
        """Yeniden hesaplar ve gösterir. Hatalı girdide ValueError verir."""

    def temizle(self) -> None:
        """Eski sonuçları siler; hata varken ekranda yanlış sonuç kalmasın diye."""

    def calistir(self) -> None:
        self.uygulama.sekmeyi_yenile(self)

    def guncel_mi(self) -> bool:
        """Ekrandaki sonuç şu anki cisim ve S-kutusuna mı ait? Değilse tıklama ve çizim yapılmaz."""
        return self in self.uygulama.guncel
