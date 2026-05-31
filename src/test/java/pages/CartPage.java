package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class CartPage {
    private WebDriver driver;
    private WebDriverWait wait;

    // Locators
    // Hasaki dùng thẻ table để hiển thị giỏ hàng, mỗi sản phẩm là 1 thẻ tr nằm trong tbody
    private By cartItems = By.cssSelector("table tbody tr"); 
    private By deleteButton = By.xpath("//button[contains(., 'Xóa') and contains(@class, 'flex items-center')]");
    // Sử dụng XPath quét chữ linh hoạt cho thông báo giỏ hàng trống thay vì class giả định
    private By emptyCartMessage = By.xpath("//*[contains(translate(text(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'trống') or contains(translate(text(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'không có sản phẩm')]");

    public CartPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public int getCartItemCount() {
        try {
            // Đếm số lượng nút Xóa sẽ chính xác bằng số lượng sản phẩm trong giỏ
            return wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(deleteButton)).size();
        } catch (Exception e) {
            return 0; // Trả về 0 nếu không tìm thấy nút xóa nào (giỏ hàng trống)
        }
    }

    public void deleteFirstProduct() {
        try {
            List<WebElement> items = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(deleteButton));
            if (!items.isEmpty()) {
                items.get(0).click();
                
                // Hasaki thường xóa ngay không cần confirm, ta chỉ cần đợi 2s để web kịp load lại số lượng
                Thread.sleep(2000);
            }
        } catch (Exception e) {
            // Bỏ qua lỗi
        }
    }

    public boolean isCartEmptyMessageDisplayed() {
        try {
            // Đợi thêm 2s để web chắc chắn đã render xong giao diện "giỏ hàng trống"
            Thread.sleep(2000);
            
            // Lấy toàn bộ mã nguồn HTML của trang và chuyển về chữ thường để dễ tìm
            String pageSource = driver.getPageSource().toLowerCase();
            
            // Tìm các cụm từ phổ biến Hasaki có thể dùng khi giỏ hàng trống
            return pageSource.contains("trống") || 
                   pageSource.contains("không có sản phẩm") || 
                   pageSource.contains("chưa có sản phẩm") ||
                   pageSource.contains("tiếp tục mua sắm");
        } catch (Exception e) {
            return false;
        }
    }

    // --- CÁC HÀM PHỤC VỤ CART MANAGEMENT TEST ---

    private WebElement getFirstQuantityInput() {
        try {
            // Mở rộng XPath: Hasaki có thể dùng class="qty", name="qty", id="v3_qty", type="number"
            return wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("(//input[@type='number' or contains(@name, 'qty') or contains(@class, 'qty') or contains(@id, 'qty') or contains(@class, 'quantity')])[1]")));
        } catch (Exception e) {
            // Tuyệt chiêu Fallback: Quét toàn bộ input trên trang, lấy ô đầu tiên đang hiển thị và chứa con số
            java.util.List<WebElement> inputs = driver.findElements(By.tagName("input"));
            for (WebElement input : inputs) {
                if (input.isDisplayed()) {
                    String val = input.getAttribute("value");
                    if (val != null && val.trim().matches("^\\d+$")) {
                        // Thường ô số lượng có kích thước bề ngang nhỏ (dưới 100px)
                        if (input.getSize().getWidth() < 100) {
                            return input;
                        }
                    }
                }
            }
            throw new RuntimeException("Lỗi: Không tìm thấy ô nhập Số lượng trong giỏ hàng !");
        }
    }

    public int getFirstProductQuantity() {
        WebElement input = getFirstQuantityInput();
        String val = input.getAttribute("value");
        if (val == null || val.isEmpty()) {
            val = input.getText();
        }
        return Integer.parseInt(val.trim());
    }

    public void increaseFirstProductQuantity() {
        try {
            // Dựa vào mã nguồn thực tế: Nút mũi tên Lên là một thẻ <button> có aria-label="Increase btn"
            WebElement increaseBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("(//button[@aria-label='Increase btn' or contains(@aria-label, 'Increase')])[1]")));
            
            // Click trực tiếp vào nút Mũi tên Lên này
            increaseBtn.click();
            
        } catch (Exception e) {
            throw new RuntimeException("Lỗi: Không tìm thấy nút Mũi tên Lên (Increase btn) trong giỏ hàng! " + e.getMessage());
        }
    }

    public void decreaseFirstProductQuantity() {
        try {
            // Dùng presenceOfElement thay vì clickable để tránh lỗi bị các thẻ ảo (overlay) che khuất
            WebElement decreaseBtn = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("(//button[contains(@aria-label, 'escrease') or contains(@aria-label, 'ecrease') or contains(@aria-label, 'Decrease') or contains(@aria-label, 'decrease') or contains(@class, 'bottom-1.5')])[1]")));
            
            try {
                // Thử click bình thường
                decreaseBtn.click();
            } catch (Exception ex) {
                // Nếu Selenium từ chối click (báo unclickable), ép click bằng JavaScript
                org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) driver;
                js.executeScript("arguments[0].click();", decreaseBtn);
            }
            
        } catch (Exception e) {
            throw new RuntimeException("Lỗi: Không tìm thấy nút Mũi tên Xuống (Decrease btn) trong giỏ hàng! " + e.getMessage());
        }
    }

    public int getCartTotalPrice() {
        try {
            WebElement totalEl = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(), 'Tổng cộng') or contains(text(), 'TỔNG CỘNG')]/following::*[contains(text(), '₫') or contains(text(), 'đ')][1]")));
            String priceText = totalEl.getText().replaceAll("[^0-9]", "");
            return Integer.parseInt(priceText);
        } catch (Exception e) {
            WebElement fallbackEl = driver.findElement(By.cssSelector(".order-total, .cart-total .price, .total-price"));
            String priceText = fallbackEl.getText().replaceAll("[^0-9]", "");
            return Integer.parseInt(priceText);
        }
    }

    public void waitForCartTotalToChange(int oldTotal) {
        wait.until(driver -> {
            try {
                int currentTotal = getCartTotalPrice();
                return currentTotal != oldTotal;
            } catch (Exception e) {
                return false; 
            }
        });
    }
}
