package clubhub;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.BorderPane;

/** Üst menü ve ortadaki sayfa alanı. */
public class AnaController {

    @FXML private BorderPane kok;
    @FXML private ToggleButton etkinliklerButonu;
    @FXML private ToggleButton istatistiklerButonu;
    @FXML private ToggleButton yonetimButonu;
    @FXML private Label kullaniciEtiketi;

    @FXML
    private void initialize() {
        Kullanici kullanici = Oturum.kullanici();
        kullaniciEtiketi.setText(kullanici.adSoyad() + (Oturum.adminMi() ? " (admin)" : " (öğrenci)"));

        yonetimButonu.setVisible(Oturum.adminMi());
        yonetimButonu.setManaged(Oturum.adminMi());

        ac(Oturum.adminMi() ? Sayfa.YONETIM : Sayfa.ETKINLIKLER);
    }

    @FXML
    private void etkinlikleriAc() {
        ac(Sayfa.ETKINLIKLER);
    }

    @FXML
    private void istatistikleriAc() {
        ac(Sayfa.ISTATISTIKLER);
    }

    @FXML
    private void yonetimiAc() {
        ac(Sayfa.YONETIM);
    }

    @FXML
    private void cikisYap() {
        Gezinti.cikisYap();
    }

    private void ac(Sayfa sayfa) {
        // Butonun gizli olması yetmez, yetki sayfa açılırken de kontrol edilir.
        if (!sayfa.acilabilirMi()) {
            new Alert(Alert.AlertType.WARNING, "Bu sayfa için yetkiniz yok.").showAndWait();
            return;
        }
        kok.setCenter(Gezinti.yukle(sayfa.fxml()));
        etkinliklerButonu.setSelected(sayfa == Sayfa.ETKINLIKLER);
        istatistiklerButonu.setSelected(sayfa == Sayfa.ISTATISTIKLER);
        yonetimButonu.setSelected(sayfa == Sayfa.YONETIM);
    }
}
