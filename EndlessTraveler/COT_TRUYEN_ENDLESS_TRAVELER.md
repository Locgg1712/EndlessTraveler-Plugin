# CỐT TRUYỆN & BIÊN NIÊN SỬ THẾ GIỚI **VÔ TẬN LỮ KHÁCH (EndlessTraveler)**

> Tài liệu tổng hợp toàn bộ mạch truyện, tiến trình 15 Chương nhiệm vụ, 4 Dị Giới, 15 Đại Thủ Lĩnh (Boss), hệ thống Sách Phép – Phụ Kiện – Bạn Đồng Hành và lộ trình chinh phục trong **EndlessTraveler v2.0.0** (tái hiện modpack **无际旅人 / EpochRealms**).

---

## 1. Bối Cảnh Thế Giới — Vô Tận Giới

Thuở sơ khai, **Vô Tận Giới** từng là một đại lục thống nhất nơi ánh sáng Thiên Cảnh, khu rừng Mộ Quang, vương quốc Mật Ngọt và vực thẳm Viễn Cổ giao hòa. Sau đại biến cố Hư Không, thế giới bị xé rách thành nhiều **Dị Giới (Realms)** tách biệt, mỗi vùng đất bị phong ấn bởi một **Chìa Khóa Dị Giới** và canh giữ bởi những Thủ Lĩnh cổ xưa bị tha hóa.

Bạn tỉnh dậy giữa **Đại Lục Vô Tận** trong vai một **Lữ Khách** mang theo hai báu vật bẩm sinh:
1. **Sổ Tay Vô Tận Lữ Khách (`et_handbook`):** Cuốn sổ *Linh Hồn Gắn Kết* (không bao giờ rơi khi chết), lưu giữ toàn bộ ký ức, nhiệm vụ, cổng dịch chuyển và tri thức rèn đúc.
2. **Dòng Chảy Mana:** Nguồn năng lượng ma thuật hiển thị trực tiếp qua thanh Mana ngoài màn hình (`/et hud`), giúp bạn thi triển võ kỹ từ vũ khí thần binh và 5 cuốn **Sách Phép Cổ Đại**.

Mục tiêu tối thượng của bạn là từng bước phá giải phong ấn qua các Dị Giới, thu thập trang bị, cường hóa thần binh, kết giao bạn đồng hành và đánh bại **Chúa Tể Vô Tận (`ET_EndlessOverlord`)** tại **Hư Vô Chi Địa**.

---

## 2. Sơ Đồ Tiến Trình Cốt Truyện

```mermaid
flowchart TD
    START["Lữ Khách Khởi Hành (et_handbook)"] --> CH1["Chương I: Bước Chân Khởi Đầu (ch1_origin)"]
    CH1 --> CH2["Chương II: Rừng Mộ Quang (ch2_twilight)"]
    CH1 --> CH2B["Chương II-B: Thế Giới Mật Ngọt (ch2b_bumblezone)"]
    CH2 --> CH3["Chương III: Vườn Địa Hạ & Viễn Cổ (ch3_undergarden)"]
    CH2 --> CH2C["Chương II-C: Hầm Ngục Tế Bào (ch2c_minecells)"]
    CH3 --> CH4["Chương IV: Không Vực Thiên Cảnh (ch4_aether)"]
    CH4 --> CH5["Chương V: Hư Vô Chi Địa - Trùm Cuối (ch5_cataclysm)"]
    CH4 --> CH4B["Chương IV-B: Phồn Tinh Điểm Đăng (ch4b_starlight)"]

    START -.-> COMBAT["Tuyến Chiến Đấu Phiên (3 Chương)"]
    START -.-> LEISURE["Tuyến Lưu Thủy Chi Âm (4 Chương)"]
```

---

## 3. Tuyến Chính — Hành Trình Vô Tận Lữ Khách (`MAIN` — 8 Chương)

