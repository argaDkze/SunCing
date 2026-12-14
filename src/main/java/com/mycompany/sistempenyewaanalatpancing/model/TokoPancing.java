package com.mycompany.sistempenyewaanalatpancing.model;

/**
 *
 * @author Hype AMD
 */
import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Predicate;

/** Model utama: koleksi data, aturan bisnis, dan penyimpanan file. */
public class TokoPancing {

    public static final String FILE_DATA = "data_toko.dat";
    public static final String FILE_LOG = "log_transaksi.txt";
    public static final int MAKS_HARI_SEWA = 30;
    private static final int KAPASITAS_GUDANG = 8;

    private String namaToko;
    private GudangAlat gudang;
    private ArrayList<Alatpancing> daftarAlat;
    private HashMap<String, Anggota> dataAnggota;
    private ArrayList<TransaksiSewa> daftarTransaksi = new ArrayList<>();
    private int nomorTransaksi = 0;
    private final Path folderData;

    public TokoPancing(String namaToko) {
        this(namaToko, Path.of(""));
    }

    /**
     * @param namaToko   nama toko
     * @param folderData folder file data dan log (memudahkan pengujian)
     */
    public TokoPancing(String namaToko, Path folderData) {
        this.folderData = folderData;
        this.namaToko = namaToko;
        this.gudang = new GudangAlat("Gudang Utama", KAPASITAS_GUDANG);
        this.daftarAlat = new ArrayList<>();
        this.dataAnggota = new HashMap<>();
    }

    /**
     * @param alat alat baru
     * @throws DataTidakValidException jika gudang penuh
     */
    public void tambahAlat(Alatpancing alat) throws DataTidakValidException {
        if (!gudang.masihMuat(daftarAlat.size())) {
            throw new DataTidakValidException("Gudang penuh! Kapasitas maksimal " + gudang.getKapasitas() + " jenis alat.");
        }
        daftarAlat.add(alat);
    }

    /**
     * @param alat alat yang dihapus
     * @throws AlatTidakDitemukanException jika tidak ada di daftar
     * @throws DataTidakValidException jika masih disewa
     */
    public void hapusAlat(Alatpancing alat) throws AlatTidakDitemukanException, DataTidakValidException {
        if (alat != null && sedangDisewa(t -> t.getAlat() == alat)) {
            throw new DataTidakValidException("Alat masih disewa, kembalikan dulu sebelum dihapus!");
        }
        if (alat == null || !daftarAlat.remove(alat)) {
            throw new AlatTidakDitemukanException("Alat yang akan dihapus tidak ditemukan!");
        }
    }

    public void hapusAnggota(String id) throws DataTidakValidException {
        if (id != null && sedangDisewa(x -> x.getPenyewa().getId().equalsIgnoreCase(id.trim()))) {
            throw new DataTidakValidException("Anggota masih menyewa alat, tidak bisa dihapus!");
        }
        if (id == null || dataAnggota.remove(id.trim().toUpperCase()) == null) {
            throw new DataTidakValidException("Anggota dengan ID tersebut tidak ditemukan!");
        }
    }

    public boolean emailSudahDipakai(String email) {
        for (Anggota a : dataAnggota.values()) {
            if (a.getEmail().equalsIgnoreCase(email.trim())) {
                return true;
            }
        }
        return false;
    }

    public boolean kodeSudahAda(String kode) {
        for (int i = 0; i < daftarAlat.size(); i++) {
            if (daftarAlat.get(i).getKode().equalsIgnoreCase(kode.trim())) {
                return true;
            }
        }
        return false;
    }

    public Alatpancing cariByKode(String kode) throws AlatTidakDitemukanException {
        for (int i = 0; i < daftarAlat.size(); i++) {
            if (daftarAlat.get(i).getKode().equalsIgnoreCase(kode.trim())) {
                return daftarAlat.get(i);
            }
        }
        throw new AlatTidakDitemukanException("Alat dengan kode \"" + kode.trim() + "\" tidak ditemukan!");
    }

