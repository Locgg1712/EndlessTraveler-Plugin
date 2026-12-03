# ⚔ EndlessTraveler (Vô Tận Lữ Khách) — v2.3.0

[![PaperMC](https://img.shields.io/badge/PaperMC-26.3-2b7fff?style=for-the-badge)](https://papermc.io/downloads)
[![Java](https://img.shields.io/badge/Java-25_LTS-ed8b00?style=for-the-badge)](https://adoptium.net/)
[![Client](https://img.shields.io/badge/Client-100%25_Vanilla_%26_Offline--Mode-10b981?style=for-the-badge)](#)
[![Oraxen](https://img.shields.io/badge/Oraxen-1.221.0-a855f7?style=for-the-badge)](#)
[![MythicMobs](https://img.shields.io/badge/MythicMobs_Free-5.14.0-ef4444?style=for-the-badge)](#)

> **Hệ thống Plugin + Server Pack RPG + Trang Web Wiki Bách Khoa** tái hiện modpack **无际旅人 (EndlessTraveler / EpochRealms)** dành riêng cho **PaperMC 26.3 (Java 25)** — hoạt động hoàn hảo với **100% Minecraft Vanilla Client & Offline-Mode (`online-mode=false`)**, không bắt buộc người chơi cài mod.

---

## ✨ Tính Năng Nổi Bật (v2.2.1 — Cân Bằng Toàn Diện)

| Hệ thống | Chi tiết thực tế trong bản v2.2.1 |
| :--- | :--- |
| **🧬 9 Chủng Tộc (Origins)** | `Human`, `Avian`, `Blazeborn`, `Enderian`, `Merling`, `Feline`, `Arachnid`, `Shulk`, `Phantom` — có điểm mạnh, điểm yếu và **chiêu chủ động `Shift + F`** (`/et power`). |
| **☯ Ngũ Hành MU & Luân Hồi** | 5 Hệ nguyên tố (**Hỏa · Thủy · Thổ · Phong · Bóng Tối**) tương khắc **80% – 120% ST** (trần sát thương Boss lên người chơi ≤ 110%). Đổi Tộc/Hệ bằng **Ngọc Luân Hồi (`et_orb_rebirth`)**. |
| **🏰 Boss Công Trình & 1 Boss = 1 Vũ Khí** | 18 Boss MythicMobs đội **Vương miện/Mặt nạ 3D** chỉ xuất hiện tại **công trình tương ứng** (hồi 6 giờ, tối đa 3 Boss sống/server, khóa theo Chương, bỏ `ignoreArmor`, trần sát thương 35%/50%). **12 Vũ khí & Khiên 3D chỉ rơi độc quyền từ 12 Boss riêng biệt (1 Boss = 1 món)**. |
| **🏅 Chứng Nhận Chương → Thánh Ấn Biên Niên** | Thu thập đủ **5 Chứng Nhận hoàn thành Chương I–V** (`et_key_twilight`, `et_key_undergarden`, `et_key_aether`, `et_key_cataclysm`, `et_trophy_endless`) để hợp thành **`Thánh Ấn Biên Niên Lữ Khách` (`et_emblem_chronicle`)** với 3 hiệu ứng đặc biệt (*Hào Quang*, *Bất Diệt Biên Niên 90s*, *Hòa Hợp Ngũ Hành*). |
| **🗡 85 Vật Phẩm & 19 Công Thức** | 12 Vũ khí & Khiên Boss + 5 món Cổ Điển (retire, giới hạn sát thương), 5 Sách Phép (15 bí thuật, `Shift + Chuột phải` đổi phép), 9 Phụ Kiện Curios (`/et acc`, áp trần 4 ô), 12 Vương miện/Mũ 3D, 18 Đá triệu hồi (chỉ kích hoạt trong công trình), Ẩm thực, Cá hiếm, Ba Lô & Waystone. **Bảo vệ chống dùng item `et_*` vào công thức vanilla.** |
| **📜 16 Chương / 39 Nhiệm Vụ** | Cây phụ thuộc 3 nhánh: **MAIN** (8 chương cốt truyện), **COMBAT** (4 chương mở khóa theo tiến trình), **LEISURE** (4 chương sinh tồn) + **Cẩm Nang Tân Thủ 10 Trang (`et_guide_book`)**. |
| **⚒ Cơ Chế RPG & Sinh Tồn** | Better Combat **Combo 3 đòn** + **Phản đòn Khiên Parry** (`Medusa` / `Aether`), **Lò Rèn `+1 ~ +10`** (+4%/cấp, khóa trần theo Chương), **21 Loài Cá + 6 Cần Câu RPG (nâng cấp 4 nhánh) + 5 Mồi Câu + Fish Codex (`/et fish`)**, **Nấu Ăn Thực Tế tại 3 Trạm Bếp 3D đặt trong thế giới** (Nồi Nấu, Vỉ Nướng, Thớt Sơ Chế · 20 công thức · Cooking Level Lv.1–20 · 6 bậc Chất Lượng · 6 nhóm Buff), **4 Pet**, **Ba Lô 27–54 ô**, **Waystones (2–12 điểm)**, **Shop 1 + Shop 2 P2P**. |
| **🌍 10 Datapack Sạch MC 26.3** | `Terralith`, `Incendium`, `Stellarity 6.0.1 (đã vá)`, `Dungeons & Taverns` + 5 bản Overhaul, `Structory Towers` — **0 xung đột worldgen gây phẳng map**. |
| **🌐 Trang Web Wiki Bách Khoa** | Thư mục [`EndlessTraveler/wiki/`](EndlessTraveler/wiki/index.html) đồng bộ live 100% dữ liệu v2.2.1, 86 icon PNG, tìm kiếm `Ctrl+K`, máy tính Ngũ Hành MU. |

---

## 📁 Cấu Trúc Dự Án

```text
EndlessTraveler-Plugin/
├── README.md                                  # Tài liệu tổng quan dự án (file này)
├── CHANGELOG.md                               # Nhật ký thay đổi qua các phiên bản
├── KE_HOACH_CAN_BANG_ENDLESSTRAVELER.md       # Kế hoạch & kết quả cân bằng v2.2.1
├── .gitignore
├── .github/
│   └── workflows/
│       └── deploy-wiki.yml                    # GitHub Action tự động xuất bản Wiki lên Pages
└── EndlessTraveler/
    ├── plugin-source/                         # Mã nguồn Java 25 / Paper 26.3 (Gradle 9.9.3 Kotlin DSL)
    │   ├── build.gradle.kts
    │   ├── gradlew / gradlew.bat
    │   ├── libs/MythicMobs-5.14.0.jar
    │   └── src/main/
    │       ├── java/vn/endlesstraveler/       # Toàn bộ logic RPG, GUI, SQLite, Origins, MU Elements, Anti-One-Hit
    │       └── resources/                     # config.yml, quests.yml, shop.yml, bosses.yml, messages.yml...
    ├── server-pack/                           # Bộ cài đặt kéo-thả trực tiếp lên Server Paper 26.3
    │   ├── README_CAI_DAT.md                  # Hướng dẫn cài đặt server chi tiết
    │   ├── CREDITS.md                         # Bản quyền & nguồn tài nguyên
    │   ├── client-resourcepacks/
    │   │   └── Stellarity-6.0.1-RP.zip        # Resource Pack cho The End (Stellarity)
    │   ├── datapacks/                         # 10 Datapack chuẩn MC 26.3 (Stellarity đã vá lỗi Rồng)
    │   └── plugins/                           # EndlessTraveler-2.2.1.jar, Oraxen 1.221.0, MythicMobs Free & cấu hình
    ├── tests/validate.py                      # Kiểm tra tĩnh YAML, PNG, 1-Boss-1-Weapon, sync & balance
    ├── wiki/                                  # Website Wiki Bách Khoa cho người chơi (HTML/CSS/JS thuần)
    ├── COT_TRUYEN_ENDLESS_TRAVELER.md         # Biên niên sử cốt truyện 3 tuyến
    ├── HUONG_DAN_CHOI_TAN_THU.md              # Cẩm nang hướng dẫn người chơi mới
    ├── HUONG_DAN_TEST_BOSS_VA_CONG_TRINH.md   # Lệnh test 18 Boss, Rồng Stellarity, /locate & vũ khí 3D
    ├── RESOURPACK_TRANG_TRI_GOI_Y.md          # Ghi chú thiết kế Resource Pack & UI
    └── ROADMAP_TAI_HIEN_MODPACK.md            # Lộ trình tái hiện các hệ thống của modpack gốc
```

---

## 🚀 Cài Đặt Server Nhanh (PaperMC 26.3 + Java 25)

1. **Chuẩn bị môi trường:**
   - Cài **Java 25 LTS** và tải `paper-26.3-*.jar` tại [papermc.io/downloads](https://papermc.io/downloads).
2. **Cài Plugin & Resource Pack Oraxen:**
   - Copy toàn bộ nội dung trong [`EndlessTraveler/server-pack/plugins/`](EndlessTraveler/server-pack/plugins/) vào thư mục `plugins/` của server (đã gồm sẵn `EndlessTraveler-2.2.1.jar`, `oraxen-1.221.0.jar`, `MythicMobs-5.14.0.jar`, `VaultUnlocked`, `EssentialsX`, `PlaceholderAPI`, `SkinsRestorer`, `Multiverse-Core`, `Chunky`).
3. **Cài 10 Datapack sạch MC 26.3 (QUAN TRỌNG — cài TRƯỚC KHI tạo thế giới):**
   - Tạo sẵn thư mục `<root_server>/world/datapacks/` và copy toàn bộ **10 file `.zip`** trong [`EndlessTraveler/server-pack/datapacks/`](EndlessTraveler/server-pack/datapacks/) vào đó **TRƯỚC KHI bật server lần đầu**.
4. **Cấu hình `server.properties`:**
   ```properties
   online-mode=false
   enable-command-blocks=true
   view-distance=7
   simulation-distance=5
   resource-pack=https://cdn.modrinth.com/data/NfszI0rL/versions/MoI9vgc3/Stellarity-6.0.1-RP.zip
   resource-pack-sha1=1090b211bb353257d0a1d555939df88e1e069828
   require-resource-pack=true
   ```
   *(Lưu ý: với server `online-mode=false`, cần cài thêm plugin đăng nhập như AuthMe và phân quyền LuckPerms theo `ROADMAP_TAI_HIEN_MODPACK.md` mục 3).*
5. **Nạp lại sau khi bật Server:**
   ```text
   /oraxen reload all
   /mm reload
   /et admin reload
   ```

---

## 🛠 Build Plugin Từ Mã Nguồn

Yêu cầu **JDK 25**. Từ thư mục `EndlessTraveler/plugin-source/`:

```powershell
# Windows (PowerShell)
.\gradlew.bat clean build --no-daemon

# Linux / macOS
./gradlew clean build --no-daemon
```

File JAR đầu ra nằm tại `build/libs/EndlessTraveler-2.2.1.jar`. Chạy kiểm tra tĩnh server-pack bằng `python EndlessTraveler/tests/validate.py`.

---

## ⌨ Bảng Lệnh Nhanh

| Lệnh người chơi | Chức năng |
| :--- | :--- |
| `/et` *(hoặc `/sotay`, `/lukhach`, `/quest`)* | Mở **Sổ Tay Vô Tận Lữ Khách** (Menu trung tâm) |
| `/et guide [give]` | Đọc Cẩm Nang Tân Thủ 10 trang *(hoặc nhận lại sách vật lý)* |
| `/et origin` / `/et power` *(hoặc `Shift + F`)* | Xem Hồ sơ Chủng Tộc & Hệ MU / Kích hoạt Kỹ năng Tộc |
| `/et rebirth` | Mở GUI **Ngọc Luân Hồi** đổi Tộc hoặc đổi Hệ MU |
| `/et quests` • `/et progress` • `/et top` | Cây 16 Chương nhiệm vụ • Bảng tiến trình • Bảng xếp hạng |
| `/et acc` • `/et forge` • `/et cook` • `/et cooking` | Khoang Phụ Kiện 4 ô (+ **Thánh Ấn Biên Niên**) • Lò Rèn • Sổ Tay Nấu Ăn (mở theo Lv) • Cấp Đầu Bếp |
| `/et fish [stats\|rod\|sell]` | **Fish Codex** (21 loài cá) • Thống kê câu cá • Nâng cấp Cần Câu 4 nhánh • Bán cá theo kg |
| `/et pet` • `/et bp` • `/et ws` • `/et shop` | Bạn Đồng Hành • Ba Lô 27 ô • Waystones (6 điểm) • Cửa Hàng |
| `/et hud` • `/et regiontitle` | Bật/tắt Thanh Mana ActionBar • Thông báo Biome |

**Lệnh Admin (`endlesstraveler.admin`):** `/et admin <reload | give | summon | worldboss | unlock | coins | setorigin | setelement | fixend [awaken] | fish <reload|give> | cooking <reload|give>>` và `/function stellarity:_cmd/fix_dragon_altar`.

---

## 📚 Tài Liệu Chi Tiết Trong Repo

- ⚖ [Kế Hoạch & Đặc Tả Cân Bằng v2.2.1 (`KE_HOACH_CAN_BANG_ENDLESSTRAVELER.md`)](KE_HOACH_CAN_BANG_ENDLESSTRAVELER.md)
- 📖 [Cẩm Nang Tân Thủ (`HUONG_DAN_CHOI_TAN_THU.md`)](EndlessTraveler/HUONG_DAN_CHOI_TAN_THU.md)
- 🛠 [Hướng Dẫn Cài Đặt Server Chi Tiết (`server-pack/README_CAI_DAT.md`)](EndlessTraveler/server-pack/README_CAI_DAT.md)
- 🐉 [Hướng Dẫn Test Boss, Công Trình & Rồng Stellarity (`HUONG_DAN_TEST_BOSS_VA_CONG_TRINH.md`)](EndlessTraveler/HUONG_DAN_TEST_BOSS_VA_CONG_TRINH.md)
- 📜 [Biên Niên Sử Cốt Truyện 3 Tuyến (`COT_TRUYEN_ENDLESS_TRAVELER.md`)](EndlessTraveler/COT_TRUYEN_ENDLESS_TRAVELER.md)
- 🎨 [Ghi Chú Resource Pack & UI (`RESOURPACK_TRANG_TRI_GOI_Y.md`)](EndlessTraveler/RESOURPACK_TRANG_TRI_GOI_Y.md)
- 🗺 [Lộ Trình Tái Hiện Modpack (`ROADMAP_TAI_HIEN_MODPACK.md`)](EndlessTraveler/ROADMAP_TAI_HIEN_MODPACK.md)
- 📝 [Nhật Ký Thay Đổi (`CHANGELOG.md`)](CHANGELOG.md) • [Bản Quyền & Credits (`server-pack/CREDITS.md`)](EndlessTraveler/server-pack/CREDITS.md)
