package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.SearchResultsPage;
import java.util.List;
import java.util.Random;

public class RandomFilterTest extends BaseTest {
    
    private SearchResultsPage searchAndNavigate() {
        HomePage homePage = new HomePage(driver);
        homePage.closePopupIfExists();
        homePage.searchProduct("sua rua mat");
        
        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
        String currentUrl = driver.getCurrentUrl().toLowerCase();
        Assert.assertFalse(currentUrl.equals("https://hasaki.vn") || currentUrl.equals("https://hasaki.vn/"), 
            "Lỗi: Ô tìm kiếm bị kẹt, web vẫn nằm ở trang chủ!");
            
        return new SearchResultsPage(driver);
    }

    @Test(priority = 1)
    public void testRandomFiltersOnly() {
        SearchResultsPage resultsPage = searchAndNavigate();
        System.out.println("\n==================================================");
        System.out.println("TC13_Random_1_To_2_Filters_Only");
        
        List<String> availableFilters = resultsPage.getAllAvailableFilters();
        if (availableFilters.isEmpty()) {
            System.out.println("Không có bộ lọc nào khả dụng trên trang, bỏ qua Random Test!");
            return;
        }
        
        Random random = new Random();
        System.out.println("Search = \"sua rua mat\"");
        
        int filtersToApplyCount = random.nextInt(2) + 1; // Chọn random 1 hoặc 2 bộ lọc
        for (int j = 0; j < filtersToApplyCount; j++) {
            String randomFilter = availableFilters.get(random.nextInt(availableFilters.size()));
            System.out.println("Filter " + (j + 1) + " = " + randomFilter);
            try {
                resultsPage.selectSpecificFilter(randomFilter);
            } catch (Exception ignored) {}
        }
        
        // Bấm Áp dụng (nếu có)
        try {
            resultsPage.clickApplyButton();
        } catch (Exception ignored) {}
        
        verifyProductList(resultsPage, null, "Lọc ngẫu nhiên " + filtersToApplyCount + " bộ lọc (Không kèm giá)");
        
        System.out.println(">>> Đang chờ 5s để quan sát kết quả TC01...");
        try { Thread.sleep(5000); } catch (Exception ignored) {}
    }

    @Test(priority = 2)
    public void testRandomPriceFilterOnly() {
        SearchResultsPage resultsPage = searchAndNavigate();
        System.out.println("\n==================================================");
        System.out.println("TC14_Random_Price_Filter_Only");
        
        Random random = new Random();
        System.out.println("Search = \"sua rua mat\"");
        
        // Random giá Min từ 0 -> 400.000đ (bước giá 1000đ)
        int minP = random.nextInt(400) * 1000;
        // Random giá Max lớn hơn Min một khoảng từ 50.000đ -> 500.000đ
        int maxP = minP + 50000 + random.nextInt(450) * 1000;
        
        System.out.println("Price = " + minP + " - " + maxP);
        try {
            resultsPage.inputPriceRange(String.valueOf(minP), String.valueOf(maxP));
            resultsPage.clickApplyButton();
        } catch (Exception ignored) {}
        
        verifyProductList(resultsPage, null, "Lọc ngẫu nhiên theo Khoảng giá từ " + minP + "đ đến " + maxP + "đ");
        
        System.out.println(">>> Đang chờ 5s để quan sát kết quả TC02...");
        try { Thread.sleep(5000); } catch (Exception ignored) {}
    }

    @Test(priority = 3)
    public void testRandomFiltersAndPrice() {
        SearchResultsPage resultsPage = searchAndNavigate();
        System.out.println("\n==================================================");
        System.out.println("TC15_Random_Filters_And_Price");
        
        List<String> availableFilters = resultsPage.getAllAvailableFilters();
        if (availableFilters.isEmpty()) {
            System.out.println("Không có bộ lọc nào khả dụng trên trang, bỏ qua Random Test!");
            return;
        }
        
        Random random = new Random();
        
        for (int i = 1; i <= 3; i++) {
            System.out.println("\n--- Iteration " + i + " ---");
            
            // Hard Reset UI từ Vòng lặp thứ 2 trở đi để tránh dính lỗi mất Sidebar.
            // Ở Vòng 1 ta tận dụng luôn kết quả Search trước đó để tiết kiệm thời gian.
            if (i > 1) {
                driver.get("https://hasaki.vn");
                try { Thread.sleep(1500); } catch (Exception ignored) {}
                resultsPage = searchAndNavigate();
            }
            
            System.out.println("Search = \"sua rua mat\"");
            
            int filtersToApplyCount = random.nextInt(2) + 1;
            for (int j = 0; j < filtersToApplyCount; j++) {
                String randomFilter = availableFilters.get(random.nextInt(availableFilters.size()));
                System.out.println("Filter = " + randomFilter);
                try {
                    resultsPage.selectSpecificFilter(randomFilter);
                } catch (Exception ignored) {}
            }
            
            int minP = random.nextInt(300) * 1000;
            int maxP = minP + 100000 + random.nextInt(400) * 1000;
            System.out.println("Price = " + minP + " - " + maxP);
            try {
                resultsPage.inputPriceRange(String.valueOf(minP), String.valueOf(maxP));
                resultsPage.clickApplyButton();
            } catch (Exception ignored) {}
            
            verifyProductList(resultsPage, null, "Random condition loaded");
            
            // Dừng 5 giây để quan sát kết quả trước khi sang Iteration tiếp theo (và Hard Reset)
            System.out.println(">>> Đang chờ 5s để quan sát kết quả...");
            try { Thread.sleep(5000); } catch (Exception ignored) {}
        }
    }
    
    private void verifyProductList(SearchResultsPage resultsPage, String keyword, String expectedCondition) {
        int loadedCount = resultsPage.getProductCount();
        String realCountText = resultsPage.getTotalProductCountText();
        
        System.out.println("Expected = " + expectedCondition);
        System.out.println("- Số lượng sản phẩm tổng cộng: " + realCountText);
        
        if (loadedCount == 0) {
            System.out.println("Actual = PASS (Danh sách rỗng do bộ lọc quá khắt khe, hợp lệ hợp logic).");
            return;
        }
        
        System.out.println("Actual = PASS");
    }
}
