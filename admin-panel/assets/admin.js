(() => {
  let csrfToken = document.querySelector('meta[name="csrf-token"]')?.content || "";
  let currentTab = "overview";
  let stats = {};
  let catalog = { version: 1, categories: [], services: [], featuredOffers: [] };
  let orders = [];
  let users = [];
  let notifications = [];
  let serviceSearch = "";
  let serviceCatFilter = "all";
  let orderStatusFilter = "all";
  let orderSearch = "";
  let userSearch = "";

  // Full 26-icon pack synced 1:1 with Android ArsamComponents.kt
  const ICON_PACK = [
    { key: "car", emoji: "🚗", label: "خودرو" },
    { key: "school", emoji: "🎓", label: "تحصیلی" },
    { key: "gavel", emoji: "⚖️", label: "قضایی" },
    { key: "badge", emoji: "🪪", label: "هویتی" },
    { key: "bank", emoji: "🏛️", label: "بانکی" },
    { key: "shield", emoji: "🛡️", label: "بیمه" },
    { key: "calc", emoji: "🧮", label: "مالیات" },
    { key: "flight", emoji: "✈️", label: "سفر" },
    { key: "train", emoji: "🚆", label: "قطار" },
    { key: "doc", emoji: "📄", label: "اداری" },
    { key: "palette", emoji: "🎨", label: "گرافیک" },
    { key: "card", emoji: "💳", label: "کارت" },
    { key: "receipt", emoji: "🧾", label: "قبض" },
    { key: "work", emoji: "💼", label: "کسب‌وکار" },
    { key: "health", emoji: "❤️", label: "سلامت" },
    { key: "hospital", emoji: "🏥", label: "درمان" },
    { key: "home", emoji: "🏠", label: "مسکن" },
    { key: "globe", emoji: "🌐", label: "وب" },
    { key: "laptop", emoji: "💻", label: "رایانه" },
    { key: "print", emoji: "🖨️", label: "چاپ" },
    { key: "camera", emoji: "📷", label: "اسکن" },
    { key: "bolt", emoji: "⚡", label: "فوری" },
    { key: "verified", emoji: "✅", label: "تأیید" },
    { key: "support", emoji: "🎧", label: "پشتیبانی" },
    { key: "shipping", emoji: "🚚", label: "ارسال" },
    { key: "assignment", emoji: "📋", label: "فرم" }
  ];

  const COLOR_SWATCHES = [
    "#1668F3", "#19C37D", "#8B5CF6", "#F59E0B", "#F43F5E",
    "#0EA5E9", "#10B981", "#6366F1", "#EC4899", "#FF7A00",
    "#14B8A6", "#3B82F6"
  ];

  const FIELD_TYPES = [
    { value: "TEXT", label: "متن کوتاه" },
    { value: "MULTILINE", label: "متن چندخطی" },
    { value: "NUMBER", label: "عدد" },
    { value: "NATIONAL_CODE", label: "کد ملی ۱۰ رقمی" },
    { value: "PHONE", label: "شماره موبایل" },
    { value: "PLATE", label: "پلاک خودرو" },
    { value: "DATE", label: "تاریخ" },
    { value: "SELECT", label: "انتخابی (گزینه‌دار)" },
    { value: "IMAGE", label: "آپلود تصویر مدرک" },
    { value: "CHECKBOX", label: "تیک تأیید / تعهد" }
  ];

  const STATUS_META = {
    pending: { label: "ثبت‌شده", cls: "badge-amber" },
    reviewing: { label: "بررسی مدارک", cls: "badge" },
    in_progress: { label: "در حال انجام", cls: "badge-purple" },
    completed: { label: "تکمیل‌شده", cls: "badge-mint" },
    cancelled: { label: "لغوشده", cls: "badge-rose" }
  };

  const TAB_TITLES = {
    overview: "نمای کلی سامانه",
    categories: "مدیریت دسته‌بندی‌ها و آیکون‌ها",
    services: "خدمات و فرم‌ساز پویا (ذخیره آنی در MySQL)",
    offers: "بنرها و پیشنهادهای ویژه صفحه اصلی",
    orders: "مدیریت سفارش‌ها و گفتگوی کارشناس",
    users: "فهرست کاربران اپلیکیشن",
    notifications: "ارسال و مدیریت اعلان‌ها",
    security: "تنظیمات عمومی و امنیت مدیر"
  };

  const iconEmoji = (key) => (ICON_PACK.find(i => i.key === key) || ICON_PACK[9]).emoji;
  const toFa = (n) => String(n ?? "").replace(/\d/g, d => "۰۱۲۳۴۵۶۷۸۹"[d]);
  const formatToman = (v) => toFa((Math.max(0, Number(v) || 0)).toLocaleString("en-US")) + " تومان";
  const esc = (s) => String(s ?? "").replace(/[&<>"']/g, m => ({ "&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;" }[m]));

  function showToast(msg) {
    const el = document.getElementById("toast");
    el.textContent = msg;
    el.classList.add("show");
    clearTimeout(el._t);
    el._t = setTimeout(() => el.classList.remove("show"), 3200);
  }

  async function api(route, method = "GET", body = null, query = "") {
    const url = "api.php?route=" + encodeURIComponent(route) + (query ? "&" + query : "");
    const headers = { "Accept": "application/json" };
    if (body !== null) headers["Content-Type"] = "application/json";
    if (csrfToken && method !== "GET") headers["X-CSRF-Token"] = csrfToken;

    const res = await fetch(url, {
      method,
      headers,
      credentials: "same-origin",
      body: body !== null ? JSON.stringify(body) : undefined
    });
    let data = null;
    try { data = await res.json(); } catch {}
    if (res.status === 401 && route !== "admin/login") {
      document.getElementById("appShell").classList.add("hidden");
      document.getElementById("authScreen").classList.remove("hidden");
      throw new Error("لطفاً دوباره وارد شوید.");
    }
    if (!res.ok) throw new Error((data && data.error) || "خطا در ارتباط با سرور PHP");
    return data;
  }

  async function loadDashboard() {
    const data = await api("admin/dashboard");
    stats = data.stats || {};
    catalog = data.catalog || { version: 1, categories: [], services: [], featuredOffers: [] };
    document.getElementById("versionBadge").textContent = "نسخه کاتالوگ " + toFa(catalog.version || 1);
    return data.recentOrders || [];
  }

  // === Auth ===
  document.getElementById("authForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const err = document.getElementById("authErr");
    err.style.display = "none";
    const username = document.getElementById("authUser").value.trim();
    const password = document.getElementById("authPass").value;
    try {
      const res = await api("admin/login", "POST", { username, password });
      csrfToken = res.csrfToken || csrfToken;
      document.getElementById("authPass").value = "";
      document.getElementById("authScreen").classList.add("hidden");
      document.getElementById("appShell").classList.remove("hidden");
      document.getElementById("defaultPassWarn").classList.toggle("hidden", !res.defaultWarn);
      await renderCurrentTab();
    } catch (ex) {
      err.textContent = ex.message || "خطا در ورود";
      err.style.display = "block";
    }
  });

  document.getElementById("btnLogout").addEventListener("click", async () => {
    try { await api("admin/logout", "POST", {}); } catch {}
    document.getElementById("appShell").classList.add("hidden");
    document.getElementById("authScreen").classList.remove("hidden");
  });

  // === Tabs ===
  document.querySelectorAll(".nav-btn").forEach(btn => {
    btn.addEventListener("click", async () => {
      currentTab = btn.dataset.tab;
      document.querySelectorAll(".nav-btn").forEach(b => b.classList.toggle("active", b === btn));
      Object.keys(TAB_TITLES).forEach(k => document.getElementById("tab-" + k).classList.toggle("hidden", k !== currentTab));
      document.getElementById("pageTitle").textContent = TAB_TITLES[currentTab];
      await renderCurrentTab();
    });
  });

  async function renderCurrentTab() {
    try {
      if (currentTab === "overview") await renderOverview();
      else if (currentTab === "categories") { await loadDashboard(); renderCategories(); }
      else if (currentTab === "services") { await loadDashboard(); renderServices(); }
      else if (currentTab === "offers") { await loadDashboard(); renderOffers(); }
      else if (currentTab === "orders") await renderOrders();
      else if (currentTab === "users") await renderUsers();
      else if (currentTab === "notifications") await renderNotifications();
      else if (currentTab === "security") { await loadDashboard(); renderSecurity(); }
    } catch (ex) {
      showToast(ex.message || "خطا در بارگذاری اطلاعات");
    }
  }

  // === Modal ===
  function openModal(html, small = false) {
    const box = document.getElementById("modalBox");
    box.className = small ? "modal modal-sm" : "modal";
    box.innerHTML = html;
    document.getElementById("modalBg").classList.add("open");
  }
  function closeModal() {
    document.getElementById("modalBg").classList.remove("open");
  }
  document.getElementById("modalBg").addEventListener("click", (e) => {
    if (e.target.id === "modalBg") closeModal();
  });

  // === Overview ===
  async function renderOverview() {
    const recent = await loadDashboard();
    const catBars = (catalog.categories || []).map(c => {
      const cnt = (catalog.services || []).filter(s => s.categoryId === c.id).length;
      const pct = stats.servicesCount ? Math.round((cnt / stats.servicesCount) * 100) : 0;
      return `<div style="margin-bottom:10px;">
        <div class="between" style="font-size:12px;margin-bottom:4px;">
          <span>${iconEmoji(c.iconKey)} ${esc(c.titleFa)}</span>
          <strong>${toFa(cnt)} خدمت (${toFa(pct)}٪)</strong>
        </div>
        <div style="height:8px;border-radius:99px;background:rgba(255,255,255,.07);overflow:hidden;">
          <div style="height:100%;width:${pct}%;background:${esc(c.colorHex)};border-radius:99px;"></div>
        </div>
      </div>`;
    }).join("");

    const recentRows = recent.map(o => {
      const st = STATUS_META[o.status_code] || STATUS_META.pending;
      return `<tr>
        <td><strong>${esc(o.tracking_code)}</strong></td>
        <td>${esc(o.service_title)}</td>
        <td>${esc(o.user_name || o.user_phone || "—")}</td>
        <td><span class="badge ${st.cls}">${st.label}</span></td>
      </tr>`;
    }).join("") || `<tr><td colspan="4" style="text-align:center;color:var(--muted);padding:22px;">سفارشی ثبت نشده است.</td></tr>`;

    document.getElementById("tab-overview").innerHTML = `
      <div class="kpi-grid">
        <div class="kpi"><div class="kpi-ico" style="background:rgba(42,109,244,.2);">🧩</div><div><div class="kpi-val">${toFa(stats.servicesCount || 0)}</div><div class="kpi-lbl">کل خدمات فعال</div></div></div>
        <div class="kpi"><div class="kpi-ico" style="background:rgba(25,195,125,.2);">🏠</div><div><div class="kpi-val">${toFa(stats.remoteCount || 0)}</div><div class="kpi-lbl">خدمت دورکاری</div></div></div>
        <div class="kpi"><div class="kpi-ico" style="background:rgba(139,92,246,.2);">📋</div><div><div class="kpi-val">${toFa(stats.fieldsCount || 0)}</div><div class="kpi-lbl">فیلد فرم پویا</div></div></div>
        <div class="kpi"><div class="kpi-ico" style="background:rgba(245,158,11,.2);">📦</div><div><div class="kpi-val">${toFa(stats.activeOrders || 0)}</div><div class="kpi-lbl">سفارش فعال</div></div></div>
        <div class="kpi"><div class="kpi-ico" style="background:rgba(14,165,233,.2);">👥</div><div><div class="kpi-val">${toFa(stats.usersCount || 0)}</div><div class="kpi-lbl">کاربران ثبت‌نام‌شده</div></div></div>
      </div>
      <div class="two-col">
        <div class="card">
          <div class="between" style="margin-bottom:12px;">
            <h3 style="margin:0;font-size:15px;">آخرین سفارش‌ها</h3>
            <button class="btn btn-sm btn-ghost" id="ovGoOrders">مشاهده همه</button>
          </div>
          <div class="tbl-wrap"><table><thead><tr><th>کد پیگیری</th><th>خدمت</th><th>مشتری</th><th>وضعیت</th></tr></thead><tbody>${recentRows}</tbody></table></div>
        </div>
        <div class="card">
          <h3 style="margin:0 0 12px;font-size:15px;">توزیع خدمات در دسته‌بندی‌ها</h3>
          ${catBars}
        </div>
      </div>`;
    document.getElementById("ovGoOrders").onclick = () => document.querySelector('[data-tab="orders"]').click();
  }

  // === Categories ===
  function renderCategories() {
    const cards = (catalog.categories || []).map(c => `
      <div class="card" style="display:flex;flex-direction:column;gap:10px;">
        <div class="between">
          <div class="row">
            <div style="width:46px;height:46px;border-radius:14px;background:${esc(c.colorHex)}26;display:grid;place-items:center;font-size:22px;border:1px solid ${esc(c.colorHex)}55;">${iconEmoji(c.iconKey)}</div>
            <div>
              <div style="font-weight:800;font-size:14px;">${esc(c.titleFa)}</div>
              <div style="font-size:11px;color:var(--muted);">${esc(c.shortTitleFa)} • ${toFa((catalog.services || []).filter(s => s.categoryId === c.id).length)} خدمت</div>
            </div>
          </div>
          <span class="badge ${c.isActive ? "badge-mint" : "badge-rose"}">${c.isActive ? "فعال" : "مخفی"}</span>
        </div>
        <div style="font-size:12px;color:var(--muted);min-height:30px;">${esc(c.subtitleFa)}</div>
        <div class="row">
          <button class="btn btn-sm btn-ghost" data-edit-cat="${esc(c.id)}">✏️ ویرایش</button>
          <button class="btn btn-sm btn-rose" data-del-cat="${esc(c.id)}">🗑️ حذف</button>
        </div>
      </div>`).join("");

    document.getElementById("tab-categories").innerHTML = `
      <div class="between" style="margin-bottom:14px;">
        <p style="margin:0;color:var(--muted);font-size:13px;">هر تغییر مستقیم در دیتابیس MySQL ذخیره و در اپلیکیشن اندروید به‌روز می‌شود.</p>
        <button class="btn btn-mint" id="btnAddCat">➕ افزودن دسته‌بندی</button>
      </div>
      <div class="grid-cards">${cards}</div>`;

    document.getElementById("btnAddCat").onclick = () => openCategoryModal(null);
    document.querySelectorAll("[data-edit-cat]").forEach(b => b.onclick = () => openCategoryModal(catalog.categories.find(x => x.id === b.dataset.editCat)));
    document.querySelectorAll("[data-del-cat]").forEach(b => b.onclick = async () => {
      if (!confirm("این دسته‌بندی و خدمات مرتبط با آن حذف شوند؟")) return;
      await api("admin/categories", "DELETE", { id: b.dataset.delCat });
      showToast("دسته‌بندی حذف شد.");
      await loadDashboard(); renderCategories();
    });
  }

  function openCategoryModal(existing) {
    const c = existing || { id: "cat_" + Date.now().toString(36), titleFa: "", shortTitleFa: "", iconKey: "doc", colorHex: "#1668F3", subtitleFa: "", sortOrder: catalog.categories.length + 1, isActive: true };
    let selIcon = c.iconKey || "doc";
    let selColor = c.colorHex || "#1668F3";

    openModal(`
      <div class="between" style="margin-bottom:14px;"><h3 style="margin:0;">${existing ? "ویرایش دسته‌بندی" : "افزودن دسته‌بندی جدید"}</h3><button class="btn btn-sm btn-ghost" id="mClose">✕</button></div>
      <div class="two-col" style="grid-template-columns:1.25fr 0.75fr;">
        <div>
          <div class="field"><label>نام کامل</label><input id="catTitle" class="input" value="${esc(c.titleFa)}"></div>
          <div class="row">
            <div class="field" style="flex:1;"><label>نام کوتاه (نمایش در کاشی)</label><input id="catShort" class="input" value="${esc(c.shortTitleFa)}"></div>
            <div class="field" style="width:110px;"><label>ترتیب</label><input id="catSort" class="input" type="number" value="${esc(c.sortOrder)}"></div>
          </div>
          <div class="field"><label>توضیح کوتاه</label><input id="catSub" class="input" value="${esc(c.subtitleFa)}"></div>
          <label class="row" style="font-size:13px;cursor:pointer;margin-bottom:10px;"><input id="catActive" type="checkbox" ${c.isActive !== false ? "checked" : ""}> نمایش در اپلیکیشن</label>
          <div class="field"><label>انتخاب آیکون (پک ۲۶ عددی)</label><div id="catIconGrid" class="icon-grid"></div></div>
          <div class="field"><label>رنگ</label><div id="catSwatches" class="swatch-row"></div></div>
        </div>
        <div class="card" style="text-align:center;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:10px;">
          <div style="font-size:12px;color:var(--muted);">پیش‌نمایش کاشی در موبایل</div>
          <div id="catPrevBox" style="width:86px;height:86px;border-radius:24px;display:grid;place-items:center;font-size:38px;"></div>
          <div id="catPrevName" style="font-weight:800;font-size:15px;"></div>
        </div>
      </div>
      <div class="row" style="justify-content:flex-end;margin-top:16px;">
        <button class="btn btn-mint" id="mSaveCat">ذخیره و همگام‌سازی فوری</button>
      </div>`, false);

    function syncPrev() {
      const box = document.getElementById("catPrevBox");
      box.textContent = iconEmoji(selIcon);
      box.style.background = selColor + "26";
      box.style.border = "1.5px solid " + selColor + "66";
      document.getElementById("catPrevName").textContent = document.getElementById("catShort").value || document.getElementById("catTitle").value || "دسته";
    }
    const ig = document.getElementById("catIconGrid");
    ICON_PACK.forEach(ic => {
      const b = document.createElement("button"); b.type = "button"; b.className = "ico-btn" + (ic.key === selIcon ? " selected" : "");
      b.title = ic.label; b.textContent = ic.emoji;
      b.onclick = () => { selIcon = ic.key; ig.querySelectorAll(".ico-btn").forEach(x => x.classList.remove("selected")); b.classList.add("selected"); syncPrev(); };
      ig.appendChild(b);
    });
    const sw = document.getElementById("catSwatches");
    COLOR_SWATCHES.forEach(col => {
      const d = document.createElement("div"); d.className = "swatch" + (col.toUpperCase() === selColor.toUpperCase() ? " selected" : "");
      d.style.background = col;
      d.onclick = () => { selColor = col; sw.querySelectorAll(".swatch").forEach(x => x.classList.remove("selected")); d.classList.add("selected"); syncPrev(); };
      sw.appendChild(d);
    });
    document.getElementById("catTitle").oninput = syncPrev;
    document.getElementById("catShort").oninput = syncPrev;
    syncPrev();

    document.getElementById("mClose").onclick = closeModal;
    document.getElementById("mSaveCat").onclick = async () => {
      await api("admin/categories", "POST", {
        id: c.id,
        titleFa: document.getElementById("catTitle").value.trim(),
        shortTitleFa: document.getElementById("catShort").value.trim(),
        iconKey: selIcon,
        colorHex: selColor,
        subtitleFa: document.getElementById("catSub").value.trim(),
        sortOrder: Number(document.getElementById("catSort").value) || 0,
        isActive: document.getElementById("catActive").checked
      });
      closeModal(); showToast("✅ دسته‌بندی ذخیره و با اپ همگام‌سازی شد.");
      await loadDashboard(); renderCategories();
    };
  }

  // === Services & Dynamic Form Builder ===
  function renderServices() {
    const filtered = (catalog.services || []).filter(s => {
      if (serviceCatFilter !== "all" && s.categoryId !== serviceCatFilter) return false;
      if (serviceSearch.trim()) {
        const q = serviceSearch.trim().toLowerCase();
        return (s.titleFa || "").toLowerCase().includes(q) || (s.shortTitleFa || "").toLowerCase().includes(q);
      }
      return true;
    });

    const catOpts = `<option value="all">همه دسته‌ها (${toFa(catalog.services.length)})</option>` +
      catalog.categories.map(c => `<option value="${esc(c.id)}" ${serviceCatFilter === c.id ? "selected" : ""}>${esc(c.titleFa)}</option>`).join("");

    const rows = filtered.map(s => {
      const cat = catalog.categories.find(c => c.id === s.categoryId);
      const ik = s.iconKey || (cat && cat.iconKey) || "doc";
      return `<tr>
        <td>
          <div class="row" style="flex-wrap:nowrap;">
            <div style="width:40px;height:40px;border-radius:12px;background:${esc(s.accentHex)}24;display:grid;place-items:center;font-size:19px;flex-shrink:0;">${iconEmoji(ik)}</div>
            <div><div style="font-weight:700;">${esc(s.titleFa)}</div><div style="font-size:11px;color:var(--muted);">${esc(cat ? cat.shortTitleFa : s.categoryId)}</div></div>
          </div>
        </td>
        <td>${formatToman(s.feeToman)}</td>
        <td>${s.isRemote ? '<span class="badge badge-mint">دورکاری</span>' : '<span class="badge badge-amber">حضوری</span>'}</td>
        <td><span class="badge badge-purple">${toFa((s.formFields || []).length)} فیلد</span> • <span class="badge">${toFa((s.requiredDocs || []).length)} مدرک</span></td>
        <td>
          <div class="row">
            <button class="btn btn-sm btn-ghost" data-edit-srv="${esc(s.id)}">🧩 ویرایش و فرم‌ساز</button>
            <button class="btn btn-sm btn-rose" data-del-srv="${esc(s.id)}">حذف</button>
          </div>
        </td>
      </tr>`;
    }).join("") || `<tr><td colspan="5" style="text-align:center;color:var(--muted);padding:24px;">خدمتی یافت نشد.</td></tr>`;

    document.getElementById("tab-services").innerHTML = `
      <div class="card" style="margin-bottom:14px;">
        <div class="between">
          <div class="row" style="flex:1;">
            <input id="srvSearch" class="input" style="max-width:260px;" placeholder="جستجوی خدمت..." value="${esc(serviceSearch)}">
            <select id="srvCatFilter" class="select" style="max-width:220px;">${catOpts}</select>
          </div>
          <button class="btn btn-mint" id="btnAddSrv">➕ افزودن خدمت جدید + فرم اختصاصی</button>
        </div>
      </div>
      <div class="card"><div class="tbl-wrap"><table>
        <thead><tr><th>خدمت</th><th>تعرفه</th><th>روش</th><th>فرم و مدارک</th><th>عملیات</th></tr></thead>
        <tbody>${rows}</tbody>
      </table></div></div>`;

    document.getElementById("srvSearch").oninput = e => { serviceSearch = e.target.value; renderServices(); };
    document.getElementById("srvCatFilter").onchange = e => { serviceCatFilter = e.target.value; renderServices(); };
    document.getElementById("btnAddSrv").onclick = () => openServiceModal(null);
    document.querySelectorAll("[data-edit-srv]").forEach(b => b.onclick = () => openServiceModal(catalog.services.find(x => x.id === b.dataset.editSrv)));
    document.querySelectorAll("[data-del-srv]").forEach(b => b.onclick = async () => {
      if (!confirm("این خدمت و تمام فیلدهای فرم آن حذف شوند؟")) return;
      await api("admin/services", "DELETE", { id: b.dataset.delSrv });
      showToast("خدمت حذف شد.");
      await loadDashboard(); renderServices();
    });
  }

  function openServiceModal(existing) {
    const base = existing ? JSON.parse(JSON.stringify(existing)) : {
      id: "srv_" + Date.now().toString(36),
      categoryId: (catalog.categories[0] && catalog.categories[0].id) || "vehicle",
      titleFa: "", shortTitleFa: "", iconKey: "doc", descriptionFa: "", simpleTipFa: "",
      feeToman: 50000, turnaroundFa: "۳۰ دقیقه", estimatedMinutes: 30,
      isRemote: true, isPopular: false, badgeTextFa: "", accentHex: "#1668F3",
      requiredDocs: ["تصویر کارت ملی"], stepsFa: ["ثبت اطلاعات", "بررسی کارشناس", "ارسال نتیجه"],
      formFields: [], sortOrder: catalog.services.length + 1, isActive: true
    };
    let selIcon = base.iconKey || "doc";
    let selColor = base.accentHex || "#1668F3";
    let fields = Array.isArray(base.formFields) ? base.formFields : [];
    let docs = Array.isArray(base.requiredDocs) ? base.requiredDocs : [];
    let steps = Array.isArray(base.stepsFa) ? base.stepsFa : [];

    const catOpts = catalog.categories.map(c => `<option value="${esc(c.id)}" ${base.categoryId === c.id ? "selected" : ""}>${esc(c.titleFa)}</option>`).join("");

    openModal(`
      <div class="between" style="margin-bottom:14px;"><h3 style="margin:0;">${existing ? "ویرایش خدمت و فرم‌ساز پویا" : "تعریف خدمت جدید"}</h3><button class="btn btn-sm btn-ghost" id="mClose">✕</button></div>
      <div class="two-col" style="grid-template-columns:1.35fr 0.78fr;">
        <div style="max-height:70vh;overflow-y:auto;padding-left:6px;">
          <div class="card" style="margin-bottom:12px;">
            <div class="row">
              <div class="field" style="flex:1.4;"><label>عنوان کامل</label><input id="sTitle" class="input" value="${esc(base.titleFa)}"></div>
              <div class="field" style="flex:1;"><label>عنوان کوتاه</label><input id="sShort" class="input" value="${esc(base.shortTitleFa)}"></div>
            </div>
            <div class="row">
              <div class="field" style="flex:1;"><label>دسته‌بندی</label><select id="sCat" class="select">${catOpts}</select></div>
              <div class="field" style="flex:1;"><label>هزینه (تومان)</label><input id="sFee" class="input" type="number" value="${esc(base.feeToman)}"></div>
              <div class="field" style="flex:1;"><label>زمان تقریبی</label><input id="sTurn" class="input" value="${esc(base.turnaroundFa)}"></div>
              <div class="field" style="width:110px;"><label>دقیقه</label><input id="sEst" class="input" type="number" value="${esc(base.estimatedMinutes || 30)}"></div>
            </div>
            <div class="row" style="margin-bottom:10px;">
              <label class="row" style="font-size:13px;cursor:pointer;"><input id="sRemote" type="checkbox" ${base.isRemote ? "checked" : ""}> دورکاری</label>
              <label class="row" style="font-size:13px;cursor:pointer;"><input id="sPop" type="checkbox" ${base.isPopular ? "checked" : ""}> پرطرفدار</label>
              <label class="row" style="font-size:13px;cursor:pointer;"><input id="sActive" type="checkbox" ${base.isActive !== false ? "checked" : ""}> فعال</label>
              <input id="sBadge" class="input" style="max-width:150px;" placeholder="برچسب (مثلاً فوری)" value="${esc(base.badgeTextFa || "")}">
            </div>
            <div class="field"><label>راهنمای ساده</label><input id="sTip" class="input" value="${esc(base.simpleTipFa)}"></div>
            <div class="field"><label>توضیحات کامل</label><textarea id="sDesc" class="textarea">${esc(base.descriptionFa)}</textarea></div>
            <div class="field"><label>آیکون اختصاصی (پک ۲۶ عددی)</label><div id="sIconGrid" class="icon-grid"></div></div>
            <div class="field"><label>رنگ</label><div id="sSwatches" class="swatch-row"></div></div>
          </div>
          <div class="card" style="margin-bottom:12px;">
            <div class="between" style="margin-bottom:8px;"><h4 style="margin:0;font-size:14px;">مدارک مورد نیاز</h4><button type="button" class="btn btn-sm btn-ghost" id="btnAddDoc">➕ مدرک</button></div>
            <div id="docsWrap"></div>
          </div>
          <div class="card" style="margin-bottom:12px;">
            <div class="between" style="margin-bottom:8px;"><h4 style="margin:0;font-size:14px;">مراحل انجام کار</h4><button type="button" class="btn btn-sm btn-ghost" id="btnAddStep">➕ مرحله</button></div>
            <div id="stepsWrap"></div>
          </div>
          <div class="card">
            <div class="between" style="margin-bottom:10px;">
              <h4 style="margin:0;font-size:14px;">🧩 فیلدهای فرم‌ساز پویا</h4>
              <button type="button" class="btn btn-sm btn-purple" id="btnAddField">➕ فیلد جدید</button>
            </div>
            <div id="fieldsWrap"></div>
          </div>
        </div>
        <div>
          <div class="phone-preview">
            <div class="pv-notch"></div>
            <div class="pv-card">
              <div class="row">
                <div id="pvIcon" style="width:44px;height:44px;border-radius:14px;display:grid;place-items:center;font-size:22px;"></div>
                <div style="flex:1;"><div id="pvTitle" style="font-weight:800;font-size:13px;"></div><div id="pvMeta" style="font-size:11px;color:var(--muted);"></div></div>
              </div>
            </div>
            <div style="font-size:11px;color:var(--muted);margin-bottom:6px;font-weight:700;">پیش‌نمایش زنده فرم در اپلیکیشن:</div>
            <div id="pvFields"></div>
          </div>
        </div>
      </div>
      <div class="row" style="justify-content:flex-end;margin-top:16px;">
        <button class="btn btn-mint" id="mSaveSrv">💾 ذخیره در دیتابیس و همگام‌سازی فوری</button>
      </div>`, false);

    function renderPreview() {
      const box = document.getElementById("pvIcon");
      box.textContent = iconEmoji(selIcon);
      box.style.background = selColor + "28";
      box.style.border = "1px solid " + selColor + "66";
      document.getElementById("pvTitle").textContent = document.getElementById("sTitle").value || "عنوان خدمت";
      document.getElementById("pvMeta").textContent = `${document.getElementById("sRemote").checked ? "دورکاری" : "حضوری"} • ${formatToman(document.getElementById("sFee").value)}`;
      const pf = document.getElementById("pvFields");
      pf.innerHTML = fields.length ? fields.map(f => {
        const mark = f.required ? " *" : "";
        if (f.type === "IMAGE") return `<div class="pv-field" style="border-style:dashed;text-align:center;">📷 ${esc(f.labelFa || "تصویر")}${mark}</div>`;
        if (f.type === "CHECKBOX") return `<div class="pv-field">☑️ ${esc(f.labelFa || "تأیید")}${mark}</div>`;
        return `<div class="pv-field"><strong style="color:#fff;font-size:11px;">${esc(f.labelFa || "فیلد")}${mark}</strong><div style="font-size:10px;opacity:.75;">${esc(f.hintFa || f.type)}</div></div>`;
      }).join("") : `<div style="font-size:11px;color:var(--muted);text-align:center;padding:8px;">فیلدی تعریف نشده است.</div>`;
    }

    function renderDocs() {
      const w = document.getElementById("docsWrap"); w.innerHTML = "";
      docs.forEach((d, i) => {
        const r = document.createElement("div"); r.className = "row"; r.style.marginBottom = "6px";
        r.innerHTML = `<input class="input" style="flex:1;" value="${esc(d)}"><button type="button" class="btn btn-sm btn-rose">حذف</button>`;
        r.querySelector("input").oninput = e => docs[i] = e.target.value;
        r.querySelector("button").onclick = () => { docs.splice(i, 1); renderDocs(); };
        w.appendChild(r);
      });
    }
    function renderSteps() {
      const w = document.getElementById("stepsWrap"); w.innerHTML = "";
      steps.forEach((st, i) => {
        const r = document.createElement("div"); r.className = "row"; r.style.marginBottom = "6px";
        r.innerHTML = `<span class="badge">${toFa(i + 1)}</span><input class="input" style="flex:1;" value="${esc(st)}"><button type="button" class="btn btn-sm btn-rose">حذف</button>`;
        r.querySelector("input").oninput = e => steps[i] = e.target.value;
        r.querySelector("button").onclick = () => { steps.splice(i, 1); renderSteps(); };
        w.appendChild(r);
      });
    }
    function renderFields() {
      const w = document.getElementById("fieldsWrap"); w.innerHTML = "";
      fields.forEach((f, i) => {
        const item = document.createElement("div"); item.className = "dyn-item";
        const typeOpts = FIELD_TYPES.map(t => `<option value="${t.value}" ${f.type === t.value ? "selected" : ""}>${t.label}</option>`).join("");
        item.innerHTML = `
          <div class="between" style="margin-bottom:8px;">
            <span class="badge badge-purple">فیلد ${toFa(i + 1)}</span>
            <div class="row"><button type="button" class="btn btn-sm btn-ghost" data-up>↑</button><button type="button" class="btn btn-sm btn-ghost" data-dn>↓</button><button type="button" class="btn btn-sm btn-rose" data-rm>حذف</button></div>
          </div>
          <div class="row">
            <div class="field" style="flex:1.2;margin-bottom:6px;"><label>عنوان نمایشی</label><input class="input" data-lbl value="${esc(f.labelFa)}"></div>
            <div class="field" style="flex:1;margin-bottom:6px;"><label>نوع فیلد</label><select class="select" data-type>${typeOpts}</select></div>
            <div class="field" style="width:125px;margin-bottom:6px;"><label>کلید</label><input class="input" data-key value="${esc(f.key)}"></div>
          </div>
          <div class="row">
            <input class="input" data-hint style="flex:1;" placeholder="راهنما..." value="${esc(f.hintFa || "")}">
            <label class="row" style="font-size:12px;cursor:pointer;"><input type="checkbox" data-req ${f.required ? "checked" : ""}> الزامی</label>
          </div>
          <div data-opts-wrap class="${f.type === "SELECT" ? "" : "hidden"}" style="margin-top:8px;">
            <input class="input" data-opts placeholder="گزینه‌ها با ویرگول انگلیسی (,)" value="${esc((f.options || []).join(", "))}">
          </div>`;
        item.querySelector("[data-lbl]").oninput = e => { f.labelFa = e.target.value; renderPreview(); };
        item.querySelector("[data-key]").oninput = e => { f.key = e.target.value.replace(/[^a-zA-Z0-9_-]/g, ""); };
        item.querySelector("[data-hint]").oninput = e => { f.hintFa = e.target.value; renderPreview(); };
        item.querySelector("[data-req]").onchange = e => { f.required = e.target.checked; renderPreview(); };
        item.querySelector("[data-type]").onchange = e => { f.type = e.target.value; item.querySelector("[data-opts-wrap]").classList.toggle("hidden", f.type !== "SELECT"); renderPreview(); };
        item.querySelector("[data-opts]").oninput = e => { f.options = e.target.value.split(",").map(x => x.trim()).filter(Boolean); };
        item.querySelector("[data-up]").onclick = () => { if (i > 0) { [fields[i-1], fields[i]] = [fields[i], fields[i-1]]; renderFields(); renderPreview(); } };
        item.querySelector("[data-dn]").onclick = () => { if (i < fields.length - 1) { [fields[i+1], fields[i]] = [fields[i], fields[i+1]]; renderFields(); renderPreview(); } };
        item.querySelector("[data-rm]").onclick = () => { fields.splice(i, 1); renderFields(); renderPreview(); };
        w.appendChild(item);
      });
    }

    const ig = document.getElementById("sIconGrid");
    ICON_PACK.forEach(ic => {
      const b = document.createElement("button"); b.type = "button"; b.className = "ico-btn" + (ic.key === selIcon ? " selected" : "");
      b.title = ic.label; b.textContent = ic.emoji;
      b.onclick = () => { selIcon = ic.key; ig.querySelectorAll(".ico-btn").forEach(x => x.classList.remove("selected")); b.classList.add("selected"); renderPreview(); };
      ig.appendChild(b);
    });
    const sw = document.getElementById("sSwatches");
    COLOR_SWATCHES.forEach(col => {
      const d = document.createElement("div"); d.className = "swatch" + (col.toUpperCase() === selColor.toUpperCase() ? " selected" : "");
      d.style.background = col;
      d.onclick = () => { selColor = col; sw.querySelectorAll(".swatch").forEach(x => x.classList.remove("selected")); d.classList.add("selected"); renderPreview(); };
      sw.appendChild(d);
    });

    document.getElementById("btnAddDoc").onclick = () => { docs.push(""); renderDocs(); };
    document.getElementById("btnAddStep").onclick = () => { steps.push(""); renderSteps(); };
    document.getElementById("btnAddField").onclick = () => {
      fields.push({ key: "field_" + (fields.length + 1), labelFa: "فیلد جدید", type: "TEXT", hintFa: "", required: true, options: [] });
      renderFields(); renderPreview();
    };
    ["sTitle", "sFee", "sRemote"].forEach(id => {
      document.getElementById(id).addEventListener("input", renderPreview);
      document.getElementById(id).addEventListener("change", renderPreview);
    });

    renderDocs(); renderSteps(); renderFields(); renderPreview();

    document.getElementById("mClose").onclick = closeModal;
    document.getElementById("mSaveSrv").onclick = async () => {
      await api("admin/services", "POST", {
        id: base.id,
        categoryId: document.getElementById("sCat").value,
        titleFa: document.getElementById("sTitle").value.trim(),
        shortTitleFa: document.getElementById("sShort").value.trim(),
        descriptionFa: document.getElementById("sDesc").value.trim(),
        simpleTipFa: document.getElementById("sTip").value.trim(),
        feeToman: Number(document.getElementById("sFee").value) || 0,
        turnaroundFa: document.getElementById("sTurn").value.trim(),
        estimatedMinutes: Number(document.getElementById("sEst").value) || 30,
        isRemote: document.getElementById("sRemote").checked,
        isPopular: document.getElementById("sPop").checked,
        isActive: document.getElementById("sActive").checked,
        badgeTextFa: document.getElementById("sBadge").value.trim(),
        accentHex: selColor,
        iconKey: selIcon,
        requiredDocs: docs.filter(Boolean),
        stepsFa: steps.filter(Boolean),
        formFields: fields,
        sortOrder: base.sortOrder || 0
      });
      closeModal(); showToast("✅ خدمت و فیلدهای فرم ذخیره و نسخه کاتالوگ افزایش یافت.");
      await loadDashboard(); renderServices();
    };
  }

  // === Featured Offers ===
  function renderOffers() {
    const cards = (catalog.featuredOffers || []).map(o => `
      <div class="card" style="background:linear-gradient(135deg, ${esc(o.colorHex)}, ${esc(o.accentHex)});border:none;">
        <span class="badge" style="background:rgba(255,255,255,.22);color:#fff;">${esc(o.badgeFa)}</span>
        <h3 style="margin:10px 0 4px;">${esc(o.titleFa)}</h3>
        <p style="margin:0 0 12px;font-size:12px;opacity:.9;">${esc(o.subtitleFa)}</p>
        <div class="row">
          <button class="btn btn-sm" style="background:rgba(0,0,0,.3);" data-edit-off="${esc(o.id)}">ویرایش</button>
          <button class="btn btn-sm" style="background:rgba(244,63,94,.45);" data-del-off="${esc(o.id)}">حذف</button>
        </div>
      </div>`).join("");

    document.getElementById("tab-offers").innerHTML = `
      <div class="between" style="margin-bottom:14px;">
        <p style="margin:0;color:var(--muted);font-size:13px;">مدیریت بنرهای ویژه صفحه اصلی اپلیکیشن</p>
        <button class="btn btn-mint" id="btnAddOff">➕ افزودن بنر</button>
      </div>
      <div class="grid-cards">${cards}</div>`;

    document.getElementById("btnAddOff").onclick = () => openOfferModal(null);
    document.querySelectorAll("[data-edit-off]").forEach(b => b.onclick = () => openOfferModal(catalog.featuredOffers.find(x => x.id === b.dataset.editOff)));
    document.querySelectorAll("[data-del-off]").forEach(b => b.onclick = async () => {
      if (!confirm("این بنر حذف شود؟")) return;
      await api("admin/offers", "DELETE", { id: b.dataset.delOff });
      await loadDashboard(); renderOffers();
    });
  }

  function openOfferModal(existing) {
    const o = existing || { id: "offer_" + Date.now().toString(36), serviceId: (catalog.services[0]?.id || ""), badgeFa: "پیشنهاد ویژه", titleFa: "", subtitleFa: "", buttonFa: "شروع سفارش", colorHex: "#1668F3", accentHex: "#1FE0A1", imageKey: "car", sortOrder: catalog.featuredOffers.length + 1, isActive: true };
    const srvOpts = catalog.services.map(s => `<option value="${esc(s.id)}" ${o.serviceId === s.id ? "selected" : ""}>${esc(s.titleFa)}</option>`).join("");
    openModal(`
      <div class="between" style="margin-bottom:12px;"><h3 style="margin:0;">${existing ? "ویرایش بنر" : "افزودن بنر جدید"}</h3><button class="btn btn-sm btn-ghost" id="mClose">✕</button></div>
      <div class="field"><label>برچسب</label><input id="oBadge" class="input" value="${esc(o.badgeFa)}"></div>
      <div class="field"><label>عنوان</label><input id="oTitle" class="input" value="${esc(o.titleFa)}"></div>
      <div class="field"><label>زیرعنوان</label><input id="oSub" class="input" value="${esc(o.subtitleFa)}"></div>
      <div class="field"><label>متن دکمه</label><input id="oBtn" class="input" value="${esc(o.buttonFa)}"></div>
      <div class="field"><label>خدمت مقصد</label><select id="oSrv" class="select">${srvOpts}</select></div>
      <div class="row">
        <div class="field" style="flex:1;"><label>رنگ اول</label><input id="oC1" class="input" type="color" value="${esc(o.colorHex)}" style="height:42px;"></div>
        <div class="field" style="flex:1;"><label>رنگ دوم</label><input id="oC2" class="input" type="color" value="${esc(o.accentHex)}" style="height:42px;"></div>
      </div>
      <div class="row" style="justify-content:flex-end;margin-top:12px;"><button class="btn btn-mint" id="oSave">ذخیره بنر</button></div>`, true);
    document.getElementById("mClose").onclick = closeModal;
    document.getElementById("oSave").onclick = async () => {
      await api("admin/offers", "POST", {
        id: o.id, serviceId: document.getElementById("oSrv").value,
        badgeFa: document.getElementById("oBadge").value.trim(),
        titleFa: document.getElementById("oTitle").value.trim(),
        subtitleFa: document.getElementById("oSub").value.trim(),
        buttonFa: document.getElementById("oBtn").value.trim(),
        colorHex: document.getElementById("oC1").value.toUpperCase(),
        accentHex: document.getElementById("oC2").value.toUpperCase(),
        imageKey: o.imageKey || "car", sortOrder: o.sortOrder || 0, isActive: true
      });
      closeModal(); showToast("✅ بنر ذخیره شد."); await loadDashboard(); renderOffers();
    };
  }

  // === Orders & Chat ===
  async function renderOrders() {
    const q = new URLSearchParams({ status: orderStatusFilter, q: orderSearch }).toString();
    const res = await api("admin/orders", "GET", null, q);
    orders = res.orders || [];
    const rows = orders.map(o => {
      const st = STATUS_META[o.status_code] || STATUS_META.pending;
      return `<tr>
        <td><strong>${esc(o.tracking_code)}</strong></td>
        <td>${esc(o.service_title)}</td>
        <td>${esc(o.user_name || "—")}<div style="font-size:11px;color:var(--muted);">${esc(o.user_phone)}</div></td>
        <td>${formatToman(o.fee_toman)}</td>
        <td><span class="badge ${st.cls}">${st.label}</span></td>
        <td><button class="btn btn-sm btn-ghost" data-ord="${o.id}">مدیریت و گفتگو</button></td>
      </tr>`;
    }).join("") || `<tr><td colspan="6" style="text-align:center;color:var(--muted);padding:24px;">سفارشی پیدا نشد.</td></tr>`;

    document.getElementById("tab-orders").innerHTML = `
      <div class="card" style="margin-bottom:14px;">
        <div class="between">
          <div class="row" style="flex:1;">
            <input id="ordQ" class="input" style="max-width:250px;" placeholder="کد پیگیری، نام یا موبایل..." value="${esc(orderSearch)}">
            <select id="ordSt" class="select" style="max-width:180px;">
              <option value="all" ${orderStatusFilter === "all" ? "selected" : ""}>همه وضعیت‌ها</option>
              <option value="pending" ${orderStatusFilter === "pending" ? "selected" : ""}>ثبت‌شده</option>
              <option value="reviewing" ${orderStatusFilter === "reviewing" ? "selected" : ""}>بررسی مدارک</option>
              <option value="in_progress" ${orderStatusFilter === "in_progress" ? "selected" : ""}>در حال انجام</option>
              <option value="completed" ${orderStatusFilter === "completed" ? "selected" : ""}>تکمیل‌شده</option>
              <option value="cancelled" ${orderStatusFilter === "cancelled" ? "selected" : ""}>لغوشده</option>
            </select>
          </div>
          <button class="btn btn-sm btn-ghost" id="btnOrdRef">🔄 تازه‌سازی</button>
        </div>
      </div>
      <div class="card"><div class="tbl-wrap"><table>
        <thead><tr><th>کد پیگیری</th><th>خدمت</th><th>مشتری</th><th>مبلغ</th><th>وضعیت</th><th>عملیات</th></tr></thead>
        <tbody>${rows}</tbody>
      </table></div></div>`;

    document.getElementById("ordSt").onchange = e => { orderStatusFilter = e.target.value; renderOrders(); };
    document.getElementById("ordQ").onchange = e => { orderSearch = e.target.value; renderOrders(); };
    document.getElementById("btnOrdRef").onclick = renderOrders;
    document.querySelectorAll("[data-ord]").forEach(b => b.onclick = () => openOrderModal(b.dataset.ord));
  }

  async function openOrderModal(id) {
    const res = await api("admin/order-detail", "GET", null, "id=" + encodeURIComponent(id));
    const o = res.order;
    const msgs = res.messages || [];
    let fieldsObj = {};
    try { fieldsObj = JSON.parse(o.submitted_fields_json || "{}"); } catch {}
    const fieldsHtml = Object.entries(fieldsObj).map(([k, v]) =>
      `<div class="between" style="padding:6px 0;border-bottom:1px solid var(--border);font-size:12px;"><span style="color:var(--muted);">${esc(k)}</span><strong>${esc(v === "true" ? "تأیید شده" : v)}</strong></div>`
    ).join("") || `<div style="font-size:12px;color:var(--muted);">فیلد اختصاصی ارسال نشده است.</div>`;
    const chatHtml = msgs.map(m => `<div class="msg ${Number(m.is_from_user) ? "msg-user" : "msg-admin"}">${esc(m.message_text)}</div>`).join("") || `<div style="font-size:12px;color:var(--muted);">پیامی ثبت نشده است.</div>`;
    const stOpts = Object.entries(STATUS_META).map(([k, m]) => `<option value="${k}" ${o.status_code === k ? "selected" : ""}>${m.label}</option>`).join("");

    openModal(`
      <div class="between" style="margin-bottom:12px;"><h3 style="margin:0;">سفارش ${esc(o.tracking_code)}</h3><button class="btn btn-sm btn-ghost" id="mClose">✕</button></div>
      <div style="font-size:13px;margin-bottom:10px;"><strong>${esc(o.service_title)}</strong> — ${esc(o.user_name || "")} (${esc(o.user_phone)})</div>
      <div class="card" style="padding:12px;margin-bottom:12px;">${fieldsHtml}</div>
      <div class="field"><label>گفتگوی سفارش</label><div class="chat-box">${chatHtml}</div></div>
      <div class="row">
        <div class="field" style="flex:1;"><label>وضعیت سفارش</label><select id="omSt" class="select">${stOpts}</select></div>
        <div class="field" style="width:140px;"><label>زمان تحویل (دقیقه)</label><input id="omEst" class="input" type="number" value="${esc(o.estimated_minutes || 30)}"></div>
      </div>
      <div class="field"><label>یادداشت داخلی کارشناس</label><input id="omNote" class="input" value="${esc(o.admin_note || "")}"></div>
      <div class="field"><label>ارسال پاسخ جدید به مشتری (اختیاری)</label><textarea id="omReply" class="textarea" placeholder="پیام برای کاربر..."></textarea></div>
      <div class="row" style="justify-content:flex-end;"><button class="btn btn-mint" id="omSave">ذخیره تغییرات سفارش</button></div>`, true);

    document.getElementById("mClose").onclick = closeModal;
    document.getElementById("omSave").onclick = async () => {
      await api("admin/orders", "PATCH", {
        id: Number(o.id),
        status: document.getElementById("omSt").value,
        estimatedMinutes: Number(document.getElementById("omEst").value) || 30,
        adminNote: document.getElementById("omNote").value.trim(),
        replyMessage: document.getElementById("omReply").value.trim()
      });
      closeModal(); showToast("✅ سفارش به‌روزرسانی شد."); await renderOrders();
    };
  }

  // === Users ===
  async function renderUsers() {
    const res = await api("admin/users", "GET", null, "q=" + encodeURIComponent(userSearch));
    users = res.users || [];
    const rows = users.map(u => `<tr>
      <td><strong>${esc(u.first_name)} ${esc(u.last_name)}</strong></td>
      <td>${esc(u.phone)}</td>
      <td>${esc(u.national_code || "—")}</td>
      <td>${esc(u.province)} / ${esc(u.city)}</td>
      <td>${u.gender === "female" ? "خانم" : "آقا"}</td>
    </tr>`).join("") || `<tr><td colspan="5" style="text-align:center;color:var(--muted);padding:24px;">هنوز کاربری ثبت‌نام نکرده است.</td></tr>`;

    document.getElementById("tab-users").innerHTML = `
      <div class="card" style="margin-bottom:14px;"><input id="usrQ" class="input" style="max-width:300px;" placeholder="جستجو با نام، موبایل یا کد ملی..." value="${esc(userSearch)}"></div>
      <div class="card"><div class="tbl-wrap"><table>
        <thead><tr><th>نام و نام خانوادگی</th><th>موبایل</th><th>کد ملی</th><th>استان / شهر</th><th>جنسیت</th></tr></thead>
        <tbody>${rows}</tbody>
      </table></div></div>`;
    document.getElementById("usrQ").onchange = e => { userSearch = e.target.value; renderUsers(); };
  }

  // === Notifications ===
  async function renderNotifications() {
    const res = await api("admin/notifications");
    notifications = res.notifications || [];
    const rows = notifications.map(n => `<tr>
      <td><strong>${esc(n.title)}</strong><div style="font-size:11px;color:var(--muted);">${esc(n.body)}</div></td>
      <td>${esc(n.user_phone === "*" ? "همه کاربران" : n.user_phone)}</td>
      <td><button class="btn btn-sm btn-rose" data-del-n="${n.id}">حذف</button></td>
    </tr>`).join("") || `<tr><td colspan="3" style="text-align:center;color:var(--muted);padding:20px;">اعلانی ثبت نشده است.</td></tr>`;

    document.getElementById("tab-notifications").innerHTML = `
      <div class="two-col">
        <div class="card">
          <h3 style="margin:0 0 12px;font-size:15px;">ارسال اعلان جدید</h3>
          <div class="field"><label>مخاطب (* برای همه کاربران یا شماره موبایل)</label><input id="nPhone" class="input" value="*"></div>
          <div class="field"><label>عنوان</label><input id="nTitle" class="input" placeholder="مثلاً تخفیف ویژه ثبت‌نام کنکور"></div>
          <div class="field"><label>متن پیام</label><textarea id="nBody" class="textarea"></textarea></div>
          <button id="btnSendN" class="btn btn-mint">ارسال اعلان</button>
        </div>
        <div class="card"><div class="tbl-wrap"><table><thead><tr><th>اعلان</th><th>مخاطب</th><th>حذف</th></tr></thead><tbody>${rows}</tbody></table></div></div>
      </div>`;

    document.getElementById("btnSendN").onclick = async () => {
      await api("admin/notifications", "POST", {
        userPhone: document.getElementById("nPhone").value.trim() || "*",
        title: document.getElementById("nTitle").value.trim(),
        body: document.getElementById("nBody").value.trim()
      });
      showToast("✅ اعلان ثبت شد."); await renderNotifications();
    };
    document.querySelectorAll("[data-del-n]").forEach(b => b.onclick = async () => {
      await api("admin/notifications", "DELETE", { id: Number(b.dataset.delN) });
      await renderNotifications();
    });
  }

  // === Settings & Security ===
  function renderSecurity() {
    document.getElementById("tab-security").innerHTML = `
      <div class="two-col">
        <div class="card">
          <h3 style="margin:0 0 12px;font-size:15px;">تنظیمات عمومی اپلیکیشن</h3>
          <div class="field"><label>اطلاعیه / پیام بالای کاتالوگ</label><textarea id="setNotice" class="textarea">${esc(stats.storeNoticeFa || "")}</textarea></div>
          <div class="field"><label>شماره تماس پشتیبانی</label><input id="setPhone" class="input" value="${esc(stats.supportPhone || "")}"></div>
          <button id="btnSaveSet" class="btn btn-mint">ذخیره تنظیمات و همگام‌سازی</button>
        </div>
        <div class="card">
          <h3 style="margin:0 0 12px;font-size:15px;">🔐 تغییر نام کاربری / رمز عبور مدیر</h3>
          <div class="field"><label>نام کاربری جدید (اختیاری)</label><input id="cpUser" class="input" placeholder="مثلاً admin"></div>
          <div class="field"><label>رمز عبور فعلی</label><input id="cpOld" class="input" type="password"></div>
          <div class="field"><label>رمز عبور جدید (حداقل ۶ کاراکتر)</label><input id="cpNew" class="input" type="password"></div>
          <button id="btnSavePass" class="btn">به‌روزرسانی امن رمز عبور</button>
        </div>
      </div>`;

    document.getElementById("btnSaveSet").onclick = async () => {
      await api("admin/settings", "POST", {
        storeNoticeFa: document.getElementById("setNotice").value.trim(),
        supportPhone: document.getElementById("setPhone").value.trim()
      });
      showToast("✅ تنظیمات ذخیره و نسخه کاتالوگ به‌روز شد.");
      await loadDashboard();
    };
    document.getElementById("btnSavePass").onclick = async () => {
      await api("admin/change-password", "POST", {
        newUsername: document.getElementById("cpUser").value.trim(),
        currentPassword: document.getElementById("cpOld").value,
        newPassword: document.getElementById("cpNew").value
      });
      document.getElementById("defaultPassWarn").classList.add("hidden");
      document.getElementById("cpOld").value = "";
      document.getElementById("cpNew").value = "";
      showToast("✅ اطلاعات ورود مدیر با موفقیت تغییر یافت.");
    };
  }

  // Boot if already logged in via PHP session
  if (document.body.dataset.loggedIn === "1") {
    renderCurrentTab();
  }
})();
