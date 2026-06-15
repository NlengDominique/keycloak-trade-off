package cm.lndev.keycloackdemo.config;

import cm.lndev.keycloackdemo.service.CustomOidcUserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtDecoders;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
class SecurityConfiguration {


    private final ClientRegistrationRepository clientRegistrationRepository;
    private final CustomOidcUserService customOidcUserService;

    public SecurityConfiguration(ClientRegistrationRepository clientRegistrationRepository, CustomOidcUserService customOidcUserService) {
        this.clientRegistrationRepository = clientRegistrationRepository;
        this.customOidcUserService = customOidcUserService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        OidcClientInitiatedLogoutSuccessHandler handler = new OidcClientInitiatedLogoutSuccessHandler(clientRegistrationRepository);
        handler.setPostLogoutRedirectUri("{baseUrl}");
        http.authorizeHttpRequests(auth -> auth
                                .requestMatchers("/login", "/error").permitAll()
                                .requestMatchers("/user").hasRole("USER")
                                .requestMatchers("/manager").hasRole("MANAGER")
                                .requestMatchers("/admin").hasRole("ADMIN")
                                .anyRequest()
                        .authenticated()
        ).oauth2Login(oauth ->
                oauth.loginPage("/login")
                        .defaultSuccessUrl("/home", true)
                        .userInfoEndpoint(
                                userInfo -> userInfo
                                        .oidcUserService(customOidcUserService)
                        )
                )
                .logout(logout -> logout.logoutSuccessHandler(handler));
        return http.build();
    }
}
