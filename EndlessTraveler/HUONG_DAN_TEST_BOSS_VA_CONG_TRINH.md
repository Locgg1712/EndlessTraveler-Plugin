# HƯỚNG DẪN TEST BOSS, CÔNG TRÌNH KHỔNG LỒ & KHO VŨ KHÍ 3D (v2.2.0)

> Tài liệu giúp bạn nhảy thẳng vào map test nhanh toàn bộ công trình mới, **Stellarity The End**, cơ chế Boss canh giữ lâu đài, 18 Boss MythicMobs, **Chủng Tộc Origins + Ngũ Hành MU + Ngọc Luân Hồi**, và kho vũ khí 3D của **EndlessTraveler v2.2.0**.

---

## 1. Kiểm Tra 10 Datapack Chuẩn MC 26.3 (Đã Loại Bỏ Gói Xung Đột Gây Phẳng Map)

> [!CAUTION]
> **Bắt buộc khi cập nhật từ bản cũ:** Hãy **xóa toàn bộ file cũ trong `<root_server>/world/datapacks/`**, copy đúng **10 file `.zip` sạch** từ `EndlessTraveler/server-pack/datapacks/` vào, rồi **xóa thư mục `world`, `world_nether`, `world_the_end` cũ** (hoặc bay tới chunk mới chưa từng load) để xóa hoàn toàn vùng địa hình phẳng bị lỗi chồng datapack trước đó!

> [!IMPORTANT]
> Khi bước vào **The End (Stellarity)**, Client cần cài thêm **Stellarity Resource Pack** (`EndlessTraveler/server-pack/client-resourcepacks/Stellarity-6.0.1-RP.zip`) vào `.minecraft/resourcepacks/` (hoặc cấu hình trong `server.properties`) để hiện đầy đủ texture & tên item của Stellarity.

### 1.1. Cách Triệu Hồi & Đánh Rồng Ender Trong Stellarity (Đã Sửa Lỗi Datapack)
Stellarity thay thế hoàn toàn Cổng Thoát vanilla ở `(0, 61, 0)` bằng **Bàn Thờ Dragon's Den 13×13**:
1. Khi vào The End lần đầu, Stellarity tự động tiêu diệt Rồng vanilla, tạo Bàn Thờ mới và đặt **1 Rương Tiếp Tế tại `(7, 60, 0)`** chứa sẵn **4 End Crystal**.
2. **Đặt 4 End Crystal đúng lên 4 trụ Bedrock phát sáng (khoảng cách ±4 từ tâm, KHÔNG đặt kiểu vanilla ±3):**
   - Đông: `(4, 62, 0)` (đặt lên khối Bedrock ở `(4, 61, 0)`)
   - Tây: `(-4, 62, 0)` (đặt lên khối Bedrock ở `(-4, 61, 0)`)
   - Nam: `(0, 62, 4)` (đặt lên khối Bedrock ở `(0, 61, 4)`)
   - Bắc: `(0, 62, -4)` (đặt lên khối Bedrock ở `(0, 61, -4)`)
3. Chờ nghi thức hồi sinh ~31 giây (`620 ticks`) để **Ender Dragon Stellarity** thức tỉnh!
4. **Nếu map `world_the_end` cũ từng bị cổng vanilla đè lên bàn thờ trước khi cập nhật bản vá:** Admin chỉ cần đứng trong game/Console gõ 1 lệnh duy nhất:
   ```text
   /function stellarity:_cmd/fix_dragon_altar
   ```
   *(Hoặc tắt server và xóa `world_the_end` để tạo lại sạch sẽ.)*

Chạy trong game / Console để kiểm tra:
```text
/datapack list
```
Đúng **10 datapack sạch** (0 xung đột):
- **Overworld:** `Terralith_v2.6.5+26.3.zip`, `Dungeons and Taverns v6.2.0.zip`, `Structory_Towers_v1.0.19+26.3.zip` + 5 bản Overhaul (`DnT Woodland Mansion Overhaul 2.2.1.zip`, `DnT Pillager Outpost Overhaul 3.4.2.zip`, `DnT Ocean Monument Overhaul v2.3.zip`, `DnT Desert Temple Overhaul v2.2.zip`, `DnT Nether Fortress Overhaul 3.2.1.zip`)
- **Nether:** `Incendium_Legacy_v5.5.4+26.3.zip`
- **The End:** `Stellarity-6.0.1.zip`

---

## 2. Lệnh `/locate structure` & Cơ Chế Boss Canh Giữ Hầm Ngục

Khi bạn bước vào vùng ranh giới của các công trình dưới đây, **`DungeonBossManager`** tự động nổi còi Raid, hiện Title cảnh báo và triệu hồi **Thủ Lĩnh Boss 3D** canh giữ tương ứng (hồi lại sau 30 phút):

