# Hệ thống CRM - Phân hệ Quản lý Hoạt động (ACTIVITY)
* Phân hệ này tập trung vào việc số hóa quy trình tương tác với khách hàng (Cuộc gọi, Cuộc gặp, Gửi Email báo giá/giao dịch...), giúp doanh nghiệp theo dõi chặt chẽ lịch sử chăm sóc, đánh giá hiệu suất nhân viên
## Các tính năng nổi bật
### Quản lý Hoạt động Toàn diện (Activity Management)
* CRUD cơ bản: Thực hiện các thao tác Tạo mới, Xem chi tiết, Cập nhật và Xóa hoạt động.

* Theo dõi Trạng thái & Phân loại: Quản lý chi tiết theo trạng thái (Chưa hoàn thành / Đã hoàn thành), mức độ quan trọng, và Loại hình tương tác (CALL, MEETING, EMAIL).

* Hệ thống lọc: Tìm kiếm theo Từ khóa, Trạng thái, Loại hoạt động, Khoảng thời gian (Từ ngày - Đến ngày), Người phụ trách và Khách hàng liên quan.

* Xóa hàng loạt (Bulk Delete): Hỗ trợ chọn nhiều bản ghi cùng lúc để tối ưu hóa thao tác người dùng.
* Tích hợp luồng Dòng thời gian (Timeline) cho phép nhân viên để lại bình luận, dặn dò nội bộ ngay bên trong từng Hoạt động.

* Ứng dụng AJAX (Fetch API) giúp gửi và hiển thị Ghi chú ngay lập tức lên đầu danh sách mà không cần tải lại trang.

* Thiết kế CSDL Đa hình (notable_type, notable_id) cho phép module Note có thể tái sử dụng cho bất kỳ thực thể nào khác trong tương lai.

## Công nghệ sử dụng
* Backend: Java 17, Spring Boot 3.2.4, Spring Data JPA, Hibernate.

* Frontend: HTML5, Thymeleaf, Bootstrap 5, JavaScript (Vanilla JS/Fetch API).

* Database: MySQL 9.1.0 . Ứng dụng B-Tree Index (idx_activity_polymorphic, idx_note_polymorphic) để tối ưu hóa triệt để tốc độ truy vấn khi dữ liệu phình to.

*  Công cụ quản lý: Maven, VS Code.

## Hướng dẫn Cài đặt và Khởi chạy 
# Bước 1: Sao chép mã nguồn (Clone)
*  Sử dụng lệnh sau trong Terminal để tải dự án:

`git clone https://github.com/rockhocduong2-design/phithuong_quanliActivities.git`
# Bước 2: Chuẩn bị môi trường (Prerequisites)
* Yêu cầu hệ thống phải được cài đặt sẵn: VS Code
* Cài các Extension Pack for Java (Bắt buộc):
Language Support for Java™ by Red Hat, Debugger for Java

* Spring Boot Extension Pack (Cực kỳ quan trọng):
Spring Boot Tools, Spring Initializr Java Support, Spring Boot Dashboard
* Java Development Kit (JDK): Phiên bản 17 trở lên.
* Build Tool: Maven.
* MySQL Server (Phiên bản 9.1.0) kèm theo công cụ quản lý giao diện (như MySQL Workbench, DBeaver hoặc XAMPP).
# Bước 3: Cấu hình Cơ sở dữ liệu (Database Setup)

Truy cập vào MySQL Workbench hoặc phpMyAdmin.
Nạp dữ liệu từ file db_crm.sql (nằm trong thư mục /database của dự án) để khởi tạo cấu trúc bảng (Bao gồm bảng activities, notes, users, customers) và dữ liệu mẫu.

# Bước 4: Cấu hình ứng dụng (Project Configuration)
Mở thư mục demomvc bằng VS Code.

Mở file src/main/resources/application.properties.
Chỉnh sửa các thông số kết nối sau để phù hợp với máy cá nhân:

```spring.datasource.url: jdbc:mysql://localhost:3306/db_crm``` 
```spring.datasource.username: [Tên người dùng MySQL]``` 
```spring.datasource.password: [Mật khẩu MySQL]```

![alt text](image.png)

# Bước 5: Biên dịch và Tải thư viện (Build)
Mở Terminal tại thư mục gốc của dự án và chạy lệnh để Maven tự động tải các thư viện cần thiết:
`mvn clean install`

# Bước 6: Khởi chạy ứng dụng (Running)

* Cách 1: Chạy lệnh mvn spring-boot:run trực tiếp từ Terminal
* Cách 2: Sử dụng Spring Boot Dashboard có sẵn trên VS Code để kích hoạt project.

* Sau khi server khởi động thành công, truy cập các địa chỉ sau trên trình duyệt:

[Quản lý Công việc]( http://localhost:8080/activities )
>Lưu ý: Nếu gặp lỗi "Port 8080 is already in use", hãy mở file application.properties và thêm dòng server.port=8081 để đổi cổng.
* Trang danh sách các hoạt động 
![alt text](<Screenshot 2026-04-13 104127.png>)
* Trang chi tiết của 1 hoạt động
![alt text](image.png)
* Trang thêm mới một hoạt động
![alt text](image-2.png)
* trang chỉnh sửa một hoạt động
![alt text](image-1.png)