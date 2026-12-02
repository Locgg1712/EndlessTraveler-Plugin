# KẾ HOẠCH CÂN BẰNG & ĐẶC TẢ ENDLESSTRAVELER v2.2.1 (ĐÃ TRIỂN KHAI)

> Phiên bản thực thi: **v2.2.1** · Ngày cập nhật: **2026-12-02**
> Phạm vi: Vũ khí **100% Boss-Drop-Only (1 Boss = 1 món)**, **Chứng Nhận Chương → `Thánh Ấn Biên Niên Lữ Khách`**, Boss chỉ ở công trình, chống one-hit, chặn chế tạo item custom, cập nhật tài liệu & Wiki. Không đụng map.

---

## 0. Ràng buộc & nguyên tắc đã áp dụng

1. **Map không đổi.** Không xóa/tạo lại `world*`, không thêm hay bớt công trình. Mọi việc nằm ở plugin (`EndlessTraveler-2.2.1.jar`), Oraxen YAML, MythicMobs YAML và tài liệu/Wiki.
2. **Thu hồi tự động vật phẩm retire & giữ Oraxen an toàn:**
   - **Giữ nguyên toàn bộ định nghĩa Oraxen** của cả 5 món retire (`et_blade_echo`, `et_staff_frost`, `et_staff_snake`, `et_staff_anubis`, `et_gauntlet_titan`) để không sinh lỗi item mồ côi.
   - Thêm **`RetiredItemRecallManager.java`**: tự động quét và thu hồi cả 5 món retire trong Túi đồ (kể cả Giáp/Tay phụ), Con trỏ, Ender Chest, **Ba Lô 27 ô** ngay lần đầu người chơi đăng nhập sau cập nhật (cũng như khi mở Rương/Shulker/Bundle hoặc nhặt từ đất), đồng thời bồi hoàn **`(3 + cấp cường hóa)` Đá Tinh Luyện + `500 Vault`** mỗi món. Ngoài ra vẫn khóa nâng cấp Forge và ép trần sát thương gốc trong `CombatManager.java`.
3. **Vũ khí 100% rơi độc quyền từ Boss (`1 Boss = 1 Vũ Khí`):**
   - Toàn bộ 12 vũ khí & khiên hoạt động chỉ rơi từ 12 Boss riêng biệt trong `EndlessTraveler_Drops.yml` (mỗi Boss tối đa 1 vũ khí, không bán ở `shop.yml`, không thưởng ở `quests.yml`, không chế tạo trong `RecipeManager.java`).
4. **Chứng Nhận Chương → Trang Sức Đặc Biệt (`et_emblem_chronicle`):**
   - Tụ tập đủ 5 Chứng Nhận Chương I–V (`et_key_twilight`, `et_key_undergarden`, `et_key_aether`, `et_key_cataclysm`, `et_trophy_endless`) hợp thành **`Thánh Ấn Biên Niên Lữ Khách`** (ô `[Huy Hiệu]`) với 3 hiệu ứng đặc biệt.
5. **Boss chỉ xuất hiện ở công trình đã xác minh.** Tắt hoàn toàn `world-boss.enabled: false`.
6. **Lưu ý vận hành offline-mode:** Cài plugin đăng nhập (AuthMe) + phân quyền (LuckPerms) theo `ROADMAP_TAI_HIEN_MODPACK.md` mục 3.

---

## 1. Chẩn đoán ban đầu & trạng thái xử lý

