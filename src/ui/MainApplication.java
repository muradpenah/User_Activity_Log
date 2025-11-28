package ui;

import core.ActivityType;
import core.User;
import core.UserPermission;
import core.UserRole;
import log.ActivityLogger;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

public class MainApplication extends Application {

    // Global İstifadəçi Məlumatları
    private static UserRole CURRENT_ROLE;
    private static User CURRENT_USER;

    @Override
    public void start(Stage primaryStage) {

        // 1. Giriş Pəncərəsini Göstər
        LoginController loginController = new LoginController();
        loginController.showLoginScreen();

        CURRENT_USER = loginController.getCurrentUser();

        if (CURRENT_USER == null) {
            return;
        }

        primaryStage.setTitle("İnventar Sistemi (" + CURRENT_USER.getUsername() + " - " + CURRENT_USER.getRole().name() + ")");
        InventoryController controller = new InventoryController(CURRENT_USER);

        TabPane tabPane = new TabPane();

        // 1. İnventar Tabı
        Tab inventoryTab = new Tab("İnventar İdarəetməsi", controller.createInventoryView());
        inventoryTab.setClosable(false);

        // 2. Audit Jurnalı Tabı
        Tab auditTab = new Tab("Audit Jurnalı", controller.createAuditLogView());
        auditTab.setClosable(false);

        tabPane.getTabs().addAll(inventoryTab, auditTab);

        boolean canViewLog = CURRENT_USER.hasPermission(UserPermission.VIEW_LOG);
        auditTab.setDisable(!canViewLog);

        Scene scene = new Scene(tabPane, 900, 700);

        primaryStage.setScene(scene);
        primaryStage.show();

        // Tətbiqin başladılması logu
        ActivityLogger.getInstance().logActivity("system", ActivityType.LOGIN, "Tətbiq başladıldı (JavaFX)");
    }

    // Tətbiqdən çıxış zamanı log.
    @Override
    public void stop() throws Exception {
        ActivityLogger.getInstance().logActivity("system", ActivityType.LOGOUT, "Tətbiq bağlandı");
        super.stop();
    }

    public static void main(String[] args) {
        // JavaFX tətbiqini başladır
        launch(args);
    }

    // Başqa siniflərdən çağırılması üçün getterlər
    public static UserRole getCurrentRole() {
        return CURRENT_ROLE;
    }
    public static User getCurrentUserInstance() {
        return CURRENT_USER;
    }
}
