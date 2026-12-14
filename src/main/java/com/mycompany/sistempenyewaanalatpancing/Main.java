/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistempenyewaanalatpancing;
import com.mycompany.sistempenyewaanalatpancing.model.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

public class Main {

    static Scanner input = new Scanner(System.in);

    static int bacaInt(String pesan) {
        System.out.print(pesan);
        int angka = input.nextInt();
        input.nextLine();
        return angka;
    }

    static double bacaDouble(String pesan) {
        System.out.print(pesan);
        double angka = input.nextDouble();
        input.nextLine();
        return angka;
    }

    static String bacaString(String pesan) {
        System.out.print(pesan);
        return input.nextLine();
    }

    static void tambahData(TokoPancing toko) throws DataTidakValidException {
        System.out.println("\n--- TAMBAH ALAT PANCING ---");
        System.out.println("1. Joran");
        System.out.println("2. Reel");
        System.out.println("3. Aksesoris");
        System.out.println("4. Umpan");
        int tipe = bacaInt("Pilih tipe alat: ");

        if (tipe < 1 || tipe > 4) {
            throw new DataTidakValidException("Tipe alat harus 1 sampai 4!");
        }

        String kode = bacaString("Kode alat        : ");
        if (toko.kodeSudahAda(kode)) {
            throw new DataTidakValidException("Kode " + kode.trim().toUpperCase() + " sudah dipakai!");
        }
        String nama = bacaString("Nama alat        : ");
        double harga = bacaDouble("Harga sewa/hari   : ");
        int stok = bacaInt("Stok              : ");

        Alatpancing alat = null;

        switch (tipe) {
            case 1:
                int panjang = bacaInt("Panjang joran (cm): ");
                String bahan = bacaString("Bahan joran       : ");
                alat = new Joran(kode, nama, harga, stok, panjang, bahan);
                break;
            case 2:
                String tipeReel = bacaString("Tipe reel (Spinning/Baitcasting): ");
                double gear = bacaDouble("Gear ratio        : ");
                alat = new Reel(kode, nama, harga, stok, tipeReel, gear);
                break;
            case 3:
                String jenisAks = bacaString("Jenis aksesoris   : ");
                int jumlahItem = bacaInt("Jumlah item       : ");
                alat = new Aksesoris(kode, nama, harga, stok, jenisAks, jumlahItem);
                break;
            case 4:
                String jenisUmpan = bacaString("Jenis umpan       : ");
                int berat = bacaInt("Berat umpan (gram): ");
                alat = new Umpan(kode, nama, harga, stok, jenisUmpan, berat);
                break;
        }

        toko.tambahAlat(alat);
        System.out.println("Data berhasil ditambahkan!");
    }

    static void cariAlat(TokoPancing toko) throws DataTidakValidException {
        System.out.println("\n--- CARI ALAT PANCING ---");
        String kataKunci = bacaString("Kata kunci (kode/nama/jenis): ");

        try {
            ArrayList<Alatpancing> hasil = toko.cariAlat(kataKunci);
            System.out.println("Ditemukan " + hasil.size() + " alat:");
            tampilkanAlat(hasil);
        } catch (AlatTidakDitemukanException e) {
            System.out.println("Pencarian gagal: " + e.getMessage());
        } finally {
            System.out.println("Proses pencarian selesai.");
        }
    }

    static void kelolaAnggota(TokoPancing toko) throws DataTidakValidException {
        System.out.println("\n--- KELOLA ANGGOTA ---");
        System.out.println("1. Tambah anggota baru");
        System.out.println("2. Cari anggota");
        System.out.println("3. Tampilkan semua anggota");
        int pilih = bacaInt("Pilih: ");

        if (pilih == 1) {
            String id = bacaString("ID anggota : ");
            String nama = bacaString("Nama       : ");
            String noHp = bacaString("No HP      : ");
            toko.tambahAnggota(new Anggota(id, nama, noHp));
            System.out.println("Anggota berhasil ditambahkan!");
        } else if (pilih == 2) {
            String id = bacaString("ID anggota yang dicari: ");
            Anggota a = toko.getAnggota(id);
            System.out.println(a == null ? "ID anggota tidak terdaftar." : a + " | " + a.getNoHp());
        } else if (pilih == 3) {
            toko.getDaftarAnggota().forEach(a -> System.out.println(a + " | " + a.getNoHp()));
        } else {
            System.out.println("Pilihan tidak valid!");
        }
    }

