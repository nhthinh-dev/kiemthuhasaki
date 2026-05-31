package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

public class ExtentManager {
    private static ExtentReports extent;

    public static ExtentReports createInstance() {
        if (extent == null) {
            String path = System.getProperty("user.dir") + "/reports/Test-Report.html";
            ExtentSparkReporter htmlReporter = new ExtentSparkReporter(path);
            
            htmlReporter.config().setTheme(Theme.DARK);
            htmlReporter.config().setDocumentTitle("KTPM Hasaki Automation Report");
            htmlReporter.config().setEncoding("utf-8");
            htmlReporter.config().setReportName("Kết Quả Kiểm Thử Tự Động Hasaki");
            
            extent = new ExtentReports();
            extent.attachReporter(htmlReporter);
            extent.setSystemInfo("Người thực hiện", "Automation Engineer");
            extent.setSystemInfo("Dự án", "KTPM Hasaki");
            extent.setSystemInfo("Hệ Điều Hành", System.getProperty("os.name"));
        }
        return extent;
    }
}
