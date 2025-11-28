package core;

public enum ActivityType {
    LOGIN("Giriş"),
    LOGOUT("Çıxış"),
    DATA_CHANGE("Məlumat Dəyişikliyi"),
    DELETE("Silmə Əməliyyatı"),
    CREATE("Yeni Yaradılma");

    private final String description;

    ActivityType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
