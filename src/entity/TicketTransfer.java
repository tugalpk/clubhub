package entity;

import java.time.LocalDateTime;

public class TicketTransfer {
    private int transferId;
    private int biletId;
    private int oncekiKullaniciId;
    private int yeniKullaniciId;
    private LocalDateTime transferTarihi;
    private String aciklama;

    public TicketTransfer() {}

    public TicketTransfer(int transferId, int biletId, int oncekiKullaniciId, int yeniKullaniciId,
                          LocalDateTime transferTarihi, String aciklama) {
        this.transferId = transferId;
        this.biletId = biletId;
        this.oncekiKullaniciId = oncekiKullaniciId;
        this.yeniKullaniciId = yeniKullaniciId;
        this.transferTarihi = transferTarihi;
        this.aciklama = aciklama;
    }

    public int getTransferId() { return transferId; }
    public void setTransferId(int transferId) { this.transferId = transferId; }

    public int getBiletId() { return biletId; }
    public void setBiletId(int biletId) { this.biletId = biletId; }

    public int getOncekiKullaniciId() { return oncekiKullaniciId; }
    public void setOncekiKullaniciId(int oncekiKullaniciId) { this.oncekiKullaniciId = oncekiKullaniciId; }

    public int getYeniKullaniciId() { return yeniKullaniciId; }
    public void setYeniKullaniciId(int yeniKullaniciId) { this.yeniKullaniciId = yeniKullaniciId; }

    public LocalDateTime getTransferTarihi() { return transferTarihi; }
    public void setTransferTarihi(LocalDateTime transferTarihi) { this.transferTarihi = transferTarihi; }

    public String getAciklama() { return aciklama; }
    public void setAciklama(String aciklama) { this.aciklama = aciklama; }
}