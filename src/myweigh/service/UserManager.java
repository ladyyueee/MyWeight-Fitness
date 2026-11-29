package myweigh.service;

import myweigh.model.Athlete;
import myweigh.model.GymUser;
import myweigh.model.RehabPatient;
import myweigh.model.User;
import myweigh.model.UserCategory;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Profile management (CRUD) and authentication for all users. */
public class UserManager {
    private final DataStore store;
    private final List<User> users;

    public UserManager(DataStore store) {
        this.store = store;
        this.users = new ArrayList<>(store.load());
    }

    /** Factory: creates the right subclass for the chosen category. */
    public static User createUser(UserCategory category, String fullName, String email, String passwordHash) {
        switch (category) {
            case ATHLETE:
                return new Athlete(fullName, email, passwordHash);
            case REHAB_PATIENT:
                return new RehabPatient(fullName, email, passwordHash);
            default:
                return new GymUser(fullName, email, passwordHash);
        }
    }

    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    // ---------- CRUD ----------

    public void addUser(User user) throws InvalidInputException {
        if (emailExists(user.getEmail())) {
            throw new InvalidInputException("An account with this email already exists.");
        }
        users.add(user);
        save();
    }

    public void editUser(User user) throws InvalidInputException {
        if (!users.contains(user)) {
            throw new InvalidInputException("This profile no longer exists.");
        }
        save();
    }

    public void deleteUser(User user) {
        users.remove(user);
        save();
    }

    public List<User> getUsers() {
        return Collections.unmodifiableList(users);
    }

    public User findByEmail(String email) {
        if (email == null) {
            return null;
        }
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email.trim())) {
                return u;
            }
        }
        return null;
    }

    public boolean emailExists(String email) {
        return findByEmail(email) != null;
    }

    /** Signs in with an email or full name (username). */
    public User authenticate(String identifier, String password) throws InvalidInputException {
        String id = InputValidator.requireText(identifier, "Username or email");
        InputValidator.requireText(password, "Password");
        User user = findByEmail(id);
        if (user == null) {
            for (User u : users) {
                if (u.getFullName().equalsIgnoreCase(id)) {
                    user = u;
                    break;
                }
            }
        }
        if (user == null || !user.matchesPasswordHash(hashPassword(password))) {
            throw new InvalidInputException("Incorrect username/email or password.");
        }
        return user;
    }

    public void changePassword(User user, String current, String newPassword, String confirm) throws InvalidInputException {
        if (!user.matchesPasswordHash(hashPassword(current == null ? "" : current))) {
            throw new InvalidInputException("Your current password is incorrect.");
        }
        InputValidator.requirePassword(newPassword, confirm);
        user.setPasswordHash(hashPassword(newPassword));
        save();
    }

    /** Resets a forgotten password after confirming the account's full name. */
    public void resetPassword(String email, String fullName, String newPassword, String confirm) throws InvalidInputException {
        User user = findByEmail(InputValidator.requireEmail(email));
        if (user == null || !user.getFullName().equalsIgnoreCase(InputValidator.requireText(fullName, "Full name"))) {
            throw new InvalidInputException("No account matches that email and full name.");
        }
        InputValidator.requirePassword(newPassword, confirm);
        user.setPasswordHash(hashPassword(newPassword));
        save();
    }

    /** Converts a user to another category, keeping all their data. */
    public User changeCategory(User user, UserCategory category) {
        if (user.getCategory() == category) {
            return user;
        }
        User converted;
        switch (category) {
            case ATHLETE:
                converted = new Athlete(user);
                break;
            case REHAB_PATIENT:
                converted = new RehabPatient(user);
                break;
            default:
                converted = new GymUser(user);
        }
        converted.setFocusArea(converted.getDefaultFocus());
        int index = users.indexOf(user);
        if (index >= 0) {
            users.set(index, converted);
        }
        save();
        return converted;
    }

    public void save() {
        store.save(users);
    }
}