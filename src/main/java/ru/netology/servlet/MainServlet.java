package ru.netology.servlet;

import ru.netology.controller.PostController;
import ru.netology.repository.PostRepository;
import ru.netology.service.PostService;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class MainServlet extends HttpServlet {
  private static final String API_POSTS = "/api/posts";
  private PostController controller;

  @Override
  public void init() {
    var context = new AnnotationConfigApplicationContext();
    context.scan("ru.netology");     context.refresh();
    controller = context.getBean(PostController.class);
  }

  @Override
  protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    try {
      final var path = req.getRequestURI();
      final var method = req.getMethod();

      if (method.equals("GET") && path.equals(API_POSTS)) {
        controller.all(resp);
        return;
      }

      if (method.equals("GET") && path.matches(API_POSTS + "/\\d+")) {
        final long id = extractId(path);
        controller.getById(id, resp);
        return;
      }

      if (method.equals("POST") && path.equals(API_POSTS)) {
        controller.save(req.getReader(), resp);
        return;
      }

      if (method.equals("DELETE") && path.matches(API_POSTS + "/\\d+")) {
        final long id = extractId(path);
        controller.removeById(id, resp);
        return;
      }

      resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
    } catch (Exception e) {
      e.printStackTrace();
      resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
    }
  }

  private long extractId(String path) {
    String idStr = path.substring(path.lastIndexOf('/') + 1);
    try {
      return Long.parseLong(idStr);
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException("Invalid ID in path: " + path, e);
    }
  }
}
