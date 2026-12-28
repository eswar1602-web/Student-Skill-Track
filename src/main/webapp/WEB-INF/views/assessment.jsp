<% request.setAttribute("pageTitle", "Assessments"); %>
<%@ include file="header.jspf" %>
<div class="page-head"><div class="page-head__text"><h1>Assess your skills</h1><p class="lead">Quiz results contribute to demonstrated proficiency. Self ratings stay separate.</p></div></div>
<div class="workspace">
  <aside class="workspace__side">
    <section class="block block--form" aria-labelledby="quiz-title"><h2 id="quiz-title">Skill quiz</h2>
      <form method="get" class="form"><div class="field"><label for="quizSkillId">Choose a skill</label><div class="select"><select class="input" id="quizSkillId" name="skillId" required><option value="">Select a skill</option><c:forEach items="${skills}" var="skill"><option value="${skill.id}"<c:if test="${quizSkill.id == skill.id}"> selected</c:if>><c:out value="${skill.name}"/></option></c:forEach></select></div></div><button class="btn" type="submit">Open quiz</button></form>
      <c:if test="${not empty quizSkill}">
        <c:choose><c:when test="${empty questions}"><p class="field__help">No active questions are available for this skill yet.</p></c:when><c:otherwise>
          <form method="post" class="form quiz"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="action" value="mcq"><input type="hidden" name="skillId" value="${quizSkill.id}">
            <c:forEach items="${questions}" var="question" varStatus="q"><fieldset class="question"><legend><span class="measured">${q.count}.</span> <c:out value="${question.prompt}"/></legend><c:forEach items="${question.options}" var="option"><label class="choice"><input type="radio" name="answer_${question.id}" value="${option.id}" required><span><c:out value="${option.text}"/></span></label></c:forEach></fieldset></c:forEach>
            <button class="btn btn--primary btn--block" type="submit">Submit quiz</button>
          </form>
        </c:otherwise></c:choose>
      </c:if>
    </section>
    <section class="block block--form" aria-labelledby="manual-title"><h2 id="manual-title">Record an external score</h2><p class="block__note">This adds a history entry. It does not change demonstrated proficiency.</p>
      <form method="post" class="form"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="action" value="manual"><div class="field"><label for="manualSkillId">Skill</label><div class="select"><select id="manualSkillId" name="skillId" required class="input"><option value="">Select a skill</option><c:forEach items="${skills}" var="skill"><option value="${skill.id}"><c:out value="${skill.name}"/></option></c:forEach></select></div></div><div class="field"><label for="score">Score (0 to 100)</label><input id="score" type="number" name="score" min="0" max="100" required inputmode="numeric" class="input"></div><button type="submit" class="btn btn--primary btn--block">Save score</button></form>
    </section>
  </aside>
  <section class="block workspace__main" aria-labelledby="history-title"><div class="block__head"><h2 id="history-title">Assessment history</h2><c:if test="${not empty assessments}"><span class="block__count measured">${assessments.size()}</span></c:if></div>
    <c:choose><c:when test="${empty assessments}"><div class="empty"><p>No assessments recorded yet.</p></div></c:when><c:otherwise>
      <table class="table table--history"><thead><tr><th scope="col">Skill</th><th scope="col">Type</th><th scope="col">Score</th><th scope="col" class="date-col">Date</th></tr></thead><tbody>
        <c:forEach items="${assessments}" var="assessment"><tr style="--s:${assessment.score}"><th scope="row" data-label="Skill"><c:out value="${assessment.skill.name}"/></th><td data-label="Type"><c:choose><c:when test="${assessment.type == 'mcq'}">Quiz (${assessment.totalQuestions} questions)</c:when><c:otherwise>External score</c:otherwise></c:choose></td><td data-label="Score"><span class="score"><span class="measured t-you">${assessment.score}%</span><span class="score__bar" aria-hidden="true"><span class="score__fill"></span></span></span></td><td class="date-col measured t-req" data-label="Date"><c:choose><c:when test="${empty assessment.assessmentDate}">Not recorded</c:when><c:otherwise><c:set var="stamp" value="${assessment.assessmentDate.toString()}"/><time datetime="${stamp}">${fn:replace(fn:substring(stamp, 0, 16), 'T', ' ')}</time></c:otherwise></c:choose></td></tr></c:forEach>
      </tbody></table>
    </c:otherwise></c:choose>
  </section>
</div>
<%@ include file="footer.jspf" %>
