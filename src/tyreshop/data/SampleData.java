package tyreshop.data;

import java.util.ArrayList;
import java.util.List;
import tyreshop.model.*;


public final class SampleData {

    public static void addIfEmpty(DataStore store) {
        if (!store.isEmpty()) return;

        List<Tyre> tyres = new ArrayList<>();
        group(tyres, TyreCategory.CAR, 5200, "145/80R12", "155/65R13", "165/65R14", "175/70R14", "185/65R15", "195/65R15");
        group(tyres, TyreCategory.SUV, 9800, "205/70R15", "215/65R16", "225/65R17", "235/60R18", "245/70R16", "265/65R17");
        group(tyres, TyreCategory.MICROBUS, 7600, "165R13", "175R13", "185R14", "195R14", "195R15", "205/70R15C");
        group(tyres, TyreCategory.MOTORCYCLE, 2400, "2.75-17", "3.00-18", "80/100-17", "100/90-17", "120/80-17", "140/60R17");
        group(tyres, TyreCategory.AUTO_RICKSHAW, 1900, "3.50-8", "4.00-8", "4.00-10", "4.50-10", "3.75-12", "4.50-12");
        group(tyres, TyreCategory.PICKUP, 8900, "6.00-14", "6.50-14", "7.00-15", "7.00-16", "7.50-15", "215/75R15");
        group(tyres, TyreCategory.TRUCK, 27000, "8.25-16", "9.00-20", "10.00-20", "11.00-20", "295/80R22.5", "315/80R22.5");
        group(tyres, TyreCategory.BUS, 22000, "7.50-16", "8.25-20", "9.00R20", "10.00R20", "275/70R22.5", "295/75R22.5");
        group(tyres, TyreCategory.TRACTOR, 18500, "6.00-16", "7.50-20", "12.4-28", "13.6-28", "14.9-28", "16.9-30");
        group(tyres, TyreCategory.BICYCLE, 450, "16x1.75", "20x1.95", "24x1.95", "26x1.95", "28x1.50", "700x25C");
        store.addTyres(tyres);

        Date opened = new Date(2, 1, 2026);
        store.addCustomer(new Customer("Rahim Traders", "01700-000001", "Mirpur, Dhaka", CustomerType.WHOLESALE, opened));
        store.addCustomer(new Customer("Karim Ahmed", "01800-000002", "Uttara, Dhaka", CustomerType.RETAIL, opened));

        sell(store, 1, 1, 4, PaymentMethod.CASH);
        sell(store, 2, 37, 2, PaymentMethod.MOBILE_BANKING);
        sell(store, 1, 73, 6, PaymentMethod.CREDIT);
    }


    private static void group(List<Tyre> list, TyreCategory category, int basePrice, String... sizes) {
        String[] brands = {"MRF", "CEAT", "Apollo", "Gazi", "Bridgestone", "Hankook"};
        String[] lines = {"Standard", "Premium"};
        for (int i = 0; i < sizes.length; i++) {
            for (int j = 0; j < lines.length; j++) {
                int n = list.size();
                double cost = Math.round(basePrice * (1 + 0.08 * i + 0.15 * j));
                int stock = n % 11 == 5 ? 3 : 8 + (n * 7) % 33; // a few items start low
                list.add(new Tyre(brands[(i + j * 3) % brands.length], lines[j], sizes[i], category,
                        cost, Math.round(cost * 1.22), stock, 5,
                        new Date(1 + n % 28, 1 + n % 11, 2026)));
            }
        }
    }

    private static void sell(DataStore store, int customerId, int tyreId, int quantity, PaymentMethod method) {
        Tyre tyre = store.tyres().find(tyreId);
        store.addSale(new Sale(store.customers().find(customerId), tyre, new Date(1 + tyreId % 20, 12, 2026),
                quantity, tyre.getRetailPrice(), 0, method));
    }

    private SampleData() { }
}
