package com.protectora.tinkuy.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Arrays;

@EnableWebSecurity
@EnableMethodSecurity
@Configuration
public class SecurityConfig {

    @Value("${app.security.remember-me.key:clave-temporal-desarrollo-cambia-en-prod}")
    private String rememberMeKey;

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {

        AuthenticationManager manager = authenticationConfiguration.getAuthenticationManager();

        return manager;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        return encoder;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           UserDetailsService userDetailsService,
                                           Environment env) throws Exception {

        boolean esDev = Arrays.asList(env.getActiveProfiles()).contains("dev");

        http.csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"));
        http.headers(headersConfigurer -> headersConfigurer.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin));
        http.authorizeHttpRequests(auth -> {
            if (esDev) {
                auth.requestMatchers("/h2-console/**").permitAll();
            }
            auth
                    .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
                    .requestMatchers("/", "/login", "/error", "/registro").permitAll()
                    .requestMatchers("/animales", "/animales/filtros", "/animales/detalle/**", "/nosotros", "/contacto", "/creditosImagenes").permitAll().requestMatchers("/archivos/documentos/**").hasRole("ADMIN")
                    .requestMatchers("/archivos/**").permitAll()
                    .requestMatchers("/animal/**", "/solicitud/**", "/usuario/**", "/usuarios/**", "/persona/**", "/personas/**").hasRole("ADMIN")
                    .anyRequest().authenticated();
        });
        http.formLogin(formLogin -> formLogin
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/animales", true)
                .permitAll()
        );
        http.rememberMe(rememberMe -> rememberMe
                .key(rememberMeKey)
                .userDetailsService(userDetailsService)
                .rememberMeParameter("remember-me")
                .tokenValiditySeconds(60 * 60 * 24 * 14)
                .useSecureCookie(false)
        );
        http.logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/animales?logout")
                .deleteCookies("JSESSIONID", "remember-me")
                .permitAll()
        );
        http.httpBasic(Customizer.withDefaults());
        http.exceptionHandling(exceptions -> exceptions.accessDeniedPage("/accessError"));

        SecurityFilterChain chain = http.build();

        return chain;
    }
}