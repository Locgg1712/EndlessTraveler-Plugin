# Changelog — EndlessTraveler

Mọi thay đổi đáng chú ý của plugin và server-pack **EndlessTraveler** (Paper 26.3 / Java 25).

---

## [2.4.0] - 2026-12-05

### Mở Rộng Thế Giới Sống Động, Trang Trại 3D Mở Chung & Bảo Vệ Dân Làng Khỏi Kỹ Năng
- **Khám Phá Công Thức Bí Mật & 4 Đại Tiệc 3D Kiểu Bánh Kem (`cooking/hidden_recipes.yml`, `FeastDisplayManager`):**
  - Bổ sung **5 công thức bí mật** chỉ mở khóa khi đạt đồng thời Cooking Level + điều kiện câu cá/nông sản (không tiêu thụ nguyên liệu khi mở khóa): *Bí Mật Ánh Sao*, *Tiệc Mộ Quang Bí Ẩn*, *Đại Tiệc Ngân Hà*, *Long Ngư Vô Vực* và *Salad Ánh Sao*.
  - Riêng **4 món Đại Tiệc Bí Mật 3D** có thể **đặt trực tiếp xuống bàn ăn** (`Shift + Chuột phải` vào mặt trên khối) với **4 phần ăn**, thu nhỏ model theo số phần còn lại và bảo vệ chống nổ/piston.
- **Giá Trưng Bày Cá 3D & 4 Loài Cá Easter Egg 3D (`FishTrophyManager`, `FishTrophyGui`, `fishing/trophy.yml`):**
  - Bổ sung **Giá Trưng Bày Đứng Sàn (`et_fish_trophy_stand`)** & **Treo Tường (`et_fish_trophy_wall`)**, giao diện `/et fish trophy`, giữ nguyên metadata cân nặng/phẩm chất/rarity/người câu.
  - Thêm **4 loài cá Easter Egg 3D** (`et_fish_easter_crown_koi`, `et_fish_easter_lantern_angler`, `et_fish_easter_crystal_octopus`, `et_fish_easter_phoenix_betta`) nâng tổng số loài cá lên **25 loài**.
- **Nông Trại 3D 5 Giai Đoạn (`FarmingManager`, `FarmGui`, `farming/*.yml`):**
  - Thêm **10 giống cây trồng** (`Cà Tím`, `Bắp Cải`, `Ớt Chuông`, `Súp Lơ`, `Dâu Tây` regrow, `Hành Tím`, `Tỏi`, `Hương Thảo`, `Hoa Ánh Sao` ban đêm, `Sen Mộ Quang` thủy sinh) — mỗi giống có đủ **5 model 3D sinh trưởng `s0..s4` (50 model Blockbench)**, **5 bậc phẩm chất** (`WILTED..PERFECT`), **3 loại phân bón**, **4 Máy Tưới 3D** (`Cấp I–IV`) và **Thùng Ủ Phân 3D**, lệnh `/et farm` & `/et admin farm`.
- **Chăn Nuôi 3D & Farm-to-Table (`RanchingManager`, `RanchGui`, `ranching/ranching.yml`):**
  - Hỗ trợ **5 loài gia súc** (`COW`, `SHEEP`, `PIG`, `CHICKEN`, `RABBIT`) tách biệt 100% với **4 Pet (`CompanionManager`)**; **Sổ Đăng Ký Trang Trại (`et_farm_registry`)**, **Máng Thức Ăn Gỗ/Sắt 3D**, **Máng Nước Vật Nuôi 3D**, **3 sản phẩm chăm sóc** (`et_animal_egg`, `et_animal_milk`, `et_animal_wool`), sinh sản có kiểm soát theo chu kỳ 45s (chunk/population cap).
  - Thêm **4 món Farm-to-Table** nâng tổng công thức nấu ăn lên **28**; chương LEISURE **`leisure_farming`** (**6 nhiệm vụ** → tổng **17 Chương / 45 Nhiệm vụ**), tổng **236 vật phẩm Oraxen** & **270 mặt hàng `/et shop`**.
- **Trang Trại & Chăn Nuôi Mở Chung (Không Khóa Chủ Sở Hữu):**
  - Gỡ bỏ toàn bộ khóa chủ sở hữu trên cây trồng, Máy Tưới, Thùng Ủ Phân, Máng Thức Ăn, Máng Nước và vật nuôi đã đăng ký — bất kỳ người chơi nào có quyền `endlesstraveler.farm.*` / `endlesstraveler.ranch.*` đều có thể cùng tưới, bón phân, thu hoạch, nạp/tháo thiết bị, thu sản phẩm và chăm sóc trang trại chung; máng ăn/máng nước & cơ chế sinh sản phục vụ toàn bộ đàn vật nuôi lân cận (giữ nguyên bảo vệ chống nổ/piston/đập khối đỡ & chống dupe SQLite).
