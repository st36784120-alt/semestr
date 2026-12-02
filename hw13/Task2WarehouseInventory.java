

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

class Product {
    private String sku;
    private String name;
    private double price;

    public Product(String sku, String name, double price) {
        if (sku == null || sku.trim().isEmpty()) {
            throw new IllegalArgumentException("SKU не може бути порожнім");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Назва товару не може бути порожньою");
        }
        if (price <= 0) {
            throw new IllegalArgumentException("Ціна має бути більшою за 0");
        }
        this.sku = sku;
        this.name = name;
        this.price = price;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s (%s) - %.2f грн", sku, name, price);
    }
}

class Warehouse {
    private HashMap<String, Product> catalog = new HashMap<>();
    private HashMap<String, Integer> stock = new HashMap<>();

    public boolean addProduct(Product p, int initialQty) {
        if (p == null || initialQty < 0 || catalog.containsKey(p.getSku())) {
            return false;
        }
        catalog.put(p.getSku(), p);
        stock.put(p.getSku(), initialQty);
        return true;
    }

    public boolean restock(String sku, int amount) {
        if (sku == null || !catalog.containsKey(sku) || amount <= 0) {
            return false;
        }
        stock.put(sku, stock.getOrDefault(sku, 0) + amount);
        return true;
    }

    public boolean sell(String sku, int qty) {
        if (sku == null || qty <= 0) {
            return false;
        }
        int current = stock.getOrDefault(sku, 0);
        if (current < qty) {
            return false;
        }
        stock.put(sku, current - qty);
        return true;
    }

    public int removeOutOfStock() {
        int removed = 0;
        Iterator<Map.Entry<String, Integer>> it = stock.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> entry = it.next();
            if (entry.getValue() == 0) {
                catalog.remove(entry.getKey());
                it.remove();
                removed++;
            }
        }
        return removed;
    }

    public double getTotalInventoryValue() {
        double total = 0.0;
        for (Map.Entry<String, Integer> entry : stock.entrySet()) {
            Product product = catalog.get(entry.getKey());
            if (product != null) {
                total += product.getPrice() * entry.getValue();
            }
        }
        return total;
    }

    public HashMap<String, Integer> getStockCopy() {
        return new HashMap<>(stock);
    }

    public Product getProduct(String sku) {
        return catalog.get(sku);
    }
}

public class Task2WarehouseInventory {
    public static void main(String[] args) {
        Warehouse warehouse = new Warehouse();

        warehouse.addProduct(new Product("SKU-1", "Ноутбук Lenovo", 28000.0), 3);
        warehouse.addProduct(new Product("SKU-2", "Мишка Logitech", 1200.0), 5);
        warehouse.addProduct(new Product("SKU-3", "Клавіатура Keychron", 3500.0), 2);
        warehouse.addProduct(new Product("SKU-4", "Кабель USB-C", 250.0), 4);

        System.out.println("================ 📦 СКЛАД ТОВАРІВ (WAREHOUSE) ================");
        System.out.printf(Locale.US, "Початкова вартість складу (%d позиції): %.2f грн%n",
                warehouse.getStockCopy().size(), warehouse.getTotalInventoryValue());

        System.out.println();
        System.out.println("--- Операції руху товарів ---");

        if (warehouse.restock("SKU-2", 3)) {
            System.out.println("  ➕ Поповнення SKU-2 (+3 шт.) -> залишок: " + warehouse.getStockCopy().get("SKU-2"));
        }
        if (warehouse.sell("SKU-1", 1)) {
            System.out.println("  ✅ Продаж SKU-1 (-1 шт.)     -> залишок: " + warehouse.getStockCopy().get("SKU-1"));
        }
        if (warehouse.sell("SKU-3", 2)) {
            System.out.println("  ✅ Продаж SKU-3 (-2 шт.)     -> залишок: " + warehouse.getStockCopy().get("SKU-3"));
        }
        if (!warehouse.sell("SKU-4", 10)) {
            System.out.println("  ⚠️ Відхилено продаж SKU-4 (10 шт.) — на складі лише "
                    + warehouse.getStockCopy().get("SKU-4") + " шт.!");
        }
        if (warehouse.sell("SKU-4", 4)) {
            System.out.println("  ✅ Продаж SKU-4 (-4 шт.)     -> залишок: " + warehouse.getStockCopy().get("SKU-4"));
        }

        List<String> outOfStockSkus = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : warehouse.getStockCopy().entrySet()) {
            if (entry.getValue() == 0) {
                outOfStockSkus.add(entry.getKey());
            }
        }

        int removedCount = warehouse.removeOutOfStock();
        System.out.println();
        System.out.println("--- Очищення нульових залишків через Iterator ---");
        System.out.println("  🗑️ Видалено позицій із залишком 0: " + removedCount + " (" + String.join(", ", outOfStockSkus) + ")");

        HashMap<String, Integer> remainingStock = warehouse.getStockCopy();
        System.out.println("  • Активних позицій залишилось: " + remainingStock.size());
        for (Map.Entry<String, Integer> entry : remainingStock.entrySet()) {
            String sku = entry.getKey();
            int qty = entry.getValue();
            Product p = warehouse.getProduct(sku);
            double subtotal = p.getPrice() * qty;
            System.out.printf(Locale.US, "  • %s (%s): %d шт. x %.2f = %.2f грн%n",
                    sku, p.getName(), qty, p.getPrice(), subtotal);
        }
        System.out.printf(Locale.US, "  💰 Підсумкова вартість складу: %.2f грн%n", warehouse.getTotalInventoryValue());
        System.out.println("==============================================================");
    }
}