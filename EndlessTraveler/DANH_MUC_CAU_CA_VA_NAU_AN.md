# 🎣🍲🌾 DANH MỤC ĐẦY ĐỦ CÂU CÁ, NẤU ĂN, NÔNG TRẠI & CHĂN NUÔI + HƯỚNG DẪN TỰ THÊM NỘI DUNG

> **Phiên bản:** EndlessTraveler v2.4.0  
> **Mục đích:** Bảng tra cứu toàn bộ **Cá (25, gồm 4 loài Easter Egg 3D)**, **Giá Trưng Bày Cá 3D (2)**, **Cần Câu (6)**, **Mồi Câu (5)**, **Trạm Bếp & Dụng Cụ (5)**, **Nguyên Liệu Sơ Chế/Gia Vị (6)**, **Món Ăn (28 công thức = 4 sơ chế + 16 thường + 5 Bí Mật + 3 Farm-to-Table thường)** và **Nông Sản / Chăn Nuôi Mở Chung (10 giống cây 5 giai đoạn 3D · 5 loài gia súc)** kèm **mẫu YAML copy-paste** để tự mở rộng nội dung mà không cần sửa code Java.

---

## MỤC LỤC NHANH
1. [Danh sách 25 loài cá & Giá Trưng Bày 3D (`fishing/fish.yml`, `trophy.yml`)](#1-danh-sách-25-loài-cá--giá-trưng-bày-3d-fishingfishyml-trophyyml)
2. [Danh sách 6 Cần Câu RPG & 4 nhánh nâng cấp (`fishing/rods.yml`)](#2-danh-sách-6-cần-câu-rpg--4-nhánh-nâng-cấp-fishingrodsyml)
3. [Danh sách 5 loại Mồi Câu (`fishing/baits.yml`)](#3-danh-sách-5-loại-mồi-câu-fishingbaitsyml)
4. [Trạm Bếp 3D, Dụng Cụ & Công Thức Chế Tạo Bàn 3×3](#4-trạm-bếp-3d-dụng-cụ--công-thức-chế-tạo-bàn-33)
5. [Nguyên Liệu Sơ Chế, Gia Vị & Tag Nguyên Liệu (`cooking/ingredients.yml`)](#5-nguyên-liệu-sơ-chế-gia-vị--tag-nguyên-liệu-cookingingredientsyml)
6. [Bảng 28 Công Thức Nấu Ăn, 5 Công Thức Bí Mật, 4 Đại Tiệc 3D & Nông Sản / Chăn Nuôi](#6-bảng-28-công-thức-nấu-ăn--chi-tiết-công-dụng--buff)
7. [Hướng Dẫn Tự Tay Thêm Cá, Cần, Mồi & Món Ăn Mới (Mẫu Copy-Paste)](#7-hướng-dẫn-tự-tay-thêm-cá-cần-mồi--món-ăn-mới-mẫu-copy-paste)

---

## 1. Danh sách 25 loài cá & Giá Trưng Bày 3D (`fishing/fish.yml`, `trophy.yml`)

> **Phẩm chất cá (roll tự động khi câu):** `POOR` (Kém: giá ×0.75, nấu `-10đ`) · `NORMAL` (Thường: ×1.0, `0đ`) · `FINE` (Tốt: ×1.25, `+6đ`) · `EXCELLENT` (Xuất Sắc: ×1.60, `+12đ`) · `PRISTINE` (Hoàn Hảo: ×2.10, `+18đ`).  
> **Thưởng theo độ hiếm:** `COMMON` (+4 XP, +5 Mana) · `UNCOMMON` (+8 XP, +7 Mana) · `RARE` (+15 XP, +10 Mana) · `EPIC` (+25 XP, +15 Mana) · `LEGENDARY` (+45 XP, +25 Mana).

| # | Item ID | Tên hiển thị | Độ hiếm | Vùng (Codex) | Thế giới & Điều kiện xuất hiện | Cân nặng (kg) | Giá nền (Vault) | Công dụng nấu ăn (`cooking-tags`) |
| :-: | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| 1 | `et_fish_oak_carp` | Cá Chép Gỗ Sồi | Common | Sông Suối | Overworld · `river`, `forest`, `birch`, `plains`, `meadow`, `flower`, `taiga`, `cherry` | 0.8 – 3.5 | 25 | `fish_common`, `fish_river` → Cháo Cá Sông, Phi Lê Cá |
| 2 | `et_fish_rainy_bass` | Cá Vược Mưa Rào | Common | Sông Suối | Overworld · `river`, `plains`, `forest`, `meadow`, `jungle`, `hills`, `taiga` (**Trời mưa ×1.8**) | 1.2 – 4.8 | 34 | `fish_common`, `fish_river` → Cháo Cá Sông, Phi Lê Cá |
| 3 | `et_fish_carrot_carp` | Cá Chép Hoàng Kim | Uncommon | Sông Suối | Overworld · `river`, `plains`, `meadow`, `sunflower`, `savanna`, `forest`, `cherry` (**Chỉ Ban Ngày**) | 1.5 – 5.2 | 55 | `fish_common`, `fish_river` → Cháo Cá Sông, Phi Lê Cá |
| 4 | `et_fish_cloudy_crab` | Cua Bọt Biển | Common | Đại Dương | Overworld · `ocean`, `beach`, `stony_shore`, `coast` | 0.6 – 2.4 | 30 | `fish_common`, `fish_ocean` → Súp Hải Sản, Phi Lê Cá |
| 5 | `et_fish_spikerfish` | Cá Gai San Hô | Uncommon | Đại Dương | Overworld · `ocean`, `beach`, `warm_ocean`, `lukewarm_ocean` | 1.5 – 6.0 | 68 | `fish_ocean` → Súp Hải Sản, Phi Lê Cá |
| 6 | `et_fish_icicle_fish` | Cá Băng Tinh | Rare | Đại Dương | Overworld · `ocean`, `frozen`, `cold`, `ice`, `snowy`, `taiga` | 2.0 – 7.5 | 115 | `fish_ocean`, `fish_rare` → Súp Hải Sản, nâng cấp Cần +3..5 |
| 7 | `et_fish_blizzard_bass` | Cá Vược Bão Tuyết | Epic | Đại Dương | Overworld · `deep`, `ocean`, `frozen`, `cold`, `ice`, `snowy` (**Mưa ×1.4**, thưởng **+25 Vault**) | 3.5 – 11.0 | 225 | `fish_ocean`, `fish_epic` → Súp Hải Sản, nâng cấp Cần +3..5 |
| 8 | `et_fish_lilyfish` | Cá Lá Súng | Common | Đầm Lầy | Overworld · `swamp`, `mangrove`, `jungle`, `lush`, `marsh` | 0.7 – 2.8 | 32 | `fish_common`, `fish_swamp` → Súp Hầm Đầm Lầy, Phi Lê Cá |
| 9 | `et_fish_slimefish` | Cá Nhớt Đầm Lầy | Uncommon | Đầm Lầy | Overworld · `swamp`, `mangrove`, `lush`, `marsh` | 1.2 – 4.5 | 62 | `fish_swamp` → Súp Hầm Đầm Lầy, Phi Lê Cá |
| 10 | `et_fish_bonefish` | Cá Xương Ngầm | Uncommon | Hang Động | Overworld · mọi biome có nước ở độ cao **`Y ≤ 54`** | 1.0 – 4.2 | 70 | `fish_cave` → Cá Hang Xông Khói, Phi Lê Cá |
| 11 | `et_fish_terrafish` | Cá Địa Thạch | Rare | Hang Động | Overworld · mọi biome có nước ở độ cao **`Y ≤ 48`** | 2.2 – 7.8 | 130 | `fish_cave`, `fish_rare` → Cá Hang Xông Khói, nâng cấp Cần |
| 12 | `et_fish_lunarfish` | Cá Nguyệt Ảnh | Rare | Đặc Biệt | Overworld · mọi biome (**Chỉ Ban Đêm**) | 2.0 – 6.5 | 135 | `fish_twilight`, `fish_rare` → Phi Lê Cá, nâng cấp Cần |
| 13 | `et_star_fish` | **Cá Ánh Sao** *(ID cũ)* | Rare | Đặc Biệt | Overworld hoặc The End · mọi lúc | 1.2 – 5.8 | 145 | `fish_rare`, `fish_star` → **Yến Tiệc Cá Ánh Sao** |
| 14 | `et_twilight_carp` | **Cá Chép Mộ Quang** *(ID cũ)* | Epic | Đặc Biệt | Overworld · mọi lúc (**Ban Đêm ×1.5**, thưởng **+40 Vault**) | 3.5 – 12.0 | 260 | `fish_twilight`, `fish_epic` → **Cá Chép Mộ Quang Nướng** |
| 15 | `et_fish_blackstone_trout` | Cá Hồi Đá Đen | Uncommon | Địa Ngục | Nether · Nước hoặc **Dung Nham** (cần chịu nhiệt) | 1.8 – 6.0 | 95 | `fish_nether` → Lẩu Dung Nham Địa Ngục |
| 16 | `et_fish_magma_cod` | Cá Tuyết Dung Nham | Rare | Địa Ngục | Nether · Nước hoặc **Dung Nham** (cần chịu nhiệt) | 2.5 – 8.5 | 165 | `fish_nether`, `fish_rare` → Lẩu Dung Nham Địa Ngục |
| 17 | `et_fish_gilded_carp` | Cá Chép Dát Vàng | Epic | Địa Ngục | Nether · Nước hoặc **Dung Nham** (thưởng **+60 Vault**) | 4.0 – 12.5 | 300 | `fish_nether`, `fish_epic` → Lẩu Dung Nham Địa Ngục |
| 18 | `et_fish_chorus_cod` | Cá Tuyết Điệp Khúc | Rare | The End | The End · Hồ nước | 2.0 – 7.0 | 185 | `fish_end`, `fish_rare` → Yến Tiệc Hư Không Nướng |
| 19 | `et_fish_ender_eel` | Lươn Hư Không | Epic | The End | The End · Hồ nước (thưởng **+70 Vault**) | 3.8 – 11.5 | 325 | `fish_end`, `fish_epic` → Yến Tiệc Hư Không Nướng |
| 20 | `et_fish_galaxy_starfish` | **Sao Biển Ngân Hà** | **Legendary** | Đặc Biệt | Overworld hoặc The End (**Ban Đêm ×1.8**, thưởng **+150 Vault**) | 5.0 – 18.0 | 650 | `fish_legendary`, `fish_star` → **Đại Tiệc Biển Sâu**, **Đại Tiệc Ngân Hà** |
| 21 | `et_fish_dragonfish` | **Long Ngư Hư Vô** | **Legendary** | The End | Nether hoặc The End · Nước/Dung Nham (thưởng **+200 Vault**) | 6.0 – 22.0 | 750 | `fish_legendary`, `fish_nether`, `fish_end` → **Đại Tiệc Biển Sâu**, **Long Ngư Vô Vực** |
| 22 | `et_fish_easter_crown_koi` | **Cá Koi Vương Miện** *(Easter Egg 3D)* | Epic | Đặc Biệt | Overworld · `river`, `cherry`, `meadow`, `flower` (**Chỉ Ban Ngày**, thưởng **+45 Vault**) | 2.8 – 9.5 | 340 | `fish_epic`, `fish_river` · model 3D trưng bày |
| 23 | `et_fish_easter_lantern_angler` | **Cá Đèn Lồng Vực Sâu** *(Easter Egg 3D)* | **Legendary** | Hang Động | Overworld · hang sâu **`Y ≤ 40`** (thưởng **+140 Vault**) | 4.5 – 15.0 | 620 | `fish_legendary`, `fish_cave` · model 3D phát sáng |
| 24 | `et_fish_easter_crystal_octopus` | **Bạch Tuộc Pha Lê Biển** *(Easter Egg 3D)* | **Legendary** | Đại Dương | Overworld · `ocean`, `deep`, `warm_ocean` (**Trời mưa ×1.8**, thưởng **+160 Vault**) | 5.5 – 17.5 | 680 | `fish_legendary`, `fish_ocean` · model 3D 8 xúc tu |
| 25 | `et_fish_easter_phoenix_betta` | **Cá Phượng Hoàng Dung Nham** *(Easter Egg 3D)* | **Legendary** | Địa Ngục | Nether · Nước hoặc **Dung Nham** (cần chịu nhiệt, thưởng **+180 Vault**) | 4.2 – 14.0 | 720 | `fish_legendary`, `fish_nether` · model 3D đuôi lửa 5 tầng |

> **Vật phẩm kho báu câu được bổ sung:** `et_abyss_chest` (**Rương Kho Báu Vực Sâu**) — rơi ở vùng biển sâu/Y<55/Nether/End hoặc khi chuỗi combo `≥ 6`; chuột phải mở nhận `2–5 Xu` + `1–2` vật phẩm (`et_upgrade_stone`, `et_mana_elixir`, `et_star_fish`, `et_boss_map`) + `25%` rơi Phụ Kiện Curios.  
> **Giá Trưng Bày Cá 3D (`/et fish trophy`):** Gồm **`et_fish_trophy_stand`** *(Bục Gỗ Đứng Sàn)* và **`et_fish_trophy_wall`** *(Bảng Gỗ Treo Tường)* (`fishing/trophy.yml`). Đặt xuống thế giới rồi cầm cá custom chuột phải để gắn trưng bày 3D nguyên cân nặng, phẩm chất, rarity và tên người câu (4 loài Easter Egg hiển thị đúng hình khối 3D Blockbench!).

---

## 2. Danh sách 6 Cần Câu RPG & 4 nhánh nâng cấp (`fishing/rods.yml`)

| # | Item ID | Tên hiển thị | Bậc | Trọng số hiếm | Tốc độ cắn | Kích thước | Phẩm chất | Chuyên môn vùng | Câu Lava Nether | Max nâng cấp | Cách kiếm |
| :-: | :--- | :--- | :-: | :-: | :-: | :-: | :-: | :--- | :-: | :-: | :--- |
| 1 | `et_rod_traveler` | Cần Câu Lữ Khách | T1 | +0% | +0% | +0% | +0% | Không | Không | +3 | Chế tạo 3×3 / Quest `ql_fish` / Shop (`240 Vault`) |
| 2 | `et_rod_hunter` | Cần Câu Thợ Săn | T2 | +4% | +8% | +6% | +4% | Sông Suối (`×1.15`) | Không | +5 | Chế tạo 3×3 / Shop (`680 Vault + 1 Xu`) |
| 3 | `et_rod_ocean` | Cần Câu Đại Dương | T3 | +8% | +10% | +12% | +8% | Đại Dương (`×1.35`) | Không | +5 | Quest `ql_fish_master` / Shop (`1450 Vault + 3 Xu`) |
| 4 | `et_rod_twilight` | Cần Câu Mộ Quang | T4 | +12% | +10% | +10% | +12% | Ban Đêm (`×1.40`) | Không | +5 | Shop (`2400 Vault + 5 Xu`) |
| 5 | `et_rod_starlight` | Cần Câu Tinh Tú | T5 | +18% | +14% | +14% | +15% | Địa Ngục (`×1.35`) | **CÓ** | +5 | Shop (`4200 Vault + 8 Xu`) |
| 6 | `et_rod_void` | Cần Câu Hư Không | T6 | +25% | +18% | +18% | +20% | The End (`×1.45`) | **CÓ** | +5 | Shop (`6800 Vault + 15 Xu`) |

### 4 Nhánh Nâng Cấp Cần Câu (`/et fish rod`)
- **`FORTUNE` (Tài Lộc):** `+4%` trọng số cá hiếm / cấp.
- **`PRECISION` (Tinh Xảo):** `+5%` kích thước & `+5%` phẩm chất cá / cấp.
- **`SWIFT` (Nhanh Nhạy):** `+4%` tốc độ cắn câu / cấp *(trần tổng 35%)*.
- **`SPECIALIST` (Chuyên Biệt):** `+8%` hệ số chuyên môn vùng + `+1%` trọng số hiếm + `+2%` kích thước & phẩm chất / cấp.
- **Chi phí:** `+1: 250V` · `+2: 450V` · `+3: 650V + 1 Cá Hiếm/Sử Thi` · `+4: 850V + 1 Cá Hiếm/Sử Thi` · `+5: 1050V + 1 Cá Hiếm/Sử Thi`. **Reset nhánh:** `150 Vault`.

---

## 3. Danh sách 5 loại Mồi Câu (`fishing/baits.yml`)

> **Cách dùng:** Để mồi ở **Tay Phụ** (ưu tiên) hoặc trong túi đồ. Tiêu hao **1 mồi** khi câu trúng cá.

| # | Item ID | Tên hiển thị | Giá Shop | Công dụng & Hệ số trọng số |
| :-: | :--- | :--- | :--- | :--- |
| 1 | `et_bait_basic` | Mồi Cám Phổ Thông | `96V` / 8 cái | +6% cắn nhanh · +3% kg · +4% phẩm chất · Common `×1.25`, Uncommon `×1.20` |
| 2 | `et_bait_river` | Mồi Giun Sông Suối | `150V` / 6 cái | +8% cắn nhanh · +5% kg · +6% phẩm chất · **Sông `×1.60`**, **Đầm Lầy `×1.35`**, Uncommon `×1.20`, Rare `×1.15` |
| 3 | `et_bait_ocean` | Mồi Tép Biển Sâu | `180V` / 6 cái | +8% cắn nhanh · +8% kg · +8% phẩm chất · **Đại Dương `×1.65`**, Rare `×1.25`, Uncommon/Epic `×1.15` |
| 4 | `et_bait_night` | Mồi Đom Đóm Mộ Quang | `220V` / 4 cái | +10% cắn nhanh · +6% kg · +10% phẩm chất · **Ban Đêm `×1.55`**, **Đặc Biệt `×1.55`**, Hang `×1.30`, Rare `×1.25`, Epic `×1.30` |
| 5 | `et_bait_arcane` | Mồi Tinh Tú Ma Thuật | `390V + 1 Xu` / 3 cái | +12% cắn nhanh · +12% kg · +15% phẩm chất · **Rare `×1.35`, Epic `×1.45`, Legendary `×1.55`**, Nether `×1.40`, End `×1.45`, Special `×1.35` |

---

## 4. Trạm Bếp 3D, Dụng Cụ & Công Thức Chế Tạo Bàn 3×3

Tất cả các công thức dưới đây đều mở sẵn từ **Lv.1** (không khóa cốt truyện) và cũng có bán tại `/et shop`:

| Item ID | Tên hiển thị | Giá Shop | Công thức Bàn Chế Tạo 3×3 | Công dụng |
| :--- | :--- | :---: | :--- | :--- |
| `et_station_cooking_pot` | Nồi Nấu Lữ Khách | `350V` | `I _ I` / `I B I` / `I C I` *(I=Phôi Sắt, B=Bát Gỗ, C=Phôi Đồng)* | Đặt trên nguồn nhiệt để luộc, hầm, nấu súp/cháo/lẩu (cần nước + Bát múc) |
| `et_station_grill` | Vỉ Nướng Dã Ngoại | `320V` | `B B B` / `I _ I` / `I C I` *(B=Song Sắt, I=Phôi Sắt, C=Than Đá)* | Đặt trên nguồn nhiệt để nướng, chiên, xông khói (không cần nước) |
| `et_station_cutting_board` | Thớt Sơ Chế | `180V` | `_ _ _` / `S S S` / `P I P` *(S=Phiến Gỗ Sồi, P=Ván Sồi, I=Hạt Sắt)* | Đặt lên mặt phẳng để sơ chế nguyên liệu bằng Dao Bếp |
| `et_cooking_tool_knife` | Dao Bếp Lữ Khách | `160V` | `_ _ I` / `_ I _` / `S _ _` *(I=Phôi Sắt, S=Que Gỗ)* | Chuột phải vào Thớt Sơ Chế để phi lê cá, thái rau, băm thảo mộc, trộn ngũ vị |
| `et_cooking_tool_ladle` | Muôi Bếp Gỗ | `120V` | `_ _ B` / `_ S _` / `S _ _` *(B=Bát Gỗ, S=Que Gỗ)* | Chuột phải để **khuấy Nồi Nấu** hoặc **lật món trên Vỉ Nướng** |
| `et_rod_traveler` | Cần Câu Lữ Khách | `240V` | `_ _ S` / `_ S T` / `S _ T` *(S=Que Gỗ, T=Tơ Nhện)* | Cần câu RPG T1, nâng cấp tối đa +3 |
| `et_rod_hunter` | Cần Câu Thợ Săn | `680V + 1 Xu` | `_ _ I` / `_ S T` / `S _ C` *(I=Phôi Sắt, S=Que, T=Tơ, C=Đồng)* | Cần câu RPG T2 chuyên Sông Suối, nâng cấp tối đa +5 |

---

## 5. Nguyên Liệu Sơ Chế, Gia Vị & Tag Nguyên Liệu (`cooking/ingredients.yml`)

| Item ID | Tên hiển thị | Nguồn kiếm | Tag (`ingredients.yml`) | Công dụng chính |
| :--- | :--- | :--- | :--- | :--- |
| `et_herb_vital` | Thảo Dược Sinh Mệnh | Phá cỏ/lá cây (8%), câu cá, Shop (`160V/2`) | `herb` | Nấu Canh Thảo Dược, Cá Nướng, Bít Tết, Lẩu, Yến Tiệc, băm `et_ingredient_herb_blend` |
| `et_ingredient_sea_salt` | Muối Biển Tinh Khiết | Mua tại Shop (`80V/4`) | `spice`, `salt` | Gia vị nền cho Cháo Cá, Súp Hải Sản, Cá Nướng, Phi Lê Chiên, trộn Ngũ Vị |
| `et_ingredient_fish_fillet` | Phi Lê Cá Tươi | Cắt 1 con cá bất kỳ trên Thớt bằng Dao Bếp (ra 2x) | `fillet`, `fish_prepped` | Nướng Cá Thảo Mộc, Chiên Phi Lê Giòn (**kế thừa điểm phẩm chất cá gốc**) |
| `et_ingredient_chopped_veg` | Rau Củ Thái Sẵn | Cắt Cà Rốt + Khoai Tây trên Thớt bằng Dao Bếp (ra 2x) | `veg_prepped`, `veg` | Nấu Canh Thảo Dược, Súp Hải Sản |
| `et_ingredient_herb_blend` | Thảo Mộc Băm Nhuyễn | Cắt Thảo Dược + Nấm Nâu trên Thớt bằng Dao Bếp (ra 2x) | `herb_prepped`, `herb` | Nấu Súp Đầm Lầy, Mì Nấm, Yến Tiệc Cá Ánh Sao, Cá Chép Mộ Quang Nướng, Đại Tiệc Biển Sâu |
| `et_ingredient_spice_mix` | Gia Vị Ngũ Vị Lữ Khách | Trộn Muối Biển + Đường + Bột Quỷ Lửa trên Thớt (ra 2x) | `spice`, `spice_rare` | Nấu Cá Chép Mộ Quang Nướng, Cá Hang Xông Khói, Lẩu Dung Nham, Yến Tiệc Hư Không, Đại Tiệc Biển Sâu |

> **Nguyên liệu hỏng (`spoiled-items` — phạt `-25 điểm` chất lượng nếu thả nhầm):** `ROTTEN_FLESH`, `POISONOUS_POTATO`, `SPIDER_EYE`, `PUFFERFISH`.  
> **Cá vanilla hỗ trợ tag mặc định:** `COD` (`fish_common`, `fish_river`), `SALMON` (`fish_common`, `fish_river`, `fish_ocean`), `TROPICAL_FISH` (`fish_ocean`).

---

## 6. Bảng 28 Công Thức Nấu Ăn & Chi Tiết Công Dụng / Buff

> **Quy tắc Buff:** Cùng **Nhóm Buff** sẽ thay thế nhau (không cộng dồn vô hạn); khác Nhóm Buff có thể dùng song song. Phẩm chất món nhân sức mạnh/thời lượng (`POOR` ×0.65/0.70 · `NORMAL` ×1.0 · `GOOD` ×1.12/1.15 · `EXCELLENT` ×1.25/1.30 · `LEGENDARY` ×1.40/1.45 · `BURNT` không buff). Đội **Mũ Đầu Bếp (`et_hat_chef`)** nhân thêm `×1.5` thời lượng (trần tối đa **15 phút**).

### 6.1. Công thức Sơ Chế — Thớt Sơ Chế (`CUTTING_BOARD`, dùng Dao Bếp)

| # | Recipe ID | Thành phẩm | Lv | Nguyên liệu đặt lên Thớt | XP |
| :-: | :--- | :--- | :-: | :--- | :-: |
| 1 | `prep_fish_fillet` | `2x` Phi Lê Cá Tươi (`et_ingredient_fish_fillet`) | 1 | `1x` Cá bất kỳ (custom hoặc vanilla) | 12 |
| 2 | `prep_chopped_veg` | `2x` Rau Củ Thái Sẵn (`et_ingredient_chopped_veg`) | 1 | `CARROT` + `POTATO` | 10 |
| 3 | `prep_herb_blend` | `2x` Thảo Mộc Băm Nhuyễn (`et_ingredient_herb_blend`) | 2 | `et_herb_vital` + `BROWN_MUSHROOM` | 16 |
| 4 | `prep_spice_mix` | `2x` Gia Vị Ngũ Vị (`et_ingredient_spice_mix`) | 4 | `et_ingredient_sea_salt` + `SUGAR` + `BLAZE_POWDER` | 22 |

### 6.2. Công thức Nồi Nấu (`COOKING_POT` — cần Nước + Muôi khuấy + Bát Gỗ múc)

| # | Recipe ID / Item ID | Tên món ăn | Lv | Nhiệt / Thời gian / Khuấy | Thứ tự nguyên liệu | Nhóm Buff & Công dụng chi tiết (mức Thường) | XP |
| :-: | :--- | :--- | :-: | :--- | :--- | :--- | :-: |
| 5 | `stew_traveler`<br>`et_stew_traveler` | **Món Hầm Lữ Khách** | 1 | Lửa Vừa · 20–**32**–50s · Khuấy `1` | `CARROT` → `POTATO` → `COOKED_BEEF` | **`SURVIVAL` (5 phút):** Hồi Phục I (5p) + Bảo Hòa I (20s) | 25 |
| 6 | `food_river_porridge`<br>`et_food_river_porridge` | **Cháo Cá Sông Ấm** | 1 | Lửa Nhỏ · 22–**35**–55s · Khuấy `1` | `tag:fish_river` → `WHEAT` → `et_ingredient_sea_salt` | **`EXPLORATION` (6 phút):** Thở Dưới Nước I (6p) + Hồi Phục I (3p) + **+1.0 Mana/s** + **+8% May Mắn Câu Cá** | 28 |
| 7 | `dish_herb_soup`<br>`et_dish_herb_soup` | **Canh Thảo Dược Sinh Mệnh** | 2 | Lửa Vừa · 25–**40**–60s · Khuấy `1` | `et_herb_vital` → `BROWN_MUSHROOM` → `et_ingredient_chopped_veg` | **`MANA` (8 phút):** Hồi Phục II (8p) + **+3.0 Mana/s** | 36 |
| 8 | `food_seafood_soup`<br>`et_food_seafood_soup` | **Súp Hải Sản Biển Xanh** | 3 | Lửa Vừa · 35–**50**–75s · Khuấy `2` | `tag:fish_ocean` → `et_ingredient_chopped_veg` → `BROWN_MUSHROOM` → `et_ingredient_sea_salt` | **`EXPLORATION` (8 phút):** Thở Dưới Nước I (8p) + Bơi Cá Heo I (5p) + May Mắn I (8p) + **+2.0 Mana/s** + **+12% Câu Cá** | 48 |
| 9 | `food_swamp_stew`<br>`et_food_swamp_stew` | **Súp Hầm Đầm Lầy** | 4 | Lửa Nhỏ · 35–**52**–75s · Khuấy `2` | `tag:fish_swamp` → `et_ingredient_herb_blend` → `POTATO` | **`ELEMENTAL_RES` (8 phút):** Kháng Cự I (8p) + Hồi Phục I (5p) + **+1.5 Mana/s** + **+8% Kháng Nguyên Tố** | 54 |
| 10 | `food_mushroom_noodles`<br>`et_food_mushroom_noodles` | **Mì Nấm Thảo Mộc** | 5 | Lửa Vừa · 30–**45**–68s · Khuấy `1` | `WHEAT` → `BROWN_MUSHROOM` → `RED_MUSHROOM` → `et_ingredient_herb_blend` | **`MANA` (9 phút):** Hồi Phục I (9p) + Nhìn Đêm I (9p) + **+4.0 Mana/s** | 62 |
| 11 | `dish_star_feast`<br>`et_dish_star_feast` | **Yến Tiệc Cá Ánh Sao** | 6 | Lửa Vừa · 40–**58**–85s · Khuấy `2` | `et_star_fish` → `et_ingredient_herb_blend` → `BREAD` | **`MANA` (10 phút):** Tốc Độ II (10p) + Hấp Thụ II (10p) + Nhìn Đêm I (10p) + **+5.0 Mana/s** + **+5% Câu Cá** | 80 |
| 12 | `food_nether_hotpot`<br>`et_food_nether_hotpot` | **Lẩu Dung Nham Địa Ngục** | 8 | Lửa Cao · 40–**58**–82s · Khuấy `2` | `tag:fish_nether` → `BLAZE_POWDER` → `et_ingredient_spice_mix` → `et_herb_vital` | **`ELEMENTAL_RES` (10 phút):** Kháng Lửa I (10p) + Kháng Cự I (10p) + Hấp Thụ I (10p) + **+2.5 Mana/s** + **+10% Kháng Nguyên Tố** | 105 |
| 13 | `food_abyssal_banquet`<br>`et_food_abyssal_banquet` | **Đại Tiệc Biển Sâu** | 10 | Lửa Cao · 50–**72**–100s · Khuấy `3` | `tag:fish_legendary` → `et_ingredient_herb_blend` → `et_ingredient_spice_mix` → `GOLDEN_CARROT` | **`SURVIVAL` (12 phút):** Hồi Phục II + Hấp Thụ II + Sinh Lực II + Kháng Cự I (12p) + **+4.5 Mana/s** + **+15% Câu Cá** + **+10% Kháng Nguyên Tố** | 150 |

### 6.3. Công thức Vỉ Nướng (`GRILL` — không cần nước, dùng Muôi lật, tay không lấy món)

| # | Recipe ID / Item ID | Tên món ăn | Lv | Nhiệt / Thời gian / Lật | Thứ tự nguyên liệu | Nhóm Buff & Công dụng chi tiết (mức Thường) | XP |
| :-: | :--- | :--- | :-: | :--- | :--- | :--- | :-: |
| 14 | `honey_cake`<br>`et_honey_cake` | **Bánh Mật Ngọt** | 1 | Lửa Nhỏ · 20–**30**–48s · Lật `1` | `WHEAT` → `SUGAR` → `HONEY_BOTTLE` | **`MOBILITY` (6 phút):** Tốc Độ I (6p) + Hồi Phục I (2p) · **Dùng nâng cấp Pet (`/et pet`) lên Lv.5!** | 26 |
| 15 | `food_herb_grilled_fish`<br>`et_food_herb_grilled_fish` | **Cá Nướng Thảo Mộc** | 2 | Lửa Vừa · 18–**28**–44s · Lật `1` | `et_ingredient_fish_fillet` → `et_ingredient_sea_salt` → `et_herb_vital` | **`SURVIVAL` (7 phút):** Hồi Phục I (7p) + Kháng Cự I (5p) + **+1.5 Mana/s** + **+5% Câu Cá** | 34 |
| 16 | `food_crispy_fillet`<br>`et_food_crispy_fillet` | **Phi Lê Cá Chiên Giòn** | 3 | Lửa Cao · 15–**24**–38s · Lật `1` | `et_ingredient_fish_fillet` → `WHEAT` → `et_ingredient_sea_salt` | **`MOBILITY` (7 phút):** Tốc Độ I (7p) + Đào Nhanh Haste I (7p) | 44 |
| 17 | `food_twilight_roast`<br>`et_food_twilight_roast` | **Cá Chép Mộ Quang Nướng** | 5 | Lửa Vừa · 28–**42**–62s · Lật `2` | `et_twilight_carp` → `et_ingredient_herb_blend` → `et_ingredient_spice_mix` | **`COMBAT` (9 phút):** Sức Mạnh I (9p) + Nhìn Đêm I (9p) + Tốc Độ I (9p) + **+2.0 Mana/s** + **+5% Kháng Nguyên Tố** | 68 |
| 18 | `dish_dragon_steak`<br>`et_dish_dragon_steak` | **Bít Tết Long Hỏa** | 6 | Lửa Cao · 26–**40**–58s · Lật `2` | `COOKED_BEEF` → `BLAZE_POWDER` → `et_herb_vital` | **`COMBAT` (10 phút):** Sức Mạnh II (10p) + Kháng Lửa I (10p) + Tăng Máu I (+4 HP, 10p) | 82 |
| 19 | `food_smoked_cave_trout`<br>`et_food_smoked_cave_trout` | **Cá Hang Xông Khói Phát Sáng** | 7 | Lửa Nhỏ · 32–**48**–70s · Lật `1` | `tag:fish_cave` → `et_ingredient_spice_mix` → `GLOW_BERRIES` | **`EXPLORATION` (9 phút):** Đào Nhanh Haste II (9p) + Nhìn Đêm I (9p) + Kháng Cự I (6p) + **+10% Câu Cá** | 90 |
| 20 | `food_void_feast`<br>`et_food_void_feast` | **Yến Tiệc Hư Không Nướng** | 9 | Lửa Cao · 38–**55**–78s · Lật `2` | `tag:fish_end` → `et_ingredient_spice_mix` → `CHORUS_FRUIT` → `et_herb_vital` | **`COMBAT` (11 phút):** Sức Mạnh II (11p) + Tốc Độ II (11p) + Hấp Thụ II (11p) + **+3.5 Mana/s** + **+8% Kháng Nguyên Tố** | 125 |

### 6.4. 5 Công Thức Bí Mật (`cooking/hidden_recipes.yml` — ẩn trong `/et cook` tới khi khám phá)

> **Cơ chế mở khóa:** Không tiêu thụ cá/nông sản. Hệ thống tự mở vĩnh viễn (lưu SQLite) khi bạn đạt đồng thời **Cooking Level** và đã từng câu/thu hoạch đạt phẩm chất tối thiểu. Riêng **4 món Đại Tiệc Bí Mật (21–24)** có model 3D đặt xuống mặt bàn ăn như Bánh Kem (`Shift + Chuột phải`, **4 khẩu phần**, thu nhỏ dần theo phần còn lại)!

| # | Recipe ID / Item ID | Tên món ăn | Trạm / Lv | Điều kiện mở khóa bí mật | Thứ tự nguyên liệu | Nhóm Buff & Công dụng chi tiết | XP |
| :-: | :--- | :--- | :---: | :--- | :--- | :--- | :-: |
| 21 | `star_feast_secret`<br>`et_food_star_feast_secret` *(Đặt 3D 4 phần)* | **Bí Mật Ánh Sao** | Nồi Nấu · Lv.5 | Cooking Lv.5 + `et_star_fish` (`RARE`, ≥ `NORMAL`) | `et_star_fish` → `et_ingredient_sea_salt` → `GLOW_BERRIES` → `HONEY_BOTTLE` | **`EXPLORATION` (10p):** Nhìn Đêm I + May Mắn I + Tốc Độ I + **+3.5 Mana/s** + **+14% Câu Cá** | 95 |
| 22 | `twilight_banquet_secret`<br>`et_food_twilight_banquet_secret` *(Đặt 3D 4 phần)* | **Tiệc Mộ Quang Bí Ẩn** | Vỉ Nướng · Lv.7 | Cooking Lv.7 + `et_twilight_carp` (`EPIC`, ≥ `FINE`) | `et_twilight_carp` → `et_ingredient_spice_mix` → `GLOW_BERRIES` → `GOLDEN_CARROT` | **`COMBAT` (10p):** Sức Mạnh II (10p) + Nhìn Đêm I + Kháng Cự I (8p) + **+2.5 Mana/s** + **+8% Kháng Nguyên Tố** | 115 |
| 23 | `galaxy_banquet_secret`<br>`et_food_galaxy_banquet_secret` *(Đặt 3D 4 phần)* | **Đại Tiệc Ngân Hà** | Nồi Nấu · Lv.9 | Cooking Lv.9 + `et_fish_galaxy_starfish` (`LEGENDARY`, ≥ `NORMAL`) | `et_fish_galaxy_starfish` → `et_ingredient_herb_blend` → `CHORUS_FRUIT` → `HONEY_BOTTLE` | **`EXPLORATION` (12p):** May Mắn II (12p) + Cá Heo I (7p) + Nhìn Đêm I + **+4.0 Mana/s** + **+20% Câu Cá** + **+6% Kháng NT** | 145 |
| 24 | `abyss_dragonfish_secret`<br>`et_food_abyss_dragonfish_secret` *(Đặt 3D 4 phần)* | **Long Ngư Vô Vực** | Vỉ Nướng · Lv.10 | Cooking Lv.10 + `et_fish_dragonfish` (`LEGENDARY`, ≥ `EXCELLENT`) | `et_fish_dragonfish` → `et_ingredient_spice_mix` → `BLAZE_POWDER` → `GOLDEN_CARROT` | **`ELEMENTAL_RES` (12p):** Kháng Lửa I + Kháng Cự I + Hấp Thụ II (12p) + Sức Mạnh II (10p) + **+4.5 Mana/s** + **+14% Kháng NT** | 165 |
| 25 | `starlight_salad_secret`<br>`et_food_starlight_salad_secret` | **Salad Ánh Sao** | Thớt · Lv.6 | Cooking Lv.6 + **Farming Lv.8** + `et_crop_starlight_bloom` (≥ `FINE`) | `et_crop_starlight_bloom` → `et_crop_strawberry` → `HONEY_BOTTLE` | **`EXPLORATION` (10p):** Tốc Độ II + May Mắn II + Nhìn Đêm I + **+4.5 Mana/s** + **+10% Câu Cá** + **+4% Kháng NT** | 120 |

### 6.5. 3 Công Thức Farm-to-Table Thường (Kết Hợp Nông Trại & Chăn Nuôi)

| # | Recipe ID / Item ID | Tên món ăn | Trạm / Lv | Nhiệt / Thời gian / Lật-Khuấy | Thứ tự nguyên liệu | Nhóm Buff & Công dụng chi tiết | XP |
| :-: | :--- | :--- | :---: | :--- | :--- | :--- | :-: |
| 26 | `food_cabbage_soup`<br>`et_food_cabbage_soup` | **Súp Bắp Cải Đồng Quê** | Nồi Nấu · Lv.1 | Lửa Nhỏ · 18–**26**–40s · Khuấy `1` *(Bát)* | `et_crop_cabbage` → `POTATO` → `et_ingredient_sea_salt` | **`SURVIVAL` (6p):** Hồi Phục I (6p) + Bảo Hòa I (20s) + **+1.5 Mana/s** | 28 |
| 27 | `food_herb_omelette`<br>`et_food_herb_omelette` | **Trứng Cuộn Thảo Mộc** | Vỉ Nướng · Lv.3 | Lửa Vừa · 18–**28**–44s · Lật `1` | `tag:animal_egg` → `et_crop_shallot` → `et_crop_rosemary` | **`MOBILITY` (7p):** Tốc Độ I (7p) + Nhảy Cao I (5p) + **+2.0 Mana/s** | 44 |
| 28 | `food_farm_steak`<br>`et_food_farm_steak` | **Bít Tết Gia Vị Trang Trại** | Vỉ Nướng · Lv.5 | Lửa Cao · 26–**38**–56s · Lật `2` | `COOKED_BEEF` → `et_crop_garlic` → `et_crop_rosemary` → `et_crop_bell_pepper` | **`COMBAT` (9p):** Sức Mạnh II (9p) + Kháng Cự I (6p) + **+1.5 Mana/s** + **+6% Kháng NT** | 75 |

### 6.6. Nông Trại 3D & Chăn Nuôi 3D Mở Chung (`farming/*.yml`, `ranching/ranching.yml`)

> **Chế độ Mở Chung (Không Khóa Chủ Sở Hữu):** Bất kỳ người chơi nào có quyền `endlesstraveler.farm.*` / `endlesstraveler.ranch.*` đều có thể cùng tưới nước, bón phân, thu hoạch, nạp/bật/tháo Máy Tưới & Thùng Ủ Phân, đăng ký/kiểm tra/hủy đăng ký gia súc, nạp Máng Thức Ăn/Máng Nước và thu Trứng/Sữa/Len.

- **10 Giống Cây Trồng 3D (5 giai đoạn `s0..s4`, 5 bậc phẩm chất `Kém → Hoàn Hảo`):** `et_crop_eggplant` (Cà Tím, Lv.1), `et_crop_cabbage` (Bắp Cải, Lv.1), `et_crop_bell_pepper` (Ớt Chuông, Lv.2), `et_crop_cauliflower` (Súp Lơ, Lv.2), `et_crop_shallot` (Hành Tím, Lv.2), `et_crop_strawberry` (Dâu Tây regrow 3 lần, Lv.3), `et_crop_garlic` (Tỏi, Lv.4), `et_crop_rosemary` (Hương Thảo, Lv.6), `et_crop_starlight_bloom` (Hoa Ánh Sao đêm, Lv.8), `et_crop_twilight_lotus` (Sen Mộ Quang thủy sinh trồng trên Nước, Lv.10).
- **Thiết bị & Phân Bón (`/et farm`):** `et_fertilizer_basic` (+20% tốc độ, +8% phẩm chất), `et_fertilizer_rich` (+35%/+20%), `et_fertilizer_arcane` (+45%/+35%), **4 Máy Tưới 3D** (`et_sprinkler_wood/copper/crystal/starlight`, bán kính 2–5 block), **Thùng Ủ Phân 3D (`et_compost_bin`)**.
- **5 Loài Gia Súc & Thiết bị Chăn Nuôi (`/et ranch` — tách biệt 100% với 4 Pet):** `COW` (`et_animal_milk` — Sữa Tươi Trang Trại), `SHEEP` (`et_animal_wool` — Len Mịn Trang Trại), `CHICKEN` (`et_animal_egg` — Trứng Gà Tươi), `PIG`, `RABBIT`; Sổ Đăng Ký `et_farm_registry`, `et_feeder_wood`, `et_feeder_iron`, `et_animal_water_trough`.

---

## 7. Hướng Dẫn Tự Tay Thêm Cá, Cần, Mồi & Món Ăn Mới (Mẫu Copy-Paste)

> **Quy tắc chung để không lỗi khi tự viết thêm:**
> - **ID đặt theo prefix:** cá mới `et_fish_<ten>`, cần mới `et_rod_<ten>`, mồi mới `et_bait_<ten>`, nguyên liệu mới `et_ingredient_<ten>`, món ăn mới `et_food_<ten>`.
> - **Texture PNG:** kích thước lũy thừa 2 (`16×16` hoặc `32×32`, hoặc animated `16×(16*N)` kèm `.mcmeta`), đặt vào `Oraxen/pack/textures/endlesstraveler/fishing/` hoặc `cooking/`.
> - **Đồng bộ 2 nơi nếu bạn sửa trong repo:** sửa ở `EndlessTraveler/plugin-source/src/main/resources/...` rồi copy y hệt sang `EndlessTraveler/server-pack/plugins/EndlessTraveler/...` (nếu sửa thẳng trên server chạy thật thì chỉ sửa trong `plugins/EndlessTraveler/` và `plugins/Oraxen/`, rồi chạy `/oraxen reload all` + `/et admin fish reload` hoặc `/et admin cooking reload`).
> - **Tên hiển thị không được trùng nhau** giữa các item Oraxen! Chạy `python EndlessTraveler/tests/validate.py` để tự kiểm tra 0 lỗi.

---

### 7.1. Mẫu tự thêm 1 LOÀI CÁ MỚI

**Bước 1 — Thêm item vào `Oraxen/items/endlesstraveler_fishing.yml` (+ thả file PNG vào `Oraxen/pack/textures/endlesstraveler/fishing/fish_ten_moi.png`):**
```yaml
et_fish_ten_moi:
  displayname: "<aqua><bold>Tên Cá Mới</bold></aqua>"
  material: SALMON # COD / SALMON / TROPICAL_FISH
  lore:
    - "<gray>Mô tả ngắn gọn về loài cá mới của bạn."
  Pack:
    generate_model: true
    parent_model: "item/generated"
    textures:
      - endlesstraveler/fishing/fish_ten_moi.png
```

**Bước 2 — Thêm vào mục `fish:` trong `fishing/fish.yml`:**
```yaml
  et_fish_ten_moi:
    item-id: "et_fish_ten_moi"
    display-name: "Tên Cá Mới"
    description: "Mô tả hiện trong Fish Codex và lore khi câu được."
    rarity: "RARE"                # COMMON | UNCOMMON | RARE | EPIC | LEGENDARY
    category: "OCEAN"             # RIVER | OCEAN | SWAMP | CAVE | NETHER | END | SPECIAL
    weight: 12.0                  # Trọng số nội bộ trong pool hợp lệ
    worlds: ["NORMAL"]            # NORMAL | NETHER | THE_END | ANY
    biomes: ["ocean", "beach"]    # Để [] nếu xuất hiện mọi biome trong world
    min-y: -128                   # (Tùy chọn) độ cao Y tối thiểu
    max-y: 320                    # (Tùy chọn) ví dụ 54 nếu là cá hang động
    time: "ANY"                   # ANY | DAY | NIGHT
    weather: "ANY"                # ANY | RAIN | CLEAR
    night-multiplier: 1.0         # >1.0 nếu ban đêm dễ cắn hơn (vd 1.5)
    rain-multiplier: 1.0          # >1.0 nếu trời mưa dễ cắn hơn (vd 1.8)
    fishing-type: "WATER"         # WATER | LAVA | LAVA_OR_WATER
    min-weight: 1.5
    max-weight: 6.5
    base-value: 120.0             # Giá bán nền Vault (nhân thêm theo kg & phẩm chất)
    vault-bonus: 0.0              # Thưởng Vault cộng thẳng lúc vừa câu trúng (nếu muốn)
    cooking-tags: ["fish_ocean", "fish_rare"]
```

**Bước 3 — Nạp lại trên server:** `/oraxen reload all` → `/et admin fish reload` → test bằng `/et admin fish give <tên> et_fish_ten_moi`.

---

### 7.2. Mẫu tự thêm 1 CẦN CÂU MỚI hoặc MỒI CÂU MỚI

**Thêm Cần Câu mới** (`Oraxen/items/endlesstraveler_fishing.yml` dùng `material: FISHING_ROD`, `parent_model: "item/handheld_rod"` + thêm vào `fishing/rods.yml`):
```yaml
  et_rod_ten_moi:
    display-name: "<gold><bold>Cần Câu Mới</bold></gold>"
    tier: 4
    rarity-weight-bonus: 0.15     # +15% trọng số cá hiếm
    bite-speed-bonus: 0.12        # +12% tốc độ cắn câu (trần hệ thống 35%)
    size-bonus: 0.10              # +10% kích thước cá
    quality-bonus: 0.10           # +10% phẩm chất cá
    biome-specialty: "SWAMP"      # RIVER | OCEAN | SWAMP | CAVE | NETHER | END | NIGHT | ""
    specialty-weight-mult: 1.40   # ×1.40 trọng số cá đúng chuyên môn
    lava-fishing: false           # true nếu cho phép câu trong Dung Nham Nether
    max-upgrade-level: 5
    unlock-hint: "Cách sở hữu cần câu này"
```

**Thêm Mồi Câu mới** (`Oraxen/items/endlesstraveler_fishing.yml` dùng `material: PAPER` + thêm vào `fishing/baits.yml`):
```yaml
  et_bait_ten_moi:
    display-name: "<aqua>Mồi Câu Mới</aqua>"
    description: "Mô tả tác dụng mồi."
    bite-speed-bonus: 0.08
    size-bonus: 0.06
    quality-bonus: 0.08
    rarity-multipliers:
      RARE: 1.25
      EPIC: 1.20
    category-multipliers:
      SWAMP: 1.60
    night-bonus: 1.0
```

---

### 7.3. Mẫu tự thêm 1 MÓN ĂN MỚI + BUFF MỚI

**Bước 1 — Thêm item món ăn vào `Oraxen/items/endlesstraveler_cooking.yml` (+ thả file PNG `Oraxen/pack/textures/endlesstraveler/cooking/food_ten_moi.png`):**
```yaml
et_food_ten_moi:
  displayname: "<gold><bold>Tên Món Ăn Mới</bold></gold>"
  material: COOKED_SALMON # Chọn material ăn được: COOKED_SALMON, COOKED_BEEF, COOKED_COD, MUSHROOM_STEW, RABBIT_STEW, PUMPKIN_PIE...
  lore:
    - "<gray>Mô tả ngắn về món ăn mới."
  Pack:
    generate_model: true
    parent_model: "item/generated"
    textures:
      - endlesstraveler/cooking/food_ten_moi.png
```

**Bước 2 — Thêm Buff vào `cooking/buffs.yml`:**
```yaml
  buff_ten_moi:
    group: "SURVIVAL"             # SURVIVAL | MANA | COMBAT | MOBILITY | EXPLORATION | ELEMENTAL_RES
    display-name: "Tên Hiệu Ứng Buff"
    duration-seconds: 480         # Thời lượng nền tính bằng giây (tối đa hệ thống 900s)
    potions:
      - "REGENERATION:0:480"      # Cú pháp: TÊN_POTION:CẤP(0=I,1=II):GIÂY
      - "SPEED:0:480"
    mana-regen-bonus: 2.0         # Hồi thêm Mana/giây (trần hệ thống 8.0)
    fishing-luck-bonus: 0.05      # +5% may mắn câu cá (trần hệ thống 0.25)
    elemental-resist-pct: 0.05    # +5% kháng ST nguyên tố (trần hệ thống 0.15)
```

**Bước 3 — Thêm Công Thức vào `cooking/recipes.yml`:**
```yaml
  food_ten_moi:
    result-item-id: "et_food_ten_moi"
    result-amount: 1
    display-name: "<gold><bold>Tên Món Ăn Mới</bold></gold>"
    station: "COOKING_POT"        # COOKING_POT | GRILL | CUTTING_BOARD
    required-level: 4             # Cấp Cooking Level mở khóa trong Sổ Tay /et cook
    needs-water: true             # true cho Nồi Nấu, false cho Vỉ Nướng / Thớt
    heat: "MEDIUM"                # NONE | LOW | MEDIUM | HIGH
    min-time: 25                  # Giây tối thiểu để chín
    ideal-time: 40                # Giây lý tưởng (điểm chất lượng cao nhất)
    max-time: 65                  # Quá mốc này bị trừ điểm / cháy khét
    stir-count: 2                 # Số lần khuấy (Nồi) hoặc lật (Vỉ) bằng Muôi Bếp
    cooking-xp: 55
    buff-id: "buff_ten_moi"       # Khớp ID ở cooking/buffs.yml (để "" nếu là nguyên liệu sơ chế)
    harvest-container: "BOWL"     # "BOWL" nếu múc bằng Bát Gỗ, xóa dòng này nếu lấy tay không
    ingredients:                  # Thứ tự thả nguyên liệu (đúng thứ tự được +10 điểm chất lượng!)
      - "tag:fish_ocean"          # Có thể dùng tag:<tên_tag> hoặc ID cụ thể (CARROT, et_herb_vital...)
      - "et_ingredient_herb_blend"
      - "et_ingredient_sea_salt"
    hint: "Gợi ý ngắn hiển thị mô tả công thức."
```

**Bước 4 — (Tùy chọn) Bán trong Shop & đặt tên tiếng Việt:**
- Nếu muốn mở bán trong `/et shop`, thêm vào `shop.yml` (nhớ giữ `sell-vault < vault-price / amount`) và thêm 1 dòng `case "et_food_ten_moi" -> "Tên Món Ăn Mới";` trong `OraxenHook.resolveFriendlyName(...)` (nếu không bán trong Shop thì không cần sửa Java, plugin tự đọc `display-name` trong YAML!).
- Nạp lại trên server: `/oraxen reload all` → `/et admin cooking reload` → mở `/et cook` để kiểm tra!
