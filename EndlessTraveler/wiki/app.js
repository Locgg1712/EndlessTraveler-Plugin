/* ==========================================================================
   EndlessTraveler Wiki — Interactive Client Engine (Offline & Online Safe)
   ========================================================================== */
(function () {
  "use strict";

  const DATA = window.ET_WIKI_DATA;
  if (!DATA) {
    document.getElementById("appContent").innerHTML =
      '<div class="callout danger"><h4>Không tải được data.js</h4><p>Hãy chắc chắn file <code>data.js</code> nằm cùng thư mục với <code>index.html</code>.</p></div>';
    return;
  }

  const SECTIONS = [
    { id: "overview", label: "Tổng Quan & Tân Thủ", icon: "📖", badge: "Start" },
    { id: "quests", label: "Cốt Truyện & Nhiệm Vụ", icon: "📜", badge: DATA.meta.counts.quests },
    { id: "origins", label: "9 Chủng Tộc (Origins)", icon: "🧬", badge: DATA.meta.counts.origins },
    { id: "elements", label: "Ngũ Hành MU & Luân Hồi", icon: "☯", badge: "5 Hệ" },
    { id: "bosses", label: "18 Boss & Rồng Ender", icon: "🐉", badge: DATA.meta.counts.bosses + "+1" },
    { id: "items", label: "Kho Vật Phẩm & Phép", icon: "🗡", badge: DATA.meta.counts.items },
    { id: "mechanics", label: "Chiến Đấu, Rèn, Nấu & Pet", icon: "⚒", badge: "RPG" },
    { id: "shop", label: "Vô Tận Lữ Quán (Shop)", icon: "🪙", badge: DATA.meta.counts.shop },
    { id: "world", label: "Thế Giới & 10 Datapack", icon: "🌍", badge: DATA.meta.counts.datapacks },
    { id: "commands", label: "Tra Cứu Lệnh & Phím Tắt", icon: "⌨", badge: "Cmd" },
  ];

  const state = {
    section: "overview",
    highlightId: null,
    questBranch: "ALL",
    questQuery: "",
    bossQuery: "",
    bossElement: "ALL",
    bossType: "ALL",
    itemCategory: "ALL",
    itemQuery: "",
    itemFlag: "ALL",
    shopQuery: "",
    shopCategory: "ALL",
    shopSort: { col: "buyVault", asc: true },
    calcAtk: "WATER",
    calcTargetMode: "BOSS",
    calcDefElem: "FIRE",
    calcDefBoss: DATA.bosses[0] ? DATA.bosses[0].id : "ET_FireDragon",
  };

  // --- Utilities ---
  function esc(val) {
    return String(val ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function fmtNum(n) {
    const x = Number(n || 0);
    return Number.isInteger(x) ? x.toLocaleString("vi-VN") : x.toLocaleString("vi-VN", { maximumFractionDigits: 1 });
  }

  function elemInfo(id) {
    return DATA.elements.list.find((e) => e.id === id) || DATA.elements.list[DATA.elements.list.length - 1];
  }

  function elemBadge(id) {
    const e = elemInfo(id);
    return `<span class="badge el-${esc(e.id)}">${e.emoji} ${esc(e.name)}</span>`;
  }

  function cmdChip(cmd) {
    return `<span class="cmd-chip"><code>${esc(cmd)}</code><button class="copy-btn" data-copy="${esc(cmd)}" type="button">Copy</button></span>`;
  }

  function itemSlot(icon, alt, sizeClass = "") {
    if (!icon) return `<div class="item-slot ${sizeClass}"><span>✦</span></div>`;
    return `<div class="item-slot ${sizeClass}"><img class="px-icon" src="${esc(icon)}" alt="${esc(alt)}" loading="lazy" /></div>`;
  }

  function showToast(msg) {
    const t = document.getElementById("toast");
    t.textContent = msg;
    t.classList.add("show");
    clearTimeout(showToast._timer);
    showToast._timer = setTimeout(() => t.classList.remove("show"), 2000);
  }

  function copyText(text) {
    if (navigator.clipboard && navigator.clipboard.writeText) {
      navigator.clipboard.writeText(text).then(() => showToast("Đã sao chép: " + text));
    } else {
      const ta = document.createElement("textarea");
      ta.value = text;
      document.body.appendChild(ta);
      ta.select();
      document.execCommand("copy");
      ta.remove();
      showToast("Đã sao chép: " + text);
    }
  }

  // --- Navigation & Deep-linking ---
  function navigate(sectionId, highlightId = null) {
    if (!SECTIONS.some((s) => s.id === sectionId)) sectionId = "overview";
    state.section = sectionId;
    state.highlightId = highlightId;
    window.location.hash = highlightId ? `${sectionId}:${highlightId}` : sectionId;
    renderNav();
    renderMain();
    closeSidebarMobile();
    if (highlightId) {
      requestAnimationFrame(() => {
        const el = document.getElementById("card-" + highlightId);
        if (el) {
          el.scrollIntoView({ behavior: "smooth", block: "center" });
          el.classList.add("highlight-pulse");
        } else {
          window.scrollTo({ top: 0, behavior: "smooth" });
        }
      });
    } else {
      window.scrollTo({ top: 0, behavior: "smooth" });
    }
  }

  function parseHash() {
    const h = (window.location.hash || "").replace(/^#/, "");
    if (!h) return;
    const [sec, hi] = h.split(":");
    if (SECTIONS.some((s) => s.id === sec)) {
      state.section = sec;
      state.highlightId = hi || null;
    }
  }

  function renderNav() {
    const nav = document.getElementById("navList");
    nav.innerHTML = SECTIONS.map(
      (s) => `
      <button class="nav-item ${state.section === s.id ? "active" : ""}" data-nav="${s.id}" type="button">
        <span class="nav-ico">${s.icon}</span>
        <span>${esc(s.label)}</span>
        <span class="nav-badge">${esc(s.badge)}</span>
      </button>`
    ).join("");
  }

  // --- Section 1: Overview & Starter Guide ---
  function renderOverview() {
    const c = DATA.meta.counts;
    const soul = DATA.meta.soulboundItems;
    return `
      <section class="hero">
        <h1>⚔ Bách Khoa Toàn Thư EndlessTraveler v${esc(DATA.meta.version)}</h1>
        <p>Tài liệu tra cứu chính thức toàn bộ thế giới RPG <strong>Vô Tận Lữ Khách</strong> trên nền <strong>${esc(DATA.meta.serverVersion)}</strong> — chạy <strong>${esc(DATA.meta.clientRequirement)}</strong>. Tra cứu tức thì 18 Boss, 85 Vật phẩm 3D, 9 Chủng Tộc Origins, 5 Hệ Ngũ Hành MU, 39 Nhiệm vụ, Lò Rèn, Pet & bản đồ 10 Datapack.</p>
      </section>

      <div class="stat-grid">
        <div class="stat-card" data-jump="bosses"><div class="stat-val">${c.bosses} + Rồng</div><div class="stat-lbl">Đại Thủ Lĩnh & Ender Dragon</div></div>
        <div class="stat-card" data-jump="items"><div class="stat-val">${c.items}</div><div class="stat-lbl">Vật phẩm, Vũ khí 3D & Đá</div></div>
        <div class="stat-card" data-jump="quests"><div class="stat-val">${c.chapters} / ${c.quests}</div><div class="stat-lbl">Chương truyện & Nhiệm vụ</div></div>
        <div class="stat-card" data-jump="origins"><div class="stat-val">${c.origins}</div><div class="stat-lbl">Chủng Tộc Origins (Shift+F)</div></div>
        <div class="stat-card" data-jump="elements"><div class="stat-val">5 Hệ</div><div class="stat-lbl">Ngũ Hành MU Khắc Chế</div></div>
        <div class="stat-card" data-jump="items"><div class="stat-val">${c.spells}</div><div class="stat-lbl">Kỹ năng Vũ khí & Sách Phép</div></div>
        <div class="stat-card" data-jump="shop"><div class="stat-val">${c.shop}</div><div class="stat-lbl">Mặt hàng Vô Tận Lữ Quán</div></div>
        <div class="stat-card" data-jump="world"><div class="stat-val">${c.datapacks}</div><div class="stat-lbl">Datapack Chuẩn MC 26.3</div></div>
      </div>

      <div class="callout success">
        <h4>🐉 Tin Mới Bản Vá Stellarity Ender Dragon</h4>
        <p style="margin:0 0 8px">Lỗi <strong>không thể triệu hồi Rồng Ender</strong> trong Stellarity 6.0.1 (do dấu cách thừa sau <code>\\</code> ở hàm <code>conditions.mcfunction</code> và cổng vanilla đè lên bàn thờ) đã được vá triệt để! Khi vào The End, hãy đặt 4 End Crystal lên đúng <strong>4 trụ Bedrock ±4</strong>: <code>(4,62,0)</code>, <code>(-4,62,0)</code>, <code>(0,62,4)</code>, <code>(0,62,-4)</code>. Nếu world cũ đã bị đè cổng, Admin chỉ cần gõ:</p>
        ${cmdChip(DATA.stellarityDragon.fixCommand)}
        <button class="tab-btn" style="margin-left:8px" data-jump="bosses" type="button">Xem hướng dẫn chi tiết →</button>
      </div>

      <div class="grid-2" style="margin-top:18px">
        <div class="card">
          <h3>🚀 Chuẩn Bị Resource Pack Cho Người Chơi</h3>
          <ul class="clean">
            <li><strong>Gói Server Oraxen (Tự động):</strong> Khi vào server, chọn <strong>Accept / Có</strong> khi game hỏi tải Server Resource Pack để thấy toàn bộ 3D Vương Miện, Vũ Khí, Sách Phép và thanh Mana nhỏ gọn.</li>
            <li><strong>Gói The End (Stellarity 6.0.1 RP):</strong> Bắt buộc để hiển thị đúng toàn bộ vật phẩm & giao diện mở rộng ở The End. Server đã hỗ trợ ép gói qua <code>server.properties</code> (hoặc người chơi chép <code>Stellarity-6.0.1-RP.zip</code> vào <code>.minecraft/resourcepacks/</code>).</li>
          </ul>
          <div class="lore-box">
            <div><strong>URL Resource Pack Stellarity:</strong></div>
            <div style="word-break:break-all;font-size:0.76rem;color:var(--cyan);margin:4px 0">${esc(DATA.meta.stellarityRpUrl)}</div>
            <div><strong>SHA1:</strong> <code>${esc(DATA.meta.stellarityRpSha1)}</code></div>
          </div>
        </div>

        <div class="card">
          <h3>⏱ Lộ Trình 5 Phút Dành Cho Tân Thủ</h3>
          <ol class="clean" style="padding-left:20px">
            <li>Vào game nhận ngay <strong>Sổ Tay Lữ Khách</strong>, <strong>Cẩm Nang 10 Trang</strong>, và <strong>${DATA.meta.startingCoins} Xu Lữ Khách</strong> khởi đầu.</li>
            <li>Hệ thống tự quay ngẫu nhiên cho bạn 1 trong <strong>5 Hệ Ngũ Hành MU</strong> và mở bảng chọn <strong>9 Chủng Tộc Origins</strong>.</li>
            <li>Chuột phải vào <strong>Sổ Tay</strong> (hoặc gõ <code>/et</code>) để nhận nhiệm vụ Chương I (<code>16 Gỗ Sồi</code> → nhận ngay <em>Kiếm Khởi Nguyên 3D</em>).</li>
            <li>Dùng <strong>Phím <code>Shift + F</code></strong> để thi triển kỹ năng Chủng Tộc, bấm <code>Chuột Phải</code> khi cầm khiên để <strong>Parry</strong> hồi <code>+15 Mana</code>.</li>
            <li>Đạt cấp cao hãy săn 18 Boss, cường hóa vũ khí lên <code>+10</code> tại <code>/et forge</code> và tiến vào Nether & Stellarity The End!</li>
          </ol>
        </div>
      </div>

      <div class="card" style="margin-top:18px">
        <h3>🛡 ${soul.length} Vật Phẩm Linh Hồn Gắn Kết (Soulbound — Không Bao Giờ Rơi Khi Chết)</h3>
        <div class="grid-3" style="margin-top:12px">
          ${soul
            .map(
              (it) => `
            <div class="quest-box clickable" data-jump="items:${esc(it.id)}" style="display:flex;align-items:center;gap:10px;cursor:pointer">
              ${itemSlot(it.icon, it.name, "sm")}
              <div>
                <div style="font-weight:700;font-size:0.9rem">${esc(it.name)}</div>
                <div class="sub-id">${esc(it.id)}</div>
              </div>
            </div>`
            )
            .join("")}
        </div>
      </div>
    `;
  }

  // --- Section 2: Story & 39 Quests ---
  function renderQuests() {
    const q = state.questQuery.trim().toLowerCase();
    const branchLabels = {
      ALL: "Tất Cả (16 Chương / 39 Nhiệm Vụ)",
      MAIN: "⚔ Tuyến Chính (MAIN)",
      COMBAT: "🔥 Tuyến Chiến Đấu (COMBAT)",
      LEISURE: "🎣 Tuyến Sinh Tồn (LEISURE)",
    };

    const filteredChapters = DATA.chapters.filter((ch) => {
      if (state.questBranch !== "ALL" && ch.branch !== state.questBranch) return false;
      if (!q) return true;
      if (ch.title.toLowerCase().includes(q) || ch.subtitle.toLowerCase().includes(q)) return true;
      return ch.quests.some(
        (qu) =>
          qu.title.toLowerCase().includes(q) ||
          qu.description.some((d) => d.toLowerCase().includes(q)) ||
          qu.rewards.items.some((ri) => ri.name.toLowerCase().includes(q))
      );
    });

    return `
      <div class="section-header">
        <h2>📜 Biên Niên Sử & ${DATA.meta.counts.quests} Nhiệm Vụ Theo Cây Phụ Thuộc</h2>
        <p>Chia thành 3 nhánh lớn: <strong>MAIN</strong> (8 Chương cốt truyện Vô Tận Giới), <strong>COMBAT</strong> (săn Boss mở rộng & Khúc Ca Băng Hỏa) và <strong>LEISURE</strong> (Nấu ăn, Câu cá, Phụ kiện & Đồng hành).</p>
      </div>

      <div class="filter-bar">
        <input class="filter-input" id="questSearchInput" type="search" placeholder="Tìm nhiệm vụ, boss, vật phẩm thưởng..." value="${esc(state.questQuery)}" />
        <div class="tab-pills">
          ${Object.entries(branchLabels)
            .map(
              ([k, lbl]) => `<button class="tab-btn ${state.questBranch === k ? "active" : ""}" data-qbranch="${k}" type="button">${esc(lbl)}</button>`
            )
            .join("")}
        </div>
      </div>

      ${
        filteredChapters.length === 0
          ? '<div class="callout warn"><h4>Không tìm thấy chương/nhiệm vụ phù hợp</h4></div>'
          : filteredChapters
              .map((ch) => {
                const questsToShow = !q
                  ? ch.quests
                  : ch.quests.filter(
                      (qu) =>
                        ch.title.toLowerCase().includes(q) ||
                        qu.title.toLowerCase().includes(q) ||
                        qu.description.some((d) => d.toLowerCase().includes(q)) ||
                        qu.rewards.items.some((ri) => ri.name.toLowerCase().includes(q))
                    );
                return `
                <div class="chapter-card" id="card-${esc(ch.id)}">
                  <div class="chapter-head">
                    <div>
                      <div class="badge-row" style="margin:0 0 6px">
                        <span class="badge gold">${esc(ch.branch)} • #${ch.order}</span>
                        ${ch.unlockedByDefault ? '<span class="badge emerald">Mở sẵn khi vào game</span>' : `<span class="badge">Mở sau: ${esc(ch.prerequisiteChapter)}</span>`}
                        <span class="badge cyan">${ch.quests.length} Nhiệm vụ</span>
                      </div>
                      <h3 style="margin:0;font-size:1.15rem">${esc(ch.title)}</h3>
                      <div style="font-size:0.86rem;color:var(--text-muted)">${esc(ch.subtitle)}</div>
                    </div>
                    <div class="sub-id">${esc(ch.id)}</div>
                  </div>
                  ${ch.lore.length ? `<div class="lore-box" style="margin:12px 18px 0">${ch.lore.map(esc).join("<br>")}</div>` : ""}
                  <div class="quest-list">
                    ${questsToShow
                      .map((qu) => {
                        const r = qu.rewards;
                        return `
                        <div class="quest-box" id="card-${esc(qu.id)}">
                          <div style="display:flex;justify-content:space-between;gap:8px;align-items:flex-start">
                            <strong style="color:#fff;font-size:0.95rem">${esc(qu.title)}</strong>
                            <span class="badge">${esc(qu.type)} (${qu.amount})</span>
                          </div>
                          <div style="font-size:0.82rem;color:var(--text-muted);margin:6px 0">
                            ${qu.description.map(esc).join("<br>")}
                          </div>
                          ${qu.prerequisites.length ? `<div class="sub-id" style="margin-bottom:6px">Yêu cầu xong: ${qu.prerequisites.map(esc).join(", ")}</div>` : ""}
                          <div class="badge-row">
                            ${r.vault ? `<span class="badge emerald">+$${fmtNum(r.vault)}</span>` : ""}
                            ${r.coins ? `<span class="badge gold">+${r.coins} Xu</span>` : ""}
                            ${r.xp ? `<span class="badge cyan">+${fmtNum(r.xp)} XP</span>` : ""}
                            ${r.title ? `<span class="badge purple">Danh hiệu: ${esc(r.title)}</span>` : ""}
                          </div>
                          ${
                            r.items.length
                              ? `<div style="display:flex;flex-wrap:wrap;gap:6px;margin-top:8px">
                                  ${r.items
                                    .map(
                                      (ri) => `
                                    <button class="copy-btn" style="display:inline-flex;align-items:center;gap:6px;padding:4px 8px" data-jump="items:${esc(ri.itemId)}" type="button">
                                      ${ri.icon ? `<img class="px-icon" src="${esc(ri.icon)}" width="18" height="18" alt="">` : "🎁"}
                                      <span>${ri.amount}× ${esc(ri.name)}</span>
                                    </button>`
                                    )
                                    .join("")}
                                </div>`
                              : ""
                          }
                        </div>`;
                      })
                      .join("")}
                  </div>
                </div>`;
              })
              .join("")
      }
    `;
  }

  // --- Section 3: 9 Origins ---
  function renderOrigins() {
    return `
      <div class="section-header">
        <h2>🧬 9 Chủng Tộc Huyết Thống (Origins — Vanilla Safe)</h2>
        <p>Người chơi mới được chọn miễn phí 1 trong 9 Chủng Tộc (mở lại hồ sơ bằng <code>/et origin</code>). Kích hoạt kỹ năng chủ động bằng <strong><code>Shift + F</code></strong> hoặc <code>/et power</code>, và có thể đổi tộc bất kỳ lúc nào bằng <strong>Ngọc Luân Hồi</strong>.</p>
      </div>

      <div class="grid-3">
        ${DATA.origins
          .map(
            (o) => `
          <div class="card" id="card-${esc(o.id)}">
            <div class="card-title-row">
              <div class="item-slot" style="font-size:1.55rem">${o.emoji}</div>
              <div>
                <h3>${esc(o.name)}</h3>
                <div class="sub-id">${esc(o.id)}</div>
              </div>
            </div>

            <div style="font-size:0.8rem;font-weight:700;color:var(--emerald);margin-top:6px">✦ NĂNG LỰC ĐẶC TRƯNG</div>
            <ul class="clean">
              ${o.powers.map((p) => `<li>${esc(p)}</li>`).join("")}
            </ul>

            <div style="font-size:0.8rem;font-weight:700;color:var(--crimson);margin-top:10px">⚠ ĐIỂM YẾU</div>
            <ul class="clean">
              ${o.weaknesses.map((w) => `<li>${esc(w)}</li>`).join("")}
            </ul>

            <div class="lore-box" style="margin-top:12px">
              <div style="display:flex;justify-content:space-between;align-items:center;gap:6px">
                <strong style="color:var(--cyan)">⚡ ${esc(o.activeName)}</strong>
                <span class="badge cyan">${o.activeMana} Mana • ${o.activeCooldown}s</span>
              </div>
              <div style="margin-top:4px;color:var(--text-muted)">${esc(o.activeDesc)}</div>
            </div>
          </div>`
          )
          .join("")}
      </div>
    `;
  }

  // --- Section 4: MU 5 Elements & Rebirth Orb ---
  function renderCalcResult() {
    const atk = elemInfo(state.calcAtk);
    let defElemId = state.calcDefElem;
    let targetLabel = "";
    if (state.calcTargetMode === "BOSS") {
      const b = DATA.bosses.find((x) => x.id === state.calcDefBoss) || DATA.bosses[0];
      defElemId = b.element;
      targetLabel = `${b.name} (${elemInfo(defElemId).name})`;
    } else {
      targetLabel = `Mục tiêu Hệ ${elemInfo(defElemId).name}`;
    }

    const multOut = DATA.elements.matrix[atk.id]?.[defElemId] ?? 1.0;
    const multIn = DATA.elements.matrix[defElemId]?.[atk.id] ?? 1.0;
    const pctOut = Math.round(multOut * 100);
    const pctIn = Math.round(multIn * 100);

    let verdict = "Cân Bằng (100%)";
    let verdictCls = "cyan";
    if (pctOut >= 120) {
      verdict = "KHẮC CHẾ CỰC MẠNH! (+20% ST)";
      verdictCls = "emerald";
    } else if (pctOut >= 110) {
      verdict = "Khắc Chế Nhẹ (+10% ST)";
      verdictCls = "cyan";
    } else if (pctOut <= 80) {
      verdict = "BỊ KHẮC CHẾ NẶNG! (-20% ST)";
      verdictCls = "crimson";
    } else if (pctOut <= 90) {
      verdict = "Bất Lợi Nhẹ (-10% ST)";
      verdictCls = "gold";
    }

    // Recommend best elements vs this defender
    const counters = DATA.elements.list
      .filter((e) => e.id !== "NONE" && (DATA.elements.matrix[e.id]?.[defElemId] ?? 1.0) >= 1.1)
      .sort((a, b) => DATA.elements.matrix[b.id][defElemId] - DATA.elements.matrix[a.id][defElemId]);

    return `
      <div class="calc-result">
        <div>
          <div style="font-size:0.8rem;color:var(--text-muted)">${elemInfo(atk.id).emoji} ${esc(atk.name)} ➔ ${esc(targetLabel)}</div>
          <div class="calc-big" style="color:${pctOut >= 110 ? "var(--emerald)" : pctOut <= 90 ? "var(--crimson)" : "#fff"}">${pctOut}% Sát Thương Gây Ra</div>
          <span class="badge ${verdictCls}">${verdict}</span>
        </div>
        <div>
          <div style="font-size:0.8rem;color:var(--text-muted)">Sát thương bạn nhận lại từ mục tiêu</div>
          <div style="font-size:1.35rem;font-weight:800;color:${pctIn >= 110 ? "var(--crimson)" : "var(--cyan)"}">${pctIn}%</div>
          <div style="font-size:0.8rem;color:var(--text-muted);margin-top:4px">Khắc chế khuyên dùng: ${counters.map((c) => `${c.emoji} ${esc(c.name)} (${Math.round(DATA.elements.matrix[c.id][defElemId] * 100)}%)`).join(", ") || "Mọi hệ"}</div>
        </div>
      </div>`;
  }

  function renderElements() {
    const playable = DATA.elements.list.filter((e) => e.id !== "NONE");
    const rec = DATA.elements.rebirthRecipe;
    return `
      <div class="section-header">
        <h2>☯ Ngũ Hành MU Online & Ngọc Luân Hồi</h2>
        <p>Mỗi người chơi được ấn định ngẫu nhiên 1 trong 5 Hệ nguyên tố (Hỏa / Thủy / Thổ / Phong / Bóng Tối), tạo nên vòng tương khắc <strong>80% – 120% sát thương</strong> khi PvP, săn Boss và đánh quái.</p>
      </div>

      <!-- Interactive Matchup Calculator -->
      <div class="card" style="margin-bottom:20px;border-color:var(--border-gold)">
        <h3>🧮 Máy Tính Tương Khắc Ngũ Hành Trực Tiếp</h3>
        <p style="font-size:0.85rem;color:var(--text-muted);margin:4px 0 14px">Chọn Hệ của bạn và chọn Boss hoặc Hệ đối thủ để xem ngay hệ số sát thương thực chiến (chưa tính thêm nội tại +6% Hỏa khi mục tiêu cháy hoặc +10% Bóng Tối nơi tối).</p>
        <div class="calc-grid">
          <div>
            <label style="font-size:0.8rem;color:var(--text-muted);display:block;margin-bottom:4px">Hệ của bạn</label>
            <select class="filter-select" id="calcAtkSelect" style="width:100%">
              ${playable.map((e) => `<option value="${e.id}" ${state.calcAtk === e.id ? "selected" : ""}>${e.emoji} ${esc(e.name)}</option>`).join("")}
            </select>
          </div>
          <div>
            <label style="font-size:0.8rem;color:var(--text-muted);display:block;margin-bottom:4px">Loại đối thủ</label>
            <select class="filter-select" id="calcModeSelect" style="width:100%">
              <option value="BOSS" ${state.calcTargetMode === "BOSS" ? "selected" : ""}>🐉 18 Boss Dị Giới</option>
              <option value="ELEM" ${state.calcTargetMode === "ELEM" ? "selected" : ""}>⚔ Người chơi / Quái theo Hệ</option>
            </select>
          </div>
          <div>
            <label style="font-size:0.8rem;color:var(--text-muted);display:block;margin-bottom:4px">Chọn mục tiêu</label>
            ${
              state.calcTargetMode === "BOSS"
                ? `<select class="filter-select" id="calcDefBossSelect" style="width:100%">
                    ${DATA.bosses.map((b) => `<option value="${b.id}" ${state.calcDefBoss === b.id ? "selected" : ""}>${esc(b.name)} [${elemInfo(b.element).emoji} ${elemInfo(b.element).name}]</option>`).join("")}
                  </select>`
                : `<select class="filter-select" id="calcDefElemSelect" style="width:100%">
                    ${DATA.elements.list.map((e) => `<option value="${e.id}" ${state.calcDefElem === e.id ? "selected" : ""}>${e.emoji} ${esc(e.name)}</option>`).join("")}
                  </select>`
            }
          </div>
        </div>
        <div id="calcOutput">${renderCalcResult()}</div>
      </div>

      <!-- 5x5 Matrix Table -->
      <div class="card" style="margin-bottom:20px">
        <h3>📊 Ma Trận Sát Thương Ngũ Hành (Hàng ngang tấn công ➔ Cột dọc phòng thủ)</h3>
        <div class="table-wrap" style="margin-top:12px">
          <table>
            <thead>
              <tr>
                <th>Tấn Công \ Phòng Thủ</th>
                ${DATA.elements.list.map((d) => `<th style="text-align:center">${d.emoji} ${esc(d.name)}</th>`).join("")}
              </tr>
            </thead>
            <tbody>
              ${playable
                .map(
                  (atk) => `
                <tr>
                  <td><strong>${atk.emoji} ${esc(atk.name)}</strong></td>
                  ${DATA.elements.list
                    .map((def) => {
                      const pct = Math.round(DATA.elements.matrix[atk.id][def.id] * 100);
                      const cls = pct >= 120 ? "mx-good" : pct >= 110 ? "mx-ok" : pct <= 80 ? "mx-bad" : pct <= 90 ? "mx-meh" : "mx-neutral";
                      return `<td class="${cls}">${pct}%</td>`;
                    })
                    .join("")}
                </tr>`
                )
                .join("")}
            </tbody>
          </table>
        </div>
      </div>

      <!-- 5 Elements Cards + Rebirth Crafting Recipe -->
      <div class="grid-3" style="margin-bottom:20px">
        ${DATA.elements.list
          .map(
            (e) => `
          <div class="card" id="card-${esc(e.id)}">
            <div class="card-title-row">
              <div class="item-slot" style="font-size:1.5rem">${e.emoji}</div>
              <div>
                <h3 style="color:${esc(e.color)}">${esc(e.name)}</h3>
                <div class="sub-id">${esc(e.id)}</div>
              </div>
            </div>
            <div class="lore-box"><strong>Nội tại:</strong> ${esc(e.passive)}</div>
            ${
              DATA.elements.vanillaMobs[e.id]
                ? `<div style="margin-top:8px;font-size:0.78rem;color:var(--text-muted)"><strong>Quái Vanilla thuộc hệ:</strong> ${DATA.elements.vanillaMobs[e.id].slice(0, 8).join(", ")}${DATA.elements.vanillaMobs[e.id].length > 8 ? "..." : ""}</div>`
                : ""
            }
          </div>`
          )
          .join("")}
      </div>

      <div class="card" id="card-et_orb_rebirth">
        <h3>🔮 Cách Chế Tạo & Dùng Ngọc Luân Hồi Tộc & Hệ (<code>et_orb_rebirth</code>)</h3>
        <p style="font-size:0.88rem;color:var(--text-muted);margin:4px 0 14px">Ghép trên Bàn Chế Tạo (3×3), sau đó <strong>Chuột phải</strong> vào Ngọc (hoặc gõ <code>/et rebirth</code>) để chọn: <strong>Đổi Chủng Tộc (Origins)</strong>, <strong>Đổi Hệ Ngũ Hành</strong>, hoặc <strong>Tái Sinh Cả Hai</strong>.</p>
        <div class="craft-box">
          <div class="craft-grid-3x3">
            ${rec.pattern
              .map((k) => {
                const l = rec.legend[k];
                return `<div class="craft-cell" style="color:${l.color};border-color:${l.color}44" title="${esc(l.name)}">${esc(l.short)}</div>`;
              })
              .join("")}
          </div>
          <div class="craft-arrow">➔</div>
          <div style="display:flex;align-items:center;gap:12px">
            ${itemSlot(rec.resultIcon, rec.resultName, "lg")}
            <div>
              <strong style="color:var(--purple);font-size:1.05rem">${esc(rec.resultName)}</strong>
              <div class="sub-id">et_orb_rebirth × 1</div>
              <ul class="clean" style="margin-top:4px">
                <li>4× Mảnh Thạch Anh (4 góc)</li>
                <li>2× Kim Cương (trên & dưới tâm)</li>
                <li>2× Bột Quỷ Lửa (trái & phải tâm)</li>
                <li>1× Mắt Ender (ô chính giữa)</li>
              </ul>
            </div>
          </div>
        </div>
      </div>
    `;
  }

  // --- Section 5: 18 Bosses & Stellarity Ender Dragon ---
  function renderBosses() {
    const dr = DATA.stellarityDragon;
    const q = state.bossQuery.trim().toLowerCase();
    const filtered = DATA.bosses.filter((b) => {
      if (state.bossElement !== "ALL" && b.element !== state.bossElement) return false;
      if (state.bossType === "WORLDBOSS" && !b.isWorldBoss) return false;
      if (q) {
        const hit =
          b.name.toLowerCase().includes(q) ||
          b.id.toLowerCase().includes(q) ||
          b.drops.some((d) => d.name.toLowerCase().includes(q)) ||
          b.dungeonStructures.some((s) => s.toLowerCase().includes(q));
        if (!hit) return false;
      }
      return true;
    });

    return `
      <div class="section-header">
        <h2>🐉 Bách Khoa ${DATA.meta.counts.bosses} Boss & Rồng Ender (Stellarity)</h2>
        <p>Tất cả 18 Boss đều hỗ trợ Client Vanilla/Offline-Mode 100%, hiển thị trang bị & vương miện 3D qua Oraxen và có Hệ Ngũ Hành riêng.</p>
      </div>

      <!-- Featured Stellarity Ender Dragon Card -->
      <div class="card" id="card-stellarity-dragon" style="margin-bottom:22px;border-color:rgba(168, 85, 247, 0.55);background:linear-gradient(135deg, rgba(168,85,247,0.12), rgba(19,26,45,0.92))">
        <div style="display:flex;flex-wrap:wrap;justify-content:space-between;gap:10px;align-items:center">
          <div>
            <div class="badge-row" style="margin:0 0 6px">
              <span class="badge purple">THE END BOSS</span>
              ${elemBadge(dr.element)}
              <span class="badge gold">HP mặc định: ${dr.hpConfigDefault} • Giáp: ${dr.armor}</span>
            </div>
            <h3 style="font-size:1.25rem;color:#e9d5ff">${esc(dr.name)}</h3>
          </div>
          ${cmdChip(dr.fixCommand)}
        </div>

        <div class="callout success" style="margin:12px 0">
          <h4>✔ Đã Vá Lỗi Không Triệu Hồi Được Rồng</h4>
          <p style="margin:0;font-size:0.86rem">${esc(dr.bugFixedNote)}</p>
        </div>

        <div class="grid-2">
          <div>
            <h4 style="margin:6px 0;color:var(--gold-bright)">📍 Tọa Độ Đặt 4 End Crystal Bắt Buộc (±4 từ tâm 0,61,0)</h4>
            <div class="table-wrap">
              <table>
                <thead><tr><th>Hướng</th><th>Đặt End Crystal tại</th><th>Khối Bedrock bên dưới</th></tr></thead>
                <tbody>
                  ${dr.crystalSpots
                    .map(
                      (sp) => `<tr><td><strong>${esc(sp.dir)}</strong></td><td><code>${esc(sp.crystalPos)}</code></td><td>${esc(sp.blockBelow)}</td></tr>`
                    )
                    .join("")}
                </tbody>
              </table>
            </div>
            <p style="font-size:0.81rem;color:var(--cyan);margin:8px 0 0">🎁 Rương tiếp tế sẵn 4 End Crystal nằm tại: <code>${esc(dr.lootChest)}</code></p>
          </div>
          <div>
            <h4 style="margin:6px 0;color:var(--gold-bright)">⚔ Cơ Chế Chiến Đấu & Khắc Phục Map Cũ</h4>
            <ul class="clean">
              ${dr.mechanics.map((m) => `<li>${esc(m)}</li>`).join("")}
            </ul>
          </div>
        </div>
      </div>

      <!-- Filters -->
      <div class="filter-bar">
        <input class="filter-input" id="bossSearchInput" type="search" placeholder="Tìm tên Boss, vật phẩm rơi ra, hoặc công trình..." value="${esc(state.bossQuery)}" />
        <select class="filter-select" id="bossElemFilter">
          <option value="ALL">Mọi Hệ Ngũ Hành</option>
          ${DATA.elements.list
            .filter((e) => e.id !== "NONE")
            .map((e) => `<option value="${e.id}" ${state.bossElement === e.id ? "selected" : ""}>${e.emoji} ${esc(e.name)}</option>`)
            .join("")}
        </select>
        <div class="tab-pills">
          <button class="tab-btn ${state.bossType === "ALL" ? "active" : ""}" data-btype="ALL" type="button">Tất cả (18)</button>
          <button class="tab-btn ${state.bossType === "WORLDBOSS" ? "active" : ""}" data-btype="WORLDBOSS" type="button">World Boss Pool (10)</button>
        </div>
      </div>

      <div class="grid-2">
        ${filtered
          .map(
            (b) => `
          <div class="card" id="card-${esc(b.id)}">
            <div class="card-title-row">
              ${itemSlot(b.summonIcon || b.helmetIcon || b.weaponIcon, b.name, "lg")}
              <div style="flex:1;min-width:0">
                <div style="display:flex;justify-content:space-between;gap:8px;align-items:flex-start">
                  <h3>${esc(b.name)}</h3>
                  <button class="copy-btn" data-copy="/et admin summon ${esc(b.id)}" type="button">Copy Summon</button>
                </div>
                <div class="sub-id">${esc(b.id)} • Gốc: ${esc(b.vanillaBase)} • Scale ×${b.scale}</div>
                <div class="badge-row">
                  ${elemBadge(b.element)}
                  <span class="badge crimson">❤ ${fmtNum(b.hp)} HP</span>
                  <span class="badge gold">⚔ ${b.damage} ST</span>
                  <span class="badge">🛡 ${b.armor} Giáp</span>
                  ${b.isWorldBoss ? '<span class="badge cyan">🌍 World Boss</span>' : ""}
                </div>
              </div>
            </div>

            <div style="display:flex;flex-wrap:wrap;gap:6px;margin:8px 0">
              ${
                b.summonItemId
                  ? `<button class="copy-btn" data-jump="items:${esc(b.summonItemId)}" type="button">🪨 Đá: ${esc(b.summonItemId)}</button>`
                  : ""
              }
              ${
                b.helmetId
                  ? `<button class="copy-btn" data-jump="items:${esc(b.helmetId)}" type="button">👑 Mũ: ${esc(b.helmetName)}</button>`
                  : ""
              }
              ${
                b.weaponId
                  ? `<button class="copy-btn" data-jump="items:${esc(b.weaponId)}" type="button">⚔ Vũ khí: ${esc(b.weaponName)}</button>`
                  : ""
              }
            </div>

            <div class="lore-box">
              <strong>Kỹ năng & Giai đoạn:</strong>
              <ul class="clean">${b.skills.map((s) => `<li>${esc(s)}</li>`).join("")}</ul>
            </div>

            <div style="margin-top:10px;font-size:0.82rem;color:var(--text-muted)">
              <strong>🏰 Canh giữ công trình:</strong> ${b.dungeonStructures.map(esc).join(" | ")}
            </div>

            <div style="margin-top:10px">
              <div style="font-size:0.8rem;font-weight:700;color:var(--gold-bright);margin-bottom:6px">🎁 Vật Phẩm Rơi (+${fmtNum(b.expDrop)} EXP)</div>
              <div style="display:flex;flex-wrap:wrap;gap:6px">
                ${b.drops
                  .map((d) =>
                    d.type === "custom"
                      ? `<button class="copy-btn" style="display:inline-flex;align-items:center;gap:5px;border-color:rgba(245,185,66,0.35)" data-jump="items:${esc(d.itemId)}" type="button">
                          ${d.icon ? `<img class="px-icon" src="${esc(d.icon)}" width="16" height="16" alt="">` : ""}
                          <span>${d.amount}× ${esc(d.name)}</span>
                          <span style="color:var(--emerald)">(${d.chancePct}%)</span>
                        </button>`
                      : `<span class="badge">${d.amount}× ${esc(d.name)} (${d.chancePct}%)</span>`
                  )
                  .join("")}
              </div>
            </div>
          </div>`
          )
          .join("")}
      </div>
    `;
  }

  // --- Section 6: 85 Items & 5 Spellbooks ---
  function renderItems() {
    const cats = ["ALL", ...new Set(DATA.items.map((i) => i.category))];
    const q = state.itemQuery.trim().toLowerCase();

    const filtered = DATA.items.filter((it) => {
      if (state.itemCategory !== "ALL" && it.category !== state.itemCategory) return false;
      if (state.itemFlag === "3D" && !it.is3d) return false;
      if (state.itemFlag === "SOULBOUND" && !it.soulbound) return false;
      if (state.itemFlag === "SKILL" && !it.weaponSkill && !it.spells) return false;
      if (q) {
        const hit =
          it.name.toLowerCase().includes(q) ||
          it.id.toLowerCase().includes(q) ||
          it.lore.some((l) => l.toLowerCase().includes(q));
        if (!hit) return false;
      }
      return true;
    });

    return `
      <div class="section-header">
        <h2>🗡 Kho ${DATA.meta.counts.items} Vật Phẩm, Vũ Khí 3D & 5 Sách Phép</h2>
        <p>Tất cả icon thực tế trích xuất & render trực tiếp từ Oraxen Pack. Dùng nút bên dưới để lọc theo nhóm, tìm chỉ số hoặc tra nguồn rơi từ Boss & Nhiệm vụ.</p>
      </div>

      <div class="filter-bar">
        <input class="filter-input" id="itemSearchInput" type="search" placeholder="Tìm tên vật phẩm, mã Oraxen (et_...), hiệu ứng..." value="${esc(state.itemQuery)}" />
        <select class="filter-select" id="itemFlagSelect">
          <option value="ALL" ${state.itemFlag === "ALL" ? "selected" : ""}>Mọi thuộc tính</option>
          <option value="3D" ${state.itemFlag === "3D" ? "selected" : ""}>Chỉ Model 3D</option>
          <option value="SKILL" ${state.itemFlag === "SKILL" ? "selected" : ""}>Có Chiêu Thức / Phép</option>
          <option value="SOULBOUND" ${state.itemFlag === "SOULBOUND" ? "selected" : ""}>Linh Hồn Gắn Kết (Soulbound)</option>
        </select>
        <div class="tab-pills">
          ${cats
            .map(
              (c) =>
                `<button class="tab-btn ${state.itemCategory === c ? "active" : ""}" data-icat="${esc(c)}" type="button">${c === "ALL" ? "Tất cả (" + DATA.items.length + ")" : esc(c)}</button>`
            )
            .join("")}
        </div>
      </div>

      <div class="grid-3">
        ${filtered
          .map((it) => {
            const dmgAttr = it.attributes.find((a) => a.attribute === "ATTACK_DAMAGE");
            return `
            <div class="card" id="card-${esc(it.id)}">
              <div class="card-title-row">
                ${itemSlot(it.icon, it.name)}
                <div style="flex:1;min-width:0">
                  <div style="display:flex;justify-content:space-between;gap:6px;align-items:flex-start">
                    <h3>${esc(it.name)}</h3>
                    <button class="copy-btn" data-copy="/et admin give <ten> ${esc(it.id)} 1" type="button">Copy Give</button>
                  </div>
                  <div class="sub-id">${esc(it.id)} • ${esc(it.material)}</div>
                  <div class="badge-row">
                    <span class="badge">${esc(it.category)}</span>
                    ${it.is3d ? '<span class="badge gold">3D Model</span>' : ""}
                    ${it.soulbound ? '<span class="badge cyan">Soulbound</span>' : ""}
                    ${dmgAttr ? `<span class="badge crimson">⚔ +${dmgAttr.amount} ST</span>` : ""}
                  </div>
                </div>
              </div>

              ${it.lore.length ? `<div style="font-size:0.81rem;color:var(--text-muted)">${it.lore.map(esc).join("<br>")}</div>` : ""}

              ${
                it.weaponSkill
                  ? `<div class="lore-box"><strong style="color:var(--cyan)">⚡ Kỹ năng Chuột phải (${it.weaponSkill.mana} Mana • ${it.weaponSkill.cooldown}s):</strong><br>${esc(it.weaponSkill.effect)}</div>`
                  : ""
              }

              ${
                it.spells
                  ? `<div class="lore-box"><strong style="color:var(--gold-bright)">📖 3 Bí Thuật (Shift+Chuột phải để đổi):</strong>
                      <ul class="clean">${it.spells.map((s) => `<li><strong>${esc(s.name)}</strong> (${s.mana} Mana, ${s.cooldown}s): ${esc(s.desc)}</li>`).join("")}</ul>
                    </div>`
                  : ""
              }

              ${
                it.accessory
                  ? `<div class="lore-box"><strong style="color:var(--emerald)">💍 Ô Phụ Kiện: ${esc(it.accessory.slot)}</strong><br>
                      ${[
                        it.accessory.maxHp ? `+${it.accessory.maxHp} HP tối đa` : "",
                        it.accessory.attackDmg ? `+${it.accessory.attackDmg} ST cận chiến` : "",
                        it.accessory.moveSpeedPct ? `+${it.accessory.moveSpeedPct}% Tốc độ` : "",
                        it.accessory.maxMana ? `+${it.accessory.maxMana} Mana tối đa` : "",
                        it.accessory.manaRegen ? `+${it.accessory.manaRegen} Hồi Mana/s` : "",
                        it.accessory.spellPowerPct ? `+${it.accessory.spellPowerPct}% ST Phép` : "",
                        it.accessory.xpBonusPct ? `+${it.accessory.xpBonusPct}% XP` : "",
                        it.accessory.dynamicLight ? "Đèn chiếu sáng động quanh người" : "",
                        it.accessory.vampiric ? "Hút 8% máu khi đánh (tối đa 4 HP/đòn)" : "",
                      ]
                        .filter(Boolean)
                        .join(" • ")}
                    </div>`
                  : ""
              }

              <div style="margin-top:10px;display:flex;flex-wrap:wrap;gap:6px;font-size:0.77rem">
                ${
                  it.shop
                    ? `<button class="copy-btn" data-jump="shop" type="button">🪙 Mua: $${fmtNum(it.shop.buyVault)} + ${it.shop.buyCoins} Xu${it.shop.sellVault > 0 ? ` | Bán: $${fmtNum(it.shop.sellVault)}` : ""}</button>`
                    : ""
                }
                ${it.droppedBy
                  .map(
                    (d) =>
                      `<button class="copy-btn" data-jump="bosses:${esc(d.bossId)}" type="button">🐉 Rơi từ ${esc(d.bossName)} (${d.chancePct}%)</button>`
                  )
                  .join("")}
                ${it.questRewards
                  .map(
                    (q) =>
                      `<button class="copy-btn" data-jump="quests:${esc(q.chapterId)}" type="button">📜 Thưởng: ${esc(q.questTitle)}</button>`
                  )
                  .join("")}
              </div>
            </div>`;
          })
          .join("")}
      </div>
    `;
  }

  // --- Section 7: RPG Mechanics (Combat, Forge, Cooking, Pets, Fishing, Utilities) ---
  function renderMechanics() {
    const m = DATA.mechanics;
    return `
      <div class="section-header">
        <h2>⚒ Cơ Chế RPG: Chiến Đấu, Lò Rèn, Nấu Ăn, Pet & Câu Cá</h2>
        <p>Chi tiết công thức chuẩn trực tiếp từ mã nguồn Java của plugin EndlessTraveler v2.2.0.</p>
      </div>

      <!-- Combat & Parry -->
      <div class="grid-2" style="margin-bottom:18px">
        <div class="card">
          <h3>⚔ Better Combat: Hệ Thống Combo 3 Đòn</h3>
          <p style="font-size:0.84rem;color:var(--text-muted);margin:4px 0 10px">Áp dụng cho Kiếm, Rìu, Đinh Ba, Chùy và mọi Vũ Khí 3D khi đánh với thanh hồi chiêu ≥ 75% trong vòng 2.6 giây.</p>
          <ul class="clean">
            ${m.combat.combo.map((c) => `<li><strong>${esc(c.step)} (<span style="color:var(--gold-bright)">${esc(c.multiplier)}</span>):</strong> ${esc(c.desc)}</li>`).join("")}
          </ul>
        </div>

        <div class="card">
          <h3>🛡 Phản Đòn Khiên (Shield Parry)</h3>
          <p style="font-size:0.84rem;color:var(--text-muted);margin:4px 0 10px">Giơ khiên trong <strong>${esc(m.combat.parry.window)}</strong> khi trúng đòn → <strong>${esc(m.combat.parry.damageReduction)}</strong> & hồi <strong style="color:var(--cyan)">${esc(m.combat.parry.manaGain)}</strong>!</p>
          <ul class="clean">
            ${m.combat.parry.shields.map((s) => `<li><strong>${esc(s.name)}:</strong> Phản <code>${esc(s.reflect)}</code> — ${esc(s.bonus)}</li>`).join("")}
          </ul>
        </div>
      </div>

      <!-- Forge Table -->
      <div class="card" style="margin-bottom:18px">
        <h3>🔨 Bảng Cường Hóa Lò Rèn (<code>/et forge</code> — Tối đa +10)</h3>
        <p style="font-size:0.84rem;color:var(--text-muted);margin:4px 0 12px">Cường hóa thất bại <strong>KHÔNG làm vỡ hay tụt cấp vũ khí</strong> (chỉ tiêu hao nguyên liệu của lần ép đó). Áp dụng cho Vũ Khí 3D, Sách Phép và vũ khí Vanilla.</p>
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Cấp đạt</th>
                <th>Đá Tinh Luyện</th>
                <th>Tiền Vault</th>
                <th>Xu Lữ Khách</th>
                <th>Tỷ Lệ Thành Công</th>
                <th>+ST Cận Chiến</th>
                <th>+Sức Mạnh Phép</th>
              </tr>
            </thead>
            <tbody>
              ${m.forge
                .map(
                  (row) => `
                <tr>
                  <td><strong style="color:var(--gold-bright)">+${row.targetLevel}</strong></td>
                  <td>${row.stones} viên</td>
                  <td>$${fmtNum(row.vault)}</td>
                  <td>${row.coins > 0 ? row.coins + " Xu" : "0"}</td>
                  <td><span class="badge ${row.chancePct === 100 ? "emerald" : row.chancePct >= 65 ? "gold" : "crimson"}">${row.chancePct}%</span></td>
                  <td style="color:var(--crimson)">+${row.bonusMeleeDmg} ST</td>
                  <td style="color:var(--cyan)">+${row.bonusSpellPct}%</td>
                </tr>`
                )
                .join("")}
            </tbody>
          </table>
        </div>
      </div>

      <!-- Cooking -->
      <div class="card" style="margin-bottom:18px">
        <h3>🍲 Nồi Nấu Lữ Khách (<code>/et cook</code> — 5 Món Thượng Hạng)</h3>
        <div class="grid-3" style="margin-top:12px">
          ${m.cooking
            .map(
              (r) => `
            <div class="quest-box" id="card-cook-${esc(r.id)}">
              <div style="display:flex;align-items:center;gap:10px;margin-bottom:8px">
                ${itemSlot(r.icon, r.name, "sm")}
                <div>
                  <strong style="color:var(--gold-bright)">${esc(r.name)}</strong>
                  <div class="sub-id">${esc(r.resultItemId)}</div>
                </div>
              </div>
              <div style="font-size:0.82rem;color:var(--emerald)">${r.effects.map(esc).join("<br>")}</div>
              <div style="font-size:0.8rem;color:var(--text-muted);margin-top:8px">
                <strong>Nguyên liệu:</strong>
                <ul class="clean">${r.ingredients.map((ig) => `<li>${ig.amount}× ${esc(ig.name)}</li>`).join("")}</ul>
              </div>
            </div>`
            )
            .join("")}
        </div>
      </div>

      <!-- Companion Pets -->
      <div class="card" style="margin-bottom:18px">
        <h3>🐾 Hệ Thống Bạn Đồng Hành (<code>/et pet</code> — Mua Bằng Tiền, Có Máu & Cooldown ${m.pets.respawnCooldownSec}s)</h3>
        <ul class="clean" style="margin-bottom:12px">
          ${m.pets.rules.map((x) => `<li>${esc(x)}</li>`).join("")}
          <li><strong>Nâng cấp (Lv.1 → Lv.5):</strong> ${esc(m.pets.upgradeFormula)}</li>
        </ul>
        <div class="grid-2">
          ${m.pets.list
            .map(
              (p) => `
            <div class="quest-box" id="card-pet-${esc(p.id)}">
              <div style="display:flex;justify-content:space-between;align-items:center;gap:8px">
                <strong style="font-size:1rem;color:#fff">${esc(p.name)}</strong>
                <span class="badge gold">Mua: $${fmtNum(p.buyVault)} + ${p.buyCoins} Xu</span>
              </div>
              <p style="font-size:0.84rem;color:var(--text-muted);margin:6px 0">${esc(p.abilityDetail)}</p>
              <div class="badge-row">
                ${p.hpByLevel.map((hp, i) => `<span class="badge crimson">Lv.${i + 1}: ❤ ${hp} HP</span>`).join("")}
              </div>
            </div>`
            )
            .join("")}
        </div>
      </div>

      <!-- Fishing & Utilities -->
      <div class="grid-2">
        <div class="card">
          <h3>🎣 Thời Gian Câu Cá & Thảo Dược</h3>
          <div class="table-wrap" style="margin-top:10px">
            <table>
              <thead><tr><th>Vật phẩm</th><th>Tỷ lệ</th><th>Điều kiện</th></tr></thead>
              <tbody>
                ${m.fishing.rates
                  .map(
                    (f) => `
                  <tr>
                    <td style="display:flex;align-items:center;gap:8px">${itemSlot(f.icon, f.name, "sm")}<strong>${esc(f.name)}</strong></td>
                    <td><span class="badge cyan">${esc(f.chance)}</span></td>
                    <td style="font-size:0.8rem;color:var(--text-muted)">${esc(f.condition)}</td>
                  </tr>`
                  )
                  .join("")}
              </tbody>
            </table>
          </div>
          <div class="lore-box" style="margin-top:10px">${esc(m.fishing.abyssChestLoot)}</div>
        </div>

        <div class="card">
          <h3>🎒 Tiện Ích Lữ Khách (Ba Lô, Waystone, Mana, Biome)</h3>
          <div style="display:flex;flex-direction:column;gap:10px;margin-top:10px">
            ${m.utilities
              .map(
                (u) => `
              <div class="quest-box" style="display:flex;align-items:center;gap:10px">
                ${itemSlot(u.icon, u.name, "sm")}
                <div style="flex:1">
                  <div style="display:flex;justify-content:space-between;align-items:center;gap:6px">
                    <strong style="color:#fff">${esc(u.name)}</strong>
                    ${cmdChip(u.cmd)}
                  </div>
                  <div style="font-size:0.81rem;color:var(--text-muted);margin-top:3px">${esc(u.desc)}</div>
                </div>
              </div>`
              )
              .join("")}
          </div>
        </div>
      </div>
    `;
  }

  // --- Section 8: Shop ---
  function renderShop() {
    const cats = ["ALL", ...new Set(DATA.shop.map((s) => s.category))];
    const q = state.shopQuery.trim().toLowerCase();
    let list = DATA.shop.filter((s) => {
      if (state.shopCategory !== "ALL" && s.category !== state.shopCategory) return false;
      if (q && !s.name.toLowerCase().includes(q) && !s.itemId.toLowerCase().includes(q)) return false;
      return true;
    });

    const { col, asc } = state.shopSort;
    list.sort((a, b) => {
      const va = a[col];
      const vb = b[col];
      if (typeof va === "string") return asc ? va.localeCompare(vb) : vb.localeCompare(va);
      return asc ? va - vb : vb - va;
    });

    const arrow = (c) => (col === c ? (asc ? " ▲" : " ▼") : "");
    return `
      <div class="section-header">
        <h2>🪙 Vô Tận Lữ Quán — Bảng Giá ${DATA.meta.counts.shop} Mặt Hàng (<code>/et shop</code>)</h2>
        <p>Click vào tiêu đề cột để sắp xếp theo Giá Vault, Xu Lữ Khách hoặc Giá Thu Mua. Bấm vào vật phẩm để xem chi tiết.</p>
      </div>

      <div class="filter-bar">
        <input class="filter-input" id="shopSearchInput" type="search" placeholder="Tìm vật phẩm trong cửa hàng..." value="${esc(state.shopQuery)}" />
        <select class="filter-select" id="shopCatSelect">
          ${cats.map((c) => `<option value="${esc(c)}" ${state.shopCategory === c ? "selected" : ""}>${c === "ALL" ? "Tất cả phân loại" : esc(c)}</option>`).join("")}
        </select>
      </div>

      <div class="table-wrap">
        <table>
          <thead>
            <tr>
              <th class="sortable" data-sort="name">Vật Phẩm${arrow("name")}</th>
              <th>Phân Loại</th>
              <th>SL</th>
              <th class="sortable" data-sort="buyVault">Mua (Vault)${arrow("buyVault")}</th>
              <th class="sortable" data-sort="buyCoins">Mua (Xu)${arrow("buyCoins")}</th>
              <th class="sortable" data-sort="sellVault">Bán Lại${arrow("sellVault")}</th>
            </tr>
          </thead>
          <tbody>
            ${list
              .map(
                (s) => `
              <tr class="clickable" data-jump="items:${esc(s.itemId)}">
                <td>
                  <div style="display:flex;align-items:center;gap:10px">
                    ${itemSlot(s.icon, s.name, "sm")}
                    <div>
                      <strong style="color:#fff">${esc(s.name)}</strong>
                      <div class="sub-id">${esc(s.itemId)}</div>
                    </div>
                  </div>
                </td>
                <td><span class="badge">${esc(s.category)}</span></td>
                <td>×${s.amount}</td>
                <td style="color:var(--emerald);font-weight:700">$${fmtNum(s.buyVault)}</td>
                <td style="color:var(--gold-bright);font-weight:700">${s.buyCoins > 0 ? s.buyCoins + " Xu" : "—"}</td>
                <td style="color:var(--cyan)">${s.sellVault > 0 ? "$" + fmtNum(s.sellVault) : "—"}</td>
              </tr>`
              )
              .join("")}
          </tbody>
        </table>
      </div>
    `;
  }

  // --- Section 9: World, Structures & 10 Datapacks ---
  function renderWorld() {
    return `
      <div class="section-header">
        <h2>🌍 Thế Giới, Công Trình Khổng Lồ & ${DATA.meta.counts.datapacks} Datapack Sạch MC 26.3</h2>
        <p>Đã loại bỏ toàn bộ datapack cũ gây cắt chồng map phẳng. Khi bạn bước vào các đại công trình dưới đây, <strong>Boss 3D canh giữ hầm ngục</strong> sẽ tự động thức tỉnh (hồi sau ${DATA.meta.dungeonBoss["respawn-minutes"] || 30} phút).</p>
      </div>

      <div class="card" style="margin-bottom:18px">
        <h3>🧭 12 Công Trình Hùng Vĩ & Lệnh <code>/locate structure</code></h3>
        <div class="table-wrap" style="margin-top:12px">
          <table>
            <thead><tr><th>Thế Giới</th><th>Tên Công Trình</th><th>Lệnh tìm nhanh</th><th>Boss 3D Canh Giữ</th></tr></thead>
            <tbody>
              ${DATA.world.structures
                .map(
                  (st) => `
                <tr>
                  <td><span class="badge ${st.world === "Overworld" ? "emerald" : st.world === "The Nether" ? "crimson" : "purple"}">${esc(st.world)}</span></td>
                  <td><strong>${esc(st.name)}</strong></td>
                  <td>${cmdChip(st.command)}</td>
                  <td>
                    <div style="display:flex;flex-wrap:wrap;gap:5px">
                      ${st.bosses.map((bid) => `<button class="copy-btn" data-jump="bosses:${esc(bid)}" type="button">${esc(bid)}</button>`).join("")}
                    </div>
                  </td>
                </tr>`
                )
                .join("")}
            </tbody>
          </table>
        </div>
      </div>

      <div class="card">
        <h3>📦 Danh Sách 10 Datapack Chuẩn Paper 26.3 (0 Xung Đột)</h3>
        <div class="table-wrap" style="margin-top:12px">
          <table>
            <thead><tr><th>Tên File Datapack</th><th>Thế Giới</th><th>Dung Lượng</th><th>Mô Tả</th></tr></thead>
            <tbody>
              ${DATA.world.datapacks
                .map(
                  (dp) => `
                <tr>
                  <td><code>${esc(dp.filename)}</code></td>
                  <td><span class="badge cyan">${esc(dp.dimension)}</span></td>
                  <td>${fmtNum(dp.sizeKB)} KB</td>
                  <td style="font-size:0.81rem;color:var(--text-muted)">${esc(dp.description)}</td>
                </tr>`
                )
                .join("")}
            </tbody>
          </table>
        </div>
      </div>
    `;
  }

  // --- Section 10: Commands & Keybinds ---
  function renderCommands() {
    const c = DATA.commands;
    return `
      <div class="section-header">
        <h2>⌨ Bảng Tra Cứu Lệnh & Phím Tắt Toàn Tập</h2>
        <p>Bấm nút <strong>Copy</strong> để sao chép nhanh lệnh dán thẳng vào khung chat hoặc Console server.</p>
      </div>

      <div class="card" style="margin-bottom:18px">
        <h3>🎮 Phím Tắt & Thao Tác Chuột</h3>
        <div class="table-wrap" style="margin-top:10px">
          <table>
            <thead><tr><th>Thao tác</th><th>Công dụng</th></tr></thead>
            <tbody>
              ${c.keybinds.map((k) => `<tr><td><strong style="color:var(--gold-bright)">${esc(k.key)}</strong></td><td>${esc(k.action)}</td></tr>`).join("")}
            </tbody>
          </table>
        </div>
      </div>

      <div class="grid-2">
        <div class="card">
          <h3>👤 Lệnh Dành Cho Người Chơi</h3>
          <div class="table-wrap" style="margin-top:10px">
            <table>
              <thead><tr><th>Lệnh</th><th>Chức năng</th></tr></thead>
              <tbody>
                ${c.player.map((p) => `<tr><td>${cmdChip(p.cmd)}</td><td style="font-size:0.83rem">${esc(p.desc)}</td></tr>`).join("")}
              </tbody>
            </table>
          </div>
        </div>

        <div class="card">
          <h3>👑 Lệnh Admin / Vận Hành Server</h3>
          <div class="table-wrap" style="margin-top:10px">
            <table>
              <thead><tr><th>Lệnh</th><th>Chức năng</th></tr></thead>
              <tbody>
                ${c.admin.map((a) => `<tr><td>${cmdChip(a.cmd)}</td><td style="font-size:0.83rem">${esc(a.desc)}</td></tr>`).join("")}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    `;
  }

  // --- Render Dispatcher ---
  function renderMain() {
    const root = document.getElementById("appContent");
    const renderers = {
      overview: renderOverview,
      quests: renderQuests,
      origins: renderOrigins,
      elements: renderElements,
      bosses: renderBosses,
      items: renderItems,
      mechanics: renderMechanics,
      shop: renderShop,
      world: renderWorld,
      commands: renderCommands,
    };
    root.innerHTML = (renderers[state.section] || renderOverview)();
    bindSectionEvents();
  }

  function bindSectionEvents() {
    // Quest filters
    const qs = document.getElementById("questSearchInput");
    if (qs) qs.addEventListener("input", (e) => { state.questQuery = e.target.value; renderMain(); focusBack("questSearchInput", e.target.selectionStart); });
    document.querySelectorAll("[data-qbranch]").forEach((btn) =>
      btn.addEventListener("click", () => { state.questBranch = btn.dataset.qbranch; renderMain(); })
    );

    // Elements Calculator
    const cAtk = document.getElementById("calcAtkSelect");
    const cMode = document.getElementById("calcModeSelect");
    const cDefB = document.getElementById("calcDefBossSelect");
    const cDefE = document.getElementById("calcDefElemSelect");
    if (cAtk) cAtk.addEventListener("change", (e) => { state.calcAtk = e.target.value; document.getElementById("calcOutput").innerHTML = renderCalcResult(); });
    if (cMode) cMode.addEventListener("change", (e) => { state.calcTargetMode = e.target.value; renderMain(); });
    if (cDefB) cDefB.addEventListener("change", (e) => { state.calcDefBoss = e.target.value; document.getElementById("calcOutput").innerHTML = renderCalcResult(); });
    if (cDefE) cDefE.addEventListener("change", (e) => { state.calcDefElem = e.target.value; document.getElementById("calcOutput").innerHTML = renderCalcResult(); });

    // Boss filters
    const bs = document.getElementById("bossSearchInput");
    const be = document.getElementById("bossElemFilter");
    if (bs) bs.addEventListener("input", (e) => { state.bossQuery = e.target.value; renderMain(); focusBack("bossSearchInput", e.target.selectionStart); });
    if (be) be.addEventListener("change", (e) => { state.bossElement = e.target.value; renderMain(); });
    document.querySelectorAll("[data-btype]").forEach((btn) =>
      btn.addEventListener("click", () => { state.bossType = btn.dataset.btype; renderMain(); })
    );

    // Item filters
    const is = document.getElementById("itemSearchInput");
    const ifl = document.getElementById("itemFlagSelect");
    if (is) is.addEventListener("input", (e) => { state.itemQuery = e.target.value; renderMain(); focusBack("itemSearchInput", e.target.selectionStart); });
    if (ifl) ifl.addEventListener("change", (e) => { state.itemFlag = e.target.value; renderMain(); });
    document.querySelectorAll("[data-icat]").forEach((btn) =>
      btn.addEventListener("click", () => { state.itemCategory = btn.dataset.icat; renderMain(); })
    );

    // Shop filters & sort
    const ss = document.getElementById("shopSearchInput");
    const sc = document.getElementById("shopCatSelect");
    if (ss) ss.addEventListener("input", (e) => { state.shopQuery = e.target.value; renderMain(); focusBack("shopSearchInput", e.target.selectionStart); });
    if (sc) sc.addEventListener("change", (e) => { state.shopCategory = e.target.value; renderMain(); });
    document.querySelectorAll("th[data-sort]").forEach((th) =>
      th.addEventListener("click", () => {
        const col = th.dataset.sort;
        state.shopSort = state.shopSort.col === col ? { col, asc: !state.shopSort.asc } : { col, asc: true };
        renderMain();
      })
    );
  }

  function focusBack(id, pos) {
    const el = document.getElementById(id);
    if (el) {
      el.focus();
      if (typeof pos === "number") el.setSelectionRange(pos, pos);
    }
  }

  // --- Global Search Index & Modal ---
  function buildSearchResults(query) {
    const q = query.trim().toLowerCase();
    const res = [];
    if (!q) {
      // Quick suggestions
      return [
        { type: "Rồng The End", title: DATA.stellarityDragon.name, sub: "Tọa độ đặt 4 End Crystal & lệnh sửa bàn thờ", jump: "bosses:stellarity-dragon", icon: "" },
        { type: "Boss Cuối", title: "Chúa Tể Vô Tận", sub: "2,400 HP • 3 Giai đoạn • Rơi Huy Hiệu Vô Tận", jump: "bosses:ET_EndlessOverlord", icon: "assets/icons/et_summon_overlord.png" },
        { type: "Vật phẩm", title: "Ngọc Luân Hồi Tộc & Hệ", sub: "Đổi Chủng Tộc Origins & Hệ Ngũ Hành MU", jump: "items:et_orb_rebirth", icon: "assets/icons/et_orb_rebirth.png" },
        { type: "Bảng Giá", title: "Vô Tận Lữ Quán (52 món)", sub: "Tra giá mua Vault, Xu & giá bán lại", jump: "shop", icon: "assets/icons/et_coin.png" },
      ];
    }

    DATA.bosses.forEach((b) => {
      if (b.name.toLowerCase().includes(q) || b.id.toLowerCase().includes(q)) {
        res.push({ type: "Boss", title: b.name, sub: `${fmtNum(b.hp)} HP • ${elemInfo(b.element).name} • ${b.id}`, jump: `bosses:${b.id}`, icon: b.summonIcon || b.helmetIcon });
      }
    });
    if ("rồng ender dragon stellarity crystal bàn thờ".split(" ").some((k) => q.includes(k) || k.includes(q))) {
      res.push({ type: "Boss The End", title: DATA.stellarityDragon.name, sub: "Đặt 4 End Crystal ở ±4 + /function stellarity:_cmd/fix_dragon_altar", jump: "bosses:stellarity-dragon", icon: "" });
    }
    DATA.items.forEach((it) => {
      if (it.name.toLowerCase().includes(q) || it.id.toLowerCase().includes(q) || it.lore.some((l) => l.toLowerCase().includes(q))) {
        res.push({ type: it.category, title: it.name, sub: `${it.id}${it.weaponSkill ? " • Có kỹ năng Mana" : ""}`, jump: `items:${it.id}`, icon: it.icon });
      }
    });
    DATA.origins.forEach((o) => {
      if (o.name.toLowerCase().includes(q) || o.activeName.toLowerCase().includes(q) || o.powers.some((p) => p.toLowerCase().includes(q))) {
        res.push({ type: "Chủng Tộc", title: `${o.emoji} ${o.name}`, sub: `Shift+F: ${o.activeName}`, jump: `origins:${o.id}`, icon: "" });
      }
    });
    DATA.chapters.forEach((ch) => {
      ch.quests.forEach((qu) => {
        if (qu.title.toLowerCase().includes(q) || ch.title.toLowerCase().includes(q)) {
          res.push({ type: "Nhiệm Vụ", title: qu.title, sub: ch.title, jump: `quests:${qu.id}`, icon: "" });
        }
      });
    });
    DATA.world.structures.forEach((st) => {
      if (st.name.toLowerCase().includes(q) || st.command.toLowerCase().includes(q)) {
        res.push({ type: "Công Trình", title: st.name, sub: `${st.world} • ${st.command}`, jump: "world", icon: "" });
      }
    });
    [...DATA.commands.player, ...DATA.commands.admin].forEach((c) => {
      if (c.cmd.toLowerCase().includes(q) || c.desc.toLowerCase().includes(q)) {
        res.push({ type: "Lệnh", title: c.cmd, sub: c.desc, jump: "commands", icon: "" });
      }
    });

    return res.slice(0, 32);
  }

  function openSearch() {
    const modal = document.getElementById("searchModal");
    modal.classList.add("open");
    const inp = document.getElementById("globalSearchInput");
    inp.value = "";
    renderSearchResults("");
    setTimeout(() => inp.focus(), 40);
  }

  function closeSearch() {
    document.getElementById("searchModal").classList.remove("open");
  }

  function renderSearchResults(q) {
    const box = document.getElementById("globalSearchResults");
    const list = buildSearchResults(q);
    if (!list.length) {
      box.innerHTML = '<div style="padding:18px;text-align:center;color:var(--text-muted)">Không tìm thấy kết quả phù hợp.</div>';
      return;
    }
    box.innerHTML = list
      .map(
        (r) => `
      <div class="search-result" data-search-jump="${esc(r.jump)}">
        ${itemSlot(r.icon, r.title, "sm")}
        <div style="flex:1;min-width:0">
          <div style="font-weight:700;color:#fff">${esc(r.title)}</div>
          <div style="font-size:0.8rem;color:var(--text-muted);white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${esc(r.sub)}</div>
        </div>
        <span class="badge gold">${esc(r.type)}</span>
      </div>`
      )
      .join("");
  }

  // --- Mobile Sidebar Helpers ---
  function closeSidebarMobile() {
    document.getElementById("sidebar").classList.remove("open");
    document.getElementById("sidebarScrim").classList.remove("open");
  }

  // --- Global Delegated Listeners ---
  document.addEventListener("click", (e) => {
    const copyBtn = e.target.closest("[data-copy]");
    if (copyBtn) {
      e.stopPropagation();
      copyText(copyBtn.dataset.copy);
      return;
    }
    const navBtn = e.target.closest("[data-nav]");
    if (navBtn) {
      navigate(navBtn.dataset.nav);
      return;
    }
    const jumpEl = e.target.closest("[data-jump]");
    if (jumpEl) {
      const [sec, hi] = jumpEl.dataset.jump.split(":");
      navigate(sec, hi || null);
      return;
    }
    const sRes = e.target.closest("[data-search-jump]");
    if (sRes) {
      const [sec, hi] = sRes.dataset.searchJump.split(":");
      closeSearch();
      navigate(sec, hi || null);
    }
  });

  document.getElementById("menuToggle").addEventListener("click", () => {
    document.getElementById("sidebar").classList.toggle("open");
    document.getElementById("sidebarScrim").classList.toggle("open");
  });
  document.getElementById("sidebarScrim").addEventListener("click", closeSidebarMobile);
  document.getElementById("searchTrigger").addEventListener("click", openSearch);
  document.getElementById("closeSearchBtn").addEventListener("click", closeSearch);
  document.getElementById("searchModal").addEventListener("click", (e) => {
    if (e.target.id === "searchModal") closeSearch();
  });
  document.getElementById("globalSearchInput").addEventListener("input", (e) => renderSearchResults(e.target.value));

  document.addEventListener("keydown", (e) => {
    if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "k") {
      e.preventDefault();
      openSearch();
    } else if (e.key === "Escape") {
      closeSearch();
    }
  });

  window.addEventListener("hashchange", () => {
    parseHash();
    renderNav();
    renderMain();
  });

  // --- Boot ---
  parseHash();
  renderNav();
  renderMain();
})();
