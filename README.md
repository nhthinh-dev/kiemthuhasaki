# Hasaki Automation Testing Framework 🚀

Dự án kiểm thử tự động toàn diện cho hệ thống thương mại điện tử **Hasaki.vn**, được xây dựng dựa trên ngôn ngữ **Java**, thư viện **Selenium WebDriver**, framework **TestNG**, áp dụng mô hình thiết kế **Page Object Model (POM)** và phương pháp **Data-Driven Testing (DDT)** thông qua Excel.

---

## 📂 1. Cấu trúc thư mục (Directory Structure)

Dự án được tổ chức chặt chẽ theo chuẩn công nghiệp để dễ dàng bảo trì và mở rộng:

```text
src/test/
├── java/
│   ├── base/           # Nền tảng cốt lõi
│   │   └── BaseTest.java
│   ├── pages/          # Các lớp đại diện cho giao diện web (POM)
│   │   ├── HomePage.java
│   │   ├── SearchResultsPage.java
│   │   ├── ProductDetailsPage.java
│   │   └── CartPage.java
│   ├── tests/          # Nơi chứa các kịch bản kiểm thử (Test Cases)
│   │   ├── SearchTest.java
│   │   ├── DeterministicFilterTest.java
│   │   ├── CartManagementTest.java
│   │   └── AddToCartTest.java
│   └── utils/          # Công cụ tiện ích hỗ trợ framework
│       ├── ExcelHelpers.java
│       ├── ExtentManager.java
│       └── TestListener.java
└── resources/
    └── data/           # Thư mục chứa dữ liệu đầu vào (Excel)
        └── Automation_Data.xlsx
```

---

## 🏗️ 2. Mối liên hệ giữa các Classes (Architecture Relationship)

1. **`BaseTest` (Gốc rễ)**: Mọi class trong thư mục `tests/` đều phải kế thừa (extends) `BaseTest`. Nó chịu trách nhiệm khởi tạo trình duyệt (Setup) và đóng trình duyệt (Teardown) tự động. Trước khi chạy, nó cũng gọi hàm từ `ExcelHelpers` để đảm bảo file dữ liệu đã sẵn sàng.
2. **`pages/*` (Giao diện)**: Chứa các hàm tương tác vật lý với trình duyệt (Click, Gõ phím, Chờ đợi). Các class ở `tests/` không được phép gọi trực tiếp các lệnh `driver.findElement`, mà phải "nhờ" thông qua các class ở thư mục `pages/`.
3. **`ExcelHelpers` (Trạm dữ liệu)**: Cầu nối giữa các file `tests/*` và file `Automation_Data.xlsx`. Nó cung cấp dữ liệu đầu vào cho các `@DataProvider` của TestNG và nhận kết quả trả về để ghi ngược (Write) vào Excel.
4. **`ExtentManager` & `TestListener` (Nhà báo cáo)**: Lắng nghe âm thầm trong quá trình chạy. Hễ có một kịch bản PASS hoặc FAIL, chúng sẽ tự động thu thập thông tin để vẽ lên bản báo cáo HTML cuối cùng.

---

## ⚙️ 3. Luồng hoạt động lõi (Core Execution Flow)

Luồng hoạt động của một kịch bản kiểm thử mang tính chất Data-Driven (ví dụ: `SearchTest` hoặc `DeterministicFilterTest`) diễn ra như sau:

1. **Khởi tạo (Pre-condition):** 
   * TestNG kích hoạt `@BeforeSuite` trong `BaseTest`. 
   * Gọi hàm `ExcelHelpers.createDataFileIfNotExists()`. Nếu phát hiện không có file Excel, hệ thống sẽ tự động vẽ ra một file mới tinh chứa toàn bộ các kịch bản test (Self-healing data).
   * Mở trình duyệt Chrome.
2. **Nạp Dữ liệu (Data Fetching):**
   * Hàm `@DataProvider` đọc file Excel, lọc ra các dòng dữ liệu có cột `Test_Method` khớp với tên hàm `@Test` đang chuẩn bị chạy.
3. **Thực thi (Execution):**
   * Hàm `@Test` nhận dữ liệu (Từ khóa, Hãng, Giá...) được truyền vào dưới dạng tham số (parameters).
   * File Test khởi tạo đối tượng Page Object (ví dụ `HomePage`).
   * Gọi các phương thức nghiệp vụ (ví dụ `homePage.searchProduct(keyword)`).
