package tests;

import parking.ParkingLot;
import parking.ParkingLotGUI;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link ParkingLot} class.
 * <p>
 * Tests the core functionality of the parking lot simulation:
 * car arrivals, parking, leaving, and rejection when full.
 * All tests use a non-visible GUI to avoid opening a window during testing.
 */
class ParkingLotTest {

    private ParkingLot lot;
    private ParkingLotGUI gui;

    /**
     * Sets up a new parking lot and GUI before each test.
     */
    @BeforeEach
    void setUp() {
        lot = new ParkingLot(2, 500);
        gui = new ParkingLotGUI(lot);
        gui.setVisible(false);
    }

    /**
     * Tests that a car arriving is correctly recorded in the parking lot statistics.
     */
    @Test
    void testCarArrives() {
        lot.arrive("Auto1", gui);
        String report = lot.report();
        assertTrue(report.contains("Total cars arrived: 1"));
    }

    /**
     * Tests that a car can park successfully when a spot is available.
     *
     * @throws InterruptedException if the thread is interrupted while waiting
     */
    @Test
    void testCarParks() throws InterruptedException {
        lot.arrive("Auto1", gui);
        boolean parked = lot.tryPark("Auto1", gui);
        assertTrue(parked);
        String report = lot.report();
        assertTrue(report.contains("Total cars parked: 1"));
    }

    /**
     * Tests that a car leaving updates the parking statistics correctly.
     *
     * @throws InterruptedException if the thread is interrupted while waiting
     */
    @Test
    void testCarLeaves() throws InterruptedException {
        lot.arrive("Auto1", gui);
        lot.tryPark("Auto1", gui);
        lot.leave("Auto1", gui);
        String report = lot.report();
        assertTrue(report.contains("Total cars arrived: 1"));
        assertTrue(report.contains("Average parking duration"));
    }

    /**
     * Tests that a car is rejected if the parking lot is full.
     *
     * @throws InterruptedException if the thread is interrupted while waiting
     */
    @Test
    void testCarRejectedWhenFull() throws InterruptedException {
        lot.arrive("Auto1", gui);
        lot.arrive("Auto2", gui);
        lot.arrive("Auto3", gui);

        lot.tryPark("Auto1", gui);
        lot.tryPark("Auto2", gui);
        boolean parked = lot.tryPark("Auto3", gui);

        assertFalse(parked);
        String report = lot.report();
        assertTrue(report.contains("Total cars rejected: 1"));
    }

    /**
     * Tests that multiple cars can park and leave correctly,
     * and that statistics reflect all actions.
     *
     * @throws InterruptedException if the thread is interrupted while waiting
     */
    @Test
    void testMultipleCars() throws InterruptedException {
        lot.arrive("Auto1", gui);
        lot.arrive("Auto2", gui);

        lot.tryPark("Auto1", gui);
        lot.tryPark("Auto2", gui);

        lot.leave("Auto1", gui);
        lot.leave("Auto2", gui);

        String report = lot.report();
        assertTrue(report.contains("Total cars parked: 2"));
    }
}
