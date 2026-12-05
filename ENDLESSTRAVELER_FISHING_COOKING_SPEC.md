# ĐẶC TẢ MỞ RỘNG FISHING & COOKING

## EndlessTraveler RPG Plugin --- Đặc tả gốc từ v2.2.1 (Đã triển khai v2.3.0 & mở rộng tại v2.4.0)

> **Trạng thái tài liệu:** **Đã triển khai hoàn chỉnh từ `v2.3.0` và mở rộng toàn diện ở `EndlessTraveler v2.4.0`** lên **25 loài cá** (gồm 4 cá Easter Egg 3D), **Giá Trưng Bày Cá 3D**, **28 công thức nấu ăn** (gồm **5 Công Thức Bí Mật**, **4 Đại Tiệc 3D đặt bàn**, **4 món Farm-to-Table**) cùng **Nông Trại & Chăn Nuôi 3D Mở Chung**.\
> **Tài liệu tra cứu trực tiếp bản sống:** [`EndlessTraveler/DANH_MUC_CAU_CA_VA_NAU_AN.md`](EndlessTraveler/DANH_MUC_CAU_CA_VA_NAU_AN.md)\
> **Nền tảng dự án:** Paper 26.3 · Java 25 · Oraxen 1.221.0 · MythicMobs
> Free 5.14.0\
> **Phạm vi:** Nâng cấp trực tiếp EndlessTraveler, không tạo plugin độc
> lập, không thay thế RPG Core.

------------------------------------------------------------------------

## 0. Mục tiêu và nguyên tắc

> **Làm rõ định hướng BreweryX:** EndlessTraveler KHÔNG bổ sung rượu,
> bia, đồ uống có cồn, say xỉn, chưng cất rượu hoặc hệ thống ủ đồ uống
> có cồn. BreweryX chỉ là tài liệu tham khảo về *cách thiết kế quy trình
> chế biến nhiều giai đoạn*. Những cơ chế phù hợp sẽ được chuyển hóa
> thành nấu ăn: chuẩn bị nguyên liệu, cho nguyên liệu đúng thứ tự, kiểm
> soát nhiệt, canh thời gian, khuấy/lật/kiểm tra món, dùng đúng dụng cụ
> và đánh giá chất lượng thành phẩm.

Mở rộng hai hoạt động sinh tồn đã có trong EndlessTraveler thành hệ
thống có chiều sâu hơn:

1.  **Fishing:** thêm bộ sưu tập cá, cá theo môi trường, độ hiếm, mồi
    câu, kích thước, phẩm chất, phần thưởng và sự kiện.
2.  **Cooking:** thêm nguyên liệu, công thức, phương pháp chế biến, xác
    suất chất lượng món ăn và buff tương thích với chỉ số RPG.
3.  Tái sử dụng hệ thống hiện có: `SurvivalManager.java`, `/et cook`,
    shop, Oraxen, Vault, Mana, EXP, SQLite và GUI.
4.  Không cài EvenMoreFish hoặc plugin Cooking khác vào server
    production nếu chúng cùng xử lý sự kiện câu cá/nấu ăn với
    EndlessTraveler. Dùng chúng làm tài liệu tham khảo, tránh hai plugin
    cùng sửa một lần câu hoặc cùng đăng ký recipe.
5.  Không làm mất item hoặc dữ liệu người chơi cũ. Mọi thay đổi ID, cấu
    trúc dữ liệu phải có migration.

### 0.1. Ngoài phạm vi

-   Không tạo nghề nghiệp/plugin Fishing riêng.
-   Không tạo nghề nghiệp/plugin Cooking riêng.
-   Không thay thế hệ thống chủng tộc, nguyên tố, kỹ năng, boss, trang
    bị, nhiệm vụ hoặc kinh tế hiện tại.
-   Không yêu cầu người chơi cài mod. Người chơi tiếp tục dùng Vanilla
    Client và resource pack server.
-   Không tự động đưa toàn bộ nội dung của modpack tham khảo vào server.

------------------------------------------------------------------------

## 1. Kiểm kê hiện trạng theo tài liệu dự án

Nguồn kiểm kê: `README.md`, `CHANGELOG.md`,
`ROADMAP_TAI_HIEN_MODPACK.md` và `COT_TRUYEN_ENDLESS_TRAVELER.md` do chủ
dự án cung cấp.

### 1.1. Fishing đã được tài liệu xác nhận ở v2.2.1

  Hạng mục               Trạng thái theo tài liệu   Ghi chú
  ---------------------- -------------------------- ----------------------------------------------
  Logic câu cá           Đã có                      Được ghi là nằm trong `SurvivalManager.java`
  Chuỗi combo            Đã có                      ×3: +10%; ×5: +20%; ×8: +30%
  Bonus trời mưa         Đã có                      +15%
  May Mắn Của Biển       Đã có                      +5% mỗi cấp
  Tổng bonus câu cá      Đã có                      Tối đa +60%
  Thời gian chờ cá cắn   Đã có                      Giảm tối đa 20%
  Cá Chép Mộ Quang       Đã có                      Ban đêm có hệ số ×1.5
  Cân nặng cá            Đã có                      Có chỉ số kg
  Phẩm chất cá           Đã có                      Tài liệu chưa nêu danh sách cấp
  Phần thưởng            Đã có                      Mana, Vault và EXP
  `et_star_fish`         Đã có                      Giao dịch hải sản trong shop
  `et_twilight_carp`     Đã có                      Được shop thu mua
  Rương Vực Sâu          Đã có                      Có thêm `et_boss_map` vào bảng kho báu

**Chưa đủ bằng chứng trong tài liệu:** số lượng loài cá hiện có; toàn bộ
ID cá; danh sách rarity; xác suất nền; điều kiện biome/world của từng
loài; cá theo thời tiết; mồi câu; sổ sưu tập; kích thước hiển thị; cách
lưu số liệu câu cá.

### 1.2. Cooking đã được tài liệu xác nhận

  -----------------------------------------------------------------------
  Hạng mục                Trạng thái theo tài     Ghi chú
                          liệu                    
  ----------------------- ----------------------- -----------------------
  Lệnh `/et cook`         Đã có                   GUI/hệ thống nồi nấu

  Nồi nấu                 Đã có                   Được mô tả là nấu 5 món

  Nguyên liệu nấu ăn      Đã có                   CHANGELOG ghi thêm 9
                                                  nguyên liệu

  Cửa hàng                Đã có                   Có giao dịch nguyên
                                                  liệu và hải sản

  Công thức               Đã có một phần          README ghi 19 công thức
                                                  tổng của plugin, không
                                                  xác định tất cả là công
                                                  thức nấu

  Thảo dược               Có trong roadmap        `et_herb_vital` được
                                                  nêu tên

  Buff món ăn             Có trong roadmap        Mục tiêu buff 10--15
                                                  phút, cần kiểm tra
                                                  implementation thực tế
  -----------------------------------------------------------------------

**Chưa đủ bằng chứng trong tài liệu:** danh sách ID của 9 nguyên liệu;
công thức nấu hiện có; số món ăn; chất lượng món ăn; xác suất nấu;
Cooking Level; thất bại nấu; buff cụ thể và thời lượng từng món.

### 1.3. Kết luận kiểm kê

Không viết lại Fishing hoặc Cooking từ đầu. Trước khi code, cần mở mã
nguồn `SurvivalManager.java`, GUI `/et cook`, item YAML Oraxen,
recipe/config và phần lưu SQLite để lập bảng ID/chức năng thực tế. Tài
liệu dự án chỉ là căn cứ kiểm kê ban đầu, không thay cho kiểm tra source
code.

------------------------------------------------------------------------

## 2. Nghiên cứu hệ thống có sẵn để tham khảo

Các dự án dưới đây là **nguồn tham khảo thiết kế**, không phải
dependency bắt buộc.

### 2.1. Fishing --- EvenMoreFish

-   Trang chủ/tài liệu: https://evenmorefish.github.io/EvenMoreFish/
-   GitHub: https://github.com/EvenMoreFish/EvenMoreFish
-   Modrinth: https://modrinth.com/plugin/evenmorefish
-   Giấy phép GitHub được công bố: MIT.
-   Mô tả dự án công bố hơn 70 cá mặc định; cá custom; rarity; kích
    thước; mồi; shop; cuộc thi; GUI; điều kiện biome/region;
    PlaceholderAPI.
-   Tài liệu Requirements cho thấy có thể giới hạn cá theo biome,
    biome-set, giờ trong game, loại câu (Vanilla/Lava/Void), world và
    cuộc thi.
-   Weight System dùng trọng số để tính xác suất, thay vì bắt buộc tổng
    tỷ lệ phải nhập đúng 100%. Mồi có thể cộng/trừ/nhân/chia trọng số
    của rarity hoặc cá.

**Nên học:** 1. Cấu trúc dữ liệu Fish Registry và Rarity Registry. 2.
Điều kiện xuất hiện cá theo biome/time/world. 3. Bait modifier và cách
tính weighted chance. 4. Fish size/weight và định giá theo kích thước.
5. Fish journal/collection, GUI, shop và leaderboard. 6. Fishing
competition có lịch, bossbar và phần thưởng.

**Không nên bê nguyên:** lệnh `/emf`, shop riêng, economy riêng, hệ
thống bắt cá riêng hoặc event listener của EvenMoreFish. EndlessTraveler
phải tiếp tục sở hữu flow câu cá và tích hợp với `SurvivalManager`.

### 2.2. Fishing --- các dự án phụ để đối chiếu

  --------------------------------------------------------------------------------
  Dự án              Điểm tham khảo Nguồn
  ------------------ -------------- ----------------------------------------------
  MythicRod          Drop table có  https://modrinth.com/mod/mythicrod
                     trọng số,      
                     biome, quyền,  
                     tier cần câu,  
                     GUI editor,    
                     thống kê và    
                     API            

  MoripaFishing      Định nghĩa cá  https://github.com/morinoparty/MoripaFishing
                     bằng JSON;     
                     điều kiện      
                     world, biome,  
                     weather, time  

  FreshFishing       Kích thước cá, https://modrinth.com/mod/freshfishing
                     rarity, biome  
                     restriction,   
                     economy        

  DP-CustomFishing   Minigame thao  https://modrinth.com/project/duHqnaJZ
                     tác, rank cá,  
                     chiều dài, giá 
                     bán, cuộc thi  
  --------------------------------------------------------------------------------

Các dự án trên có phạm vi tương tự nhưng cần kiểm tra phiên bản Paper
26.3, Java 25, license và khả năng tương thích trước khi dùng bất kỳ mã
nguồn/tài nguyên nào.

### 2.3. Cooking --- tài nguyên hình ảnh và cơ chế

**Cooking Expansion --- MCModels** - Trang:
https://mcmodels.net/products/8544/cooking-expansion - Công bố 62 món
ăn/đồ uống. - Có cấu hình cho Oraxen và ItemsAdder. - Texture 16×16;
trang sản phẩm ghi cập nhật gần nhất 02/09/2026. - Giá hiển thị tại thời
điểm nghiên cứu: 10.99 USD, có thể thay đổi.

**RPG Food Pack Volume 1 --- MCModels** - Trang:
https://mcmodels.net/products/9773/rpg-food-pack-volume-1 - Công bố 25
món ăn, cấu hình Oraxen/ItemsAdder và resource pack mặc định. - Texture
32×32. - Trang ghi Oraxen tested trên 1.19; phải kiểm tra lại cấu
hình/model trên 26.3 trước khi mua/dùng.

**Christmas Workshop Food --- MCModels** - Trang:
https://mcmodels.net/products/18142/christmas-workshop-food - Công bố 21
model thực phẩm trang trí, có cấu hình Oraxen. - Trang sản phẩm ghi
Oraxen tested 1.20.x--26.x. - Đây thiên về đồ trang trí theo mùa, không
phải bộ cơ chế nấu ăn.

**Cooking Mechanics --- Modrinth** - Trang:
https://modrinth.com/plugin/cooking-mechanics - Tham khảo bàn/thớt lắp
món, dụng cụ nấu và quy trình chế biến. - Không yêu cầu resource pack. -
Tài liệu mô tả món ăn no hơn và có tương tác với dân làng; không phải hệ
Cooking Level/quality giống mục tiêu EndlessTraveler.

### 2.4. Vai trò của Oraxen

Tài liệu Oraxen: - Items: https://docs.oraxen.com/configuration/items -
Recipes: https://docs.oraxen.com/configuration/recipes

Oraxen hiện là nền tảng item và resource pack của EndlessTraveler.
Oraxen hỗ trợ item custom và recipe dạng shaped, shapeless, furnace,
blasting, campfire, smoking, brewing, cauldron và một số loại khác.

