# AutoDrive — Ứng dụng Màn Hình Xe Hơi Độc Lập (Tùy Chỉnh Kiểu Android Auto)

Ứng dụng bảng điều khiển xe hơi độc lập tích hợp sẵn **Bản đồ GPS dẫn đường + Trình phát Video YouTube trực tiếp + Điều khiển giọng nói + Đồng bộ nút vô-lăng / Bluetooth**.
**Không cần KingInstaller, không cần phụ thuộc ứng dụng Android Auto của Google.**

## 1. Biên dịch ra file APK
* Đẩy **toàn bộ nội dung bên trong thư mục `AutoDriveTube-Android`** (bao gồm `.github/`, `app/`, `build.gradle.kts`, `settings.gradle.kts`) lên repository GitHub -> vào tab **Actions** chạy **Build AutoDriveTube Android APK** để tải về file `app-debug.apk`.
* Hoặc mở trực tiếp thư mục này trong **Android Studio** và chạy `gradle assembleDebug`.

## 2. Cài đặt và sử dụng trực tiếp trên xe
1. Cài thẳng file `app-debug.apk` lên **Màn hình Android ô tô / Android Box / Điện thoại hoặc Máy tính bảng gắn xe** (chỉ cần chạm file APK và chọn Cài đặt).
2. Cấp quyền **Vị trí (GPS)** và **Micro** khi mở lần đầu.
3. Chế độ xoay ngang tự động chia giao diện kiểu Coolwalk: bên trái là bản đồ GPS trực tiếp, bên phải là video YouTube phát kèm âm thanh ra loa xe.