| Vấn đề | Nguyên nhân trước v2.2.1 | Giải pháp đã triển khai ở v2.2.1 | Trạng thái |
|---|---|---|---|
| Vũ khí cuối game dễ kiếm | `shop.yml` bán thẳng `blade_echo`, `greatsword_surtr`, `hammer_mjolnir`, `spear_valkyrie`, `upgrade_stone`; một vũ khí có 2–3 nguồn | Gỡ toàn bộ vũ khí, đá, sách phép, đá triệu hồi khỏi `shop.yml` (còn 9 món); gỡ toàn bộ vũ khí khỏi `quests.yml`; **12 Boss rơi độc quyền 12 vũ khí (1 Boss = 1 món)** | ✅ Đã xử lý |
| Item custom bị chế tạo vanilla | Công thức vanilla chỉ so `Material` (`BLAZE_ROD`, `PAPER`, `EMERALD`, `QUARTZ`...) | Thêm `CustomItemProtectionListener.java` chặn bàn 3×3/2×2, lò nung/lò cao/lò xông/lửa trại, smithing, anvil sacrifice, đá mài, ủ thuốc, composter, dân làng | ✅ Đã xử lý |
| Boss xuất hiện quá nhiều, ngẫu nhiên | `world-boss.enabled: true` (120 phút), `dungeon-boss.respawn-minutes: 30`, khớp từ khóa chung chung | Tắt `world-boss`; `DungeonBossManager.java` dùng bảng cố định **18 Boss ↔ Công trình đã xác minh ↔ Chương**; hồi `360 phút`, tối đa `3` Boss/server, `1` Boss/người, despawn sau `120s`, Đá Triệu Hồi khóa công trình | ✅ Đã xử lý |
| Boss one-hit người chơi | `ignoreArmor=true` (`EchoPulse`, `StarlightBeam`), `BossVisualManager` để nguyên `ATTACK_DAMAGE` trên tay boss, Warden Sonic Boom vanilla, `lightning` gây sát thương thật, Ngũ Hành lên 120% | Bỏ toàn bộ `ignoreArmor=true`; `lightning` → `effect:lightning`; `delay >= 15`; gỡ `ATTACK_DAMAGE`/`ATTACK_SPEED` khỏi vũ khí trên tay Boss; chặn `SONIC_BOOM`; giới hạn Minion ≤ 4; trần Ngũ Hành Boss ≤ 110%; trần ST Boss 35%/50% + `10 tick` hit gap | ✅ Đã xử lý |
| Lệch tài liệu & lỗi nhỏ | Số liệu 15 vs 18 boss, Dị Giới còn sót, `q2b_honey` sai thẻ `</white>`, nhánh phụ mở sẵn | Thống nhất **18 Boss, 16 Chương, 39 Nhiệm Vụ, 85 Oraxen items + `et_guide_book`, 19 Công thức**; sửa `q2b_honey`; thêm `prerequisite-chapter` cho nhánh COMBAT/LEISURE; cập nhật toàn bộ `.md` & Wiki `data.js` | ✅ Đã xử lý |

---

## 2. Thiết kế bậc tiến trình (v2.2.1)

| Bậc | Chương | Giáp tham chiếu | Vũ khí tooltip | Cường hóa tối đa (khóa Java) | Thời gian mục tiêu |
|---|---|---|---|---|---|
| T1 | I (`ch1_origin`) | Sắt (15) | 6,0 | **+2** | 1–2 phút |
| T2 | II, II-B, II-C | Kim cương (20) | 7,0–8,0 | **+3** | 2–3 phút |
| T3 | III (`ch3_undergarden`) | Kim cương | 8,0–9,0 | **+5** | 2–3 phút |
| T4 | IV, IV-B | Netherite (20, toughness 12) | 8,0–11,0 | **+7** | 2–4 phút |
| T5 | V (`ch5_cataclysm`) | Netherite + cường hóa | 12,0 | **+10** | Overlord 5–8 phút |

---

## 3. Vũ khí, Chứng Nhận Chương & Phụ Kiện

### 3.1. Danh sách GIỮ LẠI (12 món = 10 Vũ Khí + 2 Khiên, 100% Boss-Drop-Only: 1 Boss = 1 Món)