**Quyết định tích hợp:** - Oraxen quản lý ID item, texture/model, tên,
lore và resource pack. - EndlessTraveler quản lý điều kiện câu cá, xác
suất, trọng lượng, phẩm chất, công thức đặc biệt, xác suất nấu, Cooking
XP, buff và lưu dữ liệu. - Recipe Oraxen chỉ dùng cho công thức vanilla
đơn giản nếu phù hợp. - Nồi nấu `/et cook` tiếp tục là cơ chế nấu đặc
biệt để hỗ trợ xác suất và chất lượng. Không chuyển toàn bộ sang recipe
furnace vì sẽ mất khả năng xử lý xác suất theo kỹ năng.

------------------------------------------------------------------------

## 3. Đặc tả Fishing Expansion

### 3.1. Mục tiêu trải nghiệm

Người chơi câu cá để: - Thu thập các loài cá và hoàn thành Fish Codex. -
Khám phá biome, thời điểm và điều kiện để tìm cá riêng. - Tăng giá trị
cá qua cân nặng, phẩm chất và rarity. - Dùng cá làm nguyên liệu nấu,
bán, làm nhiệm vụ hoặc chế tạo. - Săn cá đặc biệt và tham gia sự kiện
câu cá.

### 3.2. Fish Registry

Mỗi loài cá có một định nghĩa dữ liệu độc lập:

  Trường                  Ý nghĩa
  ----------------------- --------------------------------------------------
  `id`                    ID nội bộ ổn định, ví dụ `et_fish_twilight_carp`
  `item_id`               ID Oraxen của vật phẩm cá
  `display_name`          Tên hiển thị
  `rarity`                Cấp độ hiếm
  `biomes`                Danh sách biome cho phép
  `worlds`                World/dimension cho phép
  `time`                  Khung giờ Minecraft
  `weather`               Điều kiện thời tiết
  `fishing_type`          Nước thường, lava hoặc void nếu được hỗ trợ
  `weight_range`          Khoảng cân nặng kg
  `quality_weights`       Trọng số phẩm chất
  `base_value`            Giá trị cơ bản
  `cooking_tags`          Nhóm nguyên liệu dùng trong công thức
  `rewards`               Mana/EXP/Vault hoặc tiến trình
  `collection_category`   Nhóm hiển thị trong Codex

Mọi trường có thể không áp dụng phải được bỏ qua hoặc để trống hợp lệ;
không buộc mỗi loài cá phải có đủ mọi điều kiện.

### 3.3. Rarity

Đề xuất 5 cấp chính:

  Rarity      Màu gợi ý    Vai trò
  ----------- ------------ -------------------------------------
  Common      Xám/trắng    Cá phổ biến, nguyên liệu cơ bản
  Uncommon    Xanh lá      Nguyên liệu thường dùng
  Rare        Xanh dương   Cá đặc sản biome
  Epic        Tím          Cá khó tìm, nguyên liệu món cao cấp
  Legendary   Vàng/cam     Cá độc nhất, nhiệm vụ/bộ sưu tập

Không hard-code xác suất trong Java. Rarity phải cấu hình được bằng
YAML.

Xác suất nên dùng weighted selection:
`P(item) = effective_weight(item) / sum(effective_weight(valid_items))`

Chỉ các cá vượt qua điều kiện biome/time/weather/world mới tham gia tập
lựa chọn. Nhờ đó, thêm cá không buộc phải cân lại tổng 100% toàn hệ
thống.

**Tỷ lệ khởi đầu chỉ để playtest, không phải tỷ lệ chốt:** Common 55%,
Uncommon 25%, Rare 13%, Epic 5.5%, Legendary 1.5%. Sau khi có telemetry
thực tế phải cân bằng lại.

### 3.4. Điều kiện câu cá

Hỗ trợ cấu hình: - Biome và nhóm biome. - Overworld/Nether/The End hoặc
world cụ thể. - Ban ngày/ban đêm và khoảng giờ. - Mưa/không mưa. - Độ
sâu hoặc loại vùng nước nếu có thể xác định ổn định. - Loại cần câu và
mồi. - Chương nhiệm vụ/permission nếu cá gắn với tiến trình. - Fishing
event đang hoạt động.

Ưu tiên kiểm tra điều kiện theo thứ tự: world → biome → thời gian/thời
tiết → loại câu → cần/mồi → tiến trình. Nếu không có cá hợp lệ, fallback
về loot/cá vanilla theo cấu hình, không để người chơi mất lượt câu hoặc
spam lỗi console.

### 3.5. Cần câu và mồi

Cần câu là item Oraxen, nhưng logic thuộc plugin.

Chỉ số gợi ý: - `luck_bonus`: tăng trọng số cá hiếm. - `bite_speed`:
giảm thời gian chờ, phải cộng dồn có giới hạn. - `size_bonus`: tăng phân
phối kích thước. - `rarity_access`: mở khóa nhóm cá theo tiến trình.

Mồi: - Mồi phổ thông: tăng cơ hội cá Common/Uncommon. - Mồi sông: tăng
trọng số cá sông. - Mồi biển: tăng trọng số cá đại dương. - Mồi đêm:
tăng trọng số cá hoạt động ban đêm. - Mồi ma thuật: tăng cơ hội cá
Rare/Epic nhưng giới hạn theo cooldown hoặc độ bền.

Không để mồi nhân tất cả rarity cùng lúc đến mức làm mất ý nghĩa độ
hiếm. Hiển thị tác dụng mồi trong lore/GUI.

### 3.6. Trọng lượng và phẩm chất cá

Giữ cân nặng kg đang có. Bổ sung phân phối theo từng loài: - Mỗi loài có
min/max kg. - Phân phối ưu tiên kích thước trung bình, cá cực lớn rất
hiếm. - Có thể cộng `size_bonus` từ cần câu, mồi và combo nhưng phải có
hard cap. - Lưu cân nặng của từng cá vào metadata/PDC của item, không
dùng tên hiển thị làm dữ liệu.

Phẩm chất đề xuất: - Poor - Normal - Fine - Excellent - Pristine

Phẩm chất ảnh hưởng giá bán và hiệu quả làm nguyên liệu; không được tự
động biến cá Common thành nguyên liệu Legendary. Rarity của loài và phẩm
chất của cá là hai thuộc tính riêng.

### 3.7. Fish Codex

Bổ sung GUI `/et fish` hoặc một mục trong Sổ Tay `/et`: - Tổng số loài
đã phát hiện / tổng số loài. - Bộ lọc theo rarity, biome, dimension. -
Loài chưa bắt hiển thị silhouette hoặc dấu `???`. - Chi tiết cá: mô tả,
rarity, biome, giờ, thời tiết, cân nặng kỷ lục. - Lưu `first_caught_at`,
`total_caught`, `largest_weight`, `best_quality`. - Chỉ ghi nhận khi cá
được câu hợp lệ, tránh item giả từ lệnh give làm tăng collection.

### 3.8. Tích hợp nhiệm vụ và kinh tế

-   Có thể tạo nhiệm vụ bắt một loài cá, bắt cá theo biome, đạt trọng
    lượng tối thiểu hoặc nộp cá phẩm chất cao.
-   Cá đặc biệt có thể dùng làm nguyên liệu boss quest, crafting hoặc
    món ăn.
-   Giữ giao dịch `et_star_fish`, `et_twilight_carp` hiện có; kiểm tra
    giá trước khi thay đổi.
-   Bổ sung cuộc thi câu cá theo ngày/tuần ở phase sau: cá lớn nhất,
    tổng cân nặng, cá hiếm đầu tiên.

------------------------------------------------------------------------

## 4. Đặc tả Cooking Expansion

### 4.1. Mục tiêu

Nâng cấp `/et cook` từ nồi nấu cơ bản thành hệ chế biến có: - Nguyên
liệu cá, thịt, rau củ, nấm, thảo dược, gia vị. - Công thức nhiều nguyên
liệu. - Nhiều nhóm món ăn: nướng, súp/hầm, chiên, món đặc biệt. -
Cooking XP/Level. - Xác suất chất lượng thành phẩm. - Buff tương thích
với HP, Mana, Strength, Agility và phòng thủ.

### 4.2. Giữ nồi nấu 5 món

Không xóa hoặc thay đổi đột ngột giao diện nồi nấu 5 món hiện có. Nâng
cấp theo hướng: - Giữ 5 ô nguyên liệu và luồng tương tác hiện tại nếu
source code xác nhận. - Thêm kiểm tra recipe và trạng thái nấu. - Có nút
xem công thức, thông tin nguyên liệu, tỷ lệ chất lượng. - Có nút bắt đầu
nấu và kết quả. - Khi đóng GUI, lỗi hoặc server restart, nguyên liệu
phải được trả lại hoặc transaction được khôi phục an toàn. - Chặn item
`et_*` bị dùng sai trong crafting/furnace vanilla theo cơ chế bảo vệ
custom item hiện tại.

### 4.3. Recipe Registry

Mỗi công thức định nghĩa: - `id`, `result_item_id`, `ingredients`,
`amounts`. - `station`: pot, campfire, smoker, furnace hoặc station
tương lai. - `base_cooking_time`. - `required_cooking_level`. -
`base_success_chance`. - `quality_weights`. - `cooking_xp`. - `buffs`. -
`unlock_condition`. - `tags` và `category`.

Ví dụ minh họa, chưa phải ID đã tồn tại: - Cá + muối + thảo dược → Cá
Nướng Thảo Mộc. - Cá + rau củ + nấm → Súp Hải Sản. - Cá Legendary + gia
vị hiếm → Đại Tiệc Biển Sâu.

### 4.4. Cooking Level

Cooking Level là tiến trình phụ của người chơi, không phải Player Level
mới và không thay thế cấp nhân vật.

-   XP nhận theo độ phức tạp và độ hiếm của recipe.
-   Không thưởng XP đầy đủ khi nấu đi nấu lại công thức rẻ nhất.
-   Có thể giới hạn XP lặp theo recipe/ngày hoặc dùng diminishing
    returns.
-   Level mở khóa recipe, tăng xác suất thành công và chất lượng.
-   Không để Cooking Level cao tạo món ăn mạnh vượt trần combat của
    chương.

Tên hiển thị: `Cooking Level`; dữ liệu lưu trong player profile hiện có.

### 4.5. Công thức xác suất chất lượng

Cần phân biệt: 1. **Success chance:** món ăn có được chế biến thành công
không. 2. **Quality roll:** nếu thành công, món ăn đạt phẩm chất nào.

Gợi ý công thức:
`success = clamp(base_success + level_bonus + station_bonus + ingredient_bonus - difficulty_penalty, min, max)`

`quality_weight = base_quality_weight + cooking_level_adjustment + ingredient_quality_adjustment`

-   Không để level một mình quyết định toàn bộ kết quả.
-   Nguyên liệu hỏng/không phù hợp làm giảm success hoặc quality.
-   Nguyên liệu hiếm tăng tiềm năng chất lượng, không đảm bảo Legendary.
-   Gia vị và dụng cụ có thể bổ sung bonus nhỏ.
-   Hiển thị xác suất trước khi bắt đầu nếu người chơi có đủ thông tin;
    không tiết lộ các bonus ẩn của công thức bí mật.

### 4.6. Quality tiers

Đề xuất: \| Quality \| Ý nghĩa \| Hướng hiệu quả \| \|---\|---\|---\| \|
Terrible \| Nấu lỗi/cháy \| Hồi đói rất thấp hoặc không có buff \| \|
Poor \| Kém \| Hồi phục thấp \| \| Normal \| Bình thường \| Hiệu quả cơ
bản \| \| Good \| Tốt \| Hiệu quả tăng nhẹ \| \| Excellent \| Xuất sắc
\| Hiệu quả tốt, có thể thêm buff \| \| Legendary \| Tuyệt phẩm \| Buff
hiếm, thời lượng/hiệu quả cao hơn có giới hạn \|

**Lưu ý:** `Terrible` không nên biến thành vật phẩm gây độc hoặc trừ máu
quá nặng. Tránh phạt người chơi quá mức khi họ thử công thức mới.

### 4.7. Buff thức ăn

Buff phải đi qua hệ thống Attribute/Effect của EndlessTraveler, không tự
tạo hệ combat thứ hai.

Nhóm buff: - Sinh tồn: hồi HP, giảm sát thương nhận vào. - Mana: hồi
Mana theo thời gian hoặc tăng Mana tối đa tạm thời. - Sức mạnh: tăng sát
thương trong giới hạn. - Linh hoạt: tăng tốc độ di chuyển. - Khám phá:
tăng Luck hoặc giảm thời gian câu. - Kháng nguyên tố: giảm sát thương hệ
tương ứng ở mức nhỏ.

Quy tắc: - Buff cùng nhóm không cộng vô hạn; món mới refresh hoặc thay
món cũ theo quy tắc rõ ràng. - Buff khác nhóm có thể cùng tồn tại nếu
không vượt cap. - Boss damage cap, elemental cap và giới hạn chỉ số hiện
tại vẫn có hiệu lực. - Thời lượng cơ bản có thể bắt đầu ở 5--10 phút;
món cao cấp tối đa 10--15 phút theo roadmap hiện tại, sau đó playtest. -
Không để thức ăn thay thế potion, mana elixir hoặc trang bị.

### 4.8. Nguyên liệu kém và món dở

