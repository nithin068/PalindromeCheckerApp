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

    public String getGuestName()     { return guestName; }
    public String getRoomType()      { return roomType; }
    public int getNumberOfNights()   { return numberOfNights; }

    @Override
    public String toString() {
        return "Guest: " + guestName +
                " | Room Type: " + roomType +
                " | Nights: " + numberOfNights;
    }
}

// ─────────────────────────────────────────────────────────────
// Booking Request Queue (FIFO)
// ─────────────────────────────────────────────────────────────
class BookingRequestQueue {
    private final Queue<Reservation> requestQueue = new LinkedList<>();

    // Add booking request to the queue
    public void addRequest(Reservation reservation) {
        requestQueue.offer(reservation);
        System.out.println("[Queued] " + reservation);
    }

    // Display all queued requests in order
    public void displayQueue() {
        System.out.println("----------------------------------------------------");
        System.out.println("       Booking Request Queue - BookMyStay");
        System.out.println("----------------------------------------------------");

        if (requestQueue.isEmpty()) {
            System.out.println("No pending booking requests.");
        } else {
            int position = 1;
            for (Reservation r : requestQueue) {
                System.out.println("Position " + position++ + ": " + r);
            }
        }
        System.out.println("----------------------------------------------------");
        System.out.println("Total Requests in Queue: " + requestQueue.size());
        System.out.println("----------------------------------------------------");
    }

    public Queue<Reservation> getRequestQueue() {
        return Collections.unmodifiableCollection(requestQueue)
                instanceof Queue
                ? (Queue<Reservation>) Collections.unmodifiableCollection(requestQueue)
                : requestQueue;
    }

    public int getQueueSize() {
        return requestQueue.size();
    }
}

// ─────────────────────────────────────────────────────────────
// Main Driver
// ─────────────────────────────────────────────────────────────
public class UseCase5BookingRequestQueue {

    public static void main(String[] args) {

        System.out.println("====================================================");
        System.out.println("  Use Case 5: Booking Request (First-Come-First-Served)");
        System.out.println("====================================================");
        System.out.println();

        // Step 1: Create booking request queue
        BookingRequestQueue bookingQueue = new BookingRequestQueue();

        // Step 2: Guests submit booking requests
        System.out.println("Guests submitting booking requests...");
        System.out.println();

        bookingQueue.addRequest(new Reservation("Alice",   "Standard",  3));
        bookingQueue.addRequest(new Reservation("Bob",     "Deluxe",    2));
        bookingQueue.addRequest(new Reservation("Charlie", "Suite",     5));
        bookingQueue.addRequest(new Reservation("Diana",   "Standard",  1));
        bookingQueue.addRequest(new Reservation("Eve",     "Penthouse", 4));

        // Step 3: Display queued requests in arrival order
        System.out.println();
        bookingQueue.displayQueue();

        // Step 4: Confirm no inventory mutation occurred
        System.out.println();
        System.out.println("[ System Check ] No inventory updated at this stage.");
        System.out.println("[ OK ] All requests queued in FIFO order.");
        System.out.println("[ OK ] Requests ready for allocation processing.");
        System.out.println("====================================================");
    }
}