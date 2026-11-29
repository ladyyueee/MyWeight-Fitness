package myweigh.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Locale;

/** One recommended exercise on a given day, with sets, reps, duration and suggested weight. */
public class Workout implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Exercise exercise;
    private final LocalDate date;
    private int sets;
    private int amount;
    private int durationMinutes;
    private double suggestedWeight;
    private boolean customDuration;

    public Workout(Exercise exercise, LocalDate date, int sets, int amount, int durationMinutes, double suggestedWeight) {
        this.exercise = exercise;
        this.date = date;
        setSets(sets);
        setAmount(amount);
        this.durationMinutes = Math.max(1, durationMinutes);
        this.suggestedWeight = suggestedWeight;
    }

    /** Builds the base prescription for an exercise at the user's fitness level. */
    public static Workout generateWorkout(Exercise ex, LocalDate date, FitnessLevel level) {
        int sets = ex.getBaseSets() + (level == FitnessLevel.ADVANCED ? 1 : 0);
        int amount = Math.max(1, (int) Math.round(ex.getBaseAmount() * level.getIntensity()));
        int minutes = ex.getBaseMinutes() + level.ordinal() * 2;
        double weight = ex.isWeighted() ? roundToHalf(ex.getStartWeightKg() * level.getIntensity()) : 0;
        return new Workout(ex, date, sets, amount, minutes, weight);
    }

    public Exercise getExercise() { return exercise; }
    public LocalDate getDate() { return date; }
    public String getWorkoutName() { return exercise.getName(); }
    public String getEquipment() { return exercise.getEquipmentText(); }
    public int getSets() { return sets; }
    public int getAmount() { return amount; }
    public int getDurationMinutes() { return durationMinutes; }
    public double getSuggestedWeight() { return suggestedWeight; }
    public boolean isCustomDuration() { return customDuration; }

    public void setSets(int sets) {
        if (sets < 1) {
            throw new IllegalArgumentException("Sets must be at least 1.");
        }
        this.sets = sets;
    }

    public void setAmount(int amount) {
        if (amount < 1) {
            throw new IllegalArgumentException("Reps or seconds must be at least 1.");
        }
        this.amount = amount;
    }

    public void setSuggestedWeight(double weight) {
        this.suggestedWeight = Math.max(0, roundToHalf(weight));
    }

    /** User-chosen duration; the rest of the recommendation stays the same. */
    public void setDuration(int minutes) {
        if (minutes < 1 || minutes > 180) {
            throw new IllegalArgumentException("Duration must be between 1 and 180 minutes.");
        }
        this.durationMinutes = minutes;
        this.customDuration = true;
    }

    /** System-side duration change (e.g. reduced intensity); not marked as custom. */
    public void scaleDuration(int minutes) {
        this.durationMinutes = Math.max(1, minutes);
    }

    /** e.g. "sets: 3   reps: 15   duration: 15 mins" */
    public String displayWorkout() {
        return "sets: " + sets + "   " + exercise.getType().getShortLabel() + ": "
                + exercise.getType().format(amount) + "   duration: " + durationMinutes + " mins";
    }

    /** e.g. "3 sets • 15 reps • 15 mins" */
    public String getSummary() {
        String amountText = exercise.getType() == ExerciseType.REPS ? amount + " reps"
                : exercise.getType() == ExerciseType.HOLD ? amount + "s hold" : amount + "s";
        return sets + (sets == 1 ? " set • " : " sets • ") + amountText + " • " + durationMinutes + " mins";
    }

    public static double roundToHalf(double v) {
        return Math.round(v * 2) / 2.0;
    }

    public static String formatWeight(double v) {
        if (Math.abs(v - Math.round(v)) < 0.01) {
            return String.valueOf(Math.round(v));
        }
        return String.format(Locale.US, "%.1f", v);
    }
}
