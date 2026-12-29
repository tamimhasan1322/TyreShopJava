package tyreshop.ui;

import java.util.List;
import javax.swing.*;
import tyreshop.data.DataStore;
import tyreshop.model.*;

public class SaleForm extends RecordForm<Sale> {
    private final DataStore store;
    private final JComboBox<Customer> customer = new JComboBox<>();
    private final JComboBox<Tyre> tyre = new JComboBox<>();
    private final DatePicker date = new DatePicker();
    private final JTextField quantity = new JTextField();
    private final JTextField price = new JTextField();
    private final JTextField discount = new JTextField();
    private final EnumRadioGroup<PaymentMethod> payment = new EnumRadioGroup<>(PaymentMethod.class);

    public SaleForm(DataStore store) {
        super("Sales");
        this.store = store;
        addField("Customer", customer);
        addField("Tyre", tyre);
        addField("Sale date", date);
        addField("Quantity", quantity);
        addField("Unit price", price);
        addField("Discount", discount);
        addField("Payment", payment);
        // Choosing a tyre suggests its current retail price.
        tyre.addActionListener(e -> {
            Tyre t = (Tyre) tyre.getSelectedItem();
            if (t != null) price.setText(String.valueOf(t.getRetailPrice()));
        });
        refresh();
    }

    @Override void refreshLookups() {
        customer.removeAllItems();
        store.customers().all().forEach(customer::addItem);
        tyre.removeAllItems();
        store.tyres().all().forEach(tyre::addItem);
    }

    @Override String[] columns() {
        return new String[] {"ID", "Date", "Customer", "Tyre", "Qty", "Total", "Payment"};
    }
    @Override List<Sale> records() { return store.sales().all(); }
    @Override Sale find(int id) { return store.sales().find(id); }

    @Override Object[] row(Sale s) {
        return new Object[] {s.getId(), s.getSaleDate(), s.getCustomer().getName(),
                s.getTyre().toString(), s.getQuantity(), s.getTotal(), s.getPaymentMethod()};
    }

    @Override void show(Sale s) {
        customer.setSelectedItem(s.getCustomer());
        tyre.setSelectedItem(s.getTyre());
        date.setDate(s.getSaleDate());
        quantity.setText(String.valueOf(s.getQuantity()));
        price.setText(String.valueOf(s.getUnitPrice())); // after the tyre, to keep the sold price
        discount.setText(String.valueOf(s.getDiscount()));
        payment.setSelected(s.getPaymentMethod());
    }

    @Override Sale readForm() {
        Customer c = (Customer) customer.getSelectedItem();
        Tyre t = (Tyre) tyre.getSelectedItem();
        if (c == null || t == null) {
            throw new IllegalArgumentException("Add at least one customer and one tyre first.");
        }
        int qty = count(quantity, "Quantity");
        if (qty == 0) throw new IllegalArgumentException("Quantity must be at least 1.");
        double unit = amount(price, "Unit price");
        double off = amount(discount, "Discount");
        if (off > qty * unit) throw new IllegalArgumentException("Discount is larger than the sale.");
        if (date.getDate().isAfter(Date.today())) {
            throw new IllegalArgumentException("Sale date cannot be in the future.");
        }
        return new Sale(c, t, date.getDate(), qty, unit, off, payment.getSelected());
    }

    @Override void insert(Sale s) { store.addSale(s); }
    @Override void update(int id, Sale s) { store.updateSale(id, s); }
    @Override void erase(int id) { store.deleteSale(id); }

    @Override void clearFields() {
        customer.setSelectedIndex(-1);
        tyre.setSelectedIndex(-1);
        date.setDate(Date.today());
        quantity.setText("");
        price.setText("");
        discount.setText("0");
        payment.reset();
    }
}
