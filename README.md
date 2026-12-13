# 🚗 Smart Parking IoT — Hệ Thống Quản Lý Bãi Giữ Xe Thông Minh

Ứng dụng Android quản lý và giám sát bãi giữ xe hơi (quy mô chung cư mini, 5 ô đỗ **A1 – E1**) ứng dụng **IoT + RFID + ESP32-CAM**, đồng bộ thời gian thực qua **Firebase Realtime Database** và lưu trữ hình ảnh đối chiếu trên **Cloudinary**.

---

## ✨ Tính năng chính

### 🛡️ Phân hệ Bảo vệ (Trực cổng & Giám sát)
- **Giám sát 5 ô đỗ (`A1` – `E1`) theo thời gian thực:** Hiển thị trực quan 4 trạng thái (`Trống`, `Đang dẫn`, `Có xe`, `Đỗ sai`) kèm cảnh báo rung & âm thanh khi có xe đỗ nhầm ô.
- **Đối chiếu hình ảnh vào – ra:** Tự động hiển thị song song ảnh chụp lúc vào và ảnh vừa chụp lúc ra từ ESP32-CAM (hỗ trợ bấm để phóng to).
- **Xử lý vi phạm & điều khiển barrier:** Tính phí phạt đỗ sai (`50.000đ/lần`), cho phép xác nhận thu phạt (xóa số lần vi phạm về `0`) hoặc bảo lưu cộng dồn cho lượt sau, đồng thời gửi lệnh **Mở cổng** / **Từ chối** xuống phần cứng.

### 🚘 Phân hệ Khách hàng / Cư dân
- **Tra cứu vị trí xe nhanh:** Nhập mã số thẻ (`001`–`005`) để xem vị trí ô đỗ thực tế, thời gian gửi và hình ảnh xe lúc vào cổng.
- **Lưu thẻ cá nhân:** Ghi nhớ mã thẻ bằng Preferences DataStore để tự động tra cứu và nhận cảnh báo ngay khi xe đỗ sai vị trí.

---

## 🔄 Luồng hoạt động hệ thống

1. **Khi xe vào cổng:**
   - Tài xế quẹt thẻ RFID (RC522) → Servo mở barrier → ESP32-CAM chụp ảnh lúc vào, tải lên **Cloudinary** và đồng bộ thông tin phiên gửi lên **Firebase**.
   - Hệ thống điều phối hàng chờ, hiển thị số ô trên LCD1602, phát loa hướng dẫn (JQ6500) và bật LED xanh tại ô đỗ đích.
2. **Giám sát trong bãi:**
   - Cảm biến hồng ngoại (IR) tại 5 ô đỗ liên tục cập nhật trạng thái lên node `slots` trên Firebase.
   - Nếu xe đỗ nhầm ô chưa được mời → kích hoạt LED đỏ nhấp nháy, hú còi cảnh báo và tự động ghi nhận `violations`.
3. **Khi xe ra cổng:**
   - Tài xế quẹt thẻ tại cổng ra → ESP32-CAM chụp ảnh lúc ra và đẩy vào node `gate_action/current_exit`.
   - Màn hình Bảo vệ tự động hiển thị song song ảnh vào/ra và lịch sử vi phạm (nếu có).
   - Bảo vệ bấm **Xác nhận khớp & Mở cổng** (hoặc **Từ chối**) → App ghi lệnh xuống `gate_action` để ESP32 điều khiển barrier.

---

## 🛠️ Tech Stack & Kiến trúc

- **Ngôn ngữ & UI:** Kotlin, Jetpack Compose (Material 3), Pull-to-Refresh, Navigation Compose
- **Kiến trúc:** **MVI (Model-View-Intent) + Clean Architecture**
  - `domain/`: Thuần Kotlin (Models, Repository Interface, UseCases)
  - `data/`: Firebase Realtime Database (`callbackFlow`), Preferences DataStore, DTOs & Mapper
  - `presentation/`: StateFlow (`UiState`), `Intent`, `Effect` (Channel)
  - `di/`: Hilt + KSP
- **Thư viện chính:**
  - Firebase Android BoM (`firebase-database`)
  - Hilt (`dagger.hilt.android`)
  - Coil 3 (`coil-compose`, `coil-network-okhttp`)
  - Jetpack DataStore (`datastore-preferences`)
- **Phần cứng & Cloud:** ESP32, ESP32-CAM, RFID RC522, IR Sensors, Cloudinary, Firebase Realtime Database

---

## 📁 Cấu trúc thư mục chính

```text
com.example.smartparking
├── di/              # Hilt modules (Firebase, DataStore, Repository)
├── core/            # Resource, Constants, DateTimeUtils, FineCalculator, Theme, UI Components
├── domain/          # Models, ParkingRepository, UseCases (thuần Kotlin)
├── data/            # FirebaseDataSource, CardPreferencesDataSource, DTOs, Mapper, RepositoryImpl
└── presentation/    # Navigation, RoleSelection, Guard (MVI), Customer (MVI)
```

---

## 🚀 Hướng dẫn cài đặt & chạy dự án

1. Clone repository:
   ```bash
   git clone https://github.com/thanhvuu/Smart_Parking_IOT.git
   ```
2. Tạo project trên **Firebase Console**, bật **Realtime Database**, thêm ứng dụng Android với package name `com.example.smartparking`.
3. Tải file `google-services.json` và đặt vào thư mục `app/` (`app/google-services.json`).
4. Mở dự án bằng **Android Studio**, bấm **Sync Project with Gradle Files** và chạy ứng dụng.
