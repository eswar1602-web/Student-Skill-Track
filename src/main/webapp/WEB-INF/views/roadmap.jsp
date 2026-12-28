<% request.setAttribute("pageTitle", "Roadmap"); %>
<%@ include file="header.jspf" %>
<div class="page-head">
  <div class="page-head__text">
    <h1>Roadmap to <c:out value="${targetRole.name}"/></h1>
    <p class="lead">Prerequisites come first. Weighted gap priority orders the remaining steps. Update your level after studying, then build something practical.</p>
  </div>
  <div class="page-head__actions"><a class="btn" href="${ctx}/skills">Update skills</a><a class="btn btn--primary" href="${ctx}/projects">Plan a project</a></div>
</div>

<section class="block" aria-labelledby="steps-title">
  <div class="block__head">
    <h2 id="steps-title">Steps</h2>
    <c:if test="${not empty items}"><span class="block__count"><span class="measured">${completedCount}</span> of <span class="measured">${fn:length(items)}</span> complete</span></c:if>
  </div>
  <c:choose>
    <c:when test="${empty items}"><div class="empty empty--ok"><p>No gaps remain for this role, so there is nothing left on your roadmap.</p></div></c:when>
    <c:otherwise>
      <p class="legend" aria-hidden="true"><span class="legend__you">Your level</span><span class="legend__req">Required</span></p>
      <ol class="roadmap">
        <c:forEach items="${items}" var="item" varStatus="s">
          <li class="roadmap__step${item.completed ? ' roadmap__step--done' : ''}" style="--v:${item.currentLevel};--r:${item.requiredLevel}">
            <div class="roadmap__head">
              <span class="roadmap__num measured" aria-hidden="true">${s.count}</span>
              <h3 class="roadmap__skill"><c:out value="${item.skill.name}"/></h3>
              <span class="meter meter--wide" aria-hidden="true"><span class="meter__you"></span><span class="meter__req"></span></span>
              <span class="gap-row__levels measured"><span class="visually-hidden">Current level </span><span class="t-you">${item.currentLevel}</span> / <span class="visually-hidden">required </span><span class="t-req">${item.requiredLevel}</span></span>
              <span class="chip${item.highPriority ? ' chip--bad' : ''}">gap <span class="measured">${item.gap}</span></span>
            </div>
            <div class="roadmap__body">
              <c:choose>
                <c:when test="${empty item.resources}"><p class="roadmap__none">No resources listed for this skill yet.</p></c:when>
                <c:otherwise>
                  <ul class="roadmap__resources" aria-label="Resources for ${fn:escapeXml(item.skill.name)}">
                    <c:forEach items="${item.resources}" var="r">
                      <li>
                        <c:choose>
                          <c:when test="${fn:startsWith(r.url, 'https://') or fn:startsWith(r.url, 'http://')}"><a class="text-link" href="${fn:escapeXml(r.url)}" target="_blank" rel="noopener noreferrer"><c:out value="${r.title}"/></a></c:when>
                          <c:otherwise><c:out value="${r.title}"/></c:otherwise>
                        </c:choose>
                        <span class="roadmap__type"><c:out value="${r.type}"/></span>
                      </li>
                    </c:forEach>
                  </ul>
                </c:otherwise>
              </c:choose>
              <c:choose>
                <c:when test="${item.completed}"><p class="chip chip--ok roadmap__action">Completed</p></c:when>
                <c:otherwise>
                  <form method="post" class="roadmap__action">
                    <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrfToken)}">
                    <input type="hidden" name="skillId" value="${item.skill.id}">
                    <button type="submit" class="btn btn--sm">Mark complete<span class="visually-hidden">: <c:out value="${item.skill.name}"/></span></button>
                  </form>
                </c:otherwise>
              </c:choose>
            </div>
          </li>
        </c:forEach>
      </ol>
    </c:otherwise>
  </c:choose>
</section>
<%@ include file="footer.jspf" %>
