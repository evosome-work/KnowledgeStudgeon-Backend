package com.evosome.knowledgestudgeon.shared.error;

/** Machine-readable error codes from API Conventions (Epic 001). */
public final class ApiErrorCode {

    public static final String NICKNAME_TAKEN = "NICKNAME_TAKEN";
    public static final String NICKNAME_INVALID = "NICKNAME_INVALID";
    public static final String INVALID_TOKEN = "INVALID_TOKEN";
    public static final String INVALID_GRANT = "INVALID_GRANT";
    public static final String NO_ACTIVE_SESSION = "NO_ACTIVE_SESSION";
    public static final String NODE_NOT_FOUND = "NODE_NOT_FOUND";
    public static final String NODE_LOCKED = "NODE_LOCKED";
    public static final String LEVEL_ALREADY_COMPLETED = "LEVEL_ALREADY_COMPLETED";
    public static final String LEVEL_TOO_FAST = "LEVEL_TOO_FAST";
    public static final String SESSION_NOT_ACTIVE = "SESSION_NOT_ACTIVE";
    public static final String RATE_LIMITED = "RATE_LIMITED";
    public static final String VALIDATION_ERROR = "VALIDATION_ERROR";
    public static final String NOT_FOUND = "NOT_FOUND";
    public static final String INTERNAL = "INTERNAL";

    private ApiErrorCode() {
    }
}
