package inventory.model;

import java.time.LocalDateTime;

/** Demo data so the system looks alive on first launch. */
public final class SampleData {
    private SampleData() {}

    public static void load(InventoryModel m) {
        add(m, "Wireless Headphones",   "Electronics", 8500,   8, 20, 14, 18, 22, 19, 25, 21);
        add(m, "Organic Cotton T-Shirt","Apparel",     2400,   0, 30, 30, 34, 28, 40, 36, 38);
        add(m, "Stainless Water Bottle","Accessories", 1800,  12, 25, 20, 22, 18, 24, 26, 23);
        add(m, "Leather Laptop Bag",    "Accessories", 12500,  5, 10,  6,  8,  7,  9, 10,  8);
        add(m, "A5 Notebook (3 Pack)",  "Stationery",  950,  140, 40, 45, 50, 48, 55, 52, 60);
        add(m, "Gel Pens (Box of 12)",  "Stationery",  650,   18, 35, 40, 38, 42, 45, 41, 44);
        add(m, "USB-C Cable 1m",        "Electronics", 1200,  96, 30, 28, 30, 35, 33, 36, 40);
        add(m, "Phone Case",            "Electronics", 1500,  64, 25, 20, 22, 25, 24, 28, 26);
        add(m, "LED Desk Lamp",         "Home",        4200,  22, 10,  8,  9, 12, 10, 11, 13);
        add(m, "Running Shoes",         "Footwear",    14500, 15, 12, 10, 12, 11, 14, 13, 15);
        add(m, "Canvas Backpack",       "Accessories", 6800,  40, 15, 12, 14, 13, 16, 15, 18);
        add(m, "Bluetooth Speaker",     "Electronics", 9800,   9, 15, 12, 15, 14, 17, 16, 19);
        add(m, "Sunglasses",            "Accessories", 3900,  55, 20, 10, 12, 15, 18, 20, 17);
        add(m, "Power Bank 10000mAh",   "Electronics", 5200,  33, 20, 18, 20, 22, 21, 25, 24);

        String[] ids = {"P001", "P005", "P007", "P010", "P012", "P003", "P014", "P008"};
        int[] qty = {2, 6, 3, 1, 2, 4, 2, 3};
        for (int i = 0; i < ids.length; i++) {
            Product p = m.getProduct(ids[i]);
            m.addSale(new SaleRecord(m.nextSaleId(), p.getId(), p.getName(), qty[i],
                    qty[i] * p.getPrice(), LocalDateTime.now().minusHours((ids.length - i) * 7L)));
        }
    }

    private static void add(InventoryModel m, String name, String cat, double price,
                            int stock, int min, int... history) {
        int sold = 0;
        for (int h : history) sold += h;
        m.addProduct(new Product(m.nextProductId(), name, cat, price, stock, min, sold, history));
    }
}
