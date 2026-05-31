package utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

public class ExcelHelpers {
    private static Workbook excelWBook;
    private static Sheet excelWSheet;
    private static Cell cell;
    private static Row row;
    private static String excelFilePath;

    // Thiết lập kết nối đến file Excel
    public static void setExcelFile(String path, String sheetName) {
        try {
            excelFilePath = path;
            File file = new File(path);
            
            // Nếu file chưa tồn tại, tự động sinh ra file mẫu Automation_Data.xlsx
            if (!file.exists()) {
                file.getParentFile().mkdirs(); // Tạo thư mục nếu chưa có
                Workbook newWorkbook = new XSSFWorkbook();
                
                // --- Tạo Sheet 1: SearchData ---
                Sheet searchSheet = newWorkbook.createSheet("SearchData");
                Row searchHeader = searchSheet.createRow(0);
                searchHeader.createCell(0).setCellValue("TC_ID");
                searchHeader.createCell(1).setCellValue("Test_Method");
                searchHeader.createCell(2).setCellValue("Test_Name");
                searchHeader.createCell(3).setCellValue("Keyword_1");
                searchHeader.createCell(4).setCellValue("Keyword_2");
                searchHeader.createCell(5).setCellValue("Result");
                
                Row s1 = searchSheet.createRow(1);
                s1.createCell(0).setCellValue("TC01");
                s1.createCell(1).setCellValue("testSearchWithValidKeyword");
                s1.createCell(2).setCellValue("Tìm kiếm với từ khóa hợp lệ");
                s1.createCell(3).setCellValue("kem ch\u00F4\u0301ng n\u0103\u0301ng"); // Unicode tổ hợp (kem chống nắng)
                
                Row s2 = searchSheet.createRow(2);
                s2.createCell(0).setCellValue("TC01");
                s2.createCell(1).setCellValue("testSearchWithValidKeyword");
                s2.createCell(2).setCellValue("Tìm kiếm với từ khóa hợp lệ");
                s2.createCell(3).setCellValue("son môi");
                
                Row s3 = searchSheet.createRow(3);
                s3.createCell(0).setCellValue("TC02");
                s3.createCell(1).setCellValue("testSearchInvalidProduct");
                s3.createCell(2).setCellValue("Tìm kiếm với từ khóa vô nghĩa");
                s3.createCell(3).setCellValue("xammm@");

                Row s4 = searchSheet.createRow(4);
                s4.createCell(0).setCellValue("TC02");
                s4.createCell(1).setCellValue("testSearchInvalidProduct");
                s4.createCell(2).setCellValue("Tìm kiếm với từ khóa chứa ký tự đặc biệt");
                s4.createCell(3).setCellValue("<script>");
                
                Row s5 = searchSheet.createRow(5);
                s5.createCell(0).setCellValue("TC03");
                s5.createCell(1).setCellValue("testSearchEmptyKeyword");
                s5.createCell(2).setCellValue("Tìm kiếm với từ khóa rỗng (Bấm kính lúp)");
                s5.createCell(3).setCellValue(""); // Không cần từ khóa

                Row s6 = searchSheet.createRow(6);
                s6.createCell(0).setCellValue("TC04");
                s6.createCell(1).setCellValue("testSearchDiacriticsConsistency");
                s6.createCell(2).setCellValue("So sánh KQ Tiếng Việt có dấu/không dấu");
                s6.createCell(3).setCellValue("sửa rửa mặt"); // Có dấu (Unicode tổ hợp - lỗi của Hasaki)
                s6.createCell(4).setCellValue("sua rua mat"); // Không dấu
                
                Row s7 = searchSheet.createRow(7);
                s7.createCell(0).setCellValue("TC05");
                s7.createCell(1).setCellValue("testSearchRelevanceComparison");
                s7.createCell(2).setCellValue("Đo lường độ chính xác Relevance");
                s7.createCell(3).setCellValue("sửa rửa mặt"); // Có dấu (Unicode tổ hợp)
                s7.createCell(4).setCellValue("sua rua mat"); // Không dấu

                // --- Tạo Sheet 2: FilterData ---
                Sheet filterSheet = newWorkbook.createSheet("FilterData");
                Row filterHeader = filterSheet.createRow(0);
                filterHeader.createCell(0).setCellValue("TC_ID");
                filterHeader.createCell(1).setCellValue("Test_Method");
                filterHeader.createCell(2).setCellValue("Test_Name");
                filterHeader.createCell(3).setCellValue("Brand");
                filterHeader.createCell(4).setCellValue("MinPrice");
                filterHeader.createCell(5).setCellValue("MaxPrice");
                filterHeader.createCell(6).setCellValue("Result");
                
                Row f1 = filterSheet.createRow(1);
                f1.createCell(0).setCellValue("TC06");
                f1.createCell(1).setCellValue("testFilterOneBrand");
                f1.createCell(2).setCellValue("Lọc theo 1 hãng sản xuất");
                f1.createCell(3).setCellValue("Cetaphil");
                f1.createCell(4).setCellValue("");
                f1.createCell(5).setCellValue("");
                
                Row f2 = filterSheet.createRow(2);
                f2.createCell(0).setCellValue("TC07"); // Multi-checkbox
                f2.createCell(1).setCellValue("testFilterMultipleBrands");
                f2.createCell(2).setCellValue("Lọc theo nhiều hãng sản xuất");
                f2.createCell(3).setCellValue("Cetaphil, Fullsize");
                f2.createCell(4).setCellValue("");
                f2.createCell(5).setCellValue("");
                
                Row f3 = filterSheet.createRow(3);
                f3.createCell(0).setCellValue("TC08");
                f3.createCell(1).setCellValue("testFilterPriceRange");
                f3.createCell(2).setCellValue("Lọc theo khoảng giá hợp lệ");
                f3.createCell(3).setCellValue(""); // Bỏ trống hãng
                f3.createCell(4).setCellValue("500000");
                f3.createCell(5).setCellValue("600000");

                Row f4 = filterSheet.createRow(4);
                f4.createCell(0).setCellValue("TC09"); // Kết hợp
                f4.createCell(1).setCellValue("testFilterBrandAndPrice");
                f4.createCell(2).setCellValue("Lọc kết hợp Hãng và Giá");
                f4.createCell(3).setCellValue("La Roche-Posay");
                f4.createCell(4).setCellValue("300000");
                f4.createCell(5).setCellValue("800000");

                Row f5 = filterSheet.createRow(5);
                f5.createCell(0).setCellValue("TC10");
                f5.createCell(1).setCellValue("testFilterReversedPrice");
                f5.createCell(2).setCellValue("Lọc khoảng giá đảo ngược (Min > Max)");
                f5.createCell(3).setCellValue("");
                f5.createCell(4).setCellValue("600000");
                f5.createCell(5).setCellValue("500000"); // Đảo ngược giá

                Row f6 = filterSheet.createRow(6);
                f6.createCell(0).setCellValue("TC11");
                f6.createCell(1).setCellValue("testFilterMissingMaxPrice");
                f6.createCell(2).setCellValue("Lọc khuyết giá Max (Half-bound)");
                f6.createCell(3).setCellValue("");
                f6.createCell(4).setCellValue("500000");
                f6.createCell(5).setCellValue(""); // Khuyết Max

                Row f7 = filterSheet.createRow(7);
                f7.createCell(0).setCellValue("TC12");
                f7.createCell(1).setCellValue("testFilterMissingMinPrice");
                f7.createCell(2).setCellValue("Lọc khuyết giá Min (Half-bound)");
                f7.createCell(3).setCellValue("");
                f7.createCell(4).setCellValue(""); // Khuyết Min
                f7.createCell(5).setCellValue("500000");

                FileOutputStream fileOut = new FileOutputStream(path);
                newWorkbook.write(fileOut);
                fileOut.flush();
                fileOut.close();
                System.out.println(">>> Đã tự động tạo file Excel tổng hợp tại: " + path);
            }
            
            FileInputStream excelFile = new FileInputStream(path);
            excelWBook = WorkbookFactory.create(excelFile);
            excelWSheet = excelWBook.getSheet(sheetName);
            if (excelWSheet == null) {
                throw new RuntimeException("Không tìm thấy Sheet có tên: " + sheetName);
            }
        } catch (Exception e) {
            System.err.println("Lỗi khi khởi tạo file Excel: " + e.getMessage());
        }
    }

