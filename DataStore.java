import java.time.LocalDate;
import java.util.ArrayList;

public class DataStore {
    public static final ArrayList<Vehicle> cars = new ArrayList<>();
    public static final ArrayList<Booking> bookings = new ArrayList<>();
    public static final ArrayList<Payment> payments = new ArrayList<>();

    private static int bookingCounter = 1;
    private static int paymentCounter = 1;

    public static String nextBookingId() {
        return String.format("B%03d", bookingCounter);
    }

    public static String nextPaymentId() {
        return String.format("P%03d", paymentCounter);
    }

    public static void addBooking(Booking b) {
        bookings.add(b);
        bookingCounter++;
    }

    public static void addPayment(Payment p) {
        payments.add(p);
        paymentCounter++;
    }

    // Removes spaces and dashes so "ABC 123", "abc-123" and "ABC123" count as the same plate
    public static String normalizePlate(String plate) {
        return plate.replaceAll("[\\s-]", "").toUpperCase();
    }

    // Returns the car that owns this plate, or null if the plate is not used yet
    public static Vehicle findByPlate(String plate) {
        String wanted = normalizePlate(plate);
        for (Vehicle v : cars) {
            if (normalizePlate(v.getPlateNo()).equals(wanted)) {
                return v;
            }
        }
        return null;
    }

    public static boolean plateExists(String plate) {
        return findByPlate(plate) != null;
    }

    // A car is available if no existing booking overlaps the requested dates
    public static boolean isCarAvailable(Vehicle car, LocalDate start, LocalDate end) {
        for (Booking b : bookings) {
            if (b.getCar() == car && b.overlaps(start, end)) return false;
        }
        return true;
    }
}