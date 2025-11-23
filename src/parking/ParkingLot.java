package parking;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.logging.*;

/**
 * Simulates a parking lot with limited capacity and waiting time.
 * <p>
 * Manages car arrivals, parking, departures, and logging events to a file.
 * Thread-safe operations are ensured for concurrent access.
 */
public class ParkingLot {

    private final Semaphore spots;
    private final Set<String> parkedCars = new HashSet<>();
    private final Queue<String> waitingQueue = new LinkedList<>();
    private final Set<String> leftCars = new HashSet<>();
    private final int maxWait;
    private int totalArrived = 0;
    private int totalParked = 0;
    private int totalRejected = 0;
    private final Map<String, Long> startTimes = new HashMap<>();
    private final List<Long> parkingDurations = new ArrayList<>();

    public static final Logger logger = Logger.getLogger(ParkingLot.class.getName());

    static {
        try {
            Logger rootLogger = Logger.getLogger("");
            for (Handler h : rootLogger.getHandlers()) {
                if (h instanceof ConsoleHandler) rootLogger.removeHandler(h);
            }
            FileHandler fileHandler = new FileHandler("parking.log", true);
            fileHandler.setFormatter(new SimpleFormatter());
            logger.addHandler(fileHandler);
            logger.setLevel(Level.INFO);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Constructs a parking lot with given capacity and maximum wait time.
     */
    public ParkingLot(int capacity, int maxWait) {
        this.spots = new Semaphore(capacity, true);
        this.maxWait = maxWait;
    }

    /**
     * Registers a car arrival and updates the GUI.
     */
    public void arrive(String carId, ParkingLotGUI gui) {
        synchronized(this) {
            totalArrived++;
            waitingQueue.add(carId);
            logger.info(carId + " has arrived at the parking lot.");
            gui.updateLists(waitingQueue, parkedCars, leftCars);
        }
    }

    /**
     * Attempts to park a car, waiting up to maxWait milliseconds.
     * Updates statistics, GUI, and logs the event.
     */
    public boolean tryPark(String carId, ParkingLotGUI gui) throws InterruptedException {
        if (!spots.tryAcquire(maxWait, TimeUnit.MILLISECONDS)) {
            synchronized(this) {
                waitingQueue.remove(carId);
                totalRejected++;
                leftCars.add(carId);
                logger.info(carId + " was rejected (waited too long).");
                gui.updateLists(waitingQueue, parkedCars, leftCars);
            }
            return false;
        }

        synchronized(this) {
            waitingQueue.remove(carId);
            parkedCars.add(carId);
            totalParked++;
            startTimes.put(carId, System.currentTimeMillis());
            logger.info(carId + " has parked.");
            gui.updateLists(waitingQueue, parkedCars, leftCars);
            return true;
        }
    }

    /**
     * Handles a car leaving the parking lot.
     * Updates statistics, releases the parking spot, updates GUI, and logs the event.
     */
    public void leave(String carId, ParkingLotGUI gui) {
        synchronized(this) {
            if (parkedCars.remove(carId)) {
                long start = startTimes.get(carId);
                parkingDurations.add(System.currentTimeMillis() - start);
                startTimes.remove(carId);
                spots.release();
                leftCars.add(carId);
                logger.info(carId + " has left the parking lot.");
                gui.updateLists(waitingQueue, parkedCars, leftCars);
            }

            if (parkedCars.isEmpty() && waitingQueue.isEmpty()) {
                logger.info(report());
            }
        }
    }

    /**
     * Returns a textual report of parking lot statistics.
     */
    public String report() {
        StringBuilder sb = new StringBuilder();
        sb.append("=============================\n");
        sb.append("       PARKING LOT STATS      \n");
        sb.append("=============================\n");
        sb.append("Total cars arrived: ").append(totalArrived).append("\n");
        sb.append("Total cars parked: ").append(totalParked).append("\n");
        sb.append("Total cars rejected: ").append(totalRejected).append("\n");

        if (!parkingDurations.isEmpty()) {
            long sum = 0;
            for (long d : parkingDurations) sum += d;
            sb.append("Average parking duration: ").append(sum / parkingDurations.size()).append(" ms\n");
        } else sb.append("No car has parked.\n");

        sb.append("Parking duration history (ms): ").append(parkingDurations).append("\n");
        sb.append("=============================\n");
        return sb.toString();
    }
}
