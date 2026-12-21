import java.io.*;
import java.nio.file.*;

public class Main {
    private static final BufferedReader INPUT = new BufferedReader(new InputStreamReader(System.in));
    private static final Path DATA = Path.of("railway-data.ser");

    private static String ask(String prompt) throws IOException {
        System.out.print(prompt);
        String line = INPUT.readLine();
        if (line == null) throw new EOFException();
        return line.trim();
    }
    private static int number(String prompt) throws IOException {
        try { return Integer.parseInt(ask(prompt)); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Enter a whole number."); }
    }
    private static void menu() {
        System.out.println("""
                1. Register Passenger
                2. Display Passenger Details
                3. Add Train
                4. Display All Trains
                5. Search Train
                6. Check Seat Availability
                7. Book Railway Ticket
                8. Allocate Seat
                9. Cancel Ticket
                10. Check Booking Status
                11. Display All Bookings
                12. Display Cancellation Details
                13. Exit
                """);
    }
    public static void main(String[] args) {
        try {
            RailwayReservationSystem system = RailwayReservationSystem.load(DATA);
            if (!Files.exists(DATA)) {
                system.addSamples();
                system.save(DATA);
            }
            menu();
            while (true) {
                try {
                    int choice = number("Choose option: ");
                    boolean changed = false;
                    switch (choice) {
                        case 1 -> {
                            String id = ask("Passenger ID: ");
                            String name = ask("Name: ");
                            int age = number("Age: ");
                            String gender = ask("Gender: ");
                            String phone = ask("Phone: ");
                            system.registerPassenger(Passenger.addPassenger(id, name, age, gender, phone));
                            changed = true;
                        }
                        case 2 -> system.displayPassenger(ask("Passenger ID: "));
                        case 3 -> {
                            String id = ask("Train ID: ");
                            String name = ask("Train name: ");
                            String from = ask("Source: ");
                            String to = ask("Destination: ");
                            system.addTrain(new Train(id, name, from, to, number("Total seats: ")));
                            changed = true;
                        }
                        case 4 -> system.displayAllTrains();
                        case 5 -> {
                            String from = ask("Source: ");
                            system.searchTrain(from, ask("Destination: "));
                        }
                        case 6 -> system.checkAvailability(ask("Train ID: "));
                        case 7 -> {
                            String passenger = ask("Registered passenger ID: ");
                            system.displayAllTrains();
                            String train = ask("Train ID: ");
                            Booking booking = system.bookTicket(passenger, train, 100.0);
                            changed = true;
                            booking.displayBooking();
                        }
                        case 8 -> {
                            Booking booking = system.allocateSeat(ask("Booking ID: "));
                            changed = true;
                            booking.displayBooking();
                        }
                        case 9 -> {
                            Cancellation cancellation = system.cancelTicket(ask("Booking ID: "));
                            changed = true;
                            cancellation.displayCancellation();
                        }
                        case 10 -> system.checkBookingStatus(ask("Booking ID: "));
                        case 11 -> system.displayAllBookings();
                        case 12 -> system.displayCancellation(ask("Booking ID: "));
                        case 13 -> { System.out.println("Goodbye."); return; }
                        default -> System.out.println("Invalid menu option.");
                    }
                    if (changed) system.save(DATA);
                } catch (IllegalArgumentException | IllegalStateException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        } catch (EOFException e) {
            System.out.println("\nInput closed.");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Cannot read or save reservation data: " + e.getMessage());
        }
    }
}

