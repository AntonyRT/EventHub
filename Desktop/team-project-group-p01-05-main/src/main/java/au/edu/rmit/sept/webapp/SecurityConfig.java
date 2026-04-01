package au.edu.rmit.sept.webapp;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.core.Authentication;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
public class SecurityConfig {


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        httpSecurity.csrf(csrf -> csrf.disable());
        httpSecurity.headers(headers -> headers.frameOptions(frameOptions -> frameOptions.disable()));

        httpSecurity.authorizeHttpRequests(authorizeRequest -> authorizeRequest

                        // Participant access
                        .requestMatchers(HttpMethod.POST, "/events/*/rsvp").hasRole("PARTICIPANT").requestMatchers(HttpMethod.PUT, "/events/*/rsvp").hasRole("PARTICIPANT")

                        // Event manager access
                        .requestMatchers("/events/create-event", "/events/{id}/edit", "/events/dashboard").hasAnyRole("EVENT_MANAGER", "ADMIN").requestMatchers(HttpMethod.POST, "/events/create-event").hasAnyRole("EVENT_MANAGER", "ADMIN").requestMatchers(HttpMethod.GET, "/events/create-event").hasAnyRole("EVENT_MANAGER", "ADMIN").requestMatchers(HttpMethod.POST, "/events/{id}/edit").hasAnyRole("EVENT_MANAGER", "ADMIN").requestMatchers(HttpMethod.POST, "/events/{id}/delete").hasAnyRole("EVENT_MANAGER", "ADMIN").requestMatchers(HttpMethod.GET, "/events/{id}/feedback/{userId}").hasAnyRole("EVENT_MANAGER")

                        // Admin access
                        .requestMatchers("/admin/**").hasAnyRole("ADMIN", "EVENT_MANAGER").requestMatchers("/events/manage/events").hasRole("ADMIN")

                        // Universal access
                        .requestMatchers("/css/**", "/images/**", "/js/**", "/webjars/**", "/h2-console/**").permitAll().requestMatchers("/", "/events", "/events/{id}").permitAll()

                        .anyRequest().authenticated())

                .exceptionHandling(exception -> exception.accessDeniedPage("/access-denied")).formLogin(form -> form.successHandler(myAuthenticationSuccessHandler())).logout(logout -> logout.logoutSuccessUrl("/"));
        return httpSecurity.build();
    }


    @Bean
    public UserDetailsService userDetailsService(DataSource dataSource) {
        JdbcUserDetailsManager manager = new JdbcUserDetailsManager(dataSource);

        // Query to get user credentials
        manager.setUsersByUsernameQuery("SELECT username, password, enabled FROM users WHERE username = ?");

        // Query to get user roles
        manager.setAuthoritiesByUsernameQuery("SELECT username, role FROM users WHERE username = ?");

        return manager;
    }

    // Bypass password encoding
    @Bean
    public org.springframework.security.crypto.password.PasswordEncoder passwordEncoder() {
        return org.springframework.security.crypto.password.NoOpPasswordEncoder.getInstance();
    }

    // Handle login redirection based on roles
    @Bean
    public AuthenticationSuccessHandler myAuthenticationSuccessHandler() {
        return (HttpServletRequest request, HttpServletResponse response, Authentication authentication) -> {
            var roles = AuthorityUtils.authorityListToSet(authentication.getAuthorities());
            if (roles.contains("ROLE_ADMIN")) {
                response.sendRedirect("/events/manage/events");
            } else if (roles.contains("ROLE_EVENT_MANAGER")) {
                response.sendRedirect("/events/dashboard");
            } else if (roles.contains("ROLE_PARTICIPANT")) {
                response.sendRedirect("/events");
            } else {
                response.sendRedirect("/");
            }
        };
    }

}