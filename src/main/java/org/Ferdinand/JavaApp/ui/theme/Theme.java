package org.Ferdinand.JavaApp.ui.theme;

import java.awt.Color;
import java.awt.Font;

public abstract class Theme {
    
    // Colors
    public abstract Color getPrimaryColor();
    public abstract Color getSecondaryColor();
    public abstract Color getAccentColor();
    public abstract Color getBackgroundColor();
    public abstract Color getSurfaceColor();
    public abstract Color getTextPrimaryColor();
    public abstract Color getTextSecondaryColor();
    public abstract Color getSuccessColor();
    public abstract Color getWarningColor();
    public abstract Color getErrorColor();
    public abstract Color getInfoColor();
    
    // Fonts
    public abstract Font getHeaderFont();
    public abstract Font getBodyFont();
    public abstract Font getButtonFont();
    public abstract Font getCaptionFont();
    
    // Sizes
    public abstract int getBorderRadius();
    public abstract int getPadding();
    public abstract int getMargin();
    
    public String getName() {
        return this.getClass().getSimpleName().replace("Theme", "");
    }
}
