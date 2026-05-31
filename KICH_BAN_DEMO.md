# KỊCH BẢN KIỂM THỬ (TEST SCRIPT) - DỰ ÁN HASAKI.VN

Tài liệu này đóng vai trò như một kịch bản chi tiết để bạn có thể đọc và thuyết trình (Demo) khi trình bày về đồ án kiểm thử tự động. Kịch bản đã được cập nhật phiên bản mới nhất, bao gồm 24 Test Cases (TC) bao phủ các luồng hoạt động chính của hệ thống với nhiều kịch bản nâng cao.

---

## 🟢 PHẦN 1: CHỨC NĂNG TÌM KIẾM (SEARCH)
**File thực thi:** `SearchTest.java`

### TC01: Tìm kiếm từ khóa hợp lệ
* **Các bước thực hiện:**
  1. Mở trang chủ, đóng popup nếu có.
  2. Nhập từ khóa `"kem chống nắng"` vào ô tìm kiếm và bấm `ENTER`.
  3. Đợi trình duyệt tải trang kết quả.
* **Kết quả mong đợi:** Giao diện load được danh sách sản phẩm (Số lượng hiển thị > 0) và trình duyệt chuyển hướng khỏi trang chủ thành công.

### TC02: Tìm kiếm từ khóa không có nghĩa
* **Các bước thực hiện:**
  1. Nhập từ khóa `"xammm@"` vào ô tìm kiếm và bấm tìm kiếm.
* **Kết quả mong đợi:** Giao diện hiển thị thông báo "Không tìm thấy sản phẩm" HOẶC danh sách rỗng (0 kết quả). Web xử lý đúng chuẩn khi nhận từ khóa rác.

### TC03: Tìm kiếm rỗng (Chỉ bấm kính lúp)
* **Các bước thực hiện:**
  1. Lưu lại URL hiện tại.
  2. Bỏ trống ô tìm kiếm, dùng Javascript để click ép buộc vào nút kính lúp.
* **Kết quả mong đợi:** Trình duyệt giữ nguyên trang, không thực hiện chuyển hướng. URL trước và sau khi bấm phải giống hệt nhau.

### TC04: Tính nhất quán của Tiếng Việt (Có dấu vs Không dấu)
* **Các bước thực hiện:**
  1. Tìm kiếm từ khóa CÓ DẤU: `"son môi"`. Lấy danh sách Top 10 sản phẩm đầu tiên.
  2. Quay về trang chủ. Tìm kiếm từ khóa KHÔNG DẤU: `"son moi"`. Lấy Top 10.
  3. So sánh 2 danh sách để đếm số lượng sản phẩm trùng nhau (Intersection).
* **Kết quả mong đợi:** Tỷ lệ trùng khớp giữa 2 danh sách phải đạt ngưỡng cho phép (>= 50%). Nếu dưới mức này, thuật toán tìm kiếm đang xử lý không nhất quán.

### TC05: Chẩn đoán độ chính xác tìm kiếm (Search Relevance)
* **Các bước thực hiện:**
  1. Tìm kiếm `"sữa rửa mặt"` (có dấu) và lưu Top 10.
  2. Tìm kiếm `"sua rua mat"` (không dấu) và lưu Top 10.
  3. Sử dụng Thuật toán Word Overlap để cắt các từ khóa thành các Token rời, sau đó quét qua tên từng sản phẩm xem tên sản phẩm chứa bao nhiêu % từ khóa gốc.
* **Kết quả mong đợi:** In ra Console báo cáo chẩn đoán (Diagnostic Report) chi tiết tỷ lệ % Relevance của từng sản phẩm để xem bộ máy tìm kiếm (Search Engine) hoạt động chuẩn ở bộ từ khóa có dấu hay không dấu.

---

## 🟢 PHẦN 2: CHỨC NĂNG LỌC CỐ ĐỊNH (DETERMINISTIC FILTER)
**File thực thi:** `DeterministicFilterTest.java`

*(Các TC dưới đây đều bắt đầu từ trang tìm kiếm `"sua rua mat"`)*

