"""BAŞLIK: S-kutularını karşılaştırma.

Yeni bir hesap yapmaz: her fonksiyon için S-kutusunu, DDT'yi ve LAT'ı kurar, güvenlik ölçülerini yan yana getirir.
    en büyük DDT      küçük olması iyi
    doğrusalsızlık    büyük olması iyi
"""

from dataclasses import dataclass

from algoritmalar.cisim import GF2m
from algoritmalar.ddt import ddt_olustur, en_buyuk_ddt
from algoritmalar.lat import dogrusalsizlik, lat_olustur
from algoritmalar.sbox import sbox_olustur


@dataclass
class Olcum:
    ifade: str
    birebir: bool
    en_buyuk_ddt: int
    dogrusalsizlik: int


def olc(cisim: GF2m, ifade: str) -> Olcum:
    s = sbox_olustur(cisim, ifade)
    return Olcum(s.ifade, s.birebir, en_buyuk_ddt(ddt_olustur(s.tablo)), dogrusalsizlik(lat_olustur(s.tablo)))


def en_iyiler(olcumler: list[Olcum]) -> list[Olcum]:
    """En dayanıklı kutular; eşitlik varsa hepsi.

    Önce birebir olanlara bakılır (birebir olmayan kutu geri çözülemez), sonra küçük DDT'ye, sonra büyük
    doğrusalsızlığa. Hiçbiri birebir değilse hepsi arasından seçilir.
    """
    adaylar = [o for o in olcumler if o.birebir] or olcumler
    if not adaylar:
        return []
    en_iyi = min((o.en_buyuk_ddt, -o.dogrusalsizlik) for o in adaylar)
    return [o for o in adaylar if (o.en_buyuk_ddt, -o.dogrusalsizlik) == en_iyi]


if __name__ == "__main__":
    sonuclar = [olc(GF2m("x^4+x+1"), ifade) for ifade in ("x^-1", "x^2", "x^3")]
    for o in sonuclar:
        print(f"{o.ifade:6} birebir: {'evet' if o.birebir else 'hayır':5} en büyük DDT: {o.en_buyuk_ddt:2} "
              f"doğrusalsızlık: {o.dogrusalsizlik}")
    print("En dayanıklı:", ", ".join(o.ifade for o in en_iyiler(sonuclar)))
