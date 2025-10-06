package com.example.sola;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class PaymentFragment extends Fragment {

    private LinearLayout listPembayaran;
    private TextView tvTotal;
    private ImageView imageView;
    private Spinner spinnerPayment;
    private JSONArray daftarProduk = new JSONArray();

    public PaymentFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_payment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        listPembayaran = view.findViewById(R.id.listPembayaran);
        tvTotal = view.findViewById(R.id.tvTotal);
        imageView = view.findViewById(R.id.detailImageView);
        spinnerPayment = view.findViewById(R.id.spinnerPayment);

        // Metode Pembayaran
        String[] metodePembayaran = {"COD", "Transfer Bank", "E-Wallet", "Kartu Kredit"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, metodePembayaran);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPayment.setAdapter(adapter);

        // Ambil data produk dari Bundle
        Bundle args = getArguments();
        if (args != null) {
            try {
                String json = args.getString("daftarProduk", "[]");
                daftarProduk = new JSONArray(json);

                int total = 0;

                for (int i = 0; i < daftarProduk.length(); i++) {
                    JSONObject produk = daftarProduk.getJSONObject(i);

                    View item = LayoutInflater.from(getContext()).inflate(R.layout.item_produk_troli, listPembayaran, false);

                    ((TextView) item.findViewById(R.id.namaProdukTroli)).setText(produk.getString("nama"));
                    ((TextView) item.findViewById(R.id.hargaProdukTroli)).setText(produk.getString("harga"));
                    ((TextView) item.findViewById(R.id.ukuranProdukTroli)).setText("Size: " + produk.getString("size"));

                    int resGambar = produk.has("gambar") ? produk.getInt("gambar") : R.drawable.logo;
                    ((ImageView) item.findViewById(R.id.gambarProdukTroli)).setImageResource(resGambar);

                    listPembayaran.addView(item);

                    // Hitung total
                    String hargaStr = produk.getString("harga").replaceAll("[^0-9]", "");
                    total += Integer.parseInt(hargaStr);
                }

                tvTotal.setText("Rp " + total);
                // Tampilkan logo jika hanya 1 produk, atau logo default
                imageView.setImageResource(daftarProduk.length() == 1 ?
                        daftarProduk.getJSONObject(0).getInt("gambar") :
                        R.drawable.logo);

            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(getContext(), "Gagal memuat data produk", Toast.LENGTH_SHORT).show();
                imageView.setImageResource(R.drawable.logo);
            }
        }

        // Tombol bayar sekarang
        Button payNow = view.findViewById(R.id.payNow);
        payNow.setOnClickListener(v -> {
            EditText etNama = view.findViewById(R.id.etNama);
            EditText etAlamat = view.findViewById(R.id.etAlamat);
            EditText etTelepon = view.findViewById(R.id.etTelepon);

            String nama = etNama.getText().toString();
            String alamat = etAlamat.getText().toString();
            String telp = etTelepon.getText().toString();
            String metode = spinnerPayment.getSelectedItem().toString();

            if (nama.isEmpty() || alamat.isEmpty() || telp.isEmpty()) {
                Toast.makeText(getContext(), "Harap lengkapi semua data pengiriman", Toast.LENGTH_SHORT).show();
                return;
            }

            // Simpan ke history (satu-satu)
            for (int i = 0; i < daftarProduk.length(); i++) {
                try {
                    JSONObject produk = daftarProduk.getJSONObject(i);
                    HistoryItem historyItem = new HistoryItem(
                            produk.getString("nama"),
                            produk.getString("harga"),
                            produk.getInt("gambar"),
                            nama,
                            alamat,
                            telp,
                            metode
                    );
                    HistoryStorage.addHistory(historyItem);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            Toast.makeText(getContext(), "Pembayaran berhasil!", Toast.LENGTH_SHORT).show();

            // Pindah ke fragment riwayat
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, new HistoryFragment())
                    .addToBackStack(null)
                    .commit();
        });
    }
}
