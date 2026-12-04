# ĐẶC TẢ NÂNG CẤP ENDLESSTRAVELER
## Hidden Recipe Discovery & Fish Trophy Display

> **Loại tài liệu:** Đặc tả tính năng đề xuất  
> **Dự án:** EndlessTraveler RPG Plugin  
> **Nền tảng mục tiêu:** Paper 26.3 · Java 25 · Oraxen 1.221.0 · MythicMobs Free 5.14.0  
> **Mốc nội dung đối chiếu:** Danh mục Câu Cá & Nấu Ăn EndlessTraveler v2.3.0  
> **Nguyên tắc:** Nâng cấp trực tiếp plugin hiện tại, không tạo plugin độc lập, không yêu cầu người chơi cài mod.

---

## 1. Mục tiêu nâng cấp

Bổ sung một vòng lặp tiến trình mới kết nối Fishing và Cooking:

1. Người chơi nâng cấp kỹ năng/cấp độ nấu ăn.
2. Người chơi khám phá và câu được loài cá đặc biệt.
3. Khi đồng thời thỏa mãn điều kiện, công thức bí ẩn được khám phá.
4. Người chơi có thể giữ lại cá quý để trưng bày thay vì bắt buộc đem nấu hoặc bán.
5. Món ăn bí mật trở thành phần thưởng cho quá trình khám phá, không chỉ là công thức mua trực tiếp.

Hai hệ thống cần triển khai:

- **Hidden Recipe Discovery:** khám phá công thức ẩn theo điều kiện.
- **Fish Trophy Display:** trưng bày cá đã câu dưới dạng vật phẩm trang trí có lưu dữ liệu.

## 2. Phạm vi và nguyên tắc không trùng lặp

### 2.1. Nội dung đã có, không tạo lại

Theo danh mục v2.3.0 được cung cấp, dự án đã có:

| Hạng mục | Hiện trạng | Quy tắc khi nâng cấp |
|---|---|---|
| Loài cá | 21 loài | Chỉ tham chiếu ID cá hiện có làm điều kiện mở khóa; không tự thêm cá nếu chưa có yêu cầu riêng |
| Cần câu | 6 cần T1–T6 | Không tạo bộ cần câu mới |
| Nhánh nâng cấp cần | FORTUNE, PRECISION, SWIFT, SPECIALIST | Không tạo nhánh thay thế |
| Mồi câu | 5 loại | Tái sử dụng hệ thống mồi hiện tại |
| Trạm bếp | Nồi nấu, vỉ nướng, thớt | Không tạo trạm bếp trùng chức năng |
| Dụng cụ | Dụng cụ bếp hiện có | Tái sử dụng thao tác khuấy/lật và dụng cụ hiện hành |
| Công thức | 20 công thức, gồm 16 món và 4 sơ chế | Công thức bí mật là nội dung bổ sung, phải kiểm tra trùng tên, ID, nguyên liệu và buff |
| Phẩm chất cá | POOR, NORMAL, FINE, EXCELLENT, PRISTINE | Tái sử dụng dữ liệu phẩm chất đang có |
| Độ hiếm cá | COMMON, UNCOMMON, RARE, EPIC, LEGENDARY | Tái sử dụng rarity đang có |
| Mũ đầu bếp | `et_hat_chef` | Không tạo item mới; chỉ xem xét tương tác với hệ thống cấp Bếp trưởng sau khi kiểm tra code |

Các ID cá hiện có có thể dùng làm điều kiện khám phá, ví dụ:

- `et_star_fish`
- `et_twilight_carp`
- `et_fish_galaxy_starfish`
- `et_fish_dragonfish`

Đây là ID có trong danh mục hiện tại. Không được suy diễn rằng các điều kiện mở khóa bên dưới đã tồn tại trong plugin.

### 2.2. Những phần phải kiểm tra trong source trước khi code

Tài liệu danh mục mô tả `required-level` trong recipe và hệ thống `/et cook`, nhưng cần kiểm tra mã nguồn thực tế để xác định:

- Tên class quản lý cấp độ nấu ăn và cách cộng Cooking XP.
- Cấu trúc lưu tiến trình người chơi trong SQLite.
- Cách recipe được nạp, hiển thị và kiểm tra điều kiện.
- Cách tạo Oraxen item và xác minh item ID.
- Cách hệ thống câu cá lưu metadata cá, cân nặng, phẩm chất và người câu.
- Cơ chế tương tác block/entity hiện có và bảo vệ khu vực.
- Cấu trúc lệnh admin, permission và reload config.

