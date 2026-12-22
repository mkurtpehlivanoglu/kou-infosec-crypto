package g2fm.ui;

import g2fm.math.LogTable;

/**
 * Büyük bir aralığın tabloda duran parçası.
 *
 * <p>Bir tabloya 2^62 satır konamaz. Tabloda hep en çok {@link #MAX_ROWS} satır durur; başka bir satır istenince pencere oraya
 * taşınır.
 *
 * @param start penceredeki ilk satırın aralıktaki sırası
 * @param size  penceredeki satır sayısı
 */
record RowWindow(long start, int size) {

    /** Üs sütununun gösterildiği en büyük cisim bütün olarak sığar. Daha büyük pencerede fareyle kaydırma yavaşlar. */
    static final int MAX_ROWS = 1 << LogTable.MAX_M;

    /** 0 ile {@code total} − 1 arasındaki satırlardan, {@code target} satırını ortalayan pencere; uçlarda aralığın dışına taşmaz. */
    static RowWindow around(long target, long total) {
        int size = (int) Math.min(total, MAX_ROWS);
        return new RowWindow(Math.clamp(target - size / 2, 0, total - size), size);
    }

    /** Aralıktaki bir sıranın penceredeki satırı. */
    int rowOf(long index) {
        return (int) (index - start);
    }
}
