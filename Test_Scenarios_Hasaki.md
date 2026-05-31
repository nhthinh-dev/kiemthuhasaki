# Kịch Bản Kiểm Thử Tự Động (Test Scenarios) - Dự Án Hasaki

Tài liệu này tổng hợp toàn bộ luồng hoạt động, đầu vào và chức năng của các Test Case đang được tự động hóa trong dự án.

## I. Nhóm tính năng: Tìm kiếm Sản Phẩm (`SearchTest.java`)
*(Hoạt động theo mô hình Data-Driven, đọc dữ liệu từ `Automation_Data.xlsx`)*

* **TC01: `testSearchWithValidKeyword`**
  * **Mô tả**: Tìm kiếm với từ khóa hợp lệ.
  * **Đầu vào**: `kem chống nắng` (Dạng Unicode tổ hợp - Tái hiện chuẩn xác hành vi gõ bàn phím thật của người dùng).
  * **Luồng hoạt động**: Tắt Auto-suggest -> Nhập từ khóa -> Bypass sự kiện phím bằng JS Click -> Đi đến trang kết quả.
  * **Kỳ vọng**: Web chuyển hướng thành công, danh sách sản phẩm tải lên bình thường.
  * **Kết quả**: ✅ PASS.

* **TC02: `testSearchInvalidProduct`**
  * **Mô tả**: Tìm kiếm với từ khóa vô nghĩa và ký tự đặc biệt (kiểm thử bảo mật/XSS cơ bản).
  * **Đầu vào**: `xammm@`, `<script>`
  * **Luồng hoạt động**: Nhập từ khóa -> Click tìm kiếm -> Kiểm tra kết quả hiển thị.
  * **Kỳ vọng**: Web không bị crash khi dính thẻ HTML/Script và hiển thị thông báo "Không tìm thấy sản phẩm...".
  * **Kết quả**: ✅ PASS.

* **TC03: `testSearchEmptyKeyword`**
  * **Mô tả**: Xử lý ngoại lệ khi để trống ô tìm kiếm.
  * **Đầu vào**: `(Rỗng)`
  * **Luồng hoạt động**: Không nhập bất kỳ ký tự nào -> Click thẳng vào nút kính lúp.
  * **Kỳ vọng**: Web phải vô hiệu hóa nút bấm hoặc giữ nguyên trang hiện tại, không được ném lệnh đi.
  * **Kết quả**: ❌ FAIL (Phát hiện Lỗi hệ thống: Hasaki tự động submit và load lại trang một cách thừa thãi).

* **TC04: `testSearchDiacriticsConsistency`**
  * **Mô tả**: Đánh giá sự nhất quán trong bộ máy tìm kiếm khi xử lý Tiếng Việt có dấu và không dấu.
  * **Đầu vào**: `sửa rửa mặt` (Unicode tổ hợp) và `sua rua mat`.
  * **Luồng hoạt động**: Lần lượt tìm kiếm 2 từ khóa -> Lấy tổng số lượng trả về -> Tính % độ chênh lệch.
  * **Kỳ vọng**: Chênh lệch số lượng không vượt quá 10%.
  * **Kết quả**: ❌ FAIL (Phát hiện Lỗi hệ thống: Hasaki bắt sai chữ, gõ có dấu lại ra sữa tắm, kết quả chênh lệch khổng lồ).

* **TC05: `testSearchRelevanceComparison`**
  * **Mô tả**: Đo lường độ chính xác (Relevance) thực tế của các sản phẩm hiển thị ở trang đầu.
  * **Đầu vào**: `sửa rửa mặt` và `sua rua mat`.
  * **Luồng hoạt động**: Tìm từ khóa -> Quét danh sách tên 40 sản phẩm hiển thị ở trang 1 -> Đếm xem có bao nhiêu tên thực sự chứa từ khóa "Sữa/sữa" và "rửa mặt/rua mat".
  * **Kỳ vọng**: Tỉ lệ các sản phẩm đúng trọng tâm đạt >= 80%.
  * **Kết quả**: ❌ FAIL (Phát hiện Lỗi hệ thống: Khi gõ tiếng Việt tổ hợp, Hasaki trả về các sản phẩm rác như kem chống nắng, serum... làm Relevance tụt thê thảm xuống dưới mức cho phép).


