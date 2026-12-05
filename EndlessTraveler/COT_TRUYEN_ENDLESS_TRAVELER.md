# CỐT TRUYỆN & BIÊN NIÊN SỬ THẾ GIỚI **VÔ TẬN LỮ KHÁCH (EndlessTraveler)** — v2.4.0

> Tài liệu tổng hợp toàn bộ mạch truyện, tiến trình **17 Chương (45 Nhiệm Vụ)**, **18 Đại Thủ Lĩnh (Boss Công Trình)**, **12 Vũ Khí Độc Quyền (1 Boss = 1 Món)**, **5 Chứng Nhận Chương → `Thánh Ấn Biên Niên Lữ Khách`**, hệ thống Sách Phép – Phụ Kiện – Bạn Đồng Hành – Câu Cá/Nấu Ăn/Nông Trại & Chăn Nuôi 3D trong **EndlessTraveler v2.4.0**.

---

## 1. Bối Cảnh Thế Giới — Vô Tận Giới

Thuở sơ khai, **Vô Tận Giới** từng là một đại lục thống nhất nơi ánh sáng Thiên Cảnh, khu rừng Mộ Quang, vương quốc Mật Ngọt và vực thẳm Viễn Cổ giao hòa. Sau đại biến cố Hư Không, các vùng đất cổ xưa bị chia cắt thành những **Công Trình & Pháo Đài** khắp Overworld, Nether và The End, mỗi nơi do một **Thủ Lĩnh** canh giữ.

Bạn tỉnh dậy giữa **Đại Lục Vô Tận** trong vai một **Lữ Khách** mang theo hai báu vật bẩm sinh:
1. **Sổ Tay Vô Tận Lữ Khách (`et_handbook`):** Cuốn sổ *Linh Hồn Gắn Kết* (không bao giờ rơi khi chết), lưu giữ toàn bộ ký ức, nhiệm vụ và tri thức rèn đúc.
2. **Dòng Chảy Mana:** Nguồn năng lượng ma thuật hiển thị trực tiếp qua thanh Mana ngoài màn hình (`/et hud`), giúp bạn thi triển võ kỹ từ vũ khí thần binh Boss và 5 cuốn **Sách Phép Cổ Đại**.

Mục tiêu tối thượng của bạn là từng bước chinh phục 5 Chương tuyến chính, thu thập đủ **5 Chứng Nhận Chương I–V** để hợp thành **`Thánh Ấn Biên Niên Lữ Khách` (`et_emblem_chronicle`)**, săn tìm **12 Vũ khí & Khiên độc quyền** từ các Thủ Lĩnh và đánh bại **Chúa Tể Vô Tận (`ET_EndlessOverlord`)**.

---

## 2. Sơ Đồ Tiến Trình Cốt Truyện

```mermaid
flowchart TD
    START["Lữ Khách Khởi Hành (et_handbook)"] --> CH1["Chương I: Bước Chân Khởi Đầu (ch1_origin)"]
    CH1 --> CH2["Chương II: Rừng Mộ Quang (ch2_twilight)"]
    CH1 --> CH2B["Chương II-B: Thế Giới Mật Ngọt (ch2b_bumblezone)"]
    CH1 -.-> COMBAT1["Khảo Nghiệm (combat_trials)"]
    CH1 -.-> LEISURE["Câu Cá / Nấu Ăn / Nông Trại / Pet"]
    CH2 --> CH3["Chương III: Vườn Địa Hạ & Viễn Cổ (ch3_undergarden)"]
    CH2 --> CH2C["Chương II-C: Hầm Ngục Tế Bào (ch2c_minecells)"]
    CH2 -.-> COMBAT2["Tam Vương / Trấn Áp"]
    CH3 --> CH4["Chương IV: Không Vực Thiên Cảnh (ch4_aether)"]
    CH3 -.-> COMBAT3["Khúc Ca Băng Hỏa"]
    CH4 --> CH5["Chương V: Hư Vô Chi Địa - Trùm Cuối (ch5_cataclysm)"]
    CH4 --> CH4B["Chương IV-B: Phồn Tinh Điểm Đăng (ch4b_starlight)"]
    CH5 --> RELIC["5 Chứng Nhận Chương I–V → Thánh Ấn Biên Niên (et_emblem_chronicle)"]
```

