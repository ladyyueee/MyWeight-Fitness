package myweigh.model;

/** How an exercise is measured: repetitions, a timed hold, or timed work. */
public enum ExerciseType {
    REPS("reps", "Reps completed"),
    HOLD("hold", "Seconds held"),
    TIME("time", "Seconds per set");

    private final String shortLabel;
    private final String inputLabel;

    ExerciseType(String shortLabel, String inputLabel) {
        this.shortLabel = shortLabel;
        this.inputLabel = inputLabel;
    }

    public String getShortLabel() { return shortLabel; }
    public String getInputLabel() { return inputLabel; }

    public String format(int amount) {
        return this == REPS ? String.valueOf(amount) : amount + "s";
    }
}