Không tự tạo một hệ thống Cooking Level thứ hai nếu hệ thống hiện tại đã có cấp độ tương ứng. Nếu cấp Bếp trưởng chưa tồn tại trong code, cần thống nhất rõ đó là cấp Cooking hiện tại hay một danh hiệu mở khóa riêng trước khi triển khai.

---

## 3. Tính năng A: Hidden Recipe Discovery

### 3.1. Mô tả

Công thức bí mật không xuất hiện đầy đủ trong danh sách công thức ban đầu. Người chơi phải đạt yêu cầu về cấp độ nấu ăn và hoàn thành điều kiện khám phá, thường là câu trúng một loài cá cụ thể.

Khi đủ điều kiện:

- Plugin ghi nhận công thức đã được khám phá cho người chơi.
- Hiển thị thông báo khám phá.
- Công thức xuất hiện trong Sổ Tay/GUI `/et cook`.
- Người chơi có thể xem nguyên liệu, trạm bếp, cấp độ yêu cầu và gợi ý chế biến theo thiết kế recipe.
- Công thức đã khám phá được lưu vĩnh viễn theo UUID người chơi.

**Quan trọng:** Điều kiện câu cá chỉ yêu cầu người chơi đã từng câu trúng cá mục tiêu. Không tiêu thụ cá dùng để mở khóa. Cá vẫn nằm trong túi đồ để người chơi bán, nấu hoặc trưng bày.

### 3.2. Điều kiện mở khóa

Mỗi công thức bí mật hỗ trợ kết hợp nhiều điều kiện:

| Điều kiện | Ý nghĩa |
|---|---|
| `required-level` | Cấp nấu ăn tối thiểu |
| `required-fish` | Phải từng câu trúng một hoặc nhiều ID cá cụ thể |
| `required-rarity` | Phải từng câu trúng cá có rarity yêu cầu |
| `required-quality` | Phải từng câu trúng cá đạt phẩm chất tối thiểu |
| `required-biome` | Phải câu cá tại biome quy định |
| `required-world` | Phải câu tại Overworld, Nether hoặc The End |
| `required-time` | Điều kiện thời gian DAY/NIGHT |
| `required-weather` | Điều kiện thời tiết nếu công thức cần |
| `required-achievement` | Thành tựu/nhiệm vụ khác, chỉ dùng khi hệ thống hiện tại hỗ trợ |

Mặc định, tất cả điều kiện được cấu hình trong một recipe là **AND**. Có thể hỗ trợ nhóm điều kiện thay thế **OR** ở phiên bản sau nếu thực sự cần, tránh làm cấu hình ban đầu phức tạp.

### 3.3. Công thức bí mật đề xuất

Các công thức dưới đây là **nội dung mới đề xuất**, chưa phải recipe đã có. Trước khi chốt, phải đối chiếu toàn bộ `cooking/recipes.yml` và buff để tránh trùng lặp.

| Tên đề xuất | Cấp Bếp trưởng | Điều kiện khám phá | Hướng chế biến |
|---|---:|---|---|
| Bí Mật Ánh Sao | 5 | Từng câu trúng `et_star_fish` | Món từ cá ánh sao, dùng trạm phù hợp |
| Tiệc Mộ Quang | 7 | Từng câu trúng `et_twilight_carp` đạt FINE trở lên | Món cá đặc biệt, thiên về Combat/Night |
| Đại Tiệc Ngân Hà | 9 | Từng câu trúng `et_fish_galaxy_starfish` | Món hiếm, buff khám phá/câu cá |
| Long Ngư Vô Vực | 10 | Từng câu trúng `et_fish_dragonfish` đạt EXCELLENT trở lên | Món cuối tuyến, buff cao nhưng tuân thủ giới hạn buff hiện tại |

Tên, cấp độ, nguyên liệu, thời gian nấu, XP và buff chỉ là giá trị thiết kế ban đầu. Không triển khai buff vượt trần hệ thống hiện có. Mỗi recipe mới phải có ID duy nhất và không tái sử dụng ID của recipe cũ.

### 3.4. Luồng trải nghiệm

1. Người chơi câu được cá mục tiêu.
2. Fishing system phát sự kiện cá được câu thành công.
3. Discovery service kiểm tra điều kiện của các công thức đang khóa.
4. Nếu đủ điều kiện, lưu trạng thái mở khóa vào SQLite.
5. Gửi thông báo khám phá và cập nhật GUI/Sổ Tay.
6. Khi mở `/et cook`, công thức đã khám phá được hiển thị và có thể chế biến nếu đủ cấp độ cùng nguyên liệu.

