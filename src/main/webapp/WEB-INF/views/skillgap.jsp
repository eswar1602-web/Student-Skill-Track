<% request.setAttribute("pageTitle", "Skill gap"); %>
<%@ include file="header.jspf" %>
<section class="panels gap-head" aria-labelledby="role-title">
  <div class="panel gap-head__role">
    <h1 id="role-title"><c:out value="${targetRole.name}"/></h1>
    <a class="btn" href="${ctx}/skills">Update skills</a>
  </div>
  <div class="panel gap-head__match">
    <p class="panel__title" id="match-label">Weighted career readiness</p>
    <p class="reading" aria-describedby="match-label"><span class="measured">${matchPercentage}</span><span class="reading__unit">%</span></p>
    <div class="match" style="--v:${matchPercentage}" aria-hidden="true"><span class="match__fill"></span></div>
  </div>
</section>

<section class="block" aria-labelledby="rec-title">
  <div class="block__head block__head--stack">
    <h2 id="rec-title">Recommendations</h2>
    <p class="block__note">Readiness uses the role’s skill weights. Demonstrated level is used when a quiz or reviewed project exists. Otherwise your self rating is used.</p>
  </div>
  <table class="table table--gaps">
    <thead><tr><th scope="col">Skill</th><th scope="col" class="num-col">Self rating</th><th scope="col" class="num-col">Demonstrated</th><th scope="col" class="num-col">Used</th><th scope="col" class="num-col">Required</th><th scope="col" class="meter-col"><span class="visually-hidden">Level against requirement</span></th><th scope="col" class="num-col">Gap</th><th scope="col">Priority</th></tr></thead>
    <tbody>
      <c:forEach items="${gaps}" var="gap">
        <tr style="--v:${gap.studentLevel};--r:${gap.requiredLevel}">
          <th scope="row" data-label="Skill"><c:out value="${gap.skill.name}"/></th>
          <td class="num-col measured t-you" data-label="Self rating">${gap.selfReportedLevel}</td>
          <td class="num-col measured" data-label="Demonstrated"><c:choose><c:when test="${empty gap.demonstratedLevel}">—</c:when><c:otherwise>${gap.demonstratedLevel}</c:otherwise></c:choose></td>
          <td class="num-col measured t-you" data-label="Used">${gap.studentLevel}</td>
          <td class="num-col measured t-req" data-label="Required">${gap.requiredLevel}</td>
          <td class="meter-col" aria-hidden="true"><span class="meter meter--wide"><span class="meter__you"></span><span class="meter__req"></span></span></td>
          <td class="num-col measured" data-label="Gap">${gap.gap}</td>
          <td data-label="Priority"><c:choose><c:when test="${gap.gap == 0}"><span class="chip chip--ok">Ready</span></c:when><c:when test="${gap.highPriority}"><span class="chip chip--bad priority">High · weight ${gap.weight}</span></c:when><c:otherwise><span class="chip">Priority ${gap.priorityScore}</span></c:otherwise></c:choose></td>
        </tr>
      </c:forEach>
    </tbody>
  </table>
</section>
<%@ include file="footer.jspf" %>
