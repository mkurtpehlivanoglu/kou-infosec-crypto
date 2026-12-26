"""Sekmelerin ortak kullandığı görünüm parçaları (renkler, tablo, renkli matris, adım adım gösterme)."""

import tkinter as tk
from tkinter import ttk

from arayuz.dil import c

ZEMIN, KART, KENAR = "#FFFFFF", "#F1F5F9", "#CBD5E1"
METIN, SOLUK = "#0F172A", "#475569"
MAVI, KIRMIZI, YESIL = "#1D4ED8", "#B91C1C", "#15803D"
YESIL_ZEMIN, KIRMIZI_ZEMIN, MAVI_ZEMIN = "#DCFCE7", "#FEE2E2", "#EFF6FF"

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
    s.configure("Dil.Toolbutton", background=KART, foreground=SOLUK, padding=(10, 4), anchor=tk.CENTER)
    s.map("Dil.Toolbutton", background=[("selected", MAVI), ("active", KENAR)], foreground=[("selected", "#FFFFFF")])
    s.configure("TEntry", fieldbackground=ZEMIN, bordercolor=KENAR, padding=5)
    s.configure("TCombobox", fieldbackground=ZEMIN, background=KART, bordercolor=KENAR, padding=5,
                postoffset=(0, 0, 110, 0))   # açılan liste kutudan geniş olsun
    kok.option_add("*TCombobox*Listbox.font", KOD)
    s.configure("TNotebook", background=ZEMIN, bordercolor=KENAR)
    s.configure("TNotebook.Tab", background=KART, foreground=SOLUK, padding=(12, 7))
    s.map("TNotebook.Tab", background=[("selected", ZEMIN)], foreground=[("selected", MAVI)])
    s.configure("Treeview", background=ZEMIN, fieldbackground=ZEMIN, rowheight=25, font=KOD, bordercolor=KENAR)
    s.configure("Treeview.Heading", background=KART, font=KALIN, padding=4)
    s.map("Treeview", background=[("selected", "#DBEAFE")], foreground=[("selected", METIN)])


def yazi(ust: tk.Misc, metin: str = "", font=YAZI, renk: str = METIN) -> tk.Label:
    """Sola yaslı, pencere daralınca alt satıra geçen etiket."""
    e = tk.Label(ust, text=metin, font=font, fg=renk, bg=ZEMIN, justify=tk.LEFT, anchor=tk.W)
    e.bind("<Configure>", lambda olay: e.configure(wraplength=max(olay.width - 2 * int(str(e.cget("padx"))) - 6, 80)))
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


def girdi_oku(girdi):
    """Metin kutusu, çok satırlı metin ya da seçenek: içindeki değeri verir."""
    return girdi.get("1.0", "end-1c") if isinstance(girdi, tk.Text) else girdi.get()


def girdi_yaz(girdi, deger) -> None:
    if isinstance(girdi, tk.Text):
        girdi.delete("1.0", tk.END)
        girdi.insert("1.0", deger)
    elif isinstance(girdi, ttk.Entry):
        degistir(girdi, deger)
    else:
        girdi.set(deger)


