package com.example.sola;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.List;

public class HistoryFragment extends Fragment {

    public HistoryFragment() {} // ✅ konstruktor benar, huruf besar

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        LinearLayout historyList = view.findViewById(R.id.historyList);
        List<HistoryItem> items = HistoryStorage.getHistoryList();
        historyList.removeAllViews();

        for (HistoryItem item : items) {
            View itemView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_history, historyList, false);

            ((TextView) itemView.findViewById(R.id.tvNamaProduk)).setText(item.getNamaProduk());
            ((TextView) itemView.findViewById(R.id.tvHarga)).setText(item.getHargaProduk());
            ((TextView) itemView.findViewById(R.id.tvMetode)).setText("Pembayaran: " + item.getMetodePembayaran());
            ((TextView) itemView.findViewById(R.id.tvNamaPenerima)).setText("Nama: " + item.getNamaPenerima());
            ((TextView) itemView.findViewById(R.id.tvAlamat)).setText("Alamat: " + item.getAlamatPengiriman());
            ((TextView) itemView.findViewById(R.id.tvTelepon)).setText("Telepon: " + item.getTelepon());
            ((ImageView) itemView.findViewById(R.id.ivGambar)).setImageResource(item.getGambarResId());

            historyList.addView(itemView);
        }

    }
}
