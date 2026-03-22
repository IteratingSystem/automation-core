package org.example.connector;

import org.example.util.Log;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.concurrent.TimeUnit;

public class AndroidConnector implements DeviceConnector {
    
    private String adbPath;
    private String deviceId;
    private Process process;
    private final Object screenshotLock = new Object();

    public AndroidConnector() {
        this.adbPath = "adb";
    }

    public AndroidConnector(String adbPath) {
        this.adbPath = adbPath;
    }

    @Override
    public boolean connect(String deviceId) {
        if (deviceId == null || deviceId.isEmpty() || deviceId.equals("auto")) {
            return connectToFirstDevice();
        }
        this.deviceId = deviceId;
        String output = executeCommand("devices");
        return output.contains(deviceId + "\tdevice") || output.contains(deviceId + " device");
    }

    private boolean connectToFirstDevice() {
        String output = executeCommand("devices");
        String[] lines = output.split("\n");
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split("\\s+");
            if (parts.length >= 2 && "device".equals(parts[1])) {
                this.deviceId = parts[0];
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isConnected() {
        if (deviceId == null) return false;
        String output = executeCommand("devices");
        String[] lines = output.split("\n");
        for (String line : lines) {
            if (line.trim().contains(deviceId) && line.trim().contains("device")) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void disconnect() {
        executeCommand("disconnect", deviceId);
        deviceId = null;
    }

    @Override
    public BufferedImage captureScreen() {
        synchronized (screenshotLock) {
            for (int retry = 0; retry < 3; retry++) {
                try {
                    byte[] imageData = executeCommandRaw("exec-out", "screencap", "-p");
                    
                    if (imageData != null && imageData.length > 1000) {
                        ByteArrayInputStream bais = new ByteArrayInputStream(imageData);
                        BufferedImage image = ImageIO.read(bais);
                        
                        if (image != null) {
                            return convertToArgb(image);
                        }
                    }
                } catch (Exception e) {
                    Log.warn("截图失败，重试 %d/3: %s", retry + 1, e.getMessage());
                }
            }
            return null;
        }
    }

    private BufferedImage convertToArgb(BufferedImage image) {
        if (image.getType() == BufferedImage.TYPE_INT_ARGB || image.getType() == BufferedImage.TYPE_INT_RGB) {
            return image;
        }
        BufferedImage converted = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = converted.createGraphics();
        g.drawImage(image, 0, 0, null);
        g.dispose();
        return converted;
    }

    @Override
    public void click(int x, int y) {
        int delay = 50 + (int)(Math.random() * 100);
        executeCommand("shell", "input", "swipe",
            String.valueOf(x), String.valueOf(y),
            String.valueOf(x), String.valueOf(y),
            String.valueOf(delay));
    }

    @Override
    public void longClick(int x, int y, int duration) {
        executeCommand("shell", "input", "swipe", 
            String.valueOf(x), String.valueOf(y),
            String.valueOf(x), String.valueOf(y),
            String.valueOf(duration));
    }

    @Override
    public void doubleClick(int x, int y) {
        click(x, y);
        try { Thread.sleep(100); } catch (InterruptedException e) {}
        click(x, y);
    }

    @Override
    public void swipe(int x1, int y1, int x2, int y2, int duration) {
        executeCommand("shell", "input", "swipe",
            String.valueOf(x1), String.valueOf(y1),
            String.valueOf(x2), String.valueOf(y2),
            String.valueOf(duration));
    }

    @Override
    public void pressKey(int keyCode) {
        executeCommand("shell", "input", "keyevent", String.valueOf(keyCode));
    }

    @Override
    public void inputText(String text) {
        String escaped = text.replace(" ", "%s");
        executeCommand("shell", "input", "text", escaped);
    }

    @Override
    public String executeCommand(String... args) {
        try {
            java.util.List<String> command = new java.util.ArrayList<>();
            command.add(adbPath);
            if (deviceId != null) {
                command.add("-s");
                command.add(deviceId);
            }
            for (String arg : args) {
                command.add(arg);
            }

            ProcessBuilder builder = new ProcessBuilder(command);
            builder.redirectErrorStream(true);
            Process p = builder.start();

            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }

            p.waitFor(30, TimeUnit.SECONDS);
            return output.toString().trim();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    public byte[] executeCommandRaw(String... args) {
        try {
            java.util.List<String> command = new java.util.ArrayList<>();
            command.add(adbPath);
            if (deviceId != null) {
                command.add("-s");
                command.add(deviceId);
            }
            for (String arg : args) {
                command.add(arg);
            }

            ProcessBuilder builder = new ProcessBuilder(command);
            builder.redirectErrorStream(true);
            Process p = builder.start();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try (InputStream is = p.getInputStream()) {
                byte[] buffer = new byte[8192];
                int len;
                while ((len = is.read(buffer)) != -1) {
                    baos.write(buffer, 0, len);
                }
            }

            p.waitFor(30, TimeUnit.SECONDS);
            return baos.toByteArray();
        } catch (Exception e) {
            e.printStackTrace();
            return new byte[0];
        }
    }

    @Override
    public String getDeviceId() {
        return deviceId;
    }

    @Override
    public DeviceType getType() {
        return DeviceType.ANDROID;
    }
}
