package org.example;

import org.example.model.MatchResult;
import org.example.recognition.ImageMatcher;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class DebugMatchTest {
    
    public static void main(String[] args) throws Exception {
        File templateFile = new File("templates/shop_titans/dialog.png");
        File screenshotFile = new File("templates/微信图片_20260321193113.jpg");
        
        BufferedImage template = ImageIO.read(templateFile);
        BufferedImage screenshot = ImageIO.read(screenshotFile);
        
        System.out.println("Template: " + template.getWidth() + "x" + template.getHeight());
        System.out.println("Screenshot: " + screenshot.getWidth() + "x" + screenshot.getHeight());
        
        ImageMatcher matcher = new ImageMatcher();
        
        System.out.println("\n=== Normal match ===");
        MatchResult result = matcher.match(screenshot, template, 0.5);
        System.out.println("Found: " + result.isFound() + ", Confidence: " + result.getConfidence());
        if (result.isFound()) {
            System.out.println("Center: " + result.getCenter());
            System.out.println("Bounds: " + result.getBounds());
        }
        
        System.out.println("\n=== Template pixel analysis ===");
        analyzeTemplate(template);
        
        System.out.println("\n=== Check if template has too much transparency ===");
        int transparentCount = 0;
        int total = template.getWidth() * template.getHeight();
        for (int y = 0; y < template.getHeight(); y++) {
            for (int x = 0; x < template.getWidth(); x++) {
                int argb = template.getRGB(x, y);
                int a = (argb >> 24) & 0xFF;
                if (a < 128) transparentCount++;
            }
        }
        System.out.println("Transparent: " + transparentCount + "/" + total + 
                          " (" + (transparentCount * 100.0 / total) + "%)");
    }
    
    private static void analyzeTemplate(BufferedImage template) {
        int width = template.getWidth();
        int height = template.getHeight();
        
        int borderCount = 0;
        int totalEdgePixels = (width * 2) + (height - 2) * 2;
        
        for (int x = 0; x < width; x++) {
            int top = template.getRGB(x, 0);
            int bottom = template.getRGB(x, height - 1);
            if (((top >> 24) & 0xFF) >= 128) borderCount++;
            if (((bottom >> 24) & 0xFF) >= 128) borderCount++;
        }
        for (int y = 1; y < height - 1; y++) {
            int left = template.getRGB(0, y);
            int right = template.getRGB(width - 1, y);
            if (((left >> 24) & 0xFF) >= 128) borderCount++;
            if (((right >> 24) & 0xFF) >= 128) borderCount++;
        }
        
        System.out.println("Border pixels: " + borderCount + "/" + totalEdgePixels);
        System.out.println("Border ratio: " + (borderCount * 100.0 / totalEdgePixels) + "%");
    }
}
