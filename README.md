# Dự án Kiểm thử Tự động (Automation Testing) - Website Hasaki.vn

Dự án này sử dụng **Selenium WebDriver** kết hợp với **Java** và **TestNG** để thực hiện kiểm thử tự động toàn diện các chức năng cốt lõi trên trang thương mại điện tử mỹ phẩm Hasaki.vn. Với 24 Test Cases (TCs) được thiết kế từ cơ bản đến phức tạp (như monkey testing, thuật toán word overlap), dự án bao phủ phần lớn các luồng nghiệp vụ của người dùng thực.

---

## 🛠 Công nghệ sử dụng
- **Ngôn ngữ:** Java (JDK 21+)
- **Framework kiểm thử:** TestNG
- **Thư viện Automation:** Selenium WebDriver
- **Quản lý Driver:** WebDriverManager
- **Quản lý dự án:** Maven
- **Mô hình thiết kế:** Page Object Model (POM) nâng cao

---

## 📁 Cấu trúc thư mục (Page Object Model - POM)

Dự án áp dụng mô hình thiết kế POM chuẩn xác, tách biệt hoàn toàn phần tương tác giao diện (UI) và phần logic kiểm thử (Tests). Điều này giúp code dễ đọc, tái sử dụng tốt, và dễ dàng bảo trì khi UI của trang web thay đổi.

```text
src/test/java/
 ├── base/
 │   └── BaseTest.java               # Lõi hệ thống: Setup Browser, Timeout, Chrome Profile, TearDown
 ├── pages/                          # (Page Objects) Nơi chứa Locators và Hàm tương tác UI
 │   ├── HomePage.java               # Trang chủ (Tìm kiếm phức tạp, Đóng popup, Icon giỏ hàng)
 │   ├── SearchResultsPage.java      # Trang kết quả tìm kiếm (Bắt thẻ sản phẩm, Lấy tên/giá, Lọc nâng cao)
 │   ├── ProductDetailsPage.java     # Trang chi tiết sản phẩm (Xử lý hàng hết kho, Tăng số lượng, Add to Cart)
 │   └── CartPage.java               # Trang giỏ hàng (Đếm tổng tiền, Tăng/Giảm/Xóa sản phẩm, Đợi API)
 └── tests/                          # Nơi gọi các hàm từ Page Objects để Assert (Kiểm chứng)
     ├── SearchTest.java             
     ├── DeterministicFilterTest.java
     ├── RandomFilterTest.java       
     ├── CartManagementTest.java     
     └── AddToCartTest.java          
```

---

## ⚙️ CƠ CHẾ HOẠT ĐỘNG & MỐI LIÊN HỆ CỦA TỪNG TESTCASE

Dưới đây là sơ đồ luồng hoạt động chi tiết của mã nguồn, mô tả chính xác Testcase nào đang gọi đến hàm nào trong mô hình POM, và cách chúng phối hợp với nhau để tạo ra một kịch bản hoàn chỉnh. Mọi Testcase đều kế thừa từ `BaseTest.java` (được tự động khởi tạo Chrome và điều hướng về trang chủ trước mỗi vòng test thông qua `@BeforeMethod`).

### 1. Kịch bản Tìm kiếm (`SearchTest.java`)
File này tập trung kiểm tra bộ máy tìm kiếm của Hasaki, sử dụng chủ yếu `HomePage` và `SearchResultsPage`.

* **TC01: Tìm kiếm từ khóa hợp lệ (`testSearchWithValidKeyword`)**
  - **Luồng gọi hàm:** Khởi tạo `HomePage` -> Gọi `homePage.closePopupIfExists()` để dọn dẹp quảng cáo -> Gọi `homePage.searchProduct("kem chống nắng")` để điền từ khóa và giả lập ấn Enter -> Khởi tạo `SearchResultsPage` -> Gọi `resultsPage.getProductCount()` để đếm số lượng thẻ HTML sản phẩm.
  - **Mối liên hệ:** Testcase dùng số đếm trả về từ `SearchResultsPage` để Assert (xác minh) rằng số lượng lớn hơn 0 và URL đã thay đổi.

* **TC02 & TC03: Từ khóa không có nghĩa & Từ khóa rỗng**
  - **Luồng gọi hàm:** Tương tự TC01, nhưng TC03 sẽ không gọi hàm nhập text thông thường mà gọi trực tiếp Javascript để ấn nút kính lúp nhằm kiểm tra lỗi điều hướng (Redirect).
  
