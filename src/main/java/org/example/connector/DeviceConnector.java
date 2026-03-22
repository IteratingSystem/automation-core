package org.example.connector;

import java.awt.image.BufferedImage;

public interface DeviceConnector {
    
    boolean connect(String deviceId);
    
    boolean isConnected();
    
    void disconnect();
    
    BufferedImage captureScreen();
    
    void click(int x, int y);
    
    void longClick(int x, int y, int duration);
    
    void doubleClick(int x, int y);
    
    void swipe(int x1, int y1, int x2, int y2, int duration);
    
    void pressKey(int keyCode);
    
    void inputText(String text);
    
    String executeCommand(String... args);
    
    String getDeviceId();
    
    DeviceType getType();
    
    enum DeviceType {
        ANDROID,
        WINDOWS
    }
}
