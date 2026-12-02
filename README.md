# Leaf Menu – mod Fabric cho Minecraft 1.21.11

Tính năng:
- **Video làm nền** cho sảnh (menu chính), chơi đơn, chơi server, cài đặt (mọi màn hình khi chưa vào thế giới). Video lặp mượt 10,5 giây.
- **Nhạc của video** phát lặp ở menu (thay nhạc menu gốc), tự mờ dần khi vào game. Chỉnh bằng thanh *Music* của Minecraft.
- **Âm thanh click** "clicky" (4 biến thể ngẫu nhiên) cho mọi nút bấm.
- **Lá rơi trên nút** – như lá rơi ngoài cửa sổ: nằm giữa nền nút và chữ, bị cắt gọn trong khung nút.
- **Nút & thanh trượt tông lá thu** (nâu hổ phách / cam / vàng).

## Cách build (mình KHÔNG build được trong môi trường của mình vì không có mạng tới Maven)

### Cách 1 – GitHub Actions (dễ nhất, không cần cài gì)
1. Tạo repo GitHub mới, upload toàn bộ thư mục này (file `menu.lmv` ~20 MB, vẫn nhỏ hơn giới hạn 100 MB).
2. Vào tab **Actions** → workflow *build* tự chạy (hoặc bấm *Run workflow*).
3. Tải artifact **leafmenu-jar**, giải nén lấy `leafmenu-1.0.0.jar`.

### Cách 2 – Build trên máy
1. Cài **JDK 21** (https://adoptium.net).
2. Giải nén, chạy `build.bat` (Windows) hoặc `./gradlew build`.
3. File mod: `build/libs/leafmenu-1.0.0.jar` (không lấy file `-sources`).

## Cài đặt
Cần Minecraft **1.21.11**, **Fabric Loader** và **Fabric API**. Bỏ `leafmenu-1.0.0.jar` vào thư mục `mods`.

## Tuỳ chỉnh
File `config/leafmenu.properties` (tự tạo khi chạy lần đầu): bật/tắt `video`, `music`, `leaves`; `videoDim` (độ tối phủ lên video), `musicVolume`, `leavesPerButton`.

## Gặp lỗi?
Nếu build lỗi hoặc game báo lỗi, copy nguyên nội dung lỗi gửi lại cho mình. Phiên bản Loom/Fabric API trong `build.gradle` và `gradle.properties` có thể cần chỉnh theo https://fabricmc.net/develop/.
