package com.smartparking.service;

import com.smartparking.exception.ParkingFullException;
import com.smartparking.exception.VehicleNotFoundException;
import com.smartparking.model.ParkingSpot;
import com.smartparking.model.ParkingTicket;
import com.smartparking.model.Vehicle;
import com.smartparking.model.enums.SpotType;
import com.smartparking.strategy.allocation.SpotAllocationStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Core service that orchestrates the parking lot operations:
 * check-in, check-out, and real-time availability tracking.
 * 
 * This is the main façade that clients interact with.
 * 
 * Concurrency: Uses ReentrantLock to ensure that simultaneous
 * check-in / check-out operations don't cause race conditions
 * (e.g., two cars being assigned the same spot).
 * 
 * Dependency Inversion: Depends on SpotAllocationStrategy (interface)
 * and TicketService / FeeService (abstractions with single responsibilities).
 */
public class ParkingLotService {

    private final String parkingLotName;
    private final List<ParkingSpot> allSpots;
    private final SpotAllocationStrategy allocationStrategy;
    private final TicketService ticketService;
    private final FeeService feeService;
    private final ReentrantLock lock;

    public ParkingLotService(String parkingLotName,
                             SpotAllocationStrategy allocationStrategy,
                             TicketService ticketService,
                             FeeService feeService) {
        this.parkingLotName = parkingLotName;
        this.allSpots = new ArrayList<>();
        this.allocationStrategy = allocationStrategy;
        this.ticketService = ticketService;
        this.feeService = feeService;
        this.lock = new ReentrantLock();
    }

    // ─── Parking Lot Setup ──────────────────────────────────────

    /**
     * Adds a parking spot to the lot.
     * Should be called during initialization.
     */
    public void addParkingSpot(ParkingSpot spot) {
        allSpots.add(spot);
    }

    /**
     * Initializes a floor with the given number of spots per type.
     * Generates spot IDs in format: F{floor}-S{spotNumber}
     */
    public void initializeFloor(int floorNumber, int smallSpots, int mediumSpots, int largeSpots) {
        int spotCounter = 1;
        for (int i = 0; i < smallSpots; i++) {
            String spotId = String.format("F%d-S%03d", floorNumber, spotCounter++);
            allSpots.add(new ParkingSpot(spotId, floorNumber, SpotType.SMALL));
        }
        for (int i = 0; i < mediumSpots; i++) {
            String spotId = String.format("F%d-M%03d", floorNumber, spotCounter++);
            allSpots.add(new ParkingSpot(spotId, floorNumber, SpotType.MEDIUM));
        }
        for (int i = 0; i < largeSpots; i++) {
            String spotId = String.format("F%d-L%03d", floorNumber, spotCounter++);
            allSpots.add(new ParkingSpot(spotId, floorNumber, SpotType.LARGE));
        }
        System.out.println("  ✅ Floor " + floorNumber + " initialized: "
                + smallSpots + " Small, " + mediumSpots + " Medium, " + largeSpots + " Large spots");
    }

    // ─── Check-In ───────────────────────────────────────────────

    /**
     * Checks in a vehicle: allocates a spot and issues a ticket.
     * Thread-safe — uses ReentrantLock to prevent race conditions.
     *
     * @param vehicle the vehicle entering the lot
     * @return the issued ParkingTicket
     * @throws ParkingFullException if no compatible spot is available
     * @throws IllegalStateException if the vehicle is already parked
     */
    public ParkingTicket checkIn(Vehicle vehicle) {
        lock.lock();
        try {
            // Guard: vehicle already parked?
            if (ticketService.isVehicleParked(vehicle.getLicensePlate())) {
                throw new IllegalStateException(
                        "Vehicle " + vehicle.getLicensePlate() + " is already parked in the lot.");
            }

            // Find an available spot using the allocation strategy
            Optional<ParkingSpot> spotOpt = allocationStrategy.findAvailableSpot(allSpots, vehicle.getVehicleType());

            if (spotOpt.isEmpty()) {
                throw new ParkingFullException(
                        "No available " + vehicle.getVehicleType().getDisplayName()
                                + " spot in " + parkingLotName + ". Parking lot is full for this vehicle type.");
            }

            ParkingSpot spot = spotOpt.get();
            spot.parkVehicle(vehicle);

            ParkingTicket ticket = ticketService.issueTicket(vehicle, spot);

            System.out.println("\n  ✅ CHECK-IN SUCCESSFUL");
            System.out.println("  🚗 Vehicle    : " + vehicle.getLicensePlate() + " (" + vehicle.getVehicleType().getDisplayName() + ")");
            System.out.println("  📍 Spot       : " + spot.getSpotId() + " (Floor " + spot.getFloorNumber() + ")");
            System.out.println("  🎫 Ticket     : " + ticket.getTicketId());
            System.out.println("  📋 Strategy   : " + allocationStrategy.getStrategyName());

            return ticket;

        } finally {
            lock.unlock();
        }
    }

