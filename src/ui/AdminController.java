package ui;

import core.User;
import core.UserPermission;
import javafx.beans.property.SimpleStringProperty;
import service.UserService;
import javafx.collections.FXCollections;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.geometry.Insets;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class AdminController {

    private final UserService userService = new UserService();
    private TableView<User> userTable;

    public void showAdminPanel() {
        Stage stage = new Stage();
        stage.setTitle("Admin Panel - İstifadəçi İcazələri");
        stage.initModality(Modality.APPLICATION_MODAL);

        BorderPane root = new BorderPane();

        // --- Cədvəl ---
        userTable = new TableView<>();
        TableColumn<User, String> nameCol = new TableColumn<>("İstifadəçi Adı");
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUsername()));
        TableColumn<User, String> roleCol = new TableColumn<>("Rol");
        roleCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRole().name()));

        userTable.getColumns().addAll(nameCol, roleCol);
        userTable.setItems(FXCollections.observableArrayList(userService.getAllGuests()));

        // --- İdarəetmə ---
        VBox controlBox = new VBox(10);
        controlBox.setPadding(new Insets(10));

        Label statusLabel = new Label("İcazələri tənzimləmək üçün istifadəçini seçin.");
        controlBox.getChildren().add(statusLabel);

        // CheckBox-lar
        CheckBox createCheck = new CheckBox("CREATE (Əlavə et)");
        CheckBox deleteCheck = new CheckBox("DELETE (Sil)");
        CheckBox updateQtyCheck = new CheckBox("UPDATE QTY (Miqdar)");
        CheckBox updatePriceCheck = new CheckBox("UPDATE PRICE (Qiymət)");
        CheckBox viewLogCheck = new CheckBox("VIEW LOG (Jurnal)");

        Button saveButton = new Button("İcazələri Tətbiq Et");

        controlBox.getChildren().addAll(
                new Separator(),
                new Label("Verilən İcazələr:"),
                createCheck, deleteCheck, updateQtyCheck, updatePriceCheck, viewLogCheck,
                saveButton
        );

        // Cədvəldən istifadəçi seçildikdə icazələri göstər
        userTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                Set<UserPermission> perms = newSelection.getPermissions();
                createCheck.setSelected(perms.contains(UserPermission.CREATE));
                deleteCheck.setSelected(perms.contains(UserPermission.DELETE));
                updateQtyCheck.setSelected(perms.contains(UserPermission.UPDATE_QTY));
                updatePriceCheck.setSelected(perms.contains(UserPermission.UPDATE_PRICE));
                viewLogCheck.setSelected(perms.contains(UserPermission.VIEW_LOG));
                statusLabel.setText("İstifadəçi: " + newSelection.getUsername());
            }
        });

        // Saxlama Məntiqi
        saveButton.setOnAction(e -> {
            User selectedUser = userTable.getSelectionModel().getSelectedItem();
            if (selectedUser != null) {
                Set<UserPermission> newPerms = new HashSet<>();
                if (createCheck.isSelected()) newPerms.add(UserPermission.CREATE);
                if (deleteCheck.isSelected()) newPerms.add(UserPermission.DELETE);
                if (updateQtyCheck.isSelected()) newPerms.add(UserPermission.UPDATE_QTY);
                if (updatePriceCheck.isSelected()) newPerms.add(UserPermission.UPDATE_PRICE);
                if (viewLogCheck.isSelected()) newPerms.add(UserPermission.VIEW_LOG);

                userService.updatePermissions(selectedUser, newPerms);
                showAlert(Alert.AlertType.INFORMATION, "Uğur", "İcazələr uğurla yeniləndi!");
                userTable.refresh(); // Cədvəli yenilə (olmasa da olar)
            } else {
                showAlert(Alert.AlertType.WARNING, "Xəbərdarlıq", "Zəhmət olmasa, icazə vermək üçün istifadəçi seçin.");
            }
        });

        root.setCenter(userTable);
        root.setRight(controlBox);

        stage.setScene(new Scene(root, 700, 400));
        stage.show();
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