Không thực hiện kiểm tra mở khóa bằng cách quét toàn bộ inventory liên tục. Dùng sự kiện câu cá thành công và dữ liệu tiến trình đã lưu.

### 3.5. Thiết kế GUI

Trong GUI `/et cook`:

- Công thức đã khám phá: hiển thị icon món ăn, tên, cấp yêu cầu và trạng thái nguyên liệu.
- Công thức chưa khám phá: hiển thị icon bí ẩn/khóa, không tiết lộ toàn bộ nguyên liệu.
- Lore gợi ý có thể tiết lộ manh mối, ví dụ: “Một loài cá chỉ xuất hiện trong màn đêm đang giữ bí mật của món ăn này.”
- Khi người chơi đã đạt một phần điều kiện, có thể hiển thị tiến độ gợi ý mà không tiết lộ điều kiện còn lại nếu recipe được đánh dấu `hide-requirements`.
- Không cho phép mở khóa bằng cách bấm GUI hoặc gửi lệnh người chơi nếu chưa đủ điều kiện.

### 3.6. Cấu hình đề xuất

Ví dụ cấu hình minh họa. Tên file và schema cuối cùng phải theo kiến trúc config đang có:

```yaml
hidden-recipes:
  star_feast_secret:
    recipe-id: "star_feast_secret"
    result-item-id: "et_food_star_feast_secret"
    display-name: "Bí Mật Ánh Sao"
    enabled: true

    discovery:
      required-level: 5
      required-fish:
        - item-id: "et_star_fish"
          min-rarity: "RARE"
          min-quality: "NORMAL"

    visibility:
      hide-until-discovered: true
      hide-requirements: true
      hint: "Ánh sao dưới mặt nước có thể dẫn lối đến một công thức thất truyền."

    notification:
      title: "Công Thức Bí Mật!"
      message: "Bạn đã khám phá: Bí Mật Ánh Sao"

    persistence:
      permanent: true
```

Quy ước:

- `recipe-id` phải duy nhất.
- `result-item-id` phải là item Oraxen đã khai báo.
- `required-fish.item-id` phải tồn tại trong fish registry.
- `min-rarity` và `min-quality` phải dùng enum hiện có.
- Không tạo thêm cấp phẩm chất hoặc rarity mới chỉ để phục vụ công thức bí mật.
- Nếu hệ thống hiện tại lưu lịch sử cá đã câu, tái sử dụng dữ liệu đó; nếu chưa có, chỉ bổ sung bảng tiến trình tối thiểu cần thiết.

### 3.7. Lưu SQLite đề xuất

Có thể bổ sung bảng riêng, hoặc mở rộng schema hiện tại sau khi kiểm tra migration:

```sql
CREATE TABLE IF NOT EXISTS discovered_recipes (
    player_uuid TEXT NOT NULL,
    recipe_id TEXT NOT NULL,
    discovered_at INTEGER NOT NULL,
    discovery_source TEXT,
    PRIMARY KEY (player_uuid, recipe_id)
);
```

Nếu cần kiểm tra người chơi đã câu loài cá nào, ưu tiên lưu cờ tiến trình theo UUID và fish ID, không lưu toàn bộ lịch sử từng lần câu nếu không cần:

```sql
CREATE TABLE IF NOT EXISTS fishing_discoveries (
    player_uuid TEXT NOT NULL,
    fish_id TEXT NOT NULL,
    first_caught_at INTEGER NOT NULL,
    best_quality TEXT,
    best_weight REAL,
    PRIMARY KEY (player_uuid, fish_id)
);
```

Không tạo bảng trùng nếu database hiện tại đã có bảng Codex/collection có thể đáp ứng chính xác nhu cầu.

---

## 4. Tính năng B: Fish Trophy Display

### 4.1. Mục tiêu

Cho phép người chơi trưng bày cá đã câu trong nhà, căn cứ hoặc khu vực sinh tồn. Cá trưng bày cần giữ được danh tính và thông tin lần câu, không biến thành một item trang trí vô danh.

Hệ thống cần hỗ trợ tối thiểu:

- Giá trưng bày đặt trên mặt đất.
- Giá/khung treo tường.
- Cá được hiển thị bằng model 3D hoặc item display phù hợp resource pack.
- Thông tin cá được lưu khi server restart.
- Chủ sở hữu và quyền tháo cá được kiểm soát.

### 4.2. Hình thức trưng bày

**Giai đoạn 1: Giá cá đặt trên mặt đất**