## II. Nhóm tính năng: Bộ Lọc Sản Phẩm (`DeterministicFilterTest.java`)
*(Hoạt động theo mô hình Data-Driven, tự động điền các tổ hợp trường bộ lọc)*
**Luồng chung:** Bot tìm kiếm sản phẩm gốc -> Đọc Excel xem dòng đó yêu cầu lọc gì -> Tick checkbox Hãng hoặc Điền Giá tương ứng -> Bấm Áp dụng -> Kiểm tra giao diện và URL.

* **TC06: `testFilterOneBrand`**
  * **Mô tả**: Lọc cơ bản theo 1 hãng sản xuất.
  * **Đầu vào**: Hãng = `Cetaphil`.

* **TC07: `testFilterMultipleBrands`**
  * **Mô tả**: Lọc kết hợp nhiều hãng cùng lúc.
  * **Đầu vào**: Hãng = `Cetaphil, Fullsize` (Bot tự động tách chuỗi và tick tuần tự).

* **TC08: `testFilterPriceRange`**
  * **Mô tả**: Lọc theo khoảng giá tiêu chuẩn.
  * **Đầu vào**: Min = 500.000đ, Max = 600.000đ.

* **TC09: `testFilterBrandAndPrice`**
  * **Mô tả**: Lọc kết hợp toàn diện cả Hãng và Khoảng giá.
  * **Đầu vào**: Hãng = `La Roche-Posay`, Giá = 300k - 800k.

* **TC10: `testFilterReversedPrice`**
  * **Mô tả**: Kiểm tra tính năng Smart Reversal (Tự động thông minh) của bộ lọc giá.
  * **Đầu vào**: Min = 600.000đ, Max = 500.000đ (Nhập ngược logic Min > Max).
  * **Luồng hoạt động**: Nhập giá ngược -> Bấm áp dụng -> Quét URL xem web có tự động xoay ngược điều kiện lại thành 500k-600k không.

* **TC11: `testFilterMissingMaxPrice`**
  * **Mô tả**: Lọc với điều kiện khuyết giá trị lớn nhất (Half-bound).
  * **Đầu vào**: Min = 500.000đ, Max = `(Rỗng)`.

* **TC12: `testFilterMissingMinPrice`**
  * **Mô tả**: Lọc với điều kiện khuyết giá trị nhỏ nhất (Half-bound).
  * **Đầu vào**: Min = `(Rỗng)`, Max = 500.000đ.


## III. Nhóm tính năng: Quản lý Giỏ Hàng
*(Thiết kế tập trung vào thao tác DOM phức tạp, xử lý Pop-up và đồng bộ giỏ hàng)*

### 1. Thêm sản phẩm (`AddToCartTest.java`)
* **`testAddSingleProduct`**: Bấm thêm 1 sản phẩm bình thường vào giỏ, xác nhận thanh Mini-Cart báo số lượng 1.
* **`testAddSameProductMultipleTimes`**: Bấm nút "Thêm vào giỏ" nhiều lần trên cùng 1 sản phẩm, kiểm tra cơ chế cộng dồn số lượng.
* **`testAddOutOfStockProduct`**: Tương tác với các sản phẩm đang "Hết hàng" (Kỳ vọng: Nút thêm phải bị vô hiệu hóa hoặc đổi thành "Nhận thông báo", không được phép ném vào giỏ).
* **`testAddMultipleDifferentProducts`**: Lần lượt đi nhặt nhiều sản phẩm khác nhau ném vào giỏ, kiểm tra độ đồng bộ.

### 2. Quản lý trong Giỏ Hàng (`CartManagementTest.java`)
* **`testIncreaseProductQuantity`**: Vào trang Giỏ hàng chi tiết, bấm nút `+` để tăng số lượng, đợi web load và kiểm tra cột "Tổng tiền" có tự động nhân lên tương ứng hay không.
* **`testDecreaseProductQuantity`**: Bấm nút `-` để giảm số lượng, đảm bảo web không cho phép giảm xuống dưới 1 (hoặc nếu dưới 1 thì phải chuyển thành tính năng xóa).
* **`testDeleteProductFromCart`**: Bấm biểu tượng thùng rác để xóa 1 sản phẩm ngẫu nhiên, kiểm tra UI reload lại.
* **`testDeleteAllProductsFromCart`**: Chạy vòng lặp xóa sạch toàn bộ danh sách sản phẩm hiện có trong giỏ hàng.
* **`testEmptyCartHandling`**: Xác nhận giao diện "Giỏ hàng trống" sau khi xóa hết, kiểm tra nút "Tiếp tục mua sắm" có điều hướng đúng về trang chủ không.
