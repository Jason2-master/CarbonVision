const MONTHS = ["1월", "2월", "3월", "4월", "5월", "6월", "7월", "8월", "9월", "10월", "11월", "12월"];
const charts = {};

function getBaselineArray(key) {
  const map = ENERGY_STANDARDS[key].baselineByMonth;
  return Array.from({ length: 12 }, (_, idx) => map[idx + 1]);
}

function calcAutoUsagePoints(key, actuals) {
  const baseArr = getBaselineArray(key);
  let sum = 0;
  const monthly = actuals.map((val, idx) => {
    if (val === null || val === undefined || val === "") return null;
    const { points } = calcReductionAndPoints(baseArr[idx], Number(val));
    sum += points;
    return points;
  });
  return { monthly, sum };
}

async function loadStats(year) {
  let isLoggedIn = false;
  let dbBillPoint = 0;
  let dbChallengePoint = 0;
  let data = {
    electric: Array(12).fill(null),
    water: Array(12).fill(null),
    gas: Array(12).fill(null)
  };

  try {
    const res = await fetch(`/usage-stats/api/monthly?year=${encodeURIComponent(year)}`);
    if (res.ok) {
      const json = await res.json();
      isLoggedIn = Boolean(json.loggedIn);
      if (isLoggedIn) {
        dbBillPoint = Number(json.billPoint || 0);
        dbChallengePoint = Number(json.challengePoint || 0);
        data = {
          electric: Array.isArray(json.electric) && json.electric.length === 12 ? json.electric : Array(12).fill(null),
          water: Array.isArray(json.water) && json.water.length === 12 ? json.water : Array(12).fill(null),
          gas: Array.isArray(json.gas) && json.gas.length === 12 ? json.gas : Array(12).fill(null)
        };
      }
    }
  } catch (e) {
    console.error("사용량 통계 조회 오류:", e);
  }

  document.getElementById("guestBanner").style.display = isLoggedIn ? "none" : "block";

  let totalCarbon = 0;
  let autoCalculatedUsagePoint = 0;

  ["electric", "water", "gas"].forEach((key) => {
    const actuals = data[key] || Array(12).fill(null);
    if (isLoggedIn) {
      autoCalculatedUsagePoint += calcAutoUsagePoints(key, actuals).sum;
    }
    const computed = renderEnergySection(key, actuals, isLoggedIn);
    totalCarbon += computed.carbonSaved;
  });

  const finalUsagePoint = isLoggedIn ? dbBillPoint : 0;
  const finalChallengePoint = isLoggedIn ? dbChallengePoint : 0;

  document.getElementById("usagePointVal").textContent = `${finalUsagePoint.toLocaleString()} P`;
  document.getElementById("challengePointVal").textContent = `${finalChallengePoint.toLocaleString()} P`;
  document.getElementById("totalCumulativePointVal").textContent = `${(finalUsagePoint + finalChallengePoint).toLocaleString()} P`;
  document.getElementById("totalCarbonSaved").textContent = `${totalCarbon.toFixed(2)} kgCO₂eq`;
}

