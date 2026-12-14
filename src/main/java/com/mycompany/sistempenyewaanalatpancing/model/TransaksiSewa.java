package com.mycompany.sistempenyewaanalatpancing.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Satu transaksi sewa, dari penyewaan sampai pengembalian. */
public class TransaksiSewa implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int nomor;
    private final Anggota penyewa;
    private final Alatpancing alat;
    private final LocalDate tanggalSewa;
    private final int lamaHari;
    private final double biaya;
    private LocalDate tanggalKembali;
    private double denda;

    TransaksiSewa(int nomor, Anggota penyewa, Alatpancing alat, LocalDate tanggalSewa, int lamaHari, double biaya) {
        this.nomor = nomor;
        this.penyewa = penyewa;
        this.alat = alat;
        this.tanggalSewa = tanggalSewa;
        this.lamaHari = lamaHari;
        this.biaya = biaya;
    }

    public String getKodeTransaksi() {
        return String.format("TRX-%03d", nomor);
    }

    public Anggota getPenyewa() {
        return penyewa;
    }

    public Alatpancing getAlat() {
        return alat;
    }

    public LocalDate getJatuhTempo() {
        return tanggalSewa.plusDays(lamaHari);
    }

    public boolean isAktif() {
        return tanggalKembali == null;
    }

    public double getDenda() {
        return denda;
    }

    void selesaikan(LocalDate tanggal) throws DataTidakValidException {
        if (!isAktif()) {
            throw new DataTidakValidException(getKodeTransaksi() + " sudah dikembalikan!");
        }
        if (tanggal == null || tanggal.isBefore(tanggalSewa)) {
            throw new DataTidakValidException("Tanggal kembali tidak boleh sebelum tanggal sewa!");
        }
        long terlambat = Math.max(0, ChronoUnit.DAYS.between(getJatuhTempo(), tanggal));
        denda = alat.hitungDendaKeterlambatan((int) terlambat);
        tanggalKembali = tanggal;
    }

    void batalkanPengembalian() {
        tanggalKembali = null;
        denda = 0;
    }

    public String getStruk() {
        return "===== STRUK TRANSAKSI SEWA =====\n"
                + "No. Transaksi : " + getKodeTransaksi() + "\n"
                + "Penyewa       : " + penyewa.getNama() + " (" + penyewa.getId() + ")\n"
                + "Alat          : " + alat.getNama() + " (" + alat.getJenis() + ")\n"
                + "Tanggal sewa  : " + tanggalSewa + "\n"
                + "Jatuh tempo   : " + getJatuhTempo() + "\n"
                + "Lama sewa     : " + lamaHari + " hari\n"
                + String.format("Total biaya   : Rp%,.0f%n", biaya)
                + "Sisa stok     : " + alat.getStok() + "\n"
                + "================================";
    }

    @Override
    public String toString() {
        return getKodeTransaksi() + " | " + penyewa.getNama() + " | " + alat.getNama()
                + " | jatuh tempo " + getJatuhTempo();
    }
}
