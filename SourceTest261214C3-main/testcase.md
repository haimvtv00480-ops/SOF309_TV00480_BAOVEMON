# Danh sách Test Case — Cinema Ticket Mini (SOF309)

## 1. Bảng tổng hợp

### 1.1. Theo bộ công cụ kiểm thử
| Bộ kiểm thử | Số lượng yêu cầu | Số lượng thực hiện | Kết quả chạy thực tế | Ghi chú |
| :--- | :---: | :---: | :--- | :--- |
| JUnit 5 (`com.demo.junit`) | ≥ 12 | **12** (33 lượt thực thi với `@ParameterizedTest`) | 32 Pass, 1 Fail | Fail đúng tại `TC_JU_12` (bắt Bug #1 `MEMBER10` không giới hạn trần 80.000 VNĐ) |
| TestNG (`com.demo.testng`) | ≥ 8 (≥ 3 `smoke`) | **10** (4 `smoke`, 10 `regression`) | `smoke`: **4/4 Pass**; Full: 9 Pass, 1 Fail | Fail đúng tại `TC_NG_02` (bắt Bug #2 `LoginServlet.doGet` không redirect khi đã login) |
| Selenium POM (`com.demo.selenium`) | ≥ 8 | **8** (2 Register, 2 Login/Logout, 4 Show CRUD/Search) | Blocked (Env) trên Windows 11 cục bộ | AppServer khởi động OK; bị chặn bởi chính sách Windows Application Control (`CreateProcess error=4551` trên `chromedriver.exe`) & không tải được `msedgedriver`. `TC_SE_08` được thiết kế để bắt Bug #3 trên Ubuntu CI |
| **Tổng cộng** | **≥ 28** | **30** | | Bám sát 100% `BUSINESS_RULES.md` |

### 1.2. Theo nhóm chức năng / nghiệp vụ
| Nhóm phân loại | Số lượng TC | Danh sách ID |
| :--- | :---: | :--- |
| Đăng nhập / Đăng xuất | **8** (≥ 4) | `TC_JU_01`, `TC_JU_02`, `TC_NG_01`, `TC_NG_02`, `TC_NG_03`, `TC_NG_06`, `TC_SE_03`, `TC_SE_04` |
| CRUD + Tìm kiếm Suất chiếu | **12** (≥ 12) | `TC_JU_05`, `TC_JU_06`, `TC_JU_07`, `TC_JU_08`, `TC_NG_07`, `TC_NG_08`, `TC_NG_09`, `TC_NG_10`, `TC_SE_05`, `TC_SE_06`, `TC_SE_07`, `TC_SE_08` |
| Nghiệp vụ / Biên (Đăng ký, Mật khẩu, Tính giá vé) | **10** | `TC_JU_03`, `TC_JU_04`, `TC_JU_09`, `TC_JU_10`, `TC_JU_11`, `TC_JU_12`, `TC_NG_04`, `TC_NG_05`, `TC_SE_01`, `TC_SE_02` |
| **Tổng cộng** | **30** | |

---

## 2. JUnit 5 Test Cases (`AuthService`, `ShowService`, `TicketPricingService`)
| ID | Nhóm / Phân loại | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | Đăng nhập / Đăng xuất | Đăng nhập thành công với trim và không phân biệt hoa/thường (`BR-AUTH-01`) | `username="  ADMIN  "`, `password="Admin123"` và `username="staff"`, `password="Staff123"` | Trả về `User` tương ứng với `role="ADMIN"` / `"USER"`, `active=true` | Trả về đúng đối tượng `User` và `role` kỳ vọng | Pass |
| TC_JU_02 | Đăng nhập / Đăng xuất | Đăng nhập thất bại và tài khoản bị khóa (`BR-AUTH-02`) | `null`, rỗng, sai mật khẩu (`"admin123"`), không tồn tại; và `"locked"` / `"Locked123"` (`active=false`) | Các trường hợp sai/rỗng trả `null`; tài khoản khóa ném `IllegalStateException("Tài khoản đã bị khóa")` | Trả `null` và ném đúng `IllegalStateException` | Pass |
| TC_JU_03 | Nghiệp vụ / Biên | Kiểm tra chính sách mật khẩu và biên độ dài 6–32 (`BR-AUTH-03`) | `@ParameterizedTest` (11 mẫu): `"Abc123"`, 32 ký tự, `"Pass@123"`, `null`, `""`, 5 ký tự, 33 ký tự, chứa space/tab, chỉ chữ, chỉ số | Hợp lệ trả `true`, vi phạm trả `false` | Khớp 11/11 mẫu kiểm thử | Pass |
| TC_JU_04 | Nghiệp vụ / Biên | Đăng ký tài khoản động hợp lệ và kiểm tra ràng buộc đầu vào (`BR-AUTH-03`, `BR-AUTH-04`) | `user_<ts>` (kèm khoảng trắng đầu/cuối), email động; cùng các case lỗi username/email trùng, sai regex, mật khẩu yếu, `confirmPassword` lệch | Tạo `User` mới `role="USER"`, `active=true`, `id > 3`; các case sai ném `IllegalArgumentException` | Tạo thành công và ném đúng ngoại lệ ở mọi case lỗi | Pass |
| TC_JU_05 | CRUD + Tìm kiếm | Tạo suất chiếu hợp lệ, chuẩn hóa mã và giá trị biên min/max (`BR-SHOW-02`–`06`) | `"  mv-901  "`, `"A-1"` (`price=1, seats=0`), mã 15 ký tự (`title` 100, `price=5_000_000, seats=500, genre` 50) | Chuẩn hóa mã in hoa, trim chuỗi và lưu thành công vào `DataStore` | Tạo và truy vấn lại bằng `findById` thành công | Pass |
| TC_JU_06 | CRUD + Tìm kiếm | Tạo suất chiếu vi phạm ràng buộc và ngoài biên (`BR-SHOW-02`–`06`) | 18 biến thể lỗi: `code` null/rỗng/2/16 ký tự/`_`/trùng `"mv-001"`; `title` 1/101 ký tự; `price` 0/-1000/5.000.001; `seats` -1/501; `genre` rỗng/51 ký tự | Tất cả nhánh vi phạm đều ném `IllegalArgumentException` | Ném đúng `IllegalArgumentException` trên cả 18 nhánh | Pass |
| TC_JU_07 | CRUD + Tìm kiếm | Cập nhật và xóa suất chiếu theo ID (`BR-SHOW-02`, `BR-SHOW-07`) | Update `id=1` giữ mã `"mv-001"`; đổi mã trùng `"MV-002"`; update `id=999`; delete `id=5` và xóa lại `id=5` | Update giữ mã thành công; trùng mã hoặc `id` không tồn tại ném `IllegalArgumentException`; xóa xong `findById(5)==null` | Thực thi đúng mọi trường hợp | Pass |
| TC_JU_08 | CRUD + Tìm kiếm | Tìm kiếm suất chiếu theo từ khóa (`BR-SHOW-08`) | `keyword = null`, `"   "`, `"mv-002"`, `"DUNE"`, `"sci-fi"`, `"khongtontai"` | Null/rỗng trả 5 bản ghi; khớp không phân biệt hoa/thường theo `code`/`title`/`genre` | Kết quả tìm kiếm chính xác trên cả 6 truy vấn | Pass |
| TC_JU_09 | Nghiệp vụ / Biên | Tính giá vé với đầu vào hoặc mã khuyến mãi không hợp lệ (`BR-PRICE-01`, `BR-PRICE-03`) | `@ParameterizedTest`: `ticketPrice <= 0` (`0`, `-50000`), `quantity < 1` (`0`, `-1`), `promoCode="INVALID50"` | Ném `IllegalArgumentException` | Ném đúng `IllegalArgumentException` cho cả 5 bộ dữ liệu | Pass |
| TC_JU_10 | Nghiệp vụ / Biên | Giảm giá theo bậc số lượng vé tại biên và làm tròn (`BR-PRICE-02`, `BR-PRICE-04`) | `@ParameterizedTest` (8 bộ): `qty=1,3` (0%), `4,7` (10%), `8,10` (15%), promo `null`/`""`/`"   "`, giá lẻ `33333.33` & `99999.6` | Tính đúng % giảm theo bậc và làm tròn `Math.round` | Khớp 8/8 bộ dữ liệu | Pass |
| TC_JU_11 | Nghiệp vụ / Biên | Áp dụng mã `POPCORN20` dưới ngưỡng, tại ngưỡng 400k và chạm trần 150k (`BR-PRICE-03`) | `(100k, 4, "POPCORN20") -> afterBulk=360k`; `(200k, 2, "  popcorn20  ") -> 400k`; `(125k, 8, "POPCORN20") -> afterBulk=850k` | Dưới 400k không giảm (`360000.0`); tại 400k giảm 20% (`320000.0`); chạm trần 150k (`700000.0`) | Trả về đúng `360000.0`, `320000.0`, `700000.0` | Pass |
| TC_JU_12 | Nghiệp vụ / Biên | Áp dụng mã `MEMBER10` dưới ngưỡng, tại ngưỡng 200k và chạm trần 80k (`BR-PRICE-03`) | `(50k, 3, "MEMBER10")`; `(100k, 2, " member10 ")`; `(200k, 8, "MEMBER10")` (`afterBulk=1_360_000`, 10% = 136k > 80k) | Dưới 200k -> `150000.0`; tại 200k -> `180000.0`; vượt trần 80k -> `1280000.0` | Nhánh trần 80k trả về **`1224000.0`** do `TicketPricingService.java:41` bỏ sót `Math.min(..., PROMO_MEMBER_CAP)` | **Fail (Bug #1)** |

---

## 3. TestNG + Mockito Test Cases (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ShowServlet`)
| ID | Nhóm / Phân loại | Group | Tên Test Case | Điều kiện / Mock | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_NG_01 | Đăng nhập / Đăng xuất | `smoke`, `regression` | `LoginServlet.doGet` khi chưa đăng nhập | `request.getSession(false) == null` | Forward `/WEB-INF/views/login.jsp`, không `sendRedirect` | Forward đúng `login.jsp`, không redirect | Pass |
| TC_NG_02 | Đăng nhập / Đăng xuất | `regression` | `LoginServlet.doGet` khi đã đăng nhập phải chuyển hướng (`BR-AUTH-01`) | `session` chứa `currentUser` (`admin`) | Gọi `response.sendRedirect("/shows")` và không forward `login.jsp` | `sendRedirect("/shows")` không được gọi; servlet luôn forward `login.jsp` | **Fail (Bug #2)** |
| TC_NG_03 | Đăng nhập / Đăng xuất | `smoke`, `regression` | `LoginServlet.doPost` thành công, sai mật khẩu và tài khoản bị khóa | Mock `authService.login(...)` trả `User`, `null`, và ném `IllegalStateException` | Thành công: lưu `currentUser` & redirect `/shows`; lỗi: gán `error` & forward `login.jsp` | Cả 3 nhánh hoạt động đúng kỳ vọng | Pass |
| TC_NG_04 | Nghiệp vụ / Biên | `regression` | `RegisterServlet.doGet` và `doPost` đăng ký thành công (`BR-AUTH-04`) | Mock `authService.register(...)` trả `User` mới | `doGet` forward `register.jsp`; `doPost` gán `success` & forward `login.jsp` | Thực thi đúng cả `doGet` và `doPost` | Pass |
| TC_NG_05 | Nghiệp vụ / Biên | `regression` | `RegisterServlet.doPost` lỗi validation (`BR-AUTH-03`) | Mock `authService.register(...)` ném `IllegalArgumentException` | Gán `error`, giữ lại `username`/`email`, forward `register.jsp` | Gán đủ thuộc tính và forward đúng `register.jsp` | Pass |
| TC_NG_06 | Đăng nhập / Đăng xuất | `smoke`, `regression` | `LogoutServlet.doGet` và `doPost` hủy phiên (`BR-AUTH-05`) | `doGet` có `session`; `doPost` với `session == null` | Gọi `session.invalidate()` nếu có session và redirect `/login` | Hủy session và redirect `/login` ở cả 2 phương thức | Pass |
| TC_NG_07 | CRUD + Tìm kiếm | `smoke`, `regression` | `ShowServlet.doGet` & `doPost` khi chưa đăng nhập (`BR-SHOW-01`) | `request.getSession(false) == null` | Redirect `/login` và `verifyNoInteractions(showService)` | Cả `GET` và `POST` đều chặn và redirect `/login` | Pass |
| TC_NG_08 | CRUD + Tìm kiếm | `regression` | `ShowServlet.doGet` liệt kê và tìm kiếm theo `keyword` (`BR-SHOW-08`) | `session` có `currentUser`; `keyword=null` và `keyword="Sci-Fi"` | Gọi `findAll()` / `search("Sci-Fi")`, gán `shows`/`keyword`, forward `shows.jsp` | Gọi đúng phương thức service và forward `shows.jsp` | Pass |
| TC_NG_09 | CRUD + Tìm kiếm | `regression` | `ShowServlet.doPost` thêm mới, cập nhật và lỗi định dạng số | `id=""` (`create`), `id="1"` (`update`), `ticketPrice="abc"` | Gọi đúng `create`/`update` + gán `success`; lỗi số gán `error` | Thực thi đúng cả 3 nhánh trên `shows.jsp` | Pass |
| TC_NG_10 | CRUD + Tìm kiếm | `regression` | `ShowServlet.doPost` xóa suất chiếu và lỗi ID không tồn tại (`BR-SHOW-07`) | `action="delete", id="1"` và `id="999"` ném `IllegalArgumentException` | Thành công gán `success`; lỗi gán `error`, forward `shows.jsp` | Gọi đúng `delete` và xử lý ngoại lệ chính xác | Pass |

---

## 4. Selenium WebDriver POM Test Cases (`login.jsp`, `register.jsp`, `shows.jsp`)
| ID | Nhóm / Phân loại | Tên Test Case | Điều kiện / Các bước thực hiện | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | Nghiệp vụ / Biên | Đăng ký tài khoản động thành công và đăng nhập lại | Mở `/register` -> nhập `u<timestamp>`, email, `Pass123`, `Pass123` -> bấm `#btn-register` -> đăng nhập lại | Chuyển về `login.jsp` hiện `#success-msg`; đăng nhập xong vào `/shows` hiện `#welcome-user` | Biên dịch & khởi động `AppServer` OK; môi trường Windows cục bộ chặn chạy `chromedriver.exe` (`CreateProcess error=4551`) và không tải được `msedgedriver` | Blocked (Env) |
| TC_SE_02 | Nghiệp vụ / Biên | Đăng ký thất bại khi xác nhận mật khẩu không khớp | Mở `/register` -> nhập `u<timestamp>`, email, `Pass123`, `WrongPass1` -> bấm `#btn-register` | Ở lại `/register`, hiện `#error-msg`, giữ nguyên `#username` và `#email` | Chưa chạy được trình duyệt trên máy cục bộ do chính sách Application Control (`error=4551`) | Blocked (Env) |
| TC_SE_03 | Đăng nhập / Đăng xuất | Đăng nhập thành công và đăng xuất | Mở `/login` -> nhập `admin` / `Admin123` -> bấm `#btn-login` -> bấm `#btn-logout` | Vào `/shows` hiện `#welcome-user` chứa `admin`; sau logout quay về `/login` | Chưa chạy được trình duyệt trên máy cục bộ do chính sách Application Control (`error=4551`) | Blocked (Env) |
| TC_SE_04 | Đăng nhập / Đăng xuất | Đăng nhập thất bại sai mật khẩu và tài khoản bị khóa | Mở `/login` -> nhập `admin`/`WrongPass1` -> kiểm tra lỗi -> nhập `locked`/`Locked123` | Ở lại `/login`, hiện `#error-msg` chứa `"không đúng"` rồi `"Tài khoản đã bị khóa"` | Chưa chạy được trình duyệt trên máy cục bộ do chính sách Application Control (`error=4551`) | Blocked (Env) |
| TC_SE_05 | CRUD + Tìm kiếm | Chưa đăng nhập vào `/shows` bị chặn & thêm suất chiếu động mới | Truy cập `/shows` khi chưa login -> đăng nhập `admin` -> nhập `MV-<6 số>` -> bấm `#btn-save` | Chuyển về `/login` khi chưa login; sau khi thêm hiện `#success-msg` và dòng mới trong `#show-table` | Chưa chạy được trình duyệt trên máy cục bộ do chính sách Application Control (`error=4551`) | Blocked (Env) |
| TC_SE_06 | CRUD + Tìm kiếm | Cập nhật suất chiếu qua nút Sửa (`#btn-edit-{id}`) | Tạo suất chiếu động -> bấm `#btn-edit-{id}` -> kiểm tra `#show-id` -> đổi tên & số ghế -> bấm `#btn-save` | Hiện `#success-msg` chứa `"Cập nhật"` và dòng trên bảng hiển thị tên, số ghế mới | Chưa chạy được trình duyệt trên máy cục bộ do chính sách Application Control (`error=4551`) | Blocked (Env) |
| TC_SE_07 | CRUD + Tìm kiếm | Xóa suất chiếu qua nút Xóa (`#btn-delete-{id}`) | Tạo suất chiếu động -> bấm `#btn-delete-{id}` trên dòng tương ứng | Hiện `#success-msg` chứa `"Đã xóa"` và dòng `tr[data-show-code]` biến mất khỏi bảng | Chưa chạy được trình duyệt trên máy cục bộ do chính sách Application Control (`error=4551`) | Blocked (Env) |
| TC_SE_08 | CRUD + Tìm kiếm | Tìm kiếm suất chiếu trên UI (`BR-SHOW-08`) | Đăng nhập `admin` -> nhập `"Dune"` vào `#search-input` -> bấm `#btn-search` | Bảng chỉ hiển thị `MV-002`, không còn `MV-001`, tổng số dòng = 1 *(Kỳ vọng bắt Bug #3 do `shows.jsp` đặt `name="q"` thay vì `name="keyword"`)* | Chưa chạy được trình duyệt trên máy cục bộ do chính sách Application Control (`error=4551`); sẽ thực thi thực tế trên GitHub Actions Ubuntu (`--headless=new`) | Blocked (Env) |
