import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Booking {
    public static final double DRIVER_FEE = 1000;
    public static final double CHILD_SEAT_FEE = 100;
    public static final double GPS_FEE = 150;
    public static final double CASH_DISCOUNT = 0.10;

    private final String bookingId;
    private final Renter renter;
    private final Vehicle car;
    private final LocalDate pickUp;
    private final LocalDate returnDate;
    private final int days;
    private final boolean withDriver;
    private final boolean childSeat;
    private final boolean gps;
    private final boolean cashPayment;

    private double rentalFee;
    private double extrasFee;
    private double discount;
    private double totalAmount;
    private double amountPaid;

    public Booking(String bookingId, Renter renter, Vehicle car, LocalDate pickUp,
                   LocalDate returnDate, boolean withDriver, boolean childSeat,
                   boolean gps, boolean cashPayment) {
        this.bookingId = bookingId;
        this.renter = renter;
        this.car = car;
        this.pickUp = pickUp;
        this.returnDate = returnDate;
        this.withDriver = withDriver;
        this.childSeat = childSeat;
        this.gps = gps;
        this.cashPayment = cashPayment;
        this.days = (int) ChronoUnit.DAYS.between(pickUp, returnDate);
        computeTotal();
    }

    private void computeTotal() {
        rentalFee = car.getRatePerDay() * days;

        double extrasPerDay = 0;
        if (withDriver) extrasPerDay += DRIVER_FEE;
        if (childSeat) extrasPerDay += CHILD_SEAT_FEE;
        if (gps) extrasPerDay += GPS_FEE;
        extrasFee = extrasPerDay * days;

        double subtotal = rentalFee + extrasFee;
        discount = cashPayment ? subtotal * CASH_DISCOUNT : 0;
        totalAmount = subtotal - discount;
    }

    public void addPayment(double amount) {
        amountPaid += amount;
    }

    public double getBalance() {
        return Math.max(0, Math.round((totalAmount - amountPaid) * 100) / 100.0);
    }

    public String getStatus() {
        if (getBalance() <= 0) return "PAID";
        if (amountPaid > 0) return "PARTIAL";
        return "UNPAID";
    }

    // True if this booking's dates overlap the given dates
    public boolean overlaps(LocalDate start, LocalDate end) {
        return pickUp.isBefore(end) && start.isBefore(returnDate);
    }

    // The payment mode chosen when the booking was made
    public String getPaymentMethod() {
        return cashPayment ? "Cash" : "Card";
    }

    public String getBookingId() { return bookingId; }
    public Renter getRenter() { return renter; }
    public Vehicle getCar() { return car; }
    public LocalDate getPickUp() { return pickUp; }
    public LocalDate getReturnDate() { return returnDate; }
    public int getDays() { return days; }
    public boolean isWithDriver() { return withDriver; }
    public boolean isChildSeat() { return childSeat; }
    public boolean isGps() { return gps; }
    public boolean isCashPayment() { return cashPayment; }
    public double getRentalFee() { return rentalFee; }
    public double getExtrasFee() { return extrasFee; }
    public double getDiscount() { return discount; }
    public double getTotalAmount() { return totalAmount; }
    public double getAmountPaid() { return amountPaid; }

    @Override
    public String toString() {
        return bookingId + " - " + renter.getName();
    }
}