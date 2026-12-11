package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.controller.MainMenuController;
import ec.edu.espe.systemliquorstore.controller.SaleFrameController;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public final class SalesHistoryFrame extends JFrame {
    private final JTable sales = readOnlyTable("N.º", "Fecha", "Vendedor", "Pago", "Cliente",
            "Desc. %", "Total (USD)", "Ganancia (USD)");
    private final JTable details = readOnlyTable("Código", "Producto", "Cantidad", "P. unitario", "Importe");

    public SalesHistoryFrame(ApplicationServices services) {
        super("Licorería El Gato - Historial de ventas");
        CompanyIcon.apply(this);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JTextField date = new JTextField(12);
        CalendarInput.install(date);
        JButton search = new JButton("Buscar");
        JButton clear = new JButton("Mostrar todas");
        JButton invoice = new JButton("Generar factura PDF");
        JButton delete = new JButton("Eliminar venta");
        JButton back = new JButton("Volver al menú");

        JLabel dateLabel = new JLabel("Fecha de venta");
        dateLabel.setLabelFor(date);
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEADING));
        filters.add(dateLabel);
        filters.add(date);
        filters.add(search);
        filters.add(clear);

        JLabel heading = new JLabel("Historial de ventas");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 24f));
        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.add(heading, BorderLayout.NORTH);
        header.add(filters, BorderLayout.SOUTH);

        JTextArea summary = new JTextArea(4, 45);
        summary.setEditable(false);
        summary.setLineWrap(true);
        summary.setWrapStyleWord(true);
        JPanel selectedSale = new JPanel(new BorderLayout(0, 8));
        selectedSale.setBorder(BorderFactory.createTitledBorder("Detalle de la venta seleccionada"));
        selectedSale.add(new JScrollPane(summary), BorderLayout.NORTH);
        selectedSale.add(new JScrollPane(details), BorderLayout.CENTER);

        JScrollPane salesList = new JScrollPane(sales);
        salesList.setBorder(BorderFactory.createTitledBorder("Ventas registradas"));
        JPanel tables = new JPanel(new GridLayout(2, 1, 0, 10));
        tables.add(salesList);
        tables.add(selectedSale);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.TRAILING));
        actions.add(invoice);
        if (services.isAdministrator()) actions.add(delete);
        actions.add(back);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        content.add(header, BorderLayout.NORTH);
        content.add(tables, BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);
        setContentPane(content);

        TableSorting.install(sales, 0, 5, 6, 7);
        TableSorting.install(details, 2, 3, 4);
        InputHints.describe(search, "Muestra las ventas registradas en la fecha elegida.");
        InputHints.describe(clear, "Quita el filtro de fecha.");
        InputHints.describe(invoice, "Genera la factura PDF de la venta seleccionada.");
        InputHints.describe(delete, "Elimina la venta seleccionada y devuelve sus unidades al inventario.");

        var controller = new SaleFrameController(services);
        controller.bindHistory(this, date, sales, details, summary, invoice, delete, null);
        controller.initializeHistory();
        search.addActionListener(event -> controller.searchByDate());
        clear.addActionListener(event -> controller.clearSearch());
        invoice.addActionListener(event -> controller.invoiceSelected());
        delete.addActionListener(event -> controller.deleteSelected());
        back.addActionListener(event -> new MainMenuController(services).returnToMenu(this));
        getRootPane().setDefaultButton(search);
        setSize(1080, 720);
        setExtendedState(MAXIMIZED_BOTH);
    }

    private static JTable readOnlyTable(String... columns) {
        var model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.setRowHeight(25);
        table.getTableHeader().setReorderingAllowed(false);
        return table;
    }
}
