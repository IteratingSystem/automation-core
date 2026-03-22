package org.example;

import org.example.model.MatchResult;
import org.example.recognition.ImageMatcher;
import org.example.util.ScreenCaptureUtil;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class TransparentMatchTest {
    
    public static void main(String[] args) throws Exception {
        File templateFile = new File("templates/shop_titans/bubble_sell.png");
        File screenshotFile = new File("templates/微信图片_20260321200451.jpg");
        
        System.out.println("Loading template: " + templateFile.getAbsolutePath());
        System.out.println("Loading screenshot: " + screenshotFile.getAbsolutePath());
        
        BufferedImage template = ImageIO.read(templateFile);
        BufferedImage screenshot = ImageIO.read(screenshotFile);
        
        System.out.println("Template size: " + template.getWidth() + "x" + template.getHeight());
        System.out.println("Screenshot size: " + screenshot.getWidth() + "x" + screenshot.getHeight());
        
        ImageMatcher matcher = new ImageMatcher();
        
        System.out.println("\n=== Test 1: Normal match (transparent=false) ===");
        long start = System.currentTimeMillis();
        MatchResult result1 = matcher.match(screenshot, template, 0.8, false);
        long time1 = System.currentTimeMillis() - start;
        System.out.println("Time: " + time1 + "ms, Found: " + result1.isFound() + ", Confidence: " + result1.getConfidence());
        if (result1.isFound()) {
            System.out.println("Center: " + result1.getCenter());
        }
        
        System.out.println("\n=== Test 2: Transparent match (transparent=true) ===");
        start = System.currentTimeMillis();
        MatchResult result2 = matcher.match(screenshot, template, 0.8, true);
        long time2 = System.currentTimeMillis() - start;
        System.out.println("Time: " + time2 + "ms, Found: " + result2.isFound() + ", Confidence: " + result2.getConfidence());
        if (result2.isFound()) {
            System.out.println("Center: " + result2.getCenter());
        }
        
        // Check template transparency info
        System.out.println("\n=== Template Transparency Analysis ===");
        int transparentCount = 0;
        int totalPixels = template.getWidth() * template.getHeight();
        for (int y = 0; y < template.getHeight(); y++) {
            for (int x = 0; x < template.getWidth(); x++) {
                int argb = template.getRGB(x, y);
                int a = (argb >> 24) & 0xFF;
                if (a < 128) {
                    transparentCount++;
                }
            }
        }
        System.out.println("Transparent pixels: " + transparentCount + " / " + totalPixels + 
                          " (" + (transparentCount * 100.0 / totalPixels) + "%)");
        
        System.out.println("\n=== RESULT ===");
        if (result2.isFound() && time2 <= 200) {
            System.out.println("SUCCESS: Transparent match works! Time: " + time2 + "ms");
        } else if (!result2.isFound()) {
            System.out.println("FAILED: Transparent match did not find the bubble!");
        } else {
            System.out.println("FAILED: Match time exceeded 200ms. Time: " + time2 + "ms");
        }
    }
}
