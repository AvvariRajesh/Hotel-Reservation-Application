package org.rajesh.hotelapp.model;

public class Room {
    private final String code;
    private final double price;
    private final RoomType type;

    public Room(String code, double price, RoomType type) {
        if (code==null||code.isBlank()) throw new IllegalArgumentException("Room code required");
        this.code = code;
        this.price = price;
        this.type = type;
    }

    public String getCode(){return code;}
    public double getPrice(){return price;}
    public RoomType getType(){return type;}
    public boolean isFree(){return price<=0.0;}
    public String toString(){ return String.format("%s (%s) - %s", code, type, isFree()?"Free":String.format("$%.2f",price)); }
}
