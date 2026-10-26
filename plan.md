# Kế hoạch tối ưu cấu trúc feature và xử lý giao diện

Ngày lập: 26/10/2026.

Trạng thái: đã triển khai và kiểm tra hoàn tất.

Chi tiết thay đổi: [Cấu trúc feature sau refactor](docs/architecture/feature-refactor.md). Bản đồ route: [feature-routes.json](docs/architecture/feature-routes.json).

## 1. Mục tiêu và phạm vi

- Giữ cách tổ chức theo feature, làm rõ nơi sở hữu UI và state.
- Gộp wrapper, biến thể và component nhỏ khi việc tách riêng không tạo thêm trách nhiệm rõ ràng.
- Chuyển phần nối ViewModel với UI từ bộ điều phối cấp app về feature tương ứng.
- Giữ các màn có mục đích và tương tác độc lập, kể cả khi file ngắn.
- Bảo toàn giao diện, dữ liệu, hành vi Back, bottom bar và khả năng xem các frame Figma trong quá trình chuyển đổi.

Không đặt chỉ tiêu giảm số file. Đợt refactor này không bao gồm tích hợp API còn thiếu, thay đổi nghiệp vụ, chia Gradle module hoặc viết lại toàn bộ renderer Figma.

## 2. Hiện trạng cần giải quyết

1. Nhiều file `*Screen.kt` chỉ gọi `V2Screen("mã Figma", actions)` và khai báo Preview.
2. Registry đăng ký một screen nhưng `StudyChineseApp` có thể chọn `AccountScreen` hoặc `LearningScreen` để hiển thị UI khác khi có dependency thật.
3. `AccountScreen` xử lý cả auth, profile, progress và planner; `LearningScreen` xử lý home, course, lesson và exercise.
4. Một số route biểu diễn trạng thái của cùng màn: chọn đáp án, đang gửi, gửi lỗi, mặt trước/sau thẻ hoặc kết quả đang chờ.
5. Layout sinh tự động, renderer, bindings và script migration có liên hệ với tên route/file. Đổi cấu trúc cần kiểm tra cả công cụ hỗ trợ.
6. `FigmaV2CoverageTest` hiện kỳ vọng 163 route và 160 layout; các test tương tác dùng mã route hiện tại. Đây là ràng buộc tương thích cần kiểm chứng lại trước khi triển khai.

## 3. Quy tắc tách và gộp

| Trường hợp | Quyết định |
| --- | --- |
| Màn có mục đích, dữ liệu hoặc tương tác độc lập | Giữ screen riêng dù file ngắn |
| Cùng màn, khác loading/error/selected/success | Dùng state; chỉ giữ destination riêng nếu có yêu cầu điều hướng độc lập |
| Cùng bố cục, khác ngôn ngữ hoặc dữ liệu | Dùng screen chung với dữ liệu/cấu hình |
| Wrapper chỉ gọi `V2Screen` | Gộp các wrapper liên quan trong cùng file hoặc đăng ký trực tiếp nếu không cần tên composable riêng |
| Component nhỏ chỉ dùng trong một màn | Đặt `private` cùng file |
| Component dùng ở nhiều màn cùng feature | Đặt trong `feature/<name>/components` |
| Component UI dùng chung giữa các feature | Đặt trong `core/ui/components`, không mang nghiệp vụ riêng của feature |
| Enum/data class nhỏ, chỉ phục vụ một screen hoặc ViewModel | Đặt gần nơi sử dụng; chưa cần file riêng |

Tách composable không bắt buộc tách file. Không gộp các màn chỉ vì file ngắn và không trừu tượng hóa hai giao diện chỉ vì chúng trông tương tự.

Trước khi chuyển destination thành state/dialog, phải xác định hành vi Back, khả năng mở trực tiếp, dữ liệu cần khôi phục và vai trò của route trong catalog.

## 4. Cấu trúc và phân công xử lý UI

```text
App NavHost
    → Feature Route: arguments, state, callback, effect
        → Screen: hiển thị state, phát sự kiện
            → Component: hiển thị từng phần giao diện
```

