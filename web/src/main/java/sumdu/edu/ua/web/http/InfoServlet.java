package sumdu.edu.ua.web.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import sumdu.edu.ua.web.service.AppInfoService;

import java.io.IOException;

/**
 * GET /api/info - settings from application.properties and the list of project beans.
 */
public class InfoServlet extends HttpServlet {

  private final AppInfoService infoService;
  private final ObjectMapper om;

  public InfoServlet(AppInfoService infoService, ObjectMapper om) {
    this.infoService = infoService;
    this.om = om;
  }

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    resp.setContentType("application/json;charset=UTF-8");
    om.writerWithDefaultPrettyPrinter().writeValue(resp.getWriter(), infoService.info());
  }
}
