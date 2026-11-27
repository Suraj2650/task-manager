package exception;

import java.util.List;

/** 502: the LLM call or its output failed. */
public final class BadGatewayException extends ApiException {
    public BadGatewayException(String message) {
        super(502, "BAD_GATEWAY", message);
    }

    public BadGatewayException(String message, List<FieldIssue> details) {
        super(502, "BAD_GATEWAY", message, details);
    }
}
