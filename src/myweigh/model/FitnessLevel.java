package myweigh.model;

/** Fitness levels with the values the recommendation engine uses. */
public enum FitnessLevel {
    BEGINNER("Beginner", "New to exercise, less than 6 months of training", 1.375, 1.0, 4, 3, 30),
    INTERMEDIATE("Intermediate", "Moderately active, 6 months to 1 year of consistent training", 1.55, 1.25, 5, 4, 60),
    ADVANCED("Advanced", "Very active, more than 1 year of consistent training", 1.725, 1.5, 6, 5, 0);

    private final String label;
    private final String description;
    private final double activityFactor;
    private final double intensity;
    private final int exercisesPerDay;
    private final int defaultDaysPerWeek;
    private final int sessionsToAdvance;

    FitnessLevel(String label, String description, double activityFactor, double intensity,
                 int exercisesPerDay, int defaultDaysPerWeek, int sessionsToAdvance) {
        this.label = label;
        this.description = description;
        this.activityFactor = activityFactor;
        this.intensity = intensity;
        this.exercisesPerDay = exercisesPerDay;
        this.defaultDaysPerWeek = defaultDaysPerWeek;
        this.sessionsToAdvance = sessionsToAdvance;
    }

    public String getLabel() { return label; }
    public String getDescription() { return description; }
    public double getActivityFactor() { return activityFactor; }
    public double getIntensity() { return intensity; }
    public int getExercisesPerDay() { return exercisesPerDay; }
    public int getDefaultDaysPerWeek() { return defaultDaysPerWeek; }
    /** Completed exercises required at this level before promotion. */
    public int getSessionsToAdvance() { return sessionsToAdvance; }

    public boolean isHighest() {
        return this == ADVANCED;
    }

    public FitnessLevel next() {
        return isHighest() ? this : values()[ordinal() + 1];
    }

    @Override
    public String toString() {
        return label;
    }
}
