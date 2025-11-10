import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AuditService {
    private static AuditService instance;

    private final String fileName = "audit.csv";


    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy, HH:mm:ss");

    private AuditService() {}

    public static AuditService getInstance() {
        if (instance == null) {
            instance = new AuditService();
        }
        return instance;
    }

    public void logAction(String actiune) {
        try (FileWriter writer = new FileWriter(fileName, true)) {
            String timestamp = LocalDateTime.now().format(formatter);
            writer.write(actiune + "," + timestamp + "\n");
        } catch (IOException e) {
            System.out.println("Eroare la scrierea in audit.csv: " + e.getMessage());
        }
    }
}
