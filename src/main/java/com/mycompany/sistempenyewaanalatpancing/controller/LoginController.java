package com.mycompany.sistempenyewaanalatpancing.controller;

import com.mycompany.sistempenyewaanalatpancing.view.DialogHelper;
import java.util.function.Consumer;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.util.Duration;

/** Controller halaman login. */
public class LoginController {

    private static final String USERNAME = "admin";
    private static final String PASSWORD = "admin123";
    private static final int MAKS_PERCOBAAN = 3;
    private static final int DETIK_KUNCI = 30;

    @FXML private TextField tfUsername;
    @FXML private PasswordField pfPassword;
    @FXML private Button btnMasuk;
    @FXML private Label lblPesan;

    private Consumer<String> saatBerhasil;
    private Runnable saatKeluar;
    private int percobaanGagal = 0;

    /**
     * @param saatBerhasil dipanggil dengan nama petugas jika login benar
     * @param saatKeluar   dipanggil saat tombol Keluar ditekan
     */
    public void setAksi(Consumer<String> saatBerhasil, Runnable saatKeluar) {
        this.saatBerhasil = saatBerhasil;
        this.saatKeluar = saatKeluar;
    }

    @FXML
    private void handleLogin() {
        if (btnMasuk.isDisabled()) {
            return;
        }
        String user = tfUsername.getText().trim();
        if (user.isEmpty() || pfPassword.getText().isEmpty()) {
            lblPesan.setText("Username dan password wajib diisi.");
        } else if (USERNAME.equals(user) && PASSWORD.equals(pfPassword.getText())) {
            saatBerhasil.accept(user);
        } else {
            catatGagal();
        }
    }

    private void catatGagal() {
        pfPassword.clear();
        percobaanGagal++;
        if (percobaanGagal < MAKS_PERCOBAAN) {
            lblPesan.setText("Username atau password salah (" + percobaanGagal + "/" + MAKS_PERCOBAAN + ").");
            return;
        }
        btnMasuk.setDisable(true);
        lblPesan.setText("Login dikunci " + DETIK_KUNCI + " detik.");
        DialogHelper.peringatan("Login Dikunci", "Terlalu banyak percobaan gagal.");
        PauseTransition jeda = new PauseTransition(Duration.seconds(DETIK_KUNCI));
        jeda.setOnFinished(e -> {
            percobaanGagal = 0;
            btnMasuk.setDisable(false);
            lblPesan.setText("");
        });
        jeda.play();
    }

    @FXML
    private void handlePindahPassword() {
        pfPassword.requestFocus();
    }

    @FXML
    private void handleKeluar() {
        saatKeluar.run();
    }

    /** Mengosongkan form (shortcut ESC). */
    public void reset() {
        tfUsername.clear();
        pfPassword.clear();
        tfUsername.requestFocus();
    }
}
