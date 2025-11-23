public class Main {
    public static void main(String[] args) {
        ParkingLot lot = new ParkingLot(5);
        ParkingLotGUI gui = new ParkingLotGUI(lot);

        gui.setVisible(true);

        for (int i = 1; i <= 20; i++) {
            final int carNumber = i;
            new Thread(() -> {
                Car car = new Car("Auto-" + carNumber, lot, gui);
                car.start();
            }).start();

            try { Thread.sleep(300); } catch (InterruptedException ignored) {}
        }
    }
}