| Thành phần | Trách nhiệm |
| --- | --- |
| App navigation | Điều hướng giữa feature, session gate, bottom bar và truyền dependency |
| Feature navigation / Route composable | Đọc arguments, lấy state theo lifecycle, nối ViewModel và callback, kết nối thao tác Android khi cần |
| ViewModel | Tải dữ liệu, gọi repository, validation nghiệp vụ, state của màn hoặc luồng |
| Screen | Hiển thị state, phát callback có nghĩa như `onRetry`, `onSubmit`, `onOpenCourse` |
| Component | Layout và tương tác cục bộ, nhận dữ liệu tối thiểu cần thiết |

- State UI đơn giản như mở dialog, mở rộng nội dung, vị trí cuộn có thể ở composable; chỉ hoist khi nơi khác cần đọc/ghi hoặc có nghiệp vụ liên quan.
- Giữ ViewModel đúng phạm vi màn/luồng. Không tạo một ViewModel cho mỗi wrapper hoặc component.
- Bảo toàn state được chia sẻ, đặc biệt thống kê giữa Profile và Progress, course/lesson được chọn và phiên exercise.
- Phân biệt lưu qua recomposition, xoay màn hình và khôi phục sau process death; dùng cơ chế phù hợp với dữ liệu thực tế.
- Ưu tiên callback cụ thể thay cho chuỗi `perform("...")` trong UI đã tích hợp. Giữ adapter cho prototype khi cần tương thích.
- Việc tạo dependency vẫn thuộc app/DI; chuyển kết nối UI về feature không đồng nghĩa đưa implementation data hoặc toàn bộ `AppContainer` vào feature.
- Feature không import trực tiếp data/network; giữ ranh giới đang được kiểm tra bởi `ArchitectureBoundariesTest`.

### Ví dụ cấu trúc tối thiểu cho progress

```text
feature/progress/
├── navigation/
│   └── ProgressNavigation.kt
├── PersonalProgressViewModel.kt
├── ProgressScreen.kt
└── components/
    └── WeeklyChart.kt
```

`ProgressScreen.kt` có thể chứa Route composable, screen, Preview và component private. Nếu phần kết nối state phát triển thành trách nhiệm lớn, mới tách `ProgressRoute.kt`. Giữ `screens/` cho feature nhiều màn; không bắt buộc tất cả feature có cùng số tầng thư mục.

## 5. Kế hoạch theo từng feature

