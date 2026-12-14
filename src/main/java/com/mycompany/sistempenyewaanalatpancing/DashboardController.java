package com.mycompany.sistempenyewaanalatpancing;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioButton;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;

public class DashboardController {

    private static final String STYLE_ERROR = "-fx-border-color: #c0392b; -fx-border-width: 1.5;";
    private static final String POLA_KODE = "^[A-Za-z]{2}\\d{2,3}$";
    private static final String POLA_HP = "^(\\+62|62|0)8\\d{8,11}$";
    private static final String POLA_NAMA = "^[\\p{L} .'-]+$";
    private static final int MAKS_HARI_SEWA = 30;

    private TokoPancing toko;
    private Runnable aksiLogout;
    private ContextMenu menuKonteks;

    // ===================== Komponen umum =====================
    @FXML private BorderPane rootPane;
    @FXML private Label lblUser;
    @FXML private Label lblStatus;
    @FXML private TabPane tabPane;
    @FXML private Tab tabAlat;
    @FXML private Tab tabTambah;
    @FXML private Tab tabAnggota;
    @FXML private Tab tabSewa;
    @FXML private Tab tabDenda;
    @FXML private Tab tabInfo;

    // ===================== Tab Daftar Alat =====================
    @FXML private TextField tfCari;
    @FXML private ComboBox<String> cbFilterJenis;
    @FXML private ListView<Alatpancing> lvAlat;
    @FXML private TextArea taDetail;
    @FXML private ComboBox<Integer> cbRating;

    // ===================== Tab Tambah Alat =====================
    @FXML private ToggleGroup tgJenis;
    @FXML private TextField tfKode;
    @FXML private Label lblErrKode;
    @FXML private TextField tfNama;
    @FXML private Label lblErrNama;
    @FXML private TextField tfHarga;
    @FXML private Label lblErrHarga;
    @FXML private TextField tfStok;
    @FXML private Label lblErrStok;
    @FXML private Label lblKhusus1;
    @FXML private TextField tfKhusus1;
    @FXML private Label lblErrKhusus1;
    @FXML private Label lblKhusus2;
    @FXML private TextField tfKhusus2;
    @FXML private Label lblErrKhusus2;
    @FXML private ComboBox<String> cbKondisi;
    @FXML private Label lblErrKondisi;
    @FXML private DatePicker dpTanggalMasuk;
    @FXML private Label lblErrTanggalMasuk;
    @FXML private TextArea taCatatan;
    @FXML private Label lblErrCatatan;
    @FXML private Label lblHitungCatatan;
    @FXML private CheckBox chkTersedia;

    // ===================== Tab Anggota =====================
    @FXML private TextField tfIdAnggota;
    @FXML private Label lblErrIdAnggota;
    @FXML private TextField tfNamaAnggota;
    @FXML private Label lblErrNamaAnggota;
    @FXML private TextField tfHpAnggota;
    @FXML private Label lblErrHpAnggota;
    @FXML private TextField tfEmailAnggota;
    @FXML private Label lblErrEmailAnggota;
    @FXML private ListView<Anggota> lvAnggota;
    @FXML private Label lblDetailAnggota;

    // ===================== Tab Transaksi Sewa =====================
    @FXML private ComboBox<Anggota> cbAnggotaSewa;
    @FXML private Label lblErrAnggotaSewa;
    @FXML private ComboBox<Alatpancing> cbAlatSewa;
    @FXML private Label lblErrAlatSewa;
    @FXML private DatePicker dpTanggalSewa;
    @FXML private Label lblErrTanggalSewa;
    @FXML private TextField tfHariSewa;
    @FXML private Label lblErrHariSewa;
    @FXML private CheckBox chkDiskonAnggota;
    @FXML private Label lblEstimasi;
    @FXML private TextArea taStruk;

    // ===================== Tab Denda =====================
    @FXML private ComboBox<Alatpancing> cbAlatDenda;
    @FXML private Label lblErrAlatDenda;
    @FXML private TextField tfHariDenda;
    @FXML private Label lblErrHariDenda;
    @FXML private Label lblHasilDenda;

    // ===================== Tab Info & Log =====================
    @FXML private TextArea taInfo;


