package parking;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Main class of the Parking Lot project.
 * <p>
 * Starts the simulation of a parking lot with limited capacity,
 * creates a GUI to visualize the parking lot state, and generates cars
 * as separate threads.
 * <p>
 * Parking lot parameters (capacity, maximum wait time, number of cars)
 * can be loaded from the <code>config/parking.properties</code> file.
 * Defaults are used if the file is missing or cannot be read.
 */
public class Main {

    /**
     * Main method of the program.
     * <p>
     * Loads the parking lot configuration from a file, initializes the
     * {@link ParkingLot} instance and {@link ParkingLotGUI}, and starts
     * the car simulation.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {

        // Default configuration values
        int capacity = 5;    // number of parking spots
        int maxWait = 3500;  // maximum wait time in queue (ms)
        int carCount = 20;   // number of cars to simulate

        // Load configuration from file
        Properties config = new Properties();
        try (FileInputStream fis = new FileInputStream("config/parking.properties")) {
            config.load(fis);
            capacity = Integer.parseInt(config.getProperty("parking.capacity", String.valueOf(capacity)));
            maxWait = Integer.parseInt(config.getProperty("max.wait.ms", String.valueOf(maxWait)));
            carCount = Integer.parseInt(config.getProperty("cars.count", String.valueOf(carCount)));
        } catch (IOException e) {
            System.out.println("Cannot load config file, using defaults.");
        }

        // Initialize parking lot and GUI
        ParkingLot lot = new ParkingLot(capacity, maxWait);
        ParkingLotGUI gui = new ParkingLotGUI(lot);
        gui.setVisible(true);

        // Create and start cars as threads
        for (int i = 1; i <= carCount; i++) {
            final int carNumber = i;
            new Thread(() -> {
                Car car = new Car("Auto-" + carNumber, lot, gui);
                car.start();
            }).start();

            // Short delay between car arrivals
            try {
                Thread.sleep(300);
            } catch (InterruptedException ignored) {}
        }
    }
}
