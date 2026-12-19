package ec.edu.espe.systemliquorstore.ui;

import java.math.BigInteger;
import java.util.Comparator;
import java.util.List;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

public final class TableSorting {
    private TableSorting() {
    }

    public static TableRowSorter<TableModel> install(JTable table, int... numericColumns) {
        TableRowSorter<TableModel> sorter = new TableRowSorter<>(table.getModel()) {
            @Override
            public void toggleSortOrder(int column) {
                if (!isSortable(column)) return;
                var keys = getSortKeys();
                boolean reverse = !keys.isEmpty() && keys.get(0).getColumn() == column
                        && keys.get(0).getSortOrder() == SortOrder.DESCENDING;
                setSortKeys(List.of(new RowSorter.SortKey(column,
                        reverse ? SortOrder.ASCENDING : SortOrder.DESCENDING)));
            }
        };
        for (int column : numericColumns) {
            sorter.setComparator(column, Comparator.comparingDouble(TableSorting::numericValue));
        }
        table.setRowSorter(sorter);
        table.getTableHeader().setToolTipText("Click to sort. Click again to reverse the order.");
        return sorter;
    }

    public static int compareProductCodes(String left, String right) {
        boolean leftNumeric = left.matches("[0-9]+");
        boolean rightNumeric = right.matches("[0-9]+");
        if (leftNumeric != rightNumeric) return leftNumeric ? -1 : 1;
        if (leftNumeric) return new BigInteger(left).compareTo(new BigInteger(right));
        return left.compareToIgnoreCase(right);
    }

    public static void singleSelection(JTable table) {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
    }

    public static void onSelection(JTable table, Runnable action) {
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                action.run();
            }
        });
    }

    public static Object selectedValue(JTable table, int column) {
        int row = selectedModelRow(table);
        return row < 0 ? null : table.getModel().getValueAt(row, column);
    }

    public static int selectedModelRow(JTable table) {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : table.convertRowIndexToModel(row);
    }

    private static double numericValue(Object value) {
        if (value instanceof Number number) return number.doubleValue();
        return Double.parseDouble(value.toString().replace("%", ""));
    }

    public static int selectedId(JTable table) {
        Object value = selectedValue(table, 0);
        return value instanceof Number number ? number.intValue() : -1;
    }
}
