package exception;

/** 502: the configured LLM could not provide valid output. */
public final class LlmGatewayException extends ApiException {
    public LlmGatewayException(String message) {
        super(502, "LLM_GATEWAY_ERROR", message);
    }
}
