# Hướng dẫn chuyển Mod Minecraft → Plugin (MythicMobs + Oraxen)

> **Ghi chú:** Đây là tài liệu hướng dẫn phương pháp chuyển đổi Mod → Plugin dùng chung để tham khảo kỹ thuật (bảng mẫu bên dưới dùng ví dụ `ruby`). Để xem tài liệu thực tế của **EndlessTraveler v2.4.0** (236 item Oraxen, 29 MythicMobs, Nông Trại/Chăn Nuôi/Câu Cá/Nấu Ăn 3D), hãy xem [`README.md`](README.md).  
> Tài liệu này dùng làm "kế hoạch làm việc" mẫu. Điền vào các bảng, tick các checkbox, và dùng phần **Kiểm thử** để nghiệm thu.

---

## 0. Đọc trước: giới hạn thực tế

Mod (Forge/Fabric/NeoForge) chạy **cả client lẫn server** và có thể sửa code game. Plugin (Paper/Spigot) chỉ chạy **trên server**, người chơi vào bằng client vanilla + resource pack. Vì vậy **không có chuyện "convert tự động"**; ta *tái hiện lại tính năng* bằng công cụ có sẵn.

| Tính năng của mod | Làm được bằng plugin? | Công cụ |
|---|---|---|
| Item mới (kiếm, giáp, nguyên liệu, food) | Có | Oraxen |
| Texture/model 3D cho item | Có | Oraxen (resource pack) |
| Block mới (quặng, block trang trí) | Có, giới hạn số lượng | Oraxen (noteblock/stringblock) |
| Furniture / vật thể đặt được | Có | Oraxen (furniture mechanic) |
| Recipe craft, furnace | Có | Oraxen `recipes/` |
| Mob mới, boss, chỉ số, drop | Có | MythicMobs |
| Skill / hiệu ứng / AI cho mob | Có | MythicMobs Skills |
| Model 3D cho mob | Cần plugin ngoài | ModelEngine (trả phí) hoặc dùng mob vanilla + head item |
| Dimension mới, world gen phức tạp | Rất hạn chế | Datapack / plugin worldgen riêng |
| GUI tùy biến hoàn toàn, HUD, shader, keybind | Hạn chế | Oraxen glyphs + chest GUI; không có keybind mới |
| Máy móc / năng lượng kiểu tech mod | Phải tự code | Plugin Java riêng |

**Chốt phạm vi trước khi làm.** Mọi thứ nằm ở hàng "Rất hạn chế / tự code" nên bị loại hoặc làm giản lược.

> Lưu ý phiên bản: tên tính năng, khóa cấu hình và giới hạn của bản **MythicMobs miễn phí** và **Oraxen** có thể khác nhau giữa các phiên bản. Luôn đối chiếu với wiki chính thức của phiên bản bạn cài. Các đoạn cấu hình dưới đây là **mẫu cấu trúc**, không phải bảo đảm chạy nguyên xi.

---

## 1. Chuẩn bị môi trường

- [ ] Server test **Paper** cùng phiên bản Minecraft với client dự định hỗ trợ
- [ ] Cài `MythicMobs` (bản free) và `Oraxen`
- [ ] Một client vanilla sạch (không mod) để test đúng như người chơi thật
- [ ] Thư mục `backup/` và Git cho toàn bộ `plugins/Oraxen` và `plugins/MythicMobs`
- [ ] Bật log đầy đủ, xem console mỗi lần reload

Cấu trúc thư mục làm việc:

```
project/
├── mod-source/            # file mod gốc (.jar) + assets đã giải nén
├── inventory/             # bảng kiểm kê (mục 2)
├── server/
│   └── plugins/
│       ├── Oraxen/
│       │   ├── items/
│       │   ├── recipes/
│       │   └── pack/textures, pack/models
│       └── MythicMobs/
│           ├── Mobs/
│           ├── Skills/
│           ├── Items/
│           └── Drops/
└── tests/                 # script kiểm thử (mục 7)
```

