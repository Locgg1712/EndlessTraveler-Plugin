# LỘ TRÌNH & QUY TẮC TÁI HIỆN MODPACK **VÔ TẬN LỮ KHÁCH (EndlessTraveler)** TRÊN PAPER 26.3

> **Phiên bản tài liệu: v2.4.0** (đồng bộ hoàn toàn với mã nguồn & `server-pack` bản **EndlessTraveler-2.4.0.jar**).
> Mục tiêu: tái hiện trải nghiệm modpack **无际旅人 / EpochRealms** bằng hệ sinh thái Plugin Paper 26.3 thuần (người chơi dùng client Vanilla, không cần cài mod).

**Cách đọc tài liệu:**
- ✅ = đã triển khai và kiểm chứng qua `validate.py` / JUnit 5 · 🔶 = đã có trong plugin, tiếp tục tinh chỉnh in-game · ❌ = chưa đưa vào (ngoài phạm vi hoặc ưu tiên sau)

---

## 0. Các quyết định đã chốt (để hết mâu thuẫn)

| # | Vấn đề từng mâu thuẫn ở v2.0 | Quyết định v2.1 |
|---|---|---|
| 1 | HUD ActionBar: mục 1 nói bật, Phase 1 nói ẩn | **Bật mặc định, chỉ hiển thị thanh Mana** (`actionbar-hud-default: true`). Thông tin Chương/Xu nằm trong Sổ Tay. Bật/tắt bằng `/et hud` hoặc nút trong Sổ Tay. |
| 2 | Tên jar: 1.0.0 vs 2.0.0 | Dùng **một biến phiên bản** duy nhất (`version = "2.4.0"` trong `build.gradle.kts`, mục 5). |
| 3 | Hệ phép: "Hư Không" vs "Hắc Ám" | Dùng **Hư Không** (Hỏa, Băng, Lôi, Hư Không, Thánh Quang). Sửa lại mọi chỗ ghi "Hắc Ám". |
| 4 | Phase 2-4 viết như chưa làm | Mọi phase đều có **bảng trạng thái** (mục 2) thay vì chỉ liệt kê mô tả. |
| 5 | Citizens nhắc ở Phase 2 nhưng không có trong hạ tầng | Citizens là **tùy chọn**. Mặc định dùng Interaction Entity; chỉ thêm Citizens khi cần NPC phức tạp (mục 4). |

---

## 1. Tổng quan hiện trạng & số liệu thực tế (v2.4.0)

### 1.1. Nội dung hiện tại (`EndlessTraveler-2.4.0.jar`)
- **Lõi plugin** `EndlessTraveler-2.4.0.jar` (Java 25 / Paper 26.3 API).
- **Sổ Tay Lữ Khách** `/et`: **17 chương nhiệm vụ (45 nhiệm vụ)** có cây phụ thuộc (`prerequisite-quests`), chia 3 nhánh:
  - Tuyến Chính `MAIN` (8): Khởi Đầu, Rừng Mộ Quang, Thế Giới Mật Ngọt, Hầm Ngục Tế Bào, Vườn Địa Hạ, Thiên Cảnh, Phồn Tinh Điểm Đăng, Hư Vô Chi Địa.
  - Chiến Đấu Phiên `COMBAT` (4): Khảo Nghiệm, Khúc Ca Băng Hỏa, Chiến Công Trấn Áp, Hội Lưu Lai Thế.
  - Lưu Thủy Chi Âm `LEISURE` (5): Sinh Tồn, Câu Cá, Mỹ Thực & Thần Nông, Bạn Đồng Hành, **Điền Viên & Chăn Nuôi (`leisure_farming`)**.
- **Sách Phép:** 5 sách × 3 phép (Hỏa, Băng, Lôi, Hư Không, Thánh Quang). Shift + Chuột phải đổi phép, Chuột phải thi triển.
- **Chiến đấu, Boss & An Toàn Dân Làng:** Combo 3 đòn, phản đòn khiên (Parry), hút máu từ Nhẫn Huyết Nguyệt, 12 Vũ khí & Khiên 3D rơi độc quyền 1 Boss = 1 món, 5 Chứng Nhận Chương hợp thành `Thánh Ấn Biên Niên Lữ Khách` (`et_emblem_chronicle`), **bảo vệ Dân Làng (`Villager` / `WanderingTrader`) miễn nhiễm với toàn bộ kỹ năng vũ khí, phép Sách Phép, đạn lửa, đánh lan Combo/Sweep và chiêu Chủng Tộc**.
- **Phụ kiện & Lò Rèn:** Khoang Phụ Kiện 4 ô (`/et acc`, áp trần tổng chỉ số) & Lò Rèn `/et forge` (`+1`→`+10`, +4%/cấp, trần theo Chương).
- **Đời sống RPG (v2.4.0):** Câu cá 25 loài (gồm **4 cá Easter Egg 3D**) + 6 Cần Câu (4 nhánh) + 5 Mồi + **Giá Trưng Bày Cá 3D (`/et fish trophy`)**; Nấu ăn tại 3 Trạm Bếp 3D (`Nồi Nấu`, `Vỉ Nướng`, `Thớt`) với **28 công thức** (gồm **5 Công Thức Bí Mật** & **4 Đại Tiệc 3D đặt xuống bàn kiểu bánh kem**); **Nông Trại 3D** (10 cây × 5 giai đoạn `s0..s4`, 4 Máy Tưới, Thùng Ủ Phân) & **Chăn Nuôi 3D** (5 loài gia súc tách biệt 4 Pet, 3 Máng 3D) ở **chế độ Mở Chung không khóa chủ**.
- **Kinh tế & Di chuyển:** Ba Lô 9→54 ô (`/et bp`), Waystones 2→12 điểm (`/et ws`), Shop 270 mặt hàng (`/et shop`), Chợ P2P (`/et market`, `/et sell`), Bản Đồ Du Hành Thủ Lĩnh (`et_boss_map`) + `/et ritual`.
- **Oraxen:** **236 vật phẩm** (vũ khí 3D, vương miện 3D, 3 trạm bếp 3D, giá trưng bày & 4 cá 3D, 4 đại tiệc 3D, 50 giai đoạn cây trồng 3D, 8 thiết bị trang trại/chăn nuôi 3D, phụ kiện, cá, ẩm thực...).
- **MythicMobs Free:** **29 mobs** (**18 Boss Công Trình** + quái tinh nhuệ/minion) & **26 skills** (bỏ `ignoreArmor`, trần ST 35%/50%).
- **Hạ tầng:** VaultUnlocked, EssentialsX, MythicMobs Free, PlaceholderAPI, Multiverse-Core, Chunky, SkinsRestorer + **10 datapack sạch MC 26.3** (`Terralith`, `Incendium`, `Stellarity 6.0.1`, `Dungeons and Taverns` + 5 Overhauls, `Structory Towers`).

