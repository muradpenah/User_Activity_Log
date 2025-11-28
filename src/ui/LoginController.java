package ui;

import core.User;
import service.UserService;
import core.ActivityType;
import log.ActivityLogger;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.geometry.Insets;

import java.util.Optional;

public class LoginController {

    private final UserService userService = new UserService();
    private Stage loginStage;
    private User currentUser;

    public void showLoginScreen() {
        loginStage = new Stage();
        loginStage.setTitle("Giriş");
        loginStage.initModality(Modality.APPLICATION_MODAL); // Əsas pəncərəni bağlayır

        GridPane pane = new GridPane();
        pane.setPadding(new Insets(20));
        pane.setHgap(10);
        pane.setVgap(10);

        // İstifadəçi tipi (RadioButtons)
        ToggleGroup group = new ToggleGroup();
        RadioButton adminRadio = new RadioButton("Admin");
        adminRadio.setToggleGroup(group);
        RadioButton guestRadio = new RadioButton("Guest");
        guestRadio.setToggleGroup(group);
        pane.addRow(0, new Label("İstifadəçi Tipi:"), adminRadio, guestRadio);

        // Giriş sahələri
        TextField nameField = new TextField();
        nameField.setPromptText("Adınız");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Parolunuz");

        pane.addRow(1, new Label("Ad/Parol:"), nameField, passwordField);

        // Şərt: Guest seçiləndə Parol sahəsini gizlədir
        group.selectedToggleProperty().addListener((observable, oldValue, newValue) -> {
            if (guestRadio.isSelected()) {
                passwordField.setVisible(false);
                passwordField.setManaged(false); // Layoutdan çıxarır
            } else {
                passwordField.setVisible(true);
                passwordField.setManaged(true);
            }
        });

        Button loginButton = new Button("Daxil Ol");
        loginButton.setOnAction(e -> handleLogin(nameField.getText(), passwordField.getText()));

        pane.add(loginButton, 1, 2);

        loginStage.setScene(new Scene(pane));
        loginStage.showAndWait(); // Pəncərənin bağlanmasını gözləyir
    }

    // Giriş məntiqi
    private void handleLogin(String name, String password) {
        if (name.isEmpty() || password.isEmpty()) {
            showAlert("Xəta", "Ad və parol boş ola bilməz.");
            return;
        }

        // İstifadəçini tap
        User user = userService.findUser(name).orElse(null);

        if (user == null) {
            // Əgər istifadəçi tapılmayıbsa, qeydiyyat soruş
            handleRegistration(name, password);
            return;
        }

        // Parol yoxlanışı
        if (user.getPassword().equals(password)) {
            currentUser = user;
            ActivityLogger.getInstance().logActivity(name, ActivityType.LOGIN, user.getRole().name() + " kimi daxil oldu.");
            loginStage.close();
        } else {
            showAlert("Xəta", "Parol yanlışdır.");
        }
    }

    private void handleRegistration(String name, String password) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Qeydiyyat");
        confirmation.setHeaderText(null);
        confirmation.setContentText(name + " adlı istifadəçi tapılmadı. Guest kimi qeydiyyatdan keçmək istəyirsinizmi?");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (userService.registerGuest(name, password)) {
                showAlert("Uğur", name + " Guest kimi qeydiyyatdan keçdi. İcazələr Admin tərəfindən veriləcək.");
                // Avtomatik daxil ol
                currentUser = userService.findUser(name).get();
                loginStage.close();
            } else {
                showAlert("Xəta", "Qeydiyyat zamanı gözlənilməz xəta.");
            }
        }
    }

    private void showAlert(String title, String message) {
        // ... (Mövcud showAlert metodu) ...
    }

    // Əsas tətbiq üçün əldə etmək
    public User getCurrentUser() {
        return currentUser;
    }
}
