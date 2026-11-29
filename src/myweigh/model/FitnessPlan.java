package myweigh.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

/** Combines the workout schedule, calorie and hydration targets, intake logs and progress. */
public class FitnessPlan implements Serializable {
    private static final long serialVersionUID = 1L;

    private final TreeMap<LocalDate, List<Workout>> workoutSchedule = new TreeMap<>();
    private final Map<LocalDate, Integer> waterIntake = new HashMap<>();
    private final Map<LocalDate, Integer> calorieIntake = new HashMap<>();
    private final Map<String, Integer> customDurations = new HashMap<>();
    private int dailyCalories;
    private int waterTargetGlasses;
    private double progressRate;

    /** Replaces the schedule from the given date onward; earlier days are kept as history. */
    public void updatePlan(Map<LocalDate, List<Workout>> newSchedule, int dailyCalories, int waterTarget, LocalDate from) {
        workoutSchedule.tailMap(from, true).clear();
        for (Map.Entry<LocalDate, List<Workout>> e : newSchedule.entrySet()) {
            if (!e.getKey().isBefore(from)) {
                workoutSchedule.put(e.getKey(), e.getValue());
            }
        }
        this.dailyCalories = dailyCalories;
        this.waterTargetGlasses = waterTarget;
    }

    public List<Workout> getWorkoutsFor(LocalDate date) {
        List<Workout> list = workoutSchedule.get(date);
        return list == null ? Collections.<Workout>emptyList() : Collections.unmodifiableList(list);
    }

    public boolean covers(LocalDate date) {
        return workoutSchedule.containsKey(date);
    }

    public boolean isRestDay(LocalDate date) {
        return covers(date) && workoutSchedule.get(date).isEmpty();
    }

    public NavigableMap<LocalDate, List<Workout>> getSchedule() {
        return Collections.unmodifiableNavigableMap(workoutSchedule);
    }

    /** Next date (after the given one) that has workouts, or null. */
    public LocalDate nextWorkoutDate(LocalDate after) {
        for (Map.Entry<LocalDate, List<Workout>> e : workoutSchedule.tailMap(after, false).entrySet()) {
            if (!e.getValue().isEmpty()) {
                return e.getKey();
            }
        }
        return null;
    }

    /** Adds (or removes, with a negative value) glasses of water for the day. */
    public int trackWater(LocalDate date, int deltaGlasses) {
        int value = Math.max(0, Math.min(40, getWaterIntake(date) + deltaGlasses));
        waterIntake.put(date, value);
        return value;
    }

    public int getWaterIntake(LocalDate date) {
        Integer v = waterIntake.get(date);
        return v == null ? 0 : v;
    }

    public int logCalories(LocalDate date, int deltaKcal) {
        int value = Math.max(0, Math.min(15000, getCalories(date) + deltaKcal));
        calorieIntake.put(date, value);
        return value;
    }

    public void clearCalories(LocalDate date) {
        calorieIntake.remove(date);
    }

    public int getCalories(LocalDate date) {
        Integer v = calorieIntake.get(date);
        return v == null ? 0 : v;
    }

    public void setCustomDuration(String exerciseName, int minutes) {
        if (minutes < 1 || minutes > 180) {
            throw new IllegalArgumentException("Duration must be between 1 and 180 minutes.");
        }
        customDurations.put(exerciseName, minutes);
    }

    public Integer getCustomDuration(String exerciseName) {
        return customDurations.get(exerciseName);
    }

    public void clearCustomDuration(String exerciseName) {
        customDurations.remove(exerciseName);
    }

    public Map<String, Integer> getCustomDurations() {
        return Collections.unmodifiableMap(customDurations);
    }

    /** Recalculates goal progress from 0 (start) to 1 (target reached). */
    public double updateProgress(double startWeight, double currentWeight, double targetWeight) {
        if (Math.abs(startWeight - targetWeight) < 0.01) {
            progressRate = Math.abs(currentWeight - targetWeight) <= 1 ? 1 : 0;
        } else {
            double rate = (startWeight - currentWeight) / (startWeight - targetWeight);
            progressRate = Math.max(0, Math.min(1, rate));
        }
        return progressRate;
    }

    public int getDailyCalories() { return dailyCalories; }
    public int getWaterTargetGlasses() { return waterTargetGlasses; }
    public double getProgressRate() { return progressRate; }

    /** Plan overview; the category-specific part comes from the user (polymorphism). */
    public String showFitnessPlan(User user) {
        return user.describePlan() + "\n\n"
                + "Daily calorie target: " + String.format("%,d", dailyCalories) + " kcal\n"
                + "Hydration target: " + waterTargetGlasses + " glasses (250 ml) per day\n"
                + "Training days per week: " + user.getWorkoutDaysPerWeek() + "\n"
                + "Fitness level: " + user.getFitnessLevel().getLabel() + "\n"
                + "Weight goal progress: " + Math.round(progressRate * 100) + "%";
    }
}
