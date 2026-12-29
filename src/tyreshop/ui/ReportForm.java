package tyreshop.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import tyreshop.data.DataStore;
import tyreshop.model.*;

public class ReportForm extends JPanel {
    private final DataStore store;
    private final DefaultTableModel model = Tables.model();
    private final JComboBox<String> choice =
            new JComboBox<>(new String[] {"Low stock", "Sales by customer", "Sales by tyre", "Stock by category"});

    public ReportForm(DataStore store) {
        super(new BorderLayout(10, 10));
        this.store = store;
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JLabel heading = new JLabel("Reports");
        heading.setFont(Theme.HEADING);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);
        top.add(heading);
        top.add(Box.createHorizontalStrut(20));
        top.add(choice);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(Tables.create(model)), BorderLayout.CENTER);
        choice.addActionListener(e -> refresh());
        refresh();
    }

    public void refresh() {
        int report = choice.getSelectedIndex();
        if (report == 3) {
            stockByCategory();
            return;
        }
        String[] columns = report == 0 ? new String[] {"Tyre", "Quantity", "Reorder level"}
                : new String[] {report == 1 ? "Customer" : "Tyre", "Units sold", "Revenue"};
        model.setDataVector(new Object[0][0], columns);
        if (report == 0) {
            for (Tyre t : store.tyres().all()) {
                if (t.isLowStock()) model.addRow(new Object[] {t.toString(), t.getQuantity(), t.getReorderLevel()});
            }
        } else if (report == 1) {
            for (Customer c : store.customers().all()) total(c.toString(), true, c.getId());
        } else {
            for (Tyre t : store.tyres().all()) total(t.toString(), false, t.getId());
        }
        model.fireTableStructureChanged();
    }

    private void stockByCategory() {
        model.setDataVector(new Object[0][0], new String[] {"Category", "Tyre items", "Units in stock", "Stock value (cost)"});
        for (TyreCategory category : TyreCategory.values()) {
            int items = 0;
            int units = 0;
            double value = 0;
            for (Tyre t : store.tyres().all()) {
                if (t.getCategory() != category) continue;
                items++;
                units += t.getQuantity();
                value += t.getQuantity() * t.getPurchasePrice();
            }
            model.addRow(new Object[] {category.toString(), items, units, value});
        }
        model.fireTableStructureChanged();
    }

    private void total(String label, boolean byCustomer, int id) {
        int units = 0;
        double revenue = 0;
        for (Sale s : store.sales().all()) {
            if ((byCustomer ? s.getCustomerId() : s.getTyreId()) == id) {
                units += s.getQuantity();
                revenue += s.getTotal();
            }
        }
        model.addRow(new Object[] {label, units, revenue});
    }
}
