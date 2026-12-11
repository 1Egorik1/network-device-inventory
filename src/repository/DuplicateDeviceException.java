package repository;

public class DuplicateDeviceException extends Exception {
    private static final long serialVersionUID = 1L;

    public DuplicateDeviceException(String message) {
        super(message);
    }
}