### Chương I: 《Bước Chân Khởi Đầu》 (`ch1_origin`)
- **Trạng thái:** Mở khóa mặc định ngay khi vào game.
- **Lời dẫn:** Bạn tỉnh dậy giữa đại lục Vô Tận Giới rộng lớn. Hãy dựng trại, rèn vũ khí đầu tiên và chứng minh bản thân trước Hộ Vệ Rừng Sâu.
- **Chuỗi nhiệm vụ theo cây phụ thuộc:**
  1. **Thu Thập Gỗ Khởi Đầu (`q1_wood`):** Nộp `16x OAK_LOG` → Nhận **Kiếm Khởi Nguyên Lữ Khách (`et_blade_origin`)** và `2x Món Hầm Lữ Khách`.
  2. **Rèn Giũa Tinh Thần (`q1_iron`)** *(cần `q1_wood`)*: Nộp `8x IRON_INGOT` → Nhận **Đá Triệu Hồi: Hộ Vệ Rừng Sâu**, `2x Linh Dịch Mana` và **Đai Đèn Thắt Lưng (`et_belt_lantern`)**.
  3. **Trưởng Thành Qua Thử Thách (`q1_level`)** *(cần `q1_wood`)*: Đạt Level 5 → Nhận `2x Đá Tinh Luyện Dị Giới`.
  4. **Boss Chương I: Hộ Vệ Rừng Sâu (`q1_guardian`)** *(cần `q1_iron` & `q1_level`)*: Hạ gục **`ET_ForestGuardian`** (260 HP, dùng *Rễ Cây Địa Chấn* hất tung mục tiêu).
- **Phần thưởng hoàn thành chương:** Danh hiệu `[Lữ Khách Khởi Nguyên]`, **Chìa Khóa Rừng Mộ Quang (`et_key_twilight`)**, Đá triệu hồi Xà Vương & Ong Chúa; mở khóa **Chương II** và **Chương II-B**.

---

### Chương II: 《Rừng Mộ Quang》 (`ch2_twilight`)
- **Dị Giới tương ứng:** `twilight` (`world_twilight` / fallback `world`, cần `et_key_twilight`, hiệu ứng `NIGHT_VISION`).
- **Lời dẫn:** Màn sương tím phủ kín cánh rừng cổ đại không bao giờ thấy mặt trời. Xà Vương, Pháp Sư Bất Tử và Nữ Hoàng Băng Tuyết đang canh giữ bí mật của nơi đây.
- **Chuỗi nhiệm vụ:**
  1. **Cánh Cổng Hoàng Hôn (`q2_visit`):** Bước vào Dị Giới `twilight`.
  2. **Boss: Xà Vương Mộ Quang (`q2_naga`):** Hạ **`ET_TwilightNaga`** (420 HP, lao húc gây độc) → Nhận **Kiếm Mộ Quang (`et_blade_twilight`)** (kỹ năng *Trảm Mộ Quang*).
  3. **Boss: Pháp Sư Bất Tử (`q2_lich`):** Hạ **`ET_TwilightLich`** (520 HP, bắn cầu tử linh & gọi `ET_TwilightMinion`) → Nhận **Quyền Trượng Bất Tử (`et_staff_lich`)** và **Sách Phép: Hỏa Ngục (`et_spellbook_fire`)**.
  4. **Boss: Nữ Hoàng Băng Tuyết (`q2_snowqueen`):** Hạ **`ET_SnowQueen`** (620 HP, tung bão tuyết & gọi `ET_FrostWisp`) → Nhận danh hiệu `[Kẻ Chinh Phục Mộ Quang]`, **Chìa Khóa Vườn Địa Hạ (`et_key_undergarden`)**, `et_trophy_twilight`, mở khóa **Chương III** & **Chương II-C**.

---

