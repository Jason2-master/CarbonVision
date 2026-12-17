(function () {
  var KEY = 'dnDemo5';
  var AREAS = [
    { id: 'fire', icon: '🔥', name: '산불 피해지역', sub: '예시 · 경북' },
    { id: 'rain', icon: '🌧️', name: '집중호우 피해지역', sub: '예시 · 충남' },
    { id: 'typhoon', icon: '🌀', name: '태풍 피해지역', sub: '예시 · 제주' }
  ];
  var DEFAULT_AREA = 'fire';
  var SEED = window.DN_SEED || (function () { var el = document.getElementById('dnSeed'); try { return el ? JSON.parse(el.textContent) : null; } catch (e) { return null; } })() || { season: new Date().getFullYear() - 1, myNo: 0, myRank: 0, winners: [] };
  var SEASON = SEED.season;
  var CYCLE = ['rain', 'fire', 'typhoon'];
  var ME_NICK = '';
  var WIN = SEED.winners.map(function (w, i) {
    if (SEED.myNo > 0 && w.no === SEED.myNo) { ME_NICK = w.nick; return { rank: w.rank, nick: w.nick, me: true }; }
    return { rank: w.rank, nick: w.nick, consent: i % 3 !== 2, area: CYCLE[i % 3] };
  });
    var AMT = { 1: 50000, 2: 30000, 3: 20000 };

  function num(n) { return n.toLocaleString('ko-KR'); }
  function fresh() {
    return {
      consent: null, myArea: null, settled: null,
      history: WIN.map(function (w, i) {
        return {
          year: String(SEASON), who: (w.me || w.consent) ? w.nick : '익명',
          rank: (tie(w.rank) ? '공동 ' : '') + w.rank + '위',
          area: areaText(areaOf(w.me ? DEFAULT_AREA : w.area)), amount: AMT[w.rank]
        };
      })
    };
  }
  function load() {
    try { var s = JSON.parse(localStorage.getItem(KEY)); if (s && s.history) { return s; } } catch (e) { }
    return fresh();
  }
  function save(s) { localStorage.setItem(KEY, JSON.stringify(s)); }
  function areaOf(id) { return AREAS.filter(function (a) { return a.id === id; })[0]; }
  function areaText(a) { return a.name + ' (' + a.sub.replace('예시 · ', '') + ')'; }
  function disp(s, w) { var ok = w.me ? !!s.consent : w.consent; return ok ? w.nick : '익명'; }
  function tie(rank) { return WIN.filter(function (w) { return w.rank === rank; }).length > 1; }
  function groups(s) {
    var g = { 1: [], 2: [], 3: [] };
    WIN.forEach(function (w) { if (w.me && s.declined) { return; } g[w.rank].push(disp(s, w)); });
    [1, 2, 3].forEach(function (r) { if (!g[r].length) { g[r].push('서비스 기부'); } });
    return g;
  }  function total() { return WIN.reduce(function (t, w) { return t + AMT[w.rank]; }, 0); }
  function topArea(s) {
    var cnt = {}, order = [];
    WIN.forEach(function (w) {
      var id = w.me ? (s.declined ? null : s.myArea) : w.area;
      if (!id) { return; }
      if (!cnt[id]) { cnt[id] = 0; order.push(id); }
      cnt[id] += 1;
    });
    var best = null;
    order.forEach(function (id) { if (best === null || cnt[id] > cnt[best]) { best = id; } });
    return best || DEFAULT_AREA;
  }
  function areaFor(s, w) { var id = w.me ? (s.declined ? null : s.myArea) : w.area; return id || topArea(s); }
  function picked(s, w) { return !!(w.me ? (s.declined ? null : s.myArea) : w.area); }
  function settle() {
    var s = load();
    if (s.settled) { return; }
    s.settled = true;
    WIN.slice().reverse().forEach(function (w) {
      var a = areaOf(areaFor(s, w));
      s.history.unshift({
        year: String(SEASON), who: (w.me && s.declined) ? '서비스(대신 기부)' : disp(s, w),
        rank: (tie(w.rank) ? '공동 ' : '') + w.rank + '위',
        area: areaText(a) + ((w.me && s.declined) ? ' · 참여 안 함' : (picked(s, w) ? '' : ' · 다수 선택')), amount: AMT[w.rank]
      });
    });
    save(s);
  }
  function areaCount(s) {
    var seen = {};
    WIN.forEach(function (w) { seen[areaFor(s, w)] = 1; });
    return Object.keys(seen).length;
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
  function renderBanner(el) {
    injectStyle();
    var s = load(), g = groups(s);
    var status = s.settled ? '기부 완료 · ' + areaCount(s) + '곳에 전달' : '기부처 선택 중';
    var rows = '';
    [1, 2, 3].forEach(function (r) {
      var names = g[r], tieLb = tie(r), nm;
      if (names.length > 1) {
        nm = '<span class="nm"><div class="dn-strip" style="animation: dn-roll-' + names.length + ' ' + (names.length * 2) + 's ease-in-out infinite;">'
          + names.concat(names[0]).map(function (n) { return '<div>' + n + '</div>'; }).join('') + '</div></span>';
      } else {
        nm = '<span class="nm"><div>' + names[0] + '</div></span>';
      }
      rows += '<div class="dn-row"><span class="rk">' + (tieLb ? '공동 ' : '') + r + '위</span>' + nm
        + '<span class="dots"></span><span class="am">' + (tieLb ? '각 ' : '') + num(AMT[r]) + '원</span></div>';
    });
    el.innerHTML = '<div class="dn-vb"><div class="dn-l"><small>12월 나눔 주인공<i class="dn-tag" style="color:#1a1a1a">예시</i></small><strong>' + num(total())
      + '원</strong><small>주인공 닉네임으로 기부</small><small class="st">' + status + '</small><a href="/donation">나눔 페이지 보기 →</a></div>'
      + '<div class="dn-r"><small>11월 랭킹 1~3위 · 동의한 회원만 닉네임이 보여요</small>' + rows + '</div></div>';
  }

  window.DN = { SEASON: SEASON, ME_NICK: ME_NICK, MY_RANK: SEED.myRank, AREAS: AREAS, WIN: WIN, AMT: AMT, num: num, fresh: fresh, load: load, save: save, areaOf: areaOf, areaText: areaText,
    disp: disp, tie: tie, groups: groups, total: total, areaFor: areaFor, picked: picked, areaCount: areaCount, settle: settle, topArea: topArea, DEFAULT_AREA: DEFAULT_AREA, injectStyle: injectStyle, renderBanner: renderBanner };
})();