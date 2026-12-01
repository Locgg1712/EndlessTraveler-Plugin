# LỘ TRÌNH & QUY TẮC TÁI HIỆN MODPACK **VÔ TẬN LỮ KHÁCH (EndlessTraveler)** TRÊN PAPER 26.3

> Tài liệu chuẩn hóa quy trình phát triển, quy tắc đóng gói, quy tắc copy lên server và checklist kiểm thử để từng bước tái hiện gần như hoàn chỉnh trải nghiệm modpack **无际旅人 / EpochRealms** thành hệ sinh thái Plugin Paper 26.3 thuần (người chơi Vanilla & Offline-Mode vào thẳng không cần cài mod).

---

## 1. Tổng quan hiện trạng (v1.0) & Mục tiêu (v2.0 – v3.0)

### Đã hoàn thiện ở bản v2.0.0 (Cập nhật từ v1.0)
- **Lõi plugin `EndlessTraveler-2.0.0.jar` (Java 25 / Paper 26.3 API):**
  - **Thanh Mana HUD Độc Lập:** Mặc định bật thanh Mana ngoài màn hình (`actionbar-hud-default: true`) và **chỉ hiển thị duy nhất thanh Mana** gọn đẹp trên ActionBar (`/et hud` hoặc nút trong Sổ Tay để bật/tắt).
  - **Sổ Tay Lữ Khách (`/et`), 15 Chương nhiệm vụ cây phụ thuộc (`prerequisite-quests`)** qua 3 nhánh: Tuyến Chính 8 Chương (*Khởi Đầu, Rừng Mộ Quang, Thế Giới Mật Ngọt, Hầm Ngục Tế Bào, Vườn Địa Hạ, Thiên Cảnh, Phồn Tinh Điểm Đăng, Hư Vô Chi Địa*), Chiến Đấu Phiên (*Khảo Nghiệm, Khúc Ca Băng Hỏa, Trấn Áp Dị Giới*), Lưu Thủy Chi Âm (*Sinh Tồn, Câu Cá, Mỹ Thực & Thần Nông, Bạn Đồng Hành*).
  - **Sách Phép Đa Kỹ Năng (5 Sách x 3 Phép):** Shift + Chuột phải để đổi phép, Chuột phải để thi triển (Hỏa, Băng, Lôi, Hư Không, Thánh Quang).
  - **Chiến Đấu Combo 3 Đòn & Phản Đòn Khiên:** Combo chém ngang -> chém chéo -> xoay AOE sweep, phản đòn khiên hồi Mana, hút máu từ Nhẫn Huyết Nguyệt.
  - **Khoang Phụ Kiện (`/et accessories` / `/et acc`):** 4 ô Curios (Nhẫn, Dây Chuyền, Đai Đèn phát sáng quanh người chơi, Huy Hiệu) tự cộng `Attribute`.
  - **Lò Rèn Cường Hóa (`/et forge`):** Nâng cấp vũ khí/Sách Phép từ `+1` đến `+10` bằng Đá Tinh Luyện + Vault/Xu.
  - **Câu Cá Mở Rộng, Thảo Dược, Nồi Nấu (`/et cook`), Bạn Đồng Hành (`/et pet`), Tên Vùng Đất (`/et regiontitle`), World Boss Timer (`/et admin worldboss`) & Bảng Xếp Hạng (`/et top`).**
- **Tích hợp Oraxen & MythicMobs Free (100% Offline-Mode Safe):**
  - 65 vật phẩm Oraxen + 65 texture `32x32` chuẩn mipmap + 8 model 3D Vương Miện/Mặt Nạ Boss.
  - 15 Boss + 5 quái tinh nhuệ dùng Mob Vanilla + Scale + Giáp màu + Model 3D Oraxen (tuyệt đối không dùng `Type: PLAYER`).
- **Hạ tầng server miễn phí trên Paper 26.3:**
  - `VaultUnlocked`, `EssentialsX`, `MythicMobs Free`, `PlaceholderAPI`, `Multiverse-Core`, `Chunky`, `SkinsRestorer` + 4 Datapack 26.3 (`Terralith`, `Incendium`, `Nullscape`, `Dungeons and Taverns`).

### Mục tiêu v2.0 – v3.0 (Tái hiện sâu toàn bộ modpack)
Đạt mức **70% – 85% trải nghiệm nội dung & cảm giác RPG** của modpack gốc hoàn toàn bằng Vanilla Client + Resource Pack + Datapack + Plugin Paper 26.3.

