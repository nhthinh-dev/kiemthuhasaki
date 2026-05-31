package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ProductDetailsPage {
    private WebDriver driver;
    private WebDriverWait wait;

    // Locators
    private By addToCartButton = By.xpath("//button[descendant::span[text()='Cart plus icon']]");
    // Sử dụng XPath linh hoạt để tìm bất kỳ đoạn text nào thông báo thành công thay vì hardcode class
    private By successPopupMessage = By.xpath("//*[contains(translate(text(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'thành công') or contains(translate(text(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'vào giỏ hàng')]");
    // Locators cho ô Số lượng
    private By quantityInput = By.xpath("//input[@type='number' or @name='qty' or contains(@class, 'qty')]");
    private By increaseButton = By.xpath("//button[text()='+' or contains(@aria-label, 'Increase') or contains(@aria-label, 'increase')]");

    public ProductDetailsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void clickAddToCart() {
        wait.until(ExpectedConditions.elementToBeClickable(addToCartButton)).click();
    }

    public boolean isAddToCartSuccessMessageDisplayed() {
        try {
            WebElement message = wait.until(ExpectedConditions.visibilityOfElementLocated(successPopupMessage));
            return message.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // Bấm nút [+] để tăng số lượng lên 1
    public void clickIncreaseQuantity() {
        try {
            WebElement plusBtn = wait.until(ExpectedConditions.elementToBeClickable(increaseButton));
            plusBtn.click();
        } catch (Exception e) {
            // Fallback: Tìm nút "+" gần ô input số lượng
            try {
                java.util.List<WebElement> buttons = driver.findElements(By.tagName("button"));
                for (WebElement btn : buttons) {
                    if (btn.getText().trim().equals("+") && btn.isDisplayed()) {
                        btn.click();
                        return;
                    }
                }
            } catch (Exception ex) {}
            throw new RuntimeException("Không tìm thấy nút [+] tăng số lượng!");
        }
    }

    // Đọc số lượng hiện tại trong ô input
    public String getQuantityValue() {
        try {
            WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(quantityInput));
            String value = input.getAttribute("value");
            return (value != null) ? value : input.getText();
        } catch (Exception e) {
            return "?";
        }
    }

    // Kiểm tra sản phẩm có hết hàng không
    public boolean isOutOfStock() {
        try {
            // Tìm chữ "TẠM HẾT HÀNG" hoặc "hết hàng" trên trang
            WebElement outOfStockElement = driver.findElement(
                By.xpath("//*[contains(translate(text(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'tạm hết hàng') or contains(translate(text(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'hết hàng')]")
            );
            return outOfStockElement.isDisplayed();
        } catch (Exception e) {
            return false; // Không tìm thấy chữ "hết hàng" → sản phẩm còn hàng
        }
    }
}