- Một block/entity tương tác đại diện cho giá.
- Khi đặt cá lên giá, hiển thị model cá ở phía trên giá.
- Người chơi có thể xem thông tin bằng cách nhìn hoặc tương tác.

**Giai đoạn 2: Giá cá treo tường**

- Đặt một điểm neo/giá lên mặt tường hợp lệ.
- Cá hiển thị theo hướng mặt tường.
- Kiểm tra block hỗ trợ phía sau và tránh đặt xuyên tường.
- Xử lý hướng xoay theo hướng người chơi khi đặt.

**Giai đoạn 3: Bảng thành tích / bộ sưu tập**

- Cho phép trưng bày nhiều cá trên một bảng hoặc khu vực.
- Có thể hiển thị cá lớn nhất, cá hiếm nhất hoặc cá đầu tiên của người chơi.
- Chỉ triển khai sau khi hai kiểu giá cơ bản ổn định.

### 4.3. Dữ liệu hiển thị trên chiến lợi phẩm

Khi xem cá trưng bày, hiển thị:

| Trường | Nội dung |
|---|---|
| Tên cá | Tên hiển thị từ fish registry |
| Người câu | Tên người chơi đã câu được cá |
| Cân nặng | Giá trị kg của lần câu đó |
| Độ hiếm | COMMON đến LEGENDARY |
| Phẩm chất | POOR đến PRISTINE |
| Ngày câu | Thời điểm câu cá |
| Kỷ lục | Nhãn kỷ lục nếu cá đó là kỷ lục cá nhân/được xác định theo quy tắc |

Dữ liệu phải lấy từ metadata cá gốc. Không tạo lại cân nặng hoặc phẩm chất khi đặt lên giá.

### 4.4. Luồng đặt và tháo cá

**Đặt cá:**

1. Người chơi cầm cá EndlessTraveler hợp lệ.
2. Nhấp phải vào giá trưng bày còn trống.
3. Plugin xác minh item ID và metadata.
4. Lưu dữ liệu cá vào storage.
5. Tiêu thụ đúng một cá trong tay người chơi.
6. Spawn/cập nhật hình ảnh hiển thị.
7. Ghi chủ sở hữu và quyền truy cập.

**Tháo cá:**

1. Người có quyền nhấp phải/nhấn phím tương tác theo thiết kế.
2. Plugin tạo lại đúng item cá cùng metadata gốc.
3. Chỉ khi tạo item thành công mới xóa dữ liệu khỏi giá.
4. Nếu inventory đầy, thả item an toàn tại vị trí hợp lệ hoặc từ chối tháo và giữ nguyên cá trên giá theo cấu hình.
5. Không được có trường hợp vừa nhận lại cá vừa giữ cá trên giá.

### 4.5. Chống mất và nhân đôi vật phẩm

Đây là yêu cầu bắt buộc:

- Cập nhật storage và entity theo thứ tự an toàn.
- Có thao tác atomic/transaction khi có thể.
- Chặn thao tác tháo đồng thời từ hai người chơi.
- Khi server restart, khôi phục display từ dữ liệu đã lưu.
- Khi entity hiển thị bị xóa ngoài ý muốn, có thể tái tạo từ storage.
- Không phụ thuộc entity ID tạm thời làm dữ liệu gốc.
- Khi block/giá bị phá, xử lý cá bên trong theo quy tắc an toàn, không xóa im lặng.
- Không cho phép hopper, piston, explosion hoặc cơ chế vanilla làm mất dữ liệu cá.
- Kiểm tra quyền trước khi phá/tháo.
- Nếu người chơi mất kết nối giữa lúc đặt/tháo, trạng thái phải được khôi phục nhất quán khi đăng nhập/server khởi động lại.

### 4.6. Bảo vệ và quyền sở hữu

Quy tắc mặc định:

- Chủ sở hữu có thể đặt, xem, tháo và phá giá của mình.
- Người khác chỉ được xem.
- Có thể cho phép chia sẻ quyền tháo theo cơ chế trust nếu plugin đã có hệ thống quyền khu vực phù hợp.
- Admin có quyền quản trị và khôi phục.
- Không cho phép người chơi phá giá để lấy cá của người khác.
- Nếu khu vực có plugin bảo vệ ngoài, cần kiểm tra tương thích sự kiện block/entity; không bỏ qua protection của server.

Permission đề xuất:

```text
endlesstraveler.trophy.use
endlesstraveler.trophy.place
endlesstraveler.trophy.remove
endlesstraveler.trophy.admin
```

Tên permission chỉ là đề xuất, cần theo quy ước permission hiện tại của plugin.

