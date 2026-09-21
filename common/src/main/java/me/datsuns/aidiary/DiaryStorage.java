package me.datsuns.aidiary;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class DiaryStorage {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type LIST_TYPE = new TypeToken<List<DiaryEntry>>() {}.getType();

    private DiaryStorage() {
    }

    public static synchronized List<DiaryEntry> loadEntries(Path filePath) {
        if (filePath == null || !Files.exists(filePath)) {
            return new ArrayList<>();
        }
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            List<DiaryEntry> entries = GSON.fromJson(reader, LIST_TYPE);
            if (entries != null) {
                entries.sort(Comparator.comparingLong(DiaryEntry::getDay));
                return entries;
            }
        } catch (Exception e) {
            ModConstants.LOGGER.error("Failed to load diary history from {}", filePath, e);
        }
        return new ArrayList<>();
    }

    public static synchronized void saveEntry(Path filePath, DiaryEntry newEntry) {
        if (filePath == null || newEntry == null) {
            return;
        }
        List<DiaryEntry> entries = loadEntries(filePath);

        // 同じ日の日記がすでにあれば上書き、なければ追加
        boolean updated = false;
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).getDay() == newEntry.getDay()) {
                entries.set(i, newEntry);
                updated = true;
                break;
            }
        }
        if (!updated) {
            entries.add(newEntry);
        }
        entries.sort(Comparator.comparingLong(DiaryEntry::getDay));

        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
                GSON.toJson(entries, writer);
            }
        } catch (IOException e) {
            ModConstants.LOGGER.error("Failed to save diary history to {}", filePath, e);
        }
    }
}
