<% request.setAttribute("pageTitle", "Career target"); %>
<%@ include file="header.jspf" %>
<div class="page-head"><div class="page-head__text"><h1>Choose a role to work toward</h1><p class="lead">Your target is saved to your account and restored when you sign in.</p></div></div>

<section class="panels roles" aria-label="Career roles">
  <c:forEach items="${roles}" var="role">
    <article class="panel role${targetRoleId == role.id ? ' role--current' : ''}">
      <h2 class="role__name"><c:out value="${role.name}"/></h2>
      <p class="block__note"><c:out value="${role.description}"/></p>
      <details><summary>Required skills</summary><ul class="role-skills"><c:forEach items="${requirementsByRole[role.id]}" var="requirement"><li><c:out value="${requirement.skill.name}"/> <span class="measured">level ${requirement.requiredLevel}</span> · weight <span class="measured">${requirement.weight}</span></li></c:forEach></ul></details>
      <c:choose>
        <c:when test="${targetRoleId == role.id}"><p class="chip chip--you selected">Current target</p></c:when>
        <c:otherwise><form method="post"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="roleId" value="${role.id}"><button type="submit" class="btn">Select role</button></form></c:otherwise>
      </c:choose>
    </article>
  </c:forEach>
</section>
<%@ include file="footer.jspf" %>
