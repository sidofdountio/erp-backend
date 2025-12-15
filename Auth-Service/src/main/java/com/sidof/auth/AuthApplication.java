package com.sidof.auth;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;

import java.time.Duration;

import static java.util.UUID.randomUUID;
import static org.springframework.security.oauth2.core.oidc.OidcScopes.OPENID;

@SpringBootApplication
@Slf4j
//@EnableDiscoveryClient
public class AuthApplication {

    @Value("${ui.app.url")
    private String redirectUri;

    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
    }

    @Bean
    public ApplicationRunner runner(RegisteredClientRepository registeredClientRepository) {
        return args -> {

            // 1. Check if client already exists
            if (registeredClientRepository.findByClientId("client") == null) {
                try {
                    var registerClient = RegisteredClient.withId(randomUUID().toString())

                            // 2. Public SPA Client (Angular, React, Vue)
                            .clientId("client").clientSecret("secret").clientAuthenticationMethod(ClientAuthenticationMethod.NONE)

                            .authorizationGrantTypes(types -> {
                                types.add(AuthorizationGrantType.AUTHORIZATION_CODE);
                                types.add(AuthorizationGrantType.REFRESH_TOKEN);
                            })

                            //  PKCE required (best practice for SPA)
                            .redirectUri(redirectUri)
                            .postLogoutRedirectUri("http://127.0.0.1:9010")

                            //  Enable OIDC
                            .scopes(scopes -> {
                                scopes.add(OPENID);
                                scopes.add(OidcScopes.PROFILE);
                                scopes.add(OidcScopes.EMAIL);
                            })

                            .clientSettings(ClientSettings.builder()
                                    .requireAuthorizationConsent(true)
                                    .build())
                            .tokenSettings(TokenSettings.builder()
                                    .refreshTokenTimeToLive(Duration.ofDays(30))
                                    .accessTokenTimeToLive(Duration.ofDays(15))
                                    .build()).build();

                    registeredClientRepository.save(registerClient);
                } catch (Exception exception) {
                    log.error(exception.getMessage());
                }

            }


            // 2 OIDC
            if (registeredClientRepository.findByClientId("oidc-client") == null) {
                try {
                    var registerClient = RegisteredClient.withId(randomUUID().toString())

                            //  Public SPA Client (Angular, React, Vue)
                            .clientId("oidc-client").clientSecret("{noop}12345")
                            .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)

                            .authorizationGrantTypes(types -> {
                                types.add(AuthorizationGrantType.AUTHORIZATION_CODE);
                                types.add(AuthorizationGrantType.REFRESH_TOKEN);
                            })

                            //  PKCE required (best practice for SPA)
//                            .redirectUri(redirectUri)
                            .redirectUri("https://oauthdebugger.com/debug")
                            .postLogoutRedirectUri("http://127.0.0.1:9010")

                            //  Enable OIDC
                            .scopes(scopes -> {
                                scopes.add(OPENID);
                                scopes.add(OidcScopes.PROFILE);
                            })

                            .clientSettings(ClientSettings.builder()
                                    .requireAuthorizationConsent(true)
                                    .build())
                            .tokenSettings(TokenSettings.builder()
                                    .build()).build();

                    registeredClientRepository.save(registerClient);

                } catch (Exception exception) {
                    log.error(exception.getMessage());
                }

            }


            // Angular
            if (registeredClientRepository.findByClientId("angular-client") == null) {
                try {
                    RegisteredClient client = RegisteredClient.withId(randomUUID().toString())
                            .clientId("angular-client")

                            // Public client → NO client secret
                            .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)

                            // PKCE: must use AUTHORIZATION_CODE + REFRESH_TOKEN
                            .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                            .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)

                            // Angular redirect URI
                            .redirectUri(redirectUri)

                            // OIDC scopes
                            .scope(OPENID)
                            .scope(OidcScopes.PROFILE)
                            .scope("roles")   // Custom scope for your RBA  C

                            // PKCE + consent settings (Optional)
                            .clientSettings(ClientSettings.builder()
                                    .requireProofKey(true)           // Mandatory for public clients
                                    .requireAuthorizationConsent(false) // Angular apps don’t show consent screen
                                    .build()
                            )

                            // Token lifetime settings
                            .tokenSettings(TokenSettings.builder()
                                    .accessTokenTimeToLive(Duration.ofMinutes(30))
                                    .refreshTokenTimeToLive(Duration.ofDays(30))
                                    .reuseRefreshTokens(false)
                                    .build()
                            )

                            .build();

                    registeredClientRepository.save(client);
                } catch (Exception exception) {
                    log.error(exception.getMessage());
                }

            }
        };
    }
}