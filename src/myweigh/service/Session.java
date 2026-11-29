package myweigh.service;

import myweigh.model.ExerciseLibrary;
import myweigh.model.FitnessLevel;
import myweigh.model.FitnessLevelManager;
import myweigh.model.FitnessPlan;
import myweigh.model.RehabPatient;
import myweigh.model.ScheduledActivity;
import myweigh.model.User;
import myweigh.model.Workout;
import myweigh.model.WorkoutHistory;
import myweigh.model.WorkoutRecord;
import myweigh.model.WorkoutStatus;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/** The signed-in user's session: coordinates the model and services for the UI. */
public class Session {
    private final UserManager userManager;
    private final ExerciseLibrary library;
    private final RecommendationEngine engine;
    private User currentUser;
    private Runnable changeListener;

    /** Result of marking a workout complete. */
    public static class CompletionResult {
        private final boolean promoted;
        private final FitnessLevel newLevel;
        private final boolean painWarning;

        CompletionResult(boolean promoted, FitnessLevel newLevel, boolean painWarning) {
            this.promoted = promoted;
            this.newLevel = newLevel;
            this.painWarning = painWarning;
        }

        public boolean isPromoted() { return promoted; }
        public FitnessLevel getNewLevel() { return newLevel; }
        public boolean isPainWarning() { return painWarning; }
    }

    public Session(UserManager userManager, ExerciseLibrary library) {
        this.userManager = userManager;
        this.library = library;
        this.engine = new RecommendationEngine(library);
    }

    public UserManager getUserManager() { return userManager; }
    public ExerciseLibrary getLibrary() { return library; }
    public RecommendationEngine getEngine() { return engine; }
    public User getCurrentUser() { return currentUser; }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public void setChangeListener(Runnable listener) {
        this.changeListener = listener;
    }

    public void login(User user) {
        currentUser = user;
        prepareToday();
    }

    public void logout() {
        save();
        currentUser = null;
        changeListener = null;
    }

    public void deleteCurrentUser() {
        userManager.deleteUser(currentUser);
        currentUser = null;
        changeListener = null;
    }

    /** Records missed activities and extends the monthly schedule when needed. */
    public void prepareToday() {
        LocalDate today = LocalDate.now();
        recordMissedActivities(today);
        FitnessPlan plan = currentUser.getFitnessPlan();
        if (!plan.covers(today) || !plan.covers(today.plusDays(7))) {
            engine.applyPlan(currentUser, today);
        }
        save();
    }

    private void recordMissedActivities(LocalDate today) {
        WorkoutHistory history = currentUser.getWorkoutHistory();
        for (Map.Entry<LocalDate, List<Workout>> e : currentUser.getFitnessPlan().getSchedule().entrySet()) {
            if (!e.getKey().isBefore(today)) {
                break;
            }
            for (Workout w : e.getValue()) {
                if (history.completionStatus(e.getKey(), w.getWorkoutName()) == null) {
                    history.recordWorkoutHistory(new WorkoutRecord(e.getKey(), w.getWorkoutName(), w.getSummary(),
                            w.getDurationMinutes(), WorkoutStatus.MISSED));
                }
            }
        }
        for (ScheduledActivity a : currentUser.getSchedule()) {
            if (a.getDate().isBefore(today) && !a.isCompleted()
                    && history.completionStatus(a.getDate(), a.getTitle()) == null) {
                history.recordWorkoutHistory(new WorkoutRecord(a.getDate(), a.getTitle(),
                        "Scheduled activity • " + a.getDurationMinutes() + " mins", a.getDurationMinutes(), WorkoutStatus.MISSED));
            }
        }
    }

