import java.io.IOException;
import java.util.*;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.logging.*;

public class ParkingLot {
    private final Semaphore spots;
    private final Set<String> parkedCars = new HashSet<>();
    private final Queue<String> waitingQueue = new LinkedList<>();
    private final Set<String> leftCars = new HashSet<>();

    private final int maxWait;
    private final int parkMin, parkMax;
    private final String logFile;

    private int totalArrived = 0;
    private int totalParked = 0;
    private int totalRejected = 0;

    private final Map<String, Long> startTimes = new HashMap<>();
    private final List<Long> parkingDurations = new ArrayList<>();

    public static final Logger logger = Logger.getLogger(ParkingLot.class.getName());

    static {
        try {

            Logger rootLogger = Logger.getLogger("");
            Handler[] handlers = rootLogger.getHandlers();
            for (Handler h : handlers) {
                if (h instanceof ConsoleHandler) {
                    rootLogger.removeHandler(h);
                }
            }


            FileHandler fileHandler = new FileHandler("parking.log", true);
            fileHandler.setFormatter(new SimpleFormatter());
            logger.addHandler(fileHandler);
            logger.setLevel(Level.INFO);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public ParkingLot(int capacity, int maxWait, int parkMin, int parkMax, String logFile) {
        this.spots = new Semaphore(capacity, true);
        this.maxWait = maxWait;
        this.parkMin = parkMin;
        this.parkMax = parkMax;
        this.logFile = logFile;
    }

    public void arrive(String carId, ParkingLotGUI gui) {
        synchronized(this) {
            totalArrived++;
            waitingQueue.add(carId);
            logger.info(carId + " přijelo do parkoviště.");
            gui.updateLists(waitingQueue, parkedCars, leftCars);
        }
    }

    public boolean tryPark(String carId, ParkingLotGUI gui) throws InterruptedException {
        if (!spots.tryAcquire(maxWait, TimeUnit.MILLISECONDS)) {
            synchronized(this) {
                waitingQueue.remove(carId);
                totalRejected++;
                leftCars.add(carId);
                logger.info(carId + " bylo odmítnuto (čekalo příliš dlouho).");
                gui.updateLists(waitingQueue, parkedCars, leftCars);
            }
            return false;
        }

        synchronized(this) {
            waitingQueue.remove(carId);
            parkedCars.add(carId);
            totalParked++;
            startTimes.put(carId, System.currentTimeMillis());
            logger.info(carId + " zaparkovalo.");
            gui.updateLists(waitingQueue, parkedCars, leftCars);
            return true;
        }
    }

    public void leave(String carId, ParkingLotGUI gui) {
        synchronized(this) {
            if (parkedCars.remove(carId)) {
                long start = startTimes.get(carId);
                parkingDurations.add(System.currentTimeMillis() - start);
                startTimes.remove(carId);
                spots.release();
                leftCars.add(carId);
                logger.info(carId + " odjelo.");
                gui.updateLists(waitingQueue, parkedCars, leftCars);
            }

            if (parkedCars.isEmpty() && waitingQueue.isEmpty()) {
                logger.info(report());
            }
        }
    }

    public String report() {
        StringBuilder sb = new StringBuilder();
        sb.append("=============================\n");
        sb.append("    STATISTIKY PARKOVISTE    \n");
        sb.append("=============================\n");
        sb.append("Celkem aut přijelo: ").append(totalArrived).append("\n");
        sb.append("Celkem aut zaparkovalo: ").append(totalParked).append("\n");
        sb.append("Celkem aut odmítnuto: ").append(totalRejected).append("\n");

        if (!parkingDurations.isEmpty()) {
            long sum = 0;
            for (long d : parkingDurations) sum += d;
            sb.append("Průměrná doba parkování: ").append(sum / parkingDurations.size()).append(" ms\n");
        } else sb.append("Žádné auto neparkovalo.\n");

        sb.append("Historie dob parkování (ms): ").append(parkingDurations).append("\n");
        sb.append("=============================\n");
        return sb.toString();
    }

}