| ID | Vai trò | Boss rơi DUY NHẤT (1 Boss = 1 món) | Trước → Sau (Tooltip ST / Tốc độ) | `ATTACK_DAMAGE` / `ATTACK_SPEED` | Kỹ năng (Mana → hiệu ứng) |
|---|---|---|---|---|---|
| `et_blade_origin` | Kiếm T1 | `ET_ForestGuardian` (50%) | 8,5 / 4,0 → **6,0 / 1,6** | 5,0 / −2,4 | Không có |
| `et_blade_twilight` | Kiếm T2 | `ET_TwilightNaga` (35%) | 11,0 / 4,0 → **7,0 / 1,6** | 6,0 / −2,4 | Trảm Mộ Quang: 25 Mana (4s) → 8 ST cung 3 block + Chậm I 1s |
| `et_staff_lich` | Gậy phép duy nhất | `ET_TwilightLich` (35%) | 1,0 / 4,0 → **3,0 / 1,2** | 2,0 / −2,8 | Cầu Tử Linh: 20 Mana (3s) → 9 ST + Héo I 3s |
| `et_scythe_reaper` | Hái hút máu | `ET_CellWarden` (35%) | 15,5 / 4,0 → **8,0 / 1,0** | 7,0 / −3,0 | Huyết Trảm: 35 Mana (5s) → 10 ST AOE, hồi 25% ST gây ra |
| `et_dagger_shadow` | Dao nhanh | `ET_AncientEcho` (35%) | 10,5 / 4,0 → **5,0 / 2,4** | 4,0 / −1,6 | Ảnh Bộ Đột Kích: 25 Mana (4s) → lướt 6 block, tàng hình 3s, đòn kế +50% |
| `et_shield_medusa` | Khiên T3 | `ET_Wroughtnaut` (35%) | – | – | Parry: giảm 85% ST, +15 Mana, phản 4 ST, Chậm III 1,5s |
| `et_trident_aegir` | Đinh ba T4 | `ET_FrostDragon` (35%) | 15,5 / 4,0 → **9,0 / 1,1** | 8,0 / −2,9 | Xoáy Nước: 40 Mana (5s) → kéo + 8 ST + Chậm II 3s (r4) |
| `et_spear_valkyrie` | Thương T4 | `ET_ValkyrieQueen` (35%) | 15,0 / 4,0 → **8,0 / 1,3** | 7,0 / −2,7 | Phóng Thương: 40 Mana (5s) → 12 ST đường thẳng 8 block |
| `et_greatsword_surtr` | Đại kiếm lửa T4 | `ET_FireDragon` (35%) | 17,0 / 4,0 → **10,0 / 1,0** | 9,0 / −3,0 | Sóng Lửa: 45 Mana (6s) → 12 ST + cháy 3s |
| `et_shield_aether` | Khiên T4 | `ET_SunSpirit` (35%) | – | – | Parry: giảm 85% ST, +20 Mana, phản 6 ST |
| `et_hammer_mjolnir` | Búa AOE T4 | `ET_StarlightGolem` (35%) | 16,0 / 4,0 → **11,0 / 0,8** | 10,0 / −3,2 | Sấm Sét: 45 Mana (6s) → 12 ST AOE r5 + choáng 1s |
| `et_greatsword_endless` | Vũ khí cuối T5 | `ET_EndlessOverlord` (40%) | 18,0 / 4,0 → **12,0 / 1,0** | 11,0 / −3,0 | Vô Tận Trảm: 50 Mana (7s) → 18 ST AOE r6, hồi 1 HP/mục tiêu trúng |

*(6 Boss không rơi vũ khí: `ET_HoneyQueen`, `ET_KingSlime`, `ET_SnowQueen`, `ET_ForgottenGuardian`, `ET_PumpkinLord`, `ET_FrostfireLord` — chuyên rơi Đá Tinh Luyện, Sách Phép, Phụ Kiện, Mũ 3D, Ba Lô/Waystone.)*

### 3.2. Danh sách RETIRE (5 món — Giữ Oraxen, gỡ nguồn rơi, ép trần Java)

| ID | Lý do retire | Xử lý đã áp dụng |
|---|---|---|
| `et_blade_echo` | Trùng kiếm & mainhand 2 boss | Gỡ khỏi shop, `q3_echo`, drop & mainhand; ép ST gốc ≤ **9,0** trong Oraxen & `CombatManager.java` |
| `et_gauntlet_titan` | Rơi từ 3 nguồn | Gỡ khỏi shop, `qcf_wroughtnaut`, drop & mainhand; ép ST gốc ≤ **9,0** |
| `et_staff_frost` | Trùng `et_spellbook_frost` | Gỡ khỏi shop, drop & mainhand `ET_SnowQueen`; ép ST gốc ≤ **3,0** |
| `et_staff_snake` | Trùng gậy & sách phép | Gỡ khỏi shop & drop `ET_TwilightNaga`; ép ST gốc ≤ **3,0** |
| `et_staff_anubis` | Trùng gậy & sách phép | Gỡ khỏi shop & drop `ET_SunSpirit`; ép ST gốc ≤ **3,0** |

### 3.3. Chứng Nhận Hoàn Thành Chương → Trang Sức Đặc Biệt (`et_emblem_chronicle`)

