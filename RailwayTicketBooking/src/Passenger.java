import java.io.Serializable;

public final class Passenger implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String passengerId, name, gender, phone;
    private final int age;

    private Passenger(String id, String name, int age, String gender, String phone) {
        if (id == null || id.isBlank() || name == null || name.isBlank()
                || gender == null || gender.isBlank() || age < 1 || age > 120
                || phone == null || !phone.matches("[0-9+][0-9 -]{6,18}"))
            throw new IllegalArgumentException("Invalid passenger details.");
        this.passengerId = id.trim();
        this.name = name.trim();
        this.age = age;
        this.gender = gender.trim();
        this.phone = phone;
    }

    public static Passenger addPassenger(String id, String name, int age, String gender, String phone) {
        return new Passenger(id, name, age, gender, phone);
    }
    public String getPassengerId() { return passengerId; }
    public void displayPassenger() {
        System.out.printf("%s | %s | age %d | %s | %s%n", passengerId, name, age, gender, phone);
    }
}