* **TC04: Tính nhất quán Tiếng Việt (Có dấu vs Không dấu)**
  - **Luồng gọi hàm:** Gọi `homePage.searchProduct()` với từ khóa có dấu -> Gọi `resultsPage.getTopProductTitles(10)` để lấy danh sách tên 10 sản phẩm đầu tiên -> Lệnh `driver.get()` quay về trang chủ -> Lặp lại bước search với từ khóa không dấu -> Lấy danh sách Top 10 mới.
  - **Mối liên hệ:** File test thực hiện vòng lặp 2 danh sách trả về từ `SearchResultsPage` để tìm tập hợp giao nhau (Intersection), qua đó Assert tính nhất quán của hệ thống.

* **TC05: Chẩn đoán độ chính xác (Search Relevance)**
  - **Luồng gọi hàm:** Giống TC04 nhưng tích hợp thêm hàm `removeDiacritics(String)` được định nghĩa ngay trong `SearchTest.java`.
  - **Mối liên hệ:** Các Text tên sản phẩm thô lấy từ `resultsPage.getTopProductTitles()` sẽ được truyền vào hàm nội bộ `evaluateRelevance()` để Tokenize (cắt chữ) và tính tỷ lệ % trùng khớp theo thuật toán Word Overlap.

### 2. Kịch bản Lọc Cố định (`DeterministicFilterTest.java`)
File này đánh giá khả năng phản hồi của cây thư mục bộ lọc bên cột Sidebar (Sử dụng chủ yếu `SearchResultsPage`). Để tiết kiệm code, file định nghĩa sẵn hàm nội bộ `searchAndNavigate()` (Gói gọn thao tác mượn `HomePage` để search từ khóa "sua rua mat").

* **TC06 & TC07: Lọc Checkbox (Đơn & Đa bộ lọc)**
  - **Luồng gọi hàm:** Gọi `searchAndNavigate()` để vào trang kết quả -> Gọi `resultsPage.selectSpecificFilter("Cetaphil")` (Hàm này dùng JavaScript cuộn tới đúng vị trí thẻ chứa chữ Cetaphil và click) -> Gọi `resultsPage.clickApplyButton()`.
  - **Mối liên hệ đặc biệt:** Nút "Áp dụng" rất nguy hiểm vì tải DOM ngầm (AJAX). Do đó, bên trong hàm `clickApplyButton()`, code sẽ tự động gọi tiếp hàm `waitForProductsToUpdate(oldProducts)` để bắt hệ thống phải đợi đến khi thẻ sản phẩm cũ bị Stale (tiêu hủy) rồi mới chạy tiếp. 

* **TC08, TC09 & TC10: Lọc theo khoảng giá (Kể cả giá ngược)**
  - **Luồng gọi hàm:** Gọi `resultsPage.inputPriceRange(min, max)` -> Gọi `resultsPage.clickApplyButton()`. 
  - **Mối liên hệ:** Tại `TC10`, kịch bản cố tình truyền Min > Max vào hàm `inputPriceRange`. Sau đó Testcase lấy `driver.getCurrentUrl()` để kiểm tra xem Hasaki có tự động đảo chiều thông số trên URL (Smart Reversal) hay không.

* **TC11 & TC12: Lọc khuyết giá Min/Max**
  - **Luồng gọi hàm:** Gọi `resultsPage.inputPriceRange()` với một trong hai tham số là chuỗi rỗng `""`. Bên trong hàm này, thuật toán xử lý thông minh sẽ quy đổi chuỗi rỗng thành hành động xóa sạch (Clear) thẻ input tương ứng bằng JavaScript.

### 3. Kịch bản Lọc Ngẫu nhiên (`RandomFilterTest.java`)
Mục đích là stress-test cột bộ lọc (Sidebar) bằng Monkey Testing.

* **TC13, TC14 & TC15: Random Checkbox & Price**
  - **Luồng gọi hàm:** Gọi `searchAndNavigate()` -> Gọi siêu hàm `resultsPage.getAllAvailableFilters()`. Hàm này quét DOM, dùng Regex loại bỏ số lượng trong ngoặc (Ví dụ `La Roche-Posay (10)` thành `La Roche-Posay`) và trả về 1 List toàn bộ các Filter khả dụng.
  - **Mối liên hệ:** File test dùng `java.util.Random` để bốc ngẫu nhiên 1-2 giá trị từ List này, sau đó truyền ngược lại vào hàm `resultsPage.selectSpecificFilter(randomFilter)`. Cuối cùng, gọi `resultsPage.getTotalProductCountText()` (Quét dòng tiêu đề chứa tổng số kết quả) để báo cáo log. Nếu lặp qua vòng 2, File test tự ép `driver.get()` về trang chủ để Hard Reset (xả rác RAM).

