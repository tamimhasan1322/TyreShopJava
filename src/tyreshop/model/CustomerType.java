package tyreshop.model;


public enum CustomerType {
    RETAIL("Retail"), WHOLESALE("Wholesale");

    private final String label;

    CustomerType(String label) { this.label = label; }

    @Override
    public String toString() { return label; }
}
