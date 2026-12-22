/* Price history chart (Chart.js) for the Price trends page. */
(function () {
  'use strict';
  var canvas = document.getElementById('trendChart');
  if (!canvas || typeof Chart === 'undefined') { return; }

  var palette = ['#1f5c3a', '#e3a008', '#7a5230', '#3f8a58', '#b3261e', '#5c6d62'];

  fetch(canvas.dataset.url, { headers: { 'Accept': 'application/json' } })
    .then(function (r) { return r.json(); })
    .then(function (data) {
      var datasets = data.datasets.map(function (d, i) {
        return {
          label: d.label,
          data: d.data,
          borderColor: palette[i % palette.length],
          backgroundColor: palette[i % palette.length],
          borderWidth: 2.5,
          pointRadius: 2,
          tension: 0.25,
          spanGaps: true
        };
      });
      new Chart(canvas, {
        type: 'line',
        data: { labels: data.labels.map(function (l) { return l.slice(5); }), datasets: datasets },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          interaction: { mode: 'index', intersect: false },
          plugins: { legend: { position: 'bottom' } },
          scales: { y: { title: { display: true, text: 'Rs per quintal' } } }
        }
      });
    })
    .catch(function () {
      var note = document.getElementById('trendOffline');
      if (note) { note.hidden = false; }
    });
})();