### Chương II-B: 《Thế Giới Mật Ngọt》 (`ch2b_bumblezone`)
- **Mở khóa sau:** Chương I (`ch1_origin`).
- **Lời dẫn:** Sau cánh cổng mật ngọt là vương quốc rực rỡ của loài ong khổng lồ. Thu thập mật ong, nướng Bánh Mật Ngọt và khiêu chiến Ong Chúa!
- **Chuỗi nhiệm vụ:**
  1. **Thu Hoạch Sáp Mật (`q2b_honey`):** Nộp `12x HONEYCOMB` → Nhận `3x Bánh Mật Ngọt`.
  2. **Boss: Ong Chúa Mật Ngọt (`q2b_queen`):** Hạ **`ET_HoneyQueen`** (480 HP, gọi `ET_HoneyGuard` & gây độc chậm) → Nhận danh hiệu `[Vệ Sĩ Mật Ngọt]`, **Dây Chuyền Sinh Lực (`et_amulet_vitality`)** (+6 Máu tối đa) và **Vương Miện Ong Chúa (`et_crown_honey`)**.

---

### Chương II-C: 《Hầm Ngục Tế Bào》 (`ch2c_minecells`)
- **Mở khóa sau:** Chương II (`ch2_twilight`).
- **Lời dẫn:** Lấy cảm hứng từ hầm ngục *Mine Cells*: không đường lui, chỉ có chiến đấu. Cường hóa vũ khí tại Lò Rèn và tiêu diệt Cai Ngục Tế Bào!
- **Chuỗi nhiệm vụ:**
  1. **Rèn Sắc Lưỡi Kiếm (`q2c_forge`):** Cường hóa trang bị tại Lò Rèn (`/et forge`) thành công 2 lần → Nhận `3x Đá Tinh Luyện`.
  2. **Boss: Cai Ngục Tế Bào (`q2c_warden`):** Hạ **`ET_CellWarden`** (680 HP, kéo tù nhân vào tâm nổ & gọi `ET_CellPrisoner`) → Nhận danh hiệu `[Kẻ Phá Ngục]`, **Nhẫn Huyết Nguyệt (`et_ring_vampiric`)** (hút 8% HP) và **Sách Phép: Hư Không (`et_spellbook_void`)**.

---

### Chương III: 《Vườn Địa Hạ & Viễn Cổ》 (`ch3_undergarden`)
- **Dị Giới tương ứng:** `undergarden` (`world_undergarden` / fallback `world_nether`, cần `et_key_undergarden`, hiệu ứng `DARKNESS`).
- **Lời dẫn:** Dưới lòng đất sâu thẳm, những khối Sculk cổ xưa đang thì thầm. Kẻ Quên Lãng và Tiếng Vọng Viễn Cổ đang chờ thử thách bản lĩnh của bạn.
- **Chuỗi nhiệm vụ:**
  1. **Bước Vào Vực Sâu (`q3_visit`):** Tiến vào Dị Giới `undergarden`.
  2. **Boss: Kẻ Quên Lãng (`q3_forgotten`):** Hạ **`ET_ForgottenGuardian`** (780 HP, kéo mạnh và giáng địa chấn linh hồn).
  3. **Boss: Tiếng Vọng Viễn Cổ (`q3_echo`):** Hạ **`ET_AncientEcho`** (950 HP, tung sóng âm xuyên giáp + mù tối) → Nhận danh hiệu `[Thủ Hộ Viễn Cổ]`, **Lưỡi Kiếm Viễn Cổ (`et_blade_echo`)**, **Chìa Khóa Không Vực Thiên Cảnh (`et_key_aether`)**, `et_trophy_abyss`, mở khóa **Chương IV**.

---

