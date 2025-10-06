package com.example.sola;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class HomeFragment extends Fragment {

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Inisialisasi semua gambar produk
        ImageView imageProduk1 = view.findViewById(R.id.imgProdukBox1);
        ImageView imageProduk2 = view.findViewById(R.id.imgProdukBox2);
        ImageView imageProduk3 = view.findViewById(R.id.imgProdukBox3);
        ImageView imageProduk4 = view.findViewById(R.id.imgProdukBox4);
        ImageView imageProduk5 = view.findViewById(R.id.imgProdukBox5);
        ImageView imageProduk6 = view.findViewById(R.id.imgProdukBox6);

        // Produk 1
        imageProduk1.setOnClickListener(v -> {
            openDeskripsiFragment(
                    "Solea Future Rider",
                    "IDR 849,000",
                    R.drawable.foto_2,
                    "Sepatu dengan desain retro modern yang ringan dan nyaman untuk aktivitas sehari-hari."
            );
        });

        // Produk 2
        imageProduk2.setOnClickListener(v -> {
            openDeskripsiFragment(
                    "Solea Air White",
                    "IDR 999,000",
                    R.drawable.foto_3,
                    "Model ikonik dengan tampilan tegas dan teknologi sol terbaru untuk kenyamanan optimal."
            );
        });

        // Produk 3
        imageProduk3.setOnClickListener(v -> {
            openDeskripsiFragment(
                    "Solea Gray",
                    "IDR 729,000",
                    R.drawable.foto_4,
                    "Gaya klasik yang elegan, cocok untuk gaya kasual maupun semi-formal."
            );
        });

        // Produk 4
        imageProduk4.setOnClickListener(v -> {
            openDeskripsiFragment(
                    "Solea Sk8 High",
                    "IDR 699,000",
                    R.drawable.foto_5,
                    "Sepatu lari ringan dengan grip kuat, cocok untuk jalanan kota maupun olahraga ringan."
            );
        });

        // Produk 5
        imageProduk5.setOnClickListener(v -> {
            openDeskripsiFragment(
                    "Solea x Squid Game",
                    "IDR 999,000",
                    R.drawable.foto_6,
                    "Dilengkapi teknologi boost terbaru yang memberikan dorongan maksimal saat melangkah."
            );
        });

        // Produk 6
        imageProduk6.setOnClickListener(v -> {
            openDeskripsiFragment(
                    "Solea Yellow Basic",
                    "IDR 789,000",
                    R.drawable.foto_7,
                    "Dirancang untuk petualang, dengan bahan tahan air dan sol kokoh untuk segala medan."
            );
        });
    }

    // Fungsi reusable untuk pindah ke DeskripsiFragment
    private void openDeskripsiFragment(String nama, String harga, int gambarResId, String deskripsi) {
        DeskripsiFragment deskripsiFragment = new DeskripsiFragment();
        Bundle bundle = new Bundle();
        bundle.putString("namaProduk", nama);
        bundle.putString("hargaProduk", harga);
        bundle.putInt("gambarProduk", gambarResId);
        bundle.putString("detailProduk", deskripsi);
        deskripsiFragment.setArguments(bundle);

        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, deskripsiFragment)
                .addToBackStack(null)
                .commit();
    }
}
