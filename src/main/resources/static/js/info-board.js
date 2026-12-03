const PAGE_SIZE = 5;
const cfg = window.INFO_BOARD_CONFIG || {};
const isAdmin = Boolean(cfg.isAdmin);

if (cfg.flashMsg) {
  alert(cfg.flashMsg);
}

const categoryLabelMap = {
  POLICY: "정책 및 제도",
  GUIDE: "에너지 절약 가이드",
  "정책 및 제도": "정책 및 제도",
  "에너지 절약 가이드": "에너지 절약 가이드"
};

const boardData = (cfg.rawList || []).map((row) => ({
  resourceNo: row.resourceNo,
  tab: categoryLabelMap[row.category] || "정책 및 제도",
  title: row.title,
  content: row.content,
  regDate: row.regDate ? String(row.regDate).substring(0, 10) : "",
  viewCount: row.viewCount ?? 0,
  hasFile: Boolean(row.hasFile || row.fileName),
  detailUrl: `/info-board/detail?resourceNo=${row.resourceNo}`
}));

let currentTab = "전체보기";
let currentSort = "date-desc";
let searchKeyword = "";
let currentPage = 1;

const tableBody = document.getElementById("boardTableBody");
const totalCountEl = document.getElementById("totalCount");
const pageInfoEl = document.getElementById("pageInfo");
const paginationEl = document.getElementById("pagination");
const breadcrumbTitleEl = document.getElementById("breadcrumbTitle");
const topFloatBtn = document.getElementById("topFloatBtn");

const attachIconSvg = `
  <span class="file-icon" aria-label="첨부파일 있음">
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
      <path d="M21.44 11.05l-9.19 9.19a6 6 0 0 1-8.49-8.49l9.19-9.19a4 4 0 0 1 5.66 5.66l-9.2 9.19a2 2 0 0 1-2.83-2.83l8.49-8.48"></path>
    </svg>
  </span>
`;

function getFilteredAndSorted() {
  const kw = searchKeyword.trim().toLowerCase();
  const filtered = boardData.filter((item) => {
    const matchTab = currentTab === "전체보기" || item.tab === currentTab;
    const matchSearch = !kw || (item.title || "").toLowerCase().includes(kw) || (item.content || "").toLowerCase().includes(kw);
    return matchTab && matchSearch;
  });

  return filtered.sort((a, b) => {
    if (currentSort === "date-asc") return a.regDate.localeCompare(b.regDate);
    if (currentSort === "view-desc") return b.viewCount - a.viewCount;
    if (currentSort === "view-asc") return a.viewCount - b.viewCount;
    return b.regDate.localeCompare(a.regDate);
  });
}

function renderBoard() {
  const list = getFilteredAndSorted();
  const totalPages = Math.max(1, Math.ceil(list.length / PAGE_SIZE));
  if (currentPage > totalPages) currentPage = totalPages;

  const startIdx = (currentPage - 1) * PAGE_SIZE;
  const pagedItems = list.slice(startIdx, startIdx + PAGE_SIZE);

  totalCountEl.textContent = list.length;
  pageInfoEl.textContent = `${currentPage} / ${totalPages} 페이지`;

  if (pagedItems.length === 0) {
    tableBody.innerHTML = `<tr class="empty-row"><td colspan="${isAdmin ? 6 : 5}">조회된 게시물이 없습니다.</td></tr>`;
    paginationEl.innerHTML = "";
    return;
  }

  tableBody.innerHTML = pagedItems.map((item) => `
    <tr>
      <td class="col-title"><a href="${item.detailUrl}" class="post-link">${item.title}</a></td>
      <td class="col-file">${item.hasFile ? attachIconSvg : `<span>-</span>`}</td>
      <td class="col-date">${item.regDate}</td>
      <td class="col-view">${item.viewCount}</td>
      <td class="col-no">${item.resourceNo}</td>
      ${isAdmin ? `
        <td class="col-manage">
          <div class="manage-actions">
            <button type="button" class="btn-outline" onclick="editPost(${item.resourceNo})">수정</button>
            <button type="button" class="btn-outline" onclick="deletePost(${item.resourceNo})">삭제</button>
          </div>
        </td>
      ` : ""}
    </tr>
  `).join("");

  paginationEl.innerHTML = Array.from({ length: totalPages }, (_, i) => i + 1)
    .map((p) => `<button type="button" class="page-btn ${p === currentPage ? "active" : ""}" onclick="goPage(${p})">${p}</button>`)
    .join("");
}

function goPage(page) {
  currentPage = page;
  renderBoard();
}

function editPost(resourceNo) {
  if (isAdmin) location.href = `/info-board/edit?resourceNo=${resourceNo}`;
}

function deletePost(resourceNo) {
  if (!isAdmin || !confirm("진짜 삭제하시겠습니까?")) return;
  const form = document.createElement("form");
  form.method = "post";
  form.action = "/info-board/delete";
  const input = document.createElement("input");
  input.type = "hidden";
  input.name = "resourceNo";
  input.value = resourceNo;
  form.appendChild(input);
  document.body.appendChild(form);
  form.submit();
}

document.querySelectorAll(".floating-tab-btn").forEach((btn) => {
  btn.addEventListener("click", () => {
    document.querySelectorAll(".floating-tab-btn").forEach((b) => b.classList.remove("active"));
    btn.classList.add("active");
    currentTab = btn.dataset.tab;
    currentPage = 1;
    breadcrumbTitleEl.textContent = currentTab;
    renderBoard();
  });
});

document.querySelectorAll(".sort-btn").forEach((btn) => {
  btn.addEventListener("click", () => {
    document.querySelectorAll(".sort-btn").forEach((b) => b.classList.remove("active"));
    btn.classList.add("active");
    currentSort = btn.dataset.sort;
    renderBoard();
  });
});

document.getElementById("searchForm").addEventListener("submit", (e) => {
  e.preventDefault();
  searchKeyword = document.getElementById("searchKeyword").value;
  currentPage = 1;
  renderBoard();
});

window.addEventListener("scroll", () => {
  topFloatBtn.classList.toggle("visible", window.scrollY > 300);
});

renderBoard();