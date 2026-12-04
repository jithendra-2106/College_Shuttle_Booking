


import java.util.ArrayList;

public class Shuttle {

    private String route;
    private String departureTime;
    private int totalSeats;
    private ArrayList<String> passengers;

    public Shuttle(String route, String departureTime, int totalSeats) {
        this.route = route;
        this.departureTime = departureTime;
        this.totalSeats = totalSeats;
        this.passengers = new ArrayList<>();
    }

    public boolean bookSeat(String passengerName) {

        if (passengers.size() < totalSeats) {
            passengers.add(passengerName);
            return true;
        }

        return false;
    }

    public boolean cancelBooking(String passengerName) {
        return passengers.remove(passengerName);
    }

    public int getRemainingSeats() {
        return totalSeats - passengers.size();
    }

    public int getBookedSeats() {
        return passengers.size();
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public ArrayList<String> getPassengers() {
        return new ArrayList<>(passengers);
    }

    // Display shuttle details
    public void displayDetails() {

        System.out.println("\n--- Shuttle Details ---");
        System.out.println("Route: " + route);
        System.out.println("Departure: " + departureTime);
        System.out.println("Total Seats: " + totalSeats);
        System.out.println("Booked Seats: " + getBookedSeats());
        System.out.println("Remaining Seats: " + getRemainingSeats());
    }

    // Display passenger list
    public void displayPassengers() {

        System.out.println("\nPassenger List:");

        if (passengers.isEmpty()) {
            System.out.println("No passengers booked yet.");
        } else {
            for (String passenger : passengers) {
                System.out.println(passenger);
            }
        }
    }

}
