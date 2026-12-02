package sumdu.edu.ua.web.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Registration form (auth/register.html). Messages: NotBlank.registerForm.username etc. in messages*.properties.
 */
public class RegisterForm {

  @NotBlank
  @Pattern(regexp = "[A-Za-z0-9_.-]{3,64}")
  private String username;

  @NotBlank
  @Email
  @Size(max = 128)
  private String email;

  @NotBlank
  @Size(min = 6, max = 100)
  private String password;

  @NotBlank
  private String confirmPassword;

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }

  public String getConfirmPassword() {
    return confirmPassword;
  }

  public void setConfirmPassword(String confirmPassword) {
    this.confirmPassword = confirmPassword;
  }
}
