package myweigh.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The workout equipment the user has available. Bodyweight exercises are always available. */
public class Equipment implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String[] ALL = {
            "Dumbbells", "Bench", "Resistance Bands", "Barbell",
            "Pull-Up Bar", "Kettlebell", "Medicine Ball", "Jump Rope"
    };

    private static final Map<String, String> GUIDE = new HashMap<>();

    static {
        GUIDE.put("Dumbbells", "Grip the handle firmly in the center and keep your wrists straight. Lift with control, never drop dumbbells from height, and start light before increasing the weight.");
        GUIDE.put("Bench", "Check that the bench is stable and locked at the chosen angle before use. Keep your feet flat on the floor for balance.");
        GUIDE.put("Resistance Bands", "Inspect bands for tears before each use. Anchor them securely and control the return so the band does not snap back.");
        GUIDE.put("Barbell", "Load plates evenly and secure them with collars. Use a rack and a spotter for squats and bench presses.");
        GUIDE.put("Pull-Up Bar", "Make sure the bar is securely mounted and can hold your weight. Grip fully around the bar and avoid swinging.");
        GUIDE.put("Kettlebell", "Hinge from the hips, not the lower back. Keep the kettlebell close and keep a firm grip throughout the swing.");
        GUIDE.put("Medicine Ball", "Choose a weight you can throw explosively. Slam on a flat surface and keep your face clear on the bounce.");
        GUIDE.put("Jump Rope", "Adjust the length so the handles reach your armpits when standing on the middle of the rope. Jump on a forgiving surface.");
    }

    private final List<String> available = new ArrayList<>();

    public void addEquipment(String name) {
        if (!GUIDE.containsKey(name)) {
            throw new IllegalArgumentException("Unknown equipment: " + name);
        }
        if (!available.contains(name)) {
            available.add(name);
        }
    }

    public void removeEquipment(String name) {
        available.remove(name);
    }

    public void setAvailable(Collection<String> names) {
        available.clear();
        for (String n : names) {
            addEquipment(n);
        }
    }

    public List<String> viewEquipment() {
        return Collections.unmodifiableList(available);
    }

    public boolean isAvailable(String name) {
        return available.contains(name);
    }

    /** True when every piece of required equipment is available (empty = bodyweight). */
    public boolean hasAll(String[] required) {
        for (String r : required) {
            if (!available.contains(r)) {
                return false;
            }
        }
        return true;
    }

    public static String getGuide(String name) {
        String g = GUIDE.get(name);
        return g == null ? "No guide available." : g;
    }
}
