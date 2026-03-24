import java.util.*;

// Reservation class
class Reservation {
    private String reservationId;
    private String guestName;
    private String roomType;
    private String roomId;
    private boolean isActive;

    public Reservation(String reservationId, String guestName, String roomType, String roomId) {
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomType = roomType;
        this.roomId = roomId;
        this.isActive = true;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getRoomType() {
        return roomType;
    }

    public String getRoomId() {
        return roomId;
    }

    public boolean isActive() {
        return isActive;
    }

    public void cancel() {
        this.isActive = false;
    }

    @Override
    public String toString() {
        return reservationId + " | " + guestName + " | " + roomType + " | Room: " + roomId + " | Active: " + isActive;
    }
}

// Inventory Manager
class RoomInventoryManager {

    private Map<String, Integer> inventory;

    public RoomInventoryManager() {
        inventory = new HashMap<>();
        inventory.put("Standard", 2);
        inventory.put("Deluxe", 1);
    }

    public boolean isAvailable(String roomType) {
        return inventory.getOrDefault(roomType, 0) > 0;
    }

    public void allocate(String roomType) {
        inventory.put(roomType, inventory.get(roomType) - 1);
    }

    public void release(String roomType) {
        inventory.put(roomType, inventory.getOrDefault(roomType, 0) + 1);
    }

    public void display() {
        System.out.println("Inventory: " + inventory);
    }
}

// Booking Service
class BookingService {

    private RoomInventoryManager inventoryManager;
    private Map<String, Reservation> reservations;
    private Stack<String> rollbackStack;

    public BookingService(RoomInventoryManager inventoryManager) {
        this.inventoryManager = inventoryManager;
        this.reservations = new HashMap<>();
        this.rollbackStack = new Stack<>();
    }

    // Create booking
    public void createBooking(String reservationId, String guestName, String roomType) {

        if (!inventoryManager.isAvailable(roomType)) {
            System.out.println("Booking failed: No availability");
            return;
        }

        String roomId = roomType.substring(0, 1) + (new Random().nextInt(100));

        inventoryManager.allocate(roomType);

        Reservation res = new Reservation(reservationId, guestName, roomType, roomId);
        reservations.put(reservationId, res);

        System.out.println("Booking confirmed: " + res);
    }

    // Cancel booking with rollback
    public void cancelBooking(String reservationId) {

        if (!reservations.containsKey(reservationId)) {
            System.out.println("Cancellation failed: Reservation not found");
            return;
        }

        Reservation res = reservations.get(reservationId);

        if (!res.isActive()) {
            System.out.println("Cancellation failed: Already cancelled");
            return;
        }

        // Push roomId to rollback stack
        rollbackStack.push(res.getRoomId());

        // Restore inventory
        inventoryManager.release(res.getRoomType());

        // Mark reservation inactive
        res.cancel();

        System.out.println("Booking cancelled: " + reservationId +
                " | Released Room ID: " + rollbackStack.peek());
    }

    public void displayReservations() {
        for (Reservation r : reservations.values()) {
            System.out.println(r);
        }
    }
}

// Main class
public class UseCase10BookingCancellation {

    public static void main(String[] args) {

        RoomInventoryManager inventory = new RoomInventoryManager();
        BookingService service = new BookingService(inventory);

        inventory.display();

        // Create bookings
        service.createBooking("RES201", "Alice", "Standard");
        service.createBooking("RES202", "Bob", "Deluxe");

        inventory.display();

        // Cancel booking
        service.cancelBooking("RES201");

        inventory.display();

        // Invalid cancellation
        service.cancelBooking("RES999");

        // Duplicate cancellation
        service.cancelBooking("RES201");

        System.out.println("\nFinal Reservations:");
        service.displayReservations();
    }
}