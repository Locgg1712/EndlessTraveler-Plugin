# LỘ TRÌNH & QUY TẮC TÁI HIỆN MODPACK **VÔ TẬN LỮ KHÁCH (EndlessTraveler)** TRÊN PAPER 26.3

> **Phiên bản tài liệu: v2.1** (hợp nhất từ bản v2.0, sửa mâu thuẫn, thêm bảng trạng thái, bảo mật, bảng phiên bản và checklist đầy đủ).
> Mục tiêu: tái hiện trải nghiệm modpack **无际旅人 / EpochRealms** bằng hệ sinh thái Plugin Paper 26.3 thuần (người chơi dùng client Vanilla, không cần cài mod).

**Cách đọc tài liệu:**
- ✅ = đã làm và đã qua checklist · 🔶 = đã làm theo tài liệu v2.0 nhưng **chưa xác minh bằng checklist** · ❌ = chưa làm
- Các hạng mục đánh dấu 🔶 là những gì bản v2.0 tuyên bố đã hoàn thiện. Khi chạy xong checklist mục 7 mà pass thì đổi thành ✅.
- Mục có `[ĐIỀN]` là chỗ người phát triển cần cập nhật số liệu thật.

---

## 0. Các quyết định đã chốt (để hết mâu thuẫn)

| # | Vấn đề từng mâu thuẫn ở v2.0 | Quyết định v2.1 |
|---|---|---|
| 1 | HUD ActionBar: mục 1 nói bật, Phase 1 nói ẩn | **Bật mặc định, chỉ hiển thị thanh Mana** (`actionbar-hud-default: true`). Thông tin Chương/Xu nằm trong Sổ Tay. Bật/tắt bằng `/et hud` hoặc nút trong Sổ Tay. |
| 2 | Tên jar: 1.0.0 vs 2.0.0 | Dùng **một biến phiên bản** duy nhất (mục 5). Hiện tại: `2.0.0`. |
| 3 | Hệ phép: "Hư Không" vs "Hắc Ám" | Dùng **Hư Không** (Hỏa, Băng, Lôi, Hư Không, Thánh Quang). Sửa lại mọi chỗ ghi "Hắc Ám". |
| 4 | Phase 2-4 viết như chưa làm | Mọi phase đều có **bảng trạng thái** (mục 2) thay vì chỉ liệt kê mô tả. |
| 5 | Citizens nhắc ở Phase 2 nhưng không có trong hạ tầng | Citizens là **tùy chọn**. Mặc định dùng Interaction Entity; chỉ thêm Citizens khi cần NPC phức tạp (mục 4). |

---

## 1. Tổng quan hiện trạng & mục tiêu

### 1.1. Nội dung v2.0.0 (theo tài liệu, cần xác minh)
- **Lõi plugin** `EndlessTraveler-2.0.0.jar` (Java 25 / Paper 26.3 API).
- **Sổ Tay Lữ Khách** `/et`: 15 chương nhiệm vụ có cây phụ thuộc (`prerequisite-quests`), chia 3 nhánh:
  - Tuyến Chính (8): Khởi Đầu, Rừng Mộ Quang, Thế Giới Mật Ngọt, Hầm Ngục Tế Bào, Vườn Địa Hạ, Thiên Cảnh, Phồn Tinh Điểm Đăng, Hư Vô Chi Địa.
  - Chiến Đấu Phiên (3): Khảo Nghiệm, Khúc Ca Băng Hỏa, Trấn Áp Dị Giới.
  - Lưu Thủy Chi Âm (4): Sinh Tồn, Câu Cá, Mỹ Thực & Thần Nông, Bạn Đồng Hành.
- **Sách Phép** 5 sách × 3 phép (Hỏa, Băng, Lôi, Hư Không, Thánh Quang). Shift + Chuột phải đổi phép, Chuột phải thi triển.
- **Chiến đấu**: combo 3 đòn, phản đòn khiên (hồi Mana), hút máu từ Nhẫn Huyết Nguyệt.
- **Phụ kiện** `/et acc`: 4 ô (Nhẫn, Dây Chuyền, Đai Đèn, Huy Hiệu), tự cộng `Attribute`.
- **Lò Rèn** `/et forge`: `+1`→`+10`, dùng Đá Tinh Luyện + Vault/Xu.
- **Đời sống**: câu cá mở rộng, thảo dược, Nồi Nấu `/et cook`, Bạn Đồng Hành `/et pet`, tên vùng đất `/et regiontitle`, World Boss Timer `/et admin worldboss`, bảng xếp hạng `/et top`.
- **Oraxen**: 65 item, 65 texture 32x32, 8 model 3D (Vương Miện/Mặt Nạ Boss).
- **MythicMobs Free**: 15 Boss + 5 quái tinh nhuệ (mob vanilla + Scale + giáp màu + model 3D Oraxen).
- **Hạ tầng**: VaultUnlocked, EssentialsX, MythicMobs Free, PlaceholderAPI, Multiverse-Core, Chunky, SkinsRestorer + 4 datapack (Terralith, Incendium, Nullscape, Dungeons and Taverns).