Đây là yêu cầu gameplay quan trọng: - Nguyên liệu hỏng, cháy, quá hạn
(nếu sau này có hệ freshness), hoặc không tương thích làm tăng
`difficulty_penalty`. - Cá có phẩm chất Poor làm giảm chất lượng đầu ra
tiềm năng. - Cá có phẩm chất Excellent/Pristine mở thêm bonus nguyên
liệu. - Không dùng một công thức chung khiến mọi cá cho ra cùng món;
`cooking_tags` xác định nhóm công thức.

------------------------------------------------------------------------

## 5. Resource Pack và bộ hình ảnh

### 5.1. Nguyên tắc asset

-   Tận dụng Oraxen hiện tại, không thêm ItemsAdder song song.
-   Giữ phong cách icon 32×32 hiện có của EndlessTraveler; có thể dùng
    texture 16×16 cho món nhỏ nếu đồng nhất với pack nguồn.
-   Các item quan trọng cần có icon riêng: cá, nguyên liệu, mồi, cần
    câu, món ăn, gia vị, dụng cụ.
-   Không dùng ảnh preview của pack làm texture cuối; chỉ dùng asset có
    quyền sử dụng hợp lệ.
-   Kiểm tra model, CustomModelData/item model, font, namespace và atlas
    trên MC 26.3.
-   Giữ nguyên ID item cũ; thêm ID mới theo namespace `et_`.

### 5.2. Danh sách nhóm asset cần chuẩn bị

**Fishing** - Cá sông, cá hồ, cá biển, cá đầm lầy. - Cá hang động/phát
sáng. - Cá Nether và End. - Cá hiếm/Legendary. - Mồi câu theo môi
trường. - 3--4 tier cần câu. - Icon Fish Codex, trophy và vật phẩm sự
kiện.

**Cooking** - Cá sống, cá đã sơ chế, cá nướng. - Thịt và rau củ. - Nấm,
thảo dược, gia vị. - Súp, món hầm, món chiên, món nướng, món đặc biệt. -
Dụng cụ nấu và icon trạng thái chất lượng.

### 5.3. Gói resource pack tham khảo

  -----------------------------------------------------------------------
  Gói                     Nội dung                Khuyến nghị
  ----------------------- ----------------------- -----------------------
  Cooking Expansion       62 món ăn/đồ uống,      Ứng viên chính để tham
                          Oraxen config, 16×16    khảo/bổ sung visual

  RPG Food Pack Vol.1     25 món, Oraxen config,  Hợp phong cách RPG;
                          32×32                   phải kiểm tra tương
                                                  thích hiện tại

  Christmas Workshop Food 21 model thực phẩm      Chỉ dùng cho sự
                          trang trí               kiện/mùa lễ

  EvenMoreFish default    Ví dụ item cá, tên,     Tham khảo cách trình
  fish assets             rarity, size            bày, kiểm tra license
                                                  trước khi tái sử dụng
  -----------------------------------------------------------------------

Không mua hoặc nhập pack trước khi kiểm tra: số file thực tế, license,
phiên bản cấu hình Oraxen, quyền sử dụng trên server công khai, và khả
năng chuyển ID/texture vào namespace `endlesstraveler`.

------------------------------------------------------------------------

## 6. Kiến trúc tích hợp đề xuất

### 6.1. Phân chia trách nhiệm (không quy định cấu trúc package nội bộ)

Đặc tả này không áp đặt cây thư mục, package hoặc danh sách class Java
mới. Khi triển khai, cần audit source hiện có và chỉnh sửa đúng các điểm
tích hợp đang tồn tại. Oraxen quản lý item/model/texture;
EndlessTraveler giữ logic gameplay, dữ liệu người chơi, xác suất, công
thức và buff.

### 6.2. Nguồn dữ liệu cấu hình

Đề xuất đặt file trong `plugin-source/src/main/resources/`:

``` text
fishing/
  fish.yml
  rarities.yml
  baits.yml
  rods.yml
  conditions.yml
  competitions.yml

cooking/
  ingredients.yml
  recipes.yml
  quality.yml
  buffs.yml
```

Nếu dự án đang dùng cấu trúc resource khác, ưu tiên tuân theo cấu trúc
thật thay vì tạo thêm thư mục trùng chức năng.

### 6.3. Item ID

-   Giữ nguyên `et_star_fish`, `et_twilight_carp` và 9 nguyên liệu cũ.
-   Không đổi ID chỉ để đồng bộ tên.
-   ID mới phải có prefix `et_fish_`, `et_bait_`, `et_rod_`, `et_food_`,
    `et_ingredient_`.
-   Dữ liệu cá đã câu phải lưu rarity, species, weight, quality trong
    PersistentDataContainer hoặc metadata ổn định; không parse lore để
    tính toán.

### 6.4. SQLite và lưu dữ liệu

Tận dụng database hiện có. Có thể bổ sung bảng: -
`player_fishing_stats` - `player_fish_codex` - `player_cooking_stats` -
`player_recipe_unlocks` - `player_food_buffs` nếu buff cần tồn tại qua
restart.

Không lưu mỗi lần câu hụt thành một record chi tiết nếu không cần thiết;
dùng counter tổng hợp để giảm ghi database.

### 6.5. Hiệu năng và chống exploit

-   Không scan toàn bộ world hoặc toàn bộ entity để tìm điều kiện câu.
-   Không dùng task chạy mỗi tick cho mọi người chơi nếu chỉ cần xử lý
    lúc câu.
-   Cache registry sau reload.
-   Random selection chỉ chạy trên danh sách cá hợp lệ.
-   GUI phải xác minh item bằng PDC/Oraxen ID, không tin display name.
-   Nấu ăn phải dùng transaction: khóa nguyên liệu → xác nhận recipe →
    roll kết quả → trừ nguyên liệu → trao output; rollback nếu lỗi.
-   Chặn nhân đôi item khi đóng GUI, disconnect hoặc server shutdown.
-   Kiểm tra quyền admin khi give cá/món; lệnh give không tự tăng Codex.
-   Tương thích `CustomItemProtectionListener` và cơ chế chống dùng
    `et_*` sai trong vanilla recipes.

------------------------------------------------------------------------

## 7. GUI và trải nghiệm người chơi

### 7.1. Fishing Codex

-   Trang tổng quan: số cá đã phát hiện.
-   Tab: River, Ocean, Swamp, Cave, Nether, End, Special.
-   Bộ lọc rarity.
-   Tooltip: cân nặng kỷ lục, biome, thời gian, điều kiện.
-   Loài chưa bắt: ẩn tên hoặc hiện `???`.
-   Không bắt buộc người chơi mở GUI sau mỗi lần câu; thông báo bắt cá
    phải gọn.

### 7.2. Cooking GUI

-   Tab nguyên liệu.
-   Tab công thức đã mở khóa.
-   Tab món ăn đã biết.
-   Khu vực 5 ô nồi nấu hiện tại.
-   Hiển thị yêu cầu nguyên liệu và Cooking Level.
-   Xác suất chất lượng dự kiến hoặc mức dự báo.
-   Kết quả nấu có tên, màu rarity/quality, lore, buff và thời lượng.
-   Nút xem công thức chưa mở khóa có thể hiện hint, không lộ toàn bộ bí
    mật.

### 7.3. Lệnh đề xuất

  Lệnh                                     Tác dụng
  ---------------------------------------- ---------------------------------
  `/et fish`                               Mở Fish Codex
  `/et cook`                               Giữ lệnh hiện tại, nâng cấp GUI
  `/et fish stats`                         Xem thống kê câu cá
  `/et cooking`                            Xem Cooking Level và tiến trình
  `/et admin fish reload`                  Reload cấu hình câu cá
  `/et admin fish give <player> <id>`      Admin give cá
  `/et admin cooking reload`               Reload cấu hình nấu
  `/et admin cooking give <player> <id>`   Admin give món/nguyên liệu

Lệnh admin phải được đưa vào command tree/permission hiện có, không tạo
quyền rộng hơn `endlesstraveler.admin`.

------------------------------------------------------------------------

## 8. Tích hợp cốt truyện và tiến trình

Cốt truyện EndlessTraveler đã có nhánh `LEISURE` dành cho sinh tồn, câu
cá, nấu ăn và pet. Giữ hai hệ thống ở nhánh phụ, không chen vào MAIN
hoặc khóa tiến trình Boss.

Gợi ý nội dung: - Nhiệm vụ phát hiện 5 loài cá đầu tiên. - Câu một cá
đặc sản ở Rừng Mộ Quang. - Bắt cá ban đêm. - Nấu món đầu tiên. - Chế
biến món Good/Excellent. - Nộp món ăn cho NPC/nhân vật hướng dẫn. - Săn
một cá Legendary làm nguyên liệu cho công thức bí mật.

Phần thưởng nên là danh hiệu, tiền, EXP, nguyên liệu, công thức, mồi và
cosmetic. Không thưởng vũ khí Boss độc quyền, tránh phá quy tắc
`1 Boss = 1 vũ khí`.

------------------------------------------------------------------------

## 9. Lộ trình triển khai

  ----------------------------------------------------------------------
  Phase                Nội dung                     Tiêu chí hoàn thành
  -------------------- ---------------------------- --------------------
  0\. Audit            Đọc source code, YAML, item  Có bảng inventory
                       IDs, SQLite, GUI hiện tại    chính xác, không
                                                    phỏng đoán

  1\. Fishing data     Fish Registry, rarity,       Thêm cá bằng YAML,
                       biome/time/weather           không sửa Java cho
                                                    từng cá

  2\. Fishing UX       Bait, rods, Codex, record    Codex cập nhật chính
                       cân nặng                     xác, không nhân bản

  3\. Cooking data     Ingredient/Recipe Registry   Thêm recipe bằng
                                                    YAML

  4\. Cooking          Cooking XP, chance, quality  Công thức xác suất
  progression                                       có test và cap

  5\. Food buff        Buff                         Không vượt trần cân
                       HP/Mana/Combat/Exploration   bằng RPG

  6\. Content          Thêm cá, nguyên liệu, món    ID/texture/model
                       ăn, texture                  đồng bộ

  7\. Integration      LEISURE quests, shop, wiki   Không phá quest,
                                                    economy, lore

  8\. QA               Test multiplayer,            Checklist pass trước
                       persistence, exploit,        deploy
                       performance                  
  ----------------------------------------------------------------------

------------------------------------------------------------------------

## 10. Checklist nghiệm thu

### Fishing

-   [ ] Cá vanilla vẫn hoạt động theo fallback cấu hình.
-   [ ] Cá custom chỉ xuất hiện đúng biome/world/time/weather.
-   [ ] Không xuất hiện cá bị khóa bởi điều kiện.
-   [ ] Tỷ lệ rarity được tính từ trọng số hợp lệ.
-   [ ] Combo/mưa/May Mắn Của Biển giữ đúng giới hạn hiện có.
-   [ ] Cân nặng và phẩm chất được lưu ổn định trên item.
-   [ ] Bán cá tính đúng giá và không thể bán lặp.
-   [ ] Codex không tăng khi dùng lệnh give hoặc item giả.
-   [ ] Fish Codex và thống kê còn nguyên sau restart.
-   [ ] Câu cá không gây lỗi console hoặc task nặng.

### Cooking

-   [ ] 5 ô nồi nấu hiện tại vẫn hoạt động.
-   [ ] Công thức cũ không bị mất.
-   [ ] Nguyên liệu sai không bị tiêu thụ.
-   [ ] Recipe đúng tiêu thụ đúng số lượng.
-   [ ] Xác suất success và quality được kiểm thử.
-   [ ] Nguyên liệu kém làm giảm kết quả theo cấu hình.
-   [ ] Món ăn có đúng buff/thời lượng.
-   [ ] Buff không cộng vô hạn và không vượt combat cap.
-   [ ] Đóng GUI/disconnect/restart không nhân đôi hoặc mất item.
-   [ ] Dữ liệu Cooking Level/recipe unlock còn nguyên sau restart.

### Resource Pack / Oraxen

-   [ ] Tất cả item ID tồn tại trong Oraxen.
-   [ ] Texture/model hiển thị đúng trên client 26.3.
-   [ ] Không trùng ID hoặc model với item cũ.
-   [ ] Resource pack được generate và client tải thành công.
-   [ ] Không thêm dependency ItemsAdder.
-   [ ] License/credits của asset được ghi lại.

### Regression

-   [ ] `/et`, `/et shop`, `/et forge`, `/et acc`, `/et quests` vẫn hoạt
    động.
-   [ ] Boss, weapon drop và quest progression không bị thay đổi ngoài
    dự kiến.
-   [ ] `CustomItemProtectionListener` tiếp tục chặn item custom trong
    recipe vanilla trái phép.
-   [ ] `data.db` được backup trước migration.
-   [ ] Build, static validation và test server đều pass.

------------------------------------------------------------------------

## 11. Quyết định kỹ thuật cần chốt

1.  **Không cài EvenMoreFish vào production:** chỉ lấy ý tưởng/cấu trúc
    dữ liệu. Nếu muốn chạy thử, dùng server staging riêng và không bật
    đồng thời hai fishing listener.
