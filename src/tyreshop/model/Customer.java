package tyreshop.model;

public class Customer extends Record {
    private static final long serialVersionUID = 1L;

    private final String name;
    private final String phone;
    private final String address;
    private final CustomerType type;
    private final Date registeredOn;

    public Customer(String name, String phone, String address, CustomerType type, Date registeredOn) {
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.type = type;
        this.registeredOn = registeredOn;
    }

    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public CustomerType getType() { return type; }
    public Date getRegisteredOn() { return registeredOn; }

    @Override
    public String toString() { return name + " (" + phone + ")"; }
}
