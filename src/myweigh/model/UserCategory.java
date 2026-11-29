package myweigh.model;

/** The three user categories that decide system behavior. */
public enum UserCategory {
    GYM_ENTHUSIAST("Gym Enthusiast", "Personalized routines, weight goals, calorie targets"),
    ATHLETE("Athlete", "Sport specific schedules and performance tracking"),
    REHAB_PATIENT("Rehabilitation Patient", "Recovery exercise with pain level monitoring");

    private final String label;
    private final String description;

    UserCategory(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() { return label; }
    public String getDescription() { return description; }

    @Override
    public String toString() {
        return label;
    }
}