| Feature | Giữ riêng | Gộp hoặc điều chỉnh |
| --- | --- | --- |
| `progress` | ViewModel thống kê và UI progress dùng chung | Tuần/tháng dùng `ProgressPeriod.Week/Month`; thay boolean `monthly` tại lớp UI khi phù hợp. Bỏ wrapper tuần/tháng không có trách nhiệm riêng, giữ Preview tương ứng. Chuyển kết nối dữ liệu khỏi `AccountScreen` |
| `assessment` | Tổng quan, làm bài, kết quả; màn tuần và kết quả tuần có mục đích riêng | Nhóm wrapper câu hỏi theo luồng khi chưa có logic riêng. Uploading/incomplete, pending/complete là state. Xem xét trạng thái đã gửi yêu cầu xem lại trong màn yêu cầu. Không ép nghe/đọc/viết/nói vào một UI chung khi tương tác khác nhau |
| `auth` | Login, Register, VerifyEmail và các bước cần điều hướng độc lập | Gộp file nhỏ thuộc luồng khôi phục mật khẩu khi hợp lý. Mã xác minh sai là state của VerifyEmail. Chuyển kết nối auth khỏi `AccountScreen` |
| `profile` | Profile, chỉnh sửa thông tin, thông báo, giao diện, tùy chọn học | Cân nhắc dialog xác nhận đăng xuất/xóa dữ liệu; hoàn tất xóa là state. Đặt xử lý quyền và settings gần luồng cần chúng, bảo toàn lifecycle |
| `course` | Catalog, chi tiết khóa học và thao tác chọn khóa có mục đích riêng | Dùng UI dữ liệu thật hiện có làm nền. HSK/IELTS dùng dữ liệu/cấu hình chung khi cùng bố cục. Chuyển kết nối khỏi `LearningScreen` |
| `lesson` | Danh sách, nội dung, kết quả và tương tác đặc thù | Chưa chọn/đã chọn đáp án là state. Xác nhận rời bài gắn với phiên học. Giảm wrapper trùng với UI thật |
| `exercise` | Phiên làm bài, ViewModel và screen hiện có | Chỉ tách component câu hỏi khi có trách nhiệm tương tác rõ. Không chia ViewModel chỉ vì số dòng |
| `practice` | Các nhóm viết, nói và trò chơi có tương tác khác nhau | Tổ chức theo `writing`, `speaking`, `games` nếu giúp tìm code. Giữ screen luyện viết chung theo ngôn ngữ/chế độ. Gián đoạn ghi âm, lỗi phân tích, đã lưu thuộc state của luồng |
| `review` | Quản lý thẻ, phiên ôn và kết quả; bộ lọc có thể giữ màn riêng | Flashcard dùng ngôn ngữ và mặt trước/sau trong state. Empty và sync error thuộc phiên ôn. Kiểm tra hành vi khác biệt trước khi gộp flashcard tiếng Anh/Trung |
| `lookup` | Tra cứu, chi tiết từ, camera/OCR khi có tương tác riêng | Dùng chung kết quả tìm kiếm/lịch sử khi cùng cấu trúc. Không tìm thấy từ và lịch sử rỗng là state; đã thêm thẻ là feedback phù hợp. Giữ phần đặc thù tiếng Trung/Anh khi cần |
| `planner` | Các bước mục tiêu, thời gian, lịch đề xuất cần Back giữa các bước | Thiếu thời gian, xác nhận và kết quả tạm dừng thành state/dialog khi phù hợp. Hiện chưa tích hợp đầy đủ, chưa bổ sung ViewModel/repository chỉ để hoàn thiện cấu trúc |
| `chat` | Danh sách/lịch sử và cuộc hội thoại | Ngôn ngữ, đang trả lời, gửi lỗi thuộc state của cuộc hội thoại; giữ khả năng demo từng trạng thái |
| `hanzi` | UI học/viết chữ và tương tác canvas | Tách `HandwritingPad` khi có trách nhiệm riêng. Phản hồi đúng/sai không cần screen độc lập. Đưa đăng ký Hanzi về feature thay vì tập trung ở app |
| `home` | Home và component có trách nhiệm rõ | Dùng dữ liệu/cấu hình cho HSK/IELTS khi bố cục chung. Chuyển binding dữ liệu khỏi `LearningScreen` |
| `state` | Route demo phục vụ catalog trong giai đoạn chuyển tiếp | Đưa loading/empty/error dùng chung về component UI. Nội dung và thao tác lỗi đặc thù thuộc feature. Chỉ xóa package khi mọi chỗ dùng đã được thay thế |

Các quyết định state/dialog là hướng thiết kế cần xác nhận bằng hành vi hiện tại trong từng bước triển khai, không phải yêu cầu xóa route ngay.

## 6. Navigation và tương thích Figma

### Bước A: giữ cơ chế registry trong khi tổ chức lại UI

- Đổi `ScreenEntry` thành `ScreenDefinition` để thể hiện vai trò định nghĩa destination.
- Đổi `showTabs` thành `showBottomBar` và dùng named arguments khi khai báo.
- Đặt constant có nghĩa, ví dụ `ProgressRoutes.Weekly`, giữ giá trị `"PROGRESS-01"`.
- Mỗi destination có một điểm rõ ràng kết nối tới UI chạy thực tế; loại dần việc đăng ký một UI rồi chọn UI khác trong dispatcher cấp app.
- Giữ adapter rõ ràng cho chế độ demo/catalog và chế độ dữ liệu thật.
- Chuyển các đăng ký bổ sung trong `FigmaV2Screens.kt` về nhóm feature sở hữu khi phù hợp.

