package g2fm.ui;

import g2fm.math.GaloisField;
import javafx.scene.Node;

/** Ana pencerede bir sekme. Yeni ekran eklemek, bu arayüzü uygulayıp {@link App#createView} listesine eklemektir. */
interface Screen {

    /** Sekmedeki ad. */
    String title();

    /** Ekranın içeriği; her çağrıda aynı düğüm. */
    Node node();

    /** Ekran görünmüyorken de çağrılır. Bundan sonra ekranda yalnızca bu cisme ait içerik durur. */
    void showField(GaloisField field);
}
