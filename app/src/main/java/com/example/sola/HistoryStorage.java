package com.example.sola;

import java.util.ArrayList;
import java.util.List;

public class HistoryStorage {
    private static final List<HistoryItem> historyList = new ArrayList<>();

    public static void addHistory(HistoryItem item) {
        historyList.add(item);
    }

    public static List<HistoryItem> getHistoryList() {
        return new ArrayList<>(historyList);
    }
}
