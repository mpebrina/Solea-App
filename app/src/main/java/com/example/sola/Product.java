package com.example.sola;

public class Product {
    private String nama;
    private String harga;
    private int gambarResId;
    private String size;  // TAMBAHKAN INI

    // Constructor baru dengan 4 parameter
    public Product(String nama, String harga, int gambarResId, String size) {
        this.nama = nama;
        this.harga = harga;
        this.gambarResId = gambarResId;
        this.size = size;
    }

    // Getter
    public String getNama() {
        return nama;
    }

    public String getHarga() {
        return harga;
    }

    public int getGambarResId() {
        return gambarResId;
    }

    public String getSize() {
        return size;
    }
}