    public ArrayList<Alatpancing> cariAlat(String kataKunci)
            throws AlatTidakDitemukanException, DataTidakValidException {
        if (kataKunci == null || kataKunci.trim().equals("")) {
            throw new DataTidakValidException("Kata kunci pencarian tidak boleh kosong!");
        }

        String kunci = kataKunci.trim().toLowerCase();
        ArrayList<Alatpancing> hasil = new ArrayList<>();

        for (int i = 0; i < daftarAlat.size(); i++) {
            Alatpancing alat = daftarAlat.get(i);
            boolean cocokKode = alat.getKode().toLowerCase().contains(kunci);
            boolean cocokNama = alat.getNama().toLowerCase().contains(kunci);
            boolean cocokJenis = alat.getJenis().toLowerCase().contains(kunci);
            if (cocokKode || cocokNama || cocokJenis) {
                hasil.add(alat);
            }
        }

        if (hasil.isEmpty()) {
            throw new AlatTidakDitemukanException("Tidak ada alat dengan kata kunci \"" + kataKunci.trim() + "\"!");
        }
        return hasil;
    }

    /**
     * @param anggota anggota baru
     * @throws DataTidakValidException jika ID sudah terdaftar
     */
    public void tambahAnggota(Anggota anggota) throws DataTidakValidException {
        if (dataAnggota.containsKey(anggota.getId())) {
            throw new DataTidakValidException("ID anggota " + anggota.getId() + " sudah terdaftar!");
        }
        dataAnggota.put(anggota.getId(), anggota);
    }

    public boolean anggotaAda(String id) {
        return dataAnggota.containsKey(id.trim().toUpperCase());
    }

    public Anggota getAnggota(String id) {
        return dataAnggota.get(id.trim().toUpperCase());
    }

    // ===================== Method helper untuk GUI JavaFX =====================

    public String getNamaToko() {
        return namaToko;
    }

    public List<Anggota> getDaftarAnggota() {
        ArrayList<Anggota> hasil = new ArrayList<>(dataAnggota.values());
        hasil.sort(Comparator.comparing(Anggota::getId));
        return Collections.unmodifiableList(hasil);
    }

    // Pencarian "live" untuk GUI: tidak melempar exception, kata kunci kosong = semua alat
    public ArrayList<Alatpancing> filterAlat(String kataKunci, String jenis) {
        String kunci = (kataKunci == null) ? "" : kataKunci.trim().toLowerCase();
        boolean semuaJenis = (jenis == null || jenis.equals("Semua"));
        ArrayList<Alatpancing> hasil = new ArrayList<>();
        for (Alatpancing alat : daftarAlat) {
            boolean cocokJenis = semuaJenis || alat.getJenis().equalsIgnoreCase(jenis);
            boolean cocokKunci = kunci.isEmpty()
                    || alat.getKode().toLowerCase().contains(kunci)
                    || alat.getNama().toLowerCase().contains(kunci)
                    || alat.getJenis().toLowerCase().contains(kunci);
            if (cocokJenis && cocokKunci) {
                hasil.add(alat);
            }
        }
        return hasil;
    }

    // ===================== Akses data (read-only) =====================

    public int getJumlahAlat() {
        return daftarAlat.size();
    }

    /** @return daftar alat yang tidak bisa diubah dari luar model */
    public List<Alatpancing> getDaftarAlat() {
        return Collections.unmodifiableList(daftarAlat);
    }

    public List<TransaksiSewa> getTransaksiAktif() {
        return daftarTransaksi.stream().filter(TransaksiSewa::isAktif).toList();
    }

    private boolean sedangDisewa(Predicate<TransaksiSewa> syarat) {
        return daftarTransaksi.stream().filter(TransaksiSewa::isAktif).anyMatch(syarat);
    }

    // ===================== Aturan bisnis =====================

