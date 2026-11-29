package myweigh.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Records completed, missed and logged activities for progress and consistency monitoring. */
public class WorkoutHistory implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<WorkoutRecord> records = new ArrayList<>();

    /** Adds a record, replacing any earlier record for the same day and workout. */
    public void recordWorkoutHistory(WorkoutRecord record) {
        removeRecord(record.getWorkoutDate(), record.getWorkoutName());
        records.add(record);
    }

    public void removeRecord(LocalDate date, String name) {
        records.removeIf(r -> r.matches(date, name));
    }

    /** All records, newest first. */
    public List<WorkoutRecord> viewHistory() {
        List<WorkoutRecord> sorted = new ArrayList<>(records);
        sorted.sort(Comparator.comparing(WorkoutRecord::getWorkoutDate).reversed()
                .thenComparing(WorkoutRecord::getWorkoutName));
        return sorted;
    }

    /** Records grouped by date, newest date first. */
    public Map<LocalDate, List<WorkoutRecord>> groupByDate(List<WorkoutRecord> list) {
        Map<LocalDate, List<WorkoutRecord>> grouped = new LinkedHashMap<>();
        for (WorkoutRecord r : list) {
            grouped.computeIfAbsent(r.getWorkoutDate(), d -> new ArrayList<>()).add(r);
        }
        return grouped;
    }

    /** Status of a workout on a date, or null when nothing is recorded yet. */
    public WorkoutStatus completionStatus(LocalDate date, String name) {
        for (WorkoutRecord r : records) {
            if (r.matches(date, name)) {
                return r.getStatus();
            }
        }
        return null;
    }

    public boolean isDone(LocalDate date, String name) {
        return completionStatus(date, name) == WorkoutStatus.DONE;
    }

    public int countStatus(WorkoutStatus status, LocalDate since) {
        int count = 0;
        for (WorkoutRecord r : records) {
            if (r.getStatus() == status && (since == null || !r.getWorkoutDate().isBefore(since))) {
                count++;
            }
        }
        return count;
    }

    /** Done / (done + missed) since the given date, from 0 to 1. */
    public double getCompletionRate(LocalDate since) {
        int done = countStatus(WorkoutStatus.DONE, since);
        int missed = countStatus(WorkoutStatus.MISSED, since);
        return done + missed == 0 ? 0 : (double) done / (done + missed);
    }

    /** Consecutive days with at least one completed or logged activity. */
    public int getStreak(LocalDate today) {
        Set<LocalDate> active = new HashSet<>();
        for (WorkoutRecord r : records) {
            if (r.getStatus() != WorkoutStatus.MISSED) {
                active.add(r.getWorkoutDate());
            }
        }
        LocalDate day = active.contains(today) ? today : today.minusDays(1);
        int streak = 0;
        while (active.contains(day)) {
            streak++;
            day = day.minusDays(1);
        }
        return streak;
    }
}
