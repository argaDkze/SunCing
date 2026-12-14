/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.sistempenyewaanalatpancing;

/**
 *
 * @author Hype AMD
 */
import java.io.Serializable;
import java.time.LocalDate;

public abstract class Alatpancing implements Serializable {

    private static final long serialVersionUID = 1L;

    private String kode;
    private String nama;
    private double hargaPerHari;
    private int stok;

    // Metadata tambahan untuk form input GUI (Pertemuan 14).
    // Field baru dibuat null-safe agar file data_toko.dat lama tetap bisa dimuat.
    private String kondisi = "Baik";
    private LocalDate tanggalMasuk = LocalDate.now();
    private String catatan = "";
    private boolean nonaktif = false;

    public static final int MAKS_CATATAN = 200;

    private static int totalAlat = 0;

    public Alatpancing(String kode, String nama, double hargaPerHari, int stok) throws DataTidakValidException {
        setKode(kode);
        setNama(nama);
        setHargaPerHari(hargaPerHari);
        setStok(stok);
    }

    public String getKode() {
        return kode;
    }

    public String getNama() {
        return nama;
    }

    public double getHargaPerHari() {
        return hargaPerHari;
    }

    public int getStok() {
        return stok;
    }

    public void setKode(String kode) throws DataTidakValidException {
        if (kode == null || kode.trim().equals("")) {
            throw new DataTidakValidException("Kode tidak boleh kosong!");
        }
        this.kode = kode.trim().toUpperCase();
    }

    public void setNama(String nama) throws DataTidakValidException {
        if (nama == null || nama.trim().equals("")) {
            throw new DataTidakValidException("Nama alat tidak boleh kosong!");
        }
        this.nama = nama.trim();
    }

    public void setHargaPerHari(double hargaPerHari) throws DataTidakValidException {
        if (hargaPerHari <= 0) {
            throw new DataTidakValidException("Harga sewa harus lebih dari 0!");
        }
        this.hargaPerHari = hargaPerHari;
    }

    public void setStok(int stok) throws DataTidakValidException {
        if (stok < 0) {
            throw new DataTidakValidException("Stok tidak boleh negatif!");
        }
        this.stok = stok;
    }

    public boolean kurangiStok() {
        if (stok > 0) {
            stok--;
            return true;
        }
        return false;
    }

    public static void catatAlatBaru() {
        totalAlat++;
    }

    public static void catatAlatDihapus() {
        if (totalAlat > 0) {
            totalAlat--;
        }
    }

    // ===================== Metadata tambahan =====================
    public String getKondisi() {
        return (kondisi == null) ? "Baik" : kondisi;
    }

    public LocalDate getTanggalMasuk() {
        return tanggalMasuk;
    }

    public String getCatatan() {
        return (catatan == null) ? "" : catatan;
    }

    public boolean isTersedia() {
        return !nonaktif;
    }

    public void setKondisi(String kondisi) throws DataTidakValidException {
        if (kondisi == null || kondisi.trim().isEmpty()) {
            throw new DataTidakValidException("Kondisi alat tidak boleh kosong!");
        }
        this.kondisi = kondisi.trim();
    }

    public void setTanggalMasuk(LocalDate tanggalMasuk) throws DataTidakValidException {
        if (tanggalMasuk == null) {
            throw new DataTidakValidException("Tanggal masuk tidak boleh kosong!");
        }
        if (tanggalMasuk.isAfter(LocalDate.now())) {
            throw new DataTidakValidException("Tanggal masuk tidak boleh di masa depan!");
        }
        this.tanggalMasuk = tanggalMasuk;
    }

    public void setCatatan(String catatan) throws DataTidakValidException {
        String isi = (catatan == null) ? "" : catatan.trim();
        if (isi.length() > MAKS_CATATAN) {
            throw new DataTidakValidException("Catatan maksimal " + MAKS_CATATAN + " karakter!");
        }
        this.catatan = isi;
    }

    public void setTersedia(boolean tersedia) {
        this.nonaktif = !tersedia;
    }

    public void tambahStok(int jumlah) throws DataTidakValidException {
        if (jumlah <= 0) {
            throw new DataTidakValidException("Jumlah tambahan stok harus lebih dari 0!");
        }
        setStok(stok + jumlah);
    }

    public static int getTotalAlat() {
        return totalAlat;
    }

    public static void setTotalAlat(int total) {
        totalAlat = total;
    }

    public String getJenis() {
        return "Alat Pancing";
    }

    @Override
    public String toString() {
        return kode + " - " + nama + " (" + getJenis() + ") | Rp"
                + String.format("%,.0f", hargaPerHari) + "/hari | stok: " + stok
                + (isTersedia() ? "" : " | NONAKTIF");
    }

    // Versi String dari tampilkanInfo() agar bisa dipasang ke komponen GUI
    public String getInfoTeks() {
        String info = toString()
                + "\n   Kondisi: " + getKondisi()
                + " | Masuk: " + (tanggalMasuk == null ? "-" : tanggalMasuk)
                + " | Status: " + (isTersedia() ? "Tersedia" : "Nonaktif");
        if (!getCatatan().isEmpty()) {
            info += "\n   Catatan: " + getCatatan();
        }
        return info;
    }

    public double hitungBiayaSewa(int hari) {
        return hargaPerHari * hari;
    }

    public double hitungBiayaSewa(int hari, boolean member) {
        double total = hitungBiayaSewa(hari);
        if (member) {
            total = total - (total * 0.10);
        }
        return total;
    }

    public void tampilkanInfo() {
        System.out.printf("%-8s %-12s %-24s Rp%-10.0f %-5d%n",
                kode, getJenis(), nama, hargaPerHari, stok);
    }

    public abstract double hitungDendaKeterlambatan(int hariTerlambat);
}