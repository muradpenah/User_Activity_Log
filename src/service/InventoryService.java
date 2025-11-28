package service;

import core.Product;
import core.ActivityType;
import log.ActivityLogger;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InventoryService {
    private static final String CSV_FILE_PATH = "inventory.csv";
    private final ActivityLogger logger = ActivityLogger.getInstance();
    private final String currentUserId = "admin_fx";

    // Məhsulları CSV-dən yüklə
    public List<Product> loadProducts() {
        List<Product> products = new ArrayList<>();
        try {
            if (!Files.exists(Paths.get(CSV_FILE_PATH))) {
                return products;
            }
            Files.lines(Paths.get(CSV_FILE_PATH))
                    .forEach(line -> {
                        String[] parts = line.split(",");
                        if (parts.length == 4) {
                            try {
                                String id = parts[0].trim();
                                String name = parts[1].trim();
                                double price = Double.parseDouble(parts[2].trim());
                                int quantity = Integer.parseInt(parts[3].trim());
                                products.add(new Product(id, name, price, quantity));
                            } catch (NumberFormatException e) {
                                System.err.println("CSV formatında xəta: " + line);
                            }
                        }
                    });
        } catch (IOException e) {
            System.err.println("Məhsullar yüklənərkən xəta: " + e.getMessage());
        }
        return products;
    }

    // Bütün inventarı yaddaşa (CSV-ə) yazır
    private void saveProducts(List<Product> products) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(CSV_FILE_PATH))) {
            products.forEach(pw::println);
        }
    }

    // Yeni məhsul əlavə et (Logger çağırışı daxil olmaqla)
    public void addProduct(Product newProduct, String activeUser) throws Exception {
        List<Product> products = loadProducts();
        if (products.stream().anyMatch(p -> p.getId().equals(newProduct.getId()))) {
            throw new Exception("Bu ID ilə məhsul artıq mövcuddur.");
        }
        products.add(newProduct);
        saveProducts(products);

        // AUDIT LOG: CREATE
        logger.logActivity(activeUser, ActivityType.CREATE, "Yeni məhsul əlavə edildi: ID-" + newProduct.getId());
    }

    // Məhsulu sil (Logger çağırışı daxil olmaqla)
    public void deleteProduct(String productId, String activeUser) throws Exception {
        List<Product> products = loadProducts();
        boolean removed = products.removeIf(p -> p.getId().equals(productId));

        if (!removed) {
            throw new Exception("Silinəcək məhsul tapılmadı.");
        }

        saveProducts(products);

        // AUDIT LOG: DELETE
        logger.logActivity(activeUser, ActivityType.DELETE, "Məhsul silindi: ID-" + productId);
    }

    // Məhsulun miqdarını yenilə (Logger çağırışı daxil olmaqla)
    public void updateQuantity(String productId, int newQuantity, String activeUser) throws Exception {
        List<Product> products = loadProducts();
        Optional<Product> productOpt = products.stream()
                .filter(p -> p.getId().equals(productId))
                .findFirst();

        if (productOpt.isEmpty()) {
            throw new Exception("Yenilənəcək məhsul tapılmadı.");
        }

        Product productToUpdate = productOpt.get();

        if (productToUpdate.getQuantity() != newQuantity) {
            // AUDIT LOG: DATA_CHANGE
            logger.logActivity(
                    activeUser,
                    ActivityType.DATA_CHANGE,
                    String.format("ID-%s, Miqdar dəyişdirildi: %d -> %d", productId, productToUpdate.getQuantity(), newQuantity)
            );
            productToUpdate.setQuantity(newQuantity);
            saveProducts(products);
        }
    }

    public void updatePrice(String productId, double newPrice, String activeUser) throws Exception {
        List<Product> products = loadProducts();

        Product productToUpdate = products.stream()
                .filter(p -> p.getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new Exception("Yenilənəcək məhsul tapılmadı."));

        if (productToUpdate.getPrice() != newPrice) {

            // AUDIT LOG: DATA_CHANGE
            logger.logActivity(
                    activeUser,
                    ActivityType.DATA_CHANGE,
                    String.format("ID-%s, Qiymət dəyişdirildi: %.2f AZN -> %.2f AZN",
                            productId, productToUpdate.getPrice(), newPrice)
            );

            productToUpdate.setPrice(newPrice);
            saveProducts(products); // Dəyişiklikləri CSV-ə yaz
        }
    }

    // *** YENİ ƏLAVƏ EDİLMİŞ FUNKSİYA: İNVENTAR XÜLASƏSİNİN HESABLANMASI ***
    public InventorySummary calculateInventorySummary() {
        List<Product> products = loadProducts();

        int totalItems = 0;
        double totalValue = 0.0;

        for (Product product : products) {
            totalItems += product.getQuantity();
            totalValue += product.getPrice() * product.getQuantity();
        }

        return new InventorySummary(totalItems, totalValue);
    }
}