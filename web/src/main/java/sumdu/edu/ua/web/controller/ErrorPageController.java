package sumdu.edu.ua.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * GET /error-page - target of the redirect from ErrorPageAdvice.
 * status, messageKey, detail, path come as flash attributes and are already in the model.
 */
@Controller
public class ErrorPageController {

  @GetMapping("/error-page")
  public String errorPage(Model model) {
    if (!model.containsAttribute("messageKey")) {
      // opened directly, without a redirect
      model.addAttribute("status", 400);
      model.addAttribute("error", "Bad Request");
      model.addAttribute("messageKey", "error.badRequest");
    }
    return "error";
  }
}
