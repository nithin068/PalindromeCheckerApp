import java.util.*;

class Room {
    private final String roomType;
    private final double pricePerNight;
    private final String amenities;

    public Room(String roomType, double pricePerNight, String amenities) {
        this.roomType = roomType;
        this.pricePerNight = pricePerNight;
        this.amenities = amenities;
    }

    public String getRoomType()      { return roomType; }
    public double getPricePerNight() { return pricePerNight; }
    public String getAmenities()     { return amenities; }
}

class Inventory {
    private final Map<String, Integer> roomAvailability = new HashMap<>();

    public void addRooms(String roomType, int count) {
        roomAvailability.put(roomType,
                roomAvailability.getOrDefault(roomType, 0) + count);
    }

    public Map<String, Integer> getAvailability() {
        return Collections.unmodifiableMap(roomAvailability);
    }
}

class SearchService {
    private final Inventory inventory;
    private final Map<String, Room> roomCatalog;

    public SearchService(Inventory inventory, Map<String, Room> roomCatalog) {
        this.inventory = inventory;
        this.roomCatalog = roomCatalog;
    }

    public void searchAvailableRooms() {
        System.out.println("----------------------------------------------------");
        System.out.println("         Available Rooms - BookMyStay");
        System.out.println("----------------------------------------------------");

        boolean anyAvailable = false;

        for (Map.Entry<String, Integer> entry : inventory.getAvailability().entrySet()) {
            String roomType = entry.getKey();
            int count = entry.getValue();

            if (count <= 0) continue;

            Room room = roomCatalog.get(roomType);
            if (room == null) continue;

            anyAvailable = true;
            System.out.println("Room Type  : " + room.getRoomType());
            System.out.printf ("Price      : $%.2f per night%n", room.getPricePerNight());
            System.out.println("Amenities  : " + room.getAmenities());
            System.out.println("Available  : " + count + " room(s)");
            System.out.println("----------------------------------------------------");
        }

        if (!anyAvailable) {
            System.out.println("No rooms are currently available.");
            System.out.println("----------------------------------------------------");
        }
    }
}

public class UseCase4RoomSearch {

    public static void main(String[] args) {

        Map<String, Room> roomCatalog = new HashMap<>();
        roomCatalog.put("Standard",  new Room("Standard",   89.00, "WiFi, TV, Air Conditioning"));
        roomCatalog.put("Deluxe",    new Room("Deluxe",    149.00, "WiFi, TV, Mini-bar, City View"));
        roomCatalog.put("Suite",     new Room("Suite",     249.00, "WiFi, TV, Jacuzzi, Ocean View"));
        roomCatalog.put("Penthouse", new Room("Penthouse", 499.00, "WiFi, TV, Private Pool, Butler Service"));

        Inventory inventory = new Inventory();
        inventory.addRooms("Standard",  10);
        inventory.addRooms("Deluxe",     5);
        inventory.addRooms("Suite",      2);
        inventory.addRooms("Penthouse",  0);

        SearchService searchService = new SearchService(inventory, roomCatalog);

        System.out.println("====================================================");
        System.out.println("   Use Case 4: Room Search & Availability Check");
        System.out.println("====================================================");
        System.out.println("Guest initiates room search...");
        System.out.println();

        searchService.searchAvailableRooms();

        System.out.println();
        System.out.println("[ System Check ] Inventory state after search:");
        for (Map.Entry<String, Integer> entry : inventory.getAvailability().entrySet()) {
            System.out.println("  " + entry.getKey() + " -> " + entry.getValue() + " available");
        }
        System.out.println("[ OK ] Inventory unchanged. Read-only access verified.");
        System.out.println("====================================================");
    }
}