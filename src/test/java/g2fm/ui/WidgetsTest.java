package g2fm.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import javafx.scene.layout.HBox;
import org.junit.jupiter.api.Test;

class WidgetsTest {

    /** Yer yetmeyince JavaFX önce etiketleri ve düğmeleri kısaltır; kısa metinler bundan korunur. */
    @Test
    void shortTextsAreNeverTruncated() throws Exception {
        Fx.call(() -> {
            HBox row = new HBox(Widgets.fixed("sıkışmış etiket"), Widgets.button("sıkışmış düğme", () -> { }));
            Fx.layout(row, 40, 40);

            assertEquals(List.of(), Fx.truncated(row));
            return null;
        });
    }
}
