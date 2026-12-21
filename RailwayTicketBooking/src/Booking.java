import java.io.Serializable;
import java.time.LocalDate;

public final class Booking implements Serializable {
    private static final long serialVersionUID = 1L;
    public enum Status { CONFIRMED, WAITING, CANCELLED }
    private final String bookingId;
    private final Passenger passenger;
    private final Train train;
    private final LocalDate bookingDate;
    private final double fare;
    private Seat seat;
    private Status status = Status.WAITING;

    Booking(String id, Passenger passenger, Train train, double fare) {
        this.bookingId = id;
        this.passenger = passenger;
        this.train = train;
        this.fare = fare;
        this.bookingDate = LocalDate.now();
    }
    public String getBookingId() { return bookingId; }
    public Train getTrain() { return train; }
    public Status getStatus() { return status; }
    double getFare() { return fare; }

    void bookTicket(Seat assigned) {
        if (status != Status.WAITING || assigned == null)
            throw new IllegalStateException("Cannot assign seat.");
        assigned.allocateSeat();
        seat = assigned;
        status = Status.CONFIRMED;
    }
    void cancelTicket() {
        if (status == Status.CANCELLED) throw new IllegalStateException("Already cancelled.");
        if (seat != null) seat.releaseSeat();
        seat = null;
        status = Status.CANCELLED;
    }
    public void displayBooking() {
        System.out.printf("%s | train %s | %s | %s | seat %s | fare %.2f%n",
                bookingId, train.getTrainId(), bookingDate, status,
                seat == null ? "-" : seat.label(), fare);
        passenger.displayPassenger();
    }
}

