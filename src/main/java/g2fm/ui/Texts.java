package g2fm.ui;

import g2fm.text.Bilingual;
import g2fm.text.Language;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.StringBinding;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.value.ObservableValue;

/**
 * Seçili dile bağlı sabit yazılar. Başlık, düğme ve etiket bir kez bağlanır; dil değişince JavaFX onları kendiliğinden yeniler.
 * Sonuçlar bağlanmaz: ekran onları dil değişince {@code refresh()} ile yeniden yazar.
 */
final class Texts {

    private Texts() {
    }

    /** Metnin seçili dildeki hâli; dil değiştikçe değişir. */
    static StringBinding of(ObservableValue<Language> language, Bilingual text) {
        return Bindings.createStringBinding(() -> text.in(language.getValue()), language);
    }

    /** Dile bağlı olmayan yazı, örneğin çarpanların adları a ve b; çevrilecek bir şeyi yoktur. */
    static ObservableValue<String> untranslated(String text) {
        return new ReadOnlyStringWrapper(text).getReadOnlyProperty();
    }
}
