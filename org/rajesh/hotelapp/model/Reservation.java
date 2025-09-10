package org.rajesh.hotelapp.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class Reservation {
    private final String id;
    private final Guest guest;
    private final Room room;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private static final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public Reservation(Guest guest, Room room, LocalDate checkIn, LocalDate checkOut) {
        this.id = UUID.randomUUID().toString();
        this.guest = guest;
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
    }

    public String getId(){return id;}
    public Guest getGuest(){return guest;}
    public Room getRoom(){return room;}
    public LocalDate getCheckIn(){return checkIn;}
    public LocalDate getCheckOut(){return checkOut;}

    public long nights() { return checkOut.toEpochDay() - checkIn.toEpochDay(); }
    public double totalPrice() { return room.getPrice() * nights(); }

    public String toCsv() {
        return String.join(",", id, guest.getEmail(), room.getCode(), checkIn.format(fmt), checkOut.format(fmt), String.format("%.2f", totalPrice()));
    }

    public String toString() {
        return String.format("[%s] %s | %s | %s -> %s | nights:%d | $%.2f", id.substring(0,8), guest.getFullName(), room.getCode(), checkIn.format(fmt), checkOut.format(fmt), nights(), totalPrice());
    }
}
