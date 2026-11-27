package api;
import exception.ApiException;
public final class ErrorResponseFactory { private ErrorResponseFactory(){} public static ApiResponse from(ApiException e){return new ApiResponse(e.getStatus(),Json.error(e.getCode(),e.getMessage(),e.getDetails()));} public static ApiResponse unexpected(Exception e){return new ApiResponse(500,Json.error("INTERNAL_ERROR","Unexpected server error",java.util.Collections.emptyList()));} }
