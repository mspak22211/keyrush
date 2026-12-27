package com.keyrush.core;

import java.util.Random;

/** Uniform random prompts that never repeat back to back. */
public final class ChallengeGenerator {
    private final Random random;

    public ChallengeGenerator(Random random) {
        this.random = random;
    }

    public Action next(Action previous) {
        Action[] all = Action.values();
        if (previous == null) {
            return all[random.nextInt(all.length)];
        }
        // Pick among the other nine, then skip over the previous one.
        int index = random.nextInt(all.length - 1);
        if (index >= previous.ordinal()) {
            index++;
        }
        return all[index];
    }
}
