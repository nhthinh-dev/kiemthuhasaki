package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.HomePage;

import pages.ProductDetailsPage;
import pages.SearchResultsPage;

public class CartManagementTest extends BaseTest {

    private static final int MAX_XOA = 10; // Giới hạn an toàn, tối đa xóa 10 sản phẩm

    @Test(priority = 1)
    public void testIncreaseProductQuantity() {
        System.out.println("\n---TC16: Kiểm tra tăng số lượng sản phẩm trong Giỏ hàng ---");
        
        HomePage homePage = new HomePage(driver);
        homePage.closePopupIfExists();
        
        // Vào giỏ hàng
        System.out.println(">>> Truy cập Giỏ hàng...");
        homePage.goToCart();
        CartPage cartPage = new CartPage(driver);
        
        // Đọc dữ liệu ban đầu
        int oldQuantity = cartPage.getFirstProductQuantity();
        int oldTotal = cartPage.getCartTotalPrice();
        
        System.out.println("  - Số lượng ban đầu: " + oldQuantity);
        System.out.println("  - Tổng cộng ban đầu: " + oldTotal + " đ");
        
        // Bấm mũi tên lên để tăng số lượng
        System.out.println(">>> Đang gửi tín hiệu Tăng số lượng (ARROW_UP)...");
        cartPage.increaseFirstProductQuantity();
        
        // Chờ hệ thống đồng bộ API và render lại DOM
        System.out.println(">>> Đang chờ hệ thống tính toán lại Tổng tiền (Tránh Stale Element)...");
        try {
            cartPage.waitForCartTotalToChange(oldTotal);
        } catch (Exception e) {
            Assert.fail("Lỗi: Quá thời gian nhưng web không chịu cập nhật Tổng tiền!");
        }
        
        // Đọc dữ liệu mới
        int newQuantity = cartPage.getFirstProductQuantity();
        int newTotal = cartPage.getCartTotalPrice();
        
        System.out.println("  - Số lượng MỚI: " + newQuantity);
        System.out.println("  - Tổng cộng MỚI: " + newTotal + " đ");
        
        // Xác minh (Assertions)
        Assert.assertEquals(newQuantity, oldQuantity + 1, "Lỗi UI: Số lượng hiển thị không tăng thêm đúng 1 đơn vị!");
        Assert.assertTrue(newTotal > oldTotal, "Lỗi Logic: Tăng số lượng nhưng Tổng tiền không tăng!");
        
        System.out.println("  ✅ PASS: Hệ thống đồng bộ Số lượng và Tổng tiền hoàn hảo!");
        
        System.out.println("Đợi 4s để xem kết quả...");
        try { Thread.sleep(4000); } catch (InterruptedException e) {}
    }

    @Test(priority = 2)
    public void testDecreaseProductQuantity() {
        System.out.println("\n--- TC17: Kiểm tra GIẢM số lượng sản phẩm trong Giỏ hàng ---");
        
        HomePage homePage = new HomePage(driver);
        homePage.closePopupIfExists();
        
        System.out.println(">>> Truy cập Giỏ hàng...");
        homePage.goToCart();
        CartPage cartPage = new CartPage(driver);
        
        // Đọc dữ liệu ban đầu
        int oldQuantity = cartPage.getFirstProductQuantity();
        int oldTotal = cartPage.getCartTotalPrice();
        
        System.out.println("  - Số lượng ban đầu: " + oldQuantity);
        System.out.println("  - Tổng cộng ban đầu: " + oldTotal + " đ");
        
        // Kiểm tra an toàn: Hasaki không cho phép giảm số lượng về 0 bằng nút mũi tên (phải bấm nút Xóa).
        // Nếu số lượng = 1, bỏ qua test giảm để không làm hỏng kịch bản
        if (oldQuantity <= 1) {
            System.out.println("  ⚠️ BỎ QUA TEST GIẢM: Số lượng sản phẩm đang là 1. Web không cho giảm về 0, bạn phải sử dụng chức năng Xóa (TC03)!");
            return; // Thoát hàm an toàn
        }
        
        // Bấm nút Giảm
        System.out.println(">>> Đang bấm nút Giảm số lượng (Decrease btn)...");
        cartPage.decreaseFirstProductQuantity();
        
        System.out.println(">>> Đang chờ hệ thống tính toán lại Tổng tiền...");
        try {
            cartPage.waitForCartTotalToChange(oldTotal);
        } catch (Exception e) {
            Assert.fail("Lỗi: Quá thời gian nhưng web không chịu cập nhật Tổng tiền khi GIẢM số lượng!");
        }
        
        int newQuantity = cartPage.getFirstProductQuantity();
        int newTotal = cartPage.getCartTotalPrice();
        
        System.out.println("  - Số lượng MỚI: " + newQuantity);
        System.out.println("  - Tổng cộng MỚI: " + newTotal + " đ");
        
        // Xác minh (Assertions)
        Assert.assertEquals(newQuantity, oldQuantity - 1, "Lỗi UI: Số lượng hiển thị không giảm đi đúng 1 đơn vị!");
        Assert.assertTrue(newTotal < oldTotal, "Lỗi Logic: Giảm số lượng nhưng Tổng tiền không bị trừ đi!");
        
        System.out.println("  ✅ PASS: Hệ thống đồng bộ Số lượng và Tổng tiền hoàn hảo khi GIẢM!");
        
        System.out.println("Đợi 4s để xem kết quả...");
        try { Thread.sleep(4000); } catch (InterruptedException e) {}
    }

