import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicLong;

public class Transaction {
    private static final AtomicLong SEQ = new AtomicLong();

    private String id;
    private String medicineName;
    private String batchNumber;
    private int quantity;
    private LocalDateTime timestamp;

    public Transaction(String medicineName, String batchNumber, int quantity) {
        this("TXN-" + System.currentTimeMillis() + "-" + SEQ.incrementAndGet(),
                medicineName, batchNumber, quantity, LocalDateTime.now());
    }

    public Transaction(String id, String medicineName, String batchNumber, int quantity, LocalDateTime timestamp) {
        this.id = id;
        this.medicineName = medicineName;
        this.batchNumber = batchNumber;
        this.quantity = quantity;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public String getMedicineName() { return medicineName; }
    public String getBatchNumber() { return batchNumber; }
    public int getQuantity() { return quantity; }
    public LocalDateTime getTimestamp() { return timestamp; }
}