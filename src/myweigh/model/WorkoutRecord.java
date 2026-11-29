package myweigh.model;

import java.io.Serializable;
import java.time.LocalDate;

/** One entry in the workout history. */
public class WorkoutRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private final LocalDate workoutDate;
    private final String workoutName;
    private final String details;
    private final int durationMinutes;
    private final WorkoutStatus status;

    public WorkoutRecord(LocalDate workoutDate, String workoutName, String details, int durationMinutes, WorkoutStatus status) {
        this.workoutDate = workoutDate;
        this.workoutName = workoutName;
        this.details = details;
        this.durationMinutes = durationMinutes;
        this.status = status;
    }

    public LocalDate getWorkoutDate() { return workoutDate; }
    public String getWorkoutName() { return workoutName; }
    public String getDetails() { return details; }
    public int getDurationMinutes() { return durationMinutes; }
    public WorkoutStatus getStatus() { return status; }

    public boolean matches(LocalDate date, String name) {
        return workoutDate.equals(date) && workoutName.equals(name);
    }
}
