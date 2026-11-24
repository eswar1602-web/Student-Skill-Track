<% request.setAttribute("pageTitle", "Create your account"); %>
<%@ include file="header.jspf" %>
<section class="auth" aria-labelledby="auth-title">
  <div class="auth__intro">
    <h1 id="auth-title">Create your account</h1>
    <p class="lead">Start tracking the skills behind your career goals.</p>
    <%@ include file="levels.jspf" %>
  </div>
  <div class="auth__form">
    <form method="post" class="form"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
      <div class="field"><label for="name">Name</label><input id="name" type="text" name="name" maxlength="100" required autocomplete="name" class="input"></div>
      <div class="field"><label for="email">Email</label><input id="email" type="email" name="email" maxlength="100" required autocomplete="email" class="input"></div>
      <div class="field"><label for="password">Password</label><input id="password" type="password" name="password" minlength="8" required autocomplete="new-password" class="input" aria-describedby="password-help"><p class="field__help" id="password-help">At least 8 characters</p></div>
      <button type="submit" class="btn btn--primary btn--block">Create account</button>
    </form>
    <p class="auth__switch">Already registered? <a href="${ctx}/login">Sign in</a></p>
  </div>
</section>
<%@ include file="footer.jspf" %>
