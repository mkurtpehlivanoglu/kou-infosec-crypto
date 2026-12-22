package g2fm.text;

import java.util.Optional;
import java.util.function.Function;

/**
 * Okunan değer.
 *
 * @param note girdi geçerli ama yanlış anlaşılmış olabilirse kullanıcıya not
 */
public record Parsed<T>(T value, Optional<String> note) {

    /** Değeri dönüştürür, notu korur. */
    public <R> Parsed<R> map(Function<T, R> f) {
        return new Parsed<>(f.apply(value), note);
    }
}
