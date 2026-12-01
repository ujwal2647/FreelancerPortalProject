// Interface: a promise that a class can calculate an amount.
public interface Billable {
    double calculateAmount();                 // abstract method

    default String money(double amount) {     // default method
        return String.format("Rs. %,.2f", amount);
    }
}
