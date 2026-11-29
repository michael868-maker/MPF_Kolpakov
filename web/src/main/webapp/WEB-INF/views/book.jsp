<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="uk">
<head>
  <meta charset="utf-8">
  <title><c:out value="${book.title}"/></title>
  <style>
    body { font-family: sans-serif; max-width: 860px; margin: 2rem auto; }
    li { margin: .5rem 0; }
    .muted { color: #777; font-size: .9em; }
    form.inline { display: inline; }
    textarea { width: 100%; height: 5rem; }
    .add input { width: 100%; }
    .add p { margin: .4rem 0; }
  </style>
</head>
<body>
<p><a href="<c:url value='/books'/>">&larr; До каталогу</a></p>

<h1><c:out value="${book.title}"/></h1>
<p><i><c:out value="${book.author}"/></i>, ${book.pubYear}</p>

<h3>Коментарі (${comments.total})</h3>
<c:if test="${empty comments.items}">
  <p>Ще немає коментарів.</p>
</c:if>
<ul>
  <c:forEach var="cm" items="${comments.items}">
    <li>
      <b><c:out value="${cm.author}"/>:</b> <c:out value="${cm.text}"/>
      <span class="muted">(${cm.createdAt})</span>
      <form class="inline" method="post" action="<c:url value='/books/${book.id}/comments/${cm.id}/delete'/>">
        <button type="submit">Видалити</button>
      </form>
    </li>
  </c:forEach>
</ul>
<p class="muted">Видалити коментар можна лише протягом 24 годин після створення.</p>

<h3>Додати коментар</h3>
<form class="add" method="post" action="<c:url value='/books/${book.id}/comments'/>">
  <p><input name="author" placeholder="Ваше ім'я" required maxlength="64"></p>
  <p><textarea name="text" placeholder="Ваш коментар" required maxlength="1000"></textarea></p>
  <button type="submit">Додати</button>
</form>

<p class="muted">JSON: <a href="<c:url value='/api/books/${book.id}/comments'/>">/api/books/${book.id}/comments</a></p>
</body>
</html>