    @Test(priority = 3)
    public void testDeleteProductFromCart() {
        System.out.println("\n---TC18: Xóa 1 sản phẩm khỏi giỏ hàng ---");
        HomePage homePage = new HomePage(driver);
        homePage.closePopupIfExists();
        
        homePage.goToCart();
        
        CartPage cartPage = new CartPage(driver);
        int initialCount = cartPage.getCartItemCount();
        
        if (initialCount > 0) {
            cartPage.deleteFirstProduct();
            
            // Kiểm tra số lượng sản phẩm giảm đi 1 hoặc bằng 0 nếu đã xóa hết
            int currentCount = cartPage.getCartItemCount();
            if (initialCount == 1) {
                Assert.assertEquals(currentCount, 0, "Giỏ hàng vẫn còn sản phẩm sau khi đã xóa cái cuối cùng!");
            } else {
                Assert.assertEquals(currentCount, initialCount - 1, "Số lượng sản phẩm trong giỏ không thay đổi sau khi xóa");
            }
            System.out.println("  >>> Đã xóa 1 sản phẩm. Còn lại: " + currentCount);
        } else {
            System.out.println("  >>> Giỏ hàng trống, bỏ qua test xóa 1 sản phẩm của TC03.");
        }
        System.out.println("Đợi 4s để xem kết quả...");
        try { Thread.sleep(4000); } catch (InterruptedException e) {}
    }

    @Test(priority = 4)
    public void testEmptyCartHandling() {
        System.out.println("\n---TC19: Kiểm tra trạng thái Giỏ Hàng Trống ---");
        HomePage homePage = new HomePage(driver);
        homePage.closePopupIfExists();
        
        System.out.println(">>> Truy cập Giỏ hàng...");
        homePage.goToCart();
        CartPage cartPage = new CartPage(driver);
        
        int itemCount = cartPage.getCartItemCount();
        if (itemCount > 0) {
            System.out.println("  ⚠️ CẢNH BÁO: Giỏ hàng vẫn còn " + itemCount + " sản phẩm. Không thể test kịch bản Giỏ Hàng Trống. (Có thể do TC03 chưa xóa sạch).");
            return; // Bỏ qua test nếu không thỏa mãn tiền điều kiện
        }
        
        System.out.println(">>> Giỏ hàng đang trống. Bắt đầu kiểm chứng giao diện...");
        
        // Assert 1: Hiển thị thông báo giỏ hàng trống
        boolean isEmptyMessageVisible = cartPage.isCartEmptyMessageDisplayed();
        Assert.assertTrue(isEmptyMessageVisible, "Lỗi UI: Giỏ hàng trống nhưng KHÔNG hiển thị thông báo (ví dụ: 'Giỏ hàng của bạn đang trống')!");
        
        // Assert 2: Không được phép có nút Xóa nào tồn tại trên giao diện
        // Hàm getCartItemCount() đếm số lượng nút Xóa. Nếu = 0 nghĩa là an toàn.
        Assert.assertEquals(cartPage.getCartItemCount(), 0, "Lỗi Nghiêm Trọng: Giỏ hàng trống nhưng vẫn xuất hiện nút XÓA tàng hình trên màn hình!");
        
        System.out.println("  ✅ PASS: Hệ thống xử lý an toàn! Không có nút Xóa nào bị rò rỉ và thông báo hiển thị chính xác.");
        
        System.out.println("Đợi 4s để xem kết quả...");
        try { Thread.sleep(4000); } catch (InterruptedException e) {}
    }

    @Test(priority = 5)
    public void testDeleteAllProductsFromCart() {
        System.out.println("\n---TC20: Xóa TẤT CẢ sản phẩm trong giỏ hàng ---");
        HomePage homePage = new HomePage(driver);
        homePage.closePopupIfExists();
        
        homePage.goToCart();
        
        CartPage cartPage = new CartPage(driver);
        int currentCount = cartPage.getCartItemCount();
        System.out.println("  Số lượng sản phẩm ban đầu trong giỏ: " + currentCount);
        
        if (currentCount == 0) {
            System.out.println("  >>> Giỏ hàng đã trống sẵn, bỏ qua việc bấm xóa.");
        } else {
            int loopCount = 0;
            // Vòng lặp xóa đến khi đếm = 0 HOẶC chạm ngưỡng MAX_XOA
            while (currentCount > 0 && loopCount < MAX_XOA) {
                loopCount++;
                System.out.println("  Đang xóa sản phẩm (lần " + loopCount + ")...");
                cartPage.deleteFirstProduct();
                
                // Cập nhật lại số lượng sau khi xóa
                currentCount = cartPage.getCartItemCount();
                System.out.println("  -> Số lượng còn lại: " + currentCount);
            }
            
            if (currentCount > 0) {
                Assert.fail("Đã chạm giới hạn xóa " + MAX_XOA + " lần nhưng giỏ hàng vẫn còn " + currentCount + " sản phẩm!");
            }
        }
        
        // Kiểm tra xem giỏ hàng đã thực sự hiển thị thông báo "Trống" chưa
        boolean isEmptyMessageVisible = cartPage.isCartEmptyMessageDisplayed();
        Assert.assertTrue(isEmptyMessageVisible, "Lỗi: Không tìm thấy thông báo 'Giỏ hàng trống' sau khi đã xóa hết sản phẩm!");
        System.out.println("✅ TC02 PASS: Đã xóa sạch giỏ hàng và thấy thông báo 'Trống'!");
        
        System.out.println("Đợi 4s để xem kết quả...");
        try { Thread.sleep(4000); } catch (InterruptedException e) {}
    }
}
