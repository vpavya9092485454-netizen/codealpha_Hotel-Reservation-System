import java.io.*;
import java.util.*;

// Class representing a Room (OOP Principle: Encapsulation)
class Room implements Serializable {
    private int roomNumber;
    private String category;
    private double price;
    private boolean isAvailable;

    public Room(int roomNumber, String category, double price) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.price = price;
        this.isAvailable = true;
    }

    public int getRoomNumber() { return roomNumber; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }

    @Override
    public String toString() {
        return String.format("Room %d [%-10s] - $%.2f (%s)", 
                roomNumber, category, price, (isAvailable ? "Available" : "Booked"));
    }
}

// Class representing a Booking
class Booking implements Serializable {
    private String guestName;
    private int roomNumber;
    private double amountPaid;

    public Booking(String guestName, int roomNumber, double amountPaid) {
        this.guestName = guestName;
        this.roomNumber = roomNumber;
        this.amountPaid = amountPaid;
    }

    public int getRoomNumber() { return roomNumber; }
    public String getGuestName() { return guestName; }

    @Override
    public String toString() {
        return "Guest: " + guestName + " | Room: " + roomNumber + " | Paid: $" + amountPaid;
    }
}

public class HotelReservationSystem {
    private static List<Room> rooms = new ArrayList<>();
    private static List<Booking> bookings = new ArrayList<>();
    private static final String FILE_NAME = "hotel_data.txt";
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        loadData(); // Load existing data from file
        if (rooms.isEmpty()) initializeRooms(); // Create default rooms if file is empty

        System.out.println("--- CodeAlpha Hotel Reservation System ---");

        while (true) {
            System.out.println("\n1. Search Available Rooms\n2. Make a Reservation\n3. Cancel Reservation\n4. View All Bookings\n5. Exit");
            System.out.print("Choose option: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1": searchAvailableRooms(); break;
                case "2": makeReservation(); break;
                case "3": cancelReservation(); break;
                case "4": viewAllBookings(); break;
                case "5": saveData(); System.out.println("Data saved. Exiting..."); return;
                default: System.out.println("Invalid choice!");
            }
        }
    }

    private static void initializeRooms() {
        rooms.add(new Room(101, "Standard", 50.0));
        rooms.add(new Room(102, "Standard", 50.0));
        rooms.add(new Room(201, "Deluxe", 100.0));
        rooms.add(new Room(202, "Deluxe", 100.0));
        rooms.add(new Room(301, "Suite", 250.0));
    }

    private static void searchAvailableRooms() {
        System.out.println("\n--- Available Rooms ---");
        boolean found = false;
        for (Room r : rooms) {
            if (r.isAvailable()) {
                System.out.println(r);
                found = true;
            }
        }
        if (!found) System.out.println("No rooms currently available.");
    }

    private static void makeReservation() {
        searchAvailableRooms();
        System.out.print("\nEnter Room Number to book: ");
        int roomNum;
        try {
            roomNum = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid room number format.");
            return;
        }

        Room selectedRoom = null;
        for (Room r : rooms) {
            if (r.getRoomNumber() == roomNum && r.isAvailable()) {
                selectedRoom = r;
                break;
            }
        }

        if (selectedRoom != null) {
            System.out.print("Enter Guest Name: ");
            String name = scanner.nextLine();
            
            // Payment Simulation
            System.out.println("Processing payment of $" + selectedRoom.getPrice() + "...");
            System.out.println("Payment Successful!");

            selectedRoom.setAvailable(false);
            bookings.add(new Booking(name, roomNum, selectedRoom.getPrice()));
            System.out.println("Reservation confirmed for room " + roomNum);
        } else {
            System.out.println("Room is either booked or does not exist.");
        }
    }

    private static void cancelReservation() {
        System.out.print("Enter Room Number to cancel: ");
        int roomNum = Integer.parseInt(scanner.nextLine());

        Booking toRemove = null;
        for (Booking b : bookings) {
            if (b.getRoomNumber() == roomNum) {
                toRemove = b;
                break;
            }
        }

        if (toRemove != null) {
            bookings.remove(toRemove);
            for (Room r : rooms) {
                if (r.getRoomNumber() == roomNum) {
                    r.setAvailable(true);
                    break;
                }
            }
            System.out.println("Reservation for Room " + roomNum + " cancelled successfully.");
        } else {
            System.out.println("No active booking found for this room.");
        }
    }

    private static void viewAllBookings() {
        System.out.println("\n--- Current Bookings ---");
        if (bookings.isEmpty()) System.out.println("No active reservations.");
        else {
            for (Booking b : bookings) System.out.println(b);
        }
    }

    // File I/O Logic
    private static void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(rooms);
            oos.writeObject(bookings);
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private static void loadData() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            rooms = (List<Room>) ois.readObject();
            bookings = (List<Booking>) ois.readObject();
        } catch (Exception e) {
            System.out.println("Initializing new data...");
        }
    }
}