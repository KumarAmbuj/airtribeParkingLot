package com.smartparking.service;

import com.smartparking.exception.InvalidTicketException;
import com.smartparking.model.ParkingSpot;
import com.smartparking.model.ParkingTicket;
import com.smartparking.model.Vehicle;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Service responsible for creating, retrieving, and managing parking tickets.
 * 
 * Single Responsibility: This class ONLY handles ticket lifecycle —
 * it doesn't know about fee calculation or spot allocation.
 * 
 * Thread-safe: Uses ConcurrentHashMap and AtomicLong for concurrent access.
 */
public class TicketService {

    private final Map<String, ParkingTicket> activeTickets;
    private final Map<String, ParkingTicket> ticketHistory;
    private final Map<String, String> vehicleToTicketMap; // licensePlate → ticketId
    private final AtomicLong ticketCounter;

    public TicketService() {
        this.activeTickets = new ConcurrentHashMap<>();
        this.ticketHistory = new ConcurrentHashMap<>();
        this.vehicleToTicketMap = new ConcurrentHashMap<>();
        this.ticketCounter = new AtomicLong(0);
    }

    /**
     * Generates a new ticket for a vehicle entering the lot.
     */
    public ParkingTicket issueTicket(Vehicle vehicle, ParkingSpot spot) {
        String ticketId = generateTicketId();
        ParkingTicket ticket = new ParkingTicket(ticketId, vehicle, spot);
        activeTickets.put(ticketId, ticket);
        vehicleToTicketMap.put(vehicle.getLicensePlate(), ticketId);
        return ticket;
    }

    /**
     * Retrieves an active ticket by its ID.
     */
    public ParkingTicket getActiveTicket(String ticketId) {
        ParkingTicket ticket = activeTickets.get(ticketId);
        if (ticket == null) {
            throw new InvalidTicketException("No active ticket found with ID: " + ticketId);
        }
        return ticket;
    }

    /**
     * Retrieves the active ticket for a given vehicle license plate.
     */
    public Optional<ParkingTicket> getTicketByLicensePlate(String licensePlate) {
        String ticketId = vehicleToTicketMap.get(licensePlate.toUpperCase().trim());
        if (ticketId == null) return Optional.empty();
        return Optional.ofNullable(activeTickets.get(ticketId));
    }

    /**
     * Closes a ticket and moves it to history.
     */
    public void closeTicket(String ticketId) {
        ParkingTicket ticket = activeTickets.remove(ticketId);
        if (ticket == null) {
            throw new InvalidTicketException("Cannot close ticket. No active ticket found with ID: " + ticketId);
        }
        vehicleToTicketMap.remove(ticket.getVehicle().getLicensePlate());
        ticketHistory.put(ticketId, ticket);
    }

    /**
     * Returns all currently active tickets.
     */
    public Collection<ParkingTicket> getAllActiveTickets() {
        return activeTickets.values();
    }

    /**
     * Returns full ticket history (closed tickets).
     */
    public Collection<ParkingTicket> getTicketHistory() {
        return ticketHistory.values();
    }

    /**
     * Checks if a vehicle is currently parked (has an active ticket).
     */
    public boolean isVehicleParked(String licensePlate) {
        return vehicleToTicketMap.containsKey(licensePlate.toUpperCase().trim());
    }

    /**
     * Generates a unique ticket ID.
     * Format: TKT-0001, TKT-0002, etc.
     */
    private String generateTicketId() {
        return String.format("TKT-%04d", ticketCounter.incrementAndGet());
    }
}
