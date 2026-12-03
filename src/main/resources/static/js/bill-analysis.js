const INITIAL_KEY = "electric";

function getCurrentYm() {
  const now = new Date();
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, "0")}`;
}

const CURRENT_YM = getCurrentYm();

const billImageInput = document.getElementById("billImageInput");
const uploadTriggerBtn = document.getElementById("uploadTriggerBtn");
const uploadDropZone = document.getElementById("uploadDropZone");
const billPreviewImg = document.getElementById("billPreviewImg");
const energyTypeDisplay = document.getElementById("energyTypeDisplay");
const energyTypeHidden = document.getElementById("energyType");
const billingMonthInput = document.getElementById("billingMonth");
const quickBillingMonth = document.getElementById("quickBillingMonth");
const topQueryBtn = document.getElementById("topQueryBtn");
const baselineMonthLabel = document.getElementById("baselineMonthLabel");
const baselineUsageValue = document.getElementById("baselineUsageValue");
const currentUsageLabel = document.getElementById("currentUsageLabel");
const currentUsageValue = document.getElementById("currentUsageValue");
const reductionRateText = document.getElementById("reductionRateText");
const expectedPointText = document.getElementById("expectedPointText");
const aiStatusLabel = document.getElementById("aiStatusLabel");
const billHistoryBody = document.getElementById("billHistoryBody");
const historySummaryText = document.getElementById("historySummaryText");
const analyzeBtn = document.getElementById("analyzeBtn");
const saveBillBtn = document.getElementById("saveBillBtn");
const resetBtn = document.getElementById("resetBtn");

let isAiAnalyzed = false;
let currentExtractedUsage = null;
let currentBillMonth = CURRENT_YM;
let savedRecords = [];

function getActiveKey() {
  return normalizeEnergyKey(energyTypeHidden.value || INITIAL_KEY);
}

function getActiveYm() {
  return isAiAnalyzed ? (billingMonthInput.value || currentBillMonth) : CURRENT_YM;
}

function setEnergyKey(key) {
  const safeKey = normalizeEnergyKey(key);
  const std = ENERGY_STANDARDS[safeKey];
  energyTypeHidden.value = std.code;
  energyTypeDisplay.value = std.label;
}

function syncBaselineDisplay() {
  const key = getActiveKey();
  const std = ENERGY_STANDARDS[key];
  const ym = getActiveYm();
  const { year, month } = parseYearMonthParts(ym, CURRENT_YM);
  const base = getMonthBaseline(key, ym, CURRENT_YM);

  baselineMonthLabel.textContent = `선택 월 기준 사용량 (${year}년 ${month}월)`;
  baselineUsageValue.textContent = `${base} ${std.unit}`;
}

function syncCurrentUsageDisplay() {
  if (!currentUsageLabel || !currentUsageValue) return;

  const key = getActiveKey();
  const std = ENERGY_STANDARDS[key];
  const ym = getActiveYm();
  const { year, month } = parseYearMonthParts(ym, CURRENT_YM);

  if (!isAiAnalyzed || typeof currentExtractedUsage !== "number" || isNaN(currentExtractedUsage)) {
    currentUsageLabel.textContent = "이번 달 사용량 (AI 분석 결과)";
    currentUsageValue.textContent = "-";
    return;
  }

  currentUsageLabel.textContent = `이번 달 사용량 (${year}년 ${month}월)`;
  currentUsageValue.textContent = `${currentExtractedUsage.toLocaleString()} ${std.unit}`;
}

function updatePointPreview() {
  if (!isAiAnalyzed || typeof currentExtractedUsage !== "number" || isNaN(currentExtractedUsage)) {
    reductionRateText.textContent = "기준 대비 절감률 0.0% (1% 감축당 100 P)";
    expectedPointText.textContent = "0 P";
    return;
  }
  const base = getMonthBaseline(getActiveKey(), getActiveYm(), CURRENT_YM);
  const { rate, points } = calcReductionAndPoints(base, currentExtractedUsage);
  reductionRateText.textContent = `기준 대비 절감률 ${rate.toFixed(1)}% (1% 감축당 100 P)`;
  expectedPointText.textContent = `${points.toLocaleString()} P`;
}

function renderHistoryTable() {
  if (!savedRecords.length) {
    billHistoryBody.innerHTML = `
      <tr><td colspan="6" style="color: #888888; padding: 36px 0;">
        등록된 고지서 분석 내역이 없습니다. 고지서를 업로드하면 내역이 표시됩니다.
      </td></tr>
    `;
    historySummaryText.textContent = "누적 적립 포인트 0 P";
    return;
  }

  const totalPoints = savedRecords.reduce((sum, r) => sum + r.points, 0);
  billHistoryBody.innerHTML = savedRecords.map((row) => `
    <tr>
      <td>${row.billingMonth}</td>
      <td>${row.energyLabel}</td>
      <td>${row.baselineUsage} ${row.unit}</td>
      <td>${row.currentUsage} ${row.unit}</td>
      <td>${row.rate.toFixed(1)}%</td>
      <td>${row.points.toLocaleString()} P</td>
    </tr>
  `).join("");
  historySummaryText.textContent = `누적 적립 포인트 ${totalPoints.toLocaleString()} P`;
}

function buildRecord(isDraft) {
  const key = getActiveKey();
  const std = ENERGY_STANDARDS[key];
  const ym = billingMonthInput.value || currentBillMonth;
  const baselineUsage = getMonthBaseline(key, ym, CURRENT_YM);
  const { rate, points } = calcReductionAndPoints(baselineUsage, currentExtractedUsage);
  return {
    isDraft,
    billingMonth: ym,
    energyLabel: std.label,
    baselineUsage,
    currentUsage: currentExtractedUsage,
    unit: std.unit,
    rate,
    points
  };
}

function resetToInitialDisplay() {
  isAiAnalyzed = false;
  currentExtractedUsage = null;
  currentBillMonth = CURRENT_YM;
  setEnergyKey(INITIAL_KEY);
  billingMonthInput.value = CURRENT_YM;
  quickBillingMonth.value = CURRENT_YM;
  aiStatusLabel.textContent = "AI 분석 대기 중 (현재 날짜 기준)";
  savedRecords = savedRecords.filter((r) => !r.isDraft);
  syncBaselineDisplay();
  syncCurrentUsageDisplay();
  updatePointPreview();
  renderHistoryTable();
}

function syncQueriedMonth() {
  if (isAiAnalyzed && quickBillingMonth.value) {
    currentBillMonth = quickBillingMonth.value;
    billingMonthInput.value = currentBillMonth;
    updatePointPreview();
  }
  syncBaselineDisplay();
  syncCurrentUsageDisplay();
}

topQueryBtn.addEventListener("click", syncQueriedMonth);
quickBillingMonth.addEventListener("change", syncQueriedMonth);
uploadTriggerBtn.addEventListener("click", () => billImageInput.click());

function showPreview(file) {
  if (!file || !file.type.startsWith("image/")) return;
  const reader = new FileReader();
  reader.onload = (ev) => {
    billPreviewImg.src = ev.target.result;
    uploadDropZone.classList.add("has-preview");
  };
  reader.readAsDataURL(file);
}

billImageInput.addEventListener("change", (e) => showPreview(e.target.files[0]));
uploadDropZone.addEventListener("dragover", (e) => {
  e.preventDefault();
  uploadDropZone.style.borderColor = "#222222";
});
uploadDropZone.addEventListener("dragleave", () => {
  uploadDropZone.style.borderColor = "#d4d7dd";
});
uploadDropZone.addEventListener("drop", (e) => {
  e.preventDefault();
  uploadDropZone.style.borderColor = "#d4d7dd";
  if (e.dataTransfer.files[0]) {
    billImageInput.files = e.dataTransfer.files;
    showPreview(e.dataTransfer.files[0]);
  }
});

function resolveEnergyKeyFromApi(rawType) {
  if (!rawType) return INITIAL_KEY;
  const normalized = String(rawType).trim().toLowerCase();
  if (normalized.includes("전기") || normalized.includes("elec")) return "electric";
  if (normalized.includes("수도") || normalized.includes("water")) return "water";
  if (normalized.includes("가스") || normalized.includes("gas")) return "gas";
  return normalizeEnergyKey(rawType);
}

function applyAiResult(result) {
  const parsedUsage = Number(result.usageAmount);
  if (isNaN(parsedUsage)) {
    throw new Error("고지서에서 사용량 숫자를 인식하지 못했습니다.");
  }

  isAiAnalyzed = true;
  setEnergyKey(resolveEnergyKeyFromApi(result.energyType));
  currentBillMonth = result.billingMonth || quickBillingMonth.value || billingMonthInput.value || CURRENT_YM;
  billingMonthInput.value = currentBillMonth;
  quickBillingMonth.value = currentBillMonth;
  currentExtractedUsage = parsedUsage;

  aiStatusLabel.textContent = "AI 분석 완료";
  syncBaselineDisplay();
  syncCurrentUsageDisplay();
  updatePointPreview();

  savedRecords = savedRecords.filter((r) => !r.isDraft);
  savedRecords.unshift(buildRecord(true));
  renderHistoryTable();
}

async function requestAiBillAnalysis(file) {
  if (!file) {
    alert("먼저 고지서 이미지를 업로드해 주세요.");
    return null;
  }

  const formData = new FormData();
  formData.append("file", file);

  const response = await fetch("/api/bill-analysis/analyze", {
    method: "POST",
    body: formData
  });

  if (!response.ok) {
    const errText = await response.text();
    throw new Error(errText || "AI 분석 요청 실패");
  }

  return await response.json();
}

analyzeBtn.addEventListener("click", async () => {
  const file = billImageInput && billImageInput.files ? billImageInput.files[0] : null;
  try {
    analyzeBtn.disabled = true;
    aiStatusLabel.textContent = "AI 분석 중...";
    const data = await requestAiBillAnalysis(file);
    if (!data) {
      aiStatusLabel.textContent = "AI 분석 대기 중 (현재 날짜 기준)";
      return;
    }
    applyAiResult(data);
  } catch (err) {
    aiStatusLabel.textContent = "AI 분석 실패";
    alert(err.message || "AI 분석 중 오류가 발생했습니다.");
  } finally {
    analyzeBtn.disabled = false;
  }
});

saveBillBtn.addEventListener("click", async () => {
  if (!isAiAnalyzed || typeof currentExtractedUsage !== "number" || isNaN(currentExtractedUsage)) {
    alert("먼저 고지서 이미지를 선택하고 AI 분석을 실행해 주세요.");
    return;
  }

  const key = getActiveKey();
  const energyTypeNoMap = { electric: 1, water: 2, gas: 3 };
  const record = buildRecord(false);

  const payload = {
    energyTypeNo: energyTypeNoMap[key] || 1,
    usageYm: record.billingMonth,
    usageAmount: record.currentUsage,
    points: record.points
  };

  try {
    saveBillBtn.disabled = true;
    const res = await fetch("/api/bill-analysis/save", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });

    if (!res.ok) {
      const errMsg = await res.text();
      throw new Error(errMsg || "DB 저장 요청 실패");
    }

	savedRecords = savedRecords.filter((r) => !r.isDraft);
	savedRecords.unshift(record);
	renderHistoryTable();
	alert("고지서 분석 내역이 등록되었습니다.");
  } catch (err) {
    alert(err.message || "DB 저장 중 오류가 발생했습니다.");
  } finally {
    saveBillBtn.disabled = false;
  }
});

resetBtn.addEventListener("click", () => {
  billImageInput.value = "";
  billPreviewImg.src = "";
  uploadDropZone.classList.remove("has-preview");
  resetToInitialDisplay();
});

resetToInitialDisplay();