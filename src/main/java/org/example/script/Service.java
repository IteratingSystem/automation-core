package org.example.script;

import org.example.engine.AutomationEngine;

/**
 * @author: Service
 * @date: 2026/3/21
 * @description:
 */

public abstract class Service {
    public AutomationEngine engine;

    public Service(AutomationEngine engine){
        this.engine = engine;
    }
}
