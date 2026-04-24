package com.smartparking.model;

import java.time.LocalDateTime;
import java.time.Duration;
import java.time.format.DateTimeFormatter;

/**
 * Represents a parking ticket issued when a vehicle enters the parking lot.
 * Tracks entry time, exit time, assigned spot, and calculated fee.
 */
public class ParkingTicket {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final String ticketId;
    private final Vehicle vehicle;
    private final ParkingSpot assignedSpot;
    private final LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private double fee;
    private boolean isActive;

    public ParkingTicket(String ticketId, Vehicle vehicle, ParkingSpot assignedSpot) {
        if (ticketId == null || ticketId.isBlank()) {
            throw new IllegalArgumentException("Ticket ID cannot be null or empty.");
        }
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle cannot be null.");
        }
        if (assignedSpot == null) {
            throw new IllegalArgumentException("Assigned spot cannot be null.");
        }
        this.ticketId = ticketId;
        this.vehicle = vehicle;
        this.assignedSpot = assignedSpot;
        this.entryTime = LocalDateTime.now();
        this.exitTime = null;
        this.fee = 0.0;
        this.isActive = true;
    }

    // ─── Getters ────────────────────────────────────────────────

    public String getTicketId() {
        return ticketId;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public ParkingSpot getAssignedSpot() {
        return assignedSpot;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public double getFee() {
        return fee;
    }

    public boolean isActive() {
        return isActive;
    }

    // ─── State Management ───────────────────────────────────────

    /**
     * Marks the ticket as closed and records the exit time.
     */
    public void markExit() {
        if (!this.isActive) {
            throw new IllegalStateException("Ticket " + ticketId + " is already closed.");
        }
        this.exitTime = LocalDateTime.now();
        this.isActive = false;
    }

    /**
     * Sets the calculated parking fee.
     */
    public void setFee(double fee) {
        if (fee < 0) {
            throw new IllegalArgumentException("Fee cannot be negative.");
        }
        this.fee = fee;
    }

    /**
     * Calculates the total parking duration in hours (rounded up).
     * Returns at least 1 hour for any stay.
     */
    public long getParkingDurationInHours() {
        LocalDateTime end = (exitTime != null) ? exitTime : LocalDateTime.now();
        long minutes = Duration.between(entryTime, end).toMinutes();
        return Math.max(1, (long) Math.ceil(minutes / 60.0));
    }

    // ─── Display ────────────────────────────────────────────────

    /**
     * Returns a formatted receipt string for printing.
     */
    public String generateReceipt() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n╔══════════════════════════════════════════╗\n");
        sb.append("║          🅿️  PARKING RECEIPT              ║\n");
        sb.append("╠══════════════════════════════════════════╣\n");
        sb.append(String.format("║  Ticket ID    : %-24s ║%n", ticketId));
        sb.append(String.format("║  Vehicle      : %-24s ║%n", vehicle.getLicensePlate()));
        sb.append(String.format("║  Vehicle Type : %-24s ║%n", vehicle.getVehicleType().getDisplayName()));
        sb.append(String.format("║  Owner        : %-24s ║%n", vehicle.getOwnerName()));
        sb.append(String.format("║  Spot         : %-24s ║%n", assignedSpot.getSpotId()));
        sb.append(String.format("║  Floor        : %-24d ║%n", assignedSpot.getFloorNumber()));
        sb.append(String.format("║  Entry Time   : %-24s ║%n", entryTime.format(FORMATTER)));
        if (exitTime != null) {
            sb.append(String.format("║  Exit Time    : %-24s ║%n", exitTime.format(FORMATTER)));
            sb.append(String.format("║  Duration     : %-24s ║%n", getParkingDurationInHours() + " hour(s)"));
            sb.append(String.format("║  Fee          : ₹%-23.2f ║%n", fee));
        } else {
            sb.append("║  Status       : ACTIVE (Still Parked)    ║\n");
        }
        sb.append("╚══════════════════════════════════════════╝\n");
        return sb.toString();
    }

    @Override
    public String toString() {
        return String.format("ParkingTicket[id=%s, vehicle=%s, spot=%s, active=%s]",
                ticketId, vehicle.getLicensePlate(), assignedSpot.getSpotId(), isActive);
    }
}
