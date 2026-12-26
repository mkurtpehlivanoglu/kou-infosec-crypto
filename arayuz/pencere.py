"""Ana pencere: polinom bir kez girilir, bütün sekmeler aynı cismi kullanır."""

import tkinter as tk
from tkinter import ttk

from algoritmalar.cisim import MAKS_M, GF2m
from algoritmalar.karsilastir import olc
from algoritmalar.polinom import cisim_polinomu_oku, derece, metne_cevir
from algoritmalar.rabin import indirgenemez_mi, indirgenemezler
from algoritmalar.sbox import SKutusu, sbox_olustur
from arayuz.araclar import BASLIK, KALIN, KIRMIZI, KOD, KIRMIZI_ZEMIN, MAVI, YAZI, Sekme, degistir, girdi_oku, girdi_yaz, giris, \
    stil_kur, yazi
from arayuz.dil import DILLER, c, dil_sec, hata_cevir
from arayuz.sekme_baslangic import BaslangicSekmesi
from arayuz.sekme_carpim import CarpimSekmesi
from arayuz.sekme_ddt import DdtSekmesi
from arayuz.sekme_elemanlar import ElemanlarSekmesi
from arayuz.sekme_karsilastir import KarsilastirSekmesi
from arayuz.sekme_lat import LatSekmesi
from arayuz.sekme_matris import MatrisSekmesi
from arayuz.sekme_rabin import RabinSekmesi
from arayuz.sekme_sbox import SboxSekmesi

SEKMELER = (BaslangicSekmesi, ElemanlarSekmesi, CarpimSekmesi, MatrisSekmesi, RabinSekmesi, SboxSekmesi, DdtSekmesi,
            LatSekmesi, KarsilastirSekmesi)
ORNEKLER = (("GF(2³)", 3, "x^3+x+1"), ("GF(2⁴)", 4, "x^4+x+1"))

HIZLI_M = 8   # buraya kadar DDT ve LAT ölçüleri beklemeden hesaplanır; daha büyükte sekmesi açılınca


