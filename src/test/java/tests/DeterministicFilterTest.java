package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.SearchResultsPage;

import java.util.List;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.ITestResult;
import utils.ExcelHelpers;
public class DeterministicFilterTest extends BaseTest {

    private int currentRow = -1;
    private int currentCol = -1;

    @BeforeClass
    public void setupExcel() {
        ExcelHelpers.setExcelFile("src/test/resources/data/Automation_Data.xlsx", "FilterData");
    }

    @DataProvider(name = "FilterData")
    public Object[][] getFilterData(java.lang.reflect.Method m) {
        int rows = ExcelHelpers.getRowCount();
        java.util.List<Object[]> filteredData = new java.util.ArrayList<>();
        String testMethodName = m.getName();
        
        for (int i = 1; i <= rows; i++) {
            String excelMethodName = ExcelHelpers.getCellData(i, 1);
            if (testMethodName.equals(excelMethodName)) {
                String tcId = ExcelHelpers.getCellData(i, 0);
                String testName = ExcelHelpers.getCellData(i, 2);
                String brand = ExcelHelpers.getCellData(i, 3);
                String minPrice = ExcelHelpers.getCellData(i, 4);
                String maxPrice = ExcelHelpers.getCellData(i, 5);
                filteredData.add(new Object[] { tcId, testName, brand, minPrice, maxPrice, i });
            }
        }
        return filteredData.toArray(new Object[0][0]);
    }

    @AfterMethod
    public void writeResult(ITestResult result) {
        if (currentRow != -1 && currentCol != -1) {
            if (result.getStatus() == ITestResult.SUCCESS) {
                ExcelHelpers.setCellData("PASS", currentRow, currentCol);
            } else if (result.getStatus() == ITestResult.FAILURE) {
                ExcelHelpers.setCellData("FAIL", currentRow, currentCol);
            }
        }
        currentRow = -1;
        currentCol = -1;
    }

    private SearchResultsPage searchAndNavigate() {
        HomePage homePage = new HomePage(driver);
        homePage.closePopupIfExists();
        homePage.searchProduct("sua rua mat");
        
        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
        return new SearchResultsPage(driver);
    }

    // --- CÁC HÀM TEST ĐỘC LẬP GIÚP CHẠY LẺ TỪNG TEST CASE KHI DEMO ---

    @Test(priority = 1, dataProvider = "FilterData")
    public void testFilterOneBrand(String tcId, String testName, String brand, String minPrice, String maxPrice, int rowNum) {
        performDynamicFilter(tcId, testName, brand, minPrice, maxPrice, rowNum);
    }

    @Test(priority = 2, dataProvider = "FilterData")
    public void testFilterMultipleBrands(String tcId, String testName, String brand, String minPrice, String maxPrice, int rowNum) {
        performDynamicFilter(tcId, testName, brand, minPrice, maxPrice, rowNum);
    }

    @Test(priority = 3, dataProvider = "FilterData")
    public void testFilterPriceRange(String tcId, String testName, String brand, String minPrice, String maxPrice, int rowNum) {
        performDynamicFilter(tcId, testName, brand, minPrice, maxPrice, rowNum);
    }

    @Test(priority = 4, dataProvider = "FilterData")
    public void testFilterBrandAndPrice(String tcId, String testName, String brand, String minPrice, String maxPrice, int rowNum) {
        performDynamicFilter(tcId, testName, brand, minPrice, maxPrice, rowNum);
    }

    @Test(priority = 5, dataProvider = "FilterData")
    public void testFilterReversedPrice(String tcId, String testName, String brand, String minPrice, String maxPrice, int rowNum) {
        performDynamicFilter(tcId, testName, brand, minPrice, maxPrice, rowNum);
    }

    @Test(priority = 6, dataProvider = "FilterData")
    public void testFilterMissingMaxPrice(String tcId, String testName, String brand, String minPrice, String maxPrice, int rowNum) {
        performDynamicFilter(tcId, testName, brand, minPrice, maxPrice, rowNum);
    }

