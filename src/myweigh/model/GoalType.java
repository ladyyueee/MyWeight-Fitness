package myweigh.model;

/** The direction of the user's weight goal. */
public enum GoalType {
    LOSE("Lose", "Lose Weight"),
    MAINTAIN("Maintain", "Maintain Weight"),
    GAIN("Gain", "Gain Weight");

    private final String label;
    private final String display;

    GoalType(String label, String display) {
        this.label = label;
        this.display = display;
    }

    public String getLabel() { return label; }
    public String getDisplay() { return display; }

    @Override
    public String toString() {
        return label;
    }
}