### TC06: Lọc 1 bộ lọc Checkbox
* **Các bước thực hiện:** Tick chọn thương hiệu `"Cetaphil"` rồi bấm "Áp dụng".
* **Kết quả mong đợi:** Danh sách trả về chỉ hiển thị sản phẩm Cetaphil.

### TC07: Lọc 2 bộ lọc (Đa bộ lọc)
* **Các bước thực hiện:** Tick chọn `"Cetaphil"`, chờ web load, tick tiếp `"Fullsize"`, bấm Áp dụng.
* **Kết quả mong đợi:** Chỉ hiển thị sản phẩm thỏa mãn cả 2 tiêu chí.

### TC08: Lọc theo khoảng giá tiêu chuẩn
* **Các bước thực hiện:** Nhập khoảng giá từ `"500000"` đến `"600000"`, bấm Áp dụng.
* **Kết quả mong đợi:** Trả về sản phẩm có giá trong phân khúc 500k-600k.

### TC09: Lọc kết hợp (Checkbox + Khoảng giá)
* **Các bước thực hiện:** Tick chọn `"Cetaphil"`, chờ DOM ổn định, nhập Giá `"500000"` - `"600000"`, bấm Áp dụng.
* **Kết quả mong đợi:** Trả về sản phẩm Cetaphil có giá từ 500k - 600k.

### TC10: Lọc khoảng giá không hợp lệ (Kiểm tra Smart Reversal)
* **Các bước thực hiện:** Nhập cố tình giá Min lớn hơn giá Max (Ví dụ: Min=`600000`, Max=`500000`). Bấm Áp dụng.
* **Kết quả mong đợi:** Web không bị crash (Lỗi server). Hệ thống thông minh sẽ tự động đảo ngược giá lại thành 500000-600000 và hiển thị kết quả bình thường.

### TC11: Lọc khuyết giá MAX (Half-Bound Min)
* **Các bước thực hiện:** Chỉ nhập giá Min (`500000`), bỏ trống ô Max. Bấm Áp dụng.
* **Kết quả mong đợi:** Web không crash, URL hiển thị chính xác bộ lọc giá `> 500000đ`.

### TC12: Lọc khuyết giá MIN (Half-Bound Max)
* **Các bước thực hiện:** Bỏ trống ô Min, chỉ nhập giá Max (`500000`). Bấm Áp dụng.
* **Kết quả mong đợi:** Web không crash, URL hiển thị chính xác bộ lọc giá `< 500000đ`.

---

## 🟢 PHẦN 3: KIỂM THỬ LỌC NGẪU NHIÊN & STRESS TEST (RANDOM FILTER)
**File thực thi:** `RandomFilterTest.java`

*(Các TC dưới đây đều bắt đầu từ trang tìm kiếm `"sua rua mat"`)*

### TC13: Lọc ngẫu nhiên Checkbox
* **Các bước thực hiện:** Bot tự động lấy toàn bộ danh sách Filter, random chọn 1 đến 2 bộ lọc bất kỳ để tick. Bấm Áp dụng.
* **Kết quả mong đợi:** Web hiển thị số lượng sản phẩm không bị crash.

### TC14: Lọc ngẫu nhiên Khoảng giá
* **Các bước thực hiện:** Thuật toán tự sinh một mức giá Min (0-400k) và Max (lớn hơn Min 50k đến 500k). Điền vào bộ lọc.
* **Kết quả mong đợi:** Giao diện tính toán chính xác tổng sản phẩm.

### TC15: Monkey Testing (Lặp 3 vòng kết hợp)
* **Các bước thực hiện:** Chạy 3 vòng lặp liên tiếp. Ở mỗi vòng: Bốc ngẫu nhiên cả Checkbox LẪN Khoảng Giá, bấm Áp dụng. Từ vòng 2 trở đi, trình duyệt tự động Hard Reset về trang chủ để làm sạch rác DOM.
* **Kết quả mong đợi:** Stress test thành công, web không bị kẹt hay treo UI (như lỗi mất Sidebar).

---

## 🟢 PHẦN 4: QUẢN LÝ GIỎ HÀNG (CART MANAGEMENT)
**File thực thi:** `CartManagementTest.java`