2.  **Không cài plugin Cooking thứ hai:** giữ `/et cook` là đầu mối duy
    nhất cho Cooking progression.
3.  **Oraxen là nguồn item/resource pack duy nhất:** không đưa
    ItemsAdder vào stack hiện tại.
4.  **Giữ logic đặc thù trong EndlessTraveler:** weighted fish
    selection, Cooking chance, quality, buffs, Codex và SQLite.
5.  **Audit source trước khi implement:** xác nhận 9 ingredient IDs,
    recipe IDs, 5-slot GUI và các class hiện tại.
6.  **Không tự động nhập toàn bộ 62 món từ pack thương mại:** chọn asset
    phù hợp với lore, phong cách và cân bằng.

------------------------------------------------------------------------

## 12. Nguồn tham khảo

### Tài liệu dự án

-   `README.md` --- EndlessTraveler v2.2.1.
-   `CHANGELOG.md` --- thay đổi v2.2.1, SurvivalManager, combo câu cá,
    shop và nguyên liệu.
-   `ROADMAP_TAI_HIEN_MODPACK.md` --- Phase 4 đời sống, câu cá, thảo
    dược, nồi nấu và checklist.
-   `COT_TRUYEN_ENDLESS_TRAVELER.md` --- nhánh LEISURE và mạch truyện.

### Nguồn bên ngoài

-   EvenMoreFish: https://github.com/EvenMoreFish/EvenMoreFish
-   EvenMoreFish Requirements:
    https://evenmorefish.github.io/EvenMoreFish/docs/features/requirements
-   EvenMoreFish Weight System:
    https://evenmorefish.github.io/EvenMoreFish/docs/features/weights
-   MythicRod: https://modrinth.com/mod/mythicrod
-   MoripaFishing: https://github.com/morinoparty/MoripaFishing
-   FreshFishing: https://modrinth.com/mod/freshfishing
-   Cooking Expansion:
    https://mcmodels.net/products/8544/cooking-expansion
-   RPG Food Pack Volume 1:
    https://mcmodels.net/products/9773/rpg-food-pack-volume-1
-   Christmas Workshop Food:
    https://mcmodels.net/products/18142/christmas-workshop-food
-   Cooking Mechanics: https://modrinth.com/plugin/cooking-mechanics
-   Oraxen Items: https://docs.oraxen.com/configuration/items
-   Oraxen Recipes: https://docs.oraxen.com/configuration/recipes

------------------------------------------------------------------------

**Kết luận:** EndlessTraveler đã có nền tảng câu cá và nồi nấu. Bản mở
rộng nên tập trung vào Fish Registry + Fish Codex + Bait/Rod progression
và Recipe Registry + Cooking Level + Quality + Food Buff. Đây là nâng
cấp hệ thống hiện hữu, không phải dự án plugin mới.

------------------------------------------------------------------------

# PHỤ LỤC A --- DANH MỤC PLUGIN, MOD, DATAPACK VÀ CƠ CHẾ THAM KHẢO

> Mục đích: dùng các dự án này để phân tích gameplay, cấu trúc dữ liệu,
> giao diện, thuật toán và cách tổ chức nội dung. Không cài tất cả vào
> server EndlessTraveler. Các mục ghi là mod Fabric/NeoForge chỉ dùng
> làm tài liệu tham khảo nếu server tiếp tục chạy Paper.

## A1. Plugin Paper/Bukkit có thể chạy thử trên server staging

  -----------------------------------------------------------------------------------------------------------------
  Dự án              Nền tảng/phiên bản công bố    License /   Chức năng chính      Nên học gì cho     Khuyến nghị
                                                   giá                              EndlessTraveler?   
  ------------------ ----------------------------- ----------- -------------------- ------------------ ------------
  EvenMoreFish       Paper; dự án ghi hỗ trợ       MIT, mã     Cá custom, rarity,   Fish registry,     **Ưu tiên số
                     1.21.1+; repository dùng Java nguồn công  bait, shop,          rarity registry,   1 để nghiên
                     21/25                         khai        competition,         điều kiện bắt cá,  cứu**
                                                               rewards,             mồi sửa trọng số,  
                                                               biome/region         sự kiện câu cá,    
                                                               restrictions,        cấu hình mở rộng   
                                                               PlaceholderAPI/API                      

  MythicRod          Paper/Folia; trang Modrinth   MIT, mã     Weighted drop        Bảng drop theo     **Ưu tiên số
                     nêu 26.1.2                    nguồn công  tables,              trọng số, cấp cần  2**
                                                   khai        biome/permission     câu, GUI quản trị, 
                                                               filters, GUI editor, thống kê cá        
                                                               rod tiers, stats,    nhân/toàn server   
                                                               leaderboard, API                        

  DP-CustomFishing   Paper/Purpur/Spigot; trang    MIT, mã     Minigame click, fish Minigame có thể    Tham khảo
                     nêu 26.2, 26.1.x, 1.21.x,     nguồn công  rank, length, giá    bật/tắt, chiều dài sâu về
                     1.20.x                        khai        bán theo chiều dài,  cá, định giá theo  gameplay
                                                               fishing contest      kích thước, cuộc   
                                                                                    thi                

  Cooking Mechanics  Bukkit/Paper/Purpur/Spigot;   CC BY 4.0   Bàn/thớt lắp món,    Quy trình chế biến Tham khảo cơ
                     trang nêu 1.21.x                          dụng cụ nấu, món ăn  nhiều thao tác,    chế; không
                                                               và hệ kinh tế với    dụng cụ, phản hồi  thay
                                                               dân làng             tương tác          `/et cook`

  RecipeAdvanced     Paper/Purpur; trang nêu       ARR (All    GUI biên tập recipe, UX biên tập công   Chỉ tham
                     26.1.2                        Rights      custom workbench,    thức, điều kiện    khảo tính
                                                   Reserved)   điều kiện, cook      recipe, cook time, năng; không
                                                               time, drop chance,   chance             mặc định
                                                               cauldron heat/fluid                     được phép
                                                                                                       sao chép
                                                                                                       code
  -----------------------------------------------------------------------------------------------------------------

### A1.1. EvenMoreFish --- nghiên cứu chi tiết

Nguồn: - GitHub: https://github.com/EvenMoreFish/EvenMoreFish -
Documentation: https://evenmorefish.github.io/EvenMoreFish/ -
Requirements:
https://evenmorefish.github.io/EvenMoreFish/docs/features/requirements -
Weights:
https://evenmorefish.github.io/EvenMoreFish/docs/features/weights -
Modrinth: https://modrinth.com/plugin/evenmorefish

Công dụng: - Có hơn 60 cá trong cấu hình mặc định theo GitHub; trang tài
liệu giới thiệu bộ nội dung khởi đầu 70+ cá. Con số phụ thuộc bản phát
hành/cấu hình, không coi là số lượng cố định. - Rarity có màu, tần suất
và chiều dài chuẩn riêng. - Có thể dùng item Minecraft, item custom hoặc
head làm vật phẩm cá. - Có thể giới hạn cá theo biome, region, thời
gian, loại câu và các điều kiện khác. - Bait có thể thay đổi trọng số
của cá/rarity. - Có shop, phần thưởng, cuộc thi và tích hợp kinh tế.

Cách áp dụng: 1. Đọc cách họ tách file cá, rarity và điều kiện. 2. Thiết
kế `fish.yml`, `rarities.yml`, `conditions.yml` tương tự về ý tưởng,
nhưng dùng schema của EndlessTraveler. 3. Đưa `et_twilight_carp` và
`et_star_fish` vào registry mới mà không đổi ID. 4. Giữ
`SurvivalManager` là đầu mối xử lý câu cá. 5. Chọn lọc ý tưởng
competition, không đưa shop riêng của EvenMoreFish vào khi
EndlessTraveler đã có `/et shop`.

Không nên: - Bật EvenMoreFish cùng lúc với Fishing listener của
EndlessTraveler trên server production. - Để hai plugin cùng sửa loot
của một lần câu. - Sao chép mã nguồn hoặc resource của plugin MIT mà
không giữ thông báo license/copyright và các điều kiện đi kèm.

### A1.2. MythicRod --- nghiên cứu chi tiết

Nguồn: - Modrinth: https://modrinth.com/mod/mythicrod

Công dụng được công bố: - Weighted drop tables. - Điều kiện biome và
permission. - GUI chỉnh drop trực tiếp. - Thống kê cá nhân và toàn
server. - Bốn tier cần câu: basic, advanced, legendary, mythic. - API
công khai quy mô nhỏ.

Áp dụng: - Học cách tổ chức rod tier và drop editor. - Tạo màn hình
admin xem/tinh chỉnh tỷ lệ cá. - Thống kê tổng số cá, cá hiếm, kỷ lục. -
Không bắt buộc dùng permission cho từng tier nếu EndlessTraveler đã có
tiến trình chương/quest để mở khóa.

### A1.3. DP-CustomFishing --- nghiên cứu chi tiết

Nguồn: - Modrinth: https://modrinth.com/mod/dp-customfishing

Công dụng: - Minigame click trái/phải theo chuỗi thao tác. - Cá được
phân theo rank, mỗi rank có pool, trọng số, khoảng chiều dài và giá cơ
bản. - Giá bán thay đổi theo chiều dài. - Fishing contest tự động theo
lịch.

Áp dụng: - Cân nhắc minigame như chế độ nâng cao, không bắt mọi người
chơi phải thao tác phức tạp ở mọi lần câu. - Thêm `length_cm` hoặc
`weight_kg` theo từng species. - Giá trị bán tính theo base value + kích
thước + quality, có trần. - Cuộc thi có thể nằm trong nhánh LEISURE.

### A1.4. Cooking Mechanics --- nghiên cứu chi tiết

Nguồn: - Modrinth: https://modrinth.com/plugin/cooking-mechanics -
Source/README:
https://github.com/xleb281/CookingMechanicsUpdate/blob/main/README.md

Công dụng được công bố: - Bàn/thớt chế biến và lắp nhiều thành phần
thành món. - Dụng cụ Cook's Spoon để thao tác với trạm nấu. - Món ăn có
thể no hơn đồ ăn vanilla và đặt được trong thế giới. - Có yếu tố kinh tế
với dân làng. - Không yêu cầu resource pack.

Áp dụng: - Học thao tác đặt nguyên liệu và phản hồi khi chế biến. - Có
thể thêm thớt sơ chế như một station tương lai. - Không cần bê hệ
villager economy vì EndlessTraveler đã dùng Vault/shop. - Giữ recipe và
quality calculation trong plugin của mình.

### A1.5. RecipeAdvanced --- nghiên cứu chi tiết

Nguồn: - Modrinth: https://modrinth.com/mod/recipeadvanced

Công dụng: - GUI chỉnh recipe. - Điều chỉnh thời gian nấu, kinh nghiệm,
tỷ lệ rơi và điều kiện. - Có custom workbench và cauldron có mức chất
lỏng/nhiệt.

Áp dụng: - Dùng làm tham khảo cho công cụ admin tạo recipe. - Không phải
dependency bắt buộc. - ARR nghĩa là không mặc định được phép sao
chép/phân phối mã nguồn.

------------------------------------------------------------------------

## A2. Mod và datapack chỉ nên tham khảo cơ chế

  ------------------------------------------------------------------------------------------------
  Dự án         Nền tảng                Nội dung/công dụng   Ý tưởng lấy cho    Cảnh báo
                                                             plugin             
  ------------- ----------------------- -------------------- ------------------ ------------------
  Aquaculture 2 Forge/NeoForge          Hơn 30 cá; cá theo   Cá biome, phụ kiện Không chạy trực
                                        biome; cần, hook,    cần câu, nâng cấp  tiếp trên Paper
                                        bait, line, bobber   bộ câu             
                                        và tackle box                           

  Tide 2        Fabric/Forge/NeoForge   Hơn 100 cá; nhiều cơ Đa dạng loài cá,   Mod client/server,
                theo phiên bản          chế câu cá và phần   phân vùng và       không phải Paper
                                        thưởng               gameplay           plugin

  Advanced      Forge/NeoForge          49 cá, cá nấu chín,  Cá nấu chín, mồi   Mod loader, không
  Fishing                               biome, lava fishing, thu hút cá, câu    cài lên Paper
                                        enchantment/curse,   dung nham, cần đặc 
                                        Chum Bucket          biệt               

  Fisherman's   NeoForge                Rod tier, bait,      Điểm nóng câu cá,  Mod loader;
  Delight                               enchantment, sea     lưới thụ động, độ  license ARR
                                        creature, hotspot,   sâu                
                                        net và pressure                         

  There's       Fabric/NeoForge         Cá theo biome, cần   Điều kiện cá theo  Mod, không phải
  Always a                              có bait              biome và mồi       plugin Paper
  Bigger Fish                                                                   

  Swimmingly    Datapack; trang công bố 53 loài cá/sinh vật  Cấu trúc loot theo Có thể phụ thuộc
                26.3                    biển theo            biome/structure,   Polymer/resource
                                        biome/structure, rod bẫy cá,            pack; phải thử
                                        progression, fish    advancement        xung đột loot
                                        trap, lava fishing,                     table
                                        advancement                             

  Diverse       Datapack                Loot theo biome và   Phân bổ loot theo  Trang mô tả còn
  Fishing                               structure            địa điểm, không    ghi một số phần
                                                             chỉ random toàn    đang phát
                                                             thế giới           triển/alpha
  ------------------------------------------------------------------------------------------------

