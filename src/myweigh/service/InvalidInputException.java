package myweigh.service;

/** Thrown when user input fails validation. The message is shown to the user. */
public class InvalidInputException extends Exception {
    private static final long serialVersionUID = 1L;

    public InvalidInputException(String message) {
        super(message);
    }
}
