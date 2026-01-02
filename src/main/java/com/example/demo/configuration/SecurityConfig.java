package com.example.demo.configuration;

import com.example.demo.filter.JwtAuthenticationFilter;
import com.example.demo.listener.OAuthAccessDeniedHandler;
import com.example.demo.listener.OAuthAuthenticationEntryPoint;
import com.example.demo.listener.OAuthSuccessHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import com.example.demo.model.UserRole;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.annotation.web.configurers.ExceptionHandlingConfigurer;
import org.springframework.security.config.annotation.web.configurers.oauth2.client.OAuth2LoginConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.oidc.endpoint.OidcParameterNames;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsUtils;

import static com.example.demo.constant.SecurityConstants.*;

@Configuration
@EnableWebSecurity
@Slf4j
public class SecurityConfig {

    private final OAuthSuccessHandler oAuthSuccessHandler;
    private final ClientRegistrationRepository clientRegistrationRepository;
    private final OAuthAccessDeniedHandler oAuthAccessDeniedHandler;
    private final OAuthAuthenticationEntryPoint oAuthAuthenticationEntryPoint;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    @Autowired
    public SecurityConfig(final OAuthSuccessHandler oAuthSuccessHandler,
                          final ClientRegistrationRepository clientRegistrationRepository,
                          final OAuthAccessDeniedHandler oAuthAccessDeniedHandler,
                          final OAuthAuthenticationEntryPoint oAuthAuthenticationEntryPoint,
                          final JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.oAuthSuccessHandler = oAuthSuccessHandler;
        this.clientRegistrationRepository = clientRegistrationRepository;
        this.oAuthAccessDeniedHandler = oAuthAccessDeniedHandler;
        this.oAuthAuthenticationEntryPoint = oAuthAuthenticationEntryPoint;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(final HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
            .cors(Customizer.withDefaults())
            .authorizeHttpRequests(getAuthorizationConfig())
            .oauth2Login(getOAuth2LoginConfig())
            .exceptionHandling(getExceptionHandlingConfig())
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            );

        return http.build();
    }

    private Customizer<ExceptionHandlingConfigurer<HttpSecurity>> getExceptionHandlingConfig() {
        return exceptionHandlingConfigurer ->
                exceptionHandlingConfigurer
                        .accessDeniedHandler(oAuthAccessDeniedHandler)
                        .authenticationEntryPoint(oAuthAuthenticationEntryPoint);
    }

    private Customizer<AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry>
    getAuthorizationConfig() {
        return authConfig -> authConfig
                //Open end-points
                .requestMatchers(CorsUtils::isPreFlightRequest).permitAll()
                .requestMatchers(PUBLIC_ENDPOINT_PREFIX + MATCH_ALL_PATTERN).permitAll()
                .requestMatchers(AUTH_ENDPOINT_PREFIX + MATCH_ALL_PATTERN).permitAll()
                .requestMatchers(OAUTH_AUTHORIZATION_ENDPOINT_PREFIX + MATCH_ALL_PATTERN).permitAll()
                .requestMatchers(OAUTH_REDIRECTION_ENDPOINT_PREFIX + MATCH_ALL_PATTERN).permitAll()
                //Role protected end-points
                .requestMatchers(USER_ENDPOINT_PREFIX + MATCH_ALL_PATTERN).hasAuthority(UserRole.USER.name())
                .requestMatchers(ADMIN_ENDPOINT_PREFIX + MATCH_ALL_PATTERN).hasAuthority(UserRole.ADMIN.name())
                .requestMatchers(FACEBOOK_PAGES_PREFIX + MATCH_ALL_PATTERN).hasAnyAuthority(UserRole.ADMIN.name(),UserRole.USER.name())
                .requestMatchers(FACEBOOK_SOCIAL_PAGES + MATCH_ALL_PATTERN).hasAnyAuthority(UserRole.ADMIN.name(),UserRole.USER.name())
                //Authenticated end-points (no role requirement)
                .anyRequest().authenticated();
    }

    private Customizer<OAuth2LoginConfigurer<HttpSecurity>> getOAuth2LoginConfig() {
        return oauth2 -> oauth2
                .authorizationEndpoint((authorizationEndpointConfig ->
                        authorizationEndpointConfig.authorizationRequestResolver(
                                customOAuth2ZRequestResolver(this.clientRegistrationRepository)
                        ))
                )
                .clientRegistrationRepository(clientRegistrationRepository)
                .authorizationEndpoint(authorization -> authorization
                        .baseUri(OAUTH_AUTHORIZATION_ENDPOINT_PREFIX))
                .redirectionEndpoint(redirection -> redirection
                        .baseUri(OAUTH_REDIRECTION_ENDPOINT_PREFIX + WILDCARD_PATTERN))
                .successHandler(oAuthSuccessHandler);
    }

    private static DefaultOAuth2AuthorizationRequestResolver customOAuth2ZRequestResolver(
            final ClientRegistrationRepository clientRegistrationRepository) {
        final DefaultOAuth2AuthorizationRequestResolver requestResolver =
                new DefaultOAuth2AuthorizationRequestResolver(clientRegistrationRepository,
                        OAUTH_AUTHORIZATION_ENDPOINT_PREFIX);

        requestResolver.setAuthorizationRequestCustomizer(customizer ->
                customizer.attributes(attributeMap -> attributeMap.remove(OidcParameterNames.NONCE))
                        .parameters(params -> params.remove(OidcParameterNames.NONCE))
        );
        return requestResolver;
    }

}
