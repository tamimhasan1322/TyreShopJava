package tyreshop.ui;

import java.util.List;
import javax.swing.JTextField;
import tyreshop.data.DataStore;
import tyreshop.model.*;

public class TyreForm extends RecordForm<Tyre> {
    private final DataStore store;
    private final JTextField brand = new JTextField();
    private final JTextField model = new JTextField();
    private final JTextField size = new JTextField();
    private final EnumRadioGroup<TyreCategory> category = new EnumRadioGroup<>(TyreCategory.class);
    private final JTextField purchase = new JTextField();
    private final JTextField retail = new JTextField();
    private final JTextField quantity = new JTextField();
    private final JTextField reorder = new JTextField();
    private final DatePicker made = new DatePicker();

    public TyreForm(DataStore store) {
        super("Tyre Catalogue and Stock");
        this.store = store;
        addField("Brand", brand);
        addField("Model", model);
        addField("Size", size);
        addField("Category", category);
        addField("Purchase price", purchase);
        addField("Retail price", retail);
        addField("Quantity", quantity);
        addField("Reorder level", reorder);
        addField("Made on", made);
        refresh();
    }

    @Override String[] columns() {
        return new String[] {"ID", "Brand", "Model", "Size", "Category", "Retail", "Qty", "Made on"};
    }
    @Override List<Tyre> records() { return store.tyres().all(); }
    @Override Tyre find(int id) { return store.tyres().find(id); }

    @Override Object[] row(Tyre t) {
        return new Object[] {t.getId(), t.getBrand(), t.getModel(), t.getSize(), t.getCategory(),
                t.getRetailPrice(), t.getQuantity(), t.getManufactureDate()};
    }

    @Override void show(Tyre t) {
        brand.setText(t.getBrand());
        model.setText(t.getModel());
        size.setText(t.getSize());
        category.setSelected(t.getCategory());
        purchase.setText(String.valueOf(t.getPurchasePrice()));
        retail.setText(String.valueOf(t.getRetailPrice()));
        quantity.setText(String.valueOf(t.getQuantity()));
        reorder.setText(String.valueOf(t.getReorderLevel()));
        made.setDate(t.getManufactureDate());
    }

    @Override Tyre readForm() {
        if (made.getDate().isAfter(Date.today())) {
            throw new IllegalArgumentException("Manufacture date cannot be in the future.");
        }
        return new Tyre(required(brand, "Brand"), required(model, "Model"), required(size, "Size"),
                category.getSelected(), amount(purchase, "Purchase price"), amount(retail, "Retail price"),
                count(quantity, "Quantity"), count(reorder, "Reorder level"), made.getDate());
    }

    @Override void insert(Tyre t) { store.addTyre(t); }
    @Override void update(int id, Tyre t) { store.updateTyre(id, t); }
    @Override void erase(int id) { store.deleteTyre(id); }

    @Override void clearFields() {
        for (JTextField f : new JTextField[] {brand, model, size, purchase, retail, quantity, reorder}) {
            f.setText("");
        }
        category.reset();
        made.setDate(Date.today());
    }
}
