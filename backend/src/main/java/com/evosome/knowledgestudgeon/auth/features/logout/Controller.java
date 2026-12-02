package com.evosome.knowledgestudgeon.auth.features.logout;

import com.evosome.knowledgestudgeon.auth.features.logout.models.LogoutRequest;
import com.evosome.knowledgestudgeon.auth.features.logout.services.AccountLogoutService;
import com.evosome.knowledgestudgeon.shared.web.NoStoreHeaders;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** POST /api/v1/auth/logout — отозвать refresh на этом устройстве (US6). */
@RestController("logoutController")
@RequestMapping(value = "/api/v1/auth", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class Controller {

    private final AccountLogoutService accountLogoutService;

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody LogoutRequest request, HttpServletResponse response) {
        NoStoreHeaders.apply(response);
        accountLogoutService.logout(request.refreshToken());
    }
}
