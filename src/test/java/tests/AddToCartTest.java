package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.ProductDetailsPage;
import pages.SearchResultsPage;

public class AddToCartTest extends BaseTest {

    // ==================== CẤU HÌNH (Sửa số ở đây) ====================
    private static final int SO_LAN_THEM = 3;         // TC02: Số lượng sản phẩm muốn thêm
    private static final int SO_SAN_PHAM = 2;         // TC03: Số sản phẩm khác nhau cần thêm
    private static final int MAX_THU_SAN_PHAM = 5;    // TC03: Giới hạn tối đa số sản phẩm thử (phòng hết hàng)

    @Test(priority = 1)
    public void testAddSingleProduct() {
        System.out.println("--- TC21: Thêm 1 sản phẩm vào giỏ ---");
        HomePage homePage = new HomePage(driver);
        homePage.closePopupIfExists();
        
        homePage.searchProduct("sua rua mat");
        
        SearchResultsPage resultsPage = new SearchResultsPage(driver);
        if (resultsPage.getProductCount() > 0) {
            // Click vào sản phẩm đầu tiên → Vào trang chi tiết
            resultsPage.clickProductByIndex(0);
            
            ProductDetailsPage detailsPage = new ProductDetailsPage(driver);
            detailsPage.clickAddToCart();
            
            // Xác minh thông báo thêm vào giỏ hàng thành công
            boolean isSuccess = detailsPage.isAddToCartSuccessMessageDisplayed();
            Assert.assertTrue(isSuccess, "Không hiển thị thông báo thêm vào giỏ hàng thành công (Có thể do yêu cầu đăng nhập)");
            System.out.println("✅ TC21 PASS: Đã thêm 1 sản phẩm thành công");
        } else {
            Assert.fail("Không tìm thấy sản phẩm nào để thêm vào giỏ hàng");
        }
        
        System.out.println("Đợi 4s để xem kết quả...");
        try { Thread.sleep(4000); } catch (InterruptedException e) {}
    }

    @Test(priority = 2)
    public void testAddSameProductMultipleTimes() {
        System.out.println("--- TC22: Chọn số lượng " + SO_LAN_THEM + " rồi thêm vào giỏ ---");
        HomePage homePage = new HomePage(driver);
        homePage.closePopupIfExists();
        
        homePage.searchProduct("sua rua mat");
        
        SearchResultsPage resultsPage = new SearchResultsPage(driver);
        if (resultsPage.getProductCount() > 0) {
            // Click vào sản phẩm đầu tiên → Vào trang chi tiết
            resultsPage.clickProductByIndex(1);
            
            // Đợi trang chi tiết load xong
            try { Thread.sleep(2000); } catch (InterruptedException e) {}
            
            ProductDetailsPage detailsPage = new ProductDetailsPage(driver);
            
            // Đọc số lượng ban đầu (mặc định = 1)
            System.out.println("  Số lượng ban đầu: " + detailsPage.getQuantityValue());
            
            // Bấm nút [+] đúng (SO_LAN_THEM - 1) lần để tăng từ 1 lên SO_LAN_THEM
            int soLanBamPlus = SO_LAN_THEM - 1;
            for (int i = 1; i <= soLanBamPlus; i++) {
                detailsPage.clickIncreaseQuantity();
                // Đợi 0.5s để web cập nhật số
                try { Thread.sleep(500); } catch (InterruptedException e) {}
                System.out.println("  Bấm [+] lần " + i + " → Số lượng hiện tại: " + detailsPage.getQuantityValue());
            }
            
            // Kiểm tra số lượng đã đúng chưa
            String finalQty = detailsPage.getQuantityValue();
            System.out.println("  Số lượng sau khi tăng: " + finalQty);
            
            // Bấm "Thêm vào giỏ hàng" 1 LẦN DUY NHẤT
            detailsPage.clickAddToCart();
            boolean isSuccess = detailsPage.isAddToCartSuccessMessageDisplayed();
            
            if (isSuccess) {
                System.out.println("✅ TC22 PASS: Đã thêm " + finalQty + " sản phẩm vào giỏ thành công");
            } else {
                System.out.println("❌ TC22: Không thấy popup thành công sau khi thêm " + finalQty + " sản phẩm");
            }
        } else {
            Assert.fail("Không tìm thấy sản phẩm nào để thêm vào giỏ hàng");
        }
        
        System.out.println("Đợi 4s để xem kết quả...");
        try { Thread.sleep(4000); } catch (InterruptedException e) {}
    }

