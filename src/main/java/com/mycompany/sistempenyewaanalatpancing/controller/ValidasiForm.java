package com.mycompany.sistempenyewaanalatpancing.controller;

import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/** Validasi format input form. Tiap method baca mengembalikan null jika tidak valid. */
final class ValidasiForm {

    private static final String STYLE_ERROR = "-fx-border-color: #c0392b; -fx-border-width: 1.5;";

    private ValidasiForm() {
    }

    static void tandaiError(Control kontrol, Label label, String pesan) {
        label.setText(pesan);
        kontrol.setStyle(STYLE_ERROR);
    }

    static void bersihkanError(Label label, Control kontrol) {
        label.setText("");
        kontrol.setStyle("");
    }

    static String bacaTeks(TextField field, Label err, String nama, int min, int maks) {
        String teks = field.getText().trim();
        if (teks.isEmpty()) {
            tandaiError(field, err, nama + " wajib diisi.");
        } else if (teks.length() < min || teks.length() > maks) {
            tandaiError(field, err, nama + " harus " + min + "-" + maks + " karakter.");
        } else {
            return teks;
        }
        return null;
    }

    static Integer bacaInt(TextField field, Label err, String nama, int min, int maks) {
        Double nilai = bacaDouble(field, err, nama, min, maks);
        if (nilai != null && nilai != Math.floor(nilai)) {
            tandaiError(field, err, nama + " harus berupa angka bulat.");
            return null;
        }
        return nilai == null ? null : nilai.intValue();
    }

    static Double bacaDouble(TextField field, Label err, String nama, double min, double maks) {
        String teks = field.getText().trim();
        if (teks.isEmpty()) {
            tandaiError(field, err, nama + " wajib diisi.");
        } else if (!teks.matches("\\d+(\\.\\d+)?")) {
            tandaiError(field, err, nama + " harus berupa angka (desimal pakai titik).");
        } else {
            double nilai = Double.parseDouble(teks);
            if (nilai >= min && nilai <= maks) {
                return nilai;
            }
            tandaiError(field, err, nama + String.format(" harus antara %,.0f dan %,.0f.", min, maks));
        }
        return null;
    }
}
