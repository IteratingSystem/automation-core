package org.example.util;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Log {
    
    public enum Level {
        DEBUG("[D]", ""),
        INFO("[I]", ""),
        WARN("[W]", "\u001B[33m"),
        ERROR("[E]", "\u001B[31m");
        
        private final String tag;
        private final String color;
        
        Level(String tag, String color) {
            this.tag = tag;
            this.color = color;
        }
        
        public String getTag() {
            return tag;
        }
        
        public String getColor() {
            return color;
        }
    }
    
    private static final String RESET = "\u001B[0m";
    
    private static Level currentLevel = Level.DEBUG;
    private static boolean enableTimestamp = true;
    private static boolean enableThread = false;
    private static boolean enableColor = true;
    
    public static void setLevel(Level level) {
        currentLevel = level;
    }
    
    public static void setEnableTimestamp(boolean enable) {
        enableTimestamp = enable;
    }
    
    public static void setEnableThread(boolean enable) {
        enableThread = enable;
    }
    
    public static void setEnableColor(boolean enable) {
        enableColor = enable;
    }
    
    public static void debug(String message) {
        log(Level.DEBUG, message);
    }
    
    public static void debug(String format, Object... args) {
        log(Level.DEBUG, String.format(format, args));
    }
    
    public static void info(String message) {
        log(Level.INFO, message);
    }
    
    public static void info(String format, Object... args) {
        log(Level.INFO, String.format(format, args));
    }
    
    public static void warn(String message) {
        log(Level.WARN, message);
    }
    
    public static void warn(String format, Object... args) {
        log(Level.WARN, String.format(format, args));
    }
    
    public static void error(String message) {
        log(Level.ERROR, message);
    }
    
    public static void error(String format, Object... args) {
        log(Level.ERROR, String.format(format, args));
    }
    
    public static void error(String message, Throwable t) {
        log(Level.ERROR, message);
        for (StackTraceElement element : t.getStackTrace()) {
            log(Level.ERROR, "  at " + element.toString());
        }
    }
    
    private static void log(Level level, String message) {
        if (level.ordinal() < currentLevel.ordinal()) {
            return;
        }
        
        StringBuilder sb = new StringBuilder();
        
        if (enableTimestamp) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
            sb.append("[").append(sdf.format(new Date())).append("] ");
        }
        
        String color = (enableColor && !level.color.isEmpty()) ? level.color : "";
        String reset = (enableColor && !level.color.isEmpty()) ? RESET : "";
        
        sb.append(color).append(level.getTag()).append(reset).append(" ");
        
        if (enableThread) {
            sb.append("[").append(Thread.currentThread().getName()).append("] ");
        }
        
        sb.append(message);
        
        System.out.println(sb.toString());
    }
    
    public static void section(String title) {
        info("========================================");
        info("  " + title);
        info("========================================");
    }
    
    public static void divider() {
        info("----------------------------------------");
    }
}
