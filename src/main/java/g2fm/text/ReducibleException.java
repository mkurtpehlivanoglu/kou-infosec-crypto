package g2fm.text;

import g2fm.math.Polynomial;

/** f(x) indirgenebilir olduğu için cisim kurulamadı. Polinomu taşır ki ekran nedenini Rabin testiyle gösterebilsin. */
public final class ReducibleException extends InputException {

    private final transient Polynomial polynomial;

    public ReducibleException(String message, Polynomial polynomial) {
        super(message);
        this.polynomial = polynomial;
    }

    public Polynomial polynomial() {
        return polynomial;
    }
}