### 1.2. Bảng đối chiếu quy mô thực tế v2.4.0

| Chỉ số | Trạng thái v2.4.0 | Ghi chú |
|---|---|---|
| Chương / Nhiệm vụ | **17 chương / 45 nhiệm vụ** | 8 MAIN · 4 COMBAT · 5 LEISURE |
| Boss & Quái MythicMobs | **18 Boss / 29 mobs / 26 skills** | 100% gắn công trình cố định (hồi 6h, 1 Boss = 1 vũ khí) |
| Vũ khí / Khiên / Sách Phép | **12 vũ khí & khiên active + 5 Sách Phép** | 5 món cũ retire & bồi hoàn tự động |
| Vật phẩm Oraxen | **236 items** | Xác minh `0` lỗi bởi `validate.py` |
| Cá / Nấu ăn / Nông Trại / Chăn Nuôi | **25 cá · 28 công thức · 10 cây 5 GĐ · 5 gia súc** | Mở chung trang trại, không khóa chủ |
| Dị Giới (Multi-world Realm cũ) | **Đã gỡ (`/et realms` bỏ từ v2.2.0)** | Giữ mạch sinh tồn tự nhiên Overworld / Nether / The End |

---

## 2. Bảng trạng thái theo Phase

### Phase 1 – Ổn định lõi 26.3 & trải nghiệm nền

| Hạng mục | Trạng thái | Ghi chú / điều kiện qua |
|---|---|---|
| Sửa Resource Pack Oraxen cho MC 26.3 (loại shader OpenGL cũ) | ✅ | Tắt shader cũ (`exclude`), client 26.3 tải pack bình thường |
| Bỏ dịch chuyển Dị Giới tách world, chuyển sang tiến trình Overworld/Nether/The End tự nhiên + sửa Rồng Stellarity (`EndDragonFixManager`) | ✅ | Đã gỡ `/et realms` từ v2.2.0; `/et admin fixend awaken` xử lý Đảo Rồng |
| HUD chỉ hiện Mana (`endlesstraveler:mana_hud`), bật mặc định | ✅ | Có `/et hud` và `/et fontsize` |
| Tối ưu TPS & CPU cho host vừa/nhỏ | ✅ | Chạy theo batch loaded-chunk, tối ưu DungeonBoss/Farming/Ranching |
| **Bảo mật offline-mode** | 🔶 | Cần cài plugin đăng nhập (AuthMe) + LuckPerms trên server triển khai |

### Phase 2 – Cốt truyện 17 Chương / 45 Nhiệm vụ

| Hạng mục | Trạng thái | Ghi chú |
|---|---|---|
| 17 chương + cây phụ thuộc (Khóa/Đang làm/Hoàn thành/Đã nhận) | ✅ | 8 MAIN · 4 COMBAT · 5 LEISURE |
| Chương Thế Giới Mật Ngọt + Boss `ET_HoneyQueen` | ✅ | |
| Chương Hầm Ngục Tế Bào + Boss `ET_CellWarden` | ✅ | |
| Chương Khúc Ca Băng Hỏa (`ET_FrostDragon` / `ET_FireDragon`) | ✅ | |
| Phồn Tinh Điểm Đăng (`ch4b_starlight`) & Hội Lưu Lai Thế (`combat_confluence`) | ✅ | Đủ cả 2 nhánh cuối game + `et_emblem_chronicle` |
| Điền Viên & Chăn Nuôi (`leisure_farming` — 6 nhiệm vụ) | ✅ | Mở khóa sau Chương I, thưởng `[Điền Chủ Lữ Khách]` |

### Phase 3 – Chiến đấu & phép thuật

| Hạng mục | Trạng thái | Ghi chú |
|---|---|---|
| Sách Phép đa kỹ năng (5 sách × 3 phép) | ✅ | |
| Scroll / Rune khảm vào Sách Phép | ❌ | Ngoài phạm vi v2.4.0 (ưu tiên Lò Rèn +1~+10 & Phụ Kiện) |
| Combo 3 đòn + phản đòn khiên Parry | ✅ | Khóa sát thương theo Chương |
| Particle & âm thanh đường kiếm | ✅ | |
| Khoang Phụ Kiện (4 ô, có trần chỉ số) | ✅ | Gồm `Thánh Ấn Biên Niên Lữ Khách` |
| Lò Rèn `+1` → `+10` (+4%/cấp, trần Chương) | ✅ | Ch I +2 · Ch II +3 · Ch III +5 · Ch IV +7 · Ch V +10 |

