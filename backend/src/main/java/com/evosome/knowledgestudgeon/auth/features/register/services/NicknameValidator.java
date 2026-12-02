package com.evosome.knowledgestudgeon.auth.features.register.services;

import com.evosome.knowledgestudgeon.shared.error.ApiException;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

/** nickname: 3–20 символов, [a-zA-Z0-9_] (API Conventions / Non-functional). */
@Service
public class NicknameValidator {

    private static final Pattern NICKNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,20}$");

    public void validate(String nickname) {
        if (nickname == null || !NICKNAME_PATTERN.matcher(nickname).matches()) {
            throw new ApiException(400, com.evosome.knowledgestudgeon.shared.error.ApiErrorCode.NICKNAME_INVALID,
                    "Nickname is invalid",
                    "Nickname must be 3-20 characters of [a-zA-Z0-9_]");
        }
    }
}