- **5 Chứng Nhận Chương tuyến chính (Soulbound):**
  1. Chương I (`q1_guardian`): **`et_key_twilight`** (*Ấn Ký Rừng Mộ Quang*)
  2. Chương II (`q2_snowqueen`): **`et_key_undergarden`** (*Ấn Ký Vườn Địa Hạ*)
  3. Chương III (`q3_echo`): **`et_key_aether`** (*Ấn Ký Không Vực Thiên Cảnh*)
  4. Chương IV (`q4_sunspirit`): **`et_key_cataclysm`** (*Ấn Ký Hư Vô Chi Địa*)
  5. Chương V (`q5_overlord`): **`et_trophy_endless`** (*Huân Chương: Vô Tận Lữ Khách*)
- **Cách hợp thành:** Mở `/et acc` (nút *Hợp Thành Thánh Ấn Biên Niên*) hoặc xếp chữ thập trên Bàn Chế Tạo 3×3 (sau khi hoàn thành `q5_overlord`) để tạo **`Thánh Ấn Biên Niên Lữ Khách` (`et_emblem_chronicle`)** — phụ kiện ô `[Huy Hiệu]` (Soulbound):
  - **Chỉ số:** `+4.0 Máu Tối Đa`, `+1.5 ST`, `+30 Mana`, `+2.0 Mana/giây`, `+15% Phép`, `+15% XP`.
  - **3 Hiệu Ứng Đặc Biệt:**
    1. *Hào Quang Lữ Khách*: phát hạt `END_ROD` & `ENCHANT` hộ thể nhẹ nhàng.
    2. *Bất Diệt Biên Niên* (90s hồi): chặn 1 đòn chí tử, hồi `+6 HP` & `+40 Mana`, ban Hấp Thụ II (8s) + Kháng Cự I (5s) + Tốc Độ I (5s) và đẩy lùi quái xung quanh 5 block.
    3. *Hòa Hợp Ngũ Hành*: miễn bị khắc chế Ngũ Hành (> 100%) khi nhận sát thương từ Boss.

### 3.4. Sách Phép & Phụ Kiện

- **5 Sách Phép (15 phép):** Đã cập nhật chính xác bảng mana, hồi chiêu và sát thương trong `SpellManager.java` (loại bỏ bug đạn tia trúng nhiều lần cùng mục tiêu, `holy_judgement` ×1.5 với undead, `void_hole` kéo + 8 ST trong 3s, `thunder_storm` nảy 3 mục tiêu, `frost_aegis` +6 hấp thụ 8s).
- **Trần Phụ Kiện 4 ô (`AccessoryManager.java`):** Tổng cộng tối đa **≤ +8,0 Máu**, **≤ +3,0 ST**, **≤ +80 Mana**, **≤ +20% Sát thương phép**, **5% hút máu** (tối đa 3,0 HP/đòn).

### 3.5. Lò Rèn (`ForgeManager.java`)

- Gỡ `et_upgrade_stone` khỏi shop và công thức chế tạo; chỉ rơi từ Boss & Quest.
- Mỗi cấp **+4% ST & Phép** (`+10` = `+40%`).
- Trần cấp theo Chương đã mở khóa: **Ch I (+2) · Ch II (+3) · Ch III (+5) · Ch IV (+7) · Ch V (+10)**.
- Bảng đá/tỉ lệ: `+1` (1, 100%), `+2` (1, 100%), `+3` (2, 90%), `+4` (3, 80%), `+5` (4, 70%), `+6` (6, 60%), `+7` (8, 50%), `+8` (10, 40%), `+9` (14, 30%), `+10` (20, 25%).

---

## 4. Bảng ánh xạ Boss ↔ Công trình ↔ Chương (Đã xác minh 18/18 từ Datapack)

