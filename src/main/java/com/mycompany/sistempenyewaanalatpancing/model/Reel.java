package com.mycompany.sistempenyewaanalatpancing.model;

/**
 *
 * @author Hype AMD
 */
public class Reel extends Alatpancing implements Dapatdisewa, Dapatdinilai {

    private static final long serialVersionUID = 1L;

    private String tipeReel;
    private double gearRatio;
    private final Rating rating = new Rating();

    public Reel(String kode, String nama, double hargaPerHari, int stok,
                String tipeReel, double gearRatio) throws DataTidakValidException {
        super(kode, nama, hargaPerHari, stok);
        setTipeReel(tipeReel);
        setGearRatio(gearRatio);
    }

    public String getTipeReel() {
        return tipeReel;
    }

    public double getGearRatio() {
        return gearRatio;
    }

    public void setTipeReel(String tipeReel) throws DataTidakValidException {
        if (tipeReel == null || tipeReel.trim().equals("")) {
            throw new DataTidakValidException("Tipe reel tidak boleh kosong!");
        }
        this.tipeReel = tipeReel.trim();
    }

    public void setGearRatio(double gearRatio) throws DataTidakValidException {
        if (gearRatio < 3 || gearRatio > 10) {
            throw new DataTidakValidException("Gear ratio harus antara 3 - 10!");
        }
        this.gearRatio = gearRatio;
    }

    @Override
    public String getJenis() {
        return "Reel";
    }

    @Override
    public double hitungBiayaSewa(int hari) {
        return super.hitungBiayaSewa(hari) + 3000;
    }

    @Override
    public double hitungDendaKeterlambatan(int hariTerlambat) {
        return getHargaPerHari() * 0.4 * hariTerlambat;
    }

    @Override
    public String prosesSewaFisik() {
        return "Reel " + getNama() + " dicek (drag dan putaran handle) sebelum diserahkan.";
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
        return super.getInfoTeks() + "\n   Tipe: " + tipeReel + " | Gear Ratio: " + gearRatio + "\n   Rating: " + rating;
    }
}