package core;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class User {
    private final String username;
    private final String password; // Real tətbiqlərdə hash-lənir
    private final UserRole role;
    private final Set<UserPermission> permissions;

    // Adminin ilk dəfə yaradılması
    public User(String username, String password, UserRole role) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.permissions = new HashSet<>();
        // Admin avtomatik olaraq bütün icazələri alır
        if (role == UserRole.ADMIN) {
            for (UserPermission p : UserPermission.values()) {
                permissions.add(p);
            }
        }
    }

    // CSV-dən yüklənmək üçün Konstruktor
    public User(String username, String password, UserRole role, Set<UserPermission> permissions) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.permissions = permissions;
    }

    // Getterlər
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public UserRole getRole() { return role; }
    public Set<UserPermission> getPermissions() { return permissions; }

    // İcazə idarəetmə metodları
    public void addPermission(UserPermission permission) {
        permissions.add(permission);
    }
    public void removePermission(UserPermission permission) {
        permissions.remove(permission);
    }
    public boolean hasPermission(UserPermission permission) {
        return permissions.contains(permission);
    }

    // CSV formatında saxlama
    @Override
    public String toString() {
        String perms = permissions.stream()
                .map(UserPermission::name)
                .collect(Collectors.joining(";")); // İcazələri ";" ilə ayırırıq
        return String.join(",", username, password, role.name(), perms);
    }
}
