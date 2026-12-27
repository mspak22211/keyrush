package com.keyrush.core;

/** Score, streaks, misses and reaction statistics for one session. */
public final class ScoringSystem {
    private int score;
    private int completed;
    private int misses;
    private int streak;
    private int highestStreak;
    private double totalReactionMs;
    private double fastestReactionMs = -1;

    public static int speedBonus(double reactionMs) {
        long raw = Math.round(100.0 * (1200.0 - reactionMs) / 1000.0);
        return (int) Math.max(0, Math.min(100, raw));
    }

    public static int streakBonus(int streak) {
        return Math.min(25, (streak / 5) * 5);
    }

    public void correct(double reactionMs) {
        streak++;
        completed++;
        highestStreak = Math.max(highestStreak, streak);
        score += 100 + speedBonus(reactionMs) + streakBonus(streak);
        totalReactionMs += reactionMs;
        if (fastestReactionMs < 0 || reactionMs < fastestReactionMs) {
            fastestReactionMs = reactionMs;
        }
    }

    public void miss() {
        misses++;
        streak = 0;
    }

    public int score() { return score; }
    public int completed() { return completed; }
    public int misses() { return misses; }
    public int streak() { return streak; }
    public int highestStreak() { return highestStreak; }

    /** Percentage from 0 to 100; 0 when nothing was pressed. */
    public double accuracy() {
        int total = completed + misses;
        return total == 0 ? 0 : 100.0 * completed / total;
    }

    /** -1 when there are no correct actions yet. */
    public double averageReactionMs() {
        return completed == 0 ? -1 : totalReactionMs / completed;
    }

    /** -1 when there are no correct actions yet. */
    public double fastestReactionMs() { return fastestReactionMs; }
}
