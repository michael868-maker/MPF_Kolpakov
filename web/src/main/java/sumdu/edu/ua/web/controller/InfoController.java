package sumdu.edu.ua.web.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import sumdu.edu.ua.web.service.AppInfoService;

import java.util.Map;

/**
 * GET /info - application settings, beans and registered routes.
 */
@RestController
public class InfoController {

  private final AppInfoService infoService;

  public InfoController(AppInfoService infoService) {
    this.infoService = infoService;
  }

  @GetMapping("/info")
  public Map<String, Object> info() {
    return infoService.info();
  }
}
