package org.example.util;

import org.example.engine.AutomationEngine;
import org.example.model.MatchResult;

public class WaitUtils {

    public static MatchResult waitForImage(AutomationEngine engine, String imagePath, int timeout) {
        return waitForImage(engine, imagePath, 0.8, timeout, 500);
    }

    public static MatchResult waitForImage(AutomationEngine engine, String imagePath, double threshold, int timeout) {
        return waitForImage(engine, imagePath, threshold, timeout, 500);
    }

    public static MatchResult waitForImage(AutomationEngine engine, String imagePath, double threshold, int timeout, int interval) {
        long startTime = System.currentTimeMillis();
        while (System.currentTimeMillis() - startTime < timeout) {
            MatchResult result = engine.findImage(imagePath, threshold);
            if (result.isFound()) {
                return result;
            }
            engine.sleep(interval);
        }
        return MatchResult.notFound();
    }

    public static boolean waitForText(AutomationEngine engine, String text, int timeout) {
        return waitForText(engine, text, timeout, 500);
    }

    public static boolean waitForText(AutomationEngine engine, String text, int timeout, int interval) {
        long startTime = System.currentTimeMillis();
        while (System.currentTimeMillis() - startTime < timeout) {
            if (engine.findTextOnScreen(text)) {
                return true;
            }
            engine.sleep(interval);
        }
        return false;
    }

    public static boolean waitForDisappear(AutomationEngine engine, String imagePath, int timeout) {
        return waitForDisappear(engine, imagePath, 0.8, timeout, 500);
    }

    public static boolean waitForDisappear(AutomationEngine engine, String imagePath, double threshold, int timeout) {
        return waitForDisappear(engine, imagePath, threshold, timeout, 500);
    }

    public static boolean waitForDisappear(AutomationEngine engine, String imagePath, double threshold, int timeout, int interval) {
        long startTime = System.currentTimeMillis();
        while (System.currentTimeMillis() - startTime < timeout) {
            MatchResult result = engine.findImage(imagePath, threshold);
            if (!result.isFound()) {
                return true;
            }
            engine.sleep(interval);
        }
        return false;
    }

    public static void retry(AutomationEngine engine, Runnable action, int maxRetries) {
        retry(engine, action, maxRetries, 1000);
    }

    public static void retry(AutomationEngine engine, Runnable action, int maxRetries, int delay) {
        int attempts = 0;
        while (attempts < maxRetries) {
            try {
                action.run();
                return;
            } catch (Exception e) {
                attempts++;
                if (attempts >= maxRetries) {
                    throw new RuntimeException("Action failed after " + maxRetries + " attempts", e);
                }
                engine.sleep(delay);
            }
        }
    }
}
