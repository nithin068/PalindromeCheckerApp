import java.util.*;

// Custom Exception for invalid booking scenarios
class InvalidBookingException extends Exception {
    public InvalidBookingException(String message) {
        super(message);
    }
}

// Inventory Manager (with validation)
class RoomInventoryManager {

    private Map<String, Integer> roomInventory;

    public RoomInventoryManager() {
        roomInventory = new HashMap<>();
        roomInventory.put("Standard", 2);
        roomInventory.put("Deluxe", 1);
        roomInventory.put("Suite", 0);
    }

    // Validate room type
    public void validateRoomType(String roomType) throws InvalidBookingException {
        if (!roomInventory.containsKey(roomType)) {
            throw new InvalidBookingException("Invalid room type: " + roomType);
        }
    }

    // Check availability
    public void validateAvailability(String roomType) throws InvalidBookingException {
        int available = roomInventory.get(roomType);
        if (available <= 0) {
            throw new InvalidBookingException("No rooms available for type: " + roomType);
        }
    }

    // Allocate room (safe update)
    public void allocateRoom(String roomType) throws InvalidBookingException {
        validateRoomType(roomType);
        validateAvailability(roomType);

        int current = roomInventory.get(roomType);

        if (current - 1 < 0) {
            throw new InvalidBookingException("Inventory cannot go negative!");
        }

        roomInventory.put(roomType, current - 1);
    }

    public void displayInventory() {
        System.out.println("Current Inventory: " + roomInventory);
    }
}

// Booking Service with validation
class BookingService {

    private RoomInventoryManager inventoryManager;

    public BookingService(RoomInventoryManager inventoryManager) {
        this.inventoryManager = inventoryManager;
    }

    public void createBooking(String guestName, String roomType) {
        try {
            if (guestName == null || guestName.trim().isEmpty()) {
                throw new InvalidBookingException("Guest name cannot be empty");
            }

            inventoryManager.allocateRoom(roomType);

            System.out.println("Booking confirmed for " + guestName + " in " + roomType + " room.");

        } catch (InvalidBookingException e) {
            System.out.println("Booking failed: " + e.getMessage());
        }
    }
}

// Main class
public class UseCase9ErrorHandlingValidation {

    public static void main(String[] args) {

        RoomInventoryManager inventoryManager = new RoomInventoryManager();
        BookingService bookingService = new BookingService(inventoryManager);

        inventoryManager.displayInventory();

        // Valid booking
        bookingService.createBooking("Alice", "Standard");

        // Invalid room type
        bookingService.createBooking("Bob", "Premium");

        // No availability
        bookingService.createBooking("Charlie", "Suite");

        // Empty guest name
        bookingService.createBooking("", "Deluxe");

        inventoryManager.displayInventory();
    }
}