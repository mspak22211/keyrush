import com.keyrush.core.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/** Tests for the classes that do not depend on Minecraft. See README for how to run. */
public class LogicTest {
    static int passed;
    static int failed;

    static void check(String name, boolean ok) {
        if (ok) {
            passed++;
        } else {
            failed++;
        }
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
    }

    static long ms(long value) {
        return value * 1_000_000L;
    }

    static Action other(Action a) {
        return Action.values()[(a.ordinal() + 1) % 10];
    }

    public static void main(String[] args) throws Exception {
        // Scoring formulas
        check("speed bonus: 0/200/700/1200/9000 ms",
                ScoringSystem.speedBonus(0) == 100 && ScoringSystem.speedBonus(200) == 100
                        && ScoringSystem.speedBonus(700) == 50 && ScoringSystem.speedBonus(1200) == 0
                        && ScoringSystem.speedBonus(9000) == 0);
        int[][] streaks = {{1, 0}, {4, 0}, {5, 5}, {9, 5}, {10, 10}, {15, 15}, {20, 20}, {25, 25}, {99, 25}};
        boolean streakOk = true;
        for (int[] c : streaks) streakOk &= ScoringSystem.streakBonus(c[0]) == c[1];
        check("streak bonus milestones and cap", streakOk);

        ScoringSystem s = new ScoringSystem();
        check("no division by zero", s.accuracy() == 0 && s.averageReactionMs() == -1);
        for (int i = 0; i < 5; i++) s.correct(700);
        check("five actions at 700 ms = 755 points", s.score() == 755);
        s.miss();
        check("miss keeps score and resets streak", s.score() == 755 && s.streak() == 0 && s.highestStreak() == 5);
        check("accuracy 5 of 6", Math.abs(s.accuracy() - 500.0 / 6) < 1e-9);

        // Prompt generator
        ChallengeGenerator gen = new ChallengeGenerator(new Random(1));
        int[] counts = new int[10];
        Action previous = null;
        boolean repeat = false;
        for (int i = 0; i < 100_000; i++) {
            Action a = gen.next(previous);
            repeat |= a == previous;
            counts[a.ordinal()]++;
            previous = a;
        }
        check("no immediate repeats in 100000 prompts", !repeat);
        check("all ten prompts near 10%", Arrays.stream(counts).allMatch(c -> c > 9500 && c < 10500));

        // Session
        List<Integer> ended = new ArrayList<>();
        TrainingSession t = new TrainingSession(new ChallengeGenerator(new Random(2)), sc -> ended.add(sc.score()));
        t.press(Action.SLOT_1, 0);
        check("presses ignored while inactive", t.scoring().misses() == 0);
        t.start(0);
        Action first = t.prompt();
        t.press(other(first), ms(100));
        check("wrong key: one miss, same prompt, MISS shown",
                t.scoring().misses() == 1 && t.prompt() == first && t.showMiss(ms(200)) && !t.showMiss(ms(900)));
        t.press(first, ms(3_600_000));
        check("an hour-late correct press still counts (no timeout)",
                t.scoring().completed() == 1 && t.scoring().score() == 100 && t.prompt() != first);

        Action held = t.prompt();
        t.setSuspended(true, ms(3_600_100));
        t.press(other(held), ms(3_600_200));
        t.press(held, ms(3_600_300));
        check("GUI open: nothing counted", t.scoring().completed() == 1 && t.scoring().misses() == 1);
        t.setSuspended(false, ms(4_000_000));
        t.press(held, ms(4_000_200));
        check("GUI closed: same prompt, clock restarted", t.scoring().fastestReactionMs() == 200);

        t.press(other(t.prompt()), ms(4_000_300));
        t.press(other(t.prompt()), ms(4_000_400));
        check("third non-consecutive miss ends session", t.state() == TrainingSession.State.RESULTS && ended.size() == 1);
        int finalScore = t.scoring().score();
        t.press(t.prompt(), ms(4_000_500));
        t.end();
        check("no input or double save after end", t.scoring().score() == finalScore && ended.size() == 1);
        t.dismiss();
        check("results dismissed", t.state() == TrainingSession.State.INACTIVE);
        t.start(ms(5_000_000));
        check("new session starts clean", t.scoring().score() == 0 && t.scoring().misses() == 0);

        // Bindings and names
        List<String> keys = new ArrayList<>();
        for (int i = 1; i <= 9; i++) keys.add("key.keyboard." + i);
        keys.add("key.keyboard.f");
        String toggle = "key.keyboard.k";
        check("default bindings accepted", BindingValidator.problems(keys, toggle).isEmpty());
        check("toggle conflict reported", BindingValidator.problems(keys, "key.keyboard.f").size() == 1);
        List<String> bad = new ArrayList<>(keys);
        bad.set(0, BindingValidator.UNBOUND);
        bad.set(1, "key.keyboard.f");
        check("unbound and duplicate reported", BindingValidator.problems(bad, toggle).size() == 2);
        check("GLFW 3 is Mouse Button 4, GLFW 4 is Mouse Button 5",
                MouseNames.of(3).equals("MOUSE BUTTON 4") && MouseNames.of(4).equals("MOUSE BUTTON 5"));

        // Persistence
        Path dir = Files.createTempDirectory("keyrush");
        Path file = dir.resolve("keyrush_stats.json");
        StatsManager stats = new StatsManager(file);
        stats.record(new ScoringSystem());
        check("empty session not saved", !Files.exists(file));
        stats.record(s);
        for (int i = 0; i < 25; i++) stats.record(s);
        StatsManager.Records r = new StatsManager(file).records();
        check("records reload from disk", r.highestScore == 755 && r.highestStreak == 5
                && r.fastestReactionMs == 700 && r.totalCompleted == 130 && r.recentSessions.size() == 20);
        Files.writeString(file, "{not json");
        check("corrupt file backed up, not fatal",
                new StatsManager(file).records().highestScore == 0
                        && Files.exists(dir.resolve("keyrush_stats.json.broken")));

        System.out.println("\n" + passed + " passed, " + failed + " failed");
        System.exit(failed == 0 ? 0 : 1);
    }
}
