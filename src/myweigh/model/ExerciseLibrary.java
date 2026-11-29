package myweigh.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Stores and displays exercise information: target muscles, instructions and equipment. */
public class ExerciseLibrary {
    public static final String[] MUSCLE_GROUPS = {"Legs", "Chest", "Back", "Core", "Shoulders", "Arms"};
    public static final String[] SPORTS = {"Basketball", "Volleyball", "Soccer", "Track & Field", "Badminton"};
    public static final String[] REHAB_AREAS = {"Knee", "Shoulder", "Lower Back", "Ankle", "Hip"};

    private static final ExerciseType R = ExerciseType.REPS;
    private static final ExerciseType H = ExerciseType.HOLD;
    private static final ExerciseType T = ExerciseType.TIME;

    private final List<Exercise> exercises = new ArrayList<>();

    public ExerciseLibrary() {
        loadGymExercises();
        loadAthleteDrills();
        loadRehabExercises();
    }

    public List<Exercise> getAll() {
        return Collections.unmodifiableList(exercises);
    }

    /** Returns the exercise with this exact name, or null. */
    public Exercise viewExercise(String name) {
        for (Exercise e : exercises) {
            if (e.getName().equalsIgnoreCase(name)) {
                return e;
            }
        }
        return null;
    }

    /** Finds exercises whose name, muscle group, target muscles or equipment contain the query. */
    public List<Exercise> searchExercise(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Exercise> result = new ArrayList<>();
        for (Exercise e : exercises) {
            String haystack = (e.getName() + " " + e.getMuscleGroup() + " " + e.getTargetMuscles() + " "
                    + e.getEquipmentText()).toLowerCase(Locale.ROOT);
            if (q.isEmpty() || haystack.contains(q)) {
                result.add(e);
            }
        }
        return result;
    }

    /** Returns formatted instructions with target muscles and equipment. */
    public String displayInstructions(String name) {
        Exercise e = viewExercise(name);
        if (e == null) {
            return "Exercise not found.";
        }
        return e.getName() + "\nTarget muscles: " + e.getTargetMuscles()
                + "\nEquipment: " + e.getEquipmentText() + "\n\n" + e.getInstructions();
    }

    public List<String> getCategories() {
        List<String> list = new ArrayList<>(Arrays.asList(MUSCLE_GROUPS));
        list.add("Athletic Drill");
        list.add("Rehabilitation");
        return list;
    }

    private void add(String name, String group, String target, ExerciseType type, int sets, int amount,
                     int minutes, double weight, String equipment, boolean gym, String sports,
                     String rehab, String instructions) {
        exercises.add(new Exercise(name, group, target, type, sets, amount, minutes, weight,
                split(equipment), gym, split(sports), split(rehab), instructions));
    }