    static void transaksiSewa(TokoPancing toko) throws DataTidakValidException, IOException {
        System.out.println("\n--- TRANSAKSI SEWA ---");
        String id = bacaString("ID anggota penyewa: ");
        if (!toko.anggotaAda(id)) {
            throw new DataTidakValidException("ID anggota tidak terdaftar.");
        }
        tampilkanAlat(toko.getDaftarAlat());
        int nomor = bacaInt("Nomor alat: ");
        if (nomor < 1 || nomor > toko.getJumlahAlat()) {
            throw new DataTidakValidException("Nomor alat harus 1 sampai " + toko.getJumlahAlat() + "!");
        }
        TransaksiSewa trx = toko.prosesSewa(toko.getAnggota(id), toko.getDaftarAlat().get(nomor - 1),
                bacaInt("Lama sewa (hari): "), LocalDate.now(), true);
        System.out.println(trx.getStruk());
    }

    static void kembalikan(TokoPancing toko) throws DataTidakValidException, IOException {
        List<TransaksiSewa> aktif = toko.getTransaksiAktif();
        if (aktif.isEmpty()) {
            System.out.println("Tidak ada alat yang sedang disewa.");
            return;
        }
        for (int i = 0; i < aktif.size(); i++) {
            System.out.println((i + 1) + ". " + aktif.get(i));
        }
        int nomor = bacaInt("Nomor transaksi: ");
        if (nomor < 1 || nomor > aktif.size()) {
            throw new DataTidakValidException("Pilihan tidak valid!");
        }
        double denda = toko.kembalikanAlat(aktif.get(nomor - 1), LocalDate.now());
        System.out.printf("Alat dikembalikan. Denda: Rp%,.0f%n", denda);
    }

    static void tampilkanAlat(List<Alatpancing> daftar) {
        for (int i = 0; i < daftar.size(); i++) {
            System.out.println((i + 1) + ". " + daftar.get(i).getInfoTeks());
        }
    }

    static void aksiKhusus(TokoPancing toko)
            throws AlatTidakDitemukanException, DataTidakValidException {
        System.out.println("\n--- AKSI KHUSUS (INTERFACE) ---");
        String kode = bacaString("Kode alat: ");
        Alatpancing alat = toko.cariByKode(kode);

        System.out.println("Alat terpilih: " + alat.getNama() + " (" + alat.getJenis() + ")");
        System.out.println("1. Cek serah terima alat (stok tidak berubah)");
        System.out.println("2. Beri rating");
        int pilih = bacaInt("Pilih aksi: ");

        if (pilih == 1) {
            if (alat instanceof Dapatdisewa) {
                Dapatdisewa disewa = (Dapatdisewa) alat;
                System.out.println(disewa.prosesSewaFisik());
            } else {
                System.out.println(alat.getJenis() + " tidak bisa disewa secara fisik.");
            }
        } else if (pilih == 2) {
            if (alat instanceof Dapatdinilai) {
                Dapatdinilai dinilai = (Dapatdinilai) alat;
                int rating = bacaInt("Rating (" + Dapatdinilai.RATING_MIN + "-" + Dapatdinilai.RATING_MAX + "): ");
                dinilai.beriRating(rating);
            } else {
                System.out.println(alat.getJenis() + " tidak bisa diberi rating.");
            }
        } else {
            System.out.println("Pilihan tidak valid!");
        }
    }

