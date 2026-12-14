package com.mycompany.sistempenyewaanalatpancing;

import com.mycompany.sistempenyewaanalatpancing.controller.DashboardController;
import com.mycompany.sistempenyewaanalatpancing.controller.LoginController;
import com.mycompany.sistempenyewaanalatpancing.model.TokoPancing;
import com.mycompany.sistempenyewaanalatpancing.view.DialogHelper;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ButtonType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

/** Bootstrapper: membuat model, memuat view, dan menyuntikkan model ke controller. */
public class AplikasiPancing extends Application {

    private static final String FXML_LOGIN = "/fxml/LoginView.fxml";
    private static final String FXML_DASHBOARD = "/fxml/DashboardView.fxml";

    private final TokoPancing toko = new TokoPancing("Mancing Mania");
    private Stage stage;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        DialogHelper.setPemilik(stage);
        if (!muatData()) {
            Platform.exit();
            return;
        }
        stage.setOnCloseRequest(this::handleTutupJendela);
        tampilkanLogin();
        stage.show();
    }

    /** File rusak dicadangkan dulu; jika gagal, aplikasi tidak dilanjutkan agar data tidak tertimpa. */
    private boolean muatData() {
        try {
            if (!toko.muatDataDariFile()) {
                toko.isiDataAwal();
            }
            return true;
        } catch (IOException | ClassNotFoundException e) {
            try {
                Path cadangan = toko.cadangkanFileData();
                DialogHelper.peringatan("Data Gagal Dimuat", "File lama disimpan sebagai " + cadangan
                        + ".\nAplikasi memakai data awal.\n\nDetail: " + e.getMessage());
                toko.isiDataAwal();
                return true;
            } catch (IOException gagal) {
                DialogHelper.galat("Data Gagal Dimuat", "File data tidak bisa dicadangkan: " + gagal.getMessage());
                return false;
            }
        }
    }

    private void handleTutupJendela(WindowEvent event) {
        Optional<ButtonType> pilihan = DialogHelper.konfirmasiKeluar();
        if (pilihan.isPresent() && pilihan.get() == DialogHelper.SIMPAN_KELUAR) {
            try {
                toko.simpanDataKeFile();
            } catch (IOException e) {
                DialogHelper.galat("Gagal Menyimpan", e.getMessage() + "\nPenutupan dibatalkan.");
                event.consume();
            }
        } else if (pilihan.isEmpty() || pilihan.get() != DialogHelper.TANPA_SIMPAN) {
            event.consume();
        }
    }

    private void tampilkanLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(FXML_LOGIN));
            Parent root = loader.load();
            LoginController controller = loader.getController();
            controller.setAksi(this::tampilkanDashboard,
                    () -> stage.fireEvent(new WindowEvent(stage, WindowEvent.WINDOW_CLOSE_REQUEST)));
            Scene scene = new Scene(root);
            scene.setOnKeyPressed(e -> {
                if (e.getCode() == KeyCode.ESCAPE) {
                    controller.reset();
                }
            });
            stage.setTitle("Login Petugas - Sistem Penyewaan Alat Pancing");
            stage.setMinWidth(0);
            stage.setMinHeight(0);
            stage.setScene(scene);
            stage.sizeToScene();
            stage.setResizable(false);
            stage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.galatSistem(e);
        }
    }

    private void tampilkanDashboard(String petugas) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(FXML_DASHBOARD));
            Parent root = loader.load();
            DashboardController controller = loader.getController();
            controller.inisialisasi(toko, petugas, this::tampilkanLogin);
            Scene scene = new Scene(root, 1060, 700);
            scene.getAccelerators().put(new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                    controller::handleSimpanData);
            stage.setTitle("Dashboard - " + toko.getNamaToko());
            stage.setResizable(true);
            stage.setScene(scene);
            stage.setMinWidth(900);
            stage.setMinHeight(620);
            stage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.galatSistem(e);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
