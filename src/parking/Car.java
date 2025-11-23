package parking;

public class Car extends Thread {
    private final String id;
    private final ParkingLot lot;
    private final ParkingLotGUI gui;

    public Car(String id, ParkingLot lot, ParkingLotGUI gui) {
        this.id = id;
        this.lot = lot;
        this.gui = gui;
    }

    @Override
    public void run() {
        lot.arrive(id, gui);

        try {
            boolean parked = lot.tryPark(id, gui);

            if (parked) {
                Thread.sleep((long) (2000 + Math.random() * 4000));
                lot.leave(id, gui);
            }

        } catch (InterruptedException e) {
            System.err.println(id + " bylo přerušeno.");
        }
    }
}