---

## 2. Kiểm kê mod (làm đầu tiên)

Mở file `.jar` của mod bằng công cụ giải nén. Chỉ lấy asset nếu **giấy phép mod cho phép** (đọc `LICENSE`, trang mod, hoặc hỏi tác giả). Nếu mod là của bạn hoặc có phép thì tiếp tục.

Các thư mục cần xem trong jar:

```
assets/<modid>/textures/     → texture item/block/entity
assets/<modid>/models/       → model json
assets/<modid>/lang/en_us.json → tên hiển thị
data/<modid>/recipes/        → recipe
data/<modid>/loot_tables/    → drop
```

Điền các bảng:

### 2.1 Items

| ID mod | Tên | Loại (tool/armor/food/material) | Chỉ số (damage, độ bền...) | Texture | Recipe | Ưu tiên |
|---|---|---|---|---|---|---|
| ruby | Ruby | material | – | ruby.png | drop từ ore | P1 |
| ruby_sword | Ruby Sword | tool | dmg 8, độ bền 1500 | ruby_sword.png | 2 ruby + 1 stick | P1 |

### 2.2 Blocks

| ID | Tên | Độ cứng | Drop | Texture | Ưu tiên |
|---|---|---|---|---|---|
| ruby_ore | Ruby Ore | 3 | ruby | ruby_ore.png | P1 |

### 2.3 Mobs

| ID | Tên | Máu | Sát thương | Hành vi/kỹ năng | Drop | Spawn | Ưu tiên |
|---|---|---|---|---|---|---|---|
| ruby_golem | Ruby Golem | 200 | 12 | dậm đất gây choáng | ruby 1-3 | hang động | P2 |

### 2.4 Cơ chế đặc biệt (liệt kê thẳng thắn)

| Cơ chế | Tái hiện được? | Cách giản lược |
|---|---|---|
| ví dụ: kiếm bắn tia sáng khi chuột phải | Có | Oraxen item + MythicMobs skill qua command |
| ví dụ: dimension mới | Không | bỏ / dùng world riêng |

> **Quy tắc:** làm hết P1 → test → mới sang P2. Đừng chuyển tất cả cùng lúc.

---

## 3. Quy trình thực hiện

### Bước 1 – Đưa asset vào Oraxen

1. Copy texture vào `plugins/Oraxen/pack/textures/<namespace>/`
2. Nếu mod có model json riêng, copy vào `plugins/Oraxen/pack/models/`
3. Sửa đường dẫn trong model json cho đúng namespace mới (mod dùng `modid:item/x`, đổi sang namespace pack của bạn)
4. Texture nên là PNG, kích thước chuẩn (16x16, 32x32...), đặt tên chữ thường, không dấu cách

### Bước 2 – Định nghĩa item (Oraxen)

File: `plugins/Oraxen/items/ruby.yml`

```yaml
ruby:
  displayname: "<red>Ruby"
  material: PAPER
  Pack:
    generate_model: true
    parent_model: "item/generated"
    textures:
      - default/ruby.png

ruby_sword:
  displayname: "<red>Ruby Sword"
  material: DIAMOND_SWORD
  Pack:
    generate_model: true
    parent_model: "item/handheld"
    textures:
      - default/ruby_sword.png
  AttributeModifiers:
    - attribute: GENERIC_ATTACK_DAMAGE
      amount: 7
      operation: 0
      slot: HAND
  Mechanics:
    durability:
      value: 1500
```

Nhắc lại: tên khóa (`displayname`, `AttributeModifiers`, `Mechanics`, `durability`...) có thể đổi theo phiên bản Oraxen. Kiểm tra trong `items/` mẫu đi kèm plugin.

### Bước 3 – Recipe

File: `plugins/Oraxen/recipes/shaped.yml`

```yaml
ruby_sword:
  result:
    oraxen_item: ruby_sword
  shape:
    - " R "
    - " R "
    - " S "
  ingredients:
    R:
      oraxen_item: ruby
    S: STICK
```

