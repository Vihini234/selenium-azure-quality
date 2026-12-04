package com.vihini.qa.driver;

import com.vihini.qa.config.ConfigManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.bidi.module.LogInspector;
import org.openqa.selenium.support.ui.FluentWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Records the browser console for the current test using WebDriver BiDi.
 * <p>
 * BiDi pushes events to us as they happen (console.log, uncaught JS exceptions),
 * so nothing is lost even if the page navigates. Events arrive on a Selenium
 * background thread, so the lists are guarded with synchronized blocks.
 * One instance per test thread, like DriverManager.
 */
public final class BrowserConsole {

    private static final ThreadLocal<BrowserConsole> CURRENT = new ThreadLocal<>();
    /** Keep memory bounded on chatty pages. */
    private static final int MAX_ENTRIES = 200;

    private final LogInspector inspector;
    private final List<String> entries = new ArrayList<>();
    private final List<String> javaScriptErrors = new ArrayList<>();

    private BrowserConsole(WebDriver driver) {
        this.inspector = new LogInspector(driver);
        inspector.onConsoleEntry(e ->
                record("console." + e.getMethod() + " [" + e.getLevel() + "] " + e.getText(), false));
        inspector.onJavaScriptException(e ->
                record(e.getText(), true));
    }

    /** Called by BaseTest after the browser starts. Never fails the test if BiDi is unavailable. */
    public static void attach(WebDriver driver) {
        if (!ConfigManager.getBoolean("bidi", true)) {
            return;
        }
        try {
            CURRENT.set(new BrowserConsole(driver));
        } catch (RuntimeException e) {
            System.err.println("[BrowserConsole] BiDi console capture unavailable: " + e.getMessage());
        }
    }

    /** Called by BaseTest before the browser quits. */
    public static void detach() {
        BrowserConsole console = CURRENT.get();
        CURRENT.remove();
        if (console != null) {
            try {
                console.inspector.close();
            } catch (RuntimeException ignored) {
                // Browser may already be gone (crash, Grid timeout); nothing left to unsubscribe.
            }
        }
    }

    /** All console lines and JS exceptions seen so far in this test (copy, safe to iterate). */
    public static List<String> entries() {
        BrowserConsole console = CURRENT.get();
        return console == null ? List.of() : console.copy(console.entries);
    }

    /**
     * Explicit wait (no sleep): BiDi events are asynchronous, so an error thrown
     * during page load can arrive a few milliseconds after driver.get() returns.
     */
    public static List<String> waitForJavaScriptErrors(Duration timeout) {
        BrowserConsole console = CURRENT.get();
        if (console == null) {
            throw new IllegalStateException("BiDi console capture is not active (is -Dbidi=false?)");
        }
        return new FluentWait<>(console)
                .withTimeout(timeout)
                .pollingEvery(Duration.ofMillis(100))
                .withMessage("no JavaScript error reported by the browser")
                .until(c -> {
                    List<String> errors = c.copy(c.javaScriptErrors);
                    return errors.isEmpty() ? null : errors;   // null = keep waiting
                });
    }

    private void record(String line, boolean isJavaScriptError) {
        synchronized (entries) {
            if (entries.size() < MAX_ENTRIES) {
                entries.add(isJavaScriptError ? "[js-exception] " + line : line);
            }
        }
        if (isJavaScriptError) {
            synchronized (javaScriptErrors) {
                javaScriptErrors.add(line);
            }
        }
    }

    private List<String> copy(List<String> list) {
        synchronized (list) {
            return List.copyOf(list);
        }
    }
}
