package org.example.script.shoptitans.service;

import com.badlogic.gdx.math.Vector2;
import org.example.engine.AutomationEngine;
import org.example.model.MatchResult;
import org.example.script.Path;
import org.example.script.Service;
import org.example.util.Log;

/**
 * @author: OperationService
 * @date: 2026/3/21
 * @description:
 */

public class OperationService extends Service {
    private ScreenService screenService;

    public OperationService(AutomationEngine engine,ScreenService screenService) {
        super(engine);
        this.screenService = screenService;
    }

    // 检测并关闭弹窗
    public void closeWin(){
        Log.info("检测并关闭弹窗");
        MatchResult closeImg = engine.findImage("close.png");
        if (!closeImg.isFound()) {
            Log.error("未找到弹窗!!");
            return;
        }
        Vector2 closePos = closeImg.getPos(true, 15);
        engine.click(closePos);
    }

    // 自动收获
    public void harvest(){
        MatchResult makeImg = engine.findImage("make.png");
        if (!makeImg.isFound()) {
            Log.info("当前不是制作页面,无法收获物品!");
            return;
        }

        while (true){
            Log.info("检查可收获物品!");
            MatchResult readyImage = engine.findImage("ready.png");
            if (!readyImage.isFound()){
                Log.info("当前无可收获物品!一轮收获完毕!!!");
                return;
            }

            Log.info("存在可收获物品!");
            Log.info("正在收获中...");
            //点击物品按钮
            Vector2 readyPos = readyImage.getPos(true,15);
            Log.info("点击物品按钮: (%.0f, %.0f)", readyPos.x, readyPos.y);
            engine.click(readyPos);
            engine.sleep(1500);
            
            //等待并点击收集按钮
            Log.info("检测是否需要点击收集!!");
            MatchResult result = engine.findImage("collect_def.png");
            if (result.isFound()) {
                Vector2 collectPos = result.getPos(true, 15);
                Log.info("点击收集按钮: (%.0f, %.0f), confidence=%.4f", collectPos.x, collectPos.y, result.getConfidence());
                engine.click(collectPos);
                Log.info("收集按钮已点击!!");
            } else {
                Log.info("没有等待到收集图片!!");
            }
        }
    }

    // 制作上一个物品
    public void makePreviousItem(){
        MatchResult makeImg = engine.findImage("make.png");
        if (!makeImg.isFound()) {
            Log.info("当前不是制作页面,无法制作物品!");
            return;
        }

        // 点击制作
        Vector2 makePos = makeImg.getPos(true, 10);
        engine.click(makePos);

        // 是否弹出制作栏位已满
        MatchResult matchResult = engine.waitForImage("unlock_slot.png", 500);
        if (matchResult.isFound()) {
            Log.info("制作栏位已满!!本轮制作结束!!");
            // 关闭弹窗
            MatchResult closeImg = engine.findImage("close.png");
            if (!closeImg.isFound()) {
                Log.error("未找到关闭弹窗按钮!!");
                return;
            }
            Vector2 closePos = closeImg.getPos(true, 15);
            engine.click(closePos);
            return;
        }

        while (true){
            // 判断是否在制作面板
            makeImg = engine.findImage("make.png");
            if (makeImg.isFound()) {
                Log.info("一轮制作完毕!!");
                return;
            }

            Vector2 itemPos = new Vector2(230,1700);
            engine.click(itemPos,30);

            // 判断是否缺材料
            MatchResult noMaterialsImg = engine.waitForImage("no_materials.png", 500);
            if (noMaterialsImg.isFound()) {
                // 关闭弹窗x2(有一个是制作面板)
                MatchResult closeImg = engine.findImage("close.png");
                if (!closeImg.isFound()) {
                    Log.error("未找到关闭弹窗按钮!!");
                    return;
                }
                Vector2 closePos = closeImg.getPos(true, 15);
                engine.click(closePos);

                closeImg = engine.findImage("close.png");
                if (!closeImg.isFound()) {
                    Log.error("未找到关闭弹窗按钮!!");
                    return;
                }
                closePos = closeImg.getPos(true, 15);
                engine.click(closePos);

                Log.info("缺少材料,无法制作,一轮制作完毕!!");
                engine.sleep(500);
                return;
            }
        }
    }

