package com.trainticket.service;

import com.trainticket.exception.UnauthorizedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AdminAuthService {

    @Value("${app.admin.username}")
    private String adminUsername;

    @Value("${app.admin.password}")
    private String adminPassword;

    /**
     * Validates the X-Admin-Username and X-Admin-Password headers.
     * Throws UnauthorizedException if credentials are missing or wrong.
     */
    public void validateAdmin(String username, String password) {
        if (username == null || password == null ||
            !username.equals(adminUsername) || !password.equals(adminPassword)) {
            throw new UnauthorizedException("Invalid or missing admin credentials. " +
                    "Provide X-Admin-Username and X-Admin-Password headers.");
        }
    }
}
