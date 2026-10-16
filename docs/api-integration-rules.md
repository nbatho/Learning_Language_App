# Quy tắc tích hợp API — từ contract backend đến màn hình

Tài liệu này mô tả thứ tự làm việc **theo từng folder** khi nối một API mới của `Learning_Language_Backend` vào app. Ví dụ xuyên suốt là tính năng **course** (`GET /api/v2/courses/:courseId`). Auth và Cá nhân đã làm theo quy tắc này, xem [auth-profile.md](auth-profile.md).

## Luồng phụ thuộc

```text
feature/<x>  ──►  domain/repository  ◄──  data/<x>  ──►  core/network  ──►  Backend
 (UI, ViewModel)    (interface)            (triển khai)     (Retrofit, lỗi)
        ▲                                        │
        └──────────── app/di/AppContainer ───────┘ (nối lớp triển khai vào interface)
```

- `feature` chỉ biết **interface** trong `domain`, không bao giờ gọi `*Api`, Retrofit hay `SessionManager.authorized`.
- `domain` là Kotlin thuần, không import Android, Retrofit, Gson, Room hoặc `R`.
- `data` là nơi duy nhất gọi `*Api` và chuyển dữ liệu thô thành model domain.
- `core/network` chỉ chứa hạ tầng HTTP dùng chung, cộng `AuthApi`/`UserApi` vì `SessionManager` cần chúng.

## Thứ tự làm việc

| Bước | Folder | Tạo/sửa |
|---|---|---|
| 1 | Backend `src/modules/<x>/<x>.contract.js` | Đọc contract, chưa viết code |
| 2 | `domain/model/` | Model nghiệp vụ |
| 3 | `data/<x>/remote/dto/` | DTO, chỉ khi JSON khác model |
| 4 | `data/<x>/remote/` | `<X>Api.kt`: Retrofit interface và request |
| 5 | `data/<x>/mapper/` | `toDomain()`, chỉ khi có DTO |
| 6 | `domain/repository/` | `<X>Repository`: interface app cần |
| 7 | `data/<x>/` | `Default<X>Repository.kt`: gọi API, xử lý lỗi |
| 8 | `app/di/` | Đăng ký repository trong `AppContainer` |
| 9 | `feature/<x>/` | `<X>UiState`, `<X>ViewModel` |
| 10 | `feature/<x>/screens/`, `app/navigation/` | Truyền state/callback vào màn |
| 11 | `test/`, `androidTest/` | Test hành vi thật |

---

## Bước 1 — Đọc contract backend

Mỗi module backend được mount tại `/api/v2/<tên module>` (`src/routes/index.js`). Trong `<x>.contract.js`, mỗi route cho biết:

| Trong contract | Dùng cho |
|---|---|
| `get('/:courseId', 'getCourse', ...)` | Method, đường dẫn và **tên hàm** Kotlin (`getCourse`) |
| `public: true` | Không cần Bearer token |
| `body: object({...})` / `query: object({...})` | Request class / `@Query` |
| `data: ref('Course')` | Kiểu trả về, tra trong `schemas` |
| `optional(...)`, `nullable(...)` | Trường Kotlin phải là `?` |
| `roles: [...]` | Endpoint cần quyền, thường không dùng cho app học viên |

Lỗi: backend chỉ có **một `error.code` cho mỗi HTTP status** (`src/shared/errors/app-error.js`): 400 `BAD_REQUEST`, 401 `UNAUTHORIZED`, 403 `FORBIDDEN`, 404 `NOT_FOUND`, 409 `CONFLICT`, 422 `VALIDATION_ERROR`, 429, 503... Hãy ghi lại ý nghĩa của từng status **cho endpoint này** (tìm `unauthorized(`, `notFound(`... trong `<x>.service.js`) để dùng ở bước 7.

## Bước 2 — `domain/model/`: model

```kotlin
data class Course(
    val id: String,
    val languageCode: String,
    val title: String,
    val level: String,
    val status: String,
)
```

- Chỉ chứa dữ liệu app cần. Bỏ các trường UI không dùng tới (ví dụ `createdAt`).
- Trường `nullable`/`optional` trong contract **phải** là kiểu `?`. Gson bỏ qua null-safety của Kotlin: nó vẫn gán `null` vào trường `String`, rồi app crash ở một chỗ khác khó tìm (đã từng gặp với `User.email`).
- Không đặt giá trị mặc định với hy vọng Gson dùng nó. Gson chỉ dùng mặc định khi **mọi** tham số đều có mặc định.

## Bước 3 — `data/<x>/remote/dto/`: DTO (khi cần)

Dùng thẳng model domain làm kiểu response khi JSON **khớp** model (auth/profile đang làm vậy với `User`, `AuthSession`). Chỉ tạo DTO khi:

- tên trường JSON khác tên muốn dùng trong app,
- JSON lồng nhiều tầng hoặc có trường thừa,
- cần đổi kiểu (chuỗi ngày → `Instant`, mã → enum).

