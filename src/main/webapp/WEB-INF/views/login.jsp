<% request.setAttribute("pageTitle", "Sign in"); %>
<%@ include file="header.jspf" %>
<section class="auth" aria-labelledby="auth-title">
  <div class="auth__intro">
    <h1 id="auth-title">Welcome to SkillTrack</h1>
    <p class="lead">Discover the skills that move you toward your career.</p>
    <%@ include file="levels.jspf" %>
  </div>
  <div class="auth__form">
    <form method="post" class="form"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
      <div class="field"><label for="email">Email</label><input id="email" type="email" name="email" required autocomplete="email" class="input"></div>
      <div class="field"><label for="password">Password</label><input id="password" type="password" name="password" required autocomplete="current-password" class="input"></div>
      <button type="submit" class="btn btn--primary btn--block">Sign in</button>
    </form>
    <p class="auth__switch">New here? <a href="${ctx}/register">Create an account</a></p>
  </div>
</section>
<%@ include file="footer.jspf" %>
