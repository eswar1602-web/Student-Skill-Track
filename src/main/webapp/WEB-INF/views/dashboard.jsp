<% request.setAttribute("pageTitle", "Dashboard"); %>
<%@ include file="header.jspf" %>
<div class="page-head">
  <div class="page-head__text">
    <h1>Welcome back, <c:out value="${sessionScope.student.name}"/>.</h1>
    <p class="lead">See where you stand and choose your next learning step.</p>
  </div>
  <a class="btn" href="${ctx}/career">Choose career</a>
</div>

<section class="panels overview" aria-label="Overview">
  <div class="panel panel--lead">
    <h2 class="panel__title">Skill match</h2>
    <c:choose>
      <c:when test="${not empty targetRole}">
        <p class="reading"><span class="measured">${matchPercentage}</span><span class="reading__unit">%</span></p>
        <p class="panel__note">of target requirements</p>
        <div class="match" style="--v:${matchPercentage}" aria-hidden="true"><span class="match__fill"></span></div>
      </c:when>
      <c:otherwise>
        <p class="panel__value panel__value--empty panel__value--foot">Select a career to calculate</p>
      </c:otherwise>
    </c:choose>
  </div>
  <div class="panel">
    <h2 class="panel__title">Target career</h2>
    <c:choose>
      <c:when test="${not empty targetRole}"><p class="panel__value"><c:out value="${targetRole.name}"/></p></c:when>
      <c:otherwise><p class="panel__value panel__value--empty">Not selected yet</p></c:otherwise>
    </c:choose>
  </div>
  <div class="panel">
    <h2 class="panel__title">Current skills</h2>
    <p class="panel__figure"><span class="measured">${skills.size()}</span></p>
    <p class="panel__note">skills tracked</p>
  </div>
</section>

<section class="block" aria-labelledby="gaps-title">
  <div class="block__head">
    <h2 id="gaps-title">Major skill gaps</h2>
    <a class="text-link" href="${ctx}/skill-gap">View full analysis</a>
  </div>
  <c:choose>
    <c:when test="${empty targetRole}"><div class="empty"><p>Choose a target career to see personalized recommendations.</p></div></c:when>
    <c:when test="${empty majorGaps}"><div class="empty empty--ok"><p>Excellent, no gaps remain for your selected role.</p></div></c:when>
    <c:otherwise>
      <p class="legend" aria-hidden="true"><span class="legend__you">Your level</span><span class="legend__req">Required</span></p>
      <ul class="gap-list">
        <c:forEach items="${majorGaps}" var="gap">
          <li class="gap-row" style="--v:${gap.studentLevel};--r:${gap.requiredLevel}">
            <strong class="gap-row__skill"><c:out value="${gap.skill.name}"/></strong>
            <span class="meter meter--wide" aria-hidden="true"><span class="meter__you"></span><span class="meter__req"></span></span>
            <span class="gap-row__levels measured"><span class="visually-hidden">Level </span><span class="t-you">${gap.studentLevel}</span> / <span class="t-req">${gap.requiredLevel}</span></span>
            <span class="chip">gap <span class="measured">${gap.gap}</span></span>
          </li>
        </c:forEach>
      </ul>
    </c:otherwise>
  </c:choose>
</section>
<%@ include file="footer.jspf" %>