### Bước B: đơn giản hóa destination sau khi UI đã ổn định

- Chuyển các route chỉ biểu diễn trạng thái sang state của màn trong luồng app.
- Giữ ánh xạ frame Figma → UI + state cho catalog và các test thiết kế.
- Nếu tách catalog registry khỏi navigation app, cập nhật coverage test để kiểm tra toàn bộ frame ở catalog và các đích điều hướng hợp lệ của app riêng biệt; không chỉ giảm số lượng mong đợi để test xanh.
- Cân nhắc `NavGraphBuilder.<feature>Graph()` và typed routes trong đợt riêng, sau khi registry và UI đã thống nhất.
- Khi đổi route thực tế, cập nhật tất cả call site, arguments, tab mapping, auth gate, prototype actions và test liên quan.

Gộp composable/file không đồng nghĩa với gộp route. Trong các giai đoạn đầu, mọi route hiện có vẫn phải được phân giải và mở được theo chế độ tương ứng.

## 7. Layout sinh tự động và xử lý giao diện

- Giữ renderer dùng chung và code sinh tự động ổn định trong đợt đầu; không viết lại layout chỉ để giảm số file.
- Đặt `V2Bindings` chứa dữ liệu/callback đặc thù gần feature sở hữu; tránh tiếp tục tích lũy binding nghiệp vụ trong app navigation hoặc renderer.
- Khi cần tùy biến UI, dùng component/slot có trách nhiệm rõ. Chưa thêm một framework abstraction mới nếu callback/component hiện có đã đủ.
- Kiểm tra script `migrate-figma-v2-screens.mjs`, `generate-figma-v2.mjs`, manifest và catalog khi thay tên/file; tránh script migration khôi phục cấu trúc cũ hoặc ghi đè phần đã refactor.
- Không chạy lại generator nếu thiếu dữ liệu nguồn. Tài liệu thiết kế hiện ghi cache handoff đã được dọn; giữ layout đã sinh và xác định input cần thiết trước khi tái sinh.
- Xóa import thừa, wrapper không dùng và helper trùng sau khi cập nhật toàn bộ chỗ tham chiếu.

## 8. Các giai đoạn triển khai

### Giai đoạn 0 — Chốt hiện trạng và tiêu chí tương thích

- [x] Rà `git diff` để nhận diện thay đổi có sẵn, không ghi đè công việc đang làm.
- [x] Lập bảng route → UI thực tế → chế độ demo/thật → state → nơi sở hữu ViewModel.
- [x] Xác định màn nào cần Back, mở trực tiếp và khôi phục arguments.
- [x] Xác nhận baseline build/test; ghi riêng lỗi đã tồn tại.
- [x] Chốt quy ước tên và trách nhiệm Route/Screen/component.

Hoàn thành khi có danh sách thay đổi cụ thể, đối chiếu được hành vi trước/sau và ranh giới phạm vi.

### Giai đoạn 1 — Làm mẫu với progress

- [x] Thống nhất UI tuần/tháng dựa trên `PersonalProgressScreen`.
- [x] Dùng `ProgressPeriod` ở UI thay cho boolean nếu giúp giảm nhầm lẫn; adapter sang repository hiện tại khi cần.
- [x] Chuyển phần collect state, khởi tạo và load theo kỳ về nơi kết nối progress phù hợp.
- [x] Bảo toàn nguồn thống kê dùng chung với Profile, timezone và cơ chế hủy request khi đổi user/kỳ.
- [x] Gộp hoặc bỏ hai wrapper tuần/tháng; giữ Preview cho cả hai chế độ và route demo tương thích.
- [x] Kiểm tra chuyển tuần/tháng không làm back stack tăng ngoài ý muốn; giữ dữ liệu khi quay lại.

Hoàn thành khi navigation dẫn rõ tới UI thực tế, thống kê và Profile vẫn hoạt động, không có hai bộ xử lý progress song song ở cấp app.

### Giai đoạn 2 — Chuyển kết nối các feature đã có dữ liệu thật