### A2.1. Aquaculture 2

Nguồn: https://modrinth.com/mod/aquaculture

Nên xem: - Cá riêng theo biome. - Nhiều cần câu. - Hook/bait/line/bobber
có thể thay đổi. - Tackle Box quản lý phụ kiện.

Chuyển thành plugin: - `RodProfile` và `BaitProfile`. - Item Oraxen cho
cần, mồi, phụ kiện. - Các modifier được tính trong `FishingService`. -
Không cần thêm mod loader.

### A2.2. Tide 2

Nguồn: https://modrinth.com/mod/Tide

Nên xem: - Bộ sưu tập cá lớn. - Cách chia nhóm sinh vật. - Cơ chế và
phần thưởng câu cá.

Không nhập thẳng dữ liệu hoặc texture của mod nếu license và quyền tái
sử dụng chưa được xác minh.

### A2.3. Advanced Fishing

Nguồn: https://modrinth.com/mod/advanced-fishing

Nên xem: - Cá thường và cá nấu chín. - Chum Bucket thu hút cá. - Câu ở
dung nham. - Enchantment và curse chuyên câu cá.

Ý tưởng chuyển thành item Oraxen: mồi dụ cá, cần câu Nether, cá Nether
và nguyên liệu nấu đặc biệt.

### A2.4. Swimmingly

Nguồn: https://modrinth.com/datapack/swimmingly

Nên xem: - Cá gắn với biome và structure. - Rod progression. - Fish
trap. - Advancement. - Loot table và trải nghiệm khám phá.

Đặc biệt phù hợp với thế giới có Terralith, Incendium, Nullscape và
Dungeons and Taverns. Cần map biome/structure của datapack sang registry
của EndlessTraveler, không copy loot table một cách mù quáng.

### A2.5. Expanded Foodsystem và CuisineCraft

Nguồn: - Expanded Foodsystem:
https://www.curseforge.com/minecraft/mc-mods/expanded-foodsystem -
CuisineCraft: https://www.curseforge.com/minecraft/mc-mods/cuisinecraft

Expanded Foodsystem: - Nấu ăn, trồng trọt, gia vị, kitchen blocks. -
Chất lượng bữa ăn, buff food, đồ uống. - Kệ lưu trữ và cookbook. - Học
cách nối farming → ingredient → cooking → meal buff.

CuisineCraft: - Nguyên liệu và công thức nhiều bước. - Cutting Board,
dao và thao tác sơ chế. - Chiên, sushi, rau củ và sinh vật biển. - Học
cách chia quy trình: nguyên liệu thô → sơ chế → chế biến → thành phẩm.

Cả hai là mod, không phải plugin Paper. Chỉ dùng làm reference về
gameplay, GUI và hình ảnh; kiểm tra license từng tài nguyên trước khi
dùng.

------------------------------------------------------------------------

# PHỤ LỤC B --- RESOURCE PACK / GÓI MODEL CÓ THỂ LẤY TÀI NGUYÊN

> Các giá và số lượng bên dưới là thông tin trang sản phẩm được tìm thấy
> tại thời điểm lập tài liệu. Giá, nội dung pack và tương thích có thể
> thay đổi. Trước khi mua, kiểm tra lại trang sản phẩm, file download,
> license và cấu hình Oraxen.

## B1. Gói đồ ăn có cấu hình Oraxen

### B1.1. Cooking Expansion --- MCModels

Nguồn: https://mcmodels.net/products/8544/cooking-expansion

Thông tin trang sản phẩm: - 62 món ăn/đồ uống. - Có cấu hình ItemsAdder
và Oraxen. - Texture resolution 16. - Giá hiển thị \$10.99, VAT có thể
áp dụng. - Trang ghi cập nhật gần nhất 02/09/2026.

Tác dụng: - Bổ sung nhanh nhiều icon món ăn. - Làm phong phú shop, GUI
nấu ăn, phần thưởng quest và item tiêu hao. - Dùng làm bộ visual tham
khảo cho món ăn thường, đồ uống và nguyên liệu.

Cách dùng trong EndlessTraveler: 1. Mua/tải pack theo đúng license. 2.
Sao lưu Oraxen pack hiện tại. 3. Kiểm tra cấu trúc thư mục và config đi
kèm. 4. Chỉ nhập các file asset/config cần dùng. 5. Đổi namespace và ID
sang quy ước `et_food_*`. 6. Tạo recipe và buff trong EndlessTraveler,
không phụ thuộc logic của pack. 7. Generate pack và kiểm tra trên client
26.3.

Đánh giá: **Ứng viên tốt nhất để bổ sung nhanh visual Cooking**, nhưng
phải kiểm tra model/texture thực tế sau khi tải.

### B1.2. RPG Food Pack Volume 1 --- MCModels

Nguồn: https://mcmodels.net/products/9773/rpg-food-pack-volume-1

Thông tin trang: - 25 món ăn. - Có cấu hình ItemsAdder và Oraxen. -
Texture resolution 32. - Giá hiển thị \$10. - Trang sản phẩm ghi
Oraxen/ItemsAdder tested trên 1.19.

Tác dụng: - Phù hợp với phong cách RPG và icon có độ chi tiết cao. - Có
thể dùng cho món ăn đặc biệt, phần thưởng dungeon và thực phẩm hiếm.

Cảnh báo: - Cấu hình cũ, không giả định tương thích hoàn toàn với Oraxen
hiện tại hoặc MC 26.3. - Có thể cần chuyển model definition, item
mapping, font và pack format. - Không mua chỉ dựa trên dòng "Oraxen
support"; cần xem file demo và cập nhật.

Đánh giá: **Đẹp về hướng RPG, cần kiểm tra kỹ thuật trước khi chọn.**

### B1.3. Hatsuya's 3D Food Pack --- 42 Models

Nguồn:
https://mcmodels.net/products/10582/hatsuyas-3d-food-pack-42-models

Thông tin trang: - 42 model 3D cho thực phẩm. - Có resource pack mẫu. -
Không có cấu hình dành riêng cho một plugin, nhưng trang nêu tương thích
Oraxen, Crucible, ItemsAdder và các plugin tương tự. - Texture
resolution 32. - Giá hiển thị \$19.99.

Tác dụng: - Món ăn 3D hiển thị nổi bật trong tay người chơi. - Dùng làm
vật phẩm thưởng, món ăn cao cấp hoặc vật trưng bày. - Có thể tạo khác
biệt giữa món thường và món Legendary.

Cảnh báo: - Phải tự map model sang item Oraxen. - Kiểm tra model JSON,
texture path, parent, display transform và item model trên MC 26.3. -
Không coi "tương thích" là có sẵn config Oraxen hoàn chỉnh.

Đánh giá: **Ứng viên cho nhóm món ăn 3D cao cấp.**

### B1.4. Christmas Workshop Food

Nguồn: https://mcmodels.net/products/18142/christmas-workshop-food

Tác dụng: - Thực phẩm và model trang trí theo mùa. - Dùng cho event mùa
đông, quest lễ hội, khu chợ hoặc trang trí nhà bếp.

Không nên đưa toàn bộ vào bộ đồ ăn mặc định vì phong cách theo mùa có
thể lệch lore EndlessTraveler.

------------------------------------------------------------------------

## B2. Nguồn tài nguyên Minecraft chuyên biệt

  ----------------------------------------------------------------------
  Nguồn           Loại tài nguyên Tác dụng            Lưu ý
  --------------- --------------- ------------------- ------------------
  MCModels        Resource pack,  Food pack, RPG      Nhiều sản phẩm trả
                  model, config   items, furniture,   phí; xem license
                  plugin          GUI                 từng pack

  Polymart        Plugin,         Tìm gói             Kiểm tra tác giả,
                  resource pack,  Oraxen/ItemsAdder   hỗ trợ phiên bản,
                  model, cấu hình và hệ thống server  điều khoản

  BuiltByBit      Plugin, setup,  Tài nguyên server   Nhiều tài nguyên
                  model, resource và model            thương mại
                  pack                                

  Modrinth        Plugin, mod,    Nghiên cứu gameplay License khác nhau
                  datapack,       và asset của dự án  theo project
                  resource pack                       

  CurseForge      Mod, datapack,  Nghiên cứu nội dung Không mặc định
                  resource pack   và hình ảnh modpack được phép trích
                                                      asset

  Planet          Resource pack,  Tham khảo phong     Quyền tái sử dụng
  Minecraft       skin, map,      cách và ý tưởng     phụ thuộc tác giả
                  project                             

  SpigotMC        Plugin và một   Tìm plugin Paper và Kiểm tra license
                  số tài nguyên   plugin mẫu          và hỗ trợ phiên
                  server                              bản
  ----------------------------------------------------------------------

URL: - MCModels: https://mcmodels.net/ - Polymart:
https://polymart.org/ - BuiltByBit: https://builtbybit.com/ - Modrinth:
https://modrinth.com/ - CurseForge:
https://www.curseforge.com/minecraft - Planet Minecraft:
https://www.planetminecraft.com/ - SpigotMC:
https://www.spigotmc.org/resources/

------------------------------------------------------------------------

# PHỤ LỤC C --- NƠI LẤY MODEL, TEXTURE, ICON, ÂM THANH VÀ MÃ NGUỒN

## C1. Model 3D và công cụ tạo model

  -----------------------------------------------------------------------
  Nguồn/công cụ     Miễn phí/trả phí  Tác dụng          Cách đưa vào
                                                        Minecraft
  ----------------- ----------------- ----------------- -----------------
  Blockbench        Miễn phí, mã      Tạo model         Export
                    nguồn mở          Minecraft item,   JSON/format phù
                                      block, entity,    hợp; import vào
                                      animation         quy trình Oraxen

  Sketchfab         Hỗn hợp           Tìm model cá, hải Tải model nếu
                                      sản, dụng cụ, đồ  license cho phép;
                                      bếp 3D            giảm polygon,
                                                        chuyển định dạng
                                                        và bake texture

  Poly Pizza        Hỗn hợp CC0/CC BY Low-poly fish,    Dùng làm
                    tùy model         food, props       mẫu/nguồn model;
                                                        cần chuyển đổi
                                                        sang Minecraft
                                                        model

  Kenney            CC0 theo bộ tài   Props, UI, icon,  Dùng để dựng
                    nguyên của Kenney game assets       concept/UI hoặc
                                                        chuyển đổi asset
                                                        phù hợp

  Quaternius        Phải kiểm tra     Low-poly models,  Phù hợp làm mẫu
                    license từng pack environment,      3D, không phải
                    và điều khoản     props, animation  model Minecraft
                    hiện hành                           sẵn

  Blender           Miễn phí, mã      Sửa mesh, UV,     Xuất
                    nguồn mở          texture, render   texture/model đã
                                      icon              tối ưu cho
                                                        pipeline

  Blockbench        Tùy plugin        Mở rộng quy trình Kiểm tra license
  Plugins                             tạo model         và phiên bản
                                                        Blockbench
  -----------------------------------------------------------------------

URL: - Blockbench: https://www.blockbench.net/ - Blockbench GitHub:
https://github.com/JannisX11/blockbench - Sketchfab:
https://sketchfab.com/ - Poly Pizza: https://poly.pizza/ - Kenney:
https://kenney.nl/assets - Quaternius: https://quaternius.com/ -
Blender: https://www.blender.org/

**Quy trình đề xuất:** Sketchfab/Poly Pizza/Quaternius → kiểm tra
license → Blender tối giản mesh/UV → Blockbench chỉnh tỉ lệ Minecraft →
xuất model/texture → Oraxen config → test resource pack.

Không phải model 3D nào cũng chuyển được trực tiếp sang item Minecraft.
Model có quá nhiều polygon hoặc texture quá lớn sẽ làm pack nặng và
không hợp phong cách.

## C2. Texture, pixel art và icon

  -----------------------------------------------------------------------
  Nguồn             Loại              License / lưu ý   Dùng cho
  ----------------- ----------------- ----------------- -----------------
  Kenney            2D sprites, UI,   CC0 theo trang    UI, icon phụ,
                    icons, textures   license của       prototype
                                      Kenney            

  OpenGameArt       Sprite, texture,  License hỗn hợp:  Cá, thức ăn, hiệu
                    audio             CC0, CC-BY,       ứng, âm thanh
                                      CC-BY-SA...       

  itch.io Game      Pixel art, sprite Tùy từng          Food, fish,
  Assets            sheet, icon       creator/pack      ingredients, UI

  CraftPix          2D/3D game assets Có gói miễn phí   Bộ icon đồng nhất
                                      và trả phí; xem   
                                      license           

  Game-icons.net    SVG icons         CC BY 3.0         Icon cá, cần câu,
                                                        dao, nồi, gia vị

  ambientCG         PBR textures,     CC0               Texture vật liệu
                    HDRI                                cho đồ bếp/model
                                                        3D

  Poly Haven        Model, texture,   CC0 theo thư viện Mẫu vật liệu/đồ
                    HDRI                                3D
  -----------------------------------------------------------------------

