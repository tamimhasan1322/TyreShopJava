package tyreshop.model;

public class Tyre extends Record {
    private static final long serialVersionUID = 1L;

    private final String brand;
    private final String model;
    private final String size;
    private final TyreCategory category;
    private final double purchasePrice;
    private final double retailPrice;
    private int quantity;
    private final int reorderLevel;
    private final Date manufactureDate;

    public Tyre(String brand, String model, String size, TyreCategory category,
                double purchasePrice, double retailPrice, int quantity,
                int reorderLevel, Date manufactureDate) {
        this.brand = brand;
        this.model = model;
        this.size = size;
        this.category = category;
        this.purchasePrice = purchasePrice;
        this.retailPrice = retailPrice;
        this.quantity = quantity;
        this.reorderLevel = reorderLevel;
        this.manufactureDate = manufactureDate;
    }

    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public String getSize() { return size; }
    public TyreCategory getCategory() { return category; }
    public double getPurchasePrice() { return purchasePrice; }
    public double getRetailPrice() { return retailPrice; }
    public int getQuantity() { return quantity; }
    public int getReorderLevel() { return reorderLevel; }
    public Date getManufactureDate() { return manufactureDate; }

    public boolean isLowStock() { return quantity <= reorderLevel; }
    public void addStock(int units) { quantity += units; }

    public void reduceStock(int units) {
        if (units > quantity) {
            throw new IllegalArgumentException("Only " + quantity + " unit(s) of " + this + " in stock.");
        }
        quantity -= units;
    }

    @Override
    public String toString() { return brand + " " + model + " " + size; }
}
