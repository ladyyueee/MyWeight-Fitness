package myweigh.model;

import java.io.Serializable;
import java.util.Arrays;

/** One exercise in the library, with instructions, target muscles and equipment. */
public class Exercise implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String name;
    private final String muscleGroup;
    private final String targetMuscles;
    private final ExerciseType type;
    private final int baseSets;
    private final int baseAmount;
    private final int baseMinutes;
    private final double startWeightKg;
    private final String[] equipment;
    private final boolean gymExercise;
    private final String[] sports;
    private final String[] rehabAreas;
    private final String instructions;

    public Exercise(String name, String muscleGroup, String targetMuscles, ExerciseType type,
                    int baseSets, int baseAmount, int baseMinutes, double startWeightKg,
                    String[] equipment, boolean gymExercise, String[] sports, String[] rehabAreas,
                    String instructions) {
        this.name = name;
        this.muscleGroup = muscleGroup;
        this.targetMuscles = targetMuscles;
        this.type = type;
        this.baseSets = baseSets;
        this.baseAmount = baseAmount;
        this.baseMinutes = baseMinutes;
        this.startWeightKg = startWeightKg;
        this.equipment = equipment.clone();
        this.gymExercise = gymExercise;
        this.sports = sports.clone();
        this.rehabAreas = rehabAreas.clone();
        this.instructions = instructions;
    }

    public String getName() { return name; }
    public String getMuscleGroup() { return muscleGroup; }
    public String getTargetMuscles() { return targetMuscles; }
    public ExerciseType getType() { return type; }
    public int getBaseSets() { return baseSets; }
    public int getBaseAmount() { return baseAmount; }
    public int getBaseMinutes() { return baseMinutes; }
    public double getStartWeightKg() { return startWeightKg; }
    public String[] getEquipment() { return equipment.clone(); }
    public boolean isGymExercise() { return gymExercise; }
    public String[] getSports() { return sports.clone(); }
    public String[] getRehabAreas() { return rehabAreas.clone(); }
    public String getInstructions() { return instructions; }

    public boolean isWeighted() {
        return startWeightKg > 0;
    }

    public boolean isBodyweight() {
        return equipment.length == 0;
    }

    public boolean isRehabExercise() {
        return !gymExercise && rehabAreas.length > 0;
    }

    public String getEquipmentText() {
        return equipment.length == 0 ? "None (bodyweight)" : String.join(", ", equipment);
    }

    public boolean supportsSport(String sport) {
        return Arrays.asList(sports).contains(sport);
    }

    public boolean supportsRehabArea(String area) {
        return Arrays.asList(rehabAreas).contains(area);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Exercise && ((Exercise) o).name.equals(name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    @Override
    public String toString() {
        return name;
    }
}
