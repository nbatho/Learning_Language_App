# Đối chiếu Figma với báo cáo 1.6 — 29/09/2026

**Lưu ý:** Biên bản này ghi tình trạng *trước khi sửa*. Các màn luyện viết và lối vào bản đầu đã được cập nhật sau đợt đối chiếu; xem [trạng thái mới](README.md#cập-nhật-báo-cáo-16--29092026). Bài nghe/bài học cũ vẫn là bản trình diễn độc lập.

Nguồn: [báo cáo phân tích thiết kế](../bao-cao-phan-tich-thiet-ke-he-thong.html), phiên bản 1.6 ngày 29/09/2026; [Figma — 08 Redesign · Green Learning](https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=172-47).

Đã đọc cấu trúc một trang Figma hiện có, nội dung của 132 màn thuộc 14 nhóm chức năng; kiểm tra các liên kết prototype liên quan và ảnh màn luyện viết, cá nhân, bài nghe. Kết luận về thiếu màn hình áp dụng cho thiết kế được kiểm tra, không khẳng định trạng thái mã Android hoặc API.

## Các điểm cần cập nhật

| Ưu tiên | Nội dung | Bằng chứng trong Figma | Yêu cầu từ báo cáo / hướng sửa |
| --- | --- | --- | --- |
| Cao | Luyện viết tiếng Anh vẫn là viết bài luận | [PRACTICE-08](https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-16187) có `EN-W02 · Task 2`, đề essay, vùng nhập bài và nút `Lưu nháp & tự đánh giá`. Prototype đi từ PRACTICE-07 → 08 → 17 tự đánh giá → 19 hoàn thành tự luyện. | FR08, UC06, BR06 và mục 9: thay bằng hai dạng sắp xếp câu/chọn từ còn thiếu, được chấm theo đáp án. EN-W01 là sắp xếp câu; EN-W02 là chọn từ. Tách Speaking tự luyện khỏi Writing chấm đáp án. |
| Cao | Chưa thể hiện đủ luyện viết tiếng Trung | [PRACTICE-01](https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-16093) chỉ có lối Writing/Speaking IELTS. LESSON-01 có nhãn `Sắp xếp câu` nhưng chưa có màn thao tác luyện viết tương ứng trong tập màn đã kiểm tra. | FR08, UC06 và mục 9.1: bổ sung cả hai dạng trong khóa Trung, ô chữ Hán, bật/tắt pinyin, ngữ cảnh và giải thích tiếng Việt. Tích hợp trong 12 bài hiện có, gồm mẫu ZH03, ZH08 và ôn ZH12. |
| Cao | Cộng đồng vẫn là chức năng đang truy cập được | [PROFILE-01](https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-17790) có `Cộng đồng →`; liên kết node `176:2434` mở COMMUNITY-01. Còn 12 màn cộng đồng; AUTH-03 có câu `Tên dùng trong cộng đồng`. | Điều chỉnh phạm vi 29/09 và mục 8.2: bản đầu không có lối vào cộng đồng. Gỡ entry point và nội dung phụ thuộc; có thể chuyển các màn sang khu vực phát triển sau có ghi chú rõ. |
| Cao | Luồng luyện từng câu chưa đủ | [LESSON-04](https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-14958) hiển thị `Câu 1 / 5`; nút `Nộp câu trả lời` đi thẳng tới LESSON-05 có `4 / 5 câu đúng` và `Tiến độ đã cập nhật`. Có trò chơi từ vựng riêng nhưng chưa thể hiện đủ vòng luyện viết mới. | UC06, mục 8.1 và T11: chọn/xếp → Kiểm tra → phản hồi đúng/sai, câu hoàn chỉnh và giải thích → Tiếp tục → kết quả sau đủ câu → luyện lại câu sai. Bổ sung trạng thái chưa đủ từ/chưa chọn, đang chấm, lỗi mạng giữ lựa chọn, khôi phục đúng câu và thứ tự. |
| Vừa | Lộ trình IELTS vẫn dùng nhãn cũ | [COURSE-07](https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-14701) còn `EN-W01 · Task 1`, `EN-W02 · Task 2`. | Đổi sang tên hai dạng luyện cấu trúc câu đúng mục 9.2; không diễn đạt như bài IELTS Writing đầy đủ. |
| Vừa | AI hội thoại mở vẫn có trong thiết kế | [CHAT-01](https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-18231) thuộc nhóm sáu màn Chat; Trang chủ còn `Luyện hội thoại với trợ lý`. | Mục phạm vi đã loại AI Tutor hội thoại mở khỏi bản đầu. Đây là lệch phạm vi có sẵn, ngoài các thay đổi luyện viết/cộng đồng vừa chốt. Cần tách sang phát triển sau. |

## Những phần có thể giữ

- Khung mobile 390 px, năm tab chính và dạng một câu trên một màn đã có nền tảng phù hợp.
- Có trò chơi ghép từ/quiz, màn kết quả, giải thích và trạng thái lỗi mạng. Cần nối và bổ sung cho luồng mới; sự hiện diện của trò chơi riêng chưa đủ đáp ứng FR08.
- Có nháp trên máy và thử gửi lại; cần đặc tả thêm phiên đang làm đã có một số câu được ghi nhận. Phân biệt đáp án đang chọn chưa gửi với kết quả từng câu đã gửi thành công.
- Bài viết mở trong kiểm tra cuối mô-đun, trạng thái chờ chấm và điểm bốn kỹ năng vẫn phù hợp. Không thay phần kiểm tra này bằng cơ chế tự đánh giá của luyện Speaking hoặc xóa theo thay đổi Writing thường ngày.
- Các ghi chú không quy đổi điểm luyện tập thành IELTS band vẫn phù hợp.

## Tiêu chí để xác nhận Figma đã đồng bộ

1. Có bốn tổ hợp ngôn ngữ/dạng bài: Anh xếp câu, Anh chọn từ, Trung xếp câu, Trung chọn từ.
2. Prototype thể hiện chọn/đổi/gỡ từ, kiểm tra, phản hồi đúng và sai, tiếp tục, kết quả đủ câu và luyện lại lỗi.
3. Có trạng thái đang chấm, mất mạng, thử lại và tiếp tục phiên dang dở, giữ đúng câu/thứ tự/lựa chọn. Luyện lại không thay điểm lần đầu; chưa đủ câu không hiển thị hoàn thành bài.
4. Pinyin bật/tắt nhất quán ở màn luyện viết tiếng Trung; không xuất hiện trong bài tiếng Anh.
5. Không còn lối vào cộng đồng hoặc AI hội thoại mở trong luồng bản đầu. Các màn lưu cho tương lai được tách và ghi chú.
6. Lộ trình EN-W01/EN-W02 và nhãn kết quả phù hợp với luyện câu chấm đáp án; Speaking tự luyện và kiểm tra mô-đun vẫn có luồng riêng.

Figma chỉ chứng minh cách giao diện thể hiện các quy tắc. Việc server lưu từng đáp án, chống gửi trùng và chỉ tính hoàn thành khi đủ câu phải được xác nhận bằng kiểm thử API/Android riêng.
