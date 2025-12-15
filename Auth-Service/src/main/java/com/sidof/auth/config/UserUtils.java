package com.sidof.auth.config;

import com.sidof.auth.model.User;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationCodeAuthenticationToken;

/**
 * <blockquote><pre>
 * Author   : @Dountio
 * LinkedIn : @SidofDountio
 * GitHub   : @SidofDountio
 * Version  : V1.0
 * Email    : sidofdountio406@gmail.com
 * Since    : 12/2/25
 * </blockquote></pre>
 */


public class UserUtils {

    public static User getUser(Authentication authentication) {

        if (authentication == null) {
            return null;
        }

        Object principal = authentication.getPrincipal();

        // Case 1: Direct User (UsernamePasswordAuthenticationToken)
        if (principal instanceof User user) {
            return user;
        }

        // Case 2: Authorization Code Flow
        if (authentication instanceof OAuth2AuthorizationCodeAuthenticationToken codeAuth) {
            Object innerPrincipal = codeAuth.getPrincipal();
            if (innerPrincipal instanceof UsernamePasswordAuthenticationToken innerToken) {
                if (innerToken.getPrincipal() instanceof User user) {
                    return user;
                }
            }
        }

        // Case 3: Refresh token flow (principal = OAuth2AuthenticatedPrincipal)
        if (principal instanceof OAuth2AuthenticatedPrincipal authPrincipal) {
            Object userObj = authPrincipal.getAttribute("user");
            if (userObj instanceof User user) {
                return user;
            }
        }

        // Case 4: If principal is a String -> no user (client credentials or system call)
        if (principal instanceof String) {
            return null;
        }

        return null;
    }
}

