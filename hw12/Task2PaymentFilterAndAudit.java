import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class Task2PaymentFilterAndAudit {
    private abstract static class Payment {
        private final String id;
        private final String shopName;
        private final double amount;

        Payment(String id, String shopName, double amount) {
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException("ID платежу не може бути порожнім");
            }
            if (shopName == null || shopName.isBlank()) {
                throw new IllegalArgumentException("Назва магазину не може бути порожньою");
            }
            if (!Double.isFinite(amount) || amount <= 0) {
                throw new IllegalArgumentException("Сума платежу має бути скінченною та більшою за 0");
            }
            this.id = id;
            this.shopName = shopName;
            this.amount = amount;
        }

        public String getId() {
            return id;
        }

        public String getShopName() {
            return shopName;
        }

        public double getAmount() {
            return amount;
        }

        public abstract double calculateFee();

        public double getNetAmount() {
            return amount - calculateFee();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Payment other)) return false;
            return Objects.equals(id, other.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    private static class CardPayment extends Payment {
        CardPayment(String id, String shopName, double amount) {
            super(id, shopName, amount);
        }

        @Override
        public double calculateFee() {
            return getAmount() * 0.015;
        }
    }

    private static class TransferPayment extends Payment {
        TransferPayment(String id, String shopName, double amount) {
            super(id, shopName, amount);
        }

        @Override
        public double calculateFee() {
            return getAmount() * 0.02 + 20.0;
        }
    }

    private static class PaymentProcessor {
        private final ArrayList<Payment> payments = new ArrayList<>();
        private final HashSet<String> blockedShops;
        private final double maxLimit;

        PaymentProcessor(HashSet<String> blockedShops, double maxLimit) {
            if (blockedShops == null) {
                throw new IllegalArgumentException("Чорний список магазинів не може бути null");
            }
            if (!Double.isFinite(maxLimit) || maxLimit <= 0) {
                throw new IllegalArgumentException("Ліміт має бути скінченним та більшим за 0");
            }
            this.blockedShops = new HashSet<>(blockedShops);
            this.maxLimit = maxLimit;
        }

        public void addPayment(Payment payment) {
            payments.add(Objects.requireNonNull(payment, "Платіж не може бути null"));
        }

        public HashSet<String> getBlockedShopsCopy() {
            return new HashSet<>(blockedShops);
        }

        public ArrayList<Payment> getPaymentsCopy() {
            return new ArrayList<>(payments);
        }

        public int cleanPayments() {
            int removedCount = 0;
            HashSet<String> seenIds = new HashSet<>();
            Iterator<Payment> it = payments.iterator();

            while (it.hasNext()) {
                Payment payment = it.next();
                if (!seenIds.add(payment.getId())) {
                    System.out.printf(Locale.US, "  ❌ [ДУБЛІКАТ]      %s | %s (%.2f грн) — видалено!%n",
                            payment.getId(), payment.getShopName(), payment.getAmount());
                    it.remove();
                    removedCount++;
                } else if (blockedShops.contains(payment.getShopName())) {
                    System.out.printf(Locale.US, "  ❌ [ЧОРНИЙ СПИСОК] %s | %s (%.2f грн) — видалено!%n",
                            payment.getId(), payment.getShopName(), payment.getAmount());
                    it.remove();
                    removedCount++;
                } else if (payment.getAmount() > maxLimit) {
                    System.out.printf(Locale.US, "  ❌ [ПОНАД ЛІМІТ]   %s | %s (%.2f грн) — видалено!%n",
                            payment.getId(), payment.getShopName(), payment.getAmount());
                    it.remove();
                    removedCount++;
                }
            }
            return removedCount;
        }

        public double getTotalGross() {
            double sum = 0.0;
            for (Payment payment : payments) {
                sum += payment.getAmount();
            }
            return sum;
        }

        public double getTotalFees() {
            double sum = 0.0;
            for (Payment payment : payments) {
                sum += payment.calculateFee();
            }
            return sum;
        }

        public HashSet<String> getApprovedShops() {
            HashSet<String> shops = new HashSet<>();
            for (Payment payment : payments) {
                shops.add(payment.getShopName());
            }
            return shops;
        }
    }

    public static void main(String[] args) {
        HashSet<String> blockedShops = new HashSet<>(List.of("ScamShop", "FakeStore"));
        double maxLimit = 20000.0;

        PaymentProcessor processor = new PaymentProcessor(blockedShops, maxLimit);
        processor.addPayment(new CardPayment("P-01", "Rozetka", 4000.0));
        processor.addPayment(new CardPayment("P-01", "Rozetka", 4000.0));
        processor.addPayment(new TransferPayment("P-02", "Comfy", 10000.0));
        processor.addPayment(new CardPayment("P-03", "ScamShop", 5000.0));
        processor.addPayment(new TransferPayment("P-04", "LuxWatch", 25000.0));
        processor.addPayment(new CardPayment("P-05", "Rozetka", 2000.0));
        processor.addPayment(new TransferPayment("P-06", "Allo", 5000.0));

        int initialCount = processor.getPaymentsCopy().size();

        System.out.println("================ 🛡️ БАНКІВСЬКИЙ ПЛАТІЖНИЙ ФІЛЬТР 🛡️ ================");
        System.out.println("Чорний список магазинів [" + processor.getBlockedShopsCopy().size() + "]: "
                + processor.getBlockedShopsCopy());
        System.out.printf(Locale.US, "Ліміт одного платежу: %.2f грн | Вхідних платежів: %d%n%n",
                maxLimit, initialCount);

        System.out.println("--- Очищення черги через Iterator.remove() ---");
        int removedCount = processor.cleanPayments();
        System.out.println();

        ArrayList<Payment> approved = processor.getPaymentsCopy();
        System.out.println("--- Схвалені платежі (залишилось " + approved.size() + ") ---");
        for (Payment payment : approved) {
            System.out.printf(Locale.US, "  ✅ %s | %-7s | Сума: %8.2f | Комісія: %6.2f | Нетто: %8.2f грн%n",
                    payment.getId(), payment.getShopName(), payment.getAmount(),
                    payment.calculateFee(), payment.getNetAmount());
        }
        System.out.println();

        double totalGross = processor.getTotalGross();
        double totalFees = processor.getTotalFees();
        double totalNet = totalGross - totalFees;
        HashSet<String> approvedShops = processor.getApprovedShops();

        System.out.println("--- Фінансовий підсумок ---");
        System.out.println("Видалено платежів: " + removedCount + " | Схвалено: " + approved.size());
        System.out.printf(Locale.US, "Загальна сума (брутто): %.2f грн%n", totalGross);
        System.out.printf(Locale.US, "Загальна комісія:       %.2f грн%n", totalFees);
        System.out.printf(Locale.US, "Чиста сума (нетто):     %.2f грн%n", totalNet);
        System.out.println("Унікальні магазини [" + approvedShops.size() + "]: " + approvedShops);
        System.out.println("====================================================================");
    }
}