4. **Xác nhận (Assertion):**
   * Sử dụng `Assert` của TestNG để đối chiếu kết quả trả về từ giao diện với kết quả kỳ vọng.
5. **Ghi nhận (Reporting & Teardown):**
   * Chạy vào `@AfterMethod`: File test sẽ gọi `ExcelHelpers.setCellData()` để viết chữ `PASS` hoặc `FAIL` thẳng vào file Excel tại đúng dòng của Test Case đó.
   * `TestListener` cũng đồng thời ghi log vào file `Test-Report.html`.

---

## 🔍 4. Chi tiết các Hàm quan trọng & Chức năng

### A. Tầng Tiện Ích & Base
* **`ExcelHelpers.createDataFileIfNotExists()`**: Trái tim của tính tự động. Dùng Apache POI để vẽ ra toàn bộ Workbook, Sheet, Row, Cell và đổ dữ liệu mặc định vào nếu người dùng lỡ xóa mất file Excel.
* **`ExcelHelpers.setCellData()`**: Tìm chính xác tọa độ dòng/cột (rowNum, colNum) trong luồng dữ liệu Excel đang mở, điền trạng thái PASS/FAIL và lưu đè file vật lý.

### B. Tầng Giao Diện (Page Objects)
* **`HomePage.searchProduct(String keyword)`**: 
  * *Chức năng:* Gõ từ khóa vào thanh tìm kiếm. 
  * *Logic đặc biệt:* Được thiết kế tính năng "Bypass Auto-suggest". Thay vì bấm phím `ENTER` (dễ bị Hasaki dùng JS bẻ lái sang trang danh mục), hàm này sử dụng `JavascriptExecutor` chọc thẳng vào nút kính lúp ẩn bên trong form để ép trình duyệt thực hiện một lệnh `Submit` nguyên thủy.
* **`SearchResultsPage.selectSpecificFilter(String brand)`**:
  * *Chức năng:* Lọc theo hãng. Có khả năng tự tìm đến vị trí của checkbox có tên hãng tương ứng và tự động cuộn trang (scroll) nếu bị che khuất.

### C. Tầng Kịch Bản (Tests)
* **Trong `SearchTest.java`**:
  * `testSearchEmptyKeyword`: Kiểm tra lỗi hệ thống khi từ khóa rỗng. Luồng này sử dụng hàm `@Assert.fail()` để bắt cứng lỗi điều hướng sai của Hasaki và trả về FAIL.
  * `testSearchDiacriticsConsistency`: Đo lường lỗi nhận diện Tiếng Việt của hệ thống Hasaki bằng cách so sánh số lượng trả về giữa từ khóa có dấu tổ hợp (sửa rửa mặt) và không dấu.
* **Trong `DeterministicFilterTest.java`**:
  * `performDynamicFilter`: Hàm Engine xử lý lõi đa năng. Nhận tham số động (Hãng, Min Price, Max Price). Hàm được lập trình thông minh: Phát hiện biến nào rỗng sẽ bỏ qua bước đó, biến nào có dữ liệu sẽ tự động thực thi tick/điền tương ứng trên UI. Các Test Case lẻ (như `testFilterOneBrand`, `testFilterPriceRange`) chỉ việc đóng vai trò gọi lại hàm lõi này để thực thi.
* **Trong `CartManagementTest.java`**:
  * Chứa các luồng phức tạp xử lý DOM liên tục thay đổi (Stale Element Reference). Khi tăng/giảm hoặc xóa giỏ hàng, mã nguồn sử dụng cơ chế `Polling` (quét vòng lặp liên tục kết hợp Thread.sleep) để chờ API của web phản hồi và load lại giá tiền mới trước khi tiến hành Assert.

---

## 📊 5. Cách xem Báo Cáo (Reports)

Sau khi Test hoàn tất, bạn có thể xem kết quả ở 2 nơi:
1. **Báo cáo Nhanh (Excel Dashboard):** Mở file `src/test/resources/data/Automation_Data.xlsx`. Nhìn vào cột cuối cùng (`Result`), bạn sẽ thấy hệ thống tự động điền trạng thái `PASS` / `FAIL` cho từng kịch bản cụ thể.
2. **Báo cáo Chuyên sâu (HTML Report):** Mở thư mục `reports/` -> Click chuột phải vào `Test-Report.html` -> Chọn Open in Browser. Tại đây bạn sẽ thấy biểu đồ trực quan, tỷ lệ Pass/Fail và log chi tiết thời gian chạy.
