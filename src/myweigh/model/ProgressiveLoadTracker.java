package myweigh.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Tracks workout progression and recommends gradual increases in weight, reps or hold time. */
public class ProgressiveLoadTracker implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Map<String, List<LoadRecord>> records = new LinkedHashMap<>();

    public LoadRecord trackProgressiveLoad(String exercise, double weightUsed, int repsDone, LocalDate date) {
        List<LoadRecord> list = records.computeIfAbsent(exercise, k -> new ArrayList<>());
        LoadRecord last = list.isEmpty() ? null : list.get(list.size() - 1);
        double previousWeight = last == null ? weightUsed : last.getCurrentWeight();
        int previousReps = last == null ? repsDone : last.getCurrentReps();
        LoadRecord record = new LoadRecord(date, exercise, previousWeight, weightUsed, previousReps, repsDone);
        list.add(record);
        return record;
    }

    /** Next weight: increase when the target reps were reached last time, otherwise repeat. */
    public double recommendNextLoad(String exercise, double defaultWeight, int targetReps) {
        LoadRecord last = getLatest(exercise);
        if (last == null || last.getCurrentWeight() <= 0) {
            return defaultWeight;
        }
        if (last.getCurrentReps() >= targetReps) {
            return last.getCurrentWeight() + increment(last.getCurrentWeight());
        }
        return last.getCurrentWeight();
    }

    /** Next reps/seconds for bodyweight work, capped at double the base target. */
    public int recommendNextReps(String exercise, int targetReps, ExerciseType type) {
        LoadRecord last = getLatest(exercise);
        if (last == null) {
            return targetReps;
        }
        int step = type == ExerciseType.REPS ? 2 : 5;
        if (last.getCurrentReps() >= targetReps) {
            return Math.min(targetReps * 2, Math.max(targetReps, last.getCurrentReps() + step));
        }
        return targetReps;
    }

    public String getRecommendationText(Exercise ex, int targetReps, double defaultWeight) {
        LoadRecord last = getLatest(ex.getName());
        if (last == null) {
            return "No history yet. Complete this exercise to start tracking your progressive load.";
        }
        if (ex.isWeighted()) {
            double next = recommendNextLoad(ex.getName(), defaultWeight, targetReps);
            if (next > last.getCurrentWeight()) {
                return "You reached your target last time. Increase to " + Workout.formatWeight(next) + " kg.";
            }
            return "Stay at " + Workout.formatWeight(next) + " kg until you reach " + targetReps + " reps.";
        }
        String unit = ex.getType() == ExerciseType.REPS ? " reps" : " seconds";
        if (last.getCurrentReps() >= targetReps) {
            int step = ex.getType() == ExerciseType.REPS ? 2 : 5;
            return "Last time: " + last.getCurrentReps() + unit + ". Aim for " + (last.getCurrentReps() + step) + unit + " today.";
        }
        return "Last time: " + last.getCurrentReps() + unit + ". Aim for " + targetReps + unit + " today.";
    }

    public LoadRecord getLatest(String exercise) {
        List<LoadRecord> list = records.get(exercise);
        return list == null || list.isEmpty() ? null : list.get(list.size() - 1);
    }

    public List<LoadRecord> getRecords(String exercise) {
        List<LoadRecord> list = records.get(exercise);
        return list == null ? Collections.<LoadRecord>emptyList() : Collections.unmodifiableList(list);
    }

    public Set<String> getTrackedExercises() {
        return Collections.unmodifiableSet(records.keySet());
    }

    public double getWeightImprovement(String exercise) {
        List<LoadRecord> list = records.get(exercise);
        if (list == null || list.isEmpty()) {
            return 0;
        }
        return list.get(list.size() - 1).getCurrentWeight() - list.get(0).getPreviousWeight();
    }

    public int getRepImprovement(String exercise) {
        List<LoadRecord> list = records.get(exercise);
        if (list == null || list.isEmpty()) {
            return 0;
        }
        return list.get(list.size() - 1).getCurrentReps() - list.get(0).getPreviousReps();
    }

    private static double increment(double weight) {
        return weight < 10 ? 1.0 : 2.5;
    }
}