---

## 3. Tuyến Chính — Hành Trình Vô Tận Lữ Khách (`MAIN` — 8 Chương)

### Chương I: 《Bước Chân Khởi Đầu》 (`ch1_origin`) — Bậc T1 (Cường hóa ≤ `+2`)
- **Trạng thái:** Mở khóa mặc định ngay khi vào game.
- **Chuỗi nhiệm vụ:**
  1. **Thu Thập Gỗ Khởi Đầu (`q1_wood`):** Nộp `16x OAK_LOG` → Nhận `2x Món Hầm Lữ Khách`, `1x Linh Dịch Mana`.
  2. **Rèn Giũa Tinh Thần (`q1_iron`):** Nộp `8x IRON_INGOT` → Nhận `Đá Triệu Hồi: Hộ Vệ Rừng Sâu`, `2x Linh Dịch Mana` và **Đai Đèn Thắt Lưng (`et_belt_lantern`)**.
  3. **Trưởng Thành Qua Thử Thách (`q1_level`):** Đạt Level 5 → Nhận `2x Đá Tinh Luyện Dị Giới`.
  4. **Boss Chương I: Hộ Vệ Rừng Sâu (`q1_guardian`):** Hạ **`ET_ForestGuardian`** (260 HP, tại `minecraft:pillager_outpost` / `nova_structures:illager_hideout`; rơi độc quyền **`et_blade_origin`** 50%).
- **Phần thưởng hoàn thành chương:** Danh hiệu `[Lữ Khách Khởi Nguyên]`, **Chứng Nhận Chương I (`et_key_twilight`)**, Đá triệu hồi Xà Vương, Ong Chúa & Vua Slime; mở khóa **Chương II**, **II-B**, `combat_trials` và các nhánh `LEISURE`.

### Chương II: 《Rừng Mộ Quang》 (`ch2_twilight`) — Bậc T2 (Cường hóa ≤ `+3`)
- **Mở khóa sau:** Chương I (`ch1_origin`).
- **Chuỗi nhiệm vụ:**
  1. **Khám Phá Vùng Đất Mới (`q2_visit`):** Khám phá 3 Biome mới.
  2. **Boss: Xà Vương Mộ Quang (`q2_naga`):** Hạ **`ET_TwilightNaga`** (420 HP, tại `minecraft:monument`; rơi độc quyền **`et_blade_twilight`** 35%) → Nhận `3x Đá Tinh Luyện` & Đá triệu hồi Lich.
  3. **Boss: Pháp Sư Bất Tử (`q2_lich`):** Hạ **`ET_TwilightLich`** (520 HP, tại `nova_structures:illager_manor`; rơi độc quyền **`et_staff_lich`** 35%) → Nhận `3x Đá Tinh Luyện`, Đá triệu hồi Nữ Hoàng Băng Tuyết & **Sách Phép: Hỏa Ngục (`et_spellbook_fire`)**.
  4. **Boss: Nữ Hoàng Băng Tuyết (`q2_snowqueen`):** Hạ **`ET_SnowQueen`** (620 HP, tại `nova_structures:lone_citadel`) → Nhận danh hiệu `[Kẻ Chinh Phục Mộ Quang]`, **Chứng Nhận Chương II (`et_key_undergarden`)**, `et_trophy_twilight`, Đá triệu hồi Kẻ Quên Lãng & Cai Ngục Tế Bào; mở khóa **Chương III**, **II-C**, `combat_confluence` & `combat_suppression`.

