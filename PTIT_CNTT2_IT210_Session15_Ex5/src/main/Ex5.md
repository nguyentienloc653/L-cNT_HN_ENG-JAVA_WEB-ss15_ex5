## http://localhost:8080/apply-voucher

# BÁO CÁO THIẾT KẾ KIẾN TRÚC - HỆ THỐNG VOUCHER FLASH SALE

## 1. Thiết kế Cơ sở dữ liệu (ERD)

Để giải quyết triệt để yêu cầu nghiệp vụ và đảm bảo tính toàn vẹn dữ liệu, hệ thống được thiết kế với 3 thực thể chính:

* **Voucher**: Lưu trữ thông tin cốt lõi của chương trình khuyến mãi.
    * `id`: Khóa chính.
    * `code`: Mã voucher (duy nhất).
    * `usageLimit`: Số lượng mã còn lại có thể sử dụng.
    * `expiryDate`: Thời hạn sử dụng mã.
    * `status`: Trạng thái hoạt động (ACTIVE/INACTIVE).
* **User**: Lưu trữ thông tin người dùng hệ thống.
    * `id`: Khóa chính.
    * `username`: Tên đăng nhập.
* **VoucherHistory** (Bảng trung gian): Ghi lại lịch sử sử dụng mã của từng người dùng.
    * `id`: Khóa chính.
    * `user_id`: Khóa ngoại liên kết bảng User.
    * `voucher_id`: Khóa ngoại liên kết bảng Voucher.
    * `usedAt`: Thời điểm áp dụng mã thành công.



---

## 2. Chiến lược xử lý Concurrency (Tranh chấp dữ liệu)

### 2.1. Nguyên nhân xảy ra lỗi (Race Condition)
Trong kịch bản Flash Sale, khi hàng nghìn người dùng cùng thao tác tại một thời điểm, hiện tượng tranh chấp dữ liệu xảy ra do:
1.  Nhiều luồng (Thread) cùng truy vấn vào Database và đọc được số lượng `usageLimit` giống nhau (ví dụ: còn 1 mã).
2.  Cả 10 luồng cùng kiểm tra điều kiện `usageLimit > 0` và đều thỏa mãn.
3.  Cả 10 luồng cùng thực hiện lệnh trừ số lượng và lưu lại. Kết quả là số lượng bị âm, hoặc vượt quá giới hạn 10 mã mà doanh nghiệp đề ra ban đầu.

### 2.2. Giải pháp: Pessimistic Locking (PESSIMISTIC_WRITE)
Hệ thống sử dụng cơ chế **Khóa bi quan (Pessimistic Locking)** thông qua Annotation `@Lock(LockModeType.PESSIMISTIC_WRITE)` của Spring Data JPA.

**Lý do lựa chọn:**
* **Đặc thù Flash Sale:** Tỷ lệ tranh chấp dữ liệu cực kỳ cao (High Contention). Nếu sử dụng Optimistic Locking (`@Version`), hệ thống sẽ liên tục ném ra ngoại lệ `Conflict`, buộc người dùng phải tải lại trang và thực hiện lại nhiều lần, gây trải nghiệm xấu.
* **Tính chính xác:** Pessimistic Locking đảm bảo tính nhất quán tuyệt đối ngay tại tầng Database.

**Cơ chế hoạt động:**
1.  Khi một người dùng đầu tiên thực hiện truy vấn Voucher để áp dụng, Database sẽ thực hiện lệnh `SELECT ... FOR UPDATE`.
2.  Dòng dữ liệu chứa mã Voucher đó sẽ bị "khóa" lại bởi giao dịch (Transaction) hiện tại.
3.  Tất cả các luồng khác cố gắng truy cập vào dòng dữ liệu này sẽ phải rơi vào trạng thái chờ (Waiting).
4.  Sau khi người dùng đầu tiên cập nhật xong số lượng và kết thúc giao dịch, khóa mới được giải phóng cho người tiếp theo.
5.  Điều này đảm bảo tại một thời điểm chỉ có duy nhất một giao dịch được phép thay đổi số lượng mã, loại bỏ hoàn toàn rủi ro vượt quá giới hạn sử dụng.