### Chương IV: 《Không Vực Thiên Cảnh》 (`ch4_aether`)
- **Dị Giới tương ứng:** `aether` (`world_aether` / fallback `world_the_end`, cần `et_key_aether`, hiệu ứng `SPEED`).
- **Lời dẫn:** Vượt lên trên những tầng mây là thiên giới rực rỡ ánh vàng. Chỉ những chiến binh vượt qua Nữ Thần Valkyrie và Thái Dương Thần mới chạm được đỉnh cao.
- **Chuỗi nhiệm vụ:**
  1. **Đặt Chân Lên Tầng Mây (`q4_visit`):** Tiến vào Dị Giới `aether`.
  2. **Boss: Nữ Thần Valkyrie (`q4_valkyrie`):** Hạ **`ET_ValkyrieQueen`** (1100 HP, nhảy bổ triệu hồi thiên lôi) → Nhận **Thương Thần Valkyrie (`et_spear_valkyrie`)** và **Sách Phép: Thiên Lôi (`et_spellbook_lightning`)**.
  3. **Boss: Thái Dương Thần (`q4_sunspirit`):** Hạ **`ET_SunSpirit`** (1300 HP, bùng nổ vòng lửa thiêu đốt) → Nhận danh hiệu `[Chiến Binh Thiên Giới]`, **Khiên Thánh Thiên Cảnh (`et_shield_aether`)**, **Chìa Khóa Hư Vô Chi Địa (`et_key_cataclysm`)**, `et_trophy_aether`, mở khóa **Chương V** & **Chương IV-B**.

---

### Chương IV-B: 《Phồn Tinh Điểm Đăng》 (`ch4b_starlight`)
- **Mở khóa sau:** Chương IV (`ch4_aether`).
- **Lời dẫn:** Giữa bầu trời sao bất tận, Tháp Ánh Sao lưu giữ nguồn ma lực cổ xưa. Đánh bại Vệ Binh Tinh Tú để nhận Thánh Vật Ánh Sao và Sách Phép Thánh Quang.
- **Chuỗi nhiệm vụ:**
  1. **Khám Phá Quần Xã (`q4b_explore`):** Đặt chân qua 12 quần xã (Biomes) khác nhau → Nhận **Huy Hiệu Học Giả (`et_emblem_scholar`)** (+25% XP & +25 Mana).
  2. **Boss: Vệ Binh Tinh Tú (`q4b_starlight`):** Hạ **`ET_StarlightGolem`** (1450 HP, kéo mục tiêu & giáng tia sáng tinh tú xuyên giáp) → Nhận danh hiệu `[Người Thắp Sao]`, **Sách Phép: Thánh Quang (`et_spellbook_holy`)** và **Vương Miện Tinh Tú (`et_crown_starlight`)**.

---

### Chương V (Hồi Kết): 《Hư Vô Chi Địa》 (`ch5_cataclysm`)
- **Dị Giới tương ứng:** `cataclysm` (`world_cataclysm` / fallback `world_the_end`, cần `et_key_cataclysm`, hiệu ứng `FIRE_RESISTANCE`).
- **Lời dẫn:** Mọi con đường đều hội tụ tại Hư Vô Chi Địa — nơi tận cùng của không gian và thời gian. Hạ gục Hỏa Băng Song Đế và Chúa Tể Vô Tận để viết nên truyền thuyết!
- **Chuỗi nhiệm vụ:**
  1. **Cánh Cổng Hư Vô (`q5_visit`):** Tiến vào Dị Giới `cataclysm` → Nhận **Ấn Ký Triệu Hồi: Chúa Tể Vô Tận (`et_summon_overlord`)**.
  2. **Boss: Hỏa Băng Song Đế (`q5_frostfire`):** Hạ **`ET_FrostfireLord`** (1600 HP, giao hòa băng hàn & lửa địa ngục) → Nhận `10x Đá Tinh Luyện Dị Giới`.
  3. **Trùm Cuối: Chúa Tể Vô Tận (`q5_overlord`):** Hạ **`ET_EndlessOverlord`** (2400 HP — 3 Giai Đoạn: Phase 1 *Sóng Âm Viễn Cổ*, dưới 65% HP kích hoạt *Hư Không Thức Tỉnh* gọi 3 `ET_AbyssalShade`, dưới 30% HP kích hoạt *Tinh Vân Hủy Diệt* giáng sét & hồi máu).