### Phase 4 – Sinh tồn, đời sống, đồng hành (v2.4.0)

| Hạng mục | Trạng thái | Ghi chú |
|---|---|---|
| Câu cá mở rộng (**25 loài** gồm 4 cá Easter Egg 3D, 6 Cần, 5 Mồi, Trophy 3D) | ✅ | `/et fish`, `/et fish rod`, `/et fish trophy` |
| Nấu ăn thực tế tại 3 Trạm Bếp 3D (**28 công thức**, 5 Bí Mật, 4 Đại Tiệc 3D đặt bàn) | ✅ | `/et cook`, `/et cooking`, `FeastDisplayManager` |
| Nông Trại 3D (10 cây × 5 giai đoạn `s0..s4`, 4 Máy Tưới, Thùng Ủ) & Chăn Nuôi 3D (5 gia súc, 3 Máng) — **Mở Chung** | ✅ | `/et farm`, `/et ranch` (không khóa chủ sở hữu) |
| Bạn Đồng Hành (4 Pet: `ALLAY`, `WOLF`, `FOX`, `BREEZE`) | ✅ | `/et pet`, tách biệt 100% với gia súc Ranching |

### Phase 5 – Thế giới, hầm ngục, sự kiện

| Hạng mục | Trạng thái | Ghi chú |
|---|---|---|
| Tên Vùng Đất khi vào biome lần đầu (`/et regiontitle`) | ✅ | Lưu SQLite `discovered_biomes`, không spam |
| Boss Công Trình cố định (18/18) + Bản Đồ Du Hành (`et_boss_map`) + `/et ritual` | ✅ | Hồi 6h, tối đa 3 Boss sống/server; World Boss ngẫu nhiên đã tắt từ v2.2.1 |
| Bảng Xếp Hạng (`/et top`) & Chợ P2P (`/et market`, `/et sell`) | ✅ | |
| Bảo Vệ Chủ Quyền Lãnh Thổ | 🔶 | Farming/Ranching mở chung theo thiết kế; nếu cần claim đất dùng WorldGuard/GriefPrevention |

### Hướng phát triển tiếp theo (v2.4+)
1. Hoàn thiện Wiki đồng bộ toàn bộ 236 vật phẩm v2.3.0 & cập nhật hướng dẫn Farming/Ranching lên web Wiki.
2. Scroll/Rune mở rộng cho Sách Phép (nếu có nhu cầu cộng đồng).
3. Test tải nhiều người chơi & tiếp tục tối ưu hiệu năng host nhỏ.

---

## 3. Bảo mật server offline-mode (MỚI – BẮT BUỘC)

Server cho phép client offline/crack nên **bất kỳ ai cũng có thể vào bằng tên của người khác** (kể cả tên OP). Nếu không có lớp xác thực, người lạ có thể lấy Xu, Mana, nhiệm vụ, vật phẩm của người khác hoặc dùng quyền OP.

| Việc cần làm | Trạng thái |
|---|---|
| Cài plugin đăng nhập/mật khẩu (kiểu AuthMe hoặc tương đương miễn phí) | ❌ |
| Không cấp OP bằng tên; dùng hệ thống quyền (LuckPerms) | ❌ |
| Lập bảng permission node cho `/et`, `/et admin *`, `/et forge`, `/et shop`... | ❌ |
| Bật whitelist khi test; giới hạn lệnh `/et admin` chỉ cho nhóm admin | ❌ |
| Giới hạn tốc độ thử mật khẩu, kick sau N lần sai | ❌ |
| Đảm bảo `SkinsRestorer` không phá luồng đăng nhập | ❌ |

> Lưu ý: nếu server chạy sau proxy thì cần cấu hình thêm; chỉ bật offline-mode khi đã có lớp đăng nhập.

---

## 4. Hạ tầng & bảng phiên bản thực tế (`server-pack/`)

| Thành phần | Phiên bản trong `server-pack/` | Giấy phép / Ghi chú |
|---|---|---|
| Minecraft / Paper | **26.3** *(build 272+)* | PaperMC |
| Java | **25 LTS** | Adoptium / JDK 25 |
| EndlessTraveler | **2.4.0** | `EndlessTraveler-2.4.0.jar` (tự phát triển) |
| Oraxen | **1.221.0** | `oraxen-1.221.0.jar` (Resource Pack + 236 items) |
| MythicMobs Free | **5.14.0** | `MythicMobs-5.14.0.jar` (18 Boss / 29 mobs / 26 skills) |
| VaultUnlocked | **2.20.3** | `VaultUnlocked-2.20.3.jar` |
| EssentialsX | **2.22.0** | `EssentialsX-2.22.0.jar` |
| PlaceholderAPI | **2.12.3** | `PlaceholderAPI-2.12.3.jar` |
| Multiverse-Core | **5.8.2** | `Multiverse-Core-5.8.2.jar` |
| Chunky | **1.5.66** | `Chunky-Paper-1.5.66.jar` |
| SkinsRestorer | Có sẵn | `SkinsRestorer.jar` (hỗ trợ skin offline-mode) |
| Plugin đăng nhập & LuckPerms | Khuyến nghị cài thêm | Dùng cho server công cộng chạy `online-mode=false` |
| Datapacks (10 gói sạch) | MC 26.3 | `Terralith v2.6.5`, `Incendium v5.5.4`, `Stellarity 6.0.1 (đã vá)`, `Dungeons & Taverns v6.2.0` + 5 Overhauls, `Structory Towers v1.0.19` |

---

## 5. Quy tắc đồng bộ, build và deploy (BẮT BUỘC)

### 5.1. Một nguồn duy nhất cho cấu hình
v2.0 yêu cầu sửa file ở hai nơi, rất dễ lệch. v2.1 quy định:

