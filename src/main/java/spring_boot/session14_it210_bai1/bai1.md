Phần 1 - Phân tích logic: Hãy trace code và giải thích tại sao đơn hàng lại bị cập nhật sai trạng thái dù tiền chưa trừ.
Vòng đời của Transaction đang bị thiếu những lệnh quan trọng nào?

1. Trace code
   Mở Session: sessionFactory.openSession().
   Cập nhật Đơn hàng: Lấy đối tượng Order, set status thành "PAID" và gọi session.update(order).
   Gặp lỗi giả lập: Dòng if (true) throw new RuntimeException(...) khiến chương trình dừng ngay lập tức và nhảy xuống
   khối catch.
   Bỏ qua cập nhật Ví: Vì đã nhảy vào catch, lệnh trừ tiền trong Wallet chưa bao giờ được thực thi.
   Đóng Session: session.close().

2. Tại sao đơn hàng vẫn bị cập nhật sai trạng thái?
   Trong Hibernate, khi cấu hình hibernate.connection.autocommit = true (mặc định của nhiều driver JDBC nếu không chỉ
   định transaction), mỗi lệnh update đơn lẻ sẽ được gửi xuống DB và thực thi ngay lập tức.
   Kể cả khi không có autocommit, việc thiếu một Transaction quản lý tập trung khiến các lệnh này rời rạc. Khi lệnh 1 (
   Update Order) chạy xong, nó đã "xong việc" của nó trước khi lệnh 2 kịp lỗi.

3. Vòng đời Transaction đang thiếu gì?
   session.beginTransaction(): Để gom các lệnh vào một đơn vị công việc duy nhất.
   transaction.commit(): Để xác nhận thay đổi xuống DB.
   transaction.rollback(): Để hủy bỏ mọi thay đổi nếu có lỗi giữa chừng.