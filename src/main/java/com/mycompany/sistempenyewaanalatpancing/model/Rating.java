package com.mycompany.sistempenyewaanalatpancing.model;

import java.io.Serializable;

/** Rekap rating sebuah alat (menggantikan kode yang dulu terulang di tiga kelas). */
class Rating implements Serializable {

    private static final long serialVersionUID = 1L;

    private int total;
    private int jumlah;

    void tambah(int nilai) throws DataTidakValidException {
        if (nilai < Dapatdinilai.RATING_MIN || nilai > Dapatdinilai.RATING_MAX) {
            throw new DataTidakValidException("Rating harus antara " + Dapatdinilai.RATING_MIN
                    + " - " + Dapatdinilai.RATING_MAX + "!");
        }
        total += nilai;
        jumlah++;
    }

    double getRata() {
        return jumlah == 0 ? 0 : (double) total / jumlah;
    }

    @Override
    public String toString() {
        return jumlah == 0 ? "belum ada" : String.format("%.1f (%d ulasan)", getRata(), jumlah);
    }
}