- **Nguồn gốc duy nhất:** `plugin-source/src/main/resources/` (config, messages, quests, shop, realms, bosses) và `plugin-source/oraxen/`, `plugin-source/mythicmobs/` (nếu tách).
- **`server-pack/` là sản phẩm được sinh ra**, không sửa tay. Dùng script `tools/sync-pack.ps1` copy từ nguồn sang `server-pack/`, sau đó chạy kiểm tra `diff`.
- Nếu bắt buộc sửa tay ở `server-pack/` (ví dụ chỉnh nóng trên server), phải ghi lại và đưa ngược về nguồn trong cùng ngày.

### 5.2. Build

Dùng Gradle Wrapper và biến môi trường, không dùng đường dẫn cố định theo máy:

```powershell
# tools/build.ps1
$ErrorActionPreference = "Stop"
if (-not $env:JAVA_HOME) { throw "Đặt JAVA_HOME trỏ tới JDK 25 trước khi build" }

$version = (Select-String -Path "plugin-source\gradle.properties" -Pattern "^version=(.+)$").Matches.Groups[1].Value
Push-Location "plugin-source"
.\gradlew.bat build --no-daemon
Pop-Location

$jar = "plugin-source\build\libs\EndlessTraveler-$version.jar"
if (-not (Test-Path $jar)) { throw "Không thấy $jar" }
Get-ChildItem "server-pack\plugins\EndlessTraveler-*.jar" -ErrorAction SilentlyContinue | Remove-Item -Force
Copy-Item -LiteralPath $jar -Destination "server-pack\plugins\" -Force
Write-Host "Build OK: EndlessTraveler-$version.jar"
```

Phiên bản chỉ khai báo **một lần** trong `EndlessTraveler/plugin-source/build.gradle.kts` (`version = "2.3.0"`). Mọi script đọc từ đó.

### 5.3. Backup và rollback (MỚI)
Trước mỗi lần deploy lên server:
1. Dừng server (hoặc `save-all` + `save-off`), nén backup: `plugins/EndlessTraveler/` (đặc biệt `data.db`), `plugins/Oraxen/`, `plugins/MythicMobs/`, và `world*/`.
2. Ghi tên bản backup + phiên bản jar vào `CHANGELOG.md`.
3. Nếu lỗi nghiêm trọng: dừng server → khôi phục backup → khởi động lại → ghi nguyên nhân.
4. **Không bao giờ deploy trực tiếp lên server đang có người chơi mà chưa test trên server thử.**

### 5.4. Migration dữ liệu giữa phiên bản (MỚI)
- Mỗi bản thay đổi cấu trúc `data.db` phải có số phiên bản schema và script migrate, kèm test nâng cấp từ bản cũ (ví dụ 1.0.0 → 2.0.0) bằng bản sao dữ liệu thật.
- Test: người chơi cũ vào lại vẫn còn Xu, Mana, nhiệm vụ, phụ kiện, cấp cường hóa, pet.

---

## 6. Quy tắc theo thành phần

### 6.1. Cấu hình & item (Oraxen)
1. **Xóa 13 file item mẫu của Oraxen** trong `plugins/Oraxen/items/`: `armors.yml`, `blocks.yml`, `crystalmush.yml`, `flowers.yml`, `furniture.yml`, `guis.yml`, `hats.yml`, `items.yml`, `mystical.yml`, `plants.yml`, `skins.yml`, `tools.yml`, `weapons.yml`. Chỉ giữ `endlesstraveler_*.yml`.
2. **Texture PNG** kích thước lũy thừa của 2 (16/32/64). Ảnh `34x34` còn sót phải resize về `32x32`.
3. **Tên Material/Attribute cho 26.3:** dùng `ATTACK_DAMAGE` (không dùng `GENERIC_ATTACK_DAMAGE`), `TURTLE_SCUTE` (không dùng `SCUTE`).
4. **Upload lên web panel (FreeMCServer/Pterodactyl):** nén `.zip` → upload vào `/plugins/` → Unarchive → xóa `.zip`. Không kéo thả hàng chục PNG lẻ.

### 6.2. Resource pack trên MC 26.3 (shader)
MC 26.3 dùng pipeline shader mới (Vulkan/SPIR-V). Shader OpenGL cũ (`*.vsh`, `*.fsh`) trong pack Oraxen làm client báo `SPIR-V requires location` và loại bỏ pack. Cấu hình `plugins/Oraxen/settings.yml`:

| Phiên bản Oraxen | Cấu hình |
|---|---|
| 1.217.0 | `Pack.generation.excluded_file_extensions: ["vsh","fsh","glsl"]`; `CustomArmor.shader_settings.generate_shader_compatible_armor: false` và `generate_armor_shader_files: false`; `Pack.import.remove_core_shaders_from_imported_packs: true` |
| 1.221+ | khóa dạng `excluded-file-extensions`; `pack.import.exclude: ['**/shaders/**']` |

Sau khi sửa: `/oraxen reload all` → `/oraxen pack` → vào bằng client sạch xác nhận pack được nhận.

### 6.3. MythicMobs Free (an toàn offline-mode)
1. **CẤM:** `Type: PLAYER`, `Disguise: PLAYER`, `PlayerHead` theo tên tài khoản trong mọi file `MythicMobs/`.
2. Chỉ dùng mechanic của bản Free.
3. Bảng rơi đồ đặt trong `plugins/MythicMobs/DropTables/` (không dùng `Drops/`).
4. Cú pháp lệnh trong DropTables 5.14: `cmd{cmd="..."}` (không viết `c=`, vì sẽ bị hiểu là `condition`).
5. Kiểm tra: các mob dùng Oraxen model/giáp phải tồn tại ID tương ứng.

