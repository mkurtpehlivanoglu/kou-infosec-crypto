package g2fm.text;

/** Metinden değer okur. Girdi kutuları hangi ayrıştırıcıyla çalıştığını bilmez. */
@FunctionalInterface
public interface Parser<T> {

    /** @throws InputException metin geçersizse; iletisi nedenini ve düzeltmesini söyler */
    Parsed<T> parse(String text) throws InputException;
}