### Overworld (Thế giới thường)
| Công Trình Hùng Vĩ | Lệnh `/locate structure` (Click để teleport) | Boss Tự Xuất Hiện Khi Bước Vào |
| :--- | :--- | :--- |
| **Lâu Đài Hắc Ám (Mansion Overhaul)** | `/locate structure minecraft:mansion` | `ET_CellWarden` / `ET_TwilightLich` / `ET_PumpkinLord` |
| **Pháo Đài Hắc Ám Lone Citadel** | `/locate structure nova_structures:lone_citadel` | `ET_CellWarden` / `ET_Wroughtnaut` |
| **Dinh Thự Illager Manor** | `/locate structure nova_structures:illager_manor` | `ET_CellWarden` / `ET_TwilightLich` |
| **Hầm Ngục Ngầm (Terralith)** | `/locate structure terralith:underground_dungeon` | `ET_AncientEcho` / `ET_ForgottenGuardian` / `ET_Wroughtnaut` |
| **Khu Phức Hợp Pháp Sư (Terralith)** | `/locate structure terralith:mage_complex` | `ET_TwilightLich` / `ET_KingSlime` |
| **Đền Cổ Tháp Cao (Structory Towers)** | `/locate structure structory_towers:sacred_relic_temple` | `ET_SunSpirit` / `ET_Wroughtnaut` |
| **Đền Thờ Đáy Biển Overhaul** | `/locate structure minecraft:monument` | `ET_TwilightNaga` / `ET_Wroughtnaut` |

### Nether & The End
| Thế Giới | Công Trình | Lệnh `/locate structure` | Boss Tự Xuất Hiện |
| :--- | :--- | :--- | :--- |
| **Nether** | Thành Trì Lửa (Forbidden Castle) | `/locate structure incendium:forbidden_castle` | `ET_FireDragon` / `ET_FrostfireLord` |
| **Nether** | Thánh Điện Địa Ngục (Sanctum) | `/locate structure incendium:sanctum` | `ET_FireDragon` / `ET_PumpkinLord` |
| **Nether** | Pháo Đài Nether Overhaul | `/locate structure minecraft:fortress` | `ET_FireDragon` / `ET_FrostfireLord` |
| **The End** | Lâu Đài End (End Castle) | `/locate structure nova_structures:end_castle` | `ET_StarlightGolem` / `ET_ValkyrieQueen` |
| **The End** | Tháp End (Structory Towers) | `/locate structure structory_towers:end/end_tower` | `ET_StarlightGolem` / `ET_ValkyrieQueen` |

---

## 3. Lệnh Test Nhanh Toàn Bộ 18 Boss & World Boss

### 3.1. Nhóm Boss Mới Nhất (v2.0 – v2.1)
```text
/et admin summon ET_KingSlime         # Vua Slime Hội Lưu (v2.1 - rơi Vương Miện Slime & Ba Lô)
/et admin summon ET_Wroughtnaut       # Thiết Giáp Cổ Đại (v2.1 - rơi Thiết Quyền Titan)
/et admin summon ET_PumpkinLord       # Lãnh Chúa Bí Ngô (v2.1 - rơi Lưỡi Hái Hel)
/et admin summon ET_HoneyQueen        # Ong Chúa Mật Ngọt (v2.0)
/et admin summon ET_CellWarden        # Cai Ngục Tế Bào (v2.0)
/et admin summon ET_StarlightGolem    # Vệ Binh Tinh Tú (v2.0 - cầm Mjolnir 3D)
/et admin summon ET_FrostDragon       # Băng Long Viễn Cổ (v2.0 - cầm Đinh Ba Aegir 3D)
/et admin summon ET_FireDragon        # Hỏa Long Luyện Ngục (v2.0 - cầm Hỏa Kiếm Surtr 3D)
```

### 3.2. Nhóm Boss Tuyến Chính (Chương I – V) & World Boss
```text
/et admin summon ET_ForestGuardian    # Chương I
/et admin summon ET_TwilightNaga      # Chương II
/et admin summon ET_TwilightLich      # Chương II
/et admin summon ET_SnowQueen         # Chương II
/et admin summon ET_ForgottenGuardian # Chương III
/et admin summon ET_AncientEcho       # Chương III
/et admin summon ET_ValkyrieQueen     # Chương IV
/et admin summon ET_SunSpirit         # Chương IV
/et admin summon ET_FrostfireLord     # Chương V
/et admin summon ET_EndlessOverlord   # Trùm Cuối 3 Giai Đoạn (dưới 65% & 30% HP)

/et admin worldboss                   # Gọi sự kiện World Boss toàn server gần vị trí của bạn
```

---

## 4. Lệnh Test Kho Vũ Khí 3D, Mũ 3D, Sách Phép & Tiện Ích

Thay `<ten>` bằng tên tài khoản của bạn:

