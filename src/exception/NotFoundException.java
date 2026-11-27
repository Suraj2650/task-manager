package exception;

/** 404: a requested task does not exist. */
public final class NotFoundException extends ApiException {
    public NotFoundException(String message) {
        super(404, "NOT_FOUND", message);
    }
}
