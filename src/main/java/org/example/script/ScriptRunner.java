package org.example.script;

import org.example.engine.AutomationEngine;
import org.example.model.MatchResult;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ScriptRunner {
    private AutomationEngine engine;
    private boolean running;
    private Map<String, Object> variables;

    public ScriptRunner(AutomationEngine engine) {
        this.engine = engine;
        this.variables = new HashMap<>();
    }

    public void run(String scriptPath) throws Exception {
        File file = new File(scriptPath);
        if (!file.exists()) {
            throw new FileNotFoundException("Script file not found: " + scriptPath);
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            run(reader);
        }
    }

    public void run(BufferedReader reader) throws Exception {
        running = true;
        String line;
        int lineNumber = 0;

        while ((line = reader.readLine()) != null && running) {
            lineNumber++;
            line = line.trim();

            if (line.isEmpty() || line.startsWith("#") || line.startsWith("//")) {
                continue;
            }

            try {
                executeLine(line);
            } catch (Exception e) {
                throw new RuntimeException("Error at line " + lineNumber + ": " + e.getMessage(), e);
            }
        }
    }

    private void executeLine(String line) throws Exception {
        String[] parts = line.split("\\s+", 2);
        String command = parts[0].toLowerCase();

        switch (command) {
            case "connect":
                handleConnect(parts);
                break;
            case "click":
                handleClick(parts);
                break;
            case "clickimage":
                handleClickImage(parts);
                break;
            case "wait":
                handleWait(parts);
                break;
            case "swipe":
                handleSwipe(parts);
                break;
            case "input":
                handleInput(parts);
                break;
            case "findimage":
                handleFindImage(parts);
                break;
            case "findtext":
                handleFindText(parts);
                break;
            case "if":
                handleIf(parts);
                break;
            case "while":
                handleWhile(parts);
                break;
            case "set":
                handleSet(parts);
                break;
            case "back":
                engine.pressBack();
                break;
            case "home":
                engine.pressHome();
                break;
            case "enter":
                engine.pressEnter();
                break;
            case "sleep":
                handleSleep(parts);
                break;
            case "log":
                handleLog(parts);
                break;
            case "stop":
                running = false;
                break;
            default:
                throw new IllegalArgumentException("Unknown command: " + command);
        }
    }

    private void handleConnect(String[] parts) throws Exception {
        if (parts.length < 2) {
            throw new IllegalArgumentException("connect requires device serial");
        }
        String serial = parts[1].trim();
        if (!engine.connect(serial)) {
            throw new RuntimeException("Failed to connect to device: " + serial);
        }
    }

    private void handleClick(String[] parts) throws Exception {
        if (parts.length < 2) {
            throw new IllegalArgumentException("click requires coordinates");
        }
        String coords = parts[1].trim();
        String[] xy = coords.split(",");
        if (xy.length != 2) {
            throw new IllegalArgumentException("Invalid coordinates format");
        }
        int x = evaluateExpression(xy[0].trim());
        int y = evaluateExpression(xy[1].trim());
        engine.click(x, y);
    }

    private void handleClickImage(String[] parts) throws Exception {
        if (parts.length < 2) {
            throw new IllegalArgumentException("clickimage requires image path");
        }
        String imagePath = parts[1].trim();
        double threshold = 0.8;
        if (parts.length > 2) {
            threshold = Double.parseDouble(parts[2].trim());
        }
        if (!engine.clickImage(imagePath, threshold)) {
            throw new RuntimeException("Image not found: " + imagePath);
        }
    }

    private void handleWait(String[] parts) throws Exception {
        if (parts.length < 2) {
            throw new IllegalArgumentException("wait requires duration");
        }
        String duration = parts[1].trim();
        int ms = evaluateExpression(duration);
        engine.sleep(ms);
    }

    private void handleSleep(String[] parts) throws Exception {
        handleWait(parts);
    }

    private void handleSwipe(String[] parts) throws Exception {
        if (parts.length < 2) {
            throw new IllegalArgumentException("swipe requires coordinates");
        }
        String coords = parts[1].trim();
        String[] values = coords.split(",");
        if (values.length < 4) {
            throw new IllegalArgumentException("Invalid swipe format");
        }
        int x1 = evaluateExpression(values[0].trim());
        int y1 = evaluateExpression(values[1].trim());
        int x2 = evaluateExpression(values[2].trim());
        int y2 = evaluateExpression(values[3].trim());
        int duration = values.length > 4 ? evaluateExpression(values[4].trim()) : 300;
        engine.swipe(x1, y1, x2, y2, duration);
    }

    private void handleInput(String[] parts) throws Exception {
        if (parts.length < 2) {
            throw new IllegalArgumentException("input requires text");
        }
        String text = parts[1].trim();
        engine.inputText(text);
    }

    private void handleFindImage(String[] parts) throws Exception {
        if (parts.length < 2) {
            throw new IllegalArgumentException("findimage requires image path and variable name");
        }
        String[] args = parts[1].trim().split("\\s+");
        if (args.length < 2) {
            throw new IllegalArgumentException("findimage requires image path and variable name");
        }
        String imagePath = args[0];
        String varName = args[1];
        double threshold = args.length > 2 ? Double.parseDouble(args[2]) : 0.8;
        MatchResult result = engine.findImage(imagePath, threshold);
        variables.put(varName, result.isFound());
    }

    private void handleFindText(String[] parts) throws Exception {
        if (parts.length < 3) {
            throw new IllegalArgumentException("findtext requires text and variable name");
        }
        String[] args = parts[1].trim().split("\\s+", 2);
        String text = args[0];
        String varName = args[1];
        boolean found = engine.findTextOnScreen(text);
        variables.put(varName, found);
    }

    private void handleIf(String[] parts) throws Exception {
        // Simplified if implementation
    }

    private void handleWhile(String[] parts) throws Exception {
        // Simplified while implementation
    }

    private void handleSet(String[] parts) throws Exception {
        if (parts.length < 2) {
            throw new IllegalArgumentException("set requires variable name and value");
        }
        String[] args = parts[1].trim().split("=", 2);
        if (args.length != 2) {
            throw new IllegalArgumentException("Invalid set format");
        }
        String varName = args[0].trim();
        String value = args[1].trim();
        variables.put(varName, evaluateExpression(value));
    }

    private void handleLog(String[] parts) throws Exception {
        if (parts.length < 2) {
            return;
        }
        String message = parts[1].trim();
        System.out.println("[LOG] " + message);
    }

    private int evaluateExpression(String expr) {
        expr = expr.trim();
        if (variables.containsKey(expr)) {
            Object value = variables.get(expr);
            if (value instanceof Integer) {
                return (Integer) value;
            } else if (value instanceof Double) {
                return ((Double) value).intValue();
            }
        }
        try {
            return Integer.parseInt(expr);
        } catch (NumberFormatException e) {
            return Integer.parseInt(evaluateMathExpression(expr));
        }
    }

    private String evaluateMathExpression(String expr) {
        Pattern pattern = Pattern.compile("(\\d+)\\s*([+\\-*/])\\s*(\\d+)");
        Matcher matcher = pattern.matcher(expr);
        if (matcher.matches()) {
            int a = Integer.parseInt(matcher.group(1));
            String op = matcher.group(2);
            int b = Integer.parseInt(matcher.group(3));
            int result = 0;
            switch (op) {
                case "+":
                    result = a + b;
                    break;
                case "-":
                    result = a - b;
                    break;
                case "*":
                    result = a * b;
                    break;
                case "/":
                    result = a / b;
                    break;
            }
            return String.valueOf(result);
        }
        return expr;
    }

    public boolean isRunning() {
        return running;
    }

    public void stop() {
        running = false;
    }

    public Map<String, Object> getVariables() {
        return variables;
    }

    public void setVariable(String name, Object value) {
        variables.put(name, value);
    }

    public Object getVariable(String name) {
        return variables.get(name);
    }
}
