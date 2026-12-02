package sumdu.edu.ua.web.controller;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import sumdu.edu.ua.core.domain.RegistrationResult;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.service.UserService;
import sumdu.edu.ua.web.form.RegisterForm;

/**
 * Login page, registration, e-mail confirmation and the 403 page.
 * POST /login and POST /logout are processed by Spring Security filters, not by this controller.
 */
@Controller
public class AuthController {

  private static final Logger log = LoggerFactory.getLogger(AuthController.class);

  private final UserService userService;

  public AuthController(UserService userService) {
    this.userService = userService;
  }

  @GetMapping("/login")
  public String login(Authentication auth) {
    if (isLoggedIn(auth)) {
      return "redirect:/books";
    }
    return "auth/login";
  }

  @GetMapping("/register")
  public String registerForm(Model model) {
    model.addAttribute("registerForm", new RegisterForm());
    return "auth/register";
  }

  @PostMapping("/register")
  public String register(@Valid @ModelAttribute("registerForm") RegisterForm form,
                         BindingResult result,
                         Model model) {
    if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword())) {
      result.rejectValue("confirmPassword", "register.passwordsDiffer");
    }
    if (result.hasErrors()) {
      return "auth/register";
    }
    try {
      RegistrationResult r = userService.register(form.getUsername(), form.getEmail(), form.getPassword());
      log.info("User registered: username='{}', email='{}', confirmationSent={}",
          r.getUser().getUsername(), r.getUser().getEmail(), r.isConfirmationSent());
      model.addAttribute("username", r.getUser().getUsername());
      model.addAttribute("email", r.getUser().getEmail());
      model.addAttribute("confirmationSent", r.isConfirmationSent());
      return "auth/register-success";
    } catch (ValidationException e) {
      result.reject("register.failed", new Object[] {e.getMessage()}, e.getMessage());
      return "auth/register";
    }
  }

  /**
   * Link from the confirmation letter: /confirm?code=...
   */
  @GetMapping("/confirm")
  public String confirm(@RequestParam(name = "code", required = false) String code, Model model) {
    boolean ok = userService.confirm(code);
    log.info("Account confirmation with code {}: {}", code, ok ? "success" : "failed");
    model.addAttribute("ok", ok);
    return "auth/confirm";
  }

  /**
   * Target of the AccessDeniedHandler forward (status is already 403).
   */
  @RequestMapping("/403")
  @ResponseStatus(HttpStatus.FORBIDDEN)
  public String forbidden() {
    return "error/403";
  }

  private boolean isLoggedIn(Authentication auth) {
    return auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
  }
}
