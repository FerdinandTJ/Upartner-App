package org.Ferdinand.JavaApp.ui.theme;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class ThemeManager {
    private static ThemeManager instance;
    private Map<String, Theme> themes;
    private Theme currentTheme;
    
    private ThemeManager() {
        themes = new HashMap<>();
        initializeThemes();
        currentTheme = themes.get("Modern"); // Default theme
    }
    
    public static ThemeManager getInstance() {
        if (instance == null) {
            instance = new ThemeManager();
        }
        return instance;
    }
    
    private void initializeThemes() {
        themes.put("Modern", new ModernTheme());
        themes.put("Dark", new DarkTheme());
        themes.put("Minimal", new MinimalTheme());
    }
    
    public Theme getCurrentTheme() {
        return currentTheme;
    }
    
    public void setTheme(String themeName) {
        Theme theme = themes.get(themeName);
        if (theme != null) {
            currentTheme = theme;
            notifyThemeChanged();
        }
    }
    
    public Set<String> getAvailableThemes() {
        return themes.keySet();
    }
    
    public Theme getTheme(String themeName) {
        return themes.get(themeName);
    }
    
    private void notifyThemeChanged() {
        // In a more complex implementation, this would notify all registered listeners
        // For now, we'll handle theme changes manually in each component
        System.out.println("Theme changed to: " + currentTheme.getName());
    }
}