### 4.7. Vật phẩm và resource pack

Tận dụng Oraxen cho item và model:

- `et_fish_trophy_stand`: Giá trưng bày cá đặt sàn.
- `et_fish_trophy_wall`: Giá treo cá tường.

Đây là ID mới đề xuất, cần kiểm tra trùng ID toàn bộ Oraxen trước khi thêm.

Model cá hiển thị:

- Tái sử dụng model/icon cá hiện tại nếu có thể.
- Nếu model item hiện tại không phù hợp để hiển thị ở kích thước lớn, tạo model display riêng nhưng vẫn tham chiếu cùng fish ID.
- Không tạo một item cá mới cho mỗi biến thể cân nặng/phẩm chất.
- Tên, lore và metadata của cá gốc phải được giữ nguyên khi lấy ra.
- Không yêu cầu mod client; chỉ dùng resource pack server và cơ chế hiển thị tương thích Paper.

### 4.7.1. Yêu cầu bắt buộc: model 3D cho cá Easter Egg

Các loài cá Easter Egg là vật phẩm sưu tầm đặc biệt, vì vậy **mỗi loài phải có model 3D riêng**. Không dùng icon 2D phóng to, không chỉ đổi màu texture của model cá thường và không dùng chung một hình dáng cho tất cả Easter Egg.

Yêu cầu thiết kế:

- Mỗi Easter Egg fish có silhouette/hình dáng 3D riêng, nhìn thoáng qua vẫn phân biệt được với cá thường và các Easter Egg khác.
- Model cần có chiều sâu, hình khối và texture riêng; dùng pixel-art/voxel style đồng bộ với resource pack EndlessTraveler.
- Khi cầm trên tay ở góc nhìn first-person/third-person, model phải hiển thị đúng tỷ lệ, không bị xoay sai, xuyên tay hoặc quá nhỏ.
- Khi đặt lên giá sàn hoặc giá treo tường, model phải hiển thị dạng 3D hoàn chỉnh, có transform riêng theo từng loài để căn chỉnh vị trí, góc xoay và kích thước.
- Tên, lore, cân nặng, rarity, quality và metadata vẫn lấy từ fish item hiện tại. Model 3D không được tạo thành một loại cá gameplay mới hoặc làm mất dữ liệu cá.
- Có thể dùng chung model giữa trạng thái cầm và trưng bày nếu chất lượng hiển thị đạt yêu cầu; nếu cần, tạo display model riêng nhưng vẫn liên kết cùng fish ID.
- Các loài cá thường có thể tiếp tục dùng model hiện có. Yêu cầu model 3D riêng này áp dụng bắt buộc cho nhóm Easter Egg.

Bổ sung cấu hình gợi ý cho từng loài:

```yaml
easter-egg-fish-models:
  enabled: true
  fish:
    et_easter_egg_fish_example:
      model-id: "et_easter_egg_fish_example"
      inventory-model: "et_easter_egg_fish_example_item"
      display-model: "et_easter_egg_fish_example_display"
      scale-held: 1.0
      scale-display: 1.25
      rotation-held: 0
      rotation-floor: 0
      rotation-wall: 90
```

Đây là schema minh họa, không phải ID cá đã tồn tại. Chỉ khai báo các Easter Egg fish thực sự được duyệt; không tự thêm `et_easter_egg_fish_example` vào registry. Tên model và cách khai báo Oraxen phải theo cấu trúc resource pack hiện tại.

**Tiêu chí nghiệm thu riêng:** mỗi Easter Egg fish có model 3D độc lập; kiểm tra trong inventory, tay người chơi, giá sàn và giá treo; không bị fallback về icon 2D khi resource pack tải thành công.

### 4.8. Cơ chế hiển thị kỹ thuật

Có thể dùng Display Entity của Minecraft/Paper để hiển thị model/item:

- `ItemDisplay` hoặc cơ chế display phù hợp cho model cá.
- Entity hiển thị là phần trình bày, không phải nguồn dữ liệu chính.
- Lưu vị trí, world, hướng, loại giá, chủ sở hữu và metadata cá trong SQLite.
- Dùng NamespacedKey/PersistentDataContainer để gắn định danh nội bộ cho entity nếu cần.
- Không lưu dữ liệu quan trọng duy nhất trên entity vì entity có thể bị xóa hoặc unload.
- Chỉ nạp/tái tạo display ở chunk đã load hoặc khi chunk được nạp; tránh force-load toàn bộ chunk.
- Khi unload chunk, không chạy vòng lặp cập nhật liên tục.
- Kiểm tra API Paper 26.3 thực tế trước khi chọn cách spawn, transform và persistence.

