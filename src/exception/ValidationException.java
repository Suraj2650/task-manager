package exception;
import java.util.List;
public final class ValidationException extends ApiException { public ValidationException(List<FieldIssue> issues){super(400,"VALIDATION_ERROR","Validation failed",issues);} }
