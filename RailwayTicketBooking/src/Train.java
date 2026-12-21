import java.io.Serializable;
import java.util.*;

public final class Train implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String trainId, trainName, source, destination;
    private final int totalSeats;
    private final List<Seat> seats = new ArrayList<>();

    public Train(String id, String name, String source, String destination, int totalSeats) {
        if (id == null || id.isBlank() || name == null || name.isBlank()
                || source == null || source.isBlank() || destination == null || destination.isBlank()
                || source.equalsIgnoreCase(destination) || totalSeats < 1 || totalSeats > 10000)
            throw new IllegalArgumentException("Invalid train details.");
        this.trainId = id.trim();
        this.trainName = name.trim();
        this.source = source.trim();
        this.destination = destination.trim();
        this.totalSeats = totalSeats;
        for (int i = 0; i < totalSeats; i++)
            seats.add(new Seat(i % 40 + 1, "C" + (i / 40 + 1), "Standard"));
    }
    public String getTrainId() { return trainId; }
    public boolean matches(String from, String to) {
        return source.equalsIgnoreCase(from.trim()) && destination.equalsIgnoreCase(to.trim());
    }
    public long getAvailableSeats() { return seats.stream().filter(Seat::isAvailable).count(); }
    Seat firstAvailable() {
        return seats.stream().filter(Seat::isAvailable).findFirst().orElse(null);
    }
    public void displayTrainDetails() {
        System.out.printf("%s | %s | %s -> %s | %d/%d available%n",
                trainId, trainName, source, destination, getAvailableSeats(), totalSeats);
    }
}

