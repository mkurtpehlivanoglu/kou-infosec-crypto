package g2fm.ui;

import javafx.beans.binding.Bindings;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.Control;
import javafx.scene.control.ScrollBar;
import javafx.scene.layout.StackPane;

/**
 * Yana kayan bir alan; sağda görünmeyen içerik varken sağ kenarı solar ve "›" gösterir. İşaret olmasaydı kenarda kesilen x² + x + 1,
 * x² + x diye okunurdu: ikisi de geçerli polinomdur.
 */
final class ScrollCue extends StackPane {

    private static final double WIDTH = 36;

    private final Node mark = Widgets.fixed("›", "scroll-cue");
    private Node header;
    private ScrollBar across;
    private ScrollBar down;

    /** @param scrolled tablo ya da kaydırılan alan */
    ScrollCue(Control scrolled) {
        super(scrolled);
        // Tıklama ve tekerlek işaretin altındaki satıra gider.
        mark.setMouseTransparent(true);
        mark.setManaged(false);
        mark.setVisible(false);
        getChildren().add(mark);
        // Kaydırma çubuklarını JavaFX, denetim ilk çizilirken kurar.
        scrolled.skinProperty().addListener((property, before, now) -> watchBars(scrolled));
    }

    private void watchBars(Control scrolled) {
        header = scrolled.lookup(".column-header-background");
        across = bar(scrolled, Orientation.HORIZONTAL);
        down = bar(scrolled, Orientation.VERTICAL);
        // Çubuğun en büyük değeri tabloda piksel, kayan alanda 1'dir; pay bu yüzden orandır.
        mark.visibleProperty().bind(Bindings.createBooleanBinding(
                () -> across.isVisible() && across.getValue() < across.getMax() * 0.998,
                across.visibleProperty(), across.valueProperty(), across.maxProperty()));
        down.visibleProperty().addListener((property, before, now) -> requestLayout());
        across.visibleProperty().addListener((property, before, now) -> requestLayout());
    }

    private static ScrollBar bar(Control scrolled, Orientation orientation) {
        return scrolled.lookupAll(".scroll-bar").stream()
                .map(ScrollBar.class::cast)
                .filter(bar -> bar.getOrientation() == orientation)
                .findFirst().orElseThrow();
    }

    /** İşaret çubukların ve tablo başlığının üstüne binmez. */
    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        if (across != null) {
            double right = getWidth() - (down.isVisible() ? down.getWidth() : 0);
            double bottom = getHeight() - (across.isVisible() ? across.getHeight() : 0);
            double top = header == null ? 0 : header.getBoundsInParent().getMaxY();
            mark.resizeRelocate(right - WIDTH, top, WIDTH, bottom - top);
        }
    }
}