- **Phần thưởng tối thượng:** `10,000 Vault`, `50 Xu Lữ Khách`, `3,500 XP`, danh hiệu `[Vô Tận Lữ Khách]`, **Đại Kiếm Vô Tận Lữ Khách (`et_greatsword_endless`)**, **Vương Miện Chúa Tể Vô Tận (`et_crown_overlord`)**, `et_trophy_endless` và **Huy Hiệu Vô Tận (`et_emblem_endless`)**.

---

## 4. Tuyến Chiến Đấu Phiên (`COMBAT` — 3 Chương)

| Chương | Tên Chương | Nội Dung & Thử Thách | Phần Thưởng Tiêu Biểu |
| :--- | :--- | :--- | :--- |
| `combat_trials` | **Chiến Đấu Phiên: Khảo Nghiệm** | Hạ 25 Zombie, 25 Skeleton, 12 Enderman | `et_mana_elixir`, `et_upgrade_stone`, danh hiệu `[Thợ Săn Dị Giới]` |
| `combat_icefire` | **Khúc Ca Băng Hỏa** | Hạ **Băng Long Viễn Cổ (`ET_FrostDragon` — 1200 HP)** & **Hỏa Long Luyện Ngục (`ET_FireDragon` — 1350 HP)** | **Sách Phép: Băng Hàn**, **Nhẫn Sức Mạnh (`et_ring_power`)**, danh hiệu `[Kỵ Sĩ Diệt Long]` |
| `combat_suppression` | **Trấn Áp Dị Giới (World Boss)** | Tham gia hạ 1 **World Boss** xuất hiện định kỳ toàn server | `2500 Vault`, `15 Xu`, `5x Đá Tinh Luyện`, danh hiệu `[Thủ Hộ Lục Địa]` |
| `combat_confluence` | **Hội Lưu Lai Thế: Tam Vương** | Hạ **Vua Slime (`ET_KingSlime`)**, **Thiết Giáp Cổ Đại (`ET_Wroughtnaut`)** & **Lãnh Chúa Bí Ngô (`ET_PumpkinLord`)** | **Ba Lô Lữ Khách (`et_backpack`)**, **Vương Miện Slime (`et_crown_slime`)**, **Thiết Quyền Titan (`et_gauntlet_titan`)**, **Cuộn Waystone (`et_waystone_scroll`)**, danh hiệu `[Kẻ Phá Hội Lưu]` |

---

## 5. Tuyến Lưu Thủy Chi Âm (`LEISURE` — 4 Chương)

1. **Sinh Tồn (`leisure_life`):** Chế tạo 12 Bánh Mì, thưởng thức 10 món ăn → Nhận `et_honey_cake`, `et_herb_vital`, `et_stew_traveler`, danh hiệu `[Lữ Khách Thảnh Thơi]`.
2. **Thời Gian Câu Cá (`leisure_fishing`):** Câu cá 10 lần & 30 lần; khi câu trúng có tỉ lệ vớt được **Cá Ánh Sao (`et_star_fish`)**, **Cá Chép Mộ Quang (`et_twilight_carp`)** và **Rương Kho Báu Vực Sâu (`et_abyss_chest`)** → Danh hiệu `[Ngư Phủ Huyền Thoại]`.
3. **Mỹ Thực & Thần Nông (`leisure_cooking`):** Phá cỏ/lá hái **Thảo Dược Sinh Mệnh (`et_herb_vital`)**, dùng **Nồi Nấu (`/et cook`)** nấu 2 Canh Thảo Dược & 1 Yến Tiệc Cá Ánh Sao → Nhận **Nhẫn Ma Lực (`et_ring_mana`)**, danh hiệu `[Thần Nông Mỹ Thực]`.
4. **Bạn Đồng Hành Thân Thiết (`leisure_companions`):** Triệu hồi & nâng cấp Pet (`/et pet`) bằng Bánh Mật Ngọt + Xu → Nhận **Dây Chuyền Phong Thần (`et_amulet_wind`)**, danh hiệu `[Tri Kỷ Lữ Khách]`.

