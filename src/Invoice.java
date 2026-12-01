import java.time.LocalDate;

// Immutable class: fields are final and there are no setters.
// To "change" it (mark paid) we create a NEW Invoice.
public final class Invoice {
    private final String id;
    private final String projectId;
    private final double amount;
    private final LocalDate date;
    private final boolean paid;

    public Invoice(String id, String projectId, double amount, LocalDate date, boolean paid) {
        this.id = id;
        this.projectId = projectId;
        this.amount = amount;
        this.date = date;
        this.paid = paid;
    }

    public Invoice markPaid() {
        return new Invoice(id, projectId, amount, date, true);
    }

    public String getId() { return id; }
    public double getAmount() { return amount; }
    public boolean isPaid() { return paid; }

    @Override
    public String toString() {
        return String.format("%-4s project %-4s Rs.%,.2f  %s  %s",
                id, projectId, amount, date, paid ? "PAID" : "UNPAID");
    }
}