### 1.2. Mục tiêu đo được (thay cho "70-85%")

Mức "70-85%" cũ không kiểm chứng được. Bảng dưới đây dùng để đo tiến độ. Điền số thực vào cột `[ĐIỀN]`.

| Chỉ số | Bản gốc modpack | Đã tái hiện | Mục tiêu v3.0 |
|---|---|---|---|
| Chương nhiệm vụ | `[ĐIỀN]` | 15 (theo v2.0) | `[ĐIỀN]` |
| Boss | `[ĐIỀN]` | 15 | `[ĐIỀN]` |
| Vũ khí/trang bị đặc trưng | `[ĐIỀN]` | `[ĐIỀN]` | `[ĐIỀN]` |
| Hệ phép | `[ĐIỀN]` | 5 | `[ĐIỀN]` |
| Dị Giới (realm) | `[ĐIỀN]` | 4 | `[ĐIỀN]` |

---

## 2. Bảng trạng thái theo Phase

### Phase 1 – Ổn định lõi 26.3 & trải nghiệm nền

| Hạng mục | Trạng thái | Ghi chú / điều kiện qua |
|---|---|---|
| Sửa Resource Pack Oraxen cho MC 26.3 (loại shader OpenGL cũ) | 🔶 | Qua khi client 26.3 nhận pack, không lỗi `SPIR-V requires location` (mục 6.2) |
| Dịch chuyển Dị Giới an toàn (`findSafeLocation`, tạo bệ, không cấp `SLOW_FALLING` lúc tele) | 🔶 | Qua khi 4 realm × 3 lần tele không rơi void/kẹt block/bị kick bay |
| HUD chỉ hiện Mana, bật mặc định | 🔶 | Xem quyết định #1 |
| Tối ưu RAM host nhỏ (1.7–4 GB) | 🔶 | Chỉ tạo thêm world Multiverse khi ≥ 4 GB; host nhỏ dùng 3 world mặc định + Chunky `radius 1500` |
| **Bảo mật offline-mode (MỚI)** | ❌ | Xem mục 3 |

### Phase 2 – Cốt truyện theo `ftbquests` gốc

| Hạng mục | Trạng thái | Ghi chú |
|---|---|---|
| 15 chương + cây phụ thuộc (Khóa/Đang làm/Hoàn thành/Đã nhận) | 🔶 | Test từng chương ở checklist 7.3 |
| Chương 甜蜜世界 Thế Giới Mật Ngọt + Boss `ET_HoneyQueen` | 🔶 | |
| Chương 我的细胞 Hầm Ngục Tế Bào + Boss `ET_CellWarden` | 🔶 | Cơ chế wave/cửa ải cần test riêng |
| Chương 冰火之歌 Khúc Ca Băng Hỏa (Rồng Băng/Lửa) | 🔶 | |
| Chương 繁星点灯 / 汇流来世 (cuối game, đa Boss) | 🔶 | Trong danh sách 15 chương tên "Phồn Tinh Điểm Đăng"; kiểm tra "汇流来世" đã có hay chưa `[ĐIỀN]` |
| Hộp thoại NPC & lore khi mở chương | `[ĐIỀN]` | Dùng Interaction Entity; Citizens là tùy chọn |

### Phase 3 – Chiến đấu & phép thuật

| Hạng mục | Trạng thái | Ghi chú |
|---|---|---|
| Sách Phép đa kỹ năng (5 sách × 3 phép) | 🔶 | |
| Scroll / Rune khảm vào Sách Phép (GUI Bàn Phù Phép) | ❌ | Chưa có trong mục 1 v2.0 |
| Combo 3 đòn + phản đòn khiên | 🔶 | Loại vũ khí: Scythe, Spear, Greatsword, Twinblade |
| Particle & âm thanh đường kiếm | 🔶 | |
| Khoang Phụ Kiện (4 ô) | 🔶 | |
| Lò Rèn `+1` → `+10` | 🔶 | |

### Phase 4 – Sinh tồn, đời sống, đồng hành

| Hạng mục | Trạng thái | Ghi chú |
|---|---|---|
| Câu cá mở rộng (cá Ánh Sao, Mộ Quang, Rương Vực Sâu) | 🔶 | Tỉ lệ theo biome/world |
| Thảo dược (`et_herb_vital`) & Nồi Nấu (buff 10–15 phút) | 🔶 | |
| Bạn Đồng Hành (nhặt đồ, hồi máu, bắn phép phụ) | 🔶 | |

