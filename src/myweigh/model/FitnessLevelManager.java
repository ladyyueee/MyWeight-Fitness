package myweigh.model;

import java.time.LocalDate;

/** Evaluates completion rates and promotes users to the next fitness level. */
public class FitnessLevelManager {
    public static final double REQUIRED_COMPLETION_RATE = 0.8;

    private FitnessLevel currentLevel;
    private double completionRate;
    private int sessionsCompleted;

    public FitnessLevelManager(FitnessLevel currentLevel) {
        this.currentLevel = currentLevel;
    }

    /** True when the user has met the requirements of the current level. */
    public boolean checkFitnessLevel(WorkoutHistory history, LocalDate since) {
        completionRate = history.getCompletionRate(since);
        sessionsCompleted = history.countStatus(WorkoutStatus.DONE, since);
        return !currentLevel.isHighest()
                && sessionsCompleted >= currentLevel.getSessionsToAdvance()
                && completionRate >= REQUIRED_COMPLETION_RATE;
    }

    public FitnessLevel promoteLevel() {
        currentLevel = currentLevel.next();
        return currentLevel;
    }

    public FitnessLevel getCurrentLevel() { return currentLevel; }
    public double getCompletionRate() { return completionRate; }
    public int getSessionsCompleted() { return sessionsCompleted; }

    public int getSessionsRequired() {
        return currentLevel.getSessionsToAdvance();
    }

    public double getSessionProgress() {
        int required = getSessionsRequired();
        return required == 0 ? 1 : Math.min(1, (double) sessionsCompleted / required);
    }
}
