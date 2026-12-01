# Changelog — EndlessTraveler

Mọi thay đổi đáng chú ý của plugin và server-pack **EndlessTraveler** (Paper 26.3 / Java 25).

---

## [2.2.0] - 2026-12-01

### Đã Sửa (Fixed)
- **Sửa lỗi không thể triệu hồi & đánh Rồng Ender trong `Stellarity-6.0.1.zip`:**
  - Vá lỗi dấu cách thừa sau `\` ở dòng 6 của `data/stellarity/function/entity/dragon/spawn/conditions.mcfunction` khiến hàm kiểm tra 4 End Crystal không nạp được.
  - Cập nhật `deactivated/generate.mcfunction` và `activated/generate.mcfunction` dọn sạch khu vực cổng cũ (`fill ... air`) rồi dùng `place template` tránh cổng vanilla đè lên bàn thờ.
  - Thêm hàm Admin sửa nhanh world The End cũ: `/function stellarity:_cmd/fix_dragon_altar`.
- **Đồng bộ Boss ID trong `ElementManager.java`:** Sửa 5 Boss ID bị lệch (`ET_FrostfireLord`, `ET_ForgottenGuardian`, `ET_ValkyrieQueen`, `ET_TwilightLich`, `ET_AncientEcho`) để đủ 18/18 Boss nhận chuẩn hệ số Ngũ Hành MU.
- **Loại bỏ xung đột Datapack gây phẳng map:** Dọn từ 17 xuống còn **10 Datapack chuẩn MC 26.3** sạch xung đột (`Terralith`, `Incendium`, `Stellarity 6.0.1`, `Dungeons & Taverns` + 5 Overhauls, `Structory Towers`).

### Tính Năng Mới (Added)
- **Trang Web Wiki Bách Khoa (`EndlessTraveler/wiki/`):** Đầy đủ 10 chuyên mục tra cứu, 85 icon PNG (kèm render isometric 3D từ model Blockbench), tìm kiếm toàn cục `Ctrl+K`, Máy tính Ngũ Hành MU trực tiếp, bảng 18 Boss, 39 Nhiệm vụ, 52 mặt hàng Shop, Lò Rèn, Nồi Nấu, Pet và Lệnh Copy 1 chạm.
- **Hệ thống 9 Chủng Tộc (Origins):** Mở bảng chọn miễn phí cho người chơi mới, kỹ năng chủ động bằng `Shift + F` (`/et power`).
- **Hệ thống Ngũ Hành MU Online & Ngọc Luân Hồi (`et_orb_rebirth`):** 5 hệ tương khắc `80%–120%` sát thương, công thức chế tạo 3×3 và GUI `/et rebirth`.
- **Cẩm Nang Hướng Dẫn Chơi 10 Trang (`GuideBookGui.java`):** Trao sách Soulbound `et_guide_book` cho tân thủ khi vào game & mở lại qua `/et guide`.
- **Tài nguyên Resource Pack Stellarity (`server-pack/client-resourcepacks/Stellarity-6.0.1-RP.zip`):** Cấu hình sẵn cho `server.properties` hoặc cài thủ công trên Client.

### Thay Đổi & Cải Tiến (Changed / Removed)
- **Độ mượt HUD & Thông báo Vùng:**
  - Thanh Mana ActionBar dùng bitmap font riêng `endlesstraveler:mana_hud` (`height: 6, ascent: 1`), 8 vạch nhỏ gọn, không bị thông báo khác đè mất.
  - Tên vùng Biome (`RegionTitleManager`) chỉ hiển thị ở dòng Subtitle nhỏ gọn và **hiện duy nhất 1 lần** cho mỗi Biome đã khám phá (lưu SQLite `discovered_biomes`).
- **Nâng cấp hệ thống Pet (`/et pet`):** Yêu cầu mua bằng Tiền Vault + Xu Lữ Khách, có thanh Máu thực (`30–93 HP`) trên đầu, miễn nhiễm sát thương từ chủ nhân, tự hồi ngoài giao tranh và có thời gian chờ hồi sinh **120 giây** khi chết.
- **Nâng cấp Model 3D & Icon Oraxen:** Thay toàn bộ 7 Vương Miện 3D bằng model Blockbench chất lượng cao, làm mới 16 icon Phụ Kiện / Đá Triệu Hồi và 11 icon Ẩm thực / Cá / Ba Lô / Waystone.
- **Xóa bỏ hệ thống Dịch Chuyển Dị Giới (`/et realms`):** Chuyển các nhiệm vụ sang tiến trình Overworld / Nether / The End tự nhiên để tránh ngắt mạch sinh tồn.

---

## [2.1.0]

### Thêm Mới & Cải Tiến
- Thêm 3 Boss mở rộng độc quyền: `ET_KingSlime`, `ET_Wroughtnaut`, `ET_PumpkinLord` nâng tổng số Boss lên 18.
- Thêm 9 Vũ khí & Khiên 3D mới (`et_scythe_reaper`, `et_greatsword_surtr`, `et_trident_aegir`, `et_hammer_mjolnir`, `et_dagger_shadow`, `et_staff_snake`, `et_gauntlet_titan`, `et_staff_anubis`, `et_shield_medusa`) và 3 Mũ 3D.
- Thêm cơ chế **Boss Canh Giữ Hầm Ngục (`DungeonBossManager`)**, **Bảng Tiến Trình (`/et progress`)**, **Ba Lô 27 ô (`/et bp`)**, **Waystones (`/et ws`)**, **Combo 3 đòn** & **Phản đòn Khiên Parry**.

---

## [2.0.0]

### Phát Hành Nền Tảng Paper 26.3 + Oraxen 1.221.0 + MythicMobs Free 5.14.0
- Xây dựng kiến trúc `Offline-Mode Safe` (100% không dùng `Type: PLAYER` / `PlayerHead`), lưu trữ SQLite, VaultUnlocked, PlaceholderAPI, 16 Chương nhiệm vụ 3 tuyến, Sách Phép đa chiêu, Lò Rèn `+1~+10`, Nồi Nấu 5 món và Hệ thống Câu Cá.
