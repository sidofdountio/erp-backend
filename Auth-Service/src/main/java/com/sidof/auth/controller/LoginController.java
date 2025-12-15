package com.sidof.auth.controller;

import com.sidof.auth.service.UserService;
import com.sidof.auth.config.MfaAuthentication;
import com.sidof.auth.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;

import static com.sidof.auth.config.UserUtils.getUser;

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


@Controller
@AllArgsConstructor
public class LoginController {
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();
    private final AuthenticationFailureHandler authenticationFailureHandler = new SimpleUrlAuthenticationFailureHandler("/mfa?error");
    private final AuthenticationSuccessHandler authenticationSuccessHandler;
    private final UserService userService;



    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/mfa")
    public String mfa(Model model, @CurrentSecurityContext SecurityContext securityContext) {
        model.addAttribute("email", getAuthenticationUser(securityContext.getAuthentication()));

        return "mfa";
    }

    @PostMapping("/mfa")
    public void validateQrCode(@RequestParam("code")String code, HttpServletRequest request, HttpServletResponse response,@CurrentSecurityContext SecurityContext securityContext ) throws ServletException, IOException {
       var user = getUser(securityContext.getAuthentication());
       if(userService.verifyQrCode(user.getUserUuid(),code)){
           this.authenticationSuccessHandler.onAuthenticationSuccess(request,response,getAuthentication(request,response));
           return;
       }
       this.authenticationFailureHandler.onAuthenticationFailure(request,response, new BadCredentialsException("Invalid QR code. Please try again"));

    }

    private Authentication getAuthentication(HttpServletRequest request, HttpServletResponse response) {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        MfaAuthentication  mfaAuthentication = (MfaAuthentication)securityContext.getAuthentication();
        securityContext.setAuthentication(mfaAuthentication);
        SecurityContextHolder.setContext(securityContext);
        securityContextRepository.saveContext(securityContext,request,response);
        return mfaAuthentication.getPrimaryAuthentication();
    }

    private Object getAuthenticationUser(Authentication authentication) {
        return ((User) authentication.getPrincipal()).getEmail();
    }
}
















