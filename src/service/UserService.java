package service;

import core.User;
import core.UserRole;
import core.UserPermission;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

public class UserService {
    private static final String USER_FILE_PATH = "users.csv";
    private List<User> users;

    public UserService() {
        loadUsers();
        // Əgər fayl boşdursa, default Admin yaradırıq
        if (users.isEmpty()) {
            users.add(new User("admin", "admin", UserRole.ADMIN));
            saveUsers();
        }
    }

    // İstifadəçiləri fayldan yüklə
    private void loadUsers() {
        users = new ArrayList<>();
        try {
            if (!Files.exists(Paths.get(USER_FILE_PATH))) {
                return;
            }
            Files.lines(Paths.get(USER_FILE_PATH))
                    .forEach(line -> {
                        String[] parts = line.split(",", 4);
                        if (parts.length == 4) {
                            Set<UserPermission> perms = Arrays.stream(parts[3].split(";"))
                                    .filter(p -> !p.isEmpty())
                                    .map(UserPermission::valueOf)
                                    .collect(Collectors.toSet());

                            users.add(new User(
                                    parts[0],
                                    parts[1],
                                    UserRole.valueOf(parts[2]),
                                    perms
                            ));
                        }
                    });
        } catch (IOException e) {
            System.err.println("İstifadəçi məlumatları yüklənərkən xəta: " + e.getMessage());
        }
    }

    // İstifadəçiləri fayla yaz
    public synchronized void saveUsers() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(USER_FILE_PATH))) {
            users.forEach(pw::println);
        } catch (IOException e) {
            System.err.println("İstifadəçi məlumatları saxlanarkən xəta: " + e.getMessage());
        }
    }

    public Optional<User> findUser(String username) {
        return users.stream().filter(u -> u.getUsername().equalsIgnoreCase(username)).findFirst();
    }

    public boolean registerGuest(String username, String password) {
        if (findUser(username).isPresent()) {
            return false; // Artıq mövcuddur
        }
        // Qeydiyyatdan keçən Guest default olaraq yalnız VIEW_LOG icazəsini alır.
        User newUser = new User(username, password, UserRole.GUEST);
        newUser.addPermission(UserPermission.VIEW_LOG);
        users.add(newUser);
        saveUsers();
        return true;
    }

    public List<User> getAllGuests() {
        return users.stream()
                .filter(u -> u.getRole() == UserRole.GUEST)
                .collect(Collectors.toList());
    }

    public void updatePermissions(User user, Set<UserPermission> newPermissions) {
        // Yeni icazələri təyin etmək üçün User sinfinə əlavə bir metod lazım ola bilər
        user.getPermissions().clear();
        user.getPermissions().addAll(newPermissions);
        saveUsers();
    }
}
