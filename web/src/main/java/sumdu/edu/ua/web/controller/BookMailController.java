package sumdu.edu.ua.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.service.BookService;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.web.mail.MailService;

import java.util.List;

/**
 * E-mail about an existing book:
 *   GET  /books/{id}/mail-preview - the letter rendered by FreeMarker, shown in the browser
 *   POST /books/{id}/mail         - send this letter (e.g. for an old book to check the "rare" block)
 */
@Controller
public class BookMailController {

  private final BookService bookService;
  private final CommentService commentService;
  private final MailService mailService;

  public BookMailController(BookService bookService, CommentService commentService, MailService mailService) {
    this.bookService = bookService;
    this.commentService = commentService;
    this.mailService = mailService;
  }

  @GetMapping(value = "/books/{id}/mail-preview", produces = "text/html;charset=UTF-8")
  @ResponseBody
  public String preview(@PathVariable long id) {
    Book book = bookService.getById(id);
    return mailService.renderNewBookEmail(book, commentTexts(id));
  }

  @PostMapping("/books/{id}/mail")
  public String send(@PathVariable long id, RedirectAttributes redirect) {
    Book book = bookService.getById(id);
    if (!mailService.isEnabled()) {
      redirect.addFlashAttribute("mailKey", "flash.mailDisabled");
    } else {
      try {
        mailService.sendNewBookEmail(book, commentTexts(id));
        redirect.addFlashAttribute("mailKey", "flash.mailSent");
      } catch (RuntimeException e) {
        redirect.addFlashAttribute("mailKey", "flash.mailFailed");
      }
    }
    return "redirect:/books/" + id;
  }

  private List<String> commentTexts(long bookId) {
    return commentService.list(bookId, null, null, 0, 20).getItems().stream()
        .map(Comment::getText)
        .toList();
  }
}