    // Lấy dữ liệu từ một ô cụ thể
    public static String getCellData(int rowNum, int colNum) {
        try {
            row = excelWSheet.getRow(rowNum);
            if (row == null) return "";
            
            cell = row.getCell(colNum);
            if (cell == null) return "";
            
            if (cell.getCellType() == CellType.STRING) {
                return cell.getStringCellValue();
            } else if (cell.getCellType() == CellType.NUMERIC) {
                // Ép kiểu số nguyên nếu cần
                double val = cell.getNumericCellValue();
                if (val == Math.floor(val)) {
                    return String.valueOf((long) val);
                }
                return String.valueOf(val);
            }
            return "";
        } catch (Exception e) {
            return "";
        }
    }

    // Lấy tổng số hàng đang có dữ liệu trong Sheet
    public static int getRowCount() {
        if (excelWSheet == null) return 0;
        return excelWSheet.getLastRowNum();
    }

    // Ghi kết quả ngược lại vào file Excel
    public static void setCellData(String result, int rowNum, int colNum) {
        try {
            row = excelWSheet.getRow(rowNum);
            if (row == null) {
                row = excelWSheet.createRow(rowNum);
            }
            cell = row.getCell(colNum);
            if (cell == null) {
                cell = row.createCell(colNum);
            }
            cell.setCellValue(result);

            // Tùy chọn: Định dạng màu chữ cho kết quả
            CellStyle style = excelWBook.createCellStyle();
            Font font = excelWBook.createFont();
            if ("PASS".equalsIgnoreCase(result)) {
                font.setColor(IndexedColors.GREEN.getIndex());
            } else if ("FAIL".equalsIgnoreCase(result)) {
                font.setColor(IndexedColors.RED.getIndex());
            }
            font.setBold(true);
            style.setFont(font);
            cell.setCellStyle(style);

            // Mở luồng ghi file
            FileOutputStream fileOut = new FileOutputStream(excelFilePath);
            excelWBook.write(fileOut);
            fileOut.flush();
            fileOut.close();
            
            // Re-open input stream to keep the workbook active for next writes
            FileInputStream excelFile = new FileInputStream(excelFilePath);
            excelWBook = WorkbookFactory.create(excelFile);
            excelWSheet = excelWBook.getSheet(excelWSheet.getSheetName());
            
        } catch (Exception e) {
            System.err.println("Lỗi GHI file Excel (Có thể file đang bị mở bởi phần mềm khác): " + e.getMessage());
        }
    }
}
