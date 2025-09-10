package org.rajesh.hotelapp.service;

import org.rajesh.hotelapp.model.Room;
import org.rajesh.hotelapp.model.RoomType;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class RoomService {
    private final Map<String,Room> rooms = new ConcurrentHashMap<>();

    public void add(Room r){
        if (rooms.containsKey(r.getCode())) throw new IllegalArgumentException("Room code exists");
        rooms.put(r.getCode(), r);
    }

    public Room get(String code){ return rooms.get(code); }
    public Collection<Room> getAll(){ return rooms.values(); }

    public List<Room> findByType(RoomType type){
        List<Room> out = new ArrayList<>();
        for (Room r: rooms.values()) if (type==null || r.getType()==type) out.add(r);
        return out;
    }
}
