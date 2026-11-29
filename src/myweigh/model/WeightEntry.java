package myweigh.model;

import java.io.Serializable;
import java.time.LocalDate;

/** A weight measurement on a given day. */
public class WeightEntry implements Serializable {
    private static final long serialVersionUID = 1L;

    private final LocalDate date;
    private final double weight;

    public WeightEntry(LocalDate date, double weight) {
        this.date = date;
        this.weight = weight;
    }

    public LocalDate getDate() { return date; }
    public double getWeight() { return weight; }
}
