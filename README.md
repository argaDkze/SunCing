# Sistem Penyewaan Alat Pancing (Mancing Mania) — JavaFX MVC

Aplikasi desktop untuk mengelola alat pancing, anggota, penyewaan, pengembalian, dan denda.
Data disimpan dengan File I/O (`data_toko.dat`, `log_transaksi.txt`).

## Arsitektur paket
- `com.mycompany.sistempenyewaanalatpancing`: `Launcher`, `AplikasiPancing` (bootstrapper GUI), `Main` (versi konsol)
- `.model`: entitas, aturan bisnis, persistensi (`TokoPancing`), tanpa import JavaFX
- `.view`: `DialogHelper`; tampilan FXML dan CSS ada di `src/main/resources/fxml`
- `.controller`: `LoginController`, `DashboardController`, `ValidasiForm`
- `src/test/java/.../test`: `ModelTest`

## Prasyarat
JDK 21 atau lebih baru, JavaFX 21 (diunduh Maven), Apache Maven atau NetBeans.

## Menjalankan
    mvn clean javafx:run

Login petugas: `admin` / `admin123`.

## Pengujian model
    mvn clean test-compile
    java -ea -cp "target/classes:target/test-classes" com.mycompany.sistempenyewaanalatpancing.test.ModelTest

Di Windows, ganti `:` pada classpath dengan `;`.

## Catatan data lama
`data_toko.dat` versi sebelumnya tidak bisa dibaca karena paket kelas berubah. File itu otomatis
diganti namanya menjadi `data_toko.dat.rusak-<waktu>` dan aplikasi mulai dengan data awal.
