# AutoTube — Android Auto Minimalist YouTube Player

Dự án Kotlin + Android Auto (`androidx.car.app`) + WebView Voice Bridge được xuất từ **AutoTube**.

## 1. Xuất file APK chạy ngay (2 cách)

### Cách A: Build tự động trên GitHub (Không cần cài Android Studio)
1. Tạo repository mới trên GitHub và đẩy toàn bộ thư mục dự án này lên.
2. Vào tab **Actions** -> chọn workflow **Build AutoTube Android APK** -> nhấn **Run workflow**.
3. Sau ~2 phút, tải file `AutoTube-AndroidAuto-debug-apk` (`app-debug.apk`) về điện thoại Android và cài đặt.

### Cách B: Build trực tiếp bằng Android Studio / Gradle
1. Mở thư mục này trong **Android Studio** (hoặc chạy `gradle assembleDebug` trong terminal).
2. File APK đầu ra nằm tại: `app/build/outputs/apk/debug/app-debug.apk`.

## 2. Kích hoạt trên Android Auto
Do chính sách của Google Play hạn chế ứng dụng phát video trực tiếp trên màn hình xe, để chạy trên Android Auto cần bật chế độ nhà phát triển:
1. Mở ứng dụng **Android Auto** trên điện thoại -> vào **Cài đặt (Settings)**.
2. Cuộn xuống mục **Phiên bản (Version)** và chạm liên tục **10 lần** để bật **Chế độ nhà phát triển (Developer mode)**.
3. Nhấn menu 3 chấm góc trên phải -> **Cài đặt cho nhà phát triển (Developer settings)** -> tick chọn **Nguồn không xác định (Unknown sources)**.
4. Cài đặt APK bằng **KingInstaller** hoặc **AAAD** (nếu dùng Android 14+ cần cấp quyền sideload cho Android Auto) hoặc mở trực tiếp trên màn hình Android Box / Car Tablet.

> **An toàn lái xe**: Chỉ xem video khi xe đã dừng đỗ. Khi đang di chuyển, hãy sử dụng điều khiển bằng giọng nói.
