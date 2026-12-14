# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 Giai đoạn AI (Y6)

## Phần 1: Test Plan Ngắn gọn (Y2)

- **Mục tiêu kiểm thử:** Kiểm chứng toàn diện hệ thống **Cinema Ticket Mini** (Quản lý Suất chiếu Phim & Tính giá vé) bám sát tài liệu đặc tả chuẩn `BUSINESS_RULES.md`, đảm bảo phát hiện trung thực các sai lệch giữa code thực tế (`src/main/`) và đặc tả nghiệp vụ mà không chỉnh sửa code DEV.
- **Phạm vi kiểm thử:**
  - **Unit Test (JUnit 5 — 12 TC / 33 lượt chạy):** `AuthService` (đăng nhập, khóa tài khoản, chính sách mật khẩu, đăng ký), `ShowService` (CRUD, ràng buộc dữ liệu, biên, tìm kiếm), `TicketPricingService` (bậc giảm giá số lượng, mã khuyến mãi `POPCORN20`, `MEMBER10`, làm tròn).
  - **Servlet / Integration Test (TestNG + Mockito — 10 TC, 4 `smoke`):** `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ShowServlet` với mock `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher`.
  - **E2E UI Test (Selenium WebDriver POM — 8 TC):** Luồng đăng ký (`/register`), đăng nhập & đăng xuất (`/login`, `/logout`), bảo vệ phiên & CRUD + tìm kiếm suất chiếu (`/shows`).
- **Công cụ & Môi trường:**
  - Java 17 (build target), Apache Maven, Embedded Tomcat 10.1 (`AppServer` trên cổng `8080`).
  - JUnit Jupiter 5.11.4, TestNG 7.10.2, Mockito 5.14.2, Selenium Java 4.27.0 (`--headless=new`), ExtentReports 5.1.2.
- **Chiến lược dữ liệu test:**
  - JUnit 5 gọi `DataStore.getInstance().reset()` tại `@BeforeEach` để cô lập hoàn toàn dữ liệu giữa các test.
  - Selenium sinh dữ liệu động theo timestamp + `AtomicInteger`: `u<7 chữ số>` (`^[a-zA-Z0-9_]{3,20}$`) và `MV-<6 chữ số>` (`^[A-Z0-9-]{3,15}$`), đảm bảo chạy lặp lại nhiều lần trên `AppServer` không bị trùng dữ liệu.
- **Tiêu chí Pass / Fail & Xuất báo cáo:**
  - `smoke` group phải đạt 100% Pass làm cổng kiểm tra nhanh (Fast Gate) trên CI.
  - Các test case kiểm chứng quy tắc trong `BUSINESS_RULES.md` nếu Fail do code DEV sai đặc tả phải được giữ nguyên Fail và ghi nhận thành Bug trong báo cáo.
  - Tự động xuất Surefire XML/HTML (`target/surefire-reports/`), TestNG Extent Report (`target/reports/testng-extent-report.html`), Selenium Extent Report (`target/reports/selenium-extent-report.html`) và ảnh chụp màn hình Pass/Fail (`target/reports/screenshots/`).

---

## Phần 2: Minh chứng 5 Giai đoạn Sử dụng AI (Y6)

### Giai đoạn 1: Phân tích `BUSINESS_RULES.md` & Thiết kế Test Case (Gen AI + RAG)
- **Prompt đã dùng:**
  > "Đọc toàn bộ `BUSINESS_RULES.md` làm ngữ cảnh nguồn duy nhất (Single Source of Truth). Thiết kế 30 Test Case tự động chia theo 3 tầng: JUnit 5 (12 TC cho Service + giá trị biên), TestNG + Mockito (10 TC cho Servlet, gồm 4 TC `smoke`), và Selenium POM (8 TC E2E). Đảm bảo Đăng nhập/Đăng xuất >= 4 TC, CRUD + Tìm kiếm >= 12 TC, còn lại là quy tắc đăng ký, mật khẩu và tính giá vé. Ghi ra bảng gồm ID, Nhóm, Input, Expected."
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI trích xuất đầy đủ các quy tắc `BR-AUTH-01`–`05`, `BR-SHOW-01`–`08`, `BR-PRICE-01`–`04` và đề xuất đủ 30 test case phủ phân vùng tương đương, giá trị biên (độ dài 6–32 mật khẩu, giá vé `1..5_000_000`, số ghế `0..500`, mốc `afterBulk` 200k/400k, trần giảm giá 80k/150k).
  - Sinh viên hiệu chỉnh để tách rạch ròi 3 nhóm phân loại (8 TC Đăng nhập/Đăng xuất, 12 TC CRUD + Tìm kiếm, 10 TC Nghiệp vụ/Biên) và kiểm tra lại số lượng `smoke` tests sao cho 4 TC `smoke` đều kiểm thử các luồng cốt lõi chạy xanh ổn định.

