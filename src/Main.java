import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class Main {
    public static void main(String[] args) {


        int capacity = 5;
        int maxWait = 3500;
        int carCount = 20;
        int parkMin = 2000;
        int parkMax = 6000;
        String logFile = "parking.log";

        Properties config = new Properties();
        try (FileInputStream fis = new FileInputStream("config/parking.properties")) {
            config.load(fis);
            capacity = Integer.parseInt(config.getProperty("parking.capacity", String.valueOf(capacity)));
            maxWait = Integer.parseInt(config.getProperty("max.wait.ms", String.valueOf(maxWait)));
            carCount = Integer.parseInt(config.getProperty("cars.count", String.valueOf(carCount)));
            parkMin = Integer.parseInt(config.getProperty("park.min.ms", String.valueOf(parkMin)));
            parkMax = Integer.parseInt(config.getProperty("park.max.ms", String.valueOf(parkMax)));
            logFile = config.getProperty("log.file", logFile);
        } catch (IOException e) {
            System.out.println("Cannot load config file, using defaults.");
        }

        ParkingLot lot = new ParkingLot(capacity, maxWait, parkMin, parkMax, logFile);
        ParkingLotGUI gui = new ParkingLotGUI(lot);
        gui.setVisible(true);

        for (int i = 1; i <= carCount; i++) {
            final int carNumber = i;
            new Thread(() -> {
                Car car = new Car("Auto-" + carNumber, lot, gui);
                car.start();
            }).start();

            try {
                Thread.sleep(300);
            } catch (InterruptedException ignored) {}
        }
    }
}
