package com.example.sola;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class DeskripsiFragment extends Fragment {

    public DeskripsiFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_deskripsi, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Inisialisasi komponen UI
        ImageView imageView = view.findViewById(R.id.detailImageView);
        TextView priceView = view.findViewById(R.id.detailpriceView);
        TextView nameView = view.findViewById(R.id.detailNameView);
        TextView descView = view.findViewById(R.id.detailDescView);
        Button btnKeranjang = view.findViewById(R.id.btnKeranjang);
        ImageButton backButton = view.findViewById(R.id.backButton);

        // Ambil data dari arguments
        Bundle args = getArguments();
        if (args != null) {
            String namaProduk = args.getString("namaProduk");
            String hargaProduk = args.getString("hargaProduk");
            int gambarRes = args.getInt("gambarProduk");
            String deskripsi = args.getString("detailProduk");

            // Tampilkan ke UI
            nameView.setText(namaProduk);
            priceView.setText(hargaProduk);
            imageView.setImageResource(gambarRes);
            descView.setText(deskripsi);
        }

        // Tombol kembali
        backButton.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager().popBackStack();
        });

        // Tombol Masukkan ke Troli
        btnKeranjang.setOnClickListener(v -> {
            final String[] sizes = {"38", "39", "40", "41", "42", "43"};

            AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
            builder.setTitle("Pilih Ukuran");

            builder.setItems(sizes, (dialog, which) -> {
                String selectedSize = sizes[which];

                // Ambil data produk dari UI
                String nama = nameView.getText().toString();
                String harga = priceView.getText().toString();
                String deskripsi = descView.getText().toString();
                int gambarProduk = args.getInt("gambarProduk");

                // Buat JSON
                JSONObject produk = new JSONObject();
                try {
                    produk.put("nama", nama);
                    produk.put("harga", harga);
                    produk.put("deskripsi", deskripsi);
                    produk.put("size", selectedSize);
                    produk.put("gambar", gambarProduk);
                } catch (JSONException e) {
                    e.printStackTrace();
                }

                // Simpan ke SharedPreferences
                SharedPreferences prefs = getContext().getSharedPreferences("troli_data", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();

                String existing = prefs.getString("troli_list", "[]");
                try {
                    JSONArray troliArray = new JSONArray(existing);
                    troliArray.put(produk);

                    editor.putString("troli_list", troliArray.toString());
                    editor.apply();

                    Toast.makeText(getContext(), "Produk ditambahkan (Size: " + selectedSize + ")", Toast.LENGTH_SHORT).show();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                // Pindah ke tab troli
                BottomNavigationView bottomNav = requireActivity().findViewById(R.id.bottom_nav);
                bottomNav.setSelectedItemId(R.id.btnKeranjang);
            });


            builder.setNegativeButton("Batal", (dialog, which) -> dialog.dismiss());
            builder.show();
        });
    }
}
