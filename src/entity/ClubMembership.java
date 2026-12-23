package entity;

import java.time.LocalDate;

public class ClubMembership {
    private int uyelikId;
    private int kulupId;
    private int kullaniciId;
    private String gorev; // "baskan", "yonetim", "uye"
    private LocalDate katilimTarihi;

    public ClubMembership() {}

    public ClubMembership(int uyelikId, int kulupId, int kullaniciId, String gorev, LocalDate katilimTarihi) {
        this.uyelikId = uyelikId;
        this.kulupId = kulupId;
        this.kullaniciId = kullaniciId;
        this.gorev = gorev;
        this.katilimTarihi = katilimTarihi;
    }

    public int getUyelikId() { return uyelikId; }
    public void setUyelikId(int uyelikId) { this.uyelikId = uyelikId; }

    public int getKulupId() { return kulupId; }
    public void setKulupId(int kulupId) { this.kulupId = kulupId; }

    public int getKullaniciId() { return kullaniciId; }
    public void setKullaniciId(int kullaniciId) { this.kullaniciId = kullaniciId; }

    public String getGorev() { return gorev; }
    public void setGorev(String gorev) { this.gorev = gorev; }

    public LocalDate getKatilimTarihi() { return katilimTarihi; }
    public void setKatilimTarihi(LocalDate katilimTarihi) { this.katilimTarihi = katilimTarihi; }
}