### Vũ khí & Khiên 3D mới (trích từ `ServerPack.zip` + kỹ năng Mana riêng)
```text
/et admin give <ten> et_scythe_reaper 1      # Lưỡi Hái Hel (35 Mana - Huyết Trảm + Hồi máu)
/et admin give <ten> et_greatsword_surtr 1   # Hỏa Kiếm Surtr (45 Mana - Sóng lửa nổ)
/et admin give <ten> et_trident_aegir 1      # Đinh Ba Aegir (40 Mana - Xoáy nước đóng băng)
/et admin give <ten> et_hammer_mjolnir 1     # Thần Chùy Mjolnir (45 Mana - Sấm sét AOE)
/et admin give <ten> et_dagger_shadow 1      # Đoản Đao Hắc Ám (25 Mana - Lướt + Tàng hình)
/et admin give <ten> et_staff_snake 1        # Trượng Hắc Xà (30 Mana - Độc xà)
/et admin give <ten> et_gauntlet_titan 1     # Thiết Quyền Titan (35 Mana - Hất tung AOE)
/et admin give <ten> et_staff_anubis 1       # Quyền Trượng Anubis (40 Mana - Tia sa mạc)
/et admin give <ten> et_shield_medusa 1      # Khiên Medusa (Phản đòn hóa đá Slowness IV)
```

### Vũ khí 3D đã nâng cấp diện mạo (Chương I – V)
```text
/et admin give <ten> et_blade_origin 1
/et admin give <ten> et_blade_twilight 1
/et admin give <ten> et_staff_lich 1
/et admin give <ten> et_staff_frost 1
/et admin give <ten> et_blade_echo 1
/et admin give <ten> et_spear_valkyrie 1
/et admin give <ten> et_greatsword_endless 1
/et admin give <ten> et_shield_aether 1
```

### Sách Phép, Mũ 3D, Phụ Kiện, Ba Lô & Waystone
```text
/et admin give <ten> et_spellbook_fire 1     # Shift+Chuột phải đổi phép, Chuột phải bắn
/et admin give <ten> et_spellbook_frost 1
/et admin give <ten> et_spellbook_lightning 1
/et admin give <ten> et_spellbook_void 1
/et admin give <ten> et_spellbook_holy 1

/et admin give <ten> et_backpack 1           # Ba Lô 27 ô (hoặc /et bp)
/et admin give <ten> et_waystone_scroll 1    # Cuộn Waystones (hoặc /et ws)
/et admin give <ten> et_belt_lantern 1       # Đai Đèn phát sáng quanh người (/et acc)
/et admin give <ten> et_ring_vampiric 1      # Nhẫn hút máu (/et acc)
/et admin give <ten> et_emblem_endless 1     # Huy Hiệu Vô Tận (/et acc)

/et admin give <ten> et_crown_slime 1        # Vương Miện Vua Slime 3D
/et admin give <ten> et_hat_demon_horns 1    # Sừng Ác Quỷ 3D
/et admin give <ten> et_hat_witch 1          # Mũ Phù Thủy 3D
/et admin give <ten> et_hat_chef 1           # Mũ Đầu Bếp 3D
```

---

## 5. Checklist Test Nhanh Trong 5 Phút

1. **Thanh Mana & Sổ Tay Soulbound:** Vào game nhìn ActionBar thấy **chỉ có thanh Mana** (`✦ Mana [█████░░░]`); thử `/kill` xác nhận **`et_handbook` và `et_backpack` không bị rơi mất**.
2. **Xem Tiến Trình:** Gõ `/et progress` (hoặc `/et tientrinh`) kiểm tra Tab Tổng Quan và Tab Trang 2 Sưu Tập 18 Boss.
3. **Ba Lô & Waystones:** Gõ `/et bp` bỏ đồ vào đóng lại rồi mở lại; gõ `/et ws` lưu tọa độ, đi ra xa rồi dịch chuyển về.
4. **Công Trình Khổng Lồ & Boss Canh Giữ:** Chạy `/locate structure nova_structures:lone_citadel` (hoặc `/locate structure minecraft:mansion`) → teleport tới nơi để xem `DungeonBossManager` báo Title + gọi Boss 3D canh giữ lâu đài.
5. **Combo 3 Đòn & Phản Đòn:** Cầm `et_scythe_reaper` đánh 3 nhát liên tiếp xem chém xoay AOE; cầm `et_shield_medusa` tay trái giơ khiên đỡ đòn quái xem hiệu ứng hóa đá + `+15 Mana`.
6. **Test Hệ Thống Origins + Ngũ Hành MU + Ngọc Luân Hồi (v2.2.0):**
   ```text
   /et origin                              # Mở Hồ Sơ Chủng Tộc & Hệ Ngũ Hành
   /et power                               # Hoặc bấm Shift + F để dùng Kỹ Năng Tộc
   /et admin setorigin <ten> reset         # Mở lại bảng chọn 9 Chủng Tộc như người chơi mới
   /et admin setelement <ten> FIRE         # Test đổi Hệ (FIRE / WATER / EARTH / WIND / DARKNESS / random)
   /et admin give <ten> et_orb_rebirth 1   # Nhận Ngọc Luân Hồi để test GUI Đổi Tộc / Đổi Hệ
   ```
   - **Công thức chế tạo `et_orb_rebirth` trên Bàn Chế Tạo (3x3):**
     - Hàng 1: `Mảnh Thạch Anh` – `Kim Cương` – `Mảnh Thạch Anh`
     - Hàng 2: `Bột Quỷ Lửa` – `Mắt Ender` – `Bột Quỷ Lửa`
     - Hàng 3: `Mảnh Thạch Anh` – `Kim Cương` – `Mảnh Thạch Anh`
