package sumdu.edu.ua.web.form;

import sumdu.edu.ua.core.domain.Comment;

/**
 * Comment on the user's page: comment fields + title of the book it belongs to.
 */
public class UserCommentView extends CommentView {

  private final long bookId;
  private final String bookTitle;

  public UserCommentView(Comment comment, String bookTitle) {
    super(comment);
    this.bookId = comment.getBookId();
    this.bookTitle = bookTitle;
  }

  public long getBookId() {
    return bookId;
  }

  public String getBookTitle() {
    return bookTitle;
  }
}
