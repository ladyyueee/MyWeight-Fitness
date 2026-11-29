package myweigh.model;

import java.io.Serializable;
import java.time.LocalDate;

/** A pain level confirmation (0 to 10) from a rehabilitation patient. */
public class PainEntry implements Serializable {
    private static final long serialVersionUID = 1L;

    private final LocalDate date;
    private final int level;
    private final String note;

    public PainEntry(LocalDate date, int level, String note) {
        if (level < 0 || level > 10) {
            throw new IllegalArgumentException("Pain level must be between 0 and 10.");
        }
        this.date = date;
        this.level = level;
        this.note = note == null ? "" : note.trim();
    }

    public LocalDate getDate() { return date; }
    public int getLevel() { return level; }
    public String getNote() { return note; }

    public static String describe(int level) {
        if (level <= 0) {
            return "No pain";
        }
        if (level <= 3) {
            return "Mild";
        }
        if (level <= 6) {
            return "Moderate";
        }
        return "Severe";
    }
}
