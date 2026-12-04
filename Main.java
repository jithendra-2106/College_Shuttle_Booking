

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        Shuttle shuttle = new Shuttle("IARE - Miyapur", "9:00 AM", 40);

        int choice;

        do {
            System.out.println("\n===== CAMPUS SHUTTLE BOOKING =====");
            System.out.println("1. Book Seat");
            System.out.println("2. Cancel Booking");
            System.out.println("3. Display Shuttle Details");
            System.out.println("4. Display Passenger List");
            System.out.println("5. Exit");

            System.out.print("Enter your choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    System.out.print("Enter passenger name: ");
                    String name = sc.nextLine();

                    shuttle.bookSeat(name);
                    System.out.println("Remaining Seats: " +
                            shuttle.getRemainingSeats());
                    break;

                case 2:
                    System.out.print("Enter passenger name: ");
                    String cancelName = sc.nextLine();

                    shuttle.cancelBooking(cancelName);
                    System.out.println("Remaining Seats: " +
                            shuttle.getRemainingSeats());
                    break;

                case 3:
                    shuttle.displayDetails();
                    break;

                case 4:
                    shuttle.displayPassengers();
                    break;

                case 5:
                    System.out.println("Thank you for using Campus Shuttle Booking!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 5);

        sc.close();
    }
}
