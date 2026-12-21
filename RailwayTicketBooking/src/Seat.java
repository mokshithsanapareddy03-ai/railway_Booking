import java.io.Serializable;

public final class Seat implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int seatNumber;
    private final String coachNumber, seatType;
    private boolean available = true;

    Seat(int number, String coach, String type) {
        seatNumber = number;
        coachNumber = coach;
        seatType = type;
    }
    public boolean isAvailable() { return available; }
    void allocateSeat() {
        if (!available) throw new IllegalStateException("Seat already allocated.");
        available = false;
    }
    void releaseSeat() {
        if (available) throw new IllegalStateException("Seat is already free.");
        available = true;
    }
    public String label() { return coachNumber + "-" + seatNumber + " (" + seatType + ")"; }
    public void displaySeat() { System.out.println(label() + (available ? " available" : " occupied")); }
}

