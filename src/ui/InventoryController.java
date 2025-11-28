package ui;

import core.User;
import core.UserPermission;
import core.UserRole;
import core.Product;
import javafx.geometry.Pos;
import log.ActivityLogger;
import service.InventoryService;
import service.InventorySummary;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import javafx.scene.control.Label;

public class InventoryController {

    private final User currentUser;
    private final InventoryService inventoryService = new InventoryService();
    private final ActivityLogger logger = ActivityLogger.getInstance();

    private TableView<Product> inventoryTable;
    private TableView<String> auditLogTable;

    // Hesabat label-ləri
    private Label totalItemsLabel;
    private Label totalValueLabel;

    public InventoryController(User user) {
        this.currentUser = user;
    }

    // --- 1. İnventar Görünüşünü Yaradır ---
    public BorderPane createInventoryView() {
        BorderPane pane = new BorderPane();

        // Hesabat Panelini yuxarıya əlavə et
        pane.setTop(createReportPanel());

        // TableView (Cədvəl)
        inventoryTable = new TableView<>();

        // Sütunların yaradılması
        TableColumn<Product, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(100);

        TableColumn<Product, String> nameCol = new TableColumn<>("Adı");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(300);

        TableColumn<Product, Double> priceCol = new TableColumn<>("Qiymət (AZN)");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setPrefWidth(150);

        TableColumn<Product, Integer> quantityCol = new TableColumn<>("Miqdar");
        quantityCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        quantityCol.setPrefWidth(150);

        TableColumn<Product, Double> totalValueCol = new TableColumn<>("Cəm Qiymət (AZN)");
        // Yeni getTotalPrice metodunu çağırır
        totalValueCol.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));
        totalValueCol.setPrefWidth(150);

        inventoryTable.getColumns().addAll(idCol, nameCol, priceCol, quantityCol, totalValueCol);

        // Məlumat Giriş Paneli
        GridPane controlPane = createControlPanel();

        // Məlumatları yüklə (həm cədvəli, həm də xülasəni yeniləyəcək)
        refreshSummary();
        refreshInventoryTable();

        // Yalnız Admin üçün düymə
        if (currentUser.getRole() == UserRole.ADMIN) {
            Button adminPanelButton = new Button("👑 Admin Panel");
            adminPanelButton.setOnAction(e -> new AdminController().showAdminPanel());

            HBox topControls = new HBox(adminPanelButton);
            topControls.setPadding(new Insets(5, 10, 5, 10));
            topControls.setAlignment(Pos.TOP_RIGHT); // Sağ tərəfə hizala

            VBox topBox = new VBox(topControls, createReportPanel()); // Hesabat panelinin üstünə qoyuruq
            pane.setTop(topBox);
        } else {
            pane.setTop(createReportPanel());
        }

        pane.setCenter(inventoryTable);
        pane.setBottom(controlPane);

        return pane;
    }

    // --- İnventar Xülasəsi Paneli ---
    private VBox createReportPanel() {
        InventorySummary summary = inventoryService.calculateInventorySummary();
        totalItemsLabel = new Label("Ümumi Məhsul Miqdarı: "+summary.getTotalItems()+" ədəd");
        totalValueLabel = new Label("Ümumi İnventar Dəyəri: "+summary.getTotalValue() +" AZN");

        Label header = new Label("📊 İnventar Xülasəsi");
        header.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 0 0 5 0;");

        VBox vbox = new VBox(5);
        vbox.getChildren().addAll(header, totalItemsLabel, totalValueLabel);
        vbox.setPadding(new Insets(10));
        vbox.setBorder(new Border(new BorderStroke(
                Color.LIGHTGRAY, BorderStrokeStyle.SOLID, CornerRadii.EMPTY, new BorderWidths(0, 0, 1, 0))));

        return vbox;
    }

    // Xülasəni yeniləyən metod
    public void refreshSummary() {
        // InventoryService vasitəsilə hesabatı yüklə
        InventorySummary summary = inventoryService.calculateInventorySummary();

        // Dəyərləri Label-larda yenilə
        totalItemsLabel.setText("Ümumi Məhsul Miqdarı: " + summary.getTotalItems() + " ədəd");

        // Dəyəri iki onluqla formatlayırıq
        String formattedValue = String.format("%.2f", summary.getTotalValue());
        totalValueLabel.setText("Ümumi İnventar Dəyəri: " + formattedValue + " AZN");
    }

    // --- Kontrol Panelini Yaradır ---
    private GridPane createControlPanel() {
        GridPane controlPane = new GridPane();
        controlPane.setPadding(new Insets(10));
        controlPane.setHgap(10);
        controlPane.setVgap(10);

        // Giriş Sahələri
        TextField idField = new TextField(); idField.setPromptText("ID");
        TextField nameField = new TextField(); nameField.setPromptText("Məhsul Adı");
        TextField priceField = new TextField(); priceField.setPromptText("Qiymət");
        TextField quantityField = new TextField(); quantityField.setPromptText("Miqdar");

        // Düymələr
        Button addButton = new Button("➕ Əlavə Et");
        Button deleteButton = new Button("❌ Sil");
        Button updateQtyButton = new Button("🔁 Miqdarı Yenilə");
        Button updatePriceButton = new Button("🔁 Qiyməti Yenilə");

        // Icaze mentiqi
        boolean canCreate = currentUser.hasPermission(UserPermission.CREATE);
        boolean canDelete = currentUser.hasPermission(UserPermission.DELETE);
        boolean canUpdateQty = currentUser.hasPermission(UserPermission.UPDATE_QTY);
        boolean canUpdatePrice = currentUser.hasPermission(UserPermission.UPDATE_PRICE);

        addButton.setDisable(!canCreate);
        deleteButton.setDisable(!canDelete);
        updateQtyButton.setDisable(!canUpdateQty);
        updatePriceButton.setDisable(!canUpdatePrice);


        controlPane.addRow(0, new Label("ID:"), idField, new Label("Ad:"), nameField);
        controlPane.addRow(1, new Label("Qiymət:"), priceField, new Label("Miqdar:"), quantityField);
        controlPane.addRow(2, addButton, deleteButton, updateQtyButton, updatePriceButton);

        // Hərəkətlər
        addButton.setOnAction(e -> handleAddProduct(idField.getText(), nameField.getText(), priceField.getText(), quantityField.getText()));
        deleteButton.setOnAction(e -> handleDeleteProduct(idField.getText()));
        updateQtyButton.setOnAction(e -> handleUpdateQuantity(idField.getText(), quantityField.getText()));
        updatePriceButton.setOnAction(e -> handleUpdatePrice(idField.getText(), priceField.getText()));

        return controlPane;
    }

    // --- 2. Audit Jurnalı Görünüşünü Yaradır ---
    public BorderPane createAuditLogView() {
        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(10));

        auditLogTable = new TableView<>();

        TableColumn<String, String> logCol = new TableColumn<>("Audit Jurnalı Sətri (Zaman | USER | TYPE | DETAILS)");
        logCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue()));
        logCol.setPrefWidth(880);

        auditLogTable.getColumns().add(logCol);

        refreshAuditLogTable();

        Button refreshButton = new Button("🔄 Jurnalı Yenilə");
        refreshButton.setOnAction(e -> refreshAuditLogTable());

        HBox controlBox = new HBox(refreshButton);
        controlBox.setPadding(new Insets(10, 0, 0, 0));

        pane.setCenter(auditLogTable);
        pane.setBottom(controlBox);

        return pane;
    }

    // --- Məlumat Yenilənmə Metodları ---
    private void refreshInventoryTable() {
        inventoryTable.setItems(FXCollections.observableArrayList(inventoryService.loadProducts()));

        // İnventar Xülasəsini Hesabla və Yenilə
        InventorySummary summary = inventoryService.calculateInventorySummary();
        totalItemsLabel.setText("Ümumi Məhsul Miqdarı: " + summary.getTotalItems() + " ədəd");
        totalValueLabel.setText(String.format("Ümumi İnventar Dəyəri: %.2f AZN", summary.getTotalValue()));
    }

    private void refreshAuditLogTable() {
        auditLogTable.setItems(FXCollections.observableArrayList(logger.readAllLogs()));
    }

    // --- Hadisə İdarəetmə Metodları (CRUD) ---
    private void handleAddProduct(String id, String name, String priceStr, String quantityStr) {

        if (!currentUser.hasPermission(UserPermission.CREATE)) {
            showAlert("Xəta", "Sizdə məhsul əlavə etmək icazəsi yoxdur.");
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);
            int quantity = Integer.parseInt(quantityStr);
            String activeUser = currentUser.getUsername();
            if (id.isEmpty() || name.isEmpty() || price <= 0 || quantity < 0) {
                showAlert("Xəta", "Bütün sahələr düzgün doldurulmalıdır.");
                return;
            }

            Product newProduct = new Product(id, name, price, quantity);
            inventoryService.addProduct(newProduct, activeUser);
            refreshSummary();
            refreshInventoryTable();
            refreshAuditLogTable();
            showAlert("Uğur", "Məhsul uğurla əlavə edildi.");
        } catch (NumberFormatException ex) {
            showAlert("Xəta", "Qiymət və ya Miqdar düzgün formatda deyil.");
        } catch (Exception ex) {
            showAlert("Xəta", ex.getMessage());
        }
    }

    private void handleUpdateQuantity(String id, String quantityStr) {

        if (!currentUser.hasPermission(UserPermission.CREATE)) {
            showAlert("Xəta", "Sizdə məhsul əlavə etmək icazəsi yoxdur.");
            return;
        }

        try {
            int quantity = Integer.parseInt(quantityStr);
            String activeUser = currentUser.getUsername();
            if (id.isEmpty() || quantity < 0) {
                showAlert("Xəta", "ID və Miqdar sahələri düzgün doldurulmalıdır.");
                return;
            }
            inventoryService.updateQuantity(id, quantity, activeUser);
            refreshSummary();
            refreshInventoryTable();
            refreshAuditLogTable();
            showAlert("Uğur", "Məhsul miqdarı yeniləndi.");
        } catch (NumberFormatException ex) {
            showAlert("Xəta", "Miqdar düzgün formatda deyil.");
        } catch (Exception ex) {
            showAlert("Xəta", ex.getMessage());
        }
    }

    private void handleUpdatePrice(String id, String priceStr) {

        if (!currentUser.hasPermission(UserPermission.CREATE)) {
            showAlert("Xəta", "Sizdə məhsul əlavə etmək icazəsi yoxdur.");
            return;
        }

        try {
            double newPrice = Double.parseDouble(priceStr);
            String activeUser = currentUser.getUsername();

            if (id.isEmpty() || newPrice <= 0) {
                showAlert("Xəta", "Yeniləmə üçün ID və yeni qiymət düzgün daxil edilməlidir.");
                return;
            }

            inventoryService.updatePrice(id, newPrice, activeUser);
            refreshSummary();
            refreshInventoryTable();    // Cədvəli və Xülasəni yenilə
            refreshAuditLogTable();     // Audit Jurnalını yenilə

            showAlert("Uğur", String.format("Məhsul ID-%s üçün qiymət uğurla %.2f AZN olaraq yeniləndi.", id, newPrice));

        } catch (NumberFormatException ex) {
            showAlert("Xəta", "Qiymət düzgün formatda deyil (rəqəm olmalıdır).");
        } catch (Exception ex) {
            showAlert("Xəta", ex.getMessage());
        }
    }

    private void handleDeleteProduct(String id) {

        if (!currentUser.hasPermission(UserPermission.CREATE)) {
            showAlert("Xəta", "Sizdə məhsul əlavə etmək icazəsi yoxdur.");
            return;
        }

        if (id.isEmpty()) {
            showAlert("Xəta", "Silmək üçün məhsulun ID-si daxil edilməlidir.");
            return;
        }
        try {
            String activeUser = currentUser.getUsername();
            inventoryService.deleteProduct(id, activeUser);
            refreshSummary();
            refreshInventoryTable();
            refreshAuditLogTable();
            showAlert("Uğur", "Məhsul uğurla silindi: ID-" + id);
        } catch (Exception ex) {
            showAlert("Xəta", ex.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
