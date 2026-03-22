# 快速入门指南

## 1. 项目结构

```
automation-android/
├── src/main/java/org/example/
│   ├── Main.java                 # 主程序入口
│   ├── UsageExample.java         # 使用示例
│   ├── adb/
│   │   └── AdbConnector.java     # ADB连接管理
│   ├── action/
│   │   └── ClickAction.java      # 点击操作
│   ├── capture/
│   │   └── ScreenCapture.java    # 屏幕截图
│   ├── engine/
│   │   └── AutomationEngine.java # 自动化引擎（核心）
│   ├── model/
│   │   ├── DeviceInfo.java       # 设备信息
│   │   ├── MatchResult.java      # 匹配结果
│   │   └── Rect.java             # 矩形区域
│   ├── ocr/
│   │   └── OcrProcessor.java     # OCR文字识别
│   ├── recognition/
│   │   └── ImageMatcher.java     # 图像匹配
│   ├── script/
│   │   └── ScriptRunner.java     # 脚本执行器
│   └── util/
│       ├── WaitUtils.java        # 等待工具
│       └── ScreenCaptureUtil.java # 截图工具
├── scripts/
│   └── example.txt               # 脚本示例
└── README.md                     # 详细文档
```

## 2. 基本使用

### 2.1 创建引擎并连接设备

```java
import org.example.engine.AutomationEngine;

AutomationEngine engine = new AutomationEngine();
engine.connect("127.0.0.1:5555");
```

### 2.2 图像识别与点击

**识别图片是否在屏幕中：**
```java
boolean found = engine.findImageOnScreen("templates/button.png");
```

**获取图片在屏幕中的位置：**
```java
MatchResult result = engine.findImage("templates/button.png");
if (result.isFound()) {
    int x = result.getX();  // 图片中心X坐标
    int y = result.getY();  // 图片中心Y坐标
    System.out.println("Found at: (" + x + ", " + y + ")");
}
```

**查找并点击图片：**
```java
boolean success = engine.clickImage("templates/button.png");
```

### 2.3 模拟点击坐标

```java
// 普通点击
engine.click(540, 960);

// 长按（1000毫秒）
engine.longClick(540, 960, 1000);

// 双击
engine.doubleClick(540, 960);
```

### 2.4 区域截图并识别文字

```java
// 识别整个屏幕的文字
String screenText = engine.recognizeScreen();

// 识别特定区域的文字
String regionText = engine.recognizeText(100, 200, 300, 50);

// 查找特定文字是否在屏幕上
boolean hasText = engine.findTextOnScreen("登录");

// 在特定区域查找文字
boolean hasTextInRegion = engine.findTextInRegion(100, 200, 300, 50, "按钮");
```

## 3. 常用操作

### 3.1 滑动操作
```java
// 从(540, 1200)滑动到(540, 400)，持续500毫秒
engine.swipe(540, 1200, 540, 400, 500);
```

### 3.2 按键操作
```java
engine.pressBack();      // 返回键
engine.pressHome();      // Home键
engine.pressEnter();     // 确认键
```

### 3.3 输入文本
```java
engine.inputText("Hello World");
```

### 3.4 截图
```java
BufferedImage screenshot = engine.captureScreen();
BufferedImage region = engine.captureRegion(100, 200, 300, 400);
```

### 3.5 等待
```java
engine.sleep(1000);  // 等待1秒
```

## 4. 等待工具

```java
import org.example.util.WaitUtils;

// 等待图片出现（最多10秒）
MatchResult result = WaitUtils.waitForImage(
    engine, 
    "templates/loading.png", 
    10000
);

// 等待文字出现（最多5秒）
boolean found = WaitUtils.waitForText(
    engine, 
    "完成", 
    5000
);

// 等待图片消失（最多10秒）
boolean disappeared = WaitUtils.waitForDisappear(
    engine, 
    "templates/loading.png", 
    10000
);
```

## 5. 脚本执行

