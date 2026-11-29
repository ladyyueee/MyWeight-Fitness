package myweigh.model;

import myweigh.service.RecommendationEngine;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Rehabilitation Patient. Gets gentle recovery exercises for a focus area and
 * confirms pain levels; high pain automatically lowers the upcoming intensity.
 */
public class RehabPatient extends User {
    private static final long serialVersionUID = 1L;
    public static final int SAFE_PAIN_LIMIT = 6;

    private final List<PainEntry> painLog = new ArrayList<>();

    public RehabPatient(String fullName, String email, String passwordHash) {
        super(fullName, email, passwordHash);
        setFocusArea(getDefaultFocus());
    }

    public RehabPatient(User other) {
        super(other);
        if (other instanceof RehabPatient) {
            painLog.addAll(((RehabPatient) other).painLog);
        }
    }

    public void recordPainLevel(int level, String note, LocalDate date) {
        painLog.add(new PainEntry(date, level, note));
    }

    public PainEntry getLatestPain() {
        PainEntry latest = null;
        for (PainEntry p : painLog) {
            if (latest == null || !p.getDate().isBefore(latest.getDate())) {
                latest = p;
            }
        }
        return latest;
    }

    /** Pain log, newest first. */
    public List<PainEntry> getPainLog() {
        List<PainEntry> copy = new ArrayList<>(painLog);
        copy.sort(Comparator.comparing(PainEntry::getDate).reversed());
        return copy;
    }

    public boolean isPainAboveSafeLimit() {
        PainEntry p = getLatestPain();
        return p != null && p.getLevel() > SAFE_PAIN_LIMIT
                && ChronoUnit.DAYS.between(p.getDate(), LocalDate.now()) <= 3;
    }

    /** Most recent pain level within 3 days before the date, or -1. */
    private int recentPainFor(LocalDate date) {
        PainEntry best = null;
        for (PainEntry p : painLog) {
            long days = ChronoUnit.DAYS.between(p.getDate(), date);
            if (days >= 0 && days <= 3 && (best == null || !p.getDate().isBefore(best.getDate()))) {
                best = p;
            }
        }
        return best == null ? -1 : best.getLevel();
    }

    @Override
    public boolean requiresPainCheck() {
        return true;
    }

    @Override
    public UserCategory getCategory() {
        return UserCategory.REHAB_PATIENT;
    }

    @Override
    public String getFocusLabel() {
        return "Recovery Focus Area";
    }

    @Override
    public String[] getFocusOptions() {
        return ExerciseLibrary.REHAB_AREAS.clone();
    }

    @Override
    public boolean isFocusSelectable() {
        return true;
    }

    @Override
    public double getActivityBonus() {
        return -0.125;
    }

    @Override
    public int getHydrationBonus() {
        return 0;
    }

    @Override
    public int getRecommendedDaysPerWeek() {
        return 5;
    }

    @Override
    public List<Workout> generateWorkoutPlan(LocalDate date, RecommendationEngine engine) {
        int count = getFitnessLevel().getExercisesPerDay() - 1;
        final String area = getFocusArea();
        long seed = date.toEpochDay();
        List<Exercise> picks = new ArrayList<>();
        engine.fill(picks, e -> e.supportsRehabArea(area), getEquipment(), count, seed);
        engine.fill(picks, Exercise::isRehabExercise, getEquipment(), count, seed + 3);
        List<Workout> workouts = engine.buildWorkouts(this, picks, date);

        int pain = recentPainFor(date);
        for (Workout w : workouts) {
            if (pain > SAFE_PAIN_LIMIT) {
                w.setSets(1);
                w.setAmount(Math.max(1, w.getAmount() / 2));
                w.scaleDuration(Math.max(3, w.getDurationMinutes() / 2));
            } else if (pain >= 4) {
                w.setSets(Math.max(1, w.getSets() - 1));
            }
        }
        return workouts;
    }

    @Override
    public String getDayLabel(LocalDate date, RecommendationEngine engine) {
        return getFocusArea() + " Recovery";
    }

    @Override
    public String describePlan() {
        PainEntry p = getLatestPain();
        String pain = p == null ? "not recorded yet"
                : p.getLevel() + "/10 (" + PainEntry.describe(p.getLevel()) + ")";
        return "Rehabilitation program (" + getFitnessLevel().getLabel() + ")\n"
                + "Recovery focus area: " + getFocusArea() + ". Gentle, low-load exercises with pain-level "
                + "monitoring. Pain above " + SAFE_PAIN_LIMIT + "/10 automatically reduces the next sessions.\n"
                + "Latest pain level: " + pain + ".\n"
                + "This plan does not replace medical advice from your doctor or therapist.";
    }
}
