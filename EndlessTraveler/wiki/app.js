/* ==========================================================================
   EndlessTraveler Wiki — Dark Fantasy Encyclopedia Engine (Wiki.gg Style)
   ========================================================================== */
(function () {
  "use strict";

  const DATA = window.ET_WIKI_DATA;
  if (!DATA) {
    document.getElementById("appContent").innerHTML =
      '<div class="callout warn"><h4>Không tải được data.js</h4><p>Hãy đảm bảo file <code>data.js</code> nằm cùng thư mục với <code>index.html</code>.</p></div>';
    return;
  }

  const NAV_GROUPS = [
    {
      label: "Điều Hướng",
      items: [
        { id: "portal", label: "Trang Chính", badge: "Portal" },
        { id: "guide", label: "Cẩm Nang Tân Thủ", badge: "Hướng dẫn" },
      ],
    },
    {
      label: "EndlessTraveler",
      items: [
        { id: "items", label: "Kho Trang Bị & Chế Tạo", badge: `${DATA.meta.counts.recipes} CT` },
        { id: "tierlist", label: "Xếp Hạng Vũ Khí & Nâng Cấp", badge: "Tier S+" },
        { id: "bosses", label: "18 Đại Thủ Lĩnh", badge: DATA.meta.counts.bosses },
        { id: "origins", label: "9 Chủng Tộc Origins", badge: DATA.meta.counts.origins },
        { id: "elements", label: "Ngũ Hành MU & Luân Hồi", badge: "5 Hệ" },
        { id: "quests", label: "Cốt Truyện & Nhiệm Vụ", badge: DATA.meta.counts.quests },
        { id: "mechanics", label: "Chiến Đấu · Rèn · Nấu · Pet", badge: "RPG" },
        { id: "shop", label: "Vô Tận Lữ Quán", badge: DATA.meta.counts.shop },
      ],
    },
    {
      label: "5 Bộ Datapack",
      items: [
        { id: "dp_stellarity", label: "Stellarity (The End)", badge: "24 Biome" },
        { id: "dp_incendium", label: "Incendium (Nether)", badge: "8 Biome" },
        { id: "dp_terralith", label: "Terralith (Overworld)", badge: "95+ Biome" },
        { id: "dp_dnt", label: "Dungeons & Taverns", badge: "100+ HM" },
        { id: "dp_structory", label: "Structory: Towers", badge: "21 Tháp" },
      ],
    },
    {
      label: "Tham Khảo",
      items: [{ id: "sources", label: "Nguồn Wiki Chính Thức", badge: "Credits" }],
    },
  ];

  const ALL_SECTIONS = NAV_GROUPS.flatMap((g) => g.items);

  const state = {
    section: "portal",
    globalQuery: "",
    searchGroup: "ALL",
    itemCategory: "ALL",
    itemFilter: "ALL",
    itemQuery: "",
    bossQuery: "",
    bossElement: "ALL",
    questBranch: "ALL",
    questQuery: "",
    shopQuery: "",
    shopCategory: "ALL",
    shopSort: { col: "buyVault", asc: true },
    tierFilter: "ALL",
    tierSource: "ALL",
    biomeQuery: "",
    calcAtk: "WATER",
    calcMode: "BOSS",
    calcDefBoss: DATA.bosses[0]?.id || "ET_FireDragon",
    calcDefElem: "FIRE",
  };

  try {
    const savedTheme = localStorage.getItem("et_wiki_theme");
    if (savedTheme === "light" || savedTheme === "dark") {
      document.documentElement.setAttribute("data-theme", savedTheme);
    }
  } catch (_) {}

  const esc = (v) =>
    String(v ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");

  const fmt = (n) => {
    const x = Number(n || 0);
    return Number.isInteger(x) ? x.toLocaleString("vi-VN") : x.toLocaleString("vi-VN", { maximumFractionDigits: 1 });
  };

  const elemInfo = (id) => DATA.elements.list.find((e) => e.id === id) || DATA.elements.list[DATA.elements.list.length - 1];
  const elemBadge = (id) => {
    const e = elemInfo(id);
    return `<span class="badge el-${esc(e.id)}">${e.emoji} ${esc(e.name)}</span>`;
  };

  function itemSlot(icon, alt, size = "") {
    if (!icon) return `<div class="item-slot ${size}"><span>✦</span></div>`;
    return `<div class="item-slot ${size}"><img class="px-icon" src="${esc(icon)}" alt="${esc(alt)}" /></div>`;
  }

  function renderGallery(gallery) {
    if (!gallery || !gallery.length) return "";
    return `
      <div class="wiki-gallery">
        ${gallery
          .map(
            (g) => `
          <figure class="gallery-card" style="margin:0" data-lightbox-src="${esc(g.src)}" data-lightbox-caption="${esc(g.caption)}">
            <img src="${esc(g.src)}" alt="${esc(g.caption)}" loading="lazy" />
            <figcaption class="gallery-caption">${esc(g.caption)}</figcaption>
          </figure>`
          )
          .join("")}
      </div>`;
  }

  function renderCraftingGui(recipe, resultIcon, resultName) {
    if (!recipe) return "";
    const unlockNote = recipe.unlockQuestTitle
      ? `<div class="mc-unlock-note">📜 Mở khóa sau nhiệm vụ: <strong>${esc(recipe.unlockQuestTitle)}</strong>${recipe.unlockChapterTitle ? ` · <span>${esc(recipe.unlockChapterTitle)}</span>` : ""}</div>`
      : "";
    return `
      <div>
        <div class="mc-craft-wrap" title="Công thức Bàn Chế Tạo (mở khóa theo cốt truyện)">
          <div class="mc-grid-3x3">
            ${recipe.grid
              .map((cell) =>
                cell
                  ? `<div class="mc-slot filled" data-tip="${esc(cell.name)}" title="${esc(cell.name)}">${
                      cell.icon
                        ? `<img class="px-icon mc-ing-img" src="${esc(cell.icon)}" alt="${esc(cell.name)}" />`
                        : `<span style="color:${esc(cell.color)}">${esc(cell.short)}</span>`
                    }</div>`
                  : `<div class="mc-slot"></div>`
              )
              .join("")}
          </div>
          <div class="mc-arrow">➔</div>
          <div class="mc-slot out" data-tip="${esc(resultName)}" title="${esc(resultName)}">
            ${resultIcon ? `<img class="px-icon" src="${esc(resultIcon)}" width="38" height="38" alt="${esc(resultName)}" />` : "✦"}
            ${recipe.outputAmount > 1 ? `<span class="mc-count-badge">${recipe.outputAmount}</span>` : ""}
          </div>
        </div>
        ${unlockNote}
      </div>`;
  }

  function breadcrumbs(label) {
    return `<div class="wiki-breadcrumbs"><a href="#portal" data-nav="portal">Trang Chính</a> <span>›</span> <span>${esc(label)}</span></div>`;
  }

  function renderNavboxAndFooter() {
    return `
      <div class="wiki-navbox">
        <div class="wiki-navbox-head">Bách Khoa Toàn Thư EndlessTraveler &amp; 5 Bộ Datapack</div>
        <div class="wiki-navbox-row">
          <div class="wiki-navbox-key">EndlessTraveler RPG</div>
          <div class="wiki-navbox-val">
            <a href="#items" data-nav="items">Kho Trang Bị &amp; 19 Công Thức</a>
            <a href="#bosses" data-nav="bosses">18 Đại Thủ Lĩnh</a>
            <a href="#origins" data-nav="origins">9 Chủng Tộc Origins</a>
            <a href="#elements" data-nav="elements">Ngũ Hành MU</a>
            <a href="#quests" data-nav="quests">39 Nhiệm Vụ</a>
            <a href="#mechanics" data-nav="mechanics">Chiến Đấu · Rèn · Nấu · Pet</a>
            <a href="#shop" data-nav="shop">Vô Tận Lữ Quán</a>
          </div>
        </div>
        <div class="wiki-navbox-row">
          <div class="wiki-navbox-key">5 Bộ Datapack</div>
          <div class="wiki-navbox-val">
            <a href="#dp_stellarity" data-nav="dp_stellarity">Stellarity (The End)</a>
            <a href="#dp_incendium" data-nav="dp_incendium">Incendium (The Nether)</a>
            <a href="#dp_terralith" data-nav="dp_terralith">Terralith (Overworld)</a>
            <a href="#dp_dnt" data-nav="dp_dnt">Dungeons &amp; Taverns + 5 Overhauls</a>
            <a href="#dp_structory" data-nav="dp_structory">Structory: Towers</a>
          </div>
        </div>
      </div>

      <footer class="wiki-sources-footer">
        <strong>Nguồn Dữ Liệu Chính Thức:</strong>
        Đối chiếu trực tiếp từ <a href="https://prismaticshards.wiki.gg/wiki/Stellarity" target="_blank" rel="noopener">Prismatic Shards Wiki (Stellarity)</a>,
        <a href="https://stardustlabs.miraheze.org/wiki/Main_Page" target="_blank" rel="noopener">Stardust Labs Miraheze Wiki (Terralith · Incendium · Structory)</a>,
        <a href="https://modrinth.com/datapack/dungeons-and-taverns" target="_blank" rel="noopener">NovaWostra (Dungeons &amp; Taverns)</a>
        và dữ liệu thực tế của EndlessTraveler v${esc(DATA.meta.version)}.
        <a href="#sources" data-nav="sources" style="margin-left:6px">Xem trang Nguồn &amp; Credits →</a>
      </footer>`;
  }

  // --- Navigation ---
  function navigate(sectionId) {
    if (sectionId !== "search" && !ALL_SECTIONS.some((s) => s.id === sectionId)) sectionId = "portal";
    state.section = sectionId;
    window.location.hash = sectionId === "search" && state.globalQuery.trim()
      ? `search?q=${encodeURIComponent(state.globalQuery.trim())}`
      : sectionId;
    renderNav();
    renderMain();
    closeSidebarMobile();
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  function renderNav() {
    document.getElementById("navList").innerHTML = NAV_GROUPS.map(
      (g) => `
      <div class="rail-box" style="margin-bottom:8px">
        <div class="rail-box-head">${esc(g.label)}</div>
        <div class="rail-links">
          ${g.items
            .map(
              (s) => `
            <button class="nav-item ${state.section === s.id ? "active" : ""}" data-nav="${s.id}" type="button">
              <span>${esc(s.label)}</span>
              <span class="nav-badge">${esc(s.badge)}</span>
            </button>`
            )
            .join("")}
        </div>
      </div>`
    ).join("");

    const tabArt = document.getElementById("tabArticle");
    const tabRec = document.getElementById("tabRecipes");
    const tabSrc = document.getElementById("tabSources");
    if (tabArt && tabRec && tabSrc) {
      const currentLabel = state.section === "search"
        ? "Kết Quả Tìm Kiếm"
        : (ALL_SECTIONS.find((s) => s.id === state.section)?.label || "Trang Chính");
      tabArt.textContent = state.section === "portal" ? "Trang Chính" : currentLabel;
      tabArt.setAttribute("data-nav", state.section);
      tabArt.classList.toggle("active", state.section !== "items" && state.section !== "sources");
      tabRec.classList.toggle("active", state.section === "items");
      tabSrc.classList.toggle("active", state.section === "sources");
    }
  }

  // --- Page 1: Portal (Prismatic Shards Wiki.gg Architecture) ---
  function renderPortal() {
    const c = DATA.meta.counts;
    const w = DATA.datapackWikis;
    const sampleRecipes = ["et_orb_rebirth", "et_spellbook_fire", "et_backpack", "et_shield_medusa"];

    const contentTiles = [
      { nav: "items", icon: "assets/icons/et_greatsword_endless.png", title: "Trang Bị & Chế Tạo", sub: `${c.items} món · ${c.recipes} CT` },
      { nav: "bosses", icon: "assets/icons/et_summon_firedragon.png", title: "Đại Thủ Lĩnh", sub: `${c.bosses} Boss 3D` },
      { nav: "origins", icon: "assets/icons/et_orb_rebirth.png", title: "Chủng Tộc Origins", sub: `${c.origins} Huyết thống` },
      { nav: "elements", icon: "assets/icons/et_spellbook_fire.png", title: "Ngũ Hành MU", sub: "5 Hệ khắc chế" },
      { nav: "quests", icon: "assets/icons/et_handbook.png", title: "Cốt Truyện", sub: `${c.quests} Nhiệm vụ` },
      { nav: "mechanics", icon: "assets/icons/et_backpack.png", title: "Rèn · Nấu · Pet", sub: "Cơ chế RPG" },
      { nav: "shop", icon: "assets/icons/et_coin.png", title: "Vô Tận Lữ Quán", sub: `${c.shop} Mặt hàng` },
    ];

    const packCards = [
      { nav: "dp_stellarity", logo: w.stellarity.media.logo, title: "Stellarity (The End)", sub: "24 Biome · Rồng Rework · Empress · Altar" },
      { nav: "dp_incendium", logo: w.incendium.media.logo, title: "Incendium (Nether)", sub: "8 Biome 3D · Forbidden Castle · Inferno" },
      { nav: "dp_terralith", logo: w.terralith.media.logo, title: "Terralith (Overworld)", sub: "95+ Quần xã · Đảo bay · Hang tinh thể" },
      { nav: "dp_dnt", logo: w.dnt.media.logo, title: "Dungeons & Taverns", sub: "100+ Hầm ngục · 5 Overhauls · 14 Phù phép" },
      { nav: "dp_structory", logo: w.structory_towers.media.logo, title: "Structory: Towers", sub: "21 Ngọn tháp trải dài 3 chiều không gian" },
      { nav: "guide", logo: "assets/icons/et_guide_book.png", title: "Cẩm Nang Tân Thủ", sub: "Thao tác, Resource Pack & Bắt đầu nhanh" },
    ];

    const portalHighlights = [
      w.stellarity.media.gallery[0],
      w.terralith.media.gallery[0],
      w.incendium.media.gallery[0],
      w.dnt.media.gallery[0],
    ].filter(Boolean);

    return `
      ${breadcrumbs("Trang Chính")}
      <div class="wiki-title-bar">
        <div>
          <h1>EndlessTraveler Wiki</h1>
          <p class="wiki-subtitle">Bách khoa toàn thư dành cho người chơi — tổng hợp plugin EndlessTraveler v${esc(DATA.meta.version)} và 5 bộ Datapack chính thức.</p>
        </div>
      </div>

      <section class="portal-banner">
        <h2 class="hero-wordmark">ENDLESSTRAVELER</h2>
        <div class="hero-ornament"></div>
        <p>Thế giới nhập vai 100% Minecraft Vanilla Client: khám phá hơn <strong>125 quần xã sinh học mới</strong> trên khắp Overworld – Nether – The End, chinh phục <strong>${c.bosses} Đại Thủ Lĩnh</strong>, rèn <strong>${c.items} trang bị</strong> với <strong>${c.recipes} công thức Bàn Chế Tạo</strong> mở khóa theo từng chặng cốt truyện.</p>
        <div class="portal-platform-links">
          <button type="button" data-nav="guide">Cẩm Nang Tân Thủ</button>
          <span>·</span>
          <a href="https://prismaticshards.wiki.gg/wiki/Stellarity" target="_blank" rel="noopener">Prismatic Shards Wiki ↗</a>
          <span>·</span>
          <a href="https://stardustlabs.miraheze.org/wiki/Main_Page" target="_blank" rel="noopener">Stardust Labs Wiki ↗</a>
          <span>·</span>
          <a href="https://modrinth.com/datapack/dungeons-and-taverns" target="_blank" rel="noopener">NovaWostra Modrinth ↗</a>
        </div>
      </section>

      <div class="wiki-section-bar">Nội Dung Chính</div>
      <div class="content-strip">
        ${contentTiles
          .map(
            (t) => `
          <div class="content-tile" data-nav="${t.nav}">
            <div class="content-tile-img">
              <img class="px-icon" src="${esc(t.icon)}" alt="${esc(t.title)}" loading="lazy" />
            </div>
            <div>
              <div class="content-tile-title">${esc(t.title)}</div>
              <div class="content-tile-sub">${esc(t.sub)}</div>
            </div>
          </div>`
          )
          .join("")}
      </div>

      <div class="portal-lower-grid">
        <div>
          <div class="wiki-section-bar">Câu Hỏi Thường Gặp</div>
          <div class="faq-list">
            <div class="faq-item">
              <div class="faq-q">Tại sao một số vật phẩm The End chưa hiện hình ảnh?</div>
              <p class="faq-a">Hãy bật tùy chọn chấp nhận <strong>Server Resource Pack</strong> khi vào máy chủ (tích hợp sẵn <code>Stellarity-6.0.1-RP</code> &amp; gói hình ảnh EndlessTraveler).</p>
            </div>
            <div class="faq-item">
              <div class="faq-q">Làm sao chế tạo vật phẩm riêng của EndlessTraveler?</div>
              <p class="faq-a">Mỗi món trong <strong>${c.recipes} công thức</strong> được mở khóa dần trong Sách Công Thức của <strong>Bàn Chế Tạo</strong> ngay sau khi bạn hoàn thành nhiệm vụ cốt truyện tương ứng.</p>
            </div>
            <div class="faq-item">
              <div class="faq-q">Làm sao triệu hồi lại Rồng Ender trong Stellarity?</div>
              <p class="faq-a">Lấy 4 End Crystal tại rương <code>(7, 60, 0)</code> ở đảo trung tâm The End và đặt lên đúng 4 trụ Bedrock phát sáng <code>(±4, 62, 0)</code> và <code>(0, 62, ±4)</code>.</p>
            </div>
            <div class="faq-item">
              <div class="faq-q">Có thể đổi Chủng Tộc hoặc Hệ Ngũ Hành sau này không?</div>
              <p class="faq-a">Có! Hãy chế tạo <strong>Ngọc Luân Hồi</strong> tại Bàn Chế Tạo (hoặc mua ở Vô Tận Lữ Quán) rồi bấm Chuột phải để chọn lại Tộc và quay Hệ Ngũ Hành.</p>
            </div>
          </div>
        </div>

        <div>
          <div class="wiki-section-bar">Các Bộ Datapack Tích Hợp</div>
          <div class="packs-grid">
            ${packCards
              .map(
                (p) => `
              <div class="pack-tile" data-nav="${p.nav}">
                <img class="pack-logo sm" src="${esc(p.logo)}" alt="${esc(p.title)}" loading="lazy" />
                <div class="pack-tile-meta">
                  <div class="pack-tile-title">${esc(p.title)}</div>
                  <div class="pack-tile-sub">${esc(p.sub)}</div>
                </div>
              </div>`
              )
              .join("")}
          </div>
        </div>
      </div>

      <div class="wiki-section-bar">Ảnh Thực Tế Trong Game — Thế Giới &amp; Công Trình</div>
      ${renderGallery(portalHighlights)}

      <div class="wiki-section-bar">Công Thức Bàn Chế Tạo Nổi Bật (Mở Khóa Theo Cốt Truyện)</div>
      <div class="grid-2">
        ${sampleRecipes
          .map((rid) => {
            const it = DATA.items.find((x) => x.id === rid);
            if (!it || !it.recipe) return "";
            return `
              <div class="card clickable" data-open-item="${esc(it.id)}">
                <div style="font-weight:700;color:var(--gold-bright);margin-bottom:8px">${esc(it.name)}</div>
                ${renderCraftingGui(it.recipe, it.icon, it.name)}
              </div>`;
          })
          .join("")}
      </div>`;
  }

  // --- Page 2: Items & 21 Crafting Recipes ---
  function renderItems() {
    const cats = ["ALL", ...new Set(DATA.items.map((i) => i.category))];
    const q = state.itemQuery.trim().toLowerCase();
    const filtered = DATA.items.filter((it) => {
      if (state.itemCategory !== "ALL" && it.category !== state.itemCategory) return false;
      if (state.itemFilter === "CRAFTABLE" && !it.recipe) return false;
      if (state.itemFilter === "SKILL" && !it.weaponSkill && !it.spells) return false;
      if (state.itemFilter === "SOULBOUND" && !it.soulbound) return false;
      if (q && !it.name.toLowerCase().includes(q) && !it.lore.some((l) => l.toLowerCase().includes(q))) return false;
      return true;
    });

    return `
      ${breadcrumbs("Kho Trang Bị & Bàn Chế Tạo")}
      <div class="wiki-title-bar">
        <div>
          <h1>Kho ${DATA.meta.counts.items} Trang Bị &amp; ${DATA.meta.counts.recipes} Công Thức Bàn Chế Tạo</h1>
          <p class="wiki-subtitle">Từng công thức trong 21 món dưới đây <strong>tự động mở khóa trong Sách Công Thức</strong> ngay khi bạn hoàn thành nhiệm vụ cốt truyện tương ứng. Nhấn vào từng vật phẩm để xem chi tiết.</p>
        </div>
      </div>

      <div class="filter-bar">
        <input class="filter-input" id="itemSearchInput" type="search" placeholder="Tìm tên trang bị, công thức, kỹ năng hoặc công dụng..." value="${esc(state.itemQuery)}" />
        <select class="filter-select" id="itemFlagSelect">
          <option value="ALL" ${state.itemFilter === "ALL" ? "selected" : ""}>Mọi vật phẩm (${DATA.items.length})</option>
          <option value="CRAFTABLE" ${state.itemFilter === "CRAFTABLE" ? "selected" : ""}>Có Công Thức Bàn Chế Tạo (${DATA.meta.counts.recipes})</option>
          <option value="SKILL" ${state.itemFilter === "SKILL" ? "selected" : ""}>Có Kỹ Năng / Sách Phép</option>
          <option value="SOULBOUND" ${state.itemFilter === "SOULBOUND" ? "selected" : ""}>Linh Hồn Gắn Kết (Không mất khi chết)</option>
        </select>
        <div class="tab-pills">
          ${cats.map((c) => `<button class="tab-btn ${state.itemCategory === c ? "active" : ""}" data-icat="${esc(c)}" type="button">${c === "ALL" ? "Tất cả" : esc(c)}</button>`).join("")}
        </div>
      </div>

      <div class="grid-3">
        ${filtered
          .map((it) => {
            const dmg = it.attributes.find((a) => a.attribute === "ATTACK_DAMAGE");
            return `
            <div class="card clickable" data-open-item="${esc(it.id)}">
              <div class="card-title-row">
                ${itemSlot(it.icon, it.name)}
                <div style="flex:1;min-width:0">
                  <h3>${esc(it.name)}</h3>
                  <div class="badge-row">
                    <span class="badge">${esc(it.category)}</span>
                    ${it.recipe ? '<span class="badge emerald">Chế tạo được</span>' : ""}
                    ${it.soulbound ? '<span class="badge steel">Soulbound</span>' : ""}
                    ${dmg ? `<span class="badge crimson">+${dmg.amount} ST</span>` : ""}
                  </div>
                </div>
              </div>
              <div style="font-size:0.81rem;color:var(--text-muted)">${it.lore.slice(0, 2).map(esc).join("<br>")}</div>
              ${it.recipe ? `<div style="margin-top:10px">${renderCraftingGui(it.recipe, it.icon, it.name)}</div>` : ""}
              <div style="margin-top:8px;font-size:0.75rem;color:var(--link)">Xem bài viết chi tiết →</div>
            </div>`;
          })
          .join("")}
      </div>`;
  }

  // --- Page 3: 18 Bosses ---
  function renderBosses() {
    const q = state.bossQuery.trim().toLowerCase();
    const list = DATA.bosses.filter((b) => {
      if (state.bossElement !== "ALL" && b.element !== state.bossElement) return false;
      if (q && !b.name.toLowerCase().includes(q) && !b.drops.some((d) => d.name.toLowerCase().includes(q))) return false;
      return true;
    });

    return `
      ${breadcrumbs("18 Đại Thủ Lĩnh (Boss)")}
      <div class="wiki-title-bar">
        <div>
          <h1>Bách Khoa ${DATA.meta.counts.bosses} Đại Thủ Lĩnh</h1>
          <p class="wiki-subtitle">Mua <strong>Bản Đồ Du Hành Thủ Lĩnh</strong> tại <strong>Vô Tận Lữ Quán (/et shop)</strong> để dò tọa độ công trình đúng cốt truyện, sau đó dâng lễ vật &amp; Mana (chuột phải Bản Đồ hoặc <code>/et ritual</code>) ngay tại công trình để thức tỉnh Boss.</p>
        </div>
      </div>

      <div class="filter-bar">
        <input class="filter-input" id="bossSearchInput" type="search" placeholder="Tìm tên Boss hoặc vật phẩm rơi..." value="${esc(state.bossQuery)}" />
        <select class="filter-select" id="bossElemFilter">
          <option value="ALL">Mọi Hệ Ngũ Hành</option>
          ${DATA.elements.list.filter((e) => e.id !== "NONE").map((e) => `<option value="${e.id}" ${state.bossElement === e.id ? "selected" : ""}>${e.emoji} ${esc(e.name)}</option>`).join("")}
        </select>
      </div>

      <div class="grid-2">
        ${list
          .map(
            (b) => `
          <div class="card clickable" data-open-boss="${esc(b.id)}">
            <div class="card-title-row">
              ${itemSlot(b.summonIcon || b.helmetIcon || b.weaponIcon, b.name, "lg")}
              <div style="flex:1;min-width:0">
                <h3>${esc(b.name)}</h3>
                <div class="badge-row">
                  ${elemBadge(b.element)}
                  <span class="badge crimson">${fmt(b.hp)} HP</span>
                  <span class="badge gold">${b.damage} ST</span>
                  <span class="badge">${b.armor} Giáp</span>
                  ${b.isWorldBoss ? '<span class="badge steel">World Boss</span>' : ""}
                </div>
              </div>
            </div>
            <div class="lore-box"><strong>Chiêu thức:</strong><ul class="clean">${b.skills.map((s) => `<li>${esc(s)}</li>`).join("")}</ul></div>
            <div style="margin-top:8px;font-size:0.81rem;color:var(--text-muted)"><strong>Xuất hiện tại:</strong> ${b.dungeonStructures.map(esc).join(" · ")}</div>
            ${b.ritual ? `<div style="margin-top:5px;font-size:0.81rem;color:var(--gold-bright)"><strong>Nghi thức triệu hồi:</strong> ${esc(b.ritual)}</div>` : ""}
            <div style="margin-top:8px;display:flex;flex-wrap:wrap;gap:5px">
              ${b.drops
                .filter((d) => d.type === "custom")
                .map((d) => `<span class="badge gold">${d.amount}× ${esc(d.name)} (${d.chancePct}%)</span>`)
                .join("")}
            </div>
          </div>`
          )
          .join("")}
      </div>`;
  }

  // --- Page 4: Origins ---
  function renderOrigins() {
    return `
      ${breadcrumbs("9 Chủng Tộc (Origins)")}
      <div class="wiki-title-bar">
        <div>
          <h1>9 Chủng Tộc Huyết Thống (Origins)</h1>
          <p class="wiki-subtitle">Chọn miễn phí khi vào thế giới. Nhấn <code>Shift + F</code> để kích hoạt kỹ năng chủ động và có thể đổi tộc bằng <strong>Ngọc Luân Hồi</strong>.</p>
        </div>
      </div>
      <div class="grid-3">
        ${DATA.origins
          .map(
            (o) => `
          <div class="card">
            <div class="card-title-row">
              <div class="item-slot" style="font-size:1.35rem">${o.emoji}</div>
              <div><h3>${esc(o.name)}</h3></div>
            </div>
            <div style="font-size:0.78rem;font-weight:700;color:var(--emerald)">ĐIỂM MẠNH</div>
            <ul class="clean">${o.powers.map((p) => `<li>${esc(p)}</li>`).join("")}</ul>
            <div style="font-size:0.78rem;font-weight:700;color:var(--crimson);margin-top:8px">ĐIỂM YẾU</div>
            <ul class="clean">${o.weaknesses.map((w) => `<li>${esc(w)}</li>`).join("")}</ul>
            <div class="lore-box">
              <strong style="color:var(--gold-bright)">Shift+F — ${esc(o.activeName)}</strong> (${o.activeMana} Mana · ${o.activeCooldown}s)<br>
              ${esc(o.activeDesc)}
            </div>
          </div>`
          )
          .join("")}
      </div>`;
  }

  // --- Page 5: Elements ---
  function renderCalcResult() {
    const atk = elemInfo(state.calcAtk);
    let defElemId = state.calcDefElem;
    let label = `Mục tiêu Hệ ${elemInfo(defElemId).name}`;
    if (state.calcMode === "BOSS") {
      const b = DATA.bosses.find((x) => x.id === state.calcDefBoss) || DATA.bosses[0];
      defElemId = b.element;
      label = `${b.name} (${elemInfo(defElemId).name})`;
    }
    const outPct = Math.round((DATA.elements.matrix[atk.id]?.[defElemId] ?? 1) * 100);
    const inPct = Math.round((DATA.elements.matrix[defElemId]?.[atk.id] ?? 1) * 100);
    return `
      <div class="lore-box" style="display:flex;flex-wrap:wrap;justify-content:space-between;gap:14px;align-items:center;margin-top:12px">
        <div>
          <div>${atk.emoji} <strong>${esc(atk.name)}</strong> ➔ <strong>${esc(label)}</strong></div>
          <div style="font-size:1.55rem;font-weight:800;color:${outPct >= 110 ? "var(--emerald)" : outPct <= 90 ? "var(--crimson)" : "var(--gold-bright)"}">${outPct}% Sát Thương Gây Ra</div>
        </div>
        <div>
          <div>Sát thương nhận lại: <strong style="color:${inPct >= 110 ? "var(--crimson)" : "var(--steel)"}">${inPct}%</strong></div>
          <div class="sub-id">Khắc chế hiệu quả nhất: ${DATA.elements.list.filter((e) => e.id !== "NONE" && DATA.elements.matrix[e.id][defElemId] >= 1.1).map((e) => `${e.emoji} ${e.name} (${Math.round(DATA.elements.matrix[e.id][defElemId] * 100)}%)`).join(", ")}</div>
        </div>
      </div>`;
  }

  function renderElements() {
    const playable = DATA.elements.list.filter((e) => e.id !== "NONE");
    const orb = DATA.items.find((x) => x.id === "et_orb_rebirth");
    return `
      ${breadcrumbs("Ngũ Hành MU & Ngọc Luân Hồi")}
      <div class="wiki-title-bar">
        <div>
          <h1>Hệ Thống Ngũ Hành MU Online &amp; Ngọc Luân Hồi</h1>
          <p class="wiki-subtitle">5 Hệ nguyên tố (Hỏa · Thủy · Thổ · Phong · Bóng Tối) tạo ma trận khắc chế <strong>80% – 120% sát thương</strong> khi giao chiến.</p>
        </div>
      </div>

      <div class="card" style="margin-bottom:16px">
        <h3>Máy Tính Tương Khắc Trực Tiếp</h3>
        <div class="grid-3" style="margin-top:10px">
          <select class="filter-select" id="calcAtkSelect">${playable.map((e) => `<option value="${e.id}" ${state.calcAtk === e.id ? "selected" : ""}>Hệ của bạn: ${e.emoji} ${esc(e.name)}</option>`).join("")}</select>
          <select class="filter-select" id="calcModeSelect"><option value="BOSS" ${state.calcMode === "BOSS" ? "selected" : ""}>Đối đầu Boss</option><option value="ELEM" ${state.calcMode === "ELEM" ? "selected" : ""}>Đối đầu theo Hệ</option></select>
          ${
            state.calcMode === "BOSS"
              ? `<select class="filter-select" id="calcDefBossSelect">${DATA.bosses.map((b) => `<option value="${b.id}" ${state.calcDefBoss === b.id ? "selected" : ""}>${esc(b.name)} [${elemInfo(b.element).name}]</option>`).join("")}</select>`
              : `<select class="filter-select" id="calcDefElemSelect">${DATA.elements.list.map((e) => `<option value="${e.id}" ${state.calcDefElem === e.id ? "selected" : ""}>${e.emoji} ${esc(e.name)}</option>`).join("")}</select>`
          }
        </div>
        <div id="calcOutput">${renderCalcResult()}</div>
      </div>

      <div class="table-wrap" style="margin-bottom:18px">
        <table>
          <thead><tr><th>Tấn Công \ Phòng Thủ</th>${DATA.elements.list.map((d) => `<th style="text-align:center">${d.emoji} ${esc(d.name)}</th>`).join("")}</tr></thead>
          <tbody>
            ${playable
              .map(
                (atk) => `<tr><td><strong>${atk.emoji} ${esc(atk.name)}</strong><div class="sub-id">${esc(atk.passive)}</div></td>${DATA.elements.list
                  .map((def) => {
                    const p = Math.round(DATA.elements.matrix[atk.id][def.id] * 100);
                    const cls = p >= 120 ? "mx-good" : p >= 110 ? "mx-ok" : p <= 80 ? "mx-bad" : p <= 90 ? "mx-meh" : "mx-neutral";
                    return `<td class="${cls}">${p}%</td>`;
                  })
                  .join("")}</tr>`
              )
              .join("")}
          </tbody>
        </table>
      </div>

      <div class="card">
        <h3>Chế Tạo Ngọc Luân Hồi (Đổi Chủng Tộc &amp; Đổi Hệ Ngũ Hành)</h3>
        <p style="font-size:0.86rem;color:var(--text-muted)">Công thức tự động mở khóa sẵn trong Sách Công Thức ở Bàn Chế Tạo. Chế tạo xong bấm <strong>Chuột phải</strong> để kích hoạt.</p>
        ${renderCraftingGui(DATA.elements.rebirthRecipe, orb?.icon, orb?.name || "Ngọc Luân Hồi")}
      </div>`;
  }

  // --- Page 6: Quests ---
  function renderQuests() {
    const q = state.questQuery.trim().toLowerCase();
    const list = DATA.chapters.filter((ch) => {
      if (state.questBranch !== "ALL" && ch.branch !== state.questBranch) return false;
      if (!q) return true;
      return ch.title.toLowerCase().includes(q) || ch.quests.some((qu) => qu.title.toLowerCase().includes(q) || qu.description.some((d) => d.toLowerCase().includes(q)));
    });
    return `
      ${breadcrumbs("Cốt Truyện & 39 Nhiệm Vụ")}
      <div class="wiki-title-bar">
        <div>
          <h1>Cốt Truyện Vô Tận Giới &amp; ${DATA.meta.counts.quests} Nhiệm Vụ</h1>
          <p class="wiki-subtitle">Theo dõi tiến trình trực tiếp từ <strong>Sổ Tay Lữ Khách</strong> theo 3 nhánh: Tuyến Chính (MAIN), Chiến Đấu (COMBAT) và Sinh Tồn (LEISURE).</p>
        </div>
      </div>

      <div class="filter-bar">
        <input class="filter-input" id="questSearchInput" type="search" placeholder="Tìm chương, nhiệm vụ hoặc vật phẩm thưởng..." value="${esc(state.questQuery)}" />
        <div class="tab-pills">
          ${[["ALL", "Tất cả"], ["MAIN", "Tuyến Chính"], ["COMBAT", "Chiến Đấu"], ["LEISURE", "Sinh Tồn"]]
            .map(([k, l]) => `<button class="tab-btn ${state.questBranch === k ? "active" : ""}" data-qbranch="${k}" type="button">${l}</button>`)
            .join("")}
        </div>
      </div>

      ${list
        .map(
          (ch) => `
        <div class="card" style="margin-bottom:14px">
          <div style="display:flex;justify-content:space-between;flex-wrap:wrap;gap:8px;border-bottom:1px solid var(--border);padding-bottom:8px;margin-bottom:10px">
            <div>
              <span class="badge gold">${esc(ch.branch)} · #${ch.order}</span>
              ${ch.unlockedByDefault ? '<span class="badge emerald">Mở mặc định</span>' : `<span class="badge">Mở sau: ${esc(ch.prerequisiteChapter)}</span>`}
              <h3 style="margin-top:5px">${esc(ch.title)}</h3>
              <div class="sub-id">${esc(ch.subtitle)}</div>
            </div>
          </div>
          ${ch.lore.length ? `<div class="lore-box" style="margin-bottom:10px">${ch.lore.map(esc).join("<br>")}</div>` : ""}
          <div class="grid-3">
            ${ch.quests
              .map(
                (qu) => `
              <div class="lore-box" style="margin:0">
                <strong style="color:var(--text)">${esc(qu.title)}</strong>
                <div style="margin:4px 0">${qu.description.map(esc).join("<br>")}</div>
                <div class="badge-row">
                  ${qu.rewards.vault ? `<span class="badge emerald">+$${fmt(qu.rewards.vault)}</span>` : ""}
                  ${qu.rewards.coins ? `<span class="badge gold">+${qu.rewards.coins} Xu</span>` : ""}
                  ${qu.rewards.xp ? `<span class="badge steel">+${fmt(qu.rewards.xp)} XP</span>` : ""}
                  ${qu.rewards.title ? `<span class="badge burgundy">${esc(qu.rewards.title)}</span>` : ""}
                </div>
                ${
                  qu.rewards.items.length
                    ? `<div style="display:flex;flex-wrap:wrap;gap:5px;margin-top:5px">${qu.rewards.items.map((ri) => `<button class="pill-btn" data-open-item="${esc(ri.itemId)}" type="button">${ri.amount}× ${esc(ri.name)}</button>`).join("")}</div>`
                    : ""
                }
              </div>`
              )
              .join("")}
          </div>
        </div>`
        )
        .join("")}`;
  }

  // --- Page 7: Mechanics ---
  function renderMechanics() {
    const m = DATA.mechanics;
    return `
      ${breadcrumbs("Chiến Đấu, Lò Rèn, Nấu Ăn & Pet")}
      <div class="wiki-title-bar">
        <div><h1>Cơ Chế RPG: Chiến Đấu, Lò Rèn, Nồi Nấu &amp; Đồng Hành</h1></div>
      </div>

      <div class="grid-2" style="margin-bottom:16px">
        <div class="card">
          <h3>Better Combat — Combo 3 Đòn</h3>
          <ul class="clean">${m.combat.combo.map((c) => `<li><strong>${esc(c.step)} (${esc(c.multiplier)}):</strong> ${esc(c.desc)}</li>`).join("")}</ul>
        </div>
        <div class="card">
          <h3>Phản Đòn Khiên (Parry)</h3>
          <p style="font-size:0.84rem;color:var(--text-muted)">${esc(m.combat.parry.window)} → <strong>${esc(m.combat.parry.damageReduction)}</strong> &amp; hồi <strong style="color:var(--steel)">${esc(m.combat.parry.manaGain)}</strong></p>
          <ul class="clean">${m.combat.parry.shields.map((s) => `<li><strong>${esc(s.name)}:</strong> Phản ${esc(s.reflect)} — ${esc(s.bonus)}</li>`).join("")}</ul>
        </div>
      </div>

      <h2 class="wiki-h2">Bảng Cường Hóa Lò Rèn (+1 đến +10, Không Vỡ Đồ)</h2>
      <div class="table-wrap" style="margin-bottom:18px">
        <table>
          <thead><tr><th>Cấp</th><th>Đá Tinh Luyện</th><th>Tiền Vault</th><th>Xu Lữ Khách</th><th>Tỷ Lệ</th><th>+ST Cận Chiến</th><th>+Sức Mạnh Phép</th></tr></thead>
          <tbody>
            ${m.forge.map((r) => `<tr><td><strong>+${r.targetLevel}</strong></td><td>${r.stones}</td><td>$${fmt(r.vault)}</td><td>${r.coins || "—"}</td><td><span class="badge ${r.chancePct === 100 ? "emerald" : r.chancePct >= 65 ? "gold" : "crimson"}">${r.chancePct}%</span></td><td>+${r.bonusMeleeDmg}</td><td>+${r.bonusSpellPct}%</td></tr>`).join("")}
          </tbody>
        </table>
      </div>

      <h2 class="wiki-h2">5 Món Nồi Nấu Lữ Khách</h2>
      <div class="grid-3" style="margin-bottom:18px">
        ${m.cooking
          .map(
            (r) => `
          <div class="card clickable" data-open-item="${esc(r.resultItemId)}">
            <div class="card-title-row">${itemSlot(r.icon, r.name, "sm")}<div><h3>${esc(r.name)}</h3></div></div>
            <div style="font-size:0.82rem;color:var(--emerald)">${r.effects.map(esc).join("<br>")}</div>
            <ul class="clean">${r.ingredients.map((ig) => `<li>${ig.amount}× ${esc(ig.name)}</li>`).join("")}</ul>
          </div>`
          )
          .join("")}
      </div>

      <h2 class="wiki-h2">4 Bạn Đồng Hành (Pet — Có Máu Thực &amp; Cooldown ${m.pets.respawnCooldownSec}s)</h2>
      <ul class="clean" style="margin-bottom:10px">${m.pets.rules.map((x) => `<li>${esc(x)}</li>`).join("")}<li><strong>Nâng cấp (Lv.1–5):</strong> ${esc(m.pets.upgradeFormula)}</li></ul>
      <div class="grid-2" style="margin-bottom:18px">
        ${m.pets.list
          .map(
            (p) => `
          <div class="card">
            <div style="display:flex;justify-content:space-between;align-items:center"><h3>${esc(p.name)}</h3><span class="badge gold">Mua: $${fmt(p.buyVault)} + ${p.buyCoins} Xu</span></div>
            <p style="font-size:0.84rem;color:var(--text-muted);margin:6px 0">${esc(p.abilityDetail)}</p>
            <div class="badge-row">${p.hpByLevel.map((h, i) => `<span class="badge crimson">Lv.${i + 1}: ${h} HP</span>`).join("")}</div>
          </div>`
          )
          .join("")}
      </div>

      <h2 class="wiki-h2">Câu Cá, Rương Vực Sâu &amp; Tiện Ích</h2>
      <div class="grid-2">
        <div class="card">
          <h3>Tỷ Lệ Câu Cá &amp; Thảo Dược</h3>
          <ul class="clean">${m.fishing.rates.map((f) => `<li><strong>${esc(f.name)} (${esc(f.chance)}):</strong> ${esc(f.condition)}</li>`).join("")}</ul>
          <div class="lore-box">${esc(m.fishing.abyssChestLoot)}</div>
        </div>
        <div class="card">
          <h3>Tiện Ích Sinh Tồn</h3>
          <ul class="clean">${m.utilities.map((u) => `<li><strong>${esc(u.name)}:</strong> ${esc(u.desc)}</li>`).join("")}</ul>
        </div>
      </div>`;
  }

  // --- Page 8: Shop ---
  function renderShop() {
    const cats = ["ALL", ...new Set(DATA.shop.map((s) => s.category))];
    const q = state.shopQuery.trim().toLowerCase();
    const list = DATA.shop
      .filter((s) => (state.shopCategory === "ALL" || s.category === state.shopCategory) && (!q || s.name.toLowerCase().includes(q)))
      .sort((a, b) => {
        const va = a[state.shopSort.col], vb = b[state.shopSort.col];
        return typeof va === "string" ? (state.shopSort.asc ? va.localeCompare(vb) : vb.localeCompare(va)) : (state.shopSort.asc ? va - vb : vb - va);
      });
    return `
      ${breadcrumbs("Vô Tận Lữ Quán")}
      <div class="wiki-title-bar"><div><h1>Vô Tận Lữ Quán — Bảng Giá ${DATA.meta.counts.shop} Mặt Hàng</h1><p class="wiki-subtitle">Mở trong <strong>Sổ Tay Lữ Khách</strong> để giao dịch bằng Tiền Vault &amp; Xu Lữ Khách.</p></div></div>
      <div class="filter-bar">
        <input class="filter-input" id="shopSearchInput" type="search" placeholder="Tìm mặt hàng..." value="${esc(state.shopQuery)}" />
        <select class="filter-select" id="shopCatSelect">${cats.map((c) => `<option value="${esc(c)}" ${state.shopCategory === c ? "selected" : ""}>${c === "ALL" ? "Tất cả phân loại" : esc(c)}</option>`).join("")}</select>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th class="sortable" data-sort="name">Vật Phẩm</th><th>Loại</th><th>SL</th><th class="sortable" data-sort="buyVault">Mua (Vault)</th><th class="sortable" data-sort="buyCoins">Mua (Xu)</th><th class="sortable" data-sort="sellVault">Bán Lại</th></tr></thead>
          <tbody>
            ${list
              .map(
                (s) => `
              <tr class="clickable" data-open-item="${esc(s.itemId)}">
                <td><div style="display:flex;align-items:center;gap:9px">${itemSlot(s.icon, s.name, "sm")}<strong>${esc(s.name)}</strong></div></td>
                <td><span class="badge">${esc(s.category)}</span></td>
                <td>×${s.amount}</td>
                <td style="color:var(--emerald);font-weight:700">${s.buyVault > 0 ? "$" + fmt(s.buyVault) : '<span style="color:var(--text-muted);font-weight:400">Chỉ thu mua</span>'}</td>
                <td style="color:var(--gold-bright);font-weight:700">${s.buyCoins > 0 ? s.buyCoins + " Xu" : "—"}</td>
                <td style="color:var(--steel)">${s.sellVault > 0 ? "$" + fmt(s.sellVault) : "—"}</td>
              </tr>`
              )
              .join("")}
          </tbody>
        </table>
      </div>`;
  }

  // --- Datapack Page: Stellarity ---
  function renderStellarity() {
    const dp = DATA.datapackWikis.stellarity;
    return `
      ${breadcrumbs("Datapack Wiki › Stellarity")}
      <div class="wiki-title-bar">
        <div>
          <h1>${esc(dp.name)}</h1>
          <p class="wiki-subtitle">${esc(dp.subtitle)} · Nguồn: <a href="${esc(dp.sourceUrl)}" target="_blank" rel="noopener">${esc(dp.sourceName)}</a></p>
        </div>
      </div>

      <div class="wiki-article-layout">
        <div>
          <p>${esc(dp.overview)}</p>

          <div class="wiki-toc">
            <div class="wiki-toc-title">Mục Lục</div>
            <ol>
              <li>Hình Ảnh Thực Tế (Modrinth Gallery)</li>
              <li>Quần Xã Sinh Học The End (24 Biomes)</li>
              <li>Boss &amp; Cuộc Chiến Chính</li>
              <li>Cơ Chế Đặc Trưng (Altar · Void Fishing · Cauldron)</li>
              <li>Công Trình &amp; Phù Phép Mới</li>
              <li>Kho Vật Phẩm Tiêu Biểu (${dp.featuredItems.length} món)</li>
            </ol>
          </div>

          <h2 class="wiki-h2">1. Hình Ảnh Thực Tế Trong Game</h2>
          ${renderGallery(dp.media.gallery)}

          <h2 class="wiki-h2">2. Quần Xã Sinh Học (24 Biomes)</h2>
          <div class="grid-2">
            ${Object.entries(dp.biomeGroups)
              .map(
                ([grp, list]) => `
              <div class="card">
                <h3>${esc(grp)}</h3>
                <div class="badge-row" style="margin-top:8px">${list.map((b) => `<span class="badge burgundy">${esc(b.name)}</span>`).join("")}</div>
              </div>`
              )
              .join("")}
          </div>

          <h2 class="wiki-h2">3. Boss &amp; Sinh Vật Huyền Thoại</h2>
          <div class="callout burgundy">
            <h4>Lưu Ý Triệu Hồi Rồng Ender (Đã Vá Lỗi Trên Server)</h4>
            <p style="margin:0;font-size:0.86rem">Bàn thờ tại tâm đảo <code>(0, 61, 0)</code> sử dụng rương tiếp tế ở <code>(7, 60, 0)</code> chứa sẵn 4 End Crystal. Hãy đặt 4 End Crystal lên đúng <strong>4 trụ Bedrock ±4</strong>: <code>(4,62,0)</code>, <code>(-4,62,0)</code>, <code>(0,62,4)</code>, <code>(0,62,-4)</code>.</p>
          </div>
          ${dp.bosses
            .map(
              (b) => `
            <div class="card" style="margin-bottom:12px">
              <div style="display:flex;justify-content:space-between;flex-wrap:wrap;gap:6px"><h3>${esc(b.name)}</h3><span class="badge burgundy">${esc(b.location)}</span></div>
              <p style="font-size:0.86rem;margin:6px 0">${esc(b.desc)}</p>
              <div class="lore-box"><strong>Cách gặp / Triệu hồi:</strong> ${esc(b.howToSummon)}<br><strong>Chiến lợi phẩm:</strong> ${b.drops.map(esc).join(" · ")}</div>
            </div>`
            )
            .join("")}

          <h2 class="wiki-h2">4. Cơ Chế Chế Tạo &amp; Câu Cá Độc Quyền</h2>
          <div class="grid-3">
            ${dp.mechanics.map((m) => `<div class="card"><h3>${esc(m.name)}</h3><p style="font-size:0.83rem;color:var(--text-muted);margin:6px 0 0">${esc(m.desc)}</p></div>`).join("")}
          </div>

          <h2 class="wiki-h2">5. Công Trình &amp; ${dp.enchantments.length} Phù Phép Mới</h2>
          <div class="grid-2" style="margin-bottom:12px">
            ${dp.structures.map((s) => `<div class="lore-box" style="margin:0"><strong>${esc(s.name)}:</strong> ${esc(s.desc)}</div>`).join("")}
          </div>
          <div class="table-wrap">
            <table>
              <thead><tr><th>Phù Phép</th><th>Mô Tả Chính Thức (EN)</th><th>Giải Nghĩa Tiếng Việt</th></tr></thead>
              <tbody>${dp.enchantments.map((e) => `<tr><td><strong>${esc(e.name)}</strong></td><td class="sub-id">${esc(e.enDesc)}</td><td>${esc(e.viDesc)}</td></tr>`).join("")}</tbody>
            </table>
          </div>

          <h2 class="wiki-h2">6. Kho Trang Bị &amp; Vật Phẩm Tiêu Biểu (${dp.featuredItems.length} món)</h2>
          <div class="grid-3">
            ${dp.featuredItems
              .map(
                (it) => `
              <div class="card" style="display:flex;gap:10px;align-items:flex-start">
                ${itemSlot(it.icon, it.name)}
                <div>
                  <strong style="font-size:0.91rem;color:var(--gold-bright)">${esc(it.name)}</strong>
                  <div class="badge-row"><span class="badge burgundy">${esc(it.category)}</span></div>
                  <div style="font-size:0.79rem;color:var(--text-muted);margin-top:4px">${esc(it.desc)}</div>
                </div>
              </div>`
              )
              .join("")}
          </div>
        </div>

        <aside class="wiki-infobox">
          <div class="infobox-banner">${esc(dp.name)}</div>
          <div class="infobox-emblem">
            <img class="pack-logo" src="${esc(dp.media.logo)}" alt="${esc(dp.name)}" />
            <div class="sub-id">Prismatic Shards Project</div>
          </div>
          <table class="infobox-table">
            ${Object.entries(dp.infobox).map(([k, v]) => `<tr><th>${esc(k)}</th><td>${esc(v)}</td></tr>`).join("")}
            <tr><th>Nguồn Wiki</th><td><a href="${esc(dp.sourceUrl)}" target="_blank" rel="noopener">${esc(dp.sourceName)}</a></td></tr>
          </table>
        </aside>
      </div>`;
  }

  // --- Datapack Page: Incendium ---
  function renderIncendium() {
    const dp = DATA.datapackWikis.incendium;
    return `
      ${breadcrumbs("Datapack Wiki › Incendium")}
      <div class="wiki-title-bar"><div><h1>${esc(dp.name)}</h1><p class="wiki-subtitle">${esc(dp.subtitle)} · Nguồn: <a href="${esc(dp.sourceUrl)}" target="_blank" rel="noopener">${esc(dp.sourceName)}</a></p></div></div>
      <div class="wiki-article-layout">
        <div>
          <p>${esc(dp.overview)}</p>
          <h2 class="wiki-h2">1. Hình Ảnh Thực Tế Trong Game</h2>
          ${renderGallery(dp.media.gallery)}

          <h2 class="wiki-h2">2. 8 Quần Xã Địa Ngục 3D</h2>
          <div class="grid-2">${dp.biomes.map((b) => `<div class="card"><h3>${esc(b.name)}</h3><p style="font-size:0.83rem;color:var(--text-muted);margin:5px 0 0">${esc(b.desc)}</p></div>`).join("")}</div>

          <h2 class="wiki-h2">3. Trùm Cuối: ${esc(dp.boss.name)}</h2>
          <div class="callout warn">
            <h4>${esc(dp.boss.name)} (${esc(dp.boss.location)})</h4>
            <p style="margin:0 0 6px;font-size:0.85rem">${esc(dp.boss.desc)}</p>
            <div style="font-size:0.84rem"><strong>Cách triệu hồi:</strong> ${esc(dp.boss.howToSummon)}<br><strong>Phần thưởng:</strong> ${dp.boss.drops.map(esc).join(" · ")}</div>
          </div>

          <h2 class="wiki-h2">4. 9 Công Trình Hùng Vĩ</h2>
          <div class="grid-2">${dp.structures.map((s) => `<div class="card"><h3>${esc(s.name)}</h3><span class="badge gold">${esc(s.biome)}</span><p style="font-size:0.83rem;color:var(--text-muted);margin:6px 0 0">${esc(s.desc)}</p></div>`).join("")}</div>

          <h2 class="wiki-h2">5. Thánh Vật &amp; Vũ Khí Huyền Thoại</h2>
          <div class="grid-2">${dp.artifacts.map((a) => `<div class="lore-box" style="margin:0"><strong>${esc(a.name)}</strong> <span class="badge crimson">${esc(a.source)}</span><div style="margin-top:4px">${esc(a.desc)}</div></div>`).join("")}</div>
        </div>
        <aside class="wiki-infobox">
          <div class="infobox-banner">${esc(dp.name)}</div>
          <div class="infobox-emblem">
            <img class="pack-logo" src="${esc(dp.media.logo)}" alt="${esc(dp.name)}" />
            <div class="sub-id">Stardust Labs Nether Expansion</div>
          </div>
          <table class="infobox-table">
            ${Object.entries(dp.infobox).map(([k, v]) => `<tr><th>${esc(k)}</th><td>${esc(v)}</td></tr>`).join("")}
            <tr><th>Nguồn Wiki</th><td><a href="${esc(dp.sourceUrl)}" target="_blank" rel="noopener">${esc(dp.sourceName)}</a></td></tr>
          </table>
        </aside>
      </div>`;
  }

  // --- Datapack Page: Terralith ---
  function renderTerralith() {
    const dp = DATA.datapackWikis.terralith;
    const q = state.biomeQuery.trim().toLowerCase();
    return `
      ${breadcrumbs("Datapack Wiki › Terralith")}
      <div class="wiki-title-bar"><div><h1>${esc(dp.name)}</h1><p class="wiki-subtitle">${esc(dp.subtitle)} · Nguồn: <a href="${esc(dp.sourceUrl)}" target="_blank" rel="noopener">${esc(dp.sourceName)}</a></p></div></div>
      <div class="wiki-article-layout">
        <div>
          <p>${esc(dp.overview)}</p>
          <h2 class="wiki-h2">1. Hình Ảnh Thực Tế Trong Game</h2>
          ${renderGallery(dp.media.gallery)}

          <h2 class="wiki-h2">2. Công Trình Nổi Bật</h2>
          <div class="grid-2">${dp.structures.map((s) => `<div class="card"><h3>${esc(s.name)}</h3><p style="font-size:0.83rem;color:var(--text-muted);margin:5px 0 0">${esc(s.desc)}</p></div>`).join("")}</div>

          <h2 class="wiki-h2">3. Tra Cứu Toàn Bộ Quần Xã Sinh Học</h2>
          <div class="filter-bar"><input class="filter-input" id="biomeSearchInput" type="search" placeholder="Lọc nhanh tên Biome (ví dụ: Sakura, Skylands, Canyon, Cave...)" value="${esc(state.biomeQuery)}" /></div>
          <div class="grid-2">
            ${Object.entries(dp.biomeGroups)
              .map(([grp, list]) => {
                const sub = q ? list.filter((b) => b.toLowerCase().includes(q)) : list;
                if (!sub.length) return "";
                return `<div class="card"><h3>${esc(grp)} (${sub.length})</h3><div class="badge-row" style="margin-top:8px">${sub.map((b) => `<span class="badge emerald">${esc(b)}</span>`).join("")}</div></div>`;
              })
              .join("")}
          </div>
        </div>
        <aside class="wiki-infobox">
          <div class="infobox-banner">${esc(dp.name)}</div>
          <div class="infobox-emblem">
            <img class="pack-logo" src="${esc(dp.media.logo)}" alt="${esc(dp.name)}" />
            <div class="sub-id">Stardust Labs Overworld</div>
          </div>
          <table class="infobox-table">
            ${Object.entries(dp.infobox).map(([k, v]) => `<tr><th>${esc(k)}</th><td>${esc(v)}</td></tr>`).join("")}
            <tr><th>Nguồn Wiki</th><td><a href="${esc(dp.sourceUrl)}" target="_blank" rel="noopener">${esc(dp.sourceName)}</a></td></tr>
          </table>
        </aside>
      </div>`;
  }

  // --- Datapack Page: Dungeons & Taverns ---
  function renderDnT() {
    const dp = DATA.datapackWikis.dnt;
    return `
      ${breadcrumbs("Datapack Wiki › Dungeons & Taverns")}
      <div class="wiki-title-bar"><div><h1>${esc(dp.name)}</h1><p class="wiki-subtitle">${esc(dp.subtitle)} · Nguồn: <a href="${esc(dp.sourceUrl)}" target="_blank" rel="noopener">${esc(dp.sourceName)}</a></p></div></div>
      <div class="wiki-article-layout">
        <div>
          <p>${esc(dp.overview)}</p>
          <h2 class="wiki-h2">1. Hình Ảnh Thực Tế Trong Game</h2>
          ${renderGallery(dp.media.gallery)}

          <h2 class="wiki-h2">2. Quán Rượu &amp; Hầm Ngục Tiêu Biểu</h2>
          <div class="grid-2">${dp.structures.map((s) => `<div class="card"><div style="display:flex;justify-content:space-between;gap:6px"><h3>${esc(s.name)}</h3><span class="badge steel">${esc(s.dim)}</span></div><p style="font-size:0.83rem;color:var(--text-muted);margin:6px 0 0">${esc(s.desc)}</p></div>`).join("")}</div>

          <h2 class="wiki-h2">3. 5 Gói Làm Lại Công Trình Vanilla (Structure Overhauls)</h2>
          <div class="grid-2">${dp.overhauls.map((o) => `<div class="lore-box" style="margin:0"><strong style="color:var(--gold-bright)">${esc(o.name)}</strong><div style="margin-top:4px">${esc(o.desc)}</div></div>`).join("")}</div>

          <h2 class="wiki-h2">4. ${dp.enchantments.length} Phù Phép Độc Quyền</h2>
          <div class="table-wrap">
            <table>
              <thead><tr><th>Phù Phép</th><th>Cấp Tối Đa</th><th>Trang Bị Hỗ Trợ</th><th>Công Dụng Chi Tiết</th></tr></thead>
              <tbody>${dp.enchantments.map((e) => `<tr><td><strong>${esc(e.name)}</strong></td><td><span class="badge gold">Lv.${e.maxLevel}</span></td><td><code>${esc(e.supported || "Tùy chọn")}</code></td><td>${esc(e.viDesc)}</td></tr>`).join("")}</tbody>
            </table>
          </div>
        </div>
        <aside class="wiki-infobox">
          <div class="infobox-banner">Dungeons &amp; Taverns</div>
          <div class="infobox-emblem">
            <img class="pack-logo" src="${esc(dp.media.logo)}" alt="${esc(dp.name)}" />
            <div class="sub-id">NovaWostra Collection</div>
          </div>
          <table class="infobox-table">
            ${Object.entries(dp.infobox).map(([k, v]) => `<tr><th>${esc(k)}</th><td>${esc(v)}</td></tr>`).join("")}
            <tr><th>Nguồn Wiki</th><td><a href="${esc(dp.sourceUrl)}" target="_blank" rel="noopener">${esc(dp.sourceName)}</a></td></tr>
          </table>
        </aside>
      </div>`;
  }

  // --- Datapack Page: Structory Towers ---
  function renderStructory() {
    const dp = DATA.datapackWikis.structory_towers;
    const dims = ["Overworld", "The Nether", "The End"];
    return `
      ${breadcrumbs("Datapack Wiki › Structory: Towers")}
      <div class="wiki-title-bar"><div><h1>${esc(dp.name)}</h1><p class="wiki-subtitle">${esc(dp.subtitle)} · Nguồn: <a href="${esc(dp.sourceUrl)}" target="_blank" rel="noopener">${esc(dp.sourceName)}</a></p></div></div>
      <div class="wiki-article-layout">
        <div>
          <p>${esc(dp.overview)}</p>
          <h2 class="wiki-h2">1. Hình Ảnh Thực Tế Trong Game</h2>
          ${renderGallery(dp.media.gallery)}

          <h2 class="wiki-h2">2. Danh Sách 21 Ngọn Tháp Theo Chiều Không Gian</h2>
          <div class="grid-3">
            ${dims
              .map(
                (dim) => `
              <div class="card">
                <h3>${esc(dim)}</h3>
                <ul class="clean">${dp.towers.filter((t) => t.dim === dim).map((t) => `<li>${esc(t.name)}</li>`).join("")}</ul>
              </div>`
              )
              .join("")}
          </div>
        </div>
        <aside class="wiki-infobox">
          <div class="infobox-banner">${esc(dp.name)}</div>
          <div class="infobox-emblem">
            <img class="pack-logo" src="${esc(dp.media.logo)}" alt="${esc(dp.name)}" />
            <div class="sub-id">Stardust Labs Add-on</div>
          </div>
          <table class="infobox-table">
            ${Object.entries(dp.infobox).map(([k, v]) => `<tr><th>${esc(k)}</th><td>${esc(v)}</td></tr>`).join("")}
            <tr><th>Nguồn Wiki</th><td><a href="${esc(dp.sourceUrl)}" target="_blank" rel="noopener">${esc(dp.sourceName)}</a></td></tr>
          </table>
        </aside>
      </div>`;
  }

  // --- Player Guide & Controls (Zero Admin Commands!) ---
  function renderGuide() {
    const g = DATA.gameplayGuide;
    return `
      ${breadcrumbs("Cẩm Nang Thao Tác & Bắt Đầu")}
      <div class="wiki-title-bar"><div><h1>Cẩm Nang Thao Tác &amp; Khởi Đầu Hành Trình</h1><p class="wiki-subtitle">Dành cho 100% người chơi Minecraft Vanilla — thao tác tự nhiên bằng chuột, phím tắt &amp; Sổ Tay.</p></div></div>

      <div class="callout success">
        <h4>Vừa Vào Game Có Gì?</h4>
        <ul class="clean">
          <li>Nhận ngay <strong>Sổ Tay Vô Tận Lữ Khách</strong> &amp; <strong>Cẩm Nang 10 Trang</strong> (cả 2 đều gắn kết linh hồn — chết không rơi).</li>
          <li><strong>19 công thức chế tạo EndlessTraveler mở khóa dần theo cốt truyện</strong> vào Sách Công Thức ngay sau khi bạn nhận thưởng nhiệm vụ tương ứng!</li>
          <li>Hệ thống tự quay 1 Hệ Ngũ Hành MU và mở bảng chọn 1 trong 9 Chủng Tộc Origins.</li>
        </ul>
      </div>

      <h2 class="wiki-h2">Thao Tác Chuột &amp; Phím Tắt Cơ Bản</h2>
      <div class="table-wrap" style="margin-bottom:18px">
        <table>
          <thead><tr><th>Thao Tác</th><th>Công Dụng Trong Game</th></tr></thead>
          <tbody>${g.controls.map((c) => `<tr><td><strong>${esc(c.action)}</strong></td><td>${esc(c.desc)}</td></tr>`).join("")}</tbody>
        </table>
      </div>

      <h2 class="wiki-h2">7 Vật Phẩm Linh Hồn Gắn Kết (Không Bao Giờ Mất Khi Chết)</h2>
      <div class="grid-4" style="margin-bottom:18px">
        ${DATA.meta.soulboundItems.map((it) => `<div class="card clickable" data-open-item="${esc(it.id)}" style="display:flex;align-items:center;gap:9px">${itemSlot(it.icon, it.name, "sm")}<strong>${esc(it.name)}</strong></div>`).join("")}
      </div>

      <div class="card">
        <h3>Mẹo Sinh Tồn &amp; Cài Đặt Resource Pack</h3>
        <ul class="clean">${g.tips.map((t) => `<li>${esc(t)}</li>`).join("")}</ul>
      </div>`;
  }

  // --- Official Sources & Credits ---
  function renderSources() {
    return `
      ${breadcrumbs("Nguồn Wiki Chính Thức & Credits")}
      <div class="wiki-title-bar"><div><h1>Nguồn Tài Liệu Chính Thức &amp; Bản Quyền</h1><p class="wiki-subtitle">Toàn bộ nội dung về các bộ Datapack và hình ảnh được đối chiếu từ trang Wiki/Modrinth chính thức của từng tác giả.</p></div></div>
      <div class="grid-2">
        ${DATA.sources
          .map(
            (s) => `
          <div class="card">
            <h3>${esc(s.name)}</h3>
            <p style="font-size:0.84rem;color:var(--text-muted);margin:6px 0">${esc(s.scope)}</p>
            <a href="${esc(s.url)}" target="_blank" rel="noopener">Truy cập trang chính thức ↗</a>
          </div>`
          )
          .join("")}
      </div>`;
  }

  // --- Modals (Detail, Search, Screenshot Lightbox) ---
  function openItemModal(itemId) {
    const it = DATA.items.find((x) => x.id === itemId);
    if (!it) return;
    document.getElementById("detailTitle").textContent = it.name;
    const dmg = it.attributes.find((a) => a.attribute === "ATTACK_DAMAGE");
    document.getElementById("detailBody").innerHTML = `
      <div style="display:flex;gap:14px;align-items:center;margin-bottom:14px">
        ${itemSlot(it.icon, it.name, "lg")}
        <div>
          <h2 style="margin:0;font-size:1.25rem;color:var(--gold-bright)">${esc(it.name)}</h2>
          <div class="badge-row">
            <span class="badge burgundy">${esc(it.category)}</span>
            ${it.soulbound ? '<span class="badge steel">Soulbound</span>' : ""}
            ${dmg ? `<span class="badge crimson">+${dmg.amount} ST</span>` : ""}
          </div>
        </div>
      </div>
      ${it.lore.length ? `<div class="lore-box">${it.lore.map(esc).join("<br>")}</div>` : ""}
      ${it.weaponSkill ? `<div class="lore-box"><strong style="color:var(--gold-bright)">Kỹ Năng Chuột Phải (${it.weaponSkill.mana} Mana · ${it.weaponSkill.cooldown}s):</strong><br>${esc(it.weaponSkill.effect)}</div>` : ""}
      ${it.spells ? `<div class="lore-box"><strong>3 Bí Thuật:</strong><ul class="clean">${it.spells.map((s) => `<li><strong>${esc(s.name)}</strong> (${s.mana} Mana, ${s.cooldown}s): ${esc(s.desc)}</li>`).join("")}</ul></div>` : ""}
      ${it.recipe ? `<div style="margin-top:14px"><strong>Công Thức Bàn Chế Tạo (mở khóa theo cốt truyện):</strong><div style="margin-top:8px">${renderCraftingGui(it.recipe, it.icon, it.name)}</div><ul class="clean" style="margin-top:8px">${it.recipe.summary.map((s) => `<li>${esc(s)}</li>`).join("")}</ul></div>` : ""}
      ${it.droppedBy.length ? `<div style="margin-top:12px"><strong>Rơi Từ Boss:</strong><ul class="clean">${it.droppedBy.map((d) => `<li>${esc(d.bossName)} — ${d.amount}× (${d.chancePct}%)</li>`).join("")}</ul></div>` : ""}
      ${it.questRewards.length ? `<div style="margin-top:12px"><strong>Thưởng Nhiệm Vụ:</strong><ul class="clean">${it.questRewards.map((q) => `<li>${esc(q.chapterTitle)}: ${esc(q.questTitle)} (×${q.amount})</li>`).join("")}</ul></div>` : ""}
      ${it.shop ? `<div style="margin-top:12px"><strong>Vô Tận Lữ Quán:</strong> Mua ×${it.shop.amount} với $${fmt(it.shop.buyVault)}${it.shop.buyCoins ? ` + ${it.shop.buyCoins} Xu` : ""}${it.shop.sellVault ? ` | Bán lại: $${fmt(it.shop.sellVault)}` : ""}</div>` : ""}
    `;
    document.getElementById("detailModal").classList.add("open");
  }

  function openBossModal(bossId) {
    const b = DATA.bosses.find((x) => x.id === bossId);
    if (!b) return;
    document.getElementById("detailTitle").textContent = b.name;
    document.getElementById("detailBody").innerHTML = `
      <div style="display:flex;gap:14px;align-items:center;margin-bottom:12px">
        ${itemSlot(b.summonIcon || b.helmetIcon || b.weaponIcon, b.name, "lg")}
        <div>
          <h2 style="margin:0;color:var(--gold-bright)">${esc(b.name)}</h2>
          <div class="badge-row">${elemBadge(b.element)}<span class="badge crimson">${fmt(b.hp)} HP</span><span class="badge gold">${b.damage} ST</span><span class="badge">${b.armor} Giáp</span></div>
        </div>
      </div>
      <div class="lore-box"><strong>Chiêu thức:</strong><ul class="clean">${b.skills.map((s) => `<li>${esc(s)}</li>`).join("")}</ul></div>
      <div style="margin-top:10px"><strong>Khu vực canh giữ:</strong> ${b.dungeonStructures.map(esc).join(" · ")}</div>
      ${b.ritual ? `<div style="margin-top:8px"><strong>Nghi thức triệu hồi (tại công trình):</strong> <span style="color:var(--gold-bright)">${esc(b.ritual)}</span></div>` : ""}
      ${b.summonName ? `<div style="margin-top:6px;font-size:0.85rem;color:var(--text-muted)"><strong>Đá triệu hồi cổ (Admin/cũ):</strong> ${esc(b.summonName)}</div>` : ""}
      <div style="margin-top:12px"><strong>Toàn Bộ Vật Phẩm Rơi (+${fmt(b.expDrop)} EXP):</strong>
        <ul class="clean">${b.drops.map((d) => `<li>${d.amount}× ${esc(d.name)} (${d.chancePct}%)</li>`).join("")}</ul>
      </div>`;
    document.getElementById("detailModal").classList.add("open");
  }

  function openLightbox(src, caption) {
    document.getElementById("lightboxImg").src = src;
    document.getElementById("lightboxImg").alt = caption || "";
    document.getElementById("lightboxCaption").textContent = caption || "";
    document.getElementById("lightboxModal").classList.add("open");
  }

  // --- Cross-Wiki Accent-Insensitive + Synonym-Aware Search Engine ---
  const norm = (str) =>
    String(str ?? "")
      .normalize("NFD")
      .replace(/[\u0300-\u036f]/g, "")
      .replace(/[đĐ]/g, "d")
      .toLowerCase();

  const QUICK_CHIPS = ["Vũ khí", "Công thức", "Boss", "Rồng", "Sách phép", "Biome", "Hầm ngục", "Phù phép", "Pet"];

  const KEYWORD_GROUPS = [
    ["vu khi", "weapon", "kiem", "dai kiem", "doan dao", "thuong than", "bua", "luoi hai", "cung ten", "khien", "dinh ba", "quyen truong"],
    ["cong thuc", "che tao", "ban che tao", "craft", "recipe", "nguyen lieu"],
    ["boss", "thu linh", "trum", "dragon", "rong"],
    ["map", "ban do", "the gioi", "biome", "quan xa", "overworld", "nether", "the end"],
    ["ham nguc", "cong trinh", "cau truc", "dungeon", "structure", "thap", "lau dai", "quan ruou"],
    ["phu phep", "enchant", "enchantment"],
    ["sach phep", "phep thuat", "chieu thuc", "bi thuat", "spell", "mana"],
    ["phu kien", "curios", "nhan", "day chuyen", "vuong mien"],
    ["pet", "dong hanh", "thu cung"],
    ["lo ren", "cuong hoa", "dap do"],
    ["nau an", "thuc an", "am thuc", "cau ca"],
    ["chung toc", "origin", "ngu hanh", "luan hoi", "nhiem vu", "cot truyen", "shop", "lu quan"],
  ];

  const KEYWORD_RES = KEYWORD_GROUPS.map((grp) => ({
    joined: grp.join(" "),
    res: grp.map((kw) => new RegExp(`(?:^|\\s)${kw}(?:$|\\s)`)),
  }));

  function expandSynTerms(normText) {
    const padded = ` ${normText.replace(/[^a-z0-9]+/g, " ")} `;
    const extra = [];
    for (const grp of KEYWORD_RES) {
      if (grp.res.some((rx) => rx.test(padded))) {
        extra.push(grp.joined);
      }
    }
    return extra.join(" ");
  }

  function buildSearchIndex() {
    const idx = [];
    const push = (entry) => {
      const nTitle = norm(entry.title);
      const nCat = norm(entry.group);
      const nText = norm(`${entry.title} ${entry.sub} ${entry.tags || ""} ${entry.group}`);
      const syn = expandSynTerms(nText);
      idx.push({ ...entry, _nTitle: nTitle, _nCat: nCat, _hay: `${nText} ${syn}` });
    };

    // 1. Items & Weapons & Crafting Recipes (EndlessTraveler)
    DATA.items.forEach((it) => {
      const dmg = it.attributes.find((a) => a.attribute === "ATTACK_DAMAGE");
      const isWeaponCat = it.category.includes("Vũ Khí") || it.category.includes("Sách Phép") || !!dmg || !!it.weaponSkill;
      const tags = [
        it.category,
        isWeaponCat ? "vu khi trang bi chien dau" : "trang bi vat pham",
        it.soulbound ? "soulbound linh hon gan ket khong mat" : "",
        it.recipe ? `che tao ban che tao cong thuc mo khoa ${it.recipe.unlockQuestTitle || ""} ${it.recipe.summary.join(" ")}` : "",
        it.weaponSkill ? it.weaponSkill.effect : "",
        it.spells ? it.spells.map((s) => `${s.name} ${s.desc}`).join(" ") : "",
        it.droppedBy.map((d) => d.bossName).join(" "),
      ].join(" ");
      push({
        group: isWeaponCat ? "Vũ Khí & Trang Bị" : it.category,
        type: it.category,
        title: it.name,
        sub: it.recipe ? `Chế tạo: ${it.recipe.summary.join(", ")}` : (it.lore[0] || it.category),
        tags,
        openItem: it.id,
        itemObj: it,
        icon: it.icon,
      });
    });

    // 2. Bosses (EndlessTraveler + Stellarity + Incendium)
    DATA.bosses.forEach((b) => {
      push({
        group: "Đại Thủ Lĩnh (Boss)",
        type: "Boss EndlessTraveler",
        title: b.name,
        sub: `${fmt(b.hp)} HP · ${b.damage} ST · ${elemInfo(b.element).name} · ${b.dungeonStructures[0] || ""}`,
        tags: `boss thu linh ${b.element} ${elemInfo(b.element).name} ${b.skills.join(" ")} ${b.drops.map((d) => d.name).join(" ")} ${b.dungeonStructures.join(" ")}`,
        openBoss: b.id,
        bossObj: b,
        icon: b.summonIcon || b.helmetIcon || b.weaponIcon,
      });
    });
    DATA.datapackWikis.stellarity.bosses.forEach((sb) => {
      push({
        group: "Đại Thủ Lĩnh (Boss)",
        type: "Boss Stellarity",
        title: sb.name,
        sub: `${sb.location} · ${sb.desc}`,
        tags: `boss stellarity the end rong ${sb.howToSummon} ${sb.drops.join(" ")}`,
        nav: "dp_stellarity",
        icon: DATA.datapackWikis.stellarity.media.logo,
      });
    });
    const incBoss = DATA.datapackWikis.incendium.boss;
    push({
      group: "Đại Thủ Lĩnh (Boss)",
      type: "Boss Incendium",
      title: incBoss.name,
      sub: `${incBoss.location} · ${incBoss.desc}`,
      tags: `boss incendium nether ${incBoss.howToSummon} ${incBoss.drops.join(" ")}`,
      nav: "dp_incendium",
      icon: DATA.datapackWikis.incendium.media.logo,
    });

    // 3. Datapack Weapons & Artifacts (Stellarity + Incendium)
    DATA.datapackWikis.stellarity.featuredItems.forEach((si) => {
      const catLow = norm(si.category + " " + si.name + " " + si.desc);
      const isWep = /vu khi|can chien|tam xa|cung|no|kiem|bua|dao|gaulet|khien|phep|sword|hammer|bow|dagger/.test(catLow);
      push({
        group: isWep ? "Vũ Khí & Trang Bị" : "Vật Phẩm Datapack",
        type: `Stellarity · ${si.category}`,
        title: si.name,
        sub: si.desc,
        tags: `stellarity the end ${isWep ? "vu khi trang bi" : ""} ${si.category}`,
        nav: "dp_stellarity",
        icon: si.icon,
      });
    });
    DATA.datapackWikis.incendium.artifacts.forEach((a) => {
      push({
        group: "Vũ Khí & Trang Bị",
        type: `Incendium · ${a.source}`,
        title: a.name,
        sub: a.desc,
        tags: `incendium nether vu khi thanh vat ${a.source}`,
        nav: "dp_incendium",
        icon: DATA.datapackWikis.incendium.media.logo,
      });
    });

    // 4. Enchantments (Stellarity + Dungeons & Taverns)
    DATA.datapackWikis.stellarity.enchantments.forEach((e) => {
      push({
        group: "Phù Phép (Enchantments)",
        type: "Phù phép Stellarity",
        title: e.name,
        sub: e.viDesc || e.enDesc,
        tags: `phu phep enchant stellarity ${e.enDesc}`,
        nav: "dp_stellarity",
        icon: DATA.datapackWikis.stellarity.media.logo,
      });
    });
    DATA.datapackWikis.dnt.enchantments.forEach((e) => {
      push({
        group: "Phù Phép (Enchantments)",
        type: "Phù phép DnT",
        title: e.name,
        sub: `${e.viDesc} (Max Lv.${e.maxLevel})`,
        tags: `phu phep enchant dungeons taverns ${e.supported}`,
        nav: "dp_dnt",
        icon: DATA.datapackWikis.dnt.media.logo,
      });
    });

    // 5. Biomes & World Map (Terralith + Incendium + Stellarity)
    Object.entries(DATA.datapackWikis.terralith.biomeGroups).forEach(([grp, arr]) => {
      arr.forEach((bName) => {
        push({
          group: "Bản Đồ & Quần Xã (Biome)",
          type: "Biome Overworld (Terralith)",
          title: bName,
          sub: grp,
          tags: `map ban do overworld terralith biome quan xa ${grp}`,
          nav: "dp_terralith",
          icon: DATA.datapackWikis.terralith.media.logo,
        });
      });
    });
    DATA.datapackWikis.incendium.biomes.forEach((b) => {
      push({
        group: "Bản Đồ & Quần Xã (Biome)",
        type: "Biome Nether (Incendium)",
        title: b.name,
        sub: b.desc,
        tags: "map ban do nether incendium biome quan xa",
        nav: "dp_incendium",
        icon: DATA.datapackWikis.incendium.media.logo,
      });
    });
    Object.entries(DATA.datapackWikis.stellarity.biomeGroups).forEach(([grp, arr]) => {
      arr.forEach((b) => {
        push({
          group: "Bản Đồ & Quần Xã (Biome)",
          type: "Biome The End (Stellarity)",
          title: b.name,
          sub: grp,
          tags: `map ban do the end stellarity biome quan xa ${grp}`,
          nav: "dp_stellarity",
          icon: DATA.datapackWikis.stellarity.media.logo,
        });
      });
    });

    // 6. Structures, Dungeons & Towers
    DATA.datapackWikis.incendium.structures.forEach((s) => {
      push({
        group: "Công Trình & Hầm Ngục",
        type: "Công trình Incendium",
        title: s.name,
        sub: `${s.biome} — ${s.desc}`,
        tags: `ham nguc cong trinh nether map ${s.biome}`,
        nav: "dp_incendium",
        icon: DATA.datapackWikis.incendium.media.logo,
      });
    });
    DATA.datapackWikis.terralith.structures.forEach((s) => {
      push({
        group: "Công Trình & Hầm Ngục",
        type: "Công trình Terralith",
        title: s.name,
        sub: s.desc,
        tags: "ham nguc cong trinh overworld map terralith",
        nav: "dp_terralith",
        icon: DATA.datapackWikis.terralith.media.logo,
      });
    });
    DATA.datapackWikis.dnt.structures.concat(DATA.datapackWikis.dnt.overhauls).forEach((s) => {
      push({
        group: "Công Trình & Hầm Ngục",
        type: `DnT ${s.dim || "Overhaul"}`,
        title: s.name,
        sub: s.desc,
        tags: `ham nguc cong trinh dungeons taverns overhaul map ${s.dim || ""}`,
        nav: "dp_dnt",
        icon: DATA.datapackWikis.dnt.media.logo,
      });
    });
    DATA.datapackWikis.stellarity.structures.forEach((s) => {
      push({
        group: "Công Trình & Hầm Ngục",
        type: "Công trình Stellarity",
        title: s.name,
        sub: s.desc,
        tags: "ham nguc cong trinh the end stellarity map",
        nav: "dp_stellarity",
        icon: DATA.datapackWikis.stellarity.media.logo,
      });
    });
    DATA.datapackWikis.structory_towers.towers.forEach((t) => {
      push({
        group: "Công Trình & Hầm Ngục",
        type: `Tháp (${t.dim})`,
        title: t.name,
        sub: `Ngọn tháp Structory tại ${t.dim}`,
        tags: `thap tower structory map cong trinh ${t.dim}`,
        nav: "dp_structory",
        icon: DATA.datapackWikis.structory_towers.media.logo,
      });
    });

    // 7. Origins & MU Elements & Quests & Mechanics & Shop
    DATA.origins.forEach((o) => {
      push({
        group: "Chủng Tộc & Ngũ Hành",
        type: "Chủng Tộc Origin",
        title: `${o.emoji} ${o.name}`,
        sub: `Shift+F: ${o.activeName} — ${o.activeDesc}`,
        tags: `chung toc origin ${o.powers.join(" ")} ${o.weaknesses.join(" ")}`,
        nav: "origins",
        icon: "assets/icons/et_orb_rebirth.png",
      });
    });
    DATA.elements.list.filter((e) => e.id !== "NONE").forEach((el) => {
      push({
        group: "Chủng Tộc & Ngũ Hành",
        type: "Hệ Ngũ Hành MU",
        title: `${el.emoji} Hệ ${el.name}`,
        sub: el.passive,
        tags: "ngu hanh he mu tuong khac luan hoi",
        nav: "elements",
        icon: "assets/icons/et_spellbook_fire.png",
      });
    });
    DATA.chapters.forEach((ch) => {
      ch.quests.forEach((qu) => {
        push({
          group: "Cốt Truyện & Nhiệm Vụ",
          type: `${ch.branch} · Chương #${ch.order}`,
          title: qu.title,
          sub: `${ch.title} — ${qu.description.join(" ")}`,
          tags: `nhiem vu cot truyen quest ${ch.title} ${qu.rewards.items.map((x) => x.name).join(" ")}`,
          nav: "quests",
          icon: "assets/icons/et_handbook.png",
        });
      });
    });
    DATA.mechanics.pets.list.forEach((p) => {
      push({
        group: "Cơ Chế RPG & Lữ Quán",
        type: "Bạn Đồng Hành (Pet)",
        title: p.name,
        sub: `${p.abilityDetail} (Mua: $${fmt(p.buyVault)} + ${p.buyCoins} Xu)`,
        tags: "pet ban dong hanh thu cung co che",
        nav: "mechanics",
        icon: "assets/icons/et_honey_cake.png",
      });
    });
    DATA.mechanics.cooking.forEach((ck) => {
      push({
        group: "Cơ Chế RPG & Lữ Quán",
        type: "Nồi Nấu Lữ Khách",
        title: ck.name,
        sub: ck.effects.join(" · "),
        tags: `nau an am thuc thuc an noi nau ${ck.ingredients.map((i) => i.name).join(" ")}`,
        openItem: ck.resultItemId,
        icon: ck.icon,
      });
    });
    DATA.mechanics.utilities.forEach((u) => {
      push({
        group: "Cơ Chế RPG & Lữ Quán",
        type: "Tiện Ích RPG",
        title: u.name,
        sub: u.desc,
        tags: "co che tien ich ba lo waystone mana",
        nav: "mechanics",
        icon: u.icon,
      });
    });
    push({
      group: "Cơ Chế RPG & Lữ Quán",
      type: "Cơ Chế Chiến Đấu",
      title: "Lò Rèn Cường Hóa (+1 ~ +10) & Phản Đòn Parry",
      sub: "Cường hóa tăng ST cận chiến / Sức mạnh phép (không vỡ đồ) & Giơ khiên phản đòn hồi 15 Mana.",
      tags: "lo ren cuong hoa dap do parry phan don khien combo better combat",
      nav: "mechanics",
      icon: "assets/icons/et_upgrade_stone.png",
    });

    return idx;
  }

  const SEARCH_INDEX = buildSearchIndex();

  function searchAll(query) {
    const nq = norm(query).trim();
    if (!nq) return [];
    const tokens = nq.split(/\s+/).filter(Boolean);
    const scored = [];

    for (const item of SEARCH_INDEX) {
      if (!tokens.every((tk) => item._hay.includes(tk))) continue;
      let score = 0;
      if (item._nTitle === nq) score += 120;
      else if (item._nTitle.startsWith(nq)) score += 80;
      else if (item._nTitle.includes(nq)) score += 55;
      if (item._nCat.includes(nq)) score += 30;
      if (item.itemObj?.recipe) score += 10;
      scored.push({ ...item, _score: score });
    }
    scored.sort((a, b) => b._score - a._score || a.title.localeCompare(b.title, "vi"));
    return scored;
  }

  function renderSearchPage() {
    const q = state.globalQuery.trim();
    const hits = searchAll(q);
    const groups = {};
    hits.forEach((h) => {
      (groups[h.group] = groups[h.group] || []).push(h);
    });
    const groupNames = Object.keys(groups);
    const activeGrp = state.searchGroup !== "ALL" && groups[state.searchGroup] ? state.searchGroup : "ALL";
    const visibleHits = activeGrp === "ALL" ? hits : groups[activeGrp];

    return `
      ${breadcrumbs("Tìm Kiếm Toàn Bộ Wiki")}
      <div class="wiki-title-bar">
        <div>
          <h1>Kết Quả Tìm Kiếm: ${q ? `"${esc(q)}"` : "Nhập từ khóa bất kỳ"}</h1>
          <p class="wiki-subtitle">Tìm thấy <strong>${hits.length}</strong> mục liên quan trên toàn bộ hệ thống (bất kể bạn đang ở trang nào).</p>
        </div>
      </div>

      <div class="ls-chips" style="margin-bottom:14px">
        ${QUICK_CHIPS.map((ch) => `<button class="ls-chip" data-quick-search="${esc(ch)}" type="button">${esc(ch)}</button>`).join("")}
      </div>

      ${
        groupNames.length
          ? `<div class="tab-pills" style="margin-bottom:16px">
              <button class="tab-btn ${activeGrp === "ALL" ? "active" : ""}" data-sgrp="ALL" type="button">Tất cả (${hits.length})</button>
              ${groupNames.map((g) => `<button class="tab-btn ${activeGrp === g ? "active" : ""}" data-sgrp="${esc(g)}" type="button">${esc(g)} (${groups[g].length})</button>`).join("")}
            </div>`
          : ""
      }

      ${
        visibleHits.length
          ? `<div class="grid-3">
              ${visibleHits
                .map((r) => {
                  const attr = r.openItem ? `data-open-item="${esc(r.openItem)}"` : r.openBoss ? `data-open-boss="${esc(r.openBoss)}"` : `data-nav="${esc(r.nav)}"`;
                  const recipeHtml = r.itemObj?.recipe ? `<div style="margin-top:8px">${renderCraftingGui(r.itemObj.recipe, r.itemObj.icon, r.itemObj.name)}</div>` : "";
                  return `
                    <div class="card clickable" ${attr}>
                      <div class="card-title-row">
                        ${itemSlot(r.icon, r.title)}
                        <div style="flex:1;min-width:0">
                          <h3>${esc(r.title)}</h3>
                          <div class="badge-row"><span class="badge burgundy">${esc(r.type)}</span></div>
                        </div>
                      </div>
                      <div style="font-size:0.8rem;color:var(--text-muted)">${esc(r.sub)}</div>
                      ${recipeHtml}
                    </div>`;
                })
                .join("")}
            </div>`
          : `<div class="callout warn"><h4>Không tìm thấy "${esc(q)}"</h4><p style="margin:0">Thử từ khóa ngắn hơn hoặc chọn gợi ý phía trên (VD: <code>vũ khí</code>, <code>công thức</code>, <code>boss</code>, <code>biome</code>, <code>phù phép</code>).</p></div>`
      }`;
  }

  const WEAPON_TIER_DATA = [
    { tier: "S+", source: "Plugin", name: "Đại Kiếm Vô Tận Lữ Khách", sub: "et_greatsword_endless · Bậc T5", icon: "assets/icons/et_greatsword_endless.png", dmg: "12.0 → 16.8 ST", spd: "1.0/s", note: "Sát thương nền cao nhất game; Vô Tận Trảm 18 ST AOE r6 + hồi máu mỗi mục tiêu." },
    { tier: "S+", source: "Stellarity", name: "Lưỡi Kiếm Rồng Thiêng (Dragonblade)", sub: "Tế Đàn The End sau khi hạ Rồng", icon: "assets/stellarity/dragonblade.png", dmg: "9.0 → 12.6 ST (Boss ×1.75)", spd: "1.0/s", note: "Vua săn Boss (×1.75 ST Boss), bất hoại; tích 3 cộng dồn rồi Shift+Đánh tung Long Quyền đập tường gây 24+ ST xuyên giáp." },
    { tier: "S+", source: "Plugin", name: "Thần Chùy Mjolnir", sub: "et_hammer_mjolnir · Bậc T4-B", icon: "assets/icons/et_hammer_mjolnir.png", dmg: "11.0 → 15.4 ST", spd: "0.8/s", note: "Sát thương nền cực khủng + Sấm Sét AOE r5 gây 12 ST, choáng 1s & hất văng." },
    { tier: "S+", source: "Incendium", name: "Firestorm (Nỏ Bão Sét)", sub: "Rương Forbidden Castle / Sanctum", icon: "", dmg: "Tầm xa (Piercing V)", spd: "Nhanh", note: "Nỏ mạnh nhất: biến Mũi Tên Phát Sáng thành bão sét giật; đã mở khóa Enchant trên Đe." },
    { tier: "S", source: "Plugin", name: "Hỏa Kiếm Surtr Luyện Ngục", sub: "et_greatsword_surtr · Bậc T4", icon: "assets/icons/et_greatsword_surtr.png", dmg: "10.0 → 14.0 ST", spd: "1.0/s", note: "Sát thương cận chiến cao + Sóng Lửa 12 ST xuyên 8 block & thiêu đốt 3s." },
    { tier: "S", source: "Stellarity", name: "Lưỡi Hái Sát Tinh (Starless Scythe)", sub: "Tế Đàn The End", icon: "", dmg: "10.0 → 14.0 ST", spd: "0.9/s", note: "Đánh lan nhiều mục tiêu + hút máu theo sát thương; đã hỗ trợ /et forge & Enchant Kiếm." },
    { tier: "S", source: "Stellarity", name: "Rìu Vạn Hoa (Kaleidoscope)", sub: "Tế Đàn The End", icon: "assets/stellarity/kaleidoscope.png", dmg: "10.0 → 14.0 ST", spd: "0.8/s", note: "Tích năng lượng mặt trời 4 mốc (Tảng Sáng), xả 1 nhát bùng nổ cực mạnh." },
    { tier: "S", source: "Stellarity", name: "Tiếng Gọi Hư Không (Call of The Void)", sub: "Tế Đàn The End · Cung", icon: "assets/stellarity/call_of_the_void.png", dmg: "Tầm xa (Cung)", spd: "Vừa", note: "Mũi tên Hư Không giảm máu tối đa kẻ địch + vỡ mảnh nổ lan." },
    { tier: "S", source: "Stellarity", name: "Nỏ Tất Sát (Slayer Crossbow)", sub: "Tế Đàn The End · Nỏ", icon: "", dmg: "Tầm xa (Xuyên vô hạn)", spd: "Vừa", note: "Bắn tia năng lượng sát thương lớn xuyên vô hạn mục tiêu trên đường thẳng." },
    { tier: "S", source: "Incendium", name: "Greatsword of Sacrifice", sub: "Công trình Nether", icon: "", dmg: "8.0 → 11.2 ST (+Hy sinh)", spd: "1.15/s", note: "Đổi máu bản thân lấy sát thương bùng nổ cực lớn (hợp đi kèm Nhẫn Huyết Nguyệt)." },
    { tier: "S", source: "Plugin", name: "5 Sách Phép (Hỏa/Băng/Lôi/Hư Vô/Thánh)", sub: "et_spellbook_* · /et craft", icon: "assets/icons/et_spellbook_fire.png", dmg: "+40% Phép & -30% Hồi Chiêu (+10)", spd: "Phép", note: "Mỗi cuốn 3 chiêu; kết hợp Mũ Phù Thủy (-15% CD) đạt tối đa -45% Thời Gian Hồi Chiêu!" },
    { tier: "A", source: "Stellarity", name: "Búa Mềm Mại Công Lý (Fluffy Hammer)", sub: "Stellarity", icon: "assets/stellarity/fluffy_hammer.png", dmg: "15.0 → 21.0 ST", spd: "0.2/s", note: "1 nhát sát thương cao nhất game nhưng tốc đánh siêu chậm (0.2/s)." },
    { tier: "A", source: "Plugin", name: "Đinh Ba Hải Thần Aegir", sub: "et_trident_aegir · Bậc T4", icon: "assets/icons/et_trident_aegir.png", dmg: "9.0 → 12.6 ST", spd: "1.1/s", note: "Xoáy Nước gom quái bán kính 4 + 8 ST + Chậm II 3s." },
    { tier: "A", source: "Plugin", name: "Thương Thần Valkyrie", sub: "et_spear_valkyrie · Bậc T4", icon: "assets/icons/et_spear_valkyrie.png", dmg: "8.0 → 11.2 ST", spd: "1.3/s", note: "Tốc đánh tốt + Phóng Thương 12 ST xuyên 8 block." },
    { tier: "A", source: "Plugin", name: "Lưỡi Hái Tử Thần Hel", sub: "et_scythe_reaper · Bậc T2", icon: "assets/icons/et_scythe_reaper.png", dmg: "8.0 → 11.2 ST", spd: "1.0/s", note: "Huyết Trảm AOE r4.5 gây 10 ST & hồi 25% ST gây ra; đã mở Enchant Kiếm bình thường." },
    { tier: "A", source: "Stellarity", name: "Đao Hào Quang (Prismember) & Tinh Phạt Kiếm", sub: "Tế Đàn The End", icon: "assets/stellarity/prismember.png", dmg: "8.0 → 11.2 ST", spd: "1.2–1.6/s", note: "Ngồi xoay lửa (Lửa Lăng Kính) / tích sao phóng đạn sao." },
    { tier: "A", source: "Stellarity", name: "Rìu Shulker & Kiếm Shulker", sub: "Tế Đàn The End", icon: "", dmg: "8.5–10.5 → 11.9–14.7 ST", spd: "1.0–1.6/s", note: "Chỉ số nền vượt Netherite, bền bỉ, dễ enchant mọi sách." },
    { tier: "A", source: "Stellarity", name: "Hấp Hồn Kiếm (Harvester)", sub: "Stellarity · Tăng vô hạn", icon: "", dmg: "4.0+ ST (Tăng vĩnh viễn)", spd: "1.0/s", note: "Hạ quái hấp thụ linh hồn tăng vĩnh viễn sát thương + tự mở khóa 4 kỹ năng băng giá!" },
    { tier: "A", source: "Incendium", name: "Scarlet Dagger · Blazing Hatchet · Voltaic Trident", sub: "Công trình Nether", icon: "", dmg: "8.0–9.0 → 11.2–12.6 ST", spd: "1.1–1.65/s", note: "Hút máu khi hạ địch / rìu lửa / đinh ba sét có Loyalty I." },
    { tier: "A", source: "Incendium", name: "Sentry's Wrath · Ragnarok · Prismatic Punch", sub: "Nether / End · Tầm xa", icon: "assets/stellarity/prismatic_punch.png", dmg: "Tầm xa (Piercing VI / Sét)", spd: "Vừa", note: "Các cung/nỏ dồn sát thương sét và vụ nổ ánh sáng tầm xa." },
    { tier: "B", source: "Plugin", name: "Kiếm Huyết Nguyệt Mộ Quang", sub: "et_blade_twilight · Bậc T2", icon: "assets/icons/et_blade_twilight.png", dmg: "7.0 → 9.8 ST", spd: "1.6/s", note: "Nhanh, dễ dùng, Trảm Mộ Quang 8 ST + Chậm I, mạnh ở Chương II–III." },
    { tier: "B", source: "Plugin", name: "Đoản Đao Hắc Ám & Tamaris", sub: "Plugin T3 / Stellarity", icon: "assets/icons/et_dagger_shadow.png", dmg: "5.0–7.0 → 7.0–9.8 ST", spd: "1.6–2.4/s", note: "Lối chơi sát thủ tốc đánh cao, tàng hình / dịch chuyển kết liễu mục tiêu yếu máu." },
    { tier: "B", source: "Plugin", name: "Quyền Trượng Bất Tử", sub: "et_staff_lich · Bậc T2", icon: "assets/icons/et_staff_lich.png", dmg: "3.0 → 4.2 ST (-30% CD ở +10)", spd: "1.2/s", note: "Trượng phép spam Cầu Tử Linh cực nhanh; nâng /et forge giảm hồi chiêu -3%/cấp." },
    { tier: "C", source: "Plugin", name: "Kiếm Khởi Nguyên Lữ Khách", sub: "et_blade_origin · Bậc T1", icon: "assets/icons/et_blade_origin.png", dmg: "6.0 → 8.4 ST", spd: "1.6/s", note: "Vũ khí khởi đầu Chương I từ Hộ Vệ Rừng Sâu." },
  ];

  function renderTierList() {
    const tiers = ["ALL", "S+", "S", "A", "B", "C"];
    const sources = ["ALL", "Plugin", "Stellarity", "Incendium"];
    const tierColors = { "S+": "#ff4d6d", S: "#f59e0b", A: "#a855f7", B: "#38bdf8", C: "#94a3b8" };
    const list = WEAPON_TIER_DATA.filter((w) => {
      if (state.tierFilter !== "ALL" && w.tier !== state.tierFilter) return false;
      if (state.tierSource !== "ALL" && w.source !== state.tierSource) return false;
      return true;
    });

    return `
      <div class="article-header">
        <div class="article-kicker">EndlessTraveler v2.4.0 · Plugin + Datapack</div>
        <h1 class="article-title">Bảng Xếp Hạng Vũ Khí &amp; Hướng Dẫn Nâng Cấp</h1>
        <p class="article-lead">So sánh toàn bộ vũ khí từ <strong>Plugin EndlessTraveler</strong>, <strong>Stellarity (The End)</strong> và <strong>Incendium (The Nether)</strong> kèm sát thương thực trước/sau cường hóa <code>/et forge +10</code> và hướng dẫn nâng cấp cả theo bản gốc Datapack lẫn hệ thống server.</p>
      </div>

      <div class="filter-bar" style="margin-bottom:14px">
        <div class="tab-pills">
          ${tiers.map((t) => `<button class="tab-btn ${state.tierFilter === t ? "active" : ""}" data-tfilter="${t}" type="button">${t === "ALL" ? "Tất cả Hạng" : "Hạng " + t}</button>`).join("")}
        </div>
        <div class="tab-pills" style="margin-top:8px">
          ${sources.map((s) => `<button class="tab-btn ${state.tierSource === s ? "active" : ""}" data-tsrc="${s}" type="button">${s === "ALL" ? "Mọi Nguồn" : s}</button>`).join("")}
        </div>
      </div>

      <div class="table-wrap" style="margin-bottom:22px">
        <table>
          <thead>
            <tr>
              <th>Hạng</th>
              <th>Vũ Khí</th>
              <th>Nguồn</th>
              <th>ST Gốc → +10</th>
              <th>Tốc Đánh</th>
              <th>Kỹ Năng &amp; Điểm Mạnh</th>
            </tr>
          </thead>
          <tbody>
            ${list
              .map(
                (w) => `
              <tr>
                <td><span class="badge" style="background:${tierColors[w.tier] || "#64748b"};color:#fff;font-weight:700">${esc(w.tier)}</span></td>
                <td>
                  <div style="display:flex;align-items:center;gap:10px">
                    ${itemSlot(w.icon, w.name, "sm")}
                    <div>
                      <strong>${esc(w.name)}</strong>
                      <div style="font-size:0.78rem;color:var(--text-muted)">${esc(w.sub)}</div>
                    </div>
                  </div>
                </td>
                <td><span class="badge">${esc(w.source)}</span></td>
                <td><strong>${esc(w.dmg)}</strong></td>
                <td>${esc(w.spd)}</td>
                <td style="font-size:0.86rem">${esc(w.note)}</td>
              </tr>`
              )
              .join("")}
          </tbody>
        </table>
      </div>

      <h2>1. Cơ Chế Nâng Cấp Bản Gốc Datapack (Không Dùng Đe / Forge)</h2>
      <div class="callout info" style="margin-bottom:18px">
        <h4>Dragonblade (Kiếm sau khi đánh Rồng End) nâng cấp kiểu gì trong bản gốc Stellarity?</h4>
        <ul style="margin:6px 0 0 18px">
          <li><strong>Bản gốc Stellarity không có công thức nâng bậc cho Dragonblade</strong> — khi bạn rút nó từ <em>Tế Đàn Nguyền Rủa (Altar of the Accursed)</em> sau khi hạ Ender Dragon, nó đã là vũ khí bậc cuối, <strong>Bất Hoại (Unbreakable)</strong> và mang sẵn <code>Rồng Thiêng (Draconic)</code> gây <strong>×1.75 sát thương lên Boss</strong>.</li>
          <li><strong>Sức mạnh thật của Dragonblade nằm ở combo nội tại:</strong> chém quái thường tích đủ <strong>3 cộng dồn tím</strong> (tồn tại ~16s) → giữ <strong>Shift + Đánh</strong> tung <strong>Long Quyền (Dragon Punch)</strong> hất văng kẻ địch; nếu <strong>đập kẻ địch vào tường/khối cứng</strong> sẽ nổ <strong>24+ sát thương chuẩn xuyên 40% giáp</strong> + <em>Hư Không 12s</em> + <em>Chậm VII</em>!</li>
          <li><strong>Với các vũ khí Stellarity khác:</strong> khi rèn trên <em>Tế Đàn Nguyền Rủa</em> (ném vũ khí gốc + nguyên liệu End), Tế Đàn <strong>tự giữ nguyên toàn bộ Enchant</strong> của vũ khí gốc chuyển sang vũ khí mới. Riêng <strong>Hấp Hồn Kiếm (Harvester)</strong> tự nâng sát thương vĩnh viễn &amp; mở 4 kỹ năng băng khi bạn hạ quái bằng chính nó.</li>
        </ul>
      </div>

      <h2>2. Lộ Trình Đẩy Max Sức Mạnh Trên Server EndlessTraveler (3 Tầng Cộng Dồn)</h2>
      <div class="table-wrap" style="margin-bottom:18px">
        <table>
          <thead><tr><th>Tầng</th><th>Hệ Thống</th><th>Hiệu Quả</th></tr></thead>
          <tbody>
            <tr><td><strong>Tầng 1</strong></td><td><strong>Cơ chế gốc Datapack</strong></td><td>Rèn vũ khí trên Tế Đàn End (Stellarity), khảm 9 <em>Void Pendant</em>, săn rương Nether (Incendium).</td></tr>
            <tr><td><strong>Tầng 2</strong></td><td><strong>Lò Rèn <code>/et forge</code> (+1 → +10)</strong></td><td>Áp dụng cho <strong>cả vũ khí Plugin lẫn Datapack</strong>: <code>+4% ST/cấp</code> (tối đa <strong>+40%</strong>, hiện rõ ST Thực). <strong>Sách Phép &amp; Quyền Trượng</strong> còn tăng <strong>-3% Giảm Hồi Chiêu/cấp</strong> (tối đa -30%).</td></tr>
            <tr><td><strong>Tầng 3</strong></td><td><strong>Phù Phép + Rương Cổ Vật <code>/et acc</code></strong></td><td>Ép phù phép Vanilla + Datapack (<em>Nhát Chém Chí Mạng III, Nhát Chém Hư Không, Tẩm Khô Héo III</em>) lên mọi vũ khí &amp; 12 Mũ 3D; đội <strong>Mũ Phù Thủy (-15% Hồi Chiêu)</strong> hoặc <strong>Vương Miện Vô Tận</strong> và cất cổ vật Datapack vào <strong>Rương Cổ Vật 18 ô</strong> trong <code>/et acc</code>.</td></tr>
          </tbody>
        </table>
      </div>
    `;
  }

  function renderMain() {
    const map = {
      portal: renderPortal,
      guide: renderGuide,
      items: renderItems,
      tierlist: renderTierList,
      bosses: renderBosses,
      origins: renderOrigins,
      elements: renderElements,
      quests: renderQuests,
      mechanics: renderMechanics,
      shop: renderShop,
      dp_stellarity: renderStellarity,
      dp_incendium: renderIncendium,
      dp_terralith: renderTerralith,
      dp_dnt: renderDnT,
      dp_structory: renderStructory,
      sources: renderSources,
      search: renderSearchPage,
    };
    document.getElementById("appContent").innerHTML = (map[state.section] || renderPortal)() + renderNavboxAndFooter();
    bindEvents();
  }

  function bindEvents() {
    const focusKeep = (id, pos) => {
      const el = document.getElementById(id);
      if (el) {
        el.focus();
        el.setSelectionRange(pos, pos);
      }
    };
    const is = document.getElementById("itemSearchInput");
    if (is) is.addEventListener("input", (e) => { state.itemQuery = e.target.value; renderMain(); focusKeep("itemSearchInput", e.target.selectionStart); });
    const ifl = document.getElementById("itemFlagSelect");
    if (ifl) ifl.addEventListener("change", (e) => { state.itemFilter = e.target.value; renderMain(); });
    document.querySelectorAll("[data-icat]").forEach((b) => b.addEventListener("click", () => { state.itemCategory = b.dataset.icat; renderMain(); }));

    const bs = document.getElementById("bossSearchInput");
    if (bs) bs.addEventListener("input", (e) => { state.bossQuery = e.target.value; renderMain(); focusKeep("bossSearchInput", e.target.selectionStart); });
    const be = document.getElementById("bossElemFilter");
    if (be) be.addEventListener("change", (e) => { state.bossElement = e.target.value; renderMain(); });

    const qs = document.getElementById("questSearchInput");
    if (qs) qs.addEventListener("input", (e) => { state.questQuery = e.target.value; renderMain(); focusKeep("questSearchInput", e.target.selectionStart); });
    document.querySelectorAll("[data-qbranch]").forEach((b) => b.addEventListener("click", () => { state.questBranch = b.dataset.qbranch; renderMain(); }));

    const ss = document.getElementById("shopSearchInput");
    if (ss) ss.addEventListener("input", (e) => { state.shopQuery = e.target.value; renderMain(); focusKeep("shopSearchInput", e.target.selectionStart); });
    const sc = document.getElementById("shopCatSelect");
    if (sc) sc.addEventListener("change", (e) => { state.shopCategory = e.target.value; renderMain(); });
    document.querySelectorAll("[data-tfilter]").forEach((b) => b.addEventListener("click", () => { state.tierFilter = b.dataset.tfilter; renderMain(); }));
    document.querySelectorAll("[data-tsrc]").forEach((b) => b.addEventListener("click", () => { state.tierSource = b.dataset.tsrc; renderMain(); }));
    document.querySelectorAll("th[data-sort]").forEach((th) =>
      th.addEventListener("click", () => {
        const col = th.dataset.sort;
        state.shopSort = state.shopSort.col === col ? { col, asc: !state.shopSort.asc } : { col, asc: true };
        renderMain();
      })
    );

    const bsi = document.getElementById("biomeSearchInput");
    if (bsi) bsi.addEventListener("input", (e) => { state.biomeQuery = e.target.value; renderMain(); focusKeep("biomeSearchInput", e.target.selectionStart); });

    document.querySelectorAll("[data-sgrp]").forEach((b) => b.addEventListener("click", () => { state.searchGroup = b.dataset.sgrp; renderMain(); }));

    const cA = document.getElementById("calcAtkSelect");
    const cM = document.getElementById("calcModeSelect");
    const cB = document.getElementById("calcDefBossSelect");
    const cE = document.getElementById("calcDefElemSelect");
    if (cA) cA.addEventListener("change", (e) => { state.calcAtk = e.target.value; document.getElementById("calcOutput").innerHTML = renderCalcResult(); });
    if (cM) cM.addEventListener("change", (e) => { state.calcMode = e.target.value; renderMain(); });
    if (cB) cB.addEventListener("change", (e) => { state.calcDefBoss = e.target.value; document.getElementById("calcOutput").innerHTML = renderCalcResult(); });
    if (cE) cE.addEventListener("change", (e) => { state.calcDefElem = e.target.value; document.getElementById("calcOutput").innerHTML = renderCalcResult(); });
  }

  function closeSidebarMobile() {
    document.getElementById("sidebar").classList.remove("open");
    document.getElementById("sidebarScrim").classList.remove("open");
  }

  // --- Live Inline Search Dropdown Controller ---
  const liveInput = document.getElementById("liveSearchInput");
  const liveDropdown = document.getElementById("liveSearchDropdown");
  const liveClear = document.getElementById("liveSearchClear");

  function closeDropdown() {
    liveDropdown.hidden = true;
  }

  function closeAllModals() {
    closeDropdown();
    document.getElementById("detailModal").classList.remove("open");
    document.getElementById("lightboxModal").classList.remove("open");
  }

  function renderLiveDropdown(query) {
    const q = (query || "").trim();
    liveClear.hidden = !q;
    const chipsHtml = `<div class="ls-chips">${QUICK_CHIPS.map((ch) => `<button class="ls-chip" data-quick-search="${esc(ch)}" type="button">${esc(ch)}</button>`).join("")}</div>`;

    if (!q) {
      const quickExamples = [
        { type: "Vũ khí", title: "Xem tất cả Vũ Khí & Khiên 3D", sub: "EndlessTraveler · Stellarity · Incendium", quick: "Vũ khí", icon: "assets/icons/et_greatsword_endless.png" },
        { type: "Chế tạo", title: "Xem 19 Công Thức Bàn Chế Tạo", sub: "Tự động mở khóa trong Sách Công Thức", nav: "items", icon: "assets/icons/et_orb_rebirth.png" },
        { type: "Boss", title: "Tất cả Đại Thủ Lĩnh (Boss)", sub: "18 Boss RPG + Rồng Stellarity + Hovering Inferno", quick: "Boss", icon: "assets/icons/et_summon_firedragon.png" },
      ];
      liveDropdown.innerHTML = chipsHtml + quickExamples.map((r) => `
        <div class="search-result" ${r.quick ? `data-quick-search="${esc(r.quick)}"` : `data-nav="${esc(r.nav)}"`}>
          ${itemSlot(r.icon, r.title, "sm")}
          <div style="flex:1;min-width:0"><div style="font-weight:700">${esc(r.title)}</div><div class="sub-id">${esc(r.sub)}</div></div>
          <span class="badge burgundy">${esc(r.type)}</span>
        </div>`).join("");
      liveDropdown.hidden = false;
      return;
    }

    const hits = searchAll(q);
    if (!hits.length) {
      liveDropdown.innerHTML = chipsHtml + '<div style="padding:14px;text-align:center;color:var(--text-muted)">Không tìm thấy kết quả phù hợp.</div>';
      liveDropdown.hidden = false;
      return;
    }

    const groups = {};
    hits.forEach((h) => { (groups[h.group] = groups[h.group] || []).push(h); });
    const bodyHtml = Object.entries(groups)
      .slice(0, 6)
      .map(([gName, arr]) => `
        <div class="ls-group-head"><span>${esc(gName)}</span><span>${arr.length} mục</span></div>
        ${arr.slice(0, 4).map((r) => `
          <div class="search-result" ${r.openItem ? `data-open-item="${esc(r.openItem)}"` : r.openBoss ? `data-open-boss="${esc(r.openBoss)}"` : `data-nav="${esc(r.nav)}"`}>
            ${itemSlot(r.icon, r.title, "sm")}
            <div style="flex:1;min-width:0"><div style="font-weight:700">${esc(r.title)}</div><div class="sub-id" style="white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${esc(r.sub)}</div></div>
            <span class="badge burgundy">${esc(r.type)}</span>
          </div>`).join("")}
      `).join("");

    liveDropdown.innerHTML =
      chipsHtml +
      bodyHtml +
      `<button class="ls-footer-btn" data-open-search-page="1" type="button">Xem đầy đủ tất cả ${hits.length} kết quả (kèm Bàn Chế Tạo) ➔</button>`;
    liveDropdown.hidden = false;
  }

  function openSearchPage(q) {
    state.globalQuery = (q ?? liveInput.value).trim();
    state.searchGroup = "ALL";
    liveInput.value = state.globalQuery;
    liveClear.hidden = !state.globalQuery;
    closeDropdown();
    navigate("search");
  }

  liveInput.addEventListener("focus", () => renderLiveDropdown(liveInput.value));
  liveInput.addEventListener("input", (e) => {
    state.globalQuery = e.target.value;
    renderLiveDropdown(state.globalQuery);
    if (state.section === "search") renderMain();
  });
  liveInput.addEventListener("keydown", (e) => {
    if (e.key === "Enter") {
      e.preventDefault();
      openSearchPage(liveInput.value);
    } else if (e.key === "Escape") {
      closeDropdown();
      liveInput.blur();
    }
  });
  liveClear.addEventListener("click", () => {
    liveInput.value = "";
    state.globalQuery = "";
    renderLiveDropdown("");
    liveInput.focus();
  });

  document.addEventListener("click", (e) => {
    const wrap = document.getElementById("liveSearchWrap");
    if (wrap && !wrap.contains(e.target)) {
      closeDropdown();
    }
    const qs = e.target.closest("[data-quick-search]");
    if (qs) {
      e.stopPropagation();
      const kw = qs.dataset.quickSearch;
      liveInput.value = kw;
      openSearchPage(kw);
      return;
    }
    const sp = e.target.closest("[data-open-search-page]");
    if (sp) {
      openSearchPage(liveInput.value);
      return;
    }
    const lb = e.target.closest("[data-lightbox-src]");
    if (lb) {
      openLightbox(lb.dataset.lightboxSrc, lb.dataset.lightboxCaption);
      return;
    }
    const oi = e.target.closest("[data-open-item]");
    if (oi) {
      closeDropdown();
      openItemModal(oi.dataset.openItem);
      return;
    }
    const ob = e.target.closest("[data-open-boss]");
    if (ob) {
      closeDropdown();
      openBossModal(ob.dataset.openBoss);
      return;
    }
    const nv = e.target.closest("[data-nav]");
    if (nv) {
      e.preventDefault();
      closeDropdown();
      navigate(nv.dataset.nav);
    }
  });

  document.getElementById("menuToggle").addEventListener("click", () => {
    document.getElementById("sidebar").classList.toggle("open");
    document.getElementById("sidebarScrim").classList.toggle("open");
  });
  document.getElementById("sidebarScrim").addEventListener("click", closeSidebarMobile);
  document.getElementById("closeDetailBtn").addEventListener("click", () => document.getElementById("detailModal").classList.remove("open"));
  document.getElementById("closeLightboxBtn").addEventListener("click", () => document.getElementById("lightboxModal").classList.remove("open"));
  document.getElementById("detailModal").addEventListener("click", (e) => { if (e.target.id === "detailModal") e.target.classList.remove("open"); });
  document.getElementById("lightboxModal").addEventListener("click", (e) => { if (e.target.id === "lightboxModal") e.target.classList.remove("open"); });

  document.getElementById("themeToggle").addEventListener("click", () => {
    const isLight = document.documentElement.getAttribute("data-theme") === "light";
    const next = isLight ? "dark" : "light";
    document.documentElement.setAttribute("data-theme", next);
    try { localStorage.setItem("et_wiki_theme", next); } catch (_) {}
  });

  document.addEventListener("keydown", (e) => {
    if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "k") {
      e.preventDefault();
      liveInput.focus();
      liveInput.select();
      renderLiveDropdown(liveInput.value);
    } else if (e.key === "Escape") {
      closeAllModals();
    }
  });

  function applyHash() {
    const raw = (window.location.hash || "").replace(/^#/, "");
    if (raw.startsWith("search")) {
      const m = raw.match(/\?q=(.+)$/);
      if (m) {
        state.globalQuery = decodeURIComponent(m[1]);
        liveInput.value = state.globalQuery;
        liveClear.hidden = !state.globalQuery;
      }
      state.section = "search";
      return true;
    }
    if (ALL_SECTIONS.some((s) => s.id === raw)) {
      state.section = raw;
      return true;
    }
    return false;
  }

  window.addEventListener("hashchange", () => {
    if (applyHash()) {
      renderNav();
      renderMain();
    }
  });

  applyHash();
  renderNav();
  renderMain();
})();