    /**
     * Menyewakan alat, menyimpan data, lalu mencatat log.
     *
     * @param penyewa anggota terdaftar
     * @param alat    alat yang disewa
     * @param hari    lama sewa, 1 sampai {@value #MAKS_HARI_SEWA}
     * @param tanggal tanggal sewa (hari ini sampai 30 hari ke depan)
     * @param diskon  true jika diskon anggota dipakai
     * @return transaksi baru
     * @throws DataTidakValidException jika melanggar aturan sewa
     * @throws IOException jika data gagal disimpan (transaksi dibatalkan)
     */
    public TransaksiSewa prosesSewa(Anggota penyewa, Alatpancing alat, int hari, LocalDate tanggal, boolean diskon)
            throws DataTidakValidException, IOException {
        validasiSewa(penyewa, alat, hari, tanggal);
        double biaya = diskon ? alat.hitungBiayaSewa(hari, true) : alat.hitungBiayaSewa(hari);
        alat.kurangiStok();
        TransaksiSewa trx = new TransaksiSewa(++nomorTransaksi, penyewa, alat, tanggal, hari, biaya);
        daftarTransaksi.add(trx);
        try {
            simpanDataKeFile();
        } catch (IOException e) {
            daftarTransaksi.remove(trx);
            nomorTransaksi--;
            alat.kembalikanStok();
            throw e;
        }
        catatLog(String.format("%s | SEWA | %s | %s | %s | %d hari | Rp%.0f", trx.getKodeTransaksi(),
                penyewa.getNama(), alat.getNama(), tanggal, hari, biaya));
        return trx;
    }

    private void validasiSewa(Anggota penyewa, Alatpancing alat, int hari, LocalDate tanggal)
            throws DataTidakValidException {
        if (penyewa == null || alat == null) {
            throw new DataTidakValidException("Anggota dan alat harus dipilih!");
        }
        if (hari < 1 || hari > MAKS_HARI_SEWA) {
            throw new DataTidakValidException("Lama sewa harus 1 - " + MAKS_HARI_SEWA + " hari!");
        }
        if (tanggal == null || tanggal.isBefore(LocalDate.now())
                || tanggal.isAfter(LocalDate.now().plusDays(MAKS_HARI_SEWA))) {
            throw new DataTidakValidException("Tanggal sewa harus antara hari ini dan 30 hari ke depan!");
        }
        if (!alat.isTersedia()) {
            throw new DataTidakValidException(alat.getNama() + " sedang dinonaktifkan!");
        }
        if (alat.getStok() <= 0) {
            throw new DataTidakValidException("Stok " + alat.getNama() + " habis!");
        }
    }

    /**
     * Mengembalikan alat: stok bertambah dan denda dihitung.
     *
     * @param trx     transaksi yang masih aktif
     * @param tanggal tanggal pengembalian
     * @return denda keterlambatan dalam rupiah
     * @throws DataTidakValidException jika transaksi atau tanggal tidak valid
     * @throws IOException jika data gagal disimpan (pengembalian dibatalkan)
     */
    public double kembalikanAlat(TransaksiSewa trx, LocalDate tanggal) throws DataTidakValidException, IOException {
        if (trx == null || !daftarTransaksi.contains(trx)) {
            throw new DataTidakValidException("Pilih transaksi yang masih aktif!");
        }
        trx.selesaikan(tanggal);
        trx.getAlat().kembalikanStok();
        try {
            simpanDataKeFile();
        } catch (IOException e) {
            trx.getAlat().kurangiStok();
            trx.batalkanPengembalian();
            throw e;
        }
        catatLog(String.format("%s | KEMBALI | %s | denda Rp%.0f", trx.getKodeTransaksi(), tanggal, trx.getDenda()));
        return trx.getDenda();
    }

