# Hướng Dẫn Cài Đặt Server Pack — EndlessTraveler (Vô Tận Lữ Khách) v2.2.0 cho Paper 26.3

Gói server này được xây dựng riêng cho **PaperMC 26.3 (Java 25)**, kết hợp **Oraxen 1.221.0**, **MythicMobs Free 5.14.0**, **EssentialsX + VaultUnlocked**, **PlaceholderAPI**, **Chunky**, **SkinsRestorer**, cùng bộ **10 Datapack địa hình & hầm ngục chuẩn MC 26.3**.

---

## 1. Yêu cầu hệ thống
- **Java 25 (JDK/JRE 25 LTS):** Paper 26.3 bắt buộc chạy trên Java 25.
- **Paper 26.3:** Tải file `paper-26.3-*.jar` mới nhất từ [papermc.io/downloads](https://papermc.io/downloads).

---

## 2. Danh sách Plugin & Datapack đã tải sẵn

### Trong `server-pack/plugins/`:
1. `EndlessTraveler-2.2.0.jar` — Plugin RPG cốt truyện chính (Sổ Tay Lữ Khách & Cẩm Nang 10 Trang Soulbound, **9 Chủng Tộc Origins (`Shift+F`)**, **5 Hệ Ngũ Hành MU + Ngọc Luân Hồi**, Bảng Tiến Trình `/et progress`, Ba Lô 27 ô `/et bp`, Waystones `/et ws`, 16 Chương / 39 Nhiệm vụ, Thanh Mana 8 vạch nhỏ gọn, 5 Sách Phép đa kỹ năng, Combo 3 đòn & Phản đòn Medusa/Aether, Khoang Phụ Kiện 4 ô + Đai Đèn phát sáng, Lò Rèn `+1~+10`, Nồi Nấu 5 món, Bạn Đồng Hành Pet mua bằng tiền + Máu + Cooldown 120s, Tên Biome hiện 1 lần, Tự Động Gọi Boss Hầm Ngục, World Boss, Bảng Xếp Hạng, SQLite, PlaceholderAPI).
2. `MythicMobs-5.14.0.jar` — Bản Free (18 Boss cốt truyện + 6 quái tinh nhuệ + BossBar + Skill).
3. `VaultUnlocked-2.20.3.jar` — API Kinh tế tương thích Vault cho Paper 26.3.
4. `EssentialsX-2.22.0.jar` — Cung cấp hệ thống tiền tệ cho Vault & các lệnh cơ bản (`/bal`, `/pay`, `/spawn`, `/home`...).
5. `PlaceholderAPI-2.12.3.jar` — Hỗ trợ placeholder `%et_chapter%`, `%et_title%`, `%et_coins%`, `%et_mana%`, `%et_bosses_slain%`...
6. `Multiverse-Core-5.8.2.jar` — Quản lý đa thế giới (tùy chọn).
7. `Chunky-Paper-1.5.66.jar` — Pre-gen map trước để chống tụt TPS.
8. `SkinsRestorer.jar` — Khôi phục skin người chơi khi server chạy chế độ `online-mode=false`.
9. **[Chỉ giữ 1 file Oraxen]** Dùng duy nhất **`oraxen-1.221.0.jar`** (tương thích Paper 26.3). Bộ cấu hình chống xung đột pack (`settings.yml`, `font.yml`, `sounds.yml`, `hud.yml`) và bitmap font `endlesstraveler:mana_hud` đã chuẩn bị sẵn trong `plugins/Oraxen/`.

### Trong `server-pack/datapacks/` (10 gói sạch, 0 xung đột worldgen MC 26.3):
1. `Terralith_v2.6.5+26.3.zip` — Mở rộng hơn 95 Biome tuyệt đẹp cho **Overworld**.
2. `Incendium_Legacy_v5.5.4+26.3.zip` — Mở rộng **The Nether** cùng các thành trì Boss hùng vĩ.
3. `Stellarity-6.0.1.zip` — Đại tu **The End** *(đã vá triệt để lỗi cú pháp `conditions.mcfunction` không triệu hồi được Rồng Ender + tránh cổng đè bàn thờ + bổ sung `/function stellarity:_cmd/fix_dragon_altar`)*.
4. `Dungeons and Taverns v6.2.0.zip` + 5 bản Overhaul (`Woodland Mansion`, `Pillager Outpost`, `Nether Fortress`, `Ocean Monument`, `Desert Temple`).
5. `Structory_Towers_v1.0.19+26.3.zip` — Tháp cổ trên toàn thế giới (bao gồm Tháp End).

---

## 3. Khắc phục lỗi mất Skin Boss trên Server `online-mode=false` (Crack / Offline)
Vì dùng **MythicMobs Free** và server tắt xác thực Mojang (`online-mode=false`), nếu dùng `Type: PLAYER` hoặc `PlayerHead` thì người chơi sẽ bị lỗi skin Steve/Alex.
Gói này xử lý triệt để bằng 2 lớp:
1. **100% Boss dùng Mob Vanilla đặc trưng + Scale (`1.25x – 2.60x`) + Giáp màu + Aura Particle** (tuyệt đối không dùng `Type: PLAYER`).
2. **Model 3D Vương Miện / Mặt Nạ / Hào Quang & Vũ Khí qua Oraxen Resource Pack:** `BossVisualManager` trong `EndlessTraveler` tự động đội Model 3D Vương Miện & Vũ Khí Oraxen lên Boss ngay khi Boss xuất hiện. Resource Pack gửi trực tiếp từ server nên **cả người chơi bản quyền lẫn không bản quyền đều thấy ngoại hình Boss đầy đủ**!
3. **SkinsRestorer** lo phần skin của người chơi khi `online-mode=false`.

---

## 4. Các bước cài đặt nhanh
1. Tạo thư mục server mới, đặt file `paper-26.3.jar` vào cùng file khởi động `start.bat` chạy bằng **Java 25**.
2. Copy toàn bộ nội dung trong `server-pack/plugins/` vào thư mục `plugins/` của server (**chỉ giữ `oraxen-1.221.0.jar`**, và trong `plugins/Oraxen/items/` chỉ giữ lại các file `endlesstraveler_*.yml`).
3. Khởi động server lần 1 cho tạo thế giới `world`, sau đó dừng server (`/stop`).
4. Copy toàn bộ **10 file `.zip`** trong `server-pack/datapacks/` vào `world/datapacks/`.
   - *(Nếu nâng cấp từ bản cũ từng cài các datapack gây phẳng map: hãy xóa toàn bộ file cũ trong `world/datapacks/` và xóa `world`, `world_nether`, `world_the_end` cũ để sinh địa hình mới sạch sẽ).*
5. Mở `server.properties`:
   - Đặt `online-mode=false` (nếu chạy server offline/crack).
   - Để Client tự động nhận Resource Pack cho **The End (Stellarity 6.0.1)** bên cạnh Oraxen Pack (`layer: "endlesstraveler"`):
     ```properties
     resource-pack=https://cdn.modrinth.com/data/NfszI0rL/versions/MoI9vgc3/Stellarity-6.0.1-RP.zip
     resource-pack-sha1=1090b211bb353257d0a1d555939df88e1e069828
     require-resource-pack=true
     ```
   - *(Hoặc đặt `require-resource-pack=false` và hướng dẫn người chơi tự chép `server-pack/client-resourcepacks/Stellarity-6.0.1-RP.zip` vào `.minecraft/resourcepacks/`).*
6. Mở lại server và chạy các lệnh sau (từ Console hoặc OP):
   ```text
   /oraxen reload all
   /mm reload
   /et admin reload
   ```
7. Nếu `world_the_end` cũ từng bị cổng vanilla đè lên Bàn Thờ Rồng Ender trước khi cập nhật gói vá `Stellarity-6.0.1.zip`, chạy thêm lệnh:
   ```text
   /function stellarity:_cmd/fix_dragon_altar
   ```

---

## 5. Lệnh trong game
- **Người chơi:**
  - `/et` *(hoặc `/lukhach`, `/quest`, `/sotay`)* — Mở **Sổ Tay Vô Tận Lữ Khách**.
  - `/et guide [give]` • `/et origin` • `/et power` *(`Shift+F`)* • `/et rebirth`
  - `/et quests` • `/et shop` • `/et titles` • `/et acc` • `/et forge` • `/et cook` • `/et pet` • `/et progress` • `/et bp` • `/et ws` • `/et top` • `/et hud` • `/et regiontitle` • `/et handbook`
- **Admin (`endlesstraveler.admin`):**
  - `/et admin reload` — Tải lại config plugin.
  - `/et admin give <player> <itemId> [số lượng]` — Trao vật phẩm (`et_guide_book`, `et_orb_rebirth`, `et_blade_twilight`, `et_spellbook_fire`, `et_crown_overlord`...).
  - `/et admin summon <bossId>` — Triệu hồi nhanh 1 trong 18 Boss.
  - `/et admin worldboss [bossId]` — Kích hoạt sự kiện World Boss toàn server.
  - `/et admin unlock <player> <chapterId>` — Mở khóa chương cho người chơi.
  - `/et admin coins <player> <add|set> <số>` — Chỉnh Xu Lữ Khách.
  - `/et admin setorigin <player> <ORIGIN|reset>` — Đổi hoặc reset Chủng Tộc Origins.
  - `/et admin setelement <player> <FIRE|WATER|EARTH|WIND|DARKNESS|random>` — Đổi hoặc quay ngẫu nhiên Hệ Ngũ Hành MU.
  - `/function stellarity:_cmd/fix_dragon_altar` — Dựng lại Bàn Thờ Rồng Stellarity trong `world_the_end`.
