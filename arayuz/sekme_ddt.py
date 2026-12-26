"""6. sekme: DDT."""

from algoritmalar.ddt import ddt_adimlari, ddt_olustur, en_buyuk_ddt
from arayuz.dil import c
from arayuz.tablo_sekmesi import TabloSekmesi


class DdtSekmesi(TabloSekmesi):
    ad = "6. DDT"
    basit = ("Soru şu: girişi Δx kadar değiştirirsem çıkış Δy kadar mı değişir? Hücredeki sayı, bunun kaç girişte "
             "olduğunu söyler. Sayı büyükse saldırgan değişimi kolayca tahmin eder; bu yüzden küçük sayılar iyidir.")
    eksenler = ("Δx", "Δy")
    olcu_adi = "En büyük DDT"
    formul = "DDT[Δx][Δy] = S(x) ⊕ S(x ⊕ Δx) = Δy eşitliğini sağlayan x sayısı.   Satır: Δx, sütun: Δy.   Sağda x' = x ⊕ Δx"
    sutunlar = [("x", 65), ("x'", 65), ("S(x)", 65), ("S(x')", 80), ("Fark", 65), ("= Δy?", 70)]

    def hesapla(self, s: list[int]) -> tuple[list[list[int]], int, str]:
        ddt = ddt_olustur(s)
        en_buyuk = en_buyuk_ddt(ddt)
        ozet = c("En büyük değer (Δx = 0 hariç): {d}.  Küçük olması iyidir (2'den küçük olamaz).  "
                 "En olası farkın olasılığı: {d}/{n}.", d=en_buyuk, n=len(s))
        if en_buyuk == len(s):
            ozet += "  " + c("Çok zayıf: bir fark her zaman aynı sonucu veriyor.")
        elif en_buyuk == 2:
            ozet += "  " + c("Fark açısından olabilecek en iyi kutu.")
        return ddt, en_buyuk, ozet

    def adimlar(self, s: list[int], i: int, j: int) -> tuple[str, list[tuple], list[bool]]:
        yaz = self.uygulama.cisim.onaltilik
        adimlar = ddt_adimlari(s, i, j)
        baslik = c("DDT[{i}][{j}] = {k}  (yeşil satırların sayısı)", i=yaz(i), j=yaz(j), k=sum(a.sayildi for a in adimlar))
        satirlar = [(yaz(a.x), yaz(a.x2), yaz(a.sx), yaz(a.sx2), yaz(a.fark), c("evet") if a.sayildi else "")
                    for a in adimlar]
        return baslik, satirlar, [a.sayildi for a in adimlar]
