import openpyxl
from openpyxl.styles import PatternFill, Font, Border, Side, Alignment

def create_excel():
    wb = openpyxl.Workbook()
    ws = wb.active
    ws.title = "Test Cases"

    # Define headers
    headers = ["No", "REQ", "Test case name", "Pre_condition", "Test Case Procedure", "Expected Output", "Test status", "", ""]
    ws.append(headers)

    # Styling for header
    header_fill = PatternFill(start_color="F2F2F2", end_color="F2F2F2", fill_type="solid")
    header_font = Font(bold=True)
    border_style = Side(border_style="thin", color="000000")
    border = Border(top=border_style, bottom=border_style, left=border_style, right=border_style)
    alignment = Alignment(vertical='top', wrap_text=True)

    for col_num, cell in enumerate(ws[1], 1):
        cell.fill = header_fill
        cell.font = header_font
        cell.border = border
        cell.alignment = alignment

    # Data from Markdown
    data = [
        # Search
        [1, "Search", "TC01: Tìm kiếm từ khóa hợp lệ", "Đang ở trang chủ", "1. Mở trang chủ, đóng popup nếu có.\n2. Nhập từ khóa \"kem chống nắng\" vào ô tìm kiếm và bấm ENTER.\n3. Đợi trình duyệt tải trang kết quả.", "Giao diện load được danh sách sản phẩm (Số lượng hiển thị > 0) và trình duyệt chuyển hướng khỏi trang chủ thành công.", "PASS"],
        [2, "Search", "TC02: Tìm kiếm từ khóa không có nghĩa", "Đang ở trang chủ", "1. Nhập từ khóa \"xammm@\" vào ô tìm kiếm và bấm tìm kiếm.", "Giao diện hiển thị thông báo \"Không tìm thấy sản phẩm\" HOẶC danh sách rỗng (0 kết quả). Web xử lý đúng chuẩn khi nhận từ khóa rác.", "PASS"],
        [3, "Search", "TC03: Tìm kiếm rỗng (Chỉ bấm kính lúp)", "Đang ở trang chủ", "1. Lưu lại URL hiện tại.\n2. Bỏ trống ô tìm kiếm, dùng Javascript để click ép buộc vào nút kính lúp.", "Trình duyệt giữ nguyên trang, không thực hiện chuyển hướng. URL trước và sau khi bấm phải giống hệt nhau.", "PASS"],
        [4, "Search", "TC04: Tính nhất quán của Tiếng Việt", "Đang ở trang chủ", "1. Tìm kiếm từ khóa CÓ DẤU: \"son môi\". Lấy danh sách Top 10.\n2. Quay về trang chủ. Tìm kiếm từ khóa KHÔNG DẤU: \"son moi\". Lấy Top 10.\n3. So sánh 2 danh sách.", "Tỷ lệ trùng khớp giữa 2 danh sách phải đạt ngưỡng cho phép (>= 50%).", "PASS"],
        [5, "Search", "TC05: Chẩn đoán độ chính xác tìm kiếm", "Đang ở trang chủ", "1. Tìm kiếm \"sữa rửa mặt\" (có dấu).\n2. Tìm kiếm \"sua rua mat\" (không dấu).\n3. So sánh kết quả bằng thuật toán Word Overlap.", "In ra Console báo cáo chẩn đoán chi tiết tỷ lệ % Relevance của từng sản phẩm.", "PASS"],
        
        # Filter
        [6, "Filter", "TC06: Lọc 1 bộ lọc Checkbox", "Đang ở trang KQ tìm kiếm", "1. Tick chọn thương hiệu \"Cetaphil\" rồi bấm \"Áp dụng\".", "Danh sách trả về chỉ hiển thị sản phẩm Cetaphil.", "PASS"],
        [7, "Filter", "TC07: Lọc 2 bộ lọc (Đa bộ lọc)", "Đang ở trang KQ tìm kiếm", "1. Tick chọn \"Cetaphil\", chờ web load.\n2. Tick tiếp \"Fullsize\", bấm Áp dụng.", "Chỉ hiển thị sản phẩm thỏa mãn cả 2 tiêu chí.", "PASS"],
        [8, "Filter", "TC08: Lọc theo khoảng giá tiêu chuẩn", "Đang ở trang KQ tìm kiếm", "1. Nhập khoảng giá từ \"500000\" đến \"600000\", bấm Áp dụng.", "Trả về sản phẩm có giá trong phân khúc 500k-600k.", "PASS"],
        [9, "Filter", "TC09: Lọc kết hợp (Checkbox + Khoảng giá)", "Đang ở trang KQ tìm kiếm", "1. Tick chọn \"Cetaphil\".\n2. Nhập Giá \"500000\" - \"600000\", bấm Áp dụng.", "Trả về sản phẩm Cetaphil có giá từ 500k - 600k.", "PASS"],
        [10, "Filter", "TC10: Lọc khoảng giá không hợp lệ", "Đang ở trang KQ tìm kiếm", "1. Nhập cố tình giá Min lớn hơn giá Max (Ví dụ: Min=600000, Max=500000). Bấm Áp dụng.", "Web không bị crash. Tự động đảo ngược giá lại thành 500000-600000 và hiển thị kết quả.", "PASS"],
        [11, "Filter", "TC11: Lọc khuyết giá MAX (Half-Bound Min)", "Đang ở trang KQ tìm kiếm", "1. Chỉ nhập giá Min (500000), bỏ trống ô Max. Bấm Áp dụng.", "Web không crash, URL hiển thị chính xác bộ lọc giá > 500000đ.", "PASS"],
        [12, "Filter", "TC12: Lọc khuyết giá MIN (Half-Bound Max)", "Đang ở trang KQ tìm kiếm", "1. Bỏ trống ô Min, chỉ nhập giá Max (500000). Bấm Áp dụng.", "Web không crash, URL hiển thị chính xác bộ lọc giá < 500000đ.", "PASS"],
        [13, "Filter", "TC13: Lọc ngẫu nhiên Checkbox", "Đang ở trang KQ tìm kiếm", "1. Lấy toàn bộ danh sách Filter.\n2. Random chọn 1 đến 2 bộ lọc bất kỳ để tick. Bấm Áp dụng.", "Web hiển thị số lượng sản phẩm không bị crash.", "PASS"],
        [14, "Filter", "TC14: Lọc ngẫu nhiên Khoảng giá", "Đang ở trang KQ tìm kiếm", "1. Thuật toán tự sinh mức giá Min và Max.\n2. Điền vào bộ lọc và Áp dụng.", "Giao diện tính toán chính xác tổng sản phẩm.", "PASS"],
        [15, "Filter", "TC15: Monkey Testing (Lặp 3 vòng kết hợp)", "Đang ở trang KQ tìm kiếm", "1. Chạy 3 vòng lặp. Ở mỗi vòng: Bốc ngẫu nhiên cả Checkbox LẪN Khoảng Giá, bấm Áp dụng.\n2. Từ vòng 2, tự động Reset về trang chủ.", "Stress test thành công, web không bị kẹt hay treo UI.", "PASS"],
        
        # Cart
        [16, "Cart", "TC16: Tăng số lượng sản phẩm trong giỏ", "Đang ở giỏ hàng", "1. Lưu Tổng Tiền và Số Lượng cũ.\n2. Bấm nút Mũi tên Lên để tăng số lượng. Chờ web đồng bộ lại giá.", "Số lượng tăng đúng 1 đơn vị, Tổng Tiền phải TĂNG lên.", "PASS"],
        [17, "Cart", "TC17: Giảm số lượng sản phẩm trong giỏ", "Đang ở giỏ hàng", "1. Bấm nút Mũi tên Xuống để giảm số lượng.", "Số lượng giảm 1 đơn vị, Tổng Tiền phải GIẢM xuống.", "PASS"],
        [18, "Cart", "TC18: Xóa 1 sản phẩm khỏi giỏ", "Đang ở giỏ hàng", "1. Bấm nút \"Xóa\" ở sản phẩm đầu tiên.", "Tổng số loại hàng hóa trong giỏ giảm đi 1.", "PASS"],
        [19, "Cart", "TC19: Kiểm tra trạng thái Giỏ Hàng Trống", "Đang ở giỏ hàng (Trống)", "1. Xác minh giao diện khi giỏ hàng trống.", "Hiện \"Giỏ hàng trống\", Không được tồn tại nút \"Xóa\" tàng hình.", "PASS"],
        [20, "Cart", "TC20: Xóa sạch toàn bộ giỏ hàng", "Đang ở giỏ hàng", "1. Tạo vòng lặp liên tục bấm nút xóa món hàng ở dòng đầu tiên đến khi hết.", "Xóa sạch mọi sản phẩm. Hiện thông báo giỏ hàng trống.", "PASS"],

        # Add to Cart
        [21, "Add to Cart", "TC21: Thêm 1 sản phẩm vào giỏ", "Đang ở trang KQ tìm kiếm", "1. Click sản phẩm đầu tiên vào trang chi tiết.\n2. Bấm \"Thêm vào giỏ hàng\".", "Báo thành công.", "PASS"],
        [22, "Add to Cart", "TC22: Thêm 1 sản phẩm nhiều lần", "Đang ở trang KQ tìm kiếm", "1. Click sản phẩm số 2.\n2. Bấm nút [+] 2 lần để tăng số lượng lên 3.\n3. Bấm \"Thêm vào giỏ\".", "Hiện popup báo đã thêm thành công số lượng tương ứng.", "PASS"],
        [23, "Add to Cart", "TC23: Thêm hàng HẾT HÀNG", "Đang ở trang KQ tìm kiếm", "1. Quét duyệt tối đa 5 sản phẩm đầu danh sách tìm món \"Hết hàng\".\n2. Bấm vào nút \"Thêm vào giỏ\".", "Nút thêm bị ẩn/disable HOẶC không hiện Popup \"Thêm thành công\".", "PASS"],
        [24, "Add to Cart", "TC24: Thêm nhiều sản phẩm vào giỏ", "Đang ở trang KQ tìm kiếm", "1. Lặp duyệt qua các sản phẩm: \"Còn hàng\" thì thêm vào giỏ, \"Hết hàng\" thì bỏ qua.\n2. Lặp đến khi thêm đủ 2 sản phẩm khác nhau.", "In ra log báo cáo những món nào thêm được và món nào bị loại.", "PASS"],
    ]

    pass_fill = PatternFill(start_color="C6EFCE", end_color="C6EFCE", fill_type="solid")
    pass_font = Font(color="006100")

    for row_idx, row_data in enumerate(data, 2):
        for col_idx, cell_value in enumerate(row_data, 1):
            cell = ws.cell(row=row_idx, column=col_idx, value=cell_value)
            cell.border = border
            cell.alignment = alignment
            if col_idx == 7 and cell_value == "PASS": # Test status column
                cell.fill = pass_fill
                cell.font = pass_font

    # Set column widths
    column_widths = {
        'A': 5,
        'B': 12,
        'C': 35,
        'D': 25,
        'E': 45,
        'F': 45,
        'G': 15,
        'H': 10,
        'I': 10
    }
    for col, width in column_widths.items():
        ws.column_dimensions[col].width = width

    wb.save("Test_Cases_Hasaki.xlsx")
    print("Excel file 'Test_Cases_Hasaki.xlsx' created successfully!")

if __name__ == "__main__":
    create_excel()
