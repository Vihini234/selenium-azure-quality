package com.vihini.qa.driver;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.bidi.module.Network;
import org.openqa.selenium.bidi.network.AddInterceptParameters;
import org.openqa.selenium.bidi.network.ContinueRequestParameters;
import org.openqa.selenium.bidi.network.InterceptPhase;

import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Simulates a slow backend with WebDriver BiDi network interception.
 * <p>
 * The browser pauses every request whose URL matches, we are notified, and we
 * release ("continue") it after the delay. The real server still answers, so the
 * test checks the real flow, only slower. Use with try-with-resources so the
 * interception is always removed.
 * <p>
 * The delay runs on a scheduler, not Thread.sleep: the BiDi event thread is
 * never blocked, so other browser events keep flowing.
 */
public final class SlowNetwork implements AutoCloseable {

    private final Network network;
    private final String interceptId;
    private final AtomicInteger delayedRequests = new AtomicInteger();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "slow-network");
        t.setDaemon(true); // never keeps the test JVM alive
        return t;
    });

    private SlowNetwork(WebDriver driver, String url, Duration delay) {
        this.network = new Network(driver);
        this.interceptId = network.addIntercept(
                new AddInterceptParameters(InterceptPhase.BEFORE_REQUEST_SENT).urlStringPattern(url));

        network.onBeforeRequestSent(event -> {
            if (!event.isBlocked() || !event.getIntercepts().contains(interceptId)) {
                return; // not paused by our intercept
            }
            delayedRequests.incrementAndGet();
            String requestId = event.getRequest().getRequestId();
            scheduler.schedule(
                    () -> network.continueRequest(new ContinueRequestParameters(requestId)),
                    delay.toMillis(), TimeUnit.MILLISECONDS);
        });
    }

    /** Delays every request to exactly this URL by the given time. */
    public static SlowNetwork delay(WebDriver driver, String url, Duration delay) {
        return new SlowNetwork(driver, url, delay);
    }

    /** How many requests were actually delayed: proves the intercept matched. */
    public int delayedRequestCount() {
        return delayedRequests.get();
    }

    @Override
    public void close() {
        // shutdown() (not shutdownNow) still runs already-scheduled releases,
        // so no request is left paused forever.
        scheduler.shutdown();
        try {
            network.removeIntercept(interceptId);
        } catch (RuntimeException ignored) {
            // browser already closed
        }
        network.close();
    }
}
