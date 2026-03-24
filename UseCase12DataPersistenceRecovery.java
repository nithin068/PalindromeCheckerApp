import java.io.*;
import java.util.*;

// Serializable Reservation
class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;

    private String reservationId;
    private String guestName;
    private String roomType;

    public Reservation(String reservationId, String guestName, String roomType) {
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomType = roomType;
    }

    @Override
    public String toString() {
        return reservationId + " | " + guestName + " | " + roomType;
    }
}

// Wrapper class to persist system state
class SystemState implements Serializable {
    private static final long serialVersionUID = 1L;

    Map<String, Integer> inventory;
    List<Reservation> reservations;

    public SystemState(Map<String, Integer> inventory, List<Reservation> reservations) {
        this.inventory = inventory;
        this.reservations = reservations;
    }
}

// Persistence Service
class PersistenceService {

    private static final String FILE_NAME = "system_state.dat";

    // Save state
    public void save(SystemState state) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(state);
            System.out.println("System state saved successfully.");
        } catch (IOException e) {
            System.out.println("Error saving system state: " + e.getMessage());
        }
    }

    // Load state
    public SystemState load() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            SystemState state = (SystemState) ois.readObject();
            System.out.println("System state loaded successfully.");
            return state;
        } catch (FileNotFoundException e) {
            System.out.println("No previous state found. Starting fresh.");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading state. Starting with safe defaults.");
        }
        return null;
    }
}

// Main Class
public class UseCase12DataPersistenceRecovery {

    public static void main(String[] args) {

        PersistenceService persistenceService = new PersistenceService();

        // Try loading previous state
        SystemState state = persistenceService.load();

        Map<String, Integer> inventory;
        List<Reservation> reservations;

        if (state != null) {
            inventory = state.inventory;
            reservations = state.reservations;
        } else {
            // Initialize fresh state
            inventory = new HashMap<>();
            inventory.put("Standard", 2);
            inventory.put("Deluxe", 1);

            reservations = new ArrayList<>();
        }

        // Display recovered state
        System.out.println("\nCurrent Inventory: " + inventory);
        System.out.println("Booking History:");
        for (Reservation r : reservations) {
            System.out.println(r);
        }

        // Simulate new booking
        Reservation newRes = new Reservation("RES301", "Alice", "Standard");
        reservations.add(newRes);
        inventory.put("Standard", inventory.get("Standard") - 1);

        System.out.println("\nNew booking added: " + newRes);

        // Save updated state before shutdown
        SystemState newState = new SystemState(inventory, reservations);
        persistenceService.save(newState);

        System.out.println("\nSystem shutting down...");
    }
}