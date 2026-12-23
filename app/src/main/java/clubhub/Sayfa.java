package clubhub;

/** Girişten sonra açılabilen sayfalar. */
public enum Sayfa {
    ETKINLIKLER("etkinlik_listesi.fxml", false),
    ISTATISTIKLER("istatistikler.fxml", false),
    YONETIM("yonetim_paneli.fxml", true);

    private final String fxml;
    private final boolean yalnizAdmin;

    Sayfa(String fxml, boolean yalnizAdmin) {
        this.fxml = fxml;
        this.yalnizAdmin = yalnizAdmin;
    }

    public String fxml() {
        return fxml;
    }

    public boolean acilabilirMi() {
        return Oturum.kullanici() != null && (!yalnizAdmin || Oturum.adminMi());
    }
}