### TC16: Tăng số lượng sản phẩm trong giỏ
* **Các bước thực hiện:** Vào Giỏ hàng, lưu Tổng Tiền và Số Lượng cũ. Bấm nút `Mũi tên Lên (Arrow Up)` để tăng số lượng. Chờ web đồng bộ lại giá.
* **Kết quả mong đợi:** Số lượng tăng đúng 1 đơn vị, Tổng Tiền phải TĂNG lên so với lúc trước.

### TC17: Giảm số lượng sản phẩm trong giỏ
* **Các bước thực hiện:** Tương tự TC16, bấm nút `Mũi tên Xuống` (Bỏ qua test này an toàn nếu số lượng đang là 1 vì không thể giảm về 0 bằng nút này).
* **Kết quả mong đợi:** Số lượng giảm 1 đơn vị, Tổng Tiền phải GIẢM xuống tương ứng.

### TC18: Xóa 1 sản phẩm khỏi giỏ
* **Các bước thực hiện:** Bấm nút "Xóa" ở sản phẩm đầu tiên.
* **Kết quả mong đợi:** Tổng số loại hàng hóa trong giỏ giảm đi 1 (hoặc về 0).

### TC19: Kiểm tra trạng thái Giỏ Hàng Trống
* **Các bước thực hiện:** Khi giỏ hàng đang có 0 sản phẩm, xác minh giao diện.
* **Kết quả mong đợi:** Giao diện có thông báo "Giỏ hàng trống" và kiểm chứng bảo mật: Không được tồn tại bất cứ nút "Xóa" tàng hình nào trên DOM.

### TC20: Xóa sạch toàn bộ giỏ hàng
* **Các bước thực hiện:** Lấy số lượng giỏ hàng. Tạo một vòng lặp liên tục bấm nút xóa món hàng ở dòng đầu tiên (chặn tối đa 10 vòng để tránh loop vô tận).
* **Kết quả mong đợi:** Xóa sạch mọi sản phẩm. Hiện thông báo giỏ hàng trống.

---

## 🟢 PHẦN 5: CHỨC NĂNG THÊM VÀO GIỎ HÀNG (ADD TO CART)
**File thực thi:** `AddToCartTest.java`

*(Các TC dưới đây đều bắt đầu từ trang tìm kiếm `"sua rua mat"`)*

### TC21: Thêm 1 sản phẩm vào giỏ
* **Các bước thực hiện:** Click sản phẩm đầu tiên vào trang chi tiết, bấm "Thêm vào giỏ hàng".
* **Kết quả mong đợi:** Báo thành công.

### TC22: Thêm 1 sản phẩm nhiều lần (Tăng số lượng)
* **Các bước thực hiện:** Click sản phẩm số 2. Bấm nút `[+]` 2 lần để tăng số lượng hiển thị thành 3. Bấm "Thêm vào giỏ".
* **Kết quả mong đợi:** Hiện popup báo đã thêm thành công số lượng tương ứng.

### TC23: Kiểm tra an toàn bảo mật (Thêm hàng HẾT HÀNG)
* **Các bước thực hiện:** 
  1. Quét duyệt tối đa 5 sản phẩm đầu danh sách để truy lùng món đồ có mác `"Hết hàng"`.
  2. Nếu tìm thấy, cố gắng "Tấn công" bằng cách bấm vào nút "Thêm vào giỏ".
* **Kết quả mong đợi:** 
  - Nút thêm bị ẩn/disable không bấm được. 
  - HOẶC nếu web cho phép bấm, tuyệt đối không được hiện Popup "Thêm thành công" (Bị chặn bởi Backend).

### TC24: Thêm nhiều sản phẩm khác nhau vào giỏ
* **Các bước thực hiện:** 
  1. Duyệt lần lượt các sản phẩm trên danh sách. 
  2. Nếu vào trang chi tiết thấy "Hết hàng" -> Back lại bỏ qua. 
  3. Nếu "Còn hàng" -> Thêm vào giỏ, chờ thông báo, rồi Back lại tìm sản phẩm tiếp theo.
  4. Lặp đến khi thêm đủ `2 sản phẩm khác nhau` thành công.
* **Kết quả mong đợi:** In ra log báo cáo quá trình mua hàng sỉ, những món nào thêm được và những món nào xui xẻo hết hàng bị loại.