URL: - Kenney assets: https://kenney.nl/assets - Kenney license:
https://kenney.nl/support - OpenGameArt: https://opengameart.org/ -
itch.io game assets: https://itch.io/game-assets - CraftPix:
https://craftpix.net/ - Game-icons: https://game-icons.net/ - ambientCG:
https://ambientcg.com/ - Poly Haven: https://polyhaven.com/

**Lưu ý về license:** - CC0: thường cho phép dùng/chỉnh sửa/phân phối
rộng rãi, không bắt buộc ghi công; vẫn lưu hồ sơ nguồn. - CC BY: cần ghi
công theo điều kiện license. - CC BY-SA: có điều kiện chia sẻ tương tự
đối với tác phẩm phái sinh. - CC BY-NC: không dùng cho mục đích thương
mại. - ARR/All Rights Reserved: không được tự ý lấy asset/code để tái
phân phối. - "Free download" không đồng nghĩa "được phép đưa vào
resource pack public".

## C3. Âm thanh

  -----------------------------------------------------------------------
  Nguồn                   Tài nguyên              Ứng dụng
  ----------------------- ----------------------- -----------------------
  Freesound               Sound effects           Cá cắn câu, kéo cá,
                                                  chặt nguyên liệu, xèo
                                                  khi nấu

  OpenGameArt             SFX/music               Âm thanh UI, thành tựu,
                                                  sự kiện

  Kenney                  Audio assets            UI click, feedback cơ
                                                  bản

  Pixabay Sound Effects   Sound effects           Âm thanh môi trường và
                                                  bếp
  -----------------------------------------------------------------------

URL: - Freesound: https://freesound.org/ - OpenGameArt:
https://opengameart.org/ - Kenney: https://kenney.nl/assets - Pixabay:
https://pixabay.com/sound-effects/

Mỗi file âm thanh phải lưu license, tác giả và nguồn. Kiểm tra định
dạng/codec và quy tắc đặt tên sound event trong resource pack Minecraft.

## C4. Nơi tìm mã nguồn và ví dụ kỹ thuật

  -----------------------------------------------------------------------
  Nguồn                   Nội dung                Dùng khi nào
  ----------------------- ----------------------- -----------------------
  GitHub                  Java plugin, YAML, API, Đọc kiến trúc và học
                          issue, release          thuật toán

  Modrinth Source links   Source                  Nghiên cứu cách tổ chức
                          mod/plugin/datapack     gameplay

  Paper API docs          API server              Implement event,
                                                  inventory, PDC,
                                                  scheduler

  Oraxen docs/GitHub      Item, recipe, glyph,    Tích hợp custom item và
                          furniture, API          pack

  SpigotMC                Plugin và thảo luận     Tìm ví dụ Bukkit/Paper

  Hangar                  Plugin Paper            Tìm plugin thay
                                                  thế/tham khảo
  -----------------------------------------------------------------------

URL: - GitHub: https://github.com/ - Paper docs:
https://docs.papermc.io/ - Paper API: https://jd.papermc.io/paper/ -
Oraxen docs: https://docs.oraxen.com/ - Oraxen GitHub:
https://github.com/oraxen/oraxen - Hangar: https://hangar.papermc.io/ -
SpigotMC: https://www.spigotmc.org/

------------------------------------------------------------------------

# PHỤ LỤC D --- O R A X E N: CÁCH ĐƯA TÀI NGUYÊN VÀO PLUGIN

## D1. Oraxen chịu trách nhiệm gì?

Oraxen là lớp item/resource pack: - Định nghĩa item custom bằng YAML. -
Gắn texture/model cho item. - Quản lý item name, lore, custom
properties. - Tạo recipe vanilla/custom ở mức Oraxen hỗ trợ. - Tạo glyph
cho GUI, chat, HUD. - Tạo furniture/mechanic nếu cần station tương
tác. - Generate và phân phối resource pack cho người chơi.

Tài liệu: - Items: https://docs.oraxen.com/configuration/items -
Recipes: https://docs.oraxen.com/configuration/recipes -
Behavior/mechanics:
https://docs.oraxen.com/configuration/items/behavior/ - Furniture:
https://docs.oraxen.com/configuration/items/behavior/furniture - Glyphs:
https://docs.oraxen.com/configuration/glyphs - GitHub:
https://github.com/oraxen/oraxen

## D2. EndlessTraveler chịu trách nhiệm gì?

Không giao cho Oraxen các luật gameplay phức tạp: - Cá nào có thể xuất
hiện và xác suất. - Điều kiện biome/time/weather. - Combo và bonus May
Mắn Của Biển hiện có. - Trọng lượng, quality và kỷ lục. - Fish Codex và
thống kê. - Recipe nhiều bước và điều kiện nguyên liệu. - Cooking Level
và xác suất thành phẩm. - Buff HP/Mana/Combat. - Quest progression,
Vault reward và SQLite.

## D3. Phân loại asset trước khi nhập

  Loại file                 Đích đến
  ------------------------- ------------------------------------------------------
  PNG item texture          `Oraxen/pack/textures/...`
  JSON item model           Thư mục model tương ứng trong pack
  Oraxen item YAML          `Oraxen/items/...`
  Oraxen recipe YAML        `Oraxen/recipes/...`
  Glyph PNG + YAML          `Oraxen/pack/textures/...` và `Oraxen/glyphs/...`
  Sound OGG + sounds.json   Resource pack namespace phù hợp
  Java logic                `plugin-source/src/main/java/vn/endlesstraveler/...`
  Fishing/Cooking config    Resources của EndlessTraveler
  SQL migration             Database migration của plugin

Đường dẫn chính xác cần đối chiếu với phiên bản Oraxen đang cài; không
ghi đè file pack hiện tại khi chưa backup.

## D4. Quy tắc namespace và ID

-   Giữ nguyên ID hiện có: `et_star_fish`, `et_twilight_carp` và 9
    nguyên liệu hiện có.
-   ID mới dùng prefix `et_fish_`, `et_bait_`, `et_rod_`, `et_food_`,
    `et_ingredient_`, `et_cooking_tool_`.
-   Texture mới nên dùng thư mục namespace riêng, tránh trùng với pack
    Stellarity và các pack khác.
-   Không đổi ID chỉ vì tên hiển thị thay đổi.
-   Tạo manifest ghi tên asset gốc, tác giả, URL, license, ngày tải,
    file được sửa và ID nội bộ.

------------------------------------------------------------------------

# PHỤ LỤC E --- BẢNG ĐÁNH GIÁ VÀ CHỌN TÀI NGUYÊN

Trước khi đưa plugin/resource pack/model vào EndlessTraveler, đánh giá
theo bảng:

  ---------------------------------------------------------------------
  Tiêu chí                           Câu hỏi cần kiểm tra
  ---------------------------------- ----------------------------------
  Chức năng                          Có giải quyết đúng tính năng cần
                                     bổ sung không?

  Nền tảng                           Paper hay Fabric/NeoForge? Có chạy
                                     với Paper 26.3 không?

  Java/API                           Có tương thích Java 25 và Paper
                                     API hiện tại không?

  License                            MIT, Apache, GPL, CC0, CC BY, ARR
                                     hay license riêng?

  Source                             Có source code không? Có được sửa
                                     và phân phối không?

  Asset                              Có file gốc PNG/JSON/BBModel/Blend
                                     không?

  Oraxen                             Có config Oraxen thật hay chỉ nói
                                     tương thích?

  Pack version                       Model/texture có hiển thị đúng
                                     trên MC 26.3 không?

  Hiệu năng                          Có quá nhiều model, texture,
                                     particle hoặc task không?

  Bảo trì                            Có release gần đây, issue được xử
                                     lý, tài liệu không?

  Trùng chức năng                    Có xung đột `SurvivalManager`,
                                     `/et cook`, shop, recipes không?
  ---------------------------------------------------------------------

### E1. Nhãn quyết định

-   **ADOPT:** Có thể tích hợp sau khi kiểm thử.
-   **ADAPT:** Lấy ý tưởng/asset hợp lệ, phải chuyển đổi.
-   **REFERENCE ONLY:** Chỉ nghiên cứu cơ chế, không cài vào production.
-   **REJECT:** Không tương thích, trùng chức năng, license không phù
    hợp hoặc rủi ro bảo trì.

### E2. Danh sách ưu tiên hiện tại

  -----------------------------------------------------------------------
  Nguồn               Quyết định đề xuất  Lý do
  ------------------- ------------------- -------------------------------
  EvenMoreFish        REFERENCE ONLY      Nghiên cứu
                                          fish/rarity/bait/competition;
                                          tránh trùng fishing listener

  MythicRod           REFERENCE ONLY      Học weighted drops, rod tiers,
                                          stats và GUI

  DP-CustomFishing    REFERENCE ONLY      Học minigame, chiều dài cá,
                                          contest

  Cooking Mechanics   REFERENCE ONLY      Học station và quy trình chế
                                          biến

  Swimmingly          REFERENCE ONLY      Học fish theo biome/structure
                                          và fish trap

  Aquaculture 2/Tide  REFERENCE ONLY      Mod loader khác Paper
  2                                       

  Cooking Expansion   ADAPT               Có cấu hình Oraxen; cần xác
                                          minh asset/license và MC 26.3

  RPG Food Pack Vol.1 ADAPT               Có cấu hình Oraxen nhưng cấu
                                          hình cũ

  Hatsuya's 3D Food   ADAPT               Có model/resource pack; cần tự
  Pack                                    map Oraxen

  Blockbench          ADOPT AS TOOL       Công cụ tạo/chỉnh model

  Kenney CC0          ADAPT               Nguồn icon/2D/3D phụ, cần
                                          chuyển phong cách

  OpenGameArt         ADAPT               Asset phong phú nhưng license
                                          từng file khác nhau

  Sketchfab           ADAPT               Nguồn model tham khảo; license
                                          từng model

  Oraxen              KEEP                Đang là nền tảng item/resource
                                          pack hiện tại
  -----------------------------------------------------------------------

------------------------------------------------------------------------

# PHỤ LỤC F --- QUY TRÌNH THU THẬP ASSET CHO ENDLESSTRAVELER

## F1. Quy trình cho một loài cá mới

1.  Xác định loài cá, biome, rarity, kích thước, cân nặng, giá trị và
    công dụng.
2.  Tìm icon/model ở MCModels, Modrinth, OpenGameArt, itch.io hoặc tự
    vẽ.
3.  Kiểm tra license và quyền dùng trên server.
4.  Chọn style: pixel 16×16/32×32 hoặc 3D item.
5.  Chuẩn hóa tên file và namespace.
6.  Tạo item Oraxen, lore và texture.
7.  Tạo Fish Registry YAML.
8.  Tích hợp `FishCatchCalculator`.
9.  Thêm Codex entry, shop/quest/recipe nếu cần.
10. Test biome/time/weather/rarity và pack trên client.

## F2. Quy trình cho một món ăn mới

1.  Thiết kế món và vai trò gameplay.
2.  Chọn nguyên liệu và tag.
3.  Tìm hoặc tạo icon/model.
4.  Kiểm tra license.
5.  Tạo Oraxen item `et_food_*`.
6.  Tạo recipe và yêu cầu Cooking Level.
7.  Cấu hình success chance và quality weights.
8.  Cấu hình buff, duration, stacking group và cap.
9.  Thêm Codex/recipe unlock/quest/shop.
10. Test nguyên liệu sai, đóng GUI, disconnect, restart và chống dupe.

## F3. Hồ sơ tài nguyên bắt buộc

Mỗi asset nhập vào phải có một bản ghi: - Asset name. -
Creator/author. - Original URL. - Download date. - License name và link
license. - Commercial-use permission. - Modification permission. -
Redistribution permission. - Required attribution. - Original
filename. - Modified filename. - Internal Oraxen ID. - Preview image. -
Notes về phiên bản tương thích.

Không có hồ sơ license thì không đưa asset vào resource pack phát hành
công khai.

------------------------------------------------------------------------

# PHỤ LỤC G --- CÁC NGUỒN ĐÃ TRA CỨU

## Plugin và tài liệu

-   EvenMoreFish GitHub: https://github.com/EvenMoreFish/EvenMoreFish
-   EvenMoreFish docs: https://evenmorefish.github.io/EvenMoreFish/
-   MythicRod: https://modrinth.com/mod/mythicrod
-   DP-CustomFishing: https://modrinth.com/mod/dp-customfishing
-   Cooking Mechanics: https://modrinth.com/plugin/cooking-mechanics
-   RecipeAdvanced: https://modrinth.com/mod/recipeadvanced