### 4.9. Cấu hình đề xuất

```yaml
fish-trophy:
  enabled: true

  stands:
    floor:
      item-id: "et_fish_trophy_stand"
      enabled: true
    wall:
      item-id: "et_fish_trophy_wall"
      enabled: true

  interaction:
    place: "RIGHT_CLICK"
    remove: "RIGHT_CLICK"
    owner-only-remove: true
    allow-admin-remove: true

  display:
    show-fish-name: true
    show-catcher: true
    show-weight: true
    show-rarity: true
    show-quality: true
    show-caught-date: true
    show-record-label: true

  protection:
    prevent-explosion-damage: true
    prevent-piston-movement: true
    prevent-hopper-transfer: true
    protect-contained-fish: true

  limits:
    max-stands-per-player: 30
    max-displays-per-chunk: 40
```

Giới hạn số lượng chỉ là mặc định đề xuất. Cần benchmark trên server thực tế và cho phép cấu hình. Không nên tạo quá nhiều Display Entity hoặc cập nhật chúng mỗi tick.

### 4.10. Lưu SQLite đề xuất

```sql
CREATE TABLE IF NOT EXISTS fish_trophy_stands (
    stand_id TEXT PRIMARY KEY,
    world_name TEXT NOT NULL,
    block_x INTEGER NOT NULL,
    block_y INTEGER NOT NULL,
    block_z INTEGER NOT NULL,
    facing TEXT,
    stand_type TEXT NOT NULL,
    owner_uuid TEXT NOT NULL,
    created_at INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS fish_trophy_contents (
    stand_id TEXT PRIMARY KEY,
    fish_id TEXT NOT NULL,
    fish_weight REAL NOT NULL,
    fish_rarity TEXT NOT NULL,
    fish_quality TEXT NOT NULL,
    catcher_uuid TEXT NOT NULL,
    caught_at INTEGER NOT NULL,
    fish_metadata TEXT,
    FOREIGN KEY (stand_id) REFERENCES fish_trophy_stands(stand_id)
);
```

Có thể lưu metadata mở rộng dưới dạng JSON hoặc serialized schema có version. Không serialize trực tiếp Java object không ổn định theo phiên bản. Cần có version dữ liệu để hỗ trợ migration.

---

## 5. Kết nối hai hệ thống

Tình huống trải nghiệm mong muốn:

1. Người chơi câu được `et_fish_galaxy_starfish`.
2. Fishing system lưu lần câu đầu tiên và metadata.
3. Discovery service kiểm tra điều kiện cấp Bếp trưởng.
4. Nếu đủ cấp, mở khóa công thức Đại Tiệc Ngân Hà.
5. Người chơi có thể giữ cá quý để trưng bày trên giá.
6. Người chơi câu thêm cá khác để chế biến món bí mật, không phải hy sinh cá dùng để mở khóa.

Nguyên tắc quan trọng: **khám phá công thức và sở hữu cá trưng bày là hai tiến trình độc lập**. Cá dùng để đáp ứng điều kiện mở khóa không bị tiêu thụ tự động.

---

## 6. Kiến trúc triển khai đề xuất

Tên class dưới đây là gợi ý kiến trúc, không khẳng định source hiện tại chưa có class tương đương. Trước khi tạo class mới, phải tìm và tái sử dụng manager/service hiện có.

### 6.1. Hidden Recipe

- `RecipeDiscoveryManager` hoặc mở rộng manager Cooking hiện tại:
  - Nhận sự kiện cá câu thành công.
  - Đánh giá điều kiện mở khóa.
  - Ghi nhận recipe đã khám phá.
  - Cung cấp trạng thái cho GUI.
- `HiddenRecipeRegistry`:
  - Đọc cấu hình recipe bí mật.
  - Kiểm tra ID, điều kiện và tham chiếu recipe.
- Tích hợp:
  - Fishing event hiện tại.
  - Cooking recipe registry hiện tại.
  - SQLite hiện tại.
  - GUI `/et cook` hiện tại.

### 6.2. Fish Trophy

- `FishTrophyManager`:
  - Đặt/tháo cá.
  - Quản lý quyền sở hữu.
  - Đồng bộ storage và display entity.
- `FishTrophyStorage`:
  - Lưu/đọc giá và cá đang trưng bày.
  - Migration và transaction.
- `FishTrophyListener`:
  - Tương tác đặt/tháo.
  - Bảo vệ khỏi phá block, explosion, piston và các tương tác không hợp lệ.
