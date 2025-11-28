package log;

import core.ActivityType;
import java.io.*;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ActivityLogger {
    private static final String LOG_FILE_PATH = "audit.log";
    private static ActivityLogger instance;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private ActivityLogger() {}

    public static synchronized ActivityLogger getInstance() {
        if (instance == null) {
            instance = new ActivityLogger();
        }
        return instance;
    }

    // Fayla yazma əməliyyatı (Sinxronizə olunmuşdur)
    public synchronized void logActivity(String userId, ActivityType activityType, String details) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String logMessage = String.format(
                "[%s] | USER: %s | TYPE: %s | DETAILS: %s",
                timestamp,
                userId,
                activityType.name(),
                details
        );

        try (
                FileWriter fw = new FileWriter(LOG_FILE_PATH, true); // append=true
                PrintWriter pw = new PrintWriter(fw)
        ) {
            pw.println(logMessage);
        } catch (IOException e) {
            System.err.println("Xəta! Log faylına yazıla bilmədi: " + e.getMessage());
        }
    }

    // Fayldan oxuma əməliyyatı (Audit Jurnalı TableView üçün)
    public List<String> readAllLogs() {
        try {
            File logFile = new File(LOG_FILE_PATH);
            if (!logFile.exists()) {
                return Collections.emptyList();
            }
            return Files.lines(logFile.toPath())
                    .collect(Collectors.toList());
        } catch (IOException e) {
            System.err.println("Audit Log oxunarkən xəta: " + e.getMessage());
            return Collections.emptyList();
        }
    }
}
