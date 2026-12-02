package sumdu.edu.ua.core.port;

/**
 * One-way password hashing (BCrypt). Implemented in the web module with Spring Security's PasswordEncoder,
 * so core does not depend on Spring.
 */
public interface PasswordHasher {

  String hash(String rawPassword);
}
