# Cross-Platform Automation Tool

一个跨平台自动化工具，支持 Android (ADB) 和 Windows 平台的图像识别、OCR文字识别和自动化脚本执行。

## 功能特性

1. **ADB连接管理**
   - 连接Android设备
   - 获取设备列表和信息
   - 屏幕分辨率获取

2. **图像识别**
   - 模板匹配识别图片
   - 自定义匹配阈值
   - 获取图片在屏幕中的位置

3. **OCR文字识别**
   - 区域截图后识别文字
   - 全屏文字识别
   - 查找特定文字

4. **坐标操作**
   - 点击坐标
   - 长按
   - 双击
   - 滑动
   - 按键操作

5. **脚本执行**
   - 支持简单的脚本语言
   - 变量支持
   - 条件判断（简化版）

## 快速开始

### 1. 环境要求

- Java 8 或更高版本
- Android SDK Platform Tools (adb)
- Tesseract OCR (可选，用于文字识别)

### 2. 基本使用

```java
import org.example.engine.AutomationEngine;

public class Main {
    public static void main(String[] args) {
        AutomationEngine engine = new AutomationEngine();
        
        // 连接设备
        engine.connect("127.0.0.1:5555");
        
        // 查找图片
        boolean found = engine.findImageOnScreen("button.png");
        
        // 点击图片
        engine.clickImage("button.png");
        
        // 识别文字
        String text = engine.recognizeScreen();
        
        // 查找文字
        boolean hasText = engine.findTextOnScreen("登录");
        
        // 点击坐标
        engine.click(540, 960);
        
        // 滑动
        engine.swipe(540, 1200, 540, 400, 500);
    }
}
```

### 3. 脚本执行

```bash
# 连接设备
connect 127.0.0.1:5555

# 等待设备连接
wait 2000

# 点击屏幕上的某个位置
click 540, 960

# 查找并点击图片
clickimage button.png 0.8

# 输入文本
input Hello World

# 按返回键
back
```

## API文档

### AutomationEngine

主要入口类，提供所有自动化功能。

#### 连接管理

- `connect(String serial)` - 连接设备
- `isConnected()` - 检查是否连接

#### 图像识别

- `findImageOnScreen(String templatePath)` - 查找图片是否存在
- `findImage(String templatePath)` - 查找图片并返回位置
- `findImage(String templatePath, double threshold)` - 自定义阈值查找
- `clickImage(String templatePath)` - 查找并点击图片

#### OCR识别

- `recognizeScreen()` - 识别全屏文字
- `recognizeText(int x, int y, int width, int height)` - 识别区域文字
- `findTextOnScreen(String text)` - 查找文字是否存在
- `findTextInRegion(int x, int y, int width, int height, String text)` - 区域查找文字

#### 坐标操作

- `click(int x, int y)` - 点击坐标
- `longClick(int x, int y, int duration)` - 长按
- `doubleClick(int x, int y)` - 双击
- `swipe(int x1, int y1, int x2, int y2, int duration)` - 滑动
- `pressBack()` - 返回键
- `pressHome()` - Home键
- `pressEnter()` - 确认键
- `inputText(String text)` - 输入文本

#### 截图

- `captureScreen()` - 截取全屏
- `captureRegion(int x, int y, int width, int height)` - 区域截图

#### 工具方法

- `sleep(int milliseconds)` - 等待

### MatchResult

图像匹配结果

- `isFound()` - 是否找到
- `getX()`, `getY()` - 中心坐标
- `getCenter()` - 中心点
- `getBounds()` - 匹配区域
- `getConfidence()` - 匹配置信度

### ScriptRunner

脚本执行器

- `run(String scriptPath)` - 执行脚本文件
- `stop()` - 停止执行
- `setVariable(String name, Object value)` - 设置变量
- `getVariable(String name)` - 获取变量

## 脚本命令

| 命令 | 说明 | 示例 |
|------|------|------|
| connect | 连接设备 | `connect 127.0.0.1:5555` |
| click | 点击坐标 | `click 540, 960` |
| clickimage | 点击图片 | `clickimage button.png 0.8` |
| wait/sleep | 等待(毫秒) | `wait 1000` |
| swipe | 滑动 | `swipe 540, 1200 540, 400 500` |
| input | 输入文本 | `input Hello` |
| back | 返回键 | `back` |
| home | Home键 | `home` |
| enter | 确认键 | `enter` |
| findimage | 查找图片 | `findimage button.png result` |
| findtext | 查找文字 | `findtext 登录 found` |
| set | 设置变量 | `set x 100` |
| log | 日志输出 | `log message` |
| stop | 停止脚本 | `stop` |

## 项目结构

```
src/main/java/org/example/
├── Main.java                 # 主程序入口
├── adb/
│   └── AdbConnector.java     # ADB连接管理
├── action/
│   └── ClickAction.java      # 点击操作
├── capture/
│   └── ScreenCapture.java    # 屏幕截图
├── engine/
│   └── AutomationEngine.java # 自动化引擎
├── model/
│   ├── DeviceInfo.java       # 设备信息
│   ├── MatchResult.java      # 匹配结果
│   └── Rect.java             # 矩形区域
├── ocr/
│   └── OcrProcessor.java      # OCR文字识别
├── recognition/
│   └── ImageMatcher.java     # 图像匹配
└── script/
    └── ScriptRunner.java     # 脚本执行器
```

## OCR配置

使用OCR功能需要安装Tesseract：

1. 下载Tesseract: https://github.com/UB-Mannheim/tesseract/wiki
2. 安装并配置到系统PATH
3. 下载中文语言包 (chi_sim)

## 注意事项

1. 确保设备已启用USB调试
2. 使用模拟器时，确保ADB端口正确配置
3. 图像匹配需要准备清晰的模板图片
4. OCR识别效果依赖于截图质量和语言包

## License

MIT License
