<% request.setAttribute("pageTitle", "Projects and evidence"); %>
<%@ include file="header.jspf" %>
<div class="page-head"><div class="page-head__text"><h1>Projects and evidence</h1><p class="lead">Practice a missing skill, set a deadline and submit your repository for review.</p></div></div>
<div class="workspace">
  <aside class="workspace__side">
    <section class="block block--form" aria-labelledby="add-project-title"><h2 id="add-project-title">Add a practical project</h2>
      <form method="post" class="form"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="action" value="add-task">
        <div class="field"><label for="projectId">Project</label><div class="select"><select class="input" id="projectId" name="projectId" required><option value="">Choose a project for a skill gap</option><c:forEach items="${projectOptions}" var="entry"><c:forEach items="${entry.value}" var="project"><option value="${project.id}"><c:out value="${project.skill.name}"/> — <c:out value="${project.title}"/></option></c:forEach></c:forEach></select></div></div>
        <div class="field"><label for="dueDate">Deadline</label><input class="input" type="date" id="dueDate" name="dueDate"></div><button class="btn btn--primary" type="submit">Add to plan</button>
      </form>
    </section>
    <section class="block block--form" aria-labelledby="evidence-title"><h2 id="evidence-title">Submit GitHub evidence</h2>
      <form method="post" class="form"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="action" value="submit-evidence">
        <div class="field"><label for="skillId">Skill demonstrated</label><div class="select"><select class="input" id="skillId" name="skillId" required><option value="">Choose a current skill gap</option><c:forEach items="${gaps}" var="gap"><option value="${gap.skill.id}"><c:out value="${gap.skill.name}"/></option></c:forEach></select></div></div>
        <div class="field"><label for="repositoryUrl">Public GitHub repository</label><input class="input" id="repositoryUrl" name="repositoryUrl" type="url" maxlength="500" placeholder="https://github.com/owner/repository" required></div>
        <div class="field"><label for="note">What should the reviewer look for?</label><textarea class="input" id="note" name="note" maxlength="1000" rows="3"></textarea></div><button class="btn" type="submit">Submit for review</button>
      </form>
    </section>
  </aside>
  <div class="workspace__main">
    <section class="block" aria-labelledby="tasks-title"><div class="block__head"><h2 id="tasks-title">Your project plan</h2><span class="block__count measured">${fn:length(tasks)}</span></div>
      <c:choose><c:when test="${empty tasks}"><div class="empty"><p>Add a practical project from a skill gap to create your plan.</p></div></c:when><c:otherwise><ul class="project-list"><c:forEach items="${tasks}" var="task"><li class="project-card"><div><p class="eyebrow"><c:out value="${task.project.skill.name}"/> · suggested <span class="measured">${task.project.suggestedDays}</span> days</p><h3><c:out value="${task.project.title}"/></h3><p><c:out value="${task.project.description}"/></p><p class="block__note"><c:choose><c:when test="${not empty task.dueDate}">Due <time datetime="${task.dueDate}">${task.dueDate}</time></c:when><c:otherwise>No deadline set</c:otherwise></c:choose></p></div><c:choose><c:when test="${task.completed}"><span class="chip chip--ok">Completed</span></c:when><c:otherwise><form method="post"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="action" value="complete-task"><input type="hidden" name="taskId" value="${task.id}"><button class="btn btn--sm" type="submit">Mark complete</button></form></c:otherwise></c:choose></li></c:forEach></ul></c:otherwise></c:choose>
    </section>
    <section class="block" aria-labelledby="evidence-history-title"><div class="block__head"><h2 id="evidence-history-title">Repository reviews</h2></div>
      <c:choose><c:when test="${empty evidence}"><div class="empty"><p>No repositories submitted yet.</p></div></c:when><c:otherwise><table class="table"><thead><tr><th>Skill</th><th>Repository</th><th>Status</th><th>Reviewer note</th></tr></thead><tbody><c:forEach items="${evidence}" var="item"><tr><th scope="row" data-label="Skill"><c:out value="${item.skill.name}"/></th><td data-label="Repository"><a class="text-link" href="${fn:escapeXml(item.repositoryUrl)}" target="_blank" rel="noopener noreferrer"><c:out value="${item.repositoryUrl}"/></a></td><td data-label="Status"><span class="chip"><c:out value="${item.status}"/></span></td><td data-label="Reviewer note"><c:out value="${item.reviewerNote}"/></td></tr></c:forEach></tbody></table></c:otherwise></c:choose>
    </section>
  </div>
</div>
<%@ include file="footer.jspf" %>
