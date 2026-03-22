package org.example.util;

import org.example.engine.AutomationEngine;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ScreenCaptureUtil {

    private AutomationEngine engine;
    private String saveDirectory = "screenshots";

    public ScreenCaptureUtil(AutomationEngine engine) {
        this.engine = engine;
        new File(saveDirectory).mkdirs();
    }

    public String captureAndSave(String prefix) {
        return captureAndSave(prefix, "png");
    }

    public String captureAndSave(String prefix, String format) {
        BufferedImage image = engine.captureScreen();
        if (image == null) return null;

        String filename = prefix + "_" + getTimestamp() + "." + format;
        String filepath = saveDirectory + File.separator + filename;

        try {
            File file = new File(filepath);
            ImageIO.write(image, format, file);
            return filepath;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String captureRegionAndSave(int x, int y, int width, int height, String prefix) {
        return captureRegionAndSave(x, y, width, height, prefix, "png");
    }

    public String captureRegionAndSave(int x, int y, int width, int height, String prefix, String format) {
        BufferedImage image = engine.captureRegion(x, y, width, height);
        if (image == null) return null;

        String filename = prefix + "_" + getTimestamp() + "." + format;
        String filepath = saveDirectory + File.separator + filename;

        try {
            File file = new File(filepath);
            ImageIO.write(image, format, file);
            return filepath;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private String getTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS");
        return sdf.format(new Date());
    }

    public String getSaveDirectory() {
        return saveDirectory;
    }

    public void setSaveDirectory(String directory) {
        this.saveDirectory = directory;
        new File(saveDirectory).mkdirs();
    }

    public BufferedImage getScreen() {
        return engine.captureScreen();
    }

    public BufferedImage getRegion(int x, int y, int width, int height) {
        return engine.captureRegion(x, y, width, height);
    }
}
