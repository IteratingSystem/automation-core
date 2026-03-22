package org.example.model;

import com.badlogic.gdx.math.Vector2;
import java.awt.*;

public class MatchResult {
    private boolean found;
    private Point center;
    private Rectangle bounds;
    private double confidence;

    public MatchResult(boolean found, Point center, Rectangle bounds, double confidence) {
        this.found = found;
        this.center = center;
        this.bounds = bounds;
        this.confidence = confidence;
    }

    public static MatchResult notFound() {
        return new MatchResult(false, null, null, 0.0);
    }

    public boolean isFound() {
        return found;
    }

    public Point getCenter() {
        return center;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public double getConfidence() {
        return confidence;
    }

    public Vector2 getPos(boolean getCenter, int maxRandomOffset) {
        return getPos(getCenter, maxRandomOffset, null);
    }

    public Vector2 getPos(boolean getCenter, Vector2 offsetPos) {
        return getPos(getCenter, 0, offsetPos);
    }

    public Vector2 getPos(boolean getCenter, int maxRandomOffset, Vector2 offsetPos) {
        if (!found || center == null) {
            return new Vector2(-1, -1);
        }
        
        float x, y;
        
        if (getCenter) {
            x = center.x;
            y = center.y;
        } else {
            x = bounds.x;
            y = bounds.y;
        }
        
        if (maxRandomOffset > 0) {
            float offsetX = (float) (Math.random() * maxRandomOffset);
            float offsetY = (float) (Math.random() * maxRandomOffset);
            x += offsetX;
            y += offsetY;
        }
        
        if (offsetPos != null) {
            x += offsetPos.x;
            y += offsetPos.y;
        }
        
        return new Vector2(x, y);
    }
    
    public int getX() {
        return center != null ? center.x : -1;
    }

    public int getY() {
        return center != null ? center.y : -1;
    }
}
