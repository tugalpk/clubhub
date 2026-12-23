package clubhub;

import java.sql.SQLException;
import java.util.Optional;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class GirisController {

    @FXML private TextField emailAlani;
    @FXML private PasswordField sifreAlani;
    @FXML private Label mesajEtiketi;

    @FXML
    private void girisYap() {
        String email = emailAlani.getText().strip();
        String sifre = sifreAlani.getText();
        if (email.isEmpty() || sifre.isEmpty()) {
            mesajEtiketi.setText("E-posta ve şifre alanlarını doldurun.");
            return;
        }
        try {
            Optional<Kullanici> kullanici = KullaniciDao.girisYap(email, sifre);
            if (kullanici.isPresent()) {
                Gezinti.girisYapildi(kullanici.get());
            } else {
                mesajEtiketi.setText("E-posta veya şifre hatalı.");
                sifreAlani.clear();
            }
        } catch (SQLException e) {
            mesajEtiketi.setText(Db.mesaj(e));
        }
    }
}
