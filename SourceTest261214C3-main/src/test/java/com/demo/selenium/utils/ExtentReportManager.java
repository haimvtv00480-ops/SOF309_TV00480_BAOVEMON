package com.demo.selenium.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public final class ExtentReportManager {
    private static final String REPORT_DIR = "target/reports";
    private static final String SCREENSHOT_DIR = REPORT_DIR + "/screenshots";
    private static ExtentReports extentReports;

    private ExtentReportManager() {
    }

    public static synchronized ExtentReports getExtent() {
        if (extentReports == null) {
            try {
                Files.createDirectories(Paths.get(SCREENSHOT_DIR));
            } catch (IOException e) {
                throw new RuntimeException("Không tạo được thư mục báo cáo Selenium", e);
            }
            ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_DIR + "/selenium-extent-report.html");
            spark.config().setDocumentTitle("Cinema Ticket Mini - Selenium E2E Report");
            spark.config().setReportName("SOF309 Selenium POM Test Results");

            extentReports = new ExtentReports();
            extentReports.attachReporter(spark);
            extentReports.setSystemInfo("Project", "Cinema Ticket Mini (SOF309)");
            extentReports.setSystemInfo("Browser", System.getProperty("browser", "auto"));
            extentReports.setSystemInfo("Headless", System.getProperty("headless", "true"));
        }
        return extentReports;
    }

    public static synchronized ExtentTest createTest(String name, String description) {
        return getExtent().createTest(name, description);
    }

    public static String captureScreenshot(WebDriver driver, String fileNamePrefix) {
        if (driver == null) {
            return null;
        }
        try {
            Files.createDirectories(Paths.get(SCREENSHOT_DIR));
            String safeName = fileNamePrefix.replaceAll("[^a-zA-Z0-9_-]", "_")
                    + "_" + System.currentTimeMillis() + ".png";
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path dest = Paths.get(SCREENSHOT_DIR, safeName);
            Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
            return "screenshots/" + safeName;
        } catch (Exception e) {
            return null;
        }
    }

    public static void logPassWithScreenshot(ExtentTest test, WebDriver driver, String message, String prefix) {
        String relPath = captureScreenshot(driver, prefix);
        if (relPath != null) {
            test.pass(message, MediaEntityBuilder.createScreenCaptureFromPath(relPath).build());
        } else {
            test.pass(message);
        }
    }

    public static void logFailWithScreenshot(ExtentTest test, WebDriver driver, Throwable error, String prefix) {
        String relPath = captureScreenshot(driver, prefix);
        if (relPath != null) {
            test.fail(error, MediaEntityBuilder.createScreenCaptureFromPath(relPath).build());
        } else {
            test.fail(error);
        }
    }

    public static synchronized void flush() {
        if (extentReports != null) {
            extentReports.flush();
        }
    }
}