### Bước 4 – Block (nếu cần)

Oraxen dựng block tùy biến bằng cơ chế *noteblock* hoặc *stringblock*. Mỗi loại có số biến thể hữu hạn, vì vậy chỉ dùng cho block thật sự cần. Ví dụ mẫu:

```yaml
ruby_ore:
  displayname: "<red>Ruby Ore"
  material: PAPER
  Pack:
    generate_model: true
    parent_model: "block/cube_all"
    textures:
      - default/ruby_ore.png
  Mechanics:
    noteblock:
      custom_variation: 1
      hardness: 3
      drop:
        silktouch: false
        loots:
          - { oraxen_item: ruby, probability: 1.0, amount: 1 }
```

### Bước 5 – Mob (MythicMobs)

File: `plugins/MythicMobs/Mobs/ruby.yml`

```yaml
RubyGolem:
  Type: IRON_GOLEM
  Display: '&cRuby Golem'
  Health: 200
  Damage: 12
  Options:
    MovementSpeed: 0.25
    PreventOtherDrops: true
  Skills:
    - skill{s=RubySmash} @target ~onTimer:100
    - command{c="oraxen give <trigger.name> ruby 2"} @trigger ~onDeath
```

> Drop item Oraxen cho người chơi: cách chắc chắn nhất là gọi lệnh `oraxen give`. Nếu bản bạn dùng hỗ trợ drop trực tiếp item từ plugin khác thì dùng cách đó; kiểm tra wiki.

### Bước 6 – Skill (MythicMobs)

File: `plugins/MythicMobs/Skills/ruby.yml`

```yaml
RubySmash:
  Skills:
    - effect:particles{p=crit;a=40;hs=2;vs=0.2} @self
    - sound{s=entity.iron_golem.attack;v=1;p=0.6} @self
    - damage{a=8} @PIR{r=4}
    - potion{t=SLOWNESS;d=60;l=1} @PIR{r=4}
```

### Bước 7 – Spawn

```yaml
# plugins/MythicMobs/Spawners hoặc dùng lệnh /mm spawners
```

Với bản free, dùng spawner đặt tay hoặc `/mm mobs spawn RubyGolem` để test trước. Spawn tự nhiên theo biome/độ cao tùy tính năng bản bạn có.

### Bước 8 – Build resource pack và phát cho người chơi

1. `/oraxen reload all`, rồi `/oraxen pack`
2. Cấu hình `settings.yml` của Oraxen mục `Pack.upload` (self-host hoặc dịch vụ upload)
3. Bật `server-resource-pack` bắt buộc nếu muốn chắc chắn mọi người nhận pack
4. Giữ pack **nhẹ** (nén texture, bỏ file thừa)

---

## 4. Ánh xạ nhanh

| Khái niệm mod | Plugin tương ứng |
|---|---|
| `registry.register(Item)` | `items/*.yml` của Oraxen |
| `BlockState` tùy biến | noteblock/stringblock (Oraxen) |
| `EntityType` mới | Mob MythicMobs trên mob vanilla |
| `LootTable` | `loots` (Oraxen block) / `Drops` (MythicMobs) |
| `Recipe` json | `recipes/*.yml` Oraxen |
| `Event handler` (onUse, onHit) | Mechanics Oraxen / Skill MythicMobs |
| Âm thanh, hạt | `sound{}`, `effect:particles{}` |
| Tên dịch (`lang`) | `displayname`, `lore` |

---

## 5. Cân bằng (balance)

Mod thường cân bằng cho môi trường modpack, còn server thì khác:
- So sánh chỉ số với đồ vanilla tương đương (diamond/netherite)
- Đặt mức drop thấp rồi tăng dần
- Boss: kiểm tra với 1 người, rồi 3-5 người
- Tránh item "phá" nền kinh tế server (dupe, vô hạn)

---

## 6. Phiên bản và tương thích

