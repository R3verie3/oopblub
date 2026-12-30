package Models;

public class DuplicateCheckInException extends Exception {
    public DuplicateCheckInException(String message) {
        super(message);
    }
}
