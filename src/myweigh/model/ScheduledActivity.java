package myweigh.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

/** A user-scheduled fitness activity (Activity Scheduler). */
public class ScheduledActivity implements Serializable {
    private static final long serialVersionUID = 1L;

    private String title;
    private LocalDate date;
    private LocalTime time;
    private int durationMinutes;
    private String notes;
    private boolean completed;

    public ScheduledActivity(String title, LocalDate date, LocalTime time, int durationMinutes, String notes) {
        setTitle(title);
        setDate(date);
        setTime(time);
        setDurationMinutes(durationMinutes);
        setNotes(notes);
    }

    public String getTitle() { return title; }
    public LocalDate getDate() { return date; }
    public LocalTime getTime() { return time; }
    public int getDurationMinutes() { return durationMinutes; }
    public String getNotes() { return notes; }
    public boolean isCompleted() { return completed; }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Activity name is required.");
        }
        if (title.trim().length() > 60) {
            throw new IllegalArgumentException("Activity name must be 60 characters or fewer.");
        }
        this.title = title.trim();
    }

    public void setDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Date is required.");
        }
        this.date = date;
    }

    public void setTime(LocalTime time) {
        if (time == null) {
            throw new IllegalArgumentException("Time is required.");
        }
        this.time = time;
    }

    public void setDurationMinutes(int minutes) {
        if (minutes < 1 || minutes > 600) {
            throw new IllegalArgumentException("Duration must be between 1 and 600 minutes.");
        }
        this.durationMinutes = minutes;
    }

    public void setNotes(String notes) {
        this.notes = notes == null ? "" : notes.trim();
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}
