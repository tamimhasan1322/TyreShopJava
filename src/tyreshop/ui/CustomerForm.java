package tyreshop.ui;

import java.util.List;
import javax.swing.JTextField;
import tyreshop.data.DataStore;
import tyreshop.model.*;

public class CustomerForm extends RecordForm<Customer> {
    private final DataStore store;
    private final JTextField name = new JTextField();
    private final JTextField phone = new JTextField();
    private final JTextField address = new JTextField();
    private final EnumRadioGroup<CustomerType> type = new EnumRadioGroup<>(CustomerType.class);
    private final DatePicker registered = new DatePicker();

    public CustomerForm(DataStore store) {
        super("Customers");
        this.store = store;
        addField("Name", name);
        addField("Phone", phone);
        addField("Address", address);
        addField("Type", type);
        addField("Registered on", registered);
        refresh();
    }

    @Override String[] columns() {
        return new String[] {"ID", "Name", "Phone", "Address", "Type", "Registered"};
    }
    @Override List<Customer> records() { return store.customers().all(); }
    @Override Customer find(int id) { return store.customers().find(id); }

    @Override Object[] row(Customer c) {
        return new Object[] {c.getId(), c.getName(), c.getPhone(), c.getAddress(), c.getType(),
                c.getRegisteredOn()};
    }

    @Override void show(Customer c) {
        name.setText(c.getName());
        phone.setText(c.getPhone());
        address.setText(c.getAddress());
        type.setSelected(c.getType());
        registered.setDate(c.getRegisteredOn());
    }

    @Override Customer readForm() {
        if (registered.getDate().isAfter(Date.today())) {
            throw new IllegalArgumentException("Registration date cannot be in the future.");
        }
        return new Customer(required(name, "Name"), required(phone, "Phone"), address.getText().trim(),
                type.getSelected(), registered.getDate());
    }

    @Override void insert(Customer c) { store.addCustomer(c); }
    @Override void update(int id, Customer c) { store.updateCustomer(id, c); }
    @Override void erase(int id) { store.deleteCustomer(id); }

    @Override void clearFields() {
        name.setText("");
        phone.setText("");
        address.setText("");
        type.reset();
        registered.setDate(Date.today());
    }
}