- Tích hợp:
  - Oraxen item IDs.
  - Fish registry/metadata hiện tại.
  - Paper Display Entity.
  - SQLite.

### 6.3. Hiệu năng

- Không quét tất cả người chơi hoặc toàn bộ world mỗi tick.
- Không force-load chunk để tìm trophy.
- Không spawn lại entity liên tục nếu display đang đúng trạng thái.
- Dùng cache theo chunk/world nếu cần, có invalidate khi thay đổi.
- Các thao tác database không được chặn main thread nếu có thể; dùng cơ chế async phù hợp và chỉ thao tác Bukkit/Paper API trên thread được phép.
- Có giới hạn cấu hình số giá và display trong chunk.
- Log lỗi có `stand_id`, world và tọa độ để admin xử lý.

---

## 7. Lệnh và quản trị đề xuất

Chỉ bổ sung lệnh nếu không trùng với command hiện tại:

```text
/et cook
```
- Giữ nguyên lệnh hiện có.
- Bổ sung trạng thái công thức đã khám phá/đang khóa.

```text
/et fish trophy
```
- Mở hướng dẫn sử dụng giá trưng bày hoặc GUI bộ sưu tập nếu được triển khai.

Lệnh admin đề xuất:

```text
/et admin trophy reload
/et admin trophy list
/et admin trophy remove <stand-id>
/et admin trophy restore <stand-id>
/et admin recipe-discovery status <player>
/et admin recipe-discovery unlock <player> <recipe-id>
/et admin recipe-discovery reset <player> <recipe-id>
```

- Lệnh unlock/reset chỉ dành cho admin có permission.
- Lệnh remove phải xử lý cá bên trong an toàn, không xóa item.
- Không thêm lệnh người chơi để tự mở khóa recipe.

---

## 8. Migration và tương thích dữ liệu

- Không đổi ID của cá, cần, mồi, nguyên liệu, recipe hoặc item hiện có.
- Không sửa metadata cá cũ theo cách làm mất cân nặng/phẩm chất.
- Nếu dữ liệu cá cũ chưa có `caught_at` hoặc `catcher_uuid`, phải có fallback rõ ràng; không tự bịa dữ liệu.
- Migration SQLite phải idempotent, chạy nhiều lần không tạo lỗi hoặc nhân bản dữ liệu.
- Có backup database trước migration.
- Nếu plugin tắt tính năng trophy, dữ liệu trưng bày vẫn được giữ lại.
- Nếu recipe bí mật bị xóa khỏi config, không tự xóa trạng thái đã khám phá của người chơi.
- Nếu Oraxen item bị thiếu, không xóa dữ liệu cá; log cảnh báo và cho phép admin khôi phục sau khi sửa config.

---

## 9. Kiểm thử và tiêu chí nghiệm thu

### 9.1. Hidden Recipe Discovery

- [ ] Người chơi chưa đủ cấp không mở khóa dù đã câu cá mục tiêu.
- [ ] Người chơi đủ cấp nhưng chưa câu cá mục tiêu vẫn bị khóa.
- [ ] Khi đủ tất cả điều kiện, recipe mở khóa đúng một lần.
- [ ] Cá dùng để mở khóa không bị tiêu thụ.
- [ ] Công thức đã mở vẫn còn sau relog/restart.
- [ ] Người chơi A mở khóa không làm người chơi B tự mở khóa.
- [ ] Không thể mở khóa bằng cách đưa cá vào inventory, đổi tên hoặc giả metadata.
- [ ] Cá có ID không hợp lệ không kích hoạt recipe.
- [ ] GUI hiển thị đúng trạng thái khóa/mở.
- [ ] Recipe mới không trùng ID, tên, nguyên liệu hoặc buff ngoài ý muốn với 20 công thức hiện tại.

### 9.2. Fish Trophy Display

- [ ] Đặt được cá hợp lệ lên giá sàn.
- [ ] Đặt được cá lên giá tường đúng hướng.
- [ ] Cá hiển thị đúng model và hướng.
- [ ] Tên, cân nặng, rarity, quality và người câu không bị thay đổi.
- [ ] Tháo cá nhận lại đúng item và metadata.
- [ ] Inventory đầy không làm mất cá.
- [ ] Hai người thao tác đồng thời không nhân đôi cá.
- [ ] Người không có quyền không thể tháo/phá giá của người khác.
- [ ] Explosion/piston/hopper không làm mất cá.
- [ ] Restart server và unload/reload chunk không làm mất display hoặc dữ liệu.
- [ ] Admin có thể khôi phục display bị lỗi từ SQLite.
- [ ] Tắt tính năng không làm mất dữ liệu đã lưu.