| Bậc | Boss cố định | Công trình xác minh | Chương yêu cầu |
|---|---|---|---|
| T1 | `ET_ForestGuardian` | `minecraft:pillager_outpost`, `nova_structures:illager_hideout` | `ch1_origin` |
| T1 | `ET_HoneyQueen` | `terralith:underground/giant_bee_hive`, `minecraft:desert_pyramid` | `ch2b_bumblezone` |
| T2 | `ET_KingSlime` | `terralith:mage_complex` | `ch2_twilight` |
| T2 | `ET_TwilightNaga` | `minecraft:monument` | `ch2_twilight` |
| T2 | `ET_TwilightLich` | `nova_structures:illager_manor` | `ch2_twilight` |
| T2 | `ET_SnowQueen` | `nova_structures:lone_citadel` | `ch2_twilight` |
| T2 | `ET_CellWarden` | `minecraft:mansion` | `ch2c_minecells` |
| T3 | `ET_ForgottenGuardian` | `nova_structures:catacomb`, `nova_structures:undead_crypt` | `ch3_undergarden` |
| T3 | `ET_AncientEcho` | `minecraft:ancient_city`, `nova_structures:catacomb` *(sau `ET_ForgottenGuardian`)* | `ch3_undergarden` |
| T3 | `ET_PumpkinLord` | `incendium:sanctum` | `ch3_undergarden` |
| T3 | `ET_Wroughtnaut` | `structory_towers:sacred_relic_temple` | `ch3_undergarden` |
| T4 | `ET_FireDragon` | `incendium:forbidden_castle` | `ch4_aether` |
| T4 | `ET_FrostDragon` | `terralith:underground/frosted_dungeon`, `nova_structures:stray_fort` | `ch4_aether` |
| T4 | `ET_ValkyrieQueen` | `structory_towers:end/end_tower` | `ch4_aether` |
| T4 | `ET_SunSpirit` | `structory_towers:ancient_temple`, `stellarity:chapel_of_light` | `ch4_aether` |
| T4 | `ET_StarlightGolem` | `nova_structures:end_castle` | `ch4b_starlight` |
| T5 | `ET_FrostfireLord` | `minecraft:fortress`, `incendium:nether_reactor`, `incendium:forbidden_castle` *(sau `ET_FireDragon`)* | `ch5_cataclysm` |
| T5 | `ET_EndlessOverlord` | `nova_structures:end_castle` *(sau `ET_StarlightGolem`)*, `minecraft:end_city` | `ch5_cataclysm` |

> **Cập nhật Bản Đồ Du Hành & Nghi Thức Triệu Hồi:** Đã gỡ toàn bộ Đá Triệu Hồi (`et_summon_*`) khỏi phần thưởng `quests.yml` và đặt `dungeon-boss.auto-spawn-on-enter: false`. Người chơi mua **`Bản Đồ Du Hành Thủ Lĩnh` (`et_boss_map`, `150 Vault`)** tại `/et shop` để dò tọa độ công trình Boss kế tiếp đúng cốt truyện, sau đó vào bên trong công trình mang đủ lễ vật + Mana (chuột phải Bản Đồ hoặc `/et ritual`) để thức tỉnh Boss. `MythicMobsListener` & `QuestManager.syncCompletedBossQuests` đã được vá để ghi nhận đủ Boss & Thành Tựu (bỏ qua minion).

---

## 5. Trạng thái kiểm chứng tự động & in-game

**Kiểm tra tự động (đã chạy trên mã nguồn v2.2.1):**
- [x] `gradlew.bat clean build --no-daemon`: biên dịch & pass toàn bộ JUnit tests (`EndlessTravelerTest`).
- [x] `python EndlessTraveler/tests/validate.py`: pass 0 lỗi (kiểm 85 item Oraxen, 19/19 công thức, 12/12 vũ khí 1 Boss = 1 món, 0 `ignoreArmor=true`, 0 `lightning @`, 0 sync lệch giữa `resources/` và `server-pack/`).
- [x] Kiểm tra JSON hợp lệ của `EndlessTraveler/wiki/data.js`.

**Checklist test trên server thật (dành cho Admin khi deploy `EndlessTraveler-2.2.1.jar`):**
- [ ] Bỏ từng item `et_*` vào bàn chế tạo, lò nung, anvil, dân làng xác nhận đều bị chặn (riêng 5 Chứng Nhận Chương ghép được `et_emblem_chronicle`).
- [ ] Bật `boss-damage-cap.debug-log: true` test 3 bộ giáp (sắt, kim cương, netherite) & Chủng Tộc 16 máu: xác nhận không đòn nào vượt trần 35%/50%.
- [ ] Đeo `et_emblem_chronicle` nhận đòn chí tử để nghiệm thu *Bất Diệt Biên Niên* (90s) và *Hòa Hợp Ngũ Hành*.
- [ ] Xác nhận người chơi cũ vào lại còn nguyên Xu, Mana, nhiệm vụ, phụ kiện, cấp cường hóa, pet.