    // ─── Check-Out ──────────────────────────────────────────────

    /**
     * Checks out a vehicle by license plate: calculates fee, frees the spot.
     * Thread-safe — uses ReentrantLock.
     *
     * @param licensePlate the license plate of the exiting vehicle
     * @return the closed ParkingTicket with fee
     * @throws VehicleNotFoundException if the vehicle is not found
     */
    public ParkingTicket checkOut(String licensePlate) {
        lock.lock();
        try {
            Optional<ParkingTicket> ticketOpt = ticketService.getTicketByLicensePlate(licensePlate);

            if (ticketOpt.isEmpty()) {
                throw new VehicleNotFoundException(
                        "Vehicle with plate " + licensePlate + " is not currently parked.");
            }

            ParkingTicket ticket = ticketOpt.get();

            // Mark exit and calculate fee
            ticket.markExit();
            feeService.calculateAndSetFee(ticket);

            // Free the parking spot
            ticket.getAssignedSpot().removeVehicle();

            // Close the ticket
            ticketService.closeTicket(ticket.getTicketId());

            System.out.println("\n  ✅ CHECK-OUT SUCCESSFUL");
            System.out.println(ticket.generateReceipt());

            return ticket;

        } finally {
            lock.unlock();
        }
    }

    // ─── Real-Time Availability ─────────────────────────────────

    /**
     * Returns the count of available spots for each type.
     */
    public void displayAvailability() {
        long smallAvailable = allSpots.stream()
                .filter(s -> s.getSpotType() == SpotType.SMALL && s.isAvailable()).count();
        long mediumAvailable = allSpots.stream()
                .filter(s -> s.getSpotType() == SpotType.MEDIUM && s.isAvailable()).count();
        long largeAvailable = allSpots.stream()
                .filter(s -> s.getSpotType() == SpotType.LARGE && s.isAvailable()).count();

        long smallTotal = allSpots.stream().filter(s -> s.getSpotType() == SpotType.SMALL).count();
        long mediumTotal = allSpots.stream().filter(s -> s.getSpotType() == SpotType.MEDIUM).count();
        long largeTotal = allSpots.stream().filter(s -> s.getSpotType() == SpotType.LARGE).count();

        System.out.println("\n  ╔══════════════════════════════════════════════╗");
        System.out.println("  ║     🅿️  " + parkingLotName + " — AVAILABILITY       ║");
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.printf("  ║  🏍️  Motorcycle (Small)  : %3d / %-3d         ║%n", smallAvailable, smallTotal);
        System.out.printf("  ║  🚗 Car (Medium)         : %3d / %-3d         ║%n", mediumAvailable, mediumTotal);
        System.out.printf("  ║  🚌 Bus (Large)          : %3d / %-3d         ║%n", largeAvailable, largeTotal);
        System.out.printf("  ║  📊 Total                : %3d / %-3d         ║%n",
                smallAvailable + mediumAvailable + largeAvailable,
                smallTotal + mediumTotal + largeTotal);
        System.out.println("  ╚══════════════════════════════════════════════╝");
    }

    /**
     * Displays all currently active tickets.
     */
    public void displayActiveTickets() {
        var activeTickets = ticketService.getAllActiveTickets();
        if (activeTickets.isEmpty()) {
            System.out.println("\n  ℹ️  No vehicles currently parked.");
            return;
        }
        System.out.println("\n  ═══ CURRENTLY PARKED VEHICLES ═══");
        for (ParkingTicket ticket : activeTickets) {
            System.out.printf("  │ %-10s │ %-12s │ %-10s │ %-8s │ Floor %d │%n",
                    ticket.getTicketId(),
                    ticket.getVehicle().getLicensePlate(),
                    ticket.getVehicle().getVehicleType().getDisplayName(),
                    ticket.getAssignedSpot().getSpotId(),
                    ticket.getAssignedSpot().getFloorNumber());
        }
    }

    // ─── Getters ────────────────────────────────────────────────

    public String getParkingLotName() {
        return parkingLotName;
    }

    public int getTotalSpots() {
        return allSpots.size();
    }
}
