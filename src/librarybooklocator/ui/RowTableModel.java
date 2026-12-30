package librarybooklocator.ui;

import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

abstract class RowTableModel<T> extends AbstractTableModel {

    private static final long serialVersionUID = 1L;
    private final String[] columns;
    private List<T> rows = new ArrayList<>();

    RowTableModel(String... columns) {
        this.columns = columns;
    }

    protected abstract Object value(T row, int column);

    void setRows(List<T> rows) {
        this.rows = new ArrayList<>(rows);
        fireTableDataChanged();
    }

    T getRow(int index) {
        return index >= 0 && index < rows.size() ? rows.get(index) : null;
    }

    List<T> getRows() {
        return rows;
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        return value(rows.get(rowIndex), columnIndex);
    }

    void paintRedWhen(JTable table, Predicate<T> red) {
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int column) {
                Component cell = super.getTableCellRendererComponent(t, value, selected, focus, row, column);
                T item = getRow(row);
                cell.setForeground(item != null && red.test(item) ? Theme.RED : Theme.TEXT);
                setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return cell;
            }
        });
    }
}