## Mod và datapack

-   Aquaculture 2: https://modrinth.com/mod/aquaculture
-   Tide 2: https://modrinth.com/mod/Tide
-   Advanced Fishing: https://modrinth.com/mod/advanced-fishing
-   Fisherman's Delight: https://modrinth.com/mod/fishermans-delight/
-   There's Always a Bigger Fish:
    https://modrinth.com/mod/always-a-bigger-fish
-   Swimmingly: https://modrinth.com/datapack/swimmingly
-   Diverse Fishing: https://modrinth.com/project/diverse-fishing
-   Expanded Foodsystem:
    https://www.curseforge.com/minecraft/mc-mods/expanded-foodsystem
-   CuisineCraft:
    https://www.curseforge.com/minecraft/mc-mods/cuisinecraft

## Resource packs và model

-   Cooking Expansion:
    https://mcmodels.net/products/8544/cooking-expansion
-   RPG Food Pack Volume 1:
    https://mcmodels.net/products/9773/rpg-food-pack-volume-1
-   Hatsuya's 3D Food Pack:
    https://mcmodels.net/products/10582/hatsuyas-3d-food-pack-42-models
-   Christmas Workshop Food:
    https://mcmodels.net/products/18142/christmas-workshop-food

## Nguồn asset và công cụ

-   Blockbench: https://www.blockbench.net/
-   Sketchfab: https://sketchfab.com/
-   Poly Pizza: https://poly.pizza/
-   Kenney: https://kenney.nl/assets
-   OpenGameArt: https://opengameart.org/
-   itch.io: https://itch.io/game-assets
-   CraftPix: https://craftpix.net/
-   Game-icons: https://game-icons.net/
-   ambientCG: https://ambientcg.com/
-   Poly Haven: https://polyhaven.com/
-   Blender: https://www.blender.org/
-   Freesound: https://freesound.org/

## Nền tảng tích hợp

-   Oraxen: https://docs.oraxen.com/
-   Oraxen items: https://docs.oraxen.com/configuration/items
-   Oraxen recipes: https://docs.oraxen.com/configuration/recipes
-   Oraxen glyphs: https://docs.oraxen.com/configuration/glyphs
-   Paper API: https://jd.papermc.io/paper/
-   Paper docs: https://docs.papermc.io/

------------------------------------------------------------------------

**Ghi chú cuối:** Danh mục này là shortlist nghiên cứu, không phải xác
nhận tất cả dự án đều đã được chạy thử trên server EndlessTraveler.
Tương thích, license và quyền sử dụng phải được xác minh lại tại thời
điểm tải/mua. Ưu tiên giữ Paper 26.3 + Java 25 + Oraxen và tự triển khai
gameplay trong EndlessTraveler.

------------------------------------------------------------------------

# PHỤ LỤC H --- ĐIỀU CHỈNH ĐỊNH HƯỚNG THEO YÊU CẦU MỚI

## H1. Bỏ đặc tả cây Module nội bộ

Không yêu cầu tạo package hoặc cấu trúc module Java mới trong tài liệu
này. Không thiết kế trước các class `FishingService`, `CookingService`
hoặc cây package giả định khi chưa kiểm tra source code.

Quy tắc: - Giữ nguyên cấu trúc dự án đang có. - Tìm đúng logic hiện tại
và mở rộng tại vị trí phù hợp. - Chỉ refactor khi cần thiết và có lý do
rõ ràng. - Không đổi ID item, command hoặc database đang dùng nếu không
có migration. - Tài liệu tập trung vào hành vi gameplay, dữ liệu cấu
hình, asset, giao diện và tiêu chí nghiệm thu, không áp đặt cách tổ chức
source.

## H2. Fishing: cần câu có chỉ số tăng tỷ lệ bắt cá

### H2.1. Mục tiêu

Cần câu không chỉ khác nhau về tên và ngoại hình. Mỗi cần câu có chỉ số
thật, ảnh hưởng trực tiếp đến khả năng câu cá và mở ra chiến thuật săn
cá khác nhau.

Giữ cơ chế hiện có trong `SurvivalManager.java`: - Combo ×3 / +10%, ×5 /
+20%, ×8 / +30%. - Trời mưa +15%. - May Mắn Của Biển +5% mỗi cấp. - Tổng
bonus hiện được CHANGELOG ghi tối đa +60%. - Thời gian chờ cá cắn có thể
giảm tối đa 20%. - Cá Chép Mộ Quang có hệ số ban đêm ×1.5.

**Không cộng thẳng thêm phần trăm vô hạn vào tỷ lệ cuối.** Cần tách
rõ: 1. `rarity_weight_bonus`: tăng trọng số tương đối cho nhóm cá hiếm.
2. `bite_speed_bonus`: giảm thời gian chờ cá cắn. 3. `size_bonus`: tăng
cơ hội cá có kích thước lớn. 4. `quality_bonus`: tăng cơ hội phẩm chất
tốt. 5. `biome_specialty`: ưu tiên cá của một nhóm môi trường cụ thể.

### H2.2. Bộ cần câu đề xuất

  ------------------------------------------------------------------------
  Cần câu          Vai trò          Chỉ số minh họa       Cách mở khóa
  ---------------- ---------------- --------------------- ----------------
  Cần Câu Lữ Khách Cần cơ bản       Không bonus           Có sẵn/quest ban
                                                          đầu

  Cần Câu Thợ Săn  Câu cá phổ thông +5% bite speed; +3%   Chế tạo hoặc
                   hiệu quả         size                  shop

  Cần Câu Đại      Tăng cơ hội cá   +10% ocean fish       Quest/biome
  Dương            biển             weight; +5% size      

  Cần Câu Mộ Quang Chuyên cá ban    +10% twilight fish    Quest Rừng Mộ
                   đêm              weight; +5% rarity    Quang
                                    weight ban đêm        

  Cần Câu Tinh Tú  Hướng tới cá     +10% Rare/Epic        Dungeon/boss
                   hiếm             effective weight      material

  Cần Câu Hư Không Cần endgame      +15%                  Endgame quest
                                    Rare/Epic/Legendary   
                                    effective weight, có  
                                    giới hạn              
  ------------------------------------------------------------------------

Các con số trên chỉ là điểm bắt đầu để playtest, không phải cân bằng
cuối. Không phải cần câu nào cũng tăng mọi chỉ số. Mỗi cần có chuyên môn
riêng để người chơi chọn đúng mục tiêu.

### H2.3. Công thức xác suất

Dùng weighted pool, không cộng phần trăm trực tiếp vào xác suất tuyệt
đối:

`effective_weight = base_weight × rod_multiplier × bait_multiplier × condition_multiplier`

Sau đó:

`catch_probability(item) = effective_weight(item) / sum(effective_weight(valid_items))`

Giới hạn bắt buộc: - Cần câu chỉ thay đổi trọng số trong pool hợp lệ. -
Cá không đúng biome/time/weather vẫn không thể xuất hiện chỉ nhờ cần
câu. - Legendary phải có hard cap hoặc diminishing returns. - Bonus từ
cần, mồi, May Mắn Của Biển và thời tiết phải có bảng stacking minh
bạch. - Tránh nhân toàn bộ modifier theo cách khiến cá Common biến mất
khỏi pool. - Không để người chơi dùng nhiều cần/mồi để vượt điều kiện
quest hoặc farm Legendary mất cân bằng.

### H2.4. Nâng cấp cần câu

Có thể nâng cấp qua NPC thợ câu, bàn nâng cấp hoặc `/et` GUI: - Tăng một
chỉ số theo nhánh. - Dùng nguyên liệu cá hiếm, Vault hoặc vật phẩm tiến
trình. - Mỗi cấp có chi phí tăng dần. - Có giới hạn cấp và reset/đổi
nhánh nếu cần. - Không dùng hệ thống cường hóa vũ khí hiện tại một cách
máy móc nếu nó làm cần câu quá mạnh.

Ví dụ nhánh: - Fortune: tăng rarity weight. - Precision: tăng
size/quality. - Swift: giảm bite time. - Specialist: tăng hiệu quả ở một
biome/time cụ thể.

### H2.5. GUI cần câu

Tooltip/lore cần hiển thị: - Tên và tier. - Rarity Weight Bonus. - Bite
Speed. - Size Bonus. - Specialty biome/time. - Cấp nâng cấp hiện tại. -
Giới hạn bonus đã áp dụng.

Không ghi "+10% tỷ lệ Legendary" nếu thực tế là +10% trọng số tương đối.
Dùng diễn đạt đúng: "+10% trọng số cá hiếm" hoặc hiển thị hiệu quả cuối
đã tính nếu có thể.

------------------------------------------------------------------------

## H3. Model cá: ưu tiên đẹp, có phong cách thống nhất

### H3.1. Mục tiêu hình ảnh

Không dùng một icon cá vanilla recolor cho toàn bộ loài cá. Cần tạo bộ
cá có silhouette và màu sắc riêng, đủ đẹp để người chơi nhận diện trong
inventory, Codex và khu trưng bày.

Phong cách đề xuất: - Minecraft fantasy 3D item model hoặc pixel-art
32×32 nhất quán với EndlessTraveler. - Cá Common: hình dáng dễ nhận
biết, màu tự nhiên. - Rare/Epic: vây, hoa văn, ánh sáng hoặc màu sắc
khác biệt. - Legendary: silhouette độc đáo, hiệu ứng particle chỉ khi
cầm/trưng bày, không lạm dụng glow. - Cá Mộ Quang: thân tối, vệt sáng
xanh/tím. - Cá Ánh Sao: vảy sáng, điểm nhấn vàng/xanh. - Cá Hư Không:
màu tím đen, hoa văn tinh tú. - Cá Nether: tông đỏ/cam, vây hoặc gai đặc
trưng.

### H3.2. Ba cấp độ hiển thị

1.  **Inventory model:** model item riêng trong túi đồ; bắt buộc.
2.  **Held/display model:** model nhìn rõ khi cầm, đặt trên frame hoặc
    pedestal; ưu tiên.
3.  **Living fish model:** cá bơi trong aquarium/hồ trưng bày; là tính
    năng mở rộng sau, cần kiểm tra giới hạn entity/model trên Paper và
    resource pack.

Không nhầm model item 3D với mob/entity có animation. Một file model
item không tự biến thành cá bơi.

### H3.3. Nguồn model cá miễn phí có thể nghiên cứu

  -----------------------------------------------------------------------
  Nguồn             Tài nguyên cụ thể License/thông tin Dùng thế nào
                                      công bố           
  ----------------- ----------------- ----------------- -----------------
  Kenney Food Kit   Model cá trong    CC0-1.0 theo      Dùng làm mẫu,
  -- Fish           Food Kit; có bản  trang asset       chỉnh
                    GLB/FBX/OBJ được                    mesh/texture,
                    một thư viện                        chuyển thành item
                    asset dẫn lại                       model Minecraft

  OpenGameArt --    Blend, 328        CC0 theo trang    Nguồn tốt để
  Fish by           triangles,        asset             nghiên cứu cá
  joyfulsquirrel    rigged, animated                    bơi/trưng bày;
                    T-pose/Swim                         tối ưu trước khi
                                                        chuyển

  Free Low-poly     Clownfish,        Creator cho phép  Dùng trong game
  Fishing Fish      Goldfish, Reef    dùng trong game   sau khi kiểm tra
  Sampler           Shark; FBX/GLB và thương mại; cấm   LICENSE.txt;
                    texture           bán/phân phối lại không phát hành
                                      raw files theo    file nguồn thô
                                      license trong     
                                      pack              

  3D Fish Pack      25 model cá       Trang listing     Có thể chỉnh sửa,
                    low-poly, có bản  công bố CC0; phải bake texture và
                    LOD               xác minh nguồn    chuyển đổi nếu
                                      gốc/license gói   license đi kèm
                                      tải               xác nhận

  Sketchfab         Nhiều model cá    License khác nhau Chỉ tải model có
                    theo từng tác giả theo model        quyền download và
                                                        license cho phép
                                                        mục đích sử dụng

  Poly Pizza        Model low-poly    License theo từng Dùng tìm cá sông,
                    đơn lẻ            model             biển, cá mập, cá
                                                        nhiệt đới

  Kenney Assets     Nhiều pack 2D/3D  CC0 theo pack     Ưu tiên sự nhất
                    đồng bộ           được phát hành    quán phong cách
                                                        giữa cá và đồ ăn
  -----------------------------------------------------------------------

Link: - Kenney Food Kit Fish (asset page):
https://flockbay.com/assets/fish-food-kit/ - OpenGameArt Fish:
https://opengameart.org/content/fish-1 - Free Low-poly Fishing Fish
Sampler: https://sageglint.itch.io/free-fish-sampler - 3D Fish Pack:
https://getassetpack.com/asset/3d-fish-pack - Sketchfab:
https://sketchfab.com/ - Poly Pizza: https://poly.pizza/ - Kenney:
https://kenney.nl/assets

