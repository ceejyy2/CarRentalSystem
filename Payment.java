import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Payment {
    private final String paymentId;
    private final Booking booking;
    private final String method;
    private final double amount;
    private final double balanceAfter;
    private final LocalDateTime date;

    public Payment(String paymentId, Booking booking, String method,
                   double amount, double balanceAfter) {
        this.paymentId = paymentId;
        this.booking = booking;
        this.method = method;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.date = LocalDateTime.now();
    }

    public String getPaymentId() { return paymentId; }
    public Booking getBooking() { return booking; }
    public String getMethod() { return method; }
    public double getAmount() { return amount; }
    public double getBalanceAfter() { return balanceAfter; }

    public Object[] toRow() {
        return new Object[]{
                paymentId,
                booking.getRenter().getName(),
                booking.getCar().getPlateNo(),
                method,
                String.format("%,.2f", amount),
                String.format("%,.2f", balanceAfter),
                date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        };
    }
}