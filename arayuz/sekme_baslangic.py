"""İlk sekme: programın ne yaptığını, hangi sırayla gidileceğini ve terimleri anlatır."""

import tkinter as tk
from tkinter import ttk

from arayuz.araclar import BASLIK, KALIN, MAVI, Sekme, Tablo, yazi
from arayuz.dil import c

# Diğer sekmelerin sırasıyla aynı: her sekmenin tek cümlelik işi
ADIMLAR = (
    "Üzerinde çalışacağımız sayıları üretir.",
    "İki elemanı çarpar, taşan sonucu P(x) ile küçültür.",
    "Aynı çarpmayı tablolar üzerinde yapar.",
    "Seçilen polinomun cisim kurmaya uygun olup olmadığını sınar.",
    "Yazdığın fonksiyondan değiştirme tablosu üretir.",
    "Girişteki küçük bir değişiklik çıkışı tahmin edilebilir mi değiştiriyor?",
    "Giriş ve çıkış bitleri arasında basit bir ilişki var mı?",
    "Farklı fonksiyonların kutularını yan yana ölçer, en dayanıklısını bulur.",
)
SOZLUK = (
    ("XOR (⊕)", "Bitler farklıysa 1, aynıysa 0. Burada toplama budur: 101 ⊕ 011 = 110"),
    ("Cisim, GF(2^m)", "Toplama, çarpma ve bölmenin yapılabildiği 2^m elemanlı küme"),
    ("Derece", "Polinomdaki en büyük üs. x^3+x+1 için 3"),
    ("İndirgenemez", "Daha küçük polinomların çarpımı olarak yazılamayan; asal sayının polinom hâli"),
    ("Üreteç (g)", "Kuvvetleri alındıkça sıfır dışındaki bütün elemanları veren eleman"),
    ("Ters (a⁻¹)", "a ile çarpılınca 1 veren eleman"),
    ("Birebir", "Farklı girişler hep farklı çıkış verir; bu yüzden geri çözülebilir"),
    ("Fark (Δ)", "İki değerin XOR'u; hangi bitlerin değiştiğini gösterir"),
    ("Maske (a, b)", "Hangi bitlere bakılacağını seçer. 011: son iki bite bak"),
    ("Doğrusalsızlık", "Kutunun basit denklemlerden ne kadar uzak olduğu; büyük olması iyidir"),
)


class BaslangicSekmesi(Sekme):
    ad = "Başlangıç"
    cisim_gerekli = False

    def kur(self) -> None:
        ust = ttk.Frame(self)
        ust.pack(fill=tk.X)
        ttk.Button(ust, text=c("▶ Küçük bir örnekle başla: GF(2³)"), style="Ana.TButton",
                   command=self.ornekle_basla).pack(side=tk.RIGHT)
        yazi(ust, c("Bu program ne yapar?"), font=BASLIK, renk=MAVI).pack(side=tk.LEFT, fill=tk.X, expand=True)
        yazi(self, c("Şifrelerin içindeki S-kutusunun nasıl üretildiğini ve ne kadar dayanıklı olduğunu gösterir. İlk "
                     "kez kullanıyorsan aşağıdaki sırayı izle: her adım bir öncekinin sonucunu kullanır, düğmesi o "
                     "sekmeyi açar.")).pack(fill=tk.X, pady=(2, 8))
        self.adimlar = ttk.Frame(self)
        self.adimlar.pack(fill=tk.X)
        self.adimlar.columnconfigure(1, weight=1)
        yazi(self, c("Sözlük"), font=KALIN).pack(fill=tk.X, pady=(10, 4))
        sozluk = Tablo(self, [("Terim", 170), ("Anlamı", 700)], yukseklik=4, yaslama=tk.W)
        sozluk.doldur([(c(terim), c(anlam)) for terim, anlam in SOZLUK])
        sozluk.pack(fill=tk.BOTH, expand=True)

    def sekmeleri_bagla(self, sekmeler: list[Sekme]) -> None:
        """Bütün sekmeler kurulduktan sonra çağrılır: her adımın düğmesi kendi sekmesini açar."""
        for i, (sekme, is_) in enumerate(zip(sekmeler, ADIMLAR, strict=True)):
            ttk.Button(self.adimlar, text=c(sekme.ad), width=26,
                       command=lambda s=sekme: self.uygulama.defter.select(s)).grid(row=i, column=0, pady=1)
            yazi(self.adimlar, c(is_)).grid(row=i, column=1, sticky=tk.EW, padx=(12, 0))

    def ornekle_basla(self) -> None:
        self.uygulama.polinom_ayarla(3, "x^3+x+1")
        self.uygulama.defter.select(self.uygulama.sekmeler[1])
