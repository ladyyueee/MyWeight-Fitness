package myweigh.model;

import myweigh.service.RecommendationEngine;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Athlete. Alternates sport-specific drill days with strength days for the chosen sport. */
public class Athlete extends User {
    private static final long serialVersionUID = 1L;

    public Athlete(String fullName, String email, String passwordHash) {
        super(fullName, email, passwordHash);
        setFocusArea(getDefaultFocus());
    }

    public Athlete(User other) {
        super(other);
    }

    @Override
    public UserCategory getCategory() {
        return UserCategory.ATHLETE;
    }

    @Override
    public String getFocusLabel() {
        return "Sport";
    }

    @Override
    public String[] getFocusOptions() {
        return ExerciseLibrary.SPORTS.clone();
    }

    @Override
    public boolean isFocusSelectable() {
        return true;
    }

    @Override
    public double getActivityBonus() {
        return 0.15;
    }

    @Override
    public int getHydrationBonus() {
        return 2;
    }

    @Override
    public List<Workout> generateWorkoutPlan(LocalDate date, RecommendationEngine engine) {
        int count = getFitnessLevel().getExercisesPerDay();
        final String sport = getFocusArea();
        long seed = date.toEpochDay();
        List<Exercise> picks = new ArrayList<>();
        if (isDrillDay(date, engine)) {
            engine.fill(picks, e -> !e.isGymExercise() && e.supportsSport(sport), getEquipment(), count - 1, seed);
            engine.fill(picks, e -> e.isGymExercise() && "Core".equals(e.getMuscleGroup()), getEquipment(), count, seed + 3);
        } else {
            engine.fill(picks, e -> e.isGymExercise() && e.supportsSport(sport), getEquipment(), count - 1, seed);
            engine.fill(picks, e -> !e.isGymExercise() && e.supportsSport(sport), getEquipment(), count, seed + 5);
        }
        engine.fill(picks, e -> e.supportsSport(sport)
                || (e.isGymExercise() && "Legs".equals(e.getMuscleGroup())), getEquipment(), count, seed + 11);
        return engine.buildWorkouts(this, picks, date);
    }

    private boolean isDrillDay(LocalDate date, RecommendationEngine engine) {
        return engine.trainingDayIndex(this, date) % 2 == 0;
    }

    @Override
    public String getDayLabel(LocalDate date, RecommendationEngine engine) {
        return isDrillDay(date, engine) ? getFocusArea() + " Drills" : "Strength & Conditioning";
    }

    @Override
    public String describePlan() {
        return "Athlete program (" + getFitnessLevel().getLabel() + ")\n"
                + "Sport: " + getFocusArea() + ". Training days alternate between sport-specific drills "
                + "(speed, agility and power) and strength work chosen for " + getFocusArea() + ".";
    }
}
