package org.example.recognition;

import org.example.model.MatchResult;
import org.example.util.Log;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;

public class ImageMatcher {
    
    public enum SearchDirection {
        TOP_TO_BOTTOM,
        BOTTOM_TO_TOP
    }
    
    private SearchDirection searchDirection = SearchDirection.TOP_TO_BOTTOM;
    private boolean transparentMode = false;

    public void setSearchDirection(SearchDirection direction) {
        this.searchDirection = direction;
    }

    public SearchDirection getSearchDirection() {
        return searchDirection;
    }

    public void setTransparentMode(boolean enabled) {
        this.transparentMode = enabled;
    }

    public boolean isTransparentMode() {
        return transparentMode;
    }

    public MatchResult match(BufferedImage screen, BufferedImage template) {
        return match(screen, template, 0.8);
    }

    public MatchResult match(BufferedImage screen, BufferedImage template, double threshold) {
        return match(screen, template, threshold, transparentMode);
    }

    public MatchResult match(BufferedImage screen, BufferedImage template, double threshold, boolean transparent) {
        if (screen == null || template == null) {
            return MatchResult.notFound();
        }

        long startTime = System.currentTimeMillis();
        
        int screenWidth = screen.getWidth();
        int screenHeight = screen.getHeight();
        int templateWidth = template.getWidth();
        int templateHeight = template.getHeight();

        if (templateWidth > screenWidth || templateHeight > screenHeight) {
            Log.warn("Template larger than screen");
            return MatchResult.notFound();
        }

        // 提取模板像素和颜色统计
        int[] templatePixels = new int[templateWidth * templateHeight];
        int[] templateGray = new int[templateWidth * templateHeight];
        long sumR = 0, sumG = 0, sumB = 0;
        int count = 0;
        
        for (int y = 0; y < templateHeight; y++) {
            for (int x = 0; x < templateWidth; x++) {
                int argb = template.getRGB(x, y);
                int idx = y * templateWidth + x;
                
                if (transparent) {
                    int a = (argb >> 24) & 0xFF;
                    if (a < 128) {
                        templatePixels[idx] = -1;
                        templateGray[idx] = -1;
                        continue;
                    }
                }
                
                templatePixels[idx] = argb;
                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;
                templateGray[idx] = (r + g + b) / 3;
                
                sumR += r;
                sumG += g;
                sumB += b;
                count++;
            }
        }
        
        int avgR = count > 0 ? (int)(sumR / count) : 0;
        int avgG = count > 0 ? (int)(sumG / count) : 0;
        int avgB = count > 0 ? (int)(sumB / count) : 0;
        int avgGray = (avgR + avgG + avgB) / 3;

        // 提取屏幕像素
        int[] screenPixels;
        if (screen.getType() == BufferedImage.TYPE_INT_ARGB || screen.getType() == BufferedImage.TYPE_INT_RGB) {
            screenPixels = ((DataBufferInt) screen.getRaster().getDataBuffer()).getData();
        } else {
            screenPixels = new int[screenWidth * screenHeight];
            for (int i = 0; i < screenPixels.length; i++) {
                screenPixels[i] = screen.getRGB(i % screenWidth, i / screenWidth);
            }
        }

        // 多线程搜索
        int threads = Runtime.getRuntime().availableProcessors();
        int[] results = new int[threads];
        int[] resultX = new int[threads];
        int[] resultY = new int[threads];
        
        Thread[] workers = new Thread[threads];
        int rowsPerThread = (screenHeight - templateHeight + 1) / threads;
        if (rowsPerThread < 10) rowsPerThread = screenHeight - templateHeight + 1;

        final int searchStep = 6;
        final int sampleStep = 2;

        for (int t = 0; t < threads; t++) {
            final int threadId = t;
            final int startY, endY;
            
            if (searchDirection == SearchDirection.BOTTOM_TO_TOP) {
                startY = screenHeight - templateHeight - rowsPerThread * (threads - 1 - t);
                endY = Math.min(startY + rowsPerThread, screenHeight - templateHeight + 1);
            } else {
                startY = rowsPerThread * t;
                endY = Math.min(startY + rowsPerThread, screenHeight - templateHeight + 1);
            }
            
            workers[t] = new Thread(() -> {
                int best = 0;
                int bestX = -1, bestY = -1;
                
                for (int y = startY; y < endY; y += searchStep) {
                    int screenRowOffset = y * screenWidth;
                    for (int x = 0; x <= screenWidth - templateWidth; x += searchStep) {
                        
                        // 快速颜色预检查
                        int colorDiff = quickColorCheck(screenPixels, screenWidth, screenRowOffset, x, 
                                                     templateWidth, templateHeight, avgR, avgG, avgB);
                        if (colorDiff > 100) continue;
                        
                        // 计算匹配度
                        int match = calculateMatch(screenPixels, screenWidth, screenRowOffset, x,
                                                templatePixels, templateGray, templateWidth, templateHeight,
                                                transparent, sampleStep);
                        
                        if (match > best) {
                            best = match;
                            bestX = x;
                            bestY = y;
                        }
                    }
                }
                
                results[threadId] = best;
                resultX[threadId] = bestX;
                resultY[threadId] = bestY;
            });
            workers[t].start();
        }

        for (Thread worker : workers) {
            try {
                worker.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // 找最佳结果
        int bestValue = 0;
        int bestX = -1, bestY = -1;
        for (int t = 0; t < threads; t++) {
            if (results[t] > bestValue) {
                bestValue = results[t];
                bestX = resultX[t];
                bestY = resultY[t];
            }
        }

        double confidence = bestValue / 255.0;

        long elapsed = System.currentTimeMillis() - startTime;
        Log.debug("Image match: bestMatch=%.4f in %dms", confidence, elapsed);

        if (confidence >= threshold && bestX >= 0) {
            int centerX = bestX + templateWidth / 2;
            int centerY = bestY + templateHeight / 2;
            Point center = new Point(centerX, centerY);
            Rectangle bounds = new Rectangle(bestX, bestY, templateWidth, templateHeight);
            
            Log.info("Image found: center=(%d,%d), confidence=%.4f", centerX, centerY, confidence);
            return new MatchResult(true, center, bounds, confidence);
        }
        
        Log.debug("Image not found, best match: %.4f", confidence);
        return MatchResult.notFound();
    }

    private int quickColorCheck(int[] screenPixels, int screenWidth, int rowOffset, int x,
                               int templateWidth, int templateHeight,
                               int avgR, int avgG, int avgB) {
        int step = 8;
        long sumR = 0, sumG = 0, sumB = 0;
        int cnt = 0;
        
        for (int py = 0; py < templateHeight; py += step) {
            int screenY = rowOffset + (py * screenWidth);
            for (int px = 0; px < templateWidth; px += step) {
                int pixel = screenPixels[screenY + x + px];
                sumR += (pixel >> 16) & 0xFF;
                sumG += (pixel >> 8) & 0xFF;
                sumB += pixel & 0xFF;
                cnt++;
            }
        }
        
        if (cnt == 0) return 0;
        
        return Math.abs((int)(sumR / cnt) - avgR) + 
               Math.abs((int)(sumG / cnt) - avgG) + 
               Math.abs((int)(sumB / cnt) - avgB);
    }

    private int calculateMatch(int[] screenPixels, int screenWidth, int rowOffset, int x,
                             int[] templatePixels, int[] templateGray, int templateWidth, int templateHeight,
                             boolean transparent, int sampleStep) {
        long totalDiff = 0;
        int compared = 0;

        for (int py = 0; py < templateHeight; py += sampleStep) {
            int screenY = rowOffset + (py * screenWidth);
            int templateY = py * templateWidth;
            
            for (int px = 0; px < templateWidth; px += sampleStep) {
                int templatePixel = templatePixels[templateY + px];
                
                if (transparent && templatePixel == -1) continue;
                if (((templatePixel >> 24) & 0xFF) < 128) continue;
                
                int screenPixel = screenPixels[screenY + x + px];

                int sr = (screenPixel >> 16) & 0xFF;
                int sg = (screenPixel >> 8) & 0xFF;
                int sb = screenPixel & 0xFF;

                int tr = (templatePixel >> 16) & 0xFF;
                int tg = (templatePixel >> 8) & 0xFF;
                int tb = templatePixel & 0xFF;

                totalDiff += Math.abs(sr - tr);
                totalDiff += Math.abs(sg - tg);
                totalDiff += Math.abs(sb - tb);
                compared++;
            }
        }

        if (compared == 0) return 255;
        return (int)(255.0 - totalDiff / compared / 3.0);
    }

    public boolean exists(BufferedImage screen, BufferedImage template) {
        return exists(screen, template, 0.8);
    }

    public boolean exists(BufferedImage screen, BufferedImage template, double threshold) {
        return match(screen, template, threshold).isFound();
    }

    public Point findCenter(BufferedImage screen, BufferedImage template) {
        return findCenter(screen, template, 0.8);
    }

    public Point findCenter(BufferedImage screen, BufferedImage template, double threshold) {
        MatchResult result = match(screen, template, threshold);
        return result.isFound() ? result.getCenter() : null;
    }
}
