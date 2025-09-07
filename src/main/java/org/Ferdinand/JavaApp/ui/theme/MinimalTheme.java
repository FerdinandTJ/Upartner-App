package org.Ferdinand.JavaApp.ui.theme;

import java.awt.Color;
import java.awt.Font;

public class MinimalTheme extends Theme {
    
    @Override
    public Color getPrimaryColor() {
        return new Color(51, 51, 51); // Dark gray
    }
    
    @Override
    public Color getSecondaryColor() {
        return new Color(102, 102, 102); // Medium gray
    }
    
    @Override
    public Color getAccentColor() {
        return new Color(0, 123, 255); // Blue
    }
    
    @Override
    public Color getBackgroundColor() {
        return Color.WHITE;
    }
    
    @Override
    public Color getSurfaceColor() {
        return new Color(248, 249, 250); // Very light gray
    }
    
    @Override
    public Color getTextPrimaryColor() {
        return new Color(33, 33, 33);
    }
    
    @Override
    public Color getTextSecondaryColor() {
        return new Color(102, 102, 102);
    }
    
    @Override
    public Color getSuccessColor() {
        return new Color(40, 167, 69);
    }
    
    @Override
    public Color getWarningColor() {
        return new Color(255, 193, 7);
    }
    
    @Override
    public Color getErrorColor() {
        return new Color(220, 53, 69);
    }
    
    @Override
    public Color getInfoColor() {
        return new Color(23, 162, 184);
    }
    
    @Override
    public Font getHeaderFont() {
        return new Font("Inter", Font.BOLD, 18);
    }
    
    @Override
    public Font getBodyFont() {
        return new Font("Inter", Font.PLAIN, 14);
    }
    
    @Override
    public Font getButtonFont() {
        return new Font("Inter", Font.BOLD, 12);
    }
    
    @Override
    public Font getCaptionFont() {
        return new Font("Inter", Font.PLAIN, 11);
    }
    
    @Override
    public int getBorderRadius() {
        return 4;
    }
    
    @Override
    public int getPadding() {
        return 16;
    }
    
    @Override
    public int getMargin() {
        return 12;
    }
}
