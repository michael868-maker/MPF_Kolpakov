<#-- "New book" letter. Model: id, title, author, year (number), added (Date),
     comments (list of strings, may be empty), rareBeforeYear, bookUrl, logoUrl. -->
<#include "layout/header.ftl">

<h2 style="margin:0 0 16px; font-size:20px; color:#1f3b5c;">Нова книга додана до каталогу</h2>

<#-- styled message panel -->
<table role="presentation" width="100%" cellpadding="0" cellspacing="0"
       style="background:#eef6ff; border:1px solid #b6d4fe; border-left:5px solid #1f6feb; border-radius:6px; margin-bottom:18px;">
  <tr>
    <td style="padding:14px 18px; font-size:15px; line-height:1.6;">
      <div>Назва: <b>${title}</b></div>
      <div>Автор: <b>${author}</b></div>
      <div>Рік видання: <b>${year?c}</b></div>
      <div>Дата додавання: <b>${added?string("yyyy-MM-dd HH:mm")}</b></div>
    </td>
  </tr>
</table>

<#-- conditional block: rare edition -->
<#if year < rareBeforeYear>
  <p style="margin:0 0 18px; padding:10px 14px; background:#fff4e0; border:1px solid #f0c36d; border-radius:6px; color:#a36b00;">
    <b>Раритетне видання!</b> Книгу видано у ${year?c} році, раніше ніж ${rareBeforeYear?c}.
  </p>
<#else>
  <p style="margin:0 0 18px; color:#57606a;">Сучасне видання (${year?c} рік).</p>
</#if>

<#-- list of comments, if the book already has them -->
<#if comments?? && comments?has_content>
  <p style="margin:0 0 6px;"><b>Відгуки читачів (${comments?size}):</b></p>
  <ul style="margin:0 0 18px; padding-left:20px;">
    <#list comments as c>
      <li style="margin-bottom:4px;">${c}</li>
    </#list>
  </ul>
<#else>
  <p style="margin:0 0 18px; color:#57606a;">Відгуків поки немає - станьте першим!</p>
</#if>

<p style="margin:0 0 6px;">
  <a href="${bookUrl}"
     style="display:inline-block; background:#2e7d32; color:#ffffff; padding:10px 18px; text-decoration:none; border-radius:5px; font-weight:bold;">
    Переглянути книгу
  </a>
</p>

<#include "layout/footer.ftl">
