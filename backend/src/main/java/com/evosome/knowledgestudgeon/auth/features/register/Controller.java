package com.evosome.knowledgestudgeon.auth.features.register;

import com.evosome.knowledgestudgeon.auth.features.register.models.RegisterRequest;
import com.evosome.knowledgestudgeon.auth.features.register.models.RegisterResponse;
import com.evosome.knowledgestudgeon.auth.features.register.services.AccountRegisterService;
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

/** POST /api/v1/accounts — создать аккаунт (US1). */
@RestController("registerController")
@RequestMapping(value = "/api/v1", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class Controller {

    private final AccountRegisterService accountRegisterService;

    @PostMapping("/accounts")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse createAccount(@Valid @RequestBody RegisterRequest request,
                                          HttpServletResponse response) {
        NoStoreHeaders.apply(response);
        return accountRegisterService.register(request.nickname());
    }
}
