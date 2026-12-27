package com.keyrush.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Personal records, stored only in a local JSON file. */
public final class StatsManager {
    private static final int RECENT_LIMIT = 20;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static final class SessionResult {
        public String endedAt;
        public int score;
        public int completed;
        public int misses;
        public double accuracy;
        public double averageReactionMs;
        public double fastestReactionMs;
        public int highestStreak;
    }

    public static final class Records {
        public int highestScore;
        public int highestStreak;
        /** -1 until a correct action has been recorded. */
        public double fastestReactionMs = -1;
        public long totalCompleted;
        public List<SessionResult> recentSessions = new ArrayList<>();
    }

    private final Path file;
    private Records records;

    public StatsManager(Path file) {
        this.file = file;
        this.records = load(file);
    }

    public Records records() {
        return records;
    }

    public void record(ScoringSystem s) {
        if (s.completed() + s.misses() == 0) {
            return;
        }
        records.highestScore = Math.max(records.highestScore, s.score());
        records.highestStreak = Math.max(records.highestStreak, s.highestStreak());
        double fastest = s.fastestReactionMs();
        if (fastest >= 0 && (records.fastestReactionMs < 0 || fastest < records.fastestReactionMs)) {
            records.fastestReactionMs = fastest;
        }
        records.totalCompleted += s.completed();

        SessionResult result = new SessionResult();
        result.endedAt = Instant.now().toString();
        result.score = s.score();
        result.completed = s.completed();
        result.misses = s.misses();
        result.accuracy = s.accuracy();
        result.averageReactionMs = s.averageReactionMs();
        result.fastestReactionMs = fastest;
        result.highestStreak = s.highestStreak();
        records.recentSessions.add(0, result);
        while (records.recentSessions.size() > RECENT_LIMIT) {
            records.recentSessions.remove(records.recentSessions.size() - 1);
        }
        save();
    }

    private static Records load(Path file) {
        if (!Files.exists(file)) {
            return new Records();
        }
        try {
            Records loaded = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), Records.class);
            if (loaded == null) {
                return new Records();
            }
            if (loaded.recentSessions == null) {
                loaded.recentSessions = new ArrayList<>();
            }
            return loaded;
        } catch (IOException | JsonParseException e) {
            // Keep the unreadable file for the player instead of overwriting it.
            try {
                Files.move(file, file.resolveSibling(file.getFileName() + ".broken"),
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) {
                System.err.println("[KEYRUSH] Could not back up " + file);
            }
            return new Records();
        }
    }

    private void save() {
        try {
            Files.createDirectories(file.getParent());
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temp, GSON.toJson(records), StandardCharsets.UTF_8);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("[KEYRUSH] Could not save stats: " + e.getMessage());
        }
    }
}