    /** Marks a workout complete: history, progressive load, pain check and level advancement. */
    public CompletionResult completeWorkout(Workout workout, double weightUsed, int amountDone, Integer painLevel) {
        LocalDate today = LocalDate.now();
        User user = currentUser;
        user.getWorkoutHistory().recordWorkoutHistory(new WorkoutRecord(workout.getDate(), workout.getWorkoutName(),
                workout.getSummary(), workout.getDurationMinutes(), WorkoutStatus.DONE));
        user.getLoadTracker().trackProgressiveLoad(workout.getWorkoutName(), weightUsed, amountDone, workout.getDate());

        boolean painWarning = false;
        if (painLevel != null && user.requiresPainCheck()) {
            ((RehabPatient) user).recordPainLevel(painLevel, "After " + workout.getWorkoutName(), today);
            painWarning = painLevel > RehabPatient.SAFE_PAIN_LIMIT;
        }

        boolean promoted = false;
        FitnessLevelManager levelManager = new FitnessLevelManager(user.getFitnessLevel());
        if (levelManager.checkFitnessLevel(user.getWorkoutHistory(), user.getLevelStartDate())) {
            user.setFitnessLevel(levelManager.promoteLevel());
            user.setLevelStartDate(today.plusDays(1));
            promoted = true;
        }
        // Upcoming days pick up new loads, pain adjustments or the new level.
        engine.applyPlan(user, today.plusDays(1));
        save();
        notifyChanged();
        return new CompletionResult(promoted, user.getFitnessLevel(), painWarning);
    }

    /** Manual advancement check; returns the new level or null. */
    public FitnessLevel checkAdvancement() {
        FitnessLevelManager levelManager = new FitnessLevelManager(currentUser.getFitnessLevel());
        if (!levelManager.checkFitnessLevel(currentUser.getWorkoutHistory(), currentUser.getLevelStartDate())) {
            return null;
        }
        LocalDate today = LocalDate.now();
        currentUser.setFitnessLevel(levelManager.promoteLevel());
        currentUser.setLevelStartDate(today.plusDays(1));
        engine.applyPlan(currentUser, today.plusDays(1));
        save();
        notifyChanged();
        return currentUser.getFitnessLevel();
    }

    public boolean recordPain(int level, String note) {
        RehabPatient patient = (RehabPatient) currentUser;
        patient.recordPainLevel(level, note, LocalDate.now());
        regeneratePlan();
        return level > RehabPatient.SAFE_PAIN_LIMIT;
    }

    public void setActivityCompleted(ScheduledActivity activity, boolean completed) {
        activity.setCompleted(completed);
        WorkoutHistory history = currentUser.getWorkoutHistory();
        if (completed) {
            history.recordWorkoutHistory(new WorkoutRecord(activity.getDate(), activity.getTitle(),
                    "Scheduled activity • " + activity.getDurationMinutes() + " mins",
                    activity.getDurationMinutes(), WorkoutStatus.LOGGED));
        } else {
            history.removeRecord(activity.getDate(), activity.getTitle());
        }
        save();
        notifyChanged();
    }

    public void saveActivity(ScheduledActivity activity) {
        currentUser.addActivity(activity);
        save();
        notifyChanged();
    }

    public void deleteActivity(ScheduledActivity activity) {
        currentUser.removeActivity(activity);
        currentUser.getWorkoutHistory().removeRecord(activity.getDate(), activity.getTitle());
        save();
        notifyChanged();
    }

    public void logWater(int deltaGlasses) {
        currentUser.getFitnessPlan().trackWater(LocalDate.now(), deltaGlasses);
        save();
        notifyChanged();
    }

    public void logCalories(int deltaKcal) {
        currentUser.getFitnessPlan().logCalories(LocalDate.now(), deltaKcal);
        save();
        notifyChanged();
    }

    public void clearCalories() {
        currentUser.getFitnessPlan().clearCalories(LocalDate.now());
        save();
        notifyChanged();
    }

    public void logWeight(double weight) {
        currentUser.logWeight(weight, LocalDate.now());
        regeneratePlan();
    }

    public void setCustomDuration(String exerciseName, int minutes) {
        currentUser.getFitnessPlan().setCustomDuration(exerciseName, minutes);
        regeneratePlan();
    }

    public void clearCustomDuration(String exerciseName) {
        currentUser.getFitnessPlan().clearCustomDuration(exerciseName);
        regeneratePlan();
    }

    public void updateEquipment(Collection<String> equipment) {
        currentUser.getEquipment().setAvailable(equipment);
        regeneratePlan();
    }

    /** Rebuilds the plan from today (after profile, goal or equipment changes). */
    public void regeneratePlan() {
        engine.applyPlan(currentUser, LocalDate.now());
        save();
        notifyChanged();
    }

    public void save() {
        userManager.save();
    }

    public void notifyChanged() {
        if (changeListener != null) {
            changeListener.run();
        }
    }
}