const STORAGE_KEY = "begoho-2023-salary-amendment-v2";

const defaultCase = {
  arrivalDate: "",
  lastUsDate: "2023-12-31",
  daysOutsideAfterArrival: "0",
  days2022: "0",
  days2021: "0",
  originalReturnType: "Unsure",
  residencyStartDate: "",
  postResidencySalaryPaidDate: "",
  salaryPaidOnAfterResidency: "",
  postResidencyNetSalaryCredit: "",
  postResidencySalaryTds: "",
  salaryExchangeRate: "",
  salaryUsdAmount: "",
  originalAgi: "",
  salaryDocsReady: "Need to collect",
  sptCalculated: false,
  salaryCalculated: false
};

let caseData = loadCase();

function clone(value) {
  return JSON.parse(JSON.stringify(value));
}

function loadCase() {
  const saved = localStorage.getItem(STORAGE_KEY)
    || localStorage.getItem("begoho-2023-salary-amendment-v1")
    || localStorage.getItem("begoho-2023-us-amendment-builder-v5")
    || localStorage.getItem("begoho-2023-single-us-amendment-v4");
  if (!saved) return clone(defaultCase);
  try {
    return { ...clone(defaultCase), ...JSON.parse(saved) };
  } catch {
    return clone(defaultCase);
  }
}

function saveCase() {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(caseData, null, 2));
  render();
}

function formToObject(form) {
  return Object.fromEntries(new FormData(form).entries());
}

function syncCaseFromForm() {
  caseData = { ...caseData, ...formToObject(document.querySelector("#review-form")) };
}

function fillForm(form, values) {
  Object.entries(values).forEach(([key, value]) => {
    if (form.elements[key]) form.elements[key].value = value;
  });
}

function getResidencyStartDate() {
  return caseData.residencyStartDate || caseData.arrivalDate || "";
}

function autoPopulateResidencyStartDate() {
  if (!caseData.residencyStartDate && caseData.arrivalDate) {
    caseData.residencyStartDate = caseData.arrivalDate;
  }
}

function endOfMonth(dateValue) {
  const date = new Date(`${dateValue}T00:00:00`);
  if (Number.isNaN(date.getTime())) return "";
  return new Date(date.getFullYear(), date.getMonth() + 1, 0).toISOString().slice(0, 10);
}

function autoPopulateSalaryPaidDate() {
  if (caseData.postResidencySalaryPaidDate) return;
  const residencyStart = getResidencyStartDate();
  if (!residencyStart) return;
  caseData.postResidencySalaryPaidDate = endOfMonth(residencyStart);
}

function daysInclusive(startDate, endDate) {
  if (!startDate || !endDate) return 0;
  const start = new Date(`${startDate}T00:00:00`);
  const end = new Date(`${endDate}T00:00:00`);
  if (Number.isNaN(start.getTime()) || Number.isNaN(end.getTime()) || end < start) return 0;
  return Math.floor((end - start) / 86400000) + 1;
}

function clampNumber(value, min, max) {
  const parsed = Number(value || 0);
  if (Number.isNaN(parsed)) return min;
  return Math.max(min, Math.min(max, parsed));
}

function calculateSpt() {
  const gross2023Days = daysInclusive(caseData.arrivalDate, caseData.lastUsDate);
  const outsideDays = clampNumber(caseData.daysOutsideAfterArrival, 0, 365);
  const days2023 = Math.max(0, gross2023Days - outsideDays);
  const days2022 = clampNumber(caseData.days2022, 0, 365);
  const days2021 = clampNumber(caseData.days2021, 0, 365);
  const weightedTotal = days2023 + days2022 / 3 + days2021 / 6;
  return {
    days2023,
    days2022,
    days2021,
    weightedTotal,
    meets31DayRule: days2023 >= 31,
    meets183Rule: weightedTotal >= 183,
    meetsSpt: days2023 >= 31 && weightedTotal >= 183,
    hasDates: Boolean(caseData.arrivalDate && caseData.lastUsDate)
  };
}

function numberValue(value) {
  const parsed = Number(value || 0);
  return Number.isFinite(parsed) ? parsed : 0;
}

function money(value, currency = "USD") {
  const amount = numberValue(value);
  const locale = currency === "INR" ? "en-IN" : "en-US";
  return `${currency} ${amount.toLocaleString(locale, { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`;
}

function calculateSalaryUsd() {
  const enteredUsd = numberValue(caseData.salaryUsdAmount);
  if (enteredUsd > 0) return enteredUsd;
  const grossInr = numberValue(caseData.salaryPaidOnAfterResidency);
  const rate = numberValue(caseData.salaryExchangeRate);
  if (grossInr > 0 && rate > 0) return grossInr / rate;
  return 0;
}

function maybePopulateSalaryUsd() {
  if (caseData.salaryUsdAmount) return;
  const calculated = calculateSalaryUsd();
  if (calculated > 0) caseData.salaryUsdAmount = calculated.toFixed(2);
}

function amendedAgi() {
  const originalAgi = numberValue(caseData.originalAgi);
  const salaryUsd = calculateSalaryUsd();
  if (!originalAgi || !salaryUsd) return 0;
  return originalAgi + salaryUsd;
}

function isSalaryAfterResidency() {
  const residencyStart = getResidencyStartDate();
  if (!residencyStart || !caseData.postResidencySalaryPaidDate) return null;
  return caseData.postResidencySalaryPaidDate >= residencyStart;
}