    // 购买物品
    public void buyThings(){
        if (!screenService.isMakeScreen()) {
            Log.info("当前页面不是制作页面,无法购买物品!");
            return;
        }

        Log.info("检测购买气泡(黄色气泡)");
        MatchResult matchResult = engine.findImageTransparent("bubble_buy.png",80);
        if (!matchResult.isFound()) {
            Log.info("无购买气泡,一轮购买判定完毕!!");
            return;
        }
        Log.info("点击气泡");
        Vector2 pos = matchResult.getPos(true, 50, new Vector2(0, -50));
        engine.click(pos);
        engine.sleep(1000);

        //跳过对话框
        skipDialog();

        //如果有闲聊按钮则闲聊
        clickChat();

//        //等待购买按钮
//        matchResult = engine.findImage("btn_buy.png");
//        if (!matchResult.isFound()) {
//            Log.error("未找到购买按钮,是异常状态!!!");
//            return;
//        }
//        Log.info("点击购买按钮");
//        pos = matchResult.getPos(true, 20);
//        engine.click(pos);
        Log.info("点击购买/接受按钮");
        engine.sleep(500);
        pos = new Vector2(950,2390);
        engine.click(pos,40);
        engine.sleep(500);

        //跳过对话框
        skipDialog();

        Log.info("判断是否需要确认");
        matchResult = engine.waitForImage("btn_confirm.png",1000);
        if (matchResult.isFound()) {
            Log.info("需要确认");
            pos = matchResult.getPos(true,30);
            engine.click(pos);
            engine.sleep(500);
        }


    }

    // 售卖物品
    public void sell(){
        Log.info("自动售卖物品检测!!");
        if (!screenService.isMakeScreen()) {
            Log.info("当前页面不是制作页面,无法售卖物品!");
            return;
        }


        Log.info("寻找气泡");
        MatchResult matchResult = engine.findImageTransparent("bubble_sell.png");
        if (!matchResult.isFound()) {
            Log.info("未找到气泡,无人购物,一轮售卖判定结束!!");
            return;
        }

        // 点击气泡
        Log.info("点击气泡");
        Vector2 pos = matchResult.getPos(true, 200);
        engine.click(pos);


        Log.info("判断是否缺货");
        matchResult = engine.waitForImage("btn_restock.png",1000);
        if (matchResult.isFound()) {
            Log.info("缺货,点击等待");
            pos = new Vector2(640,2660);
            engine.click(pos,30);
        }
        Log.info("不缺货");


        while (true){
            // 判断是否可以出售
            engine.sleep(1500);
            MatchResult sellBtn = engine.findImage("btn_sell.png");
            if (!sellBtn.isFound()) {
                //没有售卖按钮,直接拒绝
                matchResult = engine.findImage("btn_refuse.png");
                if (!matchResult.isFound()) {
                    Log.info("没有物品可卖,一轮售卖物品结束!!");
                    return;
                }
                pos = matchResult.getPos(true,30);
                engine.click(pos);
                continue;
            }

            //如果有闲聊按钮则闲聊
            clickChat();

            Log.info("点击售卖");
            pos = sellBtn.getPos(true, 30);
            engine.click(pos);
        }
    }

    private void clickChat(){
        //如果有闲聊按钮则闲聊
        Log.info("是否可以闲聊?");
        MatchResult matchResult = engine.findImage("btn_chat.png",90);
        if (matchResult.isFound()) {
            Log.info("点击闲聊");
            Vector2 pos = matchResult.getPos(true,30);
            engine.click(pos);
            engine.sleep(500);
        }
        Log.info("无需闲聊");
    }
    private void skipDialog(){
        // 如果有对话框,则一直点击
        MatchResult matchResult;
        Vector2 pos;
        while (true){
            Log.info("检测是否存在对话框");
            matchResult = engine.findImageTransparent("dialog.png",0.85);
            if (!matchResult.isFound()) {
                Log.info("无对话框");
                return;
            }
            pos = matchResult.getPos(true, 20);
            Log.info("存在对话框并点击");
            engine.click(pos);
            engine.sleep(500);
        }
    }
}