    /** Mengisi data contoh saat file data belum ada. */
    public void isiDataAwal() {
        try {
            tambahAlat(new Joran("JR01", "Daiwa Crossfire", 25000, 5, 240, "Carbon"));
            tambahAlat(new Joran("JR02", "Shimano FX", 30000, 3, 270, "Fiberglass"));
            tambahAlat(new Reel("RL01", "Shimano Sienna 2500", 20000, 4, "Spinning", 5.2));
            tambahAlat(new Aksesoris("AK01", "Paket Tackle Box", 10000, 10, "Tackle Box", 25));
            tambahAlat(new Umpan("UM01", "Umpan Jangkrik Premium", 8000, 20, "Jangkrik", 150));
            tambahAnggota(new Anggota("AG01", "Budi Santoso", "081234567890"));
            tambahAnggota(new Anggota("AG02", "Siti Aminah", "081345678901"));
            tambahAnggota(new Anggota("AG03", "Rizki Pratama", "082156789012"));
        } catch (DataTidakValidException e) {
            throw new IllegalStateException("Data awal tidak valid", e);
        }
    }

    // ===================== Persistensi =====================

    /** @throws IOException jika file data gagal ditulis */
    public void simpanDataKeFile() throws IOException {
        Path sementara = folderData.resolve(FILE_DATA + ".tmp");
        try (ObjectOutputStream keluar = new ObjectOutputStream(Files.newOutputStream(sementara))) {
            keluar.writeObject(daftarAlat);
            keluar.writeObject(dataAnggota);
            keluar.writeInt(nomorTransaksi);
            keluar.writeObject(daftarTransaksi);
        }
        // file lama baru diganti setelah file baru selesai ditulis
        Files.move(sementara, folderData.resolve(FILE_DATA), StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * @return false jika file belum ada
     * @throws IOException jika file rusak atau tidak bisa dibaca
     * @throws ClassNotFoundException jika file berasal dari struktur kelas lama
     */
    @SuppressWarnings("unchecked")
    public boolean muatDataDariFile() throws IOException, ClassNotFoundException {
        Path file = folderData.resolve(FILE_DATA);
        if (!Files.exists(file)) {
            return false;
        }
        try (ObjectInputStream masuk = new ObjectInputStream(Files.newInputStream(file))) {
            ArrayList<Alatpancing> alat = (ArrayList<Alatpancing>) masuk.readObject();
            HashMap<String, Anggota> anggota = (HashMap<String, Anggota>) masuk.readObject();
            int nomor = masuk.readInt();
            daftarTransaksi = (ArrayList<TransaksiSewa>) masuk.readObject();
            daftarAlat = alat;
            dataAnggota = anggota;
            nomorTransaksi = nomor;
        }
        return true;
    }

    /**
     * Memindahkan file data yang gagal dibaca agar tidak tertimpa.
     *
     * @return lokasi file cadangan
     * @throws IOException jika file tidak bisa dipindahkan
     */
    public Path cadangkanFileData() throws IOException {
        Path cadangan = folderData.resolve(FILE_DATA + ".rusak-" + System.currentTimeMillis());
        return Files.move(folderData.resolve(FILE_DATA), cadangan);
    }

    // Data sudah tersimpan saat log ditulis, jadi gagal log tidak membatalkan transaksi
    private void catatLog(String isi) {
        String waktu = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        try {
            Files.writeString(folderData.resolve(FILE_LOG), "[" + waktu + "] " + isi + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Gagal menulis log: " + e.getMessage());
        }
    }

    public String bacaLogTeks() throws IOException {
        Path log = folderData.resolve(FILE_LOG);
        return Files.exists(log) ? Files.readString(log) : "Belum ada transaksi sewa.";
    }

    public String getInfoTokoTeks() {
        return "Toko            : " + namaToko + "\n"
                + "Gudang          : " + gudang.getNama() + "\n"
                + "Kapasitas       : " + gudang.getKapasitas() + " jenis alat\n"
                + "Terisi          : " + daftarAlat.size() + " jenis alat\n"
                + "Anggota         : " + dataAnggota.size() + " orang\n"
                + "Total transaksi : " + nomorTransaksi + "\n"
                + "Sedang disewa   : " + getTransaksiAktif().size();
    }
}
