/**
 * GF(2^m) sonlu cisim uygulaması.
 *
 * <p>Yalnızca arayüz paketi açılır, çünkü {@code App} nesnesini JavaFX kurar.
 */
module g2fm {
    requires javafx.controls;

    exports g2fm.ui to javafx.graphics;
}
