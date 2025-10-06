package com.example.sola;

import java.util.ArrayList;
import java.util.List;

public class TroliStorage {
    private static final List<Product> produkTroli = new ArrayList<>();

    public static void tambahProduk(Product produk) {
        produkTroli.add(produk);
    }

    public static List<Product> getProdukTroli() {
        return produkTroli;
    }

    public static void clear() {
        produkTroli.clear();
    }
}
