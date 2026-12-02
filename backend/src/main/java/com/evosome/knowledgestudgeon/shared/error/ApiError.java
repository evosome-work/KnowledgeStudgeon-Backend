package com.evosome.knowledgestudgeon.shared.error;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

/**
 * Unified error body: { "title", "status", "code", "detail", "suggestions" }.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        String title,
        int status,
        String code,
        String detail,
        List<String> suggestions
) {

    public static ApiError of(int status, String code, String title, String detail) {
        return new ApiError(title, status, code, detail, null);
    }

    public static ApiError of(int status, String code, String title, String detail, List<String> suggestions) {
        return new ApiError(title, status, code, detail, suggestions);
    }
}