- [ ] Ghi rõ phiên bản Minecraft / Paper / MythicMobs / Oraxen đã dùng trong `README`
- [ ] Mỗi lần cập nhật plugin phải chạy lại toàn bộ bộ kiểm thử mục 7
- [ ] Không update trực tiếp trên server thật

---

## 7. Kiểm thử

### 7.1 Kiểm tra tĩnh (trước khi mở server)

Script Python: kiểm tra YAML hợp lệ, texture tồn tại, recipe không tham chiếu item thiếu.

`tests/validate.py`

```python
#!/usr/bin/env python3
"""Kiểm tra tĩnh cấu hình Oraxen. Chạy: python tests/validate.py server/plugins/Oraxen"""
import sys
from pathlib import Path
import yaml  # pip install pyyaml

root = Path(sys.argv[1] if len(sys.argv) > 1 else "server/plugins/Oraxen")
errors, items = [], set()

# 1. YAML hợp lệ + gom ID item
for f in (root / "items").glob("*.yml"):
    try:
        data = yaml.safe_load(f.read_text(encoding="utf-8")) or {}
    except yaml.YAMLError as e:
        errors.append(f"[YAML] {f.name}: {e}")
        continue
    for item_id, cfg in data.items():
        items.add(item_id)
        if not isinstance(cfg, dict) or "material" not in cfg:
            errors.append(f"[ITEM] {item_id}: thiếu 'material'")
            continue
        # 2. texture tồn tại
        for tex in (cfg.get("Pack", {}) or {}).get("textures", []) or []:
            p = root / "pack" / "textures" / (tex if tex.endswith(".png") else tex + ".png")
            if not p.exists():
                errors.append(f"[TEXTURE] {item_id}: không thấy {p}")

# 3. recipe tham chiếu item tồn tại
for f in (root / "recipes").glob("*.yml"):
    try:
        data = yaml.safe_load(f.read_text(encoding="utf-8")) or {}
    except yaml.YAMLError as e:
        errors.append(f"[YAML] {f.name}: {e}")
        continue
    def refs(node):
        if isinstance(node, dict):
            if "oraxen_item" in node:
                yield node["oraxen_item"]
            for v in node.values():
                yield from refs(v)
        elif isinstance(node, list):
            for v in node:
                yield from refs(v)
    for rid, cfg in data.items():
        for ref in refs(cfg):
            if ref not in items:
                errors.append(f"[RECIPE] {rid}: item '{ref}' không tồn tại")

print(f"Đã quét {len(items)} item.")
if errors:
    print("\n".join(errors)); sys.exit(1)
print("OK: không có lỗi.")
```

Tương tự, hãy `yamllint` thư mục `plugins/MythicMobs`.

### 7.2 Kiểm thử chức năng (trên server test)

Chuẩn bị: người test là OP, creative, client vanilla đã nhận resource pack.

**A. Khởi động và nạp**
- [ ] Console không có `ERROR`/`Exception` khi server start
- [ ] `/oraxen reload all` không báo lỗi
- [ ] `/mm reload` không báo lỗi (mob, skill đều load)
- [ ] Người chơi vào server nhận resource pack, không báo lỗi tải

**B. Item** (lặp cho từng item)
- [ ] `/oraxen give <tên> <id>` nhận được item
- [ ] Texture/model hiển thị đúng ở tay, inventory, item rơi, item frame
- [ ] Tên, lore đúng
- [ ] Chỉ số (damage, độ bền) đúng khi đánh thử
- [ ] Không bị đổi thành item khác khi vào anvil / enchant (kiểm tra có chủ ý)

**C. Recipe**
- [ ] Craft ra đúng item, đúng số lượng
- [ ] Recipe hiện trong recipe book (nếu bật)
- [ ] Nguyên liệu sai không ra kết quả

**D. Block**
- [ ] Đặt block: hiển thị đúng texture
- [ ] Phá bằng đúng công cụ: đúng thời gian, đúng drop
- [ ] Silk touch / fortune đúng như thiết kế
- [ ] Block không đổi hình khi có redstone/note block bên cạnh (nếu dùng noteblock)
- [ ] Sau restart server, block vẫn đúng

