package com.vihini.qa.listeners;

import com.vihini.qa.config.ConfigManager;
import com.vihini.qa.driver.BrowserConsole;
import com.vihini.qa.driver.DriverManager;
import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.json.Json;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Collectors;

/**
 * Collects evidence for every failed test and writes it to target/failures.json
 * (input for the AI triage script in Phase 7). Screenshots go to target/failures/*.png.
 * <p>
 * Why IInvokedMethodListener and not ITestListener.onTestFailure?
 * afterInvocation runs straight after the test method, on the same thread and
 * BEFORE @AfterMethod quits the browser, so the screenshot, URL and console
 * log are still available.
 * <p>
 * Failed @BeforeMethod/@AfterMethod (e.g. Grid unreachable) are recorded too:
 * they are usually environment issues, which triage must tell apart from bugs.
 */
public class FailureCollector implements IInvokedMethodListener, ISuiteListener {

    private static final Path OUTPUT_DIR = Path.of("target");
    private static final Path SCREENSHOT_DIR = OUTPUT_DIR.resolve("failures");
    private static final int MAX_STACK_LINES = 40;

    /** Parallel tests fail at the same time: a lock-free thread-safe queue. */
    private static final Queue<Map<String, Object>> FAILURES = new ConcurrentLinkedQueue<>();

    @Override
    public void onStart(ISuite suite) {
        FAILURES.clear();
    }

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        if (result.getStatus() != ITestResult.FAILURE) {
            return;
        }
        if (method.isTestMethod() || method.isConfigurationMethod()) {
            FAILURES.add(collect(method, result));
        }
    }

    @Override
    public void onFinish(ISuite suite) {
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("suite", suite.getName());
        report.put("generatedAt", Instant.now().toString());
        report.put("environment", ConfigManager.get("env", "local"));
        report.put("execution", ConfigManager.get("execution", "local"));
        report.put("failureCount", FAILURES.size());
        report.put("failures", new ArrayList<>(FAILURES));
        try {
            Files.createDirectories(OUTPUT_DIR);
            // Selenium ships its own JSON library: no extra dependency needed.
            Files.writeString(OUTPUT_DIR.resolve("failures.json"), new Json().toJson(report));
        } catch (IOException e) {
            System.err.println("[FailureCollector] Could not write failures.json: " + e.getMessage());
        }
    }

    private Map<String, Object> collect(IInvokedMethod method, ITestResult result) {
        Map<String, Object> f = new LinkedHashMap<>();
        String testId = result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName();
        f.put("test", testId);
        f.put("kind", method.isTestMethod() ? "test" : "configuration");
        f.put("description", String.valueOf(result.getMethod().getDescription()));
        f.put("groups", Arrays.asList(result.getMethod().getGroups()));
        f.put("thread", Thread.currentThread().getName());
        f.put("durationMs", result.getEndMillis() - result.getStartMillis());
        f.put("failedAt", Instant.ofEpochMilli(result.getEndMillis()).toString());

        Throwable error = result.getThrowable();
        f.put("exception", error == null ? null : error.getClass().getName());
        f.put("message", error == null ? null : firstLine(error.getMessage()));
        f.put("stackTrace", error == null ? null : stackTrace(error));

        // Each piece of evidence is captured independently: if the browser crashed,
        // we still keep the stack trace and whatever else is available.
        List<String> captureErrors = new ArrayList<>();
        WebDriver driver = DriverManager.getDriverIfPresent().orElse(null);
        f.put("browser", driver == null ? null : capture(captureErrors, "browser", () -> browserInfo(driver)));
        f.put("url", driver == null ? null : capture(captureErrors, "url", driver::getCurrentUrl));
        f.put("screenshot", driver == null ? null : capture(captureErrors, "screenshot", () -> screenshot(driver, testId)));
        f.put("consoleLogs", BrowserConsole.entries());
        f.put("captureErrors", captureErrors);
        return f;
    }

    private String browserInfo(WebDriver driver) {
        if (!(driver instanceof HasCapabilities hasCaps)) {
            return "unknown";
        }
        var caps = hasCaps.getCapabilities();
        return caps.getBrowserName() + " " + caps.getBrowserVersion();
    }

    private String screenshot(WebDriver driver, String testId) throws IOException {
        byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        Files.createDirectories(SCREENSHOT_DIR);
        Path file = SCREENSHOT_DIR.resolve(testId + "-" + System.currentTimeMillis() + ".png");
        Files.write(file, png);
        return file.toString().replace('\\', '/');
    }

    private static String stackTrace(Throwable error) {
        StringWriter out = new StringWriter();
        error.printStackTrace(new PrintWriter(out));
        return out.toString().lines().limit(MAX_STACK_LINES).collect(Collectors.joining("\n"));
    }

    private static String firstLine(String message) {
        // Selenium messages append a long "Build info / System info" block: keep the useful part.
        return message == null ? null : message.lines().findFirst().orElse(message);
    }

    @FunctionalInterface
    private interface Capture<T> {
        T get() throws Exception;
    }

    private static <T> T capture(List<String> errors, String what, Capture<T> action) {
        try {
            return action.get();
        } catch (Exception e) {
            errors.add(what + ": " + e.getClass().getSimpleName() + " " + firstLine(e.getMessage()));
            return null;
        }
    }
}
