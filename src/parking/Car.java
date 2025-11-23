package parking;

/**
 * Represents a car in the parking lot simulation.
 * <p>
 * Each car is a separate thread that attempts to enter the parking lot,
 * wait if necessary, park for a random duration, and then leave.
 */
public class Car extends Thread {

    private final String id;
    private final ParkingLot lot;
    private final ParkingLotGUI gui;

    /**
     * Creates a new car.
     *
     * @param id  unique identifier of the car
     * @param lot reference to the {@link ParkingLot} instance
     * @param gui reference to the {@link ParkingLotGUI} instance
     */
    public Car(String id, ParkingLot lot, ParkingLotGUI gui) {
        this.id = id;
        this.lot = lot;
        this.gui = gui;
    }

    /**
     * Main execution method of the car thread.
     * <p>
     * The car arrives at the parking lot, tries to park, waits for a
     * random amount of time if parked, and then leaves the lot.
     */
    @Override
    public void run() {
        lot.arrive(id, gui);

        try {
            boolean parked = lot.tryPark(id, gui);

            if (parked) {
                // Park for a random duration between 2 and 6 seconds
                Thread.sleep((long) (2000 + Math.random() * 4000));
                lot.leave(id, gui);
            }

        } catch (InterruptedException e) {
            System.err.println(id + " was interrupted.");
        }
    }
}
