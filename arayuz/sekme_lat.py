"""7. sekme: LAT."""

from algoritmalar.lat import dogrusalsizlik, en_buyuk_lat, lat_adimlari, lat_olustur
from arayuz.tablo_sekmesi import TabloSekmesi


class LatSekmesi(TabloSekmesi):
    ad = "7. LAT"
    formul = "LAT[a][b] = (a·x = b·S(x) eşitliğini sağlayan x sayısı) − N/2.   Satır: a, sütun: b"
    sutunlar = [("x", 75), ("S(x)", 75), ("a·x", 65), ("b·S(x)", 75), ("Eşit mi?", 90)]

    def hesapla(self, s: list[int]) -> tuple[list[list[int]], int, str]:
        lat = lat_olustur(s)
        en_buyuk = en_buyuk_lat(lat)
        ozet = (f"En büyük sapma: {en_buyuk}.  Doğrusalsızlık = {len(s) // 2} − {en_buyuk} = {dogrusalsizlik(lat)}.  "
                "Büyük olması iyidir.  (mavi: artı, kırmızı: eksi)")
        return lat, en_buyuk, ozet

    def adimlar(self, s: list[int], i: int, j: int) -> tuple[str, list[tuple], list[bool]]:
        yaz = self.uygulama.cisim.onaltilik
        adimlar = lat_adimlari(s, i, j)
        esit, yari = sum(a.esit for a in adimlar), len(s) // 2
        baslik = f"LAT[{yaz(i)}][{yaz(j)}] = {esit} − {yari} = {esit - yari}  (yeşil satır sayısı − N/2)"
        satirlar = [(yaz(a.x), yaz(a.sx), a.sol, a.sag, "evet" if a.esit else "") for a in adimlar]
        return baslik, satirlar, [a.esit for a in adimlar]
