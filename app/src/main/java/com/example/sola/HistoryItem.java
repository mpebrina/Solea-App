package com.example.sola;

public class HistoryItem {
    private String namaProduk;
    private String hargaProduk;
    private int gambarResId;
    private String metodePembayaran;
    private String namaPenerima;
    private String alamatPengiriman;
    private String telepon;

    public HistoryItem(String namaProduk, String hargaProduk, int gambarResId,
                       String namaPenerima, String alamatPengiriman, String telepon, String metodePembayaran) {
        this.namaProduk = namaProduk;
        this.hargaProduk = hargaProduk;
        this.gambarResId = gambarResId;
        this.namaPenerima = namaPenerima;
        this.alamatPengiriman = alamatPengiriman;
        this.telepon = telepon;
        this.metodePembayaran = metodePembayaran;
    }

    public String getNamaProduk() { return namaProduk; }
    public String getHargaProduk() { return hargaProduk; }
    public int getGambarResId() { return gambarResId; }
    public String getMetodePembayaran() { return metodePembayaran; }
    public String getNamaPenerima() { return namaPenerima; }
    public String getAlamatPengiriman() { return alamatPengiriman; }
    public String getTelepon() { return telepon; }
}
