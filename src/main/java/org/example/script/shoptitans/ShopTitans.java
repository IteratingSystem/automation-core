package org.example.script.shoptitans;

import org.example.engine.AutomationEngine;
import org.example.script.shoptitans.service.OperationService;
import org.example.script.shoptitans.service.ScreenService;
import org.example.util.Log;

public class ShopTitans {
    
    private final AutomationEngine engine;
    private ScreenService screenService;
    private OperationService operationService;

    public ShopTitans(AutomationEngine engine) {
        this.engine = engine;
    }

    public void run() {
        Log.section("传奇商店自动化程序启动...");
        
        if (!engine.isConnected()) {
            Log.error("设备未连接!");
            return;
        }
        Log.info("设备已连接");

        Log.info("初始化游戏业务...");
        screenService = new ScreenService(engine);
        operationService = new OperationService(engine, screenService);
        Log.info("初始化游戏业务完成");

        Log.info("进入脚本循环...");
        int loopCount = 0;
        
        while (true) {
            loopCount++;
            Log.info("循环次数: %d", loopCount);

            //自动收获
            operationService.harvest();
            engine.sleep(500);
            //自动制造
            operationService.makePreviousItem();
            engine.sleep(500);
            //自动购买
            operationService.buyThings();
            engine.sleep(500);
            //自动售出
            operationService.sell();
            engine.sleep(500);
        }
    }
}
