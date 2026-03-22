package org.example.connector;

import org.example.util.Log;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;

public class WindowsConnector implements DeviceConnector {
    
    private Robot robot;
    private String deviceId;
    private String windowTitle;
    private Rectangle captureRegion;
    private long windowHandle;
    private final Object screenshotLock = new Object();

    public WindowsConnector() {
        try {
            this.robot = new Robot();
            this.robot.setAutoDelay(50);
        } catch (AWTException e) {
            Log.error("Failed to create Robot: %s", e.getMessage());
        }
    }

    @Override
    public boolean connect(String windowTitle) {
        this.windowTitle = windowTitle;
        this.deviceId = windowTitle;
        
        try {
            windowHandle = findWindow(windowTitle);
            if (windowHandle != 0) {
                Log.info("已连接到 Windows 窗口: %s", windowTitle);
                updateCaptureRegion();
                return true;
            } else {
                Log.warn("未找到窗口: %s", windowTitle);
                return false;
            }
        } catch (Exception e) {
            Log.error("连接窗口失败: %s", e.getMessage());
            return false;
        }
    }

    private long findWindow(String title) {
        java.util.List<String> command = java.util.Arrays.asList(
            "powershell", "-Command",
            "[void][System.Reflection.Assembly]::LoadWithPartialName('System.Windows.Forms'); " +
            "(Get-Process | Where-Object {$_.MainWindowTitle -like '*' + '" + title + "'*'} | Select-Object -First 1).MainWindowHandle"
        );
        
        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            Process p = pb.start();
            
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line.trim());
                }
            }
            
            p.waitFor(5, java.util.concurrent.TimeUnit.SECONDS);
            String result = output.toString().trim();
            
            if (!result.isEmpty() && result.matches("\\d+")) {
                return Long.parseLong(result);
            }
        } catch (Exception e) {
            Log.warn("查找窗口失败: %s", e.getMessage());
        }
        return 0;
    }

    private void updateCaptureRegion() {
        if (windowHandle != 0) {
            try {
                String script = String.format(
                    "[void][System.Reflection.Assembly]::LoadWithPartialName('System.Windows.Forms'); " +
                    "$hwnd = %d; " +
                    "$win = [System.Windows.Forms.NativeWindow]::FromHandle([IntPtr]::new($hwnd)); " +
                    "if ($win) { $win.Bounds }",
                    windowHandle
                );
                
                int[] bounds = getWindowBounds(script);
                if (bounds != null) {
                    captureRegion = new Rectangle(bounds[0], bounds[1], bounds[2], bounds[3]);
                    Log.info("窗口区域: %d,%d %dx%d", bounds[0], bounds[1], bounds[2], bounds[3]);
                }
            } catch (Exception e) {
                Log.warn("获取窗口区域失败: %s", e.getMessage());
            }
        }
    }

    private int[] getWindowBounds(String script) {
        java.util.List<String> command = java.util.Arrays.asList(
            "powershell", "-Command", script
        );
        
        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            Process p = pb.start();
            
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line.trim());
                }
            }
            
            p.waitFor(5, java.util.concurrent.TimeUnit.SECONDS);
            String result = output.toString().trim();
            
            if (result.contains("X =") && result.contains("Y =") && result.contains("Width =") && result.contains("Height =")) {
                int x = extractValue(result, "X");
                int y = extractValue(result, "Y");
                int w = extractValue(result, "Width");
                int h = extractValue(result, "Height");
                return new int[]{x, y, w, h};
            }
        } catch (Exception e) {
            Log.warn("获取窗口边界失败: %s", e.getMessage());
        }
        return null;
    }

    private int extractValue(String text, String key) {
        String pattern = key + "\\s*=\\s*(-?\\d+)";
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = p.matcher(text);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }
        return 0;
    }

    @Override
    public boolean isConnected() {
        return windowHandle != 0 && robot != null;
    }

    @Override
    public void disconnect() {
        windowHandle = 0;
        deviceId = null;
        captureRegion = null;
    }

    @Override
    public BufferedImage captureScreen() {
        synchronized (screenshotLock) {
            try {
                if (captureRegion != null) {
                    return robot.createScreenCapture(captureRegion);
                } else {
                    Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
                    Rectangle fullScreen = new Rectangle(0, 0, screenSize.width, screenSize.height);
                    return robot.createScreenCapture(fullScreen);
                }
            } catch (Exception e) {
                Log.error("截图失败: %s", e.getMessage());
                return null;
            }
        }
    }

    @Override
    public void click(int x, int y) {
        try {
            if (captureRegion != null) {
                robot.mouseMove(captureRegion.x + x, captureRegion.y + y);
            } else {
                robot.mouseMove(x, y);
            }
            robot.mousePress(java.awt.event.InputEvent.BUTTON1_DOWN_MASK);
            robot.mouseRelease(java.awt.event.InputEvent.BUTTON1_DOWN_MASK);
        } catch (Exception e) {
            Log.error("点击失败: %s", e.getMessage());
        }
    }

    @Override
    public void longClick(int x, int y, int duration) {
        try {
            if (captureRegion != null) {
                robot.mouseMove(captureRegion.x + x, captureRegion.y + y);
            } else {
                robot.mouseMove(x, y);
            }
            robot.mousePress(java.awt.event.InputEvent.BUTTON1_DOWN_MASK);
            try { Thread.sleep(duration); } catch (InterruptedException e) {}
            robot.mouseRelease(java.awt.event.InputEvent.BUTTON1_DOWN_MASK);
        } catch (Exception e) {
            Log.error("长按失败: %s", e.getMessage());
        }
    }

    @Override
    public void doubleClick(int x, int y) {
        try {
            if (captureRegion != null) {
                robot.mouseMove(captureRegion.x + x, captureRegion.y + y);
            } else {
                robot.mouseMove(x, y);
            }
            robot.mousePress(java.awt.event.InputEvent.BUTTON1_DOWN_MASK);
            robot.mouseRelease(java.awt.event.InputEvent.BUTTON1_DOWN_MASK);
            try { Thread.sleep(50); } catch (InterruptedException e) {}
            robot.mousePress(java.awt.event.InputEvent.BUTTON1_DOWN_MASK);
            robot.mouseRelease(java.awt.event.InputEvent.BUTTON1_DOWN_MASK);
        } catch (Exception e) {
            Log.error("双击失败: %s", e.getMessage());
        }
    }

    @Override
    public void swipe(int x1, int y1, int x2, int y2, int duration) {
        try {
            if (captureRegion != null) {
                x1 += captureRegion.x;
                y1 += captureRegion.y;
                x2 += captureRegion.x;
                y2 += captureRegion.y;
            }
            
            robot.mouseMove(x1, y1);
            robot.mousePress(java.awt.event.InputEvent.BUTTON1_DOWN_MASK);
            
            int steps = duration / 10;
            for (int i = 1; i <= steps; i++) {
                int cx = x1 + (x2 - x1) * i / steps;
                int cy = y1 + (y2 - y1) * i / steps;
                robot.mouseMove(cx, cy);
                try { Thread.sleep(10); } catch (InterruptedException e) {}
            }
            
            robot.mouseRelease(java.awt.event.InputEvent.BUTTON1_DOWN_MASK);
        } catch (Exception e) {
            Log.error("滑动失败: %s", e.getMessage());
        }
    }

    @Override
    public void pressKey(int keyCode) {
        try {
            robot.keyPress(keyCode);
            robot.keyRelease(keyCode);
        } catch (Exception e) {
            Log.error("按键失败: %s", e.getMessage());
        }
    }

    @Override
    public void inputText(String text) {
        try {
            StringSelection stringSelection = new StringSelection(text);
            java.awt.datatransfer.Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            clipboard.setContents(stringSelection, null);
            
            robot.keyPress(java.awt.event.KeyEvent.VK_CONTROL);
            robot.keyPress(java.awt.event.KeyEvent.VK_V);
            robot.keyRelease(java.awt.event.KeyEvent.VK_V);
            robot.keyRelease(java.awt.event.KeyEvent.VK_CONTROL);
        } catch (Exception e) {
            Log.error("输入文本失败: %s", e.getMessage());
        }
    }

    @Override
    public String executeCommand(String... args) {
        return "";
    }

    @Override
    public String getDeviceId() {
        return deviceId;
    }

    @Override
    public DeviceType getType() {
        return DeviceType.WINDOWS;
    }

    public void setCaptureRegion(Rectangle region) {
        this.captureRegion = region;
    }

    public Rectangle getCaptureRegion() {
        return captureRegion;
    }
}