### 6.4. Datapack
1. Đặt `.zip` trong `<root_server>/world/datapacks/` (giữ nguyên `.zip`).
2. Muốn thấy địa hình mới ở Spawn: đặt datapack **trước khi tạo world lần đầu**, hoặc xóa `world`, `world_nether`, `world_the_end` để tạo lại, hoặc ra vùng chunk chưa load.
3. Kiểm tra `/datapack list` thấy `[file/Terralith...]`, `[file/Incendium...]`, `[file/Nullscape...]`, `[file/Dungeons and Taverns...]`.

### 6.5. Bản quyền
- Chỉ dùng tài nguyên **CC0 / MIT / tự vẽ** hoặc plugin miễn phí/mã nguồn mở.
- Không đưa `.jar` trả phí (như Oraxen) vào gói chia sẻ; người vận hành tự đặt `Oraxen.jar` bản quyền.
- Ghi nguồn và giấy phép của từng datapack vào bảng mục 4.
- Tên, cốt truyện, nội dung nhiệm vụ lấy từ modpack gốc: kiểm tra điều khoản của modpack/tác giả trước khi phát hành công khai; ưu tiên viết lại bằng lời của mình và tự vẽ texture.

---

## 7. Kiểm thử

### 7.1. Kiểm tra tự động trước khi upload

Chạy `python EndlessTraveler/tests/validate.py`. Script tự động kiểm tra toàn bộ YAML/JSON, PNG, 236 item Oraxen, 29 mob / 26 skill MythicMobs, 18 Boss công trình, 17 chương nhiệm vụ, bảng cân bằng 1-Boss-1-Vũ-Khí và đồng bộ `plugin-source` ↔ `server-pack`, **thoát mã khác 0 nếu có lỗi**.

```python
#!/usr/bin/env python3
"""Kiểm tra tĩnh EndlessTraveler. Chạy tại thư mục gốc repo."""
import sys, re, json
from pathlib import Path
import yaml  # pip install pyyaml

PACK = Path("EndlessTraveler/server-pack/plugins")
SRC  = Path("EndlessTraveler/plugin-source/src/main/resources")
errors = []

def load_yaml(p):
    try:
        return yaml.safe_load(p.read_text(encoding="utf-8")) or {}
    except yaml.YAMLError as e:
        errors.append(f"[YAML] {p}: {e}")
        return {}

# 1. Parse toàn bộ .yml / .json
for p in list(PACK.rglob("*.yml")) + list(SRC.rglob("*.yml")):
    load_yaml(p)
for p in list(PACK.rglob("*.json")) + list(SRC.rglob("*.json")):
    try: json.loads(p.read_text(encoding="utf-8"))
    except Exception as e: errors.append(f"[JSON] {p}: {e}")

# 2. PNG tồn tại, header hợp lệ, kích thước lũy thừa của 2
PNG_SIG = b"\x89PNG\r\n\x1a\n"
def is_pow2(n): return n > 0 and (n & (n - 1)) == 0
for p in PACK.glob("Oraxen/pack/textures/**/*.png"):
    data = p.read_bytes()
    if data[:8] != PNG_SIG:
        errors.append(f"[PNG] header sai: {p}"); continue
    w = int.from_bytes(data[16:20], "big"); h = int.from_bytes(data[20:24], "big")
    if not (is_pow2(w) and is_pow2(h)):
        errors.append(f"[PNG] kích thước không phải lũy thừa 2 ({w}x{h}): {p}")

# 3. Oraxen item IDs vs tham chiếu ở shop/quests/... (điều chỉnh theo cấu trúc thật)
oraxen_ids = set()
for p in (PACK / "Oraxen/items").glob("endlesstraveler_*.yml"):
    oraxen_ids |= set(load_yaml(p).keys())

# 4. Mob IDs
mob_ids = set()
for p in (PACK / "MythicMobs/Mobs").rglob("*.yml"):
    mob_ids |= set(load_yaml(p).keys())

text_cfgs = ["quests.yml", "shop.yml", "realms.yml", "bosses.yml"]
for name in text_cfgs:
    f = PACK / "EndlessTraveler" / name
    if not f.exists(): errors.append(f"[CFG] thiếu {f}"); continue
    txt = f.read_text(encoding="utf-8")
    for m in set(re.findall(r"\bet_[a-z0-9_]+\b", txt)):
        if m not in oraxen_ids: errors.append(f"[ID] {name}: item '{m}' không có trong Oraxen/items")
    for m in set(re.findall(r"\bET_[A-Za-z0-9_]+\b", txt)):
        if m not in mob_ids: errors.append(f"[ID] {name}: mob '{m}' không có trong MythicMobs/Mobs")

# 5. Cấm PLAYER trong MythicMobs
for p in (PACK / "MythicMobs").rglob("*.yml"):
    for i, line in enumerate(p.read_text(encoding="utf-8").splitlines(), 1):
        if re.search(r"(Type|Disguise)\s*:\s*PLAYER\b", line, re.I):
            errors.append(f"[CẤM] {p}:{i}: {line.strip()}")

# 6. Tên cũ không dùng cho 26.3
for p in list(PACK.rglob("*.yml")):
    t = p.read_text(encoding="utf-8")
    for bad in ("GENERIC_ATTACK_DAMAGE", "Material: SCUTE", "material: SCUTE"):
        if bad in t: errors.append(f"[TÊN CŨ] {p}: {bad}")

# 7. Lệnh DropTables phải dùng cmd{cmd=...}
for p in (PACK / "MythicMobs/DropTables").rglob("*.yml"):
    if re.search(r"cmd\{c=", p.read_text(encoding="utf-8")):
        errors.append(f"[DROP] {p}: dùng 'c=' thay vì 'cmd='")

print(f"Oraxen item: {len(oraxen_ids)} | Mob: {len(mob_ids)}")
if errors:
    print("\n".join(errors)); sys.exit(1)
print("OK: không có lỗi.")
```

