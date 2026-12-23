package clubhub;

/** Giriş yapmış kullanıcıyı tutar. Giriş yoksa kullanici() null döner. */
public final class Oturum {

    private static Kullanici kullanici;

    private Oturum() {
    }

    public static void ac(Kullanici girisYapan) {
        kullanici = girisYapan;
    }

    public static void kapat() {
        kullanici = null;
    }

    public static Kullanici kullanici() {
        return kullanici;
    }

    public static boolean adminMi() {
        return kullanici != null && kullanici.rol() == Rol.ADMIN;
    }
}
