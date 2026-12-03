const ENERGY_STANDARDS = {
  electric: {
    code: "ELECTRIC",
    label: "전기 (kWh)",
    unit: "kWh",
    color: "#18181b",
    emissionFactor: 0.4781,
    baselineByMonth: {
      1: 255, 2: 235, 3: 225, 4: 215, 5: 220, 6: 245,
      7: 295, 8: 310, 9: 240, 10: 215, 11: 230, 12: 255
    }
  },
  water: {
    code: "WATER",
    label: "수도 (㎥)",
    unit: "㎥",
    color: "#2563eb",
    emissionFactor: 0.237,
    baselineByMonth: {
      1: 15, 2: 15, 3: 15, 4: 15, 5: 15, 6: 15,
      7: 16, 8: 16, 9: 15, 10: 15, 11: 15, 12: 15
    }
  },
  gas: {
    code: "GAS",
    label: "도시가스 (㎥)",
    unit: "㎥",
    color: "#d97706",
    emissionFactor: 2.176,
    baselineByMonth: {
      1: 65, 2: 58, 3: 45, 4: 28, 5: 16, 6: 11,
      7: 9, 8: 9, 9: 12, 10: 24, 11: 42, 12: 58
    }
  }
};

function normalizeEnergyKey(typeOrKey) {
  const k = String(typeOrKey || "electric").toLowerCase();
  if (k === "water") return "water";
  if (k === "gas") return "gas";
  return "electric";
}

function parseYearMonthParts(ymStr, fallbackYm) {
  const match = String(ymStr || "").trim().match(/(\d{4})\D+(\d{1,2})/);
  if (match) {
    const month = parseInt(match[2], 10);
    return {
      year: match[1],
      month: month >= 1 && month <= 12 ? month : 12
    };
  }
  const fbMatch = String(fallbackYm || "2026-12").match(/(\d{4})\D+(\d{1,2})/);
  return {
    year: fbMatch ? fbMatch[1] : "2026",
    month: fbMatch ? parseInt(fbMatch[2], 10) : 12
  };
}

function getMonthBaseline(typeOrKey, ymStr, fallbackYm) {
  const key = normalizeEnergyKey(typeOrKey);
  const { month } = parseYearMonthParts(ymStr, fallbackYm);
  return ENERGY_STANDARDS[key].baselineByMonth[month];
}

function calcReductionAndPoints(baseline, actualUsage) {
  if (!baseline || baseline <= 0 || typeof actualUsage !== "number" || isNaN(actualUsage)) {
    return { rate: 0, points: 0 };
  }
  const rawRate = ((baseline - actualUsage) / baseline) * 100;
  const rate = Math.round(rawRate * 10) / 10;
  const points = rawRate > 0 ? Math.floor(rawRate) * 100 : 0;
  return { rate, points };
}