### Phase 5 – Thế giới, hầm ngục, sự kiện

| Hạng mục | Trạng thái | Ghi chú |
|---|---|---|
| Tên Vùng Đất khi vào công trình/biome | 🔶 | Paper không có sự kiện "vào cấu trúc"; cần kiểm tra định kỳ theo vị trí. **Ghi rõ chu kỳ kiểm tra và đo chi phí** `[ĐIỀN]` |
| World Boss Timer (2–3 giờ/lần) | 🔶 | |
| Bảng Xếp Hạng (Top Săn Boss / Nhiệm Vụ / Xu) | 🔶 | |
| Bảo Vệ Lãnh Thổ | ❌ | **Chưa có nội dung**: quyết định làm hay bỏ (có thể dùng WorldGuard/Towny thay vì tự viết) |

### Backlog đề xuất (v2.1 → v3.0)
1. Bảo mật offline-mode + quyền (ưu tiên cao nhất).
2. Chạy toàn bộ checklist mục 7, chuyển 🔶 → ✅.
3. Test tải nhiều người chơi.
4. Scroll/Rune và quyết định về Bảo Vệ Lãnh Thổ.
5. Migration `data.db` giữa các phiên bản.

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

## 4. Hạ tầng & bảng phiên bản chốt

Điền phiên bản **đã test thật**. Mỗi lần nâng cấp plugin phải cập nhật bảng và chạy lại toàn bộ checklist.

| Thành phần | Phiên bản đã test | Nguồn/Giấy phép | Ghi chú |
|---|---|---|---|
| Minecraft / Paper | 26.3 `[ĐIỀN build]` | | |
| Java | 25 | | |
| EndlessTraveler | 2.0.0 | tự phát triển | |
| Oraxen | `[ĐIỀN]` (tài liệu nhắc 1.217.0 và 1.221+) | trả phí | Không đưa `.jar` vào gói chia sẻ |
| MythicMobs Free | `[ĐIỀN]` (tài liệu nhắc cú pháp 5.14) | miễn phí | |
| VaultUnlocked | `[ĐIỀN]` | | |
| EssentialsX | `[ĐIỀN]` | | |
| PlaceholderAPI | `[ĐIỀN]` | | |
| Multiverse-Core | `[ĐIỀN]` | | |
| Chunky | `[ĐIỀN]` | | |
| SkinsRestorer | `[ĐIỀN]` | | |
| Plugin đăng nhập | `[ĐIỀN]` | | Mục 3 |
| LuckPerms | `[ĐIỀN]` | | Mục 3 |
| Citizens (tùy chọn) | `[ĐIỀN]` | | Chỉ khi cần NPC phức tạp |
| Datapack Terralith | `[ĐIỀN]` | `[ĐIỀN]` | |
| Datapack Incendium | `[ĐIỀN]` | `[ĐIỀN]` | |
| Datapack Nullscape | `[ĐIỀN]` | `[ĐIỀN]` | |
| Datapack Dungeons and Taverns | `[ĐIỀN]` | `[ĐIỀN]` | |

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

Phiên bản chỉ khai báo **một lần** trong `gradle.properties` (`version=2.0.0`). Mọi script đọc từ đó.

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

Chạy `python tools/validate.py` (khung dưới đây là mẫu; chỉnh đường dẫn và cấu trúc khóa theo repo thực tế). Script phải **thoát mã khác 0 nếu có lỗi** để dùng được trong CI.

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

### 7.3. Checklist in-game đầy đủ (Cập nhật v2.2.1)

**Bổ sung nghiệm thu Cân Bằng v2.2.1:**
- [ ] **Chặn chế tạo item `et_*`:** Bỏ từng item `et_*` vào bàn 3×3, 2×2, lò nung, anvil sacrifice, smithing, ủ thuốc, composter, dân làng → đều bị chặn; công thức plugin/Oraxen (gồm `et_orb_rebirth` và `et_emblem_chronicle`) vẫn chạy chuẩn.
- [ ] **1 Boss = 1 Vũ Khí & Chứng Nhận Chương:** Không có vũ khí hay Đá Tinh Luyện trong `/et shop` hoặc phần thưởng quest; 12 Boss rơi 12 vũ khí riêng biệt; 5 Chứng Nhận Chương I–V hợp thành `et_emblem_chronicle` hoạt động tại `/et acc` và Bàn Chế Tạo.
- [ ] **Boss công trình & Chống One-Hit:** `world-boss.enabled: false`; Boss chỉ xuất hiện tại công trình đúng Chương (hồi 360 phút, max 3/server); không còn `ignoreArmor=true` / `SONIC_BOOM`; không đòn nào vượt trần 35%/50%.
- [ ] **Lò Rèn & Phụ Kiện:** Trần Lò Rèn theo Chương (`+2/+3/+5/+7/+10`), `+4%/cấp`; Phụ Kiện bị ép trần tổng 4 ô (`+8 HP`, `+3 ST`, `+80 Mana`, `+20% Phép`).

Chuẩn bị: server test có backup, người test dùng client vanilla sạch (offline), ít nhất 2 tài khoản test (một OP, một người thường).

**A. Khởi động & plugin**
- [ ] `/plugins` xanh toàn bộ (EndlessTraveler, Oraxen, MythicMobs, VaultUnlocked, Essentials, PlaceholderAPI, SkinsRestorer, plugin đăng nhập, LuckPerms)
- [ ] Console sạch: không `ERROR`, không `Configuration Error` từ MythicMobs; Oraxen báo `No broken models or textures` và upload pack thành công
- [ ] `/datapack list` thấy đủ 4 datapack; `/locate biome terralith:sakura_grove` (hoặc bay ra chunk mới) thấy biome mới

**B. Resource pack (client MC 26.3)**
- [ ] Client offline chấp nhận pack, không crash/rollback shader
- [ ] `/et admin give <tên> et_blade_twilight 1` và `et_crown_overlord 1` hiển thị đúng hình và model 3D
- [ ] Spot-check **ít nhất 10 trong 65 item** (cả texture và model), ghi lại ID đã kiểm `[ĐIỀN]`; nhiều ảnh phải qua `validate.py` trước

**C. HUD & Sổ Tay**
- [ ] Vào game chỉ thấy thanh Mana (không che màn hình)
- [ ] `/et` hoặc chuột phải `et_handbook` mở đúng GUI; `/et hud` bật/tắt được
- [ ] Sổ Tay hiển thị đúng Chương / Mana / Xu

**D. Nhiệm vụ (15 chương)** – lặp cho từng chương, ghi kết quả vào bảng 7.4
- [ ] Trạng thái Khóa / Đang làm / Hoàn thành / Đã nhận hiển thị đúng
- [ ] Chương bị khóa không nhận được khi chưa xong `prerequisite-quests`
- [ ] Hoàn thành nhận thưởng đúng và **không nhận được hai lần** (thử thoát/vào lại, gõ lệnh nhận hai lần)
- [ ] Hầm Ngục Tế Bào: wave/cửa ải đúng thứ tự; chết giữa chừng không kẹt tiến độ

**E. Dị Giới (4 realm: `twilight`, `undergarden`, `aether`, `cataclysm`)**
- [ ] Mở khóa và dịch chuyển vào từng realm, mỗi realm ≥ 3 lần
- [ ] Không rơi void, không kẹt block, không bị kick bay (`Hoạt động bay không được bật`)
- [ ] Trở về Overworld đúng vị trí an toàn

**F. Boss & quái tinh nhuệ (15 Boss + 5 quái)** – ghi từng con vào bảng 7.4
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
| 11 | Trấn Áp Dị Giới | Chiến Đấu | | | | |
| 12 | Sinh Tồn | Lưu Thủy | | | | |
| 13 | Câu Cá | Lưu Thủy | | | | |
| 14 | Mỹ Thực & Thần Nông | Lưu Thủy | | | | |
| 15 | Bạn Đồng Hành | Lưu Thủy | | | | |

**Boss và quái tinh nhuệ** (điền ID thật vào từ `bosses.yml`)

| ID | Triệu hồi | BossBar | Model/vũ khí | Skill | Drop | Nhiệm vụ | Xu/Vault | Ghi chú |
|---|---|---|---|---|---|---|---|---|
| ET_ForestGuardian | | | | | | | | |
| ET_HoneyQueen | | | | | | | | |
| ET_CellWarden | | | | | | | | |
| ET_EndlessOverlord | | | | | | | | |
| `[ĐIỀN 11 Boss còn lại]` | | | | | | | | |
| `[ĐIỀN 5 quái tinh nhuệ]` | | | | | | | | |

**Item Oraxen (65)**: lập bảng `et_*` với cột Texture / Model / Recipe-Drop / Chỉ số `[ĐIỀN]`.

### 7.5. Tiêu chí qua cho mỗi bản phát hành
- `validate.py` và `check-sync.ps1`: 0 lỗi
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
| v2.1 | Hợp nhất, giải quyết mâu thuẫn (mục 0); thêm bảng trạng thái; thêm bảo mật offline-mode; thêm bảng phiên bản; thêm backup/rollback/migration; bổ sung script kiểm tra và checklist A–L |
| v2.0 | Bản gốc: lộ trình 5 phase, quy tắc Oraxen/MythicMobs/datapack, checklist cơ bản |