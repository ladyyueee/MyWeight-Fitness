package myweigh.service;

import myweigh.model.Equipment;
import myweigh.model.Exercise;
import myweigh.model.ExerciseLibrary;
import myweigh.model.ProgressiveLoadTracker;
import myweigh.model.User;
import myweigh.model.Workout;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.function.Predicate;

/**
 * Adaptive exercise recommendation engine. Builds a 30-day plan by asking each
 * user object (polymorphically) for its workouts, then applies progressive load,
 * custom durations and calorie / hydration targets.
 */
public class RecommendationEngine {
    public static final int PLAN_DAYS = 30;

    private final ExerciseLibrary library;

    public RecommendationEngine(ExerciseLibrary library) {
        this.library = library;
    }

    public ExerciseLibrary getLibrary() {
        return library;
    }

    /** Generates the monthly fitness schedule starting on the given date. */
    public Map<LocalDate, List<Workout>> generateWorkoutPlan(User user, LocalDate start) {
        Map<LocalDate, List<Workout>> schedule = new TreeMap<>();
        for (int i = 0; i < PLAN_DAYS; i++) {
            LocalDate date = start.plusDays(i);
            schedule.put(date, isTrainingDay(user, date)
                    ? user.generateWorkoutPlan(date, this)
                    : new ArrayList<Workout>());
        }
        return schedule;
    }

    /** Regenerates the plan from a date and refreshes calorie and water targets. */
    public void applyPlan(User user, LocalDate from) {
        Map<LocalDate, List<Workout>> schedule = generateWorkoutPlan(user, from);
        int calories = calculateCalorieTarget(user);
        int water = HealthCalculator.waterTargetGlasses(user.getCurrentWeight(), user.getHydrationBonus());
        user.getFitnessPlan().updatePlan(schedule, calories, water, from);
        user.getFitnessPlan().updateProgress(user.getStartWeight(), user.getCurrentWeight(), user.getTargetWeight());
    }

    public int calculateCalorieTarget(User user) {
        return HealthCalculator.calculateCalorieTarget(user.getGender(), user.getCurrentWeight(), user.getHeightCm(),
                user.getAge(), user.getFitnessLevel().getActivityFactor() + user.getActivityBonus(),
                user.getGoalType(), user.getTargetWeight(), user.getTimeframeWeeks());
    }

    public boolean isTrainingDay(User user, LocalDate date) {
        int dow = date.getDayOfWeek().getValue(); // Monday = 1 ... Sunday = 7
        switch (user.getWorkoutDaysPerWeek()) {
            case 2: return dow == 2 || dow == 5;
            case 3: return dow == 1 || dow == 3 || dow == 5;
            case 4: return dow == 1 || dow == 2 || dow == 4 || dow == 5;
            case 5: return dow <= 5;
            case 6: return dow <= 6;
            default: return true;
        }
    }

    /** Number of training days in the month before this date. */
    public int trainingDayIndex(User user, LocalDate date) {
        int index = 0;
        for (LocalDate d = date.withDayOfMonth(1); d.isBefore(date); d = d.plusDays(1)) {
            if (isTrainingDay(user, d)) {
                index++;
            }
        }
        return index;
    }

    /** Balanced monthly rotation through all muscle groups (used for beginners). */
    public String assignMuscleRotation(User user, LocalDate date) {
        String[] groups = ExerciseLibrary.MUSCLE_GROUPS;
        return groups[trainingDayIndex(user, date) % groups.length];
    }

    /** Picks up to {@code count} matching exercises the user has equipment for. */
    public List<Exercise> pickExercises(Predicate<Exercise> filter, Equipment equipment, int count, long seed) {
        List<Exercise> candidates = new ArrayList<>();
        if (count <= 0) {
            return candidates;
        }
        for (Exercise e : library.getAll()) {
            if (filter.test(e) && equipment.hasAll(e.getEquipment())) {
                candidates.add(e);
            }
        }
        Collections.shuffle(candidates, new Random(seed));
        return new ArrayList<>(candidates.subList(0, Math.min(count, candidates.size())));
    }

    /** Adds unique picks to the list until it holds {@code target} exercises. */
    public void fill(List<Exercise> picks, Predicate<Exercise> filter, Equipment equipment, int target, long seed) {
        picks.addAll(pickExercises(filter.and(e -> !picks.contains(e)), equipment, target - picks.size(), seed));
    }

    /** Turns exercises into workouts with progressive load and custom durations applied. */
    public List<Workout> buildWorkouts(User user, List<Exercise> exercises, LocalDate date) {
        List<Workout> workouts = new ArrayList<>();
        ProgressiveLoadTracker tracker = user.getLoadTracker();
        for (Exercise ex : exercises) {
            Workout w = Workout.generateWorkout(ex, date, user.getFitnessLevel());
            if (ex.isWeighted()) {
                w.setSuggestedWeight(tracker.recommendNextLoad(ex.getName(), w.getSuggestedWeight(), w.getAmount()));
            } else {
                w.setAmount(tracker.recommendNextReps(ex.getName(), w.getAmount(), ex.getType()));
            }
            Integer custom = user.getFitnessPlan().getCustomDuration(ex.getName());
            if (custom != null) {
                w.setDuration(custom);
            }
            workouts.add(w);
        }
        return workouts;
    }
}
