# Module Cá nhân

## Phạm vi

- `GET /users/me`: lấy hồ sơ khi mở Cá nhân / Thông tin cá nhân / Tùy chọn học.
- `PATCH /users/me`: đổi tên hiển thị.
- `PATCH /users/me/preferences`: lưu ngôn ngữ đang học (`en`, `zh`), múi giờ IANA, ngôn ngữ giao diện ưu tiên và ngôn ngữ giải thích (`vi`, `en`, `zh`). Trường ngôn ngữ đang học chưa chọn được bỏ khỏi JSON, không gửi `null`; backend chưa hỗ trợ xóa tùy chọn này.
- `POST /auth/google/link`: liên kết Google bằng Credential Manager.
- `POST /auth/logout`: xóa phiên trên thiết bị, thu hồi trên server.
- `GET /progress/stats/weekly?from=YYYY-MM-DD&timezone=...` và `/monthly`: thống kê tất cả khóa của tài khoản. Tuần bắt đầu thứ Hai, tháng bắt đầu ngày 1, theo múi giờ hồ sơ. Khoảng ngày `[from, to)`; UI hiển thị ngày cuối bao gồm.

Ô thống kê trên Cá nhân dùng **bài hoàn thành tuần này** và **từ đã ôn tuần này**. Không suy ra chuỗi ngày học hay tổng vốn từ từ API này. Độ chính xác là phần trăm do server tính; `null` hiển thị chưa có lượt chấm điểm. Thời gian là số giây server đã ghi nhận, không phải thời gian mở ứng dụng; màn Cá nhân không tự tạo phiên học hay cộng thời gian giả.

Giao diện sáng/tối, nhắc học và dữ liệu thiết bị tiếp tục được lưu cục bộ. Múi giờ hồ sơ dùng cho thống kê; nhắc học hiện theo múi giờ thiết bị. Lưu `uiLocale` chỉ đồng bộ tùy chọn với tài khoản: bản Android hiện vẫn dùng giao diện tiếng Việt, chưa có bản dịch đầy đủ ba ngôn ngữ.

## Giới hạn backend

Đã kiểm tra `planner.service.js`: cả 8 chức năng kế hoạch còn trả 501. Các route PLAN trong app thật hiển thị trạng thái đang phát triển và đường dẫn sang khóa học/nhắc học; không hiển thị lịch, mục tiêu hay kết quả lưu giả. Việc triển khai nghiệp vụ lập lịch thuộc module planner riêng.

Các API quản trị vai trò không có trong màn Cá nhân của học viên. Backend chưa có API avatar, đổi email hoặc xóa tài khoản nên không dựng nút báo thành công cho các chức năng này.

## Thiết kế

Nguồn chính: `docs/design/screenshots/v2/profile.png`, `ProfileHomeScreen`, `StudyField`, `StudyButton`, `V2TopBar`. Refero live không khả dụng (NO_SUBSCRIPTION); đã đọc hướng dẫn forms trong craft-details của skill Refero Design.

Reference lock: giữ Nunito, chữ navy, nền theo theme, panel bo 16, viền rõ, xanh lá cho CTA và vùng tổng quan. Dùng component có sẵn; số liệu API thay nội dung mẫu, không thêm biểu đồ khi API chỉ có tổng kỳ.

| Quyết định | Nguồn | Vai trò |
|---|---|---|
| Giữ thẻ hồ sơ và hai ô thống kê | Ảnh profile V2 | Phân cấp chính, thay nhãn cho đúng ý nghĩa API |
| Thêm Tùy chọn học trong Cài đặt | Các hàng action hiện có | Điều hướng đến form riêng, không làm dài màn sửa tên |
| Form có nhãn, lỗi, nút lưu cố định | StudyField/StudyScreen và craft-details | Đọc được trên màn nhỏ, dùng lại bàn phím và focus có sẵn |
| Thống kê tuần/tháng dạng tổng kỳ | progress.contract.js | Không dựng dữ liệu ngày hoặc chuỗi ngày chưa có trong response |

## Kiểm tra

Unit test dùng MockWebServer đối chiếu URL, Bearer token, JSON tùy chọn, phản hồi thiếu data/lỗi và cập nhật phiên. Test ViewModel kiểm tra múi giờ, biên tuần/tháng, đổi kỳ và bỏ kết quả request cũ sau đổi tài khoản. UI test đi từ Cá nhân đến tùy chọn/thống kê và xác nhận số liệu thật của API giả.

Kết quả 17/10/2026: 52/52 unit test, 10/10 kiểm thử AccountUiTest trên Pixel_10a Android 17 đạt; build debug và lint không có lỗi (còn warning về tài nguyên/style/dependency). Đã đối chiếu ảnh Cá nhân, Tùy chọn học, thống kê tuần/tháng với component V2; kiểm tra riêng việc thu hồi phiên vẫn hoàn thành khi UI đã trở về khách cũng đạt. Bản debug đã được cài và mở trên emulator.

Google thật và dữ liệu thống kê trên tài khoản thật cần cấu hình backend/credential tương ứng.
