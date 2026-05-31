package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SearchResultsPage {
    private WebDriver driver;
    private WebDriverWait wait;

    // Locators
    // NÂNG CẤP: Chỉ lấy thẻ sản phẩm nằm chung vùng (parent) với Sidebar để không bị lẫn với phần "GỢI Ý DÀNH RIÊNG CHO BẠN" ở cuối trang
    private By productList = By.xpath("//div[contains(@class, 'w-[220px]')]/..//div[contains(@class, 'rounded-xl') and contains(@class, 'bg-card')]");
    private By sidebarLocator = By.xpath("//div[contains(@class, 'w-[220px]') or contains(@class, 'sidebar')]");

    public SearchResultsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public WebElement getSidebar() {
        try {
            WebElement sidebar = wait.until(ExpectedConditions.presenceOfElementLocated(sidebarLocator));
            // Đợi cho đến khi các checkbox bộ lọc xuất hiện (đợi API trả về danh sách chứa số lượng trong ngoặc đơn)
            try {
                wait.until(ExpectedConditions.presenceOfNestedElementLocatedBy(sidebar, By.xpath(".//*[contains(text(), '(')]")));
            } catch (Exception ignored) {}
            return sidebar;
        } catch (Exception e) {
            List<WebElement> sidebars = driver.findElements(By.xpath("//div[contains(@class, 'w-[220px]')]"));
            if (!sidebars.isEmpty()) {
                return sidebars.get(sidebars.size() - 1);
            }
            throw new RuntimeException("Lỗi: Không tìm thấy cột bộ lọc!");
        }
    }

    public void waitForProductsToUpdate(List<WebElement> oldProducts) {
        try {
            if (oldProducts != null && !oldProducts.isEmpty()) {
                // Đợi sản phẩm cũ biến mất (Stale) tức là DOM đang được cập nhật
                wait.until(ExpectedConditions.stalenessOf(oldProducts.get(0)));
            }
        } catch (Exception e) {}
        
        // Đợi danh sách mới hiện ra
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(productList));
    }

    public List<WebElement> getProductsListElements() {
        try {
            return wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(productList));
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public int getProductCount() {
        return getProductsListElements().size();
    }

    public String getTotalProductCountText() {
        try {
            // NÂNG CẤP: Tìm tiêu đề chứa ngoặc đơn bao con số (Ví dụ: "Sữa Rửa Mặt (13)") HOẶC chứa chữ "sản phẩm", "kết quả"
            List<WebElement> titles = driver.findElements(By.cssSelector("h1, .page-title, .box-title, .title, .summary, .count"));
            for (WebElement title : titles) {
                String text = title.getText().trim();
                boolean hasCountInBrackets = text.matches(".*\\(\\d+\\).*");
                boolean hasSpecificWords = text.matches(".*\\d+.*") && (text.toLowerCase().contains("sản phẩm") || text.toLowerCase().contains("kết quả"));
                
                if (hasCountInBrackets || hasSpecificWords) {
                    if (text.length() < 100) return text;
                }
            }
        } catch (Exception e) {}
        
        return String.valueOf(getProductCount());
    }

    public String getProductTitleByIndex(int index) {
        List<WebElement> products = getProductsListElements();
        if(index >= 0 && index < products.size()) {
            WebElement productCard = products.get(index);
            try {
                List<WebElement> nameElements = productCard.findElements(By.cssSelector("h2, .name, .product-name, [class*='name']"));
                for (WebElement el : nameElements) {
                    String text = el.getText().trim();
                    if (!text.isEmpty()) return text;
                }
                return productCard.getText().replaceAll("\\n", " | ");
            } catch (StaleElementReferenceException e) {
                return null;
            }
        }
        return null;
    }

    // Lấy danh sách tên của N sản phẩm đầu tiên
    public List<String> getTopProductTitles(int limit) {
        List<String> titles = new ArrayList<>();
        List<WebElement> products = getProductsListElements();
        int count = Math.min(limit, products.size());
        for (int i = 0; i < count; i++) {
            String title = getProductTitleByIndex(i);
            if (title != null && !title.isEmpty()) {
                titles.add(title.toLowerCase().trim());
            }
        }
        return titles;
    }

    // Trích xuất danh sách giá (số nguyên) của các sản phẩm đang hiển thị
    public List<Integer> getDisplayedProductPrices() {
        List<Integer> prices = new ArrayList<>();
        List<WebElement> products = getProductsListElements();
        
        for (WebElement productCard : products) {
            try {
                // Thường Hasaki hiển thị giá bán bằng chữ màu đỏ hoặc class chứa chữ price
                List<WebElement> priceElements = productCard.findElements(By.cssSelector(".txt-price, .item-price, [class*='text-red-600'], [class*='price']"));
                for (WebElement el : priceElements) {
                    String priceText = el.getText().trim();
                    if (!priceText.isEmpty() && priceText.matches(".*\\d.*")) {
                        // Trích xuất con số nguyên thủy: "520.000 ₫" -> "520000"
                        String cleanPrice = priceText.replaceAll("[^0-9]", "");
                        if (!cleanPrice.isEmpty()) {
                            prices.add(Integer.parseInt(cleanPrice));
                            break;
                        }
                    }
                }
            } catch (StaleElementReferenceException e) {}
        }
        return prices;
    }

    // --- CÁC HÀM PHỤC VỤ DETERMINISTIC FILTER (HARDCODE) ---

    public void selectSpecificFilter(String filterName) {
        WebElement sidebar = getSidebar();
        List<WebElement> checkboxes = sidebar.findElements(By.cssSelector("div[role='button']"));
        
        for (WebElement cb : checkboxes) {
            try {
                if (cb.isDisplayed()) {
                    String text = cb.getText().trim();
                    if (text.toLowerCase().contains(filterName.toLowerCase())) {
                        JavascriptExecutor js = (JavascriptExecutor) driver;
                        js.executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", cb);
                        try { Thread.sleep(500); } catch (Exception ignored) {} // Chờ UI trượt
                        js.executeScript("arguments[0].click();", cb);
                        System.out.println(">>> Đã tick chọn filter: " + text);
                        return;
                    }
                }
            } catch (Exception e) {}
        }
        throw new RuntimeException("Không tìm thấy bộ lọc nào chứa từ khóa: " + filterName);
    }

    public void inputPriceRange(String minPrice, String maxPrice) {
        try {
            WebElement minInput = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//input[contains(@placeholder, 'TỪ') or contains(@placeholder, 'từ')]")));
            WebElement maxInput = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//input[contains(@placeholder, 'ĐẾN') or contains(@placeholder, 'đến')]")));
            
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", minInput);
            
            // Xử lý thông minh cho MIN
            if (minPrice == null || minPrice.trim().isEmpty()) {
                minInput.clear();
                js.executeScript("arguments[0].value = '';", minInput);
                minPrice = "(bỏ trống)";
            } else {
                minInput.clear(); minInput.sendKeys(minPrice);
            }
            
            // Xử lý thông minh cho MAX
            if (maxPrice == null || maxPrice.trim().isEmpty()) {
                maxInput.clear();
                js.executeScript("arguments[0].value = '';", maxInput);
                maxPrice = "(bỏ trống)";
            } else {
                maxInput.clear(); maxInput.sendKeys(maxPrice);
            }
            
            System.out.println(">>> Đã nhập khoảng giá từ " + minPrice + " đến " + maxPrice);
        } catch (Exception e) {
            throw new RuntimeException("Không tìm thấy ô nhập Khoảng Giá!");
        }
    }

    public void clickApplyButton() {
        List<WebElement> oldProducts = getProductsListElements();
        WebElement sidebar = getSidebar();
        
        try {
            List<WebElement> applyBtns = sidebar.findElements(By.xpath(".//*[contains(text(), 'Áp dụng') or contains(text(), 'ÁP DỤNG') or contains(text(), 'áp dụng')]"));
            for (WebElement btn : applyBtns) {
                if (btn.isDisplayed()) {
                    JavascriptExecutor js = (JavascriptExecutor) driver;
                    js.executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", btn);
                    try { Thread.sleep(500); } catch (Exception ignored) {}
                    js.executeScript("arguments[0].click();", btn);
                    System.out.println(">>> Đã bấm nút 'Áp dụng'");
                    
                    waitForProductsToUpdate(oldProducts);
                    return;
                }
            }
            throw new RuntimeException("Nút Áp dụng bị ẩn!");
        } catch (Exception e) {
            throw new RuntimeException("Không tìm thấy nút 'Áp dụng' trong cột bộ lọc!");
        }
    }

    public void clearAllFilters() {
        List<WebElement> oldProducts = getProductsListElements();
        try {
            // Thường nút Bỏ chọn / Xóa bộ lọc sẽ xuất hiện ở đầu cột khi có filter
            List<WebElement> clearBtns = driver.findElements(By.xpath("//*[contains(text(), 'Bỏ chọn') or contains(text(), 'Xóa bộ lọc') or contains(text(), 'Xoá tất cả')]"));
            for (WebElement btn : clearBtns) {
                if (btn.isDisplayed()) {
                    JavascriptExecutor js = (JavascriptExecutor) driver;
                    js.executeScript("arguments[0].click();", btn);
                    System.out.println(">>> Đã bấm nút Xóa toàn bộ Filter");
                    waitForProductsToUpdate(oldProducts);
                    return;
                }
            }
            
            // Xóa giá trị ô giá nếu có
            try {
                WebElement minInput = driver.findElement(By.xpath("//input[contains(@placeholder, 'TỪ')]"));
                WebElement maxInput = driver.findElement(By.xpath("//input[contains(@placeholder, 'ĐẾN')]"));
                minInput.clear(); maxInput.clear();
                clickApplyButton();
            } catch (Exception ignored) {}
            
        } catch (Exception e) {
            System.out.println("Không tìm thấy nút Xóa bộ lọc (có thể chưa có bộ lọc nào được áp dụng).");
        }
    }

    // --- CÁC HÀM PHỤC VỤ RANDOM FILTER TESTING ---
    
    public List<String> getAllAvailableFilters() {
        WebElement sidebar = getSidebar();
        List<WebElement> checkboxes = sidebar.findElements(By.cssSelector("div[role='button']"));
        List<String> options = new ArrayList<>();
        
        for (WebElement cb : checkboxes) {
            try {
                if (cb.isDisplayed()) {
                    String text = cb.getText().trim();
                    if (text.length() > 0 && text.length() < 60 && text.matches("(?s).*\\(\\d+\\).*")) {
                        // Loại bỏ số đếm trong ngoặc để lấy tên thuần, vd "Cetaphil(38)" -> "Cetaphil"
                        String pureName = text.replaceAll("\\(\\d+\\)", "").trim();
                        if (!options.contains(pureName)) {
                            options.add(pureName);
                        }
                    }
                }
            } catch (Exception e) {}
        }
        return options;
    }

    public String selectRandomFilter() {
        List<String> available = getAllAvailableFilters();
        if (available.isEmpty()) throw new RuntimeException("Lỗi: Không tìm thấy bộ lọc nào.");
        String randomFilter = available.get(new java.util.Random().nextInt(available.size()));
        selectSpecificFilter(randomFilter);
        
        try {
            clickApplyButton();
        } catch (Exception e) {
            // Đè bẹp lỗi vì đôi khi có bộ lọc tự động apply không cần nút
        }
        
        return randomFilter;
    }

    public void clickProductByIndex(int index) {
        int attempts = 0;
        while(attempts < 3) {
            try {
                List<WebElement> products = getProductsListElements();
                if (index >= 0 && index < products.size()) {
                    WebElement productToClick = products.get(index);
                    wait.until(ExpectedConditions.elementToBeClickable(productToClick)).click();
                }
                break; // Thoát vòng lặp nếu click thành công
            } catch (org.openqa.selenium.StaleElementReferenceException e) {
                attempts++;
                try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
            }
        }
    }
}
