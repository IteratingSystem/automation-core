package org.example.ocr;

import org.example.engine.AutomationEngine;
import org.example.model.Rect;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public class OcrProcessor {
    private AutomationEngine engine;
    private Map<String, int[][]> digitPatterns;
    private boolean initialized;

    public OcrProcessor(AutomationEngine engine) {
        this.engine = engine;
        initialize();
    }

    private void initialize() {
        digitPatterns = new HashMap<>();
        initDigitPatterns();
        initialized = true;
    }

    private void initDigitPatterns() {
        digitPatterns.put("0", new int[][]{
            {0,1,1,0},
            {1,0,0,1},
            {1,0,0,1},
            {1,0,0,1},
            {0,1,1,0}
        });
        digitPatterns.put("1", new int[][]{
            {0,1,0,0},
            {1,1,0,0},
            {0,1,0,0},
            {0,1,0,0},
            {1,1,1,1}
        });
        digitPatterns.put("2", new int[][]{
            {0,1,1,0},
            {1,0,0,1},
            {0,0,1,0},
            {0,1,0,0},
            {1,1,1,1}
        });
        digitPatterns.put("3", new int[][]{
            {1,1,1,0},
            {0,0,0,1},
            {0,1,1,0},
            {0,0,0,1},
            {1,1,1,0}
        });
        digitPatterns.put("4", new int[][]{
            {1,0,1,0},
            {1,0,1,0},
            {1,1,1,1},
            {0,0,1,0},
            {0,0,1,0}
        });
        digitPatterns.put("5", new int[][]{
            {1,1,1,1},
            {1,0,0,0},
            {1,1,1,0},
            {0,0,0,1},
            {1,1,1,0}
        });
        digitPatterns.put("6", new int[][]{
            {0,1,1,0},
            {1,0,0,0},
            {1,1,1,0},
            {1,0,0,1},
            {0,1,1,0}
        });
        digitPatterns.put("7", new int[][]{
            {1,1,1,1},
            {0,0,0,1},
            {0,0,1,0},
            {0,1,0,0},
            {0,1,0,0}
        });
        digitPatterns.put("8", new int[][]{
            {0,1,1,0},
            {1,0,0,1},
            {0,1,1,0},
            {1,0,0,1},
            {0,1,1,0}
        });
        digitPatterns.put("9", new int[][]{
            {0,1,1,0},
            {1,0,0,1},
            {0,1,1,1},
            {0,0,0,1},
            {0,1,1,0}
        });
    }

    public boolean isAvailable() {
        return initialized;
    }

    public String recognizeText(int x, int y, int width, int height) {
        BufferedImage region = engine.captureRegion(x, y, width, height);
        if (region == null) return "";
        return recognizeImage(region);
    }

    public String recognizeText(Rect rect) {
        return recognizeText(rect.getX(), rect.getY(), rect.getWidth(), rect.getHeight());
    }

    public String recognizeImage(BufferedImage image) {
        if (image == null) return "";
        
        int width = image.getWidth();
        int height = image.getHeight();
        int threshold = 128;
        
        StringBuilder result = new StringBuilder();
        int charWidth = 20;
        int numChars = width / charWidth;
        
        for (int c = 0; c < numChars; c++) {
            int startX = c * charWidth;
            int charImg[][] = new int[5][4];
            
            for (int y = 0; y < 5; y++) {
                for (int x = 0; x < 4; x++) {
                    int srcX = startX + (x * charWidth / 4);
                    int srcY = (y * height / 5);
                    if (srcX < width && srcY < height) {
                        Color pixel = new Color(image.getRGB(srcX, srcY));
                        int gray = (pixel.getRed() + pixel.getGreen() + pixel.getBlue()) / 3;
                        charImg[y][x] = gray < threshold ? 1 : 0;
                    }
                }
            }
            
            String matched = matchPattern(charImg);
            result.append(matched);
        }
        
        return result.toString().trim();
    }

    private String matchPattern(int[][] charImg) {
        int bestMatch = 0;
        String bestDigit = "?";
        
        for (Map.Entry<String, int[][]> entry : digitPatterns.entrySet()) {
            int match = comparePatterns(charImg, entry.getValue());
            if (match > bestMatch) {
                bestMatch = match;
                bestDigit = entry.getKey();
            }
        }
        
        return bestMatch > 12 ? bestDigit : "";
    }

    private int comparePatterns(int[][] a, int[][] b) {
        int match = 0;
        for (int y = 0; y < 5; y++) {
            for (int x = 0; x < 4; x++) {
                if (a[y][x] == b[y][x]) match++;
            }
        }
        return match;
    }

    public String recognizeScreen() {
        BufferedImage screenshot = engine.captureScreen();
        if (screenshot == null) return "";
        return recognizeImage(screenshot);
    }

    public boolean findText(BufferedImage image, String text) {
        String recognized = recognizeImage(image);
        return recognized.contains(text);
    }

    public boolean findTextOnScreen(String text) {
        String recognized = recognizeScreen();
        return recognized.contains(text);
    }

    public boolean findTextInRegion(int x, int y, int width, int height, String text) {
        String recognized = recognizeText(x, y, width, height);
        return recognized.contains(text);
    }
}
