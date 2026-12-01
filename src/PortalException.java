// Our own exception. Thrown whenever a business rule is broken.
public class PortalException extends Exception {
    public PortalException(String message) {
        super(message);
    }
}
