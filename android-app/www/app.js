/* GeoPulse app UI — talks to the native LocationTracker plugin (Android)
   and shows live GPS via navigator.geolocation while the app is open. */
(function () {
  const $ = id => document.getElementById(id);
  const DASH_URL = 'https://geopulse-nayoncodex.vercel.app/';
  let fbConfig = { databaseURL: '' };
  let tracking = false;
  let watchId = null;

  const plugin = () => (window.Capacitor && window.Capacitor.Plugins && window.Capacitor.Plugins.LocationTracker) || null;

  function dhakaTime(ms) {
    return new Date(ms).toLocaleTimeString('en-GB', { timeZone: 'Asia/Dhaka', hour12: false });
  }

  async function loadConfig() {
    try {
      const r = await fetch('firebase-config.json');
      fbConfig = await r.json();
    } catch (e) { fbConfig = { databaseURL: '' }; }
    $('fbState').textContent = fbConfig.databaseURL ? '✓ বসানো আছে' : '✗ বসানো হয়নি';
    $('fbState').style.color = fbConfig.databaseURL ? 'var(--green)' : 'var(--red)';
  }

  function setUI() {
    $('trackDot').className = 'dot' + (tracking ? ' on' : ' off');
    $('trackText').textContent = tracking ? 'ট্র্যাকিং চালু আছে — লোকেশন শেয়ার হচ্ছে' : 'ট্র্যাকিং বন্ধ আছে';
    const b = $('toggleBtn');
    b.textContent = tracking ? '⏹️ ট্র্যাকিং বন্ধ করো' : '▶️ ট্র্যাকিং চালু করো';
    b.className = 'btn big ' + (tracking ? 'stop' : 'primary');
  }

  async function refreshTrackingState() {
    const p = plugin();
    if (p && p.isTracking) {
      try { const r = await p.isTracking(); tracking = !!r.tracking; } catch (e) { /* ignore */ }
    }
    setUI();
  }

  function showMsg(t) { $('appMsg').textContent = t; }

  async function refreshGeofence() {
    const p = plugin();
    if (p && p.getGeofence) {
      try {
        const r = await p.getGeofence();
        const z = r.zone ? JSON.parse(r.zone) : null;
        $('gfState').textContent = z ? ('✓ ' + z.lat.toFixed(5) + ', ' + z.lng.toFixed(5) + ' · ' + z.radiusM + 'মি') : 'সেট করা হয়নি';
      } catch (e) { $('gfState').textContent = '—'; }
    } else {
      $('gfState').textContent = 'ব্রাউজার প্রিভিউ';
    }
  }

  async function refreshQueue() {
    const p = plugin();
    if (p && p.getQueueCount) {
      try { const r = await p.getQueueCount(); $('queueState').textContent = (r.queued || 0) + ' পয়েন্ট'; } catch (e) { /* ignore */ }
    }
  }

  async function toggleTracking() {
    if (!fbConfig.databaseURL) {
      showMsg('আগে firebase-config.json-এ Database URL বসাও (BUILD.md দেখো)।');
      return;
    }
    const p = plugin();
    if (!p) { showMsg('এটা ব্রাউজার প্রিভিউ — আসল অ্যাপে (Android) চালু করো।'); return; }
    try {
      if (!tracking) {
        // Ask for location permission first (foreground), then start the service.
        await new Promise((res, rej) => {
          if (!navigator.geolocation) return rej(new Error('GPS নেই'));
          navigator.geolocation.getCurrentPosition(() => res(), () => rej(new Error('লোকেশন পারমিশন দাও')), { enableHighAccuracy: true, timeout: 15000 });
        });
        await p.startTracking();
        tracking = true; showMsg('✓ ট্র্যাকিং চালু — নোটিফিকেশনে দেখাবে।');
        startWatch();
      } else {
        await p.stopTracking();
        tracking = false; showMsg('ট্র্যাকিং বন্ধ করা হয়েছে।');
        stopWatch();
      }
    } catch (e) {
      showMsg('⚠️ ' + (e && e.message ? e.message : 'চালু করা যায়নি — লোকেশন পারমিশন দাও।'));
    }
    setUI();
  }

  function startWatch() {
    if (!navigator.geolocation || watchId !== null) return;
    watchId = navigator.geolocation.watchPosition(pos => {
      const c = pos.coords;
      $('coordsText').textContent = c.latitude.toFixed(6) + ', ' + c.longitude.toFixed(6);
      $('accuracyVal').textContent = '±' + Math.round(c.accuracy) + ' মি';
      $('lastSent').textContent = dhakaTime(Date.now()) + ' (ঢাকা)';
      if (navigator.getBattery) navigator.getBattery().then(b => { $('batteryVal').textContent = Math.round(b.level * 100) + '%'; });
    }, () => { /* permission errors handled on start */ }, { enableHighAccuracy: true, maximumAge: 5000, timeout: 20000 });
  }
  function stopWatch() { if (watchId !== null) { navigator.geolocation.clearWatch(watchId); watchId = null; } }

  document.addEventListener('DOMContentLoaded', async () => {
    await loadConfig();
    await refreshTrackingState();
    await refreshGeofence();
    await refreshQueue();
    setInterval(refreshQueue, 10000);
    $('toggleBtn').addEventListener('click', toggleTracking);
    $('openDashBtn').addEventListener('click', () => window.open(DASH_URL, '_blank'));
    $('gfSetBtn').addEventListener('click', async () => {
      const p = plugin();
      if (!p) { $('gfMsg').textContent = 'এটা ব্রাউজার প্রিভিউ — আসল অ্যাপে (Android) সেট করো।'; return; }
      try {
        const pos = await new Promise((res, rej) => navigator.geolocation.getCurrentPosition(res, rej, { enableHighAccuracy: true, timeout: 15000 }));
        const r = Math.max(50, Math.min(5000, parseInt($('gfRadiusInput').value, 10) || 200));
        await p.saveGeofence({ zone: JSON.stringify({ lat: pos.coords.latitude, lng: pos.coords.longitude, radiusM: r, name: 'বাসা' }) });
        $('gfMsg').textContent = '✓ হোম জোন সেভ হয়েছে (' + r + ' মিটার)।';
        refreshGeofence();
      } catch (e) { $('gfMsg').textContent = '⚠️ লোকেশন পাওয়া যায়নি — পারমিশন দাও।'; }
    });
    $('gfClearBtn').addEventListener('click', async () => {
      const p = plugin();
      if (!p) return;
      await p.saveGeofence({ zone: '' });
      $('gfMsg').textContent = 'হোম জোন মুছে ফেলা হয়েছে।';
      refreshGeofence();
    });
    if (tracking) startWatch();
    setInterval(refreshTrackingState, 5000);
  });
})();