function sptAdviceHtml() {
  const spt = calculateSpt();
  const residencyStart = getResidencyStartDate();
  if (!spt.hasDates) {
    return cardHtml("Need Dates", "Enter the first US arrival date and last 2023 US date, then calculate again.");
  }
  const result = spt.meetsSpt ? "Likely Met" : "Likely Not Met";
  const advice = spt.meetsSpt
    ? `You pass the basic SPT math from these inputs. For this salary-only MVP, use ${residencyStart || caseData.arrivalDate} as the residency start date unless an exception applies. The salary section will now focus only on Indian salary paid on or after that date.`
    : "Do not continue as a dual-status resident salary amendment from these inputs yet. Recheck arrival dates, exempt days, and prior-year US days.";
  const details = `${spt.days2023} US days in 2023. Weighted total: ${spt.weightedTotal.toFixed(1)}. Need at least 31 current-year days and 183 weighted days.`;
  return cardHtml(result, `${details} ${advice}`);
}

function salaryRuleText() {
  const spt = calculateSpt();
  const residencyStart = getResidencyStartDate();
  const afterResidency = isSalaryAfterResidency();
  if (!caseData.sptCalculated) return "First click Calculate SPT. This salary rule depends on your 2023 residency start date.";
  if (!spt.meetsSpt) return "SPT is not met from the dates entered. Do not treat this as a dual-status resident salary amendment until the residency result is fixed.";
  if (!residencyStart) return "Enter the residency start date. For a first-year SPT resident, this is usually your first US presence date in 2023.";
  if (afterResidency === false) return "The salary paid date is before the residency start date, so it usually does not belong in this simplified post-arrival salary amendment path.";
  if (afterResidency === true) return "This salary was received on/after the US residency start date, so this simplified path treats it as the missed foreign wage item to add to the amended 2023 return.";
  return "Enter the salary paid date so the app can confirm it was received on/after the US residency start date.";
}

function cardHtml(title, body) {
  return `<div class="result-block"><h3>${title}</h3><p>${body}</p></div>`;
}

function renderSptOutput() {
  const container = document.querySelector("#spt-output");
  if (!container) return;
  container.innerHTML = caseData.sptCalculated ? sptAdviceHtml() : "";
}

function renderSalaryOutput() {
  const container = document.querySelector("#salary-output");
  if (!container) return;
  if (!caseData.salaryCalculated) {
    container.innerHTML = "";
    return;
  }

  const salaryUsd = calculateSalaryUsd();
  const newAgi = amendedAgi();
  const originalAgi = numberValue(caseData.originalAgi);
  const form1040xRows = salaryUsd > 0 && originalAgi > 0
    ? `<div class="mini-table"><div>1040-X line 1 Column A</div><strong>${money(originalAgi)}</strong><div>Column B increase</div><strong>${money(salaryUsd)}</strong><div>Column C corrected AGI</div><strong>${money(newAgi)}</strong></div>`
    : `<p>To preview Form 1040-X line 1, enter the salary amount in USD and the original AGI from your filed 2023 return.</p>`;

  container.innerHTML = `
    ${cardHtml("What This Means", salaryRuleText())}
    <div class="result-block">
      <h3>Amended Return Preview</h3>
      <p>Assumption for this MVP: the only missed item is Indian salary received after coming to the US. This preview shows the AGI change only; final tax due/refund is the next calculation layer.</p>
      ${form1040xRows}
    </div>
    ${cardHtml("Where It Goes", "Add the USD salary as wage/earned income on the corrected 2023 return package. On Form 1040-X, this changes line 1 because adjusted gross income increases by the missed salary amount. If you claim Indian tax paid on that salary, Form 1116 generally feeds the foreign tax credit to Schedule 3, line 1.")}
    ${cardHtml("Proof To Keep", "Keep the March payslip, bank statement showing the salary credit, Form 16, Form 26AS/AIS, and the exchange-rate source. Do not attach all proof by default. Attach changed forms/schedules required for the amendment and keep backup proof ready if IRS asks.")}
    ${cardHtml("Draft 1040-X Explanation", "Added Indian salary received after the 2023 US residency start date. Recomputed adjusted gross income and related foreign tax credit, if applicable, using salary records and Indian tax documents.")}`;
}

function render() {
  fillForm(document.querySelector("#review-form"), caseData);
  renderSptOutput();
  renderSalaryOutput();
}

function calculateSptAction() {
  syncCaseFromForm();
  autoPopulateResidencyStartDate();
  autoPopulateSalaryPaidDate();
  caseData.sptCalculated = true;
  saveCase();
}

function calculateSalaryAction() {
  syncCaseFromForm();
  autoPopulateResidencyStartDate();
  autoPopulateSalaryPaidDate();
  maybePopulateSalaryUsd();
  caseData.sptCalculated = true;
  caseData.salaryCalculated = true;
  saveCase();
}

document.querySelector("#review-form").addEventListener("submit", (event) => {
  event.preventDefault();
  syncCaseFromForm();
  saveCase();
});

document.querySelector("#calculate-spt").addEventListener("click", calculateSptAction);
document.querySelector("#calculate-salary").addEventListener("click", calculateSalaryAction);

document.querySelector("#export-case").addEventListener("click", () => {
  syncCaseFromForm();
  const blob = new Blob([JSON.stringify(caseData, null, 2)], { type: "application/json" });
  const url = URL.createObjectURL(blob);
  const anchor = document.createElement("a");
  anchor.href = url;
  anchor.download = "begoho-2023-salary-amendment.json";
  anchor.click();
  URL.revokeObjectURL(url);
});

document.querySelector("#reset-case").addEventListener("click", () => {
  if (!confirm("Reset your local 2023 salary amendment data?")) return;
  caseData = clone(defaultCase);
  localStorage.removeItem(STORAGE_KEY);
  saveCase();
});

render();