/* CropBridge front-end helpers: service worker, offline banner, GPS, recent searches. */
(function () {
  'use strict';

  // ---- Service worker (offline support) ----
  if ('serviceWorker' in navigator) {
    window.addEventListener('load', function () {
      navigator.serviceWorker.register('/sw.js').catch(function () { /* ignore */ });
    });
  }

  // ---- Offline banner ----
  var banner = document.getElementById('offlineBanner');
  function syncOnline() {
    if (banner) { banner.hidden = navigator.onLine; }
  }
  window.addEventListener('online', syncOnline);
  window.addEventListener('offline', syncOnline);
  syncOnline();

  // ---- Recent searches (kept in localStorage so they work offline) ----
  var KEY = 'cropbridge.recentSearches';
  function readRecent() {
    try { return JSON.parse(localStorage.getItem(KEY) || '[]'); } catch (e) { return []; }
  }
  function writeRecent(items) {
    try { localStorage.setItem(KEY, JSON.stringify(items.slice(0, 6))); } catch (e) { /* storage full or blocked */ }
  }

  var meta = document.getElementById('resultMeta');
  if (meta) {
    var entry = {
      label: meta.dataset.label,
      url: window.location.pathname + window.location.search.replace(/([?&])lang=[a-z]+&?/, '$1').replace(/[?&]$/, ''),
      at: Date.now()
    };
    var list = readRecent().filter(function (r) { return r.url !== entry.url; });
    list.unshift(entry);
    writeRecent(list);
  }

  var recentBox = document.getElementById('recentSearches');
  if (recentBox) {
    var items = readRecent();
    var ul = recentBox.querySelector('ul');
    var empty = recentBox.querySelector('.empty');
    if (items.length && ul) {
      if (empty) { empty.hidden = true; }
      items.forEach(function (r) {
        var li = document.createElement('li');
        var a = document.createElement('a');
        a.href = r.url;
        a.textContent = r.label;
        li.appendChild(a);
        ul.appendChild(li);
      });
    }
  }

  // ---- "Use my current location" on the compare form ----
  var gpsBtn = document.getElementById('useGps');
  if (gpsBtn) {
    var latInput = document.getElementById('latitude');
    var lonInput = document.getElementById('longitude');
    var districtSelect = document.getElementById('district');
    var status = document.getElementById('gpsStatus');

    gpsBtn.addEventListener('click', function () {
      if (!navigator.geolocation) {
        status.textContent = gpsBtn.dataset.fail;
        return;
      }
      gpsBtn.disabled = true;
      navigator.geolocation.getCurrentPosition(function (pos) {
        latInput.value = pos.coords.latitude.toFixed(5);
        lonInput.value = pos.coords.longitude.toFixed(5);
        districtSelect.disabled = true;
        status.textContent = gpsBtn.dataset.ok;
        gpsBtn.disabled = false;
      }, function () {
        status.textContent = gpsBtn.dataset.fail;
        gpsBtn.disabled = false;
      }, { enableHighAccuracy: false, timeout: 10000 });
    });

    if (districtSelect) {
      districtSelect.addEventListener('change', function () {
        latInput.value = '';
        lonInput.value = '';
        status.textContent = '';
      });
    }
  }
})();

/* Registration: show the fields that belong to the chosen account type. */
(function () {
  'use strict';
  var radios = document.querySelectorAll('input[name="accountType"]');
  if (!radios.length) { return; }
  function sync() {
    var chosen = 'SELLER';
    radios.forEach(function (r) { if (r.checked) { chosen = r.value; } });
    document.querySelectorAll('[data-for]').forEach(function (el) {
      el.hidden = el.getAttribute('data-for') !== chosen;
    });
  }
  radios.forEach(function (r) { r.addEventListener('change', sync); });
  sync();
})();