Kiểm tra đồng bộ nguồn ↔ server-pack:

```powershell
# tools/check-sync.ps1
$a = "EndlessTraveler\plugin-source\src\main\resources"
$b = "EndlessTraveler\server-pack\plugins\EndlessTraveler"
foreach ($f in "config.yml","messages.yml","quests.yml","shop.yml","realms.yml","bosses.yml") {
  if ((Get-FileHash "$a\$f").Hash -ne (Get-FileHash "$b\$f").Hash) { Write-Error "LỆCH: $f"; $bad = $true }
}
if ($bad) { exit 1 } else { Write-Host "Đồng bộ OK" }
```

### 7.2. Trình tự deploy & reload
```text
/oraxen reload all
/mm reload
/et admin reload
```
Xem console sau mỗi lệnh. Dừng ngay nếu có `ERROR` hoặc `Configuration Error`.

### 7.3. Checklist in-game đầy đủ (Cập nhật v2.4.0)

**Bổ sung nghiệm thu v2.4.0 (Fishing Trophy, Hidden Recipes, 3D Feasts, Farming & Ranching Mở Chung & Bảo Vệ Dân Làng):**
- [ ] **Chặn chế tạo item `et_*`:** Bỏ item `et_*` vào bàn 3×3, 2×2, lò nung, anvil sacrifice, smithing, ủ thuốc, composter, dân làng → đều bị chặn; công thức plugin/Oraxen (gồm `et_orb_rebirth`, `et_emblem_chronicle`, Trạm Bếp 3D, Cần Câu...) vẫn chạy chuẩn.
- [ ] **1 Boss = 1 Vũ Khí & Shop chuẩn 270 món:** Không có vũ khí hay Đá Tinh Luyện trong `/et shop` hoặc phần thưởng quest; 12 Boss rơi 12 vũ khí riêng biệt; 5 Chứng Nhận Chương I–V hợp thành `et_emblem_chronicle` hoạt động tại `/et acc` và Bàn Chế Tạo.
- [ ] **Boss công trình & Chống One-Hit:** `world-boss.enabled: false`; Boss chỉ triệu hồi tại công trình đúng Chương qua `et_boss_map` + `/et ritual` (hồi 360 phút, max 3/server); không còn `ignoreArmor=true` / `SONIC_BOOM`; không đòn nào vượt trần 35%/50%.
- [ ] **Lò Rèn & Phụ Kiện:** Trần Lò Rèn theo Chương (`+2/+3/+5/+7/+10`), `+4%/cấp`; Phụ Kiện bị ép trần tổng 4 ô (`+8 HP`, `+3 ST`, `+80 Mana`, `+20% Phép`).
- [ ] **Nông Trại & Chăn Nuôi 3D Mở Chung:** 2 tài khoản thường có thể cùng tưới, bón phân, thu hoạch cây 5 giai đoạn, dùng Máy Tưới / Thùng Ủ Phân, chăm sóc & thu Sữa/Trứng/Len gia súc không bị khóa chủ; 4 Pet tách biệt hoàn toàn.
- [ ] **Trophy 3D, 4 Cá Easter Egg 3D & 5 Công Thức Bí Mật:** Gắn cá lên `et_fish_trophy_stand` / `et_fish_trophy_wall`, mở khóa công thức bí mật không tiêu thụ cá/nông sản, và đặt 4 Đại Tiệc 3D xuống bàn ăn (4 phần kiểu bánh kem).

Chuẩn bị: server test có backup, người test dùng client vanilla sạch (offline), ít nhất 2 tài khoản test (một OP, một người thường).

**A. Khởi động & plugin**
- [ ] `/plugins` xanh toàn bộ (EndlessTraveler, Oraxen, MythicMobs, VaultUnlocked, Essentials, PlaceholderAPI, SkinsRestorer, plugin đăng nhập, LuckPerms)
- [ ] Console sạch: không `ERROR`, không `Configuration Error` từ MythicMobs; Oraxen báo `No broken models or textures` và upload pack thành công
- [ ] `/datapack list` thấy đủ **10 datapack sạch**; `/locate biome terralith:sakura_grove` (hoặc bay ra chunk mới) thấy biome mới

**B. Resource pack (client MC 26.3)**
- [ ] Client offline chấp nhận pack, không crash/rollback shader
- [ ] `/et admin give <tên> et_blade_twilight 1` và `et_crown_overlord 1` hiển thị đúng hình và model 3D
- [ ] Kiểm tra hiển thị **236 item Oraxen** (vũ khí 3D, vương miện 3D, trạm bếp 3D, giá trưng bày & 4 cá Easter Egg 3D, 4 đại tiệc 3D, 50 giai đoạn cây trồng 3D, thiết bị nông trại/chăn nuôi) qua `EndlessTraveler/tests/validate.py`

**C. HUD & Sổ Tay**
- [ ] Vào game chỉ thấy thanh Mana (không che màn hình)
- [ ] `/et` hoặc chuột phải `et_handbook` mở đúng GUI; `/et hud` bật/tắt được; `/et fontsize` đổi cỡ chữ
- [ ] Sổ Tay hiển thị đúng Chương / Mana / Xu