### 4. Kịch bản Thêm vào Giỏ Hàng (`AddToCartTest.java`)
Trọng tâm là luồng chuyển tiếp giữa 3 trang: `HomePage` -> `SearchResultsPage` -> `ProductDetailsPage`.

* **TC21: Thêm 1 sản phẩm**
  - **Luồng gọi hàm:** `homePage.searchProduct()` -> Gọi `resultsPage.clickProductByIndex(0)` để bấm vào món đồ đầu tiên -> Trình duyệt nhảy trang -> Khởi tạo `ProductDetailsPage` -> Gọi `detailsPage.clickAddToCart()` -> Gọi `detailsPage.isAddToCartSuccessMessageDisplayed()` để chờ popup.

* **TC22: Chọn số lượng rồi Thêm**
  - **Luồng gọi hàm:** Đi vào trang chi tiết -> Gọi `detailsPage.getQuantityValue()` để lấy số mặc định -> Chạy vòng lặp gọi `detailsPage.clickIncreaseQuantity()` 2 lần (Hàm này có dự phòng fallback đè lên DOM ảo) -> Gọi `detailsPage.clickAddToCart()`.

* **TC23 & TC24: Quét hàng Hết Kho & Mua Sỉ**
  - **Luồng gọi hàm:** Đây là luồng logic phức tạp nhất. File Test dùng một vòng lặp `while`. Ở mỗi vòng, nó gọi `resultsPage.clickProductByIndex(currentIndex)`.
  - **Mối liên hệ:** Khi vào trong `ProductDetailsPage`, nó lập tức gọi `detailsPage.isOutOfStock()` (Quét chữ "Tạm hết hàng").
    - Nếu trả về `True` (TC23): Gọi cố tình `detailsPage.clickAddToCart()` để test bảo mật xem có bị chọc thủng không.
    - Nếu trả về `False` (TC24): Mua hàng, sau đó dùng `driver.navigate().back()` để quay lại trang tìm kiếm. Khởi tạo lại `new SearchResultsPage(driver)` (Refresh Object) và tiếp tục quét món thứ hai.

### 5. Kịch bản Quản lý Giỏ Hàng (`CartManagementTest.java`)
Chuyên xử lý các sự kiện tính toán tiền bạc trên `CartPage`.

* **TC16 & TC17: Tăng/Giảm số lượng**
  - **Luồng gọi hàm:** Gọi `homePage.goToCart()` (Icon giỏ hàng nằm ở Header nên mọi trang đều gọi được) -> Khởi tạo `CartPage` -> Gọi `cartPage.getFirstProductQuantity()` và `cartPage.getCartTotalPrice()` để lưu dữ liệu gốc.
  - **Mối liên hệ:** Gọi `cartPage.increaseFirstProductQuantity()` (Bấm dấu cộng). Ngay lập tức phải gọi `cartPage.waitForCartTotalToChange(oldTotal)`. Hàm wait này dùng cơ chế Polling (liên tục quét lấy lại TotalPrice cho đến khi nó thay đổi so với oldTotal) để chặn luồng Test lại, ép kịch bản phải đợi API cập nhật tiền xong mới được Assert.

* **TC18, TC19 & TC20: Xóa sản phẩm & Giỏ hàng trống**
  - **Luồng gọi hàm:** Lấy số lượng -> Gọi `cartPage.deleteFirstProduct()` (Quét và bấm nút Xóa của dòng thẻ HTML đầu tiên) -> Chờ web reload.
  - **Mối liên hệ:** Tại TC20 (Xóa sạch), File test đẩy `deleteFirstProduct()` vào vòng lặp `while (currentCount > 0)`. Khi giỏ hàng về 0, nó gọi `cartPage.isCartEmptyMessageDisplayed()`. Hàm này sẽ bòn rút toàn bộ `driver.getPageSource()` (Mã HTML trang) để tìm đoạn text báo rỗng với tốc độ cực nhanh, thay vì phải mất thời gian dò dẫm bằng XPath. Đồng thời assert đảm bảo hàm `getCartItemCount()` trả về 0 (Chứng tỏ không có nút Xóa nào bị rò rỉ (leak) trên UI).