- [x] Chuyển auth về feature auth, giữ login/logout và điều hướng theo session.
- [x] Chuyển profile về feature profile, giữ quyền thông báo, settings và liên kết tài khoản.
- [x] Chuyển home/course/lesson/exercise về nơi kết nối phù hợp với feature/luồng.
- [x] Giữ nguyên truyền `courseId`, `lessonId`, `unitId` và phạm vi ViewModel cần chia sẻ.
- [x] Thu gọn rồi loại bỏ `AccountScreen`/`LearningScreen` khi các nhánh đã được thay thế hết.
- [x] App shell giữ navigation, session gate, bottom bar và việc cung cấp dependency.

Hoàn thành khi thêm hoặc sửa một màn trong feature không cần thêm nhánh chọn UI vào dispatcher cấp app.

### Giai đoạn 3 — Gộp wrapper và các biến thể UI

- [x] Làm từng nhóm: assessment → review → lookup → chat → planner → practice → hanzi/state.
- [x] Gộp file wrapper có liên quan, giữ composable có tên khi chúng giúp diễn đạt chức năng.
- [x] Dùng state/configuration cho các biến thể cùng màn, bảo toàn callback riêng của từng biến thể.
- [x] Chỉ chuyển thành dialog/snackbar sau khi kiểm tra yêu cầu điều hướng và cách phục hồi state.
- [x] Giữ Preview và đường mở catalog cho mọi frame thiết kế.
- [x] Giữ các phần chưa tích hợp ở trạng thái demo rõ ràng, không thêm kết nối API ngoài phạm vi.

Hoàn thành theo từng feature khi không còn wrapper/file dư thừa và các thao tác của từng biến thể vẫn đúng.

### Giai đoạn 4 — Hoàn thiện navigation và công cụ hỗ trợ

- [x] Hoàn tất tên `ScreenDefinition`, `showBottomBar` và route constants.
- [x] Phân biệt destination app với trạng thái catalog khi có đủ lợi ích để tách.
- [x] Cập nhật mapping, generator/migration liên quan, manifest và tài liệu cấu trúc.
- [x] Dọn code chết, import thừa và đường dẫn cũ.
- [x] Đánh giá chuyển sang feature graph/typed routes như một thay đổi riêng; chưa coi đây là điều kiện bắt buộc của việc gộp UI.

Hoàn thành khi cấu trúc mới được phản ánh trong code, test, catalog và công cụ hỗ trợ, không còn hai quy ước cạnh tranh.

## 9. Kiểm tra sau mỗi giai đoạn

Ưu tiên dùng các test đã có, bổ sung test hành vi khi việc di chuyển state/navigation tạo rủi ro thực tế. Không thêm test chỉ kiểm tra tên file hoặc lặp lại implementation.

| Thay đổi | Kiểm tra phù hợp |
| --- | --- |
| Di chuyển package/file, đổi tên symbol | Compile debug, unit test liên quan và `ArchitectureBoundariesTest` |
| Progress và chia sẻ thống kê | `PersonalProgressViewModelTest`, UI liên quan đến Profile/Progress; retry, đổi kỳ, timezone, đổi user |
| Auth/profile | `AuthViewModelTest`, `AccountUiTest` và kiểm tra Back, login/logout, quyền/settings |
| Course/lesson/exercise | `LearningViewModelsTest`, `ExerciseViewModelTest`, test UI hiện có; arguments và phục hồi phiên |
| Registry, route hoặc wrapper demo | `StudyNavigationTest`, `FigmaV2CoverageTest`, `MergedScreenNavigationTest`, `ComposeScreenSmokeTest` |
| Tương tác writing/review | `WritingSessionTest`, `WritingPracticeUiTest`, `V2InteractionTest`, `V2ReviewUiTest` |
| Layout/component có thay đổi hiển thị | Kiểm tra ảnh hoặc Preview đại diện, cỡ chữ lớn, bàn phím, insets, footer và bottom bar |

