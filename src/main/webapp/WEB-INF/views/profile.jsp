<% request.setAttribute("pageTitle", "Student profile"); %>
<%@ include file="header.jspf" %>
<div class="page-head"><div class="page-head__text"><h1>Your profile</h1><p class="lead">Add context that helps you choose and plan toward a career.</p></div></div>
<section class="block block--form" aria-labelledby="profile-title"><h2 id="profile-title">Education and goals</h2>
<form method="post" class="form"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
<div class="field"><label for="name">Name</label><input class="input" id="name" name="name" maxlength="100" required value="<c:out value='${profile.name}'/>" autocomplete="name"></div>
<div class="field"><label for="education">Education</label><input class="input" id="education" name="education" maxlength="160" value="<c:out value='${profile.education}'/>" placeholder="Degree, year, or area of study"></div>
<div class="field"><label for="interests">Interests</label><textarea class="input" id="interests" name="interests" maxlength="4000" rows="4"><c:out value="${profile.interests}"/></textarea></div>
<div class="field"><label for="careerGoals">Career goals</label><textarea class="input" id="careerGoals" name="careerGoals" maxlength="4000" rows="4"><c:out value="${profile.careerGoals}"/></textarea></div>
<button class="btn btn--primary" type="submit">Save profile</button></form></section>
<%@ include file="footer.jspf" %>
