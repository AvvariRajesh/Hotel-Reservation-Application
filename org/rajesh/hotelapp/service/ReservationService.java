package org.rajesh.hotelapp.service;

import org.rajesh.hotelapp.model.*;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class ReservationService {
    private final List<Reservation> reservations = new CopyOnWriteArrayList<>();
    private final RoomService roomService;
    private static final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public ReservationService(RoomService roomService) {
        this.roomService = roomService;
    }

    // thread-safe availability check & booking
    public synchronized List<Room> findAvailableRooms(LocalDate checkIn, LocalDate checkOut, RoomType type) {
        List<Room> candidates = roomService.findByType(type);
        List<Room> available = new ArrayList<>();
        outer: for (Room r: candidates) {
            for (Reservation other: reservations) {
                if (other.getRoom().getCode().equals(r.getCode())) {
                    if (overlaps(checkIn, checkOut, other.getCheckIn(), other.getCheckOut())) {
                        continue outer;
                    }
                }
            }
            available.add(r);
        }
        return available;
    }

    public synchronized Reservation book(Guest guest, Room room, LocalDate checkIn, LocalDate checkOut) {
        // double-check availability
        List<Room> avail = findAvailableRooms(checkIn, checkOut, room.getType());
        boolean ok = avail.stream().anyMatch(r->r.getCode().equals(room.getCode()));
        if (!ok) throw new IllegalStateException("Room no longer available");
        Reservation res = new Reservation(guest, room, checkIn, checkOut);
        reservations.add(res);
        return res;
    }

    public List<Reservation> getForGuest(Guest guest) {
        List<Reservation> out = new ArrayList<>();
        for (Reservation r: reservations) if (r.getGuest().getEmail().equals(guest.getEmail())) out.add(r);
        return out;
    }

    public List<Reservation> getAll() { return Collections.unmodifiableList(reservations); }

    public synchronized void cancel(Reservation r) { reservations.remove(r); }

    private boolean overlaps(LocalDate aStart, LocalDate aEnd, LocalDate bStart, LocalDate bEnd) {
        return aStart.isBefore(bEnd) && bStart.isBefore(aEnd);
    }

    // Export CSV (simple file placed in project root)
    public String exportToCsv() {
        String path = "reservations_export.csv";
        try (FileWriter fw = new FileWriter(path)) {
            fw.write("id,email,room,checkIn,checkOut,total\n");
            for (Reservation r: reservations) fw.write(r.toCsv()+"\n");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return path;
    }
}
