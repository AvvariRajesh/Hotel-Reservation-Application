package org.rajesh.hotelapp.ui;

import org.rajesh.hotelapp.model.*;
import org.rajesh.hotelapp.service.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class CLI {
    private final Scanner scanner = new Scanner(System.in);
    private final GuestService guestService = new GuestService();
    private final RoomService roomService = new RoomService();
    private final ReservationService reservationService = new ReservationService(roomService);

    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public void run() {
        seed();
        boolean running = true;
        while (running) {
            printMenu();
            String opt = scanner.nextLine().trim();
            switch (opt) {
                case "1" -> createGuest();
                case "2" -> searchRooms();
                case "3" -> bookRoom();
                case "4" -> viewMyReservations();
                case "5" -> cancelReservation();
                case "6" -> adminPanel();
                case "7" -> {
                    System.out.println("Exiting. Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n=== Rajesh Hotel App ===");
        System.out.println("1. Create Guest Account");
        System.out.println("2. Search Available Rooms");
        System.out.println("3. Book a Room");
        System.out.println("4. View My Reservations");
        System.out.println("5. Cancel Reservation");
        System.out.println("6. Admin Panel");
        System.out.println("7. Exit");
        System.out.print("Choose: ");
    }

    private void createGuest() {
        System.out.print("First name: "); String first = scanner.nextLine().trim();
        System.out.print("Last name: "); String last = scanner.nextLine().trim();
        System.out.print("Email: "); String email = scanner.nextLine().trim().toLowerCase();
        try {
            guestService.createGuest(first,last,email);
            System.out.println("Guest created.");
        } catch (IllegalArgumentException ex) {
            System.out.println("Error: "+ex.getMessage());
        }
    }

    private void searchRooms() {
        try {
            LocalDate in = readDate("Check-in (dd/MM/yyyy): ");
            LocalDate out = readDate("Check-out (dd/MM/yyyy): ");
            if (!out.isAfter(in)) { System.out.println("Check-out must be after check-in."); return; }
            System.out.print("Room type (ANY/SINGLE/DOUBLE): "); String typeS = scanner.nextLine().trim().toUpperCase();
            RoomType type = typeS.equals("ANY") ? null : RoomType.valueOf(typeS);
            List<Room> avail = reservationService.findAvailableRooms(in,out,type);
            if (avail.isEmpty()) {
                System.out.println("No rooms. Suggesting +7 days window.");
                avail = reservationService.findAvailableRooms(in.plusDays(7), out.plusDays(7), type);
                if (avail.isEmpty()) { System.out.println("No alternatives found."); return; }
                System.out.println("Alternative dates: "+in.plusDays(7).format(fmt)+" -> "+out.plusDays(7).format(fmt));
            }
            for (int i=0;i<avail.size();i++) {
                System.out.printf("%d) %s\n", i+1, avail.get(i));
            }
        } catch (Exception ex) { System.out.println("Error: "+ex.getMessage()); }
    }

    private void bookRoom() {
        try {
            System.out.print("Your email: "); String email = scanner.nextLine().trim().toLowerCase();
            Guest g = guestService.findByEmail(email);
            if (g==null) { System.out.println("No guest found. Create account first."); return; }
            LocalDate in = readDate("Check-in (dd/MM/yyyy): ");
            LocalDate out = readDate("Check-out (dd/MM/yyyy): ");
            if (!out.isAfter(in)) { System.out.println("Check-out must be after check-in."); return; }
            List<Room> avail = reservationService.findAvailableRooms(in,out,null);
            if (avail.isEmpty()) { System.out.println("No available rooms for those dates."); return; }
            for (int i=0;i<avail.size();i++) System.out.printf("%d) %s\n", i+1, avail.get(i));
            System.out.print("Choose index to book: ");
            int idx = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (idx<0 || idx>=avail.size()) { System.out.println("Invalid selection."); return; }
            Reservation res = reservationService.book(g, avail.get(idx), in, out);
            System.out.println("Booked: "+res);
        } catch (Exception ex) { System.out.println("Error: "+ex.getMessage()); }
    }

    private void viewMyReservations() {
        System.out.print("Email: "); String email = scanner.nextLine().trim().toLowerCase();
        Guest g = guestService.findByEmail(email);
        if (g==null) { System.out.println("No guest found."); return; }
        List<Reservation> res = reservationService.getForGuest(g);
        if (res.isEmpty()) { System.out.println("No reservations."); return; }
        res.forEach(System.out::println);
    }

    private void cancelReservation() {
        System.out.print("Email: "); String email = scanner.nextLine().trim().toLowerCase();
        Guest g = guestService.findByEmail(email);
        if (g==null) { System.out.println("No guest found."); return; }
        List<Reservation> res = reservationService.getForGuest(g);
        if (res.isEmpty()) { System.out.println("No reservations."); return; }
        for (int i=0;i<res.size();i++) System.out.printf("%d) %s\n", i+1, res.get(i));
        System.out.print("Choose index to cancel: ");
        int idx = Integer.parseInt(scanner.nextLine().trim()) - 1;
        if (idx<0 || idx>=res.size()) { System.out.println("Invalid."); return; }
        reservationService.cancel(res.get(idx));
        System.out.println("Cancelled.");
    }

    private void adminPanel() {
        System.out.print("Admin password: "); String pass = scanner.nextLine().trim();
        if (!"admin123".equals(pass)) { System.out.println("Unauthorized."); return; }
        System.out.println("1) List guests\n2) List rooms\n3) List reservations\n4) Add room\n5) Export reservations CSV");
        System.out.print("Choose: "); String opt = scanner.nextLine().trim();
        switch (opt) {
            case "1" -> guestService.getAll().forEach(System.out::println);
            case "2" -> roomService.getAll().forEach(System.out::println);
            case "3" -> reservationService.getAll().forEach(System.out::println);
            case "4" -> {
                System.out.print("RoomCode: "); String code = scanner.nextLine().trim();
                System.out.print("PricePerNight: "); double p = Double.parseDouble(scanner.nextLine().trim());
                System.out.print("Type SINGLE/DOUBLE: "); RoomType t = RoomType.valueOf(scanner.nextLine().trim().toUpperCase());
                roomService.add(new Room(code,p,t));
                System.out.println("Added.");
            }
            case "5" -> {
                String path = reservationService.exportToCsv();
                System.out.println("Exported to: "+path);
            }
            default -> System.out.println("Invalid.");
        }
    }

    private LocalDate readDate(String prompt) {
        System.out.print(prompt);
        String s = scanner.nextLine().trim();
        return LocalDate.parse(s, fmt);
    }

    private void seed() {
        roomService.add(new Room("A-101", 75.0, RoomType.SINGLE));
        roomService.add(new Room("A-102", 120.0, RoomType.DOUBLE));
        roomService.add(new Room("B-201", 0.0, RoomType.SINGLE));
        guestService.createGuest("Rajesh","Kumar","rajesh.k@example.com");
    }
}