    static void hitungDenda(TokoPancing toko)
            throws AlatTidakDitemukanException, DataTidakValidException {
        System.out.println("\n--- HITUNG DENDA KETERLAMBATAN ---");
        String kode = bacaString("Kode alat: ");
        Alatpancing alat = toko.cariByKode(kode);

        int hariTerlambat = bacaInt("Terlambat berapa hari: ");
        if (hariTerlambat < 0) {
            throw new DataTidakValidException("Jumlah hari terlambat tidak boleh negatif!");
        }

        double denda = alat.hitungDendaKeterlambatan(hariTerlambat);
        System.out.println("Alat         : " + alat.getNama() + " (" + alat.getJenis() + ")");
        System.out.println("Terlambat    : " + hariTerlambat + " hari");
        System.out.printf("Total denda  : Rp%.0f%n", denda);
    }

    public static void main(String[] args) {
        input.useLocale(Locale.US);

        TokoPancing toko = new TokoPancing("Mancing Mania");
        try {
            if (!toko.muatDataDariFile()) {
                toko.isiDataAwal();
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Gagal memuat data: " + e.getMessage());
            try {
                System.out.println("File lama dicadangkan ke " + toko.cadangkanFileData());
                toko.isiDataAwal();
            } catch (IOException gagal) {
                System.out.println("Tidak bisa mencadangkan file, program dihentikan.");
                return;
            }
        }
        System.out.println(toko.getInfoTokoTeks());

        int pilihan = 0;

        do {
            System.out.println("\n=====================================");
            System.out.println("   SISTEM PENYEWAAN ALAT PANCING");
            System.out.println("=====================================");
            System.out.println("1. Tambah Data Alat");
            System.out.println("2. Tampilkan Seluruh Data Alat");
            System.out.println("3. Cari Alat");
            System.out.println("4. Kelola Anggota");
            System.out.println("5. Transaksi Sewa (Anggota + Alat)");
            System.out.println("6. Aksi Khusus (Sewa Fisik / Beri Rating)");
            System.out.println("7. Hitung Denda Keterlambatan");
            System.out.println("8. Info Toko dan Gudang");
            System.out.println("9. Simpan Data ke File (Serialization)");
            System.out.println("10. Muat Data dari File (Deserialization)");
            System.out.println("11. Lihat Log Transaksi (.txt)");
            System.out.println("12. Simpan dan Keluar");
            System.out.println("13. Kembalikan Alat");
            System.out.println("-------------------------------------");

            try {
                pilihan = bacaInt("Pilih menu: ");

                switch (pilihan) {
                    case 1:
                        tambahData(toko);
                        break;
                    case 2:
                        System.out.println();
                        tampilkanAlat(toko.getDaftarAlat());
                        break;
                    case 3:
                        cariAlat(toko);
                        break;
                    case 4:
                        kelolaAnggota(toko);
                        break;
                    case 5:
                        transaksiSewa(toko);
                        break;
                    case 6:
                        aksiKhusus(toko);
                        break;
                    case 7:
                        hitungDenda(toko);
                        break;
                    case 8:
                        System.out.println();
                        System.out.println(toko.getInfoTokoTeks());
                        break;
                    case 9:
                        toko.simpanDataKeFile();
                        break;
                    case 10:
                        try {
                            toko.muatDataDariFile();
                        } catch (ClassNotFoundException e) {
                            System.out.println("Gagal memuat: " + e.getMessage());
                        }
                        break;
                    case 11:
                        System.out.println();
                        System.out.println(toko.bacaLogTeks());
                        break;
                    case 12:
                        toko.simpanDataKeFile();
                        System.out.println("Terima kasih, sampai jumpa!");
                        break;
                    case 13:
                        kembalikan(toko);
                        break;
                    default:
                        System.out.println("Menu tidak valid, coba lagi!");
                }
            } catch (IOException e) {
                System.out.println("Gagal mengakses file: " + e.getMessage());
                pilihan = 0;
            } catch (InputMismatchException e) {
                System.out.println("Error: input harus berupa angka (desimal pakai titik)!");
                input.nextLine();
            } catch (DataTidakValidException e) {
                System.out.println("Data tidak valid: " + e.getMessage());
            } catch (AlatTidakDitemukanException e) {
                System.out.println("Data tidak ditemukan: " + e.getMessage());
            }
        } while (pilihan != 12);

        input.close();
    }
}