package entity;

import java.math.BigDecimal;

public class TicketType {
    private int biletTuruId;
    private int etkinlikId;
    private String ad;
    private BigDecimal fiyat;
    private int kontenjan;
    private int kalanStok;

    public TicketType() {}

    public TicketType(int biletTuruId, int etkinlikId, String ad, BigDecimal fiyat, int kontenjan, int kalanStok) {
        this.biletTuruId = biletTuruId;
        this.etkinlikId = etkinlikId;
        this.ad = ad;
        this.fiyat = fiyat;
        this.kontenjan = kontenjan;
        this.kalanStok = kalanStok;
    }

    public int getBiletTuruId() { return biletTuruId; }
    public void setBiletTuruId(int biletTuruId) { this.biletTuruId = biletTuruId; }

    public int getEtkinlikId() { return etkinlikId; }
    public void setEtkinlikId(int etkinlikId) { this.etkinlikId = etkinlikId; }

    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    public BigDecimal getFiyat() { return fiyat; }
    public void setFiyat(BigDecimal fiyat) { this.fiyat = fiyat; }

    public int getKontenjan() { return kontenjan; }
    public void setKontenjan(int kontenjan) { this.kontenjan = kontenjan; }

    public int getKalanStok() { return kalanStok; }
    public void setKalanStok(int kalanStok) { this.kalanStok = kalanStok; }

    @Override
    public String toString() { return ad + " (" + fiyat + " TL - Kalan: " + kalanStok + ")"; }
}