### Giai đoạn 2: Sinh code JUnit 5 (Service & Biên)
- **Prompt đã dùng:**
  > "Sinh 3 class test JUnit 5 (`AuthServiceTest`, `ShowServiceTest`, `TicketPricingServiceTest`) đúng 12 `@Test`/`@ParameterizedTest` method tương ứng `TC_JU_01`–`TC_JU_12`. Bắt buộc gọi `DataStore.getInstance().reset()` ở `@BeforeEach` và kiểm tra biên trần tối đa 80.000 VNĐ của mã `MEMBER10` theo `BR-PRICE-03`."
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI sinh đầy đủ `@MethodSource` cho `isValidPassword`, `@CsvSource` cho `calculateTotal`, và `assertAll` cho các trường hợp biên `ShowService`.
  - Sinh viên hiệu chỉnh `TC_JU_12` chọn bộ số `(200_000, 8, "MEMBER10")` (`afterBulk = 1_360_000`, 10% = `136_000 > 80_000`) để đối chiếu rõ sự sai lệch giữa `1_280_000.0` (kỳ vọng) và `1_224_000.0` (thực tế).

### Giai đoạn 3: Sinh code TestNG + Mockito (Servlet & `smoke`)
- **Prompt đã dùng:**
  > "Sinh 4 class TestNG + Mockito (`LoginServletTestNG`, `RegisterServletTestNG`, `LogoutServletTestNG`, `ShowServletTestNG`), 1 lớp `BaseServletTestNG` và `ExtentReportListener` xuất `target/reports/testng-extent-report.html`. Gắn `groups = {"smoke", "regression"}` cho tối thiểu 3 TC và cập nhật `testng.xml`."
- **Kết quả AI & Hiệu chỉnh & Debug thực tế của sinh viên:**
  - Khi chạy `mvn test -Ptestng -Dgroups=smoke` lần đầu trên JDK 25, Mockito 5.14.2 gặp lỗi `Byte Buddy: Java 25 (69) is not supported by the current version of Byte Buddy`.
  - Sinh viên đã debug từ stack trace và thêm `System.setProperty("net.bytebuddy.experimental", "true")` vào khối `static {}` trong `BaseServletTestNG`, đồng thời gắn `alwaysRun = true` cho tất cả `@BeforeMethod` để chạy `-Dgroups=smoke` không bị `NullPointerException` do bỏ qua cấu hình mock. Sau khi sửa, `smoke` chạy 4/4 Pass.

### Giai đoạn 4: Sinh code Selenium POM + Screenshot/ExtentReport
- **Prompt đã dùng:**
  > "Áp dụng Page Object Model cho `/login`, `/register`, `/shows`. Trong `BaseSeleniumTest`, tự khởi động `AppServer` nếu cổng 8080 chưa mở, hỗ trợ `--headless=new`, sinh dữ liệu động theo timestamp (`u...`, `MV-...`), dùng `TestWatcher` chụp ảnh màn hình khi Pass và Fail vào `target/reports/screenshots/` và nhúng vào `target/reports/selenium-extent-report.html`."
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI sinh cấu trúc `BasePage`, `LoginPage`, `RegisterPage`, `ShowsPage`, `ExtentReportManager`, `BaseSeleniumTest` và 8 test case trong 3 lớp `*SeleniumTest.java`.
  - Sinh viên kiểm tra lại các locator trong `login.jsp`, `register.jsp`, `shows.jsp` (`#error-msg`, `#success-msg`, `#show-id`, `tr[data-show-code]`, `#btn-edit-{id}`, `#btn-delete-{id}`, `#search-input`, `#btn-search`) để khớp 100% với DOM thực tế.
  - Khi chạy thực tế trên máy Windows 11 cục bộ, `AppServer` tự động khởi chạy thành công trên cổng 8080 nhưng bị chính sách Windows Application Control chặn thực thi `chromedriver.exe` (`CreateProcess error=4551`) và không tải được `msedgedriver` cho bản v159 -> ghi nhận trung thực trạng thái `Blocked (Env)` trên máy cục bộ và cấu hình chạy `--headless=new` trên GitHub Actions Ubuntu runner.

