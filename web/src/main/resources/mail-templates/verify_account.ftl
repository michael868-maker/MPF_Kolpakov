<#-- Registration letter. Model: username, confirmUrl, logoUrl. -->
<#include "layout/header.ftl">

<h2 style="margin:0 0 16px; font-size:20px; color:#1f3b5c;">Підтвердіть вашу електронну адресу</h2>

<p style="margin:0 0 14px; font-size:15px; line-height:1.6;">
  Вітаємо, <b>${username}</b>! Ви зареєструвалися в каталозі книг BookApp.
  Щоб активувати акаунт, натисніть кнопку нижче.
</p>

<p style="margin:0 0 18px;">
  <a href="${confirmUrl}"
     style="display:inline-block; background:#1f6feb; color:#ffffff; padding:10px 18px; text-decoration:none; border-radius:5px; font-weight:bold;">
    Підтвердити акаунт
  </a>
</p>

<p style="margin:0 0 6px; font-size:12px; color:#57606a;">Або відкрийте посилання: ${confirmUrl}</p>
<p style="margin:0; font-size:12px; color:#57606a;">Якщо ви не реєструвалися, просто проігноруйте цей лист.</p>

<#include "layout/footer.ftl">