### Chương II-B: 《Thế Giới Mật Ngọt》 (`ch2b_bumblezone`)
- **Mở khóa sau:** Chương I (`ch1_origin`).
- **Chuỗi nhiệm vụ:**
  1. **Thu Hoạch Sáp Mật (`q2b_honey`):** Nộp `12x HONEYCOMB` → Nhận `3x Bánh Mật Ngọt`.
  2. **Boss: Ong Chúa Mật Ngọt (`q2b_queen`):** Hạ **`ET_HoneyQueen`** (480 HP, tại `terralith:underground/giant_bee_hive` / `minecraft:desert_pyramid`) → Nhận `[Vệ Sĩ Mật Ngọt]`, **Dây Chuyền Sinh Lực (`et_amulet_vitality`)** & **Vương Miện Ong Chúa (`et_crown_honey`)**.

### Chương II-C: 《Hầm Ngục Tế Bào》 (`ch2c_minecells`)
- **Mở khóa sau:** Chương II (`ch2_twilight`).
- **Chuỗi nhiệm vụ:**
  1. **Rèn Sắc Lưỡi Kiếm (`q2c_forge`):** Cường hóa thành công 2 lần → Nhận `3x Đá Tinh Luyện`.
  2. **Boss: Cai Ngục Tế Bào (`q2c_warden`):** Hạ **`ET_CellWarden`** (680 HP, tại `minecraft:mansion`; rơi độc quyền **`et_scythe_reaper`** 35%) → Nhận `[Kẻ Phá Ngục]`, **Nhẫn Huyết Nguyệt (`et_ring_vampiric`)** & **Sách Phép: Hư Không (`et_spellbook_void`)**.

### Chương III: 《Vườn Địa Hạ & Viễn Cổ》 (`ch3_undergarden`) — Bậc T3 (Cường hóa ≤ `+5`)
- **Mở khóa sau:** Chương II (`ch2_twilight`).
- **Chuỗi nhiệm vụ:**
  1. **Chuẩn Bị Tiến Xuống Địa Ngục (`q3_visit`):** Thu thập `10x OBSIDIAN`.
  2. **Boss: Kẻ Quên Lãng (`q3_forgotten`):** Hạ **`ET_ForgottenGuardian`** (780 HP, tại `nova_structures:catacomb` / `undead_crypt`) → Nhận Đá triệu hồi Tiếng Vọng, Băng Long & `3x Linh Dịch Mana`.
  3. **Boss: Tiếng Vọng Viễn Cổ (`q3_echo`):** Hạ **`ET_AncientEcho`** (950 HP, tại `minecraft:ancient_city` hoặc `catacomb` lần kế; rơi độc quyền **`et_dagger_shadow`** 35%) → Nhận `[Thủ Hộ Viễn Cổ]`, **Chứng Nhận Chương III (`et_key_aether`)**, `et_trophy_abyss`, `4x Đá Tinh Luyện`, Đá triệu hồi Valkyrie; mở khóa **Chương IV** & `combat_icefire`.

### Chương IV: 《Không Vực Thiên Cảnh》 (`ch4_aether`) — Bậc T4 (Cường hóa ≤ `+7`)
- **Mở khóa sau:** Chương III (`ch3_undergarden`).
- **Chuỗi nhiệm vụ:**
  1. **Thử Thách Đẳng Cấp Lữ Khách (`q4_visit`):** Đạt Level 25.
  2. **Boss: Nữ Thần Valkyrie (`q4_valkyrie`):** Hạ **`ET_ValkyrieQueen`** (1100 HP, tại `structory_towers:end/end_tower`; rơi độc quyền **`et_spear_valkyrie`** 35%) → Nhận `4x Đá Tinh Luyện`, Đá triệu hồi Thái Dương Thần & **Sách Phép: Thiên Lôi (`et_spellbook_lightning`)**.
  3. **Boss: Thái Dương Thần (`q4_sunspirit`):** Hạ **`ET_SunSpirit`** (1300 HP, tại `structory_towers:ancient_temple` / `stellarity:chapel_of_light`; rơi độc quyền **`et_shield_aether`** 35%) → Nhận `[Chiến Binh Thiên Giới]`, **Chứng Nhận Chương IV (`et_key_cataclysm`)**, `et_trophy_aether`, `5x Đá Tinh Luyện`, Đá triệu hồi Hỏa Băng & Vệ Binh Tinh Tú; mở khóa **Chương V** & **Chương IV-B**.