**E. Mob**
- [ ] `/mm mobs spawn RubyGolem` spawn được
- [ ] Máu, sát thương, tên hiển thị đúng
- [ ] Skill kích hoạt đúng điều kiện (`~onTimer`, `~onAttack`, ...)
- [ ] Hạt, âm thanh chạy, không spam
- [ ] Giết mob: drop đúng và đúng tỷ lệ (spawn 50-100 con để thống kê)
- [ ] Mob không crash server khi chết/chunk unload

**F. Hiệu năng**
- [ ] `/spark profiler` hoặc `/timings` lúc spawn 20+ mob: TPS ≥ 19
- [ ] Skill `~onTimer` không quá dày
- [ ] Dung lượng resource pack hợp lý, tải nhanh

**G. Độ bền / an ninh**
- [ ] Restart server giữa chừng: item và block giữ nguyên
- [ ] Thử dupe cơ bản (thả item + thoát, shift-click, hopper)
- [ ] Người chơi không OP không dùng được lệnh nội bộ (kiểm tra quyền)
- [ ] Join bằng client khác phiên bản (nếu hỗ trợ ViaVersion): pack vẫn hiển thị

### 7.3 Ma trận nghiệm thu

| Hạng mục | Số lượng | Pass | Fail | Ghi chú |
|---|---|---|---|---|
| Item | | | | |
| Recipe | | | | |
| Block | | | | |
| Mob | | | | |
| Skill | | | | |
| Hiệu năng | | | | |

**Tiêu chí hoàn thành P1:** 100% item/recipe pass, không lỗi console, TPS ổn định, resource pack nhận được trên client sạch.

### 7.4 Kiểm thử hồi quy

Sau mỗi thay đổi:
1. Chạy `validate.py`
2. Reload, xem console
3. Test lại mục A + phần vừa sửa
4. Commit Git kèm ghi chú đã test gì

---

## 8. Xử lý sự cố thường gặp

| Triệu chứng | Nguyên nhân thường gặp | Cách xử lý |
|---|---|---|
| Item hiện hộp tím-đen | Sai đường dẫn texture/model, pack chưa tải | Kiểm tra namespace trong model json, `/oraxen pack`, xoá cache pack của client |
| Item đúng nhưng không có texture | Thiếu `Pack` hoặc `custom_model_data` trùng | Kiểm tra `Pack`, không trùng ID |
| Recipe không craft được | Sai ký tự ingredient, item chưa load | Xem console, so shape với ingredients |
| Block đổi hình lạ | Trùng `custom_variation` | Mỗi block một variation riêng |
| Skill không chạy | Sai cú pháp / trigger | `/mm reload`, xem log, thử `/mm test` |
| Mob không drop item Oraxen | Cú pháp lệnh/placeholder sai | Test lệnh `oraxen give` bằng console trước |
| Lag khi nhiều mob | Skill `onTimer` dày, hạt nhiều | Giảm tần suất, giảm số hạt |

---

## 9. Danh sách việc cần làm (TODO)

- [ ] Kiểm tra giấy phép mod / asset
- [ ] Hoàn thành bảng kiểm kê mục 2
- [ ] Chốt phạm vi P1/P2, loại các cơ chế không làm được
- [ ] Dựng server test
- [ ] Chuyển asset + item P1
- [ ] Recipe P1
- [ ] Mob + skill P1
- [ ] Chạy `validate.py` + checklist 7.2
- [ ] Sửa lỗi, cân bằng
- [ ] Làm P2
- [ ] Đóng gói, viết README, đánh dấu phiên bản

---

*Gợi ý:* gửi cho mình danh sách item/mob của mod cụ thể (hoặc ảnh chụp bảng kiểm kê), mình sẽ sinh sẵn file `items/*.yml`, `recipes/*.yml` và `Mobs/*.yml` tương ứng.
