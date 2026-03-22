package org.example.engine;

import org.example.connector.AndroidConnector;
import org.example.connector.DeviceConnector;
import org.example.connector.WindowsConnector;
import org.example.ocr.OcrProcessor;
import org.example.recognition.ImageMatcher;
import org.example.model.MatchResult;
import org.example.util.Log;

import com.badlogic.gdx.math.Vector2;
import java.awt.Point;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;

public class AutomationEngine {
    private DeviceConnector connector;
    private ImageMatcher imageMatcher;
    private OcrProcessor ocrProcessor;
    private String templatePath;

    public AutomationEngine() {
        this.connector = new AndroidConnector();
        this.imageMatcher = new ImageMatcher();
        this.ocrProcessor = new OcrProcessor(this);
        this.templatePath = "templates/";
    }

    public AutomationEngine(DeviceConnector connector) {
        this.connector = connector;
        this.imageMatcher = new ImageMatcher();
        this.ocrProcessor = new OcrProcessor(this);
        this.templatePath = "templates/";
    }

    public AutomationEngine(String templatePath) {
        this.connector = new AndroidConnector();
        this.imageMatcher = new ImageMatcher();
        this.ocrProcessor = new OcrProcessor(this);
        this.templatePath = templatePath.endsWith("/") ? templatePath : templatePath + "/";
    }

    public AutomationEngine(DeviceConnector connector, String templatePath) {
        this.connector = connector;
        this.imageMatcher = new ImageMatcher();
        this.ocrProcessor = new OcrProcessor(this);
        this.templatePath = templatePath.endsWith("/") ? templatePath : templatePath + "/";
    }

    public AutomationEngine(DeviceConnector connector, String templatePath, ImageMatcher.SearchDirection searchDirection) {
        this.connector = connector;
        this.imageMatcher = new ImageMatcher();
        this.imageMatcher.setSearchDirection(searchDirection);
        this.ocrProcessor = new OcrProcessor(this);
        this.templatePath = templatePath.endsWith("/") ? templatePath : templatePath + "/";
    }

    public AutomationEngine(String adbPath, String templatePath) {
        this.connector = new AndroidConnector(adbPath);
        this.imageMatcher = new ImageMatcher();
        this.ocrProcessor = new OcrProcessor(this);
        this.templatePath = templatePath.endsWith("/") ? templatePath : templatePath + "/";
    }

    public AutomationEngine(String adbPath, String templatePath, ImageMatcher.SearchDirection searchDirection) {
        this.connector = new AndroidConnector(adbPath);
        this.imageMatcher = new ImageMatcher();
        this.imageMatcher.setSearchDirection(searchDirection);
        this.ocrProcessor = new OcrProcessor(this);
        this.templatePath = templatePath.endsWith("/") ? templatePath : templatePath + "/";
    }

    public AutomationEngine(String adbPath, String templatePath, ImageMatcher.SearchDirection searchDirection, double defaultThreshold) {
        this.connector = new AndroidConnector(adbPath);
        this.imageMatcher = new ImageMatcher();
        this.imageMatcher.setSearchDirection(searchDirection);
        this.ocrProcessor = new OcrProcessor(this);
        this.templatePath = templatePath.endsWith("/") ? templatePath : templatePath + "/";
    }

    public void setConnector(DeviceConnector connector) {
        this.connector = connector;
    }

    public DeviceConnector getConnector() {
        return connector;
    }

    public void setTemplatePath(String path) {
        this.templatePath = path.endsWith("/") ? path : path + "/";
    }

    public String getTemplatePath() {
        return this.templatePath;
    }

    public void setSearchDirection(ImageMatcher.SearchDirection direction) {
        this.imageMatcher.setSearchDirection(direction);
    }

    public ImageMatcher.SearchDirection getSearchDirection() {
        return this.imageMatcher.getSearchDirection();
    }

    private String getFullPath(String filename) {
        if (filename.contains("/") || filename.contains("\\")) {
            return filename;
        }
        return templatePath + filename;
    }

    public BufferedImage loadImage(String filename) {
        try {
            String fullPath = getFullPath(filename);
            return ImageIO.read(new File(fullPath));
        } catch (Exception e) {
            Log.error("加载图片失败: %s", e.getMessage());
            return null;
        }
    }

    public boolean connect(String deviceId) {
        return connector.connect(deviceId);
    }

    public boolean isConnected() {
        return connector.isConnected();
    }

    public void disconnect() {
        connector.disconnect();
    }

    public boolean findImageOnScreen(String filename) {
        BufferedImage screen = connector.captureScreen();
        BufferedImage template = loadImage(filename);
        if (screen == null || template == null) return false;
        return imageMatcher.exists(screen, template);
    }

