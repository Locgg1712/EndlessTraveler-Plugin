# ⚔ EndlessTraveler (Vô Tận Lữ Khách) — v2.2.0

[![PaperMC](https://img.shields.io/badge/PaperMC-26.3-2b7fff?style=for-the-badge)](https://papermc.io/downloads)
[![Java](https://img.shields.io/badge/Java-25_LTS-ed8b00?style=for-the-badge)](https://adoptium.net/)
[![Client](https://img.shields.io/badge/Client-100%25_Vanilla_%26_Offline--Mode-10b981?style=for-the-badge)](#)
[![Oraxen](https://img.shields.io/badge/Oraxen-1.221.0-a855f7?style=for-the-badge)](#)
[![MythicMobs](https://img.shields.io/badge/MythicMobs_Free-5.14.0-ef4444?style=for-the-badge)](#)

> **Hệ thống Plugin + Server Pack RPG + Trang Web Wiki Bách Khoa** tái hiện modpack **无际旅人 (EndlessTraveler / EpochRealms)** dành riêng cho **PaperMC 26.3 (Java 25)** — hoạt động hoàn hảo với **100% Minecraft Vanilla Client & Offline-Mode (`online-mode=false`)**, không bắt buộc người chơi cài mod.

---

## ✨ Tính Năng Nổi Bật (v2.2.0)

| Hệ thống | Chi tiết thực tế trong bản v2.2.0 |
| :--- | :--- |
| **🧬 9 Chủng Tộc (Origins)** | `Human`, `Avian`, `Blazeborn`, `Enderian`, `Merling`, `Feline`, `Arachnid`, `Shulk`, `Phantom` — có điểm mạnh, điểm yếu và **chiêu chủ động `Shift + F`** (`/et power`). |
| **☯ Ngũ Hành MU & Luân Hồi** | 5 Hệ nguyên tố (**Hỏa · Thủy · Thổ · Phong · Bóng Tối**) tương khắc **80% – 120% ST** áp dụng cho người chơi, quái thường và toàn bộ 18 Boss. Đổi Tộc/Hệ bằng **Ngọc Luân Hồi (`et_orb_rebirth`)**. |
| **🐉 18 Boss 3D & Rồng Stellarity** | 18 Boss MythicMobs đội **Vương miện/Mặt nạ 3D** & cầm **Vũ khí 3D** (không dùng PlayerHead nên không bao giờ lỗi skin Steve/Alex). Kèm **Ender Dragon Stellarity 6.0.1 đã vá triệt để lỗi không triệu hồi được**. |
| **🗡 85 Vật Phẩm & 5 Sách Phép** | 17 Vũ khí & Khiên 3D (có chiêu thức Mana riêng), 5 Sách Phép (15 bí thuật, `Shift + Chuột phải` để đổi phép), 8 Phụ Kiện Curios (`/et acc`), 12 Vương miện/Mũ 3D, 18 Đá triệu hồi, Ẩm thực, Cá hiếm, Ba Lô & Waystone. |
| **📜 16 Chương / 39 Nhiệm Vụ** | Cây phụ thuộc 3 nhánh: **MAIN** (8 chương cốt truyện), **COMBAT** (4 chương Boss mở rộng), **LEISURE** (4 chương sinh tồn) + **Cẩm Nang Tân Thủ 10 Trang (`et_guide_book`)**. |
| **⚒ Cơ Chế RPG & Sinh Tồn** | Better Combat **Combo 3 đòn** + **Phản đòn Khiên Parry** (`Medusa` / `Aether`), **Lò Rèn `+1 ~ +10`**, **Nồi Nấu 5 món**, **4 Pet** (mua bằng Tiền Vault + Xu, có thanh Máu & hồi sinh **120 giây**), **Ba Lô 27 ô**, **Waystones (6 điểm)**, **Thanh Mana 8 vạch nhỏ gọn** & **Tên Biome chỉ hiện 1 lần**. |
| **🌍 10 Datapack Sạch MC 26.3** | `Terralith`, `Incendium`, `Stellarity 6.0.1 (đã vá)`, `Dungeons & Taverns` + 5 bản Overhaul, `Structory Towers` — **0 xung đột worldgen gây phẳng map**. |
| **🌐 Trang Web Wiki Bách Khoa** | Thư mục [`EndlessTraveler/wiki/`](EndlessTraveler/wiki/index.html) tự trích xuất 100% dữ liệu live, 85 icon PNG (kể cả render 3D), tìm kiếm `Ctrl+K`, máy tính Ngũ Hành MU, sẵn sàng mở offline hoặc bật GitHub Pages. |

---

## 📁 Cấu Trúc Dự Án

```text
EndlessTraveler-Plugin/
├── README.md                                  # Tài liệu tổng quan dự án (file này)
├── CHANGELOG.md                               # Nhật ký thay đổi qua các phiên bản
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
    │       ├── java/vn/endlesstraveler/       # Toàn bộ logic RPG, GUI, SQLite, Origins, MU Elements
    │       └── resources/                     # config.yml, quests.yml, shop.yml, bosses.yml, messages.yml...
    ├── server-pack/                           # Bộ cài đặt kéo-thả trực tiếp lên Server Paper 26.3
    │   ├── README_CAI_DAT.md                  # Hướng dẫn cài đặt server chi tiết
    │   ├── CREDITS.md                         # Bản quyền & nguồn tài nguyên
    │   ├── client-resourcepacks/
    │   │   └── Stellarity-6.0.1-RP.zip        # Resource Pack cho The End (Stellarity)
    │   ├── datapacks/                         # 10 Datapack chuẩn MC 26.3 (Stellarity đã vá lỗi Rồng)
    │   └── plugins/                           # EndlessTraveler-2.2.0.jar, Oraxen 1.221.0, MythicMobs Free & cấu hình
    ├── wiki/                                  # Website Wiki Bách Khoa cho người chơi (HTML/CSS/JS thuần)
    │   ├── index.html
    │   ├── styles.css
    │   ├── app.js
    │   ├── data.js
    │   ├── README_DEPLOY_WIKI.txt
    │   └── assets/icons/                      # 85 icon PNG & render 3D Blockbench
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
   - Copy toàn bộ nội dung trong [`EndlessTraveler/server-pack/plugins/`](EndlessTraveler/server-pack/plugins/) vào thư mục `plugins/` của server (đã gồm sẵn `EndlessTraveler-2.2.0.jar`, `oraxen-1.221.0.jar`, `MythicMobs-5.14.0.jar`, `VaultUnlocked`, `EssentialsX`, `PlaceholderAPI`, `SkinsRestorer`, `Multiverse-Core`, `Chunky`).
3. **Cài 10 Datapack sạch MC 26.3:**
   - Khởi động server lần 1 để sinh `world/`, dừng server (`/stop`), rồi copy toàn bộ **10 file `.zip`** trong [`EndlessTraveler/server-pack/datapacks/`](EndlessTraveler/server-pack/datapacks/) vào `<root_server>/world/datapacks/`.
   - *(Nếu nâng cấp từ bản datapack cũ từng gây phẳng map hoặc hỏng cổng The End: hãy xóa toàn bộ datapack cũ và tạo mới `world`, `world_nether`, `world_the_end` — hoặc xem mục vá Rồng bên dưới).*
4. **Cấu hình Resource Pack Stellarity cho The End (trong `server.properties`):**
   ```properties
   online-mode=false
   resource-pack=https://cdn.modrinth.com/data/NfszI0rL/versions/MoI9vgc3/Stellarity-6.0.1-RP.zip
   resource-pack-sha1=1090b211bb353257d0a1d555939df88e1e069828
   require-resource-pack=true
   ```
   *(Ngoài ra, client cũng có thể tự bỏ file `Stellarity-6.0.1-RP.zip` trong `server-pack/client-resourcepacks/` vào `.minecraft/resourcepacks/`. Oraxen dùng `layer: "endlesstraveler"` nên chạy song song không ghi đè gói Stellarity).*
5. **Nạp lại sau khi bật Server:**
   ```text
   /oraxen reload all
   /mm reload
   /et admin reload
   ```

---

## 🐉 Lưu Ý Quan Trọng: Triệu Hồi & Vá Lỗi Rồng Ender (Stellarity 6.0.1)

Stellarity thay thế cổng vanilla ở `(0, 61, 0)` bằng **Bàn Thờ Dragon's Den 13×13** (kèm rương **4 End Crystal** ở `(7, 60, 0)`):
- Đặt **4 End Crystal lên đúng 4 trụ Bedrock phát sáng ở khoảng cách ±4** (không phải ±3 như vanilla):
  - Đông: `(4, 62, 0)` • Tây: `(-4, 62, 0)` • Nam: `(0, 62, 4)` • Bắc: `(0, 62, -4)`
- **Bản `Stellarity-6.0.1.zip` đi kèm trong repo đã được vá sẵn** lỗi dấu cách sau `\` trong `conditions.mcfunction` và sửa hàm dựng cổng bằng `place template`.
- Nếu `world_the_end` cũ đã từng bị cổng vanilla đè lên bàn thờ trước khi cập nhật, Admin chỉ cần chạy 1 lệnh:
  ```text
  /function stellarity:_cmd/fix_dragon_altar
  ```

---

## 🌐 Xem & Xuất Bản Trang Web Wiki Cho Người Chơi

- **Xem Offline 100%:** Mở file [`EndlessTraveler/wiki/index.html`](EndlessTraveler/wiki/index.html) trực tiếp bằng trình duyệt bất kỳ (dùng `data.js` nên không bị lỗi CORS `file://`).
- **Bật Online miễn phí qua GitHub Pages:** Repo đã có sẵn workflow [`.github/workflows/deploy-wiki.yml`](.github/workflows/deploy-wiki.yml). Trên GitHub, vào **Settings → Pages → Build and deployment → Source: GitHub Actions** — trang Wiki sẽ tự động deploy mỗi khi cập nhật `EndlessTraveler/wiki/`.
- Hoặc kéo thả cả thư mục `EndlessTraveler/wiki/` lên [Netlify Drop](https://app.netlify.com/drop).

---

## 🛠 Build Plugin Từ Mã Nguồn

Yêu cầu **JDK 25**. Từ thư mục `EndlessTraveler/plugin-source/`:

```powershell
# Windows (PowerShell)
.\gradlew.bat clean build --no-daemon

# Linux / macOS
./gradlew clean build --no-daemon
```

File JAR đầu ra nằm tại `build/libs/EndlessTraveler-2.2.0.jar`.

---

## ⌨ Bảng Lệnh Nhanh

| Lệnh người chơi | Chức năng |
| :--- | :--- |
| `/et` *(hoặc `/sotay`, `/lukhach`, `/quest`)* | Mở **Sổ Tay Vô Tận Lữ Khách** (Menu trung tâm) |
| `/et guide [give]` | Đọc Cẩm Nang Tân Thủ 10 trang *(hoặc nhận lại sách vật lý)* |
| `/et origin` / `/et power` *(hoặc `Shift + F`)* | Xem Hồ sơ Chủng Tộc & Hệ MU / Kích hoạt Kỹ năng Tộc |
| `/et rebirth` | Mở GUI **Ngọc Luân Hồi** đổi Tộc hoặc đổi Hệ MU |
| `/et quests` • `/et progress` • `/et top` | Cây 16 Chương nhiệm vụ • Bảng tiến trình • Bảng xếp hạng |
| `/et acc` • `/et forge` • `/et cook` | Khoang Phụ Kiện 4 ô • Lò Rèn `+1~+10` • Nồi Nấu 5 món |
| `/et pet` • `/et bp` • `/et ws` • `/et shop` | Bạn Đồng Hành • Ba Lô 27 ô • Waystones (6 điểm) • Cửa Hàng |
| `/et hud` • `/et regiontitle` | Bật/tắt Thanh Mana ActionBar • Thông báo Biome |

**Lệnh Admin (`endlesstraveler.admin`):** `/et admin <reload | give | summon | worldboss | unlock | coins | setorigin | setelement>` và `/function stellarity:_cmd/fix_dragon_altar`.

---

## 📚 Tài Liệu Chi Tiết Trong Repo

- 📖 [Cẩm Nang Tân Thủ (`HUONG_DAN_CHOI_TAN_THU.md`)](EndlessTraveler/HUONG_DAN_CHOI_TAN_THU.md)
- 🛠 [Hướng Dẫn Cài Đặt Server Chi Tiết (`server-pack/README_CAI_DAT.md`)](EndlessTraveler/server-pack/README_CAI_DAT.md)
- 🐉 [Hướng Dẫn Test Boss, Công Trình & Rồng Stellarity (`HUONG_DAN_TEST_BOSS_VA_CONG_TRINH.md`)](EndlessTraveler/HUONG_DAN_TEST_BOSS_VA_CONG_TRINH.md)
- 📜 [Biên Niên Sử Cốt Truyện 3 Tuyến (`COT_TRUYEN_ENDLESS_TRAVELER.md`)](EndlessTraveler/COT_TRUYEN_ENDLESS_TRAVELER.md)
- 🎨 [Ghi Chú Resource Pack & UI (`RESOURPACK_TRANG_TRI_GOI_Y.md`)](EndlessTraveler/RESOURPACK_TRANG_TRI_GOI_Y.md)
- 🗺 [Lộ Trình Tái Hiện Modpack (`ROADMAP_TAI_HIEN_MODPACK.md`)](EndlessTraveler/ROADMAP_TAI_HIEN_MODPACK.md)
- 📝 [Nhật Ký Thay Đổi (`CHANGELOG.md`)](CHANGELOG.md) • [Bản Quyền & Credits (`server-pack/CREDITS.md`)](EndlessTraveler/server-pack/CREDITS.md)
