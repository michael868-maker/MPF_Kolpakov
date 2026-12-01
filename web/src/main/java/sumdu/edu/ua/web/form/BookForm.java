package sumdu.edu.ua.web.form;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Form-backing object for book-form.html (th:object="${bookForm}", th:field="*{title}").
 * Spring binds request parameters title/author/pubYear to these properties via setters.
 * Error texts come from messages*.properties by codes like NotBlank.bookForm.title.
 */
public class BookForm {

  @NotBlank
  @Size(max = 255)
  private String title;

  @NotBlank
  @Size(max = 255)
  private String author;

  @NotNull
  @Min(1)
  @Max(2100)
  private Integer pubYear;

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getAuthor() {
    return author;
  }

  public void setAuthor(String author) {
    this.author = author;
  }

  public Integer getPubYear() {
    return pubYear;
  }

  public void setPubYear(Integer pubYear) {
    this.pubYear = pubYear;
  }
}
