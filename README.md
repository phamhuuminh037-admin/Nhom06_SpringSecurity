HƯỚNG DẪN CHẠY CHƯƠNG TRÌNH DEMO – NHÓM 06 – SPRING SECURITY
(Hướng dẫn đầy đủ: Nhom06_SpringSecurity\README.md)

1. Yêu cầu
   - JDK 21 (kiểm tra bằng lệnh: java -version)
   - Không cần cài Maven, dùng Maven Wrapper có sẵn (mvnw.cmd)
   - Lần chạy đầu cần Internet để tải thư viện (Spring Boot 3.3.5)

2. Chạy chương trình (Windows)
   - Mở thư mục Nhom06_SpringSecurity (thư mục chứa pom.xml)
   - Gõ cmd vào thanh địa chỉ của thư mục đó rồi Enter
   - Chạy lệnh:
       .\mvnw.cmd spring-boot:run
   - Đợi dòng "Tomcat started on port 8080", mở trình duyệt:
       http://localhost:8080/
   - Dừng chương trình: Ctrl + C

3. Tài khoản đăng nhập
   - ADMIN: admin / Admin@123
   - USER : user  / User@123

4. Kịch bản demo
   Thành công:
   - admin đăng nhập -> vào /admin/dashboard -> vào /books và xóa 1 cuốn sách
   - user đăng nhập -> vào /user/dashboard và /books (chỉ xem, không có nút Xóa)
   Lỗi / ngoại lệ:
   - Đăng nhập sai mật khẩu -> quay về /login?error
   - user mở http://localhost:8080/admin/dashboard -> trang 403
   - Chưa đăng nhập mở /admin/dashboard -> bị chuyển về /login

5. Chạy kiểm thử tự động (11 test)
       .\mvnw.cmd test
   Kết quả mong đợi: Tests run: 11, Failures: 0, Errors: 0 - BUILD SUCCESS

6. Nếu cổng 8080 bị chiếm
       .\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"
   rồi mở http://localhost:8081/
