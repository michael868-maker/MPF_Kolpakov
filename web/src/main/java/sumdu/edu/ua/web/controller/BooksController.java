package sumdu.edu.ua.web.controller;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sumdu.edu.ua.config.AppProperties;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.service.BookService;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.web.form.BookForm;
import sumdu.edu.ua.web.form.CommentView;
import sumdu.edu.ua.web.mail.MailService;
import sumdu.edu.ua.web.service.BookAdminService;

/**
 * MVC controller: methods put data into Model and return a view name;
 * Thymeleaf renders templates/{name}.html into HTML.
 */
@Controller
@RequestMapping("/books")
public class BooksController {

  private static final Logger log = LoggerFactory.getLogger(BooksController.class);

  private final BookService bookService;
  private final CommentService commentService;
  private final AppProperties props;
  private final MailService mailService;
  private final BookAdminService bookAdminService;

  public BooksController(BookService bookService, CommentService commentService,
                         AppProperties props, MailService mailService, BookAdminService bookAdminService) {
    this.bookService = bookService;
    this.commentService = commentService;
    this.props = props;
    this.mailService = mailService;
    this.bookAdminService = bookAdminService;
  }

  /**
   * GET /books?q=&page=&size=&sort= -> books.html
   */
  @GetMapping
  public String list(@RequestParam(required = false) String q,
                     @RequestParam(defaultValue = "0") int page,
                     @RequestParam(required = false) Integer size,
                     @RequestParam(defaultValue = BookService.DEFAULT_SORT) String sort,
                     Model model) {
    int pageSize = props.defaultPageSize();
    if (size != null) {
      pageSize = size;
    }
    Page<Book> result = bookService.search(q, page, pageSize, sort);

    model.addAttribute("books", result.getItems());   // collection for th:each
    model.addAttribute("result", result);             // pagination info
    model.addAttribute("q", q);
    model.addAttribute("sort", sort);
    return "books";
  }

  /**
   * GET /books/add -> empty form (book-form.html)
   */
  @GetMapping("/add")
  public String showAddForm(Model model) {
    model.addAttribute("bookForm", new BookForm());
    return "book-form";
  }

  /**
   * POST /books/add - form binding: request parameters -> BookForm, then validation.
   * Errors -> the same form with messages; success -> redirect (Post/Redirect/Get).
   */
  @PostMapping("/add")
  public String addBook(@Valid @ModelAttribute("bookForm") BookForm form,
                        BindingResult result,
                        RedirectAttributes redirect) {
    if (result.hasErrors()) {
      return "book-form";
    }
    try {
      Book saved = bookAdminService.add(form.getTitle(), form.getAuthor(), form.getPubYear());
      log.info("Book created: id={}, title='{}'", saved.getId(), saved.getTitle());
      redirect.addFlashAttribute("flashKey", "flash.bookAdded");
      redirect.addFlashAttribute("mailKey", notifyAboutNewBook(saved));
      return "redirect:/books";
    } catch (ValidationException e) {
      // business rule from core (e.g. year in the future) -> global form error
      result.reject("error.bookInvalid", new Object[] {e.getMessage()}, e.getMessage());
      return "book-form";
    }
  }

  /**
   * GET /books/{id}/edit -> the same form, filled with the book (ADMIN only).
   */
  @GetMapping("/{id}/edit")
  public String showEditForm(@PathVariable long id, Model model) {
    Book book = bookService.getById(id);
    BookForm form = new BookForm();
    form.setTitle(book.getTitle());
    form.setAuthor(book.getAuthor());
    form.setPubYear(book.getPubYear());
    model.addAttribute("bookForm", form);
    model.addAttribute("editId", id);
    return "book-form";
  }

  @PostMapping("/{id}/edit")
  public String editBook(@PathVariable long id,
                         @Valid @ModelAttribute("bookForm") BookForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirect) {
    model.addAttribute("editId", id);
    if (result.hasErrors()) {
      return "book-form";
    }
    try {
      Book updated = bookAdminService.update(id, form.getTitle(), form.getAuthor(), form.getPubYear());
      log.info("Book updated: id={}, title='{}'", updated.getId(), updated.getTitle());
      redirect.addFlashAttribute("flashKey", "flash.bookUpdated");
      return "redirect:/books/" + id;
    } catch (ValidationException e) {
      result.reject("error.bookInvalid", new Object[] {e.getMessage()}, e.getMessage());
      return "book-form";
    }
  }

  /**
   * POST /books/{id}/delete - the book and its comments (cascade), ADMIN only.
   */
  @PostMapping("/{id}/delete")
  public String deleteBook(@PathVariable long id, RedirectAttributes redirect) {
    bookAdminService.delete(id);
    log.info("Book deleted: id={}", id);
    redirect.addFlashAttribute("flashKey", "flash.bookDeleted");
    return "redirect:/books";
  }

  /**
   * Sends the "new book" letter. A mail problem must not break adding the book,
   * so the result is only reported to the user as a flash message.
   */
  private String notifyAboutNewBook(Book book) {
    if (!mailService.isEnabled()) {
      log.warn("E-mail is not configured (RESEND_API_KEY / MAIL_USERNAME or APP_MAIL_ADMIN is empty), letter about book {} not sent", book.getId());
      return "flash.mailDisabled";
    }
    try {
      mailService.sendNewBookEmail(book);
      return "flash.mailSent";
    } catch (RuntimeException e) {
      return "flash.mailFailed";
    }
  }

  /**
   * GET /books/{id} -> book.html (book + comments + comment form)
   */
  @GetMapping("/{id}")
  public String bookPage(@PathVariable long id, Model model) {
    Book book = bookService.getById(id);
    Page<Comment> comments = commentService.list(id, null, null, 0, 50);
    model.addAttribute("book", book);
    model.addAttribute("comments", comments.getItems().stream().map(CommentView::new).toList());
    return "book";
  }
}
