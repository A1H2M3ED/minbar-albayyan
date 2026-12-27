/* منبر البيان — التطبيق الحقيقي (نسخة أولى) */
(function () {
  const $ = s => document.querySelector(s);
  const $$ = s => Array.prototype.slice.call(document.querySelectorAll(s));
  const AR = n => String(n).replace(/[0-9]/g, d => '٠١٢٣٤٥٦٧٨٩'[+d]);
  const MB = d => AR(Math.max(1, Math.round((d || 0) * 0.469)));
  let toastT = null;
  function toast(msg) {
    const t = document.getElementById('toast'); if (!t) return;
    t.textContent = msg; t.classList.add('on');
    clearTimeout(toastT); toastT = setTimeout(function () { t.classList.remove('on'); }, 2200);
  }
  const LS = 'minbar.content';
  const REMOTE = window.MINBAR_REMOTE || '';

  /* ---------- البيانات + التحديث عن بُعد ---------- */
  let C = window.BUNDLED;
  try {
    const s = localStorage.getItem(LS);
    if (s) { const j = JSON.parse(s); if ((j.version || 0) > (C.version || 0)) C = j; }
  } catch (e) {}
  function saveC(j) { C = j; try { localStorage.setItem(LS, JSON.stringify(j)); } catch (e) {} }
  /* ---------- المحفوظات ---------- */
  const LSS = 'minbar.saved';
  const QS = new URLSearchParams(location.search);
  const DEMO = QS.get('demo') === '1' || QS.get('seed') === '1';
  let MEM = DEMO ? { 'محمد متولي الشعراوي': { t: 760, d: 2460 }, 'أبو إسحاق الحويني': { t: 0, d: 0 } } : null;
  function savedAll() {
    if (MEM) return MEM;
    try { return JSON.parse(localStorage.getItem(LSS) || '{}') || {}; } catch (e) { return {}; }
  }
  function savedSet(o) {
    if (MEM) { MEM = o; return; }
    try { localStorage.setItem(LSS, JSON.stringify(o)); } catch (e) {}
  }
  window.__markPos = function (name, t, dur) {
    if (!name) return; const m = savedAll();
    m[name] = { t: t || 0, d: dur || 0, at: Date.now() };
    savedSet(m); renderSaved();
  };
  function posLabel(e) {
    if (!e || !e.t) return 'بداية السيرة';
    const m = Math.floor(e.t / 60), ss = Math.floor(e.t % 60);
    return AR(m) + ':' + (ss < 10 ? '٠' : '') + AR(ss) + ' من ' + AR(Math.round((e.d || 0) / 60)) + ' دقيقة';
  }
  function renderSaved() {
    const SV = $('#rowsSaved'); if (!SV) return;
    SV.innerHTML = '';
    const map = savedAll(), names = Object.keys(map);
    if (!names.length) {
      const e = document.createElement('div'); e.className = 'empty glass';
      e.innerHTML = '<svg width="34" height="34" viewBox="0 0 24 24" fill="none"><path d="M7 4h10v16l-5-4-5 4V4z" stroke="#eef6ec" stroke-width="1.5" stroke-linejoin="round" opacity=".8"/></svg>'
        + '<b>لسه مفيش محفوظات</b><i>لما تبدأ تسمع سيرة أو خطبة هتلاقيها هنا</i>';
      SV.appendChild(e); return;
    }
    names.forEach(function (n) {
      const i = C.sheikhs.findIndex(s => s.n === n);
      const sh = i >= 0 ? C.sheikhs[i] : { n: n };
      const d = row(sh, 'آخر موضع: ' + posLabel(map[n]), function () { if (i >= 0) openSheikh(i); });
      const del = document.createElement('div'); del.className = 'delb';
      del.innerHTML = '<svg width="13" height="13" viewBox="0 0 24 24" fill="none"><path d="M5 7h14M10 7V5h4v2M7 7l1 12h8l1-12" stroke="#f0a0a0" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"/></svg>';
      del.onclick = function (ev) { ev.stopPropagation(); askDelete(n); };
      d.appendChild(del);
      SV.appendChild(d);
    });
  }
  function askDelete(n) {
    const w = document.createElement('div'); w.className = 'cfm';
    w.innerHTML = '<div class="cfmC glass"><b>تشيل «' + n + '» من المحفوظات؟</b><div class="cfmB"><div class="cfmY">أيوة، شيلها</div><div class="cfmN">لأ</div></div></div>';
    w.querySelector('.cfmY').onclick = function () { const m = savedAll(); delete m[n]; savedSet(m); w.remove(); renderSaved(); };
    w.querySelector('.cfmN').onclick = function () { w.remove(); };
    document.body.appendChild(w);
  }

  async function ota(manual) {
    if (!REMOTE) { if (manual) toast('التطبيق محدَّث'); return; }
    try {
      const r = await fetch(REMOTE + '?t=' + Date.now(), { cache: 'no-store' });
      const j = await r.json();
      if (!C || (j.version || 0) > (C.version || 0)) { saveC(j); renderAll(); toast('تم التحديث'); }
      else if (manual) toast('التطبيق محدَّث');
    } catch (e) { if (manual) toast('جارٍ التحديث · تحقق من الاتصال'); }
  }

  /* ---------- الآيات بتتغير كل ٧ ثواني ---------- */
  let ayI = 0;
  function rotAyat() {
    const list = (C.ayat || []); if (list.length < 2) return;
    const t = $('#ayahText'), r = $('#ayahRef'); if (!t || !r) return;
    ayI = (ayI + 1) % list.length;
    [t, r].forEach(function (e) { e.style.transition = 'opacity .2s ease, transform .2s ease'; e.style.opacity = '0'; e.style.transform = 'translateY(-6px)'; });
    setTimeout(function () {
      t.textContent = list[ayI].text; r.textContent = list[ayI].ref;
      t.style.transition = 'none'; r.style.transition = 'none';
      t.style.transform = 'translateY(6px)';
      requestAnimationFrame(function () {
        t.style.transition = 'opacity .6s ease, transform .6s ease'; r.style.transition = 'opacity .6s ease';
        t.style.opacity = '1'; r.style.opacity = '1'; t.style.transform = 'none';
      });
    }, 200);
  }
  setInterval(rotAyat, 7000);

  /* سطر آية السبلاش — نفس توقيت الرئيسية وإيزينجها */
  (function () {
    const t = $('#sAyah'), r = $('#sRef'); if (!t || !r) return;
    const B = window.BUNDLED || {};
    const list = (B.splashAyat && B.splashAyat.length) ? B.splashAyat : (B.ayat || []);
    if (!list.length) return;
    let i = 0;
    function fit() {
      const wrap = t.parentNode; if (!wrap) return;
      let s = 21; t.style.fontSize = s + 'px'; r.style.fontSize = '15px';
      let guard = 0;
      while (s > 12 && (wrap.scrollWidth > wrap.clientWidth + 1) && guard++ < 30) {
        s -= 0.5; t.style.fontSize = s + 'px'; r.style.fontSize = Math.max(8, s - 1.5) + 'px';
      }
    }
    function put(j) { t.textContent = '﴿ ' + list[j].text + ' ﴾'; r.textContent = list[j].ref; fit(); }
    put(0);
    setInterval(function () {
      i = (i + 1) % list.length;
      [t, r].forEach(function (e) { e.style.transition = 'opacity .2s ease, transform .2s ease'; e.style.opacity = '0'; e.style.transform = 'translateY(-6px)'; });
      setTimeout(function () {
        put(i);
        [t, r].forEach(function (e) { e.style.transition = 'none'; e.style.transform = 'translateY(6px)'; });
        requestAnimationFrame(function () {
          [t, r].forEach(function (e) { e.style.transition = 'opacity .6s ease, transform .6s ease'; e.style.opacity = '1'; e.style.transform = 'none'; });
        });
      }, 200);
    }, 7000);
  })();

  /* ---------- اللمعة ---------- */
  window.__shine = function (t, sel) {
    const list = (typeof sel === 'string') ? document.querySelectorAll(sel) : sel;
    for (let i = 0; i < list.length; i++) {
      const e = list[i];
      const cfg = (e.dataset.shine || '115,0.06,7.4,18').split(',');
      const ang = +cfg[0], op = +cfg[1], per = +cfg[2], wid = +cfg[3];
      const stag = (cfg[4] !== undefined && cfg[4] !== '') ? +cfg[4] : i * 0.34;
      if (!e.__sh) {
        e.classList.add('shine');
        const s2e = document.createElement('span'); s2e.className = 'csh'; e.appendChild(s2e);
        const g = document.createElement('span'); g.className = 'edge'; e.appendChild(g);
        s2e.style.background = 'linear-gradient(' + ang + 'deg, rgba(255,255,255,0) 0%, rgba(255,255,255,' + op +
          ') 44%, rgba(246,220,164,' + (op * 0.75).toFixed(3) + ') 56%, rgba(255,255,255,0) 100%)';
        s2e.style.width = wid + '%';
        e.__sh = 1;
      }
      const s2 = e.querySelector('.csh'); if (!s2) continue;
      const p = (((t / per) + stag) % 1 + 1) % 1, win = 0.50, q = Math.min(1, p / win);
      const opv = (p < win ? Math.sin(Math.PI * q) : 0).toFixed(3);
      if (opv === '0.000' && s2.__lastOp === '0.000') continue;   // لمعة مش باينة: مفيش كتابة ولا رسم
      if (opv === s2.__lastOp) continue;
      s2.__lastOp = opv;
      s2.style.transform = 'translateX(' + (-120 + q * 600).toFixed(1) + '%) skewX(-18deg)';
      s2.style.opacity = opv;
    }
  };
  const SH_SEL = '.big, .row2, .srow, .player, .stext, .ayah, .bio';
  let __shList = [], __shLast = 0;
  window.__shRefresh = function () {
    /* لمعة واحدة في نفس الوقت: العنصر الأقرب لنص الشاشة في الشاشة الظاهرة */
    const all = document.querySelectorAll(SH_SEL), cy = (window.innerHeight || 844) / 2;
    let best = null, bd = 1e9;
    for (let i = 0; i < all.length; i++) {
      const e = all[i], v = e.closest('.view');
      if (v && !v.classList.contains('on')) continue;
      const r = e.getBoundingClientRect();
      if (r.bottom < 0 || r.top > cy * 2) continue;
      const d = Math.abs(r.top + r.height / 2 - cy);
      if (d < bd) { bd = d; best = e; }
    }
    __shList = best ? [best] : [];
  };
  (function loop() {
    requestAnimationFrame(loop);
    const now = performance.now();
    if (now - __shLast < 33) return;
    __shLast = now;
    if (document.hidden || window.__busy) return;   // اللمعة تقف خالص وقت أي انتقال
    window.__shine(now / 1000, __shList);
  })();

  function shn(el, ang, op, per, wid) { el.dataset.shine = [ang, op, per, wid || 11].join(','); return el; }

  /* ---------- تنقّل ---------- */
  const stack = ['vSplash'];
  function show(id, noStack, dir) {
    if (!noStack) { try { history.pushState({ v: id }, ''); } catch (e) {} }
    const v = document.getElementById(id);
    if (!v) return;
    if (LAZY[id] && !LAZY[id].built) { LAZY[id](); LAZY[id].built = 1; }   // الشاشة تتبني مرة واحدة بس — مش وقت الحركة
    $('#menu').classList.remove('on'); $('#scrim').classList.remove('on');
    if (id === 'vSources') renderSources();
    /* ١) تسخين: الشاشة الهدف في الـlayout والرسم وهي مش باينة (مفيش display:none وقت الحركة) */
    v.classList.add('pre');
    void v.offsetWidth;
    /* ٢) الحركة تبدأ في الإطار اللي بعده — الرسم خلص خلاص */
    requestAnimationFrame(function () {
      const cur = document.querySelector('.view.on');
      if (cur && cur.id !== id) {
        cur.classList.remove('on');
        cur.classList.add('out');
        if (dir === 'back') cur.classList.add('back');
        const c = cur;
        setTimeout(function () { c.classList.remove('out', 'back'); }, 440);
      }
      v.classList.remove('pre');
      if (dir === 'back') v.classList.add('bin'); else v.classList.remove('bin');
      v.classList.add('on');
      if (!noStack && stack[stack.length - 1] !== id) stack.push(id);
      window.scrollTo(0, 0);
      const vh = v.querySelector('.vhead'); if (vh) vh.classList.remove('hid');
      window.__busy = 1;
      setTimeout(function () { window.__busy = 0; if (window.__shRefresh) window.__shRefresh(); }, 440);
    });
  }
  /* بناء الشاشات الثقيلة عند أول فتح (أو في وقت الخمول) — مش قبل أول رسم */
  const LAZY = {};
  function back() {
    stack.pop();
    show(stack[stack.length - 1] || 'vHome', true, 'back');
  }

  /* زرار الرجوع في الأندرويد + زرار المتصفح */
  function stepBack() {
    if ($('#menu').classList.contains('on')) { $('#menu').classList.remove('on'); $('#scrim').classList.remove('on'); return true; }
    if (stack.length > 1) { back(); return true; }
    return false;
  }
  window.addEventListener('popstate', function () { stepBack(); });
  window.appBack = function () { return stepBack(); };
  (function wireBack() {
    const Cap = window.Capacitor;
    const App = Cap && Cap.Plugins && Cap.Plugins.App;
    if (App && App.addListener) {
      App.addListener('backButton', function () {
        if (!stepBack() && App.exitApp) App.exitApp();
      });
    }
  })();
  document.addEventListener('click', e => {
    const b = e.target.closest('[data-back]'); if (b) { back(); return; }
    const g = e.target.closest('[data-go]'); if (g) { show(g.dataset.go); return; }
  });

  /* ---------- عناصر ---------- */
  function av(o) {
    return o.img ? '<div class="av hasimg"><img src="' + o.img + '" alt="" width="46" height="46" decoding="async"></div>'
                 : '<div class="av">' + (o.letter || '') + '</div>';
  }
  function row(o, sub, onclick) {
    const d = document.createElement('div');
    d.className = 'row2 glass';
    d.innerHTML = av(o) + '<div class="rt"><b>' + o.n + '</b><i>' + sub + '</i></div>' +
      '<svg class="arw2" width="8" height="14" viewBox="0 0 7 12" fill="none"><path d="M5.4 1.2L1 6l4.4 4.8" stroke="#cfe0d8" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"/></svg>';
    shn(d, 115, 0.30, 7.4, 11);
    if (onclick) d.onclick = onclick;
    return d;
  }

  /* ---------- الرسم ---------- */
  function renderHome() {
    /* الآية */
    const a = (C.ayat && C.ayat[0]) || { text: '', ref: '' };
    $('#ayahText').textContent = a.text; $('#ayahRef').textContent = a.ref;

    /* الكارتين */
    const bigs = $('#bigs'); bigs.innerHTML = '';
    [['سيرة المشايخ', 'سير وأعلام · ٨ مشايخ', 'vList', 'user'],
     ['الخطب', 'خطب ودروس صوتية · نص وصوت', 'vSermSheikhs', 'vol']].forEach(function (x) {
      const d = document.createElement('div');
      d.className = 'big glass row';
      d.innerHTML = '<div class="ico2">' + (x[3] === 'user'
        ? '<svg width="26" height="26" viewBox="0 0 24 24" fill="none"><path d="M12 12a4 4 0 100-8 4 4 0 000 8z" stroke="#fbe8bb" stroke-width="1.7"/><path d="M4.5 20c.6-3.6 3.8-5.6 7.5-5.6s6.9 2 7.5 5.6" stroke="#fbe8bb" stroke-width="1.7" stroke-linecap="round"/></svg>'
        : '<svg width="26" height="26" viewBox="0 0 24 24" fill="none"><path d="M4 9.5h3l5-4v13l-5-4H4z" stroke="#fbe8bb" stroke-width="1.7" stroke-linejoin="round"/><path d="M16 9c1.4 1.6 1.4 4.4 0 6" stroke="#fbe8bb" stroke-width="1.7" stroke-linecap="round"/></svg>')
        + '</div><div class="txt"><b>' + x[0] + '</b><i>' + x[1] + '</i></div><svg class="arw" width="8" height="14" viewBox="0 0 7 12" fill="none"><path d="M5.4 1.2L1 6l4.4 4.8" stroke="#cfe0d8" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"/></svg>';
      shn(d, x[2] === 'vList' ? 118 : 132, x[2] === 'vList' ? 0.26 : 0.22, x[2] === 'vList' ? 8.2 : 9.6, 12);
      d.onclick = () => show(x[2]);
      bigs.appendChild(d);
    });

    /* المحفوظات */
    renderSaved();
  }
  /* الشاشات التانية: تتبني مرة واحدة، عند أول فتح أو في وقت الخمول — مش قبل أول رسم */
  function buildRest() {
    [renderList, renderSermSheikhs, renderCredits].forEach(function (f) { if (!f.built) { f(); f.built = 1; } });
  }
  function renderAll() { renderHome(); buildRest(); }

  function renderList() {
    const L = $('#rowsList'); if (!L) return; L.innerHTML = '';
    C.sheikhs.forEach(function (s, i) {
      L.appendChild(row(s, s.short || s.y, () => openSheikh(i)));
    });
  }

  function renderSermSheikhs() {
    const SS = $('#rowsSermSheikhs'); if (!SS) return; SS.innerHTML = '';
    C.sheikhs.forEach(function (s, i) {
      const has = (C.sermons && C.sermons[s.n] && C.sermons[s.n].length) ? '' : ' · لا خطب بعد';
      SS.appendChild(row(s, (s.short || '') + has, () => openSermList(s.n)));
    });
  }

  function renderCredits() {
    const CR = $('#credRows'); if (!CR) return; CR.innerHTML = '';
    const info = document.createElement('div');
    info.className = 'row2 glass'; info.style.padding = '16px 16px 14px'; info.style.display = 'block';
    info.style.direction = 'rtl'; info.style.textAlign = 'right';
    info.innerHTML = '<div style="font-family:\'Aref Ruqaa\',serif;font-size:21px;color:#f6dca4;text-align:center;margin-bottom:6px">منبر البيان</div>'
      + '<div style="font-size:12.5px;line-height:1.9;color:#dbe9e2;text-align:center;margin-bottom:10px">سير المشايخ وأعلامهم، وخطبهم صوتًا ونصًا</div>'
      + '<div style="font-size:11.5px;line-height:2;color:#b6c9c1;text-align:right">الإصدار: ' + AR((C.version || 1)) + '<br>المطور: A1H2M3ED</div>'
      + '<div style="font-size:11.5px;line-height:1.9;color:#9fb6ad;text-align:right;margin-top:8px">محتوى السير والخطب للقراءة والاستماع، ويعمل بدون إنترنت</div>';
    CR.appendChild(info);
    const bioSrc = srcAll();
    if (bioSrc.length) {
      const srow = document.createElement('div');
      srow.className = 'row2 glass'; srow.style.cursor = 'pointer';
      srow.onclick = function () { show('vSources'); };
      srow.innerHTML = '<div class="mico"><svg width="15" height="15" viewBox="0 0 24 24" fill="none"><path d="M5 4h9l5 5v11H5z" stroke="#eef6ec" stroke-width="1.7" stroke-linejoin="round"/><path d="M8 10h8M8 14h8" stroke="#eef6ec" stroke-width="1.7" stroke-linecap="round"/></svg></div>'
        + '<div class="rt" style="text-align:right"><b style="font-family:\'Noto Kufi Arabic\',sans-serif;font-size:13px">مصادر السير</b><i>' + AR(bioSrc.length) + ' مصدر</i></div>';
      CR.appendChild(srow);
    }
    const sub = document.createElement('div');
    sub.style.cssText = 'padding:16px 4px 8px;font-family:\'Noto Kufi Arabic\',sans-serif;font-size:12px;color:#f6dca4;text-align:right';
    sub.textContent = 'مصادر الصور والرخص';
    CR.appendChild(sub);
    (C.credits || []).forEach(function (o) {
      const d = document.createElement('div'); d.className = 'row2 glass';
      d.style.padding = '12px 14px';
      d.innerHTML = '<div class="rt" style="text-align:right"><b style="font-family:\'Noto Kufi Arabic\',sans-serif;font-size:13px">' + o.n + '</b><i>' + o.c + '</i></div>';
      CR.appendChild(d);
    });
  }

  /* ---------- مصادر السير ---------- */
  function hostOf(u) { try { return new URL(u, location.href).hostname.replace(/^www\./, ''); } catch (e) { return ''; } }
  function srcLabel(x) { const h = hostOf(x.u); return x.p ? (x.p + ' · ' + h) : h; }
  function srcAll() { const a = (C && Array.isArray(C.sources)) ? C.sources : []; return a.filter(function (x) { return x && x.u; }); }
  function byRank(a, b) { return (a.r || 99) - (b.r || 99); }
  function srcFor(name) { return srcAll().filter(function (x) { return !x.n || x.n === name || x.n === '*'; }).sort(byRank); }
  /* مجموعات مرتّبة: الرسمي/الأساسي الأول وبعده الأخبار والمراجع — ومرقّمة ١،٢،٣ */
  function srcGroups() {
    const all = srcAll(), order = [], map = {};
    all.forEach(function (x) {
      const k = (x.n && x.n !== '*') ? x.n : '*';
      if (!map[k]) { map[k] = { n: k, list: [] }; order.push(k); }
      map[k].list.push(x);
    });
    order.forEach(function (k) { map[k].list.sort(byRank); });
    return order.map(function (k) { return map[k]; });
  }
  function renderSources() {
    const box = $('#srcRows'); if (!box) return;
    const key = String(C.version || 0) + '/' + srcAll().length;
    if (box.dataset.built === key) return;      // تتبني مرة واحدة — مفيش إعادة رسم عند كل فتح
    box.innerHTML = '';
    srcGroups().forEach(function (g) {
      if (g.n !== '*') { const h = document.createElement('div'); h.className = 'src-name'; h.textContent = g.n; box.appendChild(h); }
      g.list.forEach(function (x, i) {
        const d = document.createElement('div'); d.className = 'row2 glass src-row';
        const lnk = document.createElement('a'); lnk.className = 'src-link';
        lnk.href = x.u; lnk.target = '_blank'; lnk.rel = 'noopener';
        lnk.innerHTML = '<span class="src-n">' + AR(i + 1) + '</span>'
          + '<div class="rt"><b>' + (x.t || hostOf(x.u)) + '</b><i>' + srcLabel(x) + '</i></div>';
        d.appendChild(lnk); box.appendChild(d);
      });
    });
    box.dataset.built = key;
  }

  /* ---------- صفحة الشيخ ---------- */
  let curSheikh = 0;
  function openSheikh(i) {
    curSheikh = i; const s = C.sheikhs[i];
    $('#shName').textContent = s.n;
    const b = $('#sbody');
    b.innerHTML =
      '<div class="hero">' + (s.img ? '<img src="' + s.img + '" alt="" width="186" height="186" loading="lazy" decoding="async">' : '<div class="heroL">' + (s.letter || '') + '</div>') +
      '<div class="heroT"><b>' + s.n + '</b><i>' + (s.short || '') + '</i></div></div>' +
      '<div class="bio shine" data-shine="92,0.44,9.2,16,0"><h3>المولد والنشأة</h3><p>' + (s.born || '—') + '</p></div>' +
      '<div class="bio shine" data-shine="124,0.36,9.2,16,0.06"><h3>التعليم والعمل</h3><p>' + (s.edu || '—') + '</p></div>' +
      '<div class="bio shine" data-shine="150,0.40,9.2,16,0.12"><h3>الوفاة</h3><p>' + (s.died || '—') + '</p></div>' +
      '<div class="bio shine" data-shine="100,0.36,10.6,15,0.3"><h3>من آثاره</h3><p>' + (s.works || '—') + '</p></div>';
    const ssrc = srcFor(s.n);
    if (ssrc.length) {
      b.innerHTML += '<details class="srcbox"><summary>المصادر</summary>'
        + ssrc.map(function (x, i) {
          return '<a href="' + x.u + '" target="_blank" rel="noopener"><span class="sn">' + AR(i + 1) + '</span>'
            + '<span style="flex:1 1 auto;min-width:0"><b>' + (x.t || srcLabel(x)) + '</b><span class="u">' + srcLabel(x) + '</span></span></a>';
        }).join('')
        + '</details>';
    }
    show('vSheikh');
  }

  /* ---------- خطب الشيخ ---------- */
  let curSermList = '';
  function openSermList(name) {
    curSermList = name;
    const list = (C.sermons && C.sermons[name]) || [];
    const box = $('#sermRows'); box.innerHTML = '';
    const sh = C.sheikhs.find(s => s.n === name) || { n: name };
    const head = document.createElement('div');
    head.className = 'row2 glass'; head.style.padding = '12px 14px'; head.style.marginBottom = '10px';
    head.innerHTML = av(sh) + '<div class="rt"><b>' + name + '</b><i>' + AR(list.length) + ' خطب</i></div>';
    box.appendChild(head);
    if (!list.length) {
      const e = document.createElement('div'); e.className = 'row2 glass';
      e.innerHTML = '<div class="rt"><b>لا خطب بعد</b><i>هنضيف خطب الشيخ قريبًا</i></div>'; box.appendChild(e);
    }
    list.forEach(function (o, i) {
      const pend = !!o.pending || !o.d;
      const d = document.createElement('div'); d.className = 'srow glass';
      d.innerHTML = '<div class="si"><svg width="13" height="13" viewBox="0 0 24 24" fill="#20180a"><path d="M8 5l11 7-11 7z"/></svg></div>' +
        '<div class="st"><b>' + (o.t || 'خطبة') + '</b><i>' + (pend ? 'قريبًا' : fmt(o.d) + ' · ' + szTxt(o.sz) + ' · أوفلاين') + '</i></div>' +
        '<div class="dl"></div>';
      shn(d, 122, 0.24, 8.4, 10);
      if (!pend) {
        d.querySelector('.si').onclick = ev => { ev.stopPropagation(); openSermon(o); };
        d.querySelector('.st').onclick = ev => { ev.stopPropagation(); openSermon(o); };
        dlPaint(d.querySelector('.dl'), 'done');
        d.querySelector('.dl').onclick = ev => { ev.stopPropagation(); toast('الخطبة مدمجة في التطبيق — تشتغل أوفلاين'); };
      } else {
        d.style.opacity = '.62';
        d.querySelector('.si').style.opacity = '.5';
      }
      box.appendChild(d);
    });
    show('vSermList');
  }

  /* ---------- التنزيل (بإرادة المستخدم فقط) ---------- */
  const ACACHE = 'minbar-audio-v1';
  const DL_ICON = '<svg width="14" height="14" viewBox="0 0 24 24" fill="none"><path d="M12 4v10" stroke="#eef6ec" stroke-width="1.9" stroke-linecap="round"/><path d="M8 10.5L12 14.5l4-4" stroke="#eef6ec" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"/><path d="M5 18h14" stroke="#eef6ec" stroke-width="1.9" stroke-linecap="round"/></svg>';
  const OK_ICON = '<svg width="14" height="14" viewBox="0 0 24 24" fill="none"><path d="M5 12.6l4.4 4.4L19 6.6" stroke="#eef6ec" stroke-width="2.3" stroke-linecap="round" stroke-linejoin="round"/></svg>';
  const DEL_ICON = '<svg width="14" height="14" viewBox="0 0 24 24" fill="none"><path d="M6 7h12M9 7V5h6v2M8 7l1 12h6l1-12" stroke="#f0b9b9" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"/></svg>';

  /* تخزين دائم جوّه التطبيق (IndexedDB) — مش كاش النظام، بيفضل بعد إغلاق التطبيق */
  const DB_NAME = 'minbar-dl', DB_VER = 1, STORE = 'audio';
  let dbP = null;
  function db() {
    if (dbP) return dbP;
    dbP = new Promise(function (res, rej) {
      if (!window.indexedDB) { rej(new Error('no idb')); return; }
      const r = indexedDB.open(DB_NAME, DB_VER);
      r.onupgradeneeded = function () { const d = r.result; if (!d.objectStoreNames.contains(STORE)) d.createObjectStore(STORE, { keyPath: 'url' }); };
      r.onsuccess = function () { res(r.result); };
      r.onerror = function () { rej(r.error); };
    });
    return dbP;
  }
  function idbPut(rec) {
    return db().then(function (d) {
      return new Promise(function (res, rej) {
        const tx = d.transaction(STORE, 'readwrite');
        tx.objectStore(STORE).put(rec);
        tx.oncomplete = res; tx.onerror = function () { rej(tx.error); };
      });
    });
  }
  function idbGet(url) {
    return db().then(function (d) {
      return new Promise(function (res, rej) {
        const rq = d.transaction(STORE, 'readonly').objectStore(STORE).get(url);
        rq.onsuccess = function () { res(rq.result || null); };
        rq.onerror = function () { rej(rq.error); };
      });
    }).catch(function () { return null; });
  }
  function idbDel(url) {
    return db().then(function (d) {
      return new Promise(function (res, rej) {
        const tx = d.transaction(STORE, 'readwrite');
        tx.objectStore(STORE).delete(url);
        tx.oncomplete = res; tx.onerror = function () { rej(tx.error); };
      });
    }).catch(function () {});
  }
  function idbAll() {
    return db().then(function (d) {
      return new Promise(function (res, rej) {
        const rq = d.transaction(STORE, 'readonly').objectStore(STORE).getAll();
        rq.onsuccess = function () { res(rq.result || []); };
        rq.onerror = function () { rej(rq.error); };
      });
    }).catch(function () { return []; });
  }
  function cachedGet(url) { return idbGet(url); }
  function cachedDel(url) { return idbDel(url); }

  /* يرسم حالة زرار التنزيل: idle / busy / done */
  function dlPaint(el, st, pct) {
    if (!el) return;
    el.dataset.st = st;
    el.classList.toggle('done', st === 'done');
    el.classList.toggle('busy', st === 'busy');
    const old = el.querySelector('.pct'); if (old) old.remove();
    if (st === 'busy') {
      el.innerHTML = DL_ICON;
      const p = document.createElement('div'); p.className = 'pct'; p.textContent = AR(pct || 0) + '٪'; el.appendChild(p);
    } else if (st === 'done') {
      el.innerHTML = OK_ICON;
      el.title = 'متنزلة · اضغط للمسح';
    } else {
      el.innerHTML = DL_ICON;
      el.title = 'تنزيل الخطبة';
    }
  }

  /* التنزيل الحقيقي: fetch + تقدم + تخزين في الكاش للعمل بدون إنترنت */
  function download(o, el) {
    if (o && o.audio && !o.pending) { toast('الخطبة مدمجة في التطبيق — تشتغل أوفلاين'); return; }
    if (!o || !o.audio) { toast('الملف غير متاح'); return; }
    if (el.dataset.st === 'done') {
      cachedDel(o.audio).then(function () {
        dlPaint(el, 'idle');
        if (curSermon && curSermon.audio === o.audio) syncOffChip();
        toast('اتمسحت من التنزيلات');
      });
      return;
    }
    if (el.dataset.st === 'busy') return;
    dlPaint(el, 'busy', 0);
    fetch(o.audio, { cache: 'no-store' }).then(function (r) {
      if (!r.ok) throw new Error('http ' + r.status);
      const total = +(r.headers.get('content-length') || 0);
      if (!r.body || !total) return r.blob().then(b => { dlPaint(el, 'busy', 90); return b; });
      const reader = r.body.getReader(); let got = 0; const chunks = [];
      return (function pump() {
        return reader.read().then(function (res) {
          if (res.done) return new Blob(chunks, { type: 'audio/mpeg' });
          chunks.push(res.value); got += res.value.length;
          dlPaint(el, 'busy', Math.min(99, Math.round(got / total * 100)));
          return pump();
        });
      })();
    }).then(function (blob) {
      return idbPut({ url: o.audio, blob: blob, size: blob.size, at: Date.now() });
    }).then(function () {
      dlPaint(el, 'done');
      if (curSermon && curSermon.audio === o.audio) syncOffChip();
      toast('اتنزّلت · تشتغل بدون إنترنت');
    }).catch(function () {
      dlPaint(el, 'idle');
      toast('التنزيل فشل — اتأكد من النت');
    });
  }

  /* ---------- المشغّل ---------- */
  const au = $('#au');
  let curSermon = null, rate = 1;
  function fmt(s) { s = Math.max(0, s | 0); return AR(Math.floor(s / 60)) + ':' + AR(('0' + (s % 60)).slice(-2)); }
  /* حجم الملف بالبايت → نص */
  function szTxt(b) { b = +b || 0; return b >= 1048576 ? AR((b / 1048576).toFixed(1)).replace('.', '٫') + ' ميجا' : AR(Math.max(1, Math.round(b / 1024))) + ' كيلو'; }
  /* موضع الاستكمال لكل خطبة — localStorage */
  const POS_KEY = 'mbpos';
  function posMap() { try { return JSON.parse(localStorage.getItem(POS_KEY) || '{}'); } catch (e) { return {}; } }
  function posGet(o) {
    if (!o) return 0;
    const v = +posMap()[o.id || o.audio] || 0;
    return (v > 3 && v < (o.d || 1e9) - 8) ? v : 0;
  }
  function posSet(o, sec) {
    if (!o) return;
    const m = posMap(); m[o.id || o.audio] = Math.round(sec);
    try { localStorage.setItem(POS_KEY, JSON.stringify(m)); } catch (e) {}
  }
  /* أزرار التشغيل على شاشة القفل/الإشعارات (MediaSession) */
  function mediaSession(o) {
    try {
      if (!('mediaSession' in navigator) || !window.MediaMetadata) return;
      navigator.mediaSession.metadata = new MediaMetadata({ title: o.t || 'خطبة', artist: curSermList || '', album: 'منبر البيان' });
      const set = function (k, f) { try { navigator.mediaSession.setActionHandler(k, f); } catch (e) {} };
      set('play', function () { au.play().catch(function () {}); });
      set('pause', function () { au.pause(); });
      set('seekbackward', function () { au.currentTime = Math.max(0, au.currentTime - 15); });
      set('seekforward', function () { au.currentTime = Math.min(au.duration || 1e9, au.currentTime + 15); });
      set('seekto', function (d) { if (d && d.seekTime != null) au.currentTime = d.seekTime; });
    } catch (e) {}
  }
  function openSermon(o) {
    curSermon = o;
    $('#sTitle').textContent = o.t || 'خطبة';
    $('#sSub').textContent = curSermList + ' · ' + fmt(o.d || 0);
    $('#offChip').textContent = '✓ مدمجة في التطبيق · ' + szTxt(o.sz) + ' · تشتغل بدون إنترنت';
    $('#stextIn').innerHTML = String(o.text || '').split('\n').filter(Boolean).map(p => '<p class="seg">' + p + '</p>').join('');
    au.pause();
    au.removeAttribute('src'); au.setAttribute('data-url', ''); au.load();
    au.preload = 'none';                     // الصوت بيتحمّل عند الطلب بس
    const rs = posGet(o);
    $('#ptot').textContent = fmt(o.d || 0);
    paint(rs, o.d || 0);
    $('#pbPlay').textContent = '▶';
    show('vSermon');
  }
  /* الشريحة «متنزلة» تظهر فقط لو الخطبة متنزلة فعلاً */
  function syncOffChip() {
    const chip = $('#offChip'); if (!chip) return;
    chip.style.display = '';
    chip.textContent = curSermon ? ('✓ مدمجة في التطبيق · ' + szTxt(curSermon.sz) + ' · تشتغل بدون إنترنت') : '✓ مدمجة في التطبيق';
  }

  /* التشغيل: من الكاش لو متنزلة، وإلا بث من الشبكة على طول — بدون أي تنزيل تلقائي */
  let playBusy = false;
  function playSermon() {
    if (!curSermon || playBusy) return;
    const url = curSermon.audio;
    if (!url) { toast('الصوت غير متاح'); return; }
    if (au.getAttribute('data-url') === url && au.src) { au.play().catch(function () { toast('مش قادر يشغّل الملف'); }); return; }
    playBusy = true;
    au.preload = 'auto';
    au.setAttribute('data-url', url);
    au.src = url;
    const rs = posGet(curSermon);
    if (rs > 3) { try { au.currentTime = rs; } catch (e) {} }
    mediaSession(curSermon);
    au.play().then(function () { playBusy = false; }).catch(function () { playBusy = false; toast('مش قادر يشغّل الملف'); });
  }

  function paint(pos, dur) {
    const f = dur ? Math.min(1, pos / dur) : 0;
    $('#pfill').style.width = (f * 100).toFixed(2) + '%';
    $('#pdot').style.left = (f * 100).toFixed(2) + '%';
    $('#pnow').textContent = fmt(pos);
    const segs = $$('#stextIn .seg'); if (!segs.length) return;
    const idx = Math.min(segs.length - 1, Math.floor(f * segs.length));
    segs.forEach((s, i) => { s.className = 'seg' + (i === idx ? ' on' : i < idx ? ' done' : ''); });
  }
  let lastSave = 0;
  au.addEventListener('timeupdate', () => {
    if (curSermon && au.getAttribute('data-url') !== curSermon.audio) return;   // الصوت لسه مش محمّل للخطبة دي
    paint(au.currentTime, au.duration || (curSermon ? curSermon.d : 0));
    if (curSermon && au.currentTime - lastSave > 5) { lastSave = au.currentTime; posSet(curSermon, au.currentTime); }
  });
  au.addEventListener('play', () => { $('#pbPlay').textContent = '❚❚'; });
  au.addEventListener('pause', () => { $('#pbPlay').textContent = '▶'; if (curSermon) posSet(curSermon, au.currentTime); });
  window.addEventListener('pagehide', function () { if (curSermon) posSet(curSermon, au.currentTime || 0); });
  document.addEventListener('visibilitychange', function () { if (curSermon && document.hidden) posSet(curSermon, au.currentTime || 0); });
  $('#pbPlay').onclick = function () {
    if (!au.src || au.paused) playSermon(); else au.pause();
  };
  $('#pbBack').onclick = () => { au.currentTime = Math.max(0, au.currentTime - 15); };
  $('#pbFwd').onclick = () => { au.currentTime = Math.min(au.duration || 1e9, au.currentTime + 15); };
  $('#spd').onclick = function () { rate = rate === 1 ? 1.25 : rate === 1.25 ? 1.5 : rate === 1.5 ? 2 : 1; au.playbackRate = rate; $('#spd').textContent = AR(rate) + '×'; };
  $('#pbar').onclick = function (e) {
    const r = this.getBoundingClientRect();
    const f = Math.min(1, Math.max(0, (r.right - e.clientX) / r.width));
    if (au.duration) au.currentTime = f * au.duration;
    else paint(f * (curSermon ? curSermon.d : 0), (curSermon ? curSermon.d : 0));
  };

  /* ---------- القايمة ⋮ + بحث ---------- */
  function openMenu() { $('#menu').classList.add('on'); $('#scrim').classList.add('on'); }
  function closeMenu() { $('#menu').classList.remove('on'); $('#scrim').classList.remove('on'); }
  $('#dotsBtn').onclick = function (e) { e.stopPropagation(); if ($('#menu').classList.contains('on')) closeMenu(); else openMenu(); };
  window.MBmenu = { open: openMenu, close: closeMenu };
  $('#scrim').onclick = function () { closeMenu(); };
  $('#upd').onclick = function () { closeMenu(); ota(true); };
  document.querySelectorAll('#menu .mi').forEach(function (mi) {
    mi.addEventListener('click', function () {
      const go = mi.dataset.go;
      if (go) { closeMenu(); show(go); return; }
      if (mi.id === 'upd') return;
      if (mi.tagName === 'A') { closeMenu(); return; }
      const t = (mi.textContent || '');
      if (t.indexOf('للتواصل') >= 0) { closeMenu(); window.location.href = 'mailto:ahsal126g@gmail.com'; return; }
      closeMenu();
    });
  });
  $('#startBtn').onclick = function () {
    if (window.__started) return; window.__started = 1;
    stack.length = 0; show('vHome');             // crossfade ٠.٤ث زي الفيديو المعتمد
  };
  function renderSearch(q) {
    const box = $('#rowsSearch'); box.innerHTML = '';
    const list = q ? C.sheikhs.filter(x => x.n.indexOf(q) >= 0) : C.sheikhs;
    list.forEach(function (x) { box.appendChild(row(x, x.short || '', () => openSheikh(C.sheikhs.indexOf(x)))); });
    if (q) {
      const hits = [];
      Object.keys(C.sermons || {}).forEach(k => C.sermons[k].forEach(o => { if (o.t.indexOf(q) >= 0) hits.push([k, o]); }));
      hits.forEach(function (h) {
        box.appendChild(row({ n: h[1].t, letter: 'خ' }, h[0] + ' · ' + AR(h[1].d) + ' دقيقة', () => { openSermList(h[0]); setTimeout(() => openSermon(h[1]), 60); }));
      });
    }
    if (!box.children.length) box.innerHTML = '<div class="row2 glass"><div class="rt"><b>لا نتائج</b><i>جرّب اسم شيخ أو عنوان خطبة</i></div></div>';
  }
  $('#searchBtn').onclick = function () { show('vSearch'); renderSearch($('#q').value.trim()); };
  $('#q').addEventListener('input', function () { renderSearch(this.value.trim()); });

  /* تسخين صور المشايخ في الخلفية بعد التحميل */
  window.addEventListener('load', function () {
    setTimeout(function () {
      try { (C.sheikhs || []).forEach(function (sh) { if (sh.img) { var im = new Image(); im.decoding = 'async'; im.src = sh.img; if (im.decode) im.decode().catch(function () {}); } }); } catch (e) {}
    }, 700);
  });

  /* ---------- تشغيل ---------- */
  /* تتابع صفوف القايمة بترتيبها المرئي — ٠.١٠ث للصف الأول و٠.٠٤ث بين كل صف وصف (مقيس من الفيديو) */
  (function(){ document.querySelectorAll('#menu .mi').forEach(function(m, i){ m.style.animationDelay = (0.10 + i * 0.04).toFixed(2) + 's'; }); })();
  renderHome();
  if (window.__shRefresh) window.__shRefresh();
  ota(false);

  /* ---------- تقليب الصفوف وقت السكرول (نفس مواصفات MOTION-FLIP) ---------- */
  const K = 26, SC = 0.09, OP = 0.30, DECAY = 0.86;
  function initFlip() {
    const box = document.getElementById('rowsList');
    if (!box) return;
    let energy = 0, last = 0;
    box.addEventListener('scroll', function () {
      const d = Math.abs(box.scrollTop - last); last = box.scrollTop;
      energy = Math.min(1, energy + d / 26);
    }, { passive: true });
    let running = false;
    function anim() {
      const rows = box.children;
      if (energy > 0.02) {
        /* قراءة كل المقاسات مرة واحدة، وبعدها كل الكتابات — مفيش reflow لكل صف */
        const br = box.getBoundingClientRect(), mid = br.top + br.height / 2, half = br.height / 2;
        const n = rows.length, vals = new Array(n);
        for (let i = 0; i < n; i++) { const b = rows[i].getBoundingClientRect(); vals[i] = (b.top + b.height / 2 - mid) / half; }
        for (let i = 0; i < n; i++) {
          const r = rows[i], p = vals[i], ap = Math.min(1, Math.abs(p));
          r.style.transformOrigin = '50% 50%';
          r.style.transform = 'perspective(1000px) rotateX(' + (p * K * energy).toFixed(2) + 'deg) scale(' + (1 - ap * SC * energy).toFixed(3) + ')';
          r.style.opacity = (1 - ap * OP * energy).toFixed(3);
        }
        energy *= DECAY;
        requestAnimationFrame(anim);
      } else {
        for (let i = 0; i < rows.length; i++) { rows[i].style.transform = ''; rows[i].style.opacity = '1'; }
        energy = 0; running = false;      // الحلقة بتقف لما مفيش حركة
      }
    }
    box.addEventListener('scroll', function () { if (!running) { running = true; requestAnimationFrame(anim); } }, { passive: true });
  }
  initFlip();

  /* ---------- شريط تقدّم السكرول + هيدر يختفي مع السكرول ---------- */
  (function initScrollFX() {
    [['rowsList', 'vList'], ['rowsSermSheikhs', 'vSermSheikhs'], ['sermRows', 'vSermList']].forEach(function (p) {
      const box = document.getElementById(p[0]), view = document.getElementById(p[1]);
      if (!box || !view || view.querySelector('.pbar')) return;
      const bar = document.createElement('div'); bar.className = 'pbar';
      const inner = document.createElement('i'); bar.appendChild(inner); view.appendChild(bar);
      const upd = function () {
        const max = box.scrollHeight - box.clientHeight;
        inner.style.transform = 'scaleX(' + (max > 4 ? Math.min(1, box.scrollTop / max) : 0).toFixed(3) + ')';
      };
      box.addEventListener('scroll', upd, { passive: true }); upd();
    });
    const sb = document.getElementById('sbody'), vh = document.querySelector('#vSheikh .vhead');
    if (sb && vh) {
      let last = 0;
      sb.addEventListener('scroll', function () {
        const y = sb.scrollTop;
        if (y > last + 3 && y > 24) vh.classList.add('hid');
        else if (y < last - 3) vh.classList.remove('hid');
        last = y;
      }, { passive: true });
    }
  })();

  /* ---------- وضع التسجيل: تنقّل تلقائي للمقارنة مع الفيديو ---------- */
  /* خط زمني مرن للتسجيل: ?steps=1:start,5:vHome,9:vList,12:scroll:rowsList:420 */
  const STEPS = new URLSearchParams(location.search).get('steps');
  if (STEPS) {
    STEPS.split(',').forEach(function (s) {
      const p = s.split(':'), t = parseFloat(p[0]) * 1000, a = p[1];
      setTimeout(function () {
        if (a === 'start') { const b = $('#startBtn'); if (b) b.click(); }
        else if (a === 'back') stepBack();
        else if (a === 'menu') { $('#menu').classList.add('on'); $('#scrim').classList.add('on'); }
        else if (a === 'closemenu') { $('#menu').classList.remove('on'); $('#scrim').classList.remove('on'); }
        else if (a === 'sheikh') openSheikh(parseInt(p[2] || '0', 10));
        else if (a === 'sermsheikh') show('vSermSheikhs');
        else if (a === 'sermlist') openSermList(C.sheikhs[parseInt(p[2] || '0', 10)].n);
        else if (a === 'sermon') openSermon(C.sermons[C.sheikhs[0].n][parseInt(p[2] || '0', 10)]);
        else if (a === 'scroll') { const b = document.getElementById(p[2]); if (b) b.scrollTo({ top: parseInt(p[3] || '0', 10), behavior: 'smooth' }); }
        else show(a);
      }, t);
    });
  }

  const STARTAT = new URLSearchParams(location.search).get('start');
  if (new URLSearchParams(location.search).get('demo') && !STEPS) {
    let steps = [[0.2,'vHome'],[7.6,'vList'],[9.6,'sheikh'],[11.4,'hwback'],[12.2,'hwback'],[13.0,'menu'],[14.2,'vSaved'],[15.6,'vHome']];
    if (STARTAT) {                     // تسجيل: نبدأ من السبلاش ونضغط «ابدأ» بنفسنا
      const s0 = parseFloat(STARTAT) || 5;
      steps = [[s0,'start'],[s0+7.6,'vList'],[s0+9.6,'sheikh'],[s0+11.4,'hwback'],[s0+12.2,'hwback'],[s0+13.0,'menu'],[s0+14.2,'vSaved'],[s0+15.6,'vHome']];
    }
    steps.forEach(function (st) {
      setTimeout(function () {
        if (st[1] === 'start') $('#startBtn').click();
        else if (st[1] === 'sheikh') openSheikh(0);
        else if (st[1] === 'sermlist') openSermList(C.sheikhs[0].n);
        else if (st[1] === 'sermon') openSermon(C.sermons[C.sheikhs[0].n][0]);
        else if (st[1] === 'back') back();
        else if (st[1] === 'hwback') stepBack();
        else if (st[1] === 'menu') { show('vHome'); $('#menu').classList.add('on'); $('#scrim').classList.add('on'); }
        else show(st[1]);
      }, st[0] * 1000);
    });
  }

  if (location.hash.length > 1) { const h = location.hash.slice(1); stack.length = 0; stack.push('vHome'); if (h === 'sheikh') openSheikh(0); else if (h === 'menu') { show('vHome'); document.getElementById('menu').classList.add('on'); document.getElementById('scrim').classList.add('on'); }
    else if (h === 'sermlist') openSermList(C.sheikhs[0].n); else if (h === 'sermon') { openSermList(C.sheikhs[0].n); openSermon(C.sermons[C.sheikhs[0].n][0]); } else if (h === 'vSearch') { show('vSearch'); renderSearch(''); } else if (document.getElementById(h)) show(h); }
  LAZY.vList = renderList; LAZY.vSermSheikhs = renderSermSheikhs; LAZY.vCredits = renderCredits;
  /* بناء الشاشات التانية في وقت الخمول (بعد أول رسم، ولو مفيش انتقال شغّال) */
  /* البناء بعد أول رسم على طول (قبل ما السبلاش يبدأ حركته) — مفيش بناء وسط أي انتقال */
  window.addEventListener('load', function () {
    requestAnimationFrame(function () {
      setTimeout(function () { buildRest(); if (window.__shRefresh) window.__shRefresh(); }, 120);
    });
  });
  window.MB = { show: show, back: back, C: () => C, ota: ota, saveC: saveC, render: renderAll, ADMIN: false };
})();

/* ملاءمة الآية جوه كارت ثابت ١٦٥px: صغّر الخط لحد ما تدخل */
(function fitAyah(){
  const box=document.querySelector('#vHome .ayahBox'); if(!box) return;
  function apply(){
    const q=box.querySelector('.q'); if(!q) return;
    let s=21; q.style.fontSize=s+'px';
    let guard=0;
    while(s>13 && box.scrollHeight>box.clientHeight+1 && guard++<30){ s-=1; q.style.fontSize=s+'px'; }
  }
  new MutationObserver(apply).observe(box,{childList:true,subtree:true,characterData:true});
  setTimeout(apply,60); setTimeout(apply,400);
})();

/* بارالاكس صفحة الشيخ: الصورة تتحرك 0.5× سرعة السكرول والهيدر ثابت */
(function(){
  var v=document.getElementById('vSheikh'); if(!v) return;
  var img=v.querySelector('.heroAv.xl img')||v.querySelector('.hero img');
  if(!img) return;
  var q=false;
  v.addEventListener('scroll',function(){
    if(q) return; q=true;
    requestAnimationFrame(function(){
      q=false;
      img.style.setProperty('--sy',((v.scrollTop||0)*0.5).toFixed(1)+'px');
    });
  },{passive:true});
})();
