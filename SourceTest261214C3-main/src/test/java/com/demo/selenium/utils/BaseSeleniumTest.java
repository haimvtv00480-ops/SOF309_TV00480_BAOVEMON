package com.demo.selenium.utils;

import com.aventstack.extentreports.ExtentTest;
import com.demo.AppServer;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

import java.io.IOException;
import java.net.Socket;
import java.net.URI;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

public abstract class BaseSeleniumTest {
    private static final AtomicInteger UNIQUE_SEQ = new AtomicInteger(10);
    private static Tomcat embeddedTomcat;

    protected static String baseUrl;
    protected WebDriver driver;
    protected ExtentTest extentTest;

    @RegisterExtension
    final TestWatcher reportWatcher = new TestWatcher() {
        @Override
        public void testSuccessful(ExtensionContext context) {
            if (extentTest != null) {
                ExtentReportManager.logPassWithScreenshot(
                        extentTest, driver,
                        "PASSED: " + context.getDisplayName(),
                        context.getRequiredTestMethod().getName() + "_PASS"
                );
            }
            quitDriver();
            ExtentReportManager.flush();
        }

        @Override
        public void testFailed(ExtensionContext context, Throwable cause) {
            if (extentTest != null) {
                ExtentReportManager.logFailWithScreenshot(
                        extentTest, driver, cause,
                        context.getRequiredTestMethod().getName() + "_FAIL"
                );
            }
            quitDriver();
            ExtentReportManager.flush();
        }
    };

    @BeforeAll
    static void ensureServerRunning() throws Exception {
        baseUrl = System.getProperty("baseUrl", "http://localhost:8080");
        URI uri = URI.create(baseUrl);
        int port = uri.getPort() > 0 ? uri.getPort() : 8080;

        if (!isPortOpen(uri.getHost(), port) && "localhost".equalsIgnoreCase(uri.getHost())) {
            synchronized (BaseSeleniumTest.class) {
                if (embeddedTomcat == null && !isPortOpen(uri.getHost(), port)) {
                    embeddedTomcat = AppServer.createAndStart(port);
                    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                        try {
                            if (embeddedTomcat != null) {
                                embeddedTomcat.stop();
                                embeddedTomcat.destroy();
                            }
                        } catch (Exception ignored) {
                        }
                    }));
                }
            }
        }
    }

    @BeforeEach
    void setUpBrowser(TestInfo testInfo) {
        extentTest = ExtentReportManager.createTest(
                testInfo.getDisplayName(),
                testInfo.getTestClass().map(Class::getSimpleName).orElse("")
        );
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"));
        String browser = System.getProperty("browser", "auto").toLowerCase();
        driver = createWebDriver(browser, headless);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
    }

    private WebDriver createWebDriver(String browser, boolean headless) {
        if ("edge".equals(browser)) {
            return createEdgeDriver(headless);
        }
        if ("chrome".equals(browser)) {
            return createChromeDriver(headless);
        }
        try {
            return createChromeDriver(headless);
        } catch (RuntimeException e) {
            return createEdgeDriver(headless);
        }
    }

    private WebDriver createChromeDriver(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1366,768");
        return new ChromeDriver(options);
    }

    private WebDriver createEdgeDriver(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1366,768");
        return new EdgeDriver(options);
    }

    @AfterEach
    void cleanupIfStillOpen() {
        // TestWatcher đã chụp ảnh màn hình trước khi đóng WebDriver.
    }

    private void quitDriver() {
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception ignored) {
            } finally {
                driver = null;
            }
        }
    }

    private static boolean isPortOpen(String host, int port) {
        try (Socket socket = new Socket(host, port)) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    protected static String uniqueUsername() {
        long suffix = (System.currentTimeMillis() % 100_000L) * 100 + (UNIQUE_SEQ.incrementAndGet() % 100);
        return "u" + suffix;
    }

    protected static String uniqueShowCode() {
        long num = (System.currentTimeMillis() + UNIQUE_SEQ.incrementAndGet() * 17L) % 1_000_000L;
        return String.format("MV-%06d", Math.abs(num));
    }
}