function renderEnergySection(key, actuals, isLoggedIn) {
  const cfg = ENERGY_STANDARDS[key];
  const baseArr = getBaselineArray(key);
  const canvasId = key === "electric" ? "chartElectric" : key === "water" ? "chartWater" : "chartGas";

  const monthlySaved = actuals.map((val, idx) => {
    if (!isLoggedIn || val === null || val === undefined || val === "") return null;
    return Number((baseArr[idx] - Number(val)).toFixed(2));
  });

  const { monthly: monthlyPoints } = isLoggedIn
    ? calcAutoUsagePoints(key, actuals)
    : { monthly: Array(12).fill(null) };

  const cumulativeSaved = monthlySaved.reduce((acc, s) => (s !== null ? Number((acc + s).toFixed(2)) : acc), 0);
  const hasAnyData = actuals.some((v) => v !== null && v !== undefined && v !== "");
  const missingCount = actuals.filter((v) => v === null || v === undefined || v === "").length;

  const noticeEl = document.getElementById(`notice-${key}`);
  if (!isLoggedIn) {
    noticeEl.style.display = "block";
    noticeEl.textContent = "로그인하지 않은 상태입니다. 로그인하면 등록된 고지서 사용량 그래프가 표시됩니다.";
  } else if (!hasAnyData) {
    noticeEl.style.display = "block";
    noticeEl.textContent = "선택한 연도에 등록된 고지서 데이터가 없습니다. (실제 사용량이 0인 달과 구분됨)";
  } else if (missingCount > 0) {
    noticeEl.style.display = "block";
    noticeEl.textContent = `고지서가 등록되지 않은 달(${missingCount}개월)은 '-'로 표시되며, 실제 사용량이 0인 달은 0으로 구분됩니다.`;
  } else {
    noticeEl.style.display = "none";
  }

  const carbonSaved = Number((cumulativeSaved * cfg.emissionFactor).toFixed(2));
  const formattedCum = `${Number(cumulativeSaved).toLocaleString()} ${cfg.unit}`;
  const literText = key === "water" ? ` (${Math.round(cumulativeSaved * 1000).toLocaleString()} L)` : "";

  document.getElementById(`cum-${key}`).textContent = `${formattedCum}${literText}`;
  document.getElementById(`co2-${key}`).textContent = `${carbonSaved.toFixed(2)} kgCO₂eq`;

  if (key === "electric") document.getElementById("totalSavedElectric").textContent = formattedCum;
  if (key === "water") document.getElementById("totalSavedWater").textContent = `${formattedCum}${literText}`;
  if (key === "gas") document.getElementById("totalSavedGas").textContent = formattedCum;

  if (charts[key]) charts[key].destroy();

  const ctx = document.getElementById(canvasId).getContext("2d");
  charts[key] = new Chart(ctx, {
    type: "line",
    data: {
      labels: MONTHS,
      datasets: [
        {
          label: `실제 사용량 (${cfg.unit})`,
          data: isLoggedIn ? actuals.map((v) => (v === null || v === undefined || v === "" ? null : Number(v))) : Array(12).fill(null),
          borderColor: cfg.color,
          backgroundColor: cfg.color,
          borderWidth: 2,
          pointRadius: 3.5,
          tension: 0.2,
          spanGaps: false
        },
        {
          label: `우리나라 평균 기준 (${cfg.unit})`,
          data: isLoggedIn ? baseArr : Array(12).fill(null),
          borderColor: "#a1a1aa",
          borderDash: [5, 5],
          borderWidth: 1.5,
          pointRadius: 2,
          tension: 0.2
        }
      ]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: { legend: { position: "top", align: "end" } },
      scales: { x: { grid: { display: false } }, y: { beginAtZero: true, grid: { color: "#f1f1f3" } } }
    }
  });

  renderMonthlyTable(cfg, baseArr, actuals, monthlySaved, monthlyPoints, isLoggedIn, key);
  return { cumulativeSaved, carbonSaved };
}

function renderMonthlyTable(cfg, baseArr, actuals, monthlySaved, monthlyPoints, isLoggedIn, key) {
  const target = document.getElementById(`table-${key}`);
  const fmtCell = (val, highlight = false) => {
    if (!isLoggedIn || val === null || val === undefined || val === "") return `<td class="no-data">-</td>`;
    if (highlight) {
      const cls = val >= 0 ? "saved-plus" : "saved-minus";
      return `<td class="${cls}">${val > 0 ? "+" : ""}${val}</td>`;
    }
    return `<td>${val}</td>`;
  };
  const fmtPointCell = (pt) => {
    if (!isLoggedIn || pt === null || pt === undefined) return `<td class="no-data">-</td>`;
    return pt > 0 ? `<td class="saved-plus">+${pt.toLocaleString()} P</td>` : `<td>0 P</td>`;
  };

  target.innerHTML = `
    <table class="stats-table">
      <thead><tr><th>구분 (${cfg.unit})</th>${MONTHS.map((m) => `<th>${m}</th>`).join("")}</tr></thead>
      <tbody>
        <tr><th>기준 사용량(전국 평균)</th>${isLoggedIn ? baseArr.map((b) => `<td>${b}</td>`).join("") : Array(12).fill(`<td class="no-data">-</td>`).join("")}</tr>
        <tr><th>실제 사용량</th>${actuals.map((a) => fmtCell(a)).join("")}</tr>
        <tr><th>월별 절감량</th>${monthlySaved.map((s) => fmtCell(s, true)).join("")}</tr>
        <tr><th>적립 포인트 (1%당 100P)</th>${monthlyPoints.map((p) => fmtPointCell(p)).join("")}</tr>
      </tbody>
    </table>
  `;
}

document.querySelectorAll(".capsule-tab").forEach((tab) => {
  tab.addEventListener("click", () => {
    document.querySelectorAll(".capsule-tab").forEach((t) => t.classList.remove("active"));
    tab.classList.add("active");
    const filter = tab.dataset.filter;
    document.querySelectorAll(".energy-block").forEach((block) => {
      block.classList.toggle("hidden", filter !== "all" && block.dataset.energy !== filter);
    });
  });
});

const selectEl = document.getElementById("yearSelect");
const reloadBtn = document.getElementById("reloadBtn");
const initialYear = Number(selectEl.dataset.initialYear) || 2026;
selectEl.value = String(initialYear);

reloadBtn.addEventListener("click", () => loadStats(Number(selectEl.value)));
selectEl.addEventListener("change", () => loadStats(Number(selectEl.value)));
loadStats(initialYear);