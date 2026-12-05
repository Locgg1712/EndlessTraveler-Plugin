# Hướng Dẫn Cài Đặt Server Pack — EndlessTraveler (Vô Tận Lữ Khách) v2.4.0 cho Paper 26.3

Gói server này được xây dựng riêng cho **PaperMC 26.3 (Java 25)**, kết hợp **Oraxen 1.221.0**, **MythicMobs Free 5.14.0**, **EssentialsX + VaultUnlocked**, **PlaceholderAPI**, **Chunky**, **SkinsRestorer**, cùng bộ **10 Datapack địa hình & hầm ngục chuẩn MC 26.3**.

---

## 1. Yêu cầu hệ thống
- **Java 25 (JDK/JRE 25 LTS):** Paper 26.3 bắt buộc chạy trên Java 25.
- **Paper 26.3:** Tải file `paper-26.3-*.jar` mới nhất từ [papermc.io/downloads](https://papermc.io/downloads).

---

## 2. Danh sách Plugin & Datapack đã tải sẵn

### Trong `server-pack/plugins/`:
1. `EndlessTraveler-2.4.0.jar` — Plugin RPG cốt truyện chính:
   - Sổ Tay Lữ Khách & Cẩm Nang Soulbound, **9 Chủng Tộc Origins (`Shift+F`, Human có Song Hệ MU)**, **5 Hệ Ngũ Hành MU + Ngọc Luân Hồi**, **236 vật phẩm Oraxen**.
   - **17 Chương / 45 Nhiệm vụ** + **5 Chứng Nhận Chương I–V** hợp thành **`Thánh Ấn Biên Niên Lữ Khách` (`et_emblem_chronicle`)** với 3 hiệu ứng đặc biệt.
   - **18 Boss Công Trình** (hồi 6 giờ, khóa theo Chương, `Bản Đồ Du Hành Thủ Lĩnh` + `/et ritual`, chống one-hit 35%/50%, giới hạn Minion ≤ 4) & **12 Vũ khí / Khiên 3D rơi độc quyền 1 Boss = 1 món**.
   - **19 Công thức chế tạo** + **bảo vệ chống dùng item `et_*` làm nguyên liệu vanilla** (`CustomItemProtectionListener`).
   - **Câu Cá & Trưng Bày 3D:** 25 loài cá (gồm **4 loài Easter Egg 3D**), 6 Cần Câu RPG (4 nhánh nâng cấp), 5 Mồi, **Giá Trưng Bày Cá 3D đứng sàn & treo tường (`/et fish trophy`)**.
   - **Nấu Ăn Thực Tế, Công Thức Bí Mật & Đại Tiệc 3D:** 3 Trạm Bếp 3D (`Nồi Nấu`, `Vỉ Nướng`, `Thớt`), **28 công thức** (gồm **5 Công Thức Bí Mật** & **4 món Farm-to-Table**), Cooking Lv.1–20, 6 nhóm Buff, **4 Đại Tiệc 3D đặt xuống bàn ăn 4 phần kiểu bánh kem**.
   - **Nông Trại & Chăn Nuôi 3D Mở Chung:** 10 giống cây × 5 giai đoạn 3D (`s0..s4`), 4 Máy Tưới 3D, Thùng Ủ Phân 3D (`/et farm`); 5 loài gia súc (tách biệt 100% với 4 Pet), 3 Máng 3D (`/et ranch`) — hoạt động ở chế độ **Mở Chung không khóa chủ**.
   - **Lò Rèn `+1~+10`** (+4%/cấp, trần theo Chương), **Khoang Phụ Kiện 4 ô** (áp trần chỉ số), **5 Sách Phép**, **4 Pet có Máu riêng**, **Ba Lô 9→54 ô**, **Waystones 2→12 điểm**, **Cửa Hàng 270 mặt hàng (`/et shop`) + Chợ P2P (`/et market`, `/et sell`)**, **bảo vệ Dân Làng miễn nhiễm kỹ năng/phép/AOE**, SQLite & PlaceholderAPI.
2. `MythicMobs-5.14.0.jar` — Bản Free (18 Boss công trình + 6 quái hỗ trợ + BossBar + Skill không `ignoreArmor`).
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
3. `Stellarity-6.0.1.zip` — Đại tu **The End** *(đã vá lỗi triệu hồi Rồng Ender + tránh cổng đè bàn thờ + `/function stellarity:_cmd/fix_dragon_altar`)*.
4. `Dungeons and Taverns v6.2.0.zip` + 5 bản Overhaul (`Woodland Mansion`, `Pillager Outpost`, `Nether Fortress`, `Ocean Monument`, `Desert Temple`).
5. `Structory_Towers_v1.0.19+26.3.zip` — Tháp cổ trên toàn thế giới (bao gồm Tháp End).

---

## 3. Khắc phục lỗi mất Skin Boss & Bảo mật Server `online-mode=false`
1. **100% Boss dùng Mob Vanilla đặc trưng + Scale (`1.25x – 2.60x`) + Giáp màu + Aura Particle** (tuyệt đối không dùng `Type: PLAYER`).
2. **Model 3D Vương Miện / Mặt Nạ / Hào Quang & Vũ Khí qua Oraxen Resource Pack:** `BossVisualManager` tự động gắn Model 3D Vương Miện & Vũ Khí (đã gỡ sát thương cộng thêm) lên Boss khi spawn.
3. **Bảo mật khi chạy `online-mode=false`:** Bắt buộc cài thêm plugin đăng nhập (như AuthMeReloaded) và plugin phân quyền (LuckPerms), tắt OP theo tên và chỉ cấp `endlesstraveler.admin` cho nhóm quản trị.

---

## 4. Các bước cài đặt nhanh
1. Tạo thư mục server mới, đặt file `paper-26.3.jar` vào cùng file khởi động chạy bằng **Java 25**.
2. Copy toàn bộ nội dung trong `server-pack/plugins/` vào thư mục `plugins/` của server (**chỉ giữ `oraxen-1.221.0.jar`**, trong `plugins/Oraxen/items/` chỉ giữ `endlesstraveler_*.yml`).
3. **Tạo sẵn `world/datapacks/` TRƯỚC KHI bật server lần đầu** và copy toàn bộ **10 file `.zip`** trong `server-pack/datapacks/` vào đó.
4. Mở `server.properties` cấu hình chuẩn cho Paper 26.3:
   ```properties
   online-mode=false
   enable-command-blocks=true
   view-distance=7
   simulation-distance=5
   resource-pack=https://cdn.modrinth.com/data/NfszI0rL/versions/MoI9vgc3/Stellarity-6.0.1-RP.zip
   resource-pack-sha1=1090b211bb353257d0a1d555939df88e1e069828
   require-resource-pack=true
   ```
5. Khởi động server và nạp lại:
   ```text
   /oraxen reload all
   /mm reload
   /et admin reload
   ```
6. Nếu dùng lại `world_the_end` cũ, chạy `/et admin fixend awaken`.

---

## 5. Lệnh & Phân Quyền Trong Game
- **Người chơi:** `/et`, `/et guide [give]`, `/et origin`, `/et power` (`Shift+F`), `/et rebirth`, `/et quests`, `/et shop`, `/et market`, `/et sell <giá>`, `/et titles`, `/et acc`, `/et forge`, `/et cook`, `/et cooking`, `/et fish [stats|rod|sell|trophy]`, `/et farm [level|crops|guide]`, `/et ranch [level|animals]`, `/et pet`, `/et progress`, `/et bp`, `/et ws [save|rename]`, `/et ritual`, `/et top`, `/et hud`, `/et regiontitle`, `/et fontsize`, `/et handbook`.
- **Quyền người chơi (mặc định `true`):** `endlesstraveler.use`, `endlesstraveler.trophy.{use,place,remove}`, `endlesstraveler.farm.{use,plant,harvest,machine}`, `endlesstraveler.ranch.{use,feed,breed,collect}`. *(Nông Trại & Chăn Nuôi mở chung cho tất cả người chơi có các quyền cơ bản này.)*
- **Admin (`endlesstraveler.admin`, `endlesstraveler.trophy.admin`, `endlesstraveler.farm.admin`):** `/et admin <reload | give | summon | worldboss | unlock | coins | setorigin | setelement | fixend [awaken] | fish <reload|give> | cooking <reload|give> | trophy <reload|list|remove|restore> | recipe-discovery <status|unlock|reset> | farm <reload|give|remove> | ranch <reload|give|remove>>` và `/function stellarity:_cmd/fix_dragon_altar`.