---

## 2. Lộ trình triển khai 5 Giai đoạn (Phases 1 – 5)

### Phase 1: Ổn định lõi 26.3 & Trải nghiệm nền (Ưu tiên cao nhất)
1. **Fix Resource Pack Oraxen trên Minecraft 26.3 (Vulkan/SPIR-V):**
   - MC 26.3 chuyển sang pipeline shader mới; các shader OpenGL cũ (`*.vsh`, `*.fsh`) trong pack Oraxen khiến client báo lỗi `SPIR-V requires location` và văng toàn bộ Resource Pack.
   - Bắt buộc cấu hình loại trừ shader trong `Oraxen/settings.yml`.
2. **Dịch chuyển Dị Giới an toàn tuyệt đối:**
   - Tự tìm mặt đất vững (`findSafeLocation`) cho Overworld / Nether / The End, tự tạo bệ an toàn nếu là hư không/dung nham, không cấp `SLOW_FALLING` ngay lúc dịch chuyển để tránh bị Paper kick `Hoạt động bay không được bật`.
3. **Ẩn HUD ActionBar mặc định:**
   - Tích hợp thông tin Chương / Mana / Xu vào bên trong **Sổ Tay Lữ Khách** (`actionbar-hud-default: false`), chỉ hiện ActionBar thoáng qua khi tung chiêu hoặc bật thủ công bằng `/et hud`.
4. **Tối ưu RAM cho Host nhỏ (1.7 GB – 4 GB):**
   - Chỉ tạo thêm thế giới Multiverse khi server có từ **4 GB RAM trở lên**; với host ~1.7 GB RAM, dùng `world`, `world_nether`, `world_the_end` + Pre-gen bằng `Chunky` (`radius 1500`).

### Phase 2: Mở rộng đầy đủ Cốt Truyện theo `ftbquests` gốc
Đối chiếu trực tiếp từ `overrides/config/ftbquests/quests/` để bổ sung vào `quests.yml`:
1. **Thêm các Chương còn thiếu của modpack gốc:**
   - **《甜蜜世界》 Thế Giới Mật Ngọt:** Chuỗi nhiệm vụ ong, mật, bánh ngọt, Boss Ong Chúa (`ET_HoneyQueen` - `BEE` scale 3.5x).
   - **《我的细胞》 Hầm Ngục Tế Bào (Mine Cells):** Cơ chế chuỗi cửa ải/đếm wave trong hầm ngục, Boss *Conjunctivius* / *The Concierge* (`ET_CellWarden`).
   - **《冰火之歌》 Khúc Ca Băng Hỏa:** Chuỗi săn Rồng Băng & Rồng Lửa (dùng `PHANTOM` / `BLAZE` / `ENDER_DRAGON` mini hoặc ArmorStand/DisplayEntity 3D Oraxen).
   - **《繁星点灯》 & 《汇流来世》:** Chuỗi nhiệm vụ nâng cấp trang bị cuối game & thử thách đa Boss.
2. **Nhiệm vụ dạng Cây Phụ Thuộc (Dependency Tree):**
   - Nâng cấp `Quest` record thêm `prerequisite-quests: [...]` để hiển thị trạng thái **Khóa / Đang làm / Hoàn thành / Đã nhận** đúng theo nhánh giống FTB Quests.
3. **Hộp thoại NPC & Lore Sổ Tay:**
   - Thêm mô tả cốt truyện ngắn khi mở từng chương và lệnh triệu hồi NPC Hướng Dẫn Viên (hoặc tích hợp `Citizens` / Interaction Entity).

