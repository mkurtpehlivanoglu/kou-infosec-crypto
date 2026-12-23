package g2fm.ui;

import g2fm.math.GaloisField;
import g2fm.text.Bilingual;
import javafx.scene.Node;

/**
 * Ana pencerede bir sekme. Yeni ekran eklemek, bu arayüzü uygulayıp {@link App#createView} listesine eklemektir. Seçili dili ekran
 * kurulurken alır ve kendisi izler: dil değişince sabit yazıları kendiliğinden yenilenir, sonucu {@code refresh()} ile yeniden yazar.
 */
interface Screen {

    /** Sekmedeki ad. */
    Bilingual title();

    /** Ekranın içeriği; her çağrıda aynı düğüm. */
    Node node();

    /** Ekran görünmüyorken de çağrılır. Bundan sonra ekranda yalnızca bu cisme ait içerik durur. */
    void showField(GaloisField field);
}
