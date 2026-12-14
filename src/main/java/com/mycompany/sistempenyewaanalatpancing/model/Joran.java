package com.mycompany.sistempenyewaanalatpancing.model;

/**
 *
 * @author Hype AMD
 */
public class Joran extends Alatpancing implements Dapatdisewa, Dapatdinilai {

    private static final long serialVersionUID = 1L;

    private int panjangCm;
    private String bahan;
    private final Rating rating = new Rating();

    public Joran(String kode, String nama, double hargaPerHari, int stok,
                 int panjangCm, String bahan) throws DataTidakValidException {
        super(kode, nama, hargaPerHari, stok);
        setPanjangCm(panjangCm);
        setBahan(bahan);
    }

    public int getPanjangCm() {
        return panjangCm;
    }

    public String getBahan() {
        return bahan;
    }

    public void setPanjangCm(int panjangCm) throws DataTidakValidException {
        if (panjangCm < 100 || panjangCm > 1000) {
            throw new DataTidakValidException("Panjang joran harus 100 - 1000 cm!");
        }
        this.panjangCm = panjangCm;
    }

    public void setBahan(String bahan) throws DataTidakValidException {
        if (bahan == null || bahan.trim().equals("")) {
            throw new DataTidakValidException("Bahan joran tidak boleh kosong!");
        }
        this.bahan = bahan.trim();
    }

    @Override
    public String getJenis() {
        return "Joran";
    }

    @Override
    public double hitungBiayaSewa(int hari) {
        return super.hitungBiayaSewa(hari) + 5000;
    }

    @Override
    public double hitungDendaKeterlambatan(int hariTerlambat) {
        return getHargaPerHari() * 0.5 * hariTerlambat;
    }

    @Override
    public String prosesSewaFisik() {
        return "Joran " + getNama() + " dicek (ruas dan guide) sebelum diserahkan.";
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
        return super.getInfoTeks() + "\n   Panjang: " + panjangCm + " cm | Bahan: " + bahan + "\n   Rating: " + rating;
    }
}