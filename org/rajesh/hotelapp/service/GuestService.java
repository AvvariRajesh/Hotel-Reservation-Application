package org.rajesh.hotelapp.service;

import org.rajesh.hotelapp.model.Guest;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class GuestService {
    private final Map<String,Guest> guests = new ConcurrentHashMap<>();

    public Guest createGuest(String first, String last, String email) {
        String key = email.toLowerCase();
        if (guests.containsKey(key)) throw new IllegalArgumentException("Email already exists");
        Guest g = new Guest(first,last,email);
        guests.put(key, g);
        return g;
    }

    public Guest findByEmail(String email){ return guests.get(email.toLowerCase()); }
    public Collection<Guest> getAll(){ return guests.values(); }
}
