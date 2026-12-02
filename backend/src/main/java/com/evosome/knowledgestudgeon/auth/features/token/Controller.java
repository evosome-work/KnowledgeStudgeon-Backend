package com.evosome.knowledgestudgeon.auth.features.token;

import com.evosome.knowledgestudgeon.auth.features.token.models.RefreshTokenRequest;
import com.evosome.knowledgestudgeon.auth.features.token.models.TokenPair;
import com.evosome.knowledgestudgeon.auth.features.token.services.TokenRotationService;
import com.evosome.knowledgestudgeon.shared.web.NoStoreHeaders;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** POST /api/v1/auth/token — обмен refresh на новую пару (rotation). */
@RestController("tokenController")
@RequestMapping(value = "/api/v1/auth", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class Controller {

    private final TokenRotationService tokenRotationService;

    @PostMapping("/token")
    public TokenPair refresh(@Valid @RequestBody RefreshTokenRequest request, HttpServletResponse response) {
        NoStoreHeaders.apply(response);
        return tokenRotationService.rotate(request.refreshToken());
    }
}
