import java.io.Serializable;
import java.time.LocalDate;

public final class Cancellation implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String cancellationId, bookingId;
    private final LocalDate cancellationDate;
    private final double refundAmount;

    private Cancellation(String id, String bookingId, double refund) {
        this.cancellationId = id;
        this.bookingId = bookingId;
        this.cancellationDate = LocalDate.now();
        this.refundAmount = refund;
    }
    static Cancellation processCancellation(String id, Booking booking) {
        double refund = booking.getStatus() == Booking.Status.CONFIRMED ? booking.getFare() : 0;
        booking.cancelTicket();
        return new Cancellation(id, booking.getBookingId(), refund);
    }
    public void displayCancellation() {
        System.out.printf("%s | booking %s | %s | refund %.2f%n",
                cancellationId, bookingId, cancellationDate, refundAmount);
    }
}

