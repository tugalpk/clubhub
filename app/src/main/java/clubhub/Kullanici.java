package clubhub;

public record Kullanici(int kullaniciId, String ogrenciNo, String ad, String soyad, String email, Rol rol) {

    public String adSoyad() {
        return ad + " " + soyad;
    }
}