Chỉ chạy instrumentation khi có emulator/device phù hợp; ghi rõ phần chưa chạy và lý do. Chạy lại kiểm tra rộng khi thay đổi ảnh hưởng navigation hoặc component chung; không lặp toàn bộ suite sau từng lần đổi tên nhỏ.

## 10. Tiêu chí nghiệm thu

- [x] Mỗi feature có nơi rõ ràng sở hữu UI, state và callback.
- [x] Không còn đăng ký UI A nhưng âm thầm thay bằng UI B trong dispatcher cấp app.
- [x] State nghiệp vụ không bị nhân đôi khi chia sẻ giữa các màn hoặc feature.
- [x] Các component nhỏ cùng trách nhiệm nằm gần nhau; màn độc lập vẫn dễ tìm và sửa.
- [x] Route/arguments, Back và bottom bar giữ đúng hành vi đã chốt.
- [x] Toàn bộ frame Figma còn xem được trong catalog, kể cả khi nhiều frame dùng chung một screen.
- [x] Test liên quan được thực thi và kết quả được ghi nhận; hạn chế môi trường được nêu rõ.
- [x] Script và tài liệu không còn trỏ vào cấu trúc đã bỏ.
- [x] Không thay đổi API/nghiệp vụ hoặc ghi đè công việc có sẵn ngoài phạm vi.

## 11. Tài liệu tham khảo

- [Android: State hoisting](https://developer.android.com/develop/ui/compose/state-hoisting) — đặt state ở phạm vi phù hợp, không đưa mọi UI state vào ViewModel.
- [Android: UI layer](https://developer.android.com/topic/architecture/ui-layer) — UI hiển thị state và gửi sự kiện về nơi quản lý state.
- [Android: Type-safe navigation](https://developer.android.com/guide/navigation/design/type-safety) — phương án navigation có thể áp dụng trong đợt tiếp theo.
- Tài liệu nội bộ: `docs/design/v2-update.md`, `docs/design/v2-manifest.json`.

Ưu tiên triển khai: Giai đoạn 0 → progress làm mẫu → các feature có dữ liệu thật → wrapper/trạng thái demo → hoàn thiện navigation và tooling.

## 12. Ghi nhận triển khai

- Kotlin trong feature: 136 → 95 file, đã tính các Route/navigation mới.
- Giữ nguyên 163 route và 160 layout được kiểm tra bởi coverage test.
- Đã bỏ AccountScreen, LearningScreen và FigmaV2Screens; đăng ký/binding UI thuộc feature.
- Tuần/tháng dùng UI chung; lật thẻ và hoàn tất xóa dữ liệu dùng state trong luồng app. Các route frame tương ứng vẫn mở trực tiếp ở catalog.
- Giữ trang xác nhận có nội dung riêng và các prototype chưa tích hợp; không ép đổi thành dialog hay thêm API ngoài phạm vi.
- Các file state minh họa được gộp cho catalog; UI thật dùng OperationStatus/RequestStatus và state của feature.
- Đã đánh giá feature graph/typed routes và để sang đợt riêng như phạm vi tùy chọn của kế hoạch.
- Không chạy lại generator vì thiếu handoff nguồn. Lệnh migration cũ trở thành audit chỉ đọc để không ghi đè UI đã refactor.
- Baseline build/unit test đã qua. Bản cuối: 63 unit test và 27 UI test đều thành công; APK debug và APK instrumentation build thành công.
- Đã chạy audit 163 route, 91 ánh xạ file, dependency boundaries và asset Figma; không có lỗi.
- Đã kiểm tra ảnh progress tuần/tháng, chi tiết khóa học và nội dung bài học. Catalog smoke test kiểm tra cả 163 route ở 320dp, cỡ chữ 1.0/1.3 và theme sáng/tối.
- Báo cáo test: `app/build/reports/tests/testDebugUnitTest/index.html` và `app/build/reports/androidTests/connected/debug/index.html`.
- State restoration được kiểm tra ở mức SavedInstanceState; chưa kiểm tra Android hủy toàn bộ process hoặc mọi orientation.
