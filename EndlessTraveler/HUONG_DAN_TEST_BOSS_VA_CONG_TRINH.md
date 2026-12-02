# HƯỚNG DẪN TEST BOSS, CÔNG TRÌNH KHỔNG LỒ & KHO VŨ KHÍ 3D (v2.2.1)

> Tài liệu giúp bạn kiểm tra toàn bộ **18 Boss Công Trình (khóa theo Chương, hồi 6 giờ)**, **Stellarity The End**, **12 Vũ Khí Độc Quyền (1 Boss = 1 Món)**, **5 Chứng Nhận Chương → Thánh Ấn Biên Niên (`et_emblem_chronicle`)**, **Chống Chế Tạo Item Custom**, **Chủng Tộc Origins + Ngũ Hành MU**, và **Lò Rèn Khóa Chương** của **EndlessTraveler v2.2.1**.

---

## 1. Kiểm Tra 10 Datapack Chuẩn MC 26.3

Chạy `/datapack list` để xác nhận đủ 10 datapack sạch (0 xung đột):
- **Overworld:** `Terralith_v2.6.5+26.3.zip`, `Dungeons and Taverns v6.2.0.zip`, `Structory_Towers_v1.0.19+26.3.zip` + 5 bản Overhaul (`Woodland Mansion`, `Pillager Outpost`, `Ocean Monument`, `Desert Temple`, `Nether Fortress`)
- **Nether:** `Incendium_Legacy_v5.5.4+26.3.zip`
- **The End:** `Stellarity-6.0.1.zip` *(Sửa bàn thờ Rồng bằng `/et admin fixend awaken` nếu dùng world cũ)*

---

## 2. Bảng `/locate structure` & Boss Công Trình Cố Định (18/18 Đã Xác Minh)

> [!IMPORTANT]
> Từ v2.2.1, **World Boss ngẫu nhiên đã tắt**. Boss chỉ xuất hiện tại công trình khi người chơi đã mở khóa Chương tương ứng (hồi lại sau **360 phút / 6 giờ**, tối đa **1 Boss/người**, **3 Boss/server**, tự despawn nếu không có người trong **120 giây**). **Đá Triệu Hồi** cũng chỉ kích hoạt được khi đứng bên trong công trình đúng loại.

| Bậc / Chương | Boss ID | Vũ Khí Độc Quyền | Công Trình Xác Minh (`/locate structure ...`) |
| :-: | :--- | :--- | :--- |
| T1 (Ch I) | `ET_ForestGuardian` | `et_blade_origin` (50%) | `minecraft:pillager_outpost` · `nova_structures:illager_hideout` |
| T1 (Ch I) | `ET_HoneyQueen` | – | `terralith:underground/giant_bee_hive` · `minecraft:desert_pyramid` |
| T2 (Ch I) | `ET_KingSlime` | – | `terralith:mage_complex` |
| T2 (Ch II) | `ET_TwilightNaga` | `et_blade_twilight` (35%) | `minecraft:monument` |
| T2 (Ch II) | `ET_TwilightLich` | `et_staff_lich` (35%) | `nova_structures:illager_manor` |
| T2 (Ch II) | `ET_SnowQueen` | – | `nova_structures:lone_citadel` |
| T2 (Ch II-C) | `ET_CellWarden` | `et_scythe_reaper` (35%) | `minecraft:mansion` |
| T3 (Ch III) | `ET_ForgottenGuardian` | – | `nova_structures:catacomb` · `nova_structures:undead_crypt` |
| T3 (Ch III) | `ET_AncientEcho` | `et_dagger_shadow` (35%) | `minecraft:ancient_city` · `nova_structures:catacomb` *(sau Kẻ Quên Lãng)* |
| T3 (Ch III) | `ET_PumpkinLord` | – | `incendium:sanctum` |
| T3 (Ch III) | `ET_Wroughtnaut` | `et_shield_medusa` (35%) | `structory_towers:sacred_relic_temple` |
| T4 (Ch IV) | `ET_FireDragon` | `et_greatsword_surtr` (35%) | `incendium:forbidden_castle` |
| T4 (Ch IV) | `ET_FrostDragon` | `et_trident_aegir` (35%) | `terralith:underground/frosted_dungeon` · `nova_structures:stray_fort` |
| T4 (Ch IV) | `ET_ValkyrieQueen` | `et_spear_valkyrie` (35%) | `structory_towers:end/end_tower` |
| T4 (Ch IV) | `ET_SunSpirit` | `et_shield_aether` (35%) | `structory_towers:ancient_temple` · `stellarity:chapel_of_light` |
| T4 (Ch IV-B) | `ET_StarlightGolem` | `et_hammer_mjolnir` (35%) | `nova_structures:end_castle` |
| T5 (Ch V) | `ET_FrostfireLord` | – | `minecraft:fortress` · `incendium:nether_reactor` · `incendium:forbidden_castle` *(sau FireDragon)* |
| T5 (Ch V) | `ET_EndlessOverlord` | `et_greatsword_endless` (40%) | `nova_structures:end_castle` *(sau StarlightGolem)* · `minecraft:end_city` |

