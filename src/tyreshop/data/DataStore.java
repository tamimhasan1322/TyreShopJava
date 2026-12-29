package tyreshop.data;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;
import tyreshop.model.*;


public class DataStore {
    private final Repository<Tyre> tyres;
    private final Repository<Customer> customers;
    private final Repository<Sale> sales;

    public DataStore(File folder) throws IOException {
        Files.createDirectories(folder.toPath());
        tyres = new Repository<>(new File(folder, "tyres.dat"));
        customers = new Repository<>(new File(folder, "customers.dat"));
        sales = new Repository<>(new File(folder, "sales.dat"));
        load();
    }

    private void load() throws IOException {
        tyres.load();
        customers.load();
        sales.load();
        link();
    }

    private void link() throws IOException {
        for (Sale s : sales.all()) {
            Customer c = customers.find(s.getCustomerId());
            Tyre t = tyres.find(s.getTyreId());
            if (c == null || t == null) {
                throw new IOException("Sale " + s.getId() + " refers to a missing customer or tyre.");
            }
            s.link(c, t);
        }
    }

    public Repository<Tyre> tyres() { return tyres; }
    public Repository<Customer> customers() { return customers; }
    public Repository<Sale> sales() { return sales; }

    public boolean isEmpty() {
        return tyres.all().isEmpty() && customers.all().isEmpty() && sales.all().isEmpty();
    }


    public void addTyres(List<Tyre> list) {
        list.forEach(tyres::add);
        commit(tyres);
    }

    public void addTyre(Tyre t) { tyres.add(t); commit(tyres); }
    public void updateTyre(int id, Tyre t) { tyres.replace(id, t); commit(tyres); }

    public void deleteTyre(int id) {
        for (Sale s : sales.all()) {
            if (s.getTyreId() == id) throw new IllegalArgumentException("This tyre has sales. Delete those first.");
        }
        tyres.remove(id);
        commit(tyres);
    }

    public void addCustomer(Customer c) { customers.add(c); commit(customers); }
    public void updateCustomer(int id, Customer c) { customers.replace(id, c); commit(customers); }

    public void deleteCustomer(int id) {
        for (Sale s : sales.all()) {
            if (s.getCustomerId() == id) throw new IllegalArgumentException("This customer has sales. Delete those first.");
        }
        customers.remove(id);
        commit(customers);
    }

    public void addSale(Sale sale) {
        stockOf(sale.getTyreId()).reduceStock(sale.getQuantity()); // throws before anything changes
        sales.add(sale);
        commit(tyres, sales);
    }

    public void updateSale(int id, Sale sale) {
        Sale old = existingSale(id);
        Tyre oldTyre = stockOf(old.getTyreId());
        oldTyre.addStock(old.getQuantity());
        try {
            stockOf(sale.getTyreId()).reduceStock(sale.getQuantity());
        } catch (IllegalArgumentException e) {
            oldTyre.reduceStock(old.getQuantity()); // undo
            throw e;
        }
        sales.replace(id, sale);
        commit(tyres, sales);
    }

    public void deleteSale(int id) {
        Sale old = existingSale(id);
        stockOf(old.getTyreId()).addStock(old.getQuantity());
        sales.remove(id);
        commit(tyres, sales);
    }

    private Sale existingSale(int id) {
        Sale s = sales.find(id);
        if (s == null) throw new IllegalArgumentException("Sale " + id + " no longer exists.");
        return s;
    }

    private Tyre stockOf(int tyreId) {
        Tyre t = tyres.find(tyreId);
        if (t == null) throw new IllegalArgumentException("Tyre " + tyreId + " no longer exists.");
        return t;
    }


    private void commit(Repository<?>... changed) {
        try {
            for (Repository<?> r : changed) r.writeTemp();
            for (Repository<?> r : changed) {
                Files.move(r.getTempFile().toPath(), r.getFile().toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            link();
        } catch (IOException e) {
            try {
                load();
            } catch (IOException again) {
                e.addSuppressed(again);
            }
            throw new UncheckedIOException("Could not save: " + e.getMessage(), e);
        }
    }
}
