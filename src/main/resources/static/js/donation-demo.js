(function () {
  // 나눔 주인공 데이터는 서버(DB)에서 받아와요. 저장도 서버로 보내요.
  var AREAS = [
    { id: 'fire', type: '산불', icon: '🔥', name: '산불 피해지역', sub: '', no: null },
    { id: 'drought', type: '가뭄', icon: '<img src="/images/drought.svg" alt="" style="height:1.3em;width:auto;vertical-align:-.28em">', name: '가뭄 피해지역', sub: '', no: null },
    { id: 'typhoon', type: '태풍', icon: '🌀', name: '태풍 피해지역', sub: '', no: null }
  ];
  var DEFAULT_AREA = 'fire';
  var AMT = { 1: 0, 2: 0, 3: 0 }; // 실제 금액은 DB(DONATION_AMOUNT = 시즌 포인트)에서 받아옴
  var SEED, SEASON, MY_RANK, ME_NICK, MY, WIN, OPEN, DEADLINE;

  function readSeed() {
    if (window.DN_SEED) { return window.DN_SEED; }
    var el = document.getElementById('dnSeed');
    try { if (el) { return JSON.parse(el.textContent); } } catch (e) { }
    return { season: new Date().getFullYear() - 1, myNo: 0, myRank: 0, open: false, confirmed: false, deadline: '', targets: [], winners: [], history: [] };
  }
  function build(seed) {
    SEED = seed; SEASON = seed.season; MY_RANK = seed.myRank; ME_NICK = ''; MY = null;
    OPEN = seed.open !== false; DEADLINE = seed.deadline || '';
    AREAS.forEach(function (a) {
      a.no = null;
      (seed.targets || []).forEach(function (t) { if (t.type === a.type) { a.no = t.no; } });
    });
    WIN = (seed.winners || []).map(function (w) {
      var area = null;
      AREAS.forEach(function (a) { if (w.targetNo !== null && a.no === w.targetNo) { area = a.id; } });
      var o = { rank: w.rank, nick: w.nick, me: !!w.me, consent: w.consent === 'Y', consentRaw: w.consent, promo: w.promo === 'Y', area: area, status: w.status };
      if (o.me) { ME_NICK = w.nick; MY = o; }
      return o;
    });
    (seed.winners || []).forEach(function (w) { if (w.amount) { AMT[w.rank] = w.amount; } }); // 금액은 DB 값 사용
    if (window.DN) { DN.SEASON = SEASON; DN.ME_NICK = ME_NICK; DN.MY_RANK = MY_RANK; DN.WIN = WIN; }
  }
  build(readSeed());

  function num(n) { return n.toLocaleString('ko-KR'); }
  function areaOf(id) { return AREAS.filter(function (a) { return a.id === id; })[0]; }
  function areaText(a) { return a.name; }
  function disp(s, w) { var ok = w.me ? !!s.consent : w.consent; return ok ? w.nick : '익명'; }
  function tie(rank) { return WIN.filter(function (w) { return w.rank === rank; }).length > 1; }
  function groups(s) {
    var g = { 1: [], 2: [], 3: [] };
    WIN.forEach(function (w) { g[w.rank].push(disp(s, w)); });
    [1, 2, 3].forEach(function (r) { if (!g[r].length) { g[r].push('서비스 기부'); } });
    return g;
  }
  function total() { return WIN.reduce(function (t, w) { return t + AMT[w.rank]; }, 0); }
  function topArea() {
    var cnt = {}, order = [];
    WIN.forEach(function (w) {
      if (!w.area) { return; }
      if (!cnt[w.area]) { cnt[w.area] = 0; order.push(w.area); }
      cnt[w.area] += 1;
    });
    var best = null;
    order.forEach(function (id) { if (best === null || cnt[id] > cnt[best]) { best = id; } });
    return best || DEFAULT_AREA;
  }
  function areaFor(s, w) { return w.area || topArea(); }
  function picked(s, w) { return !!w.area; }
  function areaCount(s) {
    var seen = {};
    WIN.forEach(function (w) { seen[areaFor(s, w)] = 1; });
    return Object.keys(seen).length;
  }
  // 화면에서 쓰는 상태: 서버에서 받은 데이터로 매번 계산
  function load() {
    var s = { consent: null, myArea: null, opt: { promo: false }, settled: false, history: [] };
    if (MY) {
      s.consent = MY.consentRaw === 'Y' ? true : (MY.consentRaw === 'N' ? false : null);
      s.myArea = MY.area; s.opt = { promo: MY.promo };
    }
    s.closed = !OPEN;
    s.confirmed = !!SEED.confirmed;
    s.deadline = DEADLINE;
    s.settled = s.closed;
    // 기부 내역은 관리자가 확정하면서 입력한 내용(DB)만 보여줌
    var cnt = {};
    (SEED.history || []).forEach(function (h) { var k = h.year + '-' + h.rank; cnt[k] = (cnt[k] || 0) + 1; });
    s.history = (SEED.history || []).map(function (h) {
      return {
        year: String(h.year), who: h.nick || '익명',
        rank: (cnt[h.year + '-' + h.rank] > 1 ? '공동 ' : '') + h.rank + '위',
        area: h.name || '', amount: h.amount
      };
    });    return s;
  }
  // 서버에 저장 요청: 성공하면 새 데이터로 바꾸고 cb(true), 실패하면 안내 후 cb(false)
  function post(path, params, cb) {
    fetch(path, {
      method: 'POST', credentials: 'same-origin',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' },
      body: new URLSearchParams(params || {}).toString()
    }).then(function (r) {
      return r.json().then(function (j) { return { ok: r.ok, j: j }; });
    }).then(function (o) {
      if (!o.ok) { alert(o.j.error || '저장하지 못했어요.'); if (cb) { cb(false); } return; }
      build(o.j);
      if (cb) { cb(true); }
    }).catch(function () {
      alert('저장하지 못했어요. 잠시 뒤에 다시 해보세요.');
      if (cb) { cb(false); }
    });
  }
  function rollCss() {
    var css = '';
    for (var k = 2; k <= 12; k++) {
      var st = '';
      for (var i = 0; i < k; i++) {
        st += (i * 100 / k).toFixed(3) + '%, ' + ((i + 0.75) * 100 / k).toFixed(3) + '% { transform: translateY(-' + (i * 22) + 'px); } ';
      }
      st += '100% { transform: translateY(-' + (k * 22) + 'px); }';
      css += '@keyframes dn-roll-' + k + ' { ' + st + ' } ';
    }
    return css;
  }
  function injectStyle() {
    if (document.getElementById('dnStyle')) { return; }
    var st = document.createElement('style');
    st.id = 'dnStyle';
    st.textContent = rollCss() + [
      '.dn-tag{font-style:normal;font-weight:400;font-size:11px;background:#fff7e0;border:1px solid #f0dca0;border-radius:20px;padding:1px 8px;margin-left:6px;color:#1a1a1a}',
      '.dn-vb{display:flex;background:#fff;border:1px solid #e3ece6;border-radius:18px;overflow:hidden;color:#1a1a1a}',
      '.dn-vb .dn-l{background:linear-gradient(160deg,#2a8a52,#1f6b43);color:#fff;padding:14px 20px;min-width:190px;display:flex;flex-direction:column;justify-content:center;gap:2px}',
      '.dn-vb .dn-l small{opacity:.9;font-size:12px}',
      '.dn-vb .dn-l strong{font-size:21px}',
      '.dn-vb .dn-l .st{background:rgba(255,255,255,.18);border-radius:10px;padding:2px 8px;margin-top:4px;font-size:11px;align-self:flex-start}',
      '.dn-vb .dn-l a{margin-top:8px;color:#fff;font-size:12px;font-weight:700;text-decoration:underline}',
      '.dn-vb .dn-r{flex:1;min-width:0;padding:10px 20px;display:flex;flex-direction:column;justify-content:center}',
      '.dn-vb .dn-r>small{font-size:11px;color:#8a978f;margin-bottom:2px}',
      '.dn-vb .dn-row{display:flex;align-items:center;gap:8px;height:28px;font-size:14px}',
      '.dn-vb .rk{font-size:12px;font-weight:800;color:#1f6b43;min-width:64px}',
      '.dn-vb .nm{height:22px;overflow:hidden;min-width:84px}',
      '.dn-vb .nm div{height:22px;line-height:22px;font-weight:800;white-space:nowrap}',
      '.dn-vb .dots{flex:1;border-bottom:2px dotted #cfdcd3;height:14px}',
      '.dn-vb .am{font-weight:800;color:#e4566e;font-size:13px;white-space:nowrap}',
      '.dn-vb:hover .dn-strip{animation-play-state:paused!important}',
      '@media (max-width:520px){.dn-vb{flex-direction:column}}'
    ].join('');
    document.head.appendChild(st);
  }
  window.DN = { SEASON: SEASON, ME_NICK: ME_NICK, MY_RANK: MY_RANK, AREAS: AREAS, WIN: WIN, AMT: AMT, num: num, load: load, post: post, areaOf: areaOf, areaText: areaText,
    disp: disp, tie: tie, groups: groups, total: total, areaFor: areaFor, picked: picked, areaCount: areaCount, topArea: topArea, DEFAULT_AREA: DEFAULT_AREA, injectStyle: injectStyle };
})();