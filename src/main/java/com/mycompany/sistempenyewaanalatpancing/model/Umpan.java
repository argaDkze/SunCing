package com.mycompany.sistempenyewaanalatpancing.model;

/**
 *
 * @author Hype AMD
 */
public class Umpan extends Alatpancing implements Dapatdisewa, Dapatdinilai {

    private static final long serialVersionUID = 1L;

    private String jenisUmpan;
    private int beratGram;
    private final Rating rating = new Rating();

    public Umpan(String kode, String nama, double hargaPerHari, int stok,
                 String jenisUmpan, int beratGram) throws DataTidakValidException {
        super(kode, nama, hargaPerHari, stok);
        setJenisUmpan(jenisUmpan);
        setBeratGram(beratGram);
    }

    public String getJenisUmpan() {
        return jenisUmpan;
    }

    public int getBeratGram() {
        return beratGram;
    }

    public void setJenisUmpan(String jenisUmpan) throws DataTidakValidException {
        if (jenisUmpan == null || jenisUmpan.trim().equals("")) {
            throw new DataTidakValidException("Jenis umpan tidak boleh kosong!");
        }
        this.jenisUmpan = jenisUmpan.trim();
    }

    public void setBeratGram(int beratGram) throws DataTidakValidException {
        if (beratGram <= 0) {
            throw new DataTidakValidException("Berat umpan harus lebih dari 0!");
        }
        this.beratGram = beratGram;
    }

    @Override
    public String getJenis() {
        return "Umpan";
    }

    @Override
    public double hitungBiayaSewa(int hari) {
        double total = super.hitungBiayaSewa(hari) + 1000;
        if (beratGram >= 100) {
            total = total - (total * 0.05);
        }
        return total;
    }

    @Override
    public double hitungDendaKeterlambatan(int hariTerlambat) {
        return 0;
    }

    @Override
    public void beriRating(int nilai) throws DataTidakValidException {
        rating.tambah(nilai);
    }

    @Override
    public double getRataRating() {
        return rating.getRata();
    }

    @Override
    public String getInfoTeks() {
        return super.getInfoTeks() + "\n   Jenis Umpan: " + jenisUmpan + " | Berat: " + beratGram + " gram" + "\n   Rating: " + rating;
    }

    @Override
    public String prosesSewaFisik() {
        return "Umpan " + getNama() + " dicek kesegaran dan kemasannya sebelum diserahkan.";
    }
}
