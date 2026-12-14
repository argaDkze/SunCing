package com.mycompany.sistempenyewaanalatpancing.test;

import com.mycompany.sistempenyewaanalatpancing.model.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/** Unit dan integration test lapisan model, tanpa GUI. Jalankan dengan opsi VM -ea. */
public class ModelTest {

    private interface Uji {
        void jalankan() throws Exception;
    }

    private static int gagal = 0;

    public static void main(String[] args) throws IOException {
        if (!ModelTest.class.desiredAssertionStatus()) {
            throw new IllegalStateException("Jalankan dengan opsi -ea");
        }
        Path folder = Files.createTempDirectory("uji-pancing");
        TokoPancing toko = new TokoPancing("Uji", folder);
        toko.isiDataAwal();

        uji("TC-01 Positive: sewa mengurangi stok", () -> {
            Alatpancing alat = toko.cariByKode("JR01");
            toko.prosesSewa(toko.getAnggota("AG01"), alat, 2, LocalDate.now(), true);
            assert alat.getStok() == 4;
        });
        uji("TC-02 Negative: harga NaN ditolak", () -> {
            try {
                toko.cariByKode("JR01").setHargaPerHari(Double.NaN);
                assert false : "NaN diterima";
            } catch (DataTidakValidException diharapkan) {
            }
        });
        uji("TC-03 Negative: ID anggota duplikat ditolak", () -> {
            try {
                toko.tambahAnggota(new Anggota("AG01", "Lain", "081234567899"));
                assert false : "duplikat diterima";
            } catch (DataTidakValidException diharapkan) {
            }
        });
        uji("TC-04 Enkapsulasi: daftar tidak bisa diubah dari luar", () -> {
            try {
                toko.getDaftarAlat().clear();
                assert false : "daftar bisa diubah";
            } catch (UnsupportedOperationException diharapkan) {
            }
        });
        uji("TC-05 Integrasi: data dan nomor transaksi bertahan", () -> {
            TokoPancing lagi = new TokoPancing("Uji", folder);
            assert lagi.muatDataDariFile();
            assert lagi.getTransaksiAktif().size() == 1;
            TransaksiSewa baru = lagi.prosesSewa(lagi.getAnggota("AG02"), lagi.cariByKode("JR02"),
                    1, LocalDate.now(), true);
            assert baru.getKodeTransaksi().equals("TRX-002");
        });
        uji("TC-06 Positive: kembali terlambat kena denda, stok pulih", () -> {
            TokoPancing lagi = new TokoPancing("Uji", folder);
            lagi.muatDataDariFile();
            TransaksiSewa trx = lagi.getTransaksiAktif().get(0);
            double denda = lagi.kembalikanAlat(trx, LocalDate.now().plusDays(3));
            assert denda == 12500 : denda;
            assert trx.getAlat() == lagi.cariByKode("JR01") && trx.getAlat().getStok() == 5;
        });
        uji("TC-07 Negative: file rusak dicadangkan, tidak tertimpa", () -> {
            Files.writeString(folder.resolve(TokoPancing.FILE_DATA), "rusak");
            TokoPancing lagi = new TokoPancing("Uji", folder);
            try {
                lagi.muatDataDariFile();
                assert false : "file rusak dimuat";
            } catch (IOException diharapkan) {
                assert Files.readString(lagi.cadangkanFileData()).equals("rusak");
            }
        });
        System.out.println(gagal == 0 ? "Semua test PASS" : gagal + " test FAIL");
        System.exit(gagal == 0 ? 0 : 1);
    }

    private static void uji(String nama, Uji isi) {
        try {
            isi.jalankan();
            System.out.println("[PASS] " + nama);
        } catch (Throwable e) {
            gagal++;
            System.out.println("[FAIL] " + nama + ": " + e);
        }
    }
}
