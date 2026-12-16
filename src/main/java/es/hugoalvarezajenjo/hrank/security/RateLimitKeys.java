package es.hugoalvarezajenjo.hrank.security;

import jakarta.servlet.http.HttpServletRequest;

public final class RateLimitKeys {
    private RateLimitKeys() {
    }

    public static String login(HttpServletRequest request) {
        return "login:" + request.getRemoteAddr();
    }

    public static String join(HttpServletRequest request) {
        return "join:" + request.getRemoteAddr();
    }
}
