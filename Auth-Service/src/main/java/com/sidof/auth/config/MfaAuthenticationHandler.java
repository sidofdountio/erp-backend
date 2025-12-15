package com.sidof.auth.config;

import com.sidof.auth.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

import java.io.IOException;

/**
 * <blockquote><pre>
 * Author   : @Dountio
 * LinkedIn : @SidofDountio
 * GitHub   : @SidofDountio
 * Version  : V1.0
 * Email    : sidofdountio406@gmail.com
 * Since    : 12/2/25
 * </blockquote></pre>
 * <br/>
 * <br/>
 * <hr>
 * Custom AuthenticationSuccessHandler used to enforce MFA.
 *
 * After a successful username/password authentication, this handler checks
 * whether the authenticated user has MFA enabled. If he does, a temporary
 * MFA_REQUIRED authentication is stored in the SecurityContext to block
 * the user from accessing protected resources until MFA is completed.
 *
 * If the user does not require MFA, a normal login success flow is used.
 */
public class MfaAuthenticationHandler implements AuthenticationSuccessHandler {

    private final SecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();

    private final AuthenticationSuccessHandler defaultSuccessHandler =
            new SavedRequestAwareAuthenticationSuccessHandler();

    private final AuthenticationSuccessHandler mfaRedirectHandler;
    private final String authority;

    public MfaAuthenticationHandler(String successUrl, String authority) {
        SimpleUrlAuthenticationSuccessHandler handler =
                new SimpleUrlAuthenticationSuccessHandler(successUrl);

        handler.setAlwaysUseDefaultTargetUrl(true);

        this.mfaRedirectHandler = handler;
        this.authority = authority;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {

        if (authentication instanceof UsernamePasswordAuthenticationToken) {

            User user = (User) authentication.getPrincipal();

            // 🔹 If MFA is not enabled → normal login flow
            if (!user.isMfa()) {
                defaultSuccessHandler.onAuthenticationSuccess(request, response, authentication);
                return;
            }

            // 🔹 User has MFA → switch authentication to MFA_REQUIRED
            MfaAuthentication mfaAuth = new MfaAuthentication(authentication, authority);
            saveAuthentication(request, response, mfaAuth);

            // 🔹 Redirect to MFA page
            mfaRedirectHandler.onAuthenticationSuccess(request, response, authentication);
        }
    }

    private void saveAuthentication(HttpServletRequest request,
                                    HttpServletResponse response,
                                    MfaAuthentication authentication) {

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
    }
}

