package entity;

import java.time.LocalDateTime;

public class User {
    private int kullaniciId;
    private String ogrenciNo;
    private String ad;
    private String soyad;
    private String email;
    private String sifreHash;
    private String rol; // "admin" veya "user"
    private LocalDateTime kayitTarihi;

    public User() {}

    public User(int kullaniciId, String ogrenciNo, String ad, String soyad, String email, String sifreHash, String rol, LocalDateTime kayitTarihi) {
        this.kullaniciId = kullaniciId;
        this.ogrenciNo = ogrenciNo;
        this.ad = ad;
        this.soyad = soyad;
        this.email = email;
        this.sifreHash = sifreHash;
        this.rol = rol;
        this.kayitTarihi = kayitTarihi;
    }

    public int getKullaniciId() { return kullaniciId; }
    public void setKullaniciId(int kullaniciId) { this.kullaniciId = kullaniciId; }

    public String getOgrenciNo() { return ogrenciNo; }
    public void setOgrenciNo(String ogrenciNo) { this.ogrenciNo = ogrenciNo; }

    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    public String getSoyad() { return soyad; }
    public void setSoyad(String soyad) { this.soyad = soyad; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSifreHash() { return sifreHash; }
    public void setSifreHash(String sifreHash) { this.sifreHash = sifreHash; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public LocalDateTime getKayitTarihi() { return kayitTarihi; }
    public void setKayitTarihi(LocalDateTime kayitTarihi) { this.kayitTarihi = kayitTarihi; }

    public String getTamAd() { return ad + " " + soyad; }

    @Override
    public String toString() { return getTamAd() + " (" + email + ")"; }
}