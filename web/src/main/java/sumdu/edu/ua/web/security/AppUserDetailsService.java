package sumdu.edu.ua.web.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.service.UserService;

/**
 * Loads users for Spring Security from our database (through the core UserService).
 * Spring Security then compares the entered password with the stored BCrypt hash.
 */
@Service
public class AppUserDetailsService implements UserDetailsService {

  private final UserService userService;

  public AppUserDetailsService(UserService userService) {
    this.userService = userService;
  }

  @Override
  public UserDetails loadUserByUsername(String username) {
    User user;
    try {
      user = userService.findByUsername(username);
    } catch (NotFoundException e) {
      throw new UsernameNotFoundException("User not found: " + username);
    }
    String role = user.getRole();
    if (role == null || role.isBlank()) {
      role = UserService.ROLE_USER;
    }
    return org.springframework.security.core.userdetails.User
        .withUsername(user.getUsername())
        .password(user.getPasswordHash())
        .roles(role)                         // "ADMIN" -> authority ROLE_ADMIN
        .disabled(!user.isEnabled())         // e-mail not confirmed -> login refused
        .build();
  }
}
