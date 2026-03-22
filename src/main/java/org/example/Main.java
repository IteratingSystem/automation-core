package org.example;

import org.example.connector.AndroidConnector;
import org.example.connector.DeviceConnector;
import org.example.connector.WindowsConnector;
import org.example.engine.AutomationEngine;
import org.example.script.Path;
import org.example.script.shoptitans.ShopTitans;
import org.example.util.Log;

import java.util.Scanner;

public class Main {
    
    public static void main(String[] args) throws Exception {
        System.out.println("========================================");
        System.out.println("       Cross-Platform Automation");
        System.out.println("========================================");
        System.out.println("请选择平台:");
        System.out.println("1. Android (ADB)");
        System.out.println("2. Windows");
        System.out.print("请输入选择 (1/2): ");
        
        Scanner scanner = new Scanner(System.in);
        String choice = scanner.nextLine().trim();
        
        DeviceConnector connector = null;
        String templatePath = Path.SHOP_TITANS_PATH;
        
        switch (choice) {
            case "1":
                connector = new AndroidConnector();
                templatePath = Path.SHOP_TITANS_PATH;
                System.out.println("已选择 Android 平台");
                System.out.print("请输入设备序列号 (留空自动选择第一台设备): ");
                String serial = scanner.nextLine().trim();
                if (!connector.connect(serial.isEmpty() ? null : serial)) {
                    Log.error("连接 Android 设备失败");
                    return;
                }
                Log.info("已连接到 Android 设备: %s", serial);
                break;
                
            case "2":
                connector = new WindowsConnector();
                templatePath = Path.WINDOWS_SHOP_TITANS_PATH;
                System.out.println("已选择 Windows 平台");
                System.out.print("请输入窗口标题关键词 (留空使用第一个窗口): ");
                String windowTitle = scanner.nextLine().trim();
                if (windowTitle.isEmpty()) {
                    windowTitle = "";
                }
                if (!connector.connect(windowTitle)) {
                    Log.error("连接 Windows 窗口失败");
                    return;
                }
                Log.info("已连接到 Windows 窗口: %s", windowTitle);
                break;
                
            default:
                System.out.println("无效选择，默认使用 Android");
                connector = new AndroidConnector();
                break;
        }
        
        AutomationEngine engine = new AutomationEngine(connector, templatePath);
        
        ShopTitans shopTitans = new ShopTitans(engine);
        shopTitans.run();
    }
}