### Chương IV-B: 《Phồn Tinh Điểm Đăng》 (`ch4b_starlight`)
- **Mở khóa sau:** Chương IV (`ch4_aether`).
- **Chuỗi nhiệm vụ:**
  1. **Khám Phá Quần Xã (`q4b_explore`):** Khám phá 12 Biome → Nhận **Huy Hiệu Học Giả (`et_emblem_scholar`)**.
  2. **Boss: Vệ Binh Tinh Tú (`q4b_starlight`):** Hạ **`ET_StarlightGolem`** (1450 HP, tại `nova_structures:end_castle`; rơi độc quyền **`et_hammer_mjolnir`** 35%) → Nhận `[Người Thắp Sao]`, **Sách Phép: Thánh Quang (`et_spellbook_holy`)** & **Vương Miện Tinh Tú (`et_crown_starlight`)**.

### Chương V (Hồi Kết): 《Hư Vô Chi Địa》 (`ch5_cataclysm`) — Bậc T5 (Cường hóa ≤ `+10`)
- **Mở khóa sau:** Chương IV (`ch4_aether`).
- **Chuỗi nhiệm vụ:**
  1. **Mở Cổng The End (Stellarity) (`q5_visit`):** Thu thập `12x ENDER_EYE` → Nhận **Ấn Ký Triệu Hồi: Chúa Tể Vô Tận (`et_summon_overlord`)**.
  2. **Boss: Hỏa Băng Song Đế (`q5_frostfire`):** Hạ **`ET_FrostfireLord`** (1600 HP, tại `minecraft:fortress` / `incendium:nether_reactor` / `forbidden_castle`) → Nhận `10x Đá Tinh Luyện`.
  3. **Trùm Cuối: Chúa Tể Vô Tận (`q5_overlord`):** Hạ **`ET_EndlessOverlord`** (2400 HP — 3 Giai Đoạn, tại `nova_structures:end_castle` / `minecraft:end_city`; rơi độc quyền **`et_greatsword_endless`** 40% & **`et_emblem_endless`** 35%).
- **Phần thưởng tối thượng:** `6,000 Vault`, `50 Xu Lữ Khách`, `3,500 XP`, danh hiệu `[Vô Tận Lữ Khách]`, **Vương Miện Chúa Tể Vô Tận (`et_crown_overlord`)**, **Chứng Nhận Chương V (`et_trophy_endless`)** & `12x Đá Tinh Luyện`.
- **Hợp thành Thánh Ấn Biên Niên:** Tập hợp đủ 5 Chứng Nhận (`et_key_twilight`, `et_key_undergarden`, `et_key_aether`, `et_key_cataclysm`, `et_trophy_endless`) để hợp thành **`Thánh Ấn Biên Niên Lữ Khách` (`et_emblem_chronicle`)** trong `/et acc` hoặc Bàn Chế Tạo!

---

## 4. Tuyến Chiến Đấu Phiên (`COMBAT` — 4 Chương)

