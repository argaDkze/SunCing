/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistempenyewaanalatpancing;

/**
 *
 * @author Hype AMD
 */
import java.io.Serializable;

/**
 *
 * @author Hype AMD
 */
public class Anggota implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String nama;
    private String noHp;
    private String email; // field baru: null pada data lama, dibaca lewat getEmail()

    public static final String POLA_EMAIL = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";

    public Anggota(String id, String nama, String noHp) throws DataTidakValidException {
        setId(id);
        setNama(nama);
        setNoHp(noHp);
        this.email = "-";
    }

    public Anggota(String id, String nama, String noHp, String email) throws DataTidakValidException {
        this(id, nama, noHp);
        setEmail(email);
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getNoHp() {
        return noHp;
    }

    public String getEmail() {
        return (email == null) ? "-" : email;
    }

    public void setId(String id) throws DataTidakValidException {
        if (id == null || id.trim().equals("")) {
            throw new DataTidakValidException("ID anggota tidak boleh kosong!");
        }
        this.id = id.trim().toUpperCase();
    }

    public void setNama(String nama) throws DataTidakValidException {
        if (nama == null || nama.trim().equals("")) {
            throw new DataTidakValidException("Nama anggota tidak boleh kosong!");
        }
        this.nama = nama.trim();
    }

    public void setNoHp(String noHp) throws DataTidakValidException {
        if (noHp == null || noHp.trim().length() < 10) {
            throw new DataTidakValidException("Nomor HP minimal 10 karakter!");
        }
        this.noHp = noHp.trim();
    }

    public void setEmail(String email) throws DataTidakValidException {
        if (email == null || !email.trim().matches(POLA_EMAIL)) {
            throw new DataTidakValidException("Format email tidak valid!");
        }
        this.email = email.trim().toLowerCase();
    }

    @Override
    public String toString() {
        return id + " - " + nama;
    }

    public void tampilkanInfo() {
        System.out.printf("%-8s %-24s %-15s%n", id, nama, noHp);
    }
}