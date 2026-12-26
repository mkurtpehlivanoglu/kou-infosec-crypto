"""7. sekme: LAT."""

from algoritmalar.lat import dogrusalsizlik, en_buyuk_lat, lat_adimlari, lat_olustur
from arayuz.dil import c
from arayuz.tablo_sekmesi import TabloSekmesi


class LatSekmesi(TabloSekmesi):
    ad = "7. LAT"
    basit = ("Soru şu: girişten ve çıkıştan seçtiğim bitler ne sıklıkla eşit? a ve b hangi bitlere bakılacağını seçer. "
             "Yarı yarıya eşitse ilişki yoktur, hücre 0 olur. 0'dan uzak sayılar saldırgana ipucu verir; artı ya da "
             "eksi olması fark etmez.")
    eksenler = ("a", "b")
    olcu_adi = "Doğrusalsızlık"
    formul = "LAT[a][b] = (a·x = b·S(x) eşitliğini sağlayan x sayısı) − N/2.   Satır: a, sütun: b"
    sutunlar = [("x", 75), ("S(x)", 75), ("a·x", 65), ("b·S(x)", 75), ("Eşit mi?", 90)]

    def hesapla(self, s: list[int]) -> tuple[list[list[int]], int, str]:
        lat = lat_olustur(s)
        en_buyuk = en_buyuk_lat(lat)
        ozet = c("En büyük sapma: {e}.  Doğrusalsızlık = {yari} − {e} = {nl}.  Büyük olması iyidir.  "
                 "(mavi: artı, kırmızı: eksi)", e=en_buyuk, yari=len(s) // 2, nl=dogrusalsizlik(lat))
        if dogrusalsizlik(lat) == 0:
            ozet += "  " + c("Çok zayıf: giriş ile çıkış arasında kesin bir doğrusal ilişki var.")
        return lat, en_buyuk, ozet

    def olcu(self, en_buyuk: int, n: int) -> int:
        return n // 2 - en_buyuk

    def adimlar(self, s: list[int], i: int, j: int) -> tuple[str, list[tuple], list[bool]]:
        yaz = self.uygulama.cisim.onaltilik
        adimlar = lat_adimlari(s, i, j)
        esit, yari = sum(a.esit for a in adimlar), len(s) // 2
        baslik = c("LAT[{i}][{j}] = {esit} − {yari} = {sonuc}  (yeşil satır sayısı − N/2)", i=yaz(i), j=yaz(j), esit=esit,
                   yari=yari, sonuc=esit - yari)
        satirlar = [(yaz(a.x), yaz(a.sx), a.sol, a.sag, c("evet") if a.esit else "") for a in adimlar]
        return baslik, satirlar, [a.esit for a in adimlar]