| Chương | Mở khóa sau | Nội Dung & Thử Thách | Phần Thưởng Tiêu Biểu |
| :--- | :--- | :--- | :--- |
| `combat_trials` | Chương I | Hạ 25 Zombie, 25 Skeleton, 12 Enderman | `et_mana_elixir`, `et_upgrade_stone`, danh hiệu `[Thợ Săn Vô Tận]` |
| `combat_icefire` | Chương III | Hạ **Băng Long (`ET_FrostDragon`)** (rơi **`et_trident_aegir`**) & **Hỏa Long (`ET_FireDragon`)** (rơi **`et_greatsword_surtr`**) | **Sách Phép: Băng Hàn**, **Nhẫn Sức Mạnh**, `[Kỵ Sĩ Diệt Long]` |
| `combat_suppression` | Chương II | Hạ **3 Boss Thủ Lĩnh** bất kỳ tại công trình | `1,200 Vault`, `15 Xu`, `5x Đá Tinh Luyện`, `[Thủ Hộ Lục Địa]` |
| `combat_confluence` | Chương II | Hạ **Vua Slime (`ET_KingSlime`)**, **Thiết Giáp Cổ Đại (`ET_Wroughtnaut`)** (rơi **`et_shield_medusa`**) & **Lãnh Chúa Bí Ngô (`ET_PumpkinLord`)** | **Ba Lô**, **Vương Miện Slime**, `5x Đá Tinh Luyện`, **Cuộn Waystone**, `[Kẻ Phá Hội Lưu]` |

---

> *Lưu ý v2.2.1+:* Các nhiệm vụ cốt truyện không còn phát Đá Triệu Hồi (`et_summon_*` đã được thu hồi & bồi hoàn). Người chơi dùng **`Bản Đồ Du Hành Thủ Lĩnh` (`et_boss_map`)** để dò công trình Boss kế tiếp và thực hiện **Nghi Thức (`/et ritual` hoặc chuột phải Bản Đồ trong công trình)** với lễ vật + Mana.

## 5. Tuyến Lưu Thủy Chi Âm (`LEISURE` — 5 Chương)

1. **Sinh Tồn (`leisure_life` — mặc định):** Chế 12 Bánh Mì, ăn 10 món → Nhận `et_honey_cake`, `et_herb_vital`, `et_stew_traveler`, `et_station_cooking_pot`, `et_station_cutting_board`, `et_cooking_tool_knife`, `[Lữ Khách Thảnh Thơi]`.
2. **Thời Gian Câu Cá (`leisure_fishing` — sau Chương I):** Câu 10 & 30 lần (tổng **25 loài cá**, gồm 4 cá Easter Egg 3D & Giá Trưng Bày Cá 3D `/et fish trophy`) → Cá Ánh Sao, Rương Vực Sâu, Cần Câu Lữ Khách/Đại Dương, Mồi Câu, `[Ngư Phủ Huyền Thoại]`.
3. **Mỹ Thực & Thần Nông (`leisure_cooking` — sau Chương I):** Nấu 2 Canh Thảo Dược & 1 Yến Tiệc Cá Ánh Sao trên trạm 3D → **Nhẫn Ma Lực (`et_ring_mana`)**, Vỉ Nướng, Muôi Bếp, Mũ Đầu Bếp, `[Thần Nông Mỹ Thực]`.
4. **Bạn Đồng Hành (`leisure_companions` — sau Chương I):** Nâng cấp Pet 1 lần → **Dây Chuyền Phong Thần (`et_amulet_wind`)**, `[Tri Kỷ Lữ Khách]`.
5. **Điền Viên & Chăn Nuôi (`leisure_farming` — sau Chương I, 6 nhiệm vụ):**
   - `ql_farm_first_seed`: Gieo 1 hạt giống Nông Trại (`/et farm`) → hạt Bắp Cải, Cà Tím, Phân Hữu Cơ.
   - `ql_farm_harvest_10`: Thu hoạch 10 cây trồng Nông Trại → Phân Dinh Dưỡng, hạt Dâu Tây.
   - `ql_farm_quality`: Thu hoạch 1 nông sản phẩm chất **Cao Cấp (`EXCELLENT`)** hoặc **Hoàn Hảo (`PERFECT`)** → Hạt Hoa Ánh Sao, Phân Tinh Tú.
   - `ql_farm_sprinkler`: Đặt 1 Máy Tưới Tự Động ngoài trang trại → Thùng Ủ Phân, Sổ Đăng Ký Trang Trại.
   - `ql_ranch_first_feeder`: Đặt 1 Máng Thức Ăn cho vật nuôi (`/et ranch`) → Sổ Đăng Ký Trang Trại, Máng Nước Vật Nuôi.
   - `ql_ranch_breed`: Sinh sản thành công 1 cặp vật nuôi trang trại → **`[Điền Chủ Lữ Khách]`**, Máng Thức Ăn Sắt (`et_feeder_iron`).
   - *(Nông Trại & Chăn Nuôi hoạt động ở chế độ **Mở Chung không khóa chủ**: mọi người chơi có thể cùng chăm sóc, tưới nước, thu hoạch và nuôi đàn vật nuôi chung!)*

