package com.mycompany.sistempenyewaanalatpancing;

/**
 * Launcher terpisah dari class turunan Application, agar aplikasi JavaFX
 * dapat dijalankan dari classpath (tanpa error "JavaFX runtime components
 * are missing") baik lewat IDE maupun JAR.
 */
public class Launcher {

    public static void main(String[] args) {
        AplikasiPancing.main(args);
    }
}
