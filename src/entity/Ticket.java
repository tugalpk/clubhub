package entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Ticket {
    private int biletId;
    private String biletKodu;
    private int biletTuruId;
    private int kullaniciId;
    private BigDecimal odenenTutar;
    private LocalDateTime satinAlmaTarihi;
    private String durum; // "aktif", "iptal"

    public Ticket() {}

    public Ticket(int biletId, String biletKodu, int biletTuruId, int kullaniciId,
                  BigDecimal odenenTutar, LocalDateTime satinAlmaTarihi, String durum) {
        this.biletId = biletId;
        this.biletKodu = biletKodu;
        this.biletTuruId = biletTuruId;
        this.kullaniciId = kullaniciId;
        this.odenenTutar = odenenTutar;
        this.satinAlmaTarihi = satinAlmaTarihi;
        this.durum = durum;
    }

    public int getBiletId() { return biletId; }
    public void setBiletId(int biletId) { this.biletId = biletId; }

    public String getBiletKodu() { return biletKodu; }
    public void setBiletKodu(String biletKodu) { this.biletKodu = biletKodu; }

    public int getBiletTuruId() { return biletTuruId; }
    public void setBiletTuruId(int biletTuruId) { this.biletTuruId = biletTuruId; }

    public int getKullaniciId() { return kullaniciId; }
    public void setKullaniciId(int kullaniciId) { this.kullaniciId = kullaniciId; }

    public BigDecimal getOdenenTutar() { return odenenTutar; }
    public void setOdenenTutar(BigDecimal odenenTutar) { this.odenenTutar = odenenTutar; }

    public LocalDateTime getSatinAlmaTarihi() { return satinAlmaTarihi; }
    public void setSatinAlmaTarihi(LocalDateTime satinAlmaTarihi) { this.satinAlmaTarihi = satinAlmaTarihi; }

    public String getDurum() { return durum; }
    public void setDurum(String durum) { this.durum = durum; }
}