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
const reductionRateText = document.getElementById("reductionRateText");
const expectedPointText = document.getElementById("expectedPointText");
const aiStatusLabel = document.getElementById("aiStatusLabel");
const billHistoryBody = document.getElementById("billHistoryBody");
const historySummaryText = document.getElementById("historySummaryText");

let isAiAnalyzed = false;
let currentExtractedUsage = null;
let currentBillMonth = CURRENT_YM;
let savedRecords = [];

const aiExtractedByKey = {
  electric: { key: "electric", usage: 200 },
  water: { key: "water", usage: 12.4 },
  gas: { key: "gas", usage: 35.0 }
};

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

function applyAiResult(result) {
  isAiAnalyzed = true;
  setEnergyKey(result.key);
  currentBillMonth = result.billingMonth || quickBillingMonth.value || CURRENT_YM;
  billingMonthInput.value = currentBillMonth;
  quickBillingMonth.value = currentBillMonth;
  currentExtractedUsage = result.usage;

  aiStatusLabel.textContent = "AI 분석 완료";
  syncBaselineDisplay();
  updatePointPreview();

  savedRecords = savedRecords.filter((r) => !r.isDraft);
  savedRecords.unshift(buildRecord(true));
  renderHistoryTable();
}

document.getElementById("analyzeBtn").addEventListener("click", () => {
  applyAiResult({
    ...aiExtractedByKey[INITIAL_KEY],
    billingMonth: quickBillingMonth.value || CURRENT_YM
  });
});

document.getElementById("saveBillBtn").addEventListener("click", () => {
  if (!isAiAnalyzed || typeof currentExtractedUsage !== "number" || isNaN(currentExtractedUsage)) {
    alert("먼저 고지서 이미지를 선택하고 AI 분석을 실행해 주세요.");
    return;
  }
  savedRecords = savedRecords.filter((r) => !r.isDraft);
  savedRecords.unshift(buildRecord(false));
  renderHistoryTable();
  alert("고지서 분석 결과가 내역에 저장되었습니다.");
});

document.getElementById("resetBtn").addEventListener("click", () => {
  billImageInput.value = "";
  billPreviewImg.src = "";
  uploadDropZone.classList.remove("has-preview");
  resetToInitialDisplay();
});

resetToInitialDisplay();