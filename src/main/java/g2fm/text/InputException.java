package g2fm.text;

/** Kullanıcının düzeltebileceği hata. İletisi ekranda aynen görünür; denetlenen türdedir ki derleyici yakalamayı unutturmasın. */
public class InputException extends Exception {

    public InputException(String message) {
        super(message);
    }
}
