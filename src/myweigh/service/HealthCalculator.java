package myweigh.service;

import myweigh.model.GoalType;

/** Health calculations: BMI, daily calorie target and hydration target. */
public final class HealthCalculator {
    public static final int ML_PER_GLASS = 250;

    private HealthCalculator() {
    }

    public static double calculateBMI(double heightCm, double weightKg) {
        if (heightCm <= 0 || weightKg <= 0) {
            throw new IllegalArgumentException("Height and weight must be greater than zero.");
        }
        double meters = heightCm / 100.0;
        return weightKg / (meters * meters);
    }

    public static String bmiCategory(double bmi) {
        if (bmi < 18.5) {
            return "Underweight";
        }
        if (bmi < 25) {
            return "Normal";
        }
        if (bmi < 30) {
            return "Overweight";
        }
        return "Obese";
    }

    /** Basal metabolic rate (Mifflin-St Jeor). */
    public static double bmr(String gender, double weightKg, double heightCm, int age) {
        double base = 10 * weightKg + 6.25 * heightCm - 5 * age;
        return "Female".equalsIgnoreCase(gender) ? base - 161 : base + 5;
    }

    /**
     * Daily calorie target: maintenance calories adjusted for the weight goal.
     * Losing is capped at a 1,000 kcal deficit and gaining at a 500 kcal surplus.
     */
    public static int calculateCalorieTarget(String gender, double weightKg, double heightCm, int age,
                                             double activityFactor, GoalType goal, double targetWeight,
                                             int timeframeWeeks) {
        double maintenance = bmr(gender, weightKg, heightCm, age) * activityFactor;
        double days = Math.max(7, timeframeWeeks * 7);
        double dailyChange = (targetWeight - weightKg) * 7700 / days;
        if (goal == GoalType.LOSE) {
            dailyChange = Math.max(-1000, Math.min(0, dailyChange));
        } else if (goal == GoalType.GAIN) {
            dailyChange = Math.min(500, Math.max(0, dailyChange));
        } else {
            dailyChange = 0;
        }
        double minimum = "Female".equalsIgnoreCase(gender) ? 1200 : 1500;
        double target = Math.max(minimum, maintenance + dailyChange);
        return (int) (Math.round(target / 10.0) * 10);
    }

    public static int waterTargetGlasses(double weightKg, int bonusGlasses) {
        return (int) Math.ceil(weightKg * 35 / ML_PER_GLASS) + bonusGlasses;
    }
}
