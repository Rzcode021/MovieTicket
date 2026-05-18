package com.moviebooking.ui.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.*;

public class CustomComboBox<E> extends JComboBox<E> {
    public CustomComboBox() {
        super();
        setup();
    }

    public CustomComboBox(E[] items) {
        super(items);
        setup();
    }

    private void setup() {
        setBackground(UITheme.PANEL_DARK);
        setForeground(UITheme.TEXT_PRIMARY);
        setFont(UITheme.FONT_REGULAR);
        
        setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton button = new JButton("\u25BC");
                button.setBackground(UITheme.PANEL_DARK);
                button.setForeground(UITheme.TEXT_SECONDARY);
                button.setBorder(BorderFactory.createEmptyBorder());
                button.setFocusPainted(false);
                return button;
            }
        });
        
        setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBorder(new EmptyBorder(10, 10, 10, 10));
                if (isSelected) {
                    setBackground(UITheme.PRIMARY_COLOR);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(UITheme.BG_DARK);
                    setForeground(UITheme.TEXT_PRIMARY);
                }
                return this;
            }
        });
    }
}
