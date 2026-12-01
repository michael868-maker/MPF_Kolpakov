<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="uk">
<head>
  <meta charset="utf-8">
  <title>Каталог книг</title>
  <style>
    body { font-family: sans-serif; max-width: 860px; margin: 2rem auto; }
    form { display: flex; gap: .5rem; margin-bottom: 1rem; }
    input[name=q] { flex: 1; }
    li { margin: .35rem 0; }
    .muted { color: #777; }
    .pager { display: flex; gap: 1rem; align-items: center; margin-top: 1rem; }
  </style>
</head>
<body>
<h1>Каталог книг</h1>
<p class="muted"><c:out value="${welcome}"/></p>

<form method="get" action="<c:url value='/books'/>">
  <input name="q" value="<c:out value='${q}'/>" placeholder="Пошук за назвою або автором">
  <select name="sort">
    <option value="id,asc" ${sort == 'id,asc' ? 'selected' : ''}>За замовчуванням</option>
    <option value="title,asc" ${sort == 'title,asc' ? 'selected' : ''}>Назва А-Я</option>
    <option value="title,desc" ${sort == 'title,desc' ? 'selected' : ''}>Назва Я-А</option>
    <option value="author,asc" ${sort == 'author,asc' ? 'selected' : ''}>Автор А-Я</option>
    <option value="pubYear,desc" ${sort == 'pubYear,desc' ? 'selected' : ''}>Спочатку нові</option>
    <option value="pubYear,asc" ${sort == 'pubYear,asc' ? 'selected' : ''}>Спочатку старі</option>
  </select>
  <select name="size">
    <option value="5" ${result.size == 5 ? 'selected' : ''}>5</option>
    <option value="10" ${result.size == 10 ? 'selected' : ''}>10</option>
    <option value="20" ${result.size == 20 ? 'selected' : ''}>20</option>
  </select>
  <button>Знайти</button>
</form>

<p class="muted">Знайдено: ${result.total}</p>

<c:if test="${empty result.items}">
  <p>Нічого не знайдено.</p>
</c:if>

<ul>
  <c:forEach var="b" items="${result.items}">
    <li>
      <a href="<c:url value='/books/${b.id}'/>"><c:out value="${b.title}"/></a>
      — <c:out value="${b.author}"/> (${b.pubYear})
    </li>
  </c:forEach>
</ul>

<div class="pager">
  <c:if test="${result.hasPrevious}">
    <c:url var="prevUrl" value="/books">
      <c:param name="q" value="${q}"/>
      <c:param name="sort" value="${sort}"/>
      <c:param name="size" value="${result.size}"/>
      <c:param name="page" value="${result.page - 1}"/>
    </c:url>
    <a href="${prevUrl}">&larr; Назад</a>
  </c:if>
  <span>Сторінка ${result.page + 1} з ${result.totalPages}</span>
  <c:if test="${result.hasNext}">
    <c:url var="nextUrl" value="/books">
      <c:param name="q" value="${q}"/>
      <c:param name="sort" value="${sort}"/>
      <c:param name="size" value="${result.size}"/>
      <c:param name="page" value="${result.page + 1}"/>
    </c:url>
    <a href="${nextUrl}">Далі &rarr;</a>
  </c:if>
</div>

<p class="muted">JSON API: <a href="<c:url value='/api/books'/>">/api/books</a> · Інформація про застосунок і біни: <a href="<c:url value='/api/info'/>">/api/info</a></p>
</body>
</html>
