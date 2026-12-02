package com.evosome.knowledgestudgeon.shared.error;

import java.util.List;
import lombok.Getter;

/**
 * Domain/web exception carrying the full error contract (status, code, title, detail, suggestions).
 */
@Getter
public class ApiException extends RuntimeException {

    private final int status;
    private final String code;
    private final String title;
    private final String detail;
    private final List<String> suggestions;

    public ApiException(int status, String code, String title, String detail) {
        this(status, code, title, detail, null);
    }

    public ApiException(int status, String code, String title, String detail, List<String> suggestions) {
        super(code + ": " + detail);
        this.status = status;
        this.code = code;
        this.title = title;
        this.detail = detail;
        this.suggestions = suggestions;
    }

    public ApiError toError() {
        return ApiError.of(status, code, title, detail, suggestions);
    }

    public static ApiException invalidToken(String detail) {
        return new ApiException(401, ApiErrorCode.INVALID_TOKEN, "Invalid or missing token", detail);
    }

    public static ApiException invalidGrant() {
        return new ApiException(401, ApiErrorCode.INVALID_GRANT, "Refresh token is not valid",
                "Refresh token is unknown, revoked or expired");
    }

    public static ApiException noActiveSession() {
        return new ApiException(404, ApiErrorCode.NO_ACTIVE_SESSION, "No active session",
                "Player has no ACTIVE game session; start one via POST /api/v1/me/sessions");
    }

    public static ApiException nodeNotFound() {
        return new ApiException(404, ApiErrorCode.NODE_NOT_FOUND, "Node not found",
                "Node does not belong to this session");
    }

    public static ApiException sessionNotActive() {
        return new ApiException(409, ApiErrorCode.SESSION_NOT_ACTIVE, "Session is not active",
                "Session does not exist, belongs to another player or is not ACTIVE");
    }

    public static ApiException nodeLocked() {
        return new ApiException(409, ApiErrorCode.NODE_LOCKED, "Node is locked",
                "Complete all predecessor nodes before starting this level");
    }

    public static ApiException levelTooFast(long requiredSeconds) {
        return new ApiException(422, ApiErrorCode.LEVEL_TOO_FAST, "Level completed too fast",
                "Node must stay AVAILABLE for at least " + requiredSeconds + " second(s) before completion");
    }

    public static ApiException rateLimited(long retryAfterSeconds) {
        return new ApiException(429, ApiErrorCode.RATE_LIMITED, "Too many completions",
                "Level completions are limited to one per " + retryAfterSeconds + " seconds per player");
    }

    public static ApiException validation(String detail) {
        return new ApiException(400, ApiErrorCode.VALIDATION_ERROR, "Request validation failed", detail);
    }
}
