package tyreshop.ui;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

final class Tables {
    static JTable create(DefaultTableModel model) {
        JTable table = new JTable(model) {
            @Override
            public Component prepareRenderer(TableCellRenderer r, int row, int column) {
                Component c = super.prepareRenderer(r, row, column);
                if (!isRowSelected(row)) c.setBackground(row % 2 == 0 ? Color.WHITE : Theme.ROW_ALT);
                return c;
            }
        };
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false);
        return table;
    }

    static DefaultTableModel model() {
        return new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }

            @Override
            public Class<?> getColumnClass(int column) {
                if (getRowCount() == 0 || getValueAt(0, column) == null) return Object.class;
                return getValueAt(0, column).getClass();
            }
        };
    }

    private Tables() { }
}
