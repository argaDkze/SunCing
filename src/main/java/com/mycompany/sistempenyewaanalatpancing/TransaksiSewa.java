/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistempenyewaanalatpancing;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
/**
 *
 * @author Hype AMD
 */
public class TransaksiSewa {

    public static final String FILE_LOG = "log_transaksi.txt";

    private static int nomorTransaksi = 0;

    public static int getNomorTransaksi() {
        return nomorTransaksi;
    }

    public static void setNomorTransaksi(int nomor) {
        nomorTransaksi = nomor;
    }

    public static void catatLog(String isi) {
        try {
            FileWriter pipaTulis = new FileWriter(FILE_LOG, true);
            String waktu = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            pipaTulis.write("[" + waktu + "] " + isi + "\n");
            pipaTulis.close();
        } catch (IOException e) {
            System.out.println("Gagal menulis log: " + e.getMessage());
        }
    }

    // Versi GUI lama: tanggal sewa = hari ini, diskon anggota selalu diterapkan
    public static String prosesSewaTeks(Anggota penyewa, Alatpancing alat, int hari) throws DataTidakValidException {
        return prosesSewaTeks(penyewa, alat, hari, LocalDate.now(), true);
    }

    // Versi GUI Pertemuan 14: tanggal sewa dan diskon anggota dipilih dari form
    public static String prosesSewaTeks(Anggota penyewa, Alatpancing alat, int hari,
            LocalDate tanggalSewa, boolean diskonAnggota) throws DataTidakValidException {
        if (penyewa == null || alat == null) {
            throw new DataTidakValidException("Anggota dan alat harus dipilih!");
        }
        if (tanggalSewa == null) {
            throw new DataTidakValidException("Tanggal sewa tidak boleh kosong!");
        }
        if (hari <= 0) {
            throw new DataTidakValidException("Lama sewa harus lebih dari 0 hari!");
        }
        if (!alat.isTersedia()) {
            throw new DataTidakValidException(alat.getNama() + " sedang dinonaktifkan dan tidak bisa disewa!");
        }
        if (!alat.kurangiStok()) {
            throw new DataTidakValidException("Stok " + alat.getNama() + " habis, transaksi dibatalkan!");
        }

        nomorTransaksi++;
        double total = diskonAnggota ? alat.hitungBiayaSewa(hari, true) : alat.hitungBiayaSewa(hari);
        String ketDiskon = diskonAnggota ? " (sudah diskon anggota 10%%)" : " (tanpa diskon anggota)";

        String struk = "===== STRUK TRANSAKSI SEWA =====\n"
                + String.format("No. Transaksi : TRX-%03d%n", nomorTransaksi)
                + "Penyewa       : " + penyewa.getNama() + " (" + penyewa.getId() + ")\n"
                + "Alat          : " + alat.getNama() + " (" + alat.getJenis() + ")\n"
                + "Tanggal sewa  : " + tanggalSewa + "\n"
                + "Jatuh tempo   : " + tanggalSewa.plusDays(hari) + "\n"
                + "Lama sewa     : " + hari + " hari\n"
                + String.format("Total biaya   : Rp%.0f" + ketDiskon + "%n", total)
                + "Sisa stok     : " + alat.getStok() + "\n"
                + "Status        : BERHASIL\n"
                + "================================";

        catatLog(String.format("TRX-%03d | %s (%s) | %s (%s) | %s | %d hari | Rp%.0f",
                nomorTransaksi, penyewa.getNama(), penyewa.getId(),
                alat.getNama(), alat.getJenis(), tanggalSewa, hari, total));
        return struk;
    }

    // Versi CLI: tetap dipertahankan, kini memakai prosesSewaTeks()
    public static void prosesSewa(Anggota penyewa, Alatpancing alat, int hari) throws DataTidakValidException {
        System.out.println("\n" + prosesSewaTeks(penyewa, alat, hari));
        System.out.println("Log transaksi dicatat ke " + FILE_LOG);
    }
}