```kotlin
data class CourseDto(val id: String, val languageCode: String, val title: String, val level: String, val status: String)
```

## Bước 4 — `data/<x>/remote/<X>Api.kt`: khai báo endpoint

```kotlin
/** Backend `/courses`; function names follow the backend handlers in `courses.contract.js`. */
interface CourseApi {
    @GET("courses/{courseId}")
    suspend fun getCourse(@Header("Authorization") bearer: String, @Path("courseId") courseId: String): ApiResponse<CourseDto>

    @GET("courses")
    suspend fun listCourses(
        @Header("Authorization") bearer: String,
        @Query("languageCode") languageCode: String? = null,
        @Query("cursor") cursor: String? = null,
    ): ApiResponse<Page<CourseDto>>
}
```

Quy tắc:

- **Mỗi endpoint một hàm**, tên trùng tên handler trong contract.
- Đường dẫn **không** bắt đầu bằng `/`, vì base URL đã có `/api/v2/`.
- Kiểu trả về luôn là `ApiResponse<T>`, tức envelope `{ data, requestId }`.
- Endpoint không có `public: true` thì nhận `@Header("Authorization") bearer: String`. Token do `SessionManager.authorized` truyền vào, không tự đọc token.
- Body là data class `*Request` đặt cùng file, **không dùng `Map<String, String>`**. PATCH dùng trường `?` mặc định `null`, vì Gson bỏ qua null nên chỉ gửi trường đã đặt (xem `UpdateProfileRequest`).
- `@Query` nhận `null` thì Retrofit bỏ tham số đó khỏi URL.
- Response phân trang của backend có dạng `{ items, nextCursor }`. Lần đầu cần thì thêm `data class Page<T>(val items: List<T>, val nextCursor: String?)` vào `core/network/ApiResponse.kt` để các tính năng dùng chung.

## Bước 5 — `data/<x>/mapper/`: chuyển DTO thành model (khi có DTO)

```kotlin
fun CourseDto.toDomain() = Course(id, languageCode, title, level, status)
```

Mapper là hàm thuần, không gọi API. Kiểm tra/đổi kiểu dữ liệu đặt ở đây.

## Bước 6 — `domain/repository/<X>Repository.kt`: app cần gì

```kotlin
interface CourseRepository {
    suspend fun getCourse(id: String): Course
    suspend fun listCourses(languageCode: String? = null): List<Course>
}
```

- Tham số và kiểu trả về là kiểu Kotlin thường hoặc model domain, **không** dùng DTO, `ApiResponse`, `Page` hay kiểu Retrofit.
- Hàm chỉ thực hiện hành động, không trả kết quả, thì trả `Unit`, như `AuthRepository.requestOtp`.

## Bước 7 — `data/<x>/Default<X>Repository.kt`: gọi API

```kotlin
class DefaultCourseRepository(private val api: CourseApi, private val session: SessionManager) : CourseRepository {
    override suspend fun getCourse(id: String) = apiCall(404 to "Không tìm thấy khóa học.") {
        session.authorized { api.getCourse(it, id).requireData() }
    }.toDomain()

    override suspend fun listCourses(languageCode: String?) = apiCall {
        session.authorized { api.listCourses(it, languageCode).requireData() }
    }.items.map { it.toDomain() }
}
```

Quy tắc:

- **Luôn bọc bằng `apiCall { }`.** Nó đổi `HttpException` thành `ApiError` với thông báo tiếng Việt. Truyền `status to "thông báo"` cho những status có nghĩa riêng ở endpoint này. Status còn lại dùng thông báo chung trong `core/network/ApiError.kt`.
- **Luôn dùng `requireData()`**, không dùng `.data`. Response thiếu `data` sẽ báo lỗi rõ ngay tại đây.
- Endpoint cần đăng nhập: gọi qua `session.authorized { bearer -> }`. Hàm này tự làm mới token và thử lại khi gặp 401. Endpoint `public: true`: gọi thẳng `api`.
- **Không phân nhánh theo `error.code` của backend.** Phân nhánh theo `error.status`. Nếu ViewModel cần một nhánh riêng, repository ném `ApiError` với mã riêng của app (xem `ApiAuthRepository.login` với `EMAIL_NOT_VERIFIED`).
- Chuỗi đầu vào được `trim()` ở đây, giống `ApiAuthRepository`.
- Dữ liệu phiên/người dùng thay đổi thì cập nhật qua `SessionManager` (`accept`, `updateUser`, `clear`), không lưu token ở chỗ khác.
- Cần cache offline (Room) thì thêm `data/<x>/local/` (DAO, Entity) và kết hợp trong chính repository này. UI vẫn chỉ nhận model domain.

## Bước 8 — `app/di/`: đăng ký repository

`AppContainer.kt`:
```kotlin
interface AppContainer {
    ...
    val course: CourseRepository
}
```

