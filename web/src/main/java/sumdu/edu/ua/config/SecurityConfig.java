package sumdu.edu.ua.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import sumdu.edu.ua.web.security.ApiSecurityErrors;
import sumdu.edu.ua.web.security.SecurityAuditListener;

import static org.springframework.security.web.util.matcher.AntPathRequestMatcher.antMatcher;

/**
 * Spring Security configuration.
 *  - chain 1 (/api/**): stateless, HTTP Basic, JSON 401/403, only ADMIN;
 *  - chain 2 (everything else): form login, logout, CSRF, role rules for pages.
 * Users come from the database through AppUserDetailsService; passwords are BCrypt hashes.
 * Ant matchers are used explicitly: besides DispatcherServlet the app also has the H2 console servlet.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity   // @PreAuthorize in BookAdminService
public class SecurityConfig {

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  @Order(1)
  public SecurityFilterChain apiSecurity(HttpSecurity http) throws Exception {
    http
        .securityMatcher(antMatcher("/api/**"))
        .authorizeHttpRequests(auth -> auth
            .anyRequest().hasRole("ADMIN"))
        .httpBasic(basic -> basic.authenticationEntryPoint(ApiSecurityErrors::unauthorized))
        .exceptionHandling(e -> e
            .authenticationEntryPoint(ApiSecurityErrors::unauthorized)   // guest -> 401
            .accessDeniedHandler(ApiSecurityErrors::forbidden))         // USER  -> 403
        .csrf(csrf -> csrf.disable())                                    // no browser session, no CSRF
        .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
    return http.build();
  }

  @Bean
  @Order(2)
  public SecurityFilterChain webSecurity(HttpSecurity http, SecurityAuditListener audit) throws Exception {
    http
        .authorizeHttpRequests(auth -> auth
            // public
            .requestMatchers(antMatcher("/css/**"), antMatcher("/js/**"), antMatcher("/images/**"),
                antMatcher("/img/**"), antMatcher("/favicon.ico")).permitAll()
            .requestMatchers(antMatcher("/login"), antMatcher("/register"), antMatcher("/confirm")).permitAll()
            .requestMatchers(antMatcher("/error"), antMatcher("/error/**"), antMatcher("/403"),
                antMatcher("/error-page")).permitAll()
            // Actuator: health and info are public (Render health check), metrics only for ADMIN
            .requestMatchers(antMatcher("/actuator/health"), antMatcher("/actuator/health/**"),
                antMatcher("/actuator/info")).permitAll()
            .requestMatchers(antMatcher("/actuator/**")).hasRole("ADMIN")
            // ADMIN: full access (create / edit / delete, mail, H2 console, app info)
            .requestMatchers(antMatcher("/books/add"), antMatcher("/books/*/edit"), antMatcher("/books/*/delete"),
                antMatcher("/books/*/mail"), antMatcher("/books/*/mail-preview"),
                antMatcher("/comments/delete"),
                antMatcher("/h2-console/**"), antMatcher("/info")).hasRole("ADMIN")
            // USER and ADMIN: read books, comments, users; write own comments
            .requestMatchers(antMatcher(HttpMethod.POST, "/books/*/comments")).hasAnyRole("USER", "ADMIN")
            .requestMatchers(antMatcher(HttpMethod.GET, "/")).hasAnyRole("USER", "ADMIN")
            .requestMatchers(antMatcher(HttpMethod.GET, "/books/**"), antMatcher(HttpMethod.GET, "/users/**"))
                .hasAnyRole("USER", "ADMIN")
            .anyRequest().authenticated())
        .formLogin(form -> form
            .loginPage("/login")                  // our page templates/auth/login.html
            .loginProcessingUrl("/login")         // POST username + password, handled by Spring Security
            .successHandler(audit.loginSuccess("/books"))        // audit + redirect to /books
            .failureHandler(audit.loginFailure("/login?error"))  // audit + redirect to /login?error
            .permitAll())
        .logout(logout -> logout
            .logoutUrl("/logout")
            .addLogoutHandler(audit::onLogout)
            .logoutSuccessUrl("/login?logout")
            .permitAll())
        .exceptionHandling(e -> e.accessDeniedHandler(audit.accessDeniedHandler("/403")))
        // H2 console posts its own forms and uses frames
        .csrf(csrf -> csrf.ignoringRequestMatchers(antMatcher("/h2-console/**")))
        .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
    return http.build();
  }
}
