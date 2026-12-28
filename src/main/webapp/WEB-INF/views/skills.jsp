<% request.setAttribute("pageTitle", "Your skills"); %>
<%@ include file="header.jspf" %>
<div class="page-head"><div class="page-head__text"><h1>Your current skills</h1></div></div>

<div class="workspace">
  <aside class="workspace__side">
    <section class="block block--form" aria-labelledby="add-title">
      <h2 id="add-title">Add or update a skill</h2>
      <form method="post" class="form"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <input type="hidden" name="action" value="save">
        <div class="field"><label for="skillId">Skill</label><div class="select"><select id="skillId" name="skillId" required class="input"><option value="">Select a skill</option><c:forEach items="${allSkills}" var="skill"><option value="${skill.id}"><c:out value="${skill.name}"/></option></c:forEach></select></div></div>
        <div class="field"><label for="proficiency">Proficiency (1 to 5)</label><div class="select"><select id="proficiency" name="proficiency" required class="input"><c:forEach begin="1" end="5" var="level"><option value="${level}">${level}</option></c:forEach></select></div></div>
        <button type="submit" class="btn btn--primary btn--block">Save skill</button>
      </form>
    </section>
    <section class="block block--quiet"><%@ include file="levels.jspf" %></section>
  </aside>

  <section class="block workspace__main" aria-labelledby="tracked-title">
    <div class="block__head"><h2 id="tracked-title">Tracked skills</h2><c:if test="${not empty studentSkills}"><span class="block__count measured">${studentSkills.size()}</span></c:if></div>
    <c:choose>
      <c:when test="${empty studentSkills}"><div class="empty"><p>No skills yet. Add your first skill with the form.</p></div></c:when>
      <c:otherwise>
        <table class="table table--skills">
          <thead><tr><th scope="col">Skill</th><th scope="col">Self rating</th><th scope="col">Demonstrated level</th><th scope="col" class="action-col">Action</th></tr></thead>
          <tbody>
            <c:forEach items="${studentSkills}" var="entry">
              <tr style="--v:${entry.proficiency}">
                <th scope="row" data-label="Skill"><c:out value="${entry.skill.name}"/></th>
                <td data-label="Self rating"><span class="level"><span class="meter" aria-hidden="true"><span class="meter__you"></span></span><span>Level <span class="measured t-you">${entry.proficiency}</span></span></span></td>
                <td data-label="Demonstrated level"><c:choose><c:when test="${empty entry.demonstratedLevel}"><span class="block__note">No quiz or project evidence yet</span></c:when><c:otherwise><span class="measured">Level ${entry.demonstratedLevel}</span></c:otherwise></c:choose></td>
                <td class="action-col"><form method="post"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="action" value="remove"><input type="hidden" name="skillId" value="${entry.skill.id}"><button type="submit" class="btn btn--sm danger" aria-label="Remove ${fn:escapeXml(entry.skill.name)}">Remove</button></form></td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </c:otherwise>
    </c:choose>
  </section>
</div>
<%@ include file="footer.jspf" %>