- **Bảo Vệ Dân Làng Khỏi Kỹ Năng Vũ Khí, Phép Thuật & Combo (`SpellManager`, `CombatManager`, `OriginManager`):**
  - Miễn nhiễm cho **`Villager` & `WanderingTrader`** (kiểm tra `AbstractVillager` / `EntityType`, không ảnh hưởng `ZombieVillager` hay `Pillager`) trước toàn bộ **14 kỹ năng vũ khí, 15 phép Sách Phép, đạn phép `SmallFireball`, quét lan Combo 3 đòn, Sweep vũ khí custom, đẩy lùi Thánh Ấn Biên Niên và chiêu Chủng Tộc (`Blazeborn`, `Merling`, `Arachnid`)**.
- **Lệnh & Quyền Mới:** `/et admin trophy`, `/et admin recipe-discovery`, `/et admin farm`, `/et admin ranch`, `/et fontsize`, và quyền `endlesstraveler.trophy.*`, `endlesstraveler.farm.*`, `endlesstraveler.ranch.*`.

---

## [2.3.0] - 2026-12-03

### Mở Rộng Toàn Diện Hệ Thống Câu Cá & Nấu Ăn Thực Tế (Fishing & Cooking Expansion)
- **Hệ Thống Câu Cá RPG (`FishingManager`, `FishCodexGui`, `fishing/*.yml`):**
  - Chuyển sang **Weighted Pool Registry** cấu hình 100% bằng YAML (`fishing/rarities.yml`, `fishing/fish.yml`, `fishing/rods.yml`, `fishing/baits.yml`) với **21 loài cá** trải rộng 7 vùng nước (`River`, `Ocean`, `Swamp`, `Cave`, `Nether`, `The End`, `Special`) — bảo toàn nguyên vẹn ID cũ `et_star_fish`, `et_twilight_carp`, `et_abyss_chest` cùng cơ chế chuỗi combo, mưa, May Mắn Của Biển và hệ số ban đêm `×1.5`.
  - **6 Cần Câu RPG có chỉ số thật** (`et_rod_traveler` → `et_rod_void`) ảnh hưởng trọng số cá hiếm, tốc độ cắn câu (trần 35%), kích thước, phẩm chất, chuyên môn vùng nước và **câu cá trong Dung Nham Nether** (`et_rod_starlight`, `et_rod_void`), đi kèm hệ thống **Nâng Cấp Cần Câu 4 nhánh** (`Fortune`, `Precision`, `Swift`, `Specialist`) tại `/et fish rod`.
  - **5 Loại Mồi Câu** (`et_bait_basic`, `et_bait_river`, `et_bait_ocean`, `et_bait_night`, `et_bait_arcane`) tiêu hao từ tay phụ hoặc túi đồ.
  - **Lưu PDC chuẩn** (loài cá, độ hiếm, cân nặng kg, 5 bậc phẩm chất `Poor → Pristine`, cờ `caught_valid` chống lệnh give làm tăng Codex), **Fish Codex GUI (`/et fish`, `/et fish stats`, `/et fish sell`)** bán cá động theo `Cân nặng × Phẩm chất`, lưu SQLite (`player_fishing_stats`, `player_fish_codex`).