---

## 6. Bảng Tổng Hợp 15 Boss, Trang Bị & Thành Tựu

### 6.1. Danh Sách 15 Đại Thủ Lĩnh (100% Offline-Mode Safe)

| STT | Boss ID | Tên Hiển Thị | Máu | Đá Triệu Hồi | Vương Miện 3D |
| :-: | :--- | :--- | :-: | :--- | :--- |
| 1 | `ET_ForestGuardian` | Hộ Vệ Rừng Sâu | 260 | `et_summon_guardian` | `et_crown_twilight` |
| 2 | `ET_TwilightNaga` | Xà Vương Mộ Quang | 420 | `et_summon_naga` | `et_crown_twilight` |
| 3 | `ET_HoneyQueen` | Ong Chúa Mật Ngọt | 480 | `et_summon_honeyqueen` | `et_crown_honey` |
| 4 | `ET_TwilightLich` | Pháp Sư Bất Tử | 520 | `et_summon_lich` | `et_crown_lich` |
| 5 | `ET_SnowQueen` | Nữ Hoàng Băng Tuyết | 620 | `et_summon_snowqueen` | `et_crown_frost` |
| 6 | `ET_CellWarden` | Cai Ngục Tế Bào | 680 | `et_summon_cellwarden` | `et_mask_echo` |
| 7 | `ET_ForgottenGuardian` | Kẻ Quên Lãng | 780 | `et_summon_forgotten` | `et_mask_echo` |
| 8 | `ET_AncientEcho` | Tiếng Vọng Viễn Cổ | 950 | `et_summon_echo` | `et_mask_echo` |
| 9 | `ET_ValkyrieQueen` | Nữ Thần Valkyrie | 1100 | `et_summon_valkyrie` | `et_halo_valkyrie` |
| 10 | `ET_FrostDragon` | Băng Long Viễn Cổ | 1200 | `et_summon_frostdragon` | `et_crown_frost` |
| 11 | `ET_SunSpirit` | Thái Dương Thần | 1300 | `et_summon_sunspirit` | `et_halo_valkyrie` |
| 12 | `ET_FireDragon` | Hỏa Long Luyện Ngục | 1350 | `et_summon_firedragon` | `et_crown_overlord` |
| 13 | `ET_StarlightGolem` | Vệ Binh Tinh Tú | 1450 | `et_summon_starlight` | `et_crown_starlight` |
| 14 | `ET_FrostfireLord` | Hỏa Băng Song Đế | 1600 | `et_summon_frostfire` | `et_crown_frost` |
| 15 | `ET_EndlessOverlord` | Chúa Tể Vô Tận *(3 Phase)* | 2400 | `et_summon_overlord` | `et_crown_overlord` |

### 6.2. Hệ Thống Sức Mạnh RPG (Sách Phép, Phụ Kiện, Bạn Đồng Hành)
- **5 Sách Phép (Shift + Chuột phải đổi 3 phép/cuốn):**
  - `et_spellbook_fire`: *Hỏa Cầu Liên Hoàn*, *Vòng Lửa Hủy Diệt*, *Thiên Thạch Rực Cháy*.
  - `et_spellbook_frost`: *Băng Thương*, *Bão Tuyết Cực Hàn*, *Giáp Băng Hộ Thân*.
  - `et_spellbook_lightning`: *Tia Sét Nhanh*, *Lôi Bộ Xung Kích*, *Thiên Lôi Cuồng Bạo*.
  - `et_spellbook_void`: *Dịch Chuyển Bóng Tối*, *Hố Đen Hư Vô*, *Sóng Âm Viễn Cổ*.
  - `et_spellbook_holy`: *Thánh Quang Chữa Lành*, *Vòng Tròn Ban Phước*, *Ánh Sáng Phán Quyết*.
