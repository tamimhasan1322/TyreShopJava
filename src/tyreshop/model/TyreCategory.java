package tyreshop.model;


public enum TyreCategory {
    CAR("Car"), SUV("SUV"), MICROBUS("Microbus"), MOTORCYCLE("Motorcycle"), AUTO_RICKSHAW("Auto rickshaw"),
    PICKUP("Pickup"), TRUCK("Truck"), BUS("Bus"), TRACTOR("Tractor"), BICYCLE("Bicycle");

    private final String label;

    TyreCategory(String label) { this.label = label; }

    @Override
    public String toString() { return label; }
}