    public boolean findImageOnScreen(BufferedImage template) {
        BufferedImage screen = connector.captureScreen();
        if (screen == null || template == null) return false;
        return imageMatcher.exists(screen, template);
    }

    public MatchResult findImage(String filename) {
        return findImage(filename, 0.8);
    }

    public MatchResult findImage(String filename, double threshold) {
        BufferedImage screen = connector.captureScreen();
        BufferedImage template = loadImage(filename);
        if (screen == null || template == null) return MatchResult.notFound();
        return imageMatcher.match(screen, template, threshold, false);
    }

    public MatchResult findImage(BufferedImage template) {
        return findImage(template, 0.8);
    }

    public MatchResult findImage(BufferedImage template, double threshold) {
        BufferedImage screen = connector.captureScreen();
        if (screen == null || template == null) return MatchResult.notFound();
        return imageMatcher.match(screen, template, threshold, false);
    }

    public MatchResult findImageTransparent(String filename) {
        return findImageTransparent(filename, 0.5);
    }

    public MatchResult findImageTransparent(String filename, double threshold) {
        BufferedImage screen = connector.captureScreen();
        BufferedImage template = loadImage(filename);
        if (screen == null || template == null) return MatchResult.notFound();
        return imageMatcher.match(screen, template, threshold, true);
    }

    public boolean clickImage(String filename) {
        return clickImage(filename, 0.8);
    }

    public boolean clickImage(String filename, double threshold) {
        MatchResult result = findImage(filename, threshold);
        if (result.isFound()) {
            click(result.getX(), result.getY());
            return true;
        }
        return false;
    }

    public boolean clickImage(BufferedImage template) {
        return clickImage(template, 0.8);
    }

    public boolean clickImage(BufferedImage template, double threshold) {
        MatchResult result = findImage(template, threshold);
        if (result.isFound()) {
            click(result.getX(), result.getY());
            return true;
        }
        return false;
    }

    public boolean clickImageTransparent(String filename) {
        MatchResult result = findImageTransparent(filename);
        if (result.isFound()) {
            click(result.getX(), result.getY());
            return true;
        }
        return false;
    }

    public boolean clickImageTransparent(BufferedImage template) {
        return clickImageTransparent(template, 0.5);
    }

    public boolean clickImageTransparent(BufferedImage template, double threshold) {
        BufferedImage screen = connector.captureScreen();
        if (screen == null || template == null) return false;
        MatchResult result = imageMatcher.match(screen, template, threshold, true);
        if (result.isFound()) {
            click(result.getX(), result.getY());
            return true;
        }
        return false;
    }

    public void click(int x, int y) {
        connector.click(x, y);
    }

    public void click(Vector2 vector2) {
        connector.click((int) vector2.x, (int) vector2.y);
    }

    public void click(Vector2 vector2, int maxRandomOffset) {
        float offsetX = (float) (Math.random() * maxRandomOffset);
        float offsetY = (float) (Math.random() * maxRandomOffset);
        connector.click((int) (vector2.x + offsetX), (int) (vector2.y + offsetY));
    }

    public void longClick(int x, int y, int duration) {
        connector.longClick(x, y, duration);
    }

    public void longClick(Point point, int duration) {
        connector.longClick(point.x, point.y, duration);
    }

    public void longClick(Vector2 vector2, int duration) {
        connector.longClick((int) vector2.x, (int) vector2.y, duration);
    }

    public void doubleClick(int x, int y) {
        connector.doubleClick(x, y);
    }

    public void doubleClick(Vector2 vector2) {
        connector.doubleClick((int) vector2.x, (int) vector2.y);
    }

    public void swipe(int startX, int startY, int endX, int endY, int duration) {
        connector.swipe(startX, startY, endX, endY, duration);
    }

    public void swipe(int startX, int startY, int endX, int endY) {
        connector.swipe(startX, startY, endX, endY, 300);
    }

    public void swipe(Vector2 start, Vector2 end, int duration) {
        connector.swipe((int) start.x, (int) start.y, (int) end.x, (int) end.y, duration);
    }

    public void swipe(Vector2 start, Vector2 end) {
        connector.swipe((int) start.x, (int) start.y, (int) end.x, (int) end.y, 300);
    }

    public String recognizeText(int x, int y, int width, int height) {
        return ocrProcessor.recognizeText(x, y, width, height);
    }

    public String recognizeScreen() {
        return ocrProcessor.recognizeScreen();
    }

    public boolean findTextOnScreen(String text) {
        return ocrProcessor.findTextOnScreen(text);
    }

