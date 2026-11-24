<% request.setAttribute("pageTitle", "Assessments"); %>
<%@ include file="header.jspf" %>
<div class="page-head"><div class="page-head__text"><h1>Record your progress</h1></div></div>

<div class="workspace">
  <aside class="workspace__side">
    <section class="block block--form" aria-labelledby="new-title">
      <h2 id="new-title">New assessment</h2>
      <form method="post" class="form"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <div class="field"><label for="skillId">Skill</label><div class="select"><select id="skillId" name="skillId" required class="input"><option value="">Select a skill</option><c:forEach items="${skills}" var="skill"><option value="${skill.id}"><c:out value="${skill.name}"/></option></c:forEach></select></div></div>
        <div class="field"><label for="score">Score (0 to 100)</label><input id="score" type="number" name="score" min="0" max="100" required inputmode="numeric" class="input"></div>
        <button type="submit" class="btn btn--primary btn--block">Save assessment</button>
      </form>
      <p class="field__help">The date is stored automatically when you save.</p>
    </section>
  </aside>

  <section class="block workspace__main" aria-labelledby="history-title">
    <div class="block__head"><h2 id="history-title">Assessment history</h2><c:if test="${not empty assessments}"><span class="block__count measured">${assessments.size()}</span></c:if></div>
    <c:choose>
      <c:when test="${empty assessments}"><div class="empty"><p>No assessments recorded yet.</p></div></c:when>
      <c:otherwise>
        <table class="table table--history">
          <thead><tr><th scope="col">Skill</th><th scope="col">Score</th><th scope="col" class="date-col">Date recorded</th></tr></thead>
          <tbody>
            <c:forEach items="${assessments}" var="assessment">
              <tr style="--s:${assessment.score}">
                <th scope="row" data-label="Skill"><c:out value="${assessment.skill.name}"/></th>
                <td data-label="Score"><span class="score"><span class="measured t-you">${assessment.score}</span><span class="score__bar" aria-hidden="true"><span class="score__fill"></span></span></span></td>
                <td class="date-col measured t-req" data-label="Date recorded"><c:choose><c:when test="${empty assessment.assessmentDate}">Not recorded</c:when><c:otherwise><c:set var="stamp" value="${assessment.assessmentDate.toString()}"/><time datetime="${stamp}">${fn:replace(fn:substring(stamp, 0, 16), 'T', ' ')}</time></c:otherwise></c:choose></td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </c:otherwise>
    </c:choose>
  </section>
</div>
<%@ include file="footer.jspf" %>