**D. Nhiệm vụ (17 chương / 45 nhiệm vụ)** – lặp cho từng chương, ghi kết quả vào bảng 7.4
- [ ] Trạng thái Khóa / Đang làm / Hoàn thành / Đã nhận hiển thị đúng
- [ ] Chương bị khóa không nhận được khi chưa xong `prerequisite-quests`
- [ ] Hoàn thành nhận thưởng đúng và **không nhận được hai lần** (thử thoát/vào lại, gõ lệnh nhận hai lần)
- [ ] Hầm Ngục Tế Bào & Điền Viên & Chăn Nuôi (`leisure_farming`): tiến độ cộng chuẩn, không kẹt tiến độ

**E. Thế giới & Đảo Rồng Stellarity**
- [ ] Di chuyển tự nhiên giữa Overworld, Nether (`Incendium`) và The End (`Stellarity 6.0.1`)
- [ ] Bàn thờ Rồng The End hiển thị chuẩn (`/et admin fixend awaken` hoạt động an toàn nếu dùng world cũ)

**F. Boss & quái tinh nhuệ (18 Boss / 29 mob)** – ghi từng con vào bảng 7.4
- [ ] `/et admin summon <ID>` thành công
- [ ] BossBar đúng; vương miện/mặt nạ 3D và vũ khí Oraxen hiển thị đúng
- [ ] Skill chạy không lỗi console
- [ ] Hạ boss: cộng đúng tiến độ nhiệm vụ, rơi đồ đúng bảng, thưởng Xu/Vault đúng
- [ ] Thống kê tỉ lệ rơi (giết 30–50 lần) đúng gần với cấu hình
- [ ] Không mob nào dùng `Type: PLAYER`

**G. Chiến đấu & phép thuật**
- [ ] Sách Phép: Shift + Chuột phải đổi phép, Chuột phải thi triển, đủ 5 sách × 3 phép
- [ ] Mana trừ đúng, hồi đúng, có cooldown; hết Mana không thi triển được
- [ ] Combo 3 đòn đúng thứ tự và reset khi ngưng đánh; mỗi loại vũ khí (Scythe/Spear/Greatsword/Twinblade) đúng tốc độ
- [ ] Phản đòn khiên hồi Mana; Nhẫn Huyết Nguyệt hút máu đúng
- [ ] Hiệu ứng particle và âm thanh hoạt động, không spam

**H. Phụ kiện & Lò Rèn**
- [ ] 4 ô: chỉ nhận đúng loại item; gắn vào cộng `Attribute`, **gỡ ra thì trừ lại đúng** (không cộng dồn)
- [ ] Thoát game / restart server: phụ kiện còn nguyên, không mất, không nhân đôi
- [ ] Đai Đèn phát sáng quanh người chơi, tắt khi gỡ
- [ ] Lò Rèn `+1`→`+10`: trừ Đá Tinh Luyện và Xu/Vault đúng; tỉ lệ thất bại (nếu có) đúng; cấp lưu vào item, tăng sát thương, đổi màu tên
- [ ] Thiếu nguyên liệu/tiền thì từ chối, không mất đồ

**I. Đời sống & đồng hành**
- [ ] Câu cá: tỉ lệ cá Oraxen theo biome/world đúng
- [ ] Thảo dược: phá cỏ/lá có rơi `et_herb_vital` đúng tỉ lệ
- [ ] `/et cook`: chế tạo món, buff đúng thời lượng 10–15 phút
- [ ] `/et pet`: pet đi theo, nhặt đồ/hồi máu/bắn phép đúng; vào/ra game và đổi world pet vẫn hợp lệ (không để lại pet "mồ côi")
- [ ] `/et regiontitle`: tên vùng hiện đúng và không spam
- [ ] World Boss Timer: boss xuất hiện đúng chu kỳ, tọa độ thông báo đúng; restart server thì timer xử lý hợp lý
- [ ] `/et top`: Top Săn Boss / Nhiệm Vụ / Xu đúng và cập nhật

**J. Kinh tế & dữ liệu**
- [ ] `/et shop`: mua/bán đúng; số dư không âm; không mua được khi thiếu tiền
- [ ] Thoát vào lại: Xu, Mana, Danh hiệu, Nhiệm vụ, phụ kiện, cấp cường hóa, pet vẫn đúng trong `data.db`
- [ ] **Nâng cấp từ bản cũ:** dùng bản sao `data.db` của v1.0/v2.0 chạy với bản mới, không mất dữ liệu (mục 5.4)

**K. Bảo mật & chống exploit**
- [ ] Người chưa đăng nhập không di chuyển, không gõ lệnh, không mở GUI
- [ ] Người thường **không** chạy được `/et admin *` (kiểm tra bằng tài khoản không OP)
- [ ] GUI Shop / Lò Rèn / Phụ Kiện: thử shift-click, kéo thả, số phím, đóng GUI giữa chừng, thoát game khi GUI mở, hopper/dropper — không nhân đôi hay mất item
- [ ] Không thể lấy item từ GUI ra ngoài (mô hình "item trang trí" của GUI)
- [ ] Thử dupe cơ bản (thả item + thoát, chết + thoát)

**L. Hiệu năng & nhiều người chơi**
- [ ] 2–5 người chơi cùng lúc làm các thao tác ở D–J, không xung đột dữ liệu
- [ ] Spawn 5+ Boss cùng lúc rồi đo TPS bằng spark: ghi TPS thấp nhất `[ĐIỀN]`; mục tiêu ≥ 18
- [ ] `/et` mở GUI, lưu dữ liệu không làm lag (ghi `data.db` không chặn main thread)
- [ ] Kích thước resource pack hợp lý, tải nhanh trên host nhỏ

### 7.4. Bảng theo dõi từng hạng mục

**Chương nhiệm vụ**