### 5.1 创建脚本文件

```bash
# scripts/my_script.txt
connect 127.0.0.1:5555
wait 2000
click 540, 960
clickimage button.png 0.8
input Hello World
back
```

### 5.2 运行脚本

```java
import org.example.engine.AutomationEngine;
import org.example.script.ScriptRunner;

AutomationEngine engine = new AutomationEngine();
ScriptRunner runner = new ScriptRunner(engine);
runner.run("scripts/my_script.txt");
```

## 6. 实用示例

### 6.1 自动化登录

```java
// 等待登录页面
WaitUtils.waitForImage(engine, "templates/login.png", 10000);

// 输入用户名
engine.clickImage("templates/username_field.png");
engine.inputText("myuser");
engine.sleep(300);

// 输入密码
engine.clickImage("templates/password_field.png");
engine.inputText("mypassword");
engine.sleep(300);

// 点击登录
engine.clickImage("templates/login_button.png");

// 等待登录成功
boolean success = WaitUtils.waitForImage(
    engine, 
    "templates/home.png", 
    15000
).isFound();
```

### 6.2 循环点击直到成功

```java
for (int i = 0; i < 5; i++) {
    if (engine.clickImage("templates/start_button.png")) {
        System.out.println("Clicked successfully");
        break;
    }
    engine.sleep(1000);
}
```

## 7. 完整示例

```java
import org.example.engine.AutomationEngine;
import org.example.util.WaitUtils;
import org.example.util.ScreenCaptureUtil;

public class CompleteExample {
    public static void main(String[] args) {
        AutomationEngine engine = new AutomationEngine();
        
        // 连接设备
        if (!engine.connect("127.0.0.1:5555")) {
            System.out.println("连接失败");
            return;
        }
        System.out.println("已连接到设备");
        
        // 截图工具
        ScreenCaptureUtil captureUtil = new ScreenCaptureUtil(engine.getScreenCapture());
        captureUtil.captureAndSave("initial");
        
        // 1. 查找并点击按钮
        if (engine.clickImage("templates/start.png")) {
            System.out.println("点击了开始按钮");
            engine.sleep(1000);
        }
        
        // 2. 等待加载完成
        boolean loaded = WaitUtils.waitForImage(
            engine, 
            "templates/loaded.png", 
            15000
        ).isFound();
        
        if (loaded) {
            System.out.println("加载完成");
            
            // 3. 输入内容
            engine.click(400, 300);
            engine.inputText("Test Input");
            engine.sleep(500);
            
            // 4. 确认
            engine.pressEnter();
            engine.sleep(2000);
            
            // 5. 保存结果截图
            captureUtil.captureAndSave("result");
            
            // 6. 验证结果
            if (engine.findTextOnScreen("Success")) {
                System.out.println("操作成功！");
            }
        }
        
        // 清理
        engine.pressBack();
        engine.pressHome();
    }
}
```

## 8. 常见问题

### Q1: 图像匹配不准确怎么办？
- 使用更高质量的模板图片
- 调整匹配阈值：`engine.findImage(path, 0.9)`（范围0-1）
- 确保模板图片与实际屏幕比例一致

### Q2: OCR识别不准确怎么办？
- 确保安装了Tesseract和对应的语言包
- 保持截图清晰，避免模糊
- 可以对截图进行预处理（锐化、对比度调整等）

### Q3: 设备连接失败怎么办？
- 检查USB调试是否启用
- 检查设备是否授权
- 确认ADB服务是否运行：`adb start-server`
- 模拟器检查端口配置

### Q4: 如何提高脚本执行速度？
- 减少不必要的等待时间
- 使用更精确的等待条件而非固定等待
- 批量操作时合并相似操作

## 9. 下一步

- 查看 `README.md` 获取详细文档
- 查看 `scripts/example.txt` 查看脚本示例
- 查看 `UsageExample.java` 查看完整使用示例
- 根据需要扩展功能
