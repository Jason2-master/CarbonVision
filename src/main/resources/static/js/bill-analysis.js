const INITIAL_KEY = "electric";
const ALLOWED_TYPES = ["image/jpeg", "image/png", "image/webp"];

function getCurrentYm() {
  const now = new Date();
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, "0")}`;
}

const CURRENT_YM = getCurrentYm();

const billImageInput = document.getElementById("billImageInput");
const uploadTriggerBtn = document.getElementById("uploadTriggerBtn");
const uploadDropZone = document.getElementById("uploadDropZone");
const billPreviewImg = document.getElementById("billPreviewImg");
const billPreviewList = document.getElementById("billPreviewList");
const uploadCountText = document.getElementById("uploadCountText");
const energyTypeDisplay = document.getElementById("energyTypeDisplay");
const energyTypeHidden = document.getElementById("energyType");
const billingMonthInput = document.getElementById("billingMonth");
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
const requestAdminReviewBtn = document.getElementById("requestAdminReviewBtn");
const resetBtn = document.getElementById("resetBtn");

let isAiAnalyzed = false;
let currentExtractedUsage = null;
let currentBillMonth = CURRENT_YM;
let savedRecords = [];
let selectedFiles = [];
let analyzedBatch = [];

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

function mapEnergyTypeNo(rawVal) {
  const normalized = String(rawVal || "").trim().toLowerCase();
  if (normalized === "2" || normalized.includes("water") || normalized.includes("수도")) return 2;
  if (normalized === "3" || normalized.includes("gas") || normalized.includes("가스")) return 3;
  return 1;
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

  if (analyzedBatch.length > 1) {
    const totalBatchPoints = analyzedBatch.reduce((sum, item) => sum + (Number(item.points) || 0), 0);
    const avgRate =
      analyzedBatch.reduce((sum, item) => sum + (Number(item.rate) || 0), 0) / analyzedBatch.length;
    reductionRateText.textContent = `총 ${analyzedBatch.length}건 평균 절감률 ${avgRate.toFixed(1)}% (1% 감축당 100 P)`;
    expectedPointText.textContent = `${totalBatchPoints.toLocaleString()} P`;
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

function buildRecordFromItem(item, isDraft) {
  const key = resolveEnergyKeyFromApi(item.energyType);
  const std = ENERGY_STANDARDS[key];
  const ym = item.billingMonth || billingMonthInput.value || currentBillMonth;
  const parsedUsage = Number(item.usageAmount);
  const baselineUsage = getMonthBaseline(key, ym, CURRENT_YM);
  const { rate, points } = calcReductionAndPoints(baselineUsage, parsedUsage);

  return {
    isDraft,
    energyKey: key,
    energyTypeNo: { electric: 1, water: 2, gas: 3 }[key] || 1,
    billingMonth: ym,
    energyLabel: std.label,
    baselineUsage,
    currentUsage: parsedUsage,
    unit: std.unit,
    rate,
    points
  };
}

function updateUploadCountText() {
  if (!uploadCountText) return;
  uploadCountText.textContent = `선택된 사진: ${selectedFiles.length}장`;
}

function renderPreviews() {
  updateUploadCountText();

  if (!uploadDropZone || !billPreviewImg || !billPreviewList) return;

  billPreviewList.innerHTML = "";
  billPreviewImg.removeAttribute("src");
  uploadDropZone.classList.remove("has-preview", "multi-preview");

  if (selectedFiles.length === 0) {
    return;
  }

  uploadDropZone.classList.add("has-preview");

  if (selectedFiles.length === 1) {
    const reader = new FileReader();
    reader.onload = (ev) => {
      billPreviewImg.src = ev.target.result;
    };
    reader.readAsDataURL(selectedFiles[0]);
    return;
  }

  uploadDropZone.classList.add("multi-preview");
  selectedFiles.forEach((file) => {
    const item = document.createElement("div");
    item.className = "preview-thumb-item";

    const img = document.createElement("img");
    img.alt = file.name;

    const reader = new FileReader();
    reader.onload = (ev) => {
      img.src = ev.target.result;
    };
    reader.readAsDataURL(file);

    const nameEl = document.createElement("div");
    nameEl.className = "preview-thumb-name";
    nameEl.title = file.name;
    nameEl.textContent = file.name;

    item.appendChild(img);
    item.appendChild(nameEl);
    billPreviewList.appendChild(item);
  });
}

function addFiles(fileList) {
  if (!fileList || fileList.length === 0) return;

  const incoming = Array.from(fileList);
  const validFiles = incoming.filter(
    (file) => ALLOWED_TYPES.includes(file.type) || file.type.startsWith("image/")
  );

  if (validFiles.length !== incoming.length) {
    alert("이미지 파일만 첨부할 수 있습니다.");
  }

  if (validFiles.length > 0) {
    selectedFiles = selectedFiles.concat(validFiles);
    renderPreviews();
    if (!isAiAnalyzed && aiStatusLabel) {
      aiStatusLabel.textContent = `사진 ${selectedFiles.length}장 선택됨 · AI 분석 대기 중`;
    }
  }
}

function resetToInitialDisplay() {
  isAiAnalyzed = false;
  currentExtractedUsage = null;
  currentBillMonth = CURRENT_YM;
  analyzedBatch = [];
  setEnergyKey(INITIAL_KEY);
  billingMonthInput.value = CURRENT_YM;
  aiStatusLabel.textContent = "AI 분석 대기 중 (현재 날짜 기준)";
  savedRecords = savedRecords.filter((r) => !r.isDraft);
  updateUploadCountText();
  syncBaselineDisplay();
  syncCurrentUsageDisplay();
  updatePointPreview();
  renderHistoryTable();
}

if (uploadTriggerBtn && billImageInput) {
  uploadTriggerBtn.addEventListener("click", () => billImageInput.click());
}

if (billImageInput) {
  billImageInput.addEventListener("change", (e) => {
    addFiles(e.target.files);
    billImageInput.value = "";
  });
}

if (uploadDropZone) {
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
    addFiles(e.dataTransfer.files);
  });
}

function resolveEnergyKeyFromApi(rawType) {
  if (!rawType) return INITIAL_KEY;
  const normalized = String(rawType).trim().toLowerCase();
  if (normalized.includes("전기") || normalized.includes("elec")) return "electric";
  if (normalized.includes("수도") || normalized.includes("water")) return "water";
  if (normalized.includes("가스") || normalized.includes("gas")) return "gas";
  return normalizeEnergyKey(rawType);
}

function normalizeAnalysisList(rawResult) {
  if (!rawResult) return [];
  if (Array.isArray(rawResult)) return rawResult;
  if (Array.isArray(rawResult.results)) return rawResult.results;
  if (Array.isArray(rawResult.items)) return rawResult.items;
  return [rawResult];
}

function applyAiResults(rawResult) {
  const items = normalizeAnalysisList(rawResult);
  if (!items.length) {
    throw new Error("고지서 분석 결과를 받지 못했습니다.");
  }

  const parsedRecords = items.map((item) => {
    const parsedUsage = Number(item.usageAmount);
    if (isNaN(parsedUsage)) {
      throw new Error("고지서에서 사용량 숫자를 인식하지 못했습니다.");
    }
    return buildRecordFromItem(item, true);
  });

  analyzedBatch = parsedRecords.map((r) => ({ ...r, isDraft: false }));

  const first = parsedRecords[0];
  isAiAnalyzed = true;
  setEnergyKey(first.energyKey);
  currentBillMonth = first.billingMonth;
  billingMonthInput.value = first.billingMonth;
  currentExtractedUsage = first.currentUsage;

  aiStatusLabel.textContent = `AI 분석 완료 (${parsedRecords.length}건)`;
  syncBaselineDisplay();
  syncCurrentUsageDisplay();
  updatePointPreview();

  savedRecords = savedRecords.filter((r) => !r.isDraft);
  savedRecords = [...parsedRecords.slice().reverse(), ...savedRecords];
  renderHistoryTable();
}

async function requestAiBillAnalysis(files) {
  if (!files || files.length === 0) {
    alert("먼저 고지서 이미지를 업로드해 주세요.");
    return null;
  }

  const formData = new FormData();
  files.forEach((file) => {
    formData.append("files", file);
    formData.append("file", file);
  });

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

if (analyzeBtn) {
  analyzeBtn.addEventListener("click", async () => {
    try {
      analyzeBtn.disabled = true;
      aiStatusLabel.textContent = `고지서 ${selectedFiles.length}장 AI 분석 중...`;
      const data = await requestAiBillAnalysis(selectedFiles);
      if (!data) {
        aiStatusLabel.textContent = "AI 분석 대기 중 (현재 날짜 기준)";
        return;
      }
      applyAiResults(data);
    } catch (err) {
      aiStatusLabel.textContent = "AI 분석 실패";
      alert(err.message || "AI 분석 중 오류가 발생했습니다.");
    } finally {
      analyzeBtn.disabled = false;
    }
  });
}

if (saveBillBtn) {
  saveBillBtn.addEventListener("click", async () => {
    const targets = analyzedBatch.length
      ? analyzedBatch
      : (isAiAnalyzed && typeof currentExtractedUsage === "number" && !isNaN(currentExtractedUsage)
          ? [buildRecordFromItem({
              energyType: energyTypeHidden.value,
              billingMonth: billingMonthInput.value || currentBillMonth,
              usageAmount: currentExtractedUsage
            }, false)]
          : []);

    if (!targets.length) {
      alert("먼저 고지서 이미지를 선택하고 AI 분석을 실행해 주세요.");
      return;
    }

    try {
      saveBillBtn.disabled = true;

      for (const record of targets) {
        const payload = {
          energyTypeNo: record.energyTypeNo || 1,
          usageYm: record.billingMonth,
          usageAmount: record.currentUsage,
          points: record.points
        };

        const res = await fetch("/api/bill-analysis/save", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(payload)
        });

        if (!res.ok) {
          const errMsg = await res.text();
          throw new Error(errMsg || "DB 저장 요청 실패");
        }
      }

      savedRecords = savedRecords.filter((r) => !r.isDraft);
      savedRecords = [...targets.slice().reverse(), ...savedRecords];
      analyzedBatch = [];
      renderHistoryTable();
      alert(`고지서 분석 내역 ${targets.length}건이 등록되었습니다.`);
    } catch (err) {
      alert(err.message || "DB 저장 중 오류가 발생했습니다.");
    } finally {
      saveBillBtn.disabled = false;
    }
  });
}

if (requestAdminReviewBtn) {
  requestAdminReviewBtn.addEventListener("click", async () => {
    if (!selectedFiles || selectedFiles.length === 0) {
      alert("관리자 검토를 요청할 고지서 이미지를 먼저 선택해 주세요.");
      return;
    }

    const formData = new FormData();
    selectedFiles.forEach((file) => {
      formData.append("files", file);
    });
    formData.append("energyTypeNo", String(mapEnergyTypeNo(energyTypeHidden ? energyTypeHidden.value : "")));
    if (billingMonthInput && billingMonthInput.value) {
      formData.append("usageYm", billingMonthInput.value);
    }

    try {
      requestAdminReviewBtn.disabled = true;
      const response = await fetch("/api/bill-analysis/request-review", {
        method: "POST",
        body: formData
      });
      const msg = await response.text();
      if (!response.ok) {
        alert(msg || "관리자 검토 요청에 실패했습니다.");
        return;
      }
      alert("관리자 검토 요청이 접수되었습니다. 관리자 페이지에서 확인 후 처리됩니다.");
    } catch (err) {
      alert("관리자 검토 요청 중 오류가 발생했습니다: " + err.message);
    } finally {
      requestAdminReviewBtn.disabled = false;
    }
  });
}

if (resetBtn) {
  resetBtn.addEventListener("click", () => {
    selectedFiles = [];
    if (billImageInput) {
      billImageInput.value = "";
    }
    renderPreviews();
    resetToInitialDisplay();
  });
}

resetToInitialDisplay();