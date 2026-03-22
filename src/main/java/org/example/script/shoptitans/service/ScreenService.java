package org.example.script.shoptitans.service;

import org.example.engine.AutomationEngine;
import org.example.model.MatchResult;
import org.example.script.Path;
import org.example.script.Service;

/**
 * @author: SreenService
 * @date: 2026/3/21
 * @description: 页面业务
 */

public class ScreenService extends Service {
    public ScreenService(AutomationEngine engine){
        super(engine);
    }

    //判断是否制作页面
    public boolean isMakeScreen(){
        MatchResult result = engine.findImage("make.png");

        if (!result.isFound()) {
            return false;
        }
        return true;
    }
}
