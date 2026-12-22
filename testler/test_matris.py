"""Matris çarpımı testleri."""

import unittest

from algoritmalar.matris import hucre_adimlari, matris_carp, matris_oku

AES = 0x11B
MIX = [[2, 3, 1, 1], [1, 2, 3, 1], [1, 1, 2, 3], [3, 1, 1, 2]]
TERS_MIX = [[14, 11, 13, 9], [9, 14, 11, 13], [13, 9, 14, 11], [11, 13, 9, 14]]


class MatrisTesti(unittest.TestCase):
    def test_aes_mixcolumns(self):
        self.assertEqual(matris_carp(MIX, [[0xDB], [0x13], [0x53], [0x45]], AES), [[0x8E], [0x4D], [0xA1], [0xBC]])

    def test_ters_matrisle_carpim_birim_matris(self):
        birim = [[int(i == j) for j in range(4)] for i in range(4)]
        self.assertEqual(matris_carp(MIX, TERS_MIX, AES), birim)

    def test_kare_olmayan_boyutlar(self):
        self.assertEqual(matris_carp([[1, 2, 3]], [[1, 0], [0, 1], [1, 1]], 0b1011), [[2, 1]])
        with self.assertRaisesRegex(ValueError, "uyumsuz"):
            matris_carp([[1, 2]], [[1, 2]], 0b1011)

    def test_hucre_adimlari_sonuca_ulasir(self):
        c = matris_carp(MIX, TERS_MIX, AES)
        for i in range(4):
            for j in range(4):
                self.assertEqual(hucre_adimlari(MIX, TERS_MIX, i, j, AES)[-1].toplam, c[i][j])

    def test_okuma(self):
        self.assertEqual(matris_oku("x ^ 2 + 1, 0x3\n\n 0b10 7 ", 3, "A"), [[5, 3], [2, 7]])
        for metin in ("", "1,,2", "1, ,2", "1 2\n3", "8 1", "1 y", "-1"):
            with self.assertRaises(ValueError, msg=metin):
                matris_oku(metin, 3, "A")


if __name__ == "__main__":
    unittest.main()
