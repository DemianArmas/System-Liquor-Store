package ec.edu.espe.systemliquorstore.ui;

import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.JComponent;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;

public final class InputHints {
    private static final String PLACEHOLDER = InputHints.class.getName() + ".placeholder";

    private InputHints() {
    }

    public static void describe(JComponent component, String hint) {
        component.setToolTipText(hint);
        component.getAccessibleContext().setAccessibleDescription(hint);
    }

    public static void install(JTextComponent field, String placeholder, String hint) {
        describe(field, hint);
        setPlaceholder(field, placeholder);
        field.setBorder(new HintBorder(field.getBorder()));
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) { field.repaint(); }
            @Override
            public void removeUpdate(DocumentEvent event) { field.repaint(); }
            @Override
            public void changedUpdate(DocumentEvent event) { field.repaint(); }
        });
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                field.repaint();
            }

            @Override
            public void focusLost(FocusEvent event) {
                field.repaint();
            }
        });
    }

    public static void setPlaceholder(JTextComponent field, String placeholder) {
        field.putClientProperty(PLACEHOLDER, placeholder);
        field.repaint();
    }

    private static final class HintBorder extends AbstractBorder {
        private final Border original;

        private HintBorder(Border original) {
            this.original = original;
        }

        @Override
        public Insets getBorderInsets(Component component, Insets insets) {
            if (original == null) return super.getBorderInsets(component, insets);
            Insets nativeInsets = original.getBorderInsets(component);
            insets.set(nativeInsets.top, nativeInsets.left, nativeInsets.bottom, nativeInsets.right);
            return insets;
        }

        @Override
        public void paintBorder(Component component, Graphics graphics, int x, int y, int width, int height) {
            if (original != null) original.paintBorder(component, graphics, x, y, width, height);
            JTextComponent field = (JTextComponent) component;
            if (field.getDocument().getLength() == 0) {
                paintPlaceholder(field, graphics, x, y, width, height);
            }
            if (component.hasFocus()) {
                Graphics outline = graphics.create();
                try {
                    outline.setColor(component.getForeground());
                    outline.drawRect(x, y, width - 1, height - 1);
                } finally {
                    outline.dispose();
                }
            }
        }

        private void paintPlaceholder(JTextComponent field, Graphics graphics, int x, int y, int width, int height) {
            Insets padding = field.getInsets();
            Graphics hint = graphics.create();
            try {
                int textHeight = height - padding.top - padding.bottom;
                hint.clipRect(x + padding.left, y + padding.top,
                        width - padding.left - padding.right, textHeight);
                hint.setFont(field.getFont().deriveFont(Font.ITALIC));
                hint.setColor(field.getDisabledTextColor());
                var metrics = hint.getFontMetrics();
                int baseline = y + padding.top + (textHeight - metrics.getHeight()) / 2 + metrics.getAscent();
                hint.drawString((String) field.getClientProperty(PLACEHOLDER), x + padding.left + 1, baseline);
            } finally {
                hint.dispose();
            }
        }
    }
}
