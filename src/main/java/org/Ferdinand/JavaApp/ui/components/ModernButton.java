package org.Ferdinand.JavaApp.ui.components;

import org.Ferdinand.JavaApp.ui.theme.Theme;
import org.Ferdinand.JavaApp.ui.theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class ModernButton extends JButton {
    private Theme theme;
    private boolean isHovered = false;
    private boolean isPressed = false;
    private ButtonStyle style = ButtonStyle.PRIMARY;
    
    public enum ButtonStyle {
        PRIMARY, SECONDARY, OUTLINE, TEXT
    }
    
    public ModernButton(String text) {
        this(text, ButtonStyle.PRIMARY);
    }
    
    public ModernButton(String text, ButtonStyle style) {
        super(text);
        this.style = style;
        this.theme = ThemeManager.getInstance().getCurrentTheme();
        setupButton();
    }
    
    private void setupButton() {
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setFont(theme.getButtonFont());
        
        // Custom border with rounded corners
        setBorder(new RoundedBorder(theme.getBorderRadius()));
        
        // Mouse listeners for hover effects
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                repaint();
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                repaint();
            }
            
            @Override
            public void mousePressed(MouseEvent e) {
                isPressed = true;
                repaint();
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                isPressed = false;
                repaint();
            }
        });
        
        updateColors();
    }
    
    public void setButtonStyle(ButtonStyle style) {
        this.style = style;
        updateColors();
        repaint();
    }
    
    private void updateColors() {
        switch (style) {
            case PRIMARY:
                setForeground(Color.WHITE);
                break;
            case SECONDARY:
                setForeground(Color.WHITE);
                break;
            case OUTLINE:
                setForeground(theme.getPrimaryColor());
                break;
            case TEXT:
                setForeground(theme.getPrimaryColor());
                break;
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int width = getWidth();
        int height = getHeight();
        
        // Create rounded rectangle
        RoundRectangle2D roundRect = new RoundRectangle2D.Float(
            0, 0, width, height, theme.getBorderRadius(), theme.getBorderRadius()
        );
        
        // Draw background based on style and state
        Color bgColor = getBackgroundColor();
        if (bgColor != null) {
            g2d.setColor(bgColor);
            g2d.fill(roundRect);
        }
        
        // Draw border for outline style
        if (style == ButtonStyle.OUTLINE) {
            g2d.setColor(theme.getPrimaryColor());
            g2d.setStroke(new BasicStroke(2f));
            g2d.draw(roundRect);
        }
        
        g2d.dispose();
        
        // Draw text
        super.paintComponent(g);
    }
    
    private Color getBackgroundColor() {
        switch (style) {
            case PRIMARY:
                if (isPressed) {
                    return darkenColor(theme.getPrimaryColor(), 0.2f);
                } else if (isHovered) {
                    return darkenColor(theme.getPrimaryColor(), 0.1f);
                } else {
                    return theme.getPrimaryColor();
                }
            case SECONDARY:
                if (isPressed) {
                    return darkenColor(theme.getSecondaryColor(), 0.2f);
                } else if (isHovered) {
                    return darkenColor(theme.getSecondaryColor(), 0.1f);
                } else {
                    return theme.getSecondaryColor();
                }
            case OUTLINE:
                if (isPressed) {
                    return theme.getPrimaryColor();
                } else if (isHovered) {
                    return lightenColor(theme.getPrimaryColor(), 0.9f);
                } else {
                    return null; // Transparent
                }
            case TEXT:
                if (isPressed) {
                    return lightenColor(theme.getPrimaryColor(), 0.8f);
                } else if (isHovered) {
                    return lightenColor(theme.getPrimaryColor(), 0.9f);
                } else {
                    return null; // Transparent
                }
            default:
                return theme.getPrimaryColor();
        }
    }
    
    private Color darkenColor(Color color, float factor) {
        int r = Math.max(0, (int) (color.getRed() * (1 - factor)));
        int g = Math.max(0, (int) (color.getGreen() * (1 - factor)));
        int b = Math.max(0, (int) (color.getBlue() * (1 - factor)));
        return new Color(r, g, b, color.getAlpha());
    }
    
    private Color lightenColor(Color color, float factor) {
        int r = Math.min(255, (int) (color.getRed() + (255 - color.getRed()) * factor));
        int g = Math.min(255, (int) (color.getGreen() + (255 - color.getGreen()) * factor));
        int b = Math.min(255, (int) (color.getBlue() + (255 - color.getBlue()) * factor));
        return new Color(r, g, b, color.getAlpha());
    }
    
    public void updateTheme() {
        this.theme = ThemeManager.getInstance().getCurrentTheme();
        setFont(theme.getButtonFont());
        setBorder(new RoundedBorder(theme.getBorderRadius()));
        updateColors();
        repaint();
    }
    
    // Custom border for rounded corners
    private static class RoundedBorder extends AbstractBorder {
        private final int radius;
        
        public RoundedBorder(int radius) {
            this.radius = radius;
        }
        
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            // Border is painted in the button's paintComponent method
        }
        
        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(8, 16, 8, 16);
        }
        
        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.left = insets.right = 16;
            insets.top = insets.bottom = 8;
            return insets;
        }
    }
}