### Phase 3: Hệ thống Chiến Đấu & Phép Thuật Chuyên Sâu
1. **Sách Phép Đa Kỹ Năng (thay thế *Iron's Spellbooks*):**
   - Tạo item `et_spellbook_*` (Hỏa, Băng, Lôi, Hắc Ám, Thánh Quang) có cơ chế **Shift + Chuột phải để đổi phép** (3–4 phép trong 1 sách) và **Chuột phải để thi triển**.
   - Thêm hệ thống **Scroll / Rune** khảm vào Sách Phép tại GUI Bàn Phù Phép.
2. **Cơ chế Đánh Combo & Phản Đòn (gần giống *Better Combat*):**
   - Lắng nghe `EntityDamageByEntityEvent` + `PlayerInteractEvent`: thêm chuỗi 3 đòn đánh (chém ngang -> chém chéo -> xoay vòng AOE sweep) theo tốc độ đánh của từng loại vũ khí (`Scythe`, `Spear`, `Greatsword`, `Twinblade`).
   - Thêm hiệu ứng particle đường kiếm (`SWEEP_ATTACK`, `CRIT`, `END_ROD`) và âm thanh chém nặng.
3. **Hệ thống Phụ Kiện / Trang Sức (thay thế *Curios API*):**
   - Tạo GUI **Khoang Phụ Kiện (`/et accessories` hoặc nút trong Sổ Tay)** gồm 4 ô: *Nhẫn, Dây Chuyền, Đai Đèn (Belt Lantern), Huy Hiệu*.
   - Vật phẩm gắn vào ô này tự cộng chỉ số `Attribute` (`MAX_HEALTH`, `ATTACK_DAMAGE`, `MOVEMENT_SPEED`, hồi Mana) hoặc phát sáng quanh người chơi (*Đèn Đeo Thắt Lưng*).
4. **Cường Hóa & Tinh Luyện Trang Bị:**
   - Dùng `et_upgrade_stone` + Tiền Vault/Xu Lữ Khách tại GUI **Lò Rèn Lữ Khách** để nâng cấp vũ khí từ `+1` đến `+10` (lưu cấp cường hóa vào `PersistentDataContainer`, tăng sát thương và đổi tên màu).

### Phase 4: Hệ thống Sinh Tồn, Đời Sống & Đồng Hành
1. **Câu Cá Mở Rộng (`垂钓の时光`):**
   - Khi câu trúng cá (`PlayerFishEvent`), có tỉ lệ rớt cá tùy chỉnh Oraxen (*Cá Ánh Sao, Cá Mộ Quang, Rương Kho Báu Vực Sâu*) theo từng Biome/Thế giới.
2. **Ẩm Thực & Thảo Dược (`美食の回味` & `现代の神农氏`):**
   - Thu thập thảo dược khi phá cỏ/lá (`BlockBreakEvent` tỉ lệ rớt `et_herb_vital`), chế tạo món ăn trong GUI **Nồi Nấu Lữ Khách** cho buff dài hạn (10–15 phút).
3. **Bạn Đồng Hành (thay thế *Touhou Little Maid* ở mức Vanilla-safe):**
   - Hệ thống Pet đồng hành (Allay / Wolf / Fox hoặc DisplayEntity bay theo) hỗ trợ nhặt đồ, hồi máu nhẹ hoặc bắn tia phép phụ trợ, nâng cấp bằng bánh mật/xu.

### Phase 5: Thế Giới, Hầm Ngục & Sự Kiện Server
1. **Tự động nhận diện Công Trình & Sinh Boss Thế Giới:**
   - Lắng nghe sự kiện khám phá cấu trúc/biome của `Terralith` / `Dungeons and Taverns` để thông báo **Tên Vùng Đất** (kiểu *Traveler's Titles*) bằng Title nhẹ nhàng không gây rối ActionBar.
   - Thêm **World Boss Timer** (mỗi 2–3 giờ xuất hiện 1 Boss ngẫu nhiên tại tọa độ thông báo cho cả server cùng săn).
2. **Bảng Xếp Hạng & Bảo Vệ Lãnh Thổ:**
   - Tích hợp tab **Bảng Xếp Hạng** trong Sổ Tay (Top Săn Boss, Top Nhiệm Vụ, Top Xu).

---

## 3. Quy Tắc Chuẩn Hóa & Quy Tắc Copy / Deploy (BẮT BUỘC TUÂN THỦ)

### 3.1. Quy tắc đồng bộ mã nguồn & server pack
- Mọi chỉnh sửa file cấu hình mặc định (`config.yml`, `messages.yml`, `quests.yml`, `shop.yml`, `realms.yml`, `bosses.yml`) **BẮT BUỘC sửa đồng bộ ở cả 2 nơi**:
  1. `EndlessTraveler/plugin-source/src/main/resources/` (để đóng gói vào `.jar`)
  2. `EndlessTraveler/server-pack/plugins/EndlessTraveler/` (để copy thẳng lên server)
- Sau khi sửa code Java hoặc file trong `resources/`, **luôn build lại `.jar`** rồi copy `EndlessTraveler/plugin-source/build/libs/EndlessTraveler-1.0.0.jar` đè vào `EndlessTraveler/server-pack/plugins/EndlessTraveler-1.0.0.jar`.

### 3.2. Quy tắc Oraxen trên Paper 26.3
1. **Loại bỏ Shader cũ:** MC 26.3 dùng Vulkan/SPIR-V, không chạy shader OpenGL cũ từ Oraxen `1.217.0`. Trong `plugins/Oraxen/settings.yml`:
   - Dưới `Pack.generation`: `excluded_file_extensions: ["vsh", "fsh", "glsl"]`
   - Dưới `CustomArmor.shader_settings`: `generate_shader_compatible_armor: false` và `generate_armor_shader_files: false`
   - Dưới `Pack.import`: `remove_core_shaders_from_imported_packs: true`
   - Nếu đang dùng Oraxen `1.221+` thì dùng tên key dạng `excluded-file-extensions` và `pack.import.exclude: ['**/shaders/**']`.
2. **Xóa 13 file item mẫu của Oraxen** trong `plugins/Oraxen/items/` (`armors.yml`, `blocks.yml`, `crystalmush.yml`, `flowers.yml`, `furniture.yml`, `guis.yml`, `hats.yml`, `items.yml`, `mystical.yml`, `plants.yml`, `skins.yml`, `tools.yml`, `weapons.yml`), chỉ giữ lại các file `endlesstraveler_*.yml`.
3. **Chuẩn texture PNG:** Kích thước texture nên là lũy thừa của 2 (`16x16`, `32x32`, `64x64`) để không làm giảm mipmap atlas (`limits mip level`). Nếu có ảnh `34x34` nên resize về `32x32` ở bản cập nhật sau.
4. **Chuẩn Material & Attribute 26.3:** Không dùng tên cũ như `GENERIC_ATTACK_DAMAGE` hay `SCUTE` — dùng `ATTACK_DAMAGE` và `TURTLE_SCUTE`.
5. **Quy tắc Copy lên Web Panel (FreeMCServer / Pterodactyl):** Không kéo thả lẻ tẻ hàng chục file PNG dễ sót thư mục con; hãy **nén thành file `.zip`** -> Upload vào `/plugins/` -> **Unarchive** -> xóa file `.zip`.

### 3.3. Quy tắc MythicMobs Free (100% Offline-Mode Safe)
1. **CẤM TUYỆT ĐỐI:** Không bao giờ dùng `Type: PLAYER`, `Disguise: PLAYER`, hay `PlayerHead` theo tên tài khoản trong bất kỳ file nào của `MythicMobs/`.
2. **Chỉ dùng Mechanics bản Free:** Không dùng skill/mechanic chỉ có ở bản Premium.
3. **Bảng rơi đồ đặt đúng thư mục:** Luôn đặt trong `plugins/MythicMobs/DropTables/` (KHÔNG dùng `Drops/`).
4. **Cú pháp lệnh DropTables 5.14:** Luôn dùng `cmd{cmd="..."}` (KHÔNG viết tắt `c=`, vì `c=` bị hiểu thành `condition`).

### 3.4. Quy tắc Datapack Địa Hình & Thế Giới
1. Tất cả datapack (`.zip`) phải nằm trong **`<root_server>/world/datapacks/`** (giữ nguyên `.zip`, không giải nén).
2. Muốn thấy địa hình mới ngay tại Spawn, phải đặt datapack vào `world/datapacks/` **trước khi tạo world lần đầu** (hoặc xóa `world`, `world_nether`, `world_the_end` để tạo lại, hoặc đi ra vùng chunk mới chưa từng load).
3. Kiểm tra bằng lệnh `/datapack list` (phải thấy `[file/Terralith...]`, `[file/Incendium...]`, `[file/Nullscape...]`, `[file/Dungeons and Taverns...]`).

### 3.5. Quy tắc Bản Quyền
- Chỉ sử dụng tài nguyên **CC0 / MIT / tự vẽ** hoặc plugin **miễn phí / mã nguồn mở**. Tuyệt đối không đưa file `.jar` trả phí (như Oraxen) vào gói chia sẻ công khai; người vận hành server tự đặt file `Oraxen.jar` bản quyền của mình vào `plugins/`.

---

## 4. Quy Trình Thực Hiện Mỗi Bản Cập Nhật (Dev -> Build -> Deploy)

### Bước 1: Code & Cập nhật Config
- Sửa Java trong `EndlessTraveler/plugin-source/src/main/java/vn/endlesstraveler/`.
- Cập nhật YAML trong `plugin-source/src/main/resources/` và đồng bộ sang `server-pack/plugins/EndlessTraveler/`.
- Nếu thêm item Oraxen mới -> thêm ảnh `.png` vào `server-pack/plugins/Oraxen/pack/textures/endlesstraveler/...` và khai báo trong `server-pack/plugins/Oraxen/items/endlesstraveler_*.yml`.

### Bước 2: Build bằng JDK 25 & Gradle
```powershell
$env:JAVA_HOME = "C:\Users\Admin\.jdks\temurin-25"
cd "EndlessTraveler\plugin-source"
C:\Users\Admin\.gradle\portable-9.9.3\bin\gradle.bat build --no-daemon
Copy-Item -LiteralPath ".\build\libs\EndlessTraveler-2.0.0.jar" -Destination "..\server-pack\plugins\EndlessTraveler-2.0.0.jar" -Force
```

### Bước 3: Chạy kiểm tra tự động trước khi up server
- Parse toàn bộ file `.yml` và `.json` (0 lỗi cú pháp).
- Kiểm tra chéo 100% ID giữa `quests.yml` / `shop.yml` / `realms.yml` / `bosses.yml` ↔ `Oraxen/items/` ↔ `MythicMobs/Mobs/`.
- Kiểm tra file PNG tồn tại đúng đường dẫn và có header PNG hợp lệ.
- Quét toàn bộ thư mục `MythicMobs/` đảm bảo 0 dòng `Type: PLAYER` / `Disguise: PLAYER`.

### Bước 4: Đẩy lên Server & Reload
- Upload file `.jar` + nén `.zip` các thư mục config thay đổi -> giải nén vào `/plugins/`.
- Trên Console chạy đúng thứ tự:
  ```text
  /oraxen reload all
  /mm reload
  /et admin reload
  ```

---

## 5. Bộ Checklist Kiểm Thử (In-Game QA Checklist)

Mỗi khi cập nhật lên server test, tick đủ toàn bộ các mục dưới đây trước khi mở cho người chơi:

- [ ] **Khởi động & Plugin:** `/plugins` hiển thị xanh toàn bộ (`EndlessTraveler`, `Oraxen`, `MythicMobs`, `VaultUnlocked`, `Essentials`, `PlaceholderAPI`, `SkinsRestorer`).
- [ ] **Console sạch:** Không có `ERROR`, không có `Configuration Error` từ MythicMobs, Oraxen báo `No broken models or textures` và upload pack thành công.
- [ ] **Resource Pack Client (MC 26.3):** Client offline/crack vào server chấp nhận pack **không bị crash/rollback shader**, cầm `/et admin give <tên> et_blade_twilight 1` và `et_crown_overlord 1` thấy đúng hình ảnh & model 3D.
- [ ] **Datapack Địa Hình:** Chạy `/datapack list` thấy đủ 4 datapack đang bật; thử `/locate biome terralith:sakura_grove` (hoặc bay ra chunk mới) thấy biome & cấu trúc mới.
- [ ] **HUD & Sổ Tay:** Vào game không bị thanh ActionBar che màn hình; chuột phải `et_handbook` hoặc gõ `/et` mở đúng GUI 4 mục; gõ `/et hud` bật/tắt HUD hoạt động bình thường.
- [ ] **Dị Giới (Realms):** Thử mở khóa và dịch chuyển vào đủ 4 Dị Giới (`twilight`, `undergarden`, `aether`, `cataclysm`) — **không bị rơi xuống void, không bị kẹt trong block, không bị kick bay (`Hoạt động bay không được bật`)**.
- [ ] **Boss MythicMobs & Drop:** Triệu hồi thử `/et admin summon ET_ForestGuardian` và `ET_EndlessOverlord` — Boss hiển thị BossBar, đội vương miện 3D + cầm vũ khí Oraxen, dùng skill không lỗi console, hạ Boss cộng đúng tiến độ nhiệm vụ + rơi đồ + thưởng Xu/Tiền Vault.
- [ ] **Kinh tế & Lưu dữ liệu:** Mua/bán 1 món trong Cửa Hàng (`/et shop`), thoát game vào lại xác nhận số Xu, Mana, Danh hiệu và Nhiệm vụ vẫn được giữ nguyên trong `data.db`.
