package parking;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class Main {
    public static void main(String[] args) {


        int capacity = 5;
        int maxWait = 3500;
        int carCount = 20;
        String logFile = "parking.log";

        Properties config = new Properties();
        try (FileInputStream fis = new FileInputStream("config/parking.properties")) {
            config.load(fis);
            capacity = Integer.parseInt(config.getProperty("parking.capacity", String.valueOf(capacity)));
            maxWait = Integer.parseInt(config.getProperty("max.wait.ms", String.valueOf(maxWait)));
            carCount = Integer.parseInt(config.getProperty("cars.count", String.valueOf(carCount)));

            logFile = config.getProperty("log.file", logFile);
        } catch (IOException e) {
            System.out.println("Cannot load config file, using defaults.");
        }

        ParkingLot lot = new ParkingLot(capacity, maxWait);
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