- **8 Phụ Kiện Curios (`/et acc` — 4 ô Nhẫn / Dây Chuyền / Đai Đèn / Huy Hiệu):**
  - `et_ring_mana` (+35 Max Mana, +2.0/s), `et_ring_power` (+3 ST, +10% Phép), `et_ring_vampiric` (Hút 8% HP, +1.5 ST), `et_amulet_vitality` (+6 HP), `et_amulet_wind` (+15% Tốc độ, +1.0 Mana/s), `et_belt_lantern` (Phát sáng tự động quanh người chơi, +10 Mana), `et_emblem_scholar` (+25% XP, +25 Mana), `et_emblem_endless` (+8 HP, +4 ST, +50 Mana, +25% Phép).
- **4 Bạn Đồng Hành (`/et pet` — Lv.1 đến Lv.5):**
  - `ALLAY` (hút đồ rơi + hồi HP), `WOLF` (cắn quái + Speed I), `FOX` (tăng hồi Mana/s), `BREEZE` (bắn luồng gió đẩy lùi quái).

### 6.3. 7 Huân Chương Thành Tựu (`/et titles`)
1. **Thợ Săn Tập Sự** (`ach_first_boss`) — Hạ 1 Boss → `[Thợ Săn Tập Sự]`
2. **Học Giả Sổ Tay** (`ach_quest_master`) — Xong 10 nhiệm vụ → `[Học Giả Sổ Tay]`
3. **Ánh Sáng Hoàng Hôn** (`ach_twilight_slayer`) — Hạ 4 Boss → `[Ánh Sáng Hoàng Hôn]`
4. **Huyền Thoại Vô Tận** (`ach_endless_legend`) — Hạ 10 Boss & 15 nhiệm vụ → `[Huyền Thoại Vô Tận]`
5. **Đại Lữ Khách Đa Vũ Trụ** (`ach_grand_traveler`) — Xong 22 nhiệm vụ → `[Đại Lữ Khách]`
6. **Đồ Long Chí Tôn** (`ach_boss_conqueror`) — Hạ 15 Boss → `[Đồ Long Chí Tôn]`
7. **Ký Ức Vô Tận** (`ach_eternal_hero`) — Hạ 20 Boss & 28 nhiệm vụ → `[Ký Ức Vô Tận]`

---

## 7. Lộ Trình Khuyến Nghị Cho Người Chơi Mới

1. **Khởi đầu (`/et`):** Chuột phải **Sổ Tay Vô Tận Lữ Khách** (an toàn tuyệt đối vì đã gắn Soulbound), làm chuỗi `Chương I` để lấy Kiếm Khởi Nguyên, Đai Đèn phát sáng và triệu hồi **Hộ Vệ Rừng Sâu**.
2. **Xây dựng bộ kỹ năng & kinh tế:** Vừa đi tuyến chính vừa hoàn thành nhánh **Lưu Thủy Chi Âm** (câu cá, hái thảo dược nấu Canh Thảo Dược tăng hồi Mana, chọn Pet `ALLAY` hoặc `FOX` ở `/et pet`).
3. **Nâng cấp sức mạnh trước khi vào Boss khó:** Đeo đủ 4 ô Phụ Kiện trong `/et acc`, cường hóa vũ khí hoặc Sách Phép lên `+5` ~ `+10` tại Lò Rèn `/et forge`, kết hợp Combo 3 đòn & Phản Đòn Khiên.
4. **Chinh phục Dị Giới:** Mở cổng lần lượt `twilight` → `undergarden` → `aether` → `cataclysm` (kết hợp chinh phục `Chương II-B Mật Ngọt`, `Chương II-C Tế Bào`, `Khúc Ca Băng Hỏa` và `Chương IV-B Phồn Tinh Điểm Đăng`).
5. **Trận chiến cuối cùng:** Tiến vào Hư Vô Chi Địa, đánh bại **Hỏa Băng Song Đế** và **Chúa Tể Vô Tận (`ET_EndlessOverlord`)** để ghi tên lên **Bảng Xếp Hạng (`/et top`)**!
