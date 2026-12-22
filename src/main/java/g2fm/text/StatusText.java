package g2fm.text;

/** Tek bir konuya ait olmayan durum cümleleri. */
public final class StatusText {

    /** Girdi geçersizken sonucun yerinde durur. */
    public static final String EMPTY_RESULT = "Sonuç burada görünecek.";
    public static final String EMPTY_RESULT_HINT = "Girdiler geçerli olunca kendiliğinden hesaplanır.";

    /** Yakalanmayan bir hatanın penceresinde, hatanın kendi iletisinin üstünde durur. */
    public static final String UNEXPECTED_ERROR = "Beklenmeyen bir hata oldu. Bu, girdinden değil programdan kaynaklanıyor.";

    private StatusText() {
    }
}
