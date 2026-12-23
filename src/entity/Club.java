package entity;

import java.time.LocalDate;

public class Club {
    private int kulupId;
    private String ad;
    private String aciklama;
    private LocalDate kurulusTarihi;
    private int yoneticiId;

    public Club() {}

    public Club(int kulupId, String ad, String aciklama, LocalDate kurulusTarihi, int yoneticiId) {
        this.kulupId = kulupId;
        this.ad = ad;
        this.aciklama = aciklama;
        this.kurulusTarihi = kurulusTarihi;
        this.yoneticiId = yoneticiId;
    }

    public int getKulupId() { return kulupId; }
    public void setKulupId(int kulupId) { this.kulupId = kulupId; }

    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    public String getAciklama() { return aciklama; }
    public void setAciklama(String aciklama) { this.aciklama = aciklama; }

    public LocalDate getKurulusTarihi() { return kurulusTarihi; }
    public void setKurulusTarihi(LocalDate kurulusTarihi) { this.kurulusTarihi = kurulusTarihi; }

    public int getYoneticiId() { return yoneticiId; }
    public void setYoneticiId(int yoneticiId) { this.yoneticiId = yoneticiId; }

    @Override
    public String toString() { return ad; }
}