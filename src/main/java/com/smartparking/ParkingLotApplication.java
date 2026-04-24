package com.smartparking;

import com.smartparking.exception.ParkingFullException;
import com.smartparking.exception.VehicleNotFoundException;
import com.smartparking.factory.FeeStrategyFactory;
import com.smartparking.model.ParkingTicket;
import com.smartparking.model.Vehicle;
import com.smartparking.model.enums.VehicleType;
import com.smartparking.service.FeeService;
import com.smartparking.service.ParkingLotService;
import com.smartparking.service.TicketService;
import com.smartparking.strategy.allocation.NearestAvailableStrategy;
import com.smartparking.strategy.allocation.SpotAllocationStrategy;

/**
 * ════════════════════════════════════════════════════════════════
 *   🅿️  SMART PARKING LOT SYSTEM — Main Application
 * ════════════════════════════════════════════════════════════════
 * 
 * Demonstrates the complete parking lot lifecycle:
 *   1. Initialize a multi-floor parking lot
 *   2. Check-in vehicles of different types
 *   3. View real-time availability
 *   4. Check-out vehicles with fee calculation
 *   5. Handle edge cases (duplicate, not found, full)
 * 
 * Design Patterns Used:
 *   - Strategy Pattern : FeeCalculationStrategy, SpotAllocationStrategy
 *   - Factory Pattern  : FeeStrategyFactory
 *   - Façade Pattern   : ParkingLotService as the single entry point
 * 
 * SOLID Principles Applied:
 *   - SRP : Each class has a single responsibility
 *   - OCP : New vehicle types / fee strategies without modifying existing code
 *   - LSP : All strategy implementations are interchangeable
 *   - ISP : Separate interfaces for fee and allocation strategies
 *   - DIP : Services depend on interfaces, not concrete classes
 * 
 * @author Smart Parking Team
 */
public class ParkingLotApplication {

    public static void main(String[] args) {

        System.out.println("════════════════════════════════════════════════════════════════");
        System.out.println("   🅿️  SMART PARKING LOT SYSTEM");
        System.out.println("════════════════════════════════════════════════════════════════");

        // ─── Step 1: Wire Dependencies (Manual DI) ─────────────

        // Strategy: Nearest available spot on lowest floor
        SpotAllocationStrategy allocationStrategy = new NearestAvailableStrategy();

        // Factory: Creates fee strategies based on vehicle type
        FeeStrategyFactory feeStrategyFactory = new FeeStrategyFactory();

        // Services
        TicketService ticketService = new TicketService();
        FeeService feeService = new FeeService(feeStrategyFactory);

        // Core service (Façade)
        ParkingLotService parkingLot = new ParkingLotService(
                "SMART PARKING",
                allocationStrategy,
                ticketService,
                feeService
        );

        // ─── Step 2: Initialize Parking Lot (3 Floors) ────────

        System.out.println("\n📋 Initializing Parking Lot...");
        // Floor 1: 5 Small (Motorcycle), 10 Medium (Car), 2 Large (Bus)
        parkingLot.initializeFloor(1, 5, 10, 2);
        // Floor 2: 5 Small, 10 Medium, 2 Large
        parkingLot.initializeFloor(2, 5, 10, 2);
        // Floor 3: 3 Small, 8 Medium, 3 Large
        parkingLot.initializeFloor(3, 3, 8, 3);

        System.out.println("\n  Total Spots: " + parkingLot.getTotalSpots());

        // ─── Step 3: Display Initial Availability ──────────────

        parkingLot.displayAvailability();

        // ─── Step 4: Check-In Vehicles ─────────────────────────

        System.out.println("\n════════════════════════════════════════════════════════════════");
        System.out.println("   🚗 VEHICLE CHECK-IN");
        System.out.println("════════════════════════════════════════════════════════════════");

        Vehicle car1 = new Vehicle("MH-12-AB-1234", VehicleType.CAR, "Ambuj");
        Vehicle car2 = new Vehicle("DL-01-CD-5678", VehicleType.CAR, "Rahul");
        Vehicle bike1 = new Vehicle("KA-09-EF-9012", VehicleType.MOTORCYCLE, "Priya");
        Vehicle bus1 = new Vehicle("TN-07-GH-3456", VehicleType.BUS, "City Transport");
        Vehicle car3 = new Vehicle("UP-32-IJ-7890", VehicleType.CAR, "Sneha");

        ParkingTicket ticket1 = parkingLot.checkIn(car1);
        ParkingTicket ticket2 = parkingLot.checkIn(car2);
        ParkingTicket ticket3 = parkingLot.checkIn(bike1);
        ParkingTicket ticket4 = parkingLot.checkIn(bus1);
        ParkingTicket ticket5 = parkingLot.checkIn(car3);

        // ─── Step 5: Display Updated Availability ──────────────

        parkingLot.displayAvailability();

        // ─── Step 6: Display Active Tickets ────────────────────

        parkingLot.displayActiveTickets();

        // ─── Step 7: Check-Out Vehicles ────────────────────────

        System.out.println("\n════════════════════════════════════════════════════════════════");
        System.out.println("   🚪 VEHICLE CHECK-OUT");
        System.out.println("════════════════════════════════════════════════════════════════");

        // Simulate time passing (in a real system, this would be actual elapsed time)
        // For demo, the minimum 1-hour charge applies

        parkingLot.checkOut("MH-12-AB-1234");  // Car - Ambuj
        parkingLot.checkOut("KA-09-EF-9012");  // Motorcycle - Priya
        parkingLot.checkOut("TN-07-GH-3456");  // Bus - City Transport

        // ─── Step 8: Display Final Availability ────────────────

        System.out.println("\n════════════════════════════════════════════════════════════════");
        System.out.println("   📊 FINAL STATUS");
        System.out.println("════════════════════════════════════════════════════════════════");

        parkingLot.displayAvailability();
        parkingLot.displayActiveTickets();

        // ─── Step 9: Edge Case Handling ────────────────────────

        System.out.println("\n════════════════════════════════════════════════════════════════");
        System.out.println("   ⚠️  EDGE CASE HANDLING");
        System.out.println("════════════════════════════════════════════════════════════════");

        // Case 1: Try to park an already parked vehicle
        try {
            System.out.println("\n  🔄 Attempting to park already-parked vehicle DL-01-CD-5678...");
            parkingLot.checkIn(car2);
        } catch (IllegalStateException e) {
            System.out.println("  ❌ Error: " + e.getMessage());
        }

        // Case 2: Try to check-out a vehicle that isn't parked
        try {
            System.out.println("\n  🔄 Attempting to check-out non-parked vehicle XX-00-ZZ-0000...");
            parkingLot.checkOut("XX-00-ZZ-0000");
        } catch (VehicleNotFoundException e) {
            System.out.println("  ❌ Error: " + e.getMessage());
        }

        // Case 3: Try to create vehicle with invalid data
        try {
            System.out.println("\n  🔄 Attempting to create vehicle with empty license plate...");
            new Vehicle("", VehicleType.CAR, "Test");
        } catch (IllegalArgumentException e) {
            System.out.println("  ❌ Error: " + e.getMessage());
        }

        System.out.println("\n════════════════════════════════════════════════════════════════");
        System.out.println("   ✅ SMART PARKING LOT SYSTEM — DEMO COMPLETE");
        System.out.println("════════════════════════════════════════════════════════════════\n");
    }
}
