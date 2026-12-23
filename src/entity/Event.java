package entity;

import java.time.LocalDateTime;

public class Event {
    private int etkinlikId;
    private int kulupId;
    private String baslik;
    private String aciklama;
    private String yer;
    private LocalDateTime baslangicTarihi;
    private LocalDateTime bitisTarihi;
    private int toplamKontenjan;
    private String durum; // "aktif", "iptal", "tamamlandi"

    public Event() {}

    public Event(int etkinlikId, int kulupId, String baslik, String aciklama, String yer,
                 LocalDateTime baslangicTarihi, LocalDateTime bitisTarihi, int toplamKontenjan, String durum) {
        this.etkinlikId = etkinlikId;
        this.kulupId = kulupId;
        this.baslik = baslik;
        this.aciklama = aciklama;
        this.yer = yer;
        this.baslangicTarihi = baslangicTarihi;
        this.bitisTarihi = bitisTarihi;
        this.toplamKontenjan = toplamKontenjan;
        this.durum = durum;
    }

    public int getEtkinlikId() { return etkinlikId; }
    public void setEtkinlikId(int etkinlikId) { this.etkinlikId = etkinlikId; }

    public int getKulupId() { return kulupId; }
    public void setKulupId(int kulupId) { this.kulupId = kulupId; }

    public String getBaslik() { return baslik; }
    public void setBaslik(String baslik) { this.baslik = baslik; }

    public String getAciklama() { return aciklama; }
    public void setAciklama(String aciklama) { this.aciklama = aciklama; }

    public String getYer() { return yer; }
    public void setYer(String yer) { this.yer = yer; }

    public LocalDateTime getBaslangicTarihi() { return baslangicTarihi; }
    public void setBaslangicTarihi(LocalDateTime baslangicTarihi) { this.baslangicTarihi = baslangicTarihi; }

    public LocalDateTime getBitisTarihi() { return bitisTarihi; }
    public void setBitisTarihi(LocalDateTime bitisTarihi) { this.bitisTarihi = bitisTarihi; }

    public int getToplamKontenjan() { return toplamKontenjan; }
    public void setToplamKontenjan(int toplamKontenjan) { this.toplamKontenjan = toplamKontenjan; }

    public String getDurum() { return durum; }
    public void setDurum(String durum) { this.durum = durum; }

    @Override
    public String toString() { return baslik; }
}