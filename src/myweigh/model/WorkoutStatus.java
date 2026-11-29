package myweigh.model;

/** Status of an entry in the workout history. */
public enum WorkoutStatus {
    DONE("Done"),
    MISSED("Missed"),
    LOGGED("Logged");

    private final String label;

    WorkoutStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
