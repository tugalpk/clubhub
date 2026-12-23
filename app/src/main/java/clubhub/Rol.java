package clubhub;

/** kullanicilar.rol değerleri ve her birinin PostgreSQL'deki rol karşılığı (Madde 13). */
public enum Rol {
    ADMIN("clubhub_admin_role"),
    USER("clubhub_user_role");

    private final String dbRolu;

    Rol(String dbRolu) {
        this.dbRolu = dbRolu;
    }

    public String dbRolu() {
        return dbRolu;
    }

    public static Rol coz(String deger) {
        return switch (deger) {
            case "admin" -> ADMIN;
            case "user" -> USER;
            default -> throw new IllegalArgumentException("Bilinmeyen rol: " + deger);
        };
    }
}