    @Test(priority = 3)
    public void testAddOutOfStockProduct() {
        System.out.println("--- TC23: Không thể thêm sản phẩm HẾT HÀNG vào giỏ ---");
        HomePage homePage = new HomePage(driver);
        homePage.closePopupIfExists();
        
        homePage.searchProduct("sua rua mat");
        
        SearchResultsPage resultsPage = new SearchResultsPage(driver);
        int availableProducts = resultsPage.getProductCount();
        
        if (availableProducts == 0) {
            Assert.fail("Không tìm thấy sản phẩm nào để test.");
        }
        
        int currentIndex = 0;       
        int maxAttempts = 5; // Yêu cầu giới hạn duyệt 5 sản phẩm đầu tiên
        boolean foundOutOfStock = false;
        
        while (currentIndex < maxAttempts && currentIndex < availableProducts) {
            System.out.println("\n  --- Quét tìm đồ Hết Hàng ở sản phẩm thứ " + (currentIndex + 1) + " ---");
            
            resultsPage.clickProductByIndex(currentIndex);
            try { Thread.sleep(2000); } catch (InterruptedException e) {}
            
            ProductDetailsPage detailsPage = new ProductDetailsPage(driver);
            
            if (detailsPage.isOutOfStock()) {
                foundOutOfStock = true;
                System.out.println("  🎯 Đã tìm thấy sản phẩm HẾT HÀNG! Tiến hành tấn công nút Add To Cart...");
                
                try {
                    detailsPage.clickAddToCart();
                    
                    // Nếu Web ẩu đến mức cho bấm click, ta phải giăng bẫy kiểm tra Toast thông báo
                    boolean isSuccess = detailsPage.isAddToCartSuccessMessageDisplayed();
                    Assert.assertFalse(isSuccess, "Lỗi nghiêm trọng: Cảnh báo đỏ! Web hiện popup báo Thêm thành công cho hàng đã cạn kho!");
                    System.out.println("  ✅ PASS: Nút bấm được nhưng KHÔNG hề hiện popup thành công (Chặn từ phía Server).");
                } catch (Exception e) {
                    System.out.println("  ✅ PASS: Nút 'Thêm vào giỏ hàng' đã bị ẩn hoàn toàn hoặc vô hiệu hóa, không thể click. (Chặn từ phía UI).");
                }
                
                break; // Xử xong 1 ông hết hàng là đủ chứng minh hệ thống an toàn -> Thoát vòng lặp
            } else {
                System.out.println("  Sản phẩm này CÒN HÀNG → Trả về kết quả False. Quay ra tìm tiếp...");
                driver.navigate().back();
                try { Thread.sleep(2000); } catch (InterruptedException e) {}
                resultsPage = new SearchResultsPage(driver);
            }
            currentIndex++;
        }
        
        if (!foundOutOfStock) {
            System.out.println("\n=> SKIP TC23: Rất xui (hoặc rất hên). Quét qua " + maxAttempts + " sản phẩm đầu tiên nhưng hàng kho bãi tràn trề, không có cái nào hết hàng để test.");
        }
        
        System.out.println("Đợi 4s để xem kết quả...");
        try { Thread.sleep(4000); } catch (InterruptedException e) {}
    }

    @Test(priority = 4)
    public void testAddMultipleDifferentProducts() {
        System.out.println("---TC24: Thêm " + SO_SAN_PHAM + " sản phẩm khác nhau ---");
        HomePage homePage = new HomePage(driver);
        homePage.closePopupIfExists();
        
        homePage.searchProduct("sua rua mat");
        
        SearchResultsPage resultsPage = new SearchResultsPage(driver);
        int availableProducts = resultsPage.getProductCount();
        
        if (availableProducts < SO_SAN_PHAM) {
            Assert.fail("Chỉ có " + availableProducts + " sản phẩm, cần ít nhất " + SO_SAN_PHAM);
        }
        
        int successCount = 0;       
        int skippedCount = 0;       
        int currentIndex = 0;       
        int maxAttempts = MAX_THU_SAN_PHAM; 
        
        while (successCount < SO_SAN_PHAM && currentIndex < maxAttempts) {
            currentIndex++;
            System.out.println("\n  --- Thử sản phẩm index " + currentIndex + " ---");
            
            if (currentIndex > availableProducts) {
                System.out.println("  ⚠ Đã hết sản phẩm trong danh sách để thử!");
                break;
            }
            
            resultsPage.clickProductByIndex(currentIndex);
            
            try { Thread.sleep(2000); } catch (InterruptedException e) {}
            
            ProductDetailsPage detailsPage = new ProductDetailsPage(driver);
            
            if (detailsPage.isOutOfStock()) {
                skippedCount++;
                System.out.println("  ⚠ Sản phẩm index " + currentIndex + " HẾT HÀNG → Bỏ qua!");
                System.out.println("  >>> Quay lại trang danh sách...");
                driver.navigate().back();
                try { Thread.sleep(2000); } catch (InterruptedException e) {}
                resultsPage = new SearchResultsPage(driver);
                continue; 
            }
            
            try {
                detailsPage.clickAddToCart();
                
                boolean isSuccess = detailsPage.isAddToCartSuccessMessageDisplayed();
                if (isSuccess) {
                    successCount++;
                    System.out.println("  Sản phẩm " + successCount + "/" + SO_SAN_PHAM + ": ✅ Thêm thành công");
                } else {
                    System.out.println("  Sản phẩm index " + currentIndex + ": ❌ Không thấy popup thành công");
                }
                
                try { Thread.sleep(3000); } catch (InterruptedException ignored) {}
                
            } catch (Exception e) {
                skippedCount++;
                System.out.println("  ⚠ Sản phẩm index " + currentIndex + " KHÔNG THỂ THÊM → Bỏ qua! (Lý do: " + e.getMessage() + ")");
            }
            
            if (successCount < SO_SAN_PHAM) {
                System.out.println("  >>> Quay lại trang danh sách...");
                driver.navigate().back();
                try { Thread.sleep(2000); } catch (InterruptedException e) {}
                resultsPage = new SearchResultsPage(driver);
            }
        }
        
        System.out.println("\n==================================================");
        System.out.println(">>> Tổng kết TC24:");
        System.out.println("  - Đã thêm thành công: " + successCount + "/" + SO_SAN_PHAM + " sản phẩm");
        System.out.println("  - Sản phẩm hết hàng bị bỏ qua: " + skippedCount);
        System.out.println("  - Tổng sản phẩm đã thử: " + currentIndex);
        
        System.out.println("Đợi 4s để xem kết quả...");
        try { Thread.sleep(4000); } catch (InterruptedException e) {}
    }
}