---

## 6. Bảng Tổng Hợp 18 Boss, Vũ Khí Độc Quyền & Hệ Thống RPG

### 6.1. Danh Sách 18 Đại Thủ Lĩnh (1 Boss = 1 Vũ Khí Độc Quyền)

| STT | Boss ID | Tên Hiển Thị | Bậc | HP / ST | Vũ Khí Rơi Độc Quyền | Công Trình Canh Giữ |
| :-: | :--- | :--- | :-: | :-: | :--- | :--- |
| 1 | `ET_ForestGuardian` | Hộ Vệ Rừng Sâu | T1 | 260 / 8 | `et_blade_origin` (50%) | `pillager_outpost`, `illager_hideout` |
| 2 | `ET_HoneyQueen` | Ong Chúa Mật Ngọt | T1 | 480 / 9 | – | `giant_bee_hive`, `desert_pyramid` |
| 3 | `ET_KingSlime` | Vua Slime Hội Lưu | T2 | 720 / 14 | – | `terralith:mage_complex` |
| 4 | `ET_TwilightNaga` | Xà Vương Mộ Quang | T2 | 420 / 13 | `et_blade_twilight` (35%) | `minecraft:monument` |
| 5 | `ET_TwilightLich` | Pháp Sư Bất Tử | T2 | 520 / 14 | `et_staff_lich` (35%) | `nova_structures:illager_manor` |
| 6 | `ET_SnowQueen` | Nữ Hoàng Băng Tuyết | T2 | 620 / 14 | – | `nova_structures:lone_citadel` |
| 7 | `ET_CellWarden` | Cai Ngục Tế Bào | T2 | 680 / 15 | `et_scythe_reaper` (35%) | `minecraft:mansion` |
| 8 | `ET_ForgottenGuardian` | Kẻ Quên Lãng | T3 | 780 / 16 | – | `catacomb`, `undead_crypt` |
| 9 | `ET_AncientEcho` | Tiếng Vọng Viễn Cổ | T3 | 950 / 17 | `et_dagger_shadow` (35%) | `ancient_city`, `catacomb` (sau Kẻ Quên Lãng) |
| 10 | `ET_PumpkinLord` | Lãnh Chúa Bí Ngô | T3 | 980 / 16 | – | `incendium:sanctum` |
| 11 | `ET_Wroughtnaut` | Thiết Giáp Cổ Đại | T3 | 1150 / 17 | `et_shield_medusa` (35%) | `structory_towers:sacred_relic_temple` |
| 12 | `ET_ValkyrieQueen` | Nữ Thần Valkyrie | T4 | 1100 / 18 | `et_spear_valkyrie` (35%) | `structory_towers:end/end_tower` |
| 13 | `ET_FrostDragon` | Băng Long Viễn Cổ | T4 | 1200 / 18 | `et_trident_aegir` (35%) | `frosted_dungeon`, `stray_fort` |
| 14 | `ET_SunSpirit` | Thái Dương Thần | T4 | 1300 / 18 | `et_shield_aether` (35%) | `ancient_temple`, `chapel_of_light` |
| 15 | `ET_FireDragon` | Hỏa Long Luyện Ngục | T4 | 1350 / 18 | `et_greatsword_surtr` (35%) | `incendium:forbidden_castle` |
| 16 | `ET_StarlightGolem` | Vệ Binh Tinh Tú | T4 | 1450 / 19 | `et_hammer_mjolnir` (35%) | `nova_structures:end_castle` |
| 17 | `ET_FrostfireLord` | Hỏa Băng Song Đế | T5 | 1600 / 20 | – | `fortress`, `nether_reactor`, `forbidden_castle` (lần 2) |
| 18 | `ET_EndlessOverlord` | Chúa Tể Vô Tận *(3 Phase)* | T5 | 2400 / 22 | `et_greatsword_endless` (40%) | `end_castle` (lần 2), `minecraft:end_city` |

