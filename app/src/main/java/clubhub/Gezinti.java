package clubhub;

import java.io.IOException;
import java.io.UncheckedIOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Giriş ekranı ile ana pencere arasındaki geçişler. */
public final class Gezinti {

    private static Scene sahne;

    private Gezinti() {
    }

    public static void baslat(Stage pencere) {
        sahne = new Scene(yukle("giris.fxml"), 960, 640);
        sahne.getStylesheets().add(Gezinti.class.getResource("stil.css").toExternalForm());
        pencere.setScene(sahne);
    }

    public static void girisYapildi(Kullanici kullanici) {
        Oturum.ac(kullanici);
        sahne.setRoot(yukle("ana.fxml"));
    }

    public static void cikisYap() {
        Oturum.kapat();
        sahne.setRoot(yukle("giris.fxml"));
    }

    public static Parent yukle(String fxml) {
        try {
            return FXMLLoader.load(Gezinti.class.getResource(fxml));
        } catch (IOException e) {
            throw new UncheckedIOException(fxml + " yüklenemedi", e);
        }
    }
}
