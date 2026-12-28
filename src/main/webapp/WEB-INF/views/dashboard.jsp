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
    <h2 class="panel__title">Readiness</h2>
    <c:choose>
      <c:when test="${not empty targetRole}">
        <p class="reading"><span class="measured">${matchPercentage}</span><span class="reading__unit">%</span></p>
        <p class="panel__note">ready for <c:out value="${targetRole.name}"/></p>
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
  <c:if test="${not empty targetRole}">
    <div class="panel"><h2 class="panel__title">Practical projects</h2><p class="panel__figure"><span class="measured">${taskDone}</span><span class="panel__of"> / <span class="measured">${taskTotal}</span></span></p><p class="panel__note"><a class="text-link" href="${ctx}/projects">Plan and track projects</a></p></div>
    <div class="panel"><h2 class="panel__title">Verified evidence</h2><p class="panel__figure"><span class="measured">${evidenceVerified}</span></p><p class="panel__note"><span class="measured">${evidencePending}</span> pending review · <a class="text-link" href="${ctx}/projects">Submit a repository</a></p></div>
  </c:if>
  <div class="panel">
    <h2 class="panel__title">Current skills</h2>
    <p class="panel__figure"><span class="measured">${skills.size()}</span></p>
    <p class="panel__note">skills tracked</p>
  </div>
  <div class="panel">
    <h2 class="panel__title">Milestones</h2>
    <c:choose>
      <c:when test="${empty targetRole}"><p class="panel__value panel__value--empty">Select a career first</p></c:when>
      <c:when test="${milestoneTotal == 0}"><p class="panel__value">No roadmap steps left</p></c:when>
      <c:otherwise>
        <p class="panel__figure"><span class="measured">${milestonesDone}</span><span class="panel__of"> / <span class="measured">${milestoneTotal}</span></span></p>
        <p class="panel__note">roadmap steps complete · <a class="text-link" href="${ctx}/roadmap">Open roadmap</a></p>
      </c:otherwise>
    </c:choose>
  </div>
</section>

<section class="block" aria-labelledby="history-title">
  <div class="block__head block__head--stack">
    <h2 id="history-title">Skill levels over time</h2>
    <p class="block__note">Self ratings, quiz results and approved project evidence appear here.</p>
  </div>
  <div id="history-wrap" hidden>
    <div class="chart" id="history-canvas-box"><canvas id="history-chart" data-endpoint="${fn:escapeXml(ctx)}/dashboard/data" role="img" aria-label="Line chart of your skill levels over time. The table below lists the same data."></canvas></div>
    <details class="chart-table">
      <summary>Show as table</summary>
      <table class="table">
        <thead><tr><th scope="col">Recorded</th><th scope="col">Skill</th><th scope="col" class="num-col">Level</th></tr></thead>
        <tbody id="history-table-body"></tbody>
      </table>
    </details>
  </div>
  <div class="empty" id="history-empty" hidden><p>No history yet. Save a skill level on the <a class="text-link" href="${ctx}/skills">Skills page</a> to start your chart.</p></div>
  <div class="error" id="history-error" role="alert" hidden>Your skill history could not be loaded. Refresh the page to try again.</div>
  <noscript><div class="empty"><p>Turn on JavaScript to see your skill history chart.</p></div></noscript>
</section>

<section class="block" aria-labelledby="readiness-history-title">
  <div class="block__head block__head--stack"><h2 id="readiness-history-title">Career readiness over time</h2><p class="block__note">A point is saved when your weighted readiness changes and you return to the dashboard.</p></div>
  <div id="readiness-wrap" hidden><div class="chart"><canvas id="readiness-chart" data-endpoint="${fn:escapeXml(ctx)}/dashboard/data" role="img" aria-label="Line chart of weighted career readiness over time."></canvas></div><details class="chart-table"><summary>Show as table</summary><table class="table"><thead><tr><th scope="col">Recorded</th><th scope="col">Target role</th><th scope="col" class="num-col">Readiness</th></tr></thead><tbody id="readiness-table-body"></tbody></table></details></div>
  <div class="empty" id="readiness-empty" hidden><p>Choose a career and make progress to start tracking readiness.</p></div>
  <div class="error" id="readiness-error" role="alert" hidden>Career readiness history could not be loaded. Refresh the page to try again.</div>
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
<script src="https://cdnjs.cloudflare.com/ajax/libs/Chart.js/4.4.1/chart.umd.min.js" integrity="sha512-CQBWl4fJHWbryGE+Pc7UAxWMUMNMWzWxF4SQo9CgkJIN1kx6djDQZjh3Y8SZ1d+6I+1zze6Z7kHXO7q3UyZAWw==" crossorigin="anonymous" referrerpolicy="no-referrer" defer></script>
<script src="${fn:escapeXml(ctx)}/js/dashboard.js" defer></script>
<%@ include file="footer.jspf" %>
