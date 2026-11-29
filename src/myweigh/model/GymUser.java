package myweigh.model;

import myweigh.service.RecommendationEngine;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Gym Enthusiast. Beginners get a balanced monthly muscle-group rotation;
 * intermediate and advanced users choose a target muscle group.
 */
public class GymUser extends User {
    private static final long serialVersionUID = 1L;

    public GymUser(String fullName, String email, String passwordHash) {
        super(fullName, email, passwordHash);
        setFocusArea(getDefaultFocus());
    }

    public GymUser(User other) {
        super(other);
    }

    @Override
    public UserCategory getCategory() {
        return UserCategory.GYM_ENTHUSIAST;
    }

    @Override
    public String getFocusLabel() {
        return "Target Muscle";
    }

    @Override
    public String[] getFocusOptions() {
        return ExerciseLibrary.MUSCLE_GROUPS.clone();
    }

    @Override
    public boolean isFocusSelectable() {
        return getFitnessLevel() != FitnessLevel.BEGINNER;
    }

    @Override
    public String getFocusDisplay() {
        return isFocusSelectable() ? getFocusArea() : "Monthly muscle rotation";
    }

    @Override
    public double getActivityBonus() {
        return 0.0;
    }

    @Override
    public int getHydrationBonus() {
        return 1;
    }

    @Override
    public List<Workout> generateWorkoutPlan(LocalDate date, RecommendationEngine engine) {
        int count = getFitnessLevel().getExercisesPerDay();
        final String group = isFocusSelectable() ? getFocusArea() : engine.assignMuscleRotation(this, date);
        long seed = date.toEpochDay();
        List<Exercise> picks = new ArrayList<>();
        int mainCount = "Core".equals(group) ? count : count - 1;
        engine.fill(picks, e -> e.isGymExercise() && group.equals(e.getMuscleGroup()), getEquipment(), mainCount, seed);
        engine.fill(picks, e -> e.isGymExercise() && "Core".equals(e.getMuscleGroup()), getEquipment(), count, seed + 7);
        engine.fill(picks, Exercise::isGymExercise, getEquipment(), count, seed + 13);
        return engine.buildWorkouts(this, picks, date);
    }

    @Override
    public String getDayLabel(LocalDate date, RecommendationEngine engine) {
        return isFocusSelectable() ? getFocusArea() + " Focus" : engine.assignMuscleRotation(this, date) + " Day";
    }

    @Override
    public String describePlan() {
        if (isFocusSelectable()) {
            return "Gym Enthusiast program (" + getFitnessLevel().getLabel() + ")\n"
                    + "Target muscle group: " + getFocusArea() + ", with a core finisher each session. "
                    + "Suggested dumbbell weights increase as you hit your target reps.";
        }
        return "Gym Enthusiast program (Beginner)\n"
                + "Balanced monthly muscle-group rotation: Legs, Chest, Back, Core, Shoulders and Arms. "
                + "Reach Intermediate to choose your own target muscle group.";
    }
}