**Cảnh báo kỹ thuật:** model GLB/FBX/Blend không dùng trực tiếp làm
Minecraft item. Phải tối ưu mesh, UV, texture, chuyển đổi bằng
Blender/Blockbench và tạo item model phù hợp Oraxen. Kiểm tra file
license thực tế bên trong gói tải; trang tổng hợp bên thứ ba không thay
thế license của tác giả.

### H3.4. Quy trình tạo model cá cho Oraxen

1.  Chọn model gốc có license phù hợp.
2.  Lưu bản gốc và hồ sơ tác giả/license.
3.  Dùng Blender giảm polygon, sửa UV và chỉnh silhouette.
4.  Dùng Blockbench chỉnh tỷ lệ Minecraft và góc nhìn item.
5.  Tạo texture theo palette EndlessTraveler.
6.  Export model/texture theo định dạng Minecraft/Oraxen đang hỗ trợ.
7.  Tạo Oraxen item ID `et_fish_*`.
8.  Thêm item vào Fish Registry, Codex và recipe.
9.  Kiểm tra trong inventory, tay chính/tay phụ, item frame, GUI và
    client 26.3.
10. Nếu làm aquarium, triển khai entity/display riêng và đo hiệu năng.

------------------------------------------------------------------------

## H4. Cooking: chuyển từ "ghép nguyên liệu ra món" sang chế biến món ăn thật

### H4.1. Định hướng thiết kế mới

Cooking không nên chỉ là GUI chọn vài nguyên liệu rồi nhận món ngẫu
nhiên. Người chơi phải tự tạo và đặt một trạm nấu trong thế giới, đưa
nguyên liệu vào, chọn cách chế biến và chờ/quản lý quá trình.

**Mục tiêu:** tạo cảm giác người chơi đang nấu một món ăn thật trong thế
giới Minecraft.

Các nhóm món: - Cá nướng, cá hấp, cá chiên. - Súp cá, súp nấm, súp rau
củ. - Thịt nướng, thịt hầm. - Cháo, món cơm, món mì. - Bánh, món tráng
miệng. - Món fantasy đặc biệt dùng cá hiếm, thảo dược hoặc nguyên liệu
boss.

Công thức phải có nguyên liệu và phương pháp rõ ràng. Không phải cứ ghép
bất kỳ cá + rau + nấm là ra món ngẫu nhiên.

### H4.2. Người chơi tự chế tạo nồi nấu

Nồi nấu là một **world station** có thể đặt trong căn cứ, nhà bếp hoặc
khu sinh tồn.

Đề xuất quy trình: 1. Chế tạo nồi từ sắt/đồng và vật liệu phù hợp. 2.
Đặt nồi lên hoặc phía trên nguồn nhiệt. 3. Bật tương tác để mở giao diện
nấu. 4. Thêm nước nếu recipe yêu cầu. 5. Thêm nguyên liệu theo công
thức. 6. Duy trì nhiệt và thời gian nấu. 7. Dùng dụng cụ kiểm
tra/khuấy/nhấc món nếu recipe yêu cầu. 8. Thu thành phẩm bằng bát, đĩa
hoặc vật chứa tương ứng.

Nồi phải là block/furniture/mechanic tương thích Oraxen hoặc một block
state được plugin nhận diện. Không chỉ là item GUI không có sự hiện diện
trong thế giới.

### H4.3. Các station nấu có thể mở rộng

  Station            Công dụng                   Ví dụ món
  ------------------ --------------------------- ----------------------
  Nồi Nấu            Luộc, hầm, nấu súp          Súp Hải Sản, Cháo Cá
  Bếp Lửa/Vỉ Nướng   Nướng trực tiếp             Cá Nướng, Thịt Nướng
  Chảo               Chiên/xào                   Cá Chiên, Rau Xào
  Nồi Hấp            Hấp                         Cá Hấp Thảo Mộc
  Thớt               Sơ chế/cắt nguyên liệu      Cá Phi Lê, Rau Cắt
  Cối Nghiền         Nghiền gia vị/nguyên liệu   Bột, gia vị, sốt
  Lò Nướng           Bánh và món nướng           Bánh Mật, Bánh Quả

Không cần phát hành tất cả station ngay phase đầu. Bắt đầu bằng Nồi
Nấu + Bếp Lửa/Vỉ Nướng + Thớt.

### H4.4. Cơ chế lấy cảm hứng từ BreweryX

Plugin có thể người chơi đã thử trước đây chưa được xác định chắc chắn.
**BreweryX là ứng viên tham khảo phù hợp**, nhưng cần người dùng xác
nhận có đúng plugin họ từng sử dụng hay không.

Nguồn: - GitHub: https://github.com/BreweryTeam/BreweryX - Docs:
https://breweryx.breweryteam.dev/docs/gameplay/brewing/ - Brewing:
https://breweryx.breweryteam.dev/docs/gameplay/brewing/ - Aging:
https://breweryx.breweryteam.dev/docs/gameplay/aging/ - Modrinth:
https://modrinth.com/plugin/breweryx

Cơ chế BreweryX được công bố: - Quy trình có nhiều bước, không phải chỉ
ghép item. - Fermenting, distilling, aging. - Công thức có độ khó; thao
tác hoặc thời gian sai có thể giảm quality hoặc tạo kết quả khác. -
Cauldron cần nước và nguồn nhiệt; nguyên liệu được thêm vào theo recipe;
có thể dùng đồng hồ kiểm tra thời gian. - Một số đồ uống cần chưng cất
và/hoặc ủ trong thùng. - Thùng gỗ khác nhau có thể ảnh hưởng kết quả; ủ
quá lâu hoặc sai loại gỗ có thể làm hỏng đồ uống. - Có recipe tùy chỉnh,
ingredient, properties và process. - Hỗ trợ item custom qua
CustomModelData và tích hợp Oraxen/ItemsAdder. - BreweryX được công bố
dùng GPLv3.

**Cách áp dụng cho nấu ăn:** lấy triết lý nhiều giai đoạn, độ chính xác
và chất lượng; không bê cơ chế say rượu vào món ăn.

Chuyển đổi: \| BreweryX \| Cooking của EndlessTraveler \| \|---\|---\|
\| Cauldron + water \| Nồi nấu + nước/nguyên liệu lỏng \| \| Heat source
\| Bếp lửa, campfire, magma hoặc bếp custom \| \| Ingredient order \|
Thứ tự cho nguyên liệu \| \| Brewing time \| Thời gian nấu \| \|
Distilling \| Sơ chế/tách lọc/giã hoặc bước chế biến nâng cao \| \|
Barrel aging \| Ướp/ngâm nguyên liệu trong thời gian nhất định \| \|
Brew quality \| Cooking quality \| \| Recipe difficulty \| Độ khó công
thức \| \| Spoiled brew \| Món cháy, nhão, sống hoặc hỏng \| \| Recipe
discovery \| Công thức học được qua quest, sách, NPC, loot \|

### H4.5. Ví dụ quy trình nấu món thật: Súp Hải Sản

1.  Người chơi chế tạo và đặt Nồi Nấu.
2.  Đặt nồi lên bếp/nguồn nhiệt.
3.  Thêm nước.
4.  Cho cá biển, nấm và rau củ theo đúng công thức.
5.  Bắt đầu nấu và chờ thời gian yêu cầu.
6.  Khuấy hoặc thêm gia vị ở giai đoạn được chỉ định.
7.  Thu súp bằng bát.
8.  Kết quả được roll theo nguyên liệu, thời gian, nhiệt độ, thao tác và
    Cooking Level.

Các kết quả: - Nấu thiếu thời gian: súp sống/loãng, quality thấp. - Nấu
đúng thời gian: Normal/Good. - Nguyên liệu tốt + thao tác chính xác:
Excellent. - Công thức hiếm + nguyên liệu quý + kỹ năng cao: có cơ hội
Legendary.

Đây là ví dụ thiết kế, không phải recipe đã tồn tại.

### H4.6. Thời gian, nhiệt độ và thao tác

Không cần mô phỏng nhiệt độ vật lý phức tạp. Dùng các mức gameplay: -
Low heat. - Medium heat. - High heat.

Mỗi recipe khai báo: - Thời gian tối thiểu/tối đa. - Nhiệt độ phù hợp. -
Thứ tự nguyên liệu. - Giai đoạn thêm gia vị. - Dụng cụ yêu cầu. - Số lần
khuấy nếu cần. - Dung sai thao tác. - Quality weights.

Ví dụ: - Súp: Medium heat, 60--90 giây. - Cá nướng: High heat ngắn, cần
canh thời gian. - Món hầm: Low heat dài, có thể cần nhiều giai đoạn. -
Bánh: lò nướng, thời gian cố định và nguyên liệu bột.

Tất cả con số cần cấu hình, không hard-code.

### H4.7. Chất lượng món ăn

Quality phải phản ánh quá trình: - Ingredient quality. - Recipe
difficulty. - Cooking Level. - Heat accuracy. - Time accuracy. - Correct
ingredient order. - Tool/station bonus.

Không chỉ dùng random chance độc lập. Người chơi thao tác đúng phải có
lợi thế rõ ràng.

Quality: - Burnt/Failed. - Poor. - Normal. - Good. - Excellent. -
Legendary.

Thức ăn lỗi có thể hồi rất ít hoặc không có buff; không nên gây sát
thương lớn hoặc trừng phạt quá nặng.

### H4.8. Model station và dụng cụ miễn phí

Nguồn ưu tiên: - Kenney: https://kenney.nl/assets - Quaternius:
https://quaternius.com/ - Poly Pizza: https://poly.pizza/ - Sketchfab:
https://sketchfab.com/ - OpenGameArt: https://opengameart.org/ -
itch.io: https://itch.io/game-assets - Blockbench:
https://www.blockbench.net/

Tìm các từ khóa: - `cooking pot low poly` - `cauldron 3D model CC0` -
`campfire cooking tripod` - `wooden cutting board` -
`frying pan low poly` - `food bowl 3D` - `fish fillet low poly` -
`kitchen props CC0`

Asset có thể dùng cho: - Nồi đặt trên bếp. - Nồi ba chân. - Chảo. -
Thớt. - Dao bếp. - Bát/đĩa. - Giá treo dụng cụ. - Kệ gia vị. - Lò
nướng. - Bếp củi.

Không mặc định mọi model miễn phí đều có thể phân phối lại trong
resource pack. Phải xác minh license và quyền đóng gói.

### H4.9. Kết nối với tiến trình RPG

-   Nồi cơ bản mở từ đầu game.
-   Station nâng cao mở bằng quest, khám phá hoặc NPC.
-   Recipe hiếm có thể học từ sách, NPC, dungeon hoặc fishing discovery.
-   Cá Legendary dùng cho món ăn đặc biệt.
-   Món ăn buff HP/Mana/Strength/Agility/Defense trong giới hạn combat.
-   Món ăn có thể hỗ trợ dungeon/boss nhưng không thay thế potion hoặc
    gear.
-   Nhánh LEISURE tiếp tục chứa quest sinh tồn/câu cá/nấu ăn; không khóa
    tuyến chính.

------------------------------------------------------------------------

## H5. Lộ trình ưu tiên đã điều chỉnh

  Phase   Công việc                                          Ưu tiên
  ------- -------------------------------------------------- ------------
  0       Audit source hiện tại, giữ nguyên cấu trúc dự án   Bắt buộc
  1       Rod profiles và weighted fishing chance            Rất cao
  2       Cá custom đẹp, Codex, biome/condition              Rất cao
  3       Nồi nấu đặt được trong thế giới                    Rất cao
  4       Recipe món ăn thật, nhiều giai đoạn                Rất cao
  5       Heat/time/ingredient order/quality                 Cao
  6       Thớt, chảo, vỉ nướng và station khác               Trung bình
  7       Recipe discovery, quest và NPC                     Trung bình
  8       Aquarium, fish display, fishing event              Mở rộng

## H6. Các quyết định mới thay thế định hướng cũ

1.  **Không áp đặt cây package/class Java nội bộ.** Chỉ mô tả gameplay
    và điểm tích hợp.
2.  **Cần câu có chỉ số thật**, đặc biệt là tăng trọng số cá hiếm và cá
    theo chuyên môn.
3.  **Model cá phải được đầu tư**, không chỉ recolor icon vanilla; ưu
    tiên model đẹp, đồng nhất.
4.  **Cooking là hoạt động chế biến tại world station**, không chỉ là
    GUI ghép nguyên liệu.
5.  **Người chơi tự chế tạo/đặt nồi nấu** và phải vận hành trạm nấu.
6.  **Học quy trình nhiều giai đoạn từ BreweryX**: nhiệt, thời gian, thứ
    tự nguyên liệu, chất lượng; chuyển đổi sang nấu ăn, không sao chép
    chủ đề đồ uống có cồn.
7.  **Ưu tiên model miễn phí có license rõ ràng** cho nồi, chảo, thớt,
    dụng cụ, cá và món ăn.
8.  Giữ Oraxen là nền tảng item/resource pack; giữ logic Fishing/Cooking
    trong EndlessTraveler.
