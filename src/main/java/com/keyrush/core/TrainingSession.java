package com.keyrush.core;

import java.util.function.Consumer;

/**
 * Session state machine. Time is passed in (System.nanoTime) so it can be tested.
 * There is deliberately no tick or timeout: only key presses move it forward.
 */
public final class TrainingSession {
    public static final int MAX_MISSES = 3;

    public enum State { INACTIVE, ACTIVE, RESULTS }

    private final ChallengeGenerator generator;
    private final Consumer<ScoringSystem> onEnd;

    private State state = State.INACTIVE;
    private ScoringSystem scoring = new ScoringSystem();
    private Action prompt;
    private long promptStartNanos;
    private long lastMissNanos;
    private boolean missed;
    private boolean suspended;

    public TrainingSession(ChallengeGenerator generator, Consumer<ScoringSystem> onEnd) {
        this.generator = generator;
        this.onEnd = onEnd;
    }

    public void start(long now) {
        scoring = new ScoringSystem();
        prompt = generator.next(null);
        promptStartNanos = now;
        missed = false;
        suspended = false;
        state = State.ACTIVE;
    }

    public void press(Action pressed, long now) {
        if (state != State.ACTIVE || suspended) {
            return;
        }
        if (pressed == prompt) {
            scoring.correct((now - promptStartNanos) / 1_000_000.0);
            prompt = generator.next(prompt);
            promptStartNanos = now;
            missed = false;
        } else {
            scoring.miss();
            missed = true;
            lastMissNanos = now;
            if (scoring.misses() >= MAX_MISSES) {
                end();
            }
        }
    }

    /** Ends an active session and shows the results. */
    public void end() {
        if (state != State.ACTIVE) {
            return;
        }
        state = State.RESULTS;
        onEnd.accept(scoring);
    }

    public void dismiss() {
        if (state == State.RESULTS) {
            state = State.INACTIVE;
        }
    }

    /** Called when a GUI opens or closes. Closing restarts the reaction clock. */
    public void setSuspended(boolean value, long now) {
        if (suspended && !value) {
            promptStartNanos = now;
        }
        suspended = value;
    }

    /** Only controls how long the small red MISS label stays visible. */
    public boolean showMiss(long now) {
        return missed && now - lastMissNanos < 600_000_000L;
    }

    public State state() { return state; }
    public ScoringSystem scoring() { return scoring; }
    public Action prompt() { return prompt; }
    public boolean isSuspended() { return suspended; }
}
