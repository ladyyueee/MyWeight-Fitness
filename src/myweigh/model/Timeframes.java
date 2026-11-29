package myweigh.model;

import java.util.Arrays;
import java.util.List;

/** Goal timeframe options shown to the user, stored as weeks. */
public final class Timeframes {
    private static final List<Integer> WEEKS = Arrays.asList(4, 9, 13, 26, 52);

    private Timeframes() {
    }

    public static List<Integer> options() {
        return WEEKS;
    }

    public static String label(int weeks) {
        switch (weeks) {
            case 4: return "1 month (4 weeks)";
            case 9: return "2 months (9 weeks)";
            case 13: return "3 months (13 weeks)";
            case 26: return "6 months (26 weeks)";
            case 52: return "1 year (52 weeks)";
            default: return weeks + " weeks";
        }
    }

    public static String shortLabel(int weeks) {
        switch (weeks) {
            case 4: return "1 month";
            case 9: return "2 months";
            case 13: return "3 months";
            case 26: return "6 months";
            case 52: return "1 year";
            default: return weeks + " weeks";
        }
    }

    public static String abbreviated(int weeks) {
        switch (weeks) {
            case 4: return "1 mo";
            case 9: return "2 mos";
            case 13: return "3 mos";
            case 26: return "6 mos";
            case 52: return "1 yr";
            default: return weeks + " wks";
        }
    }
}
