// Dashboard "Skill levels over time" chart. Data comes from the JSON endpoint named in the
// canvas's data-endpoint attribute (servlet.DashboardDataServlet); nothing is inlined into the page.
// All text from the server is written with textContent / Chart.js canvas text, never innerHTML.
(function () {
  'use strict';
  var canvas = document.getElementById('history-chart');
  if (!canvas) return;
  var wrap = document.getElementById('history-wrap');
  var empty = document.getElementById('history-empty');
  var failed = document.getElementById('history-error');
  var tableBody = document.getElementById('history-table-body');
  var readinessWrap = document.getElementById('readiness-wrap');
  var readinessEmpty = document.getElementById('readiness-empty');
  var readinessError = document.getElementById('readiness-error');
  var readinessCanvas = document.getElementById('readiness-chart');
  var readinessTable = document.getElementById('readiness-table-body');

  // Categorical slots validated for this dark surface (dataviz validator: all checks pass).
  // Colour follows the skill id, so a skill keeps its colour whichever other skills are present.
  var SERIES = ['#3987e5', '#d95926', '#199e70', '#c98500', '#d55181', '#0ca30c', '#9085e9'];
  function colourFor(skillId) { return SERIES[(skillId - 1) % SERIES.length]; }

  var css = getComputedStyle(document.documentElement);
  function token(name, fallback) { return (css.getPropertyValue(name) || '').trim() || fallback; }
  var ink2 = token('--color-ink-2', '#c9ccd1'), muted = token('--color-muted', '#9aa0a8'), rule = token('--color-rule', '#33373d'), surface = token('--color-paper-3', '#111417');

  var dateFmt = new Intl.DateTimeFormat(undefined, { day: 'numeric', month: 'short' });
  var timeFmt = new Intl.DateTimeFormat(undefined, { dateStyle: 'medium', timeStyle: 'short' });

  function show(el) { wrap.hidden = el !== wrap; empty.hidden = el !== empty; failed.hidden = el !== failed; }

  function fillTable(skills) {
    var rows = [];
    skills.forEach(function (s) { s.points.forEach(function (p) { rows.push({ name: s.name, t: p.t, level: p.level }); }); });
    rows.sort(function (a, b) { return b.t - a.t; });
    rows.forEach(function (r) {
      var tr = document.createElement('tr');
      var when = document.createElement('td'); when.className = 'date-col'; when.textContent = timeFmt.format(new Date(r.t));
      var name = document.createElement('th'); name.scope = 'row'; name.textContent = r.name;
      var level = document.createElement('td'); level.className = 'num-col measured'; level.textContent = String(r.level);
      tr.appendChild(when); tr.appendChild(name); tr.appendChild(level); tableBody.appendChild(tr);
    });
  }

  function draw(skills) {
    Chart.defaults.font.family = token('--font-body', 'system-ui, sans-serif');
    Chart.defaults.color = muted;
    new Chart(canvas, {
      type: 'line',
      data: {
        datasets: skills.map(function (s) {
          var c = colourFor(s.id);
          return {
            label: s.name,
            data: s.points.map(function (p) { return { x: p.t, y: p.level }; }),
            borderColor: c, backgroundColor: c,
            borderWidth: 2, stepped: 'before',          // a level holds until the next recorded change
            pointRadius: 4, pointHoverRadius: 6, pointBorderColor: surface, pointBorderWidth: 2
          };
        })
      },
      options: {
        responsive: true, maintainAspectRatio: false, animation: false,
        interaction: { mode: 'nearest', intersect: false },
        scales: {
          x: { type: 'linear', grid: { color: rule }, border: { color: rule },
               ticks: { color: muted, maxTicksLimit: 6, callback: function (v) { return dateFmt.format(new Date(v)); } } },
          y: { min: 0, max: 5, grid: { color: rule }, border: { display: false },
               ticks: { color: muted, stepSize: 1 }, title: { display: true, text: 'Level', color: muted } }
        },
        plugins: {
          legend: { display: skills.length > 1, position: 'top', align: 'start', labels: { color: ink2, boxWidth: 16, boxHeight: 3 } },
          tooltip: { callbacks: {
            title: function (items) { return items.length ? timeFmt.format(new Date(items[0].parsed.x)) : ''; },
            label: function (item) { return item.dataset.label + ': level ' + item.parsed.y; }
          } }
        }
      }
    });
  }

  function drawReadiness(points) {
    if (!window.Chart || !readinessCanvas) return;
    new Chart(readinessCanvas, {
      type: 'line',
      data: { datasets: [{ label: 'Weighted readiness', data: points.map(function (p) { return { x: p.t, y: p.percentage }; }), borderColor: '#3987e5', backgroundColor: '#3987e5', borderWidth: 2, pointRadius: 4, pointHoverRadius: 6, pointBorderColor: surface, pointBorderWidth: 2 }] },
      options: { responsive: true, maintainAspectRatio: false, animation: false, interaction: { mode: 'nearest', intersect: false },
        scales: { x: { type: 'linear', grid: { color: rule }, border: { color: rule }, ticks: { color: muted, maxTicksLimit: 6, callback: function (v) { return dateFmt.format(new Date(v)); } } },
          y: { min: 0, max: 100, grid: { color: rule }, border: { display: false }, ticks: { color: muted, stepSize: 20, callback: function (v) { return v + '%'; } }, title: { display: true, text: 'Readiness', color: muted } } },
        plugins: { legend: { display: false }, tooltip: { callbacks: { title: function (items) { return items.length ? timeFmt.format(new Date(items[0].parsed.x)) : ''; }, label: function (item) { return 'Readiness: ' + item.parsed.y + '%'; } } } }
      }
    });
  }

  function fillReadiness(points) {
    points.forEach(function (p) {
      var tr = document.createElement('tr');
      var when = document.createElement('td'); when.className = 'date-col'; when.textContent = timeFmt.format(new Date(p.t));
      var role = document.createElement('th'); role.scope = 'row'; role.textContent = p.role || 'Target role';
      var percent = document.createElement('td'); percent.className = 'num-col measured'; percent.textContent = p.percentage + '%';
      tr.appendChild(when); tr.appendChild(role); tr.appendChild(percent); readinessTable.appendChild(tr);
    });
  }

  fetch(canvas.getAttribute('data-endpoint'), { credentials: 'same-origin', headers: { Accept: 'application/json' } })
    .then(function (res) {
      var type = res.headers.get('Content-Type') || '';
      if (!res.ok || type.indexOf('application/json') !== 0) throw new Error('Unexpected response');
      return res.json();
    })
    .then(function (data) {
      var skills = (data && data.skills) || [];
      if (!skills.length) show(empty);
      else {
        show(wrap); fillTable(skills);
        if (window.Chart) draw(skills); else document.getElementById('history-canvas-box').hidden = true;
      }
      var readiness = (data && data.readiness) || [];
      if (!readiness.length) readinessEmpty.hidden = false;
      else { readinessWrap.hidden = false; fillReadiness(readiness); drawReadiness(readiness); }
    })
    .catch(function () { show(failed); readinessError.hidden = false; });
})();