### Giai đoạn 5: Đối soát Bug thực tế & Hoàn thiện CI/CD
- **Thiết lập CI/CD (`.github/workflows/ci.yml`):**
  - Cấu hình `defaults.run.working-directory: SourceTest261214C3-main` khớp đúng vị trí `pom.xml`.
  - Chạy tuần tự: `mvn -B test -Ptestng -Dgroups=smoke` (chặn lỗi ngay ở cổng smoke) -> `mvn -B test -Pjunit` -> `mvn -B test -Ptestng` -> khởi chạy nền `AppServer`, chờ `http://localhost:8080/login` phản hồi, chạy `mvn -B test -Pselenium -Dheadless=true -Dbrowser=chrome` -> upload `target/surefire-reports/`, `target/reports/`, `target/appserver.log` lên GitHub Actions Artifacts với `if: always()`.
- **AI Code Review & Tiếp thu:** Loại bỏ các lệnh tạo file thừa trong `.github/modernize/`, kiểm soát tên class `ExtentReportListener` không chứa chữ `Test` để tránh bị Surefire quét nhầm, và giữ nguyên trạng code DEV `src/main/`.

---

## Phần 3: Danh sách Bug phát hiện được (Đối chiếu `BUSINESS_RULES.md`)

1. **Bug #1 — Mã `MEMBER10` không áp dụng mức giảm tối đa `80.000 VNĐ` (`BR-PRICE-03`)**
   - **Vị trí:** `src/main/java/com/demo/service/TicketPricingService.java` (dòng 40–41).
   - **Test Case phát hiện:** `TC_JU_12` (`TicketPricingServiceTest.testPromoMember10BoundariesAndMaxCap`).
   - **Tái hiện:** Gọi `calculateTotal(200_000, 8, "MEMBER10")` (`afterBulk = 1_360_000`, 10% = `136_000` > `PROMO_MEMBER_CAP = 80_000`).
   - **Kỳ vọng:** `1_280_000.0` (chỉ giảm tối đa `80_000`).
   - **Thực tế:** Trả về `1_224_000.0` (giảm 10% không giới hạn trần).
   - **Đề xuất sửa (chưa sửa theo quy tắc đề bài):** `promoDiscount = Math.min(afterBulk * 0.10, PROMO_MEMBER_CAP);`.

2. **Bug #2 — `LoginServlet.doGet` không chuyển hướng sang `/shows` khi người dùng đã đăng nhập (`BR-AUTH-01`)**
   - **Vị trí:** `src/main/java/com/demo/servlet/LoginServlet.java` (dòng 25–28).
   - **Test Case phát hiện:** `TC_NG_02` (`LoginServletTestNG.testDoGetAuthenticatedMustRedirectToShows`).
   - **Tái hiện:** Gửi `GET /login` khi `HttpSession` đã có thuộc tính `currentUser`.
   - **Kỳ vọng:** `resp.sendRedirect(req.getContextPath() + "/shows")` và không forward `login.jsp`.
   - **Thực tế:** Luôn forward về `/WEB-INF/views/login.jsp`, không gọi `sendRedirect`.
   - **Đề xuất sửa (chưa sửa theo quy tắc đề bài):** Kiểm tra `HttpSession session = req.getSession(false); if (session != null && session.getAttribute("currentUser") != null) { resp.sendRedirect(req.getContextPath() + "/shows"); return; }`.

3. **Bug #3 — Tìm kiếm suất chiếu trên giao diện `shows.jsp` không lọc được dữ liệu (`BR-SHOW-08`)**
   - **Vị trí:** `src/main/webapp/WEB-INF/views/shows.jsp` (dòng 84–85) so với `src/main/java/com/demo/servlet/ShowServlet.java` (dòng 36).
   - **Test Case phát hiện:** `TC_SE_08` (`ShowSeleniumTest.testSearchShowOnUi`).
   - **Tái hiện:** Đăng nhập vào `/shows`, nhập `"Dune"` vào `#search-input` rồi bấm `#btn-search`.
   - **Kỳ vọng:** Chỉ hiển thị `MV-002` (`Dune Part Two`).
   - **Thực tế:** Form gửi tham số `?q=Dune` trong khi `ShowServlet.doGet()` đọc `req.getParameter("keyword")`, dẫn đến `keyword == null` và bảng vẫn hiển thị toàn bộ suất chiếu.
   - **Đề xuất sửa (chưa sửa theo quy tắc đề bài):** Đổi `name="q"` thành `name="keyword"` ở thẻ `<input id="search-input" ...>` trong `shows.jsp`.
