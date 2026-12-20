package com.example.bikeshop.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

/** Keeps /admin/** closed for visitors who have not logged in. */
public class AdminAuthInterceptor implements HandlerInterceptor {

    public static final String SESSION_KEY = "ADMIN_LOGGED_IN";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if (request.getSession().getAttribute(SESSION_KEY) == null) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return false;
        }
        return true;
    }
}
