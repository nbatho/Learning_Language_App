# Database của dự án

Thiết kế dựa trên [báo cáo phân tích hệ thống](../bao-cao-phan-tich-thiet-ke-he-thong.html), đối chiếu backend Express/PostgreSQL hiện có.

- [Thiết kế đầy đủ, ERD và quy tắc nghiệp vụ](../../../Learning_Language_Backend/docs/database-design.md).
- [Từ điển 51 bảng PostgreSQL: cột, kiểu, PK/FK, CHECK và index](../../../Learning_Language_Backend/docs/database-dictionary.md).
- [SQL migrations của backend](../../../Learning_Language_Backend/migrations/README.md).
- [Thiết kế SQLite cho Android Room](android-local-schema.sql).

PostgreSQL là dữ liệu server; Room được thiết kế để giữ cache, nháp tự luyện và lịch sử trên máy theo từng tài khoản. Sáu migration và seed đã áp dụng lên Supabase ngày 23/09/2026: 51 bảng nghiệp vụ trong schema `learning`, 1 view tiến độ, en/zh và chưa có khóa học. Room schema mới là thiết kế, chưa tích hợp Entity/DAO vào Android.

Backend dùng schema riêng `learning` qua Express. Nháp Writing/Speaking tự luyện và OCR không tự đồng bộ lên server. Bài nộp kiểm tra có luồng lưu/upload riêng. Chi tiết ranh giới bảo mật, auth provider, retention và phần service cần triển khai nằm trong tài liệu thiết kế đầy đủ.