### 9.3. Hiệu năng và tương thích

- [ ] Không phát sinh task chạy mỗi tick cho từng trophy.
- [ ] Không force-load chunk.
- [ ] Không có lỗi console khi restart/reload.
- [ ] Không xung đột với Oraxen, hệ thống bảo vệ khu vực và các listener hiện có.
- [ ] Người chơi dùng Vanilla Client với resource pack server, không cần mod.
- [ ] Chạy kiểm tra plugin trên Paper 26.3 và Java 25.

---

## 10. Thứ tự triển khai

### Phase 0 — Audit source

- Tìm Cooking Level, recipe registry, fishing success event, fish metadata và SQLite schema.
- Đối chiếu ID recipe/item hiện tại.
- Chốt các class cần mở rộng, tránh tạo manager trùng chức năng.
- Chốt tên/cấp/nguyên liệu/buff của từng recipe bí mật.

**Điều kiện hoàn thành:** có bảng mapping source class → chức năng mới và danh sách ID đã xác minh.

### Phase 1 — Hidden Recipe Discovery

- Bổ sung cấu hình recipe bí mật.
- Tích hợp sự kiện câu cá thành công.
- Lưu discovery theo UUID.
- Cập nhật GUI `/et cook`.
- Test điều kiện cấp độ, cá mục tiêu và persistence.

**Ưu tiên triển khai trước** vì phạm vi nhỏ hơn và tận dụng trực tiếp Fishing/Cooking hiện tại.

### Phase 2 — Floor Trophy

- Thêm item giá trưng bày.
- Đặt/tháo cá và lưu SQLite.
- Hiển thị model cá bằng Display Entity.
- Bảo vệ quyền sở hữu và xử lý restart.
- Test chống mất/nhân đôi.

### Phase 3 — Wall Trophy & Collection

- Thêm giá treo tường.
- Xử lý hướng xoay, block hỗ trợ và bảo vệ.
- Bổ sung bảng bộ sưu tập/kỷ lục nếu hiệu năng cho phép.

### Phase 4 — Polish

- Âm thanh/particle khi khám phá recipe.
- Thông báo cá kỷ lục.
- GUI bộ sưu tập và thống kê.
- Cân bằng số lượng giá tối đa và hiệu năng trên server thực tế.

---

## 11. Những điều không được làm

1. Không viết lại hệ thống câu cá hoặc nấu ăn hiện tại.
2. Không tạo thêm bộ cần câu, mồi, trạm bếp hay dụng cụ đã tồn tại.
3. Không tạo lại `et_hat_chef`; item này đã có trong danh mục.
4. Không tự thêm loài cá trùng với 21 loài hiện tại.
5. Không tạo recipe có ID hoặc buff trùng với recipe hiện tại.
6. Không tiêu thụ cá khi chỉ dùng cá làm điều kiện khám phá.
7. Không dùng Display Entity làm nơi lưu dữ liệu duy nhất.
8. Không cho phép tháo cá nếu thao tác có nguy cơ nhân đôi hoặc mất item.
9. Không yêu cầu client mod.
10. Không thêm rượu, bia hoặc hệ thống đồ uống có cồn.

---

## 12. Checklist trước khi giao cho AI/code agent

- [ ] Đọc source Java thực tế, không chỉ dựa vào tài liệu Markdown.
- [ ] Đọc toàn bộ config `fishing/` và `cooking/`.
- [ ] Đọc Oraxen item YAML để xác nhận ID và model.
- [ ] Đọc schema SQLite hiện tại và cơ chế migration.
- [ ] Tìm listener câu cá thành công và điểm cấp Fishing/Cooking XP.
- [ ] Xác minh cấp Bếp trưởng là Cooking Level hiện có hay danh hiệu mới.
- [ ] Xác minh toàn bộ recipe/buff để tránh trùng.
- [ ] Thiết kế migration có backup và rollback.
- [ ] Build bằng Java 25, kiểm thử trên Paper 26.3.
- [ ] Test đặt/tháo trophy, restart, chunk unload, inventory đầy và thao tác đồng thời.

**Kết quả mong muốn:** EndlessTraveler có tiến trình khám phá công thức bí mật gắn kết câu cá với nấu ăn, đồng thời có hệ thống trưng bày cá làm chiến lợi phẩm lâu dài. Hai tính năng bổ sung chiều sâu cho nội dung hiện tại mà không thay thế hoặc nhân bản các hệ thống đã có.
