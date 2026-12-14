package com.mycompany.sistempenyewaanalatpancing.view;

import java.util.List;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Window;

/**
 * Utilitas bersama untuk seluruh variasi Alert dan Dialog.
 * Dipakai oleh kode Java murni (AplikasiPancing) maupun controller FXML
 * (DashboardController), sehingga pembuatan dialog tidak diulang-ulang.
 *
 * Semua dialog bersifat modal (showAndWait) dan hasilnya dibungkus Optional
 * agar aman dari NullPointerException saat dialog ditutup lewat tombol X.
 */
public final class DialogHelper {

    // Tombol khusus untuk dialog konfirmasi penutupan aplikasi (WindowEvent)
    public static final ButtonType SIMPAN_KELUAR = new ButtonType("Simpan & Keluar", ButtonData.OK_DONE);
    public static final ButtonType TANPA_SIMPAN = new ButtonType("Keluar Tanpa Menyimpan", ButtonData.NO);
    public static final ButtonType BATAL = new ButtonType("Batal", ButtonData.CANCEL_CLOSE);

    private static Window pemilik;

    private DialogHelper() {
    }

    /** Menentukan jendela induk agar dialog muncul di tengah jendela aplikasi. */
    public static void setPemilik(Window jendela) {
        pemilik = jendela;
    }

    private static Alert buat(AlertType tipe, String judul, String header, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(header); // null = tanpa sub-judul
        alert.setContentText(pesan);
        if (pemilik != null && pemilik.isShowing()) {
            alert.initOwner(pemilik);
        }
        return alert;
    }

    // ------------------------------ ALERT ------------------------------------
    public static void info(String judul, String pesan) {
        buat(AlertType.INFORMATION, judul, null, pesan).showAndWait();
    }

    public static void peringatan(String judul, String pesan) {
        buat(AlertType.WARNING, judul, null, pesan).showAndWait();
    }

    public static void galat(String judul, String pesan) {
        buat(AlertType.ERROR, judul, null, pesan).showAndWait();
    }

    /** Untuk exception tak terduga: detail teknis ke konsol, pesan ramah ke pengguna. */
    public static void galatSistem(Exception e) {
        e.printStackTrace();
        galat("Kesalahan Sistem", "Terjadi kesalahan yang tidak terduga. Silakan coba lagi.\n\nDetail: " + e);
    }

    /** Alert INFORMATION dengan isi teks panjang (TextArea yang bisa digulir). */
    public static void infoTeks(String judul, String header, String isi) {
        TextArea area = new TextArea(isi);
        area.setEditable(false);
        area.setPrefSize(460, 220);
        Alert alert = buat(AlertType.INFORMATION, judul, header, null);
        alert.getDialogPane().setContent(area);
        alert.showAndWait();
    }

    /**
     * Alert CONFIRMATION (OK / Cancel).
     * @return true hanya jika pengguna menekan OK; Cancel atau tombol X = false.
     */
    public static boolean konfirmasi(String judul, String header, String pesan) {
        Optional<ButtonType> hasil = buat(AlertType.CONFIRMATION, judul, header, pesan).showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    /** Konfirmasi tiga pilihan saat jendela aplikasi akan ditutup. */
    public static Optional<ButtonType> konfirmasiKeluar() {
        Alert alert = buat(AlertType.CONFIRMATION, "Tutup Aplikasi",
                "Keluar dari aplikasi?", "Simpan perubahan data sebelum keluar?");
        alert.getButtonTypes().setAll(SIMPAN_KELUAR, TANPA_SIMPAN, BATAL);
        return alert.showAndWait();
    }

    // ------------------------------ DIALOG -----------------------------------
    /** TextInputDialog: Optional kosong jika pengguna menekan Cancel / X. */
    public static Optional<String> inputTeks(String judul, String header, String label, String nilaiAwal) {
        TextInputDialog dialog = new TextInputDialog(nilaiAwal);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        if (pemilik != null && pemilik.isShowing()) {
            dialog.initOwner(pemilik);
        }
        return dialog.showAndWait();
    }

    /** ChoiceDialog generik: pengguna memilih satu opsi dari daftar. */
    public static <T> Optional<T> pilih(String judul, String header, String label, T bawaan, List<T> pilihan) {
        ChoiceDialog<T> dialog = new ChoiceDialog<>(bawaan, pilihan);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        if (pemilik != null && pemilik.isShowing()) {
            dialog.initOwner(pemilik);
        }
        return dialog.showAndWait();
    }
}
