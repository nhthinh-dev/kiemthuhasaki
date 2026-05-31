package base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;

import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.Listeners;

@Listeners(utils.TestListener.class)
public class BaseTest {
    public WebDriver driver;

    public WebDriver getDriver() {
        return driver;
    }

    // Chạy MỘT LẦN duy nhất khi bắt đầu chạy file Test (để mở 1 trình duyệt dùng chung)
    @BeforeClass
    public void setUpClass() {
        WebDriverManager.chromedriver().setup();
        
        // Cấu hình Chrome lưu lại Profile (Cookies, Mật khẩu, Phiên đăng nhập)
        ChromeOptions options = new ChromeOptions();
        // Bạn có thể đổi đường dẫn này thành một thư mục bất kỳ trên máy của bạn
        options.addArguments("user-data-dir=D:\\learncode\\du_an\\ktpm\\kiemthu-hasaki\\SeleniumProfile");
        
        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        // Cấu hình thời gian chờ ngầm định 10s cho việc tìm phần tử
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }

    // Chạy TRƯỚC MỖI Test Case (để đảm bảo luôn bắt đầu từ trang chủ)
    @BeforeMethod
    public void setUpMethod() {
        driver.get("https://hasaki.vn");
    }

    // Chạy MỘT LẦN khi tất cả các Test Case trong file đã chạy xong
    @AfterClass
    public void tearDownClass() {
//         Tạm thời comment lại để trình duyệt không bị đóng sau khi test chạy xong
//         if (driver != null) {
//             driver.quit();
//         }
    }
}
