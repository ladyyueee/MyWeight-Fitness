package myweigh.model;

import java.io.Serializable;
import java.time.LocalDate;

/** One progressive-load entry: what the user lifted/did this time compared with last time. */
public class LoadRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private final LocalDate date;
    private final String exerciseName;
    private final double previousWeight;
    private final double currentWeight;
    private final int previousReps;
    private final int currentReps;

    public LoadRecord(LocalDate date, String exerciseName, double previousWeight, double currentWeight,
                      int previousReps, int currentReps) {
        this.date = date;
        this.exerciseName = exerciseName;
        this.previousWeight = previousWeight;
        this.currentWeight = currentWeight;
        this.previousReps = previousReps;
        this.currentReps = currentReps;
    }

    public LocalDate getDate() { return date; }
    public String getExerciseName() { return exerciseName; }
    public double getPreviousWeight() { return previousWeight; }
    public double getCurrentWeight() { return currentWeight; }
    public int getPreviousReps() { return previousReps; }
    public int getCurrentReps() { return currentReps; }
}
