package com.example.sola;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class TroliFragment extends Fragment {

    private LinearLayout listTroli;
    private List<JSONObject> daftarProduk = new ArrayList<>();

    public TroliFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_troli, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        listTroli = view.findViewById(R.id.listTroli);
        Button btnBayar = view.findViewById(R.id.btnBayar);

        daftarProduk = ambilDataProdukDariSharedPreferences();
        tampilkanDaftarProduk();

        btnBayar.setOnClickListener(v -> {
            JSONArray selectedProducts = new JSONArray();

            for (int i = 0; i < listTroli.getChildCount(); i++) {
                View itemView = listTroli.getChildAt(i);
                CheckBox cb = itemView.findViewById(R.id.checkboxPilih);
                if (cb != null && cb.isChecked() && i < daftarProduk.size()) {
                    selectedProducts.put(daftarProduk.get(i));
                }
            }

            if (selectedProducts.length() == 0) {
                Toast.makeText(getContext(), "Pilih produk yang ingin dibayar", Toast.LENGTH_SHORT).show();
                return;
            }

            Bundle bundle = new Bundle();
            bundle.putString("daftarProduk", selectedProducts.toString());

            PaymentFragment paymentFragment = new PaymentFragment();
            paymentFragment.setArguments(bundle);

            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, paymentFragment)
                    .addToBackStack(null)
                    .commit();
        });
    }

    private void tampilkanDaftarProduk() {
        listTroli.removeAllViews();
        for (int i = 0; i < daftarProduk.size(); i++) {
            tambahItemKeLayout(daftarProduk.get(i), i);
        }
    }

    private List<JSONObject> ambilDataProdukDariSharedPreferences() {
        List<JSONObject> produkList = new ArrayList<>();
        SharedPreferences prefs = requireContext().getSharedPreferences("troli_data", Context.MODE_PRIVATE);
        String jsonData = prefs.getString("troli_list", "[]");

        try {
            JSONArray jsonArray = new JSONArray(jsonData);
            for (int i = 0; i < jsonArray.length(); i++) {
                produkList.add(jsonArray.getJSONObject(i));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return produkList;
    }

    private void hapusProdukDariSharedPreferences(int index) {
        SharedPreferences prefs = requireContext().getSharedPreferences("troli_data", Context.MODE_PRIVATE);
        String jsonData = prefs.getString("troli_list", "[]");

        try {
            JSONArray jsonArray = new JSONArray(jsonData);
            JSONArray newArray = new JSONArray();

            for (int i = 0; i < jsonArray.length(); i++) {
                if (i != index) {
                    newArray.put(jsonArray.getJSONObject(i));
                }
            }

            prefs.edit().putString("troli_list", newArray.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void tambahItemKeLayout(JSONObject produk, int index) {
        View itemView = LayoutInflater.from(getContext()).inflate(R.layout.item_produk_troli, listTroli, false);

        TextView namaView = itemView.findViewById(R.id.namaProdukTroli);
        TextView hargaView = itemView.findViewById(R.id.hargaProdukTroli);
        TextView ukuranView = itemView.findViewById(R.id.ukuranProdukTroli);
        ImageView gambarView = itemView.findViewById(R.id.gambarProdukTroli);
        ImageButton btnDelete = itemView.findViewById(R.id.btnDelete);
        CheckBox checkboxPilih = itemView.findViewById(R.id.checkboxPilih);

        try {
            namaView.setText(produk.getString("nama"));
            hargaView.setText(produk.getString("harga"));
            ukuranView.setText("Size: " + produk.getString("size"));
            gambarView.setImageResource(produk.getInt("gambar"));
        } catch (JSONException e) {
            e.printStackTrace();
        }

        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(getContext())
                    .setTitle("Hapus Produk")
                    .setMessage("Yakin ingin menghapus produk ini?")
                    .setPositiveButton("Hapus", (dialog, which) -> {
                        hapusProdukDariSharedPreferences(index);
                        daftarProduk = ambilDataProdukDariSharedPreferences();
                        tampilkanDaftarProduk();
                    })
                    .setNegativeButton("Batal", null)
                    .show();
        });

        listTroli.addView(itemView);
    }
}
