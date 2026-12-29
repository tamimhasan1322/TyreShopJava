package tyreshop.model;


public enum PaymentMethod {
    CASH("Cash"), CARD("Card"), MOBILE_BANKING("Mobile banking"), CREDIT("Credit");

    private final String label;

    PaymentMethod(String label) { this.label = label; }

    @Override
    public String toString() { return label; }
}