- **Hệ Thống Nấu Ăn Tại Trạm Thế Giới (`CookingManager`, `CookingStationManager`, `CookingGui`, `cooking/*.yml`):**
  - Chuyển toàn bộ chế biến sang **3 Trạm Bếp 3D đặt trực tiếp trong thế giới**: **Nồi Nấu Lữ Khách (`et_station_cooking_pot`)**, **Vỉ Nướng Dã Ngoại (`et_station_grill`)** và **Thớt Sơ Chế (`et_station_cutting_board`)** — chế tạo được từ Lv.1 (hoặc mua tại `/et shop`), lưu bền vững SQLite (`et_cooking_stations`), hiển thị 3D qua `ItemDisplay` + hologram tiến trình `TextDisplay`, hoàn trả an toàn trạm & nguyên liệu khi tháo.
  - Quy trình nấu nhiều giai đoạn lấy cảm hứng từ BreweryX (0% cồn/bia/rượu): sơ chế trên Thớt bằng **Dao Bếp (`et_cooking_tool_knife`)** giữ nguyên phẩm chất cá → đặt Nồi/Vỉ lên nguồn nhiệt (`Lửa Nhỏ` / `Lửa Vừa` / `Lửa Cao`) → đổ nước → thả nguyên liệu đúng thứ tự → canh thời gian nấu → khuấy/lật đúng số lần bằng **Muôi Bếp (`et_cooking_tool_ladle`)** → múc thành phẩm bằng Bát.
  - **20 Công Thức** (giữ nguyên 5 món cũ `et_stew_traveler`, `et_honey_cake`, `et_dish_*` + 4 nguyên liệu sơ chế + 11 món ăn mới), **Cooking Level (Lv.1–20)** có diminishing returns theo ngày chống spam XP, **6 bậc Chất Lượng** (`Cháy Khét → Tuyệt Phẩm`), và **6 nhóm Buff Ẩm Thực bền vững qua restart** (`player_food_buffs`: Sinh Tồn, Ma Lực, Chiến Đấu, Linh Hoạt, Khám Phá, Kháng Nguyên Tố — không cộng dồn cùng nhóm, áp trần RPG & tương thích Mũ Đầu Bếp `×1.5`).
  - Nâng cấp `/et cook` thành **Sổ Tay Nấu Ăn (Cookbook)** mở khóa dần theo Cooking Level, bổ sung `/et cooking`, `/et admin fish <reload|give>`, `/et admin cooking <reload|give>`, PlaceholderAPI (`%et_cooking_level%`, `%et_fish_codex%`, `%et_fish_caught%`), và cập nhật nhánh nhiệm vụ `LEISURE` + Shop.
- **Tài Nguyên Oraxen (MIT & CC0-1.0):**
  - Tích hợp 3 model 3D Blockbench trạm bếp & icon món ăn từ **Farmer's Delight** (MIT), 21 texture cá/cần câu/mồi/món ăn từ **Go Fish** (CC0-1.0), giữ nguyên 100% texture cũ không trùng lặp, và bổ sung 6 icon pixel-art 16×16 gốc.

---

## [2.2.1] - 2026-12-02

