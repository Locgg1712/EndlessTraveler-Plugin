# HƯỚNG DẪN SỬ DỤNG & ĐƯA WIKI ENDLESS TRAVELER LÊN MẠNG CHO NGƯỜI CHƠI

## 1. Mở Xem Trực Tiếp Trên Máy (Offline 100%)
- Mở thư mục `EndlessTraveler/wiki/` và nháy đúp chuột vào **`index.html`**.
- Website chạy trực tiếp qua giao thức `file://` không cần cài đặt server web hay internet.

## 2. Đưa Lên Web Miễn Phí Cho Tất Cả Người Chơi Tra Cứu Online
Bạn có thể upload nguyên thư mục `EndlessTraveler/wiki/` lên bất kỳ dịch vụ tĩnh miễn phí nào trong ~30 giây:
1. **Cloudflare Pages / Netlify Drop:**
   - Truy cập `https://app.netlify.com/drop` → kéo thả cả thư mục `wiki` vào trình duyệt → nhận ngay link chia sẻ cho cả server.
2. **GitHub Pages:**
   - Tạo repository public mới, upload toàn bộ nội dung bên trong thư mục `wiki/` (`index.html`, `styles.css`, `app.js`, `data.js`, `assets/`), bật `Settings -> Pages -> Deploy from main / root`.
3. **Chạy thử qua Terminal cục bộ:**
   ```powershell
   cd "EndlessTraveler/wiki"
   python -m http.server 8080
   ```
   Mở trình duyệt tới `http://localhost:8080`.
