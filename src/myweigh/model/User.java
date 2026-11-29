package myweigh.model;

import myweigh.service.HealthCalculator;
import myweigh.service.RecommendationEngine;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Abstract parent of every user category.
 * Encapsulation: all fields are private and validated in setters.
 * Abstraction / polymorphism: each category decides its own focus options,
 * workout generation and plan description.
 */
public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String fullName;
    private String email;
    private String passwordHash;
    private int age = 21;
    private String gender = "Male";
    private double heightCm = 170;
    private double currentWeight = 65;
    private double startWeight = 65;
    private double targetWeight = 65;
    private GoalType goalType = GoalType.MAINTAIN;
    private int timeframeWeeks = 13;
    private LocalDate goalStartDate;
    private FitnessLevel fitnessLevel = FitnessLevel.BEGINNER;
    private LocalDate levelStartDate;
    private String focusArea;
    private int workoutDaysPerWeek;
    private String themeName = "Emerald";
    private boolean notificationsOn = true;

    private final Equipment equipment;
    private final FitnessPlan fitnessPlan;
    private final WorkoutHistory workoutHistory;
    private final ProgressiveLoadTracker loadTracker;
    private final List<WeightEntry> weightLog;
    private final List<ScheduledActivity> schedule;

    protected User(String fullName, String email, String passwordHash) {
        setFullName(fullName);
        setEmail(email);
        this.passwordHash = passwordHash;
        this.goalStartDate = LocalDate.now();
        this.levelStartDate = LocalDate.now();
        this.workoutDaysPerWeek = fitnessLevel.getDefaultDaysPerWeek();
        this.equipment = new Equipment();
        equipment.addEquipment("Dumbbells");
        equipment.addEquipment("Bench");
        equipment.addEquipment("Resistance Bands");
        this.fitnessPlan = new FitnessPlan();
        this.workoutHistory = new WorkoutHistory();
        this.loadTracker = new ProgressiveLoadTracker();
        this.weightLog = new ArrayList<>();
        this.schedule = new ArrayList<>();
    }

    /** Copy constructor used when a user switches category. */
    protected User(User other) {
        this.fullName = other.fullName;
        this.email = other.email;
        this.passwordHash = other.passwordHash;
        this.age = other.age;
        this.gender = other.gender;
        this.heightCm = other.heightCm;
        this.currentWeight = other.currentWeight;
        this.startWeight = other.startWeight;
        this.targetWeight = other.targetWeight;
        this.goalType = other.goalType;
        this.timeframeWeeks = other.timeframeWeeks;
        this.goalStartDate = other.goalStartDate;
        this.fitnessLevel = other.fitnessLevel;
        this.levelStartDate = other.levelStartDate;
        this.focusArea = other.focusArea;
        this.workoutDaysPerWeek = other.workoutDaysPerWeek;
        this.themeName = other.themeName;
        this.notificationsOn = other.notificationsOn;
        this.equipment = other.equipment;
        this.fitnessPlan = other.fitnessPlan;
        this.workoutHistory = other.workoutHistory;
        this.loadTracker = other.loadTracker;
        this.weightLog = other.weightLog;
        this.schedule = other.schedule;
    }

    // ---------- Abstract behavior (implemented differently by each category) ----------

    public abstract UserCategory getCategory();

    /** "Target Muscle", "Sport" or "Recovery Focus Area". */
    public abstract String getFocusLabel();

    public abstract String[] getFocusOptions();

    /** Whether the user may pick their focus (beginner gym users get a rotation instead). */
    public abstract boolean isFocusSelectable();

    /** Added to the fitness level's activity factor in the calorie calculation. */
    public abstract double getActivityBonus();

    /** Extra glasses of water per day for this category. */
    public abstract int getHydrationBonus();

    /** Generates this category's workouts for one training day. */
    public abstract List<Workout> generateWorkoutPlan(LocalDate date, RecommendationEngine engine);

    /** Short title for a training day, e.g. "Legs Day" or "Basketball Drills". */
    public abstract String getDayLabel(LocalDate date, RecommendationEngine engine);

    /** Category-specific plan description used by showFitnessPlan(). */
    public abstract String describePlan();

    // ---------- Shared behavior ----------

    public String getCategoryName() {
        return getCategory().getLabel();
    }

    public boolean requiresPainCheck() {
        return false;
    }

    public String getDefaultFocus() {
        return getFocusOptions()[0];
    }

    public String getFocusDisplay() {
        return focusArea;
    }

    public int getRecommendedDaysPerWeek() {
        return fitnessLevel.getDefaultDaysPerWeek();
    }

    public double calculateBMI() {
        return HealthCalculator.calculateBMI(heightCm, currentWeight);
    }

    public double calculateTargetBMI() {
        return HealthCalculator.calculateBMI(heightCm, targetWeight);
    }

    public String getBmiCategory() {
        return HealthCalculator.bmiCategory(calculateBMI());
    }

    /** Sets a new weight goal starting from the current weight. */
    public void setGoal(GoalType type, double target, int weeks) {
        if (type == null) {
            throw new IllegalArgumentException("Please choose a goal type.");
        }
        if (type == GoalType.MAINTAIN) {
            target = currentWeight;
        } else if (type == GoalType.LOSE && target >= currentWeight) {
            throw new IllegalArgumentException("To lose weight, the target must be below your current weight ("
                    + Workout.formatWeight(currentWeight) + " kg).");
        } else if (type == GoalType.GAIN && target <= currentWeight) {
            throw new IllegalArgumentException("To gain weight, the target must be above your current weight ("
                    + Workout.formatWeight(currentWeight) + " kg).");
        }
        setTargetWeight(target);
        setTimeframeWeeks(weeks);
        this.goalType = type;
        this.startWeight = currentWeight;
        this.goalStartDate = LocalDate.now();
        fitnessPlan.updateProgress(startWeight, currentWeight, targetWeight);
    }

    public LocalDate getGoalDeadline() {
        return goalStartDate.plusWeeks(timeframeWeeks);
    }

    /** Planned change in kg per week (negative when losing). */
    public double getWeeklyGoalKg() {
        return (targetWeight - startWeight) / timeframeWeeks;
    }

    public double getGoalProgress() {
        return fitnessPlan.updateProgress(startWeight, currentWeight, targetWeight);
    }

    /** Records a weight measurement and updates the current weight. */
    public void logWeight(double weight, LocalDate date) {
        setCurrentWeight(weight);
        weightLog.removeIf(e -> e.getDate().equals(date));
        weightLog.add(new WeightEntry(date, weight));
        weightLog.sort(Comparator.comparing(WeightEntry::getDate));
        fitnessPlan.updateProgress(startWeight, currentWeight, targetWeight);
    }

    public void removeWeightEntry(WeightEntry entry) {
        if (weightLog.size() <= 1) {
            throw new IllegalStateException("At least one weight entry is required.");
        }
        weightLog.remove(entry);
        setCurrentWeight(weightLog.get(weightLog.size() - 1).getWeight());
        fitnessPlan.updateProgress(startWeight, currentWeight, targetWeight);
    }

    /** Weight log, newest first. */
    public List<WeightEntry> getWeightLog() {
        List<WeightEntry> copy = new ArrayList<>(weightLog);
        copy.sort(Comparator.comparing(WeightEntry::getDate).reversed());
        return copy;
    }

    public void addActivity(ScheduledActivity activity) {
        if (!schedule.contains(activity)) {
            schedule.add(activity);
        }
    }

    public void removeActivity(ScheduledActivity activity) {
        schedule.remove(activity);
    }

    /** Scheduled activities sorted by date and time. */
    public List<ScheduledActivity> getSchedule() {
        List<ScheduledActivity> copy = new ArrayList<>(schedule);
        copy.sort(Comparator.comparing(ScheduledActivity::getDate).thenComparing(ScheduledActivity::getTime));
        return copy;
    }

    public List<ScheduledActivity> getActivitiesOn(LocalDate date) {
        List<ScheduledActivity> list = new ArrayList<>();
        for (ScheduledActivity a : getSchedule()) {
            if (a.getDate().equals(date)) {
                list.add(a);
            }
        }
        return list;
    }

    public boolean matchesPasswordHash(String hash) {
        return passwordHash != null && passwordHash.equals(hash);
    }

    public String getFirstName() {
        return fullName.trim().split("\\s+")[0];
    }

    public String getInitials() {
        String[] parts = fullName.trim().split("\\s+");
        String initials = parts[0].substring(0, 1);
        if (parts.length > 1) {
            initials += parts[parts.length - 1].substring(0, 1);
        }
        return initials.toUpperCase();
    }

    // ---------- Getters and setters ----------

    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public int getAge() { return age; }
    public String getGender() { return gender; }
    public double getHeightCm() { return heightCm; }
    public double getCurrentWeight() { return currentWeight; }
    public double getStartWeight() { return startWeight; }
    public double getTargetWeight() { return targetWeight; }
    public GoalType getGoalType() { return goalType; }
    public int getTimeframeWeeks() { return timeframeWeeks; }
    public LocalDate getGoalStartDate() { return goalStartDate; }
    public FitnessLevel getFitnessLevel() { return fitnessLevel; }
    public LocalDate getLevelStartDate() { return levelStartDate; }
    public String getFocusArea() { return focusArea; }
    public int getWorkoutDaysPerWeek() { return workoutDaysPerWeek; }
    public String getThemeName() { return themeName; }
    public boolean isNotificationsOn() { return notificationsOn; }
    public Equipment getEquipment() { return equipment; }
    public FitnessPlan getFitnessPlan() { return fitnessPlan; }
    public WorkoutHistory getWorkoutHistory() { return workoutHistory; }
    public ProgressiveLoadTracker getLoadTracker() { return loadTracker; }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (fullName.trim().length() > 60) {
            throw new IllegalArgumentException("Full name must be 60 characters or fewer.");
        }
        this.fullName = fullName.trim();
    }

    public void setEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required.");
        }
        this.email = email.trim().toLowerCase();
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setAge(int age) {
        if (age < 10 || age > 100) {
            throw new IllegalArgumentException("Age must be between 10 and 100.");
        }
        this.age = age;
    }

    public void setGender(String gender) {
        if (!"Male".equals(gender) && !"Female".equals(gender)) {
            throw new IllegalArgumentException("Gender must be Male or Female.");
        }
        this.gender = gender;
    }

    public void setHeightCm(double heightCm) {
        if (heightCm < 100 || heightCm > 250) {
            throw new IllegalArgumentException("Height must be between 100 and 250 cm.");
        }
        this.heightCm = heightCm;
    }

    public void setCurrentWeight(double weight) {
        if (weight < 25 || weight > 300) {
            throw new IllegalArgumentException("Weight must be between 25 and 300 kg.");
        }
        this.currentWeight = weight;
    }

    public void setTargetWeight(double weight) {
        if (weight < 25 || weight > 300) {
            throw new IllegalArgumentException("Target weight must be between 25 and 300 kg.");
        }
        this.targetWeight = weight;
    }

    public void setTimeframeWeeks(int weeks) {
        if (weeks < 1 || weeks > 104) {
            throw new IllegalArgumentException("Timeframe must be between 1 and 104 weeks.");
        }
        this.timeframeWeeks = weeks;
    }

    public void setFitnessLevel(FitnessLevel level) {
        if (level == null) {
            throw new IllegalArgumentException("Fitness level is required.");
        }
        this.fitnessLevel = level;
    }

    public void setLevelStartDate(LocalDate date) {
        this.levelStartDate = date;
    }

    public void setFocusArea(String focus) {
        this.focusArea = Arrays.asList(getFocusOptions()).contains(focus) ? focus : getDefaultFocus();
    }

    public void setWorkoutDaysPerWeek(int days) {
        if (days < 2 || days > 7) {
            throw new IllegalArgumentException("Workout frequency must be between 2 and 7 days per week.");
        }
        this.workoutDaysPerWeek = days;
    }

    public void setThemeName(String themeName) {
        this.themeName = themeName;
    }

    public void setNotificationsOn(boolean on) {
        this.notificationsOn = on;
    }
}