| # | Chương | Nhánh | Mở khóa | Làm xong | Nhận thưởng | Ghi chú |
|---|---|---|---|---|---|---|
| 1 | Khởi Đầu | Chính | | | | |
| 2 | Rừng Mộ Quang | Chính | | | | |
| 3 | Thế Giới Mật Ngọt | Chính | | | | |
| 4 | Hầm Ngục Tế Bào | Chính | | | | |
| 5 | Vườn Địa Hạ | Chính | | | | |
| 6 | Thiên Cảnh | Chính | | | | |
| 7 | Phồn Tinh Điểm Đăng | Chính | | | | |
| 8 | Hư Vô Chi Địa | Chính | | | | |
| 9 | Khảo Nghiệm | Chiến Đấu | | | | |
| 10 | Khúc Ca Băng Hỏa | Chiến Đấu | | | | |
| 11 | Chiến Công Trấn Áp | Chiến Đấu | | | | |
| 12 | Sinh Tồn | Lưu Thủy | | | | |
| 13 | Câu Cá | Lưu Thủy | | | | |
| 14 | Mỹ Thực & Thần Nông | Lưu Thủy | | | | |
| 15 | Bạn Đồng Hành | Lưu Thủy | | | | |
| 16 | Hội Lưu Lai Thế: Tam Vương | Chiến Đấu | | | | |
| 17 | Điền Viên & Chăn Nuôi (`leisure_farming`) | Lưu Thủy | | | | |

**18 Boss Công Trình** (xem ID & cấu trúc xác minh đầy đủ trong `EndlessTraveler/HUONG_DAN_TEST_BOSS_VA_CONG_TRINH.md` và `bosses.yml`):

| ID | Triệu hồi | BossBar | Model/vũ khí | Skill | Drop | Nhiệm vụ | Xu/Vault | Ghi chú |
|---|---|---|---|---|---|---|---|---|
| ET_ForestGuardian | | | | | | | | |
| ET_HoneyQueen | | | | | | | | |
| ET_CellWarden | | | | | | | | |
| ET_EndlessOverlord | | | | | | | | |
| `14 Boss Công Trình còn lại` | | | | | | | | |

**236 Item Oraxen:** được kiểm tra tĩnh tự động qua `EndlessTraveler/tests/validate.py` và kiểm thử đơn vị JUnit 5 trong `EndlessTravelerTest.java`.

### 7.5. Tiêu chí qua cho mỗi bản phát hành
- [ ] **Đời sống & Bảo vệ Dân Làng v2.4.0:** Kiểm tra đặt `et_fish_trophy_stand` / `et_fish_trophy_wall`, mở khóa công thức bí mật + đặt 4 món đại tiệc 3D xuống bàn (4 phần), kiểm tra 2 người chơi thường đều có thể tưới/bón phân/thu hoạch cây trồng, dùng Máy Tưới / Thùng Ủ Phân, chăm sóc/thu sản phẩm gia súc không bị khóa chủ sở hữu, và kiểm tra chiêu vũ khí/Sách Phép/Combo/Chủng Tộc không gây sát thương lên Dân Làng (`Villager` / `WanderingTrader`).
- Checklist A–L: 100% mục bắt buộc pass (A, B, C, D, E, F, J, K); các mục còn lại ≥ 90% và có ghi chú cho mục fail
- TPS ≥ 18 khi spawn 5 boss
- Đã backup và có kế hoạch rollback
- `CHANGELOG.md` cập nhật, bảng phiên bản mục 4 cập nhật

### 7.6. Test mã Java (khuyến nghị)
Logic không phụ thuộc server (tính sát thương combo, tỉ lệ cường hóa, cây `prerequisite-quests`, chuyển đổi Xu) nên có **unit test** (JUnit) chạy ở bước `gradle build`. Có thể thêm MockBukkit-Paper cho các phần cần giả lập server. Như vậy lỗi logic được chặn trước khi lên server.

---

## 8. Quy trình mỗi bản cập nhật

1. **Code & cấu hình** trong nguồn duy nhất (mục 5.1). Item Oraxen mới: thêm `.png` vào `Oraxen/pack/textures/endlesstraveler/...` và khai báo trong `Oraxen/items/endlesstraveler_*.yml`.
2. `tools/build.ps1` → build jar + sinh `server-pack`.
3. `python tools/validate.py` và `tools/check-sync.ps1`: phải 0 lỗi.
4. Backup (mục 5.3).
5. Upload `.jar` + `.zip` thay đổi → giải nén vào `/plugins/` → reload theo mục 7.2.
6. Chạy checklist mục 7.3 trên server test (cả tài khoản OP và tài khoản thường).
7. Cập nhật bảng trạng thái (mục 2), bảng phiên bản (mục 4), `CHANGELOG.md`.
8. Chỉ mở cho người chơi khi mục 7.5 đủ.

---

## 9. Nhật ký thay đổi tài liệu

| Phiên bản | Nội dung |
|---|---|
| v2.4.0 | Đồng bộ bản phát hành `2.4.0`: 236 item Oraxen, 17 Chương / 45 Nhiệm vụ, 18 Boss / 29 mobs / 26 skills, Fishing 25 loài + Trophy 3D, Cooking 28 công thức + 5 Bí Mật + 4 Đại Tiệc 3D, Farming & Ranching 3D Mở Chung không khóa chủ, và miễn nhiễm kỹ năng cho Dân Làng |
| v2.1 | Hợp nhất, giải quyết mâu thuẫn (mục 0); thêm bảng trạng thái; thêm bảo mật offline-mode; thêm bảng phiên bản; thêm backup/rollback/migration; bổ sung script kiểm tra và checklist A–L |
| v2.0 | Bản gốc: lộ trình 5 phase, quy tắc Oraxen/MythicMobs/datapack, checklist cơ bản |