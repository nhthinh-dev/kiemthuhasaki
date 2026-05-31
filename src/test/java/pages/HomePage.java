package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class HomePage {
    private WebDriver driver;
    private WebDriverWait wait;

    // Locators
    private By searchInput = By.cssSelector("input[placeholder*='Tìm sản phẩm']");
    private By searchButton = By.xpath("//button[@aria-label='Search Button']");
    private By popupCloseButton = By.id("onesignal-slidedown-cancel-button"); // Thay thế bằng class/id thực tế nếu có
    private By cartIcon = By.xpath("//button[@aria-label='Cart Nav']");

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void closePopupIfExists() {
        try {
            WebElement popup = wait.until(ExpectedConditions.visibilityOfElementLocated(popupCloseButton));
            popup.click();
        } catch (Exception e) {
            System.out.println("Không có popup quảng cáo xuất hiện.");
        }
    }

    public void searchProduct(String keyword) {
        // Thuật toán quét tìm ô tìm kiếm "tàng hình" của Hasaki
        WebElement searchBox = null;
        try {
            // Tăng thời gian chờ lên 30s vì trang chủ Hasaki rất nặng
            org.openqa.selenium.support.ui.WebDriverWait longWait = new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(30));
            longWait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("input")));
            
            // Dùng "mắt thần" (Geometry locator): Lấy tất cả ô input, chọn ô nào đang hiện ở tít trên cùng (Header)
            List<WebElement> inputs = driver.findElements(By.tagName("input"));
            for (WebElement input : inputs) {
                try {
                    String type = input.getAttribute("type");
                    if ((type == null || type.equals("text") || type.equals("search")) && input.isDisplayed()) {
                        // Nếu tọa độ Y < 300 (phần đầu trang) thì 100% là thanh tìm kiếm
                        if (input.getLocation().getY() < 300) {
                            searchBox = input;
                            break;
                        }
                    }
                } catch (Exception ex) {}
            }
            
            if (searchBox == null) {
                throw new RuntimeException("Lỗi: Quét được " + inputs.size() + " thẻ input nhưng không cái nào nằm ở Header!");
            }
        } catch (Exception e) {
            String currentUrl = driver.getCurrentUrl();
            String pageTitle = driver.getTitle();
            throw new RuntimeException("Lỗi: Quá 30s không tìm thấy ô tìm kiếm của Hasaki!\nURL hiện tại: " + currentUrl + "\nTiêu đề trang: " + pageTitle);
        }

        // Xóa text cũ và gõ từ khóa
        searchBox.sendKeys(org.openqa.selenium.Keys.CONTROL + "a");
        searchBox.sendKeys(org.openqa.selenium.Keys.BACK_SPACE);
        searchBox.sendKeys(keyword);
        
        // Để bypass hoàn toàn tính năng Auto-suggest (tránh bị nhảy sang trang /danh-muc/),
        // Chúng ta không dùng phím ENTER nữa (vì JS của web sẽ bắt phím ENTER và tự nhảy).
        // Thay vào đó, dùng Javascript để click thẳng vào nút kính lúp ẩn bên dưới.
        try {
            Thread.sleep(500); // Đợi nửa giây cho JS của web ổn định
            WebElement form = searchBox.findElement(org.openqa.selenium.By.xpath("./ancestor::form"));
            WebElement searchBtn = form.findElement(org.openqa.selenium.By.xpath(".//button[@type='submit']"));
            org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) driver;
            js.executeScript("arguments[0].click();", searchBtn);
            System.out.println(">>> Đã tìm kiếm : " + keyword);
        } catch (Exception e) {
            System.err.println("Không thể click JS, fallback sang submit form...");
            searchBox.submit();
        }

        // Đợi trang kết quả load
        try { Thread.sleep(3000); } catch (InterruptedException ignored) {}
        
        // IN RA URL ĐỂ KIỂM CHỨNG
        System.out.println("    [DEBUG] URL sau khi search: " + driver.getCurrentUrl());
        
        // Đợi trang kết quả load
        try { Thread.sleep(3000); } catch (InterruptedException ignored) {}
    }
    
    public void goToCart() {
        wait.until(ExpectedConditions.elementToBeClickable(cartIcon)).click();
    }
}