`DefaultAppContainer.kt` dùng lại Retrofit instance sẵn có, **không** tạo `OkHttpClient`/`Retrofit` mới:
```kotlin
override val course = DefaultCourseRepository(retrofit.create(CourseApi::class.java), session)
```

Thêm `val` vào `AppContainer` thì phải cập nhật mọi lớp giả lập nó, hiện có `TestContainer` trong `androidTest/.../AccountUiTest.kt`.

## Bước 9 — `feature/<x>/`: UiState và ViewModel

```kotlin
data class CourseUiState(val loading: Boolean = false, val course: Course? = null, val error: String? = null)

class CourseViewModel(private val repository: CourseRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(CourseUiState())
    val state = mutableState.asStateFlow()

    fun load(id: String) {
        if (state.value.loading) return
        mutableState.value = state.value.copy(loading = true, error = null)
        viewModelScope.launch {
            try { mutableState.value = state.value.copy(course = repository.getCourse(id)) }
            catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(error = errorMessage(error))
            } finally { mutableState.value = state.value.copy(loading = false) }
        }
    }
}
```

- ViewModel nhận **interface** repository qua constructor (`AuthViewModel(private val repository: AuthRepository)`).
- Lỗi hiển thị dùng `errorMessage(error)`. Hàm này xử lý `ApiError`, mất mạng và lỗi khác.
- Luôn ném lại `CancellationException`.
- Chặn gửi trùng bằng cờ `busy`/`loading`. Chỉ chuyển sang màn thành công khi đã có kết quả thật.
- Kiểm tra form (email, độ dài...) trong ViewModel trước khi gọi repository, theo giới hạn của contract (`str(100)`, `minLength: 8`...).

## Bước 10 — Nối ViewModel vào màn hình

- Tạo ViewModel trong `app/navigation/` bằng factory, giống `AccountApp.kt`:
  ```kotlin
  val course: CourseViewModel = viewModel(factory = viewModelFactory { initializer { CourseViewModel(container.course) } })
  ```
- Composable trong `feature/<x>/screens/` nhận **state và callback có kiểu** làm tham số, không nhận `AppContainer` hay repository. Giữ giá trị mặc định là dữ liệu mẫu để `@Preview` và `UiCatalogActivity` vẫn chạy mà không cần API.
- Route vẫn đăng ký trong `feature/<x>/navigation/<X>Screens.kt` (`ScreenEntry`). Màn nào cần ViewModel thì chuyển cách dựng sang `app/navigation/`, như `AccountScreen.kt` làm cho auth/profile.
- Chuỗi hiển thị trên màn đặt trong `res/values/strings_<x>.xml`. Thông báo lỗi API nằm trong repository/`ApiError.kt` như hiện tại.

## Bước 11 — Test

- **Unit test (`app/src/test/`)**: dùng `MockWebServer` và `createRetrofit(server.url("/api/v2/").toString())` để chạy đúng cấu hình thật. Tối thiểu cần test: response thành công, mỗi status có thông báo riêng, và response thiếu `data`. Mẫu: `SessionManagerTest.kt`.
- **UI test (`app/src/androidTest/`)**: viết lớp giả implement `<X>Api` (hoặc repository), trả `ApiResponse(data, "ui-test")`. Mẫu: `FakeApi` trong `AccountUiTest.kt`.
- Chạy:
  ```powershell
  .\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
  .\gradlew.bat :app:connectedDebugAndroidTest
  ```

---

## Không được làm

- Gọi `*Api`, Retrofit, `SessionManager.authorized` hoặc `AppContainer` từ Composable.
- Trả DTO, `ApiResponse`, Entity/DAO lên ViewModel/UI.
- Dùng `Map<String, String>` làm body.
- Dùng `.data` thay cho `requireData()`, hoặc gọi API mà không bọc `apiCall`.
- So sánh `error.code` với tên lỗi tự đặt mà backend không gửi.
- Tạo `OkHttpClient`/`Retrofit` riêng cho từng tính năng (trừ khi base URL khác hẳn).
- Log body/token, hoặc lưu access token ra ổ đĩa.
- Gọi `TODO()` trên luồng người dùng. Dùng comment `// TO-DO: ...`.

## Checklist trước khi tạo PR

- [ ] Tên hàm, path, body, kiểu `?` khớp `<x>.contract.js`.
- [ ] Repository bọc `apiCall`, dùng `requireData()`, có thông báo cho các status riêng.
- [ ] Endpoint cần đăng nhập đi qua `session.authorized`.
- [ ] Đã đăng ký trong `AppContainer` và cập nhật `TestContainer`.
- [ ] ViewModel ném lại `CancellationException`, chặn gửi trùng.
- [ ] Màn hình vẫn có `@Preview` với dữ liệu mẫu.
- [ ] Đã thêm unit test, và `testDebugUnitTest`, `lintDebug` đều đạt.
- [ ] Đã cập nhật `data/<x>/README.md`.
