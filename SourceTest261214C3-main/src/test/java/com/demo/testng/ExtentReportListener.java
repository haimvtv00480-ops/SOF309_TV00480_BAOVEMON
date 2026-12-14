package com.demo.testng;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class ExtentReportListener implements ITestListener {
    private static final String REPORT_DIR = "target/reports";
    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    private static synchronized ExtentReports getExtent() {
        if (extent == null) {
            try {
                Files.createDirectories(Paths.get(REPORT_DIR));
            } catch (IOException e) {
                throw new RuntimeException("Không tạo được thư mục báo cáo TestNG", e);
            }
            ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_DIR + "/testng-extent-report.html");
            spark.config().setDocumentTitle("Cinema Ticket Mini - TestNG Report");
            spark.config().setReportName("SOF309 TestNG + Mockito Servlet Tests");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Project", "Cinema Ticket Mini (SOF309)");
            extent.setSystemInfo("Layer", "Servlet + Mockito");
        }
        return extent;
    }

    @Override
    public void onStart(ITestContext context) {
        getExtent();
    }

    @Override
    public void onTestStart(ITestResult result) {
        String name = result.getMethod().getMethodName();
        String desc = result.getMethod().getDescription();
        ExtentTest test = getExtent().createTest(
                desc != null && !desc.isBlank() ? desc : name,
                result.getTestClass().getName()
        );
        for (String group : result.getMethod().getGroups()) {
            test.assignCategory(group);
        }
        CURRENT_TEST.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = CURRENT_TEST.get();
        if (test != null) {
            test.pass("PASSED: " + result.getMethod().getMethodName());
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = CURRENT_TEST.get();
        if (test != null) {
            test.fail(result.getThrowable());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = CURRENT_TEST.get();
        if (test != null) {
            test.skip(result.getThrowable());
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        if (extent != null) {
            extent.flush();
        }
        CURRENT_TEST.remove();
    }
}