### Thay Đổi Cân Bằng Lớn (Balance & Progression Overhaul)
- **Vũ Khí 100% Rơi Độc Quyền Từ Boss (1 Boss = 1 Món Duy Nhất):**
  - Gỡ toàn bộ vũ khí, khiên, Sách Phép, Đá Triệu Hồi và Đá Tinh Luyện khỏi `shop.yml` (chỉ giữ 9 mặt hàng tiêu hao/tiện ích/phụ kiện cơ bản) và gỡ toàn bộ vũ khí/khiên khỏi phần thưởng nhiệm vụ `quests.yml`.
  - Phân bổ lại `EndlessTraveler_Drops.yml` sao cho **12 Vũ khí & Khiên 3D hoạt động** rơi độc quyền từ **12 Boss riêng biệt** (mỗi Boss tối đa 1 vũ khí, không trùng lặp nguồn).
  - Cân chỉnh lại `ATTACK_DAMAGE` & `ATTACK_SPEED` trong `endlesstraveler_weapons.yml` theo 5 bậc T1–T5 (`6.0 → 12.0 ST`), đồng thời đồng bộ lại toàn bộ chỉ số 15 phép của 5 Sách Phép và 10 kỹ năng vũ khí trong `SpellManager.java`.
  - **Retire 5 vũ khí dư thừa** (`et_blade_echo`, `et_staff_frost`, `et_staff_snake`, `et_staff_anubis`, `et_gauntlet_titan`): giữ nguyên định nghĩa Oraxen để đồ cũ trong túi người chơi không bị lỗi mồ côi, đồng thời **tự động thu hồi khi người chơi đăng nhập lần đầu / mở rương / nhặt vật phẩm** (`RetiredItemRecallManager`) kèm bồi hoàn `Đá Tinh Luyện Dị Giới` (3 + cấp cường hóa) + `500 Vault` mỗi món.
  - **Khóa trang bị & tiến trình chặt theo Chương cốt truyện:** Siết `ET_HoneyQueen` (`ch2b_bumblezone`) & `ET_KingSlime` (`ch2_twilight`), khóa tự động lại các chương phụ v2.2.0 nếu chưa xong chương tiên quyết, và khóa sát thương/kỹ năng/cường hóa của toàn bộ 12 vũ khí + 5 Sách Phép khi người chơi chưa mở khóa Chương tương ứng.
  - **Ưu tiên Chuột Phải cho khối & thực thể tương tác:** Khi giữ vũ khí kỹ năng, Sách Phép, Sổ Tay, Ba Lô... và chuột phải (không Shift) vào Rương, Bàn Chế Tạo, Lò Nung, Đe, Thùng, Cửa, Dân Làng..., plugin ưu tiên mở giao diện/tương tác vanilla mà không phóng nhầm kỹ năng.
  - **Thu nhỏ phông chữ thông báo Chương & Vùng Đất:** Thêm bộ font tiếng Việt thu gọn trong Oraxen (`endlesstraveler:chapter_title` & `endlesstraveler:region_title`, dùng `compact_title.png` `512×512`) và chuyển thông báo mở khóa Chương trong `QuestManager.java` sang banner gọn (1 banner Chương chính đại diện, mô tả chi tiết hiển thị ở Chat).
  - **Bản Đồ Du Hành Thủ Lĩnh (`et_boss_map`) & Nghi Thức Triệu Hồi tại Công Trình:** Thêm `et_boss_map` vào `shop.yml` (`150 Vault`), dò & ghim tọa độ công trình Boss kế tiếp đúng cốt truyện (`Shift+Chuột phải` đổi mục tiêu); tắt tự động spawn khi đi ngang (`auto-spawn-on-enter: false`), thay bằng nghi thức dâng lễ vật + Mana ngay tại công trình khi chuột phải Bản Đồ (hoặc `/et ritual`). Gỡ toàn bộ `et_summon_*` khỏi phần thưởng `quests.yml`, bổ sung **tự động thu hồi toàn bộ Đá Triệu Hồi cũ (`et_summon_*`)** trong `RetiredItemRecallManager` (đổi sang `1x Bản Đồ Du Hành Thủ Lĩnh + 150 Vault`/viên), và vá `MythicMobsListener.java` / `QuestManager.java` (`syncCompletedBossQuests`) để luôn ghi nhận thành tựu & nhiệm vụ diệt Boss chính xác (bỏ qua minion).
  - **Mở rộng Cửa Hàng (`/et shop`) & Nâng Cấp Câu Cá (`SurvivalManager.java`):** Thêm 9 nguyên liệu nấu ăn (`/et cook`) và giao dịch hải sản (`et_star_fish`, thu mua `et_twilight_carp`) vào `shop.yml` (21 mặt hàng); nâng cấp Câu Cá với **Chuỗi Combo** (`×3/+10%`, `×5/+20%`, `×8/+30%`), bonus **Trời Mưa (`+15%`)** & **May Mắn Của Biển (`+5%/cấp`)** (tổng tối đa `+60%` & giảm `20%` thời gian chờ cắn câu), **Ban Đêm ×1.5 Cá Chép Mộ Quang**, hệ thống **Cân nặng (kg) + Phẩm chất**, thưởng **+Mana / +Vault / +EXP**, và thêm `et_boss_map` vào kho báu Rương Vực Sâu.
  - **Sửa lỗi không bấm được nút Hồi Sinh (Death Screen Zombie Bug):** Chặn `CompanionManager` (Pet Allay hồi máu định kỳ mỗi 1s), `CombatManager`, `SpellManager`, `AccessoryManager` và `OriginManager` không bao giờ gọi `setHealth(...)` khi `player.isDead() || player.getHealth() <= 0.0` (ngăn trường hợp server hồi HP `> 0` cho người chơi đã chết làm nút Hồi Sinh bị kẹt và đăng nhập lại bị hồi sinh tại chỗ).
- **Chứng Nhận Hoàn Thành Chương → Trang Sức Đặc Biệt (`et_emblem_chronicle`):**
  - Thu thập đủ 5 Chứng Nhận hoàn thành Chương I–V (`et_key_twilight`, `et_key_undergarden`, `et_key_aether`, `et_key_cataclysm`, `et_trophy_endless`) cho phép hợp thành **`Thánh Ấn Biên Niên Lữ Khách` (`et_emblem_chronicle`)** qua Bàn Chế Tạo 3×3 (`q5_overlord`) hoặc trực tiếp trong `/et acc`.
  - Trang bị vào ô Huy Hiệu mang lại 3 hiệu ứng đặc biệt: **Hào Quang Lữ Khách** (hạt tinh tú hộ thể), **Bất Diệt Biên Niên** (90s hồi chiêu chặn đòn chí tử, hồi `+6 HP` & `+40 Mana`, Hấp Thụ II, Kháng Cự I, đẩy lùi địch) và **Hòa Hợp Ngũ Hành** (miễn bị khắc chế Ngũ Hành khi nhận ST từ Boss).
