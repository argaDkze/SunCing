package com.mycompany.sistempenyewaanalatpancing.model;

import java.io.Serializable;

/**
 *
 * @author Hype AMD
 */
public class GudangAlat implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nama;
    private int kapasitas;

    public GudangAlat(String nama, int kapasitas) {
        this.nama = nama;
        this.kapasitas = kapasitas;
    }

    public String getNama() {
        return nama;
    }

    public int getKapasitas() {
        return kapasitas;
    }

    public boolean masihMuat(int jumlahTerisi) {
        return jumlahTerisi < kapasitas;
    }
}

