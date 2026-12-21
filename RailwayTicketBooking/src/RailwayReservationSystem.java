import java.io.*;
import java.nio.file.*;
import java.util.*;

public final class RailwayReservationSystem implements Serializable {
    private static final long serialVersionUID = 1L;
    private final Map<String, Passenger> passengers = new LinkedHashMap<>();
    private final Map<String, Train> trains = new LinkedHashMap<>();
    // Insertion order provides FIFO promotion for each train.
    private final Map<String, Booking> bookings = new LinkedHashMap<>();
    private final Map<String, Cancellation> cancellations = new LinkedHashMap<>();
    private long nextBooking = 1, nextCancellation = 1;

    public void registerPassenger(Passenger p) {
        if (passengers.putIfAbsent(p.getPassengerId(), p) != null)
            throw new IllegalArgumentException("Duplicate passenger ID.");
    }
    public void displayPassenger(String id) {
        passenger(id).displayPassenger();
    }
    private Passenger passenger(String id) {
        Passenger p = passengers.get(id);
        if (p == null) throw new IllegalArgumentException("Passenger not found.");
        return p;
    }
    public void addTrain(Train train) {
        if (trains.putIfAbsent(train.getTrainId(), train) != null)
            throw new IllegalArgumentException("Duplicate train ID.");
    }
    private Train train(String id) {
        Train t = trains.get(id);
        if (t == null) throw new IllegalArgumentException("Train not found.");
        return t;
    }
    private Booking booking(String id) {
        Booking b = bookings.get(id);
        if (b == null) throw new IllegalArgumentException("Booking not found.");
        return b;
    }
    public void displayAllTrains() { trains.values().forEach(Train::displayTrainDetails); }
    public void searchTrain(String source, String destination) {
        List<Train> found = trains.values().stream().filter(t -> t.matches(source, destination)).toList();
        if (found.isEmpty()) System.out.println("No matching trains.");
        found.forEach(Train::displayTrainDetails);
    }
    public void checkAvailability(String id) { train(id).displayTrainDetails(); }

    public Booking bookTicket(String passengerId, String trainId, double fare) {
        if (!Double.isFinite(fare) || fare < 0) throw new IllegalArgumentException("Invalid fare.");
        Passenger p = passenger(passengerId);
        Train t = train(trainId);
        Booking b = new Booking("B" + nextBooking++, p, t, fare);
        Seat seat = t.firstAvailable();
        if (seat != null) b.bookTicket(seat);
        bookings.put(b.getBookingId(), b);
        return b;
    }
    // Option 8 retries assignment for the oldest waiting booking on this train.
    public Booking allocateSeat(String bookingId) {
        Booking b = booking(bookingId);
        if (b.getStatus() != Booking.Status.WAITING)
            throw new IllegalStateException("Only waiting bookings can receive a seat.");
        Booking oldest = bookings.values().stream()
                .filter(x -> x.getTrain() == b.getTrain() && x.getStatus() == Booking.Status.WAITING)
                .findFirst().orElseThrow();
        if (oldest != b) throw new IllegalStateException("Earlier waiting booking has priority.");
        Seat seat = b.getTrain().firstAvailable();
        if (seat == null) throw new IllegalStateException("No seats available; booking remains waiting.");
        b.bookTicket(seat);
        return b;
    }
    public Cancellation cancelTicket(String id) {
        Booking b = booking(id);
        if (b.getStatus() == Booking.Status.CANCELLED)
            throw new IllegalStateException("Already cancelled.");
        Cancellation c = Cancellation.processCancellation("C" + nextCancellation++, b);
        cancellations.put(id, c);
        Train t = b.getTrain();
        if (t.getAvailableSeats() > 0) {
            bookings.values().stream()
                    .filter(x -> x.getTrain() == t && x.getStatus() == Booking.Status.WAITING)
                    .findFirst().ifPresent(x -> {
                        x.bookTicket(t.firstAvailable());
                        System.out.println("Promoted waiting booking " + x.getBookingId());
                    });
        }
        return c;
    }
    public void checkBookingStatus(String id) { booking(id).displayBooking(); }
    public void displayAllBookings() { bookings.values().forEach(Booking::displayBooking); }
    public void displayCancellation(String id) {
        Cancellation c = cancellations.get(id);
        if (c == null) throw new IllegalArgumentException("No cancellation for this booking.");
        c.displayCancellation();
    }

    public static RailwayReservationSystem load(Path path) throws IOException, ClassNotFoundException {
        if (!Files.exists(path)) return new RailwayReservationSystem();
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(path))) {
            return (RailwayReservationSystem) in.readObject();
        }
    }
    public void save(Path path) throws IOException {
        Path temp = path.resolveSibling(path.getFileName() + ".tmp");
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temp))) {
            out.writeObject(this);
        }
        Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
    }
    public void addSamples() {
        registerPassenger(Passenger.addPassenger("P1", "Asha Rao", 28, "Female", "9876543210"));
        registerPassenger(Passenger.addPassenger("P2", "Ravi Shah", 34, "Male", "9876543211"));
        addTrain(new Train("T1", "City Express", "Delhi", "Jaipur", 2));
        addTrain(new Train("T2", "Coastal Express", "Mumbai", "Goa", 40));
    }
}

