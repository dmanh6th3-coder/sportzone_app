# SportZone - Ứng dụng bán đồ thể thao

 - SportZone là ứng dụng mua sắm đồ thể thao trên nền tảng Android, được phát triển nhằm áp dụng các kiến thức lập trình Android vào một dự án thực tế. Ứng dụng gồm hai luồng sử dụng chính: Khách hàng (Customer) và Quản trị viên (Admin).
# Công nghệ sử dụng

### Ngôn ngữ lập trình:

- Kotlin

### Kiến trúc:

- MVVM

- Clean Architecture

### Android Development:

- Android SDK

- Activities & Fragments

- Android Lifecycle

- RecyclerView

- View Binding

- Navigation Component

### Android Jetpack:

- ViewModel

- Kotlin Coroutines & Flow

- Room Database

### Backend & Services:

- Firebase Authentication

- Cloud Firestore

- Cloudinary (Lưu trữ hình ảnh)

- Google Maps API

- ZaloPay SDK

# Chức năng chính

### 1. Khách hàng (Customer)

- Đăng ký và đăng nhập tài khoản.

- Xem danh sách và tìm kiếm sản phẩm.

- Xem thông tin chi tiết sản phẩm.

- Thêm sản phẩm vào giỏ hàng.

- Cập nhật số lượng và xóa sản phẩm khỏi giỏ hàng.

- Lưu trữ và quản lý dữ liệu giỏ hàng bằng Room Database.

- Quản lý địa chỉ nhận hàng thông qua Google Maps.

- Đặt hàng và thanh toán qua ZaloPay (Sandbox).

### 2. Quản trị viên (Admin)

- Thêm sản phẩm mới.

- Chỉnh sửa thông tin sản phẩm.

- Xóa sản phẩm.

- Quản lý thông tin và hình ảnh sản phẩm.

# Kiến trúc dự án

- Dự án áp dụng MVVM kết hợp Clean Architecture, chia thành ba tầng chính:

- Presentation: Quản lý giao diện người dùng, Activity, Fragment và ViewModel.

- Domain: Chứa các nghiệp vụ, Use Case và Repository Interface.

- Data: Xử lý dữ liệu, triển khai Repository và làm việc với Firebase, Room Database cùng các dịch vụ bên ngoài.

# Một số kỹ thuật đã áp dụng

- Sử dụng MVVM kết hợp Clean Architecture để tổ chức mã nguồn.

- Sử dụng Repository Pattern để quản lý và xử lý dữ liệu.

- Sử dụng Use Case để tách biệt các nghiệp vụ của ứng dụng.

- Sử dụng Kotlin Coroutines và Flow để xử lý tác vụ bất đồng bộ và theo dõi thay đổi dữ liệu.

- Sử dụng Room Database để lưu trữ dữ liệu giỏ hàng cục bộ.

- Sử dụng Firebase Authentication để xác thực người dùng và Cloud Firestore để lưu trữ dữ liệu.

- Sử dụng Cloudinary để lưu trữ hình ảnh sản phẩm.

- Tích hợp Google Maps API và ZaloPay SDK phục vụ chức năng địa chỉ và thanh toán.