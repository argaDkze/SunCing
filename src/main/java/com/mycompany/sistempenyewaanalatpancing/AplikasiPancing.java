package com.mycompany.sistempenyewaanalatpancing;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;


public class AplikasiPancing extends Application {

    private static final String USERNAME = "admin";
    private static final String PASSWORD = "admin123";
    private static final int MAKS_PERCOBAAN = 3;

    private static final String BIRU = "#0b5394";
    private static final String BIRU_HOVER = "#1d7bd1";
    private static final String MERAH = "#c0392b";
    private static final String MERAH_HOVER = "#e74c3c";
    private static final String STYLE_ERROR = "-fx-border-color: " + MERAH + "; -fx-border-width: 1.5;";

    private TokoPancing toko;
    private Stage stage;
    private Scene sceneLogin;

    private TextField fieldUser;
    private PasswordField fieldPass;
    private Label lblErrUser;
    private Label lblErrPass;
    private Label lblPesanLogin;
    private int percobaanGagal = 0;

    // =========================================================================
    //  STAGE
    // =========================================================================
    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        DialogHelper.setPemilik(stage);

        toko = new TokoPancing("Mancing Mania");
        if (!toko.muatDataDariFile()) {
            Main.isiDataAwal(toko);
        }

        sceneLogin = buatSceneLogin();

        // WindowEvent: dipicu saat tombol X ditekan atau stage.fireEvent(WINDOW_CLOSE_REQUEST)
        stage.setOnCloseRequest(this::handleTutupJendela);

