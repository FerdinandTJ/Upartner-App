package org.Ferdinand.JavaApp.ui.theme;

import java.awt.Color;
import java.awt.Font;

public class ModernTheme extends Theme {
    
    @Override
    public Color getPrimaryColor() {
        return new Color(63, 81, 181); // Indigo
    }
    
    @Override
    public Color getSecondaryColor() {
        return new Color(156, 39, 176); // Purple
    }
    
    @Override
    public Color getAccentColor() {
        return new Color(255, 193, 7); // Amber
    }
    
    @Override
    public Color getBackgroundColor() {
        return new Color(250, 250, 250); // Very light gray
    }
    
    @Override
    public Color getSurfaceColor() {
        return Color.WHITE;
    }
    
    @Override
    public Color getTextPrimaryColor() {
        return new Color(33, 33, 33); // Almost black
    }
    
    @Override
    public Color getTextSecondaryColor() {
        return new Color(117, 117, 117); // Medium gray
    }
    
    @Override
    public Color getSuccessColor() {
        return new Color(76, 175, 80); // Green
    }
    
    @Override
    public Color getWarningColor() {
        return new Color(255, 152, 0); // Orange
    }
    
    @Override
    public Color getErrorColor() {
        return new Color(244, 67, 54); // Red
    }
    
    @Override
    public Color getInfoColor() {
        return new Color(33, 150, 243); // Blue
    }
    
    @Override
    public Font getHeaderFont() {
        return new Font("Segoe UI", Font.BOLD, 18);
    }
    
    @Override
    public Font getBodyFont() {
        return new Font("Segoe UI", Font.PLAIN, 14);
    }
    
    @Override
    public Font getButtonFont() {
        return new Font("Segoe UI", Font.BOLD, 12);
    }
    
    @Override
    public Font getCaptionFont() {
        return new Font("Segoe UI", Font.PLAIN, 12);
    }
    
    @Override
    public int getBorderRadius() {
        return 8;
    }
    
    @Override
    public int getPadding() {
        return 12;
    }
    
    @Override
    public int getMargin() {
        return 8;
    }
}
