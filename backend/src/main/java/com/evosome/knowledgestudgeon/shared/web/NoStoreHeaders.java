package com.evosome.knowledgestudgeon.shared.web;

import jakarta.servlet.http.HttpServletResponse;

/** Ответы с токенами не должны кэшироваться (Non-functional). */
public final class NoStoreHeaders {

    private NoStoreHeaders() {
    }

    public static void apply(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Pragma", "no-cache");
    }
}