---

## 3. Lệnh Test Admin (Bỏ Qua Khóa Công Trình Khi Test)

```text
/et admin summon ET_ForestGuardian
/et admin summon ET_TwilightNaga
/et admin summon ET_TwilightLich
/et admin summon ET_SnowQueen
/et admin summon ET_HoneyQueen
/et admin summon ET_KingSlime
/et admin summon ET_CellWarden
/et admin summon ET_ForgottenGuardian
/et admin summon ET_AncientEcho
/et admin summon ET_PumpkinLord
/et admin summon ET_Wroughtnaut
/et admin summon ET_FrostDragon
/et admin summon ET_ValkyrieQueen
/et admin summon ET_FireDragon
/et admin summon ET_SunSpirit
/et admin summon ET_StarlightGolem
/et admin summon ET_FrostfireLord
/et admin summon ET_EndlessOverlord
```

---

## 4. Lệnh Test 12 Vũ Khí Độc Quyền, Chứng Nhận Chương & Phụ Kiện

### 12 Vũ Khí & Khiên Boss Độc Quyền (1 Boss = 1 Món)
```text
/et admin give <ten> et_blade_origin 1       # Hộ Vệ Rừng Sâu (6.0 ST, 1.6 spd)
/et admin give <ten> et_blade_twilight 1     # Xà Vương Mộ Quang (7.0 ST, 1.6 spd | 25 Mana)
/et admin give <ten> et_staff_lich 1         # Pháp Sư Bất Tử (3.0 ST, 1.2 spd | 20 Mana)
/et admin give <ten> et_scythe_reaper 1      # Cai Ngục Tế Bào (8.0 ST, 1.0 spd | 35 Mana)
/et admin give <ten> et_dagger_shadow 1      # Tiếng Vọng Viễn Cổ (5.0 ST, 2.4 spd | 25 Mana)
/et admin give <ten> et_shield_medusa 1      # Thiết Giáp Cổ Đại (Parry 4 ST +15 Mana + Chậm III)
/et admin give <ten> et_trident_aegir 1      # Băng Long Viễn Cổ (9.0 ST, 1.1 spd | 40 Mana)
/et admin give <ten> et_spear_valkyrie 1     # Nữ Thần Valkyrie (8.0 ST, 1.3 spd | 40 Mana)
/et admin give <ten> et_greatsword_surtr 1   # Hỏa Long Luyện Ngục (10.0 ST, 1.0 spd | 45 Mana)
/et admin give <ten> et_shield_aether 1      # Thái Dương Thần (Parry 6 ST +20 Mana)
/et admin give <ten> et_hammer_mjolnir 1     # Vệ Binh Tinh Tú (11.0 ST, 0.8 spd | 45 Mana)
/et admin give <ten> et_greatsword_endless 1 # Chúa Tể Vô Tận (12.0 ST, 1.0 spd | 50 Mana)
```

### 5 Chứng Nhận Chương & Thánh Ấn Biên Niên Lữ Khách
```text
/et admin give <ten> et_key_twilight 1
/et admin give <ten> et_key_undergarden 1
/et admin give <ten> et_key_aether 1
/et admin give <ten> et_key_cataclysm 1
/et admin give <ten> et_trophy_endless 1
# Vào /et acc bấm "Hợp Thành Thánh Ấn Biên Niên" để tạo et_emblem_chronicle!
```

---

## 5. Checklist Test Nhanh v2.2.1

1. **Chống chế tạo item custom:** Bỏ `et_staff_lich` (BLAZE_ROD), `et_ring_mana` (PAPER), `et_summon_naga` (EMERALD) vào bàn chế tạo, lò nung, dân làng, anvil sacrifice → **phải bị chặn hoàn toàn**; riêng ghép 5 Chứng Nhận Chương thành `et_emblem_chronicle` hoạt động bình thường sau `q5_overlord`.
2. **Đo sát thương Boss (chống one-hit):** Bật `boss-damage-cap.debug-log: true` trong `config.yml`, mặc giáp sắt / kim cương / netherite đứng tank `ET_AncientEcho` và `ET_EndlessOverlord` → không đòn nào vượt trần **35% đánh thường / 50% skill**, không còn `ignoreArmor` hay `SONIC_BOOM`.
3. **1 Boss = 1 Vũ Khí & Shop sạch:** Kiểm tra `/et shop` chỉ có 9 món tiện ích/phụ kiện cơ bản; hạ thử Boss hoặc xem `EndlessTraveler_Drops.yml`.
4. **Lò Rèn khóa theo Chương:** Ở Chương I chỉ rèn được tối đa `+2`; dùng `/et admin unlock <ten> ch2_twilight` mở lên `+3`, ..., Chương V mở lên `+10`.
5. **Thánh Ấn Biên Niên:** Đeo `et_emblem_chronicle` ở `/et acc`, nhận sát thương chí tử để kiểm tra **Bất Diệt Biên Niên** (hồi `+6 HP`, `+40 Mana`, Hấp Thụ II, đẩy lùi quái, hồi 90s).