class Uygulama:
    def __init__(self) -> None:
        self.cisim: GF2m | None = None
        self.sbox: SKutusu | None = None
        self.cisim_hatasi = ""
        self.indirgenebilir = False       # girilen polinom indirgenebilir olduğu için mi reddedildi
        self.olculer: dict[str, int] = {}   # özet satırındaki DDT ve LAT ölçüleri
        self.guncel: set[Sekme] = set()   # sonucu şu anki cisim ve S-kutusuyla uyumlu sekmeler

        self.kok = tk.Tk()
        # Küçük ekranda pencerenin altı görev çubuğunun arkasında kalmasın.
        en, boy = min(1180, self.kok.winfo_screenwidth() - 40), min(820, self.kok.winfo_screenheight() - 120)
        self.kok.geometry(f"{en}x{boy}+{(self.kok.winfo_screenwidth() - en) // 2}+20")
        self.kok.minsize(940, 560)
        stil_kur(self.kok)
        self.dil = tk.StringVar(self.kok, "tr")
        self.basit_anlatim = tk.BooleanVar(self.kok, True)
        self._pencereyi_kur()
        self.polinom_degisti()

    def _pencereyi_kur(self) -> None:
        """Bütün parçaları seçili dilde kurar. Dil değişince yeniden çağrılır."""
        dil_sec(self.dil.get())
        self.kok.title(c("GF(2^m), S-Kutusu, DDT ve LAT"))
        self.ana = ana = ttk.Frame(self.kok, padding=14)
        ana.pack(fill=tk.BOTH, expand=True)
        self._ust_kismi_kur(ana)

        self.defter = ttk.Notebook(ana)
        self.defter.pack(fill=tk.BOTH, expand=True, pady=(10, 0))
        self.sekmeler = [sinif(self.defter, self) for sinif in SEKMELER]
        for sekme in self.sekmeler:
            self.defter.add(sekme, text=c(sekme.ad))
        self.rabin = next(s for s in self.sekmeler if isinstance(s, RabinSekmesi))
        self.sbox_sekmesi = next(s for s in self.sekmeler if isinstance(s, SboxSekmesi))
        self.sekmeler[0].sekmeleri_bagla(self.sekmeler[1:])
        self.defter.bind("<<NotebookTabChanged>>", lambda _olay: self.sekme_acildi())

    def dili_degistir(self) -> None:
        """Pencereyi yeni dilde baştan kurar; yazılanlar, açık sekme ve seçili hücre korunur."""
        kutular = [girdi_oku(g) for g in self._girdiler()]
        acik = self.defter.index(self.defter.select())
        secim = self.sekmeler[acik].secim()
        self.ana.destroy()
        self._pencereyi_kur()
        for girdi, deger in zip(self._girdiler(), kutular):
            girdi_yaz(girdi, deger)
        self.defter.select(acik)
        self.polinom_degisti()
        if secim is not None and self.sekmeler[acik] in self.guncel:
            self.sekmeler[acik].secimi_yukle(secim)

    def _girdiler(self) -> list:
        return [self.m_kutusu, self.polinom_kutusu] + [g for sekme in self.sekmeler for g in sekme.girdiler]

    def anlatimi_degistir(self) -> None:
        for sekme in self.sekmeler:
            sekme.anlatimi_ayarla()

    def _ust_kismi_kur(self, ana: ttk.Frame) -> None:
        satir = ttk.Frame(ana)
        satir.pack(fill=tk.X)
        ttk.Label(satir, text="m =").pack(side=tk.LEFT)
        self.m_kutusu = giris(satir, "4", 4, self.polinom_degisti)
        self.m_kutusu.pack(side=tk.LEFT, padx=(6, 14))
        ttk.Label(satir, text=c("İndirgenemez polinom P(x) =")).pack(side=tk.LEFT)
        # Hem yazılabilir hem de listeden seçilebilir; liste her açılışta m'ye göre doldurulur.
        self.polinom_kutusu = ttk.Combobox(satir, width=34, font=KOD, height=15, postcommand=self.polinomlari_listele)
        self.polinom_kutusu.insert(0, "x^4+x+1")
        for olay in ("<Return>", "<<ComboboxSelected>>"):
            self.polinom_kutusu.bind(olay, lambda _olay: self.polinom_degisti())
        # Kutunun üstünde fare tekerleği dönünce polinom kendiliğinden değişmesin
        self.polinom_kutusu.bind("<MouseWheel>", lambda _olay: "break")
        self.polinom_kutusu.pack(side=tk.LEFT, padx=(6, 10))
        ttk.Button(satir, text=c("Uygula"), style="Ana.TButton", command=self.polinom_degisti).pack(side=tk.LEFT)
        for ad, m, polinom in reversed(ORNEKLER):
            ttk.Button(satir, text=ad, command=lambda m=m, p=polinom: self.polinom_ayarla(m, p)).pack(
                side=tk.RIGHT, padx=(6, 0))
        self.ikinci_satir = ttk.Frame(ana)
        self.ikinci_satir.pack(fill=tk.X, pady=(10, 0))
        for kod, ad in reversed(DILLER):
            ttk.Radiobutton(self.ikinci_satir, text=ad, value=kod, variable=self.dil, style="Dil.Toolbutton",
                            command=self.dili_degistir).pack(side=tk.RIGHT)
        ttk.Checkbutton(self.ikinci_satir, text=c("Basit anlatım"), variable=self.basit_anlatim,
                        command=self.anlatimi_degistir).pack(side=tk.RIGHT, padx=(10, 14))
        self.aktif = yazi(self.ikinci_satir, font=BASLIK, renk=MAVI)
        self.aktif.pack(side=tk.LEFT, fill=tk.X, expand=True)
        self.ozet = yazi(ana, font=KALIN)
        self.ozet.pack(fill=tk.X, pady=(4, 0))
        self.hata_seridi = tk.Frame(ana, bg=KIRMIZI_ZEMIN, padx=10, pady=6)
        self.hata_metni = tk.Label(self.hata_seridi, bg=KIRMIZI_ZEMIN, fg=KIRMIZI, font=YAZI, justify=tk.LEFT,
                                   anchor=tk.W, wraplength=760)
        self.hata_metni.pack(side=tk.LEFT, fill=tk.X, expand=True)
        self.neden_dugmesi = ttk.Button(self.hata_seridi, text=c("Nedenini göster"), command=self.nedenini_goster)

    # --- ortak veriler ---

    def polinomlari_listele(self) -> None:
        """Listeye, m derecesindeki bütün indirgenemez polinomları koyar."""
        m = self.m_kutusu.get().strip()
        gecerli = m.isascii() and m.isdigit() and len(m) < 4 and 1 <= int(m) <= MAKS_M
        # Boşluksuz yazılır: uzun polinomların sonu da listede görünsün
        self.polinom_kutusu.configure(
            values=[metne_cevir(p).replace(" ", "") for p in indirgenemezler(int(m))] if gecerli else [])

    def polinom_ayarla(self, m: int, polinom: str) -> None:
        degistir(self.m_kutusu, str(m))
        degistir(self.polinom_kutusu, polinom)
        self.polinom_degisti()

    def polinom_degisti(self) -> None:
        self.cisim, self.sbox, self.cisim_hatasi = None, None, ""
        self.indirgenebilir = False
        self.guncel.clear()
        try:
            self.cisim = self._cismi_kur()
        except ValueError as hata:
            self.cisim_hatasi = hata_cevir(str(hata))
            self.aktif.configure(text=c("Geçerli bir cisim yok"))
        else:
            self.aktif.configure(text=c("GF(2^{m}),  P(x) = {p},  {n} eleman", m=self.cisim.m,
                                        p=metne_cevir(self.cisim.p), n=self.cisim.boyut))
        self.ozeti_yenile()
        self.sekme_acildi()

    def _cismi_kur(self) -> GF2m:
        metin = self.polinom_kutusu.get()
        p = cisim_polinomu_oku(metin)
        m = self.m_kutusu.get().strip()
        if not (m.isascii() and m.isdigit() and len(m) < 4 and int(m) >= 1):
            raise ValueError(c("m pozitif bir tam sayı olmalı."))
        if derece(p) != int(m):
            raise ValueError(c("m = {m} yazdın ama {p} polinomunun derecesi {d}. İkisi aynı olmalı.",
                               m=int(m), p=metne_cevir(p)[:80], d=max(derece(p), 0)))
        if int(m) > MAKS_M:   # önce bu: "Nedenini göster" düğmesi yanlış hataya çıkmasın
            raise ValueError(c("m en fazla {m} olabilir; DDT ve LAT 2^m x 2^m büyüdüğü için daha büyüğü çok yavaşlar.",
                               m=MAKS_M))
        if not indirgenemez_mi(p):
            degistir(self.rabin.f, metin)
            self.indirgenebilir = True
        return GF2m(p)

    def sbox_al(self) -> SKutusu:
        """Geçerli cisim ve fonksiyon için S-kutusu (bir kez hesaplanır, saklanır)."""
        if self.sbox is None:
            self.sbox = sbox_olustur(self.cisim, self.sbox_sekmesi.ifade.get())
        return self.sbox

    def sbox_ac(self, ifade: str) -> None:
        """Fonksiyonu S-kutusu sekmesine yazar ve o sekmeyi açar."""
        self.sbox_sekmesi.ornek(ifade)
        self.defter.select(self.sbox_sekmesi)

    def sbox_degisti(self) -> None:
        self.sbox = None
        self.guncel -= {s for s in self.sekmeler if isinstance(s, (SboxSekmesi, DdtSekmesi, LatSekmesi))}
        self.ozeti_yenile()
        self.sekme_acildi()

    # --- üstteki özet satırı ---

    def ozeti_yenile(self) -> None:
        """Cisim ya da S(x) değişince özet satırını baştan hazırlar."""
        self.olculer = {}
        if self.cisim is None:
            self.ozet.configure(text="")
            return
        try:
            s = self.sbox_al()
        except ValueError:
            self.ozet.configure(text=c("S(x) geçerli değil"))
            return
        if self.cisim.m <= HIZLI_M:
            o = olc(self.cisim, s.ifade)
            self.olculer = {"En büyük DDT": o.en_buyuk_ddt, "Doğrusalsızlık": o.dogrusalsizlik}
        self._ozeti_goster()

    def olcu_yaz(self, ad: str, deger: int) -> None:
        """DDT ve LAT sekmeleri buldukları ölçüyü özete yazar."""
        self.olculer[ad] = deger
        self._ozeti_goster()

    def _ozeti_goster(self) -> None:
        ifade = self.sbox.ifade if len(self.sbox.ifade) <= 40 else self.sbox.ifade[:39] + "…"
        parcalar = [f"S(x) = {ifade}", f"{c('Birebir')}: {c('evet') if self.sbox.birebir else c('hayır')}"]
        parcalar += [f"{c(ad)}: {self.olculer.get(ad, '–')}" for ad in ("En büyük DDT", "Doğrusalsızlık")]
        self.ozet.configure(text="   |   ".join(parcalar))

    # --- sekmeler ve hatalar ---

    def sekme_acildi(self) -> None:
        """Yalnızca açık olan sekme hesaplanır; DDT ve LAT gereksiz yere beklenmez."""
        sekme = self.kok.nametowidget(self.defter.select())
        if sekme in self.guncel:
            self.hata_goster(self.cisim_hatasi)
        else:
            self.sekmeyi_yenile(sekme)

    def sekmeyi_yenile(self, sekme: Sekme) -> None:
        self.guncel.discard(sekme)
        if self.cisim is None and sekme.cisim_gerekli:
            sekme.temizle()
            self.hata_goster(self.cisim_hatasi)
            return
        self.kok.configure(cursor="watch")
        self.kok.update_idletasks()
        try:
            sekme.yenile()
        except ValueError as hata:
            self.guncel.discard(sekme)
            sekme.temizle()
            self.hata_goster(hata_cevir(str(hata)))
        else:
            self.guncel.add(sekme)
            self.hata_goster(self.cisim_hatasi)   # Rabin sekmesi geçerli cisim olmadan da çalışır
        finally:
            self.kok.configure(cursor="")

    def hata_goster(self, metin: str) -> None:
        self.hata_metni.configure(text=metin)
        self.neden_dugmesi.pack_forget()
        if self.indirgenebilir and self.defter.select() != str(self.rabin):
            self.neden_dugmesi.pack(side=tk.RIGHT, padx=(10, 0))
        if metin:
            self.hata_seridi.pack(fill=tk.X, pady=(10, 0), after=self.ozet)
        else:
            self.hata_seridi.pack_forget()

    def nedenini_goster(self) -> None:
        self.guncel.discard(self.rabin)
        self.defter.select(self.rabin)

    def calistir(self) -> None:
        self.kok.mainloop()