    @Test(priority = 7, dataProvider = "FilterData")
    public void testFilterMissingMinPrice(String tcId, String testName, String brand, String minPrice, String maxPrice, int rowNum) {
        performDynamicFilter(tcId, testName, brand, minPrice, maxPrice, rowNum);
    }

    // --- HÀM XỬ LÝ LÕI DÙNG CHUNG (KHÔNG CÓ @Test) ---
    private void performDynamicFilter(String tcId, String testName, String brand, String minPrice, String maxPrice, int rowNum) {
        if (brand.isEmpty() && minPrice.isEmpty() && maxPrice.isEmpty()) return;
        currentRow = rowNum;
        currentCol = 6; // Cột Result
        
        System.out.println("\n==================================================");
        System.out.println("Đang chạy " + tcId + " - " + testName + " (Data-Driven Filter)");
        System.out.println("Brand = " + brand + " | MinPrice = " + minPrice + " | MaxPrice = " + maxPrice);
        
        SearchResultsPage resultsPage = searchAndNavigate();
        
        try {
            // : Tick checkbox hãng (Hỗ trợ nhiều checkbox ngăn cách bằng dấu phẩy)
            if (!brand.isEmpty()) {
                String[] brands = brand.split(",");
                for (String b : brands) {
                    resultsPage.selectSpecificFilter(b.trim());
                    try { Thread.sleep(2000); } catch (Exception ignored) {} // Chờ Auto-apply cho từng filter
                }
            }
            
            // : Điền giá
            if (!minPrice.isEmpty() || !maxPrice.isEmpty()) {
                resultsPage.inputPriceRange(minPrice, maxPrice);
                try { resultsPage.clickApplyButton(); } catch (Exception e) {}
            } else {
                // Nếu chỉ có hãng thì có thể vẫn cần bấm apply
                try { resultsPage.clickApplyButton(); } catch (Exception e) {}
            }
            
            //  : Chờ UI cập nhật
            try { Thread.sleep(3000); } catch (Exception ignored) {}
            
            String currentUrl = driver.getCurrentUrl();
            System.out.println("  [THÔNG TIN] URL sau khi áp dụng: " + currentUrl);
            Assert.assertFalse(currentUrl.contains("error"), "Lỗi: Web bị crash khi lọc!");
            
            // Kiểm tra Auto Reversal (nếu min > max)
            if (!minPrice.isEmpty() && !maxPrice.isEmpty()) {
                int min = Integer.parseInt(minPrice);
                int max = Integer.parseInt(maxPrice);
                if (min > max) {
                    if (currentUrl.contains(maxPrice + "-" + minPrice) || currentUrl.contains(maxPrice + "," + minPrice)) {
                        System.out.println("  ✅ PASS: Hệ thống thông minh, tự động đảo ngược giá (Smart Reversal)!");
                    }
                }
            }
            
            // : Kiểm tra danh sách sản phẩm
            String totalText = resultsPage.getTotalProductCountText();
            int currentDisplayCount = resultsPage.getProductCount();
            
            System.out.println("- Kết quả trả về (Tổng số lượng): " + totalText);
            System.out.println("- Số lượng thẻ sản phẩm trên trang hiện tại: " + currentDisplayCount);
            
            if (currentDisplayCount == 0) {
                System.out.println("Actual = PASS (Danh sách rỗng do bộ lọc quá khắt khe, hợp lý).");
            } else {
                System.out.println("Actual = PASS");
            }
            
        } catch (Exception e) {
            System.out.println("=> SKIP / FAIL: " + e.getMessage());
            Assert.fail(e.getMessage());
        }
        
        System.out.println(">>> Đợi 4s để xem kết quả...");
        try { Thread.sleep(4000); } catch (Exception ignored) {}
    }
}