        tampilkanLogin();
        stage.show();
    }

  
    private void handleTutupJendela(WindowEvent event) {
        Optional<ButtonType> pilihan = DialogHelper.konfirmasiKeluar();

        if (pilihan.isPresent() && pilihan.get() == DialogHelper.SIMPAN_KELUAR) {
            if (!toko.simpanDataKeFile()) {
                DialogHelper.galat("Gagal Menyimpan", "Data tidak dapat disimpan ke " + TokoPancing.FILE_DATA
                        + ".\nPenutupan aplikasi dibatalkan.");
                event.consume();
            }
        } else if (pilihan.isPresent() && pilihan.get() == DialogHelper.TANPA_SIMPAN) {
            // keluar tanpa menyimpan: biarkan event diteruskan sehingga jendela tertutup
        } else {
            event.consume();
        }
    }

    private void tampilkanLogin() {
        fieldUser.clear();
        fieldPass.clear();
        bersihkanErrorLogin();
        percobaanGagal = 0;

        stage.setMinWidth(0);
        stage.setMinHeight(0);
        stage.setTitle("Login Petugas - Sistem Penyewaan Alat Pancing");
        stage.setResizable(false);
        stage.setScene(sceneLogin);
        stage.sizeToScene();
        stage.centerOnScreen();
        fieldUser.requestFocus();
    }

    // =========================================================================
    //  SCENE 2 : DASHBOARD (dimuat dari FXML, dengan error handling)
    // =========================================================================
    private void bukaDashboard(String petugas) {
        try {
            URL lokasiFxml = AplikasiPancing.class.getResource("DashboardView.fxml");
            if (lokasiFxml == null) {
                throw new IOException("File DashboardView.fxml tidak ditemukan di folder resources.");
            }

            FXMLLoader loader = new FXMLLoader(lokasiFxml);
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.inisialisasi(toko, petugas, this::tampilkanLogin);

            stage.setTitle("Dashboard - " + toko.getNamaToko());
            stage.setResizable(true);
            stage.setScene(new Scene(root, 1060, 700));
            stage.setMinWidth(900);
            stage.setMinHeight(620);
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
            DialogHelper.galat("Gagal Memuat Tampilan",
                    "Halaman dashboard tidak dapat dibuka.\n\nDetail: " + e.getMessage());
        } catch (RuntimeException e) {
            DialogHelper.galatSistem(e);
        }
    }

    // =========================================================================
    //  SCENE 1 : LOGIN (Java murni: VBox + GridPane + HBox)
    // =========================================================================
    private Scene buatSceneLogin() {
        Label judul = new Label(toko.getNamaToko());
        judul.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + BIRU + ";");
        Label subJudul = new Label("Sistem Penyewaan Alat Pancing");
        subJudul.setStyle("-fx-font-size: 14px; -fx-text-fill: #555555;");

        fieldUser = new TextField();
        fieldUser.setPromptText("Username");
        fieldPass = new PasswordField();
        fieldPass.setPromptText("Password");
        lblErrUser = buatLabelError();
        lblErrPass = buatLabelError();

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(4);
        form.setAlignment(Pos.CENTER);
        form.add(new Label("Username:"), 0, 0);
        form.add(fieldUser, 1, 0);
        form.add(lblErrUser, 1, 1);
        form.add(new Label("Password:"), 0, 2);
        form.add(fieldPass, 1, 2);
        form.add(lblErrPass, 1, 3);

        lblPesanLogin = new Label();
        lblPesanLogin.setStyle("-fx-text-fill: " + MERAH + "; -fx-font-weight: bold;");

        Button btnMasuk = buatTombol("Masuk", BIRU, BIRU_HOVER);
        Button btnKeluar = buatTombol("Keluar", MERAH, MERAH_HOVER);
        btnMasuk.setPrefWidth(110);
        btnKeluar.setPrefWidth(110);

        btnMasuk.setOnAction(this::handleLogin);
        fieldPass.setOnAction(this::handleLogin);

        btnKeluar.setOnAction(e -> stage.fireEvent(new WindowEvent(stage, WindowEvent.WINDOW_CLOSE_REQUEST)));

        fieldUser.setOnKeyPressed((KeyEvent e) -> {
            if (e.getCode() == KeyCode.ENTER) {
                fieldPass.requestFocus();
            }
        });

        HBox barisTombol = new HBox(12, btnMasuk, btnKeluar);
        barisTombol.setAlignment(Pos.CENTER);

        Label petunjuk = new Label("Petunjuk: username \"admin\", password \"admin123\"");
        petunjuk.setStyle("-fx-font-size: 11px; -fx-text-fill: #888888;");

        VBox root = new VBox(14, judul, subJudul, form, lblPesanLogin, barisTombol, petunjuk);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #eef3f8;");

        return new Scene(root, 480, 460);
    }

    private void handleLogin(ActionEvent event) {
        bersihkanErrorLogin();
        boolean valid = true;

        String user = fieldUser.getText().trim();
        String pass = fieldPass.getText();

        if (user.isEmpty()) {
            tandaiError(fieldUser, lblErrUser, "Username wajib diisi.");
            valid = false;
        } else if (user.length() < 3) {
            tandaiError(fieldUser, lblErrUser, "Username minimal 3 karakter.");
            valid = false;
        }
        if (pass.isEmpty()) {
            tandaiError(fieldPass, lblErrPass, "Password wajib diisi.");
            valid = false;
        } else if (pass.length() < 6) {
            tandaiError(fieldPass, lblErrPass, "Password minimal 6 karakter.");
            valid = false;
        }
        if (!valid) {
            return;
        }

        if (USERNAME.equals(user) && PASSWORD.equals(pass)) {
            percobaanGagal = 0;
            bukaDashboard(user);
        } else {
            percobaanGagal++;
            fieldPass.clear();
            lblPesanLogin.setText("Username atau password salah!");
            if (percobaanGagal >= MAKS_PERCOBAAN) {
                DialogHelper.peringatan("Login Gagal Berulang",
                        "Anda sudah gagal login " + percobaanGagal + " kali.\n"
                        + "Periksa kembali petunjuk login di bawah tombol.");
            } else {
                DialogHelper.galat("Login Gagal", "Username atau password salah!\nPercobaan ke-"
                        + percobaanGagal + " dari " + MAKS_PERCOBAAN + ".");
            }
        }
    }

    // =========================================================================
    //  Helper UI
    // =========================================================================
    private Label buatLabelError() {
        Label label = new Label();
        label.setStyle("-fx-text-fill: " + MERAH + "; -fx-font-size: 11px;");
        return label;
    }

    private void tandaiError(TextField field, Label label, String pesan) {
        label.setText(pesan);
        field.setStyle(STYLE_ERROR);
    }

    private void bersihkanErrorLogin() {
        lblErrUser.setText("");
        lblErrPass.setText("");
        lblPesanLogin.setText("");
        fieldUser.setStyle("");
        fieldPass.setStyle("");
    }

    private Button buatTombol(String teks, String warna, String warnaHover) {
        Button tombol = new Button(teks);
        tombol.setStyle(gayaTombol(warna));
   
        tombol.setOnMouseEntered(e -> tombol.setStyle(gayaTombol(warnaHover)));
        tombol.setOnMouseExited(e -> tombol.setStyle(gayaTombol(warna)));
        return tombol;
    }

    private String gayaTombol(String warna) {
        return "-fx-background-color: " + warna + "; -fx-text-fill: white; -fx-font-weight: bold;"
                + " -fx-background-radius: 4; -fx-cursor: hand; -fx-padding: 6 14 6 14;";
    }

    public static void main(String[] args) {
        launch(args);
    }
}
