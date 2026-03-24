import java.util.*;

// ─────────────────────────────────────────────────────────────
// Domain Model: Reservation
// ─────────────────────────────────────────────────────────────
class Reservation {
    private final String guestName;
    private final String roomType;
    private final int numberOfNights;

    public Reservation(String guestName, String roomType, int numberOfNights) {
        this.guestName      = guestName;
        this.roomType       = roomType;
        this.numberOfNights = numberOfNights;
    }

    public String getGuestName()   { return guestName; }
    public String getRoomType()    { return roomType; }
    public int getNumberOfNights() { return numberOfNights; }

    @Override
    public String toString() {
        return "Guest: " + guestName +
                " | Room Type: " + roomType +
                " | Nights: " + numberOfNights;
    }
}

// ─────────────────────────────────────────────────────────────
// Inventory Service
// ─────────────────────────────────────────────────────────────
class InventoryService {
    private final Map<String, Integer> roomAvailability = new HashMap<>();

    public void addRooms(String roomType, int count) {
        roomAvailability.put(roomType,
                roomAvailability.getOrDefault(roomType, 0) + count);
    }

    public boolean isAvailable(String roomType) {
        return roomAvailability.getOrDefault(roomType, 0) > 0;
    }

    public void decrementRoom(String roomType) {
        int current = roomAvailability.getOrDefault(roomType, 0);
        if (current > 0) {
            roomAvailability.put(roomType, current - 1);
        }
    }

    public int getAvailability(String roomType) {
        return roomAvailability.getOrDefault(roomType, 0);
    }

    public void displayInventory() {
        System.out.println("----------------------------------------------------");
        System.out.println("         Current Inventory - BookMyStay");
        System.out.println("----------------------------------------------------");
        for (Map.Entry<String, Integer> entry : roomAvailability.entrySet()) {
            System.out.println("  " + entry.getKey() + " -> " + entry.getValue() + " available");
        }
        System.out.println("----------------------------------------------------");
    }
}

// ─────────────────────────────────────────────────────────────
// Booking Service — Allocation with Uniqueness Enforcement
// ─────────────────────────────────────────────────────────────
class BookingService {
    private final InventoryService inventoryService;

    // Maps roomType -> Set of allocated room IDs (prevents double booking)
    private final Map<String, Set<String>> allocatedRooms = new HashMap<>();

    // Counter per room type for ID generation
    private final Map<String, Integer> roomCounters = new HashMap<>();

    public BookingService(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    public void processQueue(Queue<Reservation> requestQueue) {
        System.out.println("----------------------------------------------------");
        System.out.println("     Processing Booking Requests - BookMyStay");
        System.out.println("----------------------------------------------------");

        while (!requestQueue.isEmpty()) {
            // Dequeue in FIFO order
            Reservation reservation = requestQueue.poll();
            String roomType = reservation.getRoomType();

            System.out.println();
            System.out.println("Processing: " + reservation);

            if (!inventoryService.isAvailable(roomType)) {
                System.out.println("[ FAILED ] No rooms available for type: " + roomType);
                continue;
            }

            // Generate unique room ID
            String roomId = generateRoomId(roomType);

            // Ensure uniqueness via Set
            allocatedRooms.putIfAbsent(roomType, new HashSet<>());
            Set<String> assigned = allocatedRooms.get(roomType);

            if (assigned.contains(roomId)) {
                System.out.println("[ ERROR ] Duplicate room ID detected: " + roomId);
                continue;
            }

            // Atomic allocation: record ID + decrement inventory
            assigned.add(roomId);
            inventoryService.decrementRoom(roomType);

            System.out.println("[ CONFIRMED ] Room ID : " + roomId +
                    " assigned to " + reservation.getGuestName());
        }

        System.out.println();
        System.out.println("----------------------------------------------------");
        System.out.println("All requests processed.");
        System.out.println("----------------------------------------------------");
    }

    private String generateRoomId(String roomType) {
        int counter = roomCounters.getOrDefault(roomType, 100) + 1;
        roomCounters.put(roomType, counter);
        return roomType.substring(0, 3).toUpperCase() + "-" + counter;
    }

    public void displayAllocations() {
        System.out.println("----------------------------------------------------");
        System.out.println("         Room Allocations - BookMyStay");
        System.out.println("----------------------------------------------------");
        for (Map.Entry<String, Set<String>> entry : allocatedRooms.entrySet()) {
            System.out.println("  " + entry.getKey() + " -> " + entry.getValue());
        }
        System.out.println("----------------------------------------------------");
    }
}

// ─────────────────────────────────────────────────────────────
// Main Driver
// ─────────────────────────────────────────────────────────────
public class UseCase6RoomAllocationService {

    public static void main(String[] args) {

        System.out.println("====================================================");
        System.out.println("  Use Case 6: Reservation Confirmation & Room Allocation");
        System.out.println("====================================================");
        System.out.println();

        // Step 1: Setup inventory
        InventoryService inventoryService = new InventoryService();
        inventoryService.addRooms("Standard",  3);
        inventoryService.addRooms("Deluxe",    2);
        inventoryService.addRooms("Suite",     1);
        inventoryService.addRooms("Penthouse", 0);

        System.out.println("Initial Inventory:");
        inventoryService.displayInventory();
        System.out.println();

        // Step 2: Build booking request queue (FIFO)
        Queue<Reservation> requestQueue = new LinkedList<>();
        requestQueue.offer(new Reservation("Alice",   "Standard",  3));
        requestQueue.offer(new Reservation("Bob",     "Deluxe",    2));
        requestQueue.offer(new Reservation("Charlie", "Suite",     5));
        requestQueue.offer(new Reservation("Diana",   "Standard",  1));
        requestQueue.offer(new Reservation("Eve",     "Penthouse", 4));
        requestQueue.offer(new Reservation("Frank",   "Standard",  2));
        requestQueue.offer(new Reservation("Grace",   "Deluxe",    3));
        requestQueue.offer(new Reservation("Hank",    "Standard",  1));

        // Step 3: Process queue and allocate rooms
        BookingService bookingService = new BookingService(inventoryService);
        bookingService.processQueue(requestQueue);

        // Step 4: Display final allocations
        System.out.println();
        bookingService.displayAllocations();

        // Step 5: Display updated inventory
        System.out.println();
        System.out.println("Updated Inventory After Allocation:");
        inventoryService.displayInventory();

        System.out.println();
        System.out.println("[ OK ] Double-booking prevented via Set uniqueness.");
        System.out.println("[ OK ] Inventory synchronized after each allocation.");
        System.out.println("====================================================");
    }
}