"""6. sekme: DDT."""

from algoritmalar.ddt import ddt_adimlari, ddt_olustur, en_buyuk_ddt
from arayuz.tablo_sekmesi import TabloSekmesi


class DdtSekmesi(TabloSekmesi):
    ad = "6. DDT"
    formul = "DDT[Δx][Δy] = S(x) ⊕ S(x ⊕ Δx) = Δy eşitliğini sağlayan x sayısı.   Satır: Δx, sütun: Δy.   Sağda x' = x ⊕ Δx"
    sutunlar = [("x", 65), ("x'", 65), ("S(x)", 65), ("S(x')", 80), ("Fark", 65), ("= Δy?", 70)]

    def hesapla(self, s: list[int]) -> tuple[list[list[int]], int, str]:
        ddt = ddt_olustur(s)
        en_buyuk = en_buyuk_ddt(ddt)
        ozet = (f"En büyük değer (Δx = 0 hariç): {en_buyuk}.  Küçük olması iyidir (2'den küçük olamaz).  "
                f"En olası farkın olasılığı: {en_buyuk}/{len(s)}")
        return ddt, en_buyuk, ozet

    def adimlar(self, s: list[int], i: int, j: int) -> tuple[str, list[tuple], list[bool]]:
        yaz = self.uygulama.cisim.onaltilik
        adimlar = ddt_adimlari(s, i, j)
        baslik = f"DDT[{yaz(i)}][{yaz(j)}] = {sum(a.sayildi for a in adimlar)}  (yeşil satırların sayısı)"
        satirlar = [(yaz(a.x), yaz(a.x2), yaz(a.sx), yaz(a.sx2), yaz(a.fark), "evet" if a.sayildi else "")
                    for a in adimlar]
        return baslik, satirlar, [a.sayildi for a in adimlar]
