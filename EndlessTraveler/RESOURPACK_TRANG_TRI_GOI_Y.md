# GỢI Ý CÁC MẪU RESOURCE PACK TRANG TRÍ & RPG TƯƠNG THÍCH MC 26.3

> Tất cả Resource Pack dưới đây đã được kiểm tra trên **Modrinth** có bản phát hành chính thức cho **Minecraft 26.3**, hoạt động ở phía Client (người chơi tự cài hoặc ghép gói) **song song hoàn toàn với Oraxen** nhờ cấu hình `layer: "endlesstraveler"` và `predicates: false` trong `plugins/Oraxen/settings.yml`.

---

## 1. Nhóm Trang Trí Nội Thất, Thiên Nhiên & Kiến Trúc 3D

| Tên Pack | Lượt Tải | Điểm Nổi Bật | Link Modrinth |
| :--- | :---: | :--- | :--- |
| **Fresh Flower Pots: 3D** | 10K+ | Biến chậu hoa, cây cảnh trong nhà thành mô hình 3D sinh động | https://modrinth.com/resourcepack/fresh-flower-pots-3d |
| **Drigo 3D Lanterns x Punchy** | 2M+ | Đèn lồng treo & đèn đặt bàn 3D cực đẹp cho lâu đài/quán rượu | https://modrinth.com/resourcepack/drigo-3d-lanterns-x-punchy |
| **RAY's 3D Ladders** | 2.9M+ | Thang leo 3D nổi khối thay cho thang 2D phẳng lì | https://modrinth.com/resourcepack/rays-3d-ladders |
| **RAY's 3D Rails** | 3.4M+ | Đường ray xe mỏ 3D chân thực | https://modrinth.com/resourcepack/rays-3d-rails |
| **Crystal Vanilla Tweaks** | 489K+ | Tinh chỉnh giao diện, cỏ mượt, viền kính sạch & tinh gọn | https://modrinth.com/resourcepack/crystal-vanilla-tweaks |
| **Delight-map** | 32K+ | Giao diện & chi tiết bản đồ phong cách ấm áp, dễ nhìn | https://modrinth.com/resourcepack/delight-map |

---

## 2. Nhóm Hoạt Ảnh Sinh Vật & Không Khí Trung Cổ / Fantasy RPG

| Tên Pack | Lượt Tải | Điểm Nổi Bật | Link Modrinth |
| :--- | :---: | :--- | :--- |
| **Fresh Animations** *(+ Extensions / Objects)* | 53M+ | Tạo hoạt ảnh biểu cảm mắt, đi lại, vẫy cánh cho toàn bộ Mob Vanilla & Boss dùng thân Mob Vanilla *(cần mod EMF + ETF ở Client nếu dùng)* | https://modrinth.com/resourcepack/fresh-animations |
| **Mypowerbob's Fantasy Villagers** | 2.8K+ | Đổi ngoại hình dân làng sang phong cách Trung Cổ / RPG | https://modrinth.com/resourcepack/mypowerbobs-fantasy-villagers |
| **Fantasy 3D Armors** | 4.5K+ | Làm lại bộ giáp Vanilla sang phong cách hiệp sĩ 3D | https://modrinth.com/resourcepack/fantasy-3d-armors |
| **Fantasy 3D Tools** | 3K+ | Công cụ khai thác, rìu, cuốc phong cách giả tưởng 3D | https://modrinth.com/resourcepack/fantasy-3d-tools |
| **Weskerson's 3D Items** | 1.9M+ | Nâng cấp hàng loạt vật phẩm Vanilla thường ngày sang 3D | https://modrinth.com/resourcepack/tools-and-utils |
| **Thalyrus II Medieval Age** | 23K+ | Âm thanh chiến đấu & giao diện chủ đề Trung Cổ hùng tráng | https://modrinth.com/resourcepack/thalyrus2 |
| **MedievalMusic** | 127K+ | Bổ sung nhạc nền Trung Cổ khi khám phá lâu đài & hầm ngục | https://modrinth.com/resourcepack/medievalmusic |
| **Stellarity Resource Pack** *(Bắt buộc khi vào The End Stellarity)* | 1M+ | Cung cấp toàn bộ texture vật phẩm, giáp, vũ khí, UI và tên tùy chỉnh của datapack `Stellarity` | https://modrinth.com/resourcepack/stellarity-rp |
| **Stellarity Music Addon** *(Tùy chọn)* | 100K+ | Nhạc nền riêng cho 23 biome The End của Stellarity | https://modrinth.com/resourcepack/stellarity-music |

---

## 3. Lưu Ý Khi Dùng Song Song Với Server EndlessTraveler (Oraxen)

1. Server đã thiết lập `pack.dispatch.layer: "endlesstraveler"`, `predicates: false` và tắt `font.yml` / `sounds.yml` trong `plugins/Oraxen/`, nên Resource Pack của Oraxen **không xóa** các pack trang trí ở Client; đồng thời bảo toàn toàn bộ **236 vật phẩm v2.4.0** (vũ khí 3D, vương miện 3D, 3 trạm bếp 3D, giá trưng bày cá & 4 cá Easter Egg 3D, 4 đại tiệc 3D đặt bàn, 50 giai đoạn cây nông trại 3D và thiết bị tưới tiêu/chăn nuôi 3D).
2. Nếu bạn dùng `Fresh Animations` ở Client, hãy cài thêm **Entity Model Features (EMF)** và **Entity Texture Features (ETF)** trên client Fabric/NeoForge 26.3 để hoạt ảnh 3D của Mob hoạt động đầy đủ.
3. Thứ tự ưu tiên gợi ý trên Client: đặt pack trang trí Vanilla (`Fresh Animations`, `RAY's 3D...`, `Drigo 3D Lanterns`) ở trên pack mặc định; pack Server của Oraxen dùng namespace riêng `oraxen:*` nên luôn hiển thị bình thường không xung đột.