### 6.2. Hệ Thống Sức Mạnh RPG (Sách Phép, Phụ Kiện, Bạn Đồng Hành)
- **5 Sách Phép (Shift + Chuột phải đổi 3 phép/cuốn):**
  - `et_spellbook_fire`: *Hỏa Cầu Liên Hoàn* (20 Mana, 3×3 ST), *Vòng Lửa Hủy Diệt* (35 Mana, 10 ST r4), *Thiên Thạch Rực Cháy* (60 Mana, 18 ST r6, 15s cd).
  - `et_spellbook_frost`: *Băng Thương* (20 Mana, 8 ST), *Bão Tuyết Cực Hàn* (40 Mana, 12 ST r5), *Giáp Băng Hộ Thân* (30 Mana, +6 hấp thụ 8s).
  - `et_spellbook_lightning`: *Tia Sét Nhanh* (15 Mana, 7 ST), *Lôi Bộ Xung Kích* (35 Mana, 10 ST), *Thiên Lôi Cuồng Bạo* (60 Mana, 20 ST nảy 3 mục tiêu).
  - `et_spellbook_void`: *Dịch Chuyển Bóng Tối* (20 Mana, 8 block), *Hố Đen Hư Vô* (45 Mana, kéo + 8 ST trong 3s), *Sóng Âm Viễn Cổ* (50 Mana, 14 ST).
  - `et_spellbook_holy`: *Thánh Quang Chữa Lành* (35 Mana, hồi 6 HP), *Vòng Tròn Ban Phước* (50 Mana, Hồi Máu II 8s), *Ánh Sáng Phán Quyết* (60 Mana, 16 ST, ×1.5 undead).
- **9 Phụ Kiện Curios (`/et acc` — Trần tổng: `+8 HP`, `+3 ST`, `+80 Mana`, `+20% Phép`, `5% Hút máu`):**
  - `et_ring_mana`, `et_ring_power`, `et_ring_vampiric`, `et_amulet_vitality`, `et_amulet_wind`, `et_belt_lantern`, `et_emblem_scholar`, `et_emblem_endless`, và **`et_emblem_chronicle` (Thánh Ấn Biên Niên Lữ Khách)**.
- **4 Bạn Đồng Hành (`/et pet` — Lv.1 đến Lv.5):**
  - `ALLAY`, `WOLF`, `FOX`, `BREEZE`.
- **Chặn Chế Tạo Vanilla & Chuẩn Tiến Trình Chương:** `CustomItemProtectionListener` ngăn mọi vật phẩm `et_*` bị tiêu hao vào bàn chế tạo vanilla/lò nung/dân làng; mọi Boss công trình, vũ khí, Sách Phép và cấp Lò Rèn đều bị khóa chặt theo từng Chương cốt truyện (`DungeonBossManager` + `CombatManager` + `SpellManager`); 5 vũ khí cũ ngừng lưu hành tự động thu hồi kèm bồi hoàn khi đăng nhập (`RetiredItemRecallManager`); chuột phải (không Shift) vào Rương, Bàn Chế Tạo, Lò Nung... luôn ưu tiên tương tác khối thay vì kích hoạt kỹ năng (`PlayerActivityListener`).