    private static String[] split(String csv) {
        if (csv == null || csv.trim().isEmpty()) {
            return new String[0];
        }
        String[] parts = csv.split(",");
        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim();
        }
        return parts;
    }

    private void loadGymExercises() {
        // Legs
        add("Squat", "Legs", "Quadriceps, glutes, hamstrings", R, 3, 15, 15, 0, "", true,
                "Basketball,Volleyball,Soccer,Track & Field,Badminton", "",
                "Stand with feet shoulder-width apart. Push your hips back and bend your knees until your thighs are parallel to the floor, keeping your chest up. Drive through your heels to return to standing.");
        add("Dumbbell Lunge", "Legs", "Quadriceps, glutes", R, 3, 12, 12, 6, "Dumbbells", true,
                "Soccer,Track & Field,Badminton", "",
                "Hold a dumbbell in each hand. Step forward and lower your back knee toward the floor until both knees bend to about 90 degrees. Push through the front heel to return and alternate legs.");
        add("Goblet Squat", "Legs", "Quadriceps, glutes, core", R, 3, 12, 12, 8, "Dumbbells", true,
                "Basketball,Volleyball", "",
                "Hold one dumbbell vertically against your chest. Squat down between your knees keeping your elbows inside the knees, then stand back up.");
        add("Barbell Back Squat", "Legs", "Quadriceps, glutes, lower back", R, 4, 8, 15, 20, "Barbell", true,
                "Track & Field,Soccer", "",
                "Rest the barbell on your upper back. Brace your core, squat until your thighs are parallel, then drive up through your heels. Use a rack or a spotter.");
        add("Step Up", "Legs", "Quadriceps, glutes", R, 3, 12, 10, 0, "Bench", true,
                "Track & Field,Soccer", "Knee",
                "Place one foot on a sturdy bench. Press through that heel to step up fully, then lower with control. Complete all reps before switching legs.");
        add("Glute Bridge", "Legs", "Glutes, hamstrings, lower back", R, 3, 15, 10, 0, "", true,
                "", "Lower Back,Hip,Knee",
                "Lie on your back with knees bent and feet flat. Squeeze your glutes and lift your hips until your body forms a straight line from shoulders to knees. Lower slowly.");
        add("Calf Raise", "Legs", "Calves", R, 3, 15, 8, 0, "", true,
                "Basketball,Volleyball,Track & Field", "Ankle",
                "Stand tall with feet hip-width apart. Rise onto the balls of your feet, pause, and lower your heels slowly. Hold a wall for balance if needed.");

        // Chest
        add("Push Up", "Chest", "Chest, triceps, shoulders", R, 3, 12, 15, 0, "", true,
                "Basketball,Volleyball", "",
                "Start in a plank with hands slightly wider than your shoulders. Lower your chest to just above the floor keeping your body straight, then push back up. Drop to your knees to make it easier.");
        add("Dumbbell Bench Press", "Chest", "Chest, triceps", R, 3, 10, 12, 8, "Dumbbells,Bench", true, "", "",
                "Lie on a bench holding dumbbells above your chest. Lower them to chest level with elbows at about 45 degrees, then press back up until your arms are straight.");
        add("Incline Dumbbell Fly", "Chest", "Upper chest", R, 3, 12, 10, 5, "Dumbbells,Bench", true, "", "",
                "Set the bench to a slight incline. With a soft bend in your elbows, open your arms wide until you feel a stretch in your chest, then bring the dumbbells back together.");
        add("Barbell Bench Press", "Chest", "Chest, triceps, shoulders", R, 4, 8, 15, 20, "Barbell,Bench", true, "", "",
                "Lie on the bench with your eyes under the bar. Lower the bar to mid-chest with control, then press it up. Always use a spotter for heavy sets.");
        add("Band Chest Press", "Chest", "Chest, triceps", R, 3, 15, 10, 0, "Resistance Bands", true, "", "",
                "Anchor the band behind you at chest height. Hold the handles and press forward until your arms are straight, then return slowly.");

        // Back
        add("Dumbbell Bent-Over Row", "Back", "Lats, rhomboids, biceps", R, 3, 12, 12, 8, "Dumbbells", true,
                "Volleyball,Badminton", "",
                "Hinge forward at the hips with a flat back. Pull the dumbbells toward your hips by squeezing your shoulder blades, then lower with control.");
        add("Pull Up", "Back", "Lats, biceps", R, 3, 6, 10, 0, "Pull-Up Bar", true, "Volleyball", "",
                "Hang from the bar with palms facing away. Pull your chest toward the bar by driving your elbows down, then lower to a full hang.");
        add("Band Pull-Apart", "Back", "Rear delts, upper back", R, 3, 15, 8, 0, "Resistance Bands", true,
                "Badminton,Volleyball", "Shoulder",
                "Hold the band in front at shoulder height with straight arms. Pull it apart until it touches your chest, squeezing your shoulder blades, then return.");
        add("Superman Hold", "Back", "Lower back, glutes", H, 3, 20, 8, 0, "", true, "", "Lower Back",
                "Lie face down with arms extended. Lift your arms, chest and legs slightly off the floor and hold, keeping your neck neutral.");
        add("Barbell Deadlift", "Back", "Hamstrings, glutes, back", R, 4, 6, 15, 30, "Barbell", true, "Track & Field", "",
                "Stand with the bar over mid-foot. Hinge and grip the bar, brace your core, and stand up by driving through your legs while keeping the bar close to your body.");
        add("Kettlebell Swing", "Back", "Glutes, hamstrings, back", R, 3, 15, 10, 8, "Kettlebell", true,
                "Track & Field,Soccer", "",
                "Hinge at the hips and swing the kettlebell between your legs. Snap your hips forward to swing it to chest height, keeping your arms relaxed.");

        // Shoulders
        add("Dumbbell Shoulder Press", "Shoulders", "Deltoids, triceps", R, 3, 10, 10, 6, "Dumbbells", true, "Volleyball", "",
                "Hold dumbbells at shoulder height with palms facing forward. Press overhead until your arms are straight, then lower slowly to the start.");
        add("Lateral Raise", "Shoulders", "Side deltoids", R, 3, 12, 8, 3, "Dumbbells", true, "", "",
                "Stand with dumbbells at your sides. Raise your arms out to shoulder height with a slight bend in the elbows, then lower slowly.");
        add("Pike Push Up", "Shoulders", "Deltoids, triceps", R, 3, 10, 10, 0, "", true, "", "",
                "Start in a downward-dog position with hips high. Bend your elbows to lower your head toward the floor, then press back up.");
        add("Band Face Pull", "Shoulders", "Rear delts, rotator cuff", R, 3, 15, 8, 0, "Resistance Bands", true,
                "Badminton", "Shoulder",
                "Anchor the band at face height. Pull it toward your face, separating your hands and pointing your elbows out, then return slowly.");

        // Arms
        add("Dumbbell Bicep Curl", "Arms", "Biceps", R, 3, 12, 8, 5, "Dumbbells", true, "", "",
                "Stand with dumbbells at your sides, palms forward. Curl the weights toward your shoulders keeping your elbows still, then lower slowly.");
        add("Hammer Curl", "Arms", "Biceps, forearms", R, 3, 12, 8, 5, "Dumbbells", true, "Badminton", "",
                "Hold dumbbells with palms facing each other. Curl them up without rotating your wrists, then lower with control.");
        add("Bench Dip", "Arms", "Triceps", R, 3, 12, 8, 0, "Bench", true, "", "",
                "Place your hands on the edge of a bench behind you. Lower your body by bending your elbows to about 90 degrees, then push back up.");
        add("Diamond Push Up", "Arms", "Triceps, chest", R, 3, 10, 8, 0, "", true, "", "",
                "Form a diamond shape with your hands under your chest. Lower your chest to your hands keeping your elbows close, then push up.");
        add("Band Tricep Extension", "Arms", "Triceps", R, 3, 15, 8, 0, "Resistance Bands", true, "", "",
                "Anchor the band overhead. Keep your elbows by your ears and extend your arms until straight, then return slowly.");

        // Core
        add("Plank Hold", "Core", "Abdominals, shoulders", H, 3, 45, 10, 0, "", true,
                "Basketball,Soccer,Volleyball,Track & Field,Badminton", "Lower Back",
                "Rest on your forearms and toes with elbows under your shoulders. Keep your body in a straight line and brace your core for the full hold.");
        add("Russian Twist", "Core", "Obliques", R, 3, 20, 8, 0, "", true, "Volleyball,Badminton", "",
                "Sit with knees bent and lean back slightly. Rotate your torso side to side, touching the floor beside your hips each time.");
        add("Bicycle Crunch", "Core", "Abdominals, obliques", R, 3, 20, 8, 0, "", true, "Soccer", "",
                "Lie on your back with hands behind your head. Bring one knee toward the opposite elbow while extending the other leg, then switch in a pedaling motion.");
        add("Mountain Climber", "Core", "Core, shoulders, cardio", T, 3, 30, 8, 0, "", true,
                "Soccer,Basketball,Track & Field", "",
                "Start in a high plank. Drive your knees toward your chest one at a time at a quick pace while keeping your hips low.");
        add("Dead Bug", "Core", "Deep core", R, 3, 12, 8, 0, "", true, "", "Lower Back",
                "Lie on your back with arms up and knees bent at 90 degrees. Slowly lower the opposite arm and leg toward the floor, keeping your lower back pressed down, then switch.");
        add("Hanging Knee Raise", "Core", "Lower abs, hip flexors", R, 3, 10, 8, 0, "Pull-Up Bar", true, "", "",
                "Hang from the bar with straight arms. Raise your knees toward your chest without swinging, then lower slowly.");
    }

    private void loadAthleteDrills() {
        add("Squat Jump", "Athletic Drill", "Legs, explosive power", R, 3, 10, 8, 0, "", false, "Basketball,Volleyball", "",
                "Lower into a squat, then jump as high as you can. Land softly with bent knees and go straight into the next rep.");
        add("Lateral Shuffle", "Athletic Drill", "Hips, legs, agility", T, 4, 30, 8, 0, "", false,
                "Basketball,Badminton,Soccer", "",
                "Stay low in an athletic stance and shuffle sideways quickly for the set time without crossing your feet. Change direction at each end.");
        add("Sprint Intervals", "Athletic Drill", "Full body, speed", T, 6, 20, 12, 0, "", false,
                "Soccer,Track & Field,Basketball", "",
                "Sprint at full effort for the set time, then walk back to recover. Warm up thoroughly before the first sprint.");
        add("Medicine Ball Slam", "Athletic Drill", "Core, shoulders, power", R, 3, 12, 8, 4, "Medicine Ball", false,
                "Volleyball,Basketball", "",
                "Lift the ball overhead, then slam it into the ground as hard as you can by bending at the hips. Catch it on the bounce and repeat.");
        add("Medicine Ball Rotational Throw", "Athletic Drill", "Obliques, hips, power", R, 3, 10, 8, 3, "Medicine Ball", false,
                "Badminton,Volleyball,Soccer", "",
                "Stand side-on to a wall. Rotate your hips and throw the ball against the wall, then catch it. Complete all reps before switching sides.");
        add("Single-Leg Bound", "Athletic Drill", "Legs, power, balance", R, 3, 8, 8, 0, "", false, "Track & Field,Soccer", "",
                "Jump forward off one leg and land on the same leg with a soft knee. Hold the landing for a second before the next bound.");
        add("High Knees", "Athletic Drill", "Hip flexors, cardio", T, 3, 30, 6, 0, "", false, "Track & Field,Soccer", "",
                "Run in place while driving your knees up to hip height. Stay on the balls of your feet and pump your arms.");
        add("Skater Jumps", "Athletic Drill", "Legs, lateral power", R, 3, 16, 8, 0, "", false, "Soccer,Badminton,Basketball", "",
                "Leap sideways from one foot to the other, landing softly and swinging the trailing leg behind you like a speed skater.");
        add("Tuck Jumps", "Athletic Drill", "Legs, explosive power", R, 3, 8, 6, 0, "", false, "Volleyball,Basketball", "",
                "Jump straight up and pull your knees toward your chest. Land softly and reset before the next jump.");
        add("Jump Rope", "Athletic Drill", "Calves, coordination, cardio", T, 4, 60, 10, 0, "Jump Rope", false,
                "Badminton,Basketball,Track & Field", "",
                "Hold the handles at hip height and turn the rope with your wrists. Jump just high enough for the rope to pass, landing on the balls of your feet.");
        add("Shadow Footwork Drill", "Athletic Drill", "Footwork, agility", T, 4, 45, 10, 0, "", false, "Badminton", "",
                "Move to each corner of the court as if returning shots, using proper lunges and recovery steps back to the center.");
        add("Shuttle Run", "Athletic Drill", "Speed, change of direction", T, 4, 30, 10, 0, "", false,
                "Soccer,Basketball,Badminton", "",
                "Place two markers about 10 meters apart. Sprint between them, touching the line at each end, for the set time.");
    }

    private void loadRehabExercises() {
        add("Quad Set", "Rehabilitation", "Quadriceps", H, 2, 10, 8, 0, "", false, "", "Knee",
                "Sit with your leg straight. Tighten the muscle on top of your thigh to press the back of your knee down and hold. Relax and repeat.");
        add("Straight Leg Raise", "Rehabilitation", "Quadriceps, hip flexors", R, 2, 10, 8, 0, "", false, "", "Knee,Hip",
                "Lie on your back with one knee bent. Tighten the thigh of the straight leg and lift it to the height of the bent knee, then lower slowly.");
        add("Heel Slide", "Rehabilitation", "Knee mobility", R, 2, 10, 6, 0, "", false, "", "Knee",
                "Lie on your back and slowly slide your heel toward your buttocks, bending the knee as far as is comfortable. Slide back to straight.");
        add("Wall Sit", "Rehabilitation", "Quadriceps, glutes", H, 2, 20, 6, 0, "", false, "", "Knee",
                "Lean against a wall and slide down until your knees are slightly bent. Hold, keeping your knees behind your toes. Go only as low as is pain-free.");
        add("Mini Squat", "Rehabilitation", "Quadriceps, glutes", R, 2, 10, 6, 0, "", false, "", "Knee,Hip",
                "Hold a chair for support. Bend your knees slightly as if sitting back, then stand up. Keep the movement small and pain-free.");
        add("Pendulum Swing", "Rehabilitation", "Shoulder mobility", T, 2, 30, 5, 0, "", false, "", "Shoulder",
                "Lean forward with your good hand on a table. Let the affected arm hang and gently swing it in small circles, letting gravity do the work.");
        add("Wall Slide", "Rehabilitation", "Shoulder mobility, upper back", R, 2, 10, 6, 0, "", false, "", "Shoulder",
                "Stand with your back and arms against a wall in a goal-post position. Slowly slide your arms up and down while keeping contact with the wall.");
        add("Band External Rotation", "Rehabilitation", "Rotator cuff", R, 2, 12, 6, 0, "Resistance Bands", false, "", "Shoulder",
                "Keep your elbow at your side bent to 90 degrees. Rotate your forearm outward against the band, then return slowly.");
        add("Scapular Squeeze", "Rehabilitation", "Upper back, posture", H, 2, 5, 5, 0, "", false, "", "Shoulder,Lower Back",
                "Sit or stand tall. Squeeze your shoulder blades together and down, hold, then relax.");
        add("Pelvic Tilt", "Rehabilitation", "Lower back, core", R, 2, 12, 5, 0, "", false, "", "Lower Back",
                "Lie on your back with knees bent. Tighten your stomach and flatten your lower back against the floor, hold briefly, and relax.");
        add("Cat-Cow Stretch", "Rehabilitation", "Spine mobility", R, 2, 10, 5, 0, "", false, "", "Lower Back",
                "On hands and knees, slowly round your back toward the ceiling, then let it sag while lifting your head. Move with your breath.");
        add("Bird Dog", "Rehabilitation", "Core, lower back, glutes", R, 2, 10, 6, 0, "", false, "", "Lower Back,Hip",
                "On hands and knees, extend one arm forward and the opposite leg back. Hold briefly while keeping your back flat, then switch sides.");
        add("Ankle Alphabet", "Rehabilitation", "Ankle mobility", R, 2, 1, 5, 0, "", false, "", "Ankle",
                "Sit with your leg extended. Trace each letter of the alphabet in the air with your big toe, moving only at the ankle. One rep is one full alphabet.");
        add("Towel Calf Stretch", "Rehabilitation", "Calves, ankle", H, 2, 30, 5, 0, "", false, "", "Ankle",
                "Sit with your leg straight and loop a towel around the ball of your foot. Gently pull the towel toward you until you feel a stretch, and hold.");
        add("Single-Leg Balance", "Rehabilitation", "Ankle stability, balance", H, 2, 30, 5, 0, "", false, "", "Ankle,Knee",
                "Stand near a counter for safety. Lift one foot and balance on the other leg with a soft knee. Progress by closing your eyes.");
        add("Clamshell", "Rehabilitation", "Hip abductors, glutes", R, 2, 12, 6, 0, "", false, "", "Hip,Knee",
                "Lie on your side with knees bent and feet together. Keep your feet touching and lift your top knee, then lower slowly.");
        add("Side-Lying Leg Raise", "Rehabilitation", "Hip abductors", R, 2, 12, 6, 0, "", false, "", "Hip",
                "Lie on your side with legs straight. Lift your top leg toward the ceiling without rolling your hips back, then lower slowly.");
        add("Hip Flexor Stretch", "Rehabilitation", "Hip flexors", H, 2, 30, 5, 0, "", false, "", "Hip,Lower Back",
                "Kneel on one knee with the other foot forward. Tuck your pelvis and shift your weight forward until you feel a stretch at the front of the hip. Hold.");
    }
}