class OynatDugmesi(ttk.Button):
    """Bir hesabı zamanlayıcıyla satır satır gösterir. Oynarken yeniden basılırsa hemen sona gider.

    adet():  kaç adım var        kare(i): i. adımı göster        bitti(): sonucun tamamını göster
    """

    def __init__(self, ust: tk.Misc, adet, kare, bitti) -> None:
        super().__init__(ust, text=c("▶ Adım adım göster"), command=self.bas)
        self.adet, self.kare, self.bitti = adet, kare, bitti
        self.bekleyen = None
        self.bind("<Destroy>", lambda _olay: self._iptal())   # dil değişince eski düğme çalışmayı sürdürmesin

    def bas(self) -> None:
        if self.bekleyen:
            self.dur()
            self.bitti()
        elif n := self.adet():
            self.configure(text=c("■ Bitir"))
            # Az satırda okunacak kadar yavaş, çok satırda sıkmayacak kadar hızlı
            self._ilerle(0, n, max(15, min(700, 6000 // n)))

    def _ilerle(self, i: int, n: int, ara: int) -> None:
        if i == n:
            self.dur()
            self.bitti()
            return
        self.bekleyen = self.after(ara, self._ilerle, i + 1, n, ara)
        self.kare(i)

    def _iptal(self) -> None:
        if self.bekleyen:
            self.after_cancel(self.bekleyen)
            self.bekleyen = None

    def dur(self) -> None:
        self._iptal()
        self.configure(text=c("▶ Adım adım göster"))


class Tablo(ttk.Frame):
    """Kaydırma çubuklu tablo. Satırlar 'iyi' ya da 'kotu' olarak renklendirilebilir."""

    def __init__(self, ust: tk.Misc, sutunlar: list[tuple[str, int]], yukseklik: int = 10,
                 yaslama: str = tk.CENTER) -> None:
        super().__init__(ust)
        kodlar = [str(i) for i in range(len(sutunlar))]
        self.agac = ttk.Treeview(self, columns=kodlar, show="headings", height=yukseklik)
        for i, (kod, (baslik, genislik)) in enumerate(zip(kodlar, sutunlar)):
            self.agac.heading(kod, text=c(baslik), anchor=yaslama)
            self.agac.column(kod, width=genislik, minwidth=40, anchor=yaslama, stretch=i == len(kodlar) - 1)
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
            self.ekle(satir, etiketler[i] if etiketler else "")

    def ekle(self, satir: tuple, etiket: str = "") -> str:
        return self.agac.insert("", tk.END, values=satir, tags=(etiket,) if etiket else ())


def karistir(hedef: str, oran: float) -> str:
    """Beyazdan hedef renge doğru, oran kadar koyulaşan renk."""
    kanallar = [int(hedef[i:i + 2], 16) for i in (1, 3, 5)]
    return "#" + "".join(f"{round(255 + (k - 255) * oran):02x}" for k in kanallar)


class RenkliMatris(ttk.Frame):
    """DDT, LAT ve matris sonucu için: değer büyüdükçe koyulaşan, tıklanabilen hücreler."""

    SAYI_SINIRI = 32   # bundan büyük tabloda sayılar sığmaz, sadece renk çizilir

    def __init__(self, ust: tk.Misc, tiklaninca, uzerindeyken=None, eksenler: tuple[str, str] = ("i", "j")) -> None:
        super().__init__(ust)
        self.eksenler = eksenler   # (satır, sütun) adları, sol üst köşeye yazılır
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
        self.tuval.bind("<Configure>", lambda _olay: self._boyut_degisti())
        self.tuval.bind("<Destroy>", lambda _olay: self._bekleyeni_iptal())
        self.bekleyen = None
        self.sigdir = False
        self.secili: tuple[int, int] | None = None
        self.tuval.bind("<Motion>", lambda o: self._bildir(o, self.uzerindeyken))

    def temizle(self) -> None:
        self.matris, self.secili = [], None
        self.tuval.delete("all")

    def _sigan_hucre(self, n: int) -> int:
        """n satırın kaydırmadan görüneceği hücre boyu; sayılar okunsun diye 18 pikselin altına inmez."""
        return max(18, min(40, (self.tuval.winfo_height() - 34 - 8) // n))

    def _boyut_degisti(self) -> None:
        # Pencere sürüklenirken her pikselde çizmemek için kısa bir süre beklenir.
        self._bekleyeni_iptal()
        self.bekleyen = self.after(80, self._yeniden_sigdir)

    def _bekleyeni_iptal(self) -> None:
        if self.bekleyen:
            self.after_cancel(self.bekleyen)
            self.bekleyen = None

    def _yeniden_sigdir(self) -> None:
        self.bekleyen = None
        if self.sigdir and self.matris and self._sigan_hucre(len(self.matris)) != self.hucre:
            secili = self.secili
            self.ciz(self.matris, self.en_buyuk, self.yazdir)
            if secili:
                self.sec(*secili)

    def ciz(self, matris: list[list[int]], en_buyuk: int, yazdir=str, hucre: int | None = None) -> None:
        self.temizle()
        self.matris, n, k = matris, len(matris), len(matris[0])
        self.en_buyuk, self.yazdir = en_buyuk, yazdir
        sayili = n <= self.SAYI_SINIRI
        self.sigdir = sayili and hucre is None   # hücre boyu verilmediyse pencereye göre ayarlanır
        self.hucre = hucre or (self._sigan_hucre(n) if sayili else max(1, 600 // n))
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
        t.create_text(kenar / 2, 9, text=f"{self.eksenler[1]} →", font=KUCUK, fill=MAVI)
        t.create_text(kenar / 2, 25, text=f"{self.eksenler[0]} ↓", font=KUCUK, fill=MAVI)
        for j in range(k):
            t.create_text(kenar + j * h + h / 2, kenar / 2, text=f"{j:X}", font=KUCUK, fill=SOLUK)
        for i in range(n):
            t.create_text(kenar / 2, kenar + i * h + h / 2, text=f"{i:X}", font=KUCUK, fill=SOLUK)
            for j in range(k):
                deger = self.matris[i][j]
                renk, oran = self._renk(deger, en_buyuk)
                x, y = kenar + j * h, kenar + i * h
                t.create_rectangle(x, y, x + h, y + h, fill=renk, outline=KENAR)
                t.create_text(x + h / 2, y + h / 2, text=yazdir(deger), font=YAZI if h >= 22 else KUCUK,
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
        self.secili = i, j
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
    basit = ""               # yeni başlayanlar için sekmenin başında duran anlatım
    cisim_gerekli = True     # False ise sekme geçerli bir polinom olmadan da çalışır

    def __init__(self, ust: tk.Misc, uygulama) -> None:
        super().__init__(ust, padding=12)
        self.uygulama = uygulama
        self.girdiler: list = []   # dil değişince korunacak kutular
        self.kur()
        self.anlatim = yazi(self, c(self.basit))
        self.anlatim.configure(bg=MAVI_ZEMIN, padx=10, pady=7)
        self.ilk_parca = self.pack_slaves()[0]
        self.anlatimi_ayarla()

    def anlatimi_ayarla(self) -> None:
        """Üstteki 'Basit anlatım' kutusuna göre anlatımı gösterir ya da gizler."""
        if self.basit and self.uygulama.basit_anlatim.get():
            self.anlatim.pack(fill=tk.X, pady=(0, 10), before=self.ilk_parca)
        else:
            self.anlatim.pack_forget()

    def kur(self) -> None:
        """Sekmenin parçalarını yerleştirir (bir kez çalışır)."""

    def yenile(self) -> None:
        """Yeniden hesaplar ve gösterir. Hatalı girdide ValueError verir."""

    def temizle(self) -> None:
        """Eski sonuçları siler; hata varken ekranda yanlış sonuç kalmasın diye."""

    def secim(self):
        """Ekranda seçili olan şey (hücre ya da satır); dil değişince geri yüklenir."""

    def secimi_yukle(self, secim) -> None:
        """secim() ile alınan seçimi yeniden yapar."""

    def calistir(self) -> None:
        self.uygulama.sekmeyi_yenile(self)

    def guncel_mi(self) -> bool:
        """Ekrandaki sonuç şu anki cisim ve S-kutusuna mı ait? Değilse tıklama ve çizim yapılmaz."""
        return self in self.uygulama.guncel
