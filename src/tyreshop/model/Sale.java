package tyreshop.model;


public class Sale extends Record {
    private static final long serialVersionUID = 1L;

    private final int customerId;
    private final int tyreId;
    private transient Customer customer;
    private transient Tyre tyre;
    private final Date saleDate;
    private final int quantity;
    private final double unitPrice;
    private final double discount;
    private final PaymentMethod paymentMethod;

    public Sale(Customer customer, Tyre tyre, Date saleDate, int quantity,
                double unitPrice, double discount, PaymentMethod paymentMethod) {
        this.customerId = customer.getId();
        this.tyreId = tyre.getId();
        this.customer = customer;
        this.tyre = tyre;
        this.saleDate = saleDate;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.discount = discount;
        this.paymentMethod = paymentMethod;
    }

    public void link(Customer customer, Tyre tyre) {
        this.customer = customer;
        this.tyre = tyre;
    }

    public int getCustomerId() { return customerId; }
    public int getTyreId() { return tyreId; }
    public Customer getCustomer() { return customer; }
    public Tyre getTyre() { return tyre; }
    public Date getSaleDate() { return saleDate; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public double getDiscount() { return discount; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }

    public double getTotal() { return quantity * unitPrice - discount; }
}
