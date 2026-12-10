package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.util.Validation;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Arrays;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;

final class CalendarInput {
    private static final Locale SPANISH = Locale.forLanguageTag("es-EC");
    private static final String[] MONTHS = Arrays.stream(Month.values())
            .map(month -> month.getDisplayName(TextStyle.FULL, SPANISH))
            .toArray(String[]::new);
    private static final Integer[] YEARS = IntStream.rangeClosed(1, 9999).boxed().toArray(Integer[]::new);
    private static final String[] WEEKDAYS = {"Lu", "Ma", "Mi", "Ju", "Vi", "Sá", "Do"};

    private CalendarInput() {
    }

    static void install(JTextField field) {
        install(field, null);
    }

    static void install(JTextField field, Runnable dateChanged) {
        String hint = "Abre el calendario con un clic o con Enter.";
        InputHints.install(field, "Elegir fecha", hint);
        field.setEditable(false);
        field.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        field.setBorder(new CalendarBorder(field.getBorder()));
        field.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event) && event.getClickCount() == 1) {
                    open(field, dateChanged);
                }
            }
        });

        field.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "openCalendar");
        field.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "openCalendar");
        field.getActionMap().put("openCalendar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                open(field, dateChanged);
            }
        });
    }

    private static void open(JTextField field, Runnable dateChanged) {
        if (!field.isEnabled()) return;
        String current = field.getText();
        LocalDate selected = Validation.isValidDate(current) ? LocalDate.parse(current) : null;
        var dialog = new JDialog(SwingUtilities.getWindowAncestor(field), "Seleccionar fecha",
                Dialog.ModalityType.DOCUMENT_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setContentPane(createCalendar(selected, date -> {
            String value = date.toString();
            if (!value.equals(current)) {
                field.setText(value);
                if (dateChanged != null) dateChanged.run();
            }
            dialog.dispose();
        }, dialog::dispose));
        dialog.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancelCalendar");
        dialog.getRootPane().getActionMap().put("cancelCalendar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                dialog.dispose();
            }
        });
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(field);
        dialog.setVisible(true);
    }

    private static final class CalendarBorder extends AbstractBorder {
        private final Border original;

        private CalendarBorder(Border original) {
            this.original = original;
        }

        @Override
        public Insets getBorderInsets(Component component, Insets insets) {
            Insets nativeInsets = original.getBorderInsets(component);
            insets.set(nativeInsets.top, nativeInsets.left, nativeInsets.bottom, nativeInsets.right + 15);
            return insets;
        }

        @Override
        public void paintBorder(Component component, Graphics graphics, int x, int y, int width, int height) {
            original.paintBorder(component, graphics, x, y, width, height);
            Graphics arrow = graphics.create();
            try {
                arrow.setColor(component.getForeground());
                int right = x + width - 7;
                int middle = y + height / 2;
                arrow.fillPolygon(new int[]{right - 8, right, right - 4},
                        new int[]{middle - 2, middle - 2, middle + 3}, 3);
            } finally {
                arrow.dispose();
            }
        }
    }

    static JPanel createCalendar(LocalDate selected, Consumer<LocalDate> choose, Runnable cancel) {
        LocalDate today = LocalDate.now();
        LocalDate initial = selected == null ? today : selected;
        JComboBox<String> monthSelector = new JComboBox<>(MONTHS);
        JComboBox<Integer> yearSelector = new JComboBox<>(YEARS);
        yearSelector.setPrototypeDisplayValue(9999);
        monthSelector.setSelectedIndex(initial.getMonthValue() - 1);
        yearSelector.setSelectedItem(initial.getYear());
        JLabel monthLabel = new JLabel("Mes");
        monthLabel.setLabelFor(monthSelector);
        JLabel yearLabel = new JLabel("Año");
        yearLabel.setLabelFor(yearSelector);

        JPanel selectors = new JPanel(new FlowLayout(FlowLayout.CENTER));
        selectors.add(monthLabel);
        selectors.add(monthSelector);
        selectors.add(yearLabel);
        selectors.add(yearSelector);

        JPanel days = new JPanel(new GridLayout(7, 7, 3, 3));
        Runnable refresh = () -> fillDays(days, YearMonth.of((Integer) yearSelector.getSelectedItem(),
                monthSelector.getSelectedIndex() + 1), selected, today, choose);
        monthSelector.addActionListener(event -> refresh.run());
        yearSelector.addActionListener(event -> refresh.run());
        refresh.run();

        JButton todayButton = new JButton("Hoy");
        todayButton.addActionListener(event -> choose.accept(today));
        JButton cancelButton = new JButton("Cancelar");
        cancelButton.addActionListener(event -> cancel.run());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(todayButton);
        actions.add(cancelButton);

        JPanel calendar = new JPanel(new BorderLayout(0, 5));
        calendar.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        calendar.add(selectors, BorderLayout.NORTH);
        calendar.add(days, BorderLayout.CENTER);
        calendar.add(actions, BorderLayout.SOUTH);
        return calendar;
    }

    private static void fillDays(JPanel days, YearMonth month, LocalDate selected,
            LocalDate today, Consumer<LocalDate> choose) {
        days.removeAll();
        for (String weekday : WEEKDAYS) {
            days.add(new JLabel(weekday, SwingConstants.CENTER));
        }
        int firstDay = month.atDay(1).getDayOfWeek().getValue() - 1;
        for (int cell = 0; cell < 42; cell++) {
            int number = cell - firstDay + 1;
            if (number < 1 || number > month.lengthOfMonth()) {
                days.add(new JLabel());
                continue;
            }
            LocalDate date = month.atDay(number);
            JButton day = new JButton(Integer.toString(number));
            day.setMargin(new Insets(4, 6, 4, 6));
            day.getAccessibleContext().setAccessibleName(date.toString());
            if (date.equals(selected)) {
                day.setBorder(BorderFactory.createLineBorder(day.getForeground(), 2));
            } else if (date.equals(today)) {
                day.setToolTipText("Hoy");
            }
            day.addActionListener(event -> choose.accept(date));
            days.add(day);
        }
        days.revalidate();
        days.repaint();
    }
}