    public boolean findTextInRegion(int x, int y, int width, int height, String text) {
        return ocrProcessor.findTextInRegion(x, y, width, height, text);
    }

    public BufferedImage captureScreen() {
        return connector.captureScreen();
    }

    public BufferedImage captureRegion(int x, int y, int width, int height) {
        BufferedImage screen = connector.captureScreen();
        if (screen == null) return null;
        return screen.getSubimage(x, y, width, height);
    }

    public void pressBack() {
        if (connector.getType() == DeviceConnector.DeviceType.ANDROID) {
            connector.pressKey(4);
        }
    }

    public void pressHome() {
        if (connector.getType() == DeviceConnector.DeviceType.ANDROID) {
            connector.pressKey(3);
        }
    }

    public void pressEnter() {
        connector.pressKey(10);
    }

    public void inputText(String text) {
        connector.inputText(text);
    }

    public void sleep(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public MatchResult waitForImage(String filename, int timeout) {
        return waitForImage(filename, 0.8, timeout, 200);
    }

    public MatchResult waitForImage(String filename, double threshold, int timeout) {
        return waitForImage(filename, threshold, timeout, 200);
    }

    public MatchResult waitForImage(String filename, double threshold, int timeout, int interval) {
        String fullPath = getFullPath(filename);
        BufferedImage template = loadImage(fullPath);
        if (template == null) {
            Log.error("模板图片加载失败: %s", fullPath);
            return MatchResult.notFound();
        }
        
        long endTime = System.currentTimeMillis() + timeout;
        long startTime = System.currentTimeMillis();
        int attempt = 0;
        
        while (System.currentTimeMillis() < endTime) {
            attempt++;
            
            BufferedImage screen = connector.captureScreen();
            if (screen == null) {
                Log.warn("waitForImage: 截图失败，第%d次", attempt);
                sleep(interval);
                continue;
            }
            
            MatchResult result = imageMatcher.match(screen, template, threshold, false);
            if (result.isFound()) {
                Log.info("waitForImage 找到图片，第%d次尝试", attempt);
                return result;
            }
            
            sleep(interval);
        }
        
        Log.debug("waitForImage 超时，耗时%dms", System.currentTimeMillis() - startTime);
        return MatchResult.notFound();
    }

    public MatchResult waitForImageTransparent(String filename, int timeout) {
        return waitForImageTransparent(filename, 0.5, timeout, 200);
    }

    public MatchResult waitForImageTransparent(String filename, double threshold, int timeout) {
        return waitForImageTransparent(filename, threshold, timeout, 200);
    }

    public MatchResult waitForImageTransparent(String filename, double threshold, int timeout, int interval) {
        String fullPath = getFullPath(filename);
        BufferedImage template = loadImage(fullPath);
        if (template == null) {
            Log.error("模板图片加载失败: %s", fullPath);
            return MatchResult.notFound();
        }
        
        long endTime = System.currentTimeMillis() + timeout;
        long startTime = System.currentTimeMillis();
        int attempt = 0;
        
        while (System.currentTimeMillis() < endTime) {
            attempt++;
            
            BufferedImage screen = connector.captureScreen();
            if (screen == null) {
                sleep(interval);
                continue;
            }
            
            MatchResult result = imageMatcher.match(screen, template, threshold, true);
            if (result.isFound()) {
                return result;
            }
            
            sleep(interval);
        }
        
        return MatchResult.notFound();
    }

    public boolean waitForText(String text, int timeout) {
        return waitForText(text, timeout, 500);
    }

    public boolean waitForText(String text, int timeout, int interval) {
        long startTime = System.currentTimeMillis();
        while (System.currentTimeMillis() - startTime < timeout) {
            if (findTextOnScreen(text)) {
                return true;
            }
            sleep(interval);
        }
        return false;
    }

    public boolean waitForImageDisappear(String filename, int timeout) {
        return waitForImageDisappear(filename, 0.8, timeout, 500);
    }

    public boolean waitForImageDisappear(String filename, double threshold, int timeout, int interval) {
        String fullPath = getFullPath(filename);
        long startTime = System.currentTimeMillis();
        while (System.currentTimeMillis() - startTime < timeout) {
            BufferedImage screen = connector.captureScreen();
            BufferedImage template = loadImage(fullPath);
            if (screen == null || template == null) {
                sleep(interval);
                continue;
            }
            MatchResult result = imageMatcher.match(screen, template, threshold, false);
            if (!result.isFound()) {
                return true;
            }
            sleep(interval);
        }
        return false;
    }

    public ImageMatcher getImageMatcher() {
        return imageMatcher;
    }

    public OcrProcessor getOcrProcessor() {
        return ocrProcessor;
    }
}