    @FXML
    public void initialize() {
        cbFilterJenis.getItems().addAll("Semua", "Joran", "Reel", "Aksesoris", "Umpan");
        cbFilterJenis.setValue("Semua"); // memicu onAction -> handleFilter(), sudah aman terhadap toko == null

        for (int i = Dapatdinilai.RATING_MIN; i <= Dapatdinilai.RATING_MAX; i++) {
            cbRating.getItems().add(i);
        }
        cbRating.setValue(Dapatdinilai.RATING_MAX);

        cbKondisi.getItems().addAll("Baru", "Baik", "Bekas");
        dpTanggalMasuk.setValue(LocalDate.now());
        dpTanggalSewa.setValue(LocalDate.now());
        aturLabelKhusus("Joran");

        lvAlat.getSelectionModel().selectedItemProperty().addListener(
                (obs, lama, baru) -> taDetail.setText(baru == null ? "" : baru.getInfoTeks()));
        lvAnggota.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) ->
                lblDetailAnggota.setText(baru == null
                        ? "Pilih anggota untuk melihat detailnya."
                        : "ID: " + baru.getId() + "  |  Nama: " + baru.getNama()
                        + "\nNo HP: " + baru.getNoHp() + "  |  Email: " + baru.getEmail()));
        tabPane.getSelectionModel().selectedItemProperty().addListener(
                (obs, lama, baru) -> muatUlangTab(baru));
    }

    /** Menerima data model dari AplikasiPancing setelah FXML selesai dimuat. */
    public void inisialisasi(TokoPancing toko, String petugas, Runnable aksiLogout) {
        this.toko = toko;
        this.aksiLogout = aksiLogout;
        lblUser.setText("Petugas: " + petugas);
        segarkanDaftarAlat();
        segarkanDaftarAnggota();
        setStatus("Selamat datang, " + petugas + ".");
    }

    private void muatUlangTab(Tab tab) {
        if (toko == null || tab == null) {
            return;
        }
        if (tab == tabAlat) {
            segarkanDaftarAlat();
        } else if (tab == tabTambah) {
            setStatus("Isi form untuk menambah alat baru.");
        } else if (tab == tabAnggota) {
            segarkanDaftarAnggota();
        } else if (tab == tabSewa) {
            segarkanComboAnggota(cbAnggotaSewa);
            segarkanComboAlat(cbAlatSewa);
            perbaruiEstimasi();
            setStatus("Pilih anggota, alat, tanggal, dan lama sewa.");
        } else if (tab == tabDenda) {
            segarkanComboAlat(cbAlatDenda);
            lblHasilDenda.setText("");
            setStatus("Pilih alat dan jumlah hari keterlambatan.");
        } else if (tab == tabInfo) {
            segarkanInfo();
        }
    }

    @FXML
    private void handleShortcut(KeyEvent event) {
        if (event.isControlDown() && event.getCode() == KeyCode.S) {
            handleSimpanData();
            event.consume();
        }
    }

    @FXML
    private void handleSimpanData() {
        if (toko == null) {
            return;
        }
        if (toko.simpanDataKeFile()) {
            setStatus("Data berhasil disimpan ke " + TokoPancing.FILE_DATA + ".");
            DialogHelper.info("Data Tersimpan", "Data toko berhasil disimpan ke " + TokoPancing.FILE_DATA + ".");
        } else {
            DialogHelper.galat("Gagal Menyimpan", "Data tidak dapat ditulis ke " + TokoPancing.FILE_DATA
                    + ".\nPeriksa izin folder aplikasi.");
        }
    }

    @FXML
    private void handleLogout() {
        if (!DialogHelper.konfirmasi("Konfirmasi Logout", "Keluar dari sesi petugas?",
                "Data akan disimpan otomatis sebelum logout.")) {
            setStatus("Logout dibatalkan.");
            return;
        }
        if (!toko.simpanDataKeFile()) {
            DialogHelper.galat("Gagal Menyimpan", "Data tidak dapat disimpan, logout dibatalkan.");
            return;
        }
        aksiLogout.run();
    }

    // =========================================================================
    //  TAB 1 : DAFTAR ALAT
    // =========================================================================
    private void segarkanDaftarAlat() {
        if (toko == null) {
            return;
        }
        ArrayList<Alatpancing> hasil = toko.filterAlat(tfCari.getText(), cbFilterJenis.getValue());
        Alatpancing terpilih = lvAlat.getSelectionModel().getSelectedItem();
        lvAlat.getItems().setAll(hasil);
        if (terpilih != null && hasil.contains(terpilih)) {
            lvAlat.getSelectionModel().select(terpilih);
        }
        lvAlat.refresh();
        setStatus("Menampilkan " + hasil.size() + " dari " + toko.getJumlahAlat() + " alat.");
    }

    /** KeyEvent (live search): daftar disaring setiap tombol dilepas. */
    @FXML
    private void handleCariKetik(KeyEvent event) {
        segarkanDaftarAlat();
    }

    /** KeyEvent: event.getCode() == ESCAPE mengosongkan kolom pencarian. */
    @FXML
    private void handleCariTekan(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            tfCari.clear();
            segarkanDaftarAlat();
        }
    }

    @FXML
    private void handleFilter(ActionEvent event) {
        segarkanDaftarAlat();
    }

    @FXML
    private void handleResetCari(ActionEvent event) {
        tfCari.clear();
        cbFilterJenis.setValue("Semua");
        segarkanDaftarAlat();
    }

    /** MouseEvent: getClickCount() untuk double-click, getButton() untuk klik kanan. */
    @FXML
    private void handleKlikAlat(MouseEvent event) {
        if (menuKonteks != null) {
            menuKonteks.hide();
        }
        Alatpancing alat = lvAlat.getSelectionModel().getSelectedItem();
        if (alat == null) {
            return;
        }
        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            tampilkanSimulasiBiaya(alat);
        } else if (event.getButton() == MouseButton.SECONDARY) {
            tampilkanMenuKonteks(event.getScreenX(), event.getScreenY());
        }
    }

    private void tampilkanMenuKonteks(double x, double y) {
        if (menuKonteks == null) {
            MenuItem ubahHarga = new MenuItem("Ubah harga sewa...");
            ubahHarga.setOnAction(e -> handleUbahHarga());
            MenuItem tambahStok = new MenuItem("Tambah stok...");
            tambahStok.setOnAction(e -> handleTambahStok());
            MenuItem hapus = new MenuItem("Hapus alat");
            hapus.setOnAction(e -> handleHapusAlat());
            menuKonteks = new ContextMenu(ubahHarga, tambahStok, new SeparatorMenuItem(), hapus);
        }
        menuKonteks.show(lvAlat, x, y);
    }

    private void tampilkanSimulasiBiaya(Alatpancing alat) {
        StringBuilder sb = new StringBuilder(alat.getInfoTeks());
        sb.append("\n\nSimulasi biaya sewa (umum | anggota diskon 10%):\n");
        for (int hari : new int[]{1, 3, 7}) {
            sb.append(String.format("  %d hari : Rp%,.0f  |  Rp%,.0f%n",
                    hari, alat.hitungBiayaSewa(hari), alat.hitungBiayaSewa(hari, true)));
        }
        DialogHelper.infoTeks("Detail Alat", alat.getNama(), sb.toString());
    }

    private Alatpancing alatTerpilihAtauPeringatan() {
        Alatpancing alat = lvAlat.getSelectionModel().getSelectedItem();
        if (alat == null) {
            DialogHelper.peringatan("Belum Memilih Alat", "Pilih alat dari daftar terlebih dahulu.");
        }
        return alat;
    }

    @FXML
    private void handleBeriRating() {
        Alatpancing alat = alatTerpilihAtauPeringatan();
        if (alat == null) {
            return;
        }
        if (!(alat instanceof Dapatdinilai)) {
            DialogHelper.peringatan("Tidak Bisa Dinilai", alat.getJenis() + " tidak bisa diberi rating.");
            return;
        }
        Integer nilai = cbRating.getValue();
        if (nilai == null) { // guard NullPointerException saat unboxing
            DialogHelper.peringatan("Rating Kosong", "Pilih nilai rating 1 sampai 5.");
            return;
        }
        try {
            ((Dapatdinilai) alat).beriRating(nilai);
            segarkanDaftarAlat();
            setStatus("Rating " + nilai + " tersimpan untuk " + alat.getNama() + ".");
        } catch (DataTidakValidException e) {
            DialogHelper.galat("Rating Tidak Valid", e.getMessage());
        }
    }

    /** TextInputDialog: Optional kosong jika pengguna membatalkan. */
    @FXML
    private void handleUbahHarga() {
        Alatpancing alat = alatTerpilihAtauPeringatan();
        if (alat == null) {
            return;
        }
        Optional<String> input = DialogHelper.inputTeks("Ubah Harga Sewa", "Alat: " + alat.getNama(),
                "Harga baru per hari (Rp):", String.format("%.0f", alat.getHargaPerHari()));
        if (!input.isPresent()) {
            setStatus("Perubahan harga dibatalkan.");
            return;
        }
        try {
            double harga = Double.parseDouble(input.get().trim());
            if (harga > 1_000_000) {
                throw new DataTidakValidException("Harga sewa maksimal Rp1.000.000 per hari!");
            }
            alat.setHargaPerHari(harga);
            segarkanDaftarAlat();
            setStatus("Harga " + alat.getNama() + " diperbarui.");
            DialogHelper.info("Harga Diperbarui", "Harga sewa " + alat.getNama() + " kini Rp"
                    + String.format("%,.0f", harga) + " per hari.");
        } catch (NumberFormatException e) {
            DialogHelper.galat("Input Tidak Valid", "Harga harus berupa angka (pakai titik untuk desimal).");
        } catch (DataTidakValidException e) {
            DialogHelper.galat("Data Tidak Valid", e.getMessage());
        }
    }

    /** ChoiceDialog<Integer>: pengguna memilih jumlah stok tambahan dari daftar. */
    @FXML
    private void handleTambahStok() {
        Alatpancing alat = alatTerpilihAtauPeringatan();
        if (alat == null) {
            return;
        }
        Optional<Integer> pilihan = DialogHelper.pilih("Tambah Stok", "Alat: " + alat.getNama()
                + " (stok saat ini " + alat.getStok() + ")",
                "Jumlah stok yang ditambahkan:", 5, Arrays.asList(1, 5, 10, 20));
        if (!pilihan.isPresent()) {
            setStatus("Penambahan stok dibatalkan.");
            return;
        }
        try {
            alat.tambahStok(pilihan.get());
            segarkanDaftarAlat();
            setStatus("Stok " + alat.getNama() + " bertambah " + pilihan.get() + ".");
        } catch (DataTidakValidException e) {
            DialogHelper.galat("Data Tidak Valid", e.getMessage());
        }
    }

    /** Alert CONFIRMATION (Optional<ButtonType> dibungkus DialogHelper.konfirmasi). */
    @FXML
    private void handleHapusAlat() {
        Alatpancing alat = alatTerpilihAtauPeringatan();
        if (alat == null) {
            return;
        }
        if (!DialogHelper.konfirmasi("Konfirmasi Penghapusan", "Hapus Data Alat",
                "Apakah Anda yakin ingin menghapus \"" + alat.getNama() + "\"?\nTindakan ini tidak dapat dibatalkan.")) {
            setStatus("Penghapusan dibatalkan.");
            return;
        }
        try {
            toko.hapusAlat(alat);
            segarkanDaftarAlat();
            setStatus("Alat " + alat.getNama() + " dihapus.");
            DialogHelper.info("Terhapus", "Data alat \"" + alat.getNama() + "\" telah dihapus.");
        } catch (AlatTidakDitemukanException e) {
            DialogHelper.galat("Gagal Menghapus", e.getMessage());
        }
    }

    // =========================================================================
    //  TAB 2 : TAMBAH ALAT
    // =========================================================================
    private String jenisTerpilih() {
        Toggle terpilih = tgJenis.getSelectedToggle();
        if (terpilih == null) { // guard NullPointerException
            return "Joran";
        }
        return ((RadioButton) terpilih).getText();
    }

    /** ActionEvent: event.getSource() memberi tahu RadioButton mana yang dipilih. */
    @FXML
    private void handlePilihJenis(ActionEvent event) {
        RadioButton sumber = (RadioButton) event.getSource();
        aturLabelKhusus(sumber.getText());
        tfKhusus1.clear();
        tfKhusus2.clear();
        bersihkanError(lblErrKhusus1, tfKhusus1);
        bersihkanError(lblErrKhusus2, tfKhusus2);
    }

    private void aturLabelKhusus(String jenis) {
        switch (jenis) {
            case "Joran":
                lblKhusus1.setText("Panjang (cm):");
                lblKhusus2.setText("Bahan:");
                tfKhusus1.setPromptText("100 - 1000");
                tfKhusus2.setPromptText("Contoh: Carbon");
                break;
            case "Reel":
                lblKhusus1.setText("Tipe reel:");
                lblKhusus2.setText("Gear ratio:");
                tfKhusus1.setPromptText("Contoh: Spinning");
                tfKhusus2.setPromptText("3 - 10, contoh: 5.2");
                break;
            case "Aksesoris":
                lblKhusus1.setText("Jenis aksesoris:");
                lblKhusus2.setText("Jumlah item:");
                tfKhusus1.setPromptText("Contoh: Tackle Box");
                tfKhusus2.setPromptText("1 - 100");
                break;
            default:
                lblKhusus1.setText("Jenis umpan:");
                lblKhusus2.setText("Berat (gram):");
                tfKhusus1.setPromptText("Contoh: Jangkrik");
                tfKhusus2.setPromptText("1 - 5000");
        }
    }

    @FXML
    private void handleHanyaAngka(KeyEvent event) {
        String karakter = event.getCharacter();
        if (karakter == null || karakter.isEmpty()) {
            return;
        }
        String id = (event.getSource() instanceof Node) ? ((Node) event.getSource()).getId() : "";
        char c = karakter.charAt(0);
        boolean angka = c >= '0' && c <= '9';
        boolean boleh = angka || Character.isISOControl(c)
                || (c == '.' && "tfHarga".equals(id))
                || (c == '+' && "tfHpAnggota".equals(id));
        if (!boleh) {
            event.consume();
        }
    }

    @FXML
    private void handleCatatanKetik(KeyEvent event) {
        int panjang = taCatatan.getText().length();
        lblHitungCatatan.setText(panjang + "/" + Alatpancing.MAKS_CATATAN);
        lblHitungCatatan.setStyle(panjang > Alatpancing.MAKS_CATATAN ? "-fx-text-fill: #c0392b;" : "");
    }

    /** ActionEvent: dua tombol memakai satu handler, dibedakan lewat getSource().getId(). */
    @FXML
    private void handleAksiFormAlat(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnSimpanAlat".equals(sumber.getId())) {
            simpanAlat();
        } else if ("btnBersihAlat".equals(sumber.getId())) {
            bersihkanFormAlat();
            setStatus("Form dibersihkan.");
        }
    }

    private void simpanAlat() {
        bersihkanErrorFormAlat();
        boolean valid = true;
        String jenis = jenisTerpilih();

        // --- Kode: keberadaan, format regex, keunikan ---
        String kode = tfKode.getText().trim();
        if (kode.isEmpty()) {
            tandaiError(tfKode, lblErrKode, "Kode wajib diisi.");
            valid = false;
        } else if (!kode.matches(POLA_KODE)) {
            tandaiError(tfKode, lblErrKode, "Format kode: 2 huruf + 2-3 angka (contoh: JR03).");
            valid = false;
        } else if (toko.kodeSudahAda(kode)) {
            tandaiError(tfKode, lblErrKode, "Kode " + kode.toUpperCase() + " sudah dipakai.");
            valid = false;
        }

        // --- Nama (panjang), harga (tipe + rentang), stok (tipe + rentang) ---
        String nama = bacaTeks(tfNama, lblErrNama, "Nama alat", 3, 40);
        Double harga = bacaDouble(tfHarga, lblErrHarga, "Harga sewa", 1, 1_000_000);
        Integer stok = bacaInt(tfStok, lblErrStok, "Stok", 0, 1000);
        valid &= (nama != null) & (harga != null) & (stok != null);

        // --- Kolom khusus tiap jenis alat ---
        Integer k1Int = null;
        Integer k2Int = null;
        Double k2Dec = null;
        String k1Teks = null;
        String k2Teks = null;
        switch (jenis) {
            case "Joran":
                k1Int = bacaInt(tfKhusus1, lblErrKhusus1, "Panjang joran", 100, 1000);
                k2Teks = bacaTeks(tfKhusus2, lblErrKhusus2, "Bahan joran", 3, 30);
                valid &= (k1Int != null) & (k2Teks != null);
                break;
            case "Reel":
                k1Teks = bacaTeks(tfKhusus1, lblErrKhusus1, "Tipe reel", 3, 30);
                k2Dec = bacaDouble(tfKhusus2, lblErrKhusus2, "Gear ratio", 3, 10);
                valid &= (k1Teks != null) & (k2Dec != null);
                break;
            case "Aksesoris":
                k1Teks = bacaTeks(tfKhusus1, lblErrKhusus1, "Jenis aksesoris", 3, 30);
                k2Int = bacaInt(tfKhusus2, lblErrKhusus2, "Jumlah item", 1, 100);
                valid &= (k1Teks != null) & (k2Int != null);
                break;
            default:
                k1Teks = bacaTeks(tfKhusus1, lblErrKhusus1, "Jenis umpan", 3, 30);
                k2Int = bacaInt(tfKhusus2, lblErrKhusus2, "Berat umpan", 1, 5000);
                valid &= (k1Teks != null) & (k2Int != null);
        }

        // --- ComboBox / DatePicker: getValue() bisa null ---
        if (cbKondisi.getValue() == null) {
            tandaiError(cbKondisi, lblErrKondisi, "Pilih kondisi alat.");
            valid = false;
        }
        LocalDate tanggal = dpTanggalMasuk.getValue();
        if (tanggal == null) {
            tandaiError(dpTanggalMasuk, lblErrTanggalMasuk, "Tanggal masuk wajib diisi.");
            valid = false;
        } else if (tanggal.isAfter(LocalDate.now())) {
            tandaiError(dpTanggalMasuk, lblErrTanggalMasuk, "Tanggal masuk tidak boleh di masa depan.");
            valid = false;
        }
        if (taCatatan.getText().trim().length() > Alatpancing.MAKS_CATATAN) {
            tandaiError(taCatatan, lblErrCatatan, "Catatan maksimal " + Alatpancing.MAKS_CATATAN + " karakter.");
            valid = false;
        }

        if (!valid) {
            setStatus("Penyimpanan gagal: periksa kembali isian form.");
            DialogHelper.peringatan("Validasi Gagal", "Beberapa isian belum benar.\nPerhatikan pesan merah di bawah kolom.");
            return;
        }

        // --- Pembuatan objek: model memvalidasi sekali lagi dan bisa melempar exception ---
        try {
            Alatpancing alat;
            switch (jenis) {
                case "Joran":
                    alat = new Joran(kode, nama, harga, stok, k1Int, k2Teks);
                    break;
                case "Reel":
                    alat = new Reel(kode, nama, harga, stok, k1Teks, k2Dec);
                    break;
                case "Aksesoris":
                    alat = new Aksesoris(kode, nama, harga, stok, k1Teks, k2Int);
                    break;
                default:
                    alat = new Umpan(kode, nama, harga, stok, k1Teks, k2Int);
            }
            alat.setKondisi(cbKondisi.getValue());
            alat.setTanggalMasuk(tanggal);
            alat.setCatatan(taCatatan.getText());
            alat.setTersedia(chkTersedia.isSelected());

            toko.tambahAlat(alat); // melempar exception jika gudang penuh
            bersihkanFormAlat();
            segarkanDaftarAlat();
            setStatus("Alat " + alat.getNama() + " berhasil ditambahkan.");
            DialogHelper.info("Berhasil", "Alat \"" + alat.getNama() + "\" berhasil ditambahkan!");
        } catch (DataTidakValidException e) {
            DialogHelper.galat("Data Tidak Valid", e.getMessage());
        } catch (Exception e) {
            DialogHelper.galatSistem(e);
        }
    }

    private void bersihkanFormAlat() {
        for (TextField f : new TextField[]{tfKode, tfNama, tfHarga, tfStok, tfKhusus1, tfKhusus2}) {
            f.clear();
        }
        cbKondisi.getSelectionModel().clearSelection();
        cbKondisi.setValue(null);
        dpTanggalMasuk.setValue(LocalDate.now());
        taCatatan.clear();
        lblHitungCatatan.setText("0/" + Alatpancing.MAKS_CATATAN);
        lblHitungCatatan.setStyle("");
        chkTersedia.setSelected(true);
        bersihkanErrorFormAlat();
    }

    private void bersihkanErrorFormAlat() {
        bersihkanError(lblErrKode, tfKode);
        bersihkanError(lblErrNama, tfNama);
        bersihkanError(lblErrHarga, tfHarga);
        bersihkanError(lblErrStok, tfStok);
        bersihkanError(lblErrKhusus1, tfKhusus1);
        bersihkanError(lblErrKhusus2, tfKhusus2);
        bersihkanError(lblErrKondisi, cbKondisi);
        bersihkanError(lblErrTanggalMasuk, dpTanggalMasuk);
        bersihkanError(lblErrCatatan, taCatatan);
    }

    // =========================================================================
    //  TAB 3 : ANGGOTA
    // =========================================================================
    private void segarkanDaftarAnggota() {
        if (toko == null) {
            return;
        }
        Anggota terpilih = lvAnggota.getSelectionModel().getSelectedItem();
        lvAnggota.getItems().setAll(toko.getDaftarAnggota());
        if (terpilih != null && lvAnggota.getItems().contains(terpilih)) {
            lvAnggota.getSelectionModel().select(terpilih);
        }
        setStatus("Menampilkan " + lvAnggota.getItems().size() + " anggota.");
    }

    /** KeyEvent: Enter pada kolom terakhir form memicu penyimpanan. */
    @FXML
    private void handleEnterAnggota(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            handleTambahAnggota();
        }
    }

    @FXML
    private void handleTambahAnggota() {
        bersihkanError(lblErrIdAnggota, tfIdAnggota);
        bersihkanError(lblErrNamaAnggota, tfNamaAnggota);
        bersihkanError(lblErrHpAnggota, tfHpAnggota);
        bersihkanError(lblErrEmailAnggota, tfEmailAnggota);
        boolean valid = true;

        // ID: keberadaan, format regex, keunikan
        String id = tfIdAnggota.getText().trim();
        if (id.isEmpty()) {
            tandaiError(tfIdAnggota, lblErrIdAnggota, "ID wajib diisi.");
            valid = false;
        } else if (!id.matches(POLA_KODE)) {
            tandaiError(tfIdAnggota, lblErrIdAnggota, "Format ID: 2 huruf + 2-3 angka (contoh: AG04).");
            valid = false;
        } else if (toko.anggotaAda(id)) {
            tandaiError(tfIdAnggota, lblErrIdAnggota, "ID " + id.toUpperCase() + " sudah terdaftar.");
            valid = false;
        }

        // Nama: panjang + format huruf
        String nama = bacaTeks(tfNamaAnggota, lblErrNamaAnggota, "Nama", 3, 40);
        if (nama == null) {
            valid = false;
        } else if (!nama.matches(POLA_NAMA)) {
            tandaiError(tfNamaAnggota, lblErrNamaAnggota, "Nama hanya boleh berisi huruf dan spasi.");
            valid = false;
        }

        // No HP: format regex nomor seluler Indonesia
        String hp = tfHpAnggota.getText().trim();
        if (hp.isEmpty()) {
            tandaiError(tfHpAnggota, lblErrHpAnggota, "No HP wajib diisi.");
            valid = false;
        } else if (!hp.matches(POLA_HP)) {
            tandaiError(tfHpAnggota, lblErrHpAnggota, "Format No HP tidak valid (contoh: 081234567890).");
            valid = false;
        }

        // Email: format regex + keunikan
        String email = tfEmailAnggota.getText().trim();
        if (email.isEmpty()) {
            tandaiError(tfEmailAnggota, lblErrEmailAnggota, "Email wajib diisi.");
            valid = false;
        } else if (!email.matches(Anggota.POLA_EMAIL)) {
            tandaiError(tfEmailAnggota, lblErrEmailAnggota, "Format email tidak valid.");
            valid = false;
        } else if (toko.emailSudahDipakai(email)) {
            tandaiError(tfEmailAnggota, lblErrEmailAnggota, "Email sudah dipakai anggota lain.");
            valid = false;
        }

        if (!valid) {
            setStatus("Anggota gagal ditambahkan: periksa isian form.");
            return;
        }

        try {
            Anggota anggota = new Anggota(id, nama, hp, email);
            toko.tambahAnggota(anggota);
            for (TextField f : new TextField[]{tfIdAnggota, tfNamaAnggota, tfHpAnggota, tfEmailAnggota}) {
                f.clear();
            }
            segarkanDaftarAnggota();
            setStatus("Anggota " + anggota.getNama() + " berhasil ditambahkan.");
            DialogHelper.info("Berhasil", "Anggota \"" + anggota.getNama() + "\" berhasil didaftarkan.");
        } catch (DataTidakValidException e) {
            DialogHelper.galat("Data Tidak Valid", e.getMessage());
        } catch (Exception e) {
            DialogHelper.galatSistem(e);
        }
    }

    @FXML
    private void handleHapusAnggota() {
        Anggota anggota = lvAnggota.getSelectionModel().getSelectedItem();
        if (anggota == null) {
            DialogHelper.peringatan("Belum Memilih Anggota", "Pilih anggota dari daftar terlebih dahulu.");
            return;
        }
        if (!DialogHelper.konfirmasi("Konfirmasi Penghapusan", "Hapus Data Anggota",
                "Apakah Anda yakin ingin menghapus anggota \"" + anggota.getNama() + "\"?")) {
            setStatus("Penghapusan anggota dibatalkan.");
            return;
        }
        try {
            toko.hapusAnggota(anggota.getId());
            segarkanDaftarAnggota();
            DialogHelper.info("Terhapus", "Anggota \"" + anggota.getNama() + "\" telah dihapus.");
        } catch (DataTidakValidException e) {
            DialogHelper.galat("Gagal Menghapus", e.getMessage());
        }
    }

    // =========================================================================
    //  TAB 4 : TRANSAKSI SEWA
    // =========================================================================
    @FXML
    private void handleHitungEstimasi(ActionEvent event) {
        perbaruiEstimasi();
    }

    /** KeyEvent: estimasi biaya diperbarui setiap kali angka lama sewa berubah. */
    @FXML
    private void handleEstimasiKetik(KeyEvent event) {
        perbaruiEstimasi();
    }

    @FXML
    private void handleEnterSewa(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            handleProsesSewa();
        }
    }

    private void perbaruiEstimasi() {
        if (toko == null) {
            return;
        }
        Alatpancing alat = cbAlatSewa.getValue();
        if (alat == null) {
            lblEstimasi.setText("Estimasi biaya: -");
            return;
        }
        try {
            int hari = Integer.parseInt(tfHariSewa.getText().trim());
            if (hari < 1 || hari > MAKS_HARI_SEWA) {
                throw new NumberFormatException("di luar rentang");
            }
            double total = chkDiskonAnggota.isSelected()
                    ? alat.hitungBiayaSewa(hari, true) : alat.hitungBiayaSewa(hari);
            lblEstimasi.setText(String.format("Estimasi biaya: Rp%,.0f", total));
        } catch (NumberFormatException e) {
            lblEstimasi.setText("Estimasi biaya: - (isi lama sewa 1-" + MAKS_HARI_SEWA + " hari)");
        }
    }

    @FXML
    private void handleProsesSewa() {
        bersihkanError(lblErrAnggotaSewa, cbAnggotaSewa);
        bersihkanError(lblErrAlatSewa, cbAlatSewa);
        bersihkanError(lblErrTanggalSewa, dpTanggalSewa);
        bersihkanError(lblErrHariSewa, tfHariSewa);
        boolean valid = true;

        Anggota penyewa = cbAnggotaSewa.getValue();
        Alatpancing alat = cbAlatSewa.getValue();
        LocalDate tanggal = dpTanggalSewa.getValue();

        // Keberadaan (getValue() == null) + aturan bisnis (alat aktif, stok tersedia)
        if (penyewa == null) {
            tandaiError(cbAnggotaSewa, lblErrAnggotaSewa, "Pilih anggota penyewa.");
            valid = false;
        }
        if (alat == null) {
            tandaiError(cbAlatSewa, lblErrAlatSewa, "Pilih alat yang akan disewa.");
            valid = false;
        } else if (!alat.isTersedia()) {
            tandaiError(cbAlatSewa, lblErrAlatSewa, "Alat ini sedang dinonaktifkan.");
            valid = false;
        } else if (alat.getStok() <= 0) {
            tandaiError(cbAlatSewa, lblErrAlatSewa, "Stok alat habis.");
            valid = false;
        }

        // Rentang tanggal
        if (tanggal == null) {
            tandaiError(dpTanggalSewa, lblErrTanggalSewa, "Tanggal sewa wajib diisi.");
            valid = false;
        } else if (tanggal.isBefore(LocalDate.now())) {
            tandaiError(dpTanggalSewa, lblErrTanggalSewa, "Tanggal sewa tidak boleh sebelum hari ini.");
            valid = false;
        } else if (tanggal.isAfter(LocalDate.now().plusDays(30))) {
            tandaiError(dpTanggalSewa, lblErrTanggalSewa, "Pemesanan maksimal 30 hari ke depan.");
            valid = false;
        }

        // Tipe data + rentang
        Integer hari = bacaInt(tfHariSewa, lblErrHariSewa, "Lama sewa", 1, MAKS_HARI_SEWA);
        if (hari == null) {
            valid = false;
        }

        if (!valid) {
            setStatus("Transaksi gagal: periksa kembali isian form.");
            return;
        }

        String ringkasan = "Penyewa : " + penyewa.getNama() + "\nAlat    : " + alat.getNama()
                + "\nTanggal : " + tanggal + "\nLama    : " + hari + " hari";
        if (!DialogHelper.konfirmasi("Konfirmasi Transaksi", "Proses transaksi sewa ini?", ringkasan)) {
            setStatus("Transaksi dibatalkan.");
            return;
        }

        try {
            String struk = TransaksiSewa.prosesSewaTeks(penyewa, alat, hari, tanggal, chkDiskonAnggota.isSelected());
            taStruk.setText(struk);
            tfHariSewa.clear();
            segarkanComboAlat(cbAlatSewa);
            segarkanDaftarAlat();
            perbaruiEstimasi();
            String nomor = String.format("TRX-%03d", TransaksiSewa.getNomorTransaksi());
            setStatus("Transaksi " + nomor + " berhasil.");
            DialogHelper.info("Transaksi Berhasil", "Transaksi " + nomor + " berhasil dicatat.\nStruk tampil pada panel di bawah.");
        } catch (DataTidakValidException e) {
            DialogHelper.galat("Transaksi Gagal", e.getMessage());
        } catch (Exception e) {
            DialogHelper.galatSistem(e);
        }
    }

    // =========================================================================
    //  TAB 5 : DENDA
    // =========================================================================
    @FXML
    private void handleEnterDenda(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            handleHitungDenda();
        }
    }

    @FXML
    private void handleHitungDenda() {
        bersihkanError(lblErrAlatDenda, cbAlatDenda);
        bersihkanError(lblErrHariDenda, tfHariDenda);
        lblHasilDenda.setText("");
        boolean valid = true;

        Alatpancing alat = cbAlatDenda.getValue();
        if (alat == null) {
            tandaiError(cbAlatDenda, lblErrAlatDenda, "Pilih alat terlebih dahulu.");
            valid = false;
        }
        Integer hari = bacaInt(tfHariDenda, lblErrHariDenda, "Hari terlambat", 0, 365);
        if (hari == null) {
            valid = false;
        }
        if (!valid) {
            return;
        }

        // Polymorphism: tiap subclass punya aturan denda sendiri
        double denda = alat.hitungDendaKeterlambatan(hari);
        lblHasilDenda.setText(String.format("Total denda %s (%s) : Rp%,.0f", alat.getNama(), alat.getJenis(), denda));
        setStatus("Denda dihitung untuk " + alat.getNama() + ".");
    }

    // =========================================================================
    //  TAB 6 : INFO & LOG
    // =========================================================================
    @FXML
    private void handleSegarkanInfo() {
        segarkanInfo();
    }

    private void segarkanInfo() {
        taInfo.setText(toko.getInfoTokoTeks() + "\n\n===== LOG TRANSAKSI =====\n" + toko.bacaLogTeks());
        setStatus("Info toko diperbarui.");
    }

    // =========================================================================
    //  HELPER VALIDASI & UI
    // =========================================================================
    private void tandaiError(Control kontrol, Label label, String pesan) {
        label.setText(pesan);
        kontrol.setStyle(STYLE_ERROR);
    }

    private void bersihkanError(Label label, Control kontrol) {
        label.setText("");
        kontrol.setStyle("");
    }

    /** Validasi teks: keberadaan (trim) + panjang karakter. Mengembalikan null jika tidak valid. */
    private String bacaTeks(TextField field, Label err, String nama, int min, int maks) {
        String teks = field.getText().trim();
        if (teks.isEmpty()) {
            tandaiError(field, err, nama + " wajib diisi.");
            return null;
        }
        if (teks.length() < min || teks.length() > maks) {
            tandaiError(field, err, nama + " harus " + min + "-" + maks + " karakter.");
            return null;
        }
        return teks;
    }

    /** Validasi bilangan bulat: keberadaan, tipe data (try-catch NumberFormatException), rentang. */
    private Integer bacaInt(TextField field, Label err, String nama, int min, int maks) {
        String teks = field.getText().trim();
        if (teks.isEmpty()) {
            tandaiError(field, err, nama + " wajib diisi.");
            return null;
        }
        try {
            int nilai = Integer.parseInt(teks);
            if (nilai < min || nilai > maks) {
                tandaiError(field, err, nama + " harus antara " + min + " dan " + maks + ".");
                return null;
            }
            return nilai;
        } catch (NumberFormatException e) {
            tandaiError(field, err, nama + " harus berupa angka bulat.");
            return null;
        }
    }

    /** Validasi bilangan desimal: format regex, konversi (try-catch), rentang. */
    private Double bacaDouble(TextField field, Label err, String nama, double min, double maks) {
        String teks = field.getText().trim();
        if (teks.isEmpty()) {
            tandaiError(field, err, nama + " wajib diisi.");
            return null;
        }
        if (!teks.matches("\\d+(\\.\\d+)?")) {
            tandaiError(field, err, nama + " harus berupa angka (desimal pakai titik).");
            return null;
        }
        try {
            double nilai = Double.parseDouble(teks);
            if (nilai < min || nilai > maks) {
                tandaiError(field, err, nama + " harus antara " + String.format("%,.0f", min)
                        + " dan " + String.format("%,.0f", maks) + ".");
                return null;
            }
            return nilai;
        } catch (NumberFormatException e) {
            tandaiError(field, err, nama + " harus berupa angka.");
            return null;
        }
    }

    private void segarkanComboAlat(ComboBox<Alatpancing> combo) {
        Alatpancing dipilih = combo.getValue();
        combo.setValue(null);
        combo.getItems().setAll(toko.getDaftarAlat());
        if (dipilih != null && combo.getItems().contains(dipilih)) {
            combo.setValue(dipilih);
        }
    }

    private void segarkanComboAnggota(ComboBox<Anggota> combo) {
        Anggota dipilih = combo.getValue();
        combo.setValue(null);
        combo.getItems().setAll(toko.getDaftarAnggota());
        if (dipilih != null && combo.getItems().contains(dipilih)) {
            combo.setValue(dipilih);
        }
    }

    private void setStatus(String pesan) {
        lblStatus.setText(pesan);
    }
}
