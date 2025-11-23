package tests;

import parking.ParkingLot;
import parking.ParkingLotGUI;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ParkingLotTest {

    private ParkingLot lot;
    private ParkingLotGUI gui;

    @BeforeEach
    void setUp() {
        lot = new ParkingLot(2, 500);
        gui = new ParkingLotGUI(lot);
        gui.setVisible(false);
    }

    @Test
    void testCarArrives() {
        lot.arrive("Car1", gui);
        String report = lot.report();
        assertTrue(report.contains("Celkem aut přijelo: 1"));
    }

    @Test
    void testCarParks() throws InterruptedException {
        lot.arrive("Car1", gui);
        boolean parked = lot.tryPark("Car1", gui);
        assertTrue(parked);
        String report = lot.report();
        assertTrue(report.contains("Celkem aut zaparkovalo: 1"));
    }

    @Test
    void testCarLeaves() throws InterruptedException {
        lot.arrive("Car1", gui);
        lot.tryPark("Car1", gui);
        lot.leave("Car1", gui);
        String report = lot.report();
        assertTrue(report.contains("Celkem aut zaparkovalo: 1"));
        assertTrue(report.contains("Historie dob parkování"));
    }

    @Test
    void testCarRejectedWhenFull() throws InterruptedException {
        lot.arrive("Car1", gui);
        lot.arrive("Car2", gui);
        lot.arrive("Car3", gui);

        lot.tryPark("Car1", gui);
        lot.tryPark("Car2", gui);
        boolean parked = lot.tryPark("Car3", gui);

        assertFalse(parked);
        String report = lot.report();
        assertTrue(report.contains("Celkem aut odmítnuto: 1"));
    }

    @Test
    void testMultipleCars() throws InterruptedException {
        lot.arrive("Car1", gui);
        lot.arrive("Car2", gui);

        lot.tryPark("Car1", gui);
        lot.tryPark("Car2", gui);

        lot.leave("Car1", gui);
        lot.leave("Car2", gui);

        String report = lot.report();
        assertTrue(report.contains("Celkem aut zaparkovalo: 2"));
    }
}
