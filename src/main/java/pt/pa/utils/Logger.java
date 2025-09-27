package pt.pa.utils;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
public class Logger {
    private static final String LOG_FILE = "operations.log";
    private static Logger instance;
    private FileWriter writer;
    // Singleton pattern to ensure a single logger instance
    private Logger() {
        try {
            writer = new FileWriter(LOG_FILE, true); // Append mode
        } catch (IOException e) {
            System.err.println("Falha ao iniciar o Logger: " + e.getMessage());
        }
    }
    public static Logger getInstance() {
        if (instance == null) {
            instance = new Logger();
        }
        return instance;
    }
    public synchronized void log(String level, String message) {
        if (writer != null) {
            try {
                String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                writer.write("[" + timestamp + "] [" + level + "]: " + message + "\n");
                writer.flush();
            } catch (IOException e) {
                System.err.println("Falha ao registar no logger: " + e.getMessage());
            }
        }
    }
    public void info(String message) {
        log("INFO", message);
    }
    public void error(String message) {
        log("ERROR", message);
    }
    public void close() {
        if (writer != null) {
            try {
                writer.close();
            } catch (IOException e) {
                System.err.println("Falha ao fechar o logger: " + e.getMessage());
            }
        }
    }
}