package ec.edu.espe.systemliquorstore.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;

public final class ComponentStyles {
    private static final Color SUCCESS = new Color(25, 135, 84);
    private static final Color WARNING = new Color(180, 35, 24);

    private ComponentStyles() {
    }

    public static void showStatus(JLabel label, String message, boolean success) {
        label.setForeground(success ? SUCCESS : WARNING);
        label.setText(message);
    }

    public static void applyMenuFont(JMenuBar bar, Font font) {
        bar.setFont(font);
        applyMenuFont(bar.getComponents(), font);
    }

    private static void applyMenuFont(Component[] components, Font font) {
        for (Component component : components) {
            if (component instanceof JMenuItem item) {
                item.setFont(font);
            }
            if (component instanceof JMenu menu) {
                applyMenuFont(menu.getMenuComponents(), font);
            }
        }
    }

    public static JPanel metricRow(Color foreground, JLabel... labels) {
        JPanel row = new JPanel(new GridLayout(1, labels.length, 8, 0));
        row.setOpaque(false);
        for (JLabel label : labels) {
            label.setOpaque(true);
            label.setBackground(Color.WHITE);
            label.setForeground(foreground);
            label.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            row.add(label);
        }
        return row;
    }

    public static JPanel actionRow(Component... components) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        row.setOpaque(false);
        for (Component component : components) {
            row.add(component);
        }
        return row;
    }
}