- **Chống One-Hit & Boss Chỉ Xuất Hiện Ở Công Trình:**
  - Tắt hoàn toàn World Boss ngẫu nhiên (`world-boss.enabled: false`) và chuyển `qcs_worldboss` sang `KILL_MYTHIC_BOSS` (hạ 3 Thủ Lĩnh công trình).
  - `DungeonBossManager.java` dùng bảng ánh xạ **18 Boss ↔ Công trình đã xác minh ↔ Chương yêu cầu**, hỗ trợ spawn tuần tự, hồi sinh `360 phút` (6 giờ), khóa 1 Boss/công trình, tối đa 1 Boss/người chơi & 3 Boss/server, tự despawn sau `120s` khi không có người, và khóa **Đá Triệu Hồi** chỉ kích hoạt được bên trong công trình tương ứng.
  - Sửa toàn bộ `EndlessTraveler_Bosses.yml`, `EndlessTraveler_Skills.yml` và `EndlessTraveler_Items.yml`: bỏ 100% `ignoreArmor=true`, đổi `lightning` thành `effect:lightning`, đặt `delay >= 15 tick` báo hiệu, gỡ `THORNS:3` khỏi giáp Overlord, gỡ `ATTACK_DAMAGE`/`ATTACK_SPEED` khỏi vũ khí cầm tay của Boss trong `BossVisualManager.java`, chặn Vanilla Warden Sonic Boom, giới hạn **Minion ≤ 4**, giới hạn hệ số Ngũ Hành Boss ≤ `110%`, và áp trần sát thương `35%` (đánh thường) / `50%` (skill) với `10 tick` giãn cách giữa các đòn.
- **Lò Rèn, Phụ Kiện & Bảo Vệ Vật Phẩm Custom:**
  - `ForgeManager.java`: đổi cộng thẳng thành `+4%/cấp` (`+40%` ở `+10`), áp bảng đá `1..20` & tỉ lệ `100%..25%`, khóa trần cấp theo Chương (`Ch I +2 · Ch II +3 · Ch III +5 · Ch IV +7 · Ch V +10`).
  - `AccessoryManager.java`: áp trần cứng tổng 4 ô Phụ Kiện (`+8 HP`, `+3 ST`, `+80 Mana`, `+20% Phép`, `5% Hút máu`).
  - Thêm `CustomItemProtectionListener.java`: chặn triệt để việc dùng item `et_*` vào bàn chế tạo vanilla, lò nung/lò cao/lò xông/lửa trại, bàn rèn, anvil sacrifice, đá mài, ủ thuốc, composter và giao dịch dân làng.

---

## [2.2.0] - 2026-12-01

### Đã Sửa (Fixed)
- **Sửa triệt để lỗi Đảo Rồng bị đẩy cao chồng khối, mất Rồng & Watchdog đơ 10s/15s khi thức dậy từ Hibernation:**
  - Vá `Incendium_Legacy_v5.5.4+26.3.zip`: hoãn `forceload add 0 0` trong `technical/load.mcfunction` sang `schedule ... 100t` (`technical/deferred_forceload.mcfunction`), loại bỏ lỗi đơ main thread 10s tại `(0,0)` Overworld lúc người chơi kết nối.
  - Vá `Stellarity-6.0.1.zip`: chỉ chạy kiểm tra `the_end` & `exit_portal/replace` khi thực sự có người chơi trong `minecraft:the_end` và cả 4 chunk `(-1,-1)..(0,0)` đã nạp; giữ nguyên khối chặn `(0, 255, 0) dirt` trong `butcher/kill.mcfunction` để `EndDragonFight` của Paper không bao giờ đóng cổng đè lên bàn thờ; nâng cấp `_cmd/fix_dragon_altar` và thêm `_cmd/awaken_first_dragon`.
  - Thêm `EndDragonFixManager.java` và lệnh `/et admin fixend [awaken]`: nạp chunk bất đồng bộ qua Paper `getChunkAtAsync`, tự phát hiện & dọn cổng Vanilla bị đẩy lên `Y = 65+` và tự thức tỉnh Hắc Long Stellarity ở lần đặt chân vào End đầu tiên.
- **Tối ưu CPU & Packet cho server host yếu (FMCS):** Giảm tải các vòng lặp trong `SpellManager` (cache ActionBar khi Mana đầy), `AccessoryManager` (Đai Đèn `10L`), `CompanionManager` (chỉ cập nhật tên Pet khi đổi HP/cấp) và `DungeonBossManager` (`60L` + kiểm tra `isChunkLoaded`).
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
