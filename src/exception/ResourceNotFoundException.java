package exception;

/** 404: a requested task does not exist. */
public final class ResourceNotFoundException extends ApiException {
    public ResourceNotFoundException(String message) {
        super(404, "NOT_FOUND", message);
    }
}
