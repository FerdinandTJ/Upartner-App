package org.Ferdinand.JavaApp.ui.theme;

import java.awt.Color;
import java.awt.Font;

public class DarkTheme extends Theme {
    
    @Override
    public Color getPrimaryColor() {
        return new Color(187, 134, 252); // Light Purple
    }
    
    @Override
    public Color getSecondaryColor() {
        return new Color(129, 140, 248); // Light Indigo
    }
    
    @Override
    public Color getAccentColor() {
        return new Color(34, 197, 94); // Light Green
    }
    
    @Override
    public Color getBackgroundColor() {
        return new Color(17, 24, 39); // Dark gray
    }
    
    @Override
    public Color getSurfaceColor() {
        return new Color(31, 41, 55); // Slightly lighter dark gray
    }
    
    @Override
    public Color getTextPrimaryColor() {
        return new Color(243, 244, 246); // Very light gray
    }
    
    @Override
    public Color getTextSecondaryColor() {
        return new Color(156, 163, 175); // Medium gray
    }
    
    @Override
    public Color getSuccessColor() {
        return new Color(34, 197, 94); // Light Green
    }
    
    @Override
    public Color getWarningColor() {
        return new Color(251, 191, 36); // Light Yellow
    }
    
    @Override
    public Color getErrorColor() {
        return new Color(239, 68, 68); // Light Red
    }
    
    @Override
    public Color getInfoColor() {
        return new Color(59, 130, 246); // Light Blue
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
