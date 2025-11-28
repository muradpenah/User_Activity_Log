package core;

// CSV və JavaFX TableView üçün əsas model
public class Product {
    private final String id;
    private final String name;
    private double price;
    private int quantity;

    public Product(String id, String name, double price, int quantity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    // Getterlər (TableView üçün vacibdir)
    public String getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }

    // Setterlər (Yeniləmə üçün)
    public void setPrice(double price) { this.price = price; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    // YENİ METOD: Hər bir məhsulun ümumi dəyərini hesablayır
    public double getTotalPrice() {
        return this.price * this.quantity;
    }
    // CSV formatı
    @Override
    public String toString() {
        return id + "," + name + "," + price + "," + quantity;
    